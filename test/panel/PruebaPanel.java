// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.os.Handler;
import android.os.SystemClock;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import org.json.JSONObject;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.concurrent.TimeUnit;

/**
 * Vincula y envía contra un servidor de mentira que comprueba cada firma. Con PANEL=dirección usa
 * uno real: muestra el código y espera a que alguien lo escriba en la página.
 */
final class PruebaPanel {
    private static int hechas;

    static void ok(boolean c, String que) {
        hechas++;
        if (!c) throw new AssertionError(que);
    }

    /** Lo mínimo de TV Timer Server. */
    static final class Servidor {
        final HttpServer h;
        PublicKey clave;
        long ultimo, reloj;
        String estado = "esperando", fallo;
        int codigo = 200, estados, conHora, esquema;
        JSONObject recibido;

        Servidor() throws IOException {
            h = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
            h.createContext("/", this::atender);
            h.start();
        }

        String donde() {
            return "127.0.0.1:" + h.getAddress().getPort();
        }

        private void atender(HttpExchange x) throws IOException {
            byte[] b = x.getRequestBody().readAllBytes();
            String r;
            int c = 200;
            try {
                String ruta = x.getRequestURI().getPath();
                if (ruta.equals("/v1/vinculos")) {
                    JSONObject j = new JSONObject(new String(b, StandardCharsets.UTF_8));
                    byte[] k = Base64.getDecoder().decode(j.getString("clave"));
                    clave = KeyFactory.getInstance("EC").generatePublic(new X509EncodedKeySpec(k));
                    ultimo = 0;
                    if (!j.getString("modelo").equals("TV de prueba")) fallo = "modelo";
                    r =
                            "{'id':'tv-1','codigo':'ABCD-EFGH','vence_s':600,"
                                + "'entrar_en':'http://panel','qr':'http://panel/agregar#ABCDEFGH'}";
                } else if ((c = firma(x, ruta, b)) != 200) {
                    r = "{'error':'hora','hora_ms':" + (System.currentTimeMillis() + reloj) + "}";
                } else if (codigo != 200) {
                    c = codigo;
                    r = "{'error':'prueba'}";
                } else if (ruta.endsWith("consultar")) {
                    r =
                            "{'estado':'"
                                    + estado
                                    + "','familia':'Rojas','correo':'a@b.pe','numero':47,'nombre':'Sala'}";
                } else if (ruta.endsWith("confirmar")) {
                    if (new JSONObject(new String(b)).getInt("numero") != 47) fallo = "número";
                    r = "{'tv':'tv-1'}";
                } else {
                    recibido = new JSONObject(new String(b, StandardCharsets.UTF_8));
                    estados++;
                    r = "{'ok':true,'nombre':'Sala grande'";
                    r += (esquema > 0 ? ",'esquema':" + esquema : "") + "}";
                    // Uno de antes no acepta lo que no conoce.
                    if (esquema == 0 && recibido.has("tramos")) {
                        c = 422;
                        r = "{'error':'formato'}";
                    }
                }
            } catch (Exception e) {
                fallo = e.toString();
                r = "{}";
                c = 500;
            }
            byte[] s = r.replace('\'', '"').getBytes(StandardCharsets.UTF_8);
            x.sendResponseHeaders(c, s.length);
            x.getResponseBody().write(s);
            x.close();
        }

        private int firma(HttpExchange x, String ruta, byte[] b) throws Exception {
            String id = x.getRequestHeaders().getFirst("X-TVTimer-Id");
            long ms = Long.parseLong(x.getRequestHeaders().getFirst("X-TVTimer-Hora"));
            if (Math.abs(ms - System.currentTimeMillis() - reloj) > 300000) {
                conHora++;
                return 401;
            }
            Signature s = Signature.getInstance("SHA256withECDSA");
            s.initVerify(clave);
            s.update(RedPanel.base(ruta, ms, id, b).getBytes(StandardCharsets.UTF_8));
            String f = x.getRequestHeaders().getFirst("X-TVTimer-Firma");
            if (!s.verify(Base64.getDecoder().decode(f))) fallo = "firma";
            if (ms <= ultimo) fallo = "hora repetida";
            ultimo = ms;
            return 200;
        }
    }

    /** Hace de hilo principal hasta que se cumpla la condición. */
    interface Cond {
        boolean ya();
    }

    static void hasta(String que, Cond c) throws InterruptedException {
        long fin = System.nanoTime() + TimeUnit.SECONDS.toNanos(40);
        while (!c.ya()) {
            if (System.nanoTime() > fin) throw new AssertionError("no llegó: " + que);
            Runnable r = Handler.COLA.poll(100, TimeUnit.MILLISECONDS);
            if (r != null) r.run();
        }
    }

    static Control uso() {
        Control k = new Control();
        k.reglas.usado.put("com.google.android.youtube.tv", 754321L);
        k.reglas.usado.put("com.rara", 60000L);
        k.reglas.usado.put("com.vacia", 1000L);
        k.reglas.usadoTv = 815321;
        return k;
    }

