// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Servidor HTTP mínimo del control web. Solo atiende a la red de casa y todo lo que no sea la
 * página de entrada exige una sesión de {@link Acceso}. No sabe nada del TV: los datos los da la
 * {@link Fuente}. Sin dependencias de Android, para poder probarlo con un navegador en la PC.
 */
final class Web {
    static final int PUERTO = 9994, MAX_CABECERA = 8192, MAX_CUERPO = 16384;

    /** Un historial importado; solo con sesión. Tres años caben en menos de 2 MB. */
    static final int MAX_ARCHIVO = 6 << 20;

    /** Tiempo total para recibir una petición; corta a quien la manda gota a gota. */
    static final long PLAZO = 8000, PLAZO_ARCHIVO = 60000;

    interface Fuente {
        /** Un archivo de la página, o null si no existe. */
        InputStream abrir(String nombre) throws IOException;

        /** Ya con sesión. Devuelve null si la ruta no existe. */
        Respuesta atender(boolean escribe, String ruta, String consulta, String cuerpo)
                throws Exception;

        /** Hora en milisegundos, para que las sesiones sigan valiendo tras reiniciar el TV. */
        long reloj();

        String idioma();

        /** Cómo se llama este TV. */
        String nombreTv();

        /** El color con que se distingue: ver {@link Colores#NOMBRES}. */
        String color();

        /** Quién entra. Se muestra al entrar; lo que protege es la contraseña. */
        String usuario();

        /** Ese nombre en la red, sin ".local". */
        String nombreRed();

        /** Un adulto cambió el PIN del TV desde la página. */
        void ponerPin(String pin);
    }

    static final class Respuesta {
        final int codigo;
        final String tipo;
        final byte[] datos;
        String cookie;

        /** Con este nombre, el navegador lo descarga en lugar de mostrarlo. */
        String archivo;

        /** La pide la página sin cifrar, para saber si este celular ya confía. */
        boolean ajena;

        /** La página puede preguntar por https. */
        boolean busca;

        /** Las imágenes no cambian: el navegador puede guardarlas. */
        boolean guardable;

        Respuesta(int codigo, String tipo, byte[] datos) {
            this.codigo = codigo;
            this.tipo = tipo;
            this.datos = datos;
        }

        static Respuesta json(int codigo, String s) {
            return new Respuesta(codigo, JSON, s.getBytes(StandardCharsets.UTF_8));
        }

        static Respuesta error(int codigo, String clave) {
            return json(codigo, "{\"error\":\"" + clave + "\"}");
        }
    }

    private static final String JSON = "application/json; charset=utf-8", COOKIE = "tvtimer";

    /** Con ese prefijo, el navegador no deja que una página sin cifrar la escriba. */
    private static final String COOKIE_SEGURA = "__Host-tvtimer";

    /** Lo que usa seguro.html, además de ella misma. */
    private static final List<String> INSTALAR =
            Arrays.asList(
                    "/app.css",
                    "/textos.js",
                    "/seguro.js",
                    "/nunito.ttf",
                    "/icono.png",
                    "/favicon-azul.svg");

    private static final Map<String, String> PAGINA = new HashMap<String, String>();

    static {
        PAGINA.put("index.html", "text/html; charset=utf-8");
        PAGINA.put("app.css", "text/css; charset=utf-8");
        PAGINA.put("cifrado.js", "text/javascript; charset=utf-8");
        PAGINA.put("textos.js", "text/javascript; charset=utf-8");
        PAGINA.put("caras.js", "text/javascript; charset=utf-8");
        PAGINA.put("personajes.js", "text/javascript; charset=utf-8");
        PAGINA.put("informe.js", "text/javascript; charset=utf-8");
        PAGINA.put("configuracion.js", "text/javascript; charset=utf-8");
        PAGINA.put("ayuda.js", "text/javascript; charset=utf-8");
        PAGINA.put("app.js", "text/javascript; charset=utf-8");
        PAGINA.put("remoto.js", "text/javascript; charset=utf-8");
        PAGINA.put("instalar.js", "text/javascript; charset=utf-8");
        PAGINA.put("seguro.html", "text/html; charset=utf-8");
        PAGINA.put("seguro.js", "text/javascript; charset=utf-8");
        PAGINA.put("sw.js", "text/javascript; charset=utf-8");
        PAGINA.put("manifest.webmanifest", "application/manifest+json");
        PAGINA.put("portada.png", "image/png");
        for (String n : new String[] {"180", "512", "lleno"}) {
            PAGINA.put("icono-" + n + ".png", "image/png");
        }
        PAGINA.put("nunito.ttf", "font/ttf");
        PAGINA.put("icono.png", "image/png");
        for (String c : Colores.NOMBRES) PAGINA.put("favicon-" + c + ".svg", "image/svg+xml");
    }

