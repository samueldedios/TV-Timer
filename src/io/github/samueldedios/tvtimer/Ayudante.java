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

    private static final String TEMPORAL = "/data/local/tmp/tvtimer";

    /**
     * Lo que hace el TV por su cuenta: instala el APK y, si sale bien, da los permisos que solo
     * existen con todas las funciones. Android cierra la app al reemplazarla y con ella la
     * conexión; por eso va en segundo plano y sin atender el aviso de cierre (HUP).
     */
    static String guion(String p) {
        String acc = p + "/" + p + ".BloqueoService";
        return "T="
                + TEMPORAL
                + "; rm -f $T.log; (trap '' HUP; pm install -r $T.apk > $T.log 2>&1; rm -f $T.apk;"
                + " case \"$(cat $T.log)\" in *Success*)"
                + " appops set "
                + p
                + " ACCESS_RESTRICTED_SETTINGS allow;"
                + " A=$(settings get secure enabled_accessibility_services);"
                + " case \"$A\" in *"
                + acc
                + "*) N=\"$A\";; ''|null) N="
                + acc
                + ";; *) N=\"$A:"
                + acc
                + "\";; esac;"
                + " settings put secure enabled_accessibility_services \"$N\";"
                + " settings put secure accessibility_enabled 1;"
                + " cmd notification allow_listener "
                + p
                + "/"
                + p
                + ".Avisos;"
                + " am start -n "
                + p
                + "/.MainActivity;; esac) > /dev/null 2>&1 < /dev/null &";
    }

    /**
     * Instala el APK con la depuración de este mismo TV. Si sale bien, lo normal es que no llegue a
     * volver: Android cierra la app. Devuelve qué respondió el TV si falló.
     */
    static String instalar(Adb c, String p, byte[] apk) throws IOException {
        c.subir("exec:cat > " + TEMPORAL + ".apk", apk);
        // "cat" termina un instante después de recibir lo último. Android 5 no trae "wc".
        String n = "";
        for (int i = 0; i < 20; i++) {
            dormir(250);
            n = c.orden("wc -c < " + TEMPORAL + ".apk");
            if (n.equals(String.valueOf(apk.length))) break;
        }
        if (n.matches("\\d+") && Integer.parseInt(n) != apk.length) {
            c.orden("rm -f " + TEMPORAL + ".apk");
            return "la copia llegó incompleta: " + n + " de " + apk.length;
        }
        c.orden(guion(p));
        for (int i = 0; i < 120; i++) {
            dormir(1000);
            String r = c.orden("cat " + TEMPORAL + ".log 2>/dev/null");
            if (r.contains("Success")) return "";
            if (r.contains("Failure") || r.contains("Error") || r.contains("Exception")) return r;
        }
        return "el instalador no contestó";
    }

    private static void dormir(int ms) throws IOException {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            throw new IOException(e.toString());
        }
    }
}
