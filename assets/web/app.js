// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// Control web de TV Timer. Sin bibliotecas. Los títulos vienen de internet, así que todo texto se
// pone con textContent; nunca se arma HTML con datos.
'use strict';

const MIN = 60000, HORA = 60 * MIN, DIA = 24 * HORA;
let T = TEXTOS.es, IDIOMA = 'es', pestana = 'tv', estado = null, reloj = 0, rango = 7, diaVisto = null, aparato = {nombre: 'TV Timer', usuario: '', red: '', color: 'azul'};

// ---- Piezas ----

/** Lo que esta edición no puede hacer se dice con otras palabras. */
const segunEdicion = k => estado && (!estado.depurable && T[k + '_tienda'] || !estado.actualizacion.completable && T[k + '_no']);
const t = (k, ...v) => (segunEdicion(k) || T[k] || k).replace(/\{(\d)\}/g, (_, i) => v[i]);

/** el('p.clase', {atributos}, hijos...) */
function el(que, attr, ...hijos) {
  const [tag, ...clases] = que.split('.'), e = document.createElement(tag);
  if (clases.length) e.className = clases.join(' ');
  for (const [k, v] of Object.entries(attr || {})) {
    if (v === null || v === undefined || v === false) continue;
    if (k.startsWith('on')) e.addEventListener(k.slice(2), v);
    else if (k === 'valor') e.value = v;
    else e.setAttribute(k, v === true ? '' : v);
  }
  e.append(...hijos.flat().filter(x => x !== null && x !== undefined && x !== false));
  return e;
}

function dibujo(tag, attr, ...hijos) {
  const e = document.createElementNS('http://www.w3.org/2000/svg', tag);
  for (const [k, v] of Object.entries(attr)) e.setAttribute(k, v);
  e.append(...hijos);
  return e;
}

const TRAZOS = {
  tv: 'M3 5h18v12H3zM8 21h8', estadisticas: 'M5 20V11M12 20V4M19 20v-6', historial: 'M12 7v5l3 2M12 3a9 9 0 1 0 9 9M21 4v5h-5',
  informe: 'M6 3h8l4 4v14H6zM14 3v4h4M9 12h6M9 16h6', configuracion: 'M4 7h9M19 7h1M4 17h1M11 17h9M16 4v6M8 14v6',
  ayuda: 'M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M9.5 9.5a2.5 2.5 0 1 1 3.6 2.2c-.8.4-1.1.9-1.1 1.8M12 16.6v.1',
  candado: 'M6 11h12v9H6zM8.5 11V8a3.5 3.5 0 0 1 7 0v3', pausa: 'M9 6v12M15 6v12', foto: 'M4 7h4l1.5-2h5L16 7h4v12H4zM12 10a3 3 0 1 0 0 6a3 3 0 1 0 0-6',
  control: 'M8 2.5h8v19H8zM12 6v.1M12 10v.1M10 14h4M10 17h4', casa: 'M4 11l8-7 8 7M6.5 9.5V20h11V9.5', lineas: 'M5 7h14M5 12h14M5 17h14', atras: 'M9 6l-5 5 5 5M4 11h10a5 5 0 0 1 0 10h-3',
  arriba: 'M6 14.5l6-6 6 6', abajo: 'M6 9.5l6 6 6-6', izquierda: 'M14.5 6l-6 6 6 6', derecha: 'M9.5 6l6 6-6 6', mas: 'M12 5v14M5 12h14', menos: 'M5 12h14',
  mudo: 'M4 9.5v5h3.5L12 18.5v-13L7.5 9.5zM16 9.5l5 5M21 9.5l-5 5', reproducir: 'M4 6v12l8-6zM15.5 6v12M20 6v12',
  apagar: 'M12 3v9M7 6.5a8 8 0 1 0 10 0', reiniciar: 'M20 12a8 8 0 1 1-2.6-5.9M20 3v4.5h-4.5', cero: 'M12 5a7.5 7.5 0 1 0 0 15a7.5 7.5 0 1 0 0-15M12 9v4M10 2h4',
  rayo: 'M13 3L5 14h6l-1 7l8-11h-6z', reloj: 'M12 3a9 9 0 1 0 0 18a9 9 0 1 0 0-18M12 7v5l3.5 2', video: 'M3 6h18v12H3zM10 9.2v5.6l4.8-2.8z',
  apps: 'M4 4h6v6H4zM14 4h6v6h-6zM4 14h6v6H4zM14 14h6v6h-6z', luna: 'M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z', filtro: 'M4 5h16l-6 8v6l-4-2v-4z',
  pantalla: 'M12 7a5 5 0 1 0 0 10a5 5 0 1 0 0-10M12 2v2M12 20v2M2 12h2M20 12h2M5 5l1.4 1.4M17.6 17.6L19 19M5 19l1.4-1.4M17.6 6.4L19 5',
  escudo: 'M12 3l7 3v5c0 5-3 8-7 10c-4-2-7-5-7-10V6z', persona: 'M12 4a4 4 0 1 0 0 8a4 4 0 1 0 0-8M4.5 20c.8-4 3.8-5.5 7.5-5.5s6.7 1.5 7.5 5.5', copia: 'M12 3v11M8 10l4 4 4-4M5 17v3h14v-3', enlace: 'M10 14a4 4 0 0 0 6 .4l3-3a4 4 0 0 0-5.7-5.7l-1.5 1.5M14 10a4 4 0 0 0-6-.4l-3 3a4 4 0 0 0 5.7 5.7l1.5-1.5',
};
const icono = k => dibujo('svg', {viewBox: '0 0 24 24', 'aria-hidden': 'true'}, dibujo('path', {d: TRAZOS[k]}));

function foto(src, attr) {
  const e = el('img', {src, alt: '', ...attr});
  e.addEventListener('error', () => { e.style.visibility = 'hidden'; });
  return e;
}
const deApp = (p, clase) => foto('/api/icono?app=' + encodeURIComponent(p), {loading: 'lazy', class: clase});

function dur(ms) {
  const m = Math.round(ms / MIN), h = Math.floor(m / 60);
  return h === 0 ? m + ' min' : m % 60 === 0 ? h + ' h' : h + ' h ' + m % 60 + ' min';
}
function cuenta(ms) {
  const s = Math.max(0, Math.ceil(ms / 1000)), dos = x => String(x).padStart(2, '0');
  return s >= 3600 ? Math.floor(s / 3600) + ':' + dos(Math.floor(s / 60) % 60) + ':' + dos(s % 60) : Math.floor(s / 60) + ':' + dos(s % 60);
}
/** Siempre "20:30", como la piden los campos de hora. */
const hm24 = min => String(Math.floor(min / 60)).padStart(2, '0') + ':' + String(min % 60).padStart(2, '0');
const doce = () => !!estado && estado.doce, mitad = h => mod(h, 24) < 12 ? ' AM' : ' PM';
/** Para leer: "20:30" o "8:30 PM", según lo elegido para el TV. */
const hm = min => doce() ? (Math.floor(min / 60) % 12 || 12) + ':' + String(min % 60).padStart(2, '0') + mitad(Math.floor(min / 60)) : hm24(min);
/** En los ejes de las gráficas no caben los minutos. */
const enEje = h => doce() ? (h % 12 || 12) + mitad(h) : hm24(h * 60);
const mod = (a, b) => (a % b + b) % b;
/** La hora es la del TV, aunque el celular esté en otra zona. */
const hora = ms => hm(Math.floor(mod(ms + estado.zona, DIA) / MIN));
const fecha = (d, f) => new Intl.DateTimeFormat(IDIOMA === 'pt' ? 'pt-BR' : IDIOMA, {timeZone: 'UTC', ...f}).format(new Date(d * DIA));
const nombreDia = d => {
  const f = fecha(d, {day: 'numeric', month: 'long'}), h = estado.dia;
  return d === h ? t('hoy_dia', f) : d === h - 1 ? t('ayer', f) : fecha(d, {weekday: 'long', day: 'numeric', month: 'long', ...(fecha(d, {year: 'numeric'}) !== fecha(h, {year: 'numeric'}) && {year: 'numeric'})});
};

