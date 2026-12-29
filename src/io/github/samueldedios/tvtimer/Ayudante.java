// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.IOException;
import java.util.regex.Pattern;

/**
 * Órdenes para darse los permisos que el TV no muestra, y su comprobación. Sin dependencias de
 * Android.
 */
final class Ayudante {
    interface Consola {
        String orden(String c) throws IOException;
    }

    static final int NO = 0, SI = 1, NO_HACE_FALTA = 2, PENDIENTE = -1, EN_CURSO = 3;

    /** El permiso de inicio es propio de TCL y se llama distinto según el modelo. */
    private static final String[] INICIO = {"AUTO_START", "APP_AUTO_START"};

    /** Para la vista en vivo: Android deja de preguntar en cada encendido. */
    static void verPantalla(Consola c, String p) throws IOException {
        c.orden("appops set " + p + " PROJECT_MEDIA allow");
    }

    static void dar(Consola c, String p) throws IOException {
        for (String o :
                new String[] {
                    "SYSTEM_ALERT_WINDOW",
                    "GET_USAGE_STATS",
                    "REQUEST_INSTALL_PACKAGES",
                    "AUTO_START",
                    "APP_AUTO_START",
                    "ASSOC_START"
                }) {
            c.orden("appops set " + p + " " + o + " allow");
        }
        c.orden("dumpsys deviceidle whitelist +" + p);
        c.orden("pm grant " + p + " android.permission.POST_NOTIFICATIONS");
        // Guarda los permisos en disco ya; si no, desenchufar el TV puede perderlos.
        c.orden("appops write-settings");
    }

    /** Vuelve a preguntar al TV: SI, NO, o NO_HACE_FALTA si este modelo no tiene ese permiso. */
    static int inicio(Consola c, String p) throws IOException {
        boolean existe = false;
        for (String o : INICIO) {
            String r = c.orden("appops get " + p + " " + o);
            if (r.contains("nknown operation")) continue;
            existe = true;
            if (Pattern.compile("(?m)^\\s*(" + o + "|Default mode): allow").matcher(r).find()) {
                return SI;
            }
        }
        return existe ? NO : NO_HACE_FALTA;
    }
}
