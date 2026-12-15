// المدرب الشخصي التفاعلي في زاوية الشاشة (Web PWA):
// يدعم 4 شخصيات (ماغنوس، هيكارو، الفضائي الظريف، الأستاذ العريق) مع تعليق محلي فوري + خيار استدعاء سحابي عند توفره
'use strict';

export const COACH_PERSONAS = [
  {
    id: 'magnus',
    emoji: '♛',
    accent: '#14533C',
    name: { ar: 'ماغنوس', en: 'Magnus', fr: 'Magnus' },
    title: { ar: 'سيد الموقف والنهايات', en: 'Positional Strategist', fr: 'Stratège positionnel' }
  },
  {
    id: 'hikaru',
    emoji: '⚡',
    accent: '#1E5AA8',
    name: { ar: 'هيكارو', en: 'Hikaru', fr: 'Hikaru' },
    title: { ar: 'حساب سريع وحدس تكتيكي', en: 'Speed Tactician', fr: 'Tacticien éclair' }
  },
  {
    id: 'witty_alien',
    emoji: '👽',
    accent: '#7B2CBF',
    name: { ar: 'الفضائي الظريف', en: 'Witty Alien', fr: 'Alien Malicieux' },
    title: { ar: 'تعليق مرح وتشبيهات ذكية', en: 'Playful Cosmic Coach', fr: 'Coach cosmique espiègle' }
  },
  {
    id: 'old_master',
    emoji: '🎩',
    accent: '#9C6615',
    name: { ar: 'الأستاذ العريق', en: 'Old Master', fr: 'Vieux Maître' },
    title: { ar: 'حكمة المدرسة الكلاسيكية', en: 'Classical Sage', fr: 'Maître classique' }
  }
];

const PERSONA_BY_ID = Object.fromEntries(COACH_PERSONAS.map((p) => [p.id, p]));
const remoteCache = new Map();

const state = {
  personaId: 'magnus',
  expanded: true,
  lastContext: {
    fen: 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1',
    ply: 0,
    san: null,
    scoreCpWhite: 0,
    analyzed: null,
    lang: 'ar'
  },
  remoteText: null,
  remoteError: null,
  isLoadingRemote: false
};

function resolveUiLang() {
  const pref = localStorage.getItem('chess_school_lang') || 'auto';
  if (pref !== 'auto') return pref;
  const nav = (navigator.language || 'ar').toLowerCase();
  if (nav.startsWith('en')) return 'en';
  if (nav.startsWith('fr')) return 'fr';
  return 'ar';
}

function formatEval(scoreCpWhite) {
  const pawns = ((scoreCpWhite || 0) / 100).toFixed(2);
  return scoreCpWhite >= 0 ? `+${pawns}` : `${pawns}`;
}

