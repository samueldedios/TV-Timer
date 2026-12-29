// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// El gato y la osita de cada hijo, igual que en el TV, y la ventana para agregarlos o cambiarlos.
'use strict';

const NINO = 0;

const partesColor = n => [16, 8, 0].map(b => n >> b & 255);
/** De un color a otro; f va de 0 a 1. */
const mezclar = (a, b, f) => '#' + partesColor(a).map((x, i) => Math.round(x + (partesColor(b)[i] - x) * f).toString(16).padStart(2, '0')).join('');

/** El personaje en su círculo. mira: 1 a la derecha, -1 a la izquierda. turno: 1 si contesta. */
function cara(h, mira = 1, turno = 0) {
  const {hombro: [x, y], partes} = CARAS[h.quien === NINO ? 'gato' : 'osita'];
  const color = aj.colores[h.color], tono = c => c === 'A' ? mezclar(color, color, 0) : c === 'B' ? mezclar(color, 0, .25) : c || 'none';
  const cuerpo = partes.map(([d, relleno, trazo, grosor, opacidad, brazo]) => {
    const p = dibujo('path', {d, fill: tono(relleno), stroke: tono(trazo), 'stroke-width': grosor, opacity: opacidad});
    if (!brazo) return p;
    p.setAttribute('transform', `translate(${-x} ${-y})`);
    return dibujo('g', {transform: `translate(${x} ${y})`}, dibujo('g', {class: turno ? 'saluda contesta' : 'saluda'}, p));
  });
  const recorte = 'c' + ++cara.cuenta;
  return dibujo('svg', {viewBox: '0 0 200 200', class: 'cara', 'aria-hidden': 'true'},
    dibujo('clipPath', {id: recorte}, dibujo('path', {d: 'M0 0H200V108A92 92 0 0 1 8 108H0Z'})),
    dibujo('circle', {cx: 100, cy: 108, r: 91, fill: mezclar(color, 0x10212E, .48)}),
    dibujo('g', {'clip-path': `url(#${recorte})`}, dibujo('g', {transform: mira < 0 ? 'translate(200 0) scale(-1 1)' : ''}, ...cuerpo)));
}
cara.cuenta = 0;

/** De dos en dos, frente a frente; igual que Ingreso.mira. */
const haciaDonde = (i, n) => i % 2 === 0 && (i < n - 1 || n < 2) ? 1 : -1;

/** Una tarjeta por hijo y otra para agregar. */
function listaHijos(alCambiar) {
  const l = aj.hijos;
  return el('div.hijos', {},
    l.map((h, i) => el('button.hijo', {'aria-label': t('in_cambiar', h.nombre), onclick: () => editarHijo(i, h, alCambiar)}, cara(h, haciaDonde(i, l.length), i % 2), el('b', {}, h.nombre))),
    l.length < 4 && el('button.hijo.nuevo', {onclick: () => editarHijo(l.length, {nombre: '', quien: l.length % 2, color: [0, 6, 2, 7][l.length]}, alCambiar)}, el('span.mas', {'aria-hidden': 'true'}, '+'), el('b', {}, t('in_agregar'))));
}

function editarHijo(cual, antes, alCambiar) {
  const h = {...antes}, nuevo = cual >= aj.hijos.length, titulo = nuevo ? t('in_agregar_t') : t('in_cambiar', antes.nombre);
  const nombre = el('input', {type: 'text', maxlength: 14, autocomplete: 'off', placeholder: t('in_nino', cual + 1), valor: h.nombre});
  const muestra = el('div.muestra', {}), adorno = el('h3', {});
  const pintar = () => {
    muestra.replaceChildren(cara(h));
    adorno.textContent = t(h.quien === NINO ? 'in_panuelo' : 'in_mono');
  };
  const opcionDe = (grupo, valor, n, ...dentro) => el('label', {title: n}, el('input', {type: 'radio', name: grupo, checked: h[grupo] === valor, 'aria-label': n, onchange: () => { h[grupo] = valor; pintar(); }}), ...dentro);
  const quien = el('div.quienes', {role: 'radiogroup', 'aria-label': t('in_quien_es')}, ['in_es_nino', 'in_es_nina'].map((k, i) => opcionDe('quien', i, t(k), el('span', {}, t(k)))));
  const colores = el('div.colores', {role: 'radiogroup'}, aj.colores.map((c, i) => opcionDe('color', i, t('in_colores').split(',')[i], dibujo('svg', {viewBox: '0 0 40 40'}, dibujo('circle', {cx: 20, cy: 20, r: 20, fill: mezclar(c, c, 0)})))));
  const mandar = async (b, orden) => {
    b.disabled = true;
    if (await guardarOrden(orden, t('guardado'))) { d.close(); alCambiar(); } else b.disabled = false;
  };
  const quitar = el('button.boton.rojo', {type: 'button', onclick: () => {
    // Pide confirmarlo en el mismo botón, sin abrir otra ventana.
    if (quitar.dataset.seguro) return mandar(quitar, {que: 'quitarHijo', cual});
    quitar.dataset.seguro = 1;
    quitar.textContent = t('in_quitar_si');
  }}, t('in_quitar'));
  const guardarlo = el('button.boton.fuerte', {}, t('guardar'));
  const d = el('dialog.editar', {'aria-label': titulo, onclose: () => d.remove()},
    el('form', {onsubmit: ev => { ev.preventDefault(); mandar(guardarlo, {que: 'hijo', cual, nombre: nombre.value, quien: h.quien, color: h.color}); }},
      el('h2', {}, titulo), muestra, quien, el('label.campo', {}, el('span', {}, t('nombre')), nombre), adorno, colores,
      el('div.fila', {}, !nuevo && quitar, el('span.crece', {}), el('button.boton', {type: 'button', onclick: () => d.close()}, t('cancelar')), guardarlo)));
  pintar();
  document.body.append(d);
  d.showModal();
}
