// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * Entrada con contraseña al control web. Como dentro de casa no hay HTTPS, la contraseña nunca
 * viaja: el navegador demuestra que la sabe con el esquema de SCRAM (RFC 5802), y aquí solo se
 * guarda un resumen que no sirve para entrar. Sin dependencias de Android.
 *
 * <p>Quien espíe la red de casa no obtiene la contraseña, pero sí podría copiar la cookie de una
 * sesión abierta. Está explicado en SECURITY.md.
 */
final class Acceso {
    /** Dónde se conserva; en el TV, las preferencias privadas de la app. */
    interface Almacen {
        String leer(String clave);

        void escribir(String clave, String valor);
    }

    static final String USUARIO = "admin";
    static final int VUELTAS = 20000, MAX_SESIONES = 10, LARGO_CODIGO = 8, LARGO_PIN = 4;
    static final long DURA_RETO = 2 * 60000L,
            DURA_CODIGO = 10 * 60000L,
            DURA_PASE = 60000L,
            DURA_SESION = 30L * 24 * 3600000L;

    /** Sin 0, 1, O ni I, que se confunden al copiarlos del TV. */
    private static final String LETRAS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private final Almacen almacen;
    private final SecureRandom azar = new SecureRandom();
    private final Map<String, Long> retos = new LinkedHashMap<String, Long>();
    private final Map<String, Long> pases = new LinkedHashMap<String, Long>();
    private final Map<String, Intentos> visitas = new HashMap<String, Intentos>();

    /** Resumen de cada sesión y cuándo vence. */
    private final Map<String, Long> sesiones = new LinkedHashMap<String, Long>();

    private String codigo;
    private byte[] claveCodigo;
    private long venceCodigo;
    private int fallosCodigo;

    Acceso(Almacen almacen) {
        this.almacen = almacen;
        String s = almacen.leer("webSesiones");
        if (s == null || s.length() == 0) return;
        for (String x : s.split(",")) {
            String[] p = x.split(":");
            if (p.length == 2) sesiones.put(p[0], Long.parseLong(p[1]));
        }
    }

    synchronized boolean configurado() {
        return almacen.leer("webClave") != null;
    }

    synchronized String sal() {
        String s = almacen.leer("webSal");
        return s == null ? "" : s;
    }

