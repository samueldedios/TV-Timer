// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// Control remoto: los botones de un control de TV, en la sección TV. Se dibuja una vez y después
// solo cambia lo de arriba, para que un botón no desaparezca bajo el dedo.
'use strict';

const REPETIR = {tras: 450, cada: 160};
let cola = Promise.resolve(), porMandar = 0;

/** Manda un botón al TV, de a uno y en orden. Con más de tres en espera, los demás no cuentan. */
function pulsar(tecla) {
  if (porMandar > 3) return cola;
  porMandar++;
  if (navigator.vibrate) navigator.vibrate(12);
  cola = cola.then(() => pedir('tecla', {tecla})).catch(e => { if (e.clave !== 'sesion') avisar(mensaje(e)); }).finally(() => { porMandar--; });
  return cola;
}

/** repite: al mantenerlo pulsado se manda otra vez, como en un control de verdad. */
function boton(tecla, trazo, repite, nombre) {
  let espera, repetido = false;
  const suelta = () => clearTimeout(espera);
  const sigue = async () => { repetido = true; await pulsar(tecla); espera = setTimeout(sigue, REPETIR.cada); };
  return el('button.tecla.' + tecla, {
    'aria-label': t('ct_' + tecla), title: t('ct_' + tecla),
    // El clic cubre también el teclado y los lectores de pantalla.
    onclick: () => { if (!repetido) pulsar(tecla); repetido = false; },
    onpointerdown: repite && (ev => { repetido = false; suelta(); if (!ev.button) espera = setTimeout(sigue, REPETIR.tras); }),
    onpointerup: suelta, onpointerleave: suelta, onpointercancel: suelta,
    oncontextmenu: ev => ev.preventDefault(),
  }, trazo ? icono(trazo) : t('ct_ok'), nombre && el('small', {}, t('cn_' + tecla)));
}

/** Botón de encendido: rojo si el TV está prendido; si no, lo prende. */
function botonEncendido(clase, seguro) {
  const si = estado.enUso, dice = t(si ? 'apagar' : 'encender');
  return el('button.' + clase, {'aria-label': dice, onclick: async ev => {
    if (si && seguro) return confirmar(dice, t('apagar_d'), apagar);
    const b = ev.currentTarget;
    b.disabled = true;
    try { await (si ? apagar() : encender()); } catch (e) { if (e.clave !== 'sesion') avisar(mensaje(e)); }
    b.disabled = false;
  }}, icono('apagar'), seguro && conNota(si ? 'apagar' : 'encender', si ? 'qb_apagar' : 'qb_encender'));
}

async function encender() {
  avisar(t('encendiendo'));
  await pedir('encender', {});
  avisar(t('h_encendido'));
  await refrescar();
  return true;
}

function pintarRemoto(v) {
  let r = v.querySelector('.remoto');
  if (!r) {
    r = el('section.tarjeta.remoto', {'aria-label': t('ct_titulo')},
      el('div.entre', {}, el('button.enlace', {onclick: () => ir('tv')}, '‹ ' + t('tv')), el('p.dice', {'aria-live': 'polite'}), el('span.prende')),
      el('div.cruz', {role: 'group', 'aria-label': t('ct_flechas')}, boton('arriba', 'arriba', true), boton('izquierda', 'izquierda', true), boton('ok'), boton('derecha', 'derecha', true), boton('abajo', 'abajo', true)),
      el('div.tres', {}, boton('atras', 'atras', false, true), boton('inicio', 'casa', false, true), boton('menu', 'lineas', false, true)),
      el('div.volumen', {role: 'group', 'aria-label': t('ct_volumen')}, boton('bajar', 'menos', true, true), boton('silencio', 'mudo', false, true), boton('subir', 'mas', true, true), boton('reproducir', 'reproducir', false, true)),
      el('button.tecla.abre-app', {'aria-label': t('ct_abrir'), onclick: ev => ordenar({que: 'abrirTvTimer'}, t('ct_abierta'), ev.currentTarget)}, figura(), t('ct_abrir')),
      el('p.chico.alcance'));
    v.replaceChildren(el('section.lado'), r);
  }
  const s = estado, vivo = s.enUso && s.bloqueo === 'ninguno' && s.vivo === 'si' && enVivo.img && !enVivo.falla;
  v.firstChild.replaceChildren(...(vivo ? [el('div.tele', {}, el('div.vidrio.abre', {}, enVivo.img, el('span.directo', {}, t('en_vivo'))))] : []));
  r.querySelector('.prende').replaceChildren(botonEncendido('tecla.poder' + (s.enUso ? '.rojo' : '')));
  r.querySelector('.dice').textContent = !s.enUso ? t('apagado') : s.bloqueo !== 'ninguno' ? t('bloqueado') : s.app ? t('viendo', s.nombre) : t('inicio_tv');
  r.querySelector('.alcance').textContent = s.mandaTodo ? '' : t('ct_alcance');
  for (const b of r.querySelectorAll('.tecla:not(.poder)')) b.disabled = !s.enUso;
  seguirEnVivo();
}

// En la PC, las flechas y Enter del teclado también manejan el TV.
const TECLADO = {ArrowUp: 'arriba', ArrowDown: 'abajo', ArrowLeft: 'izquierda', ArrowRight: 'derecha', Enter: 'ok', Backspace: 'atras', Escape: 'atras'};
document.addEventListener('keydown', ev => {
  const k = TECLADO[ev.key];
  if (!k || !enRemoto() || !estado.enUso || document.querySelector('dialog[open]')) return;
  // Enter sobre un botón ya enfocado es ese botón.
  if (ev.key === 'Enter' && document.activeElement.tagName === 'BUTTON') return;
  ev.preventDefault();
  pulsar(k);
});
const enRemoto = () => estado && location.hash === '#tv/control' && !!document.querySelector('.remoto');
