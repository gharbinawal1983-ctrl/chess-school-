// محلل المباريات والمواقف المتوازي لـ Web PWA (يُحمّل كسولاً دون إبطاء الإقلاع الأول)
'use strict';

import { CHESSCOM_CATEGORIES, engineManager, estimatePerformanceElo } from '../workers/engineManager.js';
import { debounce, renderBoardToElement } from './storageCache.js';
import { initCornerCoach, renderCornerCoach, updateCornerCoach } from './cornerCoach.js';

const START_FEN = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1';

// Sample 16-ply master opening line (Italian Game) with accurate FENs for zero-network instant demo
const SAMPLE_GAME = {
  title: 'اللعبة الإيطالية (نموذج سريع 16 نقلة)',
  moves: [
    { san: 'e4', uci: 'e2e4', from: 'e2', to: 'e4', isCapture: false, fenAfter: 'rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR b KQkq e3 0 1' },
    { san: 'e5', uci: 'e7e5', from: 'e7', to: 'e5', isCapture: false, fenAfter: 'rnbqkbnr/pppp1ppp/8/4p3/4P3/8/PPPP1PPP/RNBQKBNR w KQkq e6 0 2' },
    { san: 'Nf3', uci: 'g1f3', from: 'g1', to: 'f3', isCapture: false, fenAfter: 'rnbqkbnr/pppp1ppp/8/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R b KQkq - 1 2' },
    { san: 'Nc6', uci: 'b8c6', from: 'b8', to: 'c6', isCapture: false, fenAfter: 'r1bqkbnr/pppp1ppp/2n5/4p3/4P3/5N2/PPPP1PPP/RNBQKB1R w KQkq - 2 3' },
    { san: 'Bc4', uci: 'f1c4', from: 'f1', to: 'c4', isCapture: false, fenAfter: 'r1bqkbnr/pppp1ppp/2n5/4p3/2B1P3/5N2/PPPP1PPP/RNBQK2R b KQkq - 3 3' },
    { san: 'Bc5', uci: 'f8c5', from: 'f8', to: 'c5', isCapture: false, fenAfter: 'r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/5N2/PPPP1PPP/RNBQK2R w KQkq - 4 4' },
    { san: 'c3', uci: 'c2c3', from: 'c2', to: 'c3', isCapture: false, fenAfter: 'r1bqk1nr/pppp1ppp/2n5/2b1p3/2B1P3/2P2N2/PP1P1PPP/RNBQK2R b KQkq - 0 4' },
    { san: 'Nf6', uci: 'g8f6', from: 'g8', to: 'f6', isCapture: false, fenAfter: 'r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2P2N2/PP1P1PPP/RNBQK2R w KQkq - 1 5' },
    { san: 'd4', uci: 'd2d4', from: 'd2', to: 'd4', isCapture: false, fenAfter: 'r1bqk2r/pppp1ppp/2n2n2/2b1p3/2BPP3/2P2N2/PP3PPP/RNBQK2R b KQkq d3 0 5' },
    { san: 'exd4', uci: 'e5d4', from: 'e5', to: 'd4', isCapture: true, fenAfter: 'r1bqk2r/pppp1ppp/2n2n2/2b5/2BpP3/2P2N2/PP3PPP/RNBQK2R w KQkq - 0 6' },
    { san: 'cxd4', uci: 'c3d4', from: 'c3', to: 'd4', isCapture: true, fenAfter: 'r1bqk2r/pppp1ppp/2n2n2/2b5/2BPP3/5N2/PP3PPP/RNBQK2R b KQkq - 0 6' },
    { san: 'Bb4+', uci: 'c5b4', from: 'c5', to: 'b4', isCapture: false, fenAfter: 'r1bqk2r/pppp1ppp/2n2n2/8/1bBPP3/5N2/PP3PPP/RNBQK2R w KQkq - 1 7' },
    { san: 'Nc3', uci: 'b1c3', from: 'b1', to: 'c3', isCapture: false, fenAfter: 'r1bqk2r/pppp1ppp/2n2n2/8/1bBPP3/2N2N2/PP3PPP/R1BQK2R b KQkq - 2 7' },
    { san: 'Nxe4', uci: 'f6e4', from: 'f6', to: 'e4', isCapture: true, fenAfter: 'r1bqk2r/pppp1ppp/2n5/8/1bBPn3/2N2N2/PP3PPP/R1BQK2R w KQkq - 0 8' },
    { san: 'O-O', uci: 'e1g1', from: 'e1', to: 'g1', isCapture: false, fenAfter: 'r1bqk2r/pppp1ppp/2n5/8/1bBPn3/2N2N2/PP3PPP/R1BQ1RK1 b kq - 1 8' },
    { san: 'Bxc3', uci: 'b4c3', from: 'b4', to: 'c3', isCapture: true, fenAfter: 'r1bqk2r/pppp1ppp/2n5/8/2BPn3/2b2N2/PP3PPP/R1BQ1RK1 w kq - 0 9' }
  ]
};