let quitarAviso;
function avisar(s) {
  document.getElementById('aviso').textContent = s;
  clearTimeout(quitarAviso);
  quitarAviso = setTimeout(() => { document.getElementById('aviso').textContent = ''; }, 3500);
}

// ---- Red ----

class Falla extends Error {
  constructor(clave, datos) { super(clave); this.clave = clave; this.datos = datos || {}; }
}

async function pedir(ruta, cuerpo) {
  let r;
  try {
    r = await fetch('/api/' + ruta, cuerpo === undefined ? {} : {
      method: 'POST', headers: {'Content-Type': 'application/json', 'X-TVTimer': '1'}, body: typeof cuerpo === 'string' ? cuerpo : JSON.stringify(cuerpo),
    });
  } catch (e) { throw new Falla('red'); }
  const j = await r.json().catch(() => ({}));
  if (r.ok) return j;
  if (r.status === 401) { entrada(); throw new Falla('sesion'); }
  throw new Falla(j.error || 'otro', j);
}

/** Un dato del archivo que no vale: dónde está y qué se esperaba. */
const enArchivo = d => d.error === 'config_clave' ? t('cf_clave', d.donde) : t('cf_valor', d.donde, d.valor || '…', d.espera);

const mensaje = e => e.datos && e.datos.donde ? enArchivo(e.datos) : e.clave === 'red' ? t('sin_tv') : e.clave === 'espera' ? t('e_espera', cuenta(e.datos.segundos * 1000)) : T['e_' + e.clave] ? t('e_' + e.clave) : t('e_otro');

/** Manda una orden, avisa y refresca. Devuelve si salió bien. */
async function ordenar(orden, hecho, boton) {
  if (boton) boton.disabled = true;
  try {
    await pedir('orden', orden);
    avisar(hecho);
    return true;
  } catch (e) {
    if (e.clave !== 'sesion') avisar(mensaje(e));
    return false;
  } finally {
    if (boton) boton.disabled = false;
    if (document.querySelector('.app')) refrescar();
  }
}

// ---- Entrada ----

function entrada(crear, codigo) {
  estado = null;
  const mal = el('p.mal', {role: 'alert'}), boton = el('button.boton.fuerte', {type: 'submit'}, t(crear ? 'guardar_clave' : 'entrar'));
  const clave = el('input', {type: 'password', required: true, minlength: crear ? 8 : null, autocomplete: crear ? 'new-password' : 'current-password'});
  const otra = el('input', {type: 'password', required: true, autocomplete: 'new-password'});
  const cod = el('input.codigo', {required: true, maxlength: 8, autocomplete: 'off', autocapitalize: 'characters', spellcheck: 'false', valor: codigo || ''});
  async function enviar(ev) {
    ev.preventDefault();
    mal.textContent = '';
    if (crear && clave.value.length < 8) { mal.textContent = t('corta'); return; }
    if (crear && clave.value !== otra.value) { mal.textContent = t('distintas'); return; }
    boton.disabled = true;
    boton.textContent = t('entrando');
    try {
      const r = await pedir('reto', {});
      // Deja que se pinte "Comprobando": el cálculo ocupa el navegador un instante.
      await new Promise(x => setTimeout(x, 30));
      await pedir(crear ? 'crear' : 'entrar', crear ? Cifrado.crear(clave.value, cod.value.trim().toUpperCase(), r) : Cifrado.entrar(clave.value, r));
      if (crear && usuario.value.trim() !== aparato.usuario) {
        await pedir('orden', {que: 'ajustes', usuario: usuario.value});
        await conocer();
      }
      await empezar();
    } catch (e) {
      mal.textContent = mensaje(e);
      boton.disabled = false;
      boton.textContent = t(crear ? 'guardar_clave' : 'entrar');
    }
  }
  // Queda fijo al entrar: se elige al crear la contraseña o en Reglas.
  const usuario = el('input', {type: 'text', name: 'username', autocomplete: 'username', autocapitalize: 'none', spellcheck: 'false', maxlength: 30, valor: aparato.usuario, readonly: !crear});
  document.getElementById('raiz').replaceChildren(el('main.entrada', {}, el('form', {onsubmit: enviar, novalidate: true},
    figura(), el('h1', {}, t(crear ? 'crea' : 'entra', aparato.nombre)), el('p.eslogan', {}, t('eslogan')),
    crear && el('p.chico', {}, t('donde_codigo')),
    crear && el('label', {}, t('codigo'), cod),
    el('label', {}, t('usuario'), usuario),
    el('label', {}, t(crear ? 'nueva' : 'contrasena'), clave),
    crear && el('label', {}, t('repite'), otra),
    mal, boton,
    el('button.enlace', {type: 'button', onclick: () => entrada(!crear)}, t(crear ? 'volver_entrar' : 'olvide')))));
  (crear && !codigo ? cod : clave).focus();
}

// ---- Marco ----

const PESTANAS = {tv: verTv, estadisticas: verEstadisticas, informe: verInforme, historial: verHistorial, configuracion: verConfiguracion, ayuda: verAyuda, acerca: verAcerca};

/** Los enlaces guardados de antes de la 3.39 siguen sirviendo. */
const ANTES = {ahora: 'tv', reglas: 'configuracion'};

function marco() {
  document.getElementById('raiz').replaceChildren(
    el('nav', {'aria-label': 'TV Timer'},
      el('div.marca', {}, figura(), el('b.tv-nombre', {}, aparato.nombre)),
      Object.keys(PESTANAS).filter(k => k !== 'acerca').map(k => el('button', {onclick: () => ir(k), 'data-k': k}, icono(k), el('span', {}, t(k)))),
      acercaDe()),
    el('div.app', {},
      el('header.cabeza', {}, figura(), el('div.crece', {}, el('small.tv-nombre', {}, aparato.nombre), el('h1', {id: 'titulo'})), el('button.pildora', {id: 'pildora', onclick: () => ir('tv')})),
      el('p.que-es', {id: 'que-es'}), el('main', {id: 'vista'}), el('footer', {}, acercaDe())));
}

/** Con la versión, abajo a la izquierda: en la PC, al pie del menú; en el celular, al final de la página. */
const acercaDe = () => el('button.acerca-de', {onclick: () => ir('acerca'), 'data-k': 'acerca'}, el('b', {}, t('acerca')), el('small', {}, 'TV Timer ' + estado.version));

/** Estado del TV, a la vista en todas las secciones. */
function pintarPildora(sin) {
  const p = document.getElementById('pildora'), s = estado;
  if (!p) return;
  const libre = s.bloqueo === 'ninguno', falta = s.abre - s.ahora;
  const [clase, dice] = sin ? ['mal', el('span', {}, t('pi_sin'))]
    : !s.enUso ? ['', el('span', {}, t('pi_apagado'))]
    : s.suspendida ? ['luz', el('span', {}, t('pi_suspendida'))]
    : !libre ? ['mal', el('span', {}, t('pi_bloqueado'))]
    : ['bien', s.unaMas > 0 ? bajando('span', 'pi_queda', s.unaMas) : s.queda === null ? el('span', {}, t('pi_libre')) : bajando('span', 'pi_queda', s.queda)];
  const mas = !sin && s.enUso && !s.suspendida && !libre && s.abre > 0 && falta < DIA ? bajando('span', '', falta, true) : '';
  p.className = 'pildora ' + clase;
  p.title = t('ir_tv');
  p.replaceChildren(el('i'), el('span.dice', {}, dice, mas));
}

