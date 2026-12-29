// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.IOException;

/** Reemplaza al ayudante de permisos en la edición de Google Play: los da un adulto, en Android. */
final class Ayudante {
    interface Consola {
        String orden(String c) throws IOException;
    }

    static final int NO = 0, SI = 1, NO_HACE_FALTA = 2, PENDIENTE = -1, EN_CURSO = 3;

    static int inicio(Consola c, String p) {
        return NO;
    }

    static void dar(Consola c, String p) {}

    static void verPantalla(Consola c, String p) {}

    private Ayudante() {}
}
