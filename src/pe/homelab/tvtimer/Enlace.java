// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.security.keystore.KeyProperties;
import android.security.keystore.KeyProtection;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyStore;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.crypto.spec.SecretKeySpec;

/** Envío opcional de mediciones al servidor propio. Apagado por defecto. */
final class Enlace {
    private static final String ALIAS = "tvtimer-enlace";
    private static final Charset UTF8 = StandardCharsets.UTF_8;
    private static final int MAX_EVENTOS = 200;

    private final SharedPreferences prefs;
    private final Control control;
    private final String version;
    private final Handler principal = new Handler(Looper.getMainLooper());
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private boolean ocupado;
    private int fallos;
    private long proximo;
    private final Context contexto;

    /**
     * Resultado del último envío: 0 ninguno, 2xx correcto, otro código o -1 sin conexión, -2 http
     * fuera de la red local.
     */
    private int resultado;

    private String cuando = "";

    Enlace(Context c, Control k) {
        contexto = c;
        prefs = c.getSharedPreferences("enlace", Context.MODE_PRIVATE);
        control = k;
        String v = "?";
        try {
            v = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            /* queda "?" */
        }
        version = v;
    }

    boolean activo() {
        return prefs.getBoolean("activo", false);
    }

    boolean listo() {
        return prefs.getBoolean("clavePuesta", false);
    }

    String url() {
        return prefs.getString("url", "");
    }

    String dispositivo() {
        return prefs.getString("dispositivo", "");
    }

    private String t(int id, Object... v) {
        return Idioma.t(contexto, id, v);
    }

    String estado() {
        if (!activo()) return t(R.string.est_local);
        if (resultado == 0) return t(R.string.est_nada);
        if (resultado >= 200 && resultado < 300) return t(R.string.est_ok, cuando);
        return t(
                R.string.est_fallo,
                cuando,
                resultado == 401
                        ? t(R.string.est_401)
                        : resultado == -1
                                ? t(R.string.est_red)
                                : resultado == -2
                                        ? t(R.string.est_solo_local)
                                        : t(R.string.est_codigo, resultado));
    }

    void activar(boolean si) {
        prefs.edit().putBoolean("activo", si).apply();
        fallos = 0;
        proximo = 0;
        if (!si) prefs.edit().remove("eventos").apply();
    }

    String configurar(String url, String nombre, String clave) {
        int e = Cliente.validar(url);
        if (e > 0) {
            return t(
                    new int[] {R.string.url_1, R.string.url_2, R.string.url_3, R.string.url_4}
                            [e - 1]);
        }
        if (!nombre.matches("[a-z0-9_-]{1,32}")) return t(R.string.cfg_nombre);
        if (clave.length() == 0 && !listo()) return t(R.string.cfg_falta);
        if (clave.length() > 0 && clave.length() < 32) return t(R.string.cfg_corta);
        if (clave.length() > 0) guardarClave(clave);
        prefs.edit()
                .putString("url", url)
                .putString("dispositivo", nombre)
                .putBoolean("clavePuesta", true)
                .apply();
        fallos = 0;
        proximo = 0;
        return null;
    }

    void borrar() {
        prefs.edit().clear().apply();
        try {
            KeyStore k = almacen();
            k.deleteEntry(ALIAS);
        } catch (Exception e) {
            Log.w("TVTimer", "clave", e);
        }
        resultado = 0;
    }

    private static KeyStore almacen() throws Exception {
        KeyStore k = KeyStore.getInstance("AndroidKeyStore");
        k.load(null);
        return k;
    }

