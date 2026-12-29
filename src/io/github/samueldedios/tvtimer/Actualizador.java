// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Busca versiones nuevas de TV Timer en su repositorio y, cuando un adulto lo pide, baja el APK y
 * se lo da al instalador de Android. Se comprueba la huella del archivo; Android exige además que
 * tenga la misma firma que la app instalada. Todo se llama desde el hilo principal.
 */
final class Actualizador {
    static final int NADA = 0,
            BUSCANDO = 1,
            HAY = 2,
            BAJANDO = 3,
            INSTALANDO = 4,
            CONFIRMAR = 5,
            AL_DIA = 6;

    /** Los nombres de los estados en la página, en el mismo orden. */
    static final String[] ESTADOS = {
        "nada", "buscando", "hay", "bajando", "instalando", "confirmar", "al_dia"
    };

    private static final long CADA = 12 * 3600000L, REINTENTO = 3600000L, AL_INICIO = 90000L;

    private static Actualizador unico;

    static Actualizador de(Context c) {
        if (unico == null) unico = new Actualizador(c.getApplicationContext());
        return unico;
    }

    private final Context contexto;
    private final SharedPreferences prefs;
    private final Handler principal = new Handler(Looper.getMainLooper());
    private final boolean puede;
    private int instalada;

    /** elapsedRealtime de la próxima consulta automática. */
    private long proxima = SystemClock.elapsedRealtime() + AL_INICIO;

    int estado;
    Version nueva;

    /** De 0 a 100, mientras baja. */
    int avance;

    /** Vacía, o "red", "archivo", "cancelada", "instalar". */
    String falla = "";

    /** La pantalla de Android para aceptar la instalación, cuando la pide. */
    Intent confirmar;

    /** Se avisa en cada cambio, para redibujar la pantalla. */
    Runnable alCambiar;

    private Actualizador(Context c) {
        contexto = c;
        prefs = c.getSharedPreferences("tvtimer", Context.MODE_PRIVATE);
        boolean permiso = false;
        try {
            PackageInfo p =
                    c.getPackageManager()
                            .getPackageInfo(c.getPackageName(), PackageManager.GET_PERMISSIONS);
            instalada = p.versionCode;
            permiso =
                    p.requestedPermissions != null
                            && Arrays.asList(p.requestedPermissions)
                                    .contains("android.permission.REQUEST_INSTALL_PACKAGES");
        } catch (PackageManager.NameNotFoundException e) {
            Registro.error("actualizador", e);
        }
        puede = permiso;
        // Lo que se encontró antes de reiniciar sigue valiendo, si no se instaló ya.
        String s = prefs.getString("anuncio", "");
        if (puede && s.length() > 0) anotar(s);
    }

    /** Falso en la edición de F-Droid, que se actualiza desde su propia tienda. */
    boolean puede() {
        return puede;
    }

    boolean avisa() {
        return puede && prefs.getBoolean("buscaVersion", true);
    }

    void avisar(boolean si) {
        prefs.edit().putBoolean("buscaVersion", si).apply();
        cambio();
    }

    /** Hay una versión nueva y todavía no se está instalando. */
    boolean hay() {
        return nueva != null;
    }

    private boolean ocupado() {
        return estado == BUSCANDO || estado == BAJANDO || estado == INSTALANDO;
    }

    /** Lo llama el servicio cada segundo; consulta dos veces al día. */
    void revisar() {
        long e = SystemClock.elapsedRealtime();
        if (e < proxima || !avisa() || ocupado()) return;
        long pasado = System.currentTimeMillis() - prefs.getLong("anuncioVisto", 0);
        if (pasado >= 0 && pasado < CADA) {
            proxima = e + CADA - pasado;
            return;
        }
        buscar();
    }

    void buscar() {
        if (!puede || ocupado()) return;
        poner(BUSCANDO, "");
        proxima = SystemClock.elapsedRealtime() + REINTENTO;
        new Thread("version") {
            @Override
            public void run() {
                String s = null;
                try {
                    s = Pronostico.pedir(Version.ANUNCIO);
                } catch (IOException | RuntimeException e) {
                    Registro.problema("versión nueva: " + e);
                }
                final String x = s;
                principal.post(
                        new Runnable() {
                            @Override
                            public void run() {
                                leido(x);
                            }
                        });
            }
        }.start();
    }

    private void leido(String s) {
        if (s == null || !anotar(s)) {
            poner(nueva == null ? NADA : HAY, "red");
            return;
        }
        proxima = SystemClock.elapsedRealtime() + CADA;
        prefs.edit()
                .putString("anuncio", nueva == null ? "" : s)
                .putLong("anuncioVisto", System.currentTimeMillis())
                .apply();
        if (nueva != null) Registro.nota("hay una versión nueva: " + nueva.nombre);
        cambio();
    }

    private boolean anotar(String s) {
        try {
            nueva = Version.leer(s, instalada, Build.VERSION.SDK_INT, Permisos.completa(contexto));
            estado = nueva == null ? AL_DIA : HAY;
            falla = "";
            return true;
        } catch (JSONException e) {
            Registro.problema("versión nueva: el anuncio no se entiende");
            return false;
        }
    }