    public static void main(String[] a) {
        try {
            probar();
        } catch (Throwable e) {
            e.printStackTrace();
            System.exit(1);
        }
    }

    private static void probar() throws Exception {
        String real = System.getenv("PANEL");
        if (real != null) {
            conReal(real);
            System.exit(0);
        }
        ok(RedPanel.completar(" 192.168.1.5/ ").equals("https://192.168.1.5"), "sin protocolo");
        ok(RedPanel.completar("http://x:80/agregar/").equals("http://x:80"), "con /agregar");
        ok(
                RedPanel.validar("https://x/otra") == 3 && RedPanel.validar("") > 0,
                "direcciones malas");
        ok(RedPanel.validar("https://panel.ejemplo.com:8443") == 0, "dirección buena");
        ok(RedPanel.huella(new byte[0]).equals("E3B0 C442 98FC 1C14"), "huella en grupos");

        final Servidor s = new Servidor();
        Context c = new Context();
        final Panel p = new Panel(c, uso());
        p.evento("bloqueo", "ciclo", 0);
        ok(!c.getSharedPreferences("panel", 0).contains("eventos"), "sin vínculo no guarda nada");
        p.pedir("");
        ok(p.fase == Panel.LIBRE && p.error != null, "dirección vacía");

        p.pedir(s.donde());
        hasta("código", () -> p.fase == Panel.CODIGO);
        ok(p.codigo.equals("ABCD-EFGH") && !p.cifrado() && p.huella() == null, "código sin https");
        p.consultar();
        hasta("respuesta", () -> s.ultimo > 0);
        s.reloj = 3 * 3600000L; // el reloj del TV atrasado tres horas
        s.estado = "confirmar";
        hasta(
                "cuenta",
                () -> {
                    p.consultar();
                    return p.fase == Panel.CONFIRMAR;
                });
        ok(s.conHora == 1, "corrige la hora una sola vez");
        ok(p.numero == 47 && p.correo.equals("a@b.pe"), "número y cuenta");
        ok(!p.vinculado(), "no se vincula sin el PIN");
        p.confirmar();
        hasta("vínculo", p::vinculado);

        p.evento("extra", "manual", 15);
        p.enviar("com.rara", 0);
        hasta("envío", () -> p.estado().equals("est_ok"));
        ok(s.recibido.getJSONArray("eventos").length() == 1, "lleva el suceso");
        ok(p.nombre.equals("Sala grande"), "toma el nombre que se puso en el panel");
        for (int i = 0; i < 3; i++) {
            String n = s.recibido.getJSONArray("apps").getJSONObject(i).getString("nombre");
            ok(n.length() > 0 && !n.matches("(?s).*\\p{Cntrl}.*"), "nombre limpio: " + n);
        }

        // Otra vez encendido: sigue vinculado, con la misma clave
        final Control k = uso();
        final Panel q = new Panel(c, k);
        ok(q.vinculado() && q.nombre.equals("Sala grande"), "recuerda el vínculo");
        final int van = s.estados;
        q.enviar("", 0);
        hasta("envío", () -> s.estados > van && q.estado().equals("est_ok"));
        ok(s.recibido.getJSONArray("eventos").length() == 0, "no repite sucesos confirmados");

        s.codigo = 503;
        q.evento("bloqueo", "ciclo", 0);
        q.enviar("", 0);
        hasta("fallo", () -> q.estado().equals("est_fallo"));
        s.codigo = 200;
        final int antes = s.estados;
        q.enviar("", 0);
        Thread.sleep(300);
        ok(s.estados == antes, "tras un fallo espera");
        SystemClock.mas += 61000;
        q.enviar("", 0);
        hasta("reintento", () -> s.estados > antes && q.estado().equals("est_ok"));
        ok(s.recibido.getJSONArray("eventos").length() == 1, "el suceso esperó al servidor");

        historial(s, q, k);

        s.codigo = 410;
        q.enviar("", 0);
        hasta("desvínculo", () -> q.fase == Panel.LIBRE);
        ok(q.error.equals("pn_e_quitado"), "avisa que se quitó desde el panel");
        ok(!new Panel(c, uso()).vinculado(), "y no vuelve al encender");
        s.codigo = 200;

        // Lo que llega de un intento cancelado no cambia nada
        q.pedir("http://" + s.donde());
        q.cancelar();
        Thread.sleep(300);
        for (Runnable r; (r = Handler.COLA.poll()) != null; ) r.run();
        ok(q.fase == Panel.LIBRE, "cancelar descarta la respuesta");
        q.pedir("http://" + s.donde());
        hasta("código", () -> q.fase == Panel.CODIGO);
        SystemClock.mas += 600000;
        q.consultar();
        ok(q.fase == Panel.LIBRE && q.error.equals("pn_vencio"), "el código vence");
        s.h.stop(0);
        q.pedir("http://" + s.donde());
        hasta("sin red", () -> q.error != null);
        ok(q.error.equals("pn_e_red"), "servidor apagado: " + q.error);
        ok(s.fallo == null, "el servidor halló un error: " + s.fallo);
        System.out.println("Panel: " + hechas + " comprobaciones correctas");
        System.exit(0);
    }

