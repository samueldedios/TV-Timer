// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Qué se vio en el TV cada día y a qué hora, durante {@link #DIAS} días. Un archivo por día, en la
 * carpeta privada de la app. Sin dependencias de Android.
 */
final class Historial {
    static final int DIAS = 31, TOPE_TRAMOS = 3000;

    /** Menos que esto es pasar de largo, no ver. */
    static final long MINIMO = 5000;

    /** Un hueco más largo, como un apagado, empieza un tramo nuevo. */
    private static final long HUECO = 60000, CADA = 60000;

    static final char USO = 'u', BLOQUEO = 'b';

    /** Un rato seguido con lo mismo en pantalla, o un bloqueo. */
    static final class Tramo {
        long desde, hasta;
        char tipo = USO;

        /** Paquete de la app; en un bloqueo, su motivo. */
        String app = "";

        String titulo = "", canal = "";

        /** Quién inició: el nombre de un niño, {@link Ingreso#PADRE}, o "" si no se sabe. */
        String quien = "";

        /** Capturas de este tramo, por su número. */
        final List<String> fotos = new ArrayList<String>();

        long dura() {
            return hasta - desde;
        }
    }

    private final File carpeta;
    private long dia = Long.MIN_VALUE, guardado;
    private List<Tramo> hoy = new ArrayList<Tramo>();
    private Tramo actual;

    /** Quién está viendo; lo que se anote queda a su nombre. */
    String quien = "";

    Historial(File carpeta) {
        this.carpeta = carpeta;
    }

    /** Se llama cada segundo. d es el día según las reglas, que empieza a las 4:00. */
    synchronized void anotar(long d, long t, char tipo, String app, String titulo, String canal) {
        if (d != dia) cambiarDia(d);
        String ti = limpio(titulo), ca = limpio(canal), q = tipo == USO ? limpio(quien) : "";
        boolean sigue =
                actual != null
                        && actual.tipo == tipo
                        && actual.app.equals(app)
                        && actual.titulo.equals(ti)
                        && actual.quien.equals(q)
                        && t >= actual.hasta
                        && t - actual.hasta <= HUECO;
        if (sigue) {
            actual.hasta = t;
            // El nombre del canal puede llegar un momento después que el título.
            if (ca.length() > 0) actual.canal = ca;
        } else {
            cortar();
            if (hoy.size() >= TOPE_TRAMOS) return;
            actual = new Tramo();
            actual.desde = actual.hasta = t;
            actual.tipo = tipo;
            actual.app = app;
            actual.titulo = ti;
            actual.canal = ca;
            actual.quien = q;
            hoy.add(actual);
        }
        if (Math.abs(t - guardado) >= CADA) {
            guardado = t;
            guardar();
        }
    }

    /** Une la captura a lo que se está viendo. */
    synchronized void foto(String id) {
        if (actual != null && actual.tipo == USO) actual.fotos.add(id);
    }

    /** Ya no hay nada en pantalla. */
    synchronized void cortar() {
        if (actual != null && actual.dura() < MINIMO && actual.fotos.isEmpty()) hoy.remove(actual);
        actual = null;
    }

    synchronized void guardar() {
        if (dia != Long.MIN_VALUE) escribir(dia, hoy);
    }

    private void escribir(long d, List<Tramo> l) {
        File f = archivo(d), n = new File(carpeta, "nuevo.tmp");
        StringBuilder b = new StringBuilder();
        for (Tramo x : l) {
            b.append(x.desde).append('\t').append(x.hasta).append('\t').append(x.tipo);
            b.append('\t').append(x.app).append('\t').append(x.titulo).append('\t');
            b.append(x.canal).append('\t');
            for (int i = 0; i < x.fotos.size(); i++)
                b.append(i > 0 ? "," : "").append(x.fotos.get(i));
            b.append('\t').append(x.quien).append('\n');
        }
        try {
            if (!carpeta.isDirectory() && !carpeta.mkdirs()) throw new IOException("sin carpeta");
            try (FileOutputStream o = new FileOutputStream(n)) {
                o.write(b.toString().getBytes(StandardCharsets.UTF_8));
            }
            // Se cambia de golpe: un corte de luz deja el archivo anterior, no uno a medias.
            if (!n.renameTo(f)) throw new IOException("no se pudo cambiar");
        } catch (IOException e) {
            Registro.error("historial", e);
        }
    }

