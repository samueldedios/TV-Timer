// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
//
// SHA-256, HMAC y PBKDF2. El navegador ya los trae en crypto.subtle, pero solo los presta a páginas
// https, y dentro de casa el TV se abre por http. Se comprueban contra Java en test/web.
'use strict';

const Cifrado = (() => {
  const K = new Uint32Array(64), INICIO = new Uint32Array(8);
  // Las constantes de la norma son decimales de raíces de los primeros primos.
  for (let n = 2, i = 0; i < 64; n++) {
    let primo = true;
    for (let d = 2; d * d <= n; d++) if (n % d === 0) { primo = false; break; }
    if (!primo) continue;
    const parte = x => (x - Math.floor(x)) * 4294967296;
    if (i < 8) INICIO[i] = parte(Math.sqrt(n));
    K[i++] = parte(Math.cbrt(n));
  }
  const w = new Uint32Array(64);

  function bloque(h, b, p) {
    for (let i = 0; i < 16; i++, p += 4) w[i] = b[p] << 24 | b[p + 1] << 16 | b[p + 2] << 8 | b[p + 3];
    for (let i = 16; i < 64; i++) {
      const x = w[i - 15], y = w[i - 2];
      w[i] = w[i - 16] + w[i - 7] + ((x >>> 7 | x << 25) ^ (x >>> 18 | x << 14) ^ x >>> 3)
        + ((y >>> 17 | y << 15) ^ (y >>> 19 | y << 13) ^ y >>> 10);
    }
    let [a, c, d, e, f, g, j, k] = h;
    for (let i = 0; i < 64; i++) {
      const t = k + ((f >>> 6 | f << 26) ^ (f >>> 11 | f << 21) ^ (f >>> 25 | f << 7)) + (f & g ^ ~f & j) + K[i] + w[i] | 0;
      const u = ((a >>> 2 | a << 30) ^ (a >>> 13 | a << 19) ^ (a >>> 22 | a << 10)) + (a & c ^ a & d ^ c & d) | 0;
      k = j; j = g; g = f; f = e + t | 0; e = d; d = c; c = a; a = t + u | 0;
    }
    h[0] += a; h[1] += c; h[2] += d; h[3] += e; h[4] += f; h[5] += g; h[6] += j; h[7] += k;
  }

  // Sigue desde un estado ya empezado; antes son los bytes que ese estado ya contó.
  function resto(h, b, antes) {
    const n = (b.length + 9 + 63) >> 6 << 6, r = new Uint8Array(n);
    r.set(b);
    r[b.length] = 128;
    new DataView(r.buffer).setUint32(n - 4, (antes + b.length) * 8);
    for (let p = 0; p < n; p += 64) bloque(h, r, p);
    const s = new Uint8Array(32), v = new DataView(s.buffer);
    for (let i = 0; i < 8; i++) v.setUint32(i * 4, h[i]);
    return s;
  }

  const sha = b => resto(INICIO.slice(), b, 0);

  function preparar(clave) {
    const k = new Uint8Array(64), dentro = INICIO.slice(), fuera = INICIO.slice();
    k.set(clave.length > 64 ? sha(clave) : clave);
    bloque(dentro, k.map(x => x ^ 0x36), 0);
    bloque(fuera, k.map(x => x ^ 0x5c), 0);
    return m => resto(fuera.slice(), resto(dentro.slice(), m, 64), 64);
  }

  const texto = s => new TextEncoder().encode(s);
  const hmac = (clave, dato) => preparar(clave)(dato);

  function derivar(clave, sal, vueltas) {
    const h = preparar(clave), s = new Uint8Array(sal.length + 4);
    s.set(sal);
    s[s.length - 1] = 1;
    let u = h(s);
    const r = u.slice();
    for (let i = 1; i < vueltas; i++) { u = h(u); for (let j = 0; j < 32; j++) r[j] ^= u[j]; }
    return r;
  }

  const hex = b => Array.from(b, x => x.toString(16).padStart(2, '0')).join('');
  const xor = (a, b) => a.map((x, i) => x ^ b[i]);
  const azar = n => crypto.getRandomValues(new Uint8Array(n));

  /** Respuesta que demuestra saber la contraseña sin enviarla. */
  function entrar(contrasena, r) {
    const k = derivar(texto(contrasena), texto(r.sal), r.vueltas);
    return {reto: r.reto, prueba: hex(xor(k, hmac(sha(k), texto('entrar' + r.reto))))};
  }

  /** Contraseña nueva, tapada con el código que muestra el TV. */
  function crear(contrasena, codigo, r) {
    const sal = hex(azar(16)), h = sha(derivar(texto(contrasena), texto(sal), r.vueltas));
    const c = derivar(texto(codigo), texto('codigo'), r.vueltas);
    const tapada = hex(xor(h, hmac(c, texto('tapar' + r.reto))));
    return {reto: r.reto, sal, tapada, prueba: hex(hmac(c, texto('crear' + r.reto + sal + tapada)))};
  }

  /** PIN nuevo del TV: va tapado y con la prueba de saber la contraseña. */
  function pin(contrasena, nuevo, r) {
    const k = derivar(texto(contrasena), texto(r.sal), r.vueltas), h = sha(k);
    const tapado = hex(xor(texto(nuevo), hmac(h, texto('tapar-pin' + r.reto))));
    return {reto: r.reto, tapado, prueba: hex(xor(k, hmac(h, texto('pin' + r.reto + tapado))))};
  }

  return {sha, hmac, derivar, hex, texto, entrar, crear, pin};
})();
if (typeof module !== 'undefined') module.exports = Cifrado;
