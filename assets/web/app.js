// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// Control web de TV Timer. Sin bibliotecas. Los títulos vienen de internet, así que todo texto se
// pone con textContent; nunca se arma HTML con datos.
'use strict';

const MIN = 60000, HORA = 60 * MIN, DIA = 24 * HORA;
let T = TEXTOS.es, IDIOMA = 'es', pestana = 'ahora', estado = null, reloj = 0, rango = 7, diaVisto = null, aparato = {nombre: 'TV Timer', usuario: '', red: ''};

// ---- Piezas ----

const t = (k, ...v) => (T[k] || k).replace(/\{(\d)\}/g, (_, i) => v[i]);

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
  ahora: 'M3 5h18v12H3zM8 21h8', estadisticas: 'M5 20V11M12 20V4M19 20v-6', historial: 'M12 7v5l3 2M12 3a9 9 0 1 0 9 9M21 4v5h-5',
  reglas: 'M4 7h9M19 7h1M4 17h1M11 17h9M16 4v6M8 14v6', candado: 'M6 11h12v9H6zM8.5 11V8a3.5 3.5 0 0 1 7 0v3',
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
const hm = min => String(Math.floor(min / 60)).padStart(2, '0') + ':' + String(min % 60).padStart(2, '0');
const mod = (a, b) => (a % b + b) % b;
/** La hora es la del TV, aunque el celular esté en otra zona. */
const hora = ms => hm(Math.floor(mod(ms + estado.zona, DIA) / MIN));
const fecha = (d, f) => new Intl.DateTimeFormat(IDIOMA === 'pt' ? 'pt-BR' : IDIOMA, {timeZone: 'UTC', ...f}).format(new Date(d * DIA));
const nombreDia = d => {
  const f = fecha(d, {day: 'numeric', month: 'long'}), h = estado.dia;
  return d === h ? t('hoy_dia', f) : d === h - 1 ? t('ayer', f) : fecha(d, {weekday: 'long', day: 'numeric', month: 'long'});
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

const mensaje = e => e.clave === 'red' ? t('sin_tv') : e.clave === 'espera' ? t('e_espera', cuenta(e.datos.segundos * 1000)) : T['e_' + e.clave] ? t('e_' + e.clave) : t('e_otro');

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
    el('img', {src: 'icono.png', alt: ''}), el('h1', {}, t(crear ? 'crea' : 'entra', aparato.nombre)),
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

const PESTANAS = {ahora: verAhora, estadisticas: verEstadisticas, historial: verHistorial, reglas: verReglas};

function marco() {
  document.getElementById('raiz').replaceChildren(
    el('div.app', {}, el('header.cabeza', {}, el('img', {src: 'icono.png', alt: ''}), el('span', {}, aparato.nombre), el('small', {id: 'version'})), el('main', {id: 'vista'})),
    el('nav', {}, Object.keys(PESTANAS).map(k => el('button', {onclick: () => ir(k), 'data-k': k}, icono(k), t(k)))));
}

function ir(k) {
  pestana = k;
  for (const b of document.querySelectorAll('nav button')) {
    if (b.dataset.k === k) b.setAttribute('aria-current', 'page'); else b.removeAttribute('aria-current');
  }
  history.replaceState(null, '', '#' + k);
  window.scrollTo(0, 0);
  PESTANAS[k](document.getElementById('vista')).catch(fallo);
}

function fallo(e) {
  if (e.clave === 'sesion') return;
  if (!(e instanceof Falla)) throw e;
  document.getElementById('vista').replaceChildren(el('p.nota.mal', {role: 'alert'}, el('b', {}, mensaje(e)), el('br'), e.clave === 'red' ? t('sin_tv_d') : ''));
}

async function empezar() {
  estado = await pedir('estado');
  reloj = performance.now();
  marco();
  document.getElementById('version').textContent = estado.version;
  ir(PESTANAS[location.hash.slice(1)] ? location.hash.slice(1) : 'ahora');
}

async function refrescar() {
  try {
    const n = await pedir('estado');
    estado = n;
    reloj = performance.now();
    if (pestana === 'ahora') pintarAhora(document.getElementById('vista'));
  } catch (e) { if (pestana === 'ahora' || e.clave === 'sesion') fallo(e); }
}

// Solo pregunta mientras la página está a la vista.
setInterval(() => { if (estado && !document.hidden && pestana === 'ahora') refrescar(); }, 5000);
document.addEventListener('visibilitychange', () => { if (estado && !document.hidden) refrescar(); });
setInterval(() => { for (const f of document.querySelectorAll('[data-fin]')) f.textContent = f.dataset.antes.replace('{0}', cuenta(f.dataset.fin - (performance.now() - reloj))); }, 1000);

/** Texto con una cuenta que baja sola. Las largas se dejan en minutos. */
function bajando(tag, clave, ms, siempre) {
  if (ms > HORA && !siempre) return el(tag, {}, t(clave, dur(ms)));
  return el(tag + '.num', {'data-fin': ms, 'data-antes': clave ? T[clave] : '{0}'}, clave ? t(clave, cuenta(ms)) : cuenta(ms));
}

// ---- Ahora ----

async function verAhora(v) { pintarAhora(v); }

function pintarAhora(v) {
  // Con la vista a pantalla completa no se redibuja nada debajo.
  if (document.fullscreenElement) return;
  // Si alguien está eligiendo un tiempo, no se le cambia la pantalla.
  if (v.contains(document.activeElement) && document.activeElement.tagName === 'SELECT') return;
  const s = estado, libre = s.bloqueo === 'ninguno', soloApp = s.bloqueo === 'app', falta = s.abre - s.ahora;
  const vivo = libre && s.enUso && s.vivo === 'si' && !enVivo.falla, captura = libre && s.foto && s.ahora - s.foto * 1000 < 10 * MIN;
  const vidrio = el('div.vidrio');
  if (!s.enUso) vidrio.append(el('p.apagada', {}, t('apagado')));
  else if (!libre) {
    const c = icono('candado');
    c.setAttribute('class', 'icono');
    for (const [k, x] of [['fill', 'none'], ['stroke', '#FFC857'], ['stroke-width', '1.8']]) c.setAttribute(k, x);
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
    if (s.vivo === 'no') vidrio.append(el('button.boton', {onclick: async ev => { if (await ordenar({que: 'vivo', activo: true}, t('v_cargando'), ev.currentTarget)) enVivo.falla = ''; }}, t('v_ver')));
    else {
      const m = s.vivo === 'permiso' || s.vivo === 'adb' ? 'v_permiso' : enVivo.falla === 'vivo_negro' ? 'v_negro' : 'v_cargando';
      vidrio.append(el('p.dice', {}, t(m)));
      if (s.vivo === 'permiso') vidrio.append(el('button.boton', {onclick: ev => ordenar({que: 'vivo', activo: true, aviso: true}, t('v_pedido'), ev.currentTarget)}, t('v_otra')));
    }
  }

  seguirEnVivo();

  const sala = el('div.sala', {});
  if (!s.enUso) sala.append(el('h1', {}, t('apagado')), el('p', {}, libre ? t('apagado_d') : t('b_' + s.bloqueo)));
  else if (libre) {
    sala.append(el('h1', {}, s.app ? s.titulo || t('viendo', s.nombre) : t('inicio_tv')));
    if (s.titulo) sala.append(el('p', {}, [s.canal, s.nombre].filter(Boolean).join(', ')));
    if (s.suspendida) sala.append(el('p.suspendida', {}, t('suspendida', hora(s.suspendida))));
    else sala.append(s.unaMas > 0 ? bajando('p', 'quedan_programa', s.unaMas) : s.queda === null ? el('p', {}, t('sin_limite_ahora')) : bajando('p', 'quedan', s.queda));
  } else {
    const d = Math.floor((s.abre + s.zona) / DIA);
    sala.append(el('h1', {}, soloApp ? t('app_bloqueada', s.nombre) : t('bloqueado')),
      el('p', {}, s.abre < 0 ? t('solo_adulto') : falta < 20 * HORA ? t('abre', hora(s.abre)) : t('abre_dia', fecha(d, {weekday: 'long'}), hora(s.abre))));
  }

  const mando = el('div.mando');
  const orden = (o, k) => ev => ordenar(o, t(k), ev.currentTarget);
  if (s.suspendida) {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'suspender', activo: false}, 'h_reanudada')}, t('reanudar')),
      el('button.boton', {onclick: orden({que: 'bloquear'}, 'h_bloqueado')}, t('bloquear')));
  } else if (libre) {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'bloquear'}, 'h_bloqueado')}, icono('candado'), t('bloquear')));
    if (s.unaMas > 0) mando.append(el('button.boton', {onclick: orden({que: 'unaMas', min: 0}, 'h_cancelado')}, t('cancelar')));
    else {
      const m = el('select', {'aria-label': t('un_programa')}, [10, 15, 30, 45, 60, 90, 120].map(x => el('option', {value: x, selected: x === 30}, dur(x * MIN))));
      mando.append(el('div.programa', {}, el('span', {}, el('b', {}, t('un_programa')), el('br'), el('small', {}, t('un_programa_d'))), m,
        el('button.boton', {onclick: ev => ordenar({que: 'unaMas', min: +m.value}, t('h_programa'), ev.currentTarget)}, t('empezar'))));
    }
  } else {
    mando.append(el('button.boton.fuerte', {onclick: orden({que: 'conceder', min: -1}, 'h_quitado')}, t('quitar')),
      el('div.fila', {}, [15, 30, 60].map(x => el('button.boton', {onclick: orden({que: 'conceder', min: x}, 'h_dado')}, t('dar', dur(x * MIN))))));
  }
  if (!s.suspendida) mando.append(el('button.boton', {onclick: () => confirmar(t('suspender', dur(s.suspension * MIN)), t('suspender_d'), () => ordenar({que: 'suspender', activo: true}, t('h_suspendida')))}, t('suspender', dur(s.suspension * MIN))));
  mando.append(el('div.fila', {}, s.enUso && s.capturas && libre && el('button.boton', {onclick: orden({que: 'capturar'}, 'h_captura')}, t('capturar')),
    s.enUso && el('button.boton', {onclick: () => confirmar(t('apagar'), t('apagar_d'), apagar)}, t('apagar')),
    el('button.boton', {onclick: () => confirmar(t('reiniciar'), t('reiniciar_d'), reiniciar)}, t('reiniciar'))));

  const apps = s.apps.sort((a, b) => b.ms - a.ms), mayor = Math.max(1, ...apps.map(x => x.ms));
  v.replaceChildren(!s.protegido && el('p.nota.mal', {role: 'alert'}, t('faltan_permisos')) || '', el('div.ancho', {},
    el('section', {}, el('div.tele', {}, vidrio), sala, mando),
    el('section', {}, el('h2', {}, t('hoy')),
      el('p', {}, s.limiteTv >= 0 ? t('hoy_total', t('de_limite', dur(s.usadoTv), dur(s.limiteTv * MIN + s.extraTv))) : t('hoy_total', dur(s.usadoTv))),
      apps.length ? el('ul.apps', {}, apps.slice(0, 8).map(x => filaApp(x, x.limite > 0 ? x.ms / (x.limite * MIN) : x.ms / mayor))) : s.vistoTv < MIN && el('p.chico', {}, t('nada_hoy')),
      s.vistoTv - s.usadoTv >= MIN && el('p.chico', {}, t('cero_visto', dur(s.vistoTv))),
      el('button.boton', {onclick: () => confirmar(t('cero'), t('cero_d'), () => ordenar({que: 'ponerEnCero'}, t('cero_listo')))}, t('cero')))));
}

