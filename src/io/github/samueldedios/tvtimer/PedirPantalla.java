// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;

/** Pantalla invisible que muestra el aviso de Android para permitir la vista en vivo. */
public class PedirPantalla extends Activity {
    private static final long INSISTIR = 30 * Reglas.MIN;
    private static long ultimo;

    /** Este TV no trae el aviso: solo queda darlo por adb. */
    static boolean sinAviso;

    /** Sin que nadie lo pulse, se pide como mucho una vez cada media hora. */
    static boolean toca() {
        return ultimo == 0 || SystemClock.elapsedRealtime() - ultimo > INSISTIR;
    }

    static void abrir(Context c) {
        ultimo = SystemClock.elapsedRealtime();
        try {
            c.startActivity(
                    new Intent(c, PedirPantalla.class)
                            .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } catch (RuntimeException e) {
            Registro.error("no se pudo pedir la pantalla", e);
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (b != null) return;
        ultimo = SystemClock.elapsedRealtime();
        try {
            startActivityForResult(aviso(), 1);
        } catch (RuntimeException e) {
            sinAviso = true;
            Registro.error("este TV no trae el aviso para ver la pantalla", e);
            finish();
        }
    }

    /** Desde Android 14 se pide la pantalla entera, sin dar a elegir una sola app. */
    private Intent aviso() {
        MediaProjectionManager m =
                (MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE);
        if (Build.VERSION.SDK_INT >= 34) {
            try {
                Class<?> c = Class.forName("android.media.projection.MediaProjectionConfig");
                Object x = c.getMethod("createConfigForDefaultDisplay").invoke(null);
                return (Intent) m.getClass().getMethod("createScreenCaptureIntent", c).invoke(m, x);
            } catch (Exception e) {
                Registro.error("aviso de pantalla entera", e);
            }
        }
        return m.createScreenCaptureIntent();
    }

    @Override
    protected void onActivityResult(int p, int r, Intent i) {
        Registro.nota("permiso para ver la pantalla: " + (r == RESULT_OK ? "sí" : "no"));
        if (r == RESULT_OK && i != null) Espejo.iniciar(this, r, i);
        finish();
    }
}
