// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.Arrays;

/**
 * Lee la salida de screencap según llega y la reduce sin guardarla entera: una pantalla son 8 MB, y
 * la miniatura, medio. Sin dependencias de Android.
 */
final class Cuadro implements Adb.Destino {
    private static final int DESEADO = 480, RGBA = 1, RGBX = 2, MAXIMO = 8192;

    private final byte[] cabeza;
    private int leidos, paso, x, y, canal;
    private int[] suma;

    int ancho, alto;

    /** Colores ARGB de la miniatura, por filas. */
    int[] puntos;

    /** Desde Android 9 la cabecera trae, además del tamaño y el formato, el espacio de color. */
    Cuadro(boolean conColor) {
        cabeza = new byte[conColor ? 16 : 12];
    }

    boolean completo() {
        return puntos != null && y == alto * paso;
    }

    @Override
    public void recibir(byte[] b) {
        int i = 0;
        while (i < b.length && leidos < cabeza.length) cabeza[leidos++] = b[i++];
        if (leidos < cabeza.length) return;
        if (paso == 0) empezar();
        if (puntos == null) return;
        int filas = alto * paso, columnas = numero(0);
        for (; i < b.length && y < filas; i++) {
            int destino = x / paso;
            // El cuarto byte es la transparencia, que en una pantalla no dice nada.
            if (canal < 3 && destino < ancho) suma[destino * 3 + canal] += b[i] & 255;
            if (++canal < 4) continue;
            canal = 0;
            if (++x < columnas) continue;
            x = 0;
            if (++y % paso == 0) cerrarFila(y / paso - 1);
        }
    }

    private void empezar() {
        int w = numero(0), h = numero(4), formato = numero(8);
        paso = 1;
        boolean ok = w > 0 && h > 0 && w <= MAXIMO && h <= MAXIMO;
        if (!ok || (formato != RGBA && formato != RGBX)) return;
        paso = Math.max(1, w / DESEADO);
        ancho = w / paso;
        alto = h / paso;
        suma = new int[ancho * 3];
        puntos = new int[ancho * alto];
    }

    private void cerrarFila(int fila) {
        int n = paso * paso;
        for (int i = 0; i < ancho; i++) {
            puntos[fila * ancho + i] =
                    0xFF000000
                            | suma[i * 3] / n << 16
                            | suma[i * 3 + 1] / n << 8
                            | suma[i * 3 + 2] / n;
        }
        Arrays.fill(suma, 0);
    }

    private int numero(int i) {
        return cabeza[i] & 255
                | (cabeza[i + 1] & 255) << 8
                | (cabeza[i + 2] & 255) << 16
                | (cabeza[i + 3] & 255) << 24;
    }
}
