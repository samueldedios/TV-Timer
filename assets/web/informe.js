// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// Informe en PDF para los padres, en láminas de 16:9. Se arma en este navegador: ningún dato sale
// de la red de casa. Usa las piezas de app.js.
'use strict';

// ---- PDF: lo justo para dibujar formas, una imagen y texto con la letra de la app ----

/** Anchos y dibujos de una fuente TrueType con tabla de caracteres de formato 4. */
class Letra {
  constructor(datos) {
    const v = this.v = new DataView(datos), tablas = {};
    this.datos = new Uint8Array(datos);
    for (let i = 0; i < v.getUint16(4); i++) {
      const p = 12 + i * 16;
      tablas[String.fromCharCode(...this.datos.subarray(p, p + 4))] = v.getUint32(p + 8);
    }
    this.em = v.getUint16(tablas.head + 18);
    this.sube = v.getInt16(tablas.hhea + 4) * 1000 / this.em;
    this.baja = v.getInt16(tablas.hhea + 6) * 1000 / this.em;
    this.medidas = v.getUint16(tablas.hhea + 34);
    this.hmtx = tablas.hmtx;
    for (let i = 0; i < v.getUint16(tablas.cmap + 2); i++) {
      const p = tablas.cmap + v.getUint32(tablas.cmap + 8 + i * 8);
      if (v.getUint16(p) === 4) this.mapa = p;
    }
    this.usados = new Map();
  }

  /** Número del dibujo de un carácter; 0 si la fuente no lo tiene. */
  dibujo(c) {
    const v = this.v, p = this.mapa, n = v.getUint16(p + 6);
    for (let i = 0; i < n; i += 2) {
      if (c > v.getUint16(p + 14 + i)) continue;
      const ini = v.getUint16(p + 16 + n + i), suma = v.getUint16(p + 16 + 2 * n + i), d = p + 16 + 3 * n + i, salto = v.getUint16(d);
      if (c < ini) return 0;
      if (!salto) return c + suma & 0xFFFF;
      const g = v.getUint16(d + salto + 2 * (c - ini));
      return g ? g + suma & 0xFFFF : 0;
    }
    return 0;
  }

  ancho(g) { return this.v.getUint16(this.hmtx + 4 * Math.min(g, this.medidas - 1)) * 1000 / this.em; }

  /** Los dibujos de un texto. Lo que la fuente no tiene, como un emoji, se omite. */
  leer(s) {
    const r = [];
    for (const x of String(s).normalize('NFC').replace(/\s+/g, ' ')) {
      const c = x.codePointAt(0), g = c < 0x10000 ? this.dibujo(c) : 0;
      if (g) { r.push(g); this.usados.set(g, c); }
    }
    return r;
  }

  medir(s, cuerpo) { return this.leer(s).reduce((a, g) => a + this.ancho(g), 0) * cuerpo / 1000; }
}

/** Las medidas van en puntos desde la esquina superior izquierda. */
class Pdf {
  constructor(letra, w, h) { Object.assign(this, {letra, w, h, paginas: [], fotos: []}); }

  pagina(fondo) { this.paginas.push([]); this.caja(0, 0, this.w, this.h, fondo); }
  pon(s) { this.paginas[this.paginas.length - 1].push(s); }
  static n(x) { return String(Math.round(x * 100) / 100); }
  static color(c) { return [1, 3, 5].map(i => Pdf.n(parseInt(c.slice(i, i + 2), 16) / 255)).join(' '); }