export function buildInstantPersonaComment(personaId, ctx) {
  const lang = ctx.lang || resolveUiLang();
  const evalStr = formatEval(ctx.scoreCpWhite);
  const san = ctx.san;
  const analyzed = ctx.analyzed;
  const bestAlt = analyzed?.bestMoveUci || null;
  const isWhiteTurn = (String(ctx.fen || '').split(/\s+/)[1] || 'w') !== 'b';

  if (!ctx.ply || !san) {
    const turnAr = isWhiteTurn ? 'الأبيض' : 'الأسود';
    const turnEn = isWhiteTurn ? 'White' : 'Black';
    const turnFr = isWhiteTurn ? 'les Blancs' : 'les Noirs';
    if (lang === 'en') {
      if (personaId === 'magnus') return `Fresh position (${evalStr}). ${turnEn} to play—keep tension and improve your worst piece.`;
      if (personaId === 'hikaru') return `Board ready (${evalStr}) with ${turnEn} to act! Look for fast development and initiative.`;
      if (personaId === 'witty_alien') return `Sensors read ${evalStr}! Over to ${turnEn}—keep your king safe before launching rockets.`;
      return `Classical balance (${evalStr}). ${turnEn} should fight for the center and castle promptly.`;
    }
    if (lang === 'fr') {
      if (personaId === 'magnus') return `Position initiale (${evalStr}). Trait aux ${turnFr} : jouez solide et gardez l'initiative.`;
      if (personaId === 'hikaru') return `C'est parti (${evalStr}) ! Aux ${turnFr} de prendre le rythme rapidement.`;
      if (personaId === 'witty_alien') return `Radars à ${evalStr} ! Aux ${turnFr} de jouer sans laisser de pièce en orbite.`;
      return `Sagesse classique (${evalStr}) : les ${turnFr} doivent viser le centre et roquer vite.`;
    }
    if (personaId === 'magnus') return `نقطة انطلاق متوازنة (${evalStr}). الدور على ${turnAr}؛ اختر نقلة مرنة تبقي الضغط دون تعجّل.`;
    if (personaId === 'hikaru') return `الرقعة جاهزة (${evalStr}) والدور على ${turnAr}! ابحث عن انتشار سريع ومبادرة فورية.`;
    if (personaId === 'witty_alien') return `راداراتي الفضائية تقرأ التقييم (${evalStr})! الدور على ${turnAr} — أمّن ملكك قبل إرسال أي قطعة للمدار.`;
    return `حكمة البداية (${evalStr}): على ${turnAr} احترام المركز، نشر القطع بتناغم، وتأمين الملك مبكرًا.`;
  }

  const clsKey = analyzed?.classification?.key;
  if (!clsKey) {
    if (lang === 'en') {
      if (personaId === 'magnus') return `After ${san} (${evalStr}), weigh long-term pawn structure and piece coordination.`;
      if (personaId === 'hikaru') return `Played ${san} (${evalStr})! Scanning immediate tactical replies right away.`;
      if (personaId === 'witty_alien') return `Whoa, ${san} (${evalStr})! Hit Full Analysis for the cosmic verdict.`;
      return `Move ${san} gives ${evalStr}. Ask which piece still seeks harmony.`;
    }
    if (lang === 'fr') {
      return `Après ${san} (${evalStr}) — lancez l'analyse complète pour le verdict détaillé.`;
    }
    if (personaId === 'magnus') return `بعد ${san} التقييم الحالي (${evalStr}). شغّل «تحليل كامل» لقراءة الخطة الأدق.`;
    if (personaId === 'hikaru') return `لُعبت ${san} والتقييم (${evalStr})! راقب الردود التكتيكية السريعة هنا.`;
    if (personaId === 'witty_alien') return `نقلة ${san} بتقييم (${evalStr})! شغّل التحليل الكامل لنكتشف الأسرار.`;
    return `النقلة ${san} تعطي (${evalStr}). تأمّل أين تقف كل قطعة بأعلى فاعلية.`;
  }

  const altSuffixAr = bestAlt && bestAlt !== analyzed?.uci ? ` البديل الأقوى: ${bestAlt}.` : '';
  const altSuffixEn = bestAlt && bestAlt !== analyzed?.uci ? ` Better was ${bestAlt}.` : '';

  if (lang === 'en') {
    const mapEn = {
      BOOK: { magnus: `Solid theory ${san} (${evalStr}).`, hikaru: `Instant book ${san} (${evalStr})!`, witty_alien: `Ancient opening book ${san} (${evalStr})!`, old_master: `Classical book line ${san} (${evalStr}).` },
      BRILLIANT: { magnus: `Brilliant ${san}!! (${evalStr}) Sharp vision.`, hikaru: `Whoa ${san}!! (${evalStr}) Fireworks!`, witty_alien: `Cosmic genius!! ${san}!! (${evalStr})`, old_master: `Magnificent sacrifice ${san}!! (${evalStr})` },
      GREAT: { magnus: `Great find ${san}! (${evalStr})`, hikaru: `Clutch ${san}! (${evalStr}) Only move!`, witty_alien: `Bullseye ${san}! (${evalStr})`, old_master: `Steadfast great move ${san}! (${evalStr})` },
      BEST: { magnus: `${san}★ keeps clean positional pressure (${evalStr}).`, hikaru: `Snap ${san}★ (${evalStr})!`, witty_alien: `Gold star ${san}★ (${evalStr})!`, old_master: `${san}★ (${evalStr}) maintains classical harmony.` },
      EXCELLENT: { magnus: `Practical ${san} (${evalStr}).${altSuffixEn}`, hikaru: `Solid ${san} (${evalStr}).${altSuffixEn}`, witty_alien: `Smooth orbit ${san} (${evalStr}).`, old_master: `Sound ${san} (${evalStr}).${altSuffixEn}` },
      GOOD: { magnus: `Playable ${san} (${evalStr}).${altSuffixEn}`, hikaru: `Decent ${san} (${evalStr}).${altSuffixEn}`, witty_alien: `Safe landing ${san} (${evalStr}).`, old_master: `Reasonable ${san} (${evalStr}).` },
      INACCURACY: { magnus: `Small slip ${san}?! (${evalStr}).${altSuffixEn}`, hikaru: `Slight looseness ${san}?! (${evalStr}).${altSuffixEn}`, witty_alien: `Mini wobble ${san}?! (${evalStr}).${altSuffixEn}`, old_master: `Hasty ${san}?! (${evalStr}).${altSuffixEn}` },
      MISTAKE: { magnus: `Mistake ${san}? (${evalStr}) concedes counterplay.${altSuffixEn}`, hikaru: `Ouch ${san}? (${evalStr})!${altSuffixEn}`, witty_alien: `Yellow alert ${san}? (${evalStr})!${altSuffixEn}`, old_master: `${san}? breaks harmony (${evalStr}).${altSuffixEn}` },
      MISSED_WIN: { magnus: `Missed win ${san}× (${evalStr}).${altSuffixEn}`, hikaru: `Missed knockout ${san}× (${evalStr})!${altSuffixEn}`, witty_alien: `Winning comet slipped on ${san}× (${evalStr})!${altSuffixEn}`, old_master: `Decisive chance missed on ${san}× (${evalStr}).${altSuffixEn}` },
      BLUNDER: { magnus: `Blunder ${san}?? (${evalStr}) swings the game.${altSuffixEn}`, hikaru: `Tactical disaster ${san}?? (${evalStr})!${altSuffixEn}`, witty_alien: `Asteroid strike ${san}?? (${evalStr})!!${altSuffixEn}`, old_master: `Grave oversight ${san}?? (${evalStr}). Safeguard pieces first.${altSuffixEn}` }
    };
    return mapEn[clsKey]?.[personaId] || `${san} (${evalStr})`;
  }

  if (lang === 'fr') {
    const pName = PERSONA_BY_ID[personaId]?.name.fr || 'Coach';
    return `${pName} : ${san} (${analyzed.classification.symbol} ${evalStr}).`;
  }

  const mapAr = {
    BOOK: {
      magnus: `نقلة كتاب صلبة ${san} (${evalStr}). ادّخر حساباتك لوسط المباراة.`,
      hikaru: `${san} نظرية معروفة (${evalStr}) — إلعبها فورًا وأبقِ ضغط الوقت!`,
      witty_alien: `${san} من أرشيف المجرة الافتتاحي (${evalStr})!`,
      old_master: `التزام راسخ بالمنهج الكلاسيكي عبر ${san} (${evalStr}).`
    },
    BRILLIANT: {
      magnus: `مذهلة ${san}!! (${evalStr}) رؤية عميقة تقلب معادلة الموقف لصالحك.`,
      hikaru: `واو!! ${san} عبقرية وتضحية حاسمة (${evalStr})!`,
      witty_alien: `إنذار عبقرية كونية!! ${san}!! (${evalStr}) نقلة تدرّس في الفضاء!`,
      old_master: `روعة كلاسيكية في ${san}!! (${evalStr}) تضحية تقدّم المبادرة على المادة.`
    },
    GREAT: {
      magnus: `عظيمة ${san}! (${evalStr}) إيجاد النقلة الوحيدة وسط الضغط يصنع الفارق.`,
      hikaru: `دقيق جدًا ${san}! (${evalStr}) أي خيار آخر كان سيعطي الخصم فرصة!`,
      witty_alien: `إصابة قناص ${san}! (${evalStr}) المربع الذهبي الوحيد!`,
      old_master: `نقلة رصينة وعظيمة ${san}! (${evalStr}) الانضباط في اللحظة الحرجة.`
    },
    BEST: {
      magnus: `${san}★ هي النقلة الأنظف والأقوى هنا (${evalStr}).`,
      hikaru: `ممتاز ${san}★ (${evalStr}) — استمر بهذا الزخم!`,
      witty_alien: `نجمة ذهبية ${san}★ (${evalStr})! رادارك مضبوط بدقة 100%.`,
      old_master: `اختيار سليم ${san}★ (${evalStr}) ينسجم مع مركز الرقعة.`
    },
    EXCELLENT: {
      magnus: `ممتازة ${san} (${evalStr}) تحافظ على تماسك موقفك.${altSuffixAr}`,
      hikaru: `سريعة وممتازة ${san} (${evalStr}).${altSuffixAr}`,
      witty_alien: `طيران سلس بنقلة ${san} (${evalStr})!`,
      old_master: `نقلة سليمة ${san} (${evalStr}) وتناسق جيد.${altSuffixAr}`
    },
    GOOD: {
      magnus: `جيدة ${san} (${evalStr}) وتبقي اللعب متوازنًا.${altSuffixAr}`,
      hikaru: `مقبولة ${san} (${evalStr})، وإن كانت ${bestAlt || 'النقلة المثلى'} أحدّ قليلًا.`,
      witty_alien: `هبوط آمن مع ${san} (${evalStr})!`,
      old_master: `نقلة منطقية ${san} (${evalStr}).${altSuffixAr}`
    },
    INACCURACY: {
      magnus: `عدم دقة ${san}?! (${evalStr}).${altSuffixAr}`,
      hikaru: `تهاون طفيف ${san}?! (${evalStr}).${altSuffixAr}`,
      witty_alien: `اهتزاز خفيف مع ${san}?! (${evalStr}).${altSuffixAr}`,
      old_master: `تسرّع بسيط في ${san}?! (${evalStr}).${altSuffixAr}`
    },
    MISTAKE: {
      magnus: `خطأ ${san}? (${evalStr}) يمنح الخصم متنفسًا.${altSuffixAr}`,
      hikaru: `انتبه! ${san}? (${evalStr}) تسمح برد تكتيكي مزعج.${altSuffixAr}`,
      witty_alien: `إشارة صفراء على ${san}? (${evalStr})! غيّر المسار نحو ${bestAlt || 'الأفضل'}.`,
      old_master: `${san}? تخلّ بتوازن القطع (${evalStr}).${altSuffixAr}`
    },
    MISSED_WIN: {
      magnus: `فرصة فوز ضائعة ${san}× (${evalStr}).${altSuffixAr}`,
      hikaru: `يا للخسارة! ${san}× أضاعت الضربة القاضية (${evalStr})!${altSuffixAr}`,
      witty_alien: `أفلت النيزك الذهبي في ${san}× (${evalStr})!${altSuffixAr}`,
      old_master: `ضاعت فرصة الحسم في ${san}× (${evalStr}).${altSuffixAr}`
    },
    BLUNDER: {
      magnus: `خطأ فادح ${san}?? (${evalStr}) يقلب أفضلية الدور.${altSuffixAr}`,
      hikaru: `كارثة تكتيكية ${san}?? (${evalStr})!! تفقّد الكش والالتقاطات أولًا.${altSuffixAr}`,
      witty_alien: `ارتطام بكويكب مع ${san}?? (${evalStr})!!${altSuffixAr}`,
      old_master: `سهو كبير في ${san}?? (${evalStr}) — حماية الملك والقطع أولًا.${altSuffixAr}`
    }
  };
  return mapAr[clsKey]?.[personaId] || `${san} (${evalStr})`;
}

