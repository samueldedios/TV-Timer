// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;

/** Servicio que presta su ventana a Control. */
interface Anfitrion {
    Context contexto();

    int tipoVentana();

    void inicio();

    void atras();

    /** Pone el TV en espera, si este servicio puede. */
    boolean apagar();
}
