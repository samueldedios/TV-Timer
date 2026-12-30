// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
/* Instalada como app, abre al momento aunque el TV esté apagado. Solo funciona con https.
   Siempre se pide primero al TV: la copia se usa solo si no responde, así nunca queda una versión
   vieja. Lo de /api/ no se guarda jamás. */
const CAJA = 'tvtimer';
const PAGINA = ['/', '/app.css', '/cifrado.js', '/textos.js', '/caras.js', '/personajes.js', '/informe.js', '/configuracion.js', '/ayuda.js', '/remoto.js', '/instalar.js', '/app.js', '/icono.png', '/favicon-azul.svg'];

self.addEventListener('install', e => e.waitUntil(caches.open(CAJA).then(c => c.addAll(PAGINA)).then(() => self.skipWaiting())));
self.addEventListener('activate', e => e.waitUntil(self.clients.claim()));
self.addEventListener('fetch', e => {
  const u = new URL(e.request.url);
  if (e.request.method !== 'GET' || u.origin !== location.origin || u.pathname.startsWith('/api/')) return;
  e.respondWith(fetch(e.request).then(async r => {
    if (r.ok) await (await caches.open(CAJA)).put(u.pathname, r.clone());
    return r;
  }).catch(async () => await caches.match(u.pathname) || Response.error()));
});