async function askCloudCoachIfConfigured() {
  const ctx = state.lastContext;
  const endpoint = window.CHESS_SCHOOL_COACH_ENDPOINT || '';
  const persona = PERSONA_BY_ID[state.personaId] || COACH_PERSONAS[0];
  const cacheKey = `${ctx.fen}|${ctx.san || ''}|${persona.id}|${ctx.lang}`;
  if (remoteCache.has(cacheKey)) {
    state.remoteText = remoteCache.get(cacheKey);
    state.remoteError = null;
    renderCornerCoach();
    return;
  }
  if (!navigator.onLine) {
    state.remoteError = ctx.lang === 'en'
      ? 'Offline mode — instant local coach active.'
      : 'غير متصل بالإنترنت — يُعرض التوجيه المحلي الفوري.';
    renderCornerCoach();
    return;
  }
  if (!endpoint) {
    state.remoteError = ctx.lang === 'en'
      ? 'Instant local coach active in browser; full Gemini Live runs inside the Android app.'
      : 'يعمل المدرب المحلي الفوري بالمتصفح دون حدود؛ يتوفر Gemini الحي الكامل داخل تطبيق الأندرويد.';
    renderCornerCoach();
    return;
  }

  state.isLoadingRemote = true;
  state.remoteError = null;
  renderCornerCoach();
  try {
    const res = await fetch(endpoint, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        persona: persona.id,
        fen: ctx.fen,
        san: ctx.san,
        scoreCpWhite: ctx.scoreCpWhite,
        classification: ctx.analyzed?.classification?.key || null,
        lang: ctx.lang
      })
    });
    if (!res.ok) throw new Error(`HTTP ${res.status}`);
    const data = await res.json();
    if (!data?.comment) throw new Error('Empty response');
    remoteCache.set(cacheKey, data.comment);
    state.remoteText = data.comment;
  } catch (err) {
    state.remoteError = ctx.lang === 'en'
      ? 'Cloud coach unreachable right now — using instant local explanation.'
      : 'تعذر الوصول للخادم السحابي حاليًا — يستمر المدرب المحلي الفوري.';
  } finally {
    state.isLoadingRemote = false;
    renderCornerCoach();
  }
}

