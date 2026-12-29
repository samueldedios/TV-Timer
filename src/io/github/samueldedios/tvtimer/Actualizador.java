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
import android.provider.Settings;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

/**
 * Busca versiones nuevas de TV Timer en su repositorio, en el canal elegido y en el oficial, y,
 * cuando un adulto lo pide, baja el APK y se lo da al instalador de Android. Se comprueba la huella
 * del archivo; Android exige además que tenga la misma firma que la app instalada. Todo se llama
 * desde el hilo principal.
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

    /** Si el instalador no contesta en este tiempo, se deja de esperar. */
    private static final long PACIENCIA = 180000L;

    /** Cuánto se espera, tras actualizar, a que la protección vuelva. */
    private static final long VUELTA = 60000L;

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
    private String nombre = "";

    /** elapsedRealtime de la próxima consulta automática. */
    private long proxima = SystemClock.elapsedRealtime() + AL_INICIO;

    int estado;
    Version nueva;

    /** La oficial a la que se puede volver, si la instalada es de desarrollo. */
    Version regreso;

    /** La que se está bajando o instalando. */
    private Version enCurso;

    /** Lo que se está trayendo es el regreso a la oficial. */
    boolean vuelve;

    /** De 0 a 100, mientras baja. */
    int avance;

    /** Vacía, o "red", "canal", "archivo", "espacio", "cancelada", "instalar", "adb", "permiso". */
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
            nombre = p.versionName;
            permiso =
                    p.requestedPermissions != null
                            && Arrays.asList(p.requestedPermissions)
                                    .contains("android.permission.REQUEST_INSTALL_PACKAGES");
        } catch (PackageManager.NameNotFoundException e) {
            Registro.error("actualizador", e);
        }
        puede = permiso;
        if (!puede) return;
        // Lo que se encontró antes de reiniciar sigue valiendo, si no se instaló ya.
        String[] a = prefs.getString("anuncio", "").split("\n", 2);
        if (a.length == 2 && a[0].matches("[01]")) {
            try {
                nueva = leer(Integer.parseInt(a[0]), a[1]);
            } catch (JSONException e) {
                Registro.problema("versión nueva: el anuncio guardado no se entiende");
            }
        }
        try {
            regreso = regresar(prefs.getString("regreso", ""));
        } catch (JSONException e) {
            Registro.problema("volver a la oficial: el anuncio guardado no se entiende");
        }
        estado = nueva == null ? NADA : HAY;
        int pedida = prefs.getInt("actualizaA", 0);
        if (pedida > instalada) {
            // El TV se apagó o el instalador no terminó.
            prefs.edit().remove("actualizaA").apply();
            falla = "instalar";
        } else if (pedida > 0) {
            porVer = SystemClock.elapsedRealtime() + VUELTA;
        }
    }

    /** elapsedRealtime en que se mira si la protección volvió; 0 si no se acaba de actualizar. */
    private long porVer;

    private Version leer(int canal, String s) throws JSONException {
        return Version.leer(
                canal, s, instalada, Build.VERSION.SDK_INT, Permisos.completa(contexto));
    }

    private Version regresar(String s) throws JSONException {
        return s.length() == 0 || !adelantada()
                ? null
                : Version.regreso(s, instalada, Permisos.completa(contexto));
    }

    /**
     * La instalada va por delante de la oficial. Una oficial a la que se volvió tiene un número
     * mayor, pero el mismo nombre.
     */
    private boolean adelantada() {
        int oficial = prefs.getInt("oficialCodigo", 0);
        return oficial > 0
                && instalada > oficial
                && !nombre.equals(prefs.getString("oficialNombre", ""));
    }

    /** Se eligió el canal de desarrollo o la versión instalada salió de ahí. */
    boolean esDesarrollo() {
        return puede && (canal() == Version.DESARROLLO || adelantada());
    }

    /** Se puede pasar de las funciones básicas a todas. */
    boolean puedeCompletar() {
        return Edicion.DEPURACION && puede && !Permisos.completa(contexto);
    }

    int canal() {
        return Math.max(
                0, Math.min(Version.DESARROLLO, prefs.getInt("canalVersion", Version.OFICIAL)));
    }

    /**
     * Al cambiar de canal se olvida lo encontrado y se busca de nuevo. Falso si está bajando una.
     */
    boolean ponerCanal(int c) {
        if (c == canal()) return true;
        if (estado == BAJANDO || estado == INSTALANDO) return false;
        Registro.nota("canal de versiones: " + Version.CANALES[c]);
        prefs.edit().putInt("canalVersion", c).remove("anuncio").remove("anuncioVisto").apply();
        nueva = null;
        confirmar = null;
        vuelta++;
        estado = NADA;
        buscar();
        return true;
    }

    /** Cambia con el canal: lo que responda una búsqueda anterior ya no sirve. */
    private int vuelta;

    /** Lo último que se instaló desde aquí y cómo quedó: "3.44|1" si la protección volvió. */
    String[] ultima() {
        return prefs.getString("actualizada", "").split("\\|");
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
    void revisar(Anfitrion a) {
        long e = SystemClock.elapsedRealtime();
        if (porVer > 0 && e >= porVer) comprobar(a);
        if (estado == INSTALANDO && e - desde > PACIENCIA) {
            Registro.problema("actualizar: el instalador no contestó");
            poner(HAY, "instalar");
        }
        if (e < proxima || !avisa() || ocupado()) return;
        long pasado = System.currentTimeMillis() - prefs.getLong("anuncioVisto", 0);
        if (pasado >= 0 && pasado < CADA) {
            proxima = e + CADA - pasado;
            return;
        }
        buscar();
    }

    /** Tras actualizar, dice en el TV y en la página si la protección volvió. */
    private void comprobar(Anfitrion a) {
        porVer = 0;
        boolean bien = Permisos.activa(contexto), completar = prefs.getBoolean("aCompleta", false);
        String v = Control.de(contexto).version();
        if (completar) {
            prefs.edit().remove("actualizaA").remove("aCompleta").apply();
            if (!Permisos.completa(contexto)) {
                Registro.problema("todas las funciones: la app sigue con las básicas");
                poner(estado, "instalar");
                return;
            }
        }
        prefs.edit()
                .remove("actualizaA")
                .putString("actualizada", v + "|" + (bien ? 1 : 0))
                .apply();
        String s =
                Idioma.t(
                        contexto,
                        bien
                                ? completar ? R.string.up_c_listo : R.string.up_quedo
                                : R.string.up_quedo_mal,
                        v);
        if (bien) {
            Registro.nota("actualizada a la " + v + ": la protección está activa");
        } else {
            Registro.problema("actualizada a la " + v + ": la protección no volvió");
        }
        if (Permisos.superponer(contexto)) Control.de(contexto).avisos.mostrarBanner(a, s);
        cambio();
    }

    /** La respuesta a una búsqueda: la versión, su anuncio y qué falló. */
    private static final class Hallazgo {
        Version version;
        String anuncio = "", falla = "", regreso = "";
    }

    /** Mira el canal elegido y, siempre, el oficial. Fuera del hilo principal. */
    private Hallazgo consultar(int canal) {
        Hallazgo h = new Hallazgo();
        int leidos = 0;
        boolean red = false;
        for (int c = 0; c <= canal; c++) {
            try {
                String s = Pronostico.pedir(Version.anuncio(c));
                Version v = leer(c, s);
                leidos++;
                if (c == Version.OFICIAL) {
                    JSONObject o = new JSONObject(s);
                    prefs.edit()
                            .putInt("oficialCodigo", o.getInt("codigo"))
                            .putString("oficialNombre", o.getString("version"))
                            .apply();
                }
                if (Version.mejor(h.version, v) == h.version) continue;
                h.version = v;
                h.anuncio = c + "\n" + s;
            } catch (IOException | JSONException | RuntimeException e) {
                // Un canal puede estar vacío: GitHub contesta 404.
                boolean vacio = "HTTP 404".equals(e.getMessage());
                red |= !vacio;
                if (!vacio) Registro.problema("versión nueva, " + Version.CANALES[c] + ": " + e);
            }
        }
        if (adelantada()) {
            try {
                h.regreso = Pronostico.pedir(Version.anuncio(Version.DESARROLLO));
            } catch (IOException | RuntimeException e) {
                Registro.problema("volver a la oficial: " + e);
            }
        }
        if (h.version == null && red) {
            h.falla = "red";
        } else if (leidos == 0) {
            h.falla = "canal";
        }
        return h;
    }

    void buscar() {
        if (!puede || ocupado()) return;
        poner(BUSCANDO, "");
        proxima = SystemClock.elapsedRealtime() + REINTENTO;
        final int canal = canal(), v = vuelta;
        new Thread("version") {
            @Override
            public void run() {
                final Hallazgo h = consultar(canal);
                principal.post(
                        new Runnable() {
                            @Override
                            public void run() {
                                if (v == vuelta) encontrado(h);
                            }
                        });
            }
        }.start();
    }

    private void encontrado(Hallazgo h) {
        if (h.falla.length() > 0) {
            poner(nueva == null ? NADA : HAY, h.falla);
            return;
        }
        guardar(h);
        if (nueva != null) Registro.nota("hay una versión nueva: " + nueva.nombre);
        poner(nueva == null ? AL_DIA : HAY, "");
    }

    /** Sin versión, también olvida una que se retiró. */
    private void guardar(Hallazgo h) {
        nueva = h.version;
        try {
            regreso = regresar(h.regreso);
        } catch (JSONException e) {
            regreso = null;
            Registro.problema("volver a la oficial: el anuncio no se entiende");
        }
        proxima = SystemClock.elapsedRealtime() + CADA;
        prefs.edit()
                .putString("anuncio", h.anuncio)
                .putString("regreso", regreso == null ? "" : h.regreso)
                .putLong("anuncioVisto", System.currentTimeMillis())
                .apply();
    }

    /** Baja e instala. Falso si no hay nada nuevo o ya está en eso. */
    boolean actualizar() {
        return nueva != null && traer(false);
    }

    /** Vuelve a la oficial y a su canal. Los datos se conservan: para Android es otra versión. */
    boolean volver() {
        if (regreso == null || !traer(true)) return false;
        prefs.edit().putInt("canalVersion", Version.OFICIAL).remove("anuncio").apply();
        nueva = null;
        return true;
    }

    private boolean traer(final boolean atras) {
        if (ocupado()) return false;
        // Ya está bajada: falta que un adulto la acepte en el TV.
        if (estado == CONFIRMAR && confirmar != null && vuelve == atras) {
            cambio();
            return true;
        }
        confirmar = null;
        vuelve = atras;
        avance = avisado = 0;
        poner(BAJANDO, "");
        final int canal = atras ? Version.OFICIAL : canal();
        new Thread("actualizar") {
            @Override
            public void run() {
                // El anuncio guardado puede ser de ayer: la versión pudo cambiar o retirarse.
                final Hallazgo h = consultar(canal);
                String mal = h.falla;
                if (mal.length() == 0) {
                    principal.post(
                            new Runnable() {
                                @Override
                                public void run() {
                                    guardar(h);
                                    if ((atras ? regreso : nueva) == null) poner(AL_DIA, "");
                                }
                            });
                    Version v = h.version;
                    try {
                        if (atras) v = regresar(h.regreso);
                    } catch (JSONException e) {
                        v = null;
                    }
                    if (v == null) return;
                    mal = intentar(v);
                }
                if (mal.length() == 0) return;
                final String m = mal;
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

    /** Vacío si ya se le entregó al instalador; si no, qué falló. */
    private String intentar(Version v) {
        enCurso = v;
        Registro.nota("actualizar a la " + v.nombre + ", canal " + Version.CANALES[v.canal]);
        if (faltaEspacio(v)) return "espacio";
        try {
            preparar(v);
            return "";
        } catch (Distinto e) {
            Registro.problema("actualizar: el archivo no es el anunciado");
            return "archivo";
        } catch (Red e) {
            Registro.error("actualizar", e);
            return "red";
        } catch (IOException | NoSuchAlgorithmException | RuntimeException e) {
            Registro.error("actualizar", e);
            return "instalar";
        }
    }

    /** Falló la conexión, y no el instalador. */
    private static final class Red extends IOException {
        Red(IOException e) {
            super(e.toString());
        }
    }

    /** elapsedRealtime en que se entregó al instalador. */
    private long desde;

    private static final class Distinto extends IOException {}

    /**
     * Cambia las funciones básicas por todas, con la depuración de este TV. Los servicios que
     * faltan deben estar declarados en el APK, y Play Protect no deja abrir uno así desde el TV:
     * por eso se instala primero el básico. Falso si no hace falta o está ocupado.
     */
    boolean completar() {
        if (!puedeCompletar() || ocupado() || estado == CONFIRMAR) return false;
        avance = avisado = 0;
        poner(BAJANDO, "");
        new Thread("completar") {
            @Override
            public void run() {
                acabar(completarAqui());
            }
        }.start();
        return true;
    }

    private void acabar(final String mal) {
        if (mal.length() == 0) return;
        principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        prefs.edit().remove("actualizaA").remove("aCompleta").apply();
                        poner(nueva == null ? NADA : HAY, mal);
                    }
                });
    }

    private String completarAqui() {
        Version v = null;
        boolean leido = false;
        for (int c = 0; c < Version.CANALES.length && (v == null || c <= canal()); c++) {
            try {
                String s = Pronostico.pedir(Version.anuncio(c));
                leido = true;
                // Vale la misma versión que está instalada: lo que cambia son las funciones.
                v =
                        Version.mejor(
                                v, Version.leer(c, s, instalada - 1, Build.VERSION.SDK_INT, true));
                // Si se volvió a la oficial, la completa que le toca es la del regreso.
                Version r = Version.regreso(s, instalada - 1, true);
                if (r != null && r.nombre.equals(nombre)) v = r;
            } catch (IOException | JSONException | RuntimeException e) {
                Registro.problema("todas las funciones, " + Version.CANALES[c] + ": " + e);
            }
        }
        if (v == null) return leido ? "canal" : "red";
        Registro.nota("todas las funciones: " + v.archivo);
        return porAdb(v, 60000, true);
    }

    /** Baja la versión y la instala por la depuración local. Fuera del hilo principal. */
    private String porAdb(Version v, int esperaMs, boolean completar) {
        if (faltaEspacio(v)) return "espacio";
        Adb a = null;
        try {
            // Primero la conexión: si el adulto no la acepta, no se baja nada.
            a = Control.de(contexto).adb();
            a.conectar(5555, esperaMs);
            ByteArrayOutputStream b = new ByteArrayOutputStream((int) v.bytes);
            bajar(v, b);
            instalando();
            SharedPreferences.Editor e = prefs.edit().putInt("actualizaA", v.codigo);
            if (completar) {
                e.putBoolean("aCompleta", true);
                // Si Accesibilidad no llegara a activarse, la app nueva bloquea hasta que entre un
                // adulto, en lugar de quedar abierta.
                if (prefs.getBoolean("tuvoDirecta", false)) e.putBoolean("tuvoAcceso", true);
            }
            e.commit();
            String r = Ayudante.instalar(a, contexto.getPackageName(), b.toByteArray());
            if (r.length() == 0) return "";
            Registro.problema("instalar por la depuración: " + r);
            return "instalar";
        } catch (Adb.SinPermiso e) {
            Registro.error("instalar por la depuración", e);
            return "permiso";
        } catch (Adb.SinConexion e) {
            Registro.error("instalar por la depuración", e);
            return "adb";
        } catch (Distinto e) {
            return "archivo";
        } catch (Red e) {
            return "red";
        } catch (IOException | GeneralSecurityException | RuntimeException e) {
            Registro.error("instalar por la depuración", e);
            return "instalar";
        } finally {
            if (a != null) a.cerrar();
        }
    }

    /** Android guarda una copia, la revisa y la optimiza: hace falta más que el archivo. */
    private boolean faltaEspacio(Version v) {
        return contexto.getFilesDir().getUsableSpace() < 4 * v.bytes + (30L << 20);
    }

    private void instalando() {
        principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        if (estado != BAJANDO) return;
                        desde = SystemClock.elapsedRealtime();
                        poner(INSTALANDO, "");
                    }
                });
    }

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
            try (OutputStream o = s.openWrite("tvtimer", 0, v.bytes)) {
                bajar(v, o);
                s.fsync(o);
            }
            instalando();
            // Al terminar, Android cierra la app: se anota antes para comprobarlo después.
            prefs.edit().putInt("actualizaA", v.codigo).commit();
            s.commit(respuesta(id));
            listo = true;
        } finally {
            if (!listo) s.abandon();
            s.close();
        }
    }

    private void bajar(Version v, OutputStream o) throws IOException, NoSuchAlgorithmException {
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
            byte[] x = new byte[32768];
            try (InputStream e = abrir(c)) {
                for (int n; (n = leer(e, x)) > 0; ) {
                    van += n;
                    if (van > v.bytes) throw new Distinto();
                    o.write(x, 0, n);
                    h.update(x, 0, n);
                    avanzar((int) (van * 100 / v.bytes));
                }
            }
        } finally {
            c.disconnect();
        }
        StringBuilder b = new StringBuilder();
        for (byte y : h.digest()) b.append(String.format("%02x", y));
        if (van != v.bytes || !b.toString().equals(v.sha256)) throw new Distinto();
    }

    private static InputStream abrir(HttpURLConnection c) throws Red {
        try {
            if (c.getResponseCode() == 200) return c.getInputStream();
            throw new IOException("HTTP " + c.getResponseCode());
        } catch (IOException e) {
            throw new Red(e);
        }
    }

    private static int leer(InputStream e, byte[] x) throws Red {
        try {
            return e.read(x);
        } catch (IOException f) {
            throw new Red(f);
        }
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
        prefs.edit().remove("actualizaA").apply();
        Registro.problema("actualizar: " + que + " " + detalle);
        boolean abortada = que == PackageInstaller.STATUS_FAILURE_ABORTED,
                lleno = que == PackageInstaller.STATUS_FAILURE_STORAGE;
        // Si el instalador la rechaza, queda la depuración, solo si ya estaba aceptada.
        if (!abortada
                && !lleno
                && enCurso != null
                && Settings.Global.getInt(contexto.getContentResolver(), "adb_enabled", 0) == 1) {
            final Version v = enCurso;
            avance = avisado = 0;
            poner(BAJANDO, "");
            new Thread("actualizar por adb") {
                @Override
                public void run() {
                    String m = porAdb(v, 0, false);
                    acabar(m.equals("permiso") || m.equals("adb") ? "instalar" : m);
                }
            }.start();
            return;
        }
        poner(nueva == null ? NADA : HAY, abortada ? "cancelada" : lleno ? "espacio" : "instalar");
    }

    private void poner(int e, String mal) {
        // Al volver a la oficial puede no haber una más nueva que ofrecer.
        estado = e == HAY && nueva == null ? NADA : e;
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
                        .put("completable", puedeCompletar())
                        .put("avisa", avisa())
                        .put("estado", ESTADOS[estado])
                        .put("avance", avance)
                        .put("falla", falla)
                        .put("canal", Version.CANALES[canal()]);
        String[] u = ultima();
        if (u.length == 2) o.put("quedo", u[0]).put("activa", u[1].equals("1"));
        if (nueva != null) {
            o.put("version", nueva.nombre).put("bytes", nueva.bytes).put("notas", nueva.notas());
            o.put("de", Version.CANALES[nueva.canal]);
        }
        return o;
    }
}