let timelineFens = [START_FEN, ...SAMPLE_GAME.moves.map((m) => m.fenAfter)];
let currentMoves = SAMPLE_GAME.moves;
let currentPly = 0;
let analyzedMoves = [];

export function stopPwaAnalysis() {
  engineManager.stop();
  const statusEl = document.getElementById('pwa-analysis-status');
  if (statusEl && statusEl.dataset.running === '1') {
    statusEl.dataset.running = '0';
    statusEl.textContent = 'تم إيقاف التحليل.';
  }
}

function updateEvalBar(scoreCpWhite) {
  const fill = document.getElementById('pwa-eval-fill');
  const label = document.getElementById('pwa-eval-score');
  if (!fill || !label) return;
  const clamped = Math.max(-1000, Math.min(1000, scoreCpWhite || 0));
  const pct = Math.round(((Math.tanh(clamped / 400) + 1) / 2) * 100);
  fill.style.width = `${Math.max(4, Math.min(96, pct))}%`;
  const pawns = (scoreCpWhite / 100).toFixed(2);
  label.textContent = scoreCpWhite >= 0 ? `+${pawns}` : `${pawns}`;
}

function renderEloCard() {
  const box = document.getElementById('pwa-elo-card');
  if (!box) return;
  if (analyzedMoves.length < 2) {
    box.replaceChildren();
    box.style.display = 'none';
    return;
  }
  const report = estimatePerformanceElo(analyzedMoves);
  box.style.display = 'grid';

  const buildSide = (label, isWhite, data) => {
    const card = document.createElement('div');
    card.className = 'pwa-elo-side';
    const title = document.createElement('div');
    title.className = 'pwa-elo-label';
    title.textContent = `${isWhite ? '♔' : '♚'} ${label}`;
    const num = document.createElement('div');
    num.className = 'pwa-elo-value';
    num.textContent = `~${data.estimatedElo}`;
    const meta = document.createElement('div');
    meta.className = 'pwa-elo-meta';
    meta.textContent = `الدقة ${data.accuracy}% • ACPL ${data.avgCpl}`;
    const tier = document.createElement('div');
    tier.className = 'pwa-elo-tier';
    tier.textContent = `${data.tierArabic}${report.isProvisional ? ' (أولي)' : ''}`;
    card.append(title, num, meta, tier);
    return card;
  };

  box.replaceChildren(
    buildSide('الأبيض', true, report.white),
    buildSide('الأسود', false, report.black)
  );
}

function renderClassificationSummary() {
  const box = document.getElementById('pwa-class-summary');
  if (!box) return;
  if (!analyzedMoves.length) {
    box.replaceChildren();
    box.style.display = 'none';
    return;
  }
  box.style.display = 'flex';
  const frag = document.createDocumentFragment();
  for (const cat of CHESSCOM_CATEGORIES) {
    let wCount = 0;
    let bCount = 0;
    for (const m of analyzedMoves) {
      if (m.classification?.key === cat.key) {
        if (m.ply % 2 === 1) wCount++;
        else bCount++;
      }
    }
    if (wCount === 0 && bCount === 0) continue;
    const pill = document.createElement('span');
    pill.className = 'pwa-class-pill';
    pill.style.borderColor = cat.color;
    const sym = document.createElement('strong');
    sym.textContent = cat.symbol;
    sym.style.color = cat.color;
    const txt = document.createTextNode(` ${cat.label}: ${wCount}/${bCount}`);
    pill.append(sym, txt);
    frag.appendChild(pill);
  }
  box.replaceChildren(frag);
}

