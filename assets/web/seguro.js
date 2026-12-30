// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
/* Lo único que el TV entrega sin cifrar cuando https está activado: si este equipo ya confía en su
   certificado, salta a la página segura; si no, dice cómo instalarlo. */
'use strict';

const LENGUA = TEXTOS[(navigator.language || '').slice(0, 2)] ? navigator.language.slice(0, 2) : 'es';
const t = k => TEXTOS[LENGUA][k];
const DESTINO = 'https://' + location.hostname + ':9995/';
const PASOS = (() => {
  const u = navigator.userAgent;
  if (/iPhone|iPad|iPod/.test(u) || (/Macintosh/.test(u) && navigator.maxTouchPoints > 1)) return ['cs_i1', 'cs_i2', 'cs_i3'];
  if (/Android/.test(u)) return /Firefox/.test(u) ? ['cs_a1', 'cs_a2', 'cs_f3'] : ['cs_a1', 'cs_a2'];
  return ['cs_a1', 'cs_p2'];
})();

function nodo(tag, clase, texto, attr) {
  const e = document.createElement(tag);
  if (clase) e.className = clase;
  if (texto) e.textContent = texto;
  for (const [k, v] of Object.entries(attr || {})) e.setAttribute(k, v);
  return e;
}

// El código del QR va tras la almohadilla: el navegador no lo envía, y aquí se le pasa a la otra.
const entrar = () => location.replace(DESTINO + location.hash);

/** Con el certificado instalado la respuesta llega; sin él, el navegador corta antes. */
async function confia() {
  const c = new AbortController(), reloj = setTimeout(() => c.abort(), 6000);
  try {
    await fetch(DESTINO + 'api/hola', {mode: 'no-cors', cache: 'no-store', signal: c.signal});
    return true;
  } catch (e) { return false; } finally { clearTimeout(reloj); }
}

function mostrar() {
  const lista = nodo('ol', 'pasos'), caja = nodo('section', 'tarjeta'), huella = nodo('section', 'tarjeta');
  PASOS.forEach(k => lista.append(nodo('li', '', t(k))));
  const abrir = nodo('button', 'boton fuerte', t('cs_abrir'), {type: 'button'});
  abrir.addEventListener('click', entrar);
  caja.append(nodo('h2', '', t('cs_una')), nodo('a', 'boton', t('cs_bajar'), {href: 'tv-timer.crt', download: 'tv-timer.crt'}), lista, abrir, nodo('p', 'chico', t('cs_sin')));
  huella.append(nodo('h2', '', t('cs_huella')), nodo('p', '', t('cs_huella_d')));
  document.getElementById('seguro').replaceChildren(nodo('h1', '', t('cs_t')), nodo('p', '', t('cs_d')), caja, huella);
}

document.documentElement.lang = LENGUA;
document.getElementById('seguro').append(nodo('p', '', t('cs_mira'), {role: 'status'}));
confia().then(si => { if (si) entrar(); else mostrar(); });
// Al volver de los ajustes del celular, se mira otra vez.
document.addEventListener('visibilitychange', async () => { if (!document.hidden && await confia()) entrar(); });
