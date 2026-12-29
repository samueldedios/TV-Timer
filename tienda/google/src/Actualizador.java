// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.Intent;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Reemplaza al actualizador en la edición de Google Play: las versiones nuevas llegan por la
 * tienda.
 */
final class Actualizador {
    static final int NADA = 0,
            BUSCANDO = 1,
            HAY = 2,
            BAJANDO = 3,
            INSTALANDO = 4,
            CONFIRMAR = 5,
            AL_DIA = 6;
    private static final Actualizador UNICO = new Actualizador();

    int estado, avance;
    Version nueva, regreso;
    boolean vuelve;
    String falla = "";
    Intent confirmar;
    Runnable alCambiar;

    static Actualizador de(Context c) {
        return UNICO;
    }

    boolean puede() {
        return false;
    }

    boolean puedeCompletar() {
        return false;
    }

    boolean completar() {
        return false;
    }

    boolean actualizar() {
        return false;
    }

    boolean volver() {
        return false;
    }

    boolean esDesarrollo() {
        return false;
    }

    boolean hay() {
        return false;
    }

    boolean avisa() {
        return false;
    }

    int canal() {
        return Version.OFICIAL;
    }

    boolean ponerCanal(int c) {
        return false;
    }

    String[] ultima() {
        return new String[0];
    }

    void avisar(boolean si) {}

    void buscar() {}

    void revisar(Anfitrion a) {}

    JSONObject json() throws JSONException {
        return new JSONObject().put("puede", false).put("version", "");
    }
}
