// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.Locale;

/**
 * Lo que ve un niño al entrar con tiempo disponible: su personaje le dice cuánto tiene y qué puede
 * abrir. El TV sigue bloqueado hasta que elige una app.
 */
final class Bienvenida extends LinearLayout {
    private final Control control;
    private final List<String> apps;
    private final Ui.Personaje personaje;
    private final Ui.Globo globo;
    private final LinearLayout fila;
    private final HorizontalScrollView rueda;
    private final TextView ayuda;
    private final TextView[] datos = new TextView[3];

    /** La app elegida; igual a la cantidad de apps, el foco está en los botones de la esquina. */
    private int cual;

    private boolean abre;

    Bienvenida(Context c, final Control control) {
        super(c);
        this.control = control;
        apps = control.appsDeNinos();
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER_HORIZONTAL);
        setClipChildren(false);
        LinearLayout arriba = new LinearLayout(c);
        arriba.setGravity(Gravity.CENTER_VERTICAL);
        Ingreso.Hijo h = control.hijoActual();
        personaje = h == null ? new Ui.Personaje(c) : new Ui.Personaje(c, h, 1, 0);
        arriba.addView(personaje, new LayoutParams(control.dp(166), control.dp(166)));
        globo = new Ui.Globo(c);
        globo.setTextSize(26);
        LayoutParams pg = new LayoutParams(control.dp(560), -2);
        pg.leftMargin = control.dp(8);
        arriba.addView(globo, pg);
        addView(arriba);
        LinearLayout medio = new LinearLayout(c);
        for (int i = 0; i < datos.length; i++) {
            datos[i] = letra(c, 16, Ui.TEXTO);
            datos[i].setBackground(Ui.caja(c, Ui.TARJETA, 14));
            datos[i].setPadding(control.dp(18), control.dp(7), control.dp(18), control.dp(7));
            LayoutParams p = new LayoutParams(control.dp(196), -2);
            p.leftMargin = p.rightMargin = control.dp(4);
            medio.addView(datos[i], p);
        }
        LayoutParams pm = new LayoutParams(-2, -2);
        pm.topMargin = control.dp(6);
        addView(medio, pm);
        fila = new LinearLayout(c);
        fila.setClipChildren(false);
        fila.setPadding(control.dp(14), control.dp(12), control.dp(14), control.dp(10));
        for (int i = 0; i < apps.size(); i++) fila.addView(tarjeta(c, i));
        rueda = new HorizontalScrollView(c);
        rueda.setHorizontalScrollBarEnabled(false);
        rueda.setFocusable(false);
        rueda.addView(fila);
        LayoutParams pr = new LayoutParams(-2, -2);
        addView(rueda, pr);
        rueda.getLayoutParams().width =
                Math.min(control.dp(852), control.dp(28 + 152 * apps.size()));
        ayuda = letra(c, 16, Ui.SUAVE);
        addView(ayuda);
    }

    private TextView letra(Context c, int n, int color) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private View tarjeta(Context c, final int i) {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(VERTICAL);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        v.setPadding(control.dp(8), control.dp(12), control.dp(8), control.dp(10));
        String p = apps.get(i);
        v.addView(Ui.Iconos.crear(c, p), new LayoutParams(control.dp(56), control.dp(56)));
        TextView n = letra(c, 17, Ui.TEXTO);
        n.setText(control.nombre(p));
        n.setMaxLines(1);
        n.setEllipsize(TextUtils.TruncateAt.END);
        n.setPadding(0, control.dp(6), 0, 0);
        v.addView(n, new LayoutParams(-1, -2));
        TextView q = letra(c, 14, Ui.SUAVE);
        q.setMaxLines(1);
        v.addView(q, new LayoutParams(-1, -2));
        LayoutParams l = new LayoutParams(control.dp(140), -2);
        l.leftMargin = l.rightMargin = control.dp(6);
        v.setLayoutParams(l);
        v.setOnClickListener(
                new OnClickListener() {
                    @Override
                    public void onClick(View x) {
                        cual = i;
                        control.bloqueo.pulsar(KeyEvent.KEYCODE_DPAD_CENTER);
                    }
                });
        return v;
    }

    /** El foco pasó a los botones de la esquina. */
    boolean enEsquina() {
        return cual >= apps.size();
    }

    boolean ocupado() {
        return abre;
    }

    /** Devuelve si la tecla era para las apps; las demás son de la esquina. */
    boolean tecla(int k) {
        if (abre) return true;
        if (enEsquina()) {
            if (k != KeyEvent.KEYCODE_DPAD_UP || apps.isEmpty()) return false;
            cual = 0;
        } else if (k == KeyEvent.KEYCODE_DPAD_LEFT) {
            cual = Math.max(0, cual - 1);
        } else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            cual++;
        } else if (k == KeyEvent.KEYCODE_DPAD_DOWN) {
            cual = apps.size();
        } else if (PinVista.esOk(k)) {
            abrir(apps.get(cual));
        } else {
            return false;
        }
        if (!enEsquina()) {
            View v = fila.getChildAt(cual);
            rueda.smoothScrollTo(v.getLeft() - (rueda.getWidth() - v.getWidth()) / 2, 0);
        }
        return true;
    }

    private void abrir(final String app) {
        if (control.minutosPara(app) == 0) return;
        if (!Ui.Intro.permitida(getContext())) {
            control.abrirApp(app);
            return;
        }
        abre = true;
        personaje.celebrar();
        postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        abre = false;
                        if (isAttachedToWindow() && control.ingreso.bienvenida) {
                            control.abrirApp(app);
                        }
                    }
                },
                Equipo.ALEGRIA / 2);
    }

    void actualizar(long t) {
        int queda = control.minutosDeNino(apps);
        String quien = control.ingreso.quien;
        String hola =
                control.conNombres()
                        ? Idioma.t(control.contexto, R.string.ni_hola, quien)
                        : Idioma.t(control.contexto, R.string.ni_hola_todos);
        String dice =
                apps.isEmpty()
                        ? Idioma.t(control.contexto, R.string.ni_nada)
                        : queda < 0
                                ? Idioma.t(control.contexto, R.string.ni_elige)
                                : Idioma.t(
                                        control.contexto,
                                        R.string.ni_tienes,
                                        Idioma.duracion(control.contexto, queda * Reglas.MIN));
        poner(globo, hola + "\n" + dice);
        int visto = (int) (control.reglas.usadoTv / Reglas.MIN), d = control.reglas.duermeHoy(t);
        dato(0, R.string.ni_queda, queda < 0 ? "\u2014" : Equipo.breve(queda));
        dato(1, R.string.ni_visto, Equipo.breve(visto));
        dato(
                2,
                R.string.ni_duerme,
                d < 0 ? "\u2014" : String.format(Locale.ROOT, "%02d:%02d", d / 60, d % 60));
        for (int i = 0; i < apps.size(); i++) {
            LinearLayout v = (LinearLayout) fila.getChildAt(i);
            boolean es = i == cual;
            int m = control.minutosPara(apps.get(i));
            GradientDrawable g = Ui.caja(getContext(), Ui.TARJETA, 18);
            if (es) g.setStroke(control.dp(4), Ui.LUZ);
            v.setBackground(g);
            v.setAlpha(m == 0 ? .5f : 1);
            float a = es ? 1.05f : 1;
            if (v.getScaleX() != a) v.animate().scaleX(a).scaleY(a).setDuration(150);
            ((TextView) v.getChildAt(1)).setTextColor(es ? Ui.ACENTO : Ui.TEXTO);
            poner(
                    (TextView) v.getChildAt(2),
                    m < 0
                            ? Idioma.t(control.contexto, R.string.sin_limite)
                            : m == 0
                                    ? Idioma.t(control.contexto, R.string.ni_termino)
                                    : Equipo.breve(m));
        }
        poner(
                ayuda,
                Idioma.t(
                        control.contexto,
                        enEsquina() ? R.string.ni_ayuda_esquina : R.string.in_ayuda));
    }

    private void dato(int i, int titulo, String valor) {
        poner(datos[i], Idioma.t(control.contexto, titulo) + "\n" + valor);
    }

    /** Sin cambiar el texto no se vuelve a medir la pantalla. */
    private static void poner(TextView v, String s) {
        if (!s.contentEquals(v.getText())) v.setText(s);
    }
}
