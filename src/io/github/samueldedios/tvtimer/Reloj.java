// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/** Ignora los cambios manuales de hora hechos para saltarse los límites. */
final class Reloj {
    long desfase;
    private long base = Long.MIN_VALUE;

    long ahora(long pared, long elapsed, boolean automatica) {
        long b = pared - elapsed;
        if (automatica) {
            desfase = 0;
        } else if (base != Long.MIN_VALUE && Math.abs(b - base) > 60000) {
            desfase += b - base;
        }
        base = b;
        return pared - desfase;
    }
}
