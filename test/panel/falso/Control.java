// SPDX-License-Identifier: GPL-3.0-or-later
package io.github.samueldedios.tvtimer;

import android.content.Context;

import java.lang.reflect.Field;

/** Reemplazos mínimos de las clases que dibujan o vigilan el TV. */
final class Control {
    final Reglas reglas = new Reglas();

    long ahora() {
        return System.currentTimeMillis() + java.util.TimeZone.getDefault().getRawOffset() * 0;
    }

    String horaTexto(long t) {
        return "20:30";
    }

    String nombre(String p) {
        return p.equals("com.rara") ? "App\nrara\t" : p.equals("com.vacia") ? "" : "YouTube";
    }
}

final class Registro {
    static void nota(String s) {}
}

/** Devuelve el nombre del texto, para comprobar cuál se eligió. */
final class Idioma {
    static String t(Context c, int id, Object... v) {
        try {
            for (Field f : R.string.class.getFields()) if (f.getInt(null) == id) return f.getName();
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
        return "?";
    }
}
