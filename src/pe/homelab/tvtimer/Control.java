// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;

/** Une las reglas con el TV: cuenta, avisa y muestra la pantalla de bloqueo. */
final class Control {
    private static Control unico;
    static Control de(Context c) {
        if (unico == null) unico = new Control(c.getApplicationContext());
        return unico;
    }

    static final String[] MOTIVOS = {"ninguno", "manual", "ciclo", "dormir", "total_tv", "app", "permiso"};
    private static final long[] EXTRA = {15 * Reglas.MIN, 30 * Reglas.MIN, 60 * Reglas.MIN, -1};

    final Datos datos;
    final Reglas reglas = new Reglas();
    final Enlace enlace;
    private final Reloj reloj = new Reloj();
    private final Context cx;
    /** Contexto con las medidas de esta pantalla; se usa para dibujar. */
    private final Context tele;
    private final AudioManager audio;
    private final PowerManager energia;
    private final MediaSessionManager medios;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Map<String, Integer> estados = new HashMap<String, Integer>();

    // Preferencias de contenido
    boolean sinShorts;
    int modoCanales;
    Set<String> canales, vistos;

    private int n;
    private String app = "", appAviso = "";
    private long quedaba = Reglas.INF, contenidoHasta;

    private Anfitrion dueno;
    private FrameLayout capa;
    private TextView mensaje, tiempo, ayuda, falta, tituloHorario;
    private LinearLayout tarjetas;
    private int diaHorario;
    private String hoyHorario;
    private Ui.Globo globo;
    private Ui.Escena escena;
    /** Una escena por cada frase de k_frases, en el mismo orden. */
    private static final int[] JUEGOS = {R.raw.pelota, R.raw.pintar, R.raw.bicicleta, R.raw.patines, R.raw.libro, R.raw.baile, R.raw.pelota, R.raw.pintar, R.raw.bicicleta, R.raw.patines};
    private int desde;
    private TextView hora, fecha;
    private View barraHora;
    private View banner;
    private Ui.BarraViva barra;
    private LinearLayout centro;
    private LinearLayout opciones;
    private PinVista pin;
    private int tipo, tipoCapa, opcion;
    private long ultimaTecla;
    final Intentos intentos = new Intentos();
    private boolean pinMal, protector, vioApagado;
    /** El bloqueo manual vigente es el del encendido: muestra el PIN ya abierto. */
    private boolean encendido;
    /** Falta mostrar la entrada animada de este encendido. */
    private boolean faltaIntro;
    /** Al apagarse había un bloqueo por tiempo. Si termina antes de prender el TV, entonces sí se pide el PIN. */
    private boolean pendiente;
    /** El engranaje: ajustes abiertos desde un bloqueo. El bloqueo se aparta mientras se ven y vuelve al salir. */
    private android.widget.ImageView engranaje;
    private boolean enEngranaje, vioAjustes;
    private long ajustesDesde;
    private Ui.Intro intro;
    /** Cubierta negra que cuida la pantalla en bloqueos largos, y la hora tenue que lleva encima. */
    private FrameLayout reposo;
    private TextView horaTenue;
    private LinearLayout grupoTenue;
    private int fase;
    private long quieto;

    private final AudioManager.OnAudioFocusChangeListener foco = new AudioManager.OnAudioFocusChangeListener() {
        @Override public void onAudioFocusChange(int c) { }
    };