function renderActiveMoveBanner(existing) {
  const banner = document.getElementById('pwa-move-class-banner');
  if (!banner) return;
  if (!existing) {
    banner.style.display = 'none';
    banner.textContent = '';
    return;
  }
  banner.style.display = 'flex';
  banner.style.borderInlineStartColor = existing.classification.color;
  const badge = document.createElement('span');
  badge.className = 'pwa-banner-badge';
  badge.style.background = existing.classification.color;
  badge.textContent = `${existing.classification.symbol} ${existing.classification.label}`;

  const desc = document.createElement('span');
  const tags = [];
  if (existing.isSacrifice) tags.push('تضحية');
  if (existing.isOnlyMove) tags.push('نقلة وحيدة');
  const prefix = tags.length ? `[${tags.join(' • ')}] ` : '';
  desc.textContent = prefix + (existing.explanationAr || existing.san);
  banner.replaceChildren(badge, desc);
}

function renderMoveStrip() {
  const strip = document.getElementById('pwa-move-strip');
  if (!strip) return;
  const frag = document.createDocumentFragment();
  currentMoves.forEach((m, idx) => {
    const ply = idx + 1;
    const btn = document.createElement('button');
    btn.type = 'button';
    btn.className = 'move-chip' + (ply === currentPly ? ' active' : '');
    const prefix = idx % 2 === 0 ? `${Math.floor(idx / 2) + 1}. ` : '';
    const analyzed = analyzedMoves[idx];
    const badge = analyzed ? ` ${analyzed.classification.symbol}` : '';
    btn.textContent = `${prefix}${m.san}${badge}`;
    if (analyzed) {
      btn.style.borderColor = analyzed.classification.color;
    }
    btn.addEventListener('click', () => jumpToPly(ply, false));
    frag.appendChild(btn);
  });
  strip.replaceChildren(frag);
}

const debouncedSingleEval = debounce(async (fen) => {
  const t0 = performance.now();
  const ev = await engineManager.evaluateSingle(fen, 14);
  const dt = Math.round(performance.now() - t0);
  updateEvalBar(ev.scoreCpWhite);
  const lastMove = currentPly > 0 ? currentMoves[currentPly - 1] : null;
  const existing = currentPly > 0 ? analyzedMoves[currentPly - 1] : null;
  updateCornerCoach({
    fen,
    ply: currentPly,
    san: lastMove?.san || null,
    scoreCpWhite: existing ? existing.evalAfterCp : ev.scoreCpWhite,
    analyzed: existing
  });
  const perfEl = document.getElementById('pwa-perf-badge');
  if (perfEl) {
    perfEl.textContent = ev.fromCache ? `تقييم من الكاش (${dt} ms)` : `محرك Worker (${dt} ms)`;
  }
}, 90);

export function refreshCoachLang() {
  renderCornerCoach();
}

export function jumpToPly(ply, skipAnimation = false) {
  currentPly = Math.max(0, Math.min(timelineFens.length - 1, ply));
  const fen = timelineFens[currentPly];
  const lastMove = currentPly > 0 ? currentMoves[currentPly - 1] : null;
  const existing = currentPly > 0 ? analyzedMoves[currentPly - 1] : null;
  const moveBadge = existing
    ? { square: existing.to, symbol: existing.classification.symbol, color: existing.classification.color }
    : null;
  renderBoardToElement(document.getElementById('pwa-board'), fen, lastMove, skipAnimation, moveBadge);
  renderMoveStrip();
  renderActiveMoveBanner(existing);

  updateCornerCoach({
    fen,
    ply: currentPly,
    san: lastMove?.san || null,
    scoreCpWhite: existing ? existing.evalAfterCp : 0,
    analyzed: existing
  });

  if (existing) {
    updateEvalBar(existing.evalAfterCp);
  } else {
    debouncedSingleEval(fen);
  }
}