/** ruta: "tv" o, dentro de Configuración, "configuracion/youtube". */
function ir(ruta, atras) {
  const [k, dentro] = ruta.split('/');
  pestana = k;
  for (const b of document.querySelectorAll('nav button, footer button')) {
    if (b.dataset.k === k) b.setAttribute('aria-current', 'page'); else b.removeAttribute('aria-current');
  }
  if (!atras && location.hash !== '#' + ruta) history.pushState(null, '', '#' + ruta);
  document.getElementById('titulo').textContent = t(ruta === 'tv/control' ? 'ct_titulo' : k);
  document.getElementById('que-es').textContent = k === 'informe' || dentro && k === 'configuracion' ? '' : t('q_' + (ruta === 'tv/control' ? 'control' : k));
  window.scrollTo(0, 0);
  const v = document.getElementById('vista');
  v.className = k;
  PESTANAS[k](v, dentro).catch(fallo);
}

const rutaActual = () => { const h = location.hash.slice(1), [k, d] = h.split('/'), p = ANTES[k] || k; return PESTANAS[p] ? p + (d ? '/' + d : '') : 'tv'; };
window.addEventListener('popstate', () => { if (estado && document.querySelector('.app')) ir(rutaActual(), true); });

function fallo(e) {
  if (e.clave === 'sesion') return;
  if (!(e instanceof Falla)) throw e;
  if (e.clave === 'red') pintarPildora(true);
  document.getElementById('vista').replaceChildren(el('p.nota.mal', {role: 'alert'}, el('b', {}, mensaje(e)), el('br'), e.clave === 'red' ? t('sin_tv_d') : ''));
}

async function empezar() {
  estado = await pedir('estado');
  reloj = performance.now();
  marco();
  pintarPildora();
  ir(rutaActual(), true);
  history.replaceState(null, '', '#' + rutaActual());
}

let vueltas = 0;
async function refrescar() {
  try {
    estado = await pedir('estado');
    pintarColor(estado.color);
    reloj = performance.now();
    pintarPildora();
    if (pestana === 'tv') pintarTv(document.getElementById('vista'));
    if (pestana === 'acerca') pintarVersion();
  } catch (e) {
    if (pestana === 'tv' || e.clave === 'sesion') fallo(e); else pintarPildora(true);
  }
}

// Solo pregunta mientras la página está a la vista: cada 5 segundos en TV y cada 15 en lo demás.
setInterval(() => { if (estado && !document.hidden && (pestana === 'tv' || ++vueltas % 3 === 0)) refrescar(); }, 5000);
document.addEventListener('visibilitychange', () => { if (estado && !document.hidden) refrescar(); });
setInterval(() => { for (const f of document.querySelectorAll('[data-fin]')) f.textContent = f.dataset.antes.replace('{0}', cuenta(f.dataset.fin - (performance.now() - reloj))); }, 1000);

/** Texto con una cuenta que baja sola. Las largas se dejan en minutos. */
function bajando(tag, clave, ms, siempre) {
  if (ms > HORA && !siempre) return el(tag, {}, t(clave, dur(ms)));
  return el(tag + '.num', {'data-fin': ms, 'data-antes': clave ? T[clave] : '{0}'}, clave ? t(clave, cuenta(ms)) : cuenta(ms));
}

// ---- TV ----

async function verTv(v, dentro) {
  v.classList.toggle('control', dentro === 'control');
  pintarTv(v);
}