  /** r redondea las cuatro esquinas; con "lado", solo las de la derecha o las de arriba. */
  caja(x, y, w, h, color, r = 0, lado = '') {
    if (w <= 0 || h <= 0) return;
    const n = Pdf.n, a = this.h - y, b = a - h, d = x + w;
    r = Math.min(r, w / (lado === 'derecha' ? 1 : 2), h / (lado === 'arriba' ? 1 : 2));
    if (!r) { this.pon(`${Pdf.color(color)} rg ${n(x)} ${n(b)} ${n(w)} ${n(h)} re f`); return; }
    const k = r * .4477, ai = lado === 'derecha' ? 0 : r, bi = lado ? 0 : r, bd = lado === 'arriba' ? 0 : r, q = (...v) => v.map(n).join(' ') + ' c';
    this.pon([Pdf.color(color) + ' rg', n(x + ai) + ' ' + n(a) + ' m', n(d - r) + ' ' + n(a) + ' l', q(d - k, a, d, a - k, d, a - r),
      n(d) + ' ' + n(b + bd) + ' l', bd ? q(d, b + k, d - k, b, d - r, b) : '', n(x + bi) + ' ' + n(b) + ' l', bi ? q(x + k, b, x, b + k, x, b + r) : '',
      n(x) + ' ' + n(a - ai) + ' l', ai ? q(x, a - k, x + k, a, x + r, a) : '', 'f'].filter(Boolean).join(' '));
  }

  linea(x1, y1, x2, y2, color, grueso = 1, rayas = '') {
    const n = Pdf.n;
    this.pon(`${Pdf.color(color)} RG ${grueso} w [${rayas}] 0 d ${n(x1)} ${n(this.h - y1)} m ${n(x2)} ${n(this.h - y2)} l S`);
  }

  /** y es la línea base. donde: 0 desde x, .5 centrado en x, 1 hasta x. */
  texto(s, x, y, cuerpo, color, donde = 0) {
    const g = this.letra.leer(s);
    if (!g.length) return;
    this.pon(`BT /L ${cuerpo} Tf ${Pdf.color(color)} rg ${Pdf.n(x - donde * this.letra.medir(s, cuerpo))} ${Pdf.n(this.h - y)} Td <${g.map(i => i.toString(16).padStart(4, '0')).join('')}> Tj ET`);
  }

  /** Recorta con puntos suspensivos lo que no cabe. */
  corto(s, w, cuerpo) {
    if (this.letra.medir(s, cuerpo) <= w) return s;
    let r = [...s];
    while (r.length && this.letra.medir(r.join('').trimEnd() + '…', cuerpo) > w) r.pop();
    return r.join('').trimEnd() + '…';
  }

  /** Texto en varios renglones. Devuelve la línea base que seguiría. */
  parrafo(s, x, y, w, cuerpo, color, alto = cuerpo * 1.35) {
    // Una duración o un porcentaje no se parten entre dos renglones.
    s = String(s).replace(/(\d) (?=h\b|min\b|%)/g, '$1\u00a0').replace(/\bh (?=\d+\u00a0min)/g, 'h\u00a0');
    let r = '';
    for (const p of s.split(' ')) {
      if (r && this.letra.medir(r + ' ' + p, cuerpo) > w) { this.texto(r, x, y, cuerpo, color); y += alto; r = p; } else r = r ? r + ' ' + p : p;
    }
    if (r) { this.texto(r, x, y, cuerpo, color); y += alto; }
    return y;
  }

  /** f: {datos: JPEG, w, h} */
  imagen(f, x, y, w, h) {
    this.fotos.push(f);
    this.pon(`q ${Pdf.n(w)} 0 0 ${Pdf.n(h)} ${Pdf.n(x)} ${Pdf.n(this.h - y - h)} cm /I${this.fotos.length} Do Q`);
  }

