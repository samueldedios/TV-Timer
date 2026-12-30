// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * El candado que un adulto pone desde la web: un dibujo grande, cuánto falta y nada más que tocar.
 * Va dentro de {@link PantallaBloqueo}.
 */
final class Candado extends LinearLayout {
    private static final int FONDO = 0xFFFF9B85, TRAZO = 0xFF0F2230;

    private final Control control;
    private final TextView titulo, falta, detalle, ayuda;

    Candado(Context c, Control control) {
        super(c);
        this.control = control;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        ImageView x = new ImageView(c);
        x.setImageResource(R.drawable.i_candado);
        x.setColorFilter(TRAZO);
        int aire = control.dp(38);
        x.setPadding(aire, aire, aire, aire);
        GradientDrawable o = new GradientDrawable();
        o.setShape(GradientDrawable.OVAL);
        o.setColor(FONDO);
        x.setBackground(o);
        addView(x, new LayoutParams(control.dp(176), control.dp(176)));
        titulo = letra(c, 34, Ui.ACENTO, 12);
        falta = letra(c, 54, Ui.TEXTO, 0);
        falta.setFontFeatureSettings("tnum");
        detalle = letra(c, 20, Ui.TEXTO, 2);
        ayuda = letra(c, 15, Ui.SUAVE, 18);
    }

    private TextView letra(Context c, int n, int color, int arriba) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, control.dp(arriba), 0, 0);
        addView(t, new LayoutParams(-2, -2));
        return t;
    }

    /** abre: cuándo se podrá usar el TV; -1 si depende de un adulto. */
    void actualizar(long t, long abre) {
        String quien = control.nombreDelNino();
        titulo.setText(quien.isEmpty() ? t(R.string.ca_titulo) : t(R.string.ca_titulo_n, quien));
        falta.setVisibility(abre > t ? VISIBLE : GONE);
        if (abre > t) falta.setText(Motor.cuenta(abre - t));
        detalle.setText(t(abre > t ? R.string.ca_solo : R.string.ca_adulto));
        int espera = control.intentos.espera(SystemClock.elapsedRealtime());
        ayuda.setText(
                espera > 0
                        ? t(
                                control.reto(false) >= 0 ? R.string.op_espera : R.string.pin_espera,
                                Equipo.corto(espera * 1000L))
                        : t(R.string.ca_ayuda));
    }

    private String t(int id, Object... a) {
        return Idioma.t(control.contexto, id, a);
    }
}
