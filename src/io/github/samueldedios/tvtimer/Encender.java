// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.view.WindowManager;

/**
 * Ventana transparente que prende la pantalla y se cierra. Es la vía que recomienda Android; el
 * wake lock ayuda en los TV que no abren ventanas mientras están en espera.
 */
public class Encender extends Activity {
    @SuppressWarnings("deprecation")
    static void abrir(Context c, PowerManager p) {
        try {
            p.newWakeLock(
                            PowerManager.SCREEN_BRIGHT_WAKE_LOCK
                                    | PowerManager.ACQUIRE_CAUSES_WAKEUP,
                            "tvtimer:encender")
                    .acquire(3000);
        } catch (RuntimeException e) {
            Registro.error("encender: wake lock", e);
        }
        try {
            c.startActivity(
                    new Intent(c, Encender.class)
                            .addFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK
                                            | Intent.FLAG_ACTIVITY_NO_ANIMATION));
        } catch (RuntimeException e) {
            Registro.error("encender: ventana", e);
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow()
                .addFlags(
                        WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE);
        new Handler(Looper.getMainLooper())
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                finish();
                                overridePendingTransition(0, 0);
                            }
                        },
                        1500);
    }
}
