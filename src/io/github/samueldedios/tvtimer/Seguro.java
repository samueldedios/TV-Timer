// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigInteger;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;

/**
 * Los certificados del control web. Ninguna autoridad pública los da para una dirección de casa,
 * así que el TV crea la suya: una raíz que se instala una vez en cada celular, y con ella firma el
 * certificado de la página, que se renueva solo.
 *
 * <p>La raíz lleva escrito que solo vale para nombres de la red local y direcciones privadas (RFC
 * 5280, 4.2.1.10): quien robara su clave no podría hacerse pasar por otra página de internet. Las
 * claves quedan en los datos privados de la app. Sin dependencias de Android.
 */
final class Seguro {
    static final int PUERTO = 9995;
    private static final long DIA = 86400000L, RAIZ = 3650 * DIA, HOJA = 397 * DIA;

    /** Se renueva un mes antes de vencer. */
    private static final long ANTES = 30 * DIA;

    /** Terminaciones que ningún registro de internet vende; ver {@link NombreRed#esPropio}. */
    private static final String[] LOCALES = {"local", "lan", "home.arpa"};

    /** Redes privadas, de enlace local y el propio equipo, cada una con su máscara. */
    private static final int[][] REDES = {
        {10, 0, 0, 0, 255, 0, 0, 0},
        {172, 16, 0, 0, 255, 240, 0, 0},
        {192, 168, 0, 0, 255, 255, 0, 0},
        {169, 254, 0, 0, 255, 255, 0, 0},
        {127, 0, 0, 0, 255, 0, 0, 0}
    };

    private static final String EC = "1.2.840.10045.4.3.2";
    private final Acceso.Almacen almacen;
    private final SecureRandom azar = new SecureRandom();

    Seguro(Acceso.Almacen almacen) {
        this.almacen = almacen;
    }

    /**
     * El certificado de la página sirve para este nombre y estas direcciones, y no está por vencer.
     */
    boolean alDia(String nombre, String ips, long t) {
        String[] p = partes();
        return p != null
                && p[0].equals(nombre + "|" + ips)
                && t >= Long.parseLong(p[1])
                && t < Long.parseLong(p[2]) - ANTES;
    }

    private String[] partes() {
        String s = almacen.leer("httpsPara");
        String[] p = s == null ? new String[0] : s.split(" ");
        return p.length == 3 && almacen.leer("httpsHoja") != null ? p : null;
    }

    /** Abre el puerto. Solo TLS 1.2 y 1.3. */
    SSLServerSocket abrir(int puerto, String nombre, String ips, long t)
            throws IOException, GeneralSecurityException {
        if (!alDia(nombre, ips, t)) firmarHoja(nombre, ips, t);
        KeyStore k = KeyStore.getInstance(KeyStore.getDefaultType());
        k.load(null, null);
        k.setKeyEntry(
                "tv",
                clave("httpsHojaClave"),
                new char[0],
                new Certificate[] {leer(hoja()), leer(raiz())});
        KeyManagerFactory m =
                KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        m.init(k, new char[0]);
        SSLContext c = SSLContext.getInstance("TLS");
        c.init(m.getKeyManagers(), null, azar);
        SSLServerSocket s =
                (SSLServerSocket) c.getServerSocketFactory().createServerSocket(puerto, 16);
        List<String> v = new ArrayList<String>();
        for (String x : s.getSupportedProtocols()) {
            if (x.equals("TLSv1.2") || x.equals("TLSv1.3")) v.add(x);
        }
        s.setEnabledProtocols(v.toArray(new String[0]));
        return s;
    }

    /** El que se instala en los celulares; null si aún no se creó. */
    byte[] raiz() {
        return dato("httpsRaiz");
    }

    private byte[] hoja() {
        return dato("httpsHoja");
    }

