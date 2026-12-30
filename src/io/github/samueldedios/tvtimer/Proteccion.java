// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Las reglas de hoy, contadas para los niños: el gato lo explica y hay una tarjeta por regla, con
 * un dibujo, un dato grande y una frase corta. Se abre desde "Protección activa", sin código,
 * porque solo se mira. Va dentro de {@link Quienes}.
 */
final class Proteccion extends LinearLayout {
    private static final int TIEMPO = 0, YOUTUBE = 1, DORMIR = 2, APPS = 3;
    private static final int[] DIBUJOS = {
        R.drawable.i_hoy, R.drawable.i_youtube, R.drawable.i_dormir, R.drawable.i_apps
    };

    /** Un color por regla, para reconocerla sin leer. */
    private static final int[] COLORES = {0xFFFFC857, 0xFFFF9B85, 0xFFB9A7F5, 0xFF9BE3B0};

    private final Control control;
    private final Ui.Globo globo;
    private final LinearLayout[] tarjetas = new LinearLayout[DIBUJOS.length];
    private final TextView[] datos = new TextView[DIBUJOS.length],
            frases = new TextView[DIBUJOS.length];
    private final Ui.BarraViva barra;

    Proteccion(Context c, Control control) {
        super(c);
        this.control = control;
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        LinearLayout arriba = new LinearLayout(c);
        arriba.setGravity(Gravity.CENTER_VERTICAL);
        arriba.addView(new Ui.Personaje(c), new LayoutParams(control.dp(130), control.dp(130)));
        globo = new Ui.Globo(c);
        globo.setTextSize(22);
        LayoutParams g = new LayoutParams(control.dp(620), -2);
        g.leftMargin = control.dp(8);
        arriba.addView(globo, g);
        addView(arriba);
        LinearLayout fila = new LinearLayout(c);
        barra = new Ui.BarraViva(c);
        for (int i = 0; i < DIBUJOS.length; i++) fila.addView(tarjeta(c, i));
        LayoutParams f = new LayoutParams(-2, -2);
        f.topMargin = control.dp(10);
        addView(fila, f);
    }

    private View tarjeta(Context c, int i) {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(VERTICAL);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        v.setPadding(control.dp(12), control.dp(14), control.dp(12), control.dp(12));
        v.setBackground(Ui.caja(c, Ui.TARJETA, 18));
        ImageView x = new ImageView(c);
        x.setImageResource(DIBUJOS[i]);
        x.setColorFilter(0xFF0F2230);
        x.setPadding(control.dp(14), control.dp(14), control.dp(14), control.dp(14));
        GradientDrawable o = new GradientDrawable();
        o.setShape(GradientDrawable.OVAL);
        o.setColor(COLORES[i]);
        x.setBackground(o);
        v.addView(x, new LayoutParams(control.dp(58), control.dp(58)));
        datos[i] = letra(c, 23, Ui.TEXTO);
        datos[i].setPadding(0, control.dp(6), 0, 0);
        v.addView(datos[i], new LayoutParams(-1, -2));
        if (i == TIEMPO) {
            LayoutParams b = new LayoutParams(-1, control.dp(10));
            b.topMargin = b.bottomMargin = control.dp(4);
            v.addView(barra, b);
        }
        frases[i] = letra(c, 15, Ui.SUAVE);
        v.addView(frases[i], new LayoutParams(-1, -2));
        LayoutParams p = new LayoutParams(control.dp(196), -1);
        p.leftMargin = p.rightMargin = control.dp(5);
        v.setLayoutParams(p);
        tarjetas[i] = v;
        return v;
    }

    private static TextView letra(Context c, int n, int color) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    /** Mirar las apps instaladas tarda en un TV lento: una vez, al abrir. */
    void contarApps() {
        Set<String> apps = new LinkedHashSet<String>(control.instaladas().values());
        total = apps.size();
        permitidas = 0;
        for (String p : apps) if (!control.reglas.negada(p)) permitidas++;
    }

    private int total, permitidas;

    void actualizar() {
        Reglas r = control.reglas;
        long t = control.ahora();
        poner(globo, t(R.string.pr_titulo) + "\n" + t(R.string.pr_d));

        int limite = r.tv[r.hoy(t)];
        long tope = limite * Motor.MIN + r.bonoTv, queda = Math.max(0, tope - r.usadoTv);
        barra.setVisibility(limite < 0 ? GONE : VISIBLE);
        if (limite < 0) {
            dato(TIEMPO, t(R.string.sin_limite), t(R.string.pr_tiempo_libre));
        } else if (queda == 0) {
            dato(TIEMPO, t(R.string.ni_termino), t(R.string.pr_tiempo_fin));
        } else {
            int m = (int) Math.max(1, queda / Motor.MIN);
            dato(TIEMPO, Equipo.breve(m), t(R.string.pr_tiempo));
        }
        if (limite >= 0) barra.poner(tope <= 0 ? 0 : queda / (float) tope);

        tarjetas[YOUTUBE].setVisibility(r.ciclo ? VISIBLE : GONE);
        dato(
                YOUTUBE,
                Equipo.breve((int) (r.motor.limite / Motor.MIN)),
                t(R.string.pr_youtube, Equipo.breve((int) (r.motor.bloqueo / Motor.MIN))));

        int d = r.duermeHoy(t);
        dato(
                DORMIR,
                d < 0 ? t(R.string.pr_sin_hora) : Equipo.hora(d),
                t(d < 0 ? R.string.pr_sin_hora_d : R.string.pr_dormir));

        boolean todas = r.permitidas == null;
        dato(
                APPS,
                todas ? t(R.string.ap_vale) : t(R.string.ap_valor, "" + permitidas, "" + total),
                t(todas ? R.string.pr_apps_todas : R.string.pr_apps));
    }

    private String t(int id, Object... a) {
        return Idioma.t(control.contexto, id, a);
    }

    private void dato(int i, String grande, String frase) {
        poner(datos[i], grande);
        poner(frases[i], frase);
    }

    /** Sin cambiar el texto no se vuelve a medir la pantalla. */
    private static void poner(TextView v, String s) {
        if (!s.contentEquals(v.getText())) v.setText(s);
    }
}
