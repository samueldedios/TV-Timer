// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.WindowManager;

/**
 * Segundo sostén del bloqueo. Algunas pantallas del sistema, como los avisos de Bluetooth, ocultan
 * las ventanas que se muestran sobre otras apps. Una pantalla propia no se puede ocultar así: el
 * bloqueo pasa a ella hasta que termina. También detiene el video que quedó detrás: Android para a
 * una app cuando otra pantalla la cubre, cosa que no hace con una ventana superpuesta.
 */
public class Cubierta extends Activity implements Anfitrion {
    /** La que se ve ahora; null si no hay. */
    static Cubierta actual;

    private static Cubierta creada;
    private static Anfitrion servicio;
    private static long pedida;

    /** Hay una puesta o a punto de aparecer. */
    static boolean puesta() {
        return creada != null || (pedida > 0 && SystemClock.elapsedRealtime() - pedida < 3000);
    }

    static void abrir(Anfitrion a) {
        pedida = SystemClock.elapsedRealtime();
        servicio = a;
        try {
            a.contexto()
                    .startActivity(
                            new Intent(a.contexto(), Cubierta.class)
                                    .addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_NO_ANIMATION
                                                    | Intent.FLAG_ACTIVITY_REORDER_TO_FRONT));
        } catch (RuntimeException e) {
            Registro.error("no se pudo abrir la pantalla propia", e);
        }
    }

    static void cerrar() {
        pedida = 0;
        if (creada == null) return;
        creada.finish();
        creada.overridePendingTransition(0, 0);
        actual = null;
        creada = null;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().getDecorView().setBackgroundColor(0xFF14222C);
        // Si Android la recupera por su cuenta, no hay bloqueo que sostener.
        if (servicio == null) {
            finish();
            return;
        }
        creada = this;
    }

    @Override
    protected void onResume() {
        super.onResume();
        Registro.nota("pantalla propia al frente");
        if (creada == this) actual = this;
    }

    @Override
    protected void onStop() {
        Registro.nota("pantalla propia tapada o cerrada");
        // La ventana del bloqueo no puede sobrevivir a esta pantalla; el servicio la vuelve a poner
        // en un segundo.
        if (actual == this) actual = null;
        Control.de(this).soltar(this);
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (creada == this) creada = null;
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {}

    @Override
    public Context contexto() {
        return this;
    }

    @Override
    public int tipoVentana() {
        return WindowManager.LayoutParams.TYPE_APPLICATION;
    }

    @Override
    public void inicio() {
        servicio.inicio();
    }

    @Override
    public void atras() {}

    @Override
    public boolean apagar() {
        return servicio.apagar();
    }
}
