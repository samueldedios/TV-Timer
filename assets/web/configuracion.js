// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// Configuración: una lista de temas con su valor actual y, al lado o al entrar, sus ajustes.
'use strict';

let aj = null;

const LIMITES = [-1, 0, 15, 30, 45, 60, 75, 90, 105, 120, 150, 180, 210, 240, 300, 360, 480];
const guia = f => 'https://github.com/samueldedios/TV-Timer/blob/main/docs/guias/' + {es: 'es', en: 'en', pt: 'pt-BR'}[IDIOMA] + '/' + f;

const siNo = x => t(x ? 'si_v' : 'no_v');

const TEMAS = {
  tiempo: {icono: 'reloj', titulo: 'c_tiempo', valor: a => diceSemana(a.tv), ver: temaTiempo},
  youtube: {icono: 'video', titulo: 'c_youtube', valor: a => a.ciclo ? dur(a.sesion * MIN) + ' / ' + dur(a.descanso * MIN) : t('apagado_v'), ver: temaYoutube},
  apps: {icono: 'apps', titulo: 'c_apps', valor: a => { const n = a.apps.filter(x => x.limite).length; return n ? t('apps_con', n) : t('sin_limite'); }, ver: temaApps},
  dormir: {icono: 'luna', titulo: 'c_dormir', valor: a => { const d = mod(estado.dia + 3, 7); return !conHorario(a) ? t('ha_falta') : hm(a.desde[d]) + ' – ' + hm(a.cierra[d]); }, ver: temaDormir},
  rapida: {icono: 'rayo', titulo: 'rapida', valor: a => a.perfil < 0 ? t('a_mano') : t('perfil_' + (a.perfil + 1)), ver: temaRapida},
  ninos: {icono: 'persona', titulo: 'in_t', valor: a => a.opciones.ingreso && a.opciones.modoHijos && a.hijos.length ? a.hijos.map(h => h.nombre).join(', ') : siNo(a.opciones.ingreso), ver: temaNinos},
  seguridad: {icono: 'escudo', titulo: 'c_seguridad', valor: a => t(['acc_pin', 'acc_mixto', 'acc_op'][a.opciones.acceso]), ver: temaSeguridad},
  contenido: {icono: 'filtro', titulo: 'c_contenido', valor: a => t('capturas') + ': ' + siNo(a.capturas), ver: temaContenido},
  pantalla: {icono: 'pantalla', titulo: 'c_pantalla', valor: a => t(['tema_hora', 'tema_claro', 'tema_oscuro'][a.opciones.tema]), ver: temaPantalla},
  tv: {icono: 'tv', titulo: 'c_tv', valor: a => a.nombre, ver: temaTv},
  copia: {icono: 'copia', titulo: 'c_copia', valor: () => '', ver: temaCopia},
  conexiones: {icono: 'enlace', titulo: 'c_conexiones', valor: () => '', ver: temaConexiones},
};

/** Las mismas categorías y el mismo orden que el menú del TV. */
const GRUPOS = [
  ['g_tiempos', ['tiempo', 'youtube', 'apps', 'dormir', 'rapida']],
  ['g_ninos', ['ninos', 'seguridad', 'contenido']],
  ['g_tv', ['pantalla', 'tv', 'copia', 'conexiones']],
];

/** Algún día tiene un horario; sin ninguno, de madrugada se puede usar. */
const conHorario = a => a.desde.some(x => x > 0) || a.cierra.some(x => x < 1440);

function diceSemana(l) {
  if (!l || l.every(m => m < 0)) return t('sin_limite');
  return l.every(m => m === l[0]) ? (l[0] === 0 ? t('bloqueada') : dur(l[0] * MIN)) : t('varia');
}

const enPc = () => matchMedia('(min-width: 900px)').matches;

async function verConfiguracion(v, tema) {
  aj = await pedir('ajustes');
  if (pestana !== 'configuracion') return;
  // En el celular se entra a un tema; en la PC se ven la lista y el primero.
  const cual = TEMAS[tema] ? tema : enPc() ? 'tiempo' : '';
  const caja = el('div.detalle', {hidden: !cual});
  v.classList.toggle('dentro', !!TEMAS[tema]);
  v.replaceChildren(el('div.temas', {}, listaDeTemas(cual)), caja);
  if (!cual) return;
  caja.append(el('button.enlace.volver', {onclick: () => ir('configuracion')}, '‹ ' + t('c_atras')), el('h2.nombre-tema', {}, t(TEMAS[cual].titulo)), el('p.suave.para-que', {}, t('qc_' + cual)));
  await TEMAS[cual].ver(caja);
}

