// Chess Worker: محرك تقييم وبحث خفيف يعمل في خيط منفصل دون حجب الواجهة
'use strict';

const PIECE_VALUES = { p: 100, n: 320, b: 330, r: 500, q: 900, k: 20000 };
const PAWN_PST = [
   0,  0,  0,  0,  0,  0,  0,  0,
  50, 50, 50, 50, 50, 50, 50, 50,
  10, 10, 20, 30, 30, 20, 10, 10,
   5,  5, 10, 25, 25, 10,  5,  5,
   0,  0,  0, 20, 20,  0,  0,  0,
   5, -5,-10,  0,  0,-10, -5,  5,
   5, 10, 10,-20,-20, 10, 10,  5,
   0,  0,  0,  0,  0,  0,  0,  0
];
const KNIGHT_PST = [
  -50,-40,-30,-30,-30,-30,-40,-50,
  -40,-20,  0,  0,  0,  0,-20,-40,
  -30,  0, 10, 15, 15, 10,  0,-30,
  -30,  5, 15, 20, 20, 15,  5,-30,
  -30,  0, 15, 20, 20, 15,  0,-30,
  -30,  5, 10, 15, 15, 10,  5,-30,
  -40,-20,  0,  5,  5,  0,-20,-40,
  -50,-40,-30,-30,-30,-30,-40,-50
];
const CENTRAL_PST = [
  -20,-10,-10,-10,-10,-10,-10,-20,
  -10,  0,  0,  0,  0,  0,  0,-10,
  -10,  0,  5, 10, 10,  5,  0,-10,
  -10,  5,  5, 10, 10,  5,  5,-10,
  -10,  0, 10, 10, 10, 10,  0,-10,
  -10, 10, 10, 10, 10, 10, 10,-10,
  -10,  5,  0,  0,  0,  0,  5,-10,
  -20,-10,-10,-10,-10,-10,-10,-20
];

function parseFen(fen) {
  const parts = String(fen || '').trim().split(/\s+/);
  const rows = (parts[0] || '').split('/');
  if (rows.length !== 8) return null;
  const board = new Array(64).fill(null);
  for (let r = 0; r < 8; r++) {
    let f = 0;
    for (const ch of rows[r]) {
      if (ch >= '1' && ch <= '8') {
        f += Number(ch);
      } else {
        if (f > 7) return null;
        board[r * 8 + f] = ch;
        f++;
      }
    }
    if (f !== 8) return null;
  }
  return {
    board,
    turn: parts[1] === 'b' ? 'b' : 'w',
    castling: parts[2] || '-',
    ep: parts[3] || '-'
  };
}

function isWhitePiece(ch) {
  return ch && ch >= 'A' && ch <= 'Z';
}

function pieceColor(ch) {
  if (!ch) return null;
  return isWhitePiece(ch) ? 'w' : 'b';
}

function sqName(idx) {
  const f = idx % 8;
  const r = 8 - Math.floor(idx / 8);
  return String.fromCharCode(97 + f) + r;
}

function isSquareAttacked(board, sq, byColor) {
  const r = Math.floor(sq / 8);
  const f = sq % 8;
  // Pawns
  const pawnChar = byColor === 'w' ? 'P' : 'p';
  const pawnDir = byColor === 'w' ? 1 : -1;
  const pr = r + pawnDir;
  if (pr >= 0 && pr < 8) {
    if (f - 1 >= 0 && board[pr * 8 + f - 1] === pawnChar) return true;
    if (f + 1 < 8 && board[pr * 8 + f + 1] === pawnChar) return true;
  }
  // Knights
  const knightChar = byColor === 'w' ? 'N' : 'n';
  const kOff = [[-2,-1],[-2,1],[-1,-2],[-1,2],[1,-2],[1,2],[2,-1],[2,1]];
  for (const [dr, dc] of kOff) {
    const nr = r + dr, nf = f + dc;
    if (nr >= 0 && nr < 8 && nf >= 0 && nf < 8 && board[nr * 8 + nf] === knightChar) return true;
  }
  // King
  const kingChar = byColor === 'w' ? 'K' : 'k';
  for (let dr = -1; dr <= 1; dr++) {
    for (let dc = -1; dc <= 1; dc++) {
      if (dr === 0 && dc === 0) continue;
      const nr = r + dr, nf = f + dc;
      if (nr >= 0 && nr < 8 && nf >= 0 && nf < 8 && board[nr * 8 + nf] === kingChar) return true;
    }
  }
  // Rooks / Queens (orthogonal)
  const rq1 = byColor === 'w' ? 'R' : 'r';
  const rq2 = byColor === 'w' ? 'Q' : 'q';
  for (const [dr, dc] of [[-1,0],[1,0],[0,-1],[0,1]]) {
    let nr = r + dr, nf = f + dc;
    while (nr >= 0 && nr < 8 && nf >= 0 && nf < 8) {
      const p = board[nr * 8 + nf];
      if (p) {
        if (p === rq1 || p === rq2) return true;
        break;
      }
      nr += dr; nf += dc;
    }
  }
  // Bishops / Queens (diagonal)
  const bq1 = byColor === 'w' ? 'B' : 'b';
  for (const [dr, dc] of [[-1,-1],[-1,1],[1,-1],[1,1]]) {
    let nr = r + dr, nf = f + dc;
    while (nr >= 0 && nr < 8 && nf >= 0 && nf < 8) {
      const p = board[nr * 8 + nf];
      if (p) {
        if (p === bq1 || p === rq2) return true;
        break;
      }
      nr += dr; nf += dc;
    }
  }
  return false;
}