    private Control(Context c) {
        cx = c;
        iniciarRegistro();
        tele = Ui.tele(c);
        datos = new Datos(c);
        registrarCierres();
        audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        energia = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        medios = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
        reloj.desfase = datos.p.getLong("desfase", 0);
        datos.cargar(reglas);
        cargarContenido();
        enlace = new Enlace(c, this);
        long t = ahora();
        reglas.motor.reanudar(t, SystemClock.elapsedRealtime());
        intentos.fallos = datos.p.getInt("fallosPin", 0);
        intentos.retomar(datos.p.getLong("esperaPin", 0), t, SystemClock.elapsedRealtime());
        // El protector de pantalla no cambia la app en primer plano; sin esto seguiría contando.
        IntentFilter f = new IntentFilter(Intent.ACTION_DREAMING_STARTED);
        f.addAction(Intent.ACTION_DREAMING_STOPPED);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_SCREEN_ON);
        c.registerReceiver(new BroadcastReceiver() {
            @Override public void onReceive(Context x, Intent i) {
                protector = Intent.ACTION_DREAMING_STARTED.equals(i.getAction());
                // Se bloquea al apagar, no al encender, para que la pantalla ya esté puesta cuando el TV despierte.
                Registro.nota("aviso " + String.valueOf(i.getAction()).replace("android.intent.action.", ""));
                boolean apaga = Intent.ACTION_SCREEN_OFF.equals(i.getAction()), prende = Intent.ACTION_SCREEN_ON.equals(i.getAction());
                // Si la app empezó con la pantalla apagada, no vio el apagado y se bloquea al encender.
                if (alEncender() == 2 && (apaga || (prende && !vioApagado))) bloquearEncendido();
                if (apaga || prende) vioApagado = apaga;
                if (prende && intro != null) intro.invalidate();
                if (prende || Intent.ACTION_DREAMING_STOPPED.equals(i.getAction())) despertar();
            }
        }, f);
        encendido = reglas.manual && datos.p.getBoolean("encendido", false);
        long latido = datos.p.getLong("latido", -1), e = SystemClock.elapsedRealtime();
        if (Build.VERSION.SDK_INT >= 24) arranque();
        if (Reglas.trasCorte(alEncender(), latido, e)) bloquearEncendido();
    }

    private void iniciarRegistro() {
        Registro.abrir(cx.getFilesDir());
        Registro.encendido = numero();
        Registro.base = System.nanoTime() / 1000000000L - SystemClock.elapsedRealtime() / 1000;
        Registro.nota("inicia la app " + version() + ", Android " + Build.VERSION.RELEASE + ", " + Build.MANUFACTURER + " " + Build.MODEL);
        final Thread.UncaughtExceptionHandler antes = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread t, Throwable e) {
                Registro.error("la app falló en " + t.getName(), e);
                if (antes != null) antes.uncaughtException(t, e);
            }
        });
        if (Build.VERSION.SDK_INT >= 23) Sonido.vigilar(cx, h);
    }

    /** Anota por qué Android cerró la app desde la última vez. Existe desde Android 11; el proyecto compila con la API 23. */
    private void registrarCierres() {
        long visto = datos.p.getLong("cierreVisto", 0), nuevo = visto, e = SystemClock.elapsedRealtime(), latido = datos.p.getLong("latido", -1);
        if (datos.p.getInt("latidoN", -1) == numero() && latido >= 0 && e - latido > 15000) Registro.problema("la app estuvo cerrada unos " + (e - latido) / 1000 + " s con el TV encendido");
        if (Build.VERSION.SDK_INT < 30) return;
        try {
            Object m = cx.getSystemService(Context.ACTIVITY_SERVICE);
            List<?> l = (List<?>) m.getClass().getMethod("getHistoricalProcessExitReasons", String.class, int.class, int.class).invoke(m, cx.getPackageName(), 0, 8);
            for (int i = l.size() - 1; i >= 0; i--) {
                Object x = l.get(i);
                long t = (Long) x.getClass().getMethod("getTimestamp").invoke(x);
                if (t <= visto) continue;
                nuevo = Math.max(nuevo, t);
                Registro.problema("cierre a las " + new SimpleDateFormat("dd/MM HH:mm:ss", Locale.ROOT).format(new Date(t)) + ": " + Registro.motivo((Integer) x.getClass().getMethod("getReason").invoke(x))
                        + " (" + x.getClass().getMethod("getDescription").invoke(x) + ", importancia " + x.getClass().getMethod("getImportance").invoke(x) + ")");
            }
            datos.p.edit().putLong("cierreVisto", nuevo).apply();
        } catch (Exception x) { Registro.error("no se pudo leer por qué se cerró", x); }
    }

    private String estadoCapa() {
        return "foco=" + si(capa.hasWindowFocus()) + " puesta=" + si(capa.isAttachedToWindow()) + " visible=" + si(capa.getWindowVisibility() == View.VISIBLE) + " en=" + dueno.getClass().getSimpleName()
                + " app=" + app + " fase=" + fase + " pantalla=" + si(energia.isInteractive()) + " protector=" + si(protector) + " sobre=" + si(Permisos.superponer(cx));
    }

    /** La app se inició por el repaso o por la red, no por el aviso de encendido del TV. */
    static void otraVia(Context c) {
        boolean nueva = !Vigia.vivo;
        Control k = de(c);
        if (nueva && Build.VERSION.SDK_INT >= 24) k.datos.p.edit().putInt("inicioOtro", k.numero()).apply();
    }

    static boolean esYoutube(String p) {
        return Equipo.esYoutube(p);
    }

    void cargarContenido() {
        sinShorts = datos.p.getBoolean("sinShorts", false);
        modoCanales = datos.p.getInt("modoCanales", 0);
        canales = datos.conjunto("canales");
        vistos = datos.conjunto("vistos");
    }

    /** Reconoce por el nombre las copias de SmartTube o TizenTube con otro identificador. */
    void reconocer(String p) { if (p.length() > 0 && !Equipo.esYoutube(p) && Equipo.nombreYoutube(nombre(p))) Equipo.POR_NOMBRE.add(p); }

    private boolean auto(String k) { return Settings.Global.getInt(cx.getContentResolver(), k, 1) == 1; }

    /** Hora protegida contra cambios manuales del reloj y de la zona horaria. */
    long ahora() {
        long t = reloj.ahora(System.currentTimeMillis(), SystemClock.elapsedRealtime(), auto("auto_time"));
        String z = datos.p.getString("zona", null);
        // Una zona nueva solo se acepta cuando un adulto entra con PIN: cambiarla adelantaría el día.
        if (z == null) fijarZona();
        reglas.zona = zona().getOffset(t);
        return t;
    }

    private TimeZone zona() { return TimeZone.getTimeZone(datos.p.getString("zona", TimeZone.getDefault().getID())); }
    private void fijarZona() { datos.p.edit().putString("zona", TimeZone.getDefault().getID()).apply(); }

    /** Un adulto entró con PIN: se acepta la hora que muestra el TV. */
    void aceptarHora() { reloj.desfase = 0; fijarZona(); }

    int alEncender() { return datos.p.getInt("alEncender", 2); }

    int numero() { return Settings.Global.getInt(cx.getContentResolver(), "boot_count", 0); }

    /** Anota cuándo llegó cada aviso en este encendido, en segundos desde que arrancó el TV. */
    void hito(String n) {
        if (Build.VERSION.SDK_INT < 24) return;
        if (datos.p.getInt("hitoN", -1) != numero()) datos.p.edit().putInt("hitoN", numero()).putString("hitos", "").apply();
        String h = datos.p.getString("hitos", "");
        if (!h.contains(n)) Registro.nota("arranque: aviso " + n);
        if (!h.contains(n)) datos.p.edit().putString("hitos", h + " " + n + "=" + SystemClock.elapsedRealtime() / 1000 + "s").apply();
    }

    String version() {
        try { return cx.getPackageManager().getPackageInfo(cx.getPackageName(), 0).versionName; } catch (PackageManager.NameNotFoundException e) { return "?"; }
    }

    /** Una sola foto de estas líneas basta para saber qué falla. No incluye datos personales. */
    String diagnostico() {
        return "TV Timer " + version() + (Permisos.completa(cx) ? " completa" : " directa") + " | Android " + Build.VERSION.RELEASE + " | " + Build.MANUFACTURER + " " + Build.MODEL
                + "\nPIN=" + si(datos.hayPin()) + " sobre=" + si(Permisos.superponer(cx)) + " uso=" + si(Permisos.uso(cx)) + " fondo=" + si(Permisos.sinAhorro(cx)) + " listo=" + si(Permisos.configurada(cx, datos))
                + " guard=" + si(Permisos.guardiaTcl(cx) != null) + " pedir=" + alEncender()
                + "\nencendido " + (Build.VERSION.SDK_INT < 24 ? 0 : numero()) + ":" + datos.p.getString("hitos", "") + " | ahora=" + SystemClock.elapsedRealtime() / 1000 + "s"
                + "\ntapado=" + datos.p.getInt("tapado", 0) + " " + datos.p.getString("tapadoPor", "");
    }

    private static String si(boolean x) { return x ? "1" : "0"; }

    /** Clave propia para la depuración local; se crea una vez y no sale de la app. */
    Adb adb() throws java.security.GeneralSecurityException {
        String n = datos.p.getString("adbN", null), d = datos.p.getString("adbD", null);
        if (n == null || d == null) {
            java.security.KeyPairGenerator g = java.security.KeyPairGenerator.getInstance("RSA");
            g.initialize(new java.security.spec.RSAKeyGenParameterSpec(2048, java.math.BigInteger.valueOf(65537)));
            java.security.KeyPair k = g.generateKeyPair();
            n = ((java.security.interfaces.RSAPublicKey) k.getPublic()).getModulus().toString(16);
            d = ((java.security.interfaces.RSAPrivateKey) k.getPrivate()).getPrivateExponent().toString(16);
            datos.p.edit().putString("adbN", n).putString("adbD", d).apply();
        }
        return new Adb(new java.math.BigInteger(n, 16), new java.math.BigInteger(d, 16));
    }

    /** Android avisó que el TV terminó de arrancar. */
    void avisoArranque() {
        if (Build.VERSION.SDK_INT >= 24) datos.p.edit().putInt("inicioAviso", numero()).apply();
        arranque();
    }

    int inicio() {
        if (Build.VERSION.SDK_INT < 24) return 0;
        if (datos.p.getInt("inicioAviso", -1) != numero() && datos.p.getInt("inicioOtro", -1) == numero() && datos.p.getInt("inicioBase", -1) != numero()) return 3;
        return Reglas.inicio(datos.p.getInt("inicioBase", numero()), datos.p.getInt("inicioAviso", -1), numero(), SystemClock.elapsedRealtime());
    }

    /** Se llama al crear el proceso y al recibir el aviso de arranque; solo actúa una vez por arranque. */
    void arranque() {
        if (Build.VERSION.SDK_INT >= 24 && !datos.p.contains("inicioBase")) datos.p.edit().putInt("inicioBase", numero()).apply();
        int visto = datos.p.getInt("arranque", -1);
        int actual = Build.VERSION.SDK_INT >= 24 ? numero() : visto + 1;
        if (visto == actual) return;
        datos.p.edit().putInt("arranque", actual).apply();
        if (Reglas.pedirAlArrancar(alEncender(), visto, actual)) bloquearEncendido();
    }

    /** El bloqueo pasa a ser el que un adulto pidió desde el menú. */
    void sinEncendido() { encendido = false; datos.p.edit().putBoolean("encendido", false).apply(); }

    private void bloquearEncendido() {
        if (!datos.hayPin() || !Permisos.configurada(cx, datos)) return;
        // Apagar y prender no reemplaza lo que ya estaba en curso: se conserva su pantalla, su cuenta y desde cuándo.
        if (reglas.manual && !encendido) { Registro.nota("encendido: sigue el bloqueo de un adulto"); return; }
        int v = reglas.vigente(ahora());
        if (v != Reglas.LIBRE) { pendiente = true; Registro.nota("encendido: sigue el bloqueo en curso, " + MOTIVOS[v]); return; }
        pendiente = false;
        reglas.bloquearAlEncender();
        encendido = true;
        quieto = SystemClock.elapsedRealtime();
        faltaIntro = datos.p.getBoolean("intro", true);
        // Si ya había un bloqueo en pantalla, se rehace con la entrada.
        if (faltaIntro && capa != null && intro == null) { Anfitrion a = dueno; quitarCapa(); tipo = Reglas.MANUAL; mostrarCapa(a); actualizar(); }
        datos.p.edit().putBoolean("encendido", true).apply();
        guardar();
    }

    boolean cubierto() { return capa != null; }
    void guardar() { datos.p.edit().putLong("desfase", reloj.desfase).putLong("latido", SystemClock.elapsedRealtime()).putInt("latidoN", numero()).apply(); datos.guardar(reglas); }

    /** Milisegundos hasta el próximo segundo del reloj, para que los segundos no se salten. */
    long proximoSegundo() { return 1005 - (ahora() % 1000 + 1000) % 1000; }

    void paso(Anfitrion a, String actual) {
        n++;
        if (!actual.equals(app)) { reconocer(actual); if (capa != null) Registro.nota("cambia la app en pantalla durante el bloqueo: " + actual); }
        app = actual;
        boolean activo = energia.isInteractive() && !protector && !app.contains("dream") && !app.contains("screensaver");
        boolean yt = esYoutube(app);
        long t = ahora();
        reglas.tick(t, SystemClock.elapsedRealtime(), app, activo, yt);
        if (pendiente) {
            if (reglas.vigente(t) == Reglas.LIBRE) bloquearEncendido();
            else if (energia.isInteractive()) pendiente = false;
        }
        tipo = reglas.decidir(t, app, yt);
        if (tipo != Reglas.LIBRE && enAjustes()) {
            // Los ajustes piden su propio PIN. El tiempo de bloqueo sigue corriendo.
            if (MainActivity.visible && capa != null) quitarCapa();
            if (MainActivity.visible) Cubierta.cerrar();
            if (n % 10 == 0) guardar();
            return;
        }
        // El bloqueo de una sola app no la usa: taparía también el resto del TV.
        boolean todo = tipo != Reglas.LIBRE && tipo != Reglas.APP && !(tipo == Reglas.MANIPULADO && !reglas.sinUso);
        if (!todo) Cubierta.cerrar(); else if (Cubierta.actual != null) { faltaIntro = false; a = Cubierta.actual; }
        if (tipo != Reglas.LIBRE) {
            quitarBanner();
            quitarCronometro();
            if (capa != null && (dueno != a || tipoCapa != tipo)) quitarCapa();
            // Al pasar de día a noche se redibuja, si nadie está escribiendo.
            if (capa != null && intro == null && fase == 0 && capaClara != (claro() && tipo != Reglas.SUENO) && pin.pin.pos == 0 && opciones.getVisibility() != View.VISIBLE) quitarCapa();
            if (capa == null) {
                mostrarCapa(a);
                guardar();
                // Volver de los ajustes no es un bloqueo nuevo.
                if (!vioAjustes) enlace.evento("bloqueo", MOTIVOS[tipo], 0);
                vioAjustes = false;
                enlace.enviar(app, tipo);
            }
            actualizar();
            descansar(a);
            if (todo) vigilar(a);
            // Los primeros 10 minutos se anota seguido; después, de vez en cuando.
            long lleva = SystemClock.elapsedRealtime() - puesta;
            if (capa != null && n % (lleva < 600000 ? 15 : 600) == 0) Registro.nota("sigue el bloqueo: " + estadoCapa());
            if (audio.isMusicActive()) pausar();
        } else {
            quieto = 0;
            if (datos.p.contains("bloqueoDesde")) datos.p.edit().remove("bloqueoDesde").apply();
            if (capa != null) { quitarCapa(); guardar(); enlace.evento("libre", MOTIVOS[tipoCapa], 0); enlace.enviar(app, tipo); }
            if (activo) avisar(a, t, yt);
            cronometro(a, reglas.queda(t, app, yt), yt, activo);
            medios(a, yt);
        }
        if (n % 10 == 0) guardar();
        if (n % 60 == 0) enlace.enviar(app, tipo);
    }

    private long sinFoco, intento, puesta;
    private boolean perdida;

    /** Si otra ventana tapa u oculta el bloqueo, lo pasa a una pantalla propia y la trae al frente. */
    private void vigilar(Anfitrion a) {
        long e = SystemClock.elapsedRealtime();
        if (capa == null || capa.hasWindowFocus() || !energia.isInteractive() || protector) { if (sinFoco > 0 && perdida) Registro.nota("el bloqueo recuperó la pantalla tras " + (e - sinFoco) / 1000 + " s"); sinFoco = 0; return; }
        // Recién puesto tarda un instante en tomar la pantalla: eso no es un problema.
        if (sinFoco == 0) { sinFoco = e; perdida = false; return; }
        if (!perdida && e - sinFoco >= 900) { perdida = true; Registro.problema("el bloqueo perdió la pantalla: " + estadoCapa()); }
        if (!Equipo.recuperar(e - sinFoco, e - intento, intro != null)) return;
        intento = e;
        Registro.problema("se intenta recuperar el bloqueo con una pantalla propia");
        datos.p.edit().putInt("tapado", datos.p.getInt("tapado", 0) + 1).putString("tapadoPor", app + " " + horaTexto(ahora())).apply();
        Cubierta.abrir(a);
    }

    private void abrirAjustes() {
        Registro.nota("se abren los ajustes desde el bloqueo");
        ajustesDesde = SystemClock.elapsedRealtime();
        vioAjustes = false;
        // El bloqueo no se aparta hasta que la pantalla del PIN esté puesta.
        MainActivity.visible = false;
        try {
            // "pin" obliga a pedirlo aunque los ajustes hubieran quedado abiertos debajo del bloqueo.
            dueno.contexto().startActivity(new Intent(dueno.contexto(), MainActivity.class).putExtra("pin", true)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        } catch (RuntimeException e) { ajustesDesde = 0; Registro.error("no se pudieron abrir los ajustes", e); }
    }

    /** El bloqueo se aparta solo mientras se ven los ajustes, y no si nadie los toca. */
    private boolean enAjustes() {
        if (ajustesDesde == 0) return false;
        long e = SystemClock.elapsedRealtime(), quietos = e - Math.max(ajustesDesde, MainActivity.toque);
        if (MainActivity.visible) vioAjustes = true;
        boolean sigue = energia.isInteractive() && Equipo.siguenAjustes(MainActivity.visible, vioAjustes, MainActivity.dentro, MainActivity.enAndroid(), quietos);
        if (!sigue) { finAjustes(); MainActivity.cerrar(); }
        return sigue;
    }

    void finAjustes() { if (ajustesDesde > 0) Registro.nota("vuelve el bloqueo tras los ajustes"); ajustesDesde = 0; }

    private void avisar(Anfitrion a, long t, boolean yt) {
        long q = reglas.queda(t, app, yt);
        if (!app.equals(appAviso)) { appAviso = app; quedaba = Reglas.INF; quitarBanner(); }
        if (q > 0 && ((quedaba > 5 * Reglas.MIN && q <= 5 * Reglas.MIN) || (quedaba > Reglas.MIN && q <= Reglas.MIN))) {
            mostrarCuenta(a, q, false);
        }
        // Los últimos 10 segundos se cuentan en grande.
        if (q > 0 && q <= 10500 && quedaba > 10500) mostrarCuenta(a, q, true);
        quedaba = q;
    }

    /** Cuenta pausas y aplica las reglas de Shorts y canales. Necesita acceso a notificaciones. */
    private void medios(Anfitrion a, boolean yt) {
        if (!Permisos.avisos(cx)) return;
        List<MediaController> l;
        try { l = medios.getActiveSessions(new ComponentName(cx, Avisos.class)); }
        catch (SecurityException e) { return; }
        for (MediaController c : l) {
            String p = c.getPackageName();
            PlaybackState s = c.getPlaybackState();
            int e = s == null ? 0 : s.getState();
            Integer antes = estados.put(p, e);
            if (e == PlaybackState.STATE_PAUSED && antes != null && antes == PlaybackState.STATE_PLAYING) {
                Integer k = reglas.pausas.get(p);
                reglas.pausas.put(p, k == null ? 1 : k + 1);
            }
            if (yt && esYoutube(p) && e == PlaybackState.STATE_PLAYING) revisar(a, c);
        }
    }

    private void revisar(Anfitrion a, MediaController c) {
        MediaMetadata m = c.getMetadata();
        if (m == null) return;
        String canal = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (canal == null) canal = m.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
        if (canal == null) canal = m.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        if (canal != null && canal.trim().length() > 0 && vistos.size() < 300 && vistos.add(canal.trim()))
            datos.p.edit().putStringSet("vistos", new java.util.HashSet<String>(vistos)).apply();
        boolean corto = sinShorts && Contenido.esShort(m.getString(MediaMetadata.METADATA_KEY_TITLE),
                m.getLong(MediaMetadata.METADATA_KEY_DURATION));
        if (!corto && !Contenido.canalProhibido(canal, modoCanales, canales)) return;
        c.getTransportControls().pause();
        long t = SystemClock.elapsedRealtime();
        if (t < contenidoHasta) return;
        contenidoHasta = t + 4000;
        a.atras();
        mostrarBanner(a, t(corto ? R.string.aviso_shorts : R.string.aviso_canal));
    }

    private void pausar() {
        audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
        audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
    }

    // ---- Ventanas ----

    private static WindowManager wm(Anfitrion a) { return (WindowManager) a.contexto().getSystemService(Context.WINDOW_SERVICE); }
    private int dp(int x) { return Ui.dp(tele, x); }

    private void mostrarBanner(Anfitrion a, String s) {
        quitarBanner();
        TextView t = new TextView(tele);
        t.setText(s);
        t.setTextSize(22);
        t.setTextColor(0xFF0F2230);
        t.setBackground(Ui.caja(tele, Ui.LUZ, 28));
        t.setPadding(dp(28), dp(14), dp(28), dp(14));
        ponerBanner(a, t, 8000);
    }

    private void mostrarCuenta(Anfitrion a, long q, boolean grande) {
        quitarBanner();
        Context c = Ui.tele(a.contexto());
        Ui.Contador x = new Ui.Contador(c, q, grande ? 10000 : q > Reglas.MIN ? 5 * Reglas.MIN : Reglas.MIN, grande);
        LinearLayout v = new LinearLayout(c);
        v.setGravity(Gravity.CENTER);
        v.addView(x, new LinearLayout.LayoutParams(dp(grande ? 160 : 36), dp(grande ? 160 : 36)));
        if (!grande) {
            TextView s = Ui.texto(c, t(R.string.k_falta, Idioma.duracion(cx, q)), 24, Ui.TINTA, false);
            s.setTypeface(Ui.redonda(c));
            s.setPadding(dp(14), 0, dp(8), dp(4));
            v.addView(s);
            v.setBackground(Ui.boton(c, Ui.LUZ, 0xFFD99A2B));
            v.setPadding(dp(18), dp(12), dp(22), dp(16));
        }
        ponerBanner(a, v, grande ? 11000 : 8000);
    }

    private void ponerBanner(Anfitrion a, View t, long dura) {
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2, a.tipoVentana(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.y = dp(32);
        try { wm(a).addView(t, lp); } catch (RuntimeException e) { Log.e("TVTimer", "banner", e); return; }
        banner = t;
        duenoBanner = a;
        h.postDelayed(ocultarBanner, dura);
    }

    private Ui.Cronometro crono;
    private Anfitrion duenoCrono;
    private WindowManager.LayoutParams lugarCrono;
    private String appCrono = "";
    private long topeCrono;

    int modoCrono() { return datos.p.getInt("cronometro", 1); }

    /** Cuenta regresiva arriba a la derecha mientras se ve YouTube. No recibe teclas ni toques. */
    private void cronometro(Anfitrion a, long falta, boolean yt, boolean activo) {
        if (!Equipo.cronometro(modoCrono(), yt, activo, falta) || app.length() == 0 || app.equals(cx.getPackageName())) { quitarCronometro(); return; }
        if (crono != null && (duenoCrono != a || !app.equals(appCrono))) quitarCronometro();
        if (crono == null) {
            Ui.Cronometro n = new Ui.Cronometro(Ui.tele(a.contexto()));
            WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2, a.tipoVentana(), WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.RIGHT;
            lp.x = dp(36);
            lp.y = dp(24);
            lp.setTitle("TV Timer cronometro");
            appCrono = app;
            topeCrono = yt && reglas.ciclo ? Math.max(reglas.motor.limite, falta) : falta;
            n.poner(falta, topeCrono);
            try { wm(a).addView(n, lp); } catch (RuntimeException e) { Log.e("TVTimer", "cronometro", e); return; }
            crono = n;
            duenoCrono = a;
            lugarCrono = lp;
            return;
        }
        // Si un adulto da más tiempo, el aro vuelve a empezar lleno.
        topeCrono = Math.max(topeCrono, falta);
        crono.poner(falta, topeCrono);
        // Se mueve unos puntos cada minuto para no marcar la pantalla.
        int x = dp(36 + (int) (SystemClock.elapsedRealtime() / 60000 % 4) * 3);
        if (x != lugarCrono.x) {
            lugarCrono.x = x;
            try { wm(a).updateViewLayout(crono, lugarCrono); } catch (RuntimeException e) { Log.w("TVTimer", "cronometro", e); }
        }
    }

    private void quitarCronometro() {
        if (crono == null) return;
        try { wm(duenoCrono).removeViewImmediate(crono); } catch (RuntimeException e) { Log.w("TVTimer", "cronometro", e); }
        crono = null;
        duenoCrono = null;
    }

    private Anfitrion duenoBanner;
    private final Runnable ocultarBanner = new Runnable() { @Override public void run() { quitarBanner(); } };

    private void quitarBanner() {
        h.removeCallbacks(ocultarBanner);
        if (banner == null) return;
        try { wm(duenoBanner).removeViewImmediate(banner); } catch (RuntimeException e) { Log.e("TVTimer", "banner", e); }
        banner = null;
    }

    private boolean soloApp() { return tipoCapa == Reglas.APP || (tipoCapa == Reglas.MANIPULADO && !reglas.sinUso); }

    /** Comprueba el PIN o la operación y lleva la cuenta de errores. */
    boolean probar(PinVista v) {
        boolean ok = v.esReto() ? v.retoCorrecto() : datos.pinCorrecto(v.pin.valor());
        Registro.nota(ok ? "PIN u operación correctos" : "PIN u operación incorrectos");
        if (ok) intentos.bien(); else intentos.mal(SystemClock.elapsedRealtime());
        int falta = intentos.espera(SystemClock.elapsedRealtime());
        // Se escribe al momento: desenchufar el TV no debe borrar la espera.
        datos.p.edit().putInt("fallosPin", intentos.fallos).putLong("esperaPin", falta > 0 ? ahora() + falta * 1000L : 0).commit();
        return ok;
    }

    private boolean capaClara;

    /** Tema: 0 según la hora, 1 claro, 2 oscuro. */
    int tema() { return datos.p.getInt("tema", 0); }
    int temaDesde() { return datos.p.getInt("claroDesde", 6 * 60); }
    int temaHasta() { return datos.p.getInt("oscuroDesde", 18 * 60); }
    boolean claro() {
        long t = ahora() + reglas.zona;
        return Equipo.esClaro(tema(), (int) ((t - Reglas.div(t, Reglas.DIA) * Reglas.DIA) / Reglas.MIN), temaDesde(), temaHasta());
    }

    /** Cómo se identifica el adulto. 0: PIN; 1: operación para desbloquear y PIN para los ajustes; 2: operación en todo. */
    int acceso() { return datos.p.getInt("acceso", 0); }
    int nivelReto() { return datos.p.getInt("nivelReto", Reto.SECUNDARIA); }

    /** Nivel de la operación para este lugar, o -1 si se pide el PIN. Quitar un permiso siempre exige el PIN. */
    int reto(boolean ajustes) {
        if (!ajustes && tipo == Reglas.MANIPULADO) return -1;
        return acceso() >= (ajustes ? 2 : 1) ? nivelReto() : -1;
    }

    private void mostrarCapa(Anfitrion a) {
        Context c = Ui.tele(a.contexto());
        // La pantalla de dormir es siempre oscura, para no despertar a nadie.
        capaClara = claro() && tipo != Reglas.SUENO;
        Ui.tema(capaClara);
        FrameLayout f = new FrameLayout(c) {
            @Override public boolean dispatchKeyEvent(KeyEvent e) { return tecla(e) || super.dispatchKeyEvent(e); }
            @Override public boolean dispatchTouchEvent(android.view.MotionEvent e) {
                pin.puntero();
                if (intro != null) { intro.terminar(); return true; }
                if (fase > 0) { if (e.getAction() == android.view.MotionEvent.ACTION_UP) despertar(); return true; }
                if (pin.getVisibility() == VISIBLE || opciones.getVisibility() == VISIBLE) return super.dispatchTouchEvent(e) || true;
                if (e.getAction() == android.view.MotionEvent.ACTION_UP) {
                    android.graphics.Rect q = new android.graphics.Rect();
                    if (engranaje.getVisibility() == VISIBLE && engranaje.getGlobalVisibleRect(q) && q.contains((int) e.getX(), (int) e.getY())) abrirAjustes(); else pulsar(KeyEvent.KEYCODE_DPAD_CENTER);
                }
                return true;
            }
            @Override public boolean dispatchGenericMotionEvent(android.view.MotionEvent e) {
                if (e.isFromSource(android.view.InputDevice.SOURCE_CLASS_POINTER)) { pin.puntero(); if (fase > 0) despertar(); }
                return super.dispatchGenericMotionEvent(e);
            }
        };
        f.setBackgroundColor(Ui.FONDO);
        f.setFocusable(true);
        f.setFocusableInTouchMode(true);
        LinearLayout v = centro = new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setGravity(Gravity.CENTER);
        // Encabezado: a la izquierda, la marca; a la derecha, la hora. Mismo ancho que el contenido.
        LinearLayout cuando = new LinearLayout(c);
        barraHora = cuando;
        cuando.setGravity(Gravity.CENTER_VERTICAL);
        android.widget.ImageView logo = new android.widget.ImageView(c);
        logo.setImageResource(R.mipmap.icono);
        cuando.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));
        TextView marca = texto(c, cuando, 23, Ui.TEXTO);
        marca.setText(t(R.string.app));
        marca.setPadding(dp(12), 0, dp(12), 0);
        View raya = new View(c);
        raya.setBackgroundColor(Ui.CARRIL);
        cuando.addView(raya, new LinearLayout.LayoutParams(dp(2), dp(34)));
        TextView lema = texto(c, cuando, 14, Ui.SUAVE);
        lema.setText(t(R.string.lema));
        lema.setGravity(Gravity.START);
        lema.setPadding(dp(12), 0, 0, 0);
        lema.setMaxLines(2);
        lema.getLayoutParams().width = dp(200);
        cuando.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1));
        fecha = texto(c, cuando, 17, Ui.SUAVE);
        hora = texto(c, cuando, 44, Ui.TEXTO);
        // Cifras del mismo ancho, para que nada se mueva cada segundo.
        hora.setFontFeatureSettings("tnum");
        for (TextView x : new TextView[]{marca, lema, hora, fecha}) x.setTypeface(Ui.redonda(c));
        fecha.setPadding(0, dp(3), dp(12), 0);
        hora.setPadding(0, 0, 0, 0);
        v.addView(cuando, new LinearLayout.LayoutParams(dp(852), dp(60)));
        LinearLayout fila = new LinearLayout(c);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        if (tipo == Reglas.SUENO || tipo == Reglas.MANIPULADO) escena = new Ui.Escena(c, tipo == Reglas.SUENO ? R.raw.dormir : R.raw.candado);
        else {
            // Empieza en una frase distinta cada vez. El bloqueo de un adulto muestra primero el candado.
            int n = JUEGOS.length, x = tipo == Reglas.MANUAL ? 1 : 0;
            int[] r = new int[n + x];
            desde = (int) (SystemClock.uptimeMillis() / 1000 % n);
            r[0] = R.raw.candado;
            for (int i = 0; i < n; i++) r[i + x] = JUEGOS[(desde + i) % n];
            escena = new Ui.Escena(c, r);
        }
        fila.addView(escena, new LinearLayout.LayoutParams(dp(440), dp(253)));
        LinearLayout lado = new LinearLayout(c);
        lado.setOrientation(LinearLayout.VERTICAL);
        globo = new Ui.Globo(c);
        // Alto fijo, para que nada se mueva al cambiar de frase.
        globo.setMinLines(tipo == Reglas.CICLO || tipo == Reglas.TV || tipo == Reglas.APP ? 3 : 2);
        lado.addView(globo, new LinearLayout.LayoutParams(-1, -2));
        falta = texto(c, lado, 26, Ui.ACENTO);
        falta.setFontFeatureSettings("tnum");
        barra = new Ui.BarraViva(c);
        LinearLayout.LayoutParams pb = new LinearLayout.LayoutParams(-1, dp(22));
        pb.leftMargin = dp(14);
        lado.addView(barra, pb);
        mensaje = texto(c, lado, tipo == Reglas.MANUAL || tipo == Reglas.MANIPULADO ? 24 : 20, tipo == Reglas.MANUAL || tipo == Reglas.MANIPULADO ? Ui.ACENTO : Ui.TEXTO);
        tiempo = texto(c, lado, 17, Ui.SUAVE);
        for (TextView x : new TextView[]{falta, mensaje, tiempo}) {
            x.setPadding(dp(14), dp(5), dp(14), dp(5));
            x.setTypeface(Ui.redonda(c));
            x.setGravity(Gravity.START);
        }
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(dp(400), -2);
        pl.leftMargin = dp(12);
        fila.addView(lado, pl);
        LinearLayout.LayoutParams pf = new LinearLayout.LayoutParams(-2, -2);
        pf.bottomMargin = dp(10);
        v.addView(fila, pf);
        tituloHorario = texto(c, v, 16, Ui.SUAVE);
        tituloHorario.setTypeface(Ui.redonda(c));
        tituloHorario.setPadding(dp(14), 0, dp(14), dp(5));
        tarjetas = new LinearLayout(c);
        LinearLayout.LayoutParams ph = new LinearLayout.LayoutParams(-2, -2);
        ph.bottomMargin = dp(12);
        v.addView(tarjetas, ph);
        diaHorario = -1;
        pin = new PinVista(c, reto(false), new PinVista.Teclado() { @Override public void tecla(int k) { pulsar(k); } });
        if (!reglas.manual) encendido = false;
        pin.setVisibility(encendido ? View.VISIBLE : View.GONE);
        pinMal = false;
        v.addView(pin);
        opciones = new LinearLayout(c);
        opciones.setGravity(Gravity.CENTER);
        opciones.setVisibility(View.GONE);
        for (int i = 0; i < EXTRA.length; i++) {
            final int cual = i;
            long x = EXTRA[i];
            TextView o = texto(c, opciones, 20, Ui.TEXTO);
            o.setText(x < 0 ? t(R.string.quitar_bloqueo) : "+" + x / Reglas.MIN + " min");
            o.setTypeface(Ui.redonda(c));
            o.setPadding(dp(22), dp(12), dp(22), dp(16));
            ((LinearLayout.LayoutParams) o.getLayoutParams()).setMargins(dp(6), 0, dp(6), 0);
            o.setFocusable(false);
            o.setOnClickListener(new View.OnClickListener() { @Override public void onClick(View v) { opcion = cual; pulsar(KeyEvent.KEYCODE_DPAD_CENTER); } });
        }
        v.addView(opciones);
        LinearLayout pie = new LinearLayout(c);
        pie.setGravity(Gravity.CENTER_VERTICAL);
        v.addView(pie, new LinearLayout.LayoutParams(-2, -2));
        ayuda = texto(c, pie, 17, Ui.TEXTO);
        engranaje = new android.widget.ImageView(c);
        engranaje.setImageResource(R.drawable.i_ajustes);
        engranaje.setContentDescription(t(R.string.ajustes));
        LinearLayout.LayoutParams pg = new LinearLayout.LayoutParams(dp(56), dp(51));
        pg.leftMargin = dp(10);
        pie.addView(engranaje, pg);
        enEngranaje = false;
        ayuda.setTypeface(Ui.redonda(c));
        f.addView(v, new FrameLayout.LayoutParams(-1, -1));
        if (faltaIntro && encendido && Ui.Intro.permitida(c)) {
            final FrameLayout marco = f;
            intro = new Ui.Intro(c, energia, new Runnable() { @Override public void run() {
                if (intro == null) return;
                marco.removeView(intro);
                intro = null;
                faltaIntro = false;
            } });
            f.addView(intro, new FrameLayout.LayoutParams(-1, -1));
        }
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1, a.tipoVentana(),
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.OPAQUE);
        lp.setTitle("TV Timer");
        wm(a).addView(f, lp);
        capa = f;
        puesta = SystemClock.elapsedRealtime();
        Registro.nota("aparece el bloqueo: " + MOTIVOS[tipo] + ", en " + a.getClass().getSimpleName() + (encendido ? ", por encendido" : ""));
        if (tipo != datos.p.getInt("bloqueoTipo", -1) || !datos.p.contains("bloqueoDesde")) datos.p.edit().putInt("bloqueoTipo", tipo).putLong("bloqueoDesde", ahora()).apply();
        // Si el bloqueo es el mismo y solo se redibuja, sigue contando desde la última tecla.
        if (quieto == 0 || tipo != tipoCapa) quieto = SystemClock.elapsedRealtime();
        dueno = a;
        tipoCapa = tipo;
        f.requestFocus();
        audio.requestAudioFocus(foco, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        pausar();
    }

    private static final int TENUE = 0xFF46525B;

    int minutosReposo() { return datos.p.getInt("reposo", 2); }

    /**
     * Cuida la pantalla si nadie toca el control. Primero la deja negra con la hora tenue, que cambia de lugar cada minuto;
     * después, negra del todo, y pide el apagado al TV. El negro apaga los puntos en OLED y baja la luz en LED con atenuación por zonas.
     */
    private void descansar(Anfitrion a) {
        if (capa == null) return;
        long e = SystemClock.elapsedRealtime();
        if (intro != null || !energia.isInteractive()) quieto = e;
        int x = Equipo.reposo(e - quieto, minutosReposo());
        if (x == 0) { if (fase > 0) despertar(); return; }
        if (reposo == null) {
            final FrameLayout r = reposo = new FrameLayout(tele);
            r.setBackgroundColor(0xFF000000);
            horaTenue = new TextView(tele);
            horaTenue.setTypeface(Ui.redonda(tele));
            horaTenue.setTextSize(20);
            horaTenue.setTextColor(TENUE);
            horaTenue.setPadding(dp(18), 0, 0, 0);
            // Icono en negativo: solo trazos encendidos sobre negro.
            android.widget.ImageView n = new android.widget.ImageView(tele);
            n.setImageResource(R.drawable.icono_negativo);
            n.setColorFilter(TENUE);
            grupoTenue = new LinearLayout(tele);
            grupoTenue.setGravity(Gravity.CENTER_VERTICAL);
            grupoTenue.addView(n, new LinearLayout.LayoutParams(dp(101), dp(110)));
            grupoTenue.addView(horaTenue, new LinearLayout.LayoutParams(-2, -2));
            r.addView(grupoTenue, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT));
            capa.addView(r, new FrameLayout.LayoutParams(-1, -1));
            r.setAlpha(x == 2 ? 1 : 0);
            // Al terminar se oculta lo de abajo, y con eso se detienen las animaciones.
            r.animate().alpha(1).setDuration(2000).withEndAction(new Runnable() { @Override public void run() { if (reposo == r) centro.setVisibility(View.INVISIBLE); } });
        }
        if (x == 1) {
            android.text.SpannableString s = new android.text.SpannableString(horaTexto(ahora()) + "\n" + mensaje.getText() + (hoyHorario == null ? "" : "\n" + t(R.string.h_hoy, hoyHorario)));
            s.setSpan(new android.text.style.RelativeSizeSpan(1.9f), 0, 5, 0);
            horaTenue.setText(s);
            grupoTenue.setTranslationX(dp(48) + Equipo.lugar(e / 60000, false) * Math.max(0, capa.getWidth() - dp(96) - grupoTenue.getWidth()));
            grupoTenue.setTranslationY(dp(27) + Equipo.lugar(e / 60000, true) * Math.max(0, capa.getHeight() - dp(54) - grupoTenue.getHeight()));
        }
        if (x == fase) return;
        fase = x;
        if (x == 2) {
            grupoTenue.setVisibility(View.GONE);
            if (!a.apagar()) Log.i("TVTimer", "este servicio no puede apagar el TV; queda en negro");
        }
    }

    private void despertar() {
        quieto = SystemClock.elapsedRealtime();
        if (fase == 0 || capa == null) return;
        fase = 0;
        centro.setVisibility(View.VISIBLE);
        if (reposo != null) { reposo.animate().cancel(); capa.removeView(reposo); reposo = null; }
        actualizar();
    }

    private String hora(int m) { return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60); }

    private String franja(int[] g) {
        if (g[4] == 0) return t(R.string.h_nada);
        if (g[2] == 0 && g[3] == 1440) return t(R.string.h_todo);
        return g[2] == 0 ? t(R.string.h_hasta, hora(g[3])) : g[3] == 1440 ? t(R.string.h_desde, hora(g[2])) : t(R.string.h_de, hora(g[2]), hora(g[3]));
    }

    private String nombreDia(int d) {
        Locale l = new Locale(t(R.string.k_codigo));
        SimpleDateFormat f = new SimpleDateFormat("EEE", l);
        f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
        // El 5 de enero de 1970 fue lunes.
        String s = f.format(new Date((d + 4) * Reglas.DIA)).replace(".", "");
        return s.substring(0, 1).toUpperCase(l) + s.substring(1);
    }

    /** En inglés los días van siempre con mayúscula. */
    private String minuscula(String d) { Locale l = new Locale(t(R.string.k_codigo)); return l.getLanguage().equals("en") ? d : d.toLowerCase(l); }

    /** Una tarjeta por cada grupo de días con el mismo horario; la de hoy va resaltada. */
    private void ponerHorario(int hoy) {
        tarjetas.removeAllViews();
        List<int[]> s = reglas.semanal(tipoCapa == Reglas.APP ? app : null);
        for (int[] g : s) {
            boolean es = hoy >= g[0] && hoy <= g[1];
            String f = franja(g), lim = g[4] > 0 ? "  \u00b7  " + Equipo.breve(g[4]) : "";
            if (es) hoyHorario = f + lim;
            String n = g[0] == 0 && g[1] == 6 ? t(R.string.h_dias) : g[0] == g[1] ? nombreDia(g[0]) : t(R.string.h_de, nombreDia(g[0]), minuscula(nombreDia(g[1])));
            tarjeta(n + (s.size() > 4 ? lim.replace("  ", " ") : lim), f, es, s.size() > 4);
        }
        // Sin horario ni límite se muestra lo visto hoy.
        if (s.size() == 1 && s.get(0)[2] == 0 && s.get(0)[3] == 1440 && s.get(0)[4] < 0) {
            tarjetas.removeAllViews();
            hoyHorario = null;
            long y = 0;
            String mas = null;
            for (Map.Entry<String, Long> u : reglas.usado.entrySet()) {
                if (esYoutube(u.getKey())) y += u.getValue();
                else if (!u.getKey().equals(cx.getPackageName()) && (mas == null || u.getValue() > Reglas.de(reglas.usado, mas))) mas = u.getKey();
            }
            tarjeta(t(R.string.usado_hoy), Equipo.breve((int) (reglas.usadoTv / Reglas.MIN)), false, false);
            if (y >= Reglas.MIN) tarjeta("YouTube", Equipo.breve((int) (y / Reglas.MIN)), false, false);
            if (mas != null && Reglas.de(reglas.usado, mas) >= Reglas.MIN) tarjeta(nombre(mas), Equipo.breve((int) (Reglas.de(reglas.usado, mas) / Reglas.MIN)), false, false);
            tarjeta(t(R.string.h_titulo), t(R.string.h_todo), false, false);
        }
    }

    private void tarjeta(String arriba, String abajo, boolean hoy, boolean chica) {
        LinearLayout x = new LinearLayout(tele);
        x.setOrientation(LinearLayout.VERTICAL);
        x.setGravity(Gravity.CENTER_HORIZONTAL);
        x.setPadding(dp(8), dp(6), dp(8), dp(8));
        x.setMinimumWidth(dp(chica ? 116 : 196));
        android.graphics.drawable.GradientDrawable b = Ui.caja(tele, Ui.TARJETA, 14);
        if (hoy) b.setStroke(dp(2), Ui.ACENTO);
        x.setBackground(b);
        for (int i = 0; i < 2; i++) {
            TextView y = texto(tele, x, chica ? (i == 0 ? 13 : 15) : (i == 0 ? 15 : 18), i == 0 ? (hoy ? Ui.ACENTO : Ui.SUAVE) : Ui.TEXTO);
            y.setText(i == 0 ? arriba : abajo);
            y.setPadding(0, 0, 0, 0);
            y.setMaxLines(1);
            y.setEllipsize(android.text.TextUtils.TruncateAt.END);
            y.setMaxWidth(dp(chica ? 116 : 210));
            y.setTypeface(Ui.redonda(tele));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = p.rightMargin = dp(4);
        tarjetas.addView(x, p);
    }

    private TextView texto(Context c, LinearLayout v, int sp, int color) {
        TextView t = new TextView(c);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(10), dp(14), dp(10));
        // En una columna, addView sin medidas estira el texto a todo el ancho.
        v.addView(t, new LinearLayout.LayoutParams(-2, -2));
        return t;
    }

    private void quitarCapa() {
        if (capa == null) return;
        Registro.nota("se retira el bloqueo: " + MOTIVOS[tipoCapa] + ", ahora toca " + MOTIVOS[tipo]);
        try { wm(dueno).removeViewImmediate(capa); } catch (RuntimeException e) { Registro.error("quitar", e); }
        capa = null;
        dueno = null;
        intro = null;
        reposo = null;
        fase = 0;
        Ui.tema(claro());
        audio.abandonAudioFocus(foco);
    }

    /** El servicio se cierra: retira sus ventanas. */
    void soltar(Anfitrion a) {
        if (dueno == a) quitarCapa();
        if (duenoBanner == a) quitarBanner();
        if (duenoCrono == a) quitarCronometro();
    }

    private String t(int id, Object... v) { return Idioma.t(cx, id, v); }

    String nombre(String p) {
        try {
            PackageManager m = cx.getPackageManager();
            return m.getApplicationLabel(m.getApplicationInfo(p, 0)).toString();
        } catch (PackageManager.NameNotFoundException e) { return p; }
    }

    private String reapertura(long t, boolean abre) {
        long d = Reglas.div(t + reglas.zona, Reglas.DIA) - Reglas.div(ahora() + reglas.zona, Reglas.DIA);
        SimpleDateFormat f = new SimpleDateFormat("HH:mm", Locale.ROOT);
        f.setTimeZone(zona());
        String h = f.format(new Date(t));
        if (d <= 0) return t(abre ? R.string.abre_hoy : R.string.vuelve_hoy, h);
        if (d == 1) return t(abre ? R.string.abre_manana : R.string.vuelve_manana, h);
        return Idioma.n(cx, R.plurals.vuelve_dias, (int) d, (int) d, h);
    }

    private String frase(int i) {
        String[] f = Idioma.de(cx).getStringArray(R.array.k_frases);
        return f[(desde + i) % f.length];
    }

    String horaTexto(long t) {
        SimpleDateFormat f = new SimpleDateFormat("HH:mm", Locale.ROOT);
        f.setTimeZone(zona());
        return f.format(new Date(t));
    }

    String fechaTexto(long t) {
        Locale l = new Locale(t(R.string.k_codigo));
        SimpleDateFormat f = new SimpleDateFormat(t(R.string.k_fecha), l);
        f.setTimeZone(zona());
        String s = f.format(new Date(t));
        return s.substring(0, 1).toUpperCase(l) + s.substring(1);
    }

    private void actualizar() {
        Ui.tema(capaClara);
        long t = ahora(), e = SystemClock.elapsedRealtime(), hasta = reglas.abre(t, tipo, tipo == Reglas.APP ? app : null);
        String s = "", m;
        if (tipo == Reglas.MANUAL && encendido) m = t(pin.esReto() ? R.string.k_encender_op : R.string.k_encender);
        else if (tipo == Reglas.MANUAL || hasta < 0) m = t(R.string.pide_adulto);
        else m = reapertura(hasta, tipo == Reglas.SUENO);
        if (tipo == Reglas.MANUAL) s = t(R.string.tv_bloqueado);
        else if (tipo == Reglas.CICLO) s = t(R.string.fin_youtube);
        else if (tipo == Reglas.SUENO) s = t(R.string.hora_dormir);
        else if (tipo == Reglas.TV) s = t(R.string.fin_tv);
        else if (tipo == Reglas.APP) s = t(reglas.limiteApp(t, app) == 0 ? R.string.app_bloqueada : R.string.fin_app, nombre(app));
        else if (tipo == Reglas.MANIPULADO) s = t(R.string.permiso_quitado);
        // Los niños leen el globo; el detalle va debajo.
        String g = s;
        if (tipo == Reglas.SUENO) g = t(R.string.k_dormir);
        else if (tipo == Reglas.MANUAL) { int i = escena.actual(); g = i == 0 ? t(encendido ? R.string.k_hola : R.string.k_adulto) : frase(i - 1); }
        else if (tipo == Reglas.TV || tipo == Reglas.APP) g = t(R.string.k_hoy) + "\n" + frase(escena.actual());
        else if (tipo == Reglas.CICLO) g = t(R.string.k_pausa) + "\n" + frase(escena.actual());
        globo.setText(g);
        String hm = horaTexto(t), sg = String.format(Locale.ROOT, ":%02d", Reglas.div(t, 1000) % 60);
        // Los segundos van más pequeños: se lee primero la hora.
        android.text.SpannableString reloj = new android.text.SpannableString(hm + sg);
        reloj.setSpan(new android.text.style.RelativeSizeSpan(.55f), hm.length(), hm.length() + sg.length(), 0);
        hora.setText(reloj);
        fecha.setText(fechaTexto(t));
        mensaje.setText(m);
        falta.setVisibility(hasta > t ? View.VISIBLE : View.GONE);
        if (hasta > t) falta.setText(t(R.string.abre_en, Motor.cuenta(hasta - t)));
        // Solo el descanso de YouTube tiene una duración conocida. Si termina de noche, abre por la mañana y la barra no aplica.
        barra.setVisibility(tipo == Reglas.CICLO && hasta == t + reglas.motor.restante ? View.VISIBLE : View.GONE);
        barra.poner(reglas.motor.restante / (float) Math.max(reglas.motor.total > 0 ? reglas.motor.total : reglas.motor.bloqueo, 1));
        // Por qué está bloqueado. El descanso ya lo dice con la barra, y dormir, con el globo.
        long desde = datos.p.getLong("bloqueoDesde", t);
        tiempo.setText(tipo != Reglas.MANUAL ? s : encendido ? t(R.string.h_encendido) : t(R.string.h_desde_las, horaTexto(desde)));
        tiempo.setVisibility(tipo == Reglas.CICLO || tipo == Reglas.SUENO || tipo == Reglas.MANIPULADO ? View.GONE : View.VISIBLE);
        // Mueve el contenido unos puntos cada minuto para no marcar la pantalla en bloqueos largos.
        long min = e / 60000;
        centro.setTranslationX(dp((int) (min % 5 - 2) * 6));
        centro.setTranslationY(dp((int) (min / 5 % 5 - 2) * 3));

        boolean p = pin.getVisibility() == View.VISIBLE, o = opciones.getVisibility() == View.VISIBLE;
        if ((o || (p && !encendido)) && e - ultimaTecla > (p && pin.esReto() ? 90000 : 20000)) { pin.setVisibility(View.GONE); opciones.setVisibility(View.GONE); p = o = false; }
        barraHora.setVisibility(p && pin.esReto() && pin.conNumeros() ? View.GONE : View.VISIBLE);
        int hoy = Reglas.semana(Reglas.div(t + reglas.zona, Reglas.DIA));
        int clave = hoy + 7 * (int) (reglas.usadoTv / Reglas.MIN);
        if (clave != diaHorario) { diaHorario = clave; ponerHorario(hoy); }
        // Con el PIN abierto solo cabe el horario de hoy; con la operación, ninguno.
        tarjetas.setVisibility(p || o ? View.GONE : View.VISIBLE);
        String regla = tipo == Reglas.CICLO ? t(R.string.h_ciclo, Equipo.breve((int) (reglas.motor.limite / Reglas.MIN)), Equipo.breve((int) (reglas.motor.bloqueo / Reglas.MIN))) : "";
        String cab = hoyHorario == null && (p || o || regla.length() == 0) ? "" : p || o ? t(R.string.h_hoy, hoyHorario) : (hoyHorario == null ? "" : t(R.string.h_titulo) + "  \u00b7  ") + (regla.length() > 0 ? regla : t(R.string.h_visto, Equipo.breve((int) (reglas.usadoTv / Reglas.MIN))));
        tituloHorario.setText(cab);
        tituloHorario.setVisibility(cab.length() == 0 || (p && pin.esReto()) ? View.GONE : View.VISIBLE);
        if (intentos.espera(e) > 0) ayuda.setText(t(pin.esReto() ? R.string.op_espera : R.string.pin_espera, Equipo.corto(intentos.espera(e) * 1000L)));
        else if (o) ayuda.setText(t(R.string.elige));
        else if (p) ayuda.setText((pinMal ? t(pin.esReto() ? R.string.op_mal : R.string.pin_mal) + ". " : "") + t(pin.esReto() ? R.string.ayuda_op : R.string.ayuda_pin));
        else ayuda.setText(t(pin.esReto() ? R.string.k_padres_op : R.string.k_padres) + (soloApp() ? "  \u00b7  " + t(R.string.ir_inicio) : ""));
        ayuda.setBackground(p || o ? null : Ui.boton(tele, Ui.BOTON, Ui.BOTON2));
        ayuda.setPadding(dp(24), dp(12), dp(24), dp(p || o ? 12 : 16));
        engranaje.setVisibility(p || o || intentos.espera(e) > 0 ? View.GONE : View.VISIBLE);
        engranaje.setBackground(enEngranaje ? Ui.boton(tele, Ui.LUZ, 0xFFD99A2B) : Ui.boton(tele, Ui.BOTON, Ui.BOTON2));
        engranaje.setPadding(dp(13), dp(10), dp(13), dp(14));
        engranaje.setColorFilter(enEngranaje ? Ui.TINTA : Ui.TEXTO);
        for (int i = 0; i < EXTRA.length; i++) {
            TextView x = (TextView) opciones.getChildAt(i);
            x.setBackground(i == opcion ? Ui.boton(tele, Ui.LUZ, 0xFFD99A2B) : Ui.boton(tele, Ui.BOTON, Ui.BOTON2));
            x.setTextColor(i == opcion ? Ui.TINTA : Ui.TEXTO);
            x.setScaleX(i == opcion ? 1.05f : 1);
            x.setScaleY(i == opcion ? 1.05f : 1);
        }
    }

    /** Un clic o un toque hace lo mismo que la tecla. */
    private void pulsar(int k) { tecla(new KeyEvent(KeyEvent.ACTION_DOWN, k)); }

    /** Mientras hay bloqueo consume todo menos encendido y volumen. */
    boolean tecla(KeyEvent ev) {
        int k = ev.getKeyCode();
        if (k == KeyEvent.KEYCODE_POWER || k == KeyEvent.KEYCODE_SLEEP || k == KeyEvent.KEYCODE_WAKEUP
                || k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN || k == KeyEvent.KEYCODE_VOLUME_MUTE) return false;
        if (ev.getAction() != KeyEvent.ACTION_DOWN || capa == null) return true;
        // Cualquier botón salta la entrada.
        if (intro != null) { intro.terminar(); return true; }
        long e = SystemClock.elapsedRealtime();
        // Con la pantalla en negro, el primer botón solo la enciende.
        if (fase > 0) { despertar(); return true; }
        quieto = e;
        boolean p = pin.getVisibility() == View.VISIBLE, o = opciones.getVisibility() == View.VISIBLE;
        if (soloApp() && (k == KeyEvent.KEYCODE_HOME || (k == KeyEvent.KEYCODE_BACK && !p && !o))) {
            final Anfitrion a = dueno;
            h.post(new Runnable() { @Override public void run() { quitarCapa(); a.inicio(); } });
            return true;
        }
        // Mantener pulsado OK o un número no debe completar el PIN.
        if (ev.getRepeatCount() > 0 && k != KeyEvent.KEYCODE_DPAD_UP && k != KeyEvent.KEYCODE_DPAD_DOWN) return true;
        if (intentos.espera(e) > 0) return true;
        ultimaTecla = e;
        if (o) {
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) opcion = Math.max(0, opcion - 1);
            else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) opcion = Math.min(EXTRA.length - 1, opcion + 1);
            else if (k == KeyEvent.KEYCODE_BACK) opciones.setVisibility(View.GONE);
            else if (PinVista.esOk(k)) { conceder(EXTRA[opcion]); return true; }
        } else if (!p) {
            if (k == KeyEvent.KEYCODE_DPAD_RIGHT || k == KeyEvent.KEYCODE_DPAD_LEFT) enEngranaje = k == KeyEvent.KEYCODE_DPAD_RIGHT;
            else if (k == KeyEvent.KEYCODE_MENU || k == KeyEvent.KEYCODE_SETTINGS || (enEngranaje && PinVista.esOk(k))) { abrirAjustes(); return true; }
            else if (PinVista.esOk(k)) { pinMal = false; pin.limpiar(); pin.setVisibility(View.VISIBLE); }
        } else if (k == KeyEvent.KEYCODE_BACK) {
            pin.setVisibility(View.GONE);
        } else if (pin.tecla(k)) {
            pinMal = !probar(pin);
            if (!pinMal) {
                opcion = encendido ? EXTRA.length - 1 : 0;
                pin.setVisibility(View.GONE);
                opciones.setVisibility(View.VISIBLE);
            } else {
                pin.limpiar();
                if (intentos.espera(e) > 0) pin.setVisibility(View.GONE);
            }
        }
        actualizar();
        return true;
    }

    private void conceder(long ms) {
        long t = ahora();
        // Se vuelve a decidir para que "hasta" corresponda al bloqueo visible.
        if (reglas.decidir(t, app, esYoutube(app)) == tipoCapa) reglas.extra(tipoCapa, app, ms, t);
        enlace.evento("extra", MOTIVOS[tipoCapa], (int) (ms < 0 ? -1 : ms / Reglas.MIN));
        encendido = false;
        datos.p.edit().putBoolean("encendido", false).apply();
        guardar();
        // Fuera del despacho de la tecla, para no retirar la vista que la procesa.
        h.post(new Runnable() { @Override public void run() { quitarCapa(); } });
    }
}
