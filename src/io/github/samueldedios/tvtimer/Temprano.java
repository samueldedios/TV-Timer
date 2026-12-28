// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.SystemClock;
import android.os.UserManager;

/**
 * Aviso de Android anterior a BOOT_COMPLETED (Android 7 o posterior). Evita la cola de apps que
 * esperan el otro. Espera a que se abran los datos de la app, que en un TV sin clave tarda un
 * instante, y pone la protección en marcha.
 */
public class Temprano extends BroadcastReceiver {
    @Override
    public void onReceive(final Context c, Intent i) {
        final PendingResult r = goAsync();
        final Handler h = new Handler();
        final long inicio = SystemClock.elapsedRealtime();
        h.post(
                new Runnable() {
                    private boolean cerrado;

                    @Override
                    public void run() {
                        long pasado = SystemClock.elapsedRealtime() - inicio;
                        boolean listo = abierto(c);
                        if (listo && Permisos.autoInicio(c)) {
                            Control k = Control.de(c.getApplicationContext());
                            k.diagnostico.hito("temprano");
                            k.avisoArranque();
                            Vigia.iniciar(c.getApplicationContext());
                        }
                        if (!cerrado && (listo || pasado > 8000)) {
                            cerrado = true;
                            r.finish();
                        }
                        if (!listo && pasado < 60000) h.postDelayed(this, 200);
                    }
                });
    }

    private static boolean abierto(Context c) {
        // isUserUnlocked existe desde Android 7; el proyecto compila con la API 23.
        try {
            return (Boolean)
                    UserManager.class
                            .getMethod("isUserUnlocked")
                            .invoke(c.getSystemService(Context.USER_SERVICE));
        } catch (Exception e) {
            return true;
        }
    }
}
