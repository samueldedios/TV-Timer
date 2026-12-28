// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.Locale;
import java.util.Set;

/** Decide si lo que suena en YouTube está permitido. */
final class Contenido {
    static final int TODOS = 0, BLOQUEAR = 1, SOLO = 2;

    static boolean esShort(String titulo, long duracion) {
        return (titulo != null && titulo.toLowerCase(Locale.ROOT).contains("#short"))
                || (duracion > 0 && duracion <= 61000);
    }

    static boolean canalProhibido(String canal, int modo, Set<String> lista) {
        if (canal == null || canal.trim().length() == 0 || modo == TODOS) return false;
        return lista.contains(canal.trim()) == (modo == BLOQUEAR);
    }
}
