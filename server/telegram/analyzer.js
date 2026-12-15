// محلل مواقف الشطرنج لبوت تيليجرام — مدرسة الشطرنج
// يتحقق من صحة FEN عبر chess.js ويستعلم من Lichess Cloud Eval مع بديل محلي سريع

const { Chess } = require('chess.js');

const PIECE_VALUES = { p: 100, n: 320, b: 330, r: 500, q: 900, k: 0 };
const FEN_EVAL_CACHE = new Map();
const MAX_CACHE_ENTRIES = 500;
const CACHE_TTL_MS = 10 * 60 * 1000;

function evaluateMaterialFallback(chess) {
  let score = 0;
  const board = chess.board();
  for (const row of board) {
    for (const sq of row) {
      if (!sq) continue;
      const val = PIECE_VALUES[sq.type] || 0;
      score += sq.color === 'w' ? val : -val;
    }
  }
  // مكافأة بسيطة للسيطرة على المركز والحركية
  const mobility = chess.moves().length * (chess.turn() === 'w' ? 4 : -4);
  return score + mobility;
}

function chooseFallbackBestMove(chess) {
  const moves = chess.moves({ verbose: true });
  if (moves.length === 0) return null;
  let best = moves[0];
  let bestEval = chess.turn() === 'w' ? -Infinity : Infinity;
  for (const move of moves) {
    chess.move(move);
    let score = evaluateMaterialFallback(chess);
    if (chess.isCheckmate()) {
      score = chess.turn() === 'w' ? -99999 : 99999;
    } else if (chess.isCheck()) {
      score += chess.turn() === 'w' ? -45 : 45;
    }
    chess.undo();
    if (chess.turn() === 'w') {
      if (score > bestEval) {
        bestEval = score;
        best = move;
      }
    } else if (score < bestEval) {
      bestEval = score;
      best = move;
    }
  }
  return { san: best.san, uci: `${best.from}${best.to}${best.promotion || ''}`, cp: bestEval };
}

function formatScore(cp, mate, lang) {
  if (typeof mate === 'number') {
    if (lang === 'en') return `Mate in ${Math.abs(mate)}`;
    if (lang === 'fr') return `Mat en ${Math.abs(mate)}`;
    return `كش مات خلال ${Math.abs(mate)} نقلات`;
  }
  const pawns = (cp / 100).toFixed(2);
  return cp >= 0 ? `+${pawns}` : `${pawns}`;
}

function buildLocalizedExplanation(chess, bestSan, cp, mate, lang) {
  const turnText = {
    ar: chess.turn() === 'w' ? 'الأبيض' : 'الأسود',
    en: chess.turn() === 'w' ? 'White' : 'Black',
    fr: chess.turn() === 'w' ? 'les Blancs' : 'les Noirs'
  }[lang] || 'الأبيض';

  const evalLabel = formatScore(cp, mate, lang);
  if (lang === 'en') {
    return [
      `♟️ *Chess School Analysis*`,
      `• Turn: *${turnText}*`,
      `• Evaluation: \`${evalLabel}\``,
      `• Best Move: \`${bestSan || 'N/A'}\``,
      `• Tip: ${chess.inCheck() ? 'Resolve the check immediately while keeping king safety.' : 'Activate minor pieces and contest central squares (e4/d4/e5/d5).'}`
    ].join('\n');
  }
  if (lang === 'fr') {
    return [
      `♟️ *Analyse École d'Échecs*`,
      `• Trait aux : *${turnText}*`,
      `• Évaluation : \`${evalLabel}\``,
      `• Meilleur coup : \`${bestSan || 'N/A'}\``,
      `• Conseil : ${chess.inCheck() ? 'Parez l\'échec en protégeant votre roi.' : 'Développez vos pièces et contrôlez le centre.'}`
    ].join('\n');
  }
  return [
    `♟️ *تحليل مدرسة الشطرنج*`,
    `• الدور على: *${turnText}*`,
    `• التقييم: \`${evalLabel}\``,
    `• أفضل نقلة: \`${bestSan || 'غير متوفرة'}\``,
    `• الشرح: ${chess.inCheck() ? 'الملك تحت التهديد — عالج الكش فورًا مع الحفاظ على ترابط القطع.' : 'فعّل القطع نحو المربعات المركزية وراقب سلامة الملك قبل الهجوم.'}`
  ].join('\n');
}

async function analyzeFenPosition(rawFen, lang = 'ar') {
  const fen = String(rawFen || '').trim();
  const cacheKey = `${fen}|${lang}`;
  const cachedEntry = FEN_EVAL_CACHE.get(cacheKey);
  if (cachedEntry && (Date.now() - cachedEntry.ts) < CACHE_TTL_MS) {
    return { ...cachedEntry.result, cached: true };
  }

  let chess;
  try {
    chess = new Chess(fen);
  } catch (err) {
    return {
      ok: false,
      error: lang === 'en'
        ? 'Invalid FEN string. Example: rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq - 0 1'
        : lang === 'fr'
          ? 'FEN invalide. Vérifiez la syntaxe.'
          : 'صيغة FEN غير صالحة. أرسل FEN كاملاً من 6 حقول.'
    };
  }

  let bestSan = null;
  let cp = evaluateMaterialFallback(chess);
  let mate = null;
  let source = 'local';

  // محاولة جلب التقييم السحابي من Lichess عند توفر الإنترنت
  try {
    const url = `https://lichess.org/api/cloud-eval?fen=${encodeURIComponent(fen)}&multiPv=1`;
    const resp = await fetch(url, { signal: AbortSignal.timeout(4500) });
    if (resp.ok) {
      const data = await resp.json();
      const pv = Array.isArray(data.pvs) ? data.pvs[0] : null;
      if (pv) {
        source = 'lichess-cloud';
        if (typeof pv.cp === 'number') cp = pv.cp;
        if (typeof pv.mate === 'number') mate = pv.mate;
        const firstUci = (pv.moves || '').split(/\s+/)[0];
        if (firstUci && firstUci.length >= 4) {
          const clone = new Chess(fen);
          const applied = clone.move({
            from: firstUci.slice(0, 2),
            to: firstUci.slice(2, 4),
            promotion: firstUci.slice(4, 5) || undefined
          });
          if (applied) bestSan = applied.san;
        }
      }
    }
  } catch (_) {
    // في حال عدم توفر الشبكة نستخدم المحلل المحلي المدمج
  }

  if (!bestSan) {
    const localBest = chooseFallbackBestMove(chess);
    if (localBest) {
      bestSan = localBest.san;
      cp = localBest.cp;
    }
  }

  const finalResult = {
    ok: true,
    fen,
    source,
    bestSan,
    cp,
    mate,
    message: buildLocalizedExplanation(chess, bestSan, cp, mate, lang)
  };
  if (FEN_EVAL_CACHE.size >= MAX_CACHE_ENTRIES) {
    const oldest = FEN_EVAL_CACHE.keys().next().value;
    if (oldest) FEN_EVAL_CACHE.delete(oldest);
  }
  FEN_EVAL_CACHE.set(cacheKey, { ts: Date.now(), result: finalResult });
  return finalResult;
}

module.exports = { analyzeFenPosition };