// La pantalla del TV, cuadro a cuadro. Solo se pide con la página a la vista: el TV no copia si nadie mira.
const enVivo = {img: null, url: '', activo: false, falla: ''};

function seguirEnVivo() {
  const toca = () => estado && !document.hidden && pestana === 'ahora' && estado.enUso && estado.bloqueo === 'ninguno' && estado.vivo !== 'no';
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
          if (primera) pintarAhora(document.getElementById('vista'));
        } else {
          const antes = enVivo.falla;
          enVivo.falla = (await r.json().catch(() => ({}))).error || 'otro';
          espera = 4000;
          if (antes !== enVivo.falla && toca()) pintarAhora(document.getElementById('vista'));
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

// ---- Estadísticas ----

async function verEstadisticas(v) {
  const e = await pedir('estadisticas?dias=' + rango);
  if (pestana !== 'estadisticas') return;
  const dias = e.dias.map(d => ({...d, ms: Object.values(d.apps).reduce((a, b) => a + b, 0)}));
  // El promedio cuenta desde el primer día con datos: antes no había historial.
  const desde = dias.findIndex(d => d.ms > 0), con = desde < 0 ? [] : dias.slice(desde), total = con.reduce((a, d) => a + d.ms, 0);
  const cambiar = n => el('button', {'aria-pressed': String(rango === n), onclick: () => { rango = n; verEstadisticas(v).catch(fallo); }}, t({7: 'semana', 31: 'mes', 90: 'trimestre', 365: 'anio'}[n]));
  const cabeza = el('div.fila', {}, el('div.elige', {role: 'group', 'aria-label': t('estadisticas')}, [7, 31, 90, 365].map(cambiar)), el('button.boton', {onclick: ev => descargarInforme(ev.currentTarget)}, t('informe')));
  if (!con.length) { v.replaceChildren(cabeza, el('p.nota', {style: null}, t('sin_datos'))); v.lastChild.style.marginTop = '16px'; return; }
  const mas = con.reduce((a, b) => b.ms > a.ms ? b : a), porApp = {};
  for (const d of dias) for (const [k, x] of Object.entries(d.apps)) porApp[k] = (porApp[k] || 0) + x;
  const apps = Object.entries(porApp).sort((a, b) => b[1] - a[1]), corta = d => fecha(d, {day: 'numeric', month: 'short'});
  const lista = el('ul.apps');
  const pintar = n => lista.replaceChildren(...apps.slice(0, n).map(([k, ms]) => filaApp({app: k, nombre: e.nombres[k] || k, ms, limite: -1}, ms / apps[0][1])));
  pintar(8);
  v.replaceChildren(cabeza,
    el('dl.cifras', {}, [['promedio', dur(total / con.length)], ['total', dur(total)], ['mas_dia', fecha(mas.dia, rango > 31 ? {day: 'numeric', month: 'short'} : {weekday: 'short', day: 'numeric'})]].map(([k, x]) => el('div', {}, el('dt', {}, t(k)), el('dd', {}, x)))),
    el('section', {}, el('h2', {}, t(rango > 90 ? 'por_mes' : rango > 31 ? 'por_semana' : 'por_dia')),
      barras(agrupar(rango > 31 ? con : dias, rango).map(b => ({...b, abrir: b.dia === undefined ? null : () => { diaVisto = b.dia; ir('historial'); }})), estado.limiteTv > 0 ? estado.limiteTv * MIN : 0),
      tabla([t('dia'), t('tiempo'), t('bloqueos')], [...con].reverse().map(d => [estado.dia - d.dia > 30 ? fecha(d.dia, {day: 'numeric', month: 'short', year: 'numeric'}) : el('button.enlace', {onclick: () => { diaVisto = d.dia; ir('historial'); }}, fecha(d.dia, {weekday: 'short', day: 'numeric', month: 'short'})), dur(d.ms), d.bloqueos]))),
    el('section', {}, el('h2', {}, t('por_app')), lista, apps.length > 8 && el('button.enlace', {onclick: ev => { pintar(apps.length); ev.currentTarget.remove(); }}, t('ver_mas'))),
    el('section', {}, el('h2', {}, t('por_hora')),
      barras(e.horas.map((ms, h) => ({ms, eje: h % 6 === 0 ? hm(h * 60) : '', pista: hm(h * 60) + '–' + hm((h + 1) % 24 * 60) + ': ' + dur(ms)})), 0),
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

async function descargarInforme(boton) {
  boton.disabled = true;
  avisar(t('informe_va'));
  try {
    const r = await crearInforme(rango);
    if (r) descargar(r.pdf, r.nombre);
    avisar(t(r ? 'informe_listo' : 'informe_sin'));
  } catch (e) {
    if (!(e instanceof Falla)) throw e;
    if (e.clave !== 'sesion') avisar(mensaje(e));
  } finally { boton.disabled = false; }
}

// ---- Copia del historial ----

function copia() {
  const archivo = el('input', {type: 'file', accept: '.json,application/json', hidden: true, onchange: () => {
    const f = archivo.files[0];
    archivo.value = '';
    if (f) importar(f);
  }});
  return el('section', {}, el('h2', {}, t('copia')), el('p.chico', {}, t('copia_d')),
    el('div.fila', {}, el('a.boton', {href: '/api/exportar', download: ''}, t('exportar')), el('button.boton', {onclick: () => archivo.click()}, t('importar')), archivo));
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
function barras(datos, limite) {
  const W = Math.max(300, Math.min(640, document.getElementById('vista').clientWidth)), H = 200, X = 44, Y = 10, alto = H - Y - 26, max = Math.max(limite, MIN, ...datos.map(d => d.ms));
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
  const hoy = estado.dia, d = diaVisto === null ? hoy : Math.max(hoy - 30, Math.min(hoy, diaVisto));
  const r = await pedir('historial?dia=' + d);
  if (pestana !== 'historial') return;
  const abrir = n => { diaVisto = n; verHistorial(v).catch(fallo); };
  const elige = el('select', {'aria-label': t('dia'), onchange: ev => abrir(+ev.target.value)}, Array.from({length: 31}, (_, i) => el('option', {value: hoy - i, selected: hoy - i === d}, nombreDia(hoy - i))));
  const cab = el('div.dias', {}, el('button', {'aria-label': t('anterior'), disabled: d <= hoy - 30, onclick: () => abrir(d - 1)}, '‹'), elige, el('button', {'aria-label': t('siguiente'), disabled: d >= hoy, onclick: () => abrir(d + 1)}, '›'));
  const usos = r.tramos.filter(x => x.tipo === 'u'), total = usos.reduce((a, x) => a + x.hasta - x.desde, 0);
  const nota = !estado.capturas && el('div.nota', {}, el('p', {}, t('sin_capturas')), el('button.boton', {onclick: async ev => {
    // Las capturas salen de la misma imagen que la vista en vivo.
    const b = ev.currentTarget;
    if (estado.vivo === 'no' && !await ordenar({que: 'vivo', activo: true}, t('v_cargando'), b)) return;
    if (await ordenar({que: 'ajustes', capturas: true}, t('capturas_si'), b)) { await refrescar(); abrir(d); }
  }}, t('activar_capturas')));
  if (!r.tramos.length) { v.replaceChildren(cab, el('p', {}, t('vacio')), nota || '', copia()); return; }

  // El día empieza a las 4:00 (o la hora elegida en el TV), no a medianoche.
  const ini = d * DIA + estado.inicioDia * MIN - estado.zona;
  const tira = el('div.tira', {'aria-hidden': 'true'});
  for (const x of r.tramos) {
    const i = el('i' + (x.tipo === 'b' ? '.b' : ''));
    i.style.left = (x.desde - ini) / DIA * 100 + '%';
    i.style.width = (x.hasta - x.desde) / DIA * 100 + '%';
    tira.append(i);
  }
  const horas = el('div.horas', {'aria-hidden': 'true'}, [0, 6, 12, 18, 24].map(h => el('span', {}, hm(mod(estado.inicioDia + h * 60, 1440)))));
  v.replaceChildren(cab, el('p', {}, t('total_dia', dur(total))), tira, horas, nota || '', el('ol.ratos', {}, juntar(r.tramos).reverse().map(x => rato(x, r.nombres))), copia());
  v.children[1].style.marginBottom = '8px';
}

/** Junta los trozos seguidos de una misma app sin título, para que la lista no se llene de cortes. */
function juntar(l) {
  const r = [];
  for (const x of l) {
    const a = r[r.length - 1];
    if (a && a.tipo === x.tipo && a.app === x.app && (a.titulo || '') === (x.titulo || '') && x.desde - a.hasta < 10 * MIN) {
      a.ms += x.hasta - x.desde; a.hasta = x.hasta; a.fotos = a.fotos.concat(x.fotos || []);
    } else r.push({...x, ms: x.hasta - x.desde, fotos: x.fotos || []});
  }
  return r.filter(x => x.tipo === 'b' || x.ms >= MIN / 2 || x.fotos.length);
}

function rato(x, nombres) {
  if (x.tipo === 'b') return el('li', {}, el('span.cuando.num', {}, hora(x.desde)), el('div.que.b', {}, el('div', {}, t('bloqueo') + ': ' + t('b_' + x.app)), el('span.dura.num', {}, dur(x.ms))));
  const n = nombres[x.app] || x.app;
  return el('li', {}, el('span.cuando.num', {}, hora(x.desde)), el('div.todo', {}, el('div.que', {}, deApp(x.app), el('div', {}, el('b', {}, x.titulo || n), x.titulo && el('br'), x.titulo && el('small', {}, [x.canal, n].filter(Boolean).join(', '))), el('span.dura.num', {}, dur(x.ms))),
    x.fotos.length > 0 && el('div.fotos', {}, x.fotos.map(f => el('button', {'aria-label': t('captura', hora(f * 1000)), onclick: () => ampliar(f, x.titulo || n)}, foto('/api/captura?id=' + f, {loading: 'lazy'}), el('time.num', {}, hora(f * 1000)))))));
}

function ampliar(f, titulo) {
  const d = el('dialog', {'aria-label': titulo, onclose: () => d.remove(), onclick: ev => { if (ev.target === d) d.close(); }}, foto('/api/captura?id=' + f), el('div.fila', {}, el('span.crece', {}, el('b', {}, titulo), el('br'), el('small', {}, t('captura', hora(f * 1000)))), el('button.boton', {onclick: () => d.close()}, t('cerrar'))));
  document.body.append(d);
  d.showModal();
}

// ---- Reglas ----

const LIMITES = [-1, 0, 15, 30, 45, 60, 75, 90, 105, 120, 150, 180, 210, 240, 300, 360, 480];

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
  const b = el('button.llave', {role: 'switch', 'aria-checked': String(valor), 'aria-label': texto, onclick: async () => {
    const n = b.getAttribute('aria-checked') !== 'true';
    if (await cambiar(n)) b.setAttribute('aria-checked', String(n));
  }});
  return el('div.campo', {}, el('span', {}, texto, nota && el('br'), nota && el('small', {}, nota)), b);
}

async function verReglas(v) {
  const a = await pedir('ajustes');
  if (pestana !== 'reglas') return;
  const guardar = (f, b) => ordenar({que: 'ajustes', ...f}, t('guardado'), b);
  const boton = f => el('button.boton', {onclick: ev => guardar(f(), ev.currentTarget)}, t('guardar'));
  const minutos = (l, x) => el('select', {}, (l.includes(x) ? l : [...l, x].sort((p, q) => p - q)).map(m => el('option', {value: m, selected: m === x}, dur(m * MIN))));
  const tv = semana(a.tv, t('r_tv')), ses = minutos([5, 10, 15, 20, 30, 45, 60, 90, 120, 180], a.sesion), des = minutos([15, 30, 60, 90, 120, 180, 240, 360, 480], a.descanso);

  const noches = ['n_semana', 'n_viernes', 'n_sabado', 'n_domingo'].map((k, i) => {
    const de = el('input', {type: 'time', 'aria-label': t(k) + ', ' + t('de'), valor: hm(a.duerme[i] < 0 ? 1260 : a.duerme[i])}), hasta = el('input', {type: 'time', 'aria-label': t(k) + ', ' + t('a'), valor: hm(a.despierta[i])});
    const horas = el('div.noche', {hidden: a.duerme[i] < 0}, el('label', {}, el('small', {}, t('de')), de), el('label', {}, el('small', {}, t('a')), hasta));
    const min = x => x.value ? +x.value.slice(0, 2) * 60 + +x.value.slice(3, 5) : 0;
    let si = a.duerme[i] >= 0;
    return {caja: el('div', {}, llave(t(k), '', si, async n => { si = n; horas.hidden = !n; return true; }), horas), duerme: () => si ? min(de) : -1, despierta: () => min(hasta)};
  });

  const lista = el('ul.lista'), busca = el('input', {type: 'search', placeholder: t('busca'), 'aria-label': t('busca'), oninput: () => pintar()});
  busca.style.width = '100%';
  const dice = x => x.comoYoutube && !x.limite ? t('como_youtube') : !x.limite ? t('sin_limite') : x.limite.every(m => m === x.limite[0]) ? (x.limite[0] === 0 ? t('bloqueada') : dur(x.limite[0] * MIN)) : t('varia');
  function pintar() {
    const q = busca.value.trim().toLowerCase();
    lista.replaceChildren(...a.apps.filter(x => x.nombre.toLowerCase().includes(q)).sort((x, y) => !x.limite - !y.limite || x.nombre.localeCompare(y.nombre)).map(x => {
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
      return el('li', {}, b, dentro);
    }));
  }
  pintar();

  const nombre = el('input', {type: 'text', maxlength: 30, required: true, autocomplete: 'off', valor: a.nombre}), dura = minutos([15, 30, 60, 90, 120, 180, 240, 300, 360, 480, 720], a.suspension);
  const guardarNombre = async b => {
    if (!nombre.value.trim() || !await guardar({nombre: nombre.value}, b)) return;
    await conocer();
    document.querySelector('.cabeza span').textContent = aparato.nombre;
    ir('reglas');
  };

  const usuario = el('input', {type: 'text', maxlength: 30, autocomplete: 'off', autocapitalize: 'none', spellcheck: 'false', valor: aparato.usuario});
  const guardarUsuario = async b => {
    if (!usuario.value.trim() || !await guardar({usuario: usuario.value}, b)) return;
    await conocer();
    usuario.value = aparato.usuario;
  };

  v.replaceChildren(
    el('section', {}, el('h2', {}, t('r_nombre')), el('p.chico', {}, t('r_nombre_d')), el('label.campo', {}, el('span', {}, t('nombre')), nombre),
      el('p', {}, t('fija'), ' ', el('b.direccion', {}, direccion())), el('div.fila', {}, el('button.boton', {onclick: ev => guardarNombre(ev.currentTarget)}, t('guardar')), !porNombre() && el('button.boton', {onclick: pasar}, t('abrir_fija')))),
    el('section', {}, el('h2', {}, t('r_suspender')), el('p.chico', {}, t('suspender_d')), el('label.campo', {}, el('span', {}, t('dura')), dura), boton(() => ({suspension: +dura.value}))),
    el('section', {}, el('h2', {}, t('r_tv')), el('p.chico', {}, t('r_tv_d')), tv.caja, boton(() => ({tv: tv.valor()}))),
    el('section', {}, el('h2', {}, t('r_youtube')), llave(t('activo'), t('r_youtube_d'), a.ciclo, n => guardar({ciclo: n})), el('label.campo', {}, el('span', {}, t('sesion')), ses), el('label.campo', {}, el('span', {}, t('descanso')), des), boton(() => ({sesion: +ses.value, descanso: +des.value}))),
    el('section', {}, el('h2', {}, t('r_dormir')), el('p.chico', {}, t('dormir_d')), noches.map(x => x.caja), boton(() => ({duerme: noches.map(x => x.duerme()), despierta: noches.map(x => x.despierta())}))),
    el('section', {}, el('h2', {}, t('r_apps')), busca, lista),
    el('section', {}, el('h2', {}, t('r_contenido')),
      llave(t('v_ver'), t('v_d'), a.vivo, n => ordenar({que: 'vivo', activo: n}, t('guardado'))),
      llave(t('capturas'), t('capturas_d'), a.capturas, n => guardar({capturas: n})),
      a.completa ? llave(t('shorts'), '', a.sinShorts, n => guardar({sinShorts: n})) : el('p.chico', {}, t('directa')),
      el('button.boton.rojo', {onclick: () => confirmar(t('borrar'), t('borrar_d'), () => ordenar({que: 'borrarHistorial'}, t('borrado')))}, t('borrar'))),
    el('section', {}, el('h2', {}, t('r_sesion')), el('label.campo', {}, el('span', {}, t('usuario')), usuario), el('button.boton', {onclick: ev => guardarUsuario(ev.currentTarget)}, t('guardar_usuario')), el('p.chico', {}, t('cambiar_clave')), el('div.fila', {}, ['salir', 'salir_todas'].map(k => el('button.boton', {onclick: async () => { try { await pedir(k.replace('_', '-'), {}); } catch (e) { avisar(mensaje(e)); return; } entrada(); }}, t(k))))));
  for (const b of v.querySelectorAll('section > .boton, .dentro + .boton')) b.style.marginTop = '10px';
}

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

const direccion = () => 'http://' + aparato.red + (location.port ? ':' + location.port : '');
const porNombre = () => location.hostname === aparato.red;

async function conocer() {
  const s = await pedir('sesion');
  aparato = {nombre: s.nombre, usuario: s.usuario, red: s.red};
  document.title = s.nombre;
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
