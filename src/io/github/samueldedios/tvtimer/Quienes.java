// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * "¿Quién va a ver?": un círculo por niño y uno para el padre, a quien se le pide su código. Va
 * dentro de {@link PantallaBloqueo}, que le pasa las teclas. Solo se usa desde el hilo principal.
 */
final class Quienes extends LinearLayout {
    /** Sin tocar nada, el código se cierra solo. */
    private static final long QUIETO = 20000, QUIETO_OP = 90000;

    private final Control control;
    private final TextView titulo, ayuda;
    private final LinearLayout circulos;
    private final String[] ninos;
    final PinVista pin;
    private int cual;
    private boolean mal;
    private long tocado;

    Quienes(Context c, final Control control) {
        super(c);
        this.control = control;
        ninos = control.ninos();
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        // El círculo elegido crece un poco y no debe cortarse.
        setClipChildren(false);
        titulo = letra(c, 34, Ui.ACENTO);
        titulo.setPadding(0, control.dp(14), 0, control.dp(20));
        addView(titulo);
        circulos = new LinearLayout(c);
        circulos.setGravity(Gravity.CENTER);
        circulos.setClipChildren(false);
        for (int i = 0; i <= ninos.length; i++) circulos.addView(circulo(c, i));
        addView(circulos, new LayoutParams(-2, -2));
        pin =
                new PinVista(
                        c,
                        control.reto(true),
                        new PinVista.Teclado() {
                            @Override
                            public void tecla(int k) {
                                control.bloqueo.pulsar(k);
                            }
                        });
        pin.setVisibility(GONE);
        addView(pin);
        ayuda = letra(c, 17, Ui.SUAVE);
        ayuda.setPadding(0, control.dp(20), 0, 0);
        addView(ayuda);
    }

    private TextView letra(Context c, int n, int color) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private boolean esPadre(int i) {
        return i == ninos.length;
    }

    private View circulo(Context c, final int i) {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(VERTICAL);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        // Con cuatro niños y el padre, cinco círculos caben en el ancho de la pantalla.
        int lado = control.dp(ninos.length > 3 ? 124 : ninos.length > 2 ? 144 : 168);
        ImageView f = new ImageView(c);
        f.setPadding(control.dp(6), control.dp(6), control.dp(6), control.dp(6));
        if (esPadre(i)) {
            f.setImageResource(R.drawable.i_perfil);
            f.setColorFilter(Ui.TINTA);
            f.setPadding(lado / 4, lado / 4, lado / 4, lado / 4);
        } else {
            f.setImageResource(i % 2 == 0 ? R.drawable.cara_gato : R.drawable.cara_osita);
        }
        v.addView(f, new LayoutParams(lado, lado));
        TextView n = letra(c, ninos.length > 2 ? 20 : 24, Ui.TEXTO);
        n.setText(esPadre(i) ? Idioma.t(control.contexto, R.string.in_padre) : ninos[i]);
        n.setMaxLines(1);
        n.setEllipsize(TextUtils.TruncateAt.END);
        n.setPadding(0, control.dp(8), 0, 0);
        v.addView(n, new LayoutParams(lado + control.dp(24), -2));
        LayoutParams p = new LayoutParams(-2, -2);
        p.leftMargin = p.rightMargin = control.dp(ninos.length > 2 ? 4 : 12);
        v.setLayoutParams(p);
        v.setFocusable(false);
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

    private boolean conPin() {
        return pin.getVisibility() == VISIBLE;
    }

    /** Hay algo escrito a medias: no conviene redibujar. */
    boolean ocupado() {
        return conPin() && pin.pin.pos > 0;
    }

    /** ahora viene de elapsedRealtime. */
    void tecla(int k, long ahora) {
        tocado = ahora;
        if (conPin()) {
            if (k == KeyEvent.KEYCODE_BACK) {
                cerrarPin();
            } else if (pin.tecla(k)) {
                mal = !control.probar(pin);
                pin.limpiar();
                if (!mal) {
                    control.entrarPadre();
                } else if (control.intentos.espera(ahora) > 0) {
                    cerrarPin();
                }
            }
        } else if (k == KeyEvent.KEYCODE_DPAD_LEFT) {
            cual = Math.max(0, cual - 1);
        } else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            cual = Math.min(ninos.length, cual + 1);
        } else if (PinVista.esOk(k)) {
            if (esPadre(cual)) {
                mal = false;
                pin.limpiar();
                pin.setVisibility(VISIBLE);
            } else {
                control.entrarNino(ninos[cual]);
            }
        }
    }

    private void cerrarPin() {
        pin.setVisibility(GONE);
    }

    void actualizar(long ahora) {
        if (conPin() && ahora - tocado > (pin.esReto() ? QUIETO_OP : QUIETO)) cerrarPin();
        int espera = control.intentos.espera(ahora);
        boolean p = conPin();
        titulo.setText(
                Idioma.t(
                        control.contexto,
                        !p
                                ? R.string.in_quien
                                : pin.esReto() ? R.string.in_padre_op : R.string.in_padre_pin,
                        Equipo.breve(control.suspension())));
        circulos.setVisibility(p ? GONE : VISIBLE);
        String s;
        if (espera > 0) {
            s =
                    Idioma.t(
                            control.contexto,
                            pin.esReto() ? R.string.op_espera : R.string.pin_espera,
                            Equipo.corto(espera * 1000L));
        } else if (p) {
            s =
                    (mal
                                    ? Idioma.t(
                                                    control.contexto,
                                                    pin.esReto()
                                                            ? R.string.op_mal
                                                            : R.string.pin_mal)
                                            + ". "
                                    : "")
                            + Idioma.t(
                                    control.contexto,
                                    pin.esReto() ? R.string.ayuda_op : R.string.ayuda_pin);
        } else {
            s = Idioma.t(control.contexto, R.string.in_ayuda);
        }
        ayuda.setText(s);
        for (int i = 0; i < circulos.getChildCount(); i++) {
            LinearLayout v = (LinearLayout) circulos.getChildAt(i);
            boolean es = i == cual;
            GradientDrawable g = new GradientDrawable();
            g.setShape(GradientDrawable.OVAL);
            g.setColor(esPadre(i) ? es ? Ui.LUZ : 0xFF9BB6C6 : Ui.TARJETA);
            if (es) g.setStroke(control.dp(6), Ui.LUZ);
            v.getChildAt(0).setBackground(g);
            ((TextView) v.getChildAt(1)).setTextColor(es ? Ui.ACENTO : Ui.TEXTO);
            v.setScaleX(es ? 1.08f : 1);
            v.setScaleY(es ? 1.08f : 1);
        }
    }
}
