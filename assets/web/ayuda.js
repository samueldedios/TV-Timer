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
    el('section.tarjeta.creditos', {}, el('img', {src: 'icono.png', alt: ''}), el('div', {}, el('h2', {}, 'TV Timer'), el('p', {}, x.lema), el('p.eslogan', {}, t('eslogan')), el('p.chico', {}, version), el('p.dedica', {}, '♥ ' + x.nota),
      [['ac_dev', x.autor], ['ac_tec', x.tecnologias], ['ac_lic', x.licencia]].map(([k, s]) => plegar(t(k), el('p.parrafos', {}, s))),
      el('div.fila', {}, el('a.boton', {href: CODIGO, target: '_blank', rel: 'noopener noreferrer'}, t('ac_codigo')), el('a.boton', {href: CODIGO + '/issues', target: '_blank', rel: 'noopener noreferrer'}, t('ac_error'))), el('p.chico', {}, t('ac_estrella')))),
    estado.actualizacion.puede && el('section.tarjeta.version', {id: 'actualizar'}),
    dispositivo(x.dispositivo),
    el('section.tarjeta', {}, el('h2', {}, t('ac_novedades')), el('dl.novedades', {}, novedades(x.novedades.slice(0, 3))), plegar(t('ver_mas'), el('dl.novedades', {}, novedades(x.novedades.slice(3))))));
  pintarVersion();
}

let mirando = 0;

/** La versión nueva: qué trae, instalarla y buscar. Mientras baja, se mira más seguido. */
function pintarVersion() {
  const c = document.getElementById('actualizar'), x = estado.actualizacion;
  // Con la lista de canales abierta no se redibuja: se cerraría sola.
  if (!c || c.contains(document.activeElement) && document.activeElement.tagName === 'SELECT') return;
  const mb = x.version && new Intl.NumberFormat(IDIOMA === 'pt' ? 'pt-BR' : IDIOMA, {maximumFractionDigits: 1}).format(x.bytes / 1048576);
  const va = {buscando: 'up_buscando', bajando: 'up_bajando', instalando: 'up_instalando', confirmar: 'up_confirmar', al_dia: 'up_al_dia'}[x.estado];
  c.replaceChildren(...[el('h2', {}, t('up_titulo')),
    x.version ? el('p', {}, el('b', {}, t('up_hay', x.version)), el('br'), x.notas[IDIOMA]) : null,
    x.quedo && el('p.' + (x.activa ? 'chico' : 'mal'), {}, t(x.activa ? 'up_quedo' : 'up_quedo_mal', x.quedo)),
    va && el('p.protege' + (x.estado === 'al_dia' ? '.bien' : ''), {role: 'status'}, t(va, x.avance)),
    x.falla && el('p.mal', {role: 'alert'}, t('up_f_' + x.falla)),
    botones(x.estado === 'hay' && [el('button.boton.fuerte', {onclick: () => confirmar(t('up_instalar', x.version), t('up_seguro'), () => ordenar({que: 'actualizar'}, t('up_pedida')))}, t('up_instalar', x.version)), 'qb_actualizar', mb],
      ['nada', 'hay', 'al_dia'].includes(x.estado) && [el('button.boton', {onclick: ev => ordenar({que: 'buscarVersion'}, t('up_buscando'), ev.currentTarget)}, t('up_buscar')), 'qb_buscar']),
    llave(t('up_avisar'), t('up_avisar_d'), x.avisa, n => ordenar({que: 'avisarVersion', activo: n}, t('guardado'))),
    elegir(t('up_canal'), t('up_c_' + x.canal), x.canal, [['oficial', t('up_oficial')], ['desarrollo', t('up_desarrollo')]], v => { document.activeElement.blur(); return ordenar({que: 'canalVersion', canal: v}, t('up_buscando')); })].filter(Boolean));
  clearTimeout(mirando);
  if (['buscando', 'bajando', 'instalando'].includes(x.estado)) mirando = setTimeout(refrescar, 1500);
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