const listaDeTemas = cual => GRUPOS.map(([g, l]) => el('div.categoria', {role: 'group', 'aria-label': t(g)}, el('h2', {}, t(g)), l.map(k => el('button', {onclick: () => ir('configuracion/' + k), 'data-k': k, 'aria-current': k === cual ? 'true' : null},
  icono(TEMAS[k].icono), el('span', {}, el('b', {}, t(TEMAS[k].titulo)), el('small.para', {}, t('qc_' + k)), TEMAS[k].valor(aj) && el('small.valor', {}, TEMAS[k].valor(aj)))))));

/** Guarda y pone al día los valores de la lista, sin tocar lo que se está escribiendo. */
async function guardarOrden(orden, hecho, boton) {
  if (!await ordenar(orden, hecho, boton)) return false;
  try {
    aj = await pedir('ajustes');
    const l = document.querySelector('.temas'), actual = l && l.querySelector('[aria-current]');
    if (l) l.replaceChildren(...listaDeTemas(actual ? actual.dataset.k : ''));
  } catch (e) { if (e.clave !== 'red') throw e; }
  return true;
}
const guardar = (f, b) => guardarOrden({que: 'ajustes', ...f}, t('guardado'), b);
const botonGuardar = f => el('button.boton.fuerte.guardar', {onclick: ev => guardar(f(), ev.currentTarget)}, t('guardar'));
const redibujar = () => ir(rutaActual(), true);

// ---- Piezas ----

/** Un tiempo para cada día de la semana. */
function semana(valores, nombre) {
  const largos = t('dias_largos').split(' '), corto = m => m < 0 ? t('sin') : m === 0 ? '0' : Math.floor(m / 60) + ':' + String(m % 60).padStart(2, '0');
  const s = t('dias').split(' ').map((l, i) => {
    const op = LIMITES.includes(valores[i]) ? LIMITES : [...LIMITES, valores[i]].sort((a, b) => a - b);
    return el('label', {}, l, el('select', {'aria-label': nombre + ', ' + largos[i]}, op.map(m => el('option', {value: m, selected: m === valores[i]}, corto(m)))));
  });
  const caja = el('div', {}, el('div.semana', {}, s), el('button.enlace', {type: 'button', onclick: () => { for (const x of s) x.lastChild.value = s[0].lastChild.value; }}, t('copiar')));
  return {caja, valor: () => s.map(x => +x.lastChild.value)};
}

function llave(texto, nota, valor, cambiar) {
  const b = el('button.llave', {role: 'switch', 'aria-checked': String(!!valor), 'aria-label': texto, onclick: async () => {
    const n = b.getAttribute('aria-checked') !== 'true';
    if (await cambiar(n)) b.setAttribute('aria-checked', String(n));
  }});
  return el('div.campo', {}, el('span', {}, texto, nota && el('br'), nota && el('small', {}, nota)), b);
}

/** Una lista que se guarda al elegir. opciones: [[valor, texto]] */
function elegir(texto, nota, valor, opciones, cambiar) {
  let antes = String(valor);
  const s = el('select', {onchange: async () => { if (await cambiar(s.value)) antes = s.value; else s.value = antes; }}, opciones.map(([v, x]) => el('option', {value: v, selected: String(v) === antes}, x)));
  return el('label.campo', {}, el('span', {}, texto, nota && el('br'), nota && el('small', {}, nota)), s);
}

const opcion = (cual, valor) => guardarOrden({que: 'opcion', cual, valor: +valor}, t('guardado'));
const minutos = (l, x) => (l.includes(x) ? l : [...l, x].sort((p, q) => p - q)).map(m => [m, dur(m * MIN)]);
const aMinutos = x => x.value ? +x.value.slice(0, 2) * 60 + +x.value.slice(3, 5) : 0;
const grupo = (titulo, ...h) => el('section.tarjeta', {}, titulo && el('h3', {}, titulo), ...h);

// ---- Temas ----