function pintarTv(v) {
  // Con la vista a pantalla completa no se redibuja nada debajo.
  if (document.fullscreenElement) return;
  if (v.classList.contains('control')) { pintarRemoto(v); return; }
  // Si alguien está eligiendo un tiempo, no se le cambia la pantalla.
  if (v.contains(document.activeElement) && document.activeElement.tagName === 'SELECT') return;
  const s = estado, libre = s.bloqueo === 'ninguno', soloApp = s.bloqueo === 'app', falta = s.abre - s.ahora;
  const vivo = libre && s.enUso && s.vivo === 'si' && !enVivo.falla, captura = libre && s.foto && s.ahora - s.foto * 1000 < 10 * MIN;
  const vidrio = el('div.vidrio');
  if (!s.enUso) vidrio.append(el('p.apagada', {}, t('apagado')));
  else if (!libre) {
    const c = icono('candado');
    c.setAttribute('class', 'icono');
    for (const [k, x] of [['fill', 'none'], ['stroke', 'var(--luz)'], ['stroke-width', '1.8']]) c.setAttribute(k, x);
    c.style.width = c.style.height = '54px';
    vidrio.append(c, s.abre > 0 ? bajando('div', '', falta, true) : '', el('p', {}, t('b_' + s.bloqueo)));
    if (s.abre > 0) vidrio.children[1].classList.add('grande');
  } else if (vivo && enVivo.img) {
    vidrio.append(enVivo.img, el('span.directo', {}, t('en_vivo')));
    vidrio.classList.add('abre');
  } else if (captura) {
    const cual = foto('/api/captura?id=' + s.foto, {class: 'toda'});
    vidrio.append(cual, el('time', {}, hora(s.foto * 1000)));
  } else vidrio.append(...(s.app && s.vivo !== 'permiso' && s.vivo !== 'adb' ? [deApp(s.app, 'icono'), el('p', {}, s.nombre)] : []));
  if (libre && s.enUso && !(vivo && enVivo.img)) {
    if (s.vivo === 'no') vidrio.append(el('button.boton', {onclick: async ev => { if (await ordenar({que: 'vivo', activo: true}, t('v_cargando'), ev.currentTarget)) enVivo.falla = ''; }}, t('v_ver')), el('p.dice', {}, t('qb_vivo')));
    else {
      const m = s.vivo === 'permiso' || s.vivo === 'adb' ? 'v_permiso' : enVivo.falla === 'vivo_negro' ? 'v_negro' : 'v_cargando';
      vidrio.append(el('p.dice', {}, t(m)));
      if (s.vivo === 'permiso') vidrio.append(el('button.boton', {onclick: ev => ordenar({que: 'vivo', activo: true, aviso: true}, t('v_pedido'), ev.currentTarget)}, t('v_otra')));
    }
  }

  seguirEnVivo();

  const sala = el('div.sala', {});
  if (!s.conHorario) sala.append(el('div.nota', {}, el('p', {}, t('ha_aviso')), el('button.boton', {onclick: () => ir('configuracion/dormir')}, t('ha_elegir'))));
  if (!s.enUso) sala.append(el('h1', {}, t('apagado')), el('p', {}, libre ? t('apagado_d') : t('b_' + s.bloqueo)));
  else if (libre) {
    sala.append(el('h1', {}, s.app ? s.titulo || t('viendo', s.nombre) : t('inicio_tv')));
    if (s.titulo) sala.append(el('p', {}, [s.canal, s.nombre].filter(Boolean).join(', ')));
    if (s.suspendida) sala.append(el('p.suspendida', {}, t(s.quien === '*' ? 'in_padre' : 'suspendida', hora(s.suspendida))));
    // Lo importante, cuánto queda, va grande; quién y desde cuándo, al final y en pequeño.
    if (!s.suspendida) {
      const q = s.unaMas > 0 ? bajando('p', 'quedan_programa', s.unaMas) : s.queda === null ? el('p', {}, t('sin_limite_ahora')) : bajando('p', 'quedan', s.queda);
      q.classList.add('queda');
      sala.append(q);
    }
    const detalles = [s.quien && s.quien !== '*' && t('in_inicio', s.quien), s.despierto >= MIN && t('in_activo', dur(s.despierto))].filter(Boolean);
    if (detalles.length) sala.append(el('ul.detalles', {}, detalles.map(x => el('li', {}, x))));
  } else {
    const d = Math.floor((s.abre + s.zona) / DIA);
    sala.append(el('h1', {}, soloApp ? t('app_bloqueada', s.nombre) : t(s.candado ? 'ca_puesto' : 'bloqueado')), s.elige || s.bienvenida ? el('p', {}, t(s.bienvenida ? 'ni_elige' : 'in_elige', s.quien)) : '',
      el('p', {}, s.abre < 0 ? t('solo_adulto') : falta < 20 * HORA ? t('abre', hora(s.abre)) : t('abre_dia', fecha(d, {weekday: 'long'}), hora(s.abre))));
  }

  sala.append(el('div.fila.poderes', {}, botonEncendido('boton' + (s.enUso ? '' : '.fuerte'), true), s.enUso && el('button.boton', {onclick: () => ir('tv/control')}, icono('control'), conNota('ct_titulo', 'qb_control'))));

  const mando = el('div.mando');
  const orden = (o, k) => ev => ordenar(o, t(k), ev.currentTarget);
  const accion = (i, texto, nota, f) => el('button.accion', {onclick: f}, icono(i), el('span', {}, el('b', {}, texto), el('small', {}, t(nota))));
  const dice = k => el('p.chico.bajo', {}, t(k));
  if (s.suspendida) {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'suspender', activo: false}, 'h_reanudada')}, icono('escudo'), t('reanudar')), dice('qb_reanudar'),
      el('button.boton', {onclick: orden({que: 'bloquear'}, 'h_bloqueado')}, icono('candado'), t('bloquear')), dice('qb_bloquear'));
  } else if (libre) {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'bloquear'}, 'h_bloqueado')}, icono('candado'), t('bloquear')), dice('qb_bloquear'));
    if (s.unaMas > 0) mando.append(el('button.boton', {onclick: orden({que: 'unaMas', min: 0}, 'h_cancelado')}, t('cancelar_programa')), dice('qb_cancelar'));
    else {
      const m = el('select', {'aria-label': t('un_programa')}, [10, 15, 30, 45, 60, 90, 120].map(x => el('option', {value: x, selected: x === 30}, dur(x * MIN))));
      mando.append(el('div.programa', {}, el('span', {}, el('b', {}, t('un_programa')), el('br'), el('small', {}, t('un_programa_d'))), m,
        el('button.boton', {onclick: ev => ordenar({que: 'unaMas', min: +m.value}, t('h_programa'), ev.currentTarget)}, t('empezar'))));
    }
  } else if (s.candado) {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'conceder', min: -1}, 'h_quitado')}, t('ca_quitar')), dice('qb_quitar'));
  } else {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'conceder', min: -1}, 'h_quitado')}, t('quitar')), dice('qb_quitar'),
      el('h2', {}, t('mas_tiempo')), dice('qb_dar'), el('div.tres', {}, [15, 30, 60].map(x => el('button.boton', {onclick: orden({que: 'conceder', min: x}, 'h_dado')}, t('dar', dur(x * MIN))))));
  }
  // El candado se puede poner en cualquier momento, también encima de otro bloqueo.
  const cuanto = el('select', {'aria-label': t('ca_cuanto')}, [5, 10, 15, 30, 45, 60, 120, 0].map(x => el('option', {value: x, selected: x === 15}, x ? dur(x * MIN) : t('ca_sin'))));
  mando.append(el('div.programa.candado', {}, el('span', {}, el('b', {}, t(s.candado ? 'ca_hay' : 'ca_t')), el('br'), el('small', {}, t(s.candado ? 'ca_hay_d' : 'ca_d'))), cuanto,
    el('button.boton', {onclick: ev => ordenar({que: 'candado', min: +cuanto.value}, t('h_candado'), ev.currentTarget)}, icono('candado'), t(s.candado ? 'ca_cambiar' : 'ca_poner'))));
  const dura = dur(s.suspension * MIN);
  mando.append(el('h2', {}, t('ac_tiempo')), el('div.acciones', {},
    !s.suspendida && accion('pausa', t('suspender_corto', dura), 'qb_suspender', () => confirmar(t('suspender', dura), t('suspender_d'), () => ordenar({que: 'suspender', activo: true}, t('h_suspendida')))),
    accion('cero', t('cero'), 'qb_cero', () => confirmar(t('cero'), t('cero_d'), () => ordenar({que: 'ponerEnCero'}, t('cero_listo'))))),
  el('h2', {}, t('ac_equipo')), el('div.acciones', {},
    s.enUso && s.capturas && libre && accion('foto', t('capturar'), 'qb_capturar', orden({que: 'capturar'}, 'h_captura')),
    s.depurable && accion('reiniciar', t('reiniciar'), 'qb_reiniciar', () => confirmar(t('reiniciar'), t('reiniciar_d'), reiniciar))));

  const apps = s.apps.sort((a, b) => b.ms - a.ms), mayor = Math.max(1, ...apps.map(x => x.ms)), tope = s.limiteTv >= 0 ? s.limiteTv * MIN + s.extraTv : 0;
  const parte = tope > 0 ? s.usadoTv / tope : 0, barra = el('i' + (parte >= 1 ? '.fin' : ''));
  barra.style.width = Math.min(100, parte * 100) + '%';
  const act = s.actualizacion;
  v.replaceChildren(!s.protegido && el('p.nota.mal', {role: 'alert'}, t('faltan_permisos')) || sugerencia.toca() && sugerencia.nota() || act.version && el('p.nota.nueva', {}, el('b', {}, t('up_hay', act.version)), ' ', el('button.enlace', {onclick: () => ir('acerca')}, t('up_ver'))) || '',
    el('section.lado', {}, el('div.tele', {}, vidrio), sala),
    el('section.tarjeta.orden', {}, mando),
    el('section.tarjeta.hoy', {}, el('div.entre', {}, el('h2', {}, t('hoy')), el('b.num', {}, s.limiteTv >= 0 ? t('de_limite', dur(s.usadoTv), dur(tope)) : dur(s.usadoTv))),
      tope > 0 && el('div.via.total', {}, barra),
      apps.length ? el('ul.apps', {}, apps.slice(0, 6).map(x => filaApp(x, x.limite > 0 ? x.ms / (x.limite * MIN) : x.ms / mayor))) : s.vistoTv < MIN && el('p.chico', {}, t('nada_hoy')),
      s.vistoTv - s.usadoTv >= MIN && el('p.chico', {}, t('cero_visto', dur(s.vistoTv))),
      el('div.fila', {}, el('button.enlace', {onclick: () => ir('estadisticas')}, t('estadisticas')), el('button.enlace', {onclick: () => { diaVisto = null; ir('historial'); }}, t('historial')))));
}

// La pantalla del TV, cuadro a cuadro. Solo se pide con la página a la vista: el TV no copia si nadie mira.
const enVivo = {img: null, url: '', activo: false, falla: ''};

function seguirEnVivo() {
  const toca = () => estado && !document.hidden && pestana === 'tv' && estado.enUso && estado.bloqueo === 'ninguno' && estado.vivo !== 'no';
  if (enVivo.activo || !toca()) return;
  enVivo.activo = true;
  (async () => {
    while (toca()) {
      const ini = performance.now();
      let espera = 1500;
      try {
        const r = await fetch('/api/vivo');
        if (r.ok) {
          const url = URL.createObjectURL(await r.blob()), primera = !enVivo.img || enVivo.falla;
          if (!enVivo.img) enVivo.img = el('img.toda', {alt: '', onclick: ampliarVivo});
          enVivo.img.src = url;
          await enVivo.img.decode().catch(() => {});
          if (enVivo.url) URL.revokeObjectURL(enVivo.url);
          enVivo.url = url;
          enVivo.falla = '';
          if (primera) pintarTv(document.getElementById('vista'));
        } else {
          const antes = enVivo.falla;
          enVivo.falla = (await r.json().catch(() => ({}))).error || 'otro';
          espera = 4000;
          if (antes !== enVivo.falla && toca()) pintarTv(document.getElementById('vista'));
        }
      } catch (e) { espera = 5000; }
      await new Promise(x => setTimeout(x, Math.max(200, espera - (performance.now() - ini))));
    }
    enVivo.activo = false;
    enVivo.img = null;
  })();
}

function ampliarVivo() {
  const v = enVivo.img && enVivo.img.parentElement;
  if (document.fullscreenElement) document.exitFullscreen();
  else if (v && v.requestFullscreen) v.requestFullscreen().catch(() => {});
}

