// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
/* Poner el control web en el celular. El iPhone la instala siempre; Chrome y Firefox en Android,
   solo si se entra con https, y sin él dejan un acceso directo. */
'use strict';

const NAVEGADOR = (() => {
  const u = navigator.userAgent;
  if (/iPhone|iPad|iPod/.test(u) || (/Macintosh/.test(u) && navigator.maxTouchPoints > 1)) return 'iphone';
  if (/Android/.test(u)) return /Firefox/.test(u) ? 'firefox' : 'chrome';
  return 'pc';
})();
const comoApp = () => navigator.standalone === true || matchMedia('(display-mode: standalone)').matches;

// Chrome avisa que se puede instalar: se guarda para ofrecerlo con un botón, no de golpe.
let instalador = null;
window.addEventListener('beforeinstallprompt', e => { e.preventDefault(); instalador = e; if (pestana === 'ayuda') redibujarInstalar(); });
window.addEventListener('appinstalled', () => { instalador = null; avisar(t('pw_hecho')); redibujarInstalar(); });
if (window.isSecureContext && 'serviceWorker' in navigator) navigator.serviceWorker.register('sw.js').catch(() => {});

function grupoInstalar() {
  const pasos = l => el('ol.pasos', {}, l.map(k => el('li', {}, t(k))));
  const dentro = [];
  if (comoApp()) dentro.push(el('p', {}, t('pw_ya')));
  else if (instalador) {
    dentro.push(el('p.chico', {}, t('pw_d')), el('button.boton.fuerte', {onclick: async () => { const i = instalador; instalador = null; await i.prompt(); redibujarInstalar(); }}, t('pw_boton')));
  } else if (NAVEGADOR === 'iphone') dentro.push(el('p.chico', {}, t('pw_d')), pasos(['pw_i1', 'pw_i2', 'pw_i3']));
  else if (NAVEGADOR === 'pc') dentro.push(el('p.chico', {}, t('pw_pc')), el('p', {}, el('b.direccion', {}, location.host)));
  else {
    const seguro = window.isSecureContext;
    dentro.push(el('p.chico', {}, t(seguro ? 'pw_d' : 'pw_acceso')), pasos(['pw_a1', NAVEGADOR === 'firefox' ? 'pw_f2' : 'pw_a2', seguro ? 'pw_a3' : 'pw_a3_acceso']));
    if (!seguro) dentro.push(el('p.chico', {}, t('pw_https'), ' ', enlace(guia('control-web.md'), t('pw_guia'))));
  }
  // El acceso guarda la dirección con la que se crea: mejor la que no cambia.
  if (!comoApp() && NAVEGADOR === 'iphone' && !porNombre()) dentro.push(el('p.chico', {}, t('pw_fija')), el('button.boton', {onclick: pasar}, t('abrir_fija')));
  return el('section.tarjeta.instalar', {id: 'instalar'}, el('h2', {}, t('pw_t')), dentro);
}

function redibujarInstalar() {
  const g = document.getElementById('instalar');
  if (g) g.replaceWith(grupoInstalar());
}

// La sugerencia sale una vez en el celular, hasta que se cierre.
const sugerencia = {
  toca() {
    try { return NAVEGADOR !== 'pc' && !comoApp() && !localStorage.getItem('sinSugerencia'); } catch (e) { return false; }
  },
  nota() {
    const cerrar = () => { try { localStorage.setItem('sinSugerencia', '1'); } catch (e) { /* sin permiso para guardar */ } };
    return el('p.nota', {}, el('b', {}, t('pw_t')), ' ', el('button.enlace', {onclick: () => { cerrar(); ir('ayuda'); }}, t('pw_como')), ' ', el('button.enlace', {onclick: ev => { cerrar(); ev.currentTarget.closest('.nota').remove(); }}, t('pw_no')));
  }
};
