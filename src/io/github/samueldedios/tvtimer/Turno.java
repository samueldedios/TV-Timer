// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Un padre ya había entrado y vuelve a los círculos: cuánto falta para que la protección se active
 * sola, y qué hacer con ese tiempo. No pide código, porque nada de aquí da tiempo: renovarlo sí lo
 * pide.
 */
final class Turno extends LinearLayout {
    static final int SEGUIR = 0, ACTIVAR = 1, RENOVAR = 2;

    private final Control control;
    private final TextView falta, hasta;
    private final TextView[] botones = new TextView[3];
    int cual;

    Turno(Context c, Control control) {
        super(c);
        this.control = control;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        falta = letra(c, 64, Ui.TEXTO);
        falta.setFontFeatureSettings("tnum");
        hasta = letra(c, 19, Ui.SUAVE);
        addView(falta);
        addView(hasta);
        LinearLayout f = new LinearLayout(c);
        f.setPadding(0, control.dp(26), 0, control.dp(4));
        for (int i = 0; i < botones.length; i++) f.addView(boton(c, i));
        addView(f, new LayoutParams(-2, -2));
    }

    private static TextView letra(Context c, int n, int color) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private View boton(Context c, final int i) {
        TextView b = letra(c, 18, Ui.TEXTO);
        b.setFocusable(false);
        b.setOnClickListener(
                new OnClickListener() {
                    @Override
                    public void onClick(View x) {
                        cual = i;
                        control.bloqueo.pulsar(KeyEvent.KEYCODE_DPAD_CENTER);
                    }
                });
        LayoutParams p = new LayoutParams(-2, -2);
        p.leftMargin = p.rightMargin = control.dp(7);
        b.setLayoutParams(p);
        botones[i] = b;
        return b;
    }

    void mover(int k) {
        if (k == KeyEvent.KEYCODE_DPAD_LEFT) cual = Math.max(SEGUIR, cual - 1);
        if (k == KeyEvent.KEYCODE_DPAD_RIGHT) cual = Math.min(RENOVAR, cual + 1);
    }

    /** fin: cuándo se activa sola. */
    void actualizar(long fin) {
        falta.setText(Motor.cuenta(Math.max(0, fin - control.ahora())));
        hasta.setText(t(R.string.tu_hasta, control.horaTexto(fin)));
        String[] s = {
            t(R.string.tu_seguir),
            t(R.string.tu_activar),
            t(R.string.tu_renovar, Equipo.breve(control.suspension()))
        };
        for (int i = 0; i < botones.length; i++) {
            boolean es = i == cual;
            botones[i].setText(s[i]);
            botones[i].setTextColor(es ? Ui.TINTA : Ui.TEXTO);
            botones[i].setBackground(
                    es
                            ? Ui.boton(getContext(), Ui.LUZ, Ui.LUZ2)
                            : Ui.boton(getContext(), Ui.BOTON, Ui.BOTON2));
            botones[i].setPadding(control.dp(22), control.dp(12), control.dp(22), control.dp(16));
        }
    }

    private String t(int id, Object... a) {
        return Idioma.t(control.contexto, id, a);
    }
}
