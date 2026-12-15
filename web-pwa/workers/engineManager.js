// EngineManager Singleton (Web PWA): يدير عمال Web Workers، يخزّن النتائج (fen+depth)، ويدعم الإلغاء الفوري والتحليل التدريجي المتوازي
'use strict';

export class EngineManagerSingleton {
  constructor() {
    this.cache = new Map();
    this.maxCache = 1200;
    this.pool = [];
    this.activeRunToken = 0;
    this.workerCount = Math.min(4, Math.max(2, (navigator.hardwareConcurrency || 2)));
  }

  _cacheKey(fen, depth) {
    return `${fen}|${depth}|pv2`;
  }

  getCached(fen, depth) {
    return this.cache.get(this._cacheKey(fen, depth)) || null;
  }

  setCached(fen, depth, value) {
    const key = this._cacheKey(fen, depth);
    if (!this.cache.has(key) && this.cache.size >= this.maxCache) {
      const oldestKey = this.cache.keys().next().value;
      if (oldestKey) this.cache.delete(oldestKey);
    }
    this.cache.set(key, value);
  }

  _ensurePool() {
    if (typeof Worker === 'undefined') return [];
    while (this.pool.length < this.workerCount) {
      const worker = new Worker('./workers/chessWorker.js');
      this.pool.push(worker);
    }
    return this.pool;
  }

  stop() {
    this.activeRunToken++;
    for (const w of this.pool) {
      try {
        w.postMessage({ type: 'stop' });
      } catch (_) {}
    }
  }

  async evaluateSingle(fen, depth = 14) {
    const cached = this.getCached(fen, depth);
    if (cached) return { ...cached, fromCache: true };

    const pool = this._ensurePool();
    const w = pool[0];
    if (!w) {
      return { fen, scoreCpWhite: 0, bestMoveUci: null, isMate: false, mateInMoves: null, depthReached: 1, fromCache: false };
    }
    const id = `single_${Date.now()}_${Math.random()}`;
    return new Promise((resolve) => {
      const handler = (ev) => {
        if (ev.data?.type === 'singleDone' && ev.data?.id === id) {
          w.removeEventListener('message', handler);
          const evalData = ev.data.eval;
          this.setCached(fen, depth, evalData);
          resolve({ ...evalData, fromCache: false });
        }
      };
      w.addEventListener('message', handler);
      w.postMessage({ type: 'evalSingle', id, fen, depth, timeLimitMs: 240 });
    });
  }

  async analyzeGameParallel(fens, moves, depth = 14, onProgress) {
    this.stop();
    const runToken = this.activeRunToken;
    const totalPlies = moves.length;
    if (totalPlies === 0) {
      onProgress({ completedPlies: 0, totalPlies: 0, analyzedMoves: [], isFinished: true, cacheHits: 0 });
      return [];
    }

    const evals = new Array(fens.length).fill(null);
    const uncachedItems = [];
    let cacheHits = 0;

    for (let i = 0; i < fens.length; i++) {
      const hit = this.getCached(fens[i], depth);
      if (hit) {
        evals[i] = hit;
        cacheHits++;
      } else {
        uncachedItems.push({ index: i, fen: fens[i] });
      }
    }

    const pool = this._ensurePool();
    const chunks = [];
    for (let i = 0; i < uncachedItems.length; i += 5) {
      chunks.push(uncachedItems.slice(i, i + 5));
    }

    let nextEmitPly = 0;
    const analyzed = [];

    const flushReadyPlies = () => {
      if (runToken !== this.activeRunToken) return;
      while (nextEmitPly < totalPlies && evals[nextEmitPly] && evals[nextEmitPly + 1]) {
        const prevEval = evals[nextEmitPly];
        const nextEval = evals[nextEmitPly + 1];
        const fenBefore = fens[nextEmitPly];
        const fenAfter = fens[nextEmitPly + 1];
        const m = moves[nextEmitPly];
        const moverWhite = nextEmitPly % 2 === 0;
        const evalBeforeMover = moverWhite ? prevEval.scoreCpWhite : -prevEval.scoreCpWhite;
        const evalAfterMover = moverWhite ? nextEval.scoreCpWhite : -nextEval.scoreCpWhite;
        const cpl = Math.max(0, evalBeforeMover - evalAfterMover);
        const isBest = prevEval.bestMoveUci === m.uci;
        const details = classifyMoveChessCom({
          ply: nextEmitPly + 1,
          fenBefore,
          fenAfter,
          move: m,
          moverWhite,
          prevEval,
          nextEval,
          evalBeforeMover,
          evalAfterMover,
          cpl,
          isBest
        });
        analyzed.push({
          ply: nextEmitPly + 1,
          san: m.san,
          uci: m.uci,
          from: m.from,
          to: m.to,
          evalBeforeCp: prevEval.scoreCpWhite,
          evalAfterCp: nextEval.scoreCpWhite,
          secondBestEvalCp: prevEval.secondBestScoreCpWhite ?? null,
          cpl: isBest ? 0 : cpl,
          bestMoveUci: prevEval.bestMoveUci,
          isSacrifice: details.isSacrifice,
          isOnlyMove: details.isOnlyMove,
          explanationAr: details.explanationAr,
          classification: details.classification
        });
        nextEmitPly++;
        onProgress({
          completedPlies: nextEmitPly,
          totalPlies,
          analyzedMoves: analyzed.slice(),
          isFinished: nextEmitPly === totalPlies,
          cacheHits
        });
      }
    };

    flushReadyPlies();

    if (chunks.length > 0 && pool.length > 0) {
      let chunkCursor = 0;
      const runWorkerQueue = (worker) => new Promise((resolve) => {
        const dispatchNext = () => {
          if (runToken !== this.activeRunToken || chunkCursor >= chunks.length) {
            resolve();
            return;
          }
          const chunk = chunks[chunkCursor++];
          const id = `chunk_${runToken}_${chunkCursor}`;
          const handler = (ev) => {
            if (ev.data?.type === 'chunkDone' && ev.data?.id === id) {
              worker.removeEventListener('message', handler);
              if (runToken !== this.activeRunToken || ev.data.cancelled) {
                resolve();
                return;
              }
              for (const item of ev.data.results || []) {
                evals[item.index] = item.eval;
                this.setCached(fens[item.index], depth, item.eval);
              }
              flushReadyPlies();
              dispatchNext();
            }
          };
          worker.addEventListener('message', handler);
          worker.postMessage({ type: 'analyzeChunk', id, fens: chunk, depth, timeLimitMs: 220 });
        };
        dispatchNext();
      });

      await Promise.all(pool.map((w) => runWorkerQueue(w)));
    }

    return analyzed;
  }
}

