package io.github.samueldedios.tvtimer;

import java.math.BigInteger;
import java.security.*;
import java.security.interfaces.*;

/**
 * Uso: PruebaAdb puerto. La clave se guarda en la carpeta actual, para probar también una segunda
 * conexión.
 */
public class PruebaAdb {
    public static void main(String[] a) throws Exception {
        java.io.File f = new java.io.File(a[1]);
        BigInteger n, d;
        if (f.exists()) {
            try (java.util.Scanner s = new java.util.Scanner(f)) {
                n = s.nextBigInteger();
                d = s.nextBigInteger();
            }
        } else {
            KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
            g.initialize(2048);
            KeyPair k = g.generateKeyPair();
            n = ((RSAPublicKey) k.getPublic()).getModulus();
            d = ((RSAPrivateKey) k.getPrivate()).getPrivateExponent();
            try (java.io.PrintWriter w = new java.io.PrintWriter(f)) {
                w.println(n);
                w.println(d);
            }
        }
        Adb c = new Adb(n, d);
        if (a.length > 2) {
            // Como PantallaAdb: sin mostrar el aviso si falta el permiso.
            try {
                c.conectar(Integer.parseInt(a[0]), 0);
                final int[] total = new int[1];
                c.flujo(
                        "exec:screencap",
                        new Adb.Destino() {
                            public void recibir(byte[] b) {
                                total[0] += b.length;
                            }
                        });
                System.out.println("imagen " + total[0]);
            } catch (java.io.IOException e) {
                System.out.println(e.getClass().getSimpleName());
            }
            return;
        }
        try {
            c.conectar(Integer.parseInt(a[0]), 6000);
            System.out.println(c.orden("appops get x"));
            System.out.println(c.orden("largo").length());
            c.cerrar();
        } catch (java.io.IOException e) {
            System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
        }
    }
}
