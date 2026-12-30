// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/**
 * La hora de la app. Con una fuente propia (un servidor o la que puso un adulto) avanza sola y no
 * mira el reloj del TV. Sin ella, ignora los cambios manuales hechos para saltarse los límites.
 */
final class Reloj {
    /** Cuánto le sobra al reloj del TV. Se guarda: sirve al reiniciar, hasta tener la fuente. */
    long desfase;

    /**
     * La última hora buena antes de apagarse. Un TV sin pila arranca en el pasado: si su reloj
     * salta desde antes de esta hora, no es una trampa sino Android que ya la consiguió.
     */
    long minima;

    private long base = Long.MIN_VALUE, origen;
    private boolean fija;

    long ahora(long pared, long elapsed, boolean automatica) {
        long b = pared - elapsed;
        if (fija) {
            desfase = b - origen;
        } else if (automatica) {
            desfase = 0;
        } else if (base != Long.MIN_VALUE && Math.abs(b - base) > 60000) {
            if (base + elapsed - desfase >= minima) desfase += b - base;
        }
        base = b;
        if (pared - desfase >= minima) minima = 0;
        return pared - desfase;
    }

    void fijar(long real, long elapsed) {
        origen = real - elapsed;
        fija = true;
        minima = 0;
    }

    /** Vuelve a la hora que muestra el TV. */
    void soltar() {
        fija = false;
        desfase = 0;
    }
}
