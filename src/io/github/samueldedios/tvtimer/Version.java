// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * El anuncio de la última versión, que se publica junto a los APK. Lo escribe
 * herramientas/anunciar.py. Aquí se revisa entero antes de usarlo. Sin dependencias de Android.
 */
final class Version {
    /** De aquí salen el anuncio y los APK; ninguna otra dirección vale. */
    static final String BASE = "https://raw.githubusercontent.com/samueldedios/TV-Timer/main/apk/";

    static final String ANUNCIO = BASE + "actualizacion.json", FORMATO = "tvtimer-version";
    static final long MAX_APK = 40L << 20;
    static final int MAX_NOTAS = 600;

    final int codigo;
    final String nombre, archivo, sha256;
    final long bytes;
    private final JSONObject notas;

    private Version(int codigo, String nombre, JSONObject apk, JSONObject notas)
            throws JSONException {
        this.codigo = codigo;
        this.nombre = nombre;
        this.notas = notas;
        archivo = apk.getString("archivo");
        sha256 = apk.getString("sha256");
        bytes = apk.getLong("bytes");
        if (!nombre.matches("\\d{1,3}(\\.\\d{1,3}){1,2}")
                || !archivo.matches("TV-Timer-[0-9.]{3,11}(-directa)?\\.apk")
                || !sha256.matches("[0-9a-f]{64}")
                || bytes < 1
                || bytes > MAX_APK) {
            throw new JSONException("anuncio");
        }
    }

    /** null si no hay una más nueva para este TV. */
    static Version leer(String json, int instalada, int sdk, boolean completa)
            throws JSONException {
        JSONObject o = new JSONObject(json);
        if (!FORMATO.equals(o.getString("formato"))) throw new JSONException("formato");
        int codigo = o.getInt("codigo");
        if (codigo <= instalada || sdk < o.getInt("minimo")) return null;
        return new Version(
                codigo,
                o.getString("version"),
                o.getJSONObject(completa ? "completa" : "directa"),
                o.getJSONObject("notas"));
    }

    /** Lo nuevo, en el idioma pedido o en inglés. */
    String notas(String idioma) {
        String s = notas.optString(idioma, notas.optString("en"));
        return s.length() > MAX_NOTAS ? s.substring(0, MAX_NOTAS) + "\u2026" : s;
    }

    /** Todos los idiomas, para la página. */
    JSONObject notas() throws JSONException {
        JSONObject r = new JSONObject();
        for (String k : new String[] {"es", "en", "pt"}) r.put(k, notas(k));
        return r;
    }

    String url() {
        return BASE + archivo;
    }
}
