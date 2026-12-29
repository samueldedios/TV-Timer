// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Al pie de los círculos: el tiempo de hoy, la hora de dormir y, si la versión es de prueba, el
 * canal. Debajo y en pequeño, los datos del TV, que se pueden ocultar.
 */
final class PieDeInicio extends LinearLayout {
    private final Control control;
    private final LinearLayout fichas;
    private final TextView hoy, duerme, canal;

    /** Nombre, dirección, actividad y versión, con una raya antes de cada uno menos el primero. */
    private final TextView[] tv = new TextView[4];

    private final View[] rayas = new View[4];

    PieDeInicio(Context c, Control control) {
        super(c);
        this.control = control;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        fichas = new LinearLayout(c);
        hoy = ficha(c, R.drawable.i_hoy);
        duerme = ficha(c, R.drawable.i_dormir);
        canal = ficha(c, R.drawable.i_cucaracha);
        LayoutParams p = new LayoutParams(-2, -2);
        p.bottomMargin = control.dp(5);
        addView(fichas, p);
        LinearLayout l = new LinearLayout(c);
        l.setGravity(Gravity.CENTER_VERTICAL);
        for (int i = 0; i < tv.length; i++) {
            rayas[i] = new View(c);
            rayas[i].setBackgroundColor(Ui.CARRIL);
            LayoutParams r = new LayoutParams(control.dp(1), control.dp(11));
            r.leftMargin = r.rightMargin = control.dp(10);
            if (i > 0) l.addView(rayas[i], r);
            tv[i] = letra(c, 13, Ui.SUAVE);
            l.addView(tv[i], new LayoutParams(-2, -2));
        }
        // Un nombre largo se corta él, y no la versión.
        tv[0].setMaxWidth(control.dp(170));
        tv[0].setEllipsize(TextUtils.TruncateAt.END);
        Ui.etiqueta(tv[0]);
        addView(l, new LayoutParams(-2, -2));
    }

    private TextView letra(Context c, int n, int color) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setIncludeFontPadding(false);
        t.setSingleLine(true);
        return t;
    }

    private TextView ficha(Context c, int icono) {
        TextView t = letra(c, 15, Ui.TEXTO);
        Drawable d = c.getDrawable(icono).mutate();
        d.setColorFilter(Ui.ACENTO, PorterDuff.Mode.SRC_IN);
        d.setBounds(0, 0, control.dp(17), control.dp(17));
        t.setCompoundDrawables(d, null, null, null);
        t.setCompoundDrawablePadding(control.dp(7));
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(control.dp(12), 0, control.dp(14), 0);
        t.setBackground(Ui.caja(c, Ui.TARJETA, 14));
        LayoutParams p = new LayoutParams(-2, control.dp(28));
        p.leftMargin = p.rightMargin = control.dp(4);
        fichas.addView(t, p);
        return t;
    }

    void actualizar() {
        boolean todo = control.conDatos();
        String noche = control.duermeTexto();
        hoy.setText(control.hoyTexto());
        duerme.setText(noche);
        duerme.setVisibility(noche.length() > 0 ? VISIBLE : GONE);
        // Una versión de prueba se reconoce de lejos.
        canal.setText(Idioma.t(getContext(), R.string.up_desarrollo));
        canal.setVisibility(Actualizador.de(getContext()).esDesarrollo() ? VISIBLE : GONE);
        String[] d = control.datosTv();
        for (int i = 0; i < tv.length; i++) {
            // Sin los datos, queda solo la versión, que va al final.
            boolean va = todo || i == tv.length - 1;
            tv[i].setText(d[i]);
            tv[i].setVisibility(va ? VISIBLE : GONE);
            rayas[i].setVisibility(todo ? VISIBLE : GONE);
        }
    }
}
