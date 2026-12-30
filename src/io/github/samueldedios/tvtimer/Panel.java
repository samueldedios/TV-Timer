// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.HashSet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.net.ssl.SSLException;

/**
 * Vínculo opcional con TV Timer Server. El TV pide un código, el adulto lo escribe en el panel y
 * confirma aquí con su PIN. Solo sale información: el panel no puede dar órdenes al TV.
 */
final class Panel {
    static final int LIBRE = 0, PIDIENDO = 1, CODIGO = 2, CONFIRMAR = 3, UNIENDO = 4, VINCULADO = 5;

    private static final String ALIAS = "tvtimer-panel";

    private final Context contexto;
    private final SharedPreferences prefs;
    private final Reporte reporte;
    private final Handler principal = new Handler(Looper.getMainLooper());

    /**
     * Todo lo de red va en orden por aquí: la hora de cada mensaje debe ser mayor que la anterior.
     */
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();

    int fase;

    /** Texto del último problema al vincular, o null. */
    String error;

    /** Se avisa en el hilo principal cuando algo de esto cambia. */
    Runnable alCambiar;

    // Mientras se vincula
    String codigo, entrar, qr, correo, familia, nombre;
    int numero;
    private long vence;

    /** A quién se habla y con qué nombre. No cambia por dentro, para pasarlo al hilo de red. */
    private static final class Destino {
        final String url, id;

        /** Certificado propio del servidor de la casa, o null. */
        final byte[] raiz;

        Destino(String url, String id, byte[] raiz) {
            this.url = url;
            this.id = id;
            this.raiz = raiz;
        }
    }

    private Destino destino;
    private boolean consultando;

    /** Cambia al cancelar: lo que llegue de un intento anterior se descarta. */
    private int intento;

    // Al enviar
    private boolean ocupado;
    private int fallos, resultado;
    private long proximo;
    private String cuando = "";

    // Solo los usa el hilo de red
    private long ultimo, desfase;

    private final Control control;

    Panel(Context c, Control k) {
        control = k;
        contexto = c;
        prefs = c.getSharedPreferences("panel", Context.MODE_PRIVATE);
        reporte = new Reporte(c, prefs, k);
        ultimo = prefs.getLong("ultimo", 0);
        if (prefs.contains("tv")) {
            fase = VINCULADO;
            nombre = prefs.getString("nombre", "");
            correo = prefs.getString("correo", "");
            String r = prefs.getString("raiz", null);
            destino =
                    new Destino(
                            prefs.getString("url", ""),
                            prefs.getString("tv", ""),
                            r == null ? null : Base64.decode(r, 0));
        }
    }

    private String t(int id, Object... v) {
        return Idioma.t(contexto, id, v);
    }

    boolean vinculado() {
        return fase == VINCULADO;
    }

    /** La última dirección usada, para no escribirla otra vez con el control. */
    String direccion() {
        return prefs.getString("url", "");
    }

    /** Huella del certificado propio del servidor; null si lo respalda una autoridad conocida. */
    String huella() {
        try {
            return destino.raiz == null ? null : RedPanel.huella(destino.raiz);
        } catch (GeneralSecurityException e) {
            return null;
        }
    }

    boolean cifrado() {
        return destino.url.startsWith("https:");
    }

    long queda() {
        return Math.max(0, vence - SystemClock.elapsedRealtime());
    }

    /** La hora del último intento. */
    String cuando() {
        return cuando;
    }

    /** El servidor no acepta el día: el reloj del TV está muy lejos del suyo. */
    private static final int MALA_FECHA = -2;

    static final int SIN = 0, ESPERA = 1, ENVIA = 2, FALLA = 3;

    /** Cómo va el envío: no hay servidor, aún no responde, llegó el último o falló. */
    int salud() {
        if (fase != VINCULADO) return SIN;
        return resultado == 0 ? ESPERA : resultado == 200 ? ENVIA : FALLA;
    }

    String estado() {
        if (resultado == 0) return t(R.string.est_nada);
        if (resultado == 200) return t(R.string.est_ok, cuando);
        return t(
                R.string.est_fallo,
                cuando,
                resultado == -1
                        ? t(R.string.est_red)
                        : resultado == 403
                                ? t(R.string.pn_suspendida)
                                : resultado == MALA_FECHA
                                        ? t(R.string.pn_fecha)
                                        : t(R.string.est_codigo, resultado));
    }

