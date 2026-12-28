// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

/** Servicio que presta su ventana a Control. */
interface Anfitrion {
    android.content.Context contexto();
    int tipoVentana();
    void inicio();
    void atras();
    /** Pone el TV en espera, si este servicio puede. */
    boolean apagar();
}
