// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.Activity;
import android.os.Bundle;

/**
 * Pantalla invisible que pone en marcha la protección y se cierra. La abre la propia app cuando
 * Android no permite iniciar el servicio en segundo plano, o el servidor de casa con el enlace
 * tvtimer://iniciar. No quita ningún bloqueo.
 */
public class Iniciar extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (getIntent().getData() != null) {
            Control.de(this).diagnostico.hito("red");
            Control.otraVia(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        Vigia.iniciar(this, false);
        // Un instante visible: así Android permite el servicio en primer plano.
        getWindow()
                .getDecorView()
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                finish();
                            }
                        },
                        600);
    }
}
