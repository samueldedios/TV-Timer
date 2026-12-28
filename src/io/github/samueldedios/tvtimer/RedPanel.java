// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.MessageDigest;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.Locale;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

/**
 * Mensajes hacia TV Timer Server, firmados con ECDSA P-256: el servidor solo conoce la clave
 * pública. Sin dependencias de Android.
 */
final class RedPanel {
    private static final int TOPE = 64 * 1024;

    static final class Respuesta {
        final int codigo;
        final byte[] cuerpo;

        Respuesta(int codigo, byte[] cuerpo) {
            this.codigo = codigo;
            this.cuerpo = cuerpo;
        }

        String texto() {
            return new String(cuerpo, StandardCharsets.UTF_8);
        }
    }

    /** Acepta «192.168.1.50», «panel.ejemplo.com:8443» o la dirección completa. */
    static String completar(String s) {
        s = s.trim().replaceAll("/+$", "").replaceAll("/agregar$", "");
        return s.length() == 0 || s.contains("://") ? s : "https://" + s;
    }

    /** Como {@link Cliente#validar}, y además sin ruta. */
    static int validar(String url) {
        int e = Cliente.validar(url);
        if (e > 0) return e;
        try {
            return new URL(url).getPath().length() > 0 ? 3 : 0;
        } catch (IOException x) {
            return 4;
        }
    }

    static String base(String ruta, long ms, String id, byte[] cuerpo)
            throws GeneralSecurityException {
        return "v2\nPOST\n"
                + ruta
                + "\n"
                + ms
                + "\n"
                + id
                + "\n"
                + Cliente.hex(MessageDigest.getInstance("SHA-256").digest(cuerpo));
    }

    static byte[] firmar(PrivateKey clave, String base) throws GeneralSecurityException {
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initSign(clave);
        s.update(base.getBytes(StandardCharsets.UTF_8));
        return s.sign();
    }

    /** firma: en base64, o null al pedir el código, cuando el servidor aún no conoce la clave. */
    static Respuesta enviar(
            String url, String ruta, byte[] cuerpo, String id, long ms, String firma, byte[] raiz)
            throws IOException, GeneralSecurityException {
        HttpURLConnection c = abrir(url + ruta);
        try {
            if (raiz != null && c instanceof HttpsURLConnection) {
                ((HttpsURLConnection) c)
                        .setSSLSocketFactory(contexto(soloEsta(raiz)).getSocketFactory());
            }
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            // Sin modo de longitud fija: con él, algunas versiones de Java convierten un 401 en
            // error.
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            if (firma != null) {
                c.setRequestProperty("X-TVTimer-Id", id);
                c.setRequestProperty("X-TVTimer-Hora", Long.toString(ms));
                c.setRequestProperty("X-TVTimer-Firma", firma);
            }
            try (OutputStream o = c.getOutputStream()) {
                o.write(cuerpo);
            }
            return leer(c);
        } finally {
            c.disconnect();
        }
    }

    /**
     * Descarga el certificado raíz de un servidor de la casa. Es la única conexión que acepta un
     * certificado desconocido: no envía nada, y el adulto compara la huella con la que muestra el
     * panel antes de vincular. Desde ahí el TV solo acepta a ese servidor.
     */
    static byte[] traerRaiz(String url) throws IOException, GeneralSecurityException {
        HttpURLConnection c = abrir(url + "/raiz.crt");
        try {
            if (!(c instanceof HttpsURLConnection) || !Cliente.local(c.getURL())) return null;
            HttpsURLConnection s = (HttpsURLConnection) c;
            s.setSSLSocketFactory(contexto(new TrustManager[] {CUALQUIERA}).getSocketFactory());
            s.setHostnameVerifier(
                    new HostnameVerifier() {
                        @Override
                        public boolean verify(String h, SSLSession x) {
                            return true;
                        }
                    });
            Respuesta r = leer(c);
            if (r.codigo != 200) return null;
            X509Certificate x = certificado(r.cuerpo);
            return x.getBasicConstraints() < 0 ? null : x.getEncoded();
        } finally {
            c.disconnect();
        }
    }

    /** Lo que se compara a la vista: 64 bits del SHA-256, en grupos de cuatro. */
    static String huella(byte[] raiz) throws GeneralSecurityException {
        String h = Cliente.hex(MessageDigest.getInstance("SHA-256").digest(raiz));
        return h.substring(0, 16).toUpperCase(Locale.ROOT).replaceAll("(.{4})(?!$)", "$1 ");
    }

    private static HttpURLConnection abrir(String url) throws IOException {
        URL u = new URL(url);
        if (!u.getProtocol().equals("https") && !Cliente.local(u)) {
            throw new IOException(Cliente.SOLO_LOCAL);
        }
        HttpURLConnection c = (HttpURLConnection) u.openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(10000);
        c.setInstanceFollowRedirects(false);
        c.setUseCaches(false);
        return c;
    }

    private static Respuesta leer(HttpURLConnection c) throws IOException {
        int codigo = c.getResponseCode();
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        try (InputStream i = codigo >= 400 ? c.getErrorStream() : c.getInputStream()) {
            byte[] b = new byte[4096];
            for (int n; i != null && (n = i.read(b)) > 0; ) {
                o.write(b, 0, n);
                if (o.size() > TOPE) throw new IOException("respuesta muy larga");
            }
        }
        return new Respuesta(codigo, o.toByteArray());
    }

    private static X509Certificate certificado(byte[] b) throws GeneralSecurityException {
        return (X509Certificate)
                CertificateFactory.getInstance("X.509")
                        .generateCertificate(new ByteArrayInputStream(b));
    }

    private static TrustManager[] soloEsta(byte[] raiz)
            throws IOException, GeneralSecurityException {
        KeyStore k = KeyStore.getInstance(KeyStore.getDefaultType());
        k.load(null, null);
        k.setCertificateEntry("raiz", certificado(raiz));
        TrustManagerFactory f =
                TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        f.init(k);
        return f.getTrustManagers();
    }

    private static SSLContext contexto(TrustManager[] t) throws GeneralSecurityException {
        SSLContext s = SSLContext.getInstance("TLS");
        s.init(null, t, null);
        return s;
    }

    private static final X509TrustManager CUALQUIERA =
            new X509TrustManager() {
                @Override
                public void checkClientTrusted(X509Certificate[] c, String a) {}

                @Override
                public void checkServerTrusted(X509Certificate[] c, String a) {}

                @Override
                public X509Certificate[] getAcceptedIssuers() {
                    return new X509Certificate[0];
                }
            };
}
