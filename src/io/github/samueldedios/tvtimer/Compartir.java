// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.IOException;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Página de solo lectura con el registro, para abrirla en el celular. Existe solo mientras se ve
 * esa pantalla, exige el código de la dirección, atiende solo a la red de casa y se cierra tras 10
 * códigos equivocados.
 */
final class Compartir {
    private final ServerSocket servidor;
    final String codigo;
    private int malos;

    /** Título, copiar, copiado, descargar, WhatsApp y correo, en el idioma de la app. */
    private final String[] textos;

    Compartir(String... textos) throws IOException {
        this.textos = textos;
        // Puerto fijo si está libre, para que la dirección sea corta.
        ServerSocket x;
        try {
            x = new ServerSocket(8090, 4);
        } catch (IOException e) {
            x = new ServerSocket(0, 4);
        }
        servidor = x;
        codigo = String.valueOf(1000 + new SecureRandom().nextInt(9000));
        Thread t =
                new Thread() {
                    @Override
                    public void run() {
                        while (!servidor.isClosed()) {
                            try {
                                atender(servidor.accept());
                            } catch (IOException e) {
                                /* cerrado o visita cortada */
                            }
                        }
                    }
                };
        t.setDaemon(true);
        t.start();
    }

    int puerto() {
        return servidor.getLocalPort();
    }

    void cerrar() {
        try {
            servidor.close();
        } catch (IOException e) {
            /* ya estaba */
        }
    }

    private void atender(Socket c) throws IOException {
        try {
            InetAddress d = c.getInetAddress();
            if (!d.isSiteLocalAddress() && !d.isLoopbackAddress()) return;
            c.setSoTimeout(3000);
            InputStream e = c.getInputStream();
            StringBuilder q = new StringBuilder();
            for (int b; q.length() < 2000 && (b = e.read()) >= 0; ) {
                q.append((char) b);
                if (q.indexOf("\r\n\r\n") >= 0) break;
            }
            String pide = q.toString();
            boolean pagina = pide.startsWith("GET /" + codigo + " "),
                    archivo = pide.startsWith("GET /" + codigo + "/txt "),
                    ok = pagina || archivo;
            byte[] b =
                    (pagina ? html() : archivo ? todo() : "404\n").getBytes(StandardCharsets.UTF_8);
            c.getOutputStream()
                    .write(
                            ("HTTP/1.1 "
                                            + (ok ? "200 OK" : "404 Not Found")
                                            + "\r\nContent-Type: text/"
                                            + (pagina ? "html" : "plain")
                                            + "; charset=utf-8\r\n"
                                            + (archivo
                                                    ? "Content-Disposition: attachment;"
                                                          + " filename=\"tv-timer-registro.txt\"\r\n"
                                                    : "")
                                            + "Content-Security-Policy: default-src 'none';"
                                            + " style-src 'unsafe-inline'; script-src"
                                            + " 'unsafe-inline'\r\n"
                                            + "Referrer-Policy: no-referrer\r\n"
                                            + "X-Content-Type-Options: nosniff\r\n"
                                            + "Cache-Control: no-store\r\n"
                                            + "Connection: close\r\n"
                                            + "Content-Length: "
                                            + b.length
                                            + "\r\n\r\n")
                                    .getBytes(StandardCharsets.UTF_8));
            c.getOutputStream().write(b);
            c.getOutputStream().flush();
            // El navegador pide solo el ícono; eso no cuenta como un código equivocado.
            if (!ok && !pide.startsWith("GET /favicon") && ++malos >= 10) cerrar();
        } finally {
            c.close();
        }
    }

    private static String todo() {
        StringBuilder r = new StringBuilder();
        for (String l : Registro.leer(3000)) r.append(l).append('\n');
        return r.toString();
    }