    /** SHA-256 de la raíz, en grupos, para comparar la del celular con la del TV. */
    String huella() {
        byte[] r = raiz();
        if (r == null) return "";
        String h = Acceso.hex(Acceso.sha(r)).toUpperCase(Locale.ROOT);
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < h.length(); i += 2) {
            if (i > 0) b.append(i % 16 == 0 ? '\n' : ' ');
            b.append(h, i, i + 2);
        }
        return b.toString();
    }

    /** Los celulares que confiaban en la raíz anterior dejan de hacerlo con este TV. */
    void olvidar() {
        for (String k :
                new String[] {
                    "httpsRaiz",
                    "httpsRaizClave",
                    "httpsRaizDatos",
                    "httpsHoja",
                    "httpsHojaClave",
                    "httpsPara"
                }) {
            almacen.escribir(k, null);
        }
    }

    private byte[] dato(String k) {
        String s = almacen.leer(k);
        return s == null ? null : Acceso.deHex(s);
    }

    private PrivateKey clave(String k) throws GeneralSecurityException {
        return KeyFactory.getInstance("EC").generatePrivate(new PKCS8EncodedKeySpec(dato(k)));
    }

    private static Certificate leer(byte[] b) throws GeneralSecurityException {
        return CertificateFactory.getInstance("X.509")
                .generateCertificate(new ByteArrayInputStream(b));
    }

    private KeyPair par() throws GeneralSecurityException {
        KeyPairGenerator g = KeyPairGenerator.getInstance("EC");
        g.initialize(new ECGenParameterSpec("secp256r1"), azar);
        return g.generateKeyPair();
    }

    private void crearRaiz(String nombre, long t) throws GeneralSecurityException, IOException {
        KeyPair p = par();
        byte[] quien = titular("TV Timer (" + nombre + ")"), id = resumen(p);
        ByteArrayOutputStream permite = new ByteArrayOutputStream();
        for (String s : LOCALES) permite.write(sec(der(0x82, ascii(s))));
        for (int[] r : REDES) {
            byte[] b = new byte[8];
            for (int i = 0; i < 8; i++) b[i] = (byte) r[i];
            permite.write(sec(der(0x87, b)));
        }
        byte[] extras =
                sec(
                        extra("2.5.29.19", true, sec(der(1, (byte) 0xFF), der(2, (byte) 0))),
                        // Firmar certificados y listas de revocación
                        extra("2.5.29.15", true, der(3, (byte) 1, (byte) 6)),
                        extra("2.5.29.14", false, der(4, id)),
                        extra("2.5.29.30", true, sec(der(0xA0, permite.toByteArray()))));
        guardar(
                "httpsRaiz",
                firmar(p.getPrivate(), quien, quien, p, t - 2 * DIA, t + RAIZ, extras));
        guardar("httpsRaizClave", p.getPrivate().getEncoded());
        guardar("httpsRaizDatos", juntar(new byte[] {(byte) id.length}, id, quien));
    }

    private void firmarHoja(String nombre, String ips, long t)
            throws GeneralSecurityException, IOException {
        // Un TV recién encendido puede creer que está en 1970.
        t = Math.max(t, Ntp.MINIMA);
        if (raiz() == null || dato("httpsRaizClave") == null) crearRaiz(nombre, t);
        byte[] datos = dato("httpsRaizDatos"), id = new byte[datos[0]];
        byte[] raiz = new byte[datos.length - 1 - id.length];
        System.arraycopy(datos, 1, id, 0, id.length);
        System.arraycopy(datos, 1 + id.length, raiz, 0, raiz.length);
        KeyPair p = par();
        ByteArrayOutputStream vale = new ByteArrayOutputStream();
        for (String s : LOCALES) vale.write(der(0x82, ascii(nombre + "." + s)));
        for (String ip : ips.split(",")) {
            vale.write(der(0x87, InetAddress.getByName(ip).getAddress()));
        }
        byte[] extras =
                sec(
                        extra("2.5.29.19", true, sec()),
                        extra("2.5.29.15", true, der(3, (byte) 7, (byte) 0x80)),
                        extra("2.5.29.37", false, sec(oid("1.3.6.1.5.5.7.3.1"))),
                        extra("2.5.29.17", false, sec(vale.toByteArray())),
                        extra("2.5.29.35", false, sec(der(0x80, id))),
                        extra("2.5.29.14", false, der(4, resumen(p))));
        long desde = t - 2 * DIA, hasta = t + HOJA;
        byte[] c =
                firmar(
                        clave("httpsRaizClave"),
                        raiz,
                        titular(nombre + ".local"),
                        p,
                        desde,
                        hasta,
                        extras);
        guardar("httpsHojaClave", p.getPrivate().getEncoded());
        guardar("httpsHoja", c);
        almacen.escribir("httpsPara", nombre + "|" + ips + " " + desde + " " + hasta);
    }

    private void guardar(String k, byte[] b) {
        almacen.escribir(k, Acceso.hex(b));
    }

    private static byte[] resumen(KeyPair p) {
        byte[] r = new byte[20];
        System.arraycopy(Acceso.sha(p.getPublic().getEncoded()), 0, r, 0, 20);
        return r;
    }

    // ---- X.509 en DER: lo justo para estos dos certificados ----

    private byte[] firmar(
            PrivateKey con,
            byte[] emisor,
            byte[] titular,
            KeyPair p,
            long desde,
            long hasta,
            byte[] extras)
            throws GeneralSecurityException, IOException {
        byte[] algoritmo = sec(oid(EC));
        // Al azar y positivo; 126 bits para que nunca lleve un cero de más
        BigInteger serie = new BigInteger(126, azar).setBit(126);
        byte[] cuerpo =
                sec(
                        der(0xA0, der(2, (byte) 2)),
                        der(2, serie.toByteArray()),
                        algoritmo,
                        emisor,
                        sec(fecha(desde), fecha(hasta)),
                        titular,
                        p.getPublic().getEncoded(),
                        der(0xA3, extras));
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initSign(con);
        s.update(cuerpo);
        return sec(cuerpo, algoritmo, der(3, juntar(new byte[1], s.sign())));
    }

    private static byte[] titular(String s) throws IOException {
        return sec(der(0x31, sec(oid("2.5.4.3"), der(12, s.getBytes(StandardCharsets.UTF_8)))));
    }

    private static byte[] extra(String id, boolean critica, byte[] valor) throws IOException {
        return critica
                ? sec(oid(id), der(1, (byte) 0xFF), der(4, valor))
                : sec(oid(id), der(4, valor));
    }

    /** Hasta 2049 se escribe con dos cifras de año; después, con cuatro. */
    private static byte[] fecha(long t) throws IOException {
        SimpleDateFormat f = new SimpleDateFormat("yyyyMMddHHmmss'Z'", Locale.ROOT);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        String s = f.format(new Date(t));
        boolean corta = s.compareTo("2050") < 0;
        return der(corta ? 23 : 24, ascii(corta ? s.substring(2) : s));
    }

    private static byte[] oid(String s) throws IOException {
        String[] p = s.split("\\.");
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        o.write(Integer.parseInt(p[0]) * 40 + Integer.parseInt(p[1]));
        for (int i = 2; i < p.length; i++) {
            int n = Integer.parseInt(p[i]);
            for (int m = 28; m > 0; m -= 7) if (n >> m > 0) o.write(n >> m & 127 | 128);
            o.write(n & 127);
        }
        return der(6, o.toByteArray());
    }

    private static byte[] ascii(String s) {
        return s.getBytes(StandardCharsets.US_ASCII);
    }

    private static byte[] sec(byte[]... partes) throws IOException {
        return der(0x30, juntar(partes));
    }

    private static byte[] juntar(byte[]... partes) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        for (byte[] b : partes) o.write(b);
        return o.toByteArray();
    }

    private static byte[] der(int tipo, byte... b) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        o.write(tipo);
        if (b.length > 255) {
            o.write(0x82);
            o.write(b.length >> 8);
        } else if (b.length > 127) {
            o.write(0x81);
        }
        o.write(b.length);
        o.write(b);
        return o.toByteArray();
    }
}