async function temaRapida(c) {
  c.append(el('div.perfiles', {}, aj.perfiles.map((p, i) => {
    const nombre = t('perfil_' + (i + 1)), usa = aj.perfil === i;
    return el('section.tarjeta' + (usa ? '.usa' : ''), {}, el('h3', {}, nombre), el('p', {}, t('perfil_de', dur(p[0] * MIN), dur(p[1] * MIN), hm(p[2]), hm(p[3]))),
      usa ? el('b.en-uso', {}, '✓ ' + t('perfil_en_uso')) : el('button.boton', {onclick: () => confirmar(t('perfil_aplicar', nombre), t('perfil_avisa'), async () => { const si = await guardarOrden({que: 'perfil', cual: i}, t('guardado')); if (si) redibujar(); return si; })}, t('perfil_usar')));
  })));
}

async function temaTiempo(c) {
  const s = semana(aj.tv, t('r_tv'));
  c.append(grupo(t('r_tv'), el('p.chico', {}, t('r_tv_d')), s.caja, botonGuardar(() => ({tv: s.valor()}))));
}

async function temaYoutube(c) {
  c.append(
    grupo(t('r_youtube'), llave(t('activo'), t('r_youtube_d'), aj.ciclo, n => guardar({ciclo: n})),
      elegir(t('sesion'), t('qa_sesion'), aj.sesion, minutos([5, 10, 15, 20, 30, 45, 60, 90, 120, 180], aj.sesion), v => guardar({sesion: +v})),
      elegir(t('descanso'), t('qa_descanso'), aj.descanso, minutos([15, 30, 60, 90, 120, 180, 240, 360, 480], aj.descanso), v => guardar({descanso: +v})),
      llave(t('juntas_yt'), t('juntas_yt_sub'), aj.juntas, n => guardar({juntas: n}))),
    grupo(t('youtube_probar'), botones([el('button.boton', {onclick: ev => ordenar({que: 'probar'}, t('h_probar'), ev.currentTarget)}, t('probar')), 'qb_probar'], [el('button.boton', {onclick: ev => ordenar({que: 'sesionCero'}, t('h_sesion'), ev.currentTarget)}, t('sesion_cero')), 'qb_sesion'])));
}

async function temaApps(c) {
  const lista = el('ul.lista'), busca = el('input.todo', {type: 'search', placeholder: t('busca'), 'aria-label': t('busca'), oninput: () => pintar()});
  const dice = x => x.comoYoutube && !x.limite ? t('como_youtube') : diceSemana(x.limite);
  function pintar() {
    const q = busca.value.trim().toLowerCase();
    lista.replaceChildren(...aj.apps.filter(x => x.nombre.toLowerCase().includes(q)).sort((x, y) => !x.limite - !y.limite || x.nombre.localeCompare(y.nombre)).map(x => {
      const dentro = el('div.dentro', {hidden: true}), n = el('span', {}, dice(x));
      const b = el('button.abre', {'aria-expanded': 'false', onclick: () => {
        dentro.hidden = !dentro.hidden;
        b.setAttribute('aria-expanded', String(!dentro.hidden));
        if (dentro.hidden || dentro.firstChild) return;
        const s = semana(x.limite || [-1, -1, -1, -1, -1, -1, -1], x.nombre);
        dentro.append(s.caja, el('div', {}, el('button.boton', {onclick: async ev => {
          const l = s.valor();
          if (await guardar({app: x.app, limite: l}, ev.currentTarget)) { x.limite = l.some(m => m >= 0) ? l : null; n.textContent = dice(x); }
        }}, t('guardar'))));
      }}, deApp(x.app), el('b', {}, x.nombre), n);
      const marca = el('input', {type: 'checkbox', checked: x.permitida, 'aria-label': t('ap_permitir', x.nombre), onchange: async () => {
        if (await guardarOrden({que: 'permitir', app: x.app, si: marca.checked}, t('guardado'))) { x.permitida = marca.checked; resumen(); fila.classList.toggle('negada', !x.permitida); } else marca.checked = !marca.checked;
      }});
      const fila = el('li', {class: x.permitida ? null : 'negada'}, el('div.con-marca', {}, el('label.permiso', {}, marca), b), dentro);
      return fila;
    }));
  }
  const cuenta_ = el('p.chico', {}), paraTodas = (k, si) => el('button.enlace', {onclick: async () => { if (await guardarOrden({que: 'permitirTodas', si}, t('guardado'))) { pintar(); resumen(); } }}, t(k));
  const todas = paraTodas('ap_todas', true), ninguna = paraTodas('ap_ninguna', false);
  function resumen() {
    todas.hidden = !aj.soloPermitidas;
    ninguna.hidden = aj.soloPermitidas && !aj.apps.some(x => x.permitida);
    cuenta_.textContent = aj.soloPermitidas ? t('ap_cuantas', aj.apps.filter(x => x.permitida).length, aj.apps.length) : t('ap_libre');
  }
  pintar();
  resumen();
  c.append(grupo(t('ap_titulo'), el('p.chico', {}, t('ap_nota')), cuenta_, todas, ninguna), grupo(t('sb_apps'), el('p.chico', {}, t('sb_apps_d')), busca, lista));
}