export function renderCornerCoach() {
  const host = document.getElementById('pwa-corner-coach');
  if (!host) return;
  const persona = PERSONA_BY_ID[state.personaId] || COACH_PERSONAS[0];
  const lang = resolveUiLang();
  state.lastContext.lang = lang;

  host.replaceChildren();

  if (!state.expanded) {
    const pill = document.createElement('button');
    pill.type = 'button';
    pill.className = 'pwa-coach-fab';
    pill.style.borderColor = persona.accent;
    pill.textContent = `${persona.emoji} ${lang === 'en' ? 'Coach' : lang === 'fr' ? 'Coach' : 'المدرب'}: ${persona.name[lang] || persona.name.ar} ▲`;
    pill.addEventListener('click', () => {
      state.expanded = true;
      renderCornerCoach();
    });
    host.appendChild(pill);
    return;
  }

  const card = document.createElement('div');
  card.className = 'pwa-coach-card';
  card.style.borderColor = persona.accent;

  const header = document.createElement('div');
  header.className = 'pwa-coach-head';

  const avatar = document.createElement('span');
  avatar.className = 'pwa-coach-avatar';
  avatar.style.background = `${persona.accent}22`;
  avatar.textContent = persona.emoji;

  const info = document.createElement('div');
  info.style.flex = '1';
  const nameEl = document.createElement('strong');
  nameEl.textContent = persona.name[lang] || persona.name.ar;
  const titleEl = document.createElement('div');
  titleEl.style.fontSize = '11px';
  titleEl.style.color = persona.accent;
  titleEl.textContent = persona.title[lang] || persona.title.ar;
  info.append(nameEl, titleEl);

  const minBtn = document.createElement('button');
  minBtn.type = 'button';
  minBtn.className = 'pwa-coach-min';
  minBtn.setAttribute('aria-label', lang === 'en' ? 'Minimize coach' : 'تصغير المدرب');
  minBtn.textContent = '▼';
  minBtn.addEventListener('click', () => {
    state.expanded = false;
    renderCornerCoach();
  });

  header.append(avatar, info, minBtn);

  const chips = document.createElement('div');
  chips.className = 'pwa-coach-chips';
  for (const opt of COACH_PERSONAS) {
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'pwa-coach-chip' + (opt.id === persona.id ? ' active' : '');
    if (opt.id === persona.id) {
      btn.style.background = opt.accent;
      btn.style.borderColor = opt.accent;
      btn.style.color = '#fff';
    }
    btn.textContent = `${opt.emoji} ${opt.name[lang] || opt.name.ar}`;
    btn.addEventListener('click', () => {
      state.personaId = opt.id;
      state.remoteText = null;
      state.remoteError = null;
      renderCornerCoach();
    });
    chips.appendChild(btn);
  }

  const bubble = document.createElement('div');
  bubble.className = 'pwa-coach-bubble';
  bubble.style.borderInlineStartColor = persona.accent;
  const badge = document.createElement('div');
  badge.style.fontSize = '10px';
  badge.style.fontWeight = '700';
  badge.style.color = persona.accent;
  badge.textContent = lang === 'en' ? 'Instant Local Coach' : lang === 'fr' ? 'Coach local instantané' : 'توجيه محلي فوري';
  const msg = document.createElement('div');
  msg.textContent = buildInstantPersonaComment(persona.id, state.lastContext);
  bubble.append(badge, msg);

  const actions = document.createElement('div');
  actions.style.display = 'flex';
  actions.style.gap = '6px';
  actions.style.alignItems = 'center';
  const askBtn = document.createElement('button');
  askBtn.type = 'button';
  askBtn.className = 'pwa-coach-ask';
  askBtn.textContent = state.isLoadingRemote
    ? (lang === 'en' ? 'Thinking...' : 'يفكّر...')
    : (lang === 'en' ? '✨ Deepen Insight' : lang === 'fr' ? '✨ Approfondir' : '✨ تعميق التفسير');
  askBtn.disabled = state.isLoadingRemote;
  askBtn.addEventListener('click', askCloudCoachIfConfigured);
  actions.appendChild(askBtn);

  card.append(header, chips, bubble, actions);

  if (state.remoteText) {
    const rBox = document.createElement('div');
    rBox.className = 'pwa-coach-bubble';
    rBox.style.background = '#edf7f1';
    rBox.textContent = `✨ ${state.remoteText}`;
    card.appendChild(rBox);
  } else if (state.remoteError) {
    const errEl = document.createElement('div');
    errEl.style.fontSize = '11px';
    errEl.style.color = '#5c6b63';
    errEl.textContent = state.remoteError;
    card.appendChild(errEl);
  }

  host.appendChild(card);
}

export function updateCornerCoach(context) {
  state.lastContext = {
    ...state.lastContext,
    ...context,
    lang: resolveUiLang()
  };
  state.remoteText = null;
  state.remoteError = null;
  renderCornerCoach();
}

export function initCornerCoach() {
  renderCornerCoach();
}
