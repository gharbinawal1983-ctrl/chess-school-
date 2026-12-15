// خادم بوت تيليجرام ونقطة إرسال التقرير الأسبوعي — مدرسة الشطرنج
require('dotenv').config();
const crypto = require('crypto');
const zlib = require('zlib');
const express = require('express');
const TelegramBot = require('node-telegram-bot-api');
const { analyzeFenPosition } = require('./analyzer');

const PORT = Number(process.env.PORT || 4243);
const BOT_TOKEN = (process.env.TELEGRAM_BOT_TOKEN || '').trim();
const WEBHOOK_SECRET = (process.env.TELEGRAM_WEBHOOK_SECRET || '').trim();

const app = express();
app.disable('x-powered-by');
app.use((req, res, next) => {
  res.setHeader('X-Content-Type-Options', 'nosniff');
  const acceptEnc = String(req.headers['accept-encoding'] || '');
  if (/\bgzip\b/i.test(acceptEnc)) {
    const origJson = res.json.bind(res);
    res.json = (body) => {
      const payload = Buffer.from(JSON.stringify(body), 'utf8');
      if (payload.length < 512) return origJson(body);
      zlib.gzip(payload, (err, compressed) => {
        if (err) return origJson(body);
        res.setHeader('Content-Encoding', 'gzip');
        res.setHeader('Vary', 'Accept-Encoding');
        res.setHeader('Content-Type', 'application/json; charset=utf-8');
        res.send(compressed);
      });
      return res;
    };
  }
  next();
});
app.use(express.json({ limit: '64kb' }));

if (!WEBHOOK_SECRET) {
  console.warn('[Telegram] تنبيه أمان: لم يتم ضبط TELEGRAM_WEBHOOK_SECRET؛ يُنصح بضبطه في بيئة الإنتاج.');
}

const reportRateBuckets = new Map();
function isRateLimited(ip) {
  const now = Date.now();
  const windowMs = 60_000;
  const maxReqs = 30;
  const bucket = (reportRateBuckets.get(ip) || []).filter((ts) => now - ts < windowMs);
  if (bucket.length >= maxReqs) {
    reportRateBuckets.set(ip, bucket);
    return true;
  }
  bucket.push(now);
  reportRateBuckets.set(ip, bucket);
  return false;
}

let bot = null;
if (BOT_TOKEN) {
  bot = new TelegramBot(BOT_TOKEN, { polling: true });
  registerBotHandlers(bot);
  console.log('[Telegram] تم تشغيل بوت مدرسة الشطرنج بنجاح.');
} else {
  console.warn('[Telegram] لم يتم ضبط TELEGRAM_BOT_TOKEN في البيئة؛ يعمل الخادم بوضع الاستعداد فقط.');
}

function detectLang(msg) {
  const code = (msg?.from?.language_code || 'ar').toLowerCase();
  if (code.startsWith('en')) return 'en';
  if (code.startsWith('fr')) return 'fr';
  return 'ar';
}

function looksLikeFen(text) {
  const parts = String(text || '').trim().split(/\s+/);
  return parts.length >= 4 && parts[0].split('/').length === 8;
}

function registerBotHandlers(botInstance) {
  botInstance.onText(/^\/start/, (msg) => {
    const lang = detectLang(msg);
    const welcome = lang === 'en'
      ? 'Welcome to Chess School Bot! Send any FEN or use /analyze <FEN> to get engine eval + best move + explanation. Use /weekly for weekly digest tips.'
      : lang === 'fr'
        ? 'Bienvenue sur le bot École d\'Échecs ! Envoyez un FEN ou /analyze <FEN>.'
        : 'أهلاً بك في بوت مدرسة الشطرنج! أرسل أي وضعية FEN مباشرة أو اكتب /analyze <FEN> للحصول على التقييم وأفضل نقلة والشرح، أو /weekly لمعرفة معرف المحادثة للتقرير الأسبوعي.';
    botInstance.sendMessage(msg.chat.id, welcome);
  });

  botInstance.onText(/^\/weekly/, (msg) => {
    botInstance.sendMessage(
      msg.chat.id,
      `معرف الدردشة الخاص بك للتقرير الأسبوعي داخل التطبيق هو:\n\`${msg.chat.id}\``,
      { parse_mode: 'Markdown' }
    );
  });

  botInstance.onText(/^\/analyze(?:\s+(.+))?/, async (msg, match) => {
    const lang = detectLang(msg);
    const fenArg = (match && match[1]) ? match[1].trim() : '';
    if (!fenArg) {
      botInstance.sendMessage(msg.chat.id, 'يرجى إرسال صيغة FEN بعد الأمر، مثال:\n/analyze rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1');
      return;
    }
    const result = await analyzeFenPosition(fenArg, lang);
    botInstance.sendMessage(msg.chat.id, result.ok ? result.message : result.error, { parse_mode: 'Markdown' });
  });

  botInstance.on('message', async (msg) => {
    const text = (msg.text || '').trim();
    if (!text || text.startsWith('/')) return;
    if (!looksLikeFen(text)) return;
    const lang = detectLang(msg);
    const result = await analyzeFenPosition(text, lang);
    botInstance.sendMessage(msg.chat.id, result.ok ? result.message : result.error, { parse_mode: 'Markdown' });
  });
}

function verifyWebhookSecret(req) {
  if (!WEBHOOK_SECRET) return true; // متاح للاختبار المحلي إذا لم يُضبط سر
  const provided = String(req.headers['x-webhook-secret'] || '');
  const expectedBuf = Buffer.from(WEBHOOK_SECRET, 'utf8');
  const providedBuf = Buffer.from(provided, 'utf8');
  if (expectedBuf.length !== providedBuf.length) return false;
  return crypto.timingSafeEqual(expectedBuf, providedBuf);
}

app.get('/health', (_req, res) => {
  res.json({ ok: true, botConfigured: Boolean(bot) });
});

// نقطة استقبال التقرير الأسبوعي من تطبيق الأندرويد أو PWA لإرساله إلى تيليجرام
app.post('/api/telegram/weekly-report', async (req, res) => {
  if (isRateLimited(req.ip || 'unknown')) {
    return res.status(429).json({ error: 'Too many requests, try again shortly' });
  }
  if (!verifyWebhookSecret(req)) {
    return res.status(401).json({ error: 'Unauthorized webhook secret' });
  }
  const chatId = String(req.body?.chatId || '').trim();
  const reportText = String(req.body?.reportText || '').trim();

  if (!/^-?\d{3,20}$/.test(chatId)) {
    return res.status(400).json({ error: 'Invalid Telegram chatId' });
  }
  if (!reportText || reportText.length > 3500) {
    return res.status(400).json({ error: 'Invalid reportText length' });
  }

  if (!bot) {
    return res.status(503).json({
      error: 'TELEGRAM_BOT_TOKEN is not configured on the server',
      queuedPreview: reportText.slice(0, 200)
    });
  }

  try {
    await bot.sendMessage(chatId, reportText);
    return res.json({ ok: true, chatId });
  } catch (err) {
    return res.status(502).json({ error: 'Failed to deliver Telegram message' });
  }
});

app.listen(PORT, () => {
  console.log(`[Telegram Server] يستمع على المنفذ ${PORT}`);
});