  terminar(titulo, idioma) {
    const partes = [], donde = [], ascii = s => Uint8Array.from(s, c => c.charCodeAt(0));
    let largo = 0;
    const suma = x => { const b = typeof x === 'string' ? ascii(x) : x; partes.push(b); largo += b.length; };
    const objeto = (s, datos) => {
      donde.push(largo);
      suma(donde.length + ' 0 obj\n' + (datos ? s.replace('>>', '/Length ' + datos.length + '>>') : s));
      if (datos) { suma('\nstream\n'); suma(datos); suma('\nendstream'); }
      suma('\nendobj\n');
      return donde.length;
    };
    const u16 = s => '<FEFF' + [...Array(s.length).keys()].map(i => s.charCodeAt(i).toString(16).padStart(4, '0')).join('') + '>';
    const l = this.letra, g = [...l.usados.keys()].sort((a, b) => a - b), hex = x => x.toString(16).padStart(4, '0');
    // El 1 y el 2 se escriben al final, pero su número se necesita antes.
    const total = this.paginas.length, F = 3, primera = F + 5 + this.fotos.length;
    suma('%PDF-1.7\n%\u00e2\u00e3\u00cf\u00d3\n');
    objeto(`<</Type/Catalog/Pages 2 0 R/Lang(${idioma})/ViewerPreferences<</DisplayDocTitle true>>/PageLayout/SinglePage>>`);
    objeto(`<</Type/Pages/Count ${total}/Kids[${this.paginas.map((_, i) => primera + i * 2 + ' 0 R').join(' ')}]>>`);
    objeto(`<</Type/Font/Subtype/Type0/BaseFont/TVTIME+Nunito/Encoding/Identity-H/DescendantFonts[${F + 1} 0 R]/ToUnicode ${F + 4} 0 R>>`);
    objeto(`<</Type/Font/Subtype/CIDFontType2/BaseFont/TVTIME+Nunito/CIDSystemInfo<</Registry(Adobe)/Ordering(Identity)/Supplement 0>>/CIDToGIDMap/Identity/FontDescriptor ${F + 2} 0 R/W[${g.map(i => i + '[' + Math.round(l.ancho(i)) + ']').join('')}]>>`);
    objeto(`<</Type/FontDescriptor/FontName/TVTIME+Nunito/Flags 4/FontBBox[-300 -400 1300 1100]/ItalicAngle 0/Ascent ${Math.round(l.sube)}/Descent ${Math.round(l.baja)}/CapHeight 705/StemV 150/FontFile2 ${F + 3} 0 R>>`);
    objeto(`<</Length1 ${l.datos.length}>>`, l.datos);
    const filas = [];
    for (let i = 0; i < g.length; i += 100) filas.push(g.slice(i, i + 100));
    objeto('<<>>', ascii('/CIDInit/ProcSet findresource begin 12 dict begin begincmap/CMapName/TV def/CMapType 2 def\n1 begincodespacerange<0000><FFFF>endcodespacerange\n'
      + filas.map(f => f.length + ' beginbfchar\n' + f.map(i => `<${hex(i)}><${hex(l.usados.get(i))}>`).join('\n') + '\nendbfchar\n').join('') + 'endcmap end end'));
    this.fotos.forEach(f => objeto(`<</Type/XObject/Subtype/Image/Width ${f.w}/Height ${f.h}/ColorSpace/DeviceRGB/BitsPerComponent 8/Filter/DCTDecode>>`, f.datos));
    const fotos = this.fotos.map((_, i) => `/I${i + 1} ${F + 5 + i} 0 R`).join('');
    this.paginas.forEach((p, i) => {
      objeto(`<</Type/Page/Parent 2 0 R/MediaBox[0 0 ${this.w} ${this.h}]/Contents ${primera + i * 2 + 1} 0 R/Resources<</Font<</L ${F} 0 R>>${fotos ? '/XObject<<' + fotos + '>>' : ''}>>>>`);
      objeto('<<>>', ascii(p.join('\n')));
    });
    const info = objeto(`<</Title${u16(titulo)}/Creator(TV Timer)>>`), xref = largo;
    suma(`xref\n0 ${donde.length + 1}\n0000000000 65535 f \n` + donde.map(d => String(d).padStart(10, '0') + ' 00000 n \n').join(''));
    suma(`trailer\n<</Size ${donde.length + 1}/Root 1 0 R/Info ${info} 0 R>>\nstartxref\n${xref}\n%%EOF\n`);
    return new Blob(partes, {type: 'application/pdf'});
  }
}

// ---- Lo que dicen los datos ----

