// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Reproductor mínimo de Lottie, en JSON o dotLottie (.lottie). Admite capas de forma con grupos,
 * rectángulos, elipses, trazados, rellenos, trazos y transformaciones animadas. No admite máscaras,
 * degradados, imágenes, texto ni expresiones: si un archivo los usa, abrir() falla en vez de
 * dibujarlo mal.
 */
final class Lottie {
    /**
     * Con fondo claro, el piso y los detalles se aclaran y los trazos casi blancos se oscurecen.
     */
    static boolean claro;

    /** Color del pañuelo del gato o del moño de la osita; 0 deja el del dibujo. */
    static int adorno;

    /**
     * Para la entrada, que lleva el logo: los colores con que se dibujan los de {@link #MARCA}, en
     * el mismo orden; ver {@link Colores#entrada}. Nulo en las demás.
     */
    static int[] marca;

    /** Fondo, aro, piso, logo, acento y chispas, como los escribe animaciones/generar.py. */
    private static final int[] MARCA = {0x14222C, 0x2C6CB5, 0x1A3141, 0xF2F6F7, 0xFFC857, 0xFEFEFE};

    private static int tono(int c, boolean trazo) {
        if (marca != null) {
            for (int i = 0; i < MARCA.length; i++) if (c == MARCA[i]) return marca[i] & 0xFFFFFF;
        }
        if (adorno != 0) {
            if (c == 0x3E8EDB || c == 0xFF6F9F) return adorno & 0xFFFFFF;
            if (c == 0xE8487E) return Dibujo.mezcla(adorno, 0, .25f) & 0xFFFFFF;
        }
        if (!claro) return c;
        switch (c) {
            case 0x22394A:
                return 0xC5D9E8;
            case 0x2C4A5E:
                return 0xB4CFE3;
            case 0x4A6B80:
                return 0x8FB3CC;
            case 0xEAF1F6:
                return 0x8FA6B5;
            case 0xFFF3DF:
                return trazo ? 0xC98B4E : c;
            default:
                return c;
        }
    }

