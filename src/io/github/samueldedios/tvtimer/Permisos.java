// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.ActivityManager;
import android.app.AppOpsManager;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.PowerManager;
import android.os.Process;
import android.provider.Settings;

/** Qué permisos hay y cuáles faltan, según la edición, la versión de Android y la marca del TV. */
final class Permisos {
    private static Boolean completa;

    /**
     * La edición directa no declara Accesibilidad ni notificaciones: se instala sin PC y mide con
     * "Acceso a uso".
     */
    static boolean completa(Context c) {
        if (completa == null) {
            try {
                c.getPackageManager().getServiceInfo(new ComponentName(c, BloqueoService.class), 0);
                completa = true;
            } catch (PackageManager.NameNotFoundException e) {
                completa = false;
            }
        }
        return completa;
    }

    /** Indica si los límites se están aplicando. */
    static boolean activa(Context c) {
        return completa(c)
                ? BloqueoService.instancia != null
                : Vigia.vivo && superponer(c) && uso(c);
    }

    /**
     * La protección ya funcionó alguna vez: los permisos están dados aunque el servicio aún esté
     * arrancando.
     */
    static boolean configurada(Context c, Datos d) {
        return d.prefs.getBoolean(completa(c) ? "tuvoAcceso" : "tuvoDirecta", false);
    }

    static boolean superponer(Context c) {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(c);
    }

    /**
     * Android 10 o posterior no da este permiso en equipos de poca memoria. Ahí hace falta la
     * edición completa.
     */
    static boolean sinSuperponer(Context c) {
        return Build.VERSION.SDK_INT >= 29
                && !superponer(c)
                && ((ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE))
                        .isLowRamDevice();
    }

    /**
     * Exento del ahorro de energía: permite que el sistema reinicie el servicio si cierra la app.
     */
    static boolean sinAhorro(Context c) {
        return Build.VERSION.SDK_INT < 23
                || ((PowerManager) c.getSystemService(Context.POWER_SERVICE))
                        .isIgnoringBatteryOptimizations(c.getPackageName());
    }

    /**
     * Safety Guard, la app de TCL que decide cuáles pueden iniciarse solas. null si el TV no la
     * tiene.
     */
    static Intent guardiaTcl(Context c) {
        PackageManager m = c.getPackageManager();
        Intent i = m.getLeanbackLaunchIntentForPackage("com.tcl.guard");
        return i != null ? i : m.getLaunchIntentForPackage("com.tcl.guard");
    }

    /**
     * TV que decide qué apps se inician solas. Los demás solo necesitan los permisos de Android.
     */
    static boolean restringe(Context c) {
        return guardiaTcl(c) != null
                || "TCL".equalsIgnoreCase(Build.MANUFACTURER)
                || "TCL".equalsIgnoreCase(Build.BRAND);
    }

    /**
     * Un adulto puede apagar el inicio automático. Se lee sin crear Control, para no iniciar nada.
     */
    static boolean autoInicio(Context c) {
        return c.getSharedPreferences("tvtimer", Context.MODE_PRIVATE)
                .getBoolean("autoInicio", true);
    }

    static boolean uso(Context c) {
        return ((AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE))
                        .checkOpNoThrow(
                                "android:get_usage_stats", Process.myUid(), c.getPackageName())
                == AppOpsManager.MODE_ALLOWED;
    }

    static boolean avisos(Context c) {
        String s =
                Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        return s != null && s.contains(c.getPackageName() + "/");
    }

    static boolean admin(Context c) {
        DevicePolicyManager d =
                (DevicePolicyManager) c.getSystemService(Context.DEVICE_POLICY_SERVICE);
        return d != null && d.isAdminActive(new ComponentName(c, Admin.class));
    }
}