const NOCHE = [21, 22, 23, 0, 1, 2, 3];

/** Resume un periodo. previo puede no tener datos. */
function analizar(e, previo, reglas) {
  const conTotal = x => x.dias.map(d => ({...d, ms: Object.values(d.apps).reduce((a, b) => a + b, 0)}));
  const desde = l => { const i = l.findIndex(d => d.ms > 0); return i < 0 ? [] : l.slice(i); };
  const suma = l => l.reduce((a, d) => a + d.ms, 0), media = l => l.length ? suma(l) / l.length : 0;
  const todos = conTotal(e), dias = desde(todos), antes = desde(conTotal(previo)), total = suma(dias), apps = {};
  for (const d of dias) for (const [k, x] of Object.entries(d.apps)) apps[k] = (apps[k] || 0) + x;
  const semana = [0, 1, 2, 3, 4, 5, 6].map(i => dias.filter(d => d.semana === i)), horas = e.horas, limite = d => reglas.tv[d.semana];
  return {
    todos, dias, total, media: media(dias), horas,
    // Con menos de la mitad de los días, comparar confunde más de lo que ayuda.
    antes: antes.length * 2 >= todos.length ? media(antes) : 0,
    mayor: dias.reduce((a, b) => b.ms > a.ms ? b : a, dias[0]),
    apps: Object.entries(apps).filter(x => x[1] >= MIN / 2).sort((a, b) => b[1] - a[1]).map(([k, ms]) => ({nombre: e.nombres[k] || k, ms, parte: ms / total})),
    semana: semana.map(media), laborables: media(semana.slice(0, 5).flat()), finde: media(semana.slice(5).flat()),
    comparable: semana.slice(0, 5).flat().length > 0 && semana.slice(5).flat().length > 0,
    pico: horas.indexOf(Math.max(...horas)), noche: NOCHE.reduce((a, h) => a + horas[h], 0) / Math.max(1, total),
    conLimite: dias.filter(d => limite(d) >= 0).length, pasados: dias.filter(d => limite(d) >= 0 && d.ms > (limite(d) + 1) * MIN).length,
    bloqueos: dias.reduce((a, d) => a + d.bloqueos, 0), motivos: Object.entries(e.motivos).sort((a, b) => b[1] - a[1]),
    videos: e.videos.filter(x => x[1] >= MIN), canales: e.canales.filter(x => x[1] >= MIN), reglas,
  };
}

const porciento = x => { const n = Math.round(x * 100); return (n < 1 && x > 0 ? '<1' : n) + ' %'; };

/** Preguntas que salen de los datos, las tres más útiles. */
function preguntas(d) {
  const r = [];
  if (d.comparable && d.finde > d.laborables * 1.3) r.push(t('i_p_finde', dur(d.finde), dur(d.laborables)));
  if (d.noche >= .1) r.push(t('i_p_noche', porciento(d.noche), hm(1260)));
  if (d.pasados > 0) r.push(t('i_p_limite', d.pasados, d.conLimite));
  if (d.apps[0].parte >= .4) r.push(t('i_p_app', d.apps[0].nombre, porciento(d.apps[0].parte)));
  return [...r, t('i_p_juntos'), t('i_p_plan')].slice(0, 3);
}

/** Lo principal del periodo: [cifra, explicación]. Lo usan el PDF y la página. */
function hechos(d) {
  const datos = [];
  if (d.antes) {
    const c = d.media / d.antes - 1;
    datos.push(Math.abs(c) < .05 ? [t('i_igual'), t('i_igual_d', dur(d.antes))] : [(c > 0 ? '+' : '–') + porciento(Math.abs(c)), t(c > 0 ? 'i_mas' : 'i_menos', dur(d.antes))]);
  }
  if (d.conLimite) datos.push([t('i_de', d.pasados, d.conLimite), t(d.pasados ? 'i_pasados' : 'i_ninguno')]);
  datos.push([porciento(d.apps[0].parte), t('i_app', d.apps[0].nombre)]);
  datos.push([hm(d.pico * 60), t('i_pico', hm(d.pico * 60), hm((d.pico + 1) % 24 * 60))]);
  datos.push([porciento(d.noche), t('i_noche', hm(1260))]);
  if (!d.antes) datos.push([dur(d.total), t('i_total', d.dias.length)]);
  return datos.slice(0, 5);
}