async function temaDormir(c) {
  // Quien aún no tiene horario ve el recomendado, listo para guardar.
  const falta = !conHorario(aj), propuesta = i => i < 4 ? [420, 1230] : i < 6 ? [480, 1320] : [480, 1230];
  const largos = t('dias_largos').split(' ').map(x => x[0].toUpperCase() + x.slice(1));
  const dias = largos.map((n, i) => {
    let si = falta || aj.desde[i] > 0 || aj.cierra[i] < 1440;
    const [a, b] = !falta && si ? [aj.desde[i], aj.cierra[i]] : propuesta(i);
    const de = el('input', {type: 'time', 'aria-label': n + ', ' + t('de'), valor: hm24(a)}), hasta = el('input', {type: 'time', 'aria-label': n + ', ' + t('a'), valor: hm24(b % 1440)});
    const horas = el('div.noche', {hidden: !si}, el('label', {}, el('small', {}, t('de')), de), el('label', {}, el('small', {}, t('a')), hasta));
    // Las 00:00 de «Hasta» son la medianoche con que termina el día.
    return {caja: el('div', {}, llave(n, '', si, async x => { si = x; horas.hidden = !x; return true; }), horas), desde: () => si ? aMinutos(de) : 0, cierra: () => si && aMinutos(hasta) || 1440};
  });
  c.append(falta ? el('div.nota', {}, el('p', {}, t('ha_aviso'))) : '', grupo(t('sb_noches'), el('p.chico', {}, t('dormir_d')), dias.map(x => x.caja), botonGuardar(() => ({desde: dias.map(x => x.desde()), cierra: dias.map(x => x.cierra())}))),
    grupo(t('ma_titulo'), el('p.chico', {}, t('ma_d', hm(360))), llave(t('ma_colegio'), t('ma_colegio_d'), aj.opciones.colegio, n => opcion('colegio', n ? 1 : 0))));
}

async function temaContenido(c) {
  const o = aj.opciones;
  c.append(grupo(t('sb_vista'), llave(t('v_ver'), t('v_d'), aj.vivo, n => guardarOrden({que: 'vivo', activo: n}, t('guardado'))), llave(t('capturas'), t('capturas_d'), aj.capturas, n => guardar({capturas: n}))));
  if (!aj.completa) { c.append(grupo('YouTube', el('p.chico', {}, t('directa')))); return; }
  c.append(grupo('YouTube', el('p.chico', {}, t('canales_d')), llave(t('shorts'), t('qa_shorts'), aj.sinShorts, n => guardar({sinShorts: n})),
    elegir(t('canales_t'), t('qa_canales'), o.modoCanales, [0, 1, 2].map(i => [i, t('canales_' + i)]), async v => { const si = await opcion('modoCanales', v); if (si) redibujar(); return si; }),
    o.modoCanales > 0 && el('div', {}, el('h4', {}, t('canales_vistos')), aj.canales.length ? el('ul.canales', {}, aj.canales.map(x => el('li', {}, el('label', {}, el('input', {type: 'checkbox', checked: x.marcado, 'aria-label': t('canal_marcar', x.canal), onchange: async ev => {
      const e = ev.currentTarget;
      if (!await guardarOrden({que: 'canal', canal: x.canal, marcado: e.checked}, t('guardado'))) e.checked = !e.checked;
    }}), el('span', {}, x.canal))))) : el('p.chico', {}, t('canales_vacio')))));
}

