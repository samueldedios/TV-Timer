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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * El resumen de cada día durante {@link #DIAS} días: tiempo por app y por hora, y bloqueos. El
 * {@link Historial} guarda el detalle, pero solo un mes. Un renglón por día ocupa muy poco. Sin
 * dependencias de Android.
 */
final class Historico {
    static final int DIAS = 1100;

    static final class Dia {
        final Map<String, Long> apps = new HashMap<String, Long>();
        final long[] horas = new long[24];
        int bloqueos;

        /** Lo mismo, de cada hijo o del padre, por su id. Lo que falta es de quién no se supo. */
        final Map<String, Dia> hijos = new HashMap<String, Dia>();

        /** Solo lo de uno; con {@link Personas#NADIE}, lo que no se sabe de quién es. */
        Dia de(String quien) {
            Dia r = new Dia();
            if (!quien.equals(Personas.NADIE)) {
                Dia x = hijos.get(quien);
                return x == null ? r : x;
            }
            r.apps.putAll(apps);
            System.arraycopy(horas, 0, r.horas, 0, 24);
            r.bloqueos = bloqueos;
            for (Dia x : hijos.values()) {
                for (Map.Entry<String, Long> e : x.apps.entrySet()) {
                    long queda = Reglas.de(r.apps, e.getKey()) - e.getValue();
                    if (queda > 0) r.apps.put(e.getKey(), queda);
                    else r.apps.remove(e.getKey());
                }
                for (int i = 0; i < 24; i++) r.horas[i] = Math.max(0, r.horas[i] - x.horas[i]);
                r.bloqueos = Math.max(0, r.bloqueos - x.bloqueos);
            }
            return r;
        }

        long total() {
            long t = 0;
            for (long x : apps.values()) t += x;
            return t;
        }
    }

    private final File archivo;
    private TreeMap<Long, Dia> dias;

    /** Para mostrar el nombre de apps que ya no están instaladas. */
    private final Map<String, String> nombres = new HashMap<String, String>();

    Historico(File archivo) {
        this.archivo = archivo;
    }

    synchronized Dia dia(long d) {
        abrir();
        return dias.get(d);
    }

    /** Los días guardados, del más antiguo al más reciente. */
    synchronized List<Long> cuales() {
        abrir();
        return new ArrayList<Long>(dias.keySet());
    }

    synchronized String nombre(String app) {
        abrir();
        return nombres.get(app);
    }

    /** No escribe en el disco: al terminar, {@link #guardar}. */
    synchronized void poner(long d, Dia x) {
        abrir();
        dias.put(d, x);
    }

    synchronized void llamar(String app, String nombre) {
        abrir();
        nombres.put(app, nombre.replaceAll("\\p{Cntrl}+", " "));
    }

    synchronized void guardar(long hoy) {
        abrir();
        dias.headMap(hoy - DIAS, true).clear();
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, String> e : nombres.entrySet()) {
            b.append("n\t").append(e.getKey()).append('\t').append(e.getValue()).append('\n');
        }
        for (Map.Entry<Long, Dia> e : dias.entrySet()) {
            b.append("d\t").append(e.getKey());
            escribir(b, e.getValue());
            // En renglones aparte: una versión anterior a la 3.50 los salta y lee el resto.
            for (Map.Entry<String, Dia> h : e.getValue().hijos.entrySet()) {
                b.append("h\t").append(e.getKey()).append('\t').append(h.getKey());
                escribir(b, h.getValue());
            }
        }
        File n = new File(archivo.getPath() + ".tmp");
        try {
            try (FileOutputStream o = new FileOutputStream(n)) {
                o.write(b.toString().getBytes(StandardCharsets.UTF_8));
            }
            // Se cambia de golpe: un corte de luz deja el archivo anterior, no uno a medias.
            if (!n.renameTo(archivo)) throw new IOException("no se pudo cambiar");
        } catch (IOException e) {
            Registro.error("histórico", e);
        }
    }

    private static void escribir(StringBuilder b, Dia x) {
        b.append('\t').append(x.bloqueos).append('\t');
        for (int i = 0; i < 24; i++) b.append(i > 0 ? "," : "").append(x.horas[i]);
        b.append('\t');
        String coma = "";
        for (Map.Entry<String, Long> a : x.apps.entrySet()) {
            b.append(coma).append(a.getKey()).append('=').append(a.getValue());
            coma = ",";
        }
        b.append('\n');
    }

    synchronized void borrar() {
        abrir();
        dias.clear();
        nombres.clear();
        if (archivo.exists() && !archivo.delete()) Registro.problema("no se borró el histórico");
    }

    private void abrir() {
        if (dias != null) return;
        dias = new TreeMap<Long, Dia>();
        if (!archivo.exists()) return;
        try (BufferedReader b =
                new BufferedReader(
                        new InputStreamReader(
                                new FileInputStream(archivo), StandardCharsets.UTF_8))) {
            for (String l; (l = b.readLine()) != null; ) leer(l.split("\t", -1));
        } catch (IOException e) {
            Registro.error("histórico", e);
        }
    }

    private static Dia leer(String bloqueos, String horas, String apps) {
        Dia x = new Dia();
        x.bloqueos = Integer.parseInt(bloqueos);
        String[] h = horas.split(",");
        for (int i = 0; i < 24; i++) x.horas[i] = Long.parseLong(h[i]);
        if (apps.length() == 0) return x;
        for (String a : apps.split(",")) {
            int i = a.indexOf('=');
            x.apps.put(a.substring(0, i), Long.parseLong(a.substring(i + 1)));
        }
        return x;
    }

    /** Un renglón dañado se salta; los demás días se conservan. */
    private void leer(String[] p) {
        try {
            if (p[0].equals("n") && p.length == 3) nombres.put(p[1], p[2]);
            if (p[0].equals("d") && p.length == 5) {
                dias.put(Long.parseLong(p[1]), leer(p[2], p[3], p[4]));
            } else if (p[0].equals("h") && p.length == 6) {
                Dia d = dias.get(Long.parseLong(p[1]));
                if (d != null) d.hijos.put(p[2], leer(p[3], p[4], p[5]));
            }
        } catch (RuntimeException e) {
            Registro.problema("histórico: un día dañado");
        }
    }
}
