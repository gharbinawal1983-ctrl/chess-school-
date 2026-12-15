// طبقة التخزين المحلي السريع (IndexedDB + Debounce + Board Renderer) لـ Web PWA
'use strict';

const DB_NAME = 'chess_school_pwa_v2';
const DB_VERSION = 1;
const STORE_ANALYSES = 'saved_analyses';
const STORE_EVALS = 'eval_cache';

function openDb() {
  return new Promise((resolve, reject) => {
    if (!('indexedDB' in globalThis)) {
      resolve(null);
      return;
    }
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_ANALYSES)) {
        db.createObjectStore(STORE_ANALYSES, { keyPath: 'id' });
      }
      if (!db.objectStoreNames.contains(STORE_EVALS)) {
        db.createObjectStore(STORE_EVALS, { keyPath: 'key' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => resolve(null);
  });
}

let dbPromise = null;
function getDb() {
  if (!dbPromise) dbPromise = openDb();
  return dbPromise;
}

export async function idbSaveAnalyses(items) {
  const db = await getDb();
  if (!db) return;
  try {
    const tx = db.transaction(STORE_ANALYSES, 'readwrite');
    const store = tx.objectStore(STORE_ANALYSES);
    store.clear();
    items.slice(0, 50).forEach((item, idx) => {
      store.put({ id: item.savedAt || `item_${idx}`, ...item });
    });
  } catch (_) {}
}

export async function idbReadAnalyses() {
  const db = await getDb();
  if (!db) return null;
  return new Promise((resolve) => {
    try {
      const tx = db.transaction(STORE_ANALYSES, 'readonly');
      const req = tx.objectStore(STORE_ANALYSES).getAll();
      req.onsuccess = () => resolve(Array.isArray(req.result) ? req.result : null);
      req.onerror = () => resolve(null);
    } catch (_) {
      resolve(null);
    }
  });
}

export function debounce(fn, waitMs = 150) {
  let timer = null;
  return (...args) => {
    clearTimeout(timer);
    timer = setTimeout(() => fn(...args), waitMs);
  };
}

const UNICODE_PIECES = {
  K: '♔', Q: '♕', R: '♖', B: '♗', N: '♘', P: '♙',
  k: '♚', q: '♛', r: '♜', b: '♝', n: '♞', p: '♟'
};

export function parseAlgebraicSequence(movesText) {
  // Lightweight SAN/UCI sequence builder supporting standard starting position for PWA quick analysis
  const cleaned = String(movesText || '')
    .replace(/\{[^}]*\}/g, ' ')
    .replace(/\[[^\]]*\]/g, ' ')
    .replace(/\d+\.+/g, ' ')
    .replace(/\b(1-0|0-1|1\/2-1\/2|\*)\b/g, ' ')
    .trim();
  const tokens = cleaned ? cleaned.split(/\s+/).filter(Boolean) : [];
  return tokens;
}

export function renderBoardToElement(container, fen, lastMove, skipAnimation = false, moveBadge = null) {
  if (!container) return;
  const rows = String(fen || '').split(/\s+/)[0].split('/');
  if (rows.length !== 8) return;

  const board = [];
  for (let r = 0; r < 8; r++) {
    let f = 0;
    for (const ch of rows[r]) {
      if (ch >= '1' && ch <= '8') {
        for (let k = 0; k < Number(ch); k++) {
          board.push(null);
          f++;
        }
      } else {
        board.push(ch);
        f++;
      }
    }
  }

  requestAnimationFrame(() => {
    container.style.transition = skipAnimation ? 'none' : 'transform 120ms ease';
    const frag = document.createDocumentFragment();
    for (let idx = 0; idx < 64; idx++) {
      const r = Math.floor(idx / 8);
      const f = idx % 8;
      const sqName = String.fromCharCode(97 + f) + (8 - r);
      const isLight = (r + f) % 2 === 0;
      const isHighlighted = lastMove && (lastMove.from === sqName || lastMove.to === sqName);
      const cell = document.createElement('div');
      cell.className = 'pwa-sq';
      cell.style.background = isHighlighted
        ? (isLight ? '#f5f682' : '#baca44')
        : (isLight ? '#eeeed2' : '#769656');
      const p = board[idx];
      if (p) {
        const span = document.createElement('span');
        span.textContent = UNICODE_PIECES[p] || p;
        span.style.color = p === p.toUpperCase() ? '#ffffff' : '#1b1d1c';
        span.style.textShadow = p === p.toUpperCase() ? '0 1px 2px rgba(0,0,0,.65)' : 'none';
        cell.appendChild(span);
      }

      if (moveBadge && moveBadge.square === sqName && moveBadge.symbol) {
        const badge = document.createElement('span');
        badge.className = 'pwa-sq-badge' + (skipAnimation ? '' : ' pop');
        badge.textContent = moveBadge.symbol;
        badge.style.background = moveBadge.color || '#81B64C';
        cell.appendChild(badge);

        if (!skipAnimation && (moveBadge.symbol === '!!' || moveBadge.symbol === '!')) {
          const colors = [moveBadge.color || '#1BACA6', '#FFD54F', '#ffffff'];
          for (let i = 0; i < 8; i++) {
            const sp = document.createElement('span');
            sp.className = 'pwa-sparkle';
            const angle = (Math.PI * 2 * i) / 8;
            const dist = i % 2 === 0 ? 22 : 15;
            sp.style.setProperty('--dx', `${Math.round(Math.cos(angle) * dist)}px`);
            sp.style.setProperty('--dy', `${Math.round(Math.sin(angle) * dist)}px`);
            sp.style.background = colors[i % colors.length];
            cell.appendChild(sp);
          }
        }
      }

      frag.appendChild(cell);
    }
    container.replaceChildren(frag);
  });
}