    /** En Android 6+ la clave queda en Keystore y no se puede volver a leer. */
    private void guardarClave(String clave) {
        SecretKeySpec s = new SecretKeySpec(clave.getBytes(UTF8), "HmacSHA256");
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                almacen()
                        .setEntry(
                                ALIAS,
                                new KeyStore.SecretKeyEntry(s),
                                new KeyProtection.Builder(KeyProperties.PURPOSE_SIGN).build());
                prefs.edit().remove("clave").apply();
                return;
            } catch (Exception e) {
                Log.w("TVTimer", "Keystore no disponible; se usa almacenamiento privado", e);
            }
        }
        prefs.edit().putString("clave", clave).apply();
    }

    private Key clave() throws Exception {
        String c = prefs.getString("clave", null);
        return c != null
                ? new SecretKeySpec(c.getBytes(UTF8), "HmacSHA256")
                : almacen().getKey(ALIAS, null);
    }

    /** Guarda un evento hasta que el servidor confirme su recepción. */
    void evento(String tipo, String motivo, int minutos) {
        if (!activo()) return;
        try {
            JSONArray v = new JSONArray(prefs.getString("eventos", "[]")), n = new JSONArray();
            for (int i = Math.max(0, v.length() - MAX_EVENTOS + 1); i < v.length(); i++) {
                n.put(v.get(i));
            }
            n.put(
                    new JSONObject()
                            .put("id", UUID.randomUUID().toString())
                            .put("t", System.currentTimeMillis() / 1000)
                            .put("tipo", tipo)
                            .put("motivo", motivo)
                            .put("minutos", minutos));
            prefs.edit().putString("eventos", n.toString()).apply();
        } catch (JSONException e) {
            Log.e("TVTimer", "evento", e);
        }
    }

    private static Object limite(int min) {
        return min < 0 ? JSONObject.NULL : (Object) (min * 60);
    }

    private JSONObject resumen(String app, int tipo, long seg) throws JSONException {
        Reglas r = control.reglas;
        long t = control.ahora();
        JSONArray apps = new JSONArray();
        HashSet<String> ps = new HashSet<String>(r.usado.keySet());
        ps.addAll(r.previo.keySet());
        ps.addAll(r.limites.keySet());
        for (String k : ps) {
            Integer z = r.pausas.get(k);
            apps.put(
                    new JSONObject()
                            .put("paquete", k)
                            .put("nombre", control.nombre(k))
                            .put("usado_s", r.vistoApp(k) / 1000)
                            .put("limite_s", limite(r.limiteApp(t, k)))
                            .put("pausas", z == null ? 0 : z));
        }
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(r.diaDe(t) * Reglas.DIA);
        return new JSONObject()
                .put("esquema", 1)
                .put("id", UUID.randomUUID().toString())
                .put("enviado", seg)
                .put("version", version)
                .put(
                        "dia",
                        String.format(
                                Locale.ROOT,
                                "%04d-%02d-%02d",
                                c.get(Calendar.YEAR),
                                c.get(Calendar.MONTH) + 1,
                                c.get(Calendar.DAY_OF_MONTH)))
                .put("app_actual", app)
                .put("bloqueo", Reglas.MOTIVOS[tipo])
                .put(
                        "tv",
                        new JSONObject()
                                .put("usado_s", r.vistoTv() / 1000)
                                .put("limite_s", limite(r.tv[r.hoy(t)])))
                .put(
                        "ciclo",
                        new JSONObject()
                                .put("activo", r.ciclo)
                                .put("usado_s", Math.max(0, r.motor.usado / 1000))
                                .put("restante_s", r.motor.restante / 1000))
                .put("apps", apps)
                .put("eventos", new JSONArray(prefs.getString("eventos", "[]")));
    }

    void enviar(String app, int tipo) {
        long e = SystemClock.elapsedRealtime();
        if (!activo() || !listo() || ocupado || e < proximo) return;
        final String url = url(), dis = dispositivo();
        final long seg = System.currentTimeMillis() / 1000;
        final byte[] cuerpo;
        final HashSet<String> ids = new HashSet<String>();
        try {
            JSONObject j = resumen(app, tipo, seg);
            JSONArray v = j.getJSONArray("eventos");
            for (int i = 0; i < v.length(); i++) ids.add(v.getJSONObject(i).getString("id"));
            cuerpo = j.toString().getBytes(UTF8);
        } catch (JSONException x) {
            Log.e("TVTimer", "resumen", x);
            return;
        }
        ocupado = true;
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        int c;
                        try {
                            c = Cliente.enviar(url, dis, clave(), cuerpo, seg);
                        } catch (Exception x) {
                            Log.w("TVTimer", "envío", x);
                            c = Cliente.SOLO_LOCAL.equals(x.getMessage()) ? -2 : -1;
                        }
                        final int codigo = c;
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        terminar(codigo, ids);
                                    }
                                });
                    }
                });
    }

    private void terminar(int codigo, HashSet<String> ids) {
        ocupado = false;
        resultado = codigo;
        cuando = new SimpleDateFormat("HH:mm", Locale.ROOT).format(new Date());
        if (codigo >= 200 && codigo < 300) {
            fallos = 0;
            try {
                JSONArray v = new JSONArray(prefs.getString("eventos", "[]")), n = new JSONArray();
                for (int i = 0; i < v.length(); i++) {
                    if (!ids.contains(v.getJSONObject(i).getString("id"))) n.put(v.get(i));
                }
                prefs.edit().putString("eventos", n.toString()).apply();
            } catch (JSONException e) {
                Log.e("TVTimer", "eventos", e);
            }
            return;
        }
        // Espera 1, 2, 4... hasta 30 minutos para no insistir contra un servidor apagado.
        proximo = SystemClock.elapsedRealtime() + Math.min(30, 1 << Math.min(5, fallos++)) * 60000L;
    }
}