export const CHESSCOM_CATEGORIES = [
  { key: 'BOOK', label: 'كتاب افتتاحي', symbol: '📖', color: '#A88865' },
  { key: 'BRILLIANT', label: 'مذهلة', symbol: '!!', color: '#1BACA6' },
  { key: 'GREAT', label: 'عظيمة', symbol: '!', color: '#5C8BB0' },
  { key: 'BEST', label: 'أفضل نقلة', symbol: '★', color: '#81B64C' },
  { key: 'EXCELLENT', label: 'ممتازة', symbol: '✓', color: '#96BC4B' },
  { key: 'GOOD', label: 'جيدة', symbol: '✓', color: '#95AF8A' },
  { key: 'INACCURACY', label: 'غير دقيقة', symbol: '?!', color: '#F7C631' },
  { key: 'MISTAKE', label: 'خطأ', symbol: '?', color: '#FFA459' },
  { key: 'MISSED_WIN', label: 'فوز ضائع', symbol: '×', color: '#FF7769' },
  { key: 'BLUNDER', label: 'خطأ فادح', symbol: '??', color: '#FA412D' }
];

const CAT_BY_KEY = Object.fromEntries(CHESSCOM_CATEGORIES.map((c) => [c.key, c]));

const OPENING_BOOK_UCIS = new Set([
  'e2e4', 'd2d4', 'c2c4', 'g1f3', 'e7e5', 'c7c5', 'e7e6', 'c7c6',
  'd7d5', 'g8f6', 'b8c6', 'f1c4', 'f1b5', 'f8c5', 'f8b4', 'd7d6', 'c2c3'
]);

const MAT_VAL = { p: 100, n: 320, b: 330, r: 500, q: 900, k: 0 };

function parseBoardGrid(fen) {
  const rows = String(fen || '').split(/\s+/)[0].split('/');
  if (rows.length !== 8) return null;
  const grid = new Array(64).fill(null);
  for (let r = 0; r < 8; r++) {
    let f = 0;
    for (const ch of rows[r]) {
      if (ch >= '1' && ch <= '8') {
        f += Number(ch);
      } else {
        grid[r * 8 + f] = ch;
        f++;
      }
    }
  }
  return grid;
}

function sqIndex(sqName) {
  if (!sqName || sqName.length < 2) return -1;
  const f = sqName.charCodeAt(0) - 97;
  const rank = Number(sqName[1]);
  if (f < 0 || f > 7 || rank < 1 || rank > 8) return -1;
  const r = 8 - rank;
  return r * 8 + f;
}

