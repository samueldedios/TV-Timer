// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Código QR para direcciones: hasta 42 letras, versión 3 con corrección M; hasta 106, versión 5 con
 * corrección L. Los dos llevan un solo bloque de 26 palabras de corrección. Norma ISO/IEC 18004.
 * Sin dependencias de Android.
 */
final class Qr {
    private static final int CORRECCION = 26;
    private final int lado, nivel;
    private final boolean[][] modulos, fijo;

    private Qr(boolean largo) {
        lado = largo ? 37 : 29;
        // L son los bits 01 y M, los bits 00
        nivel = largo ? 8 : 0;
        modulos = new boolean[lado][lado];
        fijo = new boolean[lado][lado];
    }

    /** m[fila][columna]: true es negro. */
    static boolean[][] crear(String s) {
        byte[] b = s.getBytes(StandardCharsets.ISO_8859_1);
        if (b.length > 106) throw new IllegalArgumentException("QR: texto largo");
        boolean largo = b.length > 42;
        int[] todas = palabras(b, largo ? 108 : 44);
        Qr mejor = null;
        int menos = Integer.MAX_VALUE;
        for (int k = 0; k < 8; k++) {
            Qr q = new Qr(largo);
            q.patrones();
            q.llenar(todas, k);
            q.formato(k);
            int p = q.castigo();
            if (p < menos) {
                menos = p;
                mejor = q;
            }
        }
        return mejor.modulos;
    }

    private static int[] palabras(byte[] b, int datos) {
        StringBuilder t = new StringBuilder("0100");
        bits(t, b.length, 8);
        for (byte x : b) bits(t, x & 255, 8);
        for (int i = 0; i < 4 && t.length() < datos * 8; i++) t.append('0');
        while (t.length() % 8 != 0) t.append('0');
        for (int i = 0; t.length() < datos * 8; i++) bits(t, i % 2 == 0 ? 0xEC : 0x11, 8);
        int[] r = new int[datos + CORRECCION], g = {1};
        for (int i = 0; i < datos; i++) r[i] = Integer.parseInt(t.substring(i * 8, i * 8 + 8), 2);
        // Reed-Solomon sobre GF(256).
        for (int i = 0, a = 1; i < CORRECCION; i++, a = por(a, 2)) {
            int[] n = new int[g.length + 1];
            for (int j = 0; j < g.length; j++) {
                n[j] ^= g[j];
                n[j + 1] ^= por(g[j], a);
            }
            g = n;
        }
        int[] resto = Arrays.copyOf(r, r.length);
        for (int i = 0; i < datos; i++) {
            int c = resto[i];
            for (int j = 0; j < g.length; j++) resto[i + j] ^= por(g[j], c);
        }
        System.arraycopy(resto, datos, r, datos, CORRECCION);
        return r;
    }

    private static void bits(StringBuilder t, int v, int n) {
        for (int i = n - 1; i >= 0; i--) t.append(v >> i & 1);
    }

    private static int por(int a, int b) {
        int r = 0;
        for (; b > 0; b >>= 1, a = a << 1 ^ (a > 127 ? 0x11D : 0)) if ((b & 1) == 1) r ^= a;
        return r;
    }

    private void poner(int f, int c, boolean negro) {
        if (f >= 0 && c >= 0 && f < lado && c < lado) {
            modulos[f][c] = negro;
            fijo[f][c] = true;
        }
    }

    private void patrones() {
        for (int[] e : new int[][] {{3, 3}, {3, lado - 4}, {lado - 4, 3}}) {
            for (int y = -4; y <= 4; y++) {
                for (int x = -4; x <= 4; x++) {
                    int d = Math.max(Math.abs(x), Math.abs(y));
                    poner(e[0] + y, e[1] + x, d != 2 && d != 4);
                }
            }
        }
        for (int i = 8; i < lado - 8; i++) {
            poner(6, i, i % 2 == 0);
            poner(i, 6, i % 2 == 0);
        }
        for (int y = -2; y <= 2; y++) {
            for (int x = -2; x <= 2; x++) {
                poner(lado - 7 + y, lado - 7 + x, Math.max(Math.abs(x), Math.abs(y)) != 1);
            }
        }
        formato(0);
    }

    private void formato(int mascara) {
        // Nivel de corrección, máscara y su código BCH.
        int d = nivel | mascara, r = d;
        for (int i = 0; i < 10; i++) r = r << 1 ^ (r >> 9) * 0x537;
        int f = (d << 10 | r) ^ 0x5412;
        for (int i = 0; i < 15; i++) {
            boolean b = (f >> i & 1) == 1;
            if (i < 6) {
                poner(i, 8, b);
            } else if (i < 8) {
                poner(i + 1, 8, b);
            } else if (i == 8) {
                poner(8, 7, b);
            } else {
                poner(8, 14 - i, b);
            }
            if (i < 8) {
                poner(8, lado - 1 - i, b);
            } else {
                poner(lado - 15 + i, 8, b);
            }
        }
        poner(lado - 8, 8, true);
    }

    private void llenar(int[] p, int k) {
        int i = 0;
        for (int d = lado - 1; d > 0; d -= 2) {
            if (d == 6) d = 5;
            for (int v = 0; v < lado; v++) {
                for (int j = 0; j < 2; j++) {
                    int x = d - j, y = (d + 1 & 2) == 0 ? lado - 1 - v : v;
                    if (fijo[y][x]) continue;
                    boolean b = i < p.length * 8 && (p[i / 8] >> 7 - i % 8 & 1) == 1;
                    i++;
                    modulos[y][x] = b ^ mascara(k, y, x);
                }
            }
        }
    }

    private static boolean mascara(int k, int y, int x) {
        switch (k) {
            case 0:
                return (y + x) % 2 == 0;
            case 1:
                return y % 2 == 0;
            case 2:
                return x % 3 == 0;
            case 3:
                return (y + x) % 3 == 0;
            case 4:
                return (y / 2 + x / 3) % 2 == 0;
            case 5:
                return y * x % 2 + y * x % 3 == 0;
            case 6:
                return (y * x % 2 + y * x % 3) % 2 == 0;
            default:
                return ((y + x) % 2 + y * x % 3) % 2 == 0;
        }
    }

    /** Evita rayas y bloques largos de un color, que cuestan más de leer. */
    private int castigo() {
        int r = 0, negros = 0;
        for (int a = 0; a < lado; a++) {
            for (int v = 0; v < 2; v++) {
                int largo = 0;
                for (int b = 0; b < lado; b++) {
                    boolean x = v == 0 ? modulos[a][b] : modulos[b][a],
                            antes = b > 0 && (v == 0 ? modulos[a][b - 1] : modulos[b - 1][a]);
                    largo = b > 0 && x == antes ? largo + 1 : 1;
                    if (largo == 5) {
                        r += 3;
                    } else if (largo > 5) {
                        r++;
                    }
                    if (v == 0 && x) negros++;
                    if (v == 0
                            && a > 0
                            && b > 0
                            && x == antes
                            && x == modulos[a - 1][b]
                            && x == modulos[a - 1][b - 1]) {
                        r += 3;
                    }
                }
            }
        }
        return r + Math.abs(negros * 20 / (lado * lado) - 10) * 10;
    }
}