    final Acceso acceso;
    private final Fuente fuente;
    private final ServerSocket servidor;

    /** El de https; null si no se activó. Con él, por http solo se instala el certificado. */
    private volatile ServerSocket seguro;

    private volatile byte[] raiz;

    /** Se pidió https: si no abre, no se vuelve a http sin avisar. */
    private volatile boolean soloCifrado;

    private final ThreadPoolExecutor hilos =
            new ThreadPoolExecutor(
                    4, 4, 30, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(32));

    Web(int puerto, Acceso acceso, Fuente fuente) throws IOException {
        this.acceso = acceso;
        this.fuente = fuente;
        servidor = new ServerSocket(puerto, 16);
        hilos.allowCoreThreadTimeOut(true);
        escuchar(servidor, false);
    }

    /** Desde aquí, la página y las sesiones van solo por este puerto. */
    void asegurar(ServerSocket s, byte[] raiz) {
        this.raiz = raiz;
        seguro = s;
        escuchar(s, true);
    }

    /** Para cambiarlo por otro. Mientras tanto no se atiende nada por http. */
    void soltarSeguro() {
        soloCifrado = true;
        if (seguro != null) cerrar(seguro);
    }

    boolean conSeguro() {
        ServerSocket s = seguro;
        return s != null && !s.isClosed();
    }

    int puerto() {
        return servidor.getLocalPort();
    }

    void cerrar() {
        cerrar(servidor);
        if (seguro != null) cerrar(seguro);
        hilos.shutdownNow();
    }

    static void cerrar(ServerSocket s) {
        try {
            s.close();
        } catch (IOException e) {
            /* ya estaba */
        }
    }

    boolean abierto() {
        return !servidor.isClosed();
    }

    private void escuchar(final ServerSocket s, final boolean cifrado) {
        Thread t =
                new Thread(cifrado ? "web-https" : "web") {
                    @Override
                    public void run() {
                        aceptar(s, cifrado);
                    }
                };
        t.setDaemon(true);
        t.start();
    }

    private void aceptar(ServerSocket s, final boolean cifrado) {
        while (!s.isClosed()) {
            try {
                final Socket c = s.accept();
                try {
                    hilos.execute(
                            new Runnable() {
                                @Override
                                public void run() {
                                    visita(c, cifrado);
                                }
                            });
                } catch (RejectedExecutionException e) {
                    c.close();
                }
            } catch (IOException e) {
                /* cerrado o visita cortada */
            }
        }
    }

    /** La red de casa: direcciones privadas, la propia del TV y las de enlace local de IPv6. */
    static boolean deCasa(InetAddress d) {
        return d.isSiteLocalAddress() || d.isLoopbackAddress() || d.isLinkLocalAddress();
    }

    private void visita(Socket c, boolean cifrado) {
        try {
            if (!deCasa(c.getInetAddress())) return;
            c.setSoTimeout(3000);
            Peticion q = Peticion.leer(c.getInputStream(), c.getInetAddress().getHostAddress());
            if (q != null) q.cifrado = cifrado;
            Respuesta r;
            // El cuerpo grande de un archivo solo se lee si quien lo manda ya entró.
            if (q != null && !q.leerCuerpo(c.getInputStream(), traeArchivo(q))) q = null;
            try {
                r = q == null ? Respuesta.error(400, "peticion") : responder(q);
            } catch (Exception e) {
                Registro.error("control web", e);
                r = Respuesta.error(500, "interno");
            }
            enviar(c.getOutputStream(), r);
        } catch (IOException e) {
            /* la visita se fue */
        } finally {
            try {
                c.close();
            } catch (IOException e) {
                /* ya estaba */
            }
        }
    }

    private boolean traeArchivo(Peticion q) {
        return (q.ruta.equals("/api/importar") || q.ruta.equals("/api/importar-configuracion"))
                && "1".equals(q.cabecera("x-tvtimer"))
                && acceso.valida(q.sesion(), fuente.reloj());
    }

