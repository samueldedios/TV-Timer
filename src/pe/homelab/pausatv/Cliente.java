package pe.homelab.pausatv;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.Key;
import java.security.MessageDigest;
import javax.crypto.Mac;

/** Envío HTTP firmado con HMAC-SHA256. La clave nunca viaja por la red. Sin dependencias de Android. */
final class Cliente {
    static final String RUTA = "/v1/ingesta";

    /** Devuelve un mensaje de error o null si la dirección sirve. */
    static String validar(String url) {
        try {
            URL u = new URL(url);
            boolean s = u.getProtocol().equals("https");
            if (!s && !u.getProtocol().equals("http")) return "Usa http:// o https://";
            if (u.getHost().length() == 0) return "Falta la dirección del servidor";
            if (u.getUserInfo() != null || u.getQuery() != null || u.getRef() != null) return "Escribe solo la dirección y el puerto";
            return null;
        } catch (IOException e) { return "La dirección no es válida"; }
    }

    static String hex(byte[] b) {
        StringBuilder s = new StringBuilder();
        for (byte x : b) s.append(Character.forDigit(x >> 4 & 15, 16)).append(Character.forDigit(x & 15, 16));
        return s.toString();
    }

    static String firmar(Key clave, String dispositivo, long segundos, byte[] cuerpo) throws GeneralSecurityException {
        String base = "v1\n" + segundos + "\n" + dispositivo + "\n" + hex(MessageDigest.getInstance("SHA-256").digest(cuerpo));
        Mac m = Mac.getInstance("HmacSHA256");
        m.init(clave);
        return hex(m.doFinal(base.getBytes(java.nio.charset.Charset.forName("UTF-8"))));
    }

    /** Devuelve el código HTTP. HTTP sin cifrar solo se permite hacia la red local. */
    static int enviar(String url, String dispositivo, Key clave, byte[] cuerpo, long segundos)
            throws IOException, GeneralSecurityException {
        URL u = new URL(url.replaceAll("/+$", "") + RUTA);
        if (!u.getProtocol().equals("https"))
            for (InetAddress a : InetAddress.getAllByName(u.getHost()))
                if (!a.isSiteLocalAddress() && !a.isLoopbackAddress() && !a.isLinkLocalAddress())
                    throw new IOException("http solo se permite en la red local; usa https");
        HttpURLConnection c = (HttpURLConnection) u.openConnection();
        try {
            c.setConnectTimeout(5000);
            c.setReadTimeout(5000);
            c.setInstanceFollowRedirects(false);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setFixedLengthStreamingMode(cuerpo.length);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setRequestProperty("X-Pausa-Dispositivo", dispositivo);
            c.setRequestProperty("X-Pausa-Tiempo", Long.toString(segundos));
            c.setRequestProperty("X-Pausa-Firma", firmar(clave, dispositivo, segundos, cuerpo));
            OutputStream o = c.getOutputStream();
            o.write(cuerpo);
            o.close();
            return c.getResponseCode();
        } finally { c.disconnect(); }
    }
}