function filaApp(x, parte) {
  const i = el('i');
  i.style.width = Math.min(100, parte * 100) + '%';
  if (x.limite > 0 && parte >= 1) i.className = 'fin';
  return el('li', {}, deApp(x.app), el('b', {}, x.nombre), el('span.num', {}, x.limite > 0 ? t('de_limite', dur(x.ms), dur(x.limite * MIN)) : dur(x.ms)), el('div.via', {}, i));
}

// ---- Quién vio ----

const PADRE = '*', NADIE = '**';
/** De quién se ve el historial, las estadísticas y el informe; vacío, de todos. */
let quienVisto = '';

function persona(personas, id) {
  const fijo = {[PADRE]: 'in_padre_c', [NADIE]: 'sin_id', '': 'sin_id'}[id];
  return fijo ? {id, nombre: t(fijo)} : personas.find(p => p.id === id) || {id, nombre: id[0] === PADRE ? t('sin_id') : id};
}

/** La etiqueta de un rato, con el color de ese hijo. */
function etiqueta(p) {
  const x = el('span.quien' + (p.tinte ? '' : '.sin'), {}, p.nombre);
  if (p.tinte) x.style.setProperty('--tinte', p.tinte);
  return x;
}

/** Todos, cada hijo de ahora y quien tenga algo que mostrar. hay: los id que aparecen en los datos. */
function filtroQuien(personas, hay, cambiar) {
  const ids = [...personas.filter(p => p.ahora || hay.has(p.id)).map(p => p.id), ...[PADRE, NADIE].filter(x => hay.has(x))];
  if (quienVisto && !ids.includes(quienVisto)) ids.push(quienVisto);
  if (!ids.length) return '';
  const boton = (id, ...h) => el('button', {'aria-pressed': String(quienVisto === id), onclick: () => { quienVisto = id; cambiar(); }}, ...h);
  return el('div.filtro', {role: 'group', 'aria-label': t('filtro')}, boton('', t('todos')), ids.map(id => boton(id, etiqueta(persona(personas, id)))));
}

const deQuien = () => quienVisto ? '&quien=' + encodeURIComponent(quienVisto) : '';

/** Cuánto vio cada uno: [persona, datos], de más a menos. */
const porPersona = e => Object.entries(e.porQuien).filter(x => x[1].ms >= MIN / 2 || x[1].bloqueos).sort((a, b) => b[1].ms - a[1].ms).map(([id, x]) => [persona(e.personas, id), x]);

// ---- Estadísticas ----

const PERIODOS = {7: 'semana', 31: 'mes', 90: 'trimestre', 365: 'anio'};

async function verEstadisticas(v) {
  const e = await pedir('estadisticas?dias=' + rango + deQuien());
  if (pestana !== 'estadisticas') return;
  const filtro = filtroQuien(e.personas, new Set(Object.keys(e.porQuien)), () => verEstadisticas(v).catch(fallo));
  const dias = e.dias.map(d => ({...d, ms: Object.values(d.apps).reduce((a, b) => a + b, 0)}));
  // El promedio cuenta desde el primer día con datos: antes no había historial.
  const desde = dias.findIndex(d => d.ms > 0), con = desde < 0 ? [] : dias.slice(desde), total = con.reduce((a, d) => a + d.ms, 0);
  const cambiar = n => el('button', {'aria-pressed': String(rango === n), onclick: () => { rango = n; verEstadisticas(v).catch(fallo); }}, t(PERIODOS[n]));
  const cabeza = el('div.fila.barra-arriba', {}, el('div.elige', {role: 'group', 'aria-label': t('estadisticas')}, [7, 31, 90, 365].map(cambiar)), el('button.boton', {onclick: () => ir('informe')}, icono('informe'), t('informe')), filtro);
  if (!con.length) { v.replaceChildren(cabeza, el('p.nota', {style: null}, t(quienVisto ? 'vacio_quien' : 'sin_datos'))); v.lastChild.style.marginTop = '16px'; return; }
  const mas = con.reduce((a, b) => b.ms > a.ms ? b : a), porApp = {};
  for (const d of dias) for (const [k, x] of Object.entries(d.apps)) porApp[k] = (porApp[k] || 0) + x;
  const apps = Object.entries(porApp).sort((a, b) => b[1] - a[1]), corta = d => fecha(d, {day: 'numeric', month: 'short'});
  const lista = el('ul.apps'), personas = porPersona(e);
  const pintar = n => lista.replaceChildren(...apps.slice(0, n).map(([k, ms]) => filaApp({app: k, nombre: e.nombres[k] || k, ms, limite: -1}, ms / apps[0][1])));
  pintar(8);
  v.replaceChildren(cabeza,
    el('dl.cifras', {}, [['promedio', dur(total / con.length)], ['total', dur(total)], ['mas_dia', fecha(mas.dia, rango > 31 ? {day: 'numeric', month: 'short'} : {weekday: 'short', day: 'numeric'})]].map(([k, x]) => el('div', {}, el('dt', {}, t(k)), el('dd', {}, x)))),
    el('section.tarjeta.ancha', {}, el('h2', {}, t(rango > 90 ? 'por_mes' : rango > 31 ? 'por_semana' : 'por_dia')), el('p.chico', {}, t(rango > 31 ? 'q_barras_largo' : 'q_barras')),
      barras(agrupar(rango > 31 ? con : dias, rango).map(b => ({...b, abrir: b.dia === undefined ? null : () => { diaVisto = b.dia; ir('historial'); }})), !quienVisto && estado.limiteTv > 0 ? estado.limiteTv * MIN : 0, 1100),
      tabla([t('dia'), t('tiempo'), t('bloqueos')], [...con].reverse().map(d => [estado.dia - d.dia > 30 ? fecha(d.dia, {day: 'numeric', month: 'short', year: 'numeric'}) : el('button.enlace', {onclick: () => { diaVisto = d.dia; ir('historial'); }}, fecha(d.dia, {weekday: 'short', day: 'numeric', month: 'short'})), dur(d.ms), d.bloqueos]))),
    !quienVisto && personas.length > 1 && el('section.tarjeta', {}, el('h2', {}, t('por_hijo')), el('p.chico', {}, t('q_por_hijo')), el('ul.apps.gente', {}, personas.map(([p, x]) => {
      const i = el('i');
      i.style.width = x.ms / personas[0][1].ms * 100 + '%';
      i.style.background = p.tinte || 'var(--suave)';
      return el('li', {}, etiqueta(p), el('span.num', {}, dur(x.ms) + (x.bloqueos ? ' · ' + t('bloqueos') + ': ' + x.bloqueos : '')), el('div.via', {}, i));
    }))),
    el('section.tarjeta', {}, el('h2', {}, t('por_app')), el('p.chico', {}, t('q_por_app')), lista, apps.length > 8 && el('button.enlace', {onclick: ev => { pintar(apps.length); ev.currentTarget.remove(); }}, t('ver_mas'))),
    el('section.tarjeta', {}, el('h2', {}, t('por_hora')), el('p.chico', {}, t('q_por_hora')),
      barras(e.horas.map((ms, h) => ({ms, eje: h % 6 === 0 ? enEje(h) : '', pista: hm(h * 60) + '–' + hm((h + 1) % 24 * 60) + ': ' + dur(ms)})), 0),
      tabla([t('hora'), t('tiempo')], e.horas.map((ms, h) => [hm(h * 60), dur(ms)]).filter((_, h) => e.horas[h] >= MIN / 2))));
}

/**
 * Barras de un periodo: por día hasta 31, por semana hasta 90 y por mes en un año. Las agrupadas
 * dan el promedio diario, para que una semana a medias no parezca menor.
 */