    private Respuesta responder(Peticion q) throws Exception {
        // Una página ajena podría apuntar su propio nombre a la dirección del TV y leerlo desde el
        // navegador de casa. Entrando por el número o por el nombre de este TV, no.
        if (!q.porNumero() && !q.porNombre(fuente.nombreRed()))
            return Respuesta.error(421, "direccion");
        boolean escribe = q.metodo.equals("POST");
        if (!escribe && !q.metodo.equals("GET")) return Respuesta.error(405, "metodo");
        if ((soloCifrado || seguro != null) && !q.cifrado) return soloInstalar(escribe, q.ruta);
        if (q.ruta.equals("/api/hola")) {
            Respuesta r = Respuesta.json(200, "{}");
            r.ajena = true;
            return r;
        }
        if (!q.ruta.startsWith("/api/")) return pagina(escribe, q.ruta);
        // Otra página no puede mandar esta cabecera sin permiso del TV, que nunca lo da.
        if (escribe && (!"1".equals(q.cabecera("x-tvtimer")) || !q.mismoOrigen())) {
            return Respuesta.error(403, "origen");
        }
        long t = fuente.reloj();
        String ruta = q.ruta.substring(5), sesion = q.sesion();
        boolean dentro = acceso.valida(sesion, t);
        if (!escribe && ruta.equals("sesion")) return presentar(dentro);
        if (escribe && ruta.equals("reto")) {
            return Respuesta.json(
                    200,
                    "{\"reto\":\""
                            + acceso.reto(t)
                            + "\",\"sal\":\""
                            + acceso.sal()
                            + "\",\"vueltas\":"
                            + Acceso.VUELTAS
                            + "}");
        }
        if (escribe && (ruta.equals("entrar") || ruta.equals("crear"))) return entrar(q, ruta, t);
        if (escribe && ruta.equals("usar-pase")) {
            String s = acceso.usarPase(q.campo("pase"), t);
            return s == null ? Respuesta.error(403, "pase") : conSesion(s, q.cifrado);
        }
        if (!dentro) return Respuesta.error(401, "sesion");
        if (escribe && ruta.equals("pase")) {
            return Respuesta.json(200, "{\"pase\":\"" + acceso.pase(t) + "\"}");
        }
        if (escribe && ruta.equals("cambiar-pin")) {
            int espera = acceso.espera(q.ip, t);
            if (espera > 0) return espera(espera);
            String p =
                    acceso.pinNuevo(q.ip, q.campo("reto"), q.campo("tapado"), q.campo("prueba"), t);
            Registro.nota("control web: cambiar el PIN" + (p == null ? " fallido" : ""));
            if (p != null) {
                fuente.ponerPin(p);
                return Respuesta.json(200, "{}");
            }
            espera = acceso.espera(q.ip, t);
            return espera > 0 ? espera(espera) : Respuesta.error(403, "clave");
        }
        if (escribe && ruta.equals("salir")) {
            acceso.cerrar(sesion);
            return conCookie(Respuesta.json(200, "{}"), "", 0, q.cifrado);
        }
        if (escribe && ruta.equals("salir-todas")) {
            acceso.cerrarTodas();
            return conCookie(Respuesta.json(200, "{}"), "", 0, q.cifrado);
        }
        Respuesta r = fuente.atender(escribe, ruta, q.consulta, q.cuerpo);
        return r == null ? Respuesta.error(404, "ruta") : r;
    }

    /** Lo que puede saber quien aún no entra. */
    private Respuesta presentar(boolean dentro) {
        return Respuesta.json(
                200,
                "{\"dentro\":"
                        + dentro
                        + ",\"creada\":"
                        + acceso.configurado()
                        + ",\"idioma\":\""
                        + fuente.idioma()
                        + "\",\"nombre\":\""
                        + fuente.nombreTv()
                        + "\",\"color\":\""
                        + fuente.color()
                        + "\",\"usuario\":\""
                        + fuente.usuario()
                        + "\",\"red\":\""
                        + fuente.nombreRed()
                        + ".local\"}");
    }