    // ---- Vincular ----

    void pedir(String escrita) {
        final String s = RedPanel.completar(escrita);
        int e = RedPanel.validar(s);
        if (e > 0) {
            fallo(
                    new int[] {R.string.url_1, R.string.url_2, R.string.url_3, R.string.url_4}
                            [e - 1]);
            return;
        }
        final boolean conHttp = !escrita.contains("://");
        final int este = ++intento;
        error = null;
        fase = PIDIENDO;
        cambio();
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        pedirCodigo(este, s, conHttp);
                    }
                });
    }

    private void pedirCodigo(final int este, String s, boolean conHttp) {
        int mal;
        try {
            byte[] cuerpo =
                    new JSONObject()
                            .put("clave", Base64.encodeToString(nuevaClave(), Base64.NO_WRAP))
                            .put("modelo", Reporte.limpio(Build.MODEL, "Android TV", 80))
                            .put("version", reporte.version)
                            .toString()
                            .getBytes(StandardCharsets.UTF_8);
            byte[] propia = null;
            RedPanel.Respuesta r = null;
            try {
                r = pedirA(s, cuerpo, null);
            } catch (IOException x) {
                // Un servidor de la casa suele tener un certificado creado por él mismo.
                if (x instanceof SSLException) propia = raiz(s);
                if (propia != null) {
                    r = pedirA(s, cuerpo, propia);
                } else if (conHttp && Cliente.local(new URL(s))) {
                    // O no tiene https. Solo se prueba si no se escribió el protocolo.
                    s = s.replaceFirst("https:", "http:");
                    r = sinCifrar(s, cuerpo);
                }
                if (r == null) throw x;
            }
            if (r.codigo == 200) {
                final JSONObject j = new JSONObject(r.texto());
                final String donde = s;
                final byte[] cert = propia;
                j.getString("id");
                j.getString("codigo");
                j.getString("entrar_en");
                j.getString("qr");
                principal.post(
                        new Runnable() {
                            @Override
                            public void run() {
                                if (este == intento) conCodigo(j, donde, cert);
                            }
                        });
                return;
            }
            mal =
                    r.codigo == 429
                            ? R.string.pn_e_espera
                            : r.codigo >= 500
                                    ? R.string.pn_e_servidor
                                    : r.codigo >= 300 && r.codigo < 400
                                            ? R.string.pn_e_https
                                            : R.string.pn_e_no;
        } catch (SSLException x) {
            Log.w("TVTimer", "panel", x);
            mal = R.string.pn_e_cert;
        } catch (IOException x) {
            Log.w("TVTimer", "panel", x);
            mal =
                    Cliente.SOLO_LOCAL.equals(x.getMessage())
                            ? R.string.est_solo_local
                            : R.string.pn_e_red;
        } catch (JSONException x) {
            mal = R.string.pn_e_no;
        } catch (Exception x) {
            Log.w("TVTimer", "panel", x);
            mal = R.string.pn_e_clave;
        }
        falloDe(este, mal);
    }

    /** null si no hay o no se entiende: entonces vale el primer error, que dice la causa. */
    private static byte[] raiz(String s) {
        try {
            return RedPanel.traerRaiz(s);
        } catch (IOException | GeneralSecurityException x) {
            return null;
        }
    }

    private static RedPanel.Respuesta sinCifrar(String s, byte[] cuerpo)
            throws GeneralSecurityException {
        try {
            RedPanel.Respuesta r = pedirA(s, cuerpo, null);
            return r.codigo >= 300 && r.codigo < 400 ? null : r;
        } catch (IOException x) {
            return null;
        }
    }

    private static RedPanel.Respuesta pedirA(String s, byte[] cuerpo, byte[] raiz)
            throws IOException, GeneralSecurityException {
        return RedPanel.enviar(s, "/v1/vinculos", cuerpo, null, 0, null, raiz);
    }

    private void conCodigo(JSONObject j, String donde, byte[] cert) {
        destino = new Destino(donde, j.optString("id"), cert);
        codigo = j.optString("codigo");
        entrar = j.optString("entrar_en");
        qr = j.optString("qr");
        vence = SystemClock.elapsedRealtime() + j.optLong("vence_s", 600) * 1000;
        prefs.edit().putString("url", donde).apply();
        fase = CODIGO;
        cambio();
    }

    /** La pantalla lo llama cada tres segundos mientras muestra el código. */
    void consultar() {
        if (fase != CODIGO || consultando) return;
        if (queda() == 0) {
            fallo(R.string.pn_vencio);
            return;
        }
        consultando = true;
        final int este = intento;
        final Destino d = destino;
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        JSONObject j = null;
                        int c = -1;
                        try {
                            RedPanel.Respuesta r = firmado(d, "/v1/vinculos/consultar", "{}");
                            c = r.codigo;
                            if (c == 200) j = new JSONObject(r.texto());
                        } catch (Exception x) {
                            c = -1;
                            Log.w("TVTimer", "panel", x);
                        }
                        final JSONObject o = j;
                        final int codigo = c;
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        consultando = false;
                                        if (este == intento) consultado(codigo, o);
                                    }
                                });
                    }
                });
    }

    private void consultado(int c, JSONObject j) {
        if (c == 410) {
            fallo(R.string.pn_vencio);
        } else if (j != null && j.optString("estado").equals("confirmar")) {
            correo = j.optString("correo");
            familia = j.optString("familia");
            nombre = j.optString("nombre");
            numero = j.optInt("numero");
            fase = CONFIRMAR;
            cambio();
        }
        // Con otra respuesta, o sin red, se pregunta otra vez hasta que venza.
    }

    /** Solo después de comprobar el PIN. */
    void confirmar() {
        if (fase != CONFIRMAR) return;
        final int este = intento, n = numero;
        final Destino d = destino;
        error = null;
        fase = UNIENDO;
        cambio();
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        int c = -1;
                        String motivo = "", tv = null;
                        try {
                            RedPanel.Respuesta r =
                                    firmado(d, "/v1/vinculos/confirmar", "{\"numero\":" + n + "}");
                            c = r.codigo;
                            JSONObject j = new JSONObject(r.texto());
                            motivo = j.optString("error");
                            if (c == 200) tv = j.getString("tv");
                        } catch (Exception x) {
                            c = -1;
                            Log.w("TVTimer", "panel", x);
                        }
                        final String nuevo = tv, porque = motivo;
                        final int codigo = c;
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        if (este != intento) return;
                                        if (nuevo != null) {
                                            unido(nuevo);
                                        } else if (codigo < 0) {
                                            // Sin red: se puede intentar otra vez con el mismo
                                            // código.
                                            error = t(R.string.pn_e_red);
                                            fase = CONFIRMAR;
                                            cambio();
                                        } else {
                                            fallo(
                                                    codigo == 410
                                                            ? R.string.pn_vencio
                                                            : porque.equals("demasiados")
                                                                    ? R.string.pn_e_max
                                                                    : R.string.pn_e_cuenta);
                                        }
                                    }
                                });
                    }
                });
    }

    private void unido(String tv) {
        destino = new Destino(destino.url, tv, destino.raiz);
        fase = VINCULADO;
        error = null;
        fallos = 0;
        proximo = 0;
        resultado = 0;
        reporte.olvidar();
        SharedPreferences.Editor e =
                prefs.edit()
                        .putString("tv", tv)
                        .putString("nombre", nombre)
                        .putString("correo", correo);
        if (destino.raiz == null) {
            e.remove("raiz");
        } else {
            e.putString("raiz", Base64.encodeToString(destino.raiz, Base64.NO_WRAP));
        }
        e.apply();
        Registro.nota("vinculado con el panel");
        cambio();
    }

    void cancelar() {
        intento++;
        fase = LIBRE;
        error = null;
        cambio();
    }

    /** Avisa al panel y olvida el vínculo aunque no haya red. */
    void desvincular() {
        if (fase != VINCULADO) return;
        final Destino d = destino;
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            firmado(d, "/v1/tv/desvincular", "{}");
                        } catch (Exception x) {
                            Log.w("TVTimer", "panel", x);
                        }
                        borrarClave();
                    }
                });
        soltar();
        error = null;
        cambio();
    }

    private void soltar() {
        intento++;
        fase = LIBRE;
        resultado = 0;
        prefs.edit()
                .remove("tv")
                .remove("raiz")
                .remove("nombre")
                .remove("correo")
                .remove("eventos")
                .remove("esquema")
                .remove("historial")
                .apply();
        Registro.nota("ya no está vinculado con el panel");
    }

    private void falloDe(final int este, final int texto) {
        principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        if (este == intento) fallo(texto);
                    }
                });
    }

    private void fallo(int texto) {
        intento++;
        fase = LIBRE;
        error = t(texto);
        cambio();
    }

    private void cambio() {
        if (alCambiar != null) alCambiar.run();
    }

    // ---- Enviar ----

    void evento(String tipo, String motivo, int minutos) {
        if (fase == VINCULADO) reporte.evento(tipo, motivo, minutos);
    }

    /** A pedido: sin esperar el turno que dejó un fallo. */
    void enviarYa() {
        proximo = 0;
        enviar("", 0);
    }

    void enviar(String app, int tipo) {
        if (fase != VINCULADO || ocupado || SystemClock.elapsedRealtime() < proximo) return;
        final String cuerpo;
        final HashSet<String> ids;
        final boolean conHistorial = prefs.getInt("esquema", 1) >= 2;
        long llega = 0;
        try {
            JSONObject j = reporte.resumen(app, tipo, control.ahora() / 1000);
            ids = Reporte.ids(j);
            if (conHistorial) llega = reporte.historial(j, prefs.getLong("historial", 0));
            cuerpo = j.toString();
        } catch (JSONException x) {
            Log.e("TVTimer", "resumen", x);
            return;
        }
        ocupado = true;
        final Destino d = destino;
        final int este = intento;
        final long hasta = llega;
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        int c = -1, e = 1;
                        String n = "";
                        try {
                            RedPanel.Respuesta r = firmado(d, "/v1/tv/estado", cuerpo);
                            c = r.codigo;
                            if (c == 200) {
                                JSONObject j = new JSONObject(r.texto());
                                n = j.optString("nombre");
                                // Un servidor de antes de la 1.3 no lo dice, y rechazaría el resto.
                                e = j.optInt("esquema", 1);
                            }
                            if (c == 422
                                    && new JSONObject(r.texto()).optString("error").equals("dia")) {
                                c = MALA_FECHA;
                            }
                        } catch (Exception x) {
                            c = -1;
                            Log.w("TVTimer", "panel", x);
                        }
                        final int codigo = c;
                        final String llamado = n;
                        final int esquema = e;
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        ocupado = false;
                                        if (este != intento) return;
                                        historial(codigo, esquema, conHistorial, hasta);
                                        enviado(codigo, llamado, ids);
                                    }
                                });
                    }
                });
    }

    /** Anota hasta dónde tiene el historial el servidor, y si lo sigue aceptando. */
    private void historial(int codigo, int esquema, boolean iba, long hasta) {
        if (codigo == 200) {
            SharedPreferences.Editor e = prefs.edit().putInt("esquema", esquema);
            if (iba) e.putLong("historial", hasta);
            e.apply();
        } else if (codigo == 422 && iba) {
            // Se volvió a una versión anterior del servidor: el próximo envío va sin historial.
            prefs.edit().remove("esquema").apply();
        }
    }

    private void enviado(int codigo, String llamado, HashSet<String> ids) {
        resultado = codigo;
        cuando = control.horaTexto(control.ahora());
        if (codigo == 200) {
            fallos = 0;
            reporte.confirmar(ids);
            // En el panel se le puede cambiar el nombre.
            if (llamado.length() > 0 && !llamado.equals(nombre)) {
                nombre = llamado;
                prefs.edit().putString("nombre", nombre).apply();
            }
        } else if (codigo == 410) {
            soltar();
            fallo(R.string.pn_e_quitado);
        } else {
            // 1, 2, 4... hasta 30 minutos, para no insistir contra un servidor apagado.
            proximo =
                    SystemClock.elapsedRealtime()
                            + Math.min(30, 1 << Math.min(5, fallos++)) * 60000L;
        }
        if (fase == VINCULADO) cambio();
    }

    // ---- Firma: solo desde el hilo de red ----

    private RedPanel.Respuesta firmado(Destino d, String ruta, String texto)
            throws IOException, GeneralSecurityException {
        byte[] cuerpo = texto.getBytes(StandardCharsets.UTF_8);
        RedPanel.Respuesta r = mandar(d, ruta, cuerpo);
        if (r.codigo != 401) return r;
        // El reloj del TV puede estar mal: el servidor dice su hora y se intenta una vez más.
        try {
            JSONObject j = new JSONObject(r.texto());
            if (!j.optString("error").equals("hora")) return r;
            desfase = j.getLong("hora_ms") - System.currentTimeMillis();
        } catch (JSONException e) {
            return r;
        }
        return mandar(d, ruta, cuerpo);
    }

    private RedPanel.Respuesta mandar(Destino d, String ruta, byte[] cuerpo)
            throws IOException, GeneralSecurityException {
        long ms = Math.max(ultimo + 1, System.currentTimeMillis() + desfase);
        String firma =
                Base64.encodeToString(
                        RedPanel.firmar(clave(), RedPanel.base(ruta, ms, d.id, cuerpo)),
                        Base64.NO_WRAP);
        RedPanel.Respuesta r;
        try {
            r = RedPanel.enviar(d.url, ruta, cuerpo, d.id, ms, firma, d.raiz);
        } catch (SSLException x) {
            // El servidor pudo pasar de su certificado propio a uno de una autoridad conocida.
            if (d.raiz == null) throw x;
            r = RedPanel.enviar(d.url, ruta, cuerpo, d.id, ms, firma, null);
        }
        if (r.codigo != 401) {
            ultimo = ms;
            prefs.edit().putLong("ultimo", ms).apply();
        }
        return r;
    }

    /**
     * Crea la clave y devuelve la parte pública. La privada queda en el almacén de Android, de
     * donde no se puede sacar; en los TV donde ese almacén falla, en las preferencias privadas de
     * la app.
     */
    private byte[] nuevaClave() throws GeneralSecurityException {
        borrarClave();
        ultimo = 0;
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                KeyPairGenerator g =
                        KeyPairGenerator.getInstance(
                                KeyProperties.KEY_ALGORITHM_EC, "AndroidKeyStore");
                g.initialize(
                        new KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_SIGN)
                                .setAlgorithmParameterSpec(new ECGenParameterSpec("secp256r1"))
                                .setDigests(KeyProperties.DIGEST_SHA256)
                                .build());
                KeyPair k = g.generateKeyPair();
                RedPanel.firmar(clave(), "prueba");
                return k.getPublic().getEncoded();
            } catch (Exception e) {
                Log.w("TVTimer", "Keystore no disponible; se usa almacenamiento privado", e);
            }
        }
        KeyPairGenerator g = KeyPairGenerator.getInstance("EC");
        g.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair k = g.generateKeyPair();
        prefs.edit()
                .putString(
                        "clave", Base64.encodeToString(k.getPrivate().getEncoded(), Base64.NO_WRAP))
                .apply();
        return k.getPublic().getEncoded();
    }

    private PrivateKey clave() throws GeneralSecurityException {
        String c = prefs.getString("clave", null);
        if (c != null) {
            return KeyFactory.getInstance("EC")
                    .generatePrivate(new PKCS8EncodedKeySpec(Base64.decode(c, 0)));
        }
        try {
            PrivateKey k = (PrivateKey) almacen().getKey(ALIAS, null);
            if (k == null) throw new GeneralSecurityException("sin clave");
            return k;
        } catch (IOException e) {
            throw new GeneralSecurityException(e);
        }
    }

    private static KeyStore almacen() throws GeneralSecurityException, IOException {
        KeyStore k = KeyStore.getInstance("AndroidKeyStore");
        k.load(null);
        return k;
    }

    private void borrarClave() {
        prefs.edit().remove("clave").remove("ultimo").apply();
        try {
            almacen().deleteEntry(ALIAS);
        } catch (Exception e) {
            Log.w("TVTimer", "clave", e);
        }
    }
}