function agrupar(dias, cuantos) {
  const letras = t('dias').split(' '), corta = d => fecha(d, {day: 'numeric', month: 'short'});
  if (cuantos <= 31) {
    return dias.map((d, i) => ({ms: d.ms, dia: d.dia, eje: cuantos === 7 ? letras[d.semana] : (dias.length - 1 - i) % 7 === 0 ? corta(d.dia) : '', pista: fecha(d.dia, {weekday: 'short', day: 'numeric', month: 'short'}) + ': ' + dur(d.ms)}));
  }
  const g = new Map(), mes = cuantos > 90;
  for (const d of dias) {
    const k = mes ? new Date(d.dia * DIA).toISOString().slice(0, 7) : d.dia - d.semana;
    if (!g.has(k)) g.set(k, []);
    g.get(k).push(d);
  }
  return [...g.values()].map((l, i) => {
    const ms = l.reduce((a, d) => a + d.ms, 0) / l.length, largo = mes ? fecha(l[0].dia, {month: 'long', year: 'numeric'}) : corta(l[0].dia) + ' – ' + corta(l[l.length - 1].dia);
    return {ms, eje: mes ? fecha(l[0].dia, {month: 'short'}) : (g.size - 1 - i) % 2 === 0 ? corta(l[0].dia) : '', pista: largo + ': ' + dur(ms)};
  });
}

/** Entrega un archivo creado en esta página. */
function descargar(datos, nombre) {
  const url = URL.createObjectURL(datos), a = el('a', {href: url, download: nombre});
  document.body.append(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 60000);
}

// ---- Informe ----

let informeListo = null;

async function verInforme(v) {
  const elegido = rango, de = quienVisto, caja = el('div', {'aria-live': 'polite'}), acciones = el('div'), filtro = el('div');
  const cambiar = n => el('button', {'aria-pressed': String(rango === n), onclick: () => { rango = n; verInforme(v).catch(fallo); }}, t(PERIODOS[n]));
  v.replaceChildren(
    el('section.tarjeta', {}, el('p', {}, t('inf_d')), el('div.elige', {role: 'group', 'aria-label': t('informe')}, [7, 31, 90, 365].map(cambiar)), filtro, caja, acciones),
    el('section.tarjeta', {}, el('h2', {}, t('inf_incluye')), el('ul.puntos', {}, [1, 2, 3, 4, 5, 6].map(i => el('li', {}, t('inf_l' + i))))));
  caja.append(el('p.espera', {}, t('inf_armando')));
  const personas = await pedir('estadisticas?dias=' + rango);
  if (pestana !== 'informe' || !caja.isConnected) return;
  filtro.replaceChildren(filtroQuien(personas.personas, new Set(Object.keys(personas.porQuien)), () => verInforme(v).catch(fallo)));
  const x = await crearInforme(rango, de);
  // Mientras se armaba pudieron cambiar de periodo o de sección.
  if (pestana !== 'informe' || elegido !== rango || de !== quienVisto || !caja.isConnected) return;
  if (informeListo) URL.revokeObjectURL(informeListo);
  informeListo = null;
  if (!x) { caja.replaceChildren(el('p.nota', {}, t(de ? 'vacio_quien' : 'informe_sin'))); return; }
  informeListo = URL.createObjectURL(x.pdf);
  caja.replaceChildren(
    el('p.chico', {}, t('inf_hojas', x.hojas, x.periodo)),
    el('dl.hechos', {}, hechos(x.d).map(([n, s]) => el('div', {}, el('dt', {}, n), el('dd', {}, s)))),
    el('h2', {}, t('i_hablar')), el('ul.puntos', {}, preguntas(x.d).map(p => el('li', {}, p))));
  acciones.append(botones([el('a.boton.fuerte', {href: informeListo, download: x.nombre, onclick: () => avisar(t('informe_listo'))}, t('inf_bajar')), 'qb_bajar'], [el('a.boton', {href: informeListo, target: '_blank', rel: 'noopener'}, t('inf_ver')), 'qb_ver']));
}

// ---- Copia del historial ----

function copia() {
  const archivo = el('input', {type: 'file', accept: '.json,application/json', hidden: true, onchange: () => {
    const f = archivo.files[0];
    archivo.value = '';
    if (f) importar(f);
  }});
  return el('section.tarjeta.copia', {}, el('h2', {}, t('copia')), el('p.chico', {}, t('copia_d')),
    botones([el('a.boton', {href: '/api/exportar', download: ''}, t('exportar')), 'qb_exportar_h'], [el('button.boton', {onclick: () => archivo.click()}, t('importar')), 'qb_importar_h'],
      [el('button.boton.borra', {onclick: () => confirmar(t('borrar'), t('borrar_d'), async () => { const si = await ordenar({que: 'borrarHistorial'}, t('borrado')); if (si) ir('historial'); return si; })}, t('borrar')), 'qb_borrar']), archivo);
}

async function importar(f) {
  const texto = f.size > 6 << 20 ? '' : await f.text();
  let o;
  try { o = JSON.parse(texto); } catch (e) { o = null; }
  if (!o || o.formato !== 'tvtimer-historial' || !Array.isArray(o.dias) || !o.dias.length) { avisar(t('e_archivo')); return; }
  const n = o.dias.map(d => d.dia), dice = d => fecha(d, {day: 'numeric', month: 'long', year: 'numeric'});
  const otro = String(o.tv) !== aparato.nombre ? ' ' + t('importar_otro', String(o.tv).slice(0, 40), aparato.nombre) : '';
  confirmar(t('importar'), t('importar_d', n.length, dice(Math.min(...n)), dice(Math.max(...n))) + otro, async () => {
    const r = await pedir('importar', texto);
    avisar(t('importado', r.nuevos, r.completados, r.iguales));
    PESTANAS[pestana](document.getElementById('vista')).catch(fallo);
    return true;
  });
}

const tabla = (cab, filas) => el('details', {}, el('summary', {}, t('tabla')), el('div.rueda', {}, el('table', {}, el('thead', {}, el('tr', {}, cab.map(x => el('th', {scope: 'col'}, x)))), el('tbody', {}, filas.map(f => el('tr', {}, f.map(x => el('td.num', {}, x instanceof Node ? x : String(x)))))))));

/** Barras verticales de una sola serie. Al pasar, tocar o llegar con el teclado, dice el valor. */
function barras(datos, limite, ancho) {
  const W = Math.max(300, Math.min(ancho || 640, document.getElementById('vista').clientWidth - 36)), H = 200, X = 44, Y = 10, alto = H - Y - 26, max = Math.max(limite, MIN, ...datos.map(d => d.ms));
  const paso = [10, 15, 30, 60, 120, 180, 240, 360, 480, 720].find(p => max / (p * MIN) <= 4) || 1440, tope = Math.ceil(max / (paso * MIN)) * paso * MIN;
  const y = ms => Y + alto - ms / tope * alto, an = (W - X) / datos.length, g = Math.min(28, an - 2), caja = el('div.grafico'), pista = el('div.pista', {hidden: true});
  const s = dibujo('svg', {viewBox: `0 0 ${W} ${H}`, role: 'group'});
  for (let m = 0; m <= tope; m += paso * MIN) s.append(dibujo('line', {class: 'guia', x1: X, x2: W, y1: y(m), y2: y(m)}), dibujo('text', {x: X - 8, y: y(m) + 4, 'text-anchor': 'end'}, paso < 60 ? m / MIN + ' m' : m / HORA + ' h'));
  datos.forEach((d, i) => {
    const x = X + an * i + (an - g) / 2, h = d.ms / tope * alto, r = Math.min(4, h, g / 2), a = Y + alto, c = X + an * (i + .5);
    const n = dibujo('g', {tabindex: '0', role: d.abrir ? 'button' : 'img', 'aria-label': d.pista}, dibujo('rect', {x: X + an * i, y: Y, width: an, height: alto + 22, fill: 'transparent'}));
    if (h > 0) n.append(dibujo('path', {class: 'barra', d: `M${x} ${a}V${a - h + r}q0 ${-r} ${r} ${-r}H${x + g - r}q${r} 0 ${r} ${r}V${a}z`}));
    const ver = () => { pista.textContent = d.pista; pista.hidden = false; pista.style.left = Math.max(14, Math.min(86, c / W * 100)) + '%'; pista.style.top = (a - h - 6) / H * 100 + '%'; }, no = () => { pista.hidden = true; };
    n.addEventListener('pointerenter', ver); n.addEventListener('focus', ver); n.addEventListener('pointerleave', no); n.addEventListener('blur', no);
    if (d.abrir) { n.addEventListener('dblclick', d.abrir); n.addEventListener('keydown', ev => { if (ev.key === 'Enter') d.abrir(); }); }
    s.append(n);
    if (d.eje) s.append(dibujo('text', {x: c, y: H - 6, 'text-anchor': i === datos.length - 1 && datos.length > 14 ? 'end' : 'middle'}, d.eje));
  });
  if (limite) s.append(dibujo('line', {class: 'limite', x1: X, x2: W, y1: y(limite), y2: y(limite)}));
  caja.append(s, pista);
  if (limite) caja.append(el('p.chico', {}, '- - ', t('limite_hoy') + ': ' + dur(limite)));
  return caja;
}