function materialBalanceFor(grid, forWhite) {
  if (!grid) return 0;
  let score = 0;
  for (const ch of grid) {
    if (!ch) continue;
    const isW = ch >= 'A' && ch <= 'Z';
    const v = MAT_VAL[ch.toLowerCase()] || 0;
    score += isW === forWhite ? v : -v;
  }
  return score;
}

function detectTacticalSacrifice(fenBefore, fenAfter, move, moverWhite) {
  const gridBefore = parseBoardGrid(fenBefore);
  const gridAfter = parseBoardGrid(fenAfter);
  if (!gridBefore || !gridAfter || !move) return false;
  const fromIdx = sqIndex(move.from);
  const toIdx = sqIndex(move.to);
  if (fromIdx < 0 || toIdx < 0) return false;
  const movedCh = gridBefore[fromIdx];
  if (!movedCh || movedCh.toLowerCase() === 'k') return false;
  const matBefore = materialBalanceFor(gridBefore, moverWhite);
  const matAfter = materialBalanceFor(gridAfter, moverWhite);
  if (matAfter < matBefore) return true;
  const capCh = gridBefore[toIdx];
  const capVal = capCh ? (MAT_VAL[capCh.toLowerCase()] || 0) : 0;
  const movedVal = MAT_VAL[movedCh.toLowerCase()] || 0;
  return Boolean(move.isCapture && movedVal - capVal >= 150);
}

function classifyMoveChessCom({
  ply,
  fenBefore,
  fenAfter,
  move,
  moverWhite,
  prevEval,
  evalBeforeMover,
  evalAfterMover,
  cpl,
  isBest
}) {
  const secondBestMover = prevEval.secondBestScoreCpWhite != null
    ? (moverWhite ? prevEval.secondBestScoreCpWhite : -prevEval.secondBestScoreCpWhite)
    : null;
  const secondGap = secondBestMover != null ? evalBeforeMover - secondBestMover : 0;
  const isOnlyMove = (isBest || cpl <= 12) && secondBestMover != null && secondGap >= 150 && evalAfterMover >= -40;
  const isSacrifice = detectTacticalSacrifice(fenBefore, fenAfter, move, moverWhite);
  const isBook = ply <= 8 && OPENING_BOOK_UCIS.has(move.uci) && cpl <= 25 && Math.abs(evalAfterMover) <= 110;
  const hadMate = prevEval.isMate && ((moverWhite && prevEval.scoreCpWhite > 0) || (!moverWhite && prevEval.scoreCpWhite < 0));
  const isMissedWin = (hadMate || evalBeforeMover >= 320) && evalAfterMover >= -90 && evalAfterMover <= 130 && cpl > 120;

  let key;
  if (isBook) key = 'BOOK';
  else if (isMissedWin) key = 'MISSED_WIN';
  else if ((isBest || cpl <= 15) && isSacrifice && evalAfterMover >= 80 && evalBeforeMover < 750) key = 'BRILLIANT';
  else if (isOnlyMove) key = 'GREAT';
  else if (isBest || cpl <= 10) key = 'BEST';
  else if (cpl <= 25) key = 'EXCELLENT';
  else if (cpl <= 55) key = 'GOOD';
  else if (cpl <= 115) key = 'INACCURACY';
  else if (cpl <= 240) key = 'MISTAKE';
  else key = 'BLUNDER';

  const classification = CAT_BY_KEY[key];
  const bestAlt = prevEval.bestMoveUci || 'النقلة المثلى';
  const explanations = {
    BOOK: `نقلة كتاب افتتاحي (${move.san}) وفق النظرية المعتمدة.`,
    BRILLIANT: `نقلة مذهلة (${move.san})!! تضحية تكتيكية بارعة تمنح تفوقًا حاسمًا.`,
    GREAT: `نقلة عظيمة (${move.san})! كانت النقلة الوحيدة القوية في هذا الموقف.`,
    BEST: `أفضل نقلة متاحة (${move.san})★ وتحافظ على أقوى استمرار.`,
    EXCELLENT: `نقلة ممتازة (${move.san}) قريبة جدًا من تقييم المحرك (${bestAlt}).`,
    GOOD: `نقلة جيدة ومنطقية (${move.san})، بينما (${bestAlt}) أدق قليلًا.`,
    INACCURACY: `نقلة غير دقيقة (${move.san})؟! كان الأفضل (${bestAlt}).`,
    MISTAKE: `خطأ (${move.san})؟ يمنح الخصم فرصة للعودة؛ البديل الأقوى (${bestAlt}).`,
    MISSED_WIN: `فرصة فوز ضائعة (${move.san})×؛ كانت (${bestAlt}) تحسم الدور.`,
    BLUNDER: `خطأ فادح (${move.san})؟؟ يكلف أفضلية كبيرة؛ كان يجب لعب (${bestAlt}).`
  };

  return {
    classification,
    isSacrifice,
    isOnlyMove,
    explanationAr: explanations[key]
  };
}

