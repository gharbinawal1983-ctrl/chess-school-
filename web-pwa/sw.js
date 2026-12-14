// Service Worker لتطبيق الويب التقدمي (PWA) — مدرسة الشطرنج
// يدعم التثبيت والعمل دون اتصال مع حفظ التحليلات المثبتة محليًا

const STATIC_CACHE = 'chess-school-static-v1';
const ANALYSES_CACHE = 'chess-school-saved-analyses-v1';

const APP_SHELL_FILES = [
  './',
  './index.html',
  './manifest.webmanifest'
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

  // مسار افتراضي محلي لقراءة/تخزين التحليلات المحفوظة دون اتصال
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

  // استراتيجية Cache-First لواجهة التطبيق مع تحديث في الخلفية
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

// استقبال التحليلات المثبتة من الصفحة لحفظها في الكاش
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