// ---- Las láminas ----

const PALETAS = [
  {fondo: '#FFFFFF', portada: '#F2F6F7', tinta: '#14222C', suave: '#465B69', marca: '#2C6CB5', dato: '#2C6CB5', hueco: '#DCE9F4', linea: '#C9D8E4', luz: '#FFC857'},
  {fondo: '#FFFFFF', portada: '#FFF5F1', tinta: '#1B2559', suave: '#575D80', marca: '#C9304A', dato: '#C9304A', hueco: '#FBE3DC', linea: '#EBD2CB', luz: '#FF8A78'},
];
/** Los colores del informe: los del estilo de este TV. */
const P = {...PALETAS[0]};
const X = 56, ANCHO = 848;

function columnas(pdf, l, limite, y, alto) {
  const izq = X + 44, w = ANCHO - 44, max = Math.max(limite, MIN, ...l.map(x => x.ms));
  const paso = [10, 15, 30, 60, 120, 180, 240, 360].find(p => max / (p * MIN) <= 4) || 480, tope = Math.ceil(max / (paso * MIN)) * paso * MIN, en = ms => y + alto - ms / tope * alto;
  for (let m = 0; m <= tope; m += paso * MIN) {
    pdf.linea(izq, en(m), izq + w, en(m), P.linea, .75);
    pdf.texto(paso < 60 ? m / MIN + ' m' : m / HORA + ' h', izq - 10, en(m) + 4, 11, P.suave, 1);
  }
  const an = w / l.length, g = Math.min(48, an * .7), mayor = Math.max(...l.map(x => x.ms));
  l.forEach((x, i) => {
    const c = izq + an * (i + .5);
    pdf.caja(c - g / 2, en(x.ms), g, y + alto - en(x.ms), P.dato, Math.min(4, g / 3), 'arriba');
    // Con pocas barras, cada una lleva su valor; con muchas, solo la mayor.
    if (x.ms >= MIN && (l.length <= 13 || x.ms === mayor)) pdf.texto(dur(x.ms), Math.min(izq + w - 24, Math.max(izq + 24, c)), en(x.ms) - 7, l.length <= 13 ? 12 : 13, P.tinta, .5);
    if (x.eje) pdf.texto(x.eje, c, y + alto + 20, 12, P.suave, .5);
  });
  if (limite) pdf.linea(izq, en(limite), izq + w, en(limite), P.tinta, 1.25, '5 4');
}

function filas(pdf, l, x, y, w, alto) {
  const mayor = Math.max(...l.map(f => f.ms));
  for (const f of l) {
    pdf.texto(pdf.corto(f.nombre, w - 130, 15), x, y + 14, 15, P.tinta);
    pdf.texto(f.valor, x + w, y + 14, 15, P.suave, 1);
    pdf.caja(x, y + 21, w, 8, P.hueco, 4);
    pdf.caja(x, y + 21, Math.max(8, w * f.ms / mayor), 8, P.dato, 4);
    y += alto;
  }
}

/** Días de la semana, con los seguidos e iguales juntos: "Lunes a viernes", valor. */
function tramosDeSemana(v) {
  const n = t('dias_largos').split(' '), r = [], may = s => s[0].toUpperCase() + s.slice(1);
  v.forEach((x, i) => { const u = r[r.length - 1]; if (u && u.x === x) u.b = i; else r.push({a: i, b: i, x}); });
  return r.map(u => [u.a === 0 && u.b === 6 ? t('i_todos') : u.a === u.b ? may(n[u.a]) : t('i_a', may(n[u.a]), n[u.b]), u.x]);
}

