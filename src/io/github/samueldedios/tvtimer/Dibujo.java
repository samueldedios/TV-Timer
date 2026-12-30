// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/**
 * Cuentas regresivas animadas. Las escenas son archivos Lottie (ver Lottie.java). Cada cuadro
 * depende solo del tiempo, así que el final empalma con el inicio. No crea objetos al dibujar. Solo
 * usa Canvas, Paint, Path y RectF.
 */
final class Dibujo {
    /** Duración del bucle, en milisegundos. */
    static final long BUCLE = 4800;

    static boolean claro;
    static int luz = 0xFFFFC857;
    private static final int TINTA = 0xFF0F2230, BLANCO = 0xFFF2F6F7, AZUL = 0xFF1F5FA8;

    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path camino = new Path();

    /** Avance de 0 a 1 dentro de un período. */
    private static float fase(long t, long periodo) {
        return (t % periodo) / (float) periodo;
    }

    private void color(int c, float alfa) {
        pincel.setColor((c & 0xFFFFFF) | (Math.round(255 * Math.max(0, Math.min(1, alfa))) << 24));
    }

    private void lleno(int c, float alfa) {
        pincel.setStyle(Paint.Style.FILL);
        color(c, alfa);
    }

    private void trazo(int c, float grosor) {
        pincel.setStyle(Paint.Style.STROKE);
        pincel.setStrokeCap(Paint.Cap.ROUND);
        pincel.setStrokeWidth(grosor);
        color(c, 1);
    }

    /** Barra gruesa que se vacía. Un brillo la recorre en cada bucle. */
    void barra(Canvas k, float a, float h, float f, long t) {
        rect.set(0, 0, a, h);
        lleno(claro ? 0xFFC9D8E4 : 0xFF2C4A5E, 1);
        k.drawRoundRect(rect, h / 2, h / 2, pincel);
        if (f <= 0) return;
        float l = Math.max(h, a * f), v = fase(t, BUCLE);
        rect.set(0, 0, l, h);
        lleno(luz, 1);
        k.drawRoundRect(rect, h / 2, h / 2, pincel);
        // Reflejo superior fijo y brillo móvil, siempre dentro del relleno.
        float m = h * .5f, y = h * .22f, g = h * .2f;
        if (l < 3 * m) return;
        lleno(BLANCO, .35f);
        rect.set(m, y, l - m, y + g);
        k.drawRoundRect(rect, g / 2, g / 2, pincel);
        float w = Math.min(h * 1.6f, l - 2 * m), x = m + (l - 2 * m - w) * v;
        lleno(BLANCO, .8f * (float) Math.sin(Math.PI * v));
        rect.set(x, y, x + w, y + g);
        k.drawRoundRect(rect, g / 2, g / 2, pincel);
    }

    /** Globo de diálogo con la punta hacia la izquierda, donde están los personajes. */
    void globo(Canvas k, float a, float h, float dp) {
        float b = 3 * dp, q = 14 * dp, e = 20 * dp, c = h / 2, i = b / 2;
        camino.reset();
        camino.moveTo(q + e, i);
        camino.lineTo(a - i - e, i);
        camino.quadTo(a - i, i, a - i, i + e);
        camino.lineTo(a - i, h - i - e);
        camino.quadTo(a - i, h - i, a - i - e, h - i);
        camino.lineTo(q + e, h - i);
        camino.quadTo(q, h - i, q, h - i - e);
        camino.lineTo(q, c + 11 * dp);
        camino.lineTo(b, c);
        camino.lineTo(q, c - 11 * dp);
        camino.lineTo(q, i + e);
        camino.quadTo(q, i, q + e, i);
        camino.close();
        lleno(claro ? 0xFFFFFFFF : 0xFF1B2E3B, 1);
        k.drawPath(camino, pincel);
        trazo(claro ? 0xFF9DC0DC : 0xFF3A5A70, b);
        k.drawPath(camino, pincel);
    }