// ---- Historial ----

async function verHistorial(v) {
  const hoy = estado.dia, cal = (await pedir('calendario')).dias, con = Object.keys(cal).map(Number);
  // Más de 31 días atrás solo hay algo que ver si el día tiene resumen.
  const primero = Math.min(hoy - 30, ...con), d = diaVisto === null ? hoy : Math.max(primero, Math.min(hoy, diaVisto));
  const r = await pedir('historial?dia=' + d + deQuien());
  if (pestana !== 'historial') return;
  const abrir = (n, conFoco) => { diaVisto = n; verHistorial(v).then(() => conFoco && v.querySelector('.cal [aria-pressed=true]')?.focus({preventScroll: true})).catch(fallo); };
  const calen = calendario(cal, d, hoy, primero, n => abrir(n, true)), cab = el('h2.dia-visto', {'aria-live': 'polite'}, nombreDia(d));
  const hay = new Set(r.hay || r.tramos.map(x => x.quien || NADIE)), filtro = filtroQuien(r.personas, hay, () => abrir(d));
  const tramos = r.tramos.filter(x => !quienVisto || (x.quien || NADIE) === quienVisto);
  const usos = tramos.filter(x => x.tipo === 'u'), total = usos.reduce((a, x) => a + x.hasta - x.desde, 0);
  const nota = !estado.capturas && el('div.nota', {}, el('p', {}, t('sin_capturas')), el('button.boton', {onclick: async ev => {
    // Las capturas salen de la misma imagen que la vista en vivo.
    const b = ev.currentTarget;
    if (estado.vivo === 'no' && !await ordenar({que: 'vivo', activo: true}, t('v_cargando'), b)) return;
    if (await ordenar({que: 'ajustes', capturas: true}, t('capturas_si'), b)) { await refrescar(); abrir(d); }
  }}, t('activar_capturas')));
  if (r.resumen) { v.replaceChildren(calen, resumenDeDia(cab, r, filtro), copia()); return; }
  if (!r.tramos.length) { v.replaceChildren(calen, el('div.linea', {}, cab, el('p', {}, t('vacio')), nota || ''), copia()); return; }
  if (!tramos.length) { v.replaceChildren(calen, el('div.linea', {}, cab, filtro, el('p', {}, t('vacio_quien'))), copia()); return; }

  const ini = d * DIA - estado.zona;
  const tira = el('div.tira', {'aria-hidden': 'true'});
  for (const x of tramos) {
    const i = el('i' + (x.tipo === 'b' ? '.b' : ''));
    i.style.left = (x.desde - ini) / DIA * 100 + '%';
    i.style.width = (x.hasta - x.desde) / DIA * 100 + '%';
    tira.append(i);
  }
  const horas = el('div.horas', {'aria-hidden': 'true'}, [0, 6, 12, 18, 24].map(h => el('span', {}, hm(h * 60 % 1440))));
  v.replaceChildren(calen, el('div.linea', {}, cab, filtro, el('p.total-dia', {}, t('total_dia', dur(total))), tira, horas, el('p.chico', {}, t('q_tira')), nota || '', el('ol.ratos', {}, juntar(tramos).reverse().map(x => rato(x, r.nombres, r.personas)))), copia());
}

/** Un día de hace más de un mes: ya no hay detalle, pero sí cuánto, en qué apps y a qué horas. */
function resumenDeDia(cab, {resumen: x, nombres}, filtro) {
  const apps = Object.entries(x.apps).sort((a, b) => b[1] - a[1]), total = apps.reduce((a, [, ms]) => a + ms, 0);
  return el('div.linea.resumen', {}, cab, filtro, el('p.total-dia', {}, t('total_dia', dur(total))), el('p.chico', {}, t('cal_resumen')),
    apps.length > 0 && el('section.tarjeta', {}, el('h2', {}, t('por_app')), el('ul.apps', {}, apps.map(([k, ms]) => filaApp({app: k, nombre: nombres[k] || k, ms, limite: -1}, ms / Math.max(1, apps[0][1]))))),
    total > 0 && el('section.tarjeta', {}, el('h2', {}, t('por_hora')), barras(x.horas.map((ms, h) => ({ms, eje: h % 6 === 0 ? enEje(h) : '', pista: hm(h * 60) + '–' + hm((h + 1) % 24 * 60) + ': ' + dur(ms)})), 0)),
    x.bloqueos > 0 && el('p.chico', {}, t('bloqueos') + ': ' + x.bloqueos));
}

/**
 * Un mes a la vista, de lunes a domingo, con los días que tienen información marcados. Las flechas
 * del teclado pasan de un día a otro. cal: día -> milisegundos vistos.
 */
function calendario(cal, visto, hoy, primero, abrir) {
  const caja = el('section.tarjeta.cal', {'aria-label': t('cal_titulo')});
  const mesDe = d => { const f = new Date(d * DIA); return f.getUTCFullYear() * 12 + f.getUTCMonth(); }, inicioDe = m => Date.UTC(Math.floor(m / 12), mod(m, 12), 1) / DIA;
  const cortos = t('dias').split(' '), largos = t('dias_largos').split(' ');
  const vacias = n => Array.from({length: n}, () => el('span', {'aria-hidden': 'true'}));
  function pintar(mes) {
    const ini = inicioDe(mes), fin = inicioDe(mes + 1), hueco = mod(ini + 3, 7);
    // Como en un grabador: « y » saltan un año; ‹ y ›, un mes. El salto de año se queda en el último mes que haya.
    const min = mesDe(primero), max = mesDe(hoy);
    const pasa = (k, cuanto, trazo, i) => {
      const a = Math.max(min, Math.min(max, mes + cuanto));
      return el('button', {'aria-label': t(k), title: t(k), disabled: a === mes, onclick: () => {
        pintar(a);
        const l = caja.querySelectorAll('.mes button');
        (l[i].disabled ? caja.querySelector('.mes button:enabled') : l[i])?.focus();
      }}, trazo);
    };
    const dias = Array.from({length: fin - ini}, (_, i) => {
      const d = ini + i, tiene = d in cal;
      return el('button.num' + (tiene ? '.con' : '') + (d === hoy ? '.hoy' : ''), {'data-d': d, disabled: !tiene && d !== hoy, tabindex: -1, 'aria-pressed': String(d === visto), 'aria-current': d === hoy ? 'date' : null,
        'aria-label': nombreDia(d) + ': ' + (tiene ? dur(cal[d]) : t('cal_sin')), onclick: () => abrir(d)}, i + 1);
    });
    // Con el tabulador se llega a un solo día; entre ellos se pasa con las flechas.
    const entra = dias.find(b => +b.dataset.d === visto && !b.disabled) || dias.filter(b => !b.disabled).pop();
    if (entra) entra.tabIndex = 0;
    const malla = el('div.malla', {role: 'group', 'aria-label': fecha(ini, {month: 'long', year: 'numeric'}), onkeydown: ev => {
      const paso = {ArrowLeft: -1, ArrowRight: 1, ArrowUp: -7, ArrowDown: 7}[ev.key];
      if (!paso) return;
      ev.preventDefault();
      let i = dias.indexOf(ev.target) + paso;
      while (dias[i] && dias[i].disabled) i += paso;
      if (dias[i]) { for (const b of dias) b.tabIndex = b === dias[i] ? 0 : -1; dias[i].focus(); }
    }}, cortos.map((x, i) => el('abbr', {title: largos[i], 'aria-hidden': 'true'}, x)), vacias(hueco), dias, vacias(mod(-hueco - dias.length, 7)));
    caja.replaceChildren(el('div.mes', {}, pasa('cal_anio_antes', -12, '«', 0), pasa('anterior', -1, '‹', 1), el('h2', {'aria-live': 'polite'}, fecha(ini, {month: 'long'}) + ' ' + fecha(ini, {year: 'numeric'})), pasa('siguiente', 1, '›', 2), pasa('cal_anio_despues', 12, '»', 3)), malla,
      el('p.chico.marca-cal', {}, el('i', {'aria-hidden': 'true'}), t(dias.some(b => b.classList.contains('con')) ? 'cal_con' : 'cal_nada')));
  }
  pintar(mesDe(visto));
  return caja;
}

