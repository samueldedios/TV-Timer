// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.Random;

/**
 * Operación para comprobar que hay un adulto. La respuesta siempre tiene dos cifras. BASICO: una
 * multiplicación, como en YouTube Kids. SECUNDARIA: una ecuación con la x a los dos lados, que se
 * enseña después de los 12 años y se resuelve en dos pasos.
 */
final class Reto {
    static final int BASICO = 0, SECUNDARIA = 1;
    final String texto;
    final int respuesta;

    private Reto(String t, int r) {
        texto = t;
        respuesta = r;
    }

    static Reto nuevo(Random z, int nivel) {
        if (nivel == BASICO) {
            int a = 4 + z.nextInt(6), b = 6 + z.nextInt(4);
            return new Reto(a + " \u00d7 " + b + " = ?", a * b);
        }
        while (true) {
            // La diferencia entre las x es 2 o 3: las cuentas quedan cortas.
            int x = 11 + z.nextInt(49), k = 2 + z.nextInt(2), c = 2 + z.nextInt(4), a = c + k;
            if (z.nextBoolean()) {
                int b = 3 + z.nextInt(17), d = k * x - b;
                if (d > 0) return new Reto(a + "x \u2212 " + b + " = " + c + "x + " + d, x);
            } else {
                int b = 2 + z.nextInt(8), d = k * x + a * b;
                return new Reto(a + "(x + " + b + ") = " + c + "x + " + d, x);
            }
        }
    }

    boolean correcto(String s) {
        return s.equals("" + respuesta);
    }
}