async function temaPantalla(c) {
  const o = aj.opciones, tres = (k, l) => l.map((x, i) => [i, t(x)]);
  const hora = (texto, nota, k) => { const e = el('input', {type: 'time', valor: hm24(o[k]), onchange: () => opcion(k, aMinutos(e))}); return el('label.campo', {}, el('span', {}, texto, el('br'), el('small', {}, t(nota))), e); };
  c.append(
    grupo(t('tema'), elegir(t('sb_colores'), t('qa_colores'), o.tema, tres('', ['tema_hora', 'tema_claro', 'tema_oscuro']), async v => { const si = await opcion('tema', v); if (si) redibujar(); return si; }),
      o.tema === 0 && [hora(t('claro_desde'), 'qa_claro', 'claroDesde'), hora(t('oscuro_desde'), 'qa_oscuro', 'oscuroDesde')],
      el('p.titulo-color', {}, el('b', {}, t('color_tv')), el('br'), el('small', {}, t('qa_color_tv'))),
      el('div.colores-tv', {role: 'radiogroup', 'aria-label': t('color_tv')}, ['azul', 'noche', 'rojo', 'marino'].map((k, i) => el('label', {}, el('input', {type: 'radio', name: 'color-tv', checked: o.colorTv === i, onchange: async () => { if (await opcion('colorTv', i)) pintarColor(k); else redibujar(); }}), el('img', {src: 'favicon-' + k + '.svg', alt: ''}), el('span', {}, t('color_' + k))))),
      elegir(t('idioma'), t('d_idioma'), aj.idioma, [['', t('idioma_auto')], ['es', 'Español'], ['en', 'English'], ['pt', 'Português']], v => guardar({idioma: v}))),
    grupo(t('sb_pantalla'), elegir(t('crono'), t('qa_crono'), o.cronometro, tres('', ['crono_0', 'crono_1', 'crono_2']), v => opcion('cronometro', v)),
      llave(t('intro'), t('qa_intro'), o.intro, n => opcion('intro', n ? 1 : 0)),
      elegir(t('reposo'), t('reposo_nota'), o.reposo, [0, 1, 2, 5, 10].map(m => [m, m ? dur(m * MIN) : t('nunca')]), v => opcion('reposo', v))),
    grupoHora(), grupoClima());
}

/** De dónde sale la hora con que se aplican los límites, y la zona. */
function grupoHora() {
  const h = aj.hora, de = aj.opciones.horaDe, otra = async si => { if (await si) redibujar(); };
  const servidor = el('input', {type: 'text', maxlength: 100, autocomplete: 'off', autocapitalize: 'none', spellcheck: 'false', placeholder: h.publico, valor: h.servidor});
  const fecha = el('input', {type: 'datetime-local', required: true, valor: new Date(h.ahora + h.desfase).toISOString().slice(0, 16)});
  const zonas = [['', t('ho_zona_tv')], ...h.zonas];
  // Puede venir de un archivo de configuración una que no está en la lista.
  if (h.zona && !h.zonas.some(z => z[0] === h.zona)) zonas.push([h.zona, h.nombreZona]);
  return grupo(t('ho_t'), el('p.chico', {}, t('ho_nota')), el('p', {role: 'status'}, h.estado),
    elegir(t('ho_formato'), '', aj.opciones.formatoHora, [[0, t('ho_24')], [1, t('ho_12')]], async v => { const si = await opcion('formatoHora', v); if (si) { await refrescar(); redibujar(); } return si; }),
    elegir(t('ho_fuente'), '', de, [[0, t('ho_internet')], [1, t('ho_tv')], [2, t('ho_mano')]], async v => { const si = await opcion('horaDe', v); if (si) redibujar(); return si; }),
    de === 0 && [el('label.campo.ancho', {}, el('span', {}, t('ho_servidor'), el('br'), el('small', {}, t('ho_servidor_d'))), servidor), el('button.boton', {onclick: ev => otra(guardarOrden({que: 'hora', servidor: servidor.value}, t('guardado'), ev.currentTarget))}, t('ho_guardar'))],
    de === 2 && [el('label.campo.ancho', {}, el('span', {}, t('ho_fecha')), fecha), el('button.boton', {onclick: ev => otra(guardarOrden({que: 'hora', manual: fecha.value.slice(0, 16)}, t('guardado'), ev.currentTarget))}, t('ho_poner'))],
    elegir(t('ho_zona'), t('ho_zona_d'), h.zona, zonas, async v => { const si = await guardarOrden({que: 'hora', zona: v}, t('guardado')); if (si) redibujar(); return si; }));
}

