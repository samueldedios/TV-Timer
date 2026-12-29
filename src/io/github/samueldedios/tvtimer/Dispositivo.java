// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Resources;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Environment;
import android.os.StatFs;
import android.os.SystemClock;
import android.util.DisplayMetrics;
import android.view.Display;

import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Datos del TV o TV box que ayudan a resolver un problema. Se leen al abrir la pantalla y no se
 * guardan. Sin número de serie, dirección MAC ni cuentas: no hacen falta.
 */
final class Dispositivo {
    /** El primer dato de TV Timer: antes van los del equipo. */
    static final String APP = "app";

    private final Control control;
    private final Context c;
    private final Resources r;
    private final List<String[]> datos = new ArrayList<String[]>();

    private Dispositivo(Control control, Resources r) {
        this.control = control;
        this.c = control.contexto;
        this.r = r;
    }

    /** Cada dato es {clave, nombre, valor}. El que el equipo no informa no aparece. */
    static List<String[]> leer(Control control, Resources r) {
        Dispositivo d = new Dispositivo(control, r);
        d.equipo();
        d.app();
        return d.datos;
    }

    static String modelo() {
        return Equipo.modelo(Build.MANUFACTURER, Build.MODEL);
    }

    private void poner(String clave, int nombre, String valor) {
        if (valor != null && valor.trim().length() > 0 && !valor.equals(Build.UNKNOWN)) {
            datos.add(new String[] {clave, r.getString(nombre), valor.trim()});
        }
    }

    private void equipo() {
        poner("modelo", R.string.dv_modelo, modelo());
        poner(
                "android",
                R.string.dv_android,
                Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")");
        if (Build.VERSION.SDK_INT >= 23) {
            poner("parche", R.string.dv_parche, Build.VERSION.SECURITY_PATCH);
        }
        poner("sistema", R.string.dv_sistema, Build.DISPLAY);
        poner("chip", R.string.dv_chip, chip());
        poner("memoria", R.string.dv_memoria, memoria());
        poner("espacio", R.string.dv_espacio, espacio());
        poner("pantalla", R.string.dv_pantalla, pantalla());
        String[] red = Compartir.red();
        if (red == null) {
            poner("red", R.string.dv_red, r.getString(R.string.dv_sin_red));
        } else {
            int via = Equipo.via(red[0]);
            String como =
                    via == Equipo.WIFI
                            ? "Wi-Fi, "
                            : via == Equipo.CABLE ? r.getString(R.string.dv_cable) + ", " : "";
            poner("red", R.string.dv_red, como + red[1]);
        }
        poner(
                "encendido",
                R.string.dv_encendido,
                Equipo.lleva(SystemClock.elapsedRealtime() / Reglas.MIN));
    }

    private void app() {
        boolean completa = Permisos.completa(c);
        poner(
                APP,
                R.string.dv_version,
                control.version()
                        + ", "
                        + r.getString(completa ? R.string.dv_completa : R.string.dv_directa));
        poner("id", R.string.dv_id, c.getPackageName());
        try {
            PackageInfo p = c.getPackageManager().getPackageInfo(c.getPackageName(), 0);
            DateFormat f =
                    DateFormat.getDateTimeInstance(
                            DateFormat.MEDIUM, DateFormat.SHORT, r.getConfiguration().locale);
            poner("instalada", R.string.dv_instalada, f.format(new Date(p.firstInstallTime)));
            if (p.lastUpdateTime != p.firstInstallTime) {
                poner("actualizada", R.string.dv_actualizada, f.format(new Date(p.lastUpdateTime)));
            }
        } catch (PackageManager.NameNotFoundException e) {
            Registro.error("no se encontró la propia app", e);
        }
        int[] vias = {
            R.string.dv_img_no, R.string.dv_img_acc, R.string.dv_img_permiso, R.string.dv_img_adb
        };
        poner("imagen", R.string.dv_imagen, r.getString(vias[control.capturas.via()]));
    }

    /** SOC_MODEL existe desde Android 12; el proyecto compila con la API 23. */
    private static String chip() {
        String s = Build.HARDWARE;
        if (Build.VERSION.SDK_INT >= 31) {
            try {
                String m = (String) Build.class.getField("SOC_MODEL").get(null);
                if (m != null && !m.equals(Build.UNKNOWN)) {
                    s =
                            Equipo.modelo(
                                    (String) Build.class.getField("SOC_MANUFACTURER").get(null), m);
                }
            } catch (ReflectiveOperationException e) {
                Registro.nota("este Android no informa el procesador");
            }
        }
        return s
                + ", "
                + Runtime.getRuntime().availableProcessors()
                + " × "
                + Build.SUPPORTED_ABIS[0];
    }

    private String memoria() {
        ActivityManager.MemoryInfo m = new ActivityManager.MemoryInfo();
        ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).getMemoryInfo(m);
        return libre(m.availMem, m.totalMem, 1L << 30);
    }

    private String espacio() {
        try {
            StatFs s = new StatFs(Environment.getDataDirectory().getPath());
            return libre(s.getAvailableBytes(), s.getTotalBytes(), 1000000000L);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private String libre(long libre, long total, long giga) {
        boolean coma = r.getConfiguration().locale.getLanguage().equals("pt");
        return r.getString(
                R.string.dv_libre,
                Equipo.gigas(libre, giga, coma),
                Equipo.gigas(total, giga, coma));
    }

    /** El tamaño con el que Android dibuja. Muchos TV 4K usan 1920 x 1080 para los menús. */
    private String pantalla() {
        Display d =
                ((DisplayManager) c.getSystemService(Context.DISPLAY_SERVICE))
                        .getDisplay(Display.DEFAULT_DISPLAY);
        if (d == null) return null;
        DisplayMetrics m = new DisplayMetrics();
        d.getRealMetrics(m);
        String s =
                m.widthPixels
                        + " × "
                        + m.heightPixels
                        + ", "
                        + Math.round(d.getRefreshRate())
                        + " Hz";
        if (Build.VERSION.SDK_INT < 23) return s;
        int ancho = 0, alto = 0;
        for (Display.Mode x : d.getSupportedModes()) {
            if ((long) x.getPhysicalWidth() * x.getPhysicalHeight() > (long) ancho * alto) {
                ancho = x.getPhysicalWidth();
                alto = x.getPhysicalHeight();
            }
        }
        return (long) ancho * alto > (long) m.widthPixels * m.heightPixels
                ? s + " (" + r.getString(R.string.dv_hasta, ancho + " × " + alto) + ")"
                : s;
    }
}
