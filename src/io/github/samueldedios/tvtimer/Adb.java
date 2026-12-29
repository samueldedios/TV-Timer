// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * Cliente mínimo de la depuración de Android, solo hacia este mismo TV (127.0.0.1). Sirve para
 * darse los permisos que el TV no muestra, sin PC. Exige que un adulto active la depuración y
 * acepte el aviso que muestra Android.
 */
final class Adb implements Ayudante.Consola {
    static final class SinConexion extends IOException {
        SinConexion(String s) {
            super(s);
        }

        SinConexion(String s, Throwable causa) {
            super(s, causa);
        }
    }

    static final class SinPermiso extends IOException {
        SinPermiso(String s) {
            super(s);
        }

        SinPermiso(String s, Throwable causa) {
            super(s, causa);
        }
    }

    private static final int CNXN = 0x4e584e43,
            AUTH = 0x48545541,
            OPEN = 0x4e45504f,
            OKAY = 0x59414b4f,
            WRTE = 0x45545257,
            CLSE = 0x45534c43,
            STLS = 0x534c5453;
    private static final int LARGO = 256, MAX = 256 * 1024;
    private static final byte[] SHA1 = {
        0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14
    };

    private final BigInteger modulo, exponente;
    private final Socket socket = new Socket();
    private DataInputStream entrada;
    private OutputStream salida;
    private int cmd, arg0, arg1, canal;

    /** Cuánto acepta el TV en un solo mensaje; lo dice al conectar. */
    private int tope = 4096;

    private byte[] datos;

    /** n y d: clave RSA de 2048 bits con exponente 65537. */
    Adb(BigInteger n, BigInteger d) {
        this.modulo = n;
        this.exponente = d;
    }

    /** Recibe los trozos de una respuesta según llegan. */
    interface Destino {
        void recibir(byte[] b);
    }

    /**
     * Espera hasta esperaMs a que un adulto acepte el aviso en el TV. Con 0 no muestra el aviso:
     * falla si el permiso no estaba dado.
     */
    void conectar(int puerto, int esperaMs) throws IOException {
        try {
            socket.connect(new InetSocketAddress("127.0.0.1", puerto), 2000);
        } catch (IOException x) {
            throw new SinConexion("puerto " + puerto + " cerrado", x);
        }
        socket.setSoTimeout(5000);
        entrada = new DataInputStream(socket.getInputStream());
        salida = socket.getOutputStream();
        enviar(CNXN, 0x01000000, MAX, "host::tvtimer\0".getBytes(StandardCharsets.UTF_8));
        boolean firmado = false, pedido = false;
        while (true) {
            try {
                leer();
            } catch (SocketTimeoutException x) {
                if (pedido) throw new SinPermiso("no se aceptó el aviso", x);
                throw new SinConexion("no responde", x);
            } catch (EOFException x) {
                if (pedido) throw new SinPermiso("el TV rechazó el aviso", x);
                throw new SinConexion("se cerró", x);
            }
            if (cmd == CNXN) {
                tope = Math.max(1024, Math.min(MAX, arg1));
                socket.setSoTimeout(15000);
                return;
            }
            if (cmd == STLS) throw new SinConexion("solo admite depuración inalámbrica");
            if (cmd != AUTH || arg0 != 1) continue;
            if (!firmado) {
                firmado = true;
                enviar(AUTH, 2, 0, firma(datos));
            } else if (!pedido && esperaMs > 0) {
                pedido = true;
                socket.setSoTimeout(esperaMs);
                enviar(AUTH, 3, 0, publica());
            } else {
                throw new SinPermiso("clave no aceptada");
            }
        }
    }

    @Override
    public String orden(String c) throws IOException {
        final ByteArrayOutputStream r = new ByteArrayOutputStream();
        flujo(
                "shell:" + c,
                new Destino() {
                    @Override
                    public void recibir(byte[] b) {
                        if (r.size() < 65536) r.write(b, 0, b.length);
                    }
                });
        return r.toString("UTF-8").trim();
    }

    /** Abre un servicio de adb y entrega su salida hasta que termina. */
    void flujo(String servicio, Destino destino) throws IOException {
        int mio = ++canal, suyo = 0;
        enviar(OPEN, mio, 0, (servicio + "\0").getBytes(StandardCharsets.UTF_8));
        while (true) {
            leer();
            if (arg1 != mio) continue;
            if (cmd == OKAY) {
                suyo = arg0;
            } else if (cmd == WRTE) {
                suyo = arg0;
                destino.recibir(datos);
                enviar(OKAY, mio, suyo, new byte[0]);
            } else if (cmd == CLSE) {
                enviar(CLSE, mio, suyo, new byte[0]);
                return;
            }
        }
    }