/** La ciudad de la temperatura. La busca el TV, que tarda unos segundos en responder. */
function grupoClima() {
  const ciudad = el('input', {type: 'text', maxlength: 60, autocomplete: 'off', placeholder: t('cl_ejemplo'), valor: aj.ciudad});
  const dice = el('p', {role: 'status'}, aj.clima);
  const poner = async b => {
    if (!await guardarOrden({que: 'ciudad', nombre: ciudad.value}, t('guardado'), b)) return;
    for (let i = 0; i < 10 && ciudad.value.trim() && !aj.ciudad && ciudad.isConnected; i++) {
      dice.textContent = aj.clima;
      await new Promise(r => setTimeout(r, 1500));
      try { aj = await pedir('ajustes'); } catch (e) { if (e.clave !== 'red') throw e; }
    }
    dice.textContent = aj.clima;
  };
  return grupo(t('cl_titulo'), el('p.chico', {}, t('cl_nota')), el('label.campo', {}, el('span', {}, t('cl_ciudad')), ciudad), dice,
    el('button.boton', {onclick: ev => poner(ev.currentTarget)}, t('guardar')),
    elegir(t('cl_unidad'), '', aj.opciones.unidad, [[0, t('cl_c')], [1, t('cl_f')]], async v => {
      const si = await opcion('unidad', v);
      if (si) dice.textContent = (await pedir('ajustes')).clima;
      return si;
    }));
}

async function temaSeguridad(c) {
  const o = aj.opciones;
  c.append(
    grupo(t('acceso'), el('p.chico', {}, t('d_acceso')), el('div.radios', {role: 'radiogroup', 'aria-label': t('acceso')}, ['acc_pin', 'acc_mixto', 'acc_op'].map((k, i) => el('label', {}, el('input', {type: 'radio', name: 'acceso', checked: o.acceso === i, onchange: async () => { await opcion('acceso', i); redibujar(); }}), el('span', {}, el('b', {}, t(k)), el('small', {}, t(k + '_d')))))),
      o.acceso > 0 && [elegir(t('dificultad'), t('nota_op'), o.nivelReto, [[1, t('dif_1')], [0, t('dif_0')]], v => opcion('nivelReto', v))]),
    grupo(t('sb_encender'), elegir(t('al_encender'), t('qa_encender'), o.alEncender, [[0, t('nunca')], [1, t('enc_reinicio')], [2, t('enc_siempre')]], v => opcion('alEncender', v))),
    grupo(t('r_suspender'), elegir(t('su_dura'), t('suspender_d'), aj.suspension, minutos([15, 30, 60, 90, 120, 180, 240, 300, 360, 480, 720], aj.suspension), v => guardar({suspension: +v}))),
    grupo(t('es_t'), llave(t('es_si'), t('es_d'), o.enEspera, n => opcion('enEspera', n ? 1 : 0))),
    grupoPin(),
    soloTv(['st_permisos']));
}

/** El PIN del TV. Pide otra vez la contraseña, y ninguno de los dos viaja a la vista. */
function grupoPin() {
  const caja = o => el('input', {type: 'password', required: true, ...o});
  const cifras = {inputmode: 'numeric', pattern: '[0-9]{4}', maxlength: 4, autocomplete: 'off'};
  const clave = caja({autocomplete: 'current-password'}), nuevo = caja(cifras), otra = caja(cifras);
  const mal = el('p.mal', {role: 'alert'}), boton = el('button.boton', {type: 'submit'}, t('st_pin'));
  const enviar = async ev => {
    ev.preventDefault();
    mal.textContent = '';
    if (!/^[0-9]{4}$/.test(nuevo.value)) { mal.textContent = t('pi_cuatro'); return; }
    if (nuevo.value !== otra.value) { mal.textContent = t('pi_distintos'); return; }
    boton.disabled = true;
    try {
      const r = await pedir('reto', {});
      // Deja que se pinte el botón: el cálculo ocupa el navegador un instante.
      await new Promise(x => setTimeout(x, 30));
      await pedir('cambiar-pin', Cifrado.pin(clave.value, nuevo.value, r));
      ev.target.reset();
      avisar(t('pi_listo'));
    } catch (e) { mal.textContent = mensaje(e); }
    boton.disabled = false;
  };
  return grupo(t('st_pin'), el('p.chico', {}, t('pi_d')), el('form', {onsubmit: enviar},
    el('label.campo', {}, el('span', {}, t('contrasena')), clave), el('label.campo', {}, el('span', {}, t('pi_nuevo')), nuevo), el('label.campo', {}, el('span', {}, t('pi_repite')), otra), mal, boton));
}