function inCheck(board, color) {
  const kChar = color === 'w' ? 'K' : 'k';
  const idx = board.indexOf(kChar);
  if (idx < 0) return false;
  return isSquareAttacked(board, idx, color === 'w' ? 'b' : 'w');
}

function generatePseudoMoves(state) {
  const { board, turn } = state;
  const moves = [];
  const enemy = turn === 'w' ? 'b' : 'w';
  for (let idx = 0; idx < 64; idx++) {
    const p = board[idx];
    if (!p || pieceColor(p) !== turn) continue;
    const type = p.toLowerCase();
    const r = Math.floor(idx / 8);
    const f = idx % 8;

    if (type === 'p') {
      const dir = turn === 'w' ? -1 : 1;
      const startRank = turn === 'w' ? 6 : 1;
      const promoRank = turn === 'w' ? 0 : 7;
      const nr = r + dir;
      if (nr >= 0 && nr < 8) {
        const fwd = nr * 8 + f;
        if (!board[fwd]) {
          if (nr === promoRank) {
            moves.push({ from: idx, to: fwd, promo: 'q' });
          } else {
            moves.push({ from: idx, to: fwd });
            if (r === startRank) {
              const fwd2 = (nr + dir) * 8 + f;
              if (!board[fwd2]) moves.push({ from: idx, to: fwd2 });
            }
          }
        }
        for (const dc of [-1, 1]) {
          const nf = f + dc;
          if (nf >= 0 && nf < 8) {
            const cap = nr * 8 + nf;
            const target = board[cap];
            if (target && pieceColor(target) === enemy) {
              moves.push({ from: idx, to: cap, cap: target, promo: nr === promoRank ? 'q' : null });
            }
          }
        }
      }
    } else if (type === 'n') {
      for (const [dr, dc] of [[-2,-1],[-2,1],[-1,-2],[-1,2],[1,-2],[1,2],[2,-1],[2,1]]) {
        const nr = r + dr, nf = f + dc;
        if (nr < 0 || nr > 7 || nf < 0 || nf > 7) continue;
        const to = nr * 8 + nf;
        const target = board[to];
        if (!target || pieceColor(target) === enemy) {
          moves.push({ from: idx, to, cap: target });
        }
      }
    } else if (type === 'k') {
      for (let dr = -1; dr <= 1; dr++) {
        for (let dc = -1; dc <= 1; dc++) {
          if (dr === 0 && dc === 0) continue;
          const nr = r + dr, nf = f + dc;
          if (nr < 0 || nr > 7 || nf < 0 || nf > 7) continue;
          const to = nr * 8 + nf;
          const target = board[to];
          if (!target || pieceColor(target) === enemy) {
            moves.push({ from: idx, to, cap: target });
          }
        }
      }
    } else {
      const dirs = type === 'r'
        ? [[-1,0],[1,0],[0,-1],[0,1]]
        : type === 'b'
          ? [[-1,-1],[-1,1],[1,-1],[1,1]]
          : [[-1,0],[1,0],[0,-1],[0,1],[-1,-1],[-1,1],[1,-1],[1,1]];
      for (const [dr, dc] of dirs) {
        let nr = r + dr, nf = f + dc;
        while (nr >= 0 && nr < 8 && nf >= 0 && nf < 8) {
          const to = nr * 8 + nf;
          const target = board[to];
          if (!target) {
            moves.push({ from: idx, to });
          } else {
            if (pieceColor(target) === enemy) moves.push({ from: idx, to, cap: target });
            break;
          }
          nr += dr; nf += dc;
        }
      }
    }
  }
  return moves;
}

function applyMoveMut(state, m) {
  const b = state.board.slice();
  let piece = b[m.from];
  b[m.from] = null;
  if (m.promo) {
    piece = state.turn === 'w' ? m.promo.toUpperCase() : m.promo.toLowerCase();
  }
  b[m.to] = piece;
  return { board: b, turn: state.turn === 'w' ? 'b' : 'w' };
}

