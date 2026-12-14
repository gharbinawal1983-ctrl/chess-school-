// محرك التنويعات المشترك (Chess960، ملك التل، ثلاث كشات، Antichess) — مدرسة الشطرنج
const { Chess } = require('chess.js');

function scharnaglRank(positionNumber) {
  let n = ((Number(positionNumber) % 960) + 960) % 960;
  const rank = Array(8).fill('');
  const light = [1, 3, 5, 7];
  const dark = [0, 2, 4, 6];
  rank[light[n % 4]] = 'b';
  n = Math.floor(n / 4);
  rank[dark[n % 4]] = 'b';
  n = Math.floor(n / 4);

  const emptyIndices = () => rank.map((c, idx) => (c ? -1 : idx)).filter((idx) => idx >= 0);
  rank[emptyIndices()[n % 6]] = 'q';
  n = Math.floor(n / 6);

  const knightPairs = [
    [0, 1], [0, 2], [0, 3], [0, 4], [1, 2],
    [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]
  ];
  const [k1, k2] = knightPairs[n % 10];
  const e2 = emptyIndices();
  rank[e2[k1]] = 'n';
  rank[e2[k2]] = 'n';

  const e3 = emptyIndices();
  rank[e3[0]] = 'r';
  rank[e3[1]] = 'k';
  rank[e3[2]] = 'r';
  return rank.join('');
}

function generateChess960Fen(positionId) {
  const id = typeof positionId === 'number' ? positionId : Math.floor(Math.random() * 960);
  const black = scharnaglRank(id);
  const white = black.toUpperCase();
  return {
    id,
    fen: `${black}/pppppppp/8/8/8/8/PPPPPPPP/${white} w KQkq - 0 1`
  };
}

function checkVariantOutcome(fen, variant, checksBySide = { w: 0, b: 0 }) {
  const chess = new Chess(fen);
  const board = chess.board();

  if (variant === 'koth') {
    const center = new Set(['d4', 'e4', 'd5', 'e5']);
    for (const row of board) {
      for (const sq of row) {
        if (sq && sq.type === 'k' && center.has(sq.square)) {
          return { finished: true, winner: sq.color, reason: 'King reached the hill' };
        }
      }
    }
  }

  if (variant === 'three_check') {
    if (checksBySide.w >= 3) return { finished: true, winner: 'w', reason: '3 checks delivered' };
    if (checksBySide.b >= 3) return { finished: true, winner: 'b', reason: '3 checks delivered' };
  }

  if (variant === 'antichess') {
    let whiteCount = 0;
    let blackCount = 0;
    for (const row of board) {
      for (const sq of row) {
        if (!sq) continue;
        if (sq.color === 'w') whiteCount += 1;
        else blackCount += 1;
      }
    }
    if (whiteCount === 0) return { finished: true, winner: 'w', reason: 'All white pieces lost' };
    if (blackCount === 0) return { finished: true, winner: 'b', reason: 'All black pieces lost' };
  }

  return { finished: false, winner: null, reason: null };
}

module.exports = {
  generateChess960Fen,
  checkVariantOutcome
};
