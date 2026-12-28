package io.github.samueldedios.tvtimer;

/**
 * Usa el mismo Cliente.java de la app: url dispositivo clave cuerpo [desfase]. Imprime el código
 * HTTP.
 */
public class Envio {
    public static void main(String[] a) throws Exception {
        long t = System.currentTimeMillis() / 1000 + (a.length > 4 ? Long.parseLong(a[4]) : 0);
        System.out.println(
                Cliente.enviar(
                        a[0],
                        a[1],
                        new javax.crypto.spec.SecretKeySpec(a[2].getBytes("UTF-8"), "HmacSHA256"),
                        a[3].getBytes("UTF-8"),
                        t));
    }
}
