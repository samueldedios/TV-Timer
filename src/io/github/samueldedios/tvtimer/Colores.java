// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/**
 * Los cuatro colores con que se distingue un TV de otro. Son los fondos de ícono que permite el
 * manual de marca (marca/): Azul y Noche, del estilo Actual; Rojo y Marino, del estilo Coral. El
 * color elige también el estilo de toda la app, porque los dos no se mezclan.
 */
final class Colores {
    /**
     * Como se escriben en el archivo de configuración y en la página, en el orden en que se
     * guardan.
     */
    static final String[] NOMBRES = {"azul", "noche", "rojo", "marino"};

    private static final int[] TV = {0xFF2C6CB5, 0xFF14222C, 0xFFC9304A, 0xFF1B2559};

    /** Los de {@link #tema}, en este orden. */
    static final int FONDO = 0,
            PANEL = 1,
            TARJETA = 2,
            CARRIL = 3,
            FOCO = 4,
            TEXTO = 5,
            SUAVE = 6,
            ACENTO = 7,
            ALERTA = 8,
            SOBRE = 9,
            SOBRE2 = 10,
            BOTON = 11,
            BOTON2 = 12,
            CASILLA = 13,
            CASILLA2 = 14;

    /**
     * Fondo, texto, foco y acento son los de la marca. Los demás son tonos del mismo fondo, para
     * tarjetas y carriles.
     */
    private static final int[][] TEMAS = {
        {
            0xFF14222C, 0xFF0F2230, 0xFF1A3141, 0xFF2C4A5D, 0xFFF2F6F7, 0xFFF2F6F7, 0xFFB9CCD8,
            0xFFFFC857, 0xFFFF9B85, 0xFF14222C, 0xFF48606E, 0xFF22394A, 0xFF0D171E, 0xFF1B3242,
            0xFF3A5568
        },
        {
            0xFFF2F6F7, 0xFFE6EEF4, 0xFFFFFFFF, 0xFFC9D8E4, 0xFF2C6CB5, 0xFF14222C, 0xFF465B69,
            0xFF2C6CB5, 0xFFB3261E, 0xFFFFFFFF, 0xFFEAF2FA, 0xFFFFFFFF, 0xFFB7CADA, 0xFFFFFFFF,
            0xFF9DB4C6
        },
        {
            0xFF1B2559, 0xFF151D49, 0xFF27336F, 0xFF3D4A87, 0xFFFFF5F1, 0xFFFFF5F1, 0xFFC9CCE2,
            0xFFFF8A78, 0xFFFF9B85, 0xFF1B2559, 0xFF4D5582, 0xFF303C7A, 0xFF0F1539, 0xFF28346F,
            0xFF4C5997
        },
        {
            0xFFFFF5F1, 0xFFFBEAE4, 0xFFFFFFFF, 0xFFEBD2CB, 0xFFC9304A, 0xFF1B2559, 0xFF575D80,
            0xFFC9304A, 0xFFB3261E, 0xFFFFFFFF, 0xFFFFF0EC, 0xFFFFFFFF, 0xFFE0C0B8, 0xFFFFFFFF,
            0xFFC9A69E
        }
    };

    private Colores() {}

    static int valido(int c) {
        return c < 0 || c >= NOMBRES.length ? 0 : c;
    }

    /** El de la franja y la etiqueta con el nombre del TV. */
    static int tv(int c) {
        return TV[c];
    }

    static boolean coral(int c) {
        return c > 1;
    }

    static int[] tema(int c, boolean claro) {
        return TEMAS[(coral(c) ? 2 : 0) + (claro ? 1 : 0)];
    }

    /** El acento sobre fondo oscuro: rellenos de lo elegido y la barra de tiempo. */
    static int luz(int c) {
        return tema(c, false)[ACENTO];
    }

    /** El borde de abajo de un botón con ese relleno. */
    static int luz2(int c) {
        return coral(c) ? 0xFFCC6657 : 0xFFD99A2B;
    }

    /** Los de la entrada animada, en el orden de {@link Lottie#marca}. */
    static int[] entrada(int c, boolean claro) {
        int[] t = tema(c, claro);
        return new int[] {
            t[FONDO],
            tema(c, true)[ACENTO],
            t[claro ? CARRIL : TARJETA],
            t[TEXTO],
            t[ACENTO],
            // Una chispa blanca no se ve sobre fondo claro.
            claro ? t[CASILLA2] : 0xFFFFFFFF
        };
    }

    /** Texto sobre {@link #luz}. */
    static int tinta(int c) {
        return tema(c, true)[TEXTO];
    }

    /** Texto sobre {@link #tv}. */
    static int claro(int c) {
        return tema(c, false)[TEXTO];
    }
}