function laminas(pdf, d, periodo, barrasDias) {
  const titulo = (s, nota) => {
    pdf.pagina(P.fondo);
    const y = pdf.parrafo(s, X, 78, ANCHO, 30, P.tinta, 36);
    return nota ? pdf.parrafo(nota, X, y - 6, ANCHO, 15, P.suave) : y;
  };
  const r = [];

  r.push(() => {
    pdf.pagina(P.portada);
    if (pdf.portada) pdf.imagen(pdf.portada, 440, 130, 480, 480 * pdf.portada.h / pdf.portada.w);
    let y = pdf.parrafo(t('i_titulo'), X, 150, 400, 46, P.marca, 50);
    y = pdf.parrafo(aparato.nombre, X, y + 4, 380, 24, P.tinta);
    y = pdf.parrafo(periodo, X, y, 380, 17, P.suave);
    pdf.parrafo(d.quien ? t('i_de_quien', d.quien) : t('i_de_todos'), X, y + 2, 380, 17, P.tinta);
    pdf.caja(X, 366, 330, 98, P.luz, 18);
    pdf.texto(dur(d.media), X + 24, 416, 38, P.tinta);
    pdf.texto(t('i_al_dia'), X + 24, 444, 15, P.tinta);
  });

  r.push(() => {
    let y = titulo(t('i_principal')) + 14;
    for (const [n, s] of hechos(d)) {
      pdf.linea(X, y, X + ANCHO, y, P.linea);
      pdf.texto(n, X, y + 48, 32, P.marca);
      pdf.parrafo(s, X + 260, y + (pdf.letra.medir(s, 18) > ANCHO - 260 ? 32 : 43), ANCHO - 260, 18, P.tinta, 24);
      y += 72;
    }
  });

  if (d.gente.length > 1) r.push(() => {
    const g = d.gente[0], todo = d.gente.reduce((a, x) => a + x.ms, 0), y = titulo(t('i_hijos_t', g.nombre, porciento(g.ms / todo)), t('i_hijos_d')), alto = Math.min(70, (490 - y) / Math.min(6, d.gente.length));
    d.gente.slice(0, 6).forEach((x, i) => {
      const f = y + 8 + i * alto;
      pdf.texto(pdf.corto(x.nombre, 260, 17), X, f + 16, 17, P.tinta);
      pdf.texto(dur(x.ms) + ', ' + porciento(x.ms / todo), X + ANCHO, f + 16, 17, P.tinta, 1);
      pdf.texto(pdf.corto([x.app && t('i_mas_vista', x.app), t('bloqueos') + ': ' + x.bloqueos].filter(Boolean).join(' · '), 440, 13), X + 280, f + 16, 13, P.suave);
      pdf.caja(X, f + 26, ANCHO, 9, P.hueco, 4.5);
      pdf.caja(X, f + 26, Math.max(9, ANCHO * x.ms / g.ms), 9, x.tinte || P.suave, 4.5);
    });
  });

  r.push(() => {
    const y = titulo(t('i_dia_t', fecha(d.mayor.dia, {weekday: 'long', day: 'numeric', month: 'long'}), dur(d.mayor.ms)), barrasDias.nota);
    columnas(pdf, barrasDias.l, barrasDias.limite, y + 24, 440 - y - 24);
    if (barrasDias.limite) { pdf.linea(X + 44, 484, X + 76, 484, P.tinta, 1.25, '5 4'); pdf.texto(t('i_limite', dur(barrasDias.limite)), X + 84, 488, 12, P.suave); }
  });

  r.push(() => {
    const y = titulo(t('i_apps_t', d.apps[0].nombre, porciento(d.apps[0].parte)), t('i_apps_d', d.apps.length));
    filas(pdf, d.apps.slice(0, 7).map(a => ({...a, valor: dur(a.ms) + ', ' + porciento(a.parte)})), X, y + 8, ANCHO, Math.min(52, (490 - y) / 7));
  });

  r.push(() => {
    const y = titulo(t('i_horas_t', hm(d.pico * 60), hm((d.pico + 1) % 24 * 60)), t('i_horas_d'));
    const dias = d.dias.length, l = d.horas.map((ms, h) => ({ms: ms / dias, eje: h % 3 === 0 ? enEje(h) : ''}));
    columnas(pdf, l, 0, y + 24, 450 - y - 24);
  });

  if (d.comparable) r.push(() => {
    const y = titulo(t(d.finde > d.laborables * 1.1 ? 'i_semana_mas' : d.finde < d.laborables * .9 ? 'i_semana_menos' : 'i_semana_igual', dur(d.finde), dur(d.laborables)), t('i_semana_d'));
    const n = t('dias_largos').split(' ');
    columnas(pdf, d.semana.map((ms, i) => ({ms, eje: n[i][0].toUpperCase() + n[i].slice(1)})), 0, y + 24, 450 - y - 24);
  });

  if (d.canales.length || d.videos.length) r.push(() => {
    const y = titulo(t('i_videos'), t('i_videos_d')) + 14, w = (ANCHO - 48) / 2;
    [[t('i_canales'), d.canales], [t('i_titulos'), d.videos]].forEach(([s, l], i) => {
      const x = X + i * (w + 48);
      pdf.texto(s, x, y + 12, 17, P.marca);
      filas(pdf, l.slice(0, 6).map(([nombre, ms]) => ({nombre, ms, valor: dur(ms)})), x, y + 28, w, 48);
    });
  });

  r.push(() => {
    const y = titulo(t(d.bloqueos ? 'i_bloqueos_t' : 'i_bloqueos_no', d.bloqueos)) + 10, w = (ANCHO - 60) / 2, a = d.reglas;
    let f = y + 12;
    pdf.texto(t('i_reglas'), X, f, 17, P.marca);
    const reglon = (n, v) => { f += 27; pdf.texto(n, X, f, 14, P.tinta); pdf.texto(v, X + w, f, 14, P.suave, 1); };
    const grupo = s => { f += 34; pdf.texto(s, X, f, 14, P.suave); pdf.linea(X, f + 8, X + w, f + 8, P.linea); };
    grupo(t('r_tv'));
    for (const [n, m] of tramosDeSemana(a.tv).slice(0, 4)) reglon(n, m < 0 ? t('sin_limite') : m === 0 ? t('bloqueada') : dur(m * MIN));
    grupo('YouTube');
    reglon(t('sesion'), a.ciclo ? dur(a.sesion * MIN) : t('i_no'));
    if (a.ciclo) reglon(t('descanso'), dur(a.descanso * MIN));
    grupo(t('r_dormir'));
    for (const [n, h] of tramosDeSemana(a.desde.map((x, i) => x === 0 && a.cierra[i] === 1440 ? t('i_no') : hm(x) + ' – ' + hm(a.cierra[i])))) if (f < 480) reglon(n, h);
    if (!d.motivos.length) return;
    const parte = d.motivos.reduce((s, x) => s + x[1], 0) < d.bloqueos;
    pdf.texto(t(parte ? 'i_motivos_31' : 'i_motivos'), X + w + 60, y + 12, 17, P.marca);
    filas(pdf, d.motivos.slice(0, 6).map(([k, n]) => ({nombre: t('b_' + k), ms: n, valor: String(n)})), X + w + 60, y + 28, w, 50);
  });

  r.push(() => {
    let y = titulo(t('i_hablar')) + 20;
    for (const s of preguntas(d)) {
      const fin = pdf.parrafo(s, X + 24, y + 6, ANCHO - 60, 20, P.tinta, 28);
      pdf.caja(X, y - 14, 5, fin - y - 4, P.luz, 2.5);
      y = fin + 30;
    }
    pdf.parrafo(t('i_nota', d.dias.filter(x => x.ms > 0).length, d.dias.length), X, 456, ANCHO, 12, P.suave, 17);
  });

  r.forEach((f, i) => {
    f();
    if (!i) return;
    pdf.texto([aparato.nombre, d.quien, periodo].filter(Boolean).join(', '), X, 518, 11, P.suave);
    pdf.texto(i + 1 + ' / ' + r.length, X + ANCHO, 518, 11, P.suave, 1);
  });
  return r.length;
}

