// Service Worker v2 لتطبيق الويب التقدمي (PWA) — مدرسة الشطرنج
// يخزّن واجهة التطبيق وعمّال المحرك (Workers) والتحليلات للعمل دون اتصال مع تحديث خلفي سريع

const STATIC_CACHE = 'chess-school-static-v4';
const ANALYSES_CACHE = 'chess-school-saved-analyses-v2';

const APP_SHELL_FILES = [
  './',
  './index.html',
  './manifest.webmanifest',
  './js/storageCache.js',
  './js/cornerCoach.js',
  './js/pwaAnalyzer.js',
  './workers/engineManager.js',
  './workers/chessWorker.js'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(STATIC_CACHE).then((cache) => cache.addAll(APP_SHELL_FILES))
  );
  self.skipWaiting();
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(
        keys
          .filter((key) => key !== STATIC_CACHE && key !== ANALYSES_CACHE)
          .map((key) => caches.delete(key))
      )
    )
  );
  self.clients.claim();
});

self.addEventListener('fetch', (event) => {
  const req = event.request;
  const url = new URL(req.url);

  if (url.pathname.endsWith('/api/saved-analyses') && req.method === 'GET') {
    event.respondWith(
      caches.open(ANALYSES_CACHE).then(async (cache) => {
        const cached = await cache.match('./saved-analyses.json');
        return cached || new Response('[]', { headers: { 'Content-Type': 'application/json' } });
      })
    );
    return;
  }

  if (req.method !== 'GET') return;

  // Stale-While-Revalidate لواجهة التطبيق وملفات المحرك لضمان سرعة التشغيل الفوري
  event.respondWith(
    caches.match(req).then((cached) => {
      const networkFetch = fetch(req)
        .then((res) => {
          if (res && res.ok && url.origin === self.location.origin) {
            const copy = res.clone();
            caches.open(STATIC_CACHE).then((cache) => cache.put(req, copy));
          }
          return res;
        })
        .catch(() => cached);
      return cached || networkFetch;
    })
  );
});

self.addEventListener('message', (event) => {
  if (event.data?.type === 'CACHE_SAVED_ANALYSES') {
    const payload = JSON.stringify(event.data.analyses || []);
    caches.open(ANALYSES_CACHE).then((cache) => {
      cache.put(
        './saved-analyses.json',
        new Response(payload, { headers: { 'Content-Type': 'application/json' } })
      );
    });
  }
});
