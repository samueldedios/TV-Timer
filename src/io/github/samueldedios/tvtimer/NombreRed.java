// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Locale;

/**
 * El nombre fijo del TV en la red de casa: responde a quien pregunta por "tv-sala.local" con la
 * dirección de ahora (mDNS, RFC 6762), así que la página se abre igual aunque el router cambie la
 * IP. Solo publica ese nombre y esa dirección. Sin dependencias de Android.
 */
final class NombreRed {
    static final String INICIAL = "TV Timer";
    static final int LARGO = 30;

    private static final int PUERTO = 5353, A = 1, AAAA = 28, NSEC = 47, TODO = 255;
    private static final int DURA = 120, MAX_NUMERO = 9;
    private static final long PAUSA = 100;

    private final String base;
    private final InetAddress ip;
    private final InetSocketAddress grupo;
    private volatile MulticastSocket enchufe;
    private volatile String nombre;
    private volatile boolean cerrado;
    private volatile String fallo = "";
    private int numero = 1;
    private long ultima;

    NombreRed(String base, InetAddress ip) throws IOException {
        this.base = nombre = base;
        this.ip = ip;
        grupo =
                new InetSocketAddress(
                        InetAddress.getByAddress(new byte[] {(byte) 224, 0, 0, (byte) 251}),
                        PUERTO);
        Thread t =
                new Thread("nombre") {
                    @Override
                    public void run() {
                        atender();
                    }
                };
        t.setDaemon(true);
        t.start();
    }

    /** Lo que escribió la persona, sin nada que no sea letra, número o separador. */
    static String limpiar(String s, String inicial) {
        String r = s.replaceAll("[^\\p{L}\\p{N} @_.-]", "").replaceAll("\\s+", " ").trim();
        r = r.length() > LARGO ? r.substring(0, LARGO).trim() : r;
        return r.length() == 0 ? inicial : r;
    }

    /** "TV Niños" pasa a "tv-ninos". */
    static String enRed(String s) {
        String r =
                Normalizer.normalize(s, Normalizer.Form.NFD)
                        .toLowerCase(Locale.ROOT)
                        .replaceAll("\\p{M}+", "")
                        .replaceAll("[^a-z0-9]+", "-")
                        .replaceAll("^-+|-+$", "");
        return r.length() == 0 || r.matches("[0-9-]+") ? ("tv-" + r).replaceAll("-$", "") : r;
    }

    /**
     * La dirección escrita es la de este TV. Nadie en internet puede registrar estos finales, así
     * que una página ajena no puede usarlos para llegar aquí. Los dos últimos sirven a quien crea
     * el nombre en su router.
     */
    static boolean esPropio(String host, String nombre) {
        String h = host.toLowerCase(Locale.ROOT).replaceAll(":\\d+$", "").replaceAll("\\.$", "");
        return h.equals(nombre)
                || h.equals(nombre + ".local")
                || h.equals(nombre + ".lan")
                || h.equals(nombre + ".home.arpa");
    }

    /** El nombre en uso; lleva un número si otro equipo ya tenía el mismo. */
    String nombre() {
        return nombre;
    }

    boolean vale(String base, String ip) {
        return !cerrado && this.base.equals(base) && this.ip.getHostAddress().equals(ip);
    }

    /** Vacío si todo va bien. */
    String fallo() {
        return fallo;
    }

    void cerrar() {
        cerrado = true;
        MulticastSocket s = enchufe;
        if (s != null) s.close();
    }

    private void atender() {
        try {
            MulticastSocket s = enchufe = new MulticastSocket((SocketAddress) null);
            // El propio Android también escucha en este puerto.
            s.setReuseAddress(true);
            s.bind(new InetSocketAddress(PUERTO));
            NetworkInterface n = NetworkInterface.getByInetAddress(ip);
            if (n == null) throw new IOException("la red cambió");
            s.setNetworkInterface(n);
            s.setTimeToLive(255);
            s.joinGroup(grupo, n);
            elegir(s);
            escuchar(s);
        } catch (IOException e) {
            if (!cerrado) fallo = String.valueOf(e);
        } catch (RuntimeException e) {
            fallo = String.valueOf(e);
        } finally {
            cerrar();
        }
    }

