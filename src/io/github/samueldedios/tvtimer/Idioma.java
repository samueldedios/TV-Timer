// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;

import java.util.Locale;

/**
 * Textos en el idioma del TV o en el elegido en la app. Sin traducción disponible se usa inglés.
 */
final class Idioma {
    /** "" es automático: Android elige según la configuración del TV. */
    static final String[] CODIGOS = {"", "es", "en", "pt"};

    static final String[] NOMBRES = {"", "Español", "English", "Português"};

    private static Resources fijo;
    private static String codigoFijo = "";

    static String elegido(Context c) {
        return c.getSharedPreferences("tvtimer", Context.MODE_PRIVATE).getString("idioma", "");
    }

    static void elegir(Context c, String codigo) {
        c.getSharedPreferences("tvtimer", Context.MODE_PRIVATE)
                .edit()
                .putString("idioma", codigo)
                .apply();
    }

    static synchronized Resources de(Context c) {
        String k = elegido(c);
        if (k.length() == 0) return c.getResources();
        if (fijo == null || !k.equals(codigoFijo)) {
            fijo = en(c, k);
            codigoFijo = k;
        }
        return fijo;
    }

    /** Textos en un idioma dado, sin cambiar el elegido: la página web tiene el suyo. */
    static Resources en(Context c, String codigo) {
        Configuration f = new Configuration(c.getResources().getConfiguration());
        f.setLocale(new Locale(codigo));
        return c.getApplicationContext().createConfigurationContext(f).getResources();
    }

    static String t(Context c, int id, Object... v) {
        return v.length == 0 ? de(c).getString(id) : de(c).getString(id, v);
    }

    static String n(Context c, int id, int cantidad, Object... v) {
        return de(c).getQuantityString(id, cantidad, v);
    }

    static String duracion(Context c, long ms) {
        int m = (int) Motor.minutos(ms), h = m / 60;
        m %= 60;
        String a = n(c, R.plurals.horas, h, h), b = n(c, R.plurals.minutos, m, m);
        return h == 0 ? b : m == 0 ? a : t(c, R.string.dur_y, a, b);
    }
}
