// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// Ayuda: estado de la protección, preguntas y registro. Acerca de: créditos, este dispositivo y novedades.
'use strict';

const CODIGO = 'https://github.com/samueldedios/TV-Timer';

async function verAyuda(v) {
  const x = await pedir('ayuda?idioma=' + IDIOMA);
  if (pestana !== 'ayuda') return;
  const permiso = (k, bien, texto, opcional) => el('li' + (bien ? '.bien' : opcional ? '.quieto' : ''), {}, el('span', {}, t(k)), el('b', {}, texto || t(bien ? 'listo' : 'falta')));
  const inicio = [t('sin_comprobar'), t('listo'), t('falta'), t('inicio_otra')][x.inicio];

  v.replaceChildren(
    el('section.tarjeta', {}, el('h2', {}, t('ay_estado')), el('p.protege' + (x.protegido ? '.bien' : '.mal'), {}, t(x.protegido ? 'ay_bien' : 'ay_mal')),
      el('ul.estado', {}, x.permisos.map(p => ['admin', 'depuracion'].includes(p.cual) && !p.ok ? permiso('pm_' + p.cual, false, t('no_v'), true) : permiso('pm_' + p.cual, p.ok)), permiso('p_inicio', x.inicio === 1 || x.inicio === 3, inicio, x.inicio === 0)),
      el('p.chico', {}, t('ay_permisos'))),
    el('section.tarjeta', {}, el('h2', {}, t('ay_preguntas')), [1, 2, 3, 4, 5, 6, 7].map(i => plegar(t('f' + i), el('p', {}, t('f' + i + '_d')))), enlace(guia('instalar.md'), t('ver_guia'))),
    registro());
}

async function verAcerca(v) {
  const x = await pedir('ayuda?idioma=' + IDIOMA);
  if (pestana !== 'acerca') return;
  const version = t('ay_edicion', x.version, t(x.completa ? 'ed_completa' : 'ed_directa'));
  const novedades = l => l.map(([n, s]) => el('div', {}, el('dt', {}, n), el('dd', {}, s)));

  v.replaceChildren(
    el('section.tarjeta.creditos', {}, el('img', {src: 'icono.png', alt: ''}), el('div', {}, el('h2', {}, 'TV Timer'), el('p', {}, x.lema), el('p.chico', {}, version), el('p.dedica', {}, '♥ ' + x.nota),
      [['ac_dev', x.autor], ['ac_tec', x.tecnologias], ['ac_lic', x.licencia]].map(([k, s]) => plegar(t(k), el('p.parrafos', {}, s))),
      el('div.fila', {}, el('a.boton', {href: CODIGO, target: '_blank', rel: 'noopener noreferrer'}, t('ac_codigo')), el('a.boton', {href: CODIGO + '/issues', target: '_blank', rel: 'noopener noreferrer'}, t('ac_error'))), el('p.chico', {}, t('ac_estrella')))),
    dispositivo(x.dispositivo),
    el('section.tarjeta', {}, el('h2', {}, t('ac_novedades')), el('dl.novedades', {}, novedades(x.novedades.slice(0, 3))), plegar(t('ver_mas'), el('dl.novedades', {}, novedades(x.novedades.slice(3))))));
}

const plegar = (titulo, ...h) => el('details', {}, el('summary', {}, titulo), ...h);

/** Lo que hace falta para pedir ayuda. Al copiarlo se deja fuera la dirección de red. */
function dispositivo(l) {
  return el('section.tarjeta', {}, el('h2', {}, t('ay_disp')), el('dl.datos', {}, l.map(([, n, s]) => el('div', {}, el('dt', {}, n), el('dd', {}, s)))),
    el('button.boton', {onclick: () => copiar(l.filter(x => x[0] !== 'red').map(([, n, s]) => n + ': ' + s).join('\n'), 'ay_copiado')}, t('ay_copiar')));
}

/** El registro se pide solo si alguien lo abre. */
function registro() {
  let lineas = null, solo = false;
  const texto = el('pre.registro', {tabindex: '0', 'aria-label': t('rg')}), caja = el('div', {hidden: true});
  const problema = l => /^\S+ \S+ #\d+ \+-?\d+s ! /.test(l);
  const vistas = () => lineas.filter(l => !solo || problema(l));
  const pintar = () => { const l = vistas(); texto.replaceChildren(...(l.length ? l.map(x => el('span' + (problema(x) ? '.mal' : ''), {}, x + '\n')) : [t('rg_vacio')])); };
  const filtro = el('input', {type: 'checkbox', onchange: () => { solo = filtro.checked; pintar(); }});
  const ver = el('button.boton', {onclick: async () => {
    try { lineas = (await pedir('registro')).lineas; } catch (e) { avisar(mensaje(e)); return; }
    ver.hidden = true;
    caja.hidden = false;
    pintar();
  }}, t('rg_ver'));
  caja.append(el('label.marca-solo', {}, filtro, ' ' + t('rg_problemas')), texto, el('div.fila', {},
    el('button.boton', {onclick: () => copiar(vistas().join('\n'), 'rg_copiado')}, t('rg_copiar')),
    el('button.boton', {onclick: () => descargar(new Blob([lineas.join('\n') + '\n'], {type: 'text/plain'}), 'tv-timer-registro.txt')}, t('rg_bajar')),
    el('button.boton.rojo', {onclick: () => confirmar(t('rg_borrar_t'), t('rg_borrar_d'), async () => { const si = await ordenar({que: 'borrarRegistro'}, t('rg_borrado')); if (si) { lineas = []; pintar(); } return si; })}, t('rg_borrar'))));
  return el('section.tarjeta', {}, el('h2', {}, t('rg')), el('p.chico', {}, t('rg_d')), ver, caja);
}

/** navigator.clipboard no existe en páginas sin https, que es como llega esta. */
function copiar(s, hecho) {
  const e = el('textarea', {readonly: true, valor: s});
  document.body.append(e);
  e.select();
  const bien = document.execCommand('copy');
  e.remove();
  avisar(t(bien ? hecho : 'e_otro'));
}