/** Junta los trozos seguidos de una misma app sin título, para que la lista no se llene de cortes. */
function juntar(l) {
  const r = [];
  for (const x of l) {
    const a = r[r.length - 1];
    if (a && a.tipo === x.tipo && a.app === x.app && (a.titulo || '') === (x.titulo || '') && (a.quien || '') === (x.quien || '') && x.desde - a.hasta < 10 * MIN) {
      a.ms += x.hasta - x.desde; a.hasta = x.hasta; a.fotos = a.fotos.concat(x.fotos || []);
    } else r.push({...x, ms: x.hasta - x.desde, fotos: x.fotos || []});
  }
  return r.filter(x => x.tipo === 'b' || x.ms >= MIN / 2 || x.fotos.length);
}

function rato(x, nombres, personas) {
  if (x.tipo === 'b') return el('li', {}, el('span.cuando.num', {}, hora(x.desde)), el('div.que.b', {}, el('div', {}, t('bloqueo') + ': ' + t('b_' + x.app), x.quien && etiqueta(persona(personas, x.quien))), el('span.dura.num', {}, dur(x.ms))));
  const n = nombres[x.app] || x.app;
  return el('li', {}, el('span.cuando.num', {}, hora(x.desde)), el('div.todo', {}, el('div.que', {}, deApp(x.app), el('div', {}, el('b', {}, x.titulo || n), x.titulo && el('br'), x.titulo && el('small', {}, [x.canal, n].filter(Boolean).join(', ')), etiqueta(persona(personas, x.quien || NADIE))), el('span.dura.num', {}, dur(x.ms))),
    x.fotos.length > 0 && el('div.fotos', {}, x.fotos.map(f => el('button', {'aria-label': t('captura', hora(f * 1000)), onclick: () => ampliar(f, x.titulo || n)}, foto('/api/captura?id=' + f, {loading: 'lazy'}), el('time.num', {}, hora(f * 1000)))))));
}

function ampliar(f, titulo) {
  const d = el('dialog', {'aria-label': titulo, onclose: () => d.remove(), onclick: ev => { if (ev.target === d) d.close(); }}, foto('/api/captura?id=' + f), el('div.fila', {}, el('span.crece', {}, el('b', {}, titulo), el('br'), el('small', {}, t('captura', hora(f * 1000)))), el('button.boton', {onclick: () => d.close()}, t('cerrar'))));
  document.body.append(d);
  d.showModal();
}

/** Un botón con dos renglones: qué es y para qué sirve. */
const conNota = (texto, nota) => el('span.dos', {}, el('b', {}, t(texto)), el('small', {}, t(nota)));

/** Botones con su explicación al lado. pares: [botón, clave del texto, huecos] */
const botones = (...pares) => el('ul.botones', {}, pares.filter(Boolean).map(([b, k, ...v]) => el('li', {}, b, el('small', {}, t(k, ...v)))));

/** accion devuelve si salió bien; si no, la ventana queda abierta. */
function confirmar(titulo, texto, accion) {
  const d = el('dialog', {'aria-label': titulo, onclose: () => d.remove()}, el('h2', {}, titulo), el('p', {}, texto), el('p.mal', {role: 'alert'}), el('div.fila', {}, el('button.boton', {onclick: () => d.close()}, t('cancelar')), el('button.boton.rojo', {onclick: async ev => {
    const b = ev.currentTarget;
    b.disabled = true;
    try { if (await accion()) d.close(); } catch (e) { d.querySelector('.mal').textContent = mensaje(e); }
    b.disabled = false;
  }}, titulo)));
  document.body.append(d);
  d.showModal();
}

// ---- El nombre del TV ----

const direccion = () => location.protocol + '//' + aparato.red + (location.port ? ':' + location.port : '');
const porNombre = () => location.hostname === aparato.red;

/** El dibujo de la marca en el color de este TV. */
const figura = () => el('img.figura', {src: 'favicon-' + aparato.color + '.svg', alt: ''});

/** El color del TV tiñe la página entera, también la pestaña y la barra del navegador. */
function pintarColor(c) {
  if (document.documentElement.dataset.color === c) return;
  aparato.color = document.documentElement.dataset.color = c;
  for (const x of document.querySelectorAll('.figura, link[rel=icon]')) x[x.tagName === 'LINK' ? 'href' : 'src'] = 'favicon-' + c + '.svg';
  document.querySelector('meta[name=theme-color]').content = getComputedStyle(document.documentElement).getPropertyValue('--tv').trim();
}

async function conocer() {
  const s = await pedir('sesion');
  aparato = {nombre: s.nombre, usuario: s.usuario, red: s.red, color: aparato.color};
  pintarColor(s.color);
  document.title = s.nombre;
  // En el iPhone, el nombre que se propone para el icono: con varios TV se distinguen.
  document.querySelector('meta[name=apple-mobile-web-app-title]').content = s.nombre;
  return s;
}

/** Abre la dirección fija ya con la sesión: el navegador no la comparte entre las dos. */
async function pasar() {
  try {
    const r = await pedir('pase', {});
    location.href = direccion() + '/#pase-' + r.pase;
  } catch (e) { avisar(mensaje(e)); }
}

async function apagar() {
  await pedir('apagar', {});
  avisar(t('h_apagado'));
  refrescar();
  return true;
}

async function reiniciar() {
  await pedir('reiniciar', {});
  avisar(t('h_reiniciado'));
  return true;
}

// ---- Inicio ----

(async () => {
  const elegir = k => { if (TEXTOS[k]) { IDIOMA = k; T = TEXTOS[k]; document.documentElement.lang = k; } };
  elegir('en');
  elegir((navigator.language || '').slice(0, 2));
  // El código va tras el #, que el navegador no envía ni guarda en el TV.
  const codigo = /^#([A-HJ-NP-Z2-9]{8})$/.exec(location.hash);
  const pase = /^#pase-([0-9a-f]{64})$/.exec(location.hash);
  if (codigo || pase) history.replaceState(null, '', '/');
  try {
    // Si el pase venció, se entra con la contraseña.
    if (pase) await pedir('usar-pase', {pase: pase[1]}).catch(e => { if (e.clave === 'red') throw e; });
    const s = await conocer();
    if (codigo) entrada(true, codigo[1]); else if (s.dentro) await empezar(); else entrada(!s.creada);
  } catch (e) {
    if (e.clave !== 'red') throw e;
    document.getElementById('raiz').replaceChildren(el('main.entrada', {}, el('div', {}, el('h1', {}, t('sin_tv')), el('p', {}, t('sin_tv_d')))));
    setTimeout(() => location.reload(), 10000);
  }
})();
