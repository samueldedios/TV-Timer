// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.os.Build;
import android.os.SystemClock;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Lo que hace falta para averiguar un fallo sin tener el TV delante. No guarda datos personales.
 */
final class Diagnostico {
    private final Control control;

    Diagnostico(Control control) {
        this.control = control;
    }

    void iniciarRegistro() {
        Registro.abrir(
                control.contexto.getFilesDir(),
                control.numero(),
                System.nanoTime() / 1000000000L - SystemClock.elapsedRealtime() / 1000);
        Registro.nota(
                "inicia la app "
                        + control.version()
                        + ", Android "
                        + Build.VERSION.RELEASE
                        + ", "
                        + Build.MANUFACTURER
                        + " "
                        + Build.MODEL);
        final Thread.UncaughtExceptionHandler antes = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(
                new Thread.UncaughtExceptionHandler() {
                    @Override
                    public void uncaughtException(Thread t, Throwable e) {
                        Registro.error("la app falló en " + t.getName(), e);
                        if (antes != null) antes.uncaughtException(t, e);
                    }
                });
        if (Build.VERSION.SDK_INT >= 23) Sonido.vigilar(control.contexto, control.principal);
    }

    /**
     * Anota por qué Android cerró la app desde la última vez. Existe desde Android 11; el proyecto
     * compila con la API 23.
     */
    void registrarCierres() {
        long visto = control.datos.prefs.getLong("cierreVisto", 0),
                nuevo = visto,
                e = SystemClock.elapsedRealtime(),
                latido = control.datos.prefs.getLong("latido", -1);
        if (control.datos.prefs.getInt("latidoN", -1) == control.numero()
                && latido >= 0
                && e - latido > 15000) {
            Registro.problema(
                    "la app estuvo cerrada unos " + (e - latido) / 1000 + " s con el TV encendido");
        }
        if (Build.VERSION.SDK_INT < 30) return;
        try {
            Object m = control.contexto.getSystemService(Context.ACTIVITY_SERVICE);
            List<?> l =
                    (List<?>)
                            m.getClass()
                                    .getMethod(
                                            "getHistoricalProcessExitReasons",
                                            String.class,
                                            int.class,
                                            int.class)
                                    .invoke(m, control.contexto.getPackageName(), 0, 8);
            for (int i = l.size() - 1; i >= 0; i--) {
                Object x = l.get(i);
                long t = (Long) x.getClass().getMethod("getTimestamp").invoke(x);
                if (t <= visto) continue;
                nuevo = Math.max(nuevo, t);
                Registro.problema(
                        "cierre a las "
                                + new SimpleDateFormat("dd/MM HH:mm:ss", Locale.ROOT)
                                        .format(new Date(t))
                                + ": "
                                + Registro.motivo(
                                        (Integer) x.getClass().getMethod("getReason").invoke(x))
                                + " ("
                                + x.getClass().getMethod("getDescription").invoke(x)
                                + ", importancia "
                                + x.getClass().getMethod("getImportance").invoke(x)
                                + ")");
            }
            control.datos.prefs.edit().putLong("cierreVisto", nuevo).apply();
        } catch (Exception x) {
            Registro.error("no se pudo leer por qué se cerró", x);
        }
    }

    /** Anota cuándo llegó cada aviso en este encendido, en segundos desde que arrancó el TV. */
    void hito(String n) {
        if (Build.VERSION.SDK_INT < 24) return;
        if (control.datos.prefs.getInt("hitoN", -1) != control.numero()) {
            control.datos
                    .prefs
                    .edit()
                    .putInt("hitoN", control.numero())
                    .putString("hitos", "")
                    .apply();
        }
        String h = control.datos.prefs.getString("hitos", "");
        if (!h.contains(n)) Registro.nota("arranque: aviso " + n);
        if (!h.contains(n)) {
            control.datos
                    .prefs
                    .edit()
                    .putString(
                            "hitos", h + " " + n + "=" + SystemClock.elapsedRealtime() / 1000 + "s")
                    .apply();
        }
    }

    /** Una sola foto de estas líneas basta para saber qué falla. No incluye datos personales. */
    String texto() {
        return "TV Timer "
                + control.version()
                + (Permisos.completa(control.contexto) ? " completa" : " directa")
                + " | Android "
                + Build.VERSION.RELEASE
                + " | "
                + Build.MANUFACTURER
                + " "
                + Build.MODEL
                + "\nPIN="
                + si(control.datos.hayPin())
                + " sobre="
                + si(Permisos.superponer(control.contexto))
                + " uso="
                + si(Permisos.uso(control.contexto))
                + " fondo="
                + si(Permisos.sinAhorro(control.contexto))
                + " listo="
                + si(Permisos.configurada(control.contexto, control.datos))
                + " guard="
                + si(Permisos.guardiaTcl(control.contexto) != null)
                + " pedir="
                + control.alEncender()
                + "\nencendido "
                + (Build.VERSION.SDK_INT < 24 ? 0 : control.numero())
                + ":"
                + control.datos.prefs.getString("hitos", "")
                + " | ahora="
                + SystemClock.elapsedRealtime() / 1000
                + "s"
                + "\ntapado="
                + control.datos.prefs.getInt("tapado", 0)
                + " "
                + control.datos.prefs.getString("tapadoPor", "");
    }

    static String si(boolean x) {
        return x ? "1" : "0";
    }
}
