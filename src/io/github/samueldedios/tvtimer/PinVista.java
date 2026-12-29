// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.security.SecureRandom;
import java.util.Random;

/**
 * Cuatro casillas; solo muestra el dígito que se está editando. Con mouse o pantalla táctil
 * aparecen los números.
 */
final class PinVista extends LinearLayout {
    interface Teclado {
        void tecla(int codigo);
    }

    final Pin pin;

    /** Operación que se muestra en lugar de pedir el PIN; null si se pide el PIN. */
    private Reto reto;

    private final int nivel;
    private final TextView[] cifras;
    private final TextView enunciado;
    private static final Random AZAR = new SecureRandom();
    private final LinearLayout numeros;

    /** Ya se mezclaron las cifras para escribir desde la web. */
    private boolean mezclado;

    /** nivel: -1 pide el PIN; si no, una operación de Reto. */
    PinVista(Context x, int nivel, final Teclado t) {
        super(x);
        this.nivel = nivel;
        pin = new Pin(nivel < 0 ? 4 : 2);
        cifras = new TextView[pin.digitos.length];
        enunciado = Ui.texto(x, "", 32, Ui.ACENTO, false);
        enunciado.setTypeface(Ui.redonda(x));
        enunciado.setGravity(Gravity.CENTER);
        enunciado.setPadding(0, 0, 0, Ui.dp(x, 8));
        if (nivel >= 0) addView(enunciado, new LayoutParams(-2, -2));
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        LinearLayout casillas = new LinearLayout(x);
        for (int i = 0; i < cifras.length; i++) {
            cifras[i] = new TextView(x);
            cifras[i].setTextSize(34);
            cifras[i].setTextColor(Color.WHITE);
            cifras[i].setGravity(Gravity.CENTER);
            LayoutParams lp = new LayoutParams(Ui.dp(x, 60), Ui.dp(x, 72));
            lp.setMargins(Ui.dp(x, 6), 0, Ui.dp(x, 6), 0);
            casillas.addView(cifras[i], lp);
        }
        addView(casillas, new LayoutParams(-2, -2));
        numeros = new LinearLayout(x);
        numeros.setVisibility(GONE);
        for (int i = 1; i <= 10; i++) {
            final int n = i % 10;
            TextView b = Ui.texto(x, "" + n, 20, Ui.TEXTO, true);
            b.setGravity(Gravity.CENTER);
            b.setBackground(Ui.boton(x, Ui.BOTON, Ui.BOTON2));
            b.setOnClickListener(
                    new OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            t.tecla(KeyEvent.KEYCODE_0 + n);
                        }
                    });
            b.setFocusable(false);
            LayoutParams lp = new LayoutParams(Ui.dp(x, 46), Ui.dp(x, 42));
            lp.setMargins(Ui.dp(x, 3), Ui.dp(x, 8), Ui.dp(x, 3), 0);
            numeros.addView(b, lp);
        }
        addView(numeros, new LayoutParams(-2, -2));
        limpiar();
    }

    /** Hay un mouse, un control con puntero o una pantalla táctil. */
    boolean conNumeros() {
        return numeros.getVisibility() == VISIBLE;
    }

    void puntero() {
        if (numeros.getVisibility() != VISIBLE) numeros.setVisibility(VISIBLE);
    }

    /** Vacía las casillas y, si hay operación, propone otra: así no se puede acertar probando. */
    void limpiar() {
        pin.limpiar();
        mezclado = false;
        if (nivel >= 0) {
            reto = Reto.nuevo(AZAR, nivel);
            enunciado.setText(reto.texto);
        }
        pintar();
    }

    boolean esReto() {
        return nivel >= 0;
    }

    boolean retoCorrecto() {
        return reto != null && reto.correcto(pin.valor());
    }

    /** Devuelve true cuando el PIN está completo. */
    boolean tecla(int k) {
        boolean listo = false;
        // Las flechas de la web viajan sin cifrar. Si cada casilla empieza en una cifra al azar,
        // que solo se ve en el TV, quien las lea no puede deducir el PIN.
        if (Remoto.pulsando && !mezclado && nivel < 0) {
            mezclado = true;
            pin.mezclar(AZAR);
        }
        if (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9) {
            listo = pin.numero(k - KeyEvent.KEYCODE_0);
        } else if (k >= KeyEvent.KEYCODE_NUMPAD_0 && k <= KeyEvent.KEYCODE_NUMPAD_9) {
            listo = pin.numero(k - KeyEvent.KEYCODE_NUMPAD_0);
        } else if (k == KeyEvent.KEYCODE_DPAD_UP) {
            pin.tecla(Pin.ARRIBA);
        } else if (k == KeyEvent.KEYCODE_DPAD_DOWN) {
            pin.tecla(Pin.ABAJO);
        } else if (k == KeyEvent.KEYCODE_DPAD_LEFT) {
            pin.tecla(Pin.IZQ);
        } else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            pin.tecla(Pin.DER);
        } else if (esOk(k)) {
            listo = pin.tecla(Pin.OK);
        }
        pintar();
        return listo;
    }

    /** OK del control, Enter de un teclado o el botón A de un mando de juego. */
    static boolean esOk(int k) {
        return k == KeyEvent.KEYCODE_DPAD_CENTER
                || k == KeyEvent.KEYCODE_ENTER
                || k == KeyEvent.KEYCODE_NUMPAD_ENTER
                || k == KeyEvent.KEYCODE_BUTTON_A
                || k == KeyEvent.KEYCODE_BUTTON_SELECT;
    }

    private void pintar() {
        for (int i = 0; i < cifras.length; i++) {
            boolean activo = i == pin.pos;
            cifras[i].setText(
                    activo
                            ? "" + pin.digitos[i]
                            : i < pin.pos ? nivel < 0 ? "\u2022" : "" + pin.digitos[i] : "");
            GradientDrawable g = new GradientDrawable();
            // La casilla activa es clara con número oscuro: se lee aunque el TV tenga el brillo muy
            // alto.
            g.setColor(activo ? Ui.LUZ : Ui.CASILLA);
            cifras[i].setTextColor(activo ? Ui.TINTA : Ui.TEXTO);
            g.setCornerRadius(Ui.dp(getContext(), 10));
            g.setStroke(
                    Ui.dp(getContext(), 2),
                    activo ? Ui.claro ? 0xFFD99A2B : 0xFFFFFFFF : Ui.CASILLA2);
            cifras[i].setBackground(g);
        }
    }
}