/** Un PDF no guarda la transparencia de un PNG en una sola imagen: se pasa a JPEG con el fondo puesto. */
async function comoJpeg(ruta, fondo) {
  const i = new Image();
  i.src = ruta;
  await i.decode();
  const c = document.createElement('canvas');
  c.width = i.naturalWidth; c.height = i.naturalHeight;
  const g = c.getContext('2d');
  g.fillStyle = fondo;
  g.fillRect(0, 0, c.width, c.height);
  g.drawImage(i, 0, 0);
  const b = await new Promise(x => c.toBlob(x, 'image/jpeg', .9));
  return {datos: new Uint8Array(await b.arrayBuffer()), w: c.width, h: c.height};
}

/** Devuelve {pdf, nombre, d, periodo, hojas}, o null si no hay datos. Termina ayer, porque hoy está a medias. */
async function crearInforme(cuantos, quien = '') {
  const de = quien ? '&quien=' + encodeURIComponent(quien) : '';
  let antes = 1, e = await pedir(`estadisticas?dias=${cuantos}&antes=1` + de);
  const vacio = x => x.dias.every(d => !Object.keys(d.apps).length);
  if (vacio(e)) { antes = 0; e = await pedir('estadisticas?dias=' + cuantos + de); }
  if (vacio(e)) return null;
  const [previo, reglas, fuente] = await Promise.all([pedir(`estadisticas?dias=${cuantos}&antes=${cuantos + antes}` + de), pedir('ajustes'), fetch('nunito.ttf').then(r => r.arrayBuffer())]);
  const d = analizar(e, previo, reglas), pdf = new Pdf(new Letra(fuente), 960, 540);
  if (!d.apps.length) return null;
  // El límite del TV es de todos juntos: no dice nada de uno solo.
  if (quien) d.conLimite = d.pasados = 0;
  d.quien = quien && persona(e.personas, quien).nombre;
  d.gente = quien ? [] : porPersona(e).map(([p, x]) => ({...p, ...x, app: x.apps[0] && (e.nombres[x.apps[0][0]] || x.apps[0][0])}));
  Object.assign(P, PALETAS[aparato.color === 'rojo' || aparato.color === 'marino' ? 1 : 0]);
  pdf.portada = await comoJpeg('portada.png', P.portada).catch(() => null);
  const a = d.dias[0].dia, b = d.dias[d.dias.length - 1].dia, f = {day: 'numeric', month: 'long', year: 'numeric'}, anio = x => fecha(x, {year: 'numeric'});
  const periodo = a === b ? fecha(a, f) : t('i_periodo', fecha(a, anio(a) === anio(b) ? {day: 'numeric', month: 'long'} : f), fecha(b, f));
  const l = agrupar(d.dias, cuantos), iguales = !quien && new Set(reglas.tv).size === 1 && reglas.tv[0] > 0;
  const hojas = laminas(pdf, d, periodo, {l, limite: iguales ? reglas.tv[0] * MIN : 0, nota: cuantos > 31 ? t(cuantos > 90 ? 'por_mes' : 'por_semana') : t('i_dia_d', dur(d.media))});
  const titulo = [t('i_titulo'), aparato.nombre, d.quien, periodo].filter(Boolean).join(', ');
  return {d, periodo, hojas, pdf: pdf.terminar(titulo, IDIOMA), nombre: t('i_archivo') + '-' + aparato.red.replace('.local', '') + '-' + (d.quien ? d.quien.normalize('NFD').replace(/[^\w ]/g, '').trim().replace(/ +/g, '-').toLowerCase() + '-' : '') + new Date(b * DIA).toISOString().slice(0, 10) + '.pdf'};
}
