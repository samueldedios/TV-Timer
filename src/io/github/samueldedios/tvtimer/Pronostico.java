// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

/**
 * Consultas a open-meteo.com: dónde queda una ciudad y qué temperatura hace. Sin cuenta ni clave.
 * Sin dependencias de Android.
 */
final class Pronostico {
    private Pronostico() {}

    static final int MAX_CIUDAD = 60;
    private static final int MAX = 65536;

    /** Una ciudad encontrada. Las coordenadas van redondeadas: basta con la zona. */
    static final class Lugar {
        final String nombre;
        final double lat, lon;

        Lugar(String nombre, double lat, double lon) {
            this.nombre = nombre;
            this.lat = Math.round(lat * 10) / 10.0;
            this.lon = Math.round(lon * 10) / 10.0;
        }

        String escribir() {
            return lat + "\t" + lon + "\t" + nombre;
        }

        /** Lo guardado con {@link #escribir}, o null. */
        static Lugar leer(String s) {
            String[] p = s.split("\t", 3);
            try {
                return p.length < 3
                        ? null
                        : new Lugar(p[2], Double.parseDouble(p[0]), Double.parseDouble(p[1]));
            } catch (NumberFormatException e) {
                return null;
            }
        }
    }

    static String urlCiudad(String ciudad, String idioma) throws IOException {
        return "https://geocoding-api.open-meteo.com/v1/search?count=1&format=json&language="
                + idioma
                + "&name="
                + URLEncoder.encode(ciudad, "UTF-8");
    }

    static String urlTemperatura(Lugar l) {
        return String.format(
                Locale.ROOT,
                "https://api.open-meteo.com/v1/forecast?latitude=%.1f&longitude=%.1f"
                        + "&current=temperature_2m",
                l.lat,
                l.lon);
    }

    /** La primera ciudad de la respuesta, con su región y su país; null si no hay ninguna. */
    static Lugar ciudad(String json) throws JSONException {
        JSONArray l = new JSONObject(json).optJSONArray("results");
        if (l == null || l.length() == 0) return null;
        JSONObject o = l.getJSONObject(0);
        StringBuilder s = new StringBuilder(o.getString("name"));
        for (String k : new String[] {"admin1", "country"}) {
            String x = o.optString(k);
            if (x.length() > 0 && s.indexOf(x) < 0) s.append(", ").append(x);
        }
        return new Lugar(
                s.toString().replaceAll("\\s+", " "),
                o.getDouble("latitude"),
                o.getDouble("longitude"));
    }

    /** Grados Celsius de ahora. */
    static double temperatura(String json) throws JSONException {
        double c = new JSONObject(json).getJSONObject("current").getDouble("temperature_2m");
        if (c < -90 || c > 60) throw new JSONException("temperatura");
        return c;
    }

    static String grados(double c, boolean fahrenheit) {
        return Math.round(fahrenheit ? c * 9 / 5 + 32 : c) + (fahrenheit ? " \u00b0F" : " \u00b0C");
    }

    static String pedir(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        try {
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setInstanceFollowRedirects(false);
            // Sin esto, Android manda el modelo del TV.
            c.setRequestProperty("User-Agent", "TV-Timer");
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            byte[] x = new byte[4096];
            try (InputStream i = c.getInputStream()) {
                for (int n; (n = i.read(x)) > 0; ) {
                    b.write(x, 0, n);
                    if (b.size() > MAX) throw new IOException("respuesta muy larga");
                }
            }
            return new String(b.toByteArray(), StandardCharsets.UTF_8);
        } finally {
            c.disconnect();
        }
    }
}