/** Quién va a ver: si se pregunta, los hijos y, aparte, el turno del padre. */
async function temaNinos(c) {
  const o = aj.opciones;
  const otra = async (cual, v) => { const si = await opcion(cual, v); if (si) redibujar(); return si; };
  c.append(grupo(t('sb_encender'), el('p.chico', {}, t('in_d')), llave(t('in_ask'), t('qa_preguntar'), o.ingreso, n => otra('ingreso', n ? 1 : 0))));
  if (!o.ingreso) return;
  c.append(
    grupo(t('in_hijos'), !aj.hijos.length && el('p.chico', {}, t('in_sin_hijos')), listaHijos(redibujar),
      aj.hijos.length > 0 && llave(t('in_modo'), t('in_modo_d'), o.modoHijos, n => opcion('modoHijos', n ? 1 : 0)),
      llave(t('in_solo'), t('in_solo_d'), o.ninoSolo, n => opcion('ninoSolo', n ? 1 : 0)), el('button.enlace', {onclick: () => ir('configuracion/apps')}, t('ap_ir'))),
    grupo(t('sb_padre'), elegir(t('in_cada'), t('qa_cada'), o.padreCada, [0, 30, 60, 120].map(m => [m, m ? dur(m * MIN) : t('nunca')]), v => opcion('padreCada', v))),
    grupo(t('sb_inicio'), llave(t('in_datos'), t('in_datos_d'), o.datosTv, n => opcion('datosTv', n ? 1 : 0))));
}

const soloTv = l => grupo(t('solo_tv'), el('p.chico', {}, t('solo_tv_d')), el('ul.puntos', {}, l.map(k => el('li', {}, t(k)))));

async function temaTv(c) {
  const nombre = el('input', {type: 'text', maxlength: 30, required: true, autocomplete: 'off', valor: aj.nombre});
  const usuario = el('input', {type: 'text', maxlength: 30, autocomplete: 'off', autocapitalize: 'none', spellcheck: 'false', valor: aparato.usuario});
  const guardarNombre = async b => {
    if (!nombre.value.trim() || !await guardar({nombre: nombre.value}, b)) return;
    await conocer();
    for (const x of document.querySelectorAll('.tv-nombre')) x.textContent = aparato.nombre;
    redibujar();
  };
  const guardarUsuario = async b => {
    if (!usuario.value.trim() || !await guardar({usuario: usuario.value}, b)) return;
    await conocer();
    usuario.value = aparato.usuario;
  };
  c.append(
    grupo(t('r_nombre'), el('p.chico', {}, t('r_nombre_d')), el('label.campo', {}, el('span', {}, t('nombre')), nombre), el('p', {}, t('fija'), ' ', el('b.direccion', {}, direccion())),
      el('button.boton', {onclick: ev => guardarNombre(ev.currentTarget)}, t('guardar')), !porNombre() && botones([el('button.boton', {onclick: pasar}, t('abrir_fija')), 'qb_fija'])),
    grupo(t('usuario'), el('p.chico', {}, t('qa_usuario')), el('label.campo', {}, el('span', {}, t('usuario')), usuario),
      el('div.fila', {}, el('button.boton', {onclick: ev => guardarUsuario(ev.currentTarget)}, t('guardar_usuario')))),
    grupo(t('sb_sesion'), el('p.chico', {}, t('cambiar_clave')),
      botones(...['salir', 'salir_todas'].map(k => [el('button.boton', {onclick: async () => { try { await pedir(k.replace('_', '-'), {}); } catch (e) { avisar(mensaje(e)); return; } entrada(); }}, t(k)), 'qb_' + k]))));
}

