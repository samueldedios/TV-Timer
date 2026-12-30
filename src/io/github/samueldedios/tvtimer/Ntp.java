// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.security.SecureRandom;

/**
 * Pide la hora a un servidor público con SNTP (RFC 4330). No lleva firma, así que la respuesta solo
 * vale si repite el número al azar que se envió. Sin dependencias de Android.
 */
final class Ntp {
    /**
     * Los que se usan si nadie elige otro: el segundo, si el primero no responde. El proyecto NTP
     * Pool pide no usar sus nombres por defecto en una app.
     */
    static final String[] PUBLICOS = {"time.cloudflare.com", "time.google.com"};

    static final int PUERTO = 123, ESPERA = 4000;

    /** De 1900, donde empieza NTP, a 1970; y lo que dura una era, que da la vuelta en 2036. */
    private static final long A_1970 = 2208988800L, ERA = 1L << 32;

    /** El 1 de enero de 2026: ninguna hora verdadera es anterior a esta versión. */
    static final long MINIMA = 1767225600000L;

    private Ntp() {}

    /** Un nombre o una IP, sin puerto ni espacios. */
    static boolean valido(String s) {
        return s.length() <= 100
                && s.matches("[A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?(\\.[A-Za-z0-9-]+)*");
    }

    /**
     * Lo que hay que sumar a un contador que no salta, en nanosegundos desde cualquier inicio, para
     * tener la hora: {hora en milisegundos, contador en ese instante}.
     */
    static long[] pedir(String servidor, int puerto) throws IOException {
        byte[] b = new byte[48], azar = new byte[8];
        // Versión 4, modo cliente. En el lugar de nuestra hora va el número al azar.
        b[0] = 0x23;
        new SecureRandom().nextBytes(azar);
        System.arraycopy(azar, 0, b, 40, 8);
        DatagramSocket s = new DatagramSocket();
        try {
            s.setSoTimeout(ESPERA);
            // Conectado, solo recibe lo que venga de ese servidor.
            s.connect(InetAddress.getByName(servidor), puerto);
            long sale = System.nanoTime();
            s.send(new DatagramPacket(b, b.length));
            DatagramPacket r = new DatagramPacket(new byte[128], 128);
            s.receive(r);
            long llega = System.nanoTime();
            if (r.getLength() < 48) throw new IOException("NTP: respuesta corta");
            long hora = leer(r.getData(), azar), viaje = (llega - sale) / 1000000;
            return new long[] {hora + viaje / 2, llega};
        } finally {
            s.close();
        }
    }

    /** La hora de la respuesta, en milisegundos desde 1970. */
    static long leer(byte[] r, byte[] azar) throws IOException {
        int aviso = r[0] >> 6 & 3, modo = r[0] & 7, estrato = r[1] & 255;
        if (modo != 4 || aviso == 3 || estrato < 1 || estrato > 15) {
            throw new IOException("NTP: el servidor no tiene la hora");
        }
        for (int i = 0; i < 8; i++) {
            if (r[24 + i] != azar[i]) throw new IOException("NTP: respuesta ajena");
        }
        long seg = entero(r, 40), parte = entero(r, 44);
        if (seg < A_1970) seg += ERA;
        long t = (seg - A_1970) * 1000 + (parte * 1000 >> 32);
        if (t < MINIMA) throw new IOException("NTP: hora imposible");
        return t;
    }

    private static long entero(byte[] b, int i) {
        return (b[i] & 255L) << 24
                | (b[i + 1] & 255L) << 16
                | (b[i + 2] & 255L) << 8
                | (b[i + 3] & 255L);
    }
}
