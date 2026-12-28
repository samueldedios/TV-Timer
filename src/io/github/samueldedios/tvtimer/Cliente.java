// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;

import javax.crypto.Mac;

/**
 * Envío HTTP firmado con HMAC-SHA256. La clave nunca viaja por la red. Sin dependencias de Android.
 */
final class Cliente {
    static final String RUTA = "/v1/ingesta";

    static final String SOLO_LOCAL = "http solo se permite en la red local; usa https";

    /** 0 si la dirección sirve; si no: 1 protocolo, 2 sin servidor, 3 sobran datos, 4 no válida. */
    static int validar(String url) {
        try {
            URL u = new URL(url);
            boolean s = u.getProtocol().equals("https");
            if (!s && !u.getProtocol().equals("http")) return 1;
            if (u.getHost().length() == 0) return 2;
            if (u.getUserInfo() != null || u.getQuery() != null || u.getRef() != null) return 3;
            return 0;
        } catch (IOException e) {
            return 4;
        }
    }

    static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) {
            s.append(Character.forDigit(x >> 4 & 15, 16)).append(Character.forDigit(x & 15, 16));
        }
        return s.toString();
    }

    static String firmar(Key clave, String dispositivo, long segundos, byte[] cuerpo)
            throws GeneralSecurityException {
        String base =
                "v1\n"
                        + segundos
                        + "\n"
                        + dispositivo
                        + "\n"
                        + hex(MessageDigest.getInstance("SHA-256").digest(cuerpo));
        Mac m = Mac.getInstance("HmacSHA256");
        m.init(clave);
        return hex(m.doFinal(base.getBytes(StandardCharsets.UTF_8)));
    }

    /** Todas las direcciones del servidor son de la red de la casa. */
    static boolean local(URL u) throws IOException {
        for (InetAddress a : InetAddress.getAllByName(u.getHost())) {
            if (!a.isSiteLocalAddress() && !a.isLoopbackAddress() && !a.isLinkLocalAddress()) {
                return false;
            }
        }
        return true;
    }

    /** Devuelve el código HTTP. HTTP sin cifrar solo se permite hacia la red local. */
    static int enviar(String url, String dispositivo, Key clave, byte[] cuerpo, long segundos)
            throws IOException, GeneralSecurityException {
        URL u = new URL(url.replaceAll("/+$", "") + RUTA);
        if (!u.getProtocol().equals("https") && !local(u)) throw new IOException(SOLO_LOCAL);
        HttpURLConnection c = (HttpURLConnection) u.openConnection();
        try {
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            c.setInstanceFollowRedirects(false);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setFixedLengthStreamingMode(cuerpo.length);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setRequestProperty("X-TVTimer-Dispositivo", dispositivo);
            c.setRequestProperty("X-TVTimer-Tiempo", Long.toString(segundos));
            c.setRequestProperty("X-TVTimer-Firma", firmar(clave, dispositivo, segundos, cuerpo));
            try (OutputStream o = c.getOutputStream()) {
                o.write(cuerpo);
            }
            return c.getResponseCode();
        } finally {
            c.disconnect();
        }
    }
}