    /** Copia de los tramos de un día. */
    synchronized List<Tramo> dia(long d) {
        List<Tramo> r = d == dia ? hoy : leer(d), n = new ArrayList<Tramo>();
        for (Tramo x : r) {
            if (x.dura() < MINIMO && x != actual && x.fotos.isEmpty()) continue;
            Tramo c = new Tramo();
            c.desde = x.desde;
            c.hasta = x.hasta;
            c.tipo = x.tipo;
            c.app = x.app;
            c.titulo = x.titulo;
            c.canal = x.canal;
            c.quien = x.quien;
            c.fotos.addAll(x.fotos);
            n.add(c);
        }
        return n;
    }

    /**
     * Agrega a un día los ratos que no se cruzan con los que ya hay. Repetirlo no cambia nada, así
     * que un archivo se puede importar dos veces. Devuelve cuántos agregó.
     */
    synchronized int unir(long d, List<Tramo> nuevos) {
        List<Tramo> l = d == dia ? hoy : leer(d), ya = new ArrayList<Tramo>(l);
        int n = 0;
        for (Tramo x : nuevos) {
            boolean libre = l.size() < TOPE_TRAMOS && x.dura() >= MINIMO;
            for (int i = 0; libre && i < ya.size(); i++) {
                libre = x.hasta <= ya.get(i).desde || x.desde >= ya.get(i).hasta;
            }
            if (!libre) continue;
            x.titulo = limpio(x.titulo);
            x.canal = limpio(x.canal);
            l.add(x);
            n++;
        }
        if (n == 0) return 0;
        Collections.sort(
                l,
                new Comparator<Tramo>() {
                    @Override
                    public int compare(Tramo a, Tramo b) {
                        return a.desde < b.desde ? -1 : a.desde > b.desde ? 1 : 0;
                    }
                });
        escribir(d, l);
        return n;
    }

    /** Tiempo por app en un día. */
    static Map<String, Long> porApp(List<Tramo> l) {
        Map<String, Long> r = new HashMap<String, Long>();
        for (Tramo x : l) if (x.tipo == USO) r.put(x.app, Reglas.de(r, x.app) + x.dura());
        return r;
    }

    /** Suma a cada hora del día el tiempo visto en ella. */
    static void porHora(List<Tramo> l, long zona, long[] horas) {
        for (Tramo x : l) {
            if (x.tipo != USO) continue;
            for (long t = x.desde; t < x.hasta; ) {
                long h = Reglas.div(t + zona, Reglas.HORA), fin = (h + 1) * Reglas.HORA - zona;
                horas[(int) (h - 24 * Reglas.div(h, 24))] += Math.min(fin, x.hasta) - t;
                t = fin;
            }
        }
    }

    synchronized void borrar() {
        File[] l = carpeta.listFiles();
        if (l != null) {
            for (File f : l) {
                if (!f.delete()) Registro.problema("no se pudo borrar " + f.getName());
            }
        }
        hoy.clear();
        actual = null;
    }

    private void cambiarDia(long d) {
        cortar();
        guardar();
        dia = d;
        hoy = leer(d);
        File[] l = carpeta.listFiles();
        if (l == null) return;
        for (File f : l) {
            String n = f.getName();
            if (n.matches("d-?\\d+\\.tsv")) {
                long x = Long.parseLong(n.substring(1, n.length() - 4));
                if (x <= d - DIAS && !f.delete()) Registro.problema("no se pudo borrar " + n);
            }
        }
    }

    private File archivo(long d) {
        return new File(carpeta, "d" + d + ".tsv");
    }

    private List<Tramo> leer(long d) {
        List<Tramo> r = new ArrayList<Tramo>();
        File f = archivo(d);
        if (!f.exists()) return r;
        try (BufferedReader b =
                new BufferedReader(
                        new InputStreamReader(new FileInputStream(f), StandardCharsets.UTF_8))) {
            for (String l; (l = b.readLine()) != null; ) {
                String[] p = l.split("\t", -1);
                // Hasta la 3.39 eran siete datos: faltaba quién vio.
                if (p.length != 7 && p.length != 8) continue;
                Tramo x = new Tramo();
                x.desde = Long.parseLong(p[0]);
                x.hasta = Long.parseLong(p[1]);
                x.tipo = p[2].charAt(0);
                x.app = p[3];
                x.titulo = p[4];
                x.canal = p[5];
                if (p[6].length() > 0) for (String i : p[6].split(",")) x.fotos.add(i);
                if (p.length == 8) x.quien = p[7];
                r.add(x);
            }
        } catch (IOException | RuntimeException e) {
            Registro.error("historial dañado", e);
        }
        return r;
    }

    private static String limpio(String s) {
        if (s == null) return "";
        String x = s.replaceAll("\\p{Cntrl}+", " ").trim();
        return x.length() > 200 ? x.substring(0, 200) : x;
    }
}
