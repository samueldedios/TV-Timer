// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.IOException;
import java.math.BigInteger;

/** Reemplaza al cliente adb en la edición de Google Play: nunca se conecta. */
final class Adb implements Ayudante.Consola {
    static final class SinConexion extends IOException {
        SinConexion(String s) {
            super(s);
        }
    }

    static final class SinPermiso extends IOException {
        SinPermiso(String s) {
            super(s);
        }
    }

    interface Destino {
        void recibir(byte[] b);
    }

    Adb(BigInteger n, BigInteger d) {}

    void conectar(int puerto, int esperaMs) throws IOException {
        // Declara las dos fallas que distingue quien llama.
        if (puerto < 0) throw new SinPermiso("no está en esta edición");
        throw new SinConexion("no está en esta edición");
    }

    @Override
    public String orden(String c) throws IOException {
        throw new SinConexion("no está en esta edición");
    }

    void flujo(String servicio, Destino destino) throws IOException {
        orden(servicio);
    }

    void subir(String servicio, byte[] b) throws IOException {
        orden(servicio);
    }

    void cerrar() {}
}
