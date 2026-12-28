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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Registro propio, en un archivo privado de la app. Cada línea se escribe al momento, para que
 * quede aunque el TV cierre la app. Los problemas llevan "!". No guarda el PIN, títulos ni canales.
 * Sin dependencias de Android.
 */
final class Registro {
    static final int TOPE = 96 * 1024;
    private static File archivo;

    /**
     * Número de encendido y segundos desde entonces: la hora puede estar mal hasta que el TV se
     * conecta.
     */
    private static int encendido;

    private static long base;

    static synchronized void abrir(File carpeta) {
        archivo = new File(carpeta, "registro.txt");
    }

    static synchronized void abrir(File carpeta, int numeroEncendido, long inicio) {
        abrir(carpeta);
        encendido = numeroEncendido;
        base = inicio;
    }

    static void nota(String s) {
        escribir(" ", s);
    }

    static void problema(String s) {
        escribir("!", s);
    }

    static void error(String s, Throwable e) {
        StringBuilder r = new StringBuilder(s + ": " + e);
        for (Throwable c = e; c != null; c = c.getCause()) {
            if (c != e) r.append(" <- ").append(c);
            StackTraceElement[] t = c.getStackTrace();
            for (int i = 0; i < Math.min(8, t.length); i++) {
                r.append(" @").append(t[i].getFileName()).append(':').append(t[i].getLineNumber());
            }
        }
        problema(r.toString());
    }

    private static synchronized void escribir(String marca, String s) {
        if (archivo == null) return;
        try {
            if (archivo.length() > TOPE) {
                File v = new File(archivo.getPath() + ".1");
                // Si no se puede rotar, se vacía: el registro nunca debe llenar el TV.
                if ((v.exists() && !v.delete()) || !archivo.renameTo(v)) {
                    new FileOutputStream(archivo).close();
                }
            }
            try (FileOutputStream o = new FileOutputStream(archivo, true)) {
                String h = new SimpleDateFormat("dd/MM HH:mm:ss", Locale.ROOT).format(new Date());
                o.write(
                        (h
                                        + " #"
                                        + encendido
                                        + " +"
                                        + (System.nanoTime() / 1000000000L - base)
                                        + "s "
                                        + marca
                                        + " "
                                        + s.replace('\n', ' ')
                                        + "\n")
                                .getBytes(StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            /* sin espacio: la app debe seguir */
        }
    }

    /** Las últimas líneas, de la más nueva a la más vieja. */
    static synchronized List<String> leer(int max) {
        List<String> r = new ArrayList<String>();
        if (archivo == null) return r;
        for (File f : new File[] {new File(archivo.getPath() + ".1"), archivo}) {
            if (f.exists()) {
                try (BufferedReader b =
                        new BufferedReader(
                                new InputStreamReader(
                                        new FileInputStream(f), StandardCharsets.UTF_8))) {
                    for (String l; (l = b.readLine()) != null; ) r.add(l);
                } catch (IOException e) {
                    /* se muestra lo que haya */
                }
            }
        }
        Collections.reverse(r);
        return r.size() > max ? new ArrayList<String>(r.subList(0, max)) : r;
    }

    static boolean esProblema(String l) {
        return l.matches("\\S+ \\S+ #\\d+ \\+-?\\d+s ! .*");
    }

    static synchronized void borrar() {
        if (archivo == null) return;
        archivo.delete();
        new File(archivo.getPath() + ".1").delete();
    }

    /** Motivos de ApplicationExitInfo, de Android 11. */
    static String motivo(int r) {
        String[] m = {
            "desconocido",
            "la app terminó sola",
            "la cerró el sistema (señal)",
            "faltó memoria",
            "error de la app",
            "error nativo",
            "la app no respondía",
            "no pudo iniciar",
            "cambió un permiso",
            "usaba demasiados recursos",
            "cierre forzado: otra app o los ajustes la detuvieron",
            "se detuvo el usuario del TV",
            "se cerró otra app de la que dependía",
            "otro motivo del sistema",
            "el sistema la congeló",
            "cambió el estado de la app",
            "se actualizó la app"
        };
        return r >= 0 && r < m.length ? m[r] : "motivo " + r;
    }
}