    /** Código de un solo uso que se muestra en el TV, detrás del PIN, para crear la contraseña. */
    synchronized String nuevoCodigo(long t) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < LARGO_CODIGO; i++) b.append(LETRAS.charAt(azar.nextInt(32)));
        codigo = b.toString();
        claveCodigo = null;
        venceCodigo = t + DURA_CODIGO;
        fallosCodigo = 0;
        return codigo;
    }

    synchronized void quitarCodigo() {
        codigo = null;
        claveCodigo = null;
    }

    synchronized boolean hayCodigo(long t) {
        return codigo != null && t < venceCodigo;
    }

    /** Número al azar que se usa una vez, para que copiar una respuesta anterior no sirva. */
    synchronized String reto(long t) {
        limpiar(retos, t);
        while (retos.size() >= 64) quitarPrimero(retos);
        byte[] b = new byte[16];
        azar.nextBytes(b);
        String r = hex(b);
        retos.put(r, t + DURA_RETO);
        return r;
    }

    /** Segundos que debe esperar esta visita; 0 si puede intentar. */
    synchronized int espera(String ip, long t) {
        Intentos i = visitas.get(ip);
        return i == null ? 0 : i.espera(t);
    }

    /**
     * Devuelve la clave de una sesión nueva, o null. prueba = K xor HMAC(H(K), reto), donde K sale
     * de la contraseña.
     */
    synchronized String entrar(String ip, String reto, String prueba, long t) {
        String guardada = almacen.leer("webClave");
        if (guardada == null || espera(ip, t) > 0 || !gastar(reto, t)) return null;
        byte[] h = deHex(guardada), p = deHex(prueba);
        boolean ok = p.length == 32;
        if (ok) {
            byte[] m = hmac(h, texto("entrar" + reto));
            for (int i = 0; i < 32; i++) p[i] ^= m[i];
            ok = MessageDigest.isEqual(sha(p), h);
        }
        anotar(ip, ok, t);
        return ok ? abrir(t) : null;
    }

    /**
     * Crea o cambia la contraseña con el código del TV, y cierra las demás sesiones. tapada es H(K)
     * xor HMAC(código, reto): tampoco viaja a la vista.
     */
    synchronized String crear(
            String ip, String reto, String sal, String tapada, String prueba, long t) {
        if (!hayCodigo(t) || espera(ip, t) > 0 || !gastar(reto, t)) return null;
        if (!sal.matches("[0-9a-f]{32}") || !tapada.matches("[0-9a-f]{64}")) return null;
        if (claveCodigo == null) claveCodigo = derivar(texto(codigo), texto("codigo"), VUELTAS);
        byte[] m = hmac(claveCodigo, texto("crear" + reto + sal + tapada));
        boolean ok = MessageDigest.isEqual(m, deHex(prueba));
        anotar(ip, ok, t);
        if (!ok) {
            if (++fallosCodigo >= 5) quitarCodigo();
            return null;
        }
        byte[] h = deHex(tapada), x = hmac(claveCodigo, texto("tapar" + reto));
        for (int i = 0; i < 32; i++) h[i] ^= x[i];
        almacen.escribir("webSal", sal);
        almacen.escribir("webClave", hex(h));
        quitarCodigo();
        cerrarTodas();
        return abrir(t);
    }

    /**
     * El PIN nuevo del TV, o null. Pide otra vez la contraseña: con copiar la sesión no alcanza.
     * tapado es el PIN xor HMAC(H(K), reto) y la prueba lo incluye, así que no se lee ni se cambia
     * por el camino.
     */
    synchronized String pinNuevo(String ip, String reto, String tapado, String prueba, long t) {
        String guardada = almacen.leer("webClave");
        if (guardada == null || espera(ip, t) > 0 || !gastar(reto, t)) return null;
        byte[] h = deHex(guardada), p = deHex(prueba), x = deHex(tapado);
        boolean ok = p.length == 32 && x.length == LARGO_PIN;
        if (ok) {
            byte[] m = hmac(h, texto("pin" + reto + tapado));
            for (int i = 0; i < 32; i++) p[i] ^= m[i];
            ok = MessageDigest.isEqual(sha(p), h);
        }
        anotar(ip, ok, t);
        if (!ok) return null;
        byte[] m = hmac(h, texto("tapar-pin" + reto));
        for (int i = 0; i < x.length; i++) x[i] ^= m[i];
        String s = new String(x, StandardCharsets.UTF_8);
        return s.matches("[0-9]{" + LARGO_PIN + "}") ? s : null;
    }

    /**
     * Permiso de un solo uso para pasar de la dirección con números a la del nombre: el navegador
     * no comparte la sesión entre las dos. Solo se da a quien ya entró.
     */
    synchronized String pase(long t) {
        limpiar(pases, t);
        while (pases.size() >= MAX_SESIONES) quitarPrimero(pases);
        byte[] b = new byte[32];
        azar.nextBytes(b);
        String s = hex(b);
        pases.put(hex(sha(texto(s))), t + DURA_PASE);
        return s;
    }

    synchronized String usarPase(String pase, long t) {
        Long v = pases.remove(hex(sha(texto(pase))));
        return v != null && t < v ? abrir(t) : null;
    }

    /**
     * Olvida la contraseña, las sesiones y las esperas por errores. Solo se llama desde el TV,
     * detrás del PIN; para crear otra hace falta su código.
     */
    synchronized void reiniciar() {
        almacen.escribir("webClave", null);
        almacen.escribir("webSal", null);
        quitarCodigo();
        retos.clear();
        visitas.clear();
        cerrarTodas();
    }

    synchronized boolean valida(String sesion, long t) {
        if (sesion == null) return false;
        String k = hex(sha(texto(sesion)));
        Long v = sesiones.get(k);
        if (v == null) return false;
        if (t >= v) {
            sesiones.remove(k);
            guardar();
            return false;
        }
        // Se renueva sola con el uso, como mucho una vez al día para no gastar la memoria.
        if (v - t < DURA_SESION - 24 * 3600000L) {
            sesiones.put(k, t + DURA_SESION);
            guardar();
        }
        return true;
    }

    synchronized void cerrar(String sesion) {
        if (sesion != null && sesiones.remove(hex(sha(texto(sesion)))) != null) guardar();
    }

    synchronized void cerrarTodas() {
        sesiones.clear();
        pases.clear();
        guardar();
    }

    synchronized int abiertas(long t) {
        limpiar(sesiones, t);
        return sesiones.size();
    }

    private String abrir(long t) {
        limpiar(sesiones, t);
        while (sesiones.size() >= MAX_SESIONES) quitarPrimero(sesiones);
        byte[] b = new byte[32];
        azar.nextBytes(b);
        String s = hex(b);
        sesiones.put(hex(sha(texto(s))), t + DURA_SESION);
        guardar();
        return s;
    }

    private void guardar() {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Long> e : sesiones.entrySet()) {
            b.append(b.length() > 0 ? "," : "").append(e.getKey()).append(':').append(e.getValue());
        }
        almacen.escribir("webSesiones", b.toString());
    }

    private boolean gastar(String reto, long t) {
        Long v = retos.remove(reto);
        return v != null && t < v;
    }

    private void anotar(String ip, boolean ok, long t) {
        if (ok) {
            visitas.remove(ip);
            return;
        }
        Intentos i = visitas.get(ip);
        if (i == null) {
            // En una casa no hay tantas direcciones: si se llena, se olvidan las que ya no esperan.
            if (visitas.size() >= 256) {
                for (Iterator<Intentos> x = visitas.values().iterator(); x.hasNext(); ) {
                    if (x.next().espera(t) == 0) x.remove();
                }
            }
            visitas.put(ip, i = new Intentos());
        }
        i.mal(t);
    }

    private static void limpiar(Map<String, Long> m, long t) {
        for (Iterator<Long> i = m.values().iterator(); i.hasNext(); ) {
            if (i.next() <= t) i.remove();
        }
    }

    private static void quitarPrimero(Map<String, Long> m) {
        Iterator<String> i = m.keySet().iterator();
        i.next();
        i.remove();
    }

    /** PBKDF2 con HMAC-SHA256, un bloque. La versión de Android no existe antes de la API 26. */
    static byte[] derivar(byte[] clave, byte[] sal, int vueltas) {
        try {
            Mac m = Mac.getInstance("HmacSHA256");
            m.init(new SecretKeySpec(clave, "HmacSHA256"));
            m.update(sal);
            byte[] u = m.doFinal(new byte[] {0, 0, 0, 1}), r = u.clone();
            for (int i = 1; i < vueltas; i++) {
                u = m.doFinal(u);
                for (int j = 0; j < r.length; j++) r[j] ^= u[j];
            }
            return r;
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    static byte[] hmac(byte[] clave, byte[] dato) {
        try {
            Mac m = Mac.getInstance("HmacSHA256");
            m.init(new SecretKeySpec(clave, "HmacSHA256"));
            return m.doFinal(dato);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    static byte[] sha(byte[] b) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(b);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    static byte[] texto(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    static String hex(byte[] b) {
        char[] r = new char[b.length * 2];
        for (int i = 0; i < b.length; i++) {
            r[i * 2] = Character.forDigit(b[i] >> 4 & 15, 16);
            r[i * 2 + 1] = Character.forDigit(b[i] & 15, 16);
        }
        return new String(r);
    }

    /** Vacío si no es hexadecimal. */
    static byte[] deHex(String s) {
        if (s == null || s.length() % 2 != 0 || !s.matches("[0-9a-f]*")) return new byte[0];
        byte[] r = new byte[s.length() / 2];
        for (int i = 0; i < r.length; i++) {
            r[i] = (byte) Integer.parseInt(s.substring(i * 2, i * 2 + 2), 16);
        }
        return r;
    }
}