    /** Escribe en la entrada de un servicio, como "exec:cat > archivo". */
    void subir(String servicio, byte[] b) throws IOException {
        int mio = ++canal;
        enviar(OPEN, mio, 0, (servicio + "\0").getBytes(StandardCharsets.UTF_8));
        int suyo = aceptado(mio);
        for (int i = 0; i < b.length; i += tope) {
            enviar(WRTE, mio, suyo, Arrays.copyOfRange(b, i, Math.min(b.length, i + tope)));
            aceptado(mio);
        }
        enviar(CLSE, mio, suyo, new byte[0]);
    }

    /** Espera a que el TV reciba lo último y devuelve su número de canal. */
    private int aceptado(int mio) throws IOException {
        while (true) {
            leer();
            if (arg1 != mio) continue;
            if (cmd == OKAY) return arg0;
            if (cmd == CLSE) throw new IOException("el TV cerró el envío");
            if (cmd == WRTE) enviar(OKAY, mio, arg0, new byte[0]);
        }
    }

    void cerrar() {
        try {
            socket.close();
        } catch (IOException x) {
            /* ya estaba cerrado */
        }
    }

    private void enviar(int c, int x, int y, byte[] b) throws IOException {
        int suma = 0;
        for (byte q : b) suma += q & 255;
        ByteBuffer m = ByteBuffer.allocate(24 + b.length).order(ByteOrder.LITTLE_ENDIAN);
        m.putInt(c).putInt(x).putInt(y).putInt(b.length).putInt(suma).putInt(~c).put(b);
        salida.write(m.array());
        salida.flush();
    }

    private void leer() throws IOException {
        byte[] h = new byte[24];
        entrada.readFully(h);
        ByteBuffer m = ByteBuffer.wrap(h).order(ByteOrder.LITTLE_ENDIAN);
        cmd = m.getInt();
        arg0 = m.getInt();
        arg1 = m.getInt();
        int l = m.getInt();
        m.getInt();
        if (m.getInt() != ~cmd || l < 0 || l > 1 << 20) {
            throw new SinConexion("respuesta no válida");
        }
        datos = new byte[l];
        entrada.readFully(datos);
    }

    /** Firma PKCS#1 v1.5: Android envía 20 bytes que se tratan como un resumen SHA-1. */
    byte[] firma(byte[] reto) {
        byte[] m = new byte[LARGO];
        Arrays.fill(m, (byte) 0xff);
        m[0] = 0;
        m[1] = 1;
        int i = LARGO - reto.length - SHA1.length;
        m[i - 1] = 0;
        System.arraycopy(SHA1, 0, m, i, SHA1.length);
        System.arraycopy(reto, 0, m, LARGO - reto.length, reto.length);
        return fijo(new BigInteger(1, m).modPow(exponente, modulo));
    }

    private static byte[] fijo(BigInteger x) {
        byte[] b = x.toByteArray(), r = new byte[LARGO];
        int k = Math.min(b.length, LARGO);
        System.arraycopy(b, b.length - k, r, LARGO - k, k);
        return r;
    }

    /** Clave pública en el formato propio de Android: palabras de 32 bits, de menor a mayor. */
    byte[] publica() throws IOException {
        BigInteger r32 = BigInteger.ONE.shiftLeft(32);
        ByteBuffer b = ByteBuffer.allocate(12 + 2 * LARGO).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(LARGO / 4).putInt(r32.subtract(modulo.modInverse(r32)).intValue());
        for (BigInteger x :
                new BigInteger[] {modulo, BigInteger.ONE.shiftLeft(LARGO * 16).mod(modulo)}) {
            byte[] f = fijo(x);
            for (int i = LARGO - 1; i >= 0; i--) b.put(f[i]);
        }
        b.putInt(65537);
        return (base64(b.array()) + " TV-Timer\0").getBytes(StandardCharsets.UTF_8);
    }

    /** Base64 no está en las pruebas y java.util.Base64 exige Android 8. */
    static String base64(byte[] b) {
        String t = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < b.length; i += 3) {
            int v =
                    (b[i] & 255) << 16
                            | (i + 1 < b.length ? (b[i + 1] & 255) << 8 : 0)
                            | (i + 2 < b.length ? b[i + 2] & 255 : 0);
            s.append(t.charAt(v >> 18))
                    .append(t.charAt(v >> 12 & 63))
                    .append(i + 1 < b.length ? t.charAt(v >> 6 & 63) : '=')
                    .append(i + 2 < b.length ? t.charAt(v & 63) : '=');
        }
        return s.toString();
    }
}
