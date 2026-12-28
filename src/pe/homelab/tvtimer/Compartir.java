// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import java.io.IOException;
import java.io.InputStream;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;

/**
 * Página de solo lectura con el registro, para abrirla en el celular. Existe solo mientras se ve esa pantalla, exige el
 * código de la dirección, atiende solo a la red de casa y se cierra tras 10 códigos equivocados.
 */
final class Compartir {
    private final ServerSocket s;
    final String codigo;
    private int malos;

    Compartir() throws IOException {
        // Puerto fijo si está libre, para que la dirección sea corta.
        ServerSocket x;
        try { x = new ServerSocket(8090, 4); } catch (IOException e) { x = new ServerSocket(0, 4); }
        s = x;
        codigo = String.valueOf(1000 + new java.security.SecureRandom().nextInt(9000));
        Thread t = new Thread() { @Override public void run() { while (!s.isClosed()) try { atender(s.accept()); } catch (IOException e) { /* cerrado o visita cortada */ } } };
        t.setDaemon(true);
        t.start();
    }

    int puerto() { return s.getLocalPort(); }
    void cerrar() { try { s.close(); } catch (IOException e) { /* ya estaba */ } }

    private void atender(Socket c) throws IOException {
        try {
            InetAddress d = c.getInetAddress();
            if (!d.isSiteLocalAddress() && !d.isLoopbackAddress()) return;
            c.setSoTimeout(3000);
            InputStream e = c.getInputStream();
            StringBuilder q = new StringBuilder();
            for (int b; q.length() < 2000 && (b = e.read()) >= 0; ) { q.append((char) b); if (q.indexOf("\r\n\r\n") >= 0) break; }
            boolean ok = q.toString().startsWith("GET /" + codigo + " ");
            StringBuilder r = new StringBuilder();
            if (ok) for (String l : Registro.leer(3000)) r.append(l).append('\n');
            byte[] b = (ok ? r.toString() : "404\n").getBytes("UTF-8");
            c.getOutputStream().write(("HTTP/1.1 " + (ok ? "200 OK" : "404 Not Found") + "\r\nContent-Type: text/plain; charset=utf-8\r\nX-Content-Type-Options: nosniff\r\nCache-Control: no-store\r\nConnection: close\r\nContent-Length: " + b.length + "\r\n\r\n").getBytes("UTF-8"));
            c.getOutputStream().write(b);
            c.getOutputStream().flush();
            // El navegador pide solo el ícono; eso no cuenta como un código equivocado.
            if (!ok && !q.toString().startsWith("GET /favicon") && ++malos >= 10) cerrar();
        } finally { c.close(); }
    }

    /** Dirección del TV en la red de casa, o null si no está conectado. */
    static String ip() {
        try {
            for (NetworkInterface n : Collections.list(NetworkInterface.getNetworkInterfaces())) if (n.isUp())
                for (InetAddress a : Collections.list(n.getInetAddresses())) if (a instanceof Inet4Address && a.isSiteLocalAddress()) return a.getHostAddress();
        } catch (Exception e) { /* sin red */ }
        return null;
    }
}