    /** Baja e instala. Falso si no hay nada nuevo o ya está en eso. */
    boolean actualizar() {
        if (nueva == null || ocupado()) return false;
        // Ya está bajada: falta que un adulto la acepte en el TV.
        if (estado == CONFIRMAR && confirmar != null) {
            cambio();
            return true;
        }
        final Version v = nueva;
        avance = avisado = 0;
        poner(BAJANDO, "");
        Registro.nota("actualizar a la " + v.nombre);
        new Thread("actualizar") {
            @Override
            public void run() {
                String mal = "";
                try {
                    preparar(v);
                } catch (Distinto e) {
                    mal = "archivo";
                    Registro.problema("actualizar: el archivo no es el anunciado");
                } catch (IOException e) {
                    mal = "red";
                    Registro.error("actualizar", e);
                } catch (NoSuchAlgorithmException | RuntimeException e) {
                    mal = "instalar";
                    Registro.error("actualizar", e);
                }
                final String m = mal;
                if (m.length() == 0) return;
                principal.post(
                        new Runnable() {
                            @Override
                            public void run() {
                                poner(HAY, m);
                            }
                        });
            }
        }.start();
        return true;
    }

    private static final class Distinto extends IOException {}

    /** Escribe el APK directo en el instalador, sin dejar copias en el TV. */
    private void preparar(Version v) throws IOException, NoSuchAlgorithmException {
        PackageInstaller i = contexto.getPackageManager().getPackageInstaller();
        for (PackageInstaller.SessionInfo s : i.getMySessions()) i.abandonSession(s.getSessionId());
        PackageInstaller.SessionParams p =
                new PackageInstaller.SessionParams(
                        PackageInstaller.SessionParams.MODE_FULL_INSTALL);
        p.setAppPackageName(contexto.getPackageName());
        p.setSize(v.bytes);
        sinPreguntar(p);
        int id = i.createSession(p);
        PackageInstaller.Session s = i.openSession(id);
        boolean listo = false;
        try {
            bajar(v, s);
            principal.post(
                    new Runnable() {
                        @Override
                        public void run() {
                            if (estado == BAJANDO) poner(INSTALANDO, "");
                        }
                    });
            s.commit(respuesta(id));
            listo = true;
        } finally {
            if (!listo) s.abandon();
            s.close();
        }
    }

    private void bajar(Version v, PackageInstaller.Session s)
            throws IOException, NoSuchAlgorithmException {
        MessageDigest h = MessageDigest.getInstance("SHA-256");
        HttpURLConnection c = (HttpURLConnection) new URL(v.url()).openConnection();
        long van = 0;
        try {
            c.setConnectTimeout(15000);
            c.setReadTimeout(30000);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent", "TV-Timer");
            // Sin comprimir: así el tamaño que llega es el del archivo.
            c.setRequestProperty("Accept-Encoding", "identity");
            if (c.getResponseCode() != 200) throw new IOException("HTTP " + c.getResponseCode());
            byte[] x = new byte[32768];
            try (InputStream e = c.getInputStream();
                    OutputStream o = s.openWrite("tvtimer", 0, v.bytes)) {
                for (int n; (n = e.read(x)) > 0; ) {
                    van += n;
                    if (van > v.bytes) throw new Distinto();
                    o.write(x, 0, n);
                    h.update(x, 0, n);
                    avanzar((int) (van * 100 / v.bytes));
                }
                s.fsync(o);
            }
        } finally {
            c.disconnect();
        }
        StringBuilder b = new StringBuilder();
        for (byte y : h.digest()) b.append(String.format("%02x", y));
        if (van != v.bytes || !b.toString().equals(v.sha256)) throw new Distinto();
    }

    private int avisado;

    /** De cinco en cinco, para no redibujar sin parar. */
    private void avanzar(final int p) {
        if (p / 5 == avisado) return;
        avisado = p / 5;
        principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        avance = p;
                        if (estado == BAJANDO) cambio();
                    }
                });
    }

    /** Desde Android 12 una app puede actualizarse a sí misma sin preguntar otra vez. */
    private static void sinPreguntar(PackageInstaller.SessionParams p) {
        if (Build.VERSION.SDK_INT < 31) return;
        try {
            p.getClass().getMethod("setRequireUserAction", int.class).invoke(p, 2);
        } catch (Exception e) {
            Registro.error("actualizar sin preguntar", e);
        }
    }

    private IntentSender respuesta(int id) {
        // Android completa este aviso con el resultado: por eso debe poder modificarse.
        int mutable = Build.VERSION.SDK_INT >= 31 ? 0x02000000 : 0;
        return PendingIntent.getBroadcast(
                        contexto,
                        id,
                        new Intent(contexto, Instalado.class),
                        PendingIntent.FLAG_UPDATE_CURRENT | mutable)
                .getIntentSender();
    }

    /** Lo que contesta el instalador. Si sale bien, Android cierra la app y la abre ya nueva. */
    void respondio(int que, String detalle, Intent pantalla) {
        if (que == PackageInstaller.STATUS_PENDING_USER_ACTION && pantalla != null) {
            confirmar = pantalla;
            Registro.nota("actualizar: Android pide confirmar en el TV");
            poner(CONFIRMAR, "");
            return;
        }
        confirmar = null;
        if (que == PackageInstaller.STATUS_SUCCESS) return;
        Registro.problema("actualizar: " + que + " " + detalle);
        poner(HAY, que == PackageInstaller.STATUS_FAILURE_ABORTED ? "cancelada" : "instalar");
    }

    private void poner(int e, String mal) {
        estado = e;
        falla = mal;
        cambio();
    }

    private void cambio() {
        if (alCambiar != null) alCambiar.run();
    }

    /** Para la página. */
    JSONObject json() throws JSONException {
        JSONObject o =
                new JSONObject()
                        .put("puede", puede)
                        .put("avisa", avisa())
                        .put("estado", ESTADOS[estado])
                        .put("avance", avance)
                        .put("falla", falla);
        if (nueva != null) {
            o.put("version", nueva.nombre).put("bytes", nueva.bytes).put("notas", nueva.notas());
        }
        return o;
    }
}