    final float ancho, alto;
    private final float cuadros, porSegundo;
    private final Grupo[] capas;
    private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);

    static Lottie abrir(InputStream entrada) throws IOException, JSONException {
        BufferedInputStream b = new BufferedInputStream(entrada);
        b.mark(4);
        boolean zip = b.read() == 'P';
        b.reset();
        if (!zip) return new Lottie(new JSONObject(leer(b)));
        ZipInputStream z = new ZipInputStream(b);
        for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
            if (e.getName().matches("(animations|a)/.+\\.json")) {
                return new Lottie(new JSONObject(leer(z)));
            }
        }
        throw new IOException("El archivo .lottie no contiene animaciones");
    }

    private static String leer(InputStream i) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        for (int n; (n = i.read(b)) > 0; ) {
            o.write(b, 0, n);
            if (o.size() > 1 << 20) throw new IOException("Animación demasiado grande");
        }
        return o.toString("UTF-8");
    }

    private Lottie(JSONObject j) throws JSONException {
        ancho = (float) j.getDouble("w");
        alto = (float) j.getDouble("h");
        cuadros = (float) (j.getDouble("op") - j.getDouble("ip"));
        porSegundo = (float) j.getDouble("fr");
        JSONArray c = j.getJSONArray("layers");
        capas = new Grupo[c.length()];
        for (int i = 0; i < capas.length; i++) {
            JSONObject x = c.getJSONObject(i);
            if (x.getInt("ty") != 4 || x.has("masksProperties") || x.has("parent") || x.has("tt")) {
                throw new JSONException("Capa no admitida");
            }
            capas[i] = new Grupo(x.getJSONArray("shapes"), x.getJSONObject("ks"));
        }
    }

    long duracion() {
        return Math.round(cuadros * 1000 / porSegundo);
    }

    void dibujar(Canvas k, float escala, long ms) {
        float f = ms * porSegundo / 1000 % cuadros;
        k.save();
        k.scale(escala, escala);
        for (int i = capas.length - 1; i >= 0; i--) capas[i].dibujar(k, pincel, f, 1);
        k.restore();
    }

    /** Valor fijo o con fotogramas clave. */
    private static final class Valor {
        private final float[] t, ox, oy, ix, iy;
        private final float[][] s;
        final float[] v;

        Valor(JSONObject j) throws JSONException {
            Object k = j.get("k");
            if (j.optInt("a") == 0) {
                t = ox = oy = ix = iy = null;
                s = null;
                v =
                        k instanceof JSONArray
                                ? lista((JSONArray) k)
                                : new float[] {((Number) k).floatValue()};
                return;
            }
            JSONArray q = (JSONArray) k;
            int n = q.length();
            t = new float[n];
            ox = new float[n];
            oy = new float[n];
            ix = new float[n];
            iy = new float[n];
            s = new float[n][];
            for (int i = 0; i < n; i++) {
                JSONObject x = q.getJSONObject(i);
                t[i] = (float) x.getDouble("t");
                s[i] = lista(x.getJSONArray("s"));
                if (i == n - 1) break;
                ox[i] = eje(x, "o", "x");
                oy[i] = eje(x, "o", "y");
                ix[i] = eje(x, "i", "x");
                iy[i] = eje(x, "i", "y");
            }
            v = new float[s[0].length];
        }

        private static float eje(JSONObject x, String a, String b) throws JSONException {
            Object o = x.getJSONObject(a).get(b);
            return ((Number) (o instanceof JSONArray ? ((JSONArray) o).get(0) : o)).floatValue();
        }

        private static float[] lista(JSONArray a) throws JSONException {
            float[] r = new float[a.length()];
            for (int i = 0; i < r.length; i++) r[i] = (float) a.getDouble(i);
            return r;
        }

        float[] en(float f) {
            if (t == null) return v;
            int i = 0;
            while (i < t.length - 2 && f >= t[i + 1]) i++;
            float a =
                    t[i + 1] == t[i] ? 1 : Math.max(0, Math.min(1, (f - t[i]) / (t[i + 1] - t[i])));
            float e = suave(a, ox[i], oy[i], ix[i], iy[i]);
            for (int n = 0; n < v.length; n++) v[n] = s[i][n] + (s[i + 1][n] - s[i][n]) * e;
            return v;
        }

        /** Curva de Bézier de (0,0) a (1,1): busca el parámetro cuyo x es a y devuelve su y. */
        private static float suave(float a, float x1, float y1, float x2, float y2) {
            if (a <= 0 || a >= 1) return a;
            float lo = 0, hi = 1, u = a;
            for (int n = 0; n < 14; n++) {
                if (cubica(u, x1, x2) < a) {
                    lo = u;
                } else {
                    hi = u;
                }
                u = (lo + hi) / 2;
            }
            return cubica(u, y1, y2);
        }

        private static float cubica(float u, float a, float b) {
            float w = 1 - u;
            return 3 * w * w * u * a + 3 * w * u * u * b + u * u * u;
        }
    }

    /** Relleno o trazo con todas las formas que tiene antes en su grupo. */
    private static final class Pintura {
        final Path camino = new Path();
        final int color;
        float grosor;

        /** Opacidad de los grupos que se fundieron con este. */
        float parte = 1;

        final Valor opacidad;

        Pintura(JSONObject j, boolean trazo) throws JSONException {
            float[] c = new Valor(j.getJSONObject("c")).v;
            color =
                    Math.round(c[0] * 255) << 16
                            | Math.round(c[1] * 255) << 8
                            | Math.round(c[2] * 255);
            grosor = trazo ? new Valor(j.getJSONObject("w")).v[0] : 0;
            opacidad = new Valor(j.getJSONObject("o"));
        }
    }

    private static final class Grupo {
        /** Elementos en orden de dibujo: Grupo o Pintura. */
        private final Object[] partes;

        private final Valor pos, ancla, escala, giro, opacidad;

        Grupo(JSONArray it, JSONObject tr) throws JSONException {
            ArrayList<Object> r = new ArrayList<Object>();
            ArrayList<JSONObject> formas = new ArrayList<JSONObject>();
            for (int i = 0; i < it.length(); i++) {
                JSONObject x = it.getJSONObject(i);
                String y = x.getString("ty");
                if (y.equals("tr")) {
                    tr = x;
                } else if (y.equals("gr")) {
                    Grupo g = new Grupo(x.getJSONArray("it"), null);
                    if (g.fundir()) {
                        r.addAll(0, Arrays.asList(g.partes));
                    } else {
                        r.add(0, g);
                    }
                } else if (y.equals("fl") || y.equals("st")) {
                    Pintura q = new Pintura(x, y.equals("st"));
                    for (JSONObject f : formas) sumar(q.camino, f);
                    r.add(0, q);
                } else if (y.equals("sh") || y.equals("rc") || y.equals("el")) {
                    formas.add(x);
                } else {
                    throw new JSONException("Forma no admitida: " + y);
                }
            }
            partes = r.toArray();
            pos = new Valor(tr.getJSONObject("p"));
            ancla = new Valor(tr.getJSONObject("a"));
            escala = new Valor(tr.getJSONObject("s"));
            giro = new Valor(tr.getJSONObject("r"));
            opacidad = new Valor(tr.getJSONObject("o"));
        }

        /**
         * Si el grupo no se mueve, lleva su posición, escala y giro a los trazados una sola vez, y
         * quien lo contiene los dibuja como propios. Quita cuatro de cada cinco operaciones por
         * cuadro.
         */
        private boolean fundir() {
            for (Valor v : new Valor[] {pos, ancla, escala, giro, opacidad}) {
                if (v.t != null) return false;
            }
            float x = escala.v[0] / 100, y = escala.v[1] / 100;
            for (Object p : partes) {
                // Con distinta escala en cada eje, el grosor de un trazo no es uno solo.
                if (p instanceof Grupo
                        || (((Pintura) p).grosor > 0
                                && Math.abs(Math.abs(x) - Math.abs(y)) > 1e-4f)) {
                    return false;
                }
            }
            Matrix m = new Matrix();
            m.setTranslate(-ancla.v[0], -ancla.v[1]);
            m.postScale(x, y);
            m.postRotate(giro.v[0]);
            m.postTranslate(pos.v[0], pos.v[1]);
            for (Object p : partes) {
                Pintura q = (Pintura) p;
                q.camino.transform(m);
                q.grosor *= Math.abs(x);
                q.parte *= opacidad.v[0] / 100;
            }
            return true;
        }

        private static void sumar(Path c, JSONObject j) throws JSONException {
            String y = j.getString("ty");
            if (!y.equals("sh")) {
                float[] p = new Valor(j.getJSONObject("p")).v,
                        s = new Valor(j.getJSONObject("s")).v;
                RectF r = new RectF();
                r.set(p[0] - s[0] / 2, p[1] - s[1] / 2, p[0] + s[0] / 2, p[1] + s[1] / 2);
                if (y.equals("el")) {
                    c.addOval(r, Path.Direction.CW);
                    return;
                }
                float d = Math.min(new Valor(j.getJSONObject("r")).v[0], Math.min(s[0], s[1]) / 2);
                c.addRoundRect(r, d, d, Path.Direction.CW);
                return;
            }
            JSONObject k = j.getJSONObject("ks").getJSONObject("k");
            JSONArray v = k.getJSONArray("v"), i = k.getJSONArray("i"), o = k.getJSONArray("o");
            int n = v.length();
            c.moveTo(n(v, 0, 0), n(v, 0, 1));
            for (int a = 0; a < (k.getBoolean("c") ? n : n - 1); a++) {
                int b = (a + 1) % n;
                c.cubicTo(
                        n(v, a, 0) + n(o, a, 0),
                        n(v, a, 1) + n(o, a, 1),
                        n(v, b, 0) + n(i, b, 0),
                        n(v, b, 1) + n(i, b, 1),
                        n(v, b, 0),
                        n(v, b, 1));
            }
            if (k.getBoolean("c")) c.close();
        }

        private static float n(JSONArray a, int i, int e) throws JSONException {
            return (float) a.getJSONArray(i).getDouble(e);
        }

        void dibujar(Canvas k, Paint p, float f, float alfa) {
            alfa *= opacidad.en(f)[0] / 100;
            if (alfa <= 0) return;
            k.save();
            float[] x = pos.en(f), s = escala.en(f), a = ancla.en(f);
            k.translate(x[0], x[1]);
            k.rotate(giro.en(f)[0]);
            k.scale(s[0] / 100, s[1] / 100);
            k.translate(-a[0], -a[1]);
            for (Object q : partes) {
                if (q instanceof Grupo) {
                    ((Grupo) q).dibujar(k, p, f, alfa);
                    continue;
                }
                Pintura t = (Pintura) q;
                p.setStyle(t.grosor > 0 ? Paint.Style.STROKE : Paint.Style.FILL);
                p.setStrokeWidth(t.grosor);
                p.setStrokeCap(Paint.Cap.ROUND);
                p.setStrokeJoin(Paint.Join.ROUND);
                p.setColor(
                        Math.round(
                                                255
                                                        * Math.max(
                                                                0,
                                                                Math.min(
                                                                        1,
                                                                        alfa
                                                                                * t.parte
                                                                                * t.opacidad
                                                                                        .en(f)[0]
                                                                                / 100)))
                                        << 24
                                | tono(t.color, t.grosor > 0));
                k.drawPath(t.camino, p);
            }
            k.restore();
        }
    }
}
