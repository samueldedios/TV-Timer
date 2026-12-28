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
            Dia x = e.getValue();
            b.append("d\t").append(e.getKey()).append('\t').append(x.bloqueos).append('\t');
            for (int i = 0; i < 24; i++) b.append(i > 0 ? "," : "").append(x.horas[i]);
            b.append('\t');
            String coma = "";
            for (Map.Entry<String, Long> a : x.apps.entrySet()) {
                b.append(coma).append(a.getKey()).append('=').append(a.getValue());
                coma = ",";
            }
            b.append('\n');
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

    /** Un renglón dañado se salta; los demás días se conservan. */
    private void leer(String[] p) {
        try {
            if (p[0].equals("n") && p.length == 3) nombres.put(p[1], p[2]);
            if (!p[0].equals("d") || p.length != 5) return;
            Dia x = new Dia();
            x.bloqueos = Integer.parseInt(p[2]);
            String[] h = p[3].split(",");
            for (int i = 0; i < 24; i++) x.horas[i] = Long.parseLong(h[i]);
            if (p[4].length() > 0) {
                for (String a : p[4].split(",")) {
                    int i = a.indexOf('=');
                    x.apps.put(a.substring(0, i), Long.parseLong(a.substring(i + 1)));
                }
            }
            dias.put(Long.parseLong(p[1]), x);
        } catch (RuntimeException e) {
            Registro.problema("histórico: un día dañado");
        }
    }
}