export function calculateAccuracy(analyzedMoves, isWhite) {
  const playerMoves = (analyzedMoves || []).filter((m) => (m.ply % 2 === 1) === isWhite);
  if (playerMoves.length === 0) return 100;
  const sumCpl = playerMoves.reduce((acc, m) => acc + Math.min(400, Math.max(0, m.cpl || 0)), 0);
  const avgCpl = sumCpl / playerMoves.length;
  const raw = Math.floor(103.1668 * Math.exp(-0.04354 * avgCpl) - 3.1669);
  return Math.max(15, Math.min(99, raw));
}

export function eloTierArabic(elo) {
  if (elo >= 2400) return 'مستوى أستاذ كبير';
  if (elo >= 2100) return 'مستوى أستاذ';
  if (elo >= 1800) return 'مستوى متقدم';
  if (elo >= 1400) return 'مستوى متوسط';
  if (elo >= 1000) return 'مستوى هاوٍ صاعد';
  return 'مستوى مبتدئ';
}

function estimateSidePerformance(analyzedMoves, isWhite, opponentElo = null, outcome = null) {
  const playerMoves = (analyzedMoves || []).filter((m) => (m.ply % 2 === 1) === isWhite);
  if (playerMoves.length === 0) {
    return { estimatedElo: 1200, accuracy: 100, avgCpl: 0, moveCount: 0, tierArabic: 'غير محدد' };
  }
  const accuracy = calculateAccuracy(analyzedMoves, isWhite);
  const sumCpl = playerMoves.reduce((acc, m) => acc + Math.min(400, Math.max(0, m.cpl || 0)), 0);
  const avgCpl = sumCpl / playerMoves.length;
  let brilliantOrGreat = 0;
  let mistakesOrMissed = 0;
  let blunders = 0;
  for (const m of playerMoves) {
    const k = m.classification?.key;
    if (k === 'BRILLIANT' || k === 'GREAT') brilliantOrGreat++;
    else if (k === 'MISTAKE' || k === 'MISSED_WIN') mistakesOrMissed++;
    else if (k === 'BLUNDER') blunders++;
  }

  const baseFromAcc = 550 + (Math.max(10, Math.min(99, accuracy)) - 10) * 20;
  let acplAdj = 0;
  if (avgCpl <= 1.5) acplAdj = 180;
  else if (avgCpl <= 4.0) acplAdj = 95;
  else if (avgCpl <= 8.0) acplAdj = 35;
  else if (avgCpl > 60.0) acplAdj = -Math.min(140, (avgCpl - 60) * 1.4);

  const tacticalBonus = Math.min(60, brilliantOrGreat * 25);
  const errorPenalty = Math.min(200, blunders * 45 + mistakesOrMissed * 15);
  const rawCore = baseFromAcc + acplAdj + tacticalBonus - errorPenalty;

  const oppAdj = opponentElo && opponentElo >= 300 && opponentElo <= 3200
    ? Math.max(-180, Math.min(180, (opponentElo - rawCore) * 0.2))
    : 0;
  const outAdj = outcome === 1 ? 50 : outcome === -1 ? -45 : 0;
  const combined = Math.max(400, Math.min(2850, rawCore + oppAdj + outAdj));
  const rounded = Math.max(400, Math.min(2850, Math.round(combined / 5) * 5));
  return {
    estimatedElo: rounded,
    accuracy,
    avgCpl: Math.round(avgCpl),
    moveCount: playerMoves.length,
    tierArabic: eloTierArabic(rounded)
  };
}

export function estimatePerformanceElo(analyzedMoves, options = {}) {
  const { whiteHeaderElo = null, blackHeaderElo = null, result = null } = options;
  const whiteOut = result === '1-0' ? 1 : result === '0-1' ? -1 : result === '1/2-1/2' ? 0 : null;
  const blackOut = whiteOut != null ? -whiteOut : null;
  const white = estimateSidePerformance(analyzedMoves, true, blackHeaderElo, whiteOut);
  const black = estimateSidePerformance(analyzedMoves, false, whiteHeaderElo, blackOut);
  return {
    white,
    black,
    isProvisional: white.moveCount < 6 || black.moveCount < 6
  };
}

export const engineManager = new EngineManagerSingleton();
