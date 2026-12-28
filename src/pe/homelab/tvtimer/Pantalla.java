// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.content.Intent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Base de cada grupo de pantallas de los ajustes. MainActivity guarda lo común (el PIN, el foco, el
 * botón Atrás y las piezas de dibujo); aquí hay atajos con los mismos nombres. Cada método de una
 * pantalla la dibuja completa: se vuelve a llamar para refrescarla.
 */
abstract class Pantalla {
    final MainActivity act;
    final Control control;
    final Reglas reglas;

    Pantalla(MainActivity act) {
        this.act = act;
        control = act.control;
        reglas = act.reglas;
    }

    /** Acción de un botón. */
    abstract static class AlPulsar implements View.OnClickListener {
        abstract void pulsar();

        @Override
        public void onClick(View v) {
            pulsar();
        }
    }

    final String t(int id, Object... v) {
        return act.t(id, v);
    }

    final int dp(int x) {
        return act.dp(x);
    }

    final String dur(long ms) {
        return act.dur(ms);
    }

    final String siNo(boolean x) {
        return act.siNo(x);
    }

    final String limite(int min) {
        return act.limite(min);
    }

    final LinearLayout base(String id, String titulo, String desc, Runnable atras) {
        return act.base(id, titulo, desc, atras);
    }

    final Ui.Fila fila(LinearLayout v, String s, View.OnClickListener c) {
        return act.fila(v, s, c);
    }

    final TextView nota(LinearLayout v, String s, int color) {
        return act.nota(v, s, color);
    }

    final void seccion(LinearLayout v, String s) {
        act.seccion(v, s);
    }

    final void ajuste(LinearLayout v, String s, Ui.Ajuste a) {
        act.ajuste(v, s, a);
    }

    final void medidor(String s, String valor, float f) {
        act.medidor(s, valor, f);
    }

    final void recordar(View f) {
        act.recordar(f);
    }

    final void avisar(String s) {
        act.avisar(s);
    }

    final boolean lista() {
        return act.lista();
    }

    final void abrir(Intent i) {
        act.abrir(i);
    }
}
