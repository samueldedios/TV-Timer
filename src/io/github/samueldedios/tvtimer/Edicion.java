// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/** Lo que cambia según dónde se publica. La de Google Play está en tienda/google/src. */
final class Edicion {
    /** Usa la depuración de este mismo TV para dar permisos, reiniciar y completar la app. */
    static final boolean DEPURACION = true;

    private Edicion() {}
}
