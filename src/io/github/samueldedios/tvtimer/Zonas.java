// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.Arrays;
import java.util.Locale;
import java.util.TimeZone;

/** Las zonas horarias que se ofrecen, de norte a sur y de oeste a este. Sin Android. */
final class Zonas {
    static final String[] LISTA = {
        "America/Los_Angeles",
        "America/Denver",
        "America/Chicago",
        "America/New_York",
        "America/Tijuana",
        "America/Mexico_City",
        "America/Guatemala",
        "America/El_Salvador",
        "America/Tegucigalpa",
        "America/Managua",
        "America/Costa_Rica",
        "America/Panama",
        "America/Havana",
        "America/Santo_Domingo",
        "America/Puerto_Rico",
        "America/Caracas",
        "America/Bogota",
        "America/Guayaquil",
        "America/Lima",
        "America/La_Paz",
        "America/Asuncion",
        "America/Santiago",
        "America/Argentina/Buenos_Aires",
        "America/Montevideo",
        "America/Rio_Branco",
        "America/Manaus",
        "America/Sao_Paulo",
        "Atlantic/Canary",
        "Europe/Lisbon",
        "Europe/London",
        "Europe/Madrid",
        "Europe/Paris",
        "Europe/Rome",
        "Europe/Berlin",
        "Africa/Malabo"
    };

    private Zonas() {}

    /** Vale cualquiera que conozca Android, no solo las de la lista. */
    static boolean valida(String id) {
        return Arrays.asList(TimeZone.getAvailableIDs()).contains(id);
    }

    /** "Buenos Aires (GMT-3)", con la diferencia que tiene en ese momento. */
    static String nombre(String id, long t) {
        int m = TimeZone.getTimeZone(id).getOffset(t) / 60000, a = Math.abs(m);
        return id.substring(id.lastIndexOf('/') + 1).replace('_', ' ')
                + String.format(Locale.ROOT, " (GMT%s%d", m < 0 ? "-" : "+", a / 60)
                + (a % 60 == 0 ? ")" : String.format(Locale.ROOT, ":%02d)", a % 60));
    }
}
