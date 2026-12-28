// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/**
 * Límite de intentos, común al PIN y a la operación, en los ajustes y en el bloqueo: tres errores,
 * cinco minutos.
 */
final class Intentos {
    static final int CADA = 3;
    static final long ESPERA = 5 * 60000L;
    int fallos;
    private long hasta;

    /** Segundos que faltan para volver a intentar; 0 si ya se puede. */
    int espera(long elapsed) {
        return elapsed >= hasta ? 0 : (int) ((hasta - elapsed + 999) / 1000);
    }

    void mal(long elapsed) {
        if (++fallos % CADA == 0) hasta = elapsed + ESPERA;
    }

    /** Errores que faltan para la próxima espera. */
    int quedan() {
        return CADA - fallos % CADA;
    }

    void bien() {
        fallos = 0;
        hasta = 0;
    }

    /**
     * Retoma la espera tras cerrarse la app o apagarse el TV. fin y pared son horas de reloj; nunca
     * pasa de cinco minutos.
     */
    void retomar(long fin, long pared, long elapsed) {
        if (fin > pared) hasta = elapsed + Math.min(ESPERA, fin - pared);
    }
}