    /** Pregunta tres veces si alguien usa ya el nombre; si es así, prueba con el siguiente. */
    private void elegir(MulticastSocket s) throws IOException {
        byte[] b = new byte[1500];
        while (!cerrado) {
            boolean libre = true;
            String prueba = numero == 1 ? base : base + "-" + numero;
            byte[] q = pregunta(prueba);
            for (int i = 0; i < 3 && libre; i++) {
                s.send(new DatagramPacket(q, q.length, grupo));
                long fin = System.nanoTime() + 250000000L;
                for (long falta; libre && (falta = (fin - System.nanoTime()) / 1000000) > 0; ) {
                    DatagramPacket p = recibir(s, b, (int) falta);
                    if (p != null) libre = ajeno(b, p.getLength(), prueba) == null;
                }
            }
            if (libre || numero >= MAX_NUMERO) {
                nombre = prueba;
                byte[] r = respuesta(prueba, ip.getAddress(), 0, null, false);
                s.send(new DatagramPacket(r, r.length, grupo));
                return;
            }
            numero++;
        }
    }

    private void escuchar(MulticastSocket s) throws IOException {
        byte[] b = new byte[1500];
        while (!cerrado) {
            DatagramPacket p = recibir(s, b, 0);
            if (p == null || !Web.deCasa(p.getAddress())) continue;
            // Dos TV encendidos a la vez con el mismo nombre: cede el de la dirección menor.
            byte[] otro = ajeno(b, p.getLength(), nombre);
            if (otro != null && menor(ip.getAddress(), otro) && numero < MAX_NUMERO) {
                numero++;
                elegir(s);
                continue;
            }
            boolean directo = p.getPort() != PUERTO;
            byte[] r = responder(b, p.getLength(), nombre, ip.getAddress(), directo);
            long t = System.nanoTime() / 1000000;
            // Una ráfaga de preguntas iguales se contesta una vez: la respuesta llega a todos.
            if (r == null || (!directo && t - ultima < PAUSA)) continue;
            if (!directo) ultima = t;
            try {
                s.send(new DatagramPacket(r, r.length, directo ? p.getSocketAddress() : grupo));
            } catch (IOException e) {
                /* quien preguntó ya no está; si la red cayó, falla la próxima lectura */
            }
        }
    }

    private static DatagramPacket recibir(MulticastSocket s, byte[] b, int espera)
            throws IOException {
        s.setSoTimeout(espera);
        DatagramPacket p = new DatagramPacket(b, b.length);
        try {
            s.receive(p);
            return p;
        } catch (SocketTimeoutException e) {
            return null;
        }
    }

    static boolean menor(byte[] a, byte[] b) {
        for (int i = 0; i < a.length && i < b.length; i++) {
            if (a[i] != b[i]) return (a[i] & 255) < (b[i] & 255);
        }
        return false;
    }

    /** Hay algún equipo que dice tener este nombre con otra dirección: la devuelve, o null. */
    private byte[] ajeno(byte[] b, int n, String nombre) {
        byte[] d = direccion(b, n, nombre);
        return d == null || Arrays.equals(d, ip.getAddress()) ? null : d;
    }

    // ---- Paquetes DNS ----