    private static JSONObject envia(final Servidor s, final Panel p) throws Exception {
        final int van = s.estados;
        SystemClock.mas += 61000;
        p.enviar("", 0);
        hasta("envío", () -> s.estados > van);
        for (int i = 0; i < 3; i++) {
            Runnable r = Handler.COLA.poll(200, TimeUnit.MILLISECONDS);
            if (r != null) r.run();
        }
        return s.recibido;
    }

    /** El historial por hijo va solo a un servidor que lo entiende, y sin repetir lo ya enviado. */
    private static void historial(Servidor s, Panel p, Control k) throws Exception {
        long t = System.currentTimeMillis() - 3 * Reglas.HORA;
        k.historial.quien = "Mateo";
        long d = k.reglas.diaDe(t);
        for (int i = 0; i <= 240; i++) {
            k.historial.anotar(
                    d, t + i * 30000L, 'u', i % 2 == 0 ? "a.uno" : "a.dos", "Título", "Canal");
            k.historial.anotar(
                    d,
                    t + i * 30000L + 20000,
                    'u',
                    i % 2 == 0 ? "a.uno" : "a.dos",
                    "Título",
                    "Canal");
        }
        ok(!envia(s, p).has("tramos"), "historial: a un servidor de antes no se le manda");
        s.esquema = 2;
        ok(!envia(s, p).has("tramos"), "historial: primero el servidor dice que lo entiende");
        JSONObject j = envia(s, p);
        ok(
                j.getInt("esquema") == 2 && j.getJSONArray("tramos").length() == Reporte.MAX_TRAMOS,
                "historial: lo atrasado va por partes");
        String copia = System.getenv("GUARDAR_ENVIO");
        if (copia != null) {
            java.nio.file.Files.write(
                    java.nio.file.Paths.get(copia), j.toString().getBytes(StandardCharsets.UTF_8));
        }
        JSONObject x = j.getJSONArray("tramos").getJSONObject(0);
        ok(
                x.getString("quien").equals("Mateo")
                        && x.getString("tipo").equals("uso")
                        && !j.toString().contains("Título")
                        && j.getJSONArray("personas").getJSONObject(0).getInt("color") == 3,
                "historial: con quién vio, sin títulos ni canales");
        ok(envia(s, p).getJSONArray("tramos").length() == 41, "historial: y después, el resto");
        ok(envia(s, p).getJSONArray("tramos").length() == 0, "historial: nada se repite");
        s.esquema = 0;
        envia(s, p);
        ok(
                !envia(s, p).has("tramos"),
                "historial: si vuelve un servidor de antes, deja de mandarlo");
    }

    private static void conReal(String donde) throws Exception {
        Context c = new Context();
        final Panel p = new Panel(c, uso());
        p.pedir(donde);
        hasta("código", () -> p.fase != Panel.PIDIENDO);
        ok(p.fase == Panel.CODIGO, "sin código: " + p.error);
        System.out.println("CODIGO " + p.codigo + " QR " + p.qr + " HUELLA " + p.huella());
        hasta(
                "cuenta",
                () -> {
                    SystemClock.mas += 0;
                    p.consultar();
                    return p.fase != Panel.CODIGO;
                });
        if (p.huella() != null) {
            // Una autoridad distinta de la que se comparó no sirve, aunque sea verdadera.
            byte[] otra =
                    java.nio.file.Files.readAllBytes(
                            java.nio.file.Paths.get("/etc/ssl/certs/ISRG_Root_X1.pem"));
            boolean rechazo = false;
            try {
                RedPanel.enviar(p.direccion(), "/v1/vinculos", new byte[2], null, 0, null, otra);
            } catch (javax.net.ssl.SSLException e) {
                rechazo = true;
            }
            ok(rechazo, "acepta otro certificado");
        }
        System.out.println("NUMERO " + p.numero + " " + p.correo + " " + p.familia);
        p.confirmar();
        hasta("vínculo", p::vinculado);
        p.evento("bloqueo", "ciclo", 0);
        p.evento("extra", "manual", 15);
        p.enviar("com.google.android.youtube.tv", 0);
        hasta("envío", () -> !p.estado().equals("est_nada"));
        System.out.println("ENVIO " + p.estado());
        System.in.read();
        final Panel q = new Panel(c, uso());
        q.enviar("com.rara", 2);
        hasta("envío", () -> !q.estado().equals("est_nada"));
        System.out.println("ENVIO " + q.estado() + " " + q.nombre);
        q.desvincular();
        ok(!q.vinculado(), "desvinculado");
        Thread.sleep(1500);
        System.out.println("FIN");
    }
}