// ---- Exportar e importar ----

async function temaCopia(c) {
  const archivo = el('input', {type: 'file', accept: '.json,application/json', hidden: true, onchange: async () => {
    const f = archivo.files[0];
    archivo.value = '';
    if (f) importarConfiguracion(f.size > 256 << 10 ? '' : await f.text(), dice);
  }});
  const dice = el('p.mal', {role: 'alert'});
  c.append(
    grupo(t('cf_titulo'), el('p.chico', {}, t('cf_d')),
      botones([el('a.boton.fuerte', {href: '/api/exportar-configuracion', download: ''}, t('exportar')), 'qb_exportar_c'], [el('button.boton', {onclick: () => { dice.textContent = ''; archivo.click(); }}, t('importar')), 'qb_importar_c']), archivo, dice,
      el('p.chico.aparte', {}, t('cf_editar'))),
    grupo(t('copia'), el('p.chico', {}, t('copia_d')), el('button.enlace', {onclick: () => ir('historial')}, t('historial'))));
}

/** En qué línea está el error de un archivo editado a mano. Los navegadores no siempre lo dicen. */
function lineaDelError(texto) {
  const pieza = /\s*(?:([[\]{}:,])|("(?:[^"\\\n]|\\.)*"|-?\d+(?:\.\d+)?(?:[eE][+-]?\d+)?|true|false|null))/y;
  let i = 0;
  const donde = () => { while (/\s/.test(texto[i] || '')) i++; return texto.slice(0, i).split('\n').length; };
  const toma = () => { pieza.lastIndex = i; const m = pieza.exec(texto); if (m) i = pieza.lastIndex; return m ? m[1] || 'v' + m[2] : ''; };
  const mira = () => { const a = i, x = toma(); i = a; return x; };
  // Devuelve si el valor está bien; si no, "i" queda donde falla.
  const valor = () => {
    const abre = mira(), cierra = {'[': ']', '{': '}'}[abre];
    if (abre[0] === 'v') return !!toma();
    if (!cierra) return false;
    toma();
    if (mira() === cierra) return !!toma();
    for (;;) {
      if (abre === '{') { if (!mira().startsWith('v"')) return false; toma(); if (mira() !== ':') return false; toma(); }
      if (!valor()) return false;
      const x = mira();
      if (x === cierra) return !!toma();
      if (x !== ',') return false;
      toma();
    }
  };
  valor();
  return donde();
}

function importarConfiguracion(texto, dice) {
  let o;
  try { o = JSON.parse(texto); } catch (e) { dice.textContent = texto.trim().startsWith('{') ? t('cf_linea', lineaDelError(texto)) : t('e_archivo_config'); return; }
  if (!o || o.formato !== 'tvtimer-configuracion') { dice.textContent = t('e_archivo_config'); return; }
  const nombres = Array.isArray(o.hijos) ? o.hijos.map(h => h && h.nombre).filter(Boolean).join(', ') : '';
  confirmar(t('importar'), t('cf_seguro') + (nombres ? ' ' + t('cf_hijos', nombres) : ''), async () => {
    const r = await pedir('importar-configuracion', texto);
    dice.textContent = '';
    avisar(r.faltan.length ? t('cf_faltan', r.faltan.slice(0, 4).join(', ')) : t('cf_listo'));
    redibujar();
    return true;
  });
}

async function temaConexiones(c) {
  const x = await pedir('ayuda?idioma=' + IDIOMA);
  if (!c.isConnected) return;
  c.append(
    grupo(t('cx_panel'), el('p', {}, x.panel.activo ? t('cx_panel_si', x.panel.direccion) : t('cx_panel_no')), enlace('https://github.com/samueldedios/TV-Timer-Server', t('ver_guia'))),
    grupo(t('cx_med'), el('p', {}, t(x.medicion.activo ? 'cx_med_si' : 'cx_med_no')), enlace('https://github.com/samueldedios/TV-Timer/blob/main/servidor/README.md', t('ver_guia'))),
    soloTv(['st_panel', 'st_medicion']));
}

const enlace = (url, texto) => el('a.enlace', {href: url, target: '_blank', rel: 'noopener noreferrer'}, texto);
