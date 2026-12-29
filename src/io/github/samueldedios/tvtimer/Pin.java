// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.Arrays;
import java.util.Random;

/**
 * Ingreso de un número de 4 cifras, o de 2 en las operaciones, con las flechas o con los números
 * del control.
 */
final class Pin {
    static final int ARRIBA = 1, ABAJO = 2, IZQ = 3, DER = 4, OK = 5;
    final int[] digitos;
    int pos;

    Pin() {
        this(4);
    }

    Pin(int cifras) {
        digitos = new int[cifras];
    }

    void limpiar() {
        Arrays.fill(digitos, 0);
        pos = 0;
    }

    /** Desde la casilla actual, cada una empieza en una cifra al azar y no en cero. */
    void mezclar(Random r) {
        for (int i = pos; i < digitos.length; i++) digitos[i] = r.nextInt(10);
    }

    /** Devuelve true cuando el PIN está completo. */
    boolean tecla(int t) {
        if (t == ARRIBA) {
            digitos[pos] = (digitos[pos] + 1) % 10;
        } else if (t == ABAJO) {
            digitos[pos] = (digitos[pos] + 9) % 10;
        } else if (t == IZQ) {
            if (pos > 0) pos--;
        } else if (t == DER) {
            if (pos < digitos.length - 1) pos++;
        } else if (t == OK) {
            if (pos == digitos.length - 1) return true;
            pos++;
        }
        return false;
    }

    boolean numero(int n) {
        digitos[pos] = n;
        if (pos == digitos.length - 1) return true;
        pos++;
        return false;
    }

    String valor() {
        StringBuilder s = new StringBuilder();
        for (int x : digitos) s.append(x);
        return s.toString();
    }
}
