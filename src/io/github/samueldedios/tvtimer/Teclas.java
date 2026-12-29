// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/**
 * Los botones del control remoto de la web: los de un control de TV, y ninguno más. Los números y
 * el texto quedan fuera a propósito, porque la página viaja sin cifrar. Sin Android: los códigos
 * son los de KeyEvent.
 */
final class Teclas {
    static final int INICIO = 3, ATRAS = 4, SUBIR = 24, BAJAR = 25, REPRODUCIR = 85, SILENCIO = 164;

    private static final String[] NOMBRES = {
        "arriba",
        "abajo",
        "izquierda",
        "derecha",
        "ok",
        "atras",
        "inicio",
        "menu",
        "subir",
        "bajar",
        "silencio",
        "reproducir"
    };

    private static final int[] CODIGOS = {
        19, 20, 21, 22, 23, ATRAS, INICIO, 82, SUBIR, BAJAR, SILENCIO, REPRODUCIR
    };

    private Teclas() {}

    /** Código de Android de un botón, o 0 si no es uno del control. */
    static int codigo(String nombre) {
        for (int i = 0; i < NOMBRES.length; i++) {
            if (NOMBRES[i].equals(nombre)) return CODIGOS[i];
        }
        return 0;
    }

    static boolean volumen(int k) {
        return k == SUBIR || k == BAJAR || k == SILENCIO;
    }

    /**
     * Acción de Accesibilidad que hace lo mismo que el botón, o 0 si no hay. Las flechas y OK
     * existen desde Android 13; el menú, desde Android 16.
     */
    static int accion(int k, int sdk) {
        if (k == ATRAS) return 1;
        if (k == INICIO) return 2;
        if (sdk >= 33 && k >= 19 && k <= 23) return k - 3;
        return 0;
    }
}