function generateLegalMoves(state) {
  const pseudo = generatePseudoMoves(state);
  const legal = [];
  for (const m of pseudo) {
    const next = applyMoveMut(state, m);
    if (!inCheck(next.board, state.turn)) {
      legal.push(m);
    }
  }
  // MVV-LVA ordering
  legal.sort((a, b) => {
    const sa = (a.cap ? (PIECE_VALUES[a.cap.toLowerCase()] || 100) * 10 : 0) + (a.promo ? 8000 : 0);
    const sb = (b.cap ? (PIECE_VALUES[b.cap.toLowerCase()] || 100) * 10 : 0) + (b.promo ? 8000 : 0);
    return sb - sa;
  });
  return legal;
}

function evaluateStatic(state) {
  let w = 0, b = 0;
  for (let i = 0; i < 64; i++) {
    const p = state.board[i];
    if (!p) continue;
    const isW = isWhitePiece(p);
    const t = p.toLowerCase();
    const r = Math.floor(i / 8);
    const f = i % 8;
    const pstIdx = isW ? r * 8 + f : (7 - r) * 8 + f;
    let pos = 0;
    if (t === 'p') pos = PAWN_PST[pstIdx];
    else if (t === 'n') pos = KNIGHT_PST[pstIdx];
    else if (t === 'b' || t === 'q') pos = CENTRAL_PST[pstIdx];
    const total = (PIECE_VALUES[t] || 0) + pos;
    if (isW) w += total; else b += total;
  }
  const diff = w - b;
  return state.turn === 'w' ? diff : -diff;
}

function alphaBeta(state, depth, alpha, beta, deadline) {
  if (depth <= 0 || Date.now() > deadline) {
    return evaluateStatic(state);
  }
  const legal = generateLegalMoves(state);
  if (legal.length === 0) {
    return inCheck(state.board, state.turn) ? -29000 + (4 - depth) : 0;
  }
  let best = -50000;
  for (const m of legal) {
    const next = applyMoveMut(state, m);
    const score = -alphaBeta(next, depth - 1, -beta, -alpha, deadline);
    if (score > best) best = score;
    if (score > alpha) alpha = score;
    if (alpha >= beta) break;
  }
  return best;
}

function evaluateFenPosition(fen, depth = 3, timeLimitMs = 260, multiPv = 2) {
  const state = parseFen(fen);
  if (!state) {
    return {
      fen,
      scoreCpWhite: 0,
      bestMoveUci: null,
      secondBestScoreCpWhite: null,
      secondBestMoveUci: null,
      isMate: false,
      mateInMoves: null,
      depthReached: 0
    };
  }
  const legal = generateLegalMoves(state);
  if (legal.length === 0) {
    const check = inCheck(state.board, state.turn);
    const cp = check ? (state.turn === 'w' ? -30000 : 30000) : 0;
    return {
      fen,
      scoreCpWhite: cp,
      bestMoveUci: null,
      secondBestScoreCpWhite: null,
      secondBestMoveUci: null,
      isMate: check,
      mateInMoves: check ? 0 : null,
      depthReached: 0
    };
  }
  const searchDepth = Math.min(3, Math.max(1, depth <= 12 ? 2 : 3));
  const deadline = Date.now() + timeLimitMs;
  const candidates = [];
  for (const m of legal) {
    const next = applyMoveMut(state, m);
    const s = -alphaBeta(next, searchDepth - 1, -50000, 50000, deadline);
    candidates.push({ move: m, score: s });
    if (Date.now() > deadline && candidates.length >= multiPv) break;
  }
  candidates.sort((a, b) => b.score - a.score);
  const top1 = candidates[0];
  const top2 = candidates.length > 1 ? candidates[1] : null;
  const toWhiteCp = (s) => (state.turn === 'w' ? s : -s);
  const scoreCpWhite = toWhiteCp(top1.score);
  const secondBestScoreCpWhite = top2 ? toWhiteCp(top2.score) : null;
  const isMate = Math.abs(scoreCpWhite) > 28000;
  const toUci = (m) => (m ? `${sqName(m.from)}${sqName(m.to)}${m.promo || ''}` : null);

  return {
    fen,
    scoreCpWhite,
    bestMoveUci: toUci(top1.move),
    secondBestScoreCpWhite,
    secondBestMoveUci: top2 ? toUci(top2.move) : null,
    isMate,
    mateInMoves: isMate ? (scoreCpWhite > 0 ? 1 : -1) : null,
    depthReached: searchDepth
  };
}

let cancelled = false;

self.onmessage = (event) => {
  const { type, id, fens, depth, timeLimitMs } = event.data || {};
  if (type === 'stop') {
    cancelled = true;
    return;
  }
  if (type === 'analyzeChunk') {
    cancelled = false;
    const results = [];
    for (const item of fens || []) {
      if (cancelled) break;
      results.push({
        index: item.index,
        eval: evaluateFenPosition(item.fen, depth || 14, timeLimitMs || 240)
      });
    }
    self.postMessage({ type: 'chunkDone', id, cancelled, results });
  } else if (type === 'evalSingle') {
    cancelled = false;
    const evalResult = evaluateFenPosition(event.data.fen, depth || 14, timeLimitMs || 240);
    self.postMessage({ type: 'singleDone', id, eval: evalResult });
  }
};