    /**
     * Con https activado, por http solo queda la página que instala el certificado y salta a la
     * segura. Ni la contraseña ni la sesión pasan por aquí.
     */
    private Respuesta soloInstalar(boolean escribe, String ruta) throws IOException {
        if (escribe) return Respuesta.error(403, "https");
        if (ruta.equals("/api/sesion")) return presentar(false);
        if (ruta.equals("/tv-timer.crt") && raiz != null) {
            Respuesta r = new Respuesta(200, "application/x-x509-ca-cert", raiz);
            r.archivo = "tv-timer.crt";
            return r;
        }
        if (ruta.startsWith("/api/")) return Respuesta.error(403, "https");
        Respuesta r = pagina(false, INSTALAR.contains(ruta) ? ruta : "/seguro.html");
        r.busca = true;
        return r;
    }

    private Respuesta entrar(Peticion q, String ruta, long t) {
        int espera = acceso.espera(q.ip, t);
        if (espera > 0) return espera(espera);
        String s;
        if (ruta.equals("entrar")) {
            if (!acceso.configurado()) return Respuesta.error(409, "sin_clave");
            s = acceso.entrar(q.ip, q.campo("reto"), q.campo("prueba"), t);
        } else {
            if (!acceso.hayCodigo(t)) return Respuesta.error(409, "sin_codigo");
            s =
                    acceso.crear(
                            q.ip,
                            q.campo("reto"),
                            q.campo("sal"),
                            q.campo("tapada"),
                            q.campo("prueba"),
                            t);
        }
        Registro.nota("control web: " + ruta + (s == null ? " fallido" : " correcto"));
        if (s != null) return conSesion(s, q.cifrado);
        espera = acceso.espera(q.ip, t);
        return espera > 0
                ? espera(espera)
                : Respuesta.error(403, ruta.equals("entrar") ? "clave" : "codigo");
    }

    private static Respuesta espera(int segundos) {
        return Respuesta.json(429, "{\"error\":\"espera\",\"segundos\":" + segundos + "}");
    }

    private static Respuesta conSesion(String s, boolean cifrado) {
        return conCookie(Respuesta.json(200, "{}"), s, (int) (Acceso.DURA_SESION / 1000), cifrado);
    }

    private static Respuesta conCookie(Respuesta r, String valor, int dura, boolean cifrado) {
        r.cookie =
                (cifrado ? COOKIE_SEGURA : COOKIE)
                        + "="
                        + valor
                        + "; Path=/; Max-Age="
                        + dura
                        + "; HttpOnly; SameSite=Strict"
                        + (cifrado ? "; Secure" : "");
        return r;
    }

    private Respuesta pagina(boolean escribe, String ruta) throws IOException {
        String n = ruta.equals("/") ? "index.html" : ruta.substring(1), tipo = PAGINA.get(n);
        if (escribe || tipo == null) return Respuesta.error(404, "ruta");
        InputStream i = fuente.abrir(n);
        if (i == null) return Respuesta.error(404, "ruta");
        try {
            return new Respuesta(200, tipo, todo(i));
        } finally {
            i.close();
        }
    }