    static byte[] pregunta(String nombre) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        cabecera(o, 0, 0, 1, 0, 0);
        nombrar(o, nombre);
        dos(o, TODO);
        dos(o, 1);
        return o.toByteArray();
    }

    /** La respuesta si preguntan por este nombre, o null. directo: contesta solo a quien pidió. */
    static byte[] responder(byte[] b, int n, String nombre, byte[] ip, boolean directo) {
        try {
            if (n < 12 || (b[2] & 0xF8) != 0) return null;
            int[] i = {12};
            for (int k = leer(b, n, 4); k > 0; k--) {
                int ini = i[0];
                boolean mio = leerNombre(b, n, i).equals(nombre + ".local");
                int tipo = leer(b, n, i[0]), clase = leer(b, n, i[0] + 2) & 0x7FFF;
                i[0] += 4;
                if (!mio || (clase != 1 && clase != TODO)) continue;
                if (tipo != A && tipo != AAAA && tipo != TODO) continue;
                if (!directo) return respuesta(nombre, ip, tipo, null, false);
                // Un programa que pregunta como a un DNS común espera su número y su pregunta.
                byte[] q = null;
                if (leer(b, n, 4) == 1 && ini == 12) q = Arrays.copyOfRange(b, 0, i[0]);
                return respuesta(nombre, ip, tipo, q, true);
            }
        } catch (IndexOutOfBoundsException e) {
            /* paquete cortado o mal hecho */
        }
        return null;
    }

    /**
     * Siempre lleva la dirección y el aviso de que no hay IPv6: sin él, algunos equipos esperan
     * varios segundos por esa respuesta.
     */
    private static byte[] respuesta(
            String nombre, byte[] ip, int tipo, byte[] pedido, boolean directo) {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        int numero = pedido == null ? 0 : (pedido[0] & 255) << 8 | pedido[1] & 255;
        cabecera(o, numero, 0x8400, pedido == null ? 0 : 1, 1, 1);
        if (pedido != null) o.write(pedido, 12, pedido.length - 12);
        int clase = directo ? 1 : 0x8001, dura = directo ? 10 : DURA;
        for (int i = 0; i < 2; i++) {
            boolean v4 = (i == 0) != (tipo == AAAA);
            nombrar(o, nombre);
            dos(o, v4 ? A : NSEC);
            dos(o, clase);
            dos(o, 0);
            dos(o, dura);
            if (v4) {
                dos(o, 4);
                o.write(ip, 0, 4);
            } else {
                ByteArrayOutputStream x = new ByteArrayOutputStream();
                nombrar(x, nombre);
                // Mapa de tipos: solo existe el 1, la dirección IPv4.
                x.write(0);
                x.write(1);
                x.write(0x40);
                dos(o, x.size());
                o.write(x.toByteArray(), 0, x.size());
            }
        }
        return o.toByteArray();
    }

    /** La dirección IPv4 que un paquete de respuesta da a este nombre, o null. */
    static byte[] direccion(byte[] b, int n, String nombre) {
        try {
            if (n < 12 || (b[2] & 0x80) == 0) return null;
            int[] i = {12};
            for (int k = leer(b, n, 4); k > 0; k--) {
                leerNombre(b, n, i);
                i[0] += 4;
            }
            for (int k = leer(b, n, 6) + leer(b, n, 8) + leer(b, n, 10); k > 0; k--) {
                boolean mio = leerNombre(b, n, i).equals(nombre + ".local");
                int tipo = leer(b, n, i[0]), largo = leer(b, n, i[0] + 8), d = i[0] + 10;
                // Con duración cero, el otro equipo está dejando el nombre.
                boolean vive = leer(b, n, i[0] + 4) + leer(b, n, i[0] + 6) > 0;
                i[0] = d + largo;
                if (i[0] > n) return null;
                if (mio && vive && tipo == A && largo == 4) return Arrays.copyOfRange(b, d, d + 4);
            }
        } catch (IndexOutOfBoundsException e) {
            /* paquete cortado o mal hecho */
        }
        return null;
    }

    private static int leer(byte[] b, int n, int i) {
        if (i + 2 > n) throw new IndexOutOfBoundsException();
        return (b[i] & 255) << 8 | b[i + 1] & 255;
    }

    /** Lee un nombre desde i[0] y lo deja justo después. Los saltos solo pueden ir hacia atrás. */
    private static String leerNombre(byte[] b, int n, int[] i) {
        StringBuilder r = new StringBuilder();
        int p = i[0], tope = p, fin = -1;
        while (true) {
            if (p >= n) throw new IndexOutOfBoundsException();
            int l = b[p] & 255;
            if (l == 0) break;
            if (l >= 0xC0) {
                int q = leer(b, n, p) & 0x3FFF;
                if (fin < 0) fin = p + 2;
                if (q >= tope) throw new IndexOutOfBoundsException();
                p = tope = q;
                continue;
            }
            if (l > 63 || p + 1 + l > n || r.length() > 255) throw new IndexOutOfBoundsException();
            if (r.length() > 0) r.append('.');
            r.append(new String(b, p + 1, l, StandardCharsets.UTF_8));
            p += 1 + l;
        }
        i[0] = fin < 0 ? p + 1 : fin;
        return r.toString().toLowerCase(Locale.ROOT);
    }

    private static void cabecera(
            ByteArrayOutputStream o, int numero, int tipo, int preguntas, int datos, int mas) {
        for (int x : new int[] {numero, tipo, preguntas, datos, 0, mas}) dos(o, x);
    }

    private static void nombrar(ByteArrayOutputStream o, String nombre) {
        for (String x : new String[] {nombre, "local"}) {
            byte[] b = x.getBytes(StandardCharsets.US_ASCII);
            o.write(b.length);
            o.write(b, 0, b.length);
        }
        o.write(0);
    }

    private static void dos(ByteArrayOutputStream o, int x) {
        o.write(x >> 8);
        o.write(x);
    }
}