export async function runPwaParallelAnalysis() {
  const statusEl = document.getElementById('pwa-analysis-status');
  const progressBar = document.getElementById('pwa-progress-bar');
  const perfEl = document.getElementById('pwa-perf-badge');

  analyzedMoves = [];
  renderMoveStrip();
  renderEloCard();
  renderClassificationSummary();
  renderActiveMoveBanner(null);
  if (statusEl) {
    statusEl.dataset.running = '1';
    statusEl.textContent = `جاري تحليل النقلة 0 من ${currentMoves.length}...`;
  }
  if (progressBar) progressBar.style.width = '0%';

  const t0 = performance.now();
  console.time('PWA_Parallel_Analysis');
  await engineManager.analyzeGameParallel(timelineFens, currentMoves, 14, (prog) => {
    analyzedMoves = prog.analyzedMoves;
    const pct = prog.totalPlies > 0 ? Math.round((prog.completedPlies / prog.totalPlies) * 100) : 100;
    if (progressBar) progressBar.style.width = `${pct}%`;
    if (statusEl) {
      statusEl.textContent = prog.isFinished
        ? `اكتمل التحليل المتوازي (${prog.totalPlies} نقلة)!`
        : `جاري تحليل النقلة ${prog.completedPlies} من ${prog.totalPlies}...`;
      if (prog.isFinished) statusEl.dataset.running = '0';
    }
    if (currentPly > 0 && currentPly <= analyzedMoves.length) {
      const existing = analyzedMoves[currentPly - 1];
      updateEvalBar(existing.evalAfterCp);
      renderActiveMoveBanner(existing);
      const lastMove = currentMoves[currentPly - 1];
      updateCornerCoach({
        fen: timelineFens[currentPly],
        ply: currentPly,
        san: lastMove?.san || existing.san,
        scoreCpWhite: existing.evalAfterCp,
        analyzed: existing
      });
      renderBoardToElement(
        document.getElementById('pwa-board'),
        timelineFens[currentPly],
        lastMove,
        !prog.isFinished,
        { square: existing.to, symbol: existing.classification.symbol, color: existing.classification.color }
      );
    }
    renderMoveStrip();
    renderEloCard();
    renderClassificationSummary();
    if (prog.isFinished && perfEl) {
      const elapsed = Math.round(performance.now() - t0);
      console.timeEnd('PWA_Parallel_Analysis');
      perfEl.textContent = `${elapsed} ms • كاش: ${prog.cacheHits}/${timelineFens.length}`;
    }
  });
}

export function initPwaAnalyzer() {
  const boardEl = document.getElementById('pwa-board');
  if (!boardEl || boardEl.dataset.initialized === '1') return;
  boardEl.dataset.initialized = '1';

  document.getElementById('pwa-btn-analyze')?.addEventListener('click', runPwaParallelAnalysis);
  document.getElementById('pwa-btn-stop')?.addEventListener('click', stopPwaAnalysis);
  document.getElementById('pwa-btn-start')?.addEventListener('click', () => jumpToPly(0, false));
  document.getElementById('pwa-btn-prev')?.addEventListener('click', () => jumpToPly(currentPly - 1, true));
  document.getElementById('pwa-btn-next')?.addEventListener('click', () => jumpToPly(currentPly + 1, true));
  document.getElementById('pwa-btn-end')?.addEventListener('click', () => jumpToPly(timelineFens.length - 1, true));

  const fenQuickInput = document.getElementById('pwa-quick-fen');
  fenQuickInput?.addEventListener('input', debounce((e) => {
    const val = String(e.target.value || '').trim();
    if (val.split('/').length === 8) {
      stopPwaAnalysis();
      timelineFens = [val];
      currentMoves = [];
      analyzedMoves = [];
      renderEloCard();
      renderClassificationSummary();
      jumpToPly(0, true);
    }
  }, 180));

  document.getElementById('pwa-btn-sample')?.addEventListener('click', () => {
    stopPwaAnalysis();
    timelineFens = [START_FEN, ...SAMPLE_GAME.moves.map((m) => m.fenAfter)];
    currentMoves = SAMPLE_GAME.moves;
    analyzedMoves = [];
    if (fenQuickInput) fenQuickInput.value = '';
    renderEloCard();
    renderClassificationSummary();
    jumpToPly(0, false);
  });

  initCornerCoach();
  jumpToPly(0, true);
}