    /**
     * Código QR con las formas de la app: tarjeta clara, puntos unidos de bordes redondos y las
     * tres esquinas con el centro azul. Siempre oscuro sobre claro, para que lo lea cualquier
     * celular.
     */
    void qr(Canvas k, boolean[][] m, float lado) {
        int n = m.length;
        float u = lado / (n + 7), o = 3.5f * u;
        lleno(0xFFFFFFFF, 1);
        cuadro(k, 0, 0, lado, lado, 3 * u);
        lleno(TINTA, 1);
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                if (!punto(m, x, y)) continue;
                float a = o + x * u, b = o + y * u;
                cuadro(k, a, b, a + u, b + u, u / 2);
                // Los vecinos se unen de centro a centro, y solo quedan redondas las puntas.
                if (punto(m, x + 1, y)) cuadro(k, a + u / 2, b, a + 1.5f * u, b + u, 0);
                if (punto(m, x, y + 1)) cuadro(k, a, b + u / 2, a + u, b + 1.5f * u, 0);
            }
        }
        for (int i = 0; i < 3; i++) {
            float a = o + (i == 1 ? n - 7 : 0) * u, b = o + (i == 2 ? n - 7 : 0) * u;
            lleno(TINTA, 1);
            cuadro(k, a, b, a + 7 * u, b + 7 * u, .4f * u);
            lleno(0xFFFFFFFF, 1);
            cuadro(k, a + u, b + u, a + 6 * u, b + 6 * u, .4f * u);
            lleno(AZUL, 1);
            cuadro(k, a + 2 * u, b + 2 * u, a + 5 * u, b + 5 * u, .8f * u);
        }
    }

    /** Un punto oscuro que no es de las tres esquinas, que se dibujan aparte. */
    private static boolean punto(boolean[][] m, int x, int y) {
        int n = m.length;
        if (x >= n || y >= n || !m[y][x]) return false;
        return !(y < 7 && (x < 7 || x >= n - 7)) && !(x < 7 && y >= n - 7);
    }

    private void cuadro(Canvas k, float a, float b, float c, float d, float radio) {
        rect.set(a, b, c, d);
        k.drawRoundRect(rect, radio, radio, pincel);
    }

    /** Círculo del aviso. ms es lo que falta; tope, lo que equivale al círculo completo. */
    void contador(Canvas k, float lado, long ms, long tope) {
        float g = lado * .15f, m = g * .8f;
        rect.set(m, m, lado - m, lado - m);
        trazo(0xFFE0A83A, g);
        k.drawArc(rect, 0, 360, false, pincel);
        trazo(TINTA, g);
        k.drawArc(rect, -90, 360 * Math.max(0, Math.min(1, ms / (float) tope)), false, pincel);
    }

    /** Segundos finales sobre la carátula de reloj.lottie. El número crece un poco al cambiar. */
    void segundos(Canvas k, float lado, long ms, long tope, String texto) {
        float u = lado / 200, c = 100 * u, y = 108 * u, d = (Math.max(0, ms) % 1000) / 1000f;
        rect.set(c - 54 * u, y - 54 * u, c + 54 * u, y + 54 * u);
        trazo(0xFFFF8A73, 7 * u);
        k.drawArc(rect, -90, 360 * Math.max(0, Math.min(1, ms / (float) tope)), false, pincel);
        lleno(TINTA, 1);
        pincel.setTextAlign(Paint.Align.CENTER);
        pincel.setTextSize((52 + 10 * d * d) * u);
        k.drawText(texto, c, y + 38 * u, pincel);
    }

    void letra(Typeface l) {
        pincel.setTypeface(l);
    }

    /** De un color a otro; f va de 0 a 1. */
    static int mezcla(int a, int b, float f) {
        f = Math.max(0, Math.min(1, f));
        int r = 0xFF;
        for (int c = 16; c >= 0; c -= 8) {
            int x = a >> c & 255, y = b >> c & 255;
            r = r << 8 | Math.round(x + (y - x) * f);
        }
        return r;
    }
}