    static byte[] todo(InputStream i) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        byte[] b = new byte[8192];
        for (int n; (n = i.read(b)) > 0; ) o.write(b, 0, n);
        return o.toByteArray();
    }

    private static void enviar(OutputStream o, Respuesta r) throws IOException {
        StringBuilder c = new StringBuilder("HTTP/1.1 ").append(r.codigo).append(" .\r\n");
        c.append("Content-Type: ").append(r.tipo).append("\r\n");
        c.append("Content-Length: ").append(r.datos.length).append("\r\n");
        c.append("Content-Security-Policy: default-src 'none'; script-src 'self'; style-src")
                .append(
                        " 'self'; img-src 'self' blob:; font-src 'self'; connect-src 'self'"
                                + (r.busca ? " https:;" : ";")
                                + " manifest-src 'self'; worker-src 'self';"
                                + " form-action")
                .append(" 'none'; base-uri 'none'; frame-ancestors 'none'\r\n");
        c.append("X-Content-Type-Options: nosniff\r\nX-Frame-Options: DENY\r\n");
        c.append("Referrer-Policy: no-referrer\r\nCross-Origin-Resource-Policy: ");
        c.append(r.ajena ? "cross-origin\r\n" : "same-origin\r\n");
        c.append("Cache-Control: ")
                .append(r.guardable ? "private, max-age=86400" : "no-store")
                .append("\r\n");
        if (r.archivo != null) {
            c.append("Content-Disposition: attachment; filename=\"").append(r.archivo);
            c.append("\"\r\n");
        }
        if (r.cookie != null) c.append("Set-Cookie: ").append(r.cookie).append("\r\n");
        c.append("Connection: close\r\n\r\n");
        o.write(c.toString().getBytes(StandardCharsets.UTF_8));
        o.write(r.datos);
        o.flush();
    }

    /** Lo que pide el navegador. */
    static final class Peticion {
        String metodo, ruta, consulta = "", cuerpo = "", ip;
        boolean cifrado;
        private final Map<String, String> cabeceras = new HashMap<String, String>();

        static Peticion leer(InputStream i, String ip) throws IOException {
            long fin = System.nanoTime() + PLAZO * 1000000;
            ByteArrayOutputStream b = new ByteArrayOutputStream();
            // Las cabeceras terminan en una línea vacía: \r\n\r\n.
            for (int x, iguales = 0; iguales < 4; ) {
                if (b.size() >= MAX_CABECERA || System.nanoTime() > fin) return null;
                if ((x = i.read()) < 0) return null;
                b.write(x);
                iguales = x == (iguales % 2 == 0 ? '\r' : '\n') ? iguales + 1 : x == '\r' ? 1 : 0;
            }
            String[] l = new String(b.toByteArray(), StandardCharsets.ISO_8859_1).split("\r\n");
            if (l.length == 0) return null;
            String[] p = l[0].split(" ");
            if (p.length != 3 || !p[1].startsWith("/")) return null;
            Peticion q = new Peticion();
            q.ip = ip;
            q.metodo = p[0];
            int s = p[1].indexOf('?');
            q.ruta = s < 0 ? p[1] : p[1].substring(0, s);
            if (s >= 0) q.consulta = p[1].substring(s + 1);
            for (int n = 1; n < l.length; n++) {
                int d = l[n].indexOf(':');
                if (d > 0) {
                    q.cabeceras.put(
                            l[n].substring(0, d).toLowerCase(Locale.ROOT),
                            l[n].substring(d + 1).trim());
                }
            }
            return q;
        }

        /** Falso si es demasiado grande, tarda demasiado o llega cortado. */
        boolean leerCuerpo(InputStream i, boolean archivo) throws IOException {
            String largo = cabecera("content-length");
            if (largo == null) return true;
            int max = archivo ? MAX_ARCHIVO : MAX_CUERPO;
            if (!largo.matches("\\d{1,8}") || Integer.parseInt(largo) > max) return false;
            long fin = System.nanoTime() + (archivo ? PLAZO_ARCHIVO : PLAZO) * 1000000;
            byte[] c = new byte[Integer.parseInt(largo)];
            for (int n = 0, k; n < c.length; n += k) {
                if (System.nanoTime() > fin || (k = i.read(c, n, c.length - n)) < 0) return false;
            }
            cuerpo = new String(c, StandardCharsets.UTF_8);
            return true;
        }

        String cabecera(String n) {
            return cabeceras.get(n);
        }

        /** El navegador escribió un número de IP o localhost, no un nombre. */
        boolean porNumero() {
            String h = cabecera("host");
            return h != null
                    && h.matches(
                            "(\\d{1,3}(\\.\\d{1,3}){3}|\\[[0-9a-fA-F:.]+\\]|localhost)(:\\d+)?");
        }

        boolean porNombre(String nombre) {
            String h = cabecera("host");
            return h != null && NombreRed.esPropio(h, nombre);
        }

        /** Los navegadores mandan Origin en cada escritura; otros programas pueden no hacerlo. */
        boolean mismoOrigen() {
            String o = cabecera("origin");
            return o == null
                    || o.equals("http://" + cabecera("host"))
                    || o.equals("https://" + cabecera("host"));
        }

        String sesion() {
            return cookie(cifrado ? COOKIE_SEGURA : COOKIE);
        }

        String cookie(String n) {
            String c = cabecera("cookie");
            if (c == null) return null;
            for (String x : c.split(";")) {
                if (x.trim().startsWith(n + "=")) return x.trim().substring(n.length() + 1);
            }
            return null;
        }

        /** Valor hexadecimal de un JSON plano; al entrar no hace falta más. */
        String campo(String n) {
            Matcher m =
                    Pattern.compile("\"" + n + "\"\\s*:\\s*\"([0-9a-f]{0,128})\"").matcher(cuerpo);
            return m.find() ? m.group(1) : "";
        }

        static String parametro(String consulta, String n) {
            for (String x : consulta.split("&")) {
                if (x.startsWith(n + "=")) return x.substring(n.length() + 1);
            }
            return "";
        }
    }
}