    /** Lo más nuevo, recortado: WhatsApp y el correo no aceptan enlaces muy largos. */
    static String resumen(int tope) {
        StringBuilder r = new StringBuilder("TV Timer\n");
        for (String l : Registro.leer(3000)) {
            if (l.contains(" sigue el bloqueo: ")) continue;
            if (r.length() + l.length() > tope) break;
            r.append(l).append('\n');
        }
        return r.toString();
    }

    private static String limpio(String s) {
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private static String enlace(String s) throws IOException {
        return URLEncoder.encode(s, "UTF-8").replace("+", "%20");
    }

    /** Los botones los pulsa la persona en su celular: el TV no manda nada por su cuenta. */
    private String html() throws IOException {
        StringBuilder r =
                new StringBuilder(
                        "<!DOCTYPE html><meta charset=utf-8><meta name=viewport"
                            + " content='width=device-width'><title>TV"
                            + " Timer</title><style>body{margin:0;padding:16px;background:#14222C;color:#F2F6F7;font:16px"
                            + " sans-serif}h1{font-size:22px;color:#FFC857;margin:0 0"
                            + " 12px}a,button{display:block;box-sizing:border-box;width:100%;margin:0"
                            + " 0 10px;padding:14px;border:0;border-radius:12px;background:#FFC857;color:#0F2230;font:600"
                            + " 17px"
                            + " sans-serif;text-align:center;text-decoration:none}pre{white-space:pre-wrap;overflow-wrap:anywhere;font:12px/1.5"
                            + " monospace;margin:16px 0"
                            + " 0}.p{color:#FF9B85}textarea{position:fixed;left:-999px}</style><h1>");
        String corto = resumen(1500);
        r.append(limpio(textos[0]))
                .append("</h1><a href='https://wa.me/?text=")
                .append(enlace(corto))
                .append("'>")
                .append(limpio(textos[4]))
                .append("</a><a href='mailto:?subject=TV%20Timer&amp;body=")
                .append(enlace(corto))
                .append("'>")
                .append(limpio(textos[5]))
                .append("</a><button id=c>")
                .append(limpio(textos[1]))
                .append("</button><a href='/")
                .append(codigo)
                .append("/txt'>")
                .append(limpio(textos[3]))
                .append("</a><pre id=r>");
        for (String l : Registro.leer(3000)) {
            r.append(Registro.esProblema(l) ? "<span class=p>" + limpio(l) + "</span>" : limpio(l))
                    .append('\n');
        }
        // El portapapeles moderno exige https; dentro de casa se usa la vía antigua.
        return r.append(
                        "</pre><textarea id=t"
                            + " readonly></textarea><script>c.onclick=function(){t.value=r.textContent;t.select();t.setSelectionRange(0,t.value.length);if(document.execCommand('copy'))c.textContent=c.dataset.k}</script>")
                .toString()
                .replace("<button id=c>", "<button id=c data-k=\"" + limpio(textos[2]) + "\">");
    }

    /** Dirección del TV en la red de casa, o null si no está conectado. */
    static String ip() {
        String[] r = red();
        return r == null ? null : r[1];
    }

    /** {interfaz, dirección} de esa red, o null. */
    static String[] red() {
        List<String[]> l = redes();
        return l.isEmpty() ? null : l.get(0);
    }

    /** Las direcciones de casa, separadas por comas: con cable y wifi a la vez son dos. */
    static String direcciones() {
        StringBuilder b = new StringBuilder();
        for (String[] r : redes()) b.append(b.length() > 0 ? "," : "").append(r[1]);
        return b.toString();
    }

    private static List<String[]> redes() {
        List<String[]> l = new ArrayList<String[]>();
        try {
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                if (n.isUp()) {
                    for (InetAddress a : Collections.list(n.getInetAddresses())) {
                        if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                            l.add(new String[] {n.getName(), a.getHostAddress()});
                        }
                    }
                }
            }
        } catch (Exception e) {
            /* sin red */
        }
        return l;
    }
}
