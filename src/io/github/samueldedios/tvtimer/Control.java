// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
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
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;

import java.io.File;
import java.math.BigInteger;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.RSAKeyGenParameterSpec;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Une las reglas con el TV: cada segundo mira qué app se ve, cuenta el tiempo y decide si avisar o
 * bloquear. Es único por proceso y solo se usa desde el hilo principal; la red ({@link Enlace}) y
 * la depuración ({@link Adb}) trabajan en otros hilos y vuelven a este con un Handler.
 */
final class Control {
    private static Control unico;

    static Control de(Context c) {
        if (unico == null) unico = new Control(c.getApplicationContext());
        return unico;
    }

    final Datos datos;
    final Reglas reglas = new Reglas();
    final Enlace enlace;
    final Panel panel;
    final PantallaBloqueo bloqueo = new PantallaBloqueo(this);
    final AvisosEnPantalla avisos = new AvisosEnPantalla(this);
    final Diagnostico diagnostico = new Diagnostico(this);
    final Historial historial;
    final Capturas capturas;
    final Mando mando;
    final Clima clima;
    final Hora hora;
    private final Reloj reloj = new Reloj();
    final Context contexto;

    /** Contexto con las medidas de esta pantalla; se usa para dibujar. */
    final Context contextoTele;

    final AudioManager audio;
    final PowerManager energia;
    private final MediaSessionManager medios;
    final Handler principal = new Handler(Looper.getMainLooper());
    private final Map<String, Integer> estados = new HashMap<String, Integer>();

    // Preferencias de contenido
    boolean sinShorts;
    int modoCanales;
    Set<String> canales, vistos;

    /** Lo que suena en la app visible; solo se llena si las capturas están activas. */
    String titulo = "", canal = "";

    Bitmap caratula;

    /** La app visible está reproduciendo algo. */
    boolean suena;

    /** Ya se avisó en este encendido que se guardan capturas. */
    boolean avisoCapturas;

    /** Última vez que alguien pidió la vista en vivo; se escribe desde los hilos del servidor. */
    volatile long mirado;

    private long avisoVivo;

    private int pasos;
    String app = "", appAviso = "";
    private long quedaba = Reglas.INF, contenidoHasta;

    int tipo;
    final Intentos intentos = new Intentos();
    boolean protector, vioApagado;

    /** El bloqueo manual vigente es el del encendido: muestra el PIN ya abierto. */
    boolean encendido;

    final Ingreso ingreso = new Ingreso();

    /** Falta mostrar la entrada animada de este encendido. */
    boolean faltaIntro;

    /**
     * Al apagarse había un bloqueo por tiempo. Si termina antes de prender el TV, entonces sí se
     * pide el PIN.
     */
    private boolean pendiente;

    /** App que quedó detrás de la pantalla propia. */
    private String tapada = "";

    private volatile Set<String> inicios;
    private long calladoDesde, tapadoEn;
    private boolean vioAjustes;
    private long ajustesDesde;

    private Control(Context c) {
        contexto = c;
        diagnostico.iniciarRegistro();
        contextoTele = Ui.tele(c);
        datos = new Datos(c);
        diagnostico.registrarCierres();
        audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        energia = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        medios = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
        reloj.desfase = datos.prefs.getLong("desfase", 0);
        reloj.minima = datos.prefs.getLong("ultimaHora", 0);
        datos.cargar(reglas);
        Ui.tema(false, colorTv());
        cargarContenido();
        descontarInicio();
        enlace = new Enlace(c, this);
        panel = new Panel(c, this);
        historial = new Historial(new File(c.getFilesDir(), "historial"));
        capturas = new Capturas(this);
        Equipo.doce = datos.prefs.getInt("formatoHora", 0) == 1;
        clima = new Clima(this);
        hora = new Hora(this);
        mando = new Mando(this);
        cargarIngreso();
        long t = ahora();
        reglas.motor.reanudar(t, SystemClock.elapsedRealtime());
        intentos.fallos = datos.prefs.getInt("fallosPin", 0);
        intentos.retomar(datos.prefs.getLong("esperaPin", 0), t, SystemClock.elapsedRealtime());
        // El protector de pantalla no cambia la app en primer plano; sin esto seguiría contando.
        IntentFilter f = new IntentFilter(Intent.ACTION_DREAMING_STARTED);
        f.addAction(Intent.ACTION_DREAMING_STOPPED);
        f.addAction(Intent.ACTION_SCREEN_OFF);
        f.addAction(Intent.ACTION_SCREEN_ON);
        c.registerReceiver(
                new BroadcastReceiver() {
                    @Override
                    public void onReceive(Context x, Intent i) {
                        protector = Intent.ACTION_DREAMING_STARTED.equals(i.getAction());
                        // Se bloquea al apagar, no al encender, para que la pantalla ya esté puesta
                        // cuando el TV despierte.
                        Registro.nota(
                                "aviso "
                                        + String.valueOf(i.getAction())
                                                .replace("android.intent.action.", ""));
                        boolean apaga = Intent.ACTION_SCREEN_OFF.equals(i.getAction()),
                                prende = Intent.ACTION_SCREEN_ON.equals(i.getAction());
                        // Si la app empezó con la pantalla apagada, no vio el apagado y se bloquea
                        // al encender.
                        if (alEncender() == 2 && (apaga || (prende && !vioApagado))) {
                            bloquearEncendido();
                        }
                        if (apaga || prende) vioApagado = apaga;
                        if (apaga) {
                            historial.cortar();
                            historial.guardar();
                        }
                        if (prende) {
                            avisoCapturas = false;
                            // La app que quedó detrás puede retomar el video al encender.
                            calladoDesde = tapadoEn = 0;
                        }
                        if (prende && bloqueo.intro != null) {
                            if (porRehacer()) rehacer();
                            if (bloqueo.intro != null) bloqueo.intro.invalidate();
                        }
                        if (prende || Intent.ACTION_DREAMING_STOPPED.equals(i.getAction())) {
                            bloqueo.despertar();
                        }
                    }
                },
                f);
        encendido = reglas.manual && datos.prefs.getBoolean("encendido", false);
        long latido = datos.prefs.getLong("latido", -1), e = SystemClock.elapsedRealtime();
        if (Build.VERSION.SDK_INT >= 24) arranque();
        if (Reglas.trasCorte(alEncender(), latido, e)) bloquearEncendido();
        mando.revisar();
    }

    /** La app se inició por el repaso o por la red, no por el aviso de encendido del TV. */
    static void otraVia(Context c) {
        boolean nueva = !Vigia.vivo;
        Control k = de(c);
        if (nueva && Build.VERSION.SDK_INT >= 24) {
            k.datos.prefs.edit().putInt("inicioOtro", k.numero()).apply();
        }
    }

    static boolean esYoutube(String p) {
        return Equipo.esYoutube(p);
    }

    void cargarContenido() {
        sinShorts = datos.prefs.getBoolean("sinShorts", false);
        modoCanales = datos.prefs.getInt("modoCanales", 0);
        canales = datos.conjunto("canales");
        vistos = datos.conjunto("vistos");
    }

    /** Reconoce por el nombre las copias de SmartTube o TizenTube con otro identificador. */
    void reconocer(String p) {
        if (p.length() > 0 && !Equipo.esYoutube(p) && Equipo.nombreYoutube(nombre(p))) {
            Equipo.POR_NOMBRE.add(p);
        }
    }

    private boolean auto(String k) {
        return Settings.Global.getInt(contexto.getContentResolver(), k, 1) == 1;
    }

    /** Hora protegida contra cambios manuales del reloj y de la zona horaria. */
    long ahora() {
        boolean auto = auto("auto_time"), manual = hora.fuente() == Hora.MANUAL;
        if (!auto || !manual) reloj.minima = 0;
        long t =
                reloj.ahora(
                        System.currentTimeMillis(),
                        SystemClock.elapsedRealtime(),
                        // Al reiniciar, hasta tener la hora propia vale la que se guardó.
                        auto && !manual);
        String z = datos.prefs.getString("zona", null);
        // Una zona nueva solo se acepta cuando un adulto entra con PIN: cambiarla adelantaría el
        // día.
        if (z == null) fijarZona();
        reglas.zona = zona().getOffset(t);
        return t;
    }

    /** La que eligió un adulto o, si no, la del TV. */
    TimeZone zona() {
        String z = hora.zona();
        if (z.length() > 0) return TimeZone.getTimeZone(z);
        return TimeZone.getTimeZone(datos.prefs.getString("zona", TimeZone.getDefault().getID()));
    }

    private void fijarZona() {
        datos.prefs.edit().putString("zona", TimeZone.getDefault().getID()).apply();
    }

    /** Un adulto entró con PIN: se acepta la hora que muestra el TV. */
    void aceptarHora() {
        if (!hora.propia()) reloj.desfase = 0;
        fijarZona();
    }

    /** La hora verdadera, de un servidor o puesta por un adulto: desde aquí avanza sola. */
    void corregirHora(long real) {
        long antes = ahora();
        reloj.fijar(real, SystemClock.elapsedRealtime());
        corrida(antes);
    }

    /** Vuelve a la que muestra el TV. */
    void horaDelTv() {
        long antes = ahora();
        reloj.soltar();
        corrida(antes);
    }

    void cambioZona() {
        reglas.corregirHora(ahora(), 0);
        guardar();
    }

    private void corrida(long antes) {
        long t = ahora(), delta = t - antes;
        // Un par de segundos no mueve nada: es lo normal en cada consulta.
        if (Math.abs(delta) > 2000) {
            Registro.nota("hora: se corrige en " + delta / 1000 + " s");
            reglas.corregirHora(t, delta);
            if (this.antes != null && this.antes.suspendido > 0) this.antes.suspendido += delta;
            if (ingreso.proxima > 0 && ingreso.proxima != Long.MAX_VALUE) ingreso.proxima += delta;
        }
        guardar();
    }

    int alEncender() {
        return datos.prefs.getInt("alEncender", 2);
    }

    int numero() {
        return Settings.Global.getInt(contexto.getContentResolver(), "boot_count", 0);
    }

    String version() {
        try {
            return contexto.getPackageManager()
                    .getPackageInfo(contexto.getPackageName(), 0)
                    .versionName;
        } catch (PackageManager.NameNotFoundException e) {
            return "?";
        }
    }

    /** Clave propia para la depuración local; se crea una vez y no sale de la app. */
    Adb adb() throws GeneralSecurityException {
        String n = datos.prefs.getString("adbN", null), d = datos.prefs.getString("adbD", null);
        if (n == null || d == null) {
            KeyPairGenerator g = KeyPairGenerator.getInstance("RSA");
            g.initialize(new RSAKeyGenParameterSpec(2048, BigInteger.valueOf(65537)));
            KeyPair k = g.generateKeyPair();
            n = ((RSAPublicKey) k.getPublic()).getModulus().toString(16);
            d = ((RSAPrivateKey) k.getPrivate()).getPrivateExponent().toString(16);
            datos.prefs.edit().putString("adbN", n).putString("adbD", d).apply();
        }
        return new Adb(new BigInteger(n, 16), new BigInteger(d, 16));
    }

    /** Android avisó que el TV terminó de arrancar. */
    void avisoArranque() {
        if (Build.VERSION.SDK_INT >= 24) datos.prefs.edit().putInt("inicioAviso", numero()).apply();
        arranque();
    }

    int inicio() {
        if (Build.VERSION.SDK_INT < 24) return 0;
        if (datos.prefs.getInt("inicioAviso", -1) != numero()
                && datos.prefs.getInt("inicioOtro", -1) == numero()
                && datos.prefs.getInt("inicioBase", -1) != numero()) {
            return 3;
        }
        return Reglas.inicio(
                datos.prefs.getInt("inicioBase", numero()),
                datos.prefs.getInt("inicioAviso", -1),
                numero(),
                SystemClock.elapsedRealtime());
    }

    /**
     * Se llama al crear el proceso y al recibir el aviso de arranque; solo actúa una vez por
     * arranque.
     */
    private void arranque() {
        if (Build.VERSION.SDK_INT >= 24 && !datos.prefs.contains("inicioBase")) {
            datos.prefs.edit().putInt("inicioBase", numero()).apply();
        }
        int visto = datos.prefs.getInt("arranque", -1);
        int actual = Build.VERSION.SDK_INT >= 24 ? numero() : visto + 1;
        if (visto == actual) return;
        datos.prefs.edit().putInt("arranque", actual).apply();
        if (Reglas.pedirAlArrancar(alEncender(), visto, actual)) bloquearEncendido();
    }

    /** El bloqueo pasa a ser el que un adulto pidió desde el menú. */
    void sinEncendido() {
        encendido = false;
        datos.prefs.edit().putBoolean("encendido", false).apply();
    }

    private void bloquearEncendido() {
        bloquearEncendido(true);
    }

    /** entrada: con la animación del encendido, si está activada. */
    private void bloquearEncendido(boolean entrada) {
        antes = null;
        if (!datos.hayPin() || !Permisos.configurada(contexto, datos)) return;
        if (reglas.conCandado()) {
            trasCandado(true);
            // Quien vuelva a encender puede ser otro: al abrirse, se pregunta.
            ingreso.quien = "";
            ingreso.sesion = false;
            guardarIngreso();
            Registro.nota("encendido: sigue el candado de un adulto");
            return;
        }
        // El turno de un padre no pasa de un encendido a otro: el siguiente puede ser un niño.
        if (ingreso.padre) {
            Registro.nota("encendido: termina el turno del padre");
            reglas.suspender(ahora(), 0);
        }
        if (reglas.suspendida(ahora())) {
            pendiente = false;
            Registro.nota("encendido: la protección está suspendida");
            return;
        }
        if (conIngreso()) {
            ingreso.encender();
            guardarIngreso();
        }
        // Apagar y prender no reemplaza lo que ya estaba en curso: se conserva su pantalla, su
        // cuenta y desde cuándo.
        if (reglas.manual && !encendido) {
            Registro.nota("encendido: sigue el bloqueo de un adulto");
            return;
        }
        int v = reglas.vigente(ahora());
        if (v != Reglas.LIBRE) {
            pendiente = true;
            Registro.nota("encendido: sigue el bloqueo en curso, " + Reglas.MOTIVOS[v]);
            return;
        }
        pendiente = false;
        reglas.bloquearAlEncender();
        encendido = true;
        bloqueo.quieto = SystemClock.elapsedRealtime();
        faltaIntro = entrada && datos.prefs.getBoolean("intro", true);
        // Si ya había un bloqueo en pantalla, se rehace con la entrada.
        if (faltaIntro && bloqueo.capa != null && bloqueo.intro == null) {
            tipo = Reglas.MANUAL;
            rehacer();
        }
        datos.prefs.edit().putBoolean("encendido", true).apply();
        guardar();
    }

    /** Arma otra vez el bloqueo que está en pantalla. */
    private void rehacer() {
        Anfitrion a = bloqueo.dueno;
        bloqueo.quitarCapa();
        bloqueo.mostrarCapa(a);
        bloqueo.actualizar();
    }

    boolean cubierto() {
        return bloqueo.capa != null;
    }

    void guardar() {
        long t = ahora();
        datos.prefs
                .edit()
                .putLong("ultimaHora", Math.max(t, reloj.minima))
                .putLong("desfase", reloj.desfase)
                .putLong("latido", SystemClock.elapsedRealtime())
                .putInt("latidoN", numero())
                .apply();
        datos.guardar(reglas);
    }

    /** Milisegundos hasta el próximo segundo del reloj, para que los segundos no se salten. */
    long proximoSegundo() {
        return 1005 - (ahora() % 1000 + 1000) % 1000;
    }

    void paso(Anfitrion a, String actual) {
        pasos++;
        hora.revisar();
        // Con la pantalla propia delante, lo que cuenta es la app que quedó detrás.
        if (actual.equals(contexto.getPackageName())
                && Cubierta.puesta()
                && !MainActivity.visible
                && tapada.length() > 0) {
            actual = tapada;
        }
        if (!actual.equals(app)) {
            reconocer(actual);
            if (!esApp(actual) || lanzador(actual) == null) reglas.sistema.add(actual);
            if (bloqueo.capa != null) {
                Registro.nota("cambia la app en pantalla durante el bloqueo: " + actual);
            }
        }
        app = actual;
        boolean activo =
                energia.isInteractive()
                        && !protector
                        && !app.contains("dream")
                        && !app.contains("screensaver");
        boolean yt = esYoutube(app);
        long t = ahora();
        boolean cerrado = reglas.conCandado(),
                termina =
                        reglas.tick(
                                t, SystemClock.elapsedRealtime(), app, activo && esApp(app), yt);
        if (cerrado && !reglas.conCandado()) {
            Registro.nota("candado: se cumplió el tiempo");
            boolean falta = datos.prefs.getBoolean("trasCandado", false);
            if (!volverDelCandado() && falta) bloquearEncendido(false);
            guardar();
        }
        if (termina) {
            // Terminó "un programa más": es el bloqueo de un adulto, y un niño no lo quita
            // eligiendo.
            Registro.nota("termina un programa más");
            salirIngreso();
            sinEncendido();
            guardar();
        }
        if (pendiente) {
            if (reglas.vigente(t) == Reglas.LIBRE) {
                // Si ya se eligió quién ve en este encendido, no se pregunta otra vez.
                boolean falta = ingreso.pregunta;
                String quien = ingreso.quien;
                bloquearEncendido();
                if (!falta && !quien.isEmpty()) entrarNino(quien);
            } else if (energia.isInteractive()) {
                pendiente = false;
            }
        }
        if (tipo == Reglas.SUENO) amanecer(t);
        revisarPadre(a, t);
        revisarSuspension(a, t);
        // Se acabó el tiempo mientras elegía: se muestra ese bloqueo, con su cuenta.
        if (ingreso.bienvenida && reglas.vigente(t) != Reglas.LIBRE) quitarEncendido();
        // Sin preguntar quién va a ver, llegó la hora de dormir con el PIN en pantalla: salen los
        // personajes durmiendo. El PIN sigue ahí con OK, y se pide otra vez por la mañana.
        if (encendido && reglas.manual && !conIngreso() && reglas.vigente(t) == Reglas.SUENO) {
            quitarEncendido();
        }
        tipo = reglas.decidir(t, app, yt);
        if (tipo == Reglas.LIBRE && energia.isInteractive() && cerroApp()) {
            volverBienvenida();
            tipo = reglas.decidir(t, app, yt);
        }
        if (tipo != Reglas.LIBRE && enAjustes()) {
            // Los ajustes piden su propio PIN. El tiempo de bloqueo sigue corriendo.
            if (MainActivity.visible && bloqueo.capa != null) bloqueo.quitarCapa();
            if (MainActivity.visible) Cubierta.cerrar();
            if (pasos % 10 == 0) guardar();
            return;
        }
        // El bloqueo de una sola app deja usar el resto del TV: con Inicio se sale de él.
        boolean todo =
                tipo != Reglas.LIBRE
                        && tipo != Reglas.APP
                        && !(tipo == Reglas.MANIPULADO && !reglas.sinUso);
        if (tipo == Reglas.LIBRE) {
            Cubierta.cerrar();
        } else if (Cubierta.actual != null) {
            faltaIntro = false;
            a = Cubierta.actual;
        }
        if (tipo != Reglas.LIBRE) {
            pasoBloqueado(a, todo);
        } else {
            pasoLibre(a, t, yt, activo);
        }
        if (pasos % 10 == 0) guardar();
        if (pasos % 60 == 0) informar();
        if (pasos % 30 == 0) mando.revisar();
        if (pasos % 5 == 0) mando.prepararVivo();
        anotarHistorial(t, activo);
    }

    /** Alguien tiene abierta la vista en vivo. */
    boolean mirando() {
        return mirado > 0 && SystemClock.elapsedRealtime() - mirado < 15000;
    }

    private long archivado = Long.MIN_VALUE;

    private void anotarHistorial(long t, boolean activo) {
        if (archivado != reglas.dia) {
            archivado = reglas.dia;
            mando.archivar(archivado, reglas.zona);
        }
        historial.quien = personas().id(ingreso.quien);
        if (!activo || (tipo == Reglas.LIBRE && !esApp(app))) {
            historial.cortar();
        } else if (tipo == Reglas.LIBRE) {
            // Los títulos solo se guardan si un adulto lo pidió.
            boolean con = capturas.activas();
            historial.anotar(
                    reglas.dia, t, Historial.USO, app, con ? titulo : "", con ? canal : "");
        } else {
            historial.anotar(reglas.dia, t, Historial.BLOQUEO, Reglas.MOTIVOS[tipo], null, null);
        }
    }

    /** Un adulto bloquea el TV hasta que se ponga el PIN o se quite desde el control web. */
    void bloquear() {
        reglas.unaMas = 0;
        reglas.soltar();
        reglas.manual = true;
        reglas.suspendido = 0;
        salirIngreso();
        finAjustes();
        sinEncendido();
        guardar();
    }

    /**
     * Desde el control de la web, como si se abriera en el inicio del TV: salen los círculos o, si
     * aquí no se pregunta, el PIN. Con TV Timer ya delante no hace nada.
     */
    void abrirTvTimer() {
        if (cubierto() || MainActivity.visible || llamarIngreso()) return;
        try {
            contexto.startActivity(
                    new Intent(contexto, MainActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Registro.error("no se pudo abrir TV Timer", e);
        }
    }

    /**
     * Un adulto cierra el TV con candado aunque al niño le quede tiempo, que no se gasta. min = 0:
     * hasta que lo quite. Se recuerda quién estaba viendo; si aún no se había elegido, se pregunta
     * al terminar.
     */
    void candado(int min) {
        Registro.nota("candado: " + (min > 0 ? min + " min" : "hasta que un adulto lo quite"));
        // Si ya había uno, se cambia la hora y lo pendiente sigue pendiente.
        if (!reglas.conCandado()) trasCandado(encendido || ingreso.pregunta);
        reglas.ponerCandado(ahora(), min * Reglas.MIN);
        antes = null;
        if (ingreso.padre) ingreso.salir();
        ingreso.pregunta = ingreso.bienvenida = false;
        guardarIngreso();
        finAjustes();
        sinEncendido();
        guardar();
    }

    /** Al abrirse el candado hay que hacer lo que se hace al encender: preguntar quién ve. */
    private void trasCandado(boolean si) {
        datos.prefs.edit().putBoolean("trasCandado", si).apply();
    }

    /**
     * Se abrió el candado: vuelve la bienvenida del niño que estaba viendo o, si nadie había
     * elegido, los círculos. Falso si aquí no se pregunta o el niño no entra solo: el TV queda
     * libre.
     */
    private boolean volverDelCandado() {
        trasCandado(false);
        String quien = ingreso.quien;
        if (!conIngreso() || alEncender() == 0 || (!quien.isEmpty() && !ninoSolo())) return false;
        bloquearEncendido(false);
        if (!quien.isEmpty()) entrarNino(quien);
        return true;
    }

    /** Cuánto dura una suspensión, en minutos. */
    int suspension() {
        return datos.prefs.getInt("suspension", 180);
    }

    void ponerSuspension(int min) {
        datos.prefs.edit().putInt("suspension", min).apply();
    }

    /** Un adulto deja el TV sin bloqueos por el tiempo elegido, o los devuelve antes. */
    void suspender(boolean si) {
        int min = si ? suspension() : 0;
        Registro.nota(si ? "protección suspendida, " + min + " min" : "termina la suspensión");
        reglas.suspender(ahora(), min * Reglas.MIN);
        pendiente = false;
        avisoVuelve = false;
        salirIngreso();
        if (si) suceso("extra", "manual", min);
        if (si) sinEncendido();
        guardar();
        if (si) retirarBloqueo();
    }

    // ---- Quién va a ver ----

    /** Al encender se pregunta quién va a ver, antes de la bienvenida. */
    boolean conIngreso() {
        return datos.prefs.getInt("ingreso", 1) == 1;
    }

    /** Al pie del ingreso, en letra tenue, lo que un padre quiere saber de un vistazo. */
    boolean conDatos() {
        return datos.prefs.getInt("datosTv", 1) == 1;
    }

    /** El nombre de la app y su versión, para la última línea de la pantalla principal. */
    String firma() {
        return "TV Timer " + version();
    }

    /** Nombre, dirección, actividad y versión. */
    String[] datosTv() {
        String ip = Compartir.ip();
        return new String[] {
            mando.nombreTv(),
            ip == null ? t(R.string.dv_sin_red) : ip,
            t(R.string.in_activo, Equipo.lleva(SystemClock.uptimeMillis() / Reglas.MIN)),
            firma()
        };
    }

    /** "Hoy 45 min de 2 h". */
    String hoyTexto() {
        String visto = Equipo.breve((int) (reglas.usadoTv / Reglas.MIN));
        int limite = reglas.tv[reglas.hoy(ahora())];
        return limite > 0
                ? t(R.string.in_hoy_de, visto, Equipo.breve(limite))
                : t(R.string.in_hoy, visto);
    }

    /** "Duerme 20:30", o vacío si esta noche no hay hora de dormir. */
    String duermeTexto() {
        int m = reglas.cierraHoy(ahora());
        return m < 0 ? "" : t(R.string.in_duerme, Equipo.hora(m));
    }

    List<Ingreso.Hijo> hijos() {
        return Ingreso.leer(datos.prefs.getString("hijosLista", ""));
    }

    /** El modo hijos está activo: cada niño tiene su círculo y su nombre. */
    boolean conNombres() {
        return modoHijos() && !hijos().isEmpty();
    }

    boolean modoHijos() {
        return datos.prefs.getInt("modoHijos", 1) == 1;
    }

    /** El identificador de cada hijo, para su historial. */
    Personas personas() {
        if (personas == null) personas = new Personas(datos.prefs.getString("personas", ""));
        return personas;
    }

    private Personas personas;

    void guardarPersonas() {
        datos.prefs.edit().putString("personas", personas().escribir()).apply();
    }

    /** Cambia uno, o lo agrega si el lugar es el que sigue al último. */
    void ponerHijo(int i, Ingreso.Hijo h) {
        List<Ingreso.Hijo> l = hijos();
        h.nombre = Ingreso.unico(Ingreso.limpiar(h.nombre, t(R.string.in_nino_n, i + 1)), l, i);
        SharedPreferences.Editor e = datos.prefs.edit();
        if (i < l.size()) {
            String antes = l.get(i).nombre;
            personas().cambiar(antes, h);
            // Está viendo ahora mismo: su turno sigue, con el nombre nuevo.
            if (ingreso.quien.equals(antes)) {
                ingreso.quien = h.nombre;
                guardarIngreso();
            }
            l.set(i, h);
        } else if (l.size() < Ingreso.MAX_HIJOS) {
            personas().agregar(h);
            l.add(h);
            e.putInt("modoHijos", 1);
        }
        e.putString("hijosLista", Ingreso.escribir(l)).apply();
        guardarPersonas();
    }

    void quitarHijo(int i) {
        List<Ingreso.Hijo> l = hijos();
        if (i < l.size()) {
            // Su historial queda, con su nombre.
            Ingreso.Hijo h = l.remove(i);
            personas().cambiar(h.nombre, h);
            guardarPersonas();
        }
        datos.prefs.edit().putString("hijosLista", Ingreso.escribir(l)).apply();
    }

    /** Cada cuántos minutos se le pregunta al padre si sigue ahí; 0 nunca. */
    int padreCada() {
        return datos.prefs.getInt("padreCada", 60);
    }

    private void cargarIngreso() {
        ingreso.pregunta = conIngreso() && datos.prefs.getBoolean("inPregunta", false);
        ingreso.padre = datos.prefs.getBoolean("inPadre", false);
        ingreso.proxima = datos.prefs.getLong("inProxima", 0);
        ingreso.quien = datos.prefs.getString("inQuien", "");
        ingreso.bienvenida = conIngreso() && datos.prefs.getBoolean("inBienvenida", false);
        ingreso.sesion = conIngreso() && datos.prefs.getBoolean("inSesion", false);
    }

    private void guardarIngreso() {
        datos.prefs
                .edit()
                .putBoolean("inPregunta", ingreso.pregunta)
                .putBoolean("inPadre", ingreso.padre)
                .putLong("inProxima", ingreso.proxima)
                .putString("inQuien", ingreso.quien)
                .putBoolean("inBienvenida", ingreso.bienvenida)
                .putBoolean("inSesion", ingreso.sesion)
                .apply();
    }

    private void salirIngreso() {
        antes = null;
        ingreso.salir();
        guardarIngreso();
    }

    /** Entra un niño: sigue la bienvenida de siempre, con las mismas reglas para todos. */
    void entrarNino(String nombre) {
        // El registro se comparte para pedir ayuda: no lleva nombres.
        Registro.nota("ingreso: un niño");
        antes = null;
        ingreso.nino(nombre);
        // De noche, o en un descanso, ve esa pantalla en lugar de la que pide el código.
        if (encendido && reglas.manual && reglas.vigente(ahora()) != Reglas.LIBRE) {
            quitarEncendido();
        }
        ingreso.sesion = ninoSolo();
        ingreso.bienvenida =
                ninoSolo() && encendido && reglas.manual && reglas.vigente(ahora()) == Reglas.LIBRE;
        guardarIngreso();
    }

    /**
     * Terminó la hora de dormir con el TV encendido: sigue la bienvenida del niño que estaba
     * esperando o, si nadie había elegido, los círculos; sin la pregunta, el PIN. Si la terminó un
     * adulto, no.
     */
    private void amanecer(long t) {
        if (alEncender() == 0
                || ingreso.padre
                || t < reglas.permisoSueno
                || reglas.suspendida(t)
                || reglas.vigente(t) != Reglas.LIBRE) return;
        boolean falta = ingreso.pregunta;
        String quien = ingreso.quien;
        if (conIngreso() && !falta && quien.isEmpty()) return;
        Registro.nota("termina la hora de dormir");
        bloquearEncendido(false);
        if (conIngreso() && !falta) entrarNino(quien);
    }

    /** Cómo llamar al niño que inició; vacío sin el modo hijos o si no se sabe. */
    String nombreDelNino() {
        return conNombres() && !ingreso.quien.equals(Ingreso.PADRE) ? ingreso.quien : "";
    }

    /** Cómo estaba el TV cuando alguien abrió la app; null si los círculos salieron solos. */
    private Antes antes;

    /** Lo que se deja en pausa mientras se elige quién va a ver, por si se arrepienten. */
    private final class Antes {
        long suspendido = reglas.suspendido;
        final long proxima = ingreso.proxima;
        final boolean padre = ingreso.padre, sesion = ingreso.sesion;
        final String quien = ingreso.quien;
    }

    /**
     * Alguien abrió la app desde el inicio del TV: salen los círculos, como al encender. Falso si
     * aquí no se pregunta o falta un permiso; entonces se entra con el PIN, como siempre.
     */
    boolean llamarIngreso() {
        if (alEncender() == 0
                || !conIngreso()
                || !Permisos.configurada(contexto, datos)
                || !Permisos.activa(contexto)) return false;
        finAjustes();
        if (cubierto() || reglas.conCandado()) return true;
        Registro.nota("ingreso: se abrió la app");
        antes = new Antes();
        reglas.suspendido = 0;
        ingreso.encender();
        if (reglas.vigente(ahora()) == Reglas.LIBRE) {
            reglas.bloquearAlEncender();
            encendido = true;
            datos.prefs.edit().putBoolean("encendido", true).apply();
        }
        faltaIntro = false;
        bloqueo.quieto = SystemClock.elapsedRealtime();
        guardarIngreso();
        guardar();
        return true;
    }

    /** Un padre ya había entrado: cuándo se activa sola la protección; 0 si está activa. */
    long padreHasta() {
        return antes != null && antes.suspendido > ahora() ? antes.suspendido : 0;
    }

    /** El padre termina su turno antes de hora: para usar el TV hay que elegir quién ve. */
    void activarYa() {
        Registro.nota("ingreso: un adulto activa la protección");
        antes = null;
        guardar();
    }

    /** Se puede volver al TV sin elegir: ya estaba libre cuando abrieron la app. */
    boolean puedeVolver() {
        return antes != null;
    }

    /** Se arrepintieron: todo sigue como estaba. */
    void volverAlTv() {
        if (antes == null) return;
        Antes x = antes;
        antes = null;
        Registro.nota("ingreso: vuelven al TV sin elegir");
        reglas.soltar();
        reglas.suspendido = x.suspendido;
        ingreso.pregunta = false;
        ingreso.padre = x.padre;
        ingreso.sesion = x.sesion;
        ingreso.proxima = x.proxima;
        ingreso.quien = x.quien;
        guardarIngreso();
        sinEncendido();
        guardar();
        retirarBloqueo();
    }

    /** Falso en vacaciones: por la mañana no se habla del colegio. */
    boolean conColegio() {
        return datos.prefs.getInt("colegio", 1) == 1;
    }

    /** La noche es siempre oscura, para no despertar a nadie; la mañana, clara si se puede. */
    boolean capaClara() {
        if (tipo != Reglas.SUENO || reglas.espera(ahora())) return claro();
        return tema() != 2 && reglas.manana(ahora());
    }

    /** Si tiene tiempo, un niño entra sin el código de un adulto. */
    boolean ninoSolo() {
        return datos.prefs.getInt("ninoSolo", 1) == 1;
    }

    /** El hijo que inició, para mostrar su personaje; null si entró por el círculo general. */
    Ingreso.Hijo hijoActual() {
        if (!conNombres()) return null;
        for (Ingreso.Hijo h : hijos()) if (h.nombre.equals(ingreso.quien)) return h;
        return null;
    }

    /** Deja de valer el bloqueo del encendido, sin olvidar quién inició. */
    private void quitarEncendido() {
        reglas.soltar();
        ingreso.bienvenida = false;
        sinEncendido();
        guardarIngreso();
        guardar();
    }

    private boolean cerroApp() {
        return conIngreso()
                && ninoSolo()
                && alEncender() != 0
                && !reglas.suspendida(ahora())
                && ingreso.volvio(
                        inicios().contains(app), esApp(app), SystemClock.elapsedRealtime());
    }

    /** El niño cerró la app: en lugar del inicio del TV, ve otra vez las suyas. */
    private void volverBienvenida() {
        Registro.nota("el niño vuelve a su bienvenida");
        reglas.manual = true;
        encendido = true;
        datos.prefs.edit().putBoolean("encendido", true).apply();
        faltaIntro = false;
        bloqueo.quieto = SystemClock.elapsedRealtime();
        ingreso.bienvenida = true;
        guardarIngreso();
        guardar();
    }

    /** Un niño eligió una app: se abre y queda contando con las reglas de siempre. */
    void abrirApp(String p) {
        Intent i = lanzador(p);
        if (i == null) return;
        try {
            Context c = bloqueo.dueno == null ? contexto : bloqueo.dueno.contexto();
            c.startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (RuntimeException e) {
            Registro.error("no se pudo abrir la app elegida", e);
            return;
        }
        Registro.nota("un niño abre una app: " + p);
        ingreso.abre(SystemClock.elapsedRealtime());
        quitarEncendido();
    }

    Intent lanzador(String p) {
        PackageManager m = contexto.getPackageManager();
        Intent i = m.getLeanbackLaunchIntentForPackage(p);
        return i == null ? m.getLaunchIntentForPackage(p) : i;
    }

    /**
     * Lo que puede abrir un niño hoy. Si un adulto no ha marcado cuáles, no se ofrecen los ajustes
     * ni las tiendas. Primero YouTube y las que tienen tiempo propio; después, las más usadas.
     */
    List<String> appsDeNinos() {
        final long t = ahora();
        List<String> r = new ArrayList<String>();
        for (String p : new LinkedHashSet<String>(instaladas().values())) {
            if (reglas.permitidas == null && Equipo.herramienta(p)) continue;
            if (esApp(p) && reglas.limiteApp(t, p) != 0 && lanzador(p) != null) r.add(p);
        }
        Collections.sort(
                r,
                new Comparator<String>() {
                    @Override
                    public int compare(String a, String b) {
                        int x = orden(a), y = orden(b);
                        if (x != y) return x < y ? -1 : 1;
                        long u = Reglas.de(reglas.usado, a), v = Reglas.de(reglas.usado, b);
                        return u < v ? 1 : u > v ? -1 : 0;
                    }

                    private int orden(String p) {
                        return esYoutube(p) ? 0 : reglas.limiteApp(t, p) > 0 ? 1 : 2;
                    }
                });
        return r;
    }

    /** Minutos que quedan para una app, contando los del TV y la hora de dormir; -1 sin límite. */
    int minutosPara(String p) {
        long q = reglas.queda(ahora(), p, esYoutube(p));
        return q >= Reglas.INF ? -1 : q <= 0 ? 0 : (int) Math.max(1, q / Reglas.MIN);
    }

    /** Lo más que puede ver ahora: el tiempo de la app que más tiene. */
    int minutosDeNino(List<String> apps) {
        int r = apps.isEmpty() ? minutosPara("") : 0;
        for (String p : apps) {
            int m = minutosPara(p);
            if (m < 0) return -1;
            r = Math.max(r, m);
        }
        return r;
    }

    /** Un adulto marca o desmarca una app. La primera vez parte de tenerlas todas. */
    void permitir(String p, boolean si) {
        Set<String> n =
                new TreeSet<String>(
                        reglas.permitidas == null ? instaladas().values() : reglas.permitidas);
        if (si) {
            n.add(p);
        } else {
            n.remove(p);
        }
        reglas.permitidas = n;
        datos.guardarConfig(reglas);
    }

    /** Todas, también las que se instalen después; o ninguna, para marcar solo unas cuantas. */
    void permitirTodas(boolean si) {
        reglas.permitidas = si ? null : new TreeSet<String>();
        datos.guardarConfig(reglas);
    }

    /** Entra un padre con su código: el TV queda sin bloqueos, y se le pregunta cada tanto. */
    void entrarPadre() {
        Registro.nota("ingreso: un padre");
        suspender(true);
        ingreso.padre(ahora(), padreCada());
        guardarIngreso();
    }

    /** Desde la bienvenida se vuelve a los círculos, sin perder quién había iniciado. */
    void elegirOtro() {
        ingreso.pregunta = true;
        ingreso.bienvenida = false;
        guardarIngreso();
    }

    /** El padre pulsó un botón en la pregunta. */
    void siguePadre() {
        Registro.nota("ingreso: el padre sigue ahí");
        ingreso.sigue(ahora(), padreCada());
        guardarIngreso();
        avisos.quitarPregunta();
    }

    private void revisarPadre(Anfitrion a, long t) {
        int q = ingreso.revisar(t, reglas.suspendido, padreCada());
        if (q == Ingreso.PREGUNTAR && energia.isInteractive()) {
            avisos.preguntar(a, ingreso.plazo(t));
            return;
        }
        avisos.quitarPregunta();
        if (q != Ingreso.VENCIDO) return;
        Registro.nota(
                "ingreso: termina el turno del padre, "
                        + (t >= reglas.suspendido ? "se cumplió el tiempo" : "nadie respondió"));
        reglas.suspender(t, 0);
        reglas.bloquearAlEncender();
        encendido = true;
        bloqueo.quieto = SystemClock.elapsedRealtime();
        datos.prefs.edit().putBoolean("encendido", true).apply();
        if (conIngreso()) {
            ingreso.encender();
        } else {
            ingreso.salir();
        }
        guardarIngreso();
        guardar();
    }

    /** Avisa cinco minutos antes de que vuelvan las reglas, y al volver. */
    private void revisarSuspension(Anfitrion a, long t) {
        if (reglas.suspendido == 0) return;
        if (t >= reglas.suspendido) {
            suspender(false);
            avisos.mostrarBanner(a, t(R.string.su_volvio));
        } else if (!avisoVuelve && reglas.suspendido - t <= 5 * Reglas.MIN) {
            avisoVuelve = true;
            avisos.mostrarBanner(a, t(R.string.su_vuelve));
        }
    }

    private boolean avisoVuelve;

    /** El contador de hoy en cero; el historial y las estadísticas no cambian. */
    void ponerEnCero() {
        Registro.nota("contador del día en cero, llevaba " + reglas.usadoTv / Reglas.MIN + " min");
        reglas.ponerEnCero();
        guardar();
    }

    /** Tiempo extra para el bloqueo de ahora; ms menor que cero lo quita. */
    void conceder(int cual, long ms) {
        boolean candado = cual == Reglas.MANUAL && ms < 0 && reglas.conCandado();
        reglas.extra(cual, app, ms, ahora());
        // Más tiempo para seguir viendo no termina el turno del niño; quitar el bloqueo, sí.
        boolean sigue = ingreso.sesion && cual != Reglas.MANUAL;
        salirIngreso();
        ingreso.sesion = sigue;
        guardarIngreso();
        suceso("extra", Reglas.MOTIVOS[cual], (int) (ms < 0 ? -1 : ms / Reglas.MIN));
        sinEncendido();
        if (candado) volverDelCandado();
        guardar();
        if (candado && reglas.manual) {
            cambiarBloqueo();
        } else {
            retirarBloqueo();
        }
    }

    /** Pasa de una pantalla de bloqueo a otra sin que se vea el TV entre las dos. */
    private void cambiarBloqueo() {
        principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        if (bloqueo.capa != null) rehacer();
                    }
                });
    }

    /** Fuera del despacho de la tecla, para no retirar la vista que la procesa. */
    private void retirarBloqueo() {
        principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        bloqueo.quitarCapa();
                    }
                });
    }

    /** A los servidores que el adulto haya configurado; sin ninguno, no hace nada. */
    private void suceso(String tipo, String motivo, int minutos) {
        enlace.evento(tipo, motivo, minutos);
        panel.evento(tipo, motivo, minutos);
    }

    private void informar() {
        enlace.enviar(app, tipo);
        panel.enviar(app, tipo);
    }

    /**
     * Lo que el bloqueo lee una sola vez, al armarse. Todo se puede cambiar desde la web con el
     * bloqueo en pantalla.
     */
    String armado() {
        return colorTv()
                + "|"
                + acceso()
                + "|"
                + nivelReto()
                + "|"
                + Idioma.elegido(contexto)
                + "|"
                + reglas.conCandado()
                + "|"
                + Equipo.doce
                + "|"
                + (conNombres() ? datos.prefs.getString("hijosLista", "") : "");
    }

    /**
     * El bloqueo se armó con otros ajustes u otros colores: era de noche y ya es de día, o al
     * revés. La entrada también cuenta, mientras no haya empezado: espera con el TV apagado, a
     * veces hasta el día siguiente.
     */
    private boolean porRehacer() {
        return bloqueo.capa != null
                && (bloqueo.intro == null || !bloqueo.intro.empezo())
                && (bloqueo.capaClara != capaClara()
                        || !armado().equals(bloqueo.armado)
                        || bloqueo.manana != (tipo == Reglas.SUENO && reglas.manana(ahora())));
    }

    /** todo: el bloqueo cubre el TV entero, no una sola app. */
    private void pasoBloqueado(Anfitrion a, boolean todo) {
        suena = false;
        avisos.quitarBanner();
        avisos.quitarCronometro();
        if (bloqueo.capa != null && (bloqueo.dueno != a || bloqueo.tipoCapa != tipo)) {
            bloqueo.quitarCapa();
        }
        // Al pasar de día a noche o cambiar un ajuste se redibuja, si nadie está escribiendo.
        if (porRehacer()
                && bloqueo.fase == 0
                && bloqueo.pin.pin.pos == 0
                && !bloqueo.ocupado()
                && bloqueo.opciones.getVisibility() != View.VISIBLE) {
            bloqueo.quitarCapa();
        }
        if (bloqueo.capa == null) {
            bloqueo.mostrarCapa(a);
            guardar();
            // Volver de los ajustes no es un bloqueo nuevo.
            if (!vioAjustes) suceso("bloqueo", Reglas.MOTIVOS[tipo], 0);
            vioAjustes = false;
            informar();
        }
        bloqueo.actualizar();
        bloqueo.descansar(a);
        if (todo) bloqueo.vigilar(a);
        // Los primeros 10 minutos se anota seguido; después, de vez en cuando.
        long lleva = SystemClock.elapsedRealtime() - bloqueo.puesta;
        if (bloqueo.capa != null && pasos % (lleva < 600000 ? 15 : 600) == 0) {
            Registro.nota("sigue el bloqueo: " + bloqueo.estadoCapa());
        }
        callar(a);
    }

    private void pasoLibre(Anfitrion a, long t, boolean yt, boolean activo) {
        bloqueo.quieto = 0;
        // El bloqueo terminó solo, sin que nadie eligiera.
        if (ingreso.pregunta) salirIngreso();
        devolverSonido();
        if (datos.prefs.contains("bloqueoDesde")) datos.prefs.edit().remove("bloqueoDesde").apply();
        if (bloqueo.capa != null) {
            bloqueo.quitarCapa();
            guardar();
            suceso("libre", Reglas.MOTIVOS[bloqueo.tipoCapa], 0);
            informar();
        }
        if (activo) avisar(a, t, yt);
        avisos.cronometro(a, reglas.queda(t, app, yt), yt, activo);
        medios(a, yt);
        if (suena && capturas.activas()) {
            if (!avisoCapturas) {
                avisoCapturas = true;
                avisos.mostrarBanner(a, t(R.string.w_aviso));
            }
            capturas.mirar(caratula);
        }
        long e = SystemClock.elapsedRealtime();
        if (mirando() && (avisoVivo == 0 || e - avisoVivo > 30 * Reglas.MIN)) {
            avisoVivo = e;
            avisos.mostrarBanner(a, t(R.string.v_aviso));
        }
    }

    void abrirAjustes() {
        abrirAjustes(false);
    }

    /** permisos: tras el PIN, directo a los permisos y no al menú. */
    void abrirAjustes(boolean permisos) {
        Registro.nota("se abren los ajustes desde el bloqueo");
        ajustesDesde = SystemClock.elapsedRealtime();
        vioAjustes = false;
        // El bloqueo no se aparta hasta que la pantalla del PIN esté puesta.
        MainActivity.visible = false;
        try {
            // "pin" obliga a pedirlo aunque los ajustes hubieran quedado abiertos debajo del
            // bloqueo.
            bloqueo.dueno
                    .contexto()
                    .startActivity(
                            new Intent(bloqueo.dueno.contexto(), MainActivity.class)
                                    .putExtra("pin", true)
                                    .putExtra("permisos", permisos)
                                    .addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_CLEAR_TOP
                                                    | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        } catch (RuntimeException e) {
            ajustesDesde = 0;
            Registro.error("no se pudieron abrir los ajustes", e);
        }
    }

    /** Se pulsó el engranaje y los ajustes aún no aparecen. */
    boolean abriendoAjustes() {
        return ajustesDesde > 0
                && !vioAjustes
                && SystemClock.elapsedRealtime() - ajustesDesde < 8000;
    }

    /** El bloqueo se aparta solo mientras se ven los ajustes, y no si nadie los toca. */
    private boolean enAjustes() {
        if (ajustesDesde == 0) return false;
        long e = SystemClock.elapsedRealtime(),
                quietos = e - Math.max(ajustesDesde, MainActivity.toque);
        if (MainActivity.visible) vioAjustes = true;
        boolean sigue =
                energia.isInteractive()
                        && Equipo.siguenAjustes(
                                MainActivity.visible,
                                vioAjustes,
                                MainActivity.dentro,
                                MainActivity.enAndroid(),
                                quietos);
        if (!sigue) {
            finAjustes();
            MainActivity.cerrar();
        }
        return sigue;
    }

    void finAjustes() {
        if (ajustesDesde > 0) Registro.nota("vuelve el bloqueo tras los ajustes");
        ajustesDesde = 0;
    }

    private void avisar(Anfitrion a, long t, boolean yt) {
        long q = reglas.queda(t, app, yt);
        if (!app.equals(appAviso)) {
            appAviso = app;
            quedaba = Reglas.INF;
            avisos.quitarBanner();
        }
        if (q > 0
                && ((quedaba > 5 * Reglas.MIN && q <= 5 * Reglas.MIN)
                        || (quedaba > Reglas.MIN && q <= Reglas.MIN))) {
            avisos.mostrarCuenta(a, q, false);
        }
        // Los últimos 10 segundos se cuentan en grande.
        if (q > 0 && q <= 10500 && quedaba > 10500) avisos.mostrarCuenta(a, q, true);
        quedaba = q;
    }

    /** Cuenta pausas y aplica las reglas de Shorts y canales. Necesita acceso a notificaciones. */
    private void medios(Anfitrion a, boolean yt) {
        titulo = "";
        canal = "";
        caratula = null;
        suena = false;
        if (!Permisos.avisos(contexto)) {
            // La edición directa no sabe el título, pero sí si algo suena.
            suena = capturas.activas() && audio.isMusicActive();
            return;
        }
        List<MediaController> l;
        try {
            l = medios.getActiveSessions(new ComponentName(contexto, Avisos.class));
        } catch (SecurityException e) {
            return;
        }
        for (MediaController c : l) {
            String p = c.getPackageName();
            PlaybackState s = c.getPlaybackState();
            int e = s == null ? 0 : s.getState();
            Integer antes = estados.put(p, e);
            if (e == PlaybackState.STATE_PAUSED
                    && antes != null
                    && antes == PlaybackState.STATE_PLAYING) {
                Integer k = reglas.pausas.get(p);
                reglas.pausas.put(p, k == null ? 1 : k + 1);
            }
            if (p.equals(app)) leerContenido(c, e);
            if (yt
                    && esYoutube(p)
                    && e == PlaybackState.STATE_PLAYING
                    && !reglas.suspendida(ahora())) {
                revisar(a, c);
            }
        }
    }

    /** Título, canal y carátula, solo si un adulto pidió guardarlos. */
    private void leerContenido(MediaController c, int e) {
        if (!capturas.activas() && !mirando()) return;
        MediaMetadata m = c.getMetadata();
        if (m == null || (e != PlaybackState.STATE_PLAYING && e != PlaybackState.STATE_PAUSED))
            return;
        String s = m.getString(MediaMetadata.METADATA_KEY_TITLE), q = canal(m);
        if (s == null) s = m.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE);
        titulo = s == null ? "" : s.trim();
        canal = q == null ? "" : q.trim();
        caratula = m.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (caratula == null) caratula = m.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (caratula == null) caratula = m.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        suena = e == PlaybackState.STATE_PLAYING;
    }

    private static String canal(MediaMetadata m) {
        String c = m.getString(MediaMetadata.METADATA_KEY_ARTIST);
        if (c == null) c = m.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST);
        if (c == null) c = m.getString(MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        return c;
    }

    private void revisar(Anfitrion a, MediaController c) {
        MediaMetadata m = c.getMetadata();
        if (m == null) return;
        String canal = canal(m);
        if (canal != null
                && canal.trim().length() > 0
                && vistos.size() < 300
                && vistos.add(canal.trim())) {
            datos.prefs.edit().putStringSet("vistos", new HashSet<String>(vistos)).apply();
        }
        boolean corto =
                sinShorts
                        && Contenido.esShort(
                                m.getString(MediaMetadata.METADATA_KEY_TITLE),
                                m.getLong(MediaMetadata.METADATA_KEY_DURATION));
        if (!corto && !Contenido.canalProhibido(canal, modoCanales, canales)) return;
        c.getTransportControls().pause();
        long t = SystemClock.elapsedRealtime();
        if (t < contenidoHasta) return;
        contenidoHasta = t + 4000;
        a.atras();
        avisos.mostrarBanner(a, t(corto ? R.string.aviso_shorts : R.string.aviso_canal));
    }

    /** Pone la pantalla propia delante de la app que se ve. */
    void tapar(Anfitrion a) {
        if (!app.equals(contexto.getPackageName())) tapada = app;
        Cubierta.abrir(a);
    }

    /** Nada debe sonar detrás del bloqueo. */
    private void callar(Anfitrion a) {
        long e = SystemClock.elapsedRealtime();
        if (calladoDesde == 0) calladoDesde = e;
        if (!energia.isInteractive() || protector) return;
        boolean suena = audio.isMusicActive();
        int que = Equipo.callar(e - calladoDesde, esApp(app), suena, Cubierta.actual != null);
        if ((que & Equipo.PAUSAR) != 0) pausar();
        // No se cambia de pantalla mientras alguien escribe el PIN o se ve la entrada.
        boolean ocupado =
                bloqueo.intro != null
                        || bloqueo.pin.pin.pos > 0
                        || bloqueo.opciones.getVisibility() == View.VISIBLE;
        if ((que & Equipo.TAPAR) != 0 && !ocupado && e - tapadoEn > 10000) {
            tapadoEn = e;
            Registro.nota("se detiene lo que quedó detrás: " + app + ", suena=" + (suena ? 1 : 0));
            tapar(a);
        }
        if ((que & Equipo.SILENCIAR) != 0) silenciar();
    }

    /** Es una app, no la pantalla de inicio del TV ni esta. Se usa también desde otros hilos. */
    boolean esApp(String p) {
        return Equipo.cuenta(p, inicios(), contexto.getPackageName());
    }

    /** Las pantallas de inicio instaladas; un TV puede tener más de una. */
    private Set<String> inicios() {
        Set<String> r = inicios;
        if (r != null) return r;
        r = new HashSet<String>();
        Intent i = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME);
        for (ResolveInfo x : contexto.getPackageManager().queryIntentActivities(i, 0)) {
            String p = x.activityInfo.packageName;
            // Los ajustes de Android traen una pantalla de inicio de reserva, que nunca se ve.
            if (!p.contains("settings")) r.add(p);
        }
        // Recién encendido puede venir vacía: se pregunta otra vez.
        if (!r.isEmpty()) inicios = r;
        return r;
    }

    /** Lo que las versiones anteriores a la 3.31 sumaron hoy sin ser uso de una app. */
    private void descontarInicio() {
        for (String p : new ArrayList<String>(reglas.usado.keySet())) {
            if (!esApp(p)) reglas.descontar(p);
        }
        for (String p : new ArrayList<String>(reglas.previo.keySet())) {
            if (!esApp(p)) reglas.descontar(p);
        }
    }

    /** Último recurso: el TV sin sonido hasta que termine el bloqueo. */
    private void silenciar() {
        if (Build.VERSION.SDK_INT < 23 || audio.isStreamMute(AudioManager.STREAM_MUSIC)) return;
        Registro.nota("sigue el sonido detrás del bloqueo: se silencia el TV");
        // Se anota antes: si la app se cierra, al volver devuelve el sonido.
        datos.prefs.edit().putBoolean("silenciado", true).commit();
        try {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0);
        } catch (SecurityException x) {
            Registro.error("no se pudo silenciar", x);
        }
    }

    private void devolverSonido() {
        if (calladoDesde > 0) {
            calladoDesde = 0;
            tapadoEn = 0;
            tapada = "";
            audio.abandonAudioFocus(bloqueo.foco);
        }
        if (Build.VERSION.SDK_INT < 23 || !datos.prefs.getBoolean("silenciado", false)) return;
        datos.prefs.edit().putBoolean("silenciado", false).apply();
        try {
            audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0);
        } catch (SecurityException x) {
            Registro.error("no se pudo devolver el sonido", x);
        }
    }

    void pausar() {
        audio.dispatchMediaKeyEvent(
                new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
        audio.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
    }

    // ---- Ventanas ----

    static WindowManager wm(Anfitrion a) {
        return (WindowManager) a.contexto().getSystemService(Context.WINDOW_SERVICE);
    }

    int dp(int x) {
        return Ui.dp(contextoTele, x);
    }

    /** Comprueba el PIN o la operación y lleva la cuenta de errores. */
    boolean probar(PinVista v) {
        boolean ok = v.esReto() ? v.retoCorrecto() : datos.pinCorrecto(v.pin.valor());
        Registro.nota(ok ? "PIN u operación correctos" : "PIN u operación incorrectos");
        if (ok) {
            intentos.bien();
        } else {
            intentos.mal(SystemClock.elapsedRealtime());
        }
        guardarIntentos();
        return ok;
    }

    void guardarIntentos() {
        int falta = intentos.espera(SystemClock.elapsedRealtime());
        // Se escribe al momento: desenchufar el TV no debe borrar la espera.
        datos.prefs
                .edit()
                .putInt("fallosPin", intentos.fallos)
                .putLong("esperaPin", falta > 0 ? ahora() + falta * 1000L : 0)
                .commit();
    }

    /** Tema: 0 según la hora, 1 claro, 2 oscuro. */
    int tema() {
        return datos.prefs.getInt("tema", 0);
    }

    /** Para distinguir este TV de los demás: ver {@link Colores}. */
    int colorTv() {
        return Colores.valido(datos.prefs.getInt("colorTv", 0));
    }

    int temaDesde() {
        return datos.prefs.getInt("claroDesde", 6 * 60);
    }

    int temaHasta() {
        return datos.prefs.getInt("oscuroDesde", 18 * 60);
    }

    boolean claro() {
        long t = ahora() + reglas.zona;
        return Equipo.esClaro(
                tema(),
                (int) ((t - Reglas.div(t, Reglas.DIA) * Reglas.DIA) / Reglas.MIN),
                temaDesde(),
                temaHasta());
    }

    /**
     * Cómo se identifica el adulto. 0: PIN; 1: operación para desbloquear y PIN para los ajustes;
     * 2: operación en todo.
     */
    int acceso() {
        return datos.prefs.getInt("acceso", 0);
    }

    int nivelReto() {
        return datos.prefs.getInt("nivelReto", Reto.SECUNDARIA);
    }

    /**
     * Nivel de la operación para este lugar, o -1 si se pide el PIN. Quitar un permiso siempre
     * exige el PIN.
     */
    int reto(boolean ajustes) {
        if (!ajustes && tipo == Reglas.MANIPULADO) return -1;
        return acceso() >= (ajustes ? 2 : 1) ? nivelReto() : -1;
    }

    /** El servicio se cierra: retira sus ventanas. */
    void soltar(Anfitrion a) {
        if (bloqueo.dueno == a) bloqueo.quitarCapa();
        if (avisos.duenoBanner == a) avisos.quitarBanner();
        if (avisos.duenoCrono == a) avisos.quitarCronometro();
        if (avisos.duenoPregunta == a) avisos.quitarPregunta();
    }

    String t(int id, Object... v) {
        return Idioma.t(contexto, id, v);
    }

    /** Etiqueta -> paquete, en orden alfabético. */
    TreeMap<String, String> instaladas() {
        TreeMap<String, String> m = new TreeMap<String, String>();
        List<String> ps = new ArrayList<String>(reglas.limites.keySet());
        for (String c :
                new String[] {Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) {
            for (ResolveInfo i :
                    contexto.getPackageManager()
                            .queryIntentActivities(
                                    new Intent(Intent.ACTION_MAIN).addCategory(c), 0)) {
                ps.add(i.activityInfo.packageName);
            }
        }
        for (String p :
                new String[] {
                    "com.android.tv.settings",
                    "com.android.settings",
                    "com.droidlogic.tv.settings",
                    "com.xiaomi.mitv.settings",
                    "com.amazon.tv.settings",
                    "com.amazon.tv.settings.v2"
                }) {
            try {
                contexto.getPackageManager().getApplicationInfo(p, 0);
                ps.add(p);
            } catch (PackageManager.NameNotFoundException e) {
                /* no está */
            }
        }
        for (String p : ps) reconocer(p);
        for (String p : ps) {
            if (!p.equals(contexto.getPackageName())) {
                m.put(nombre(p).toLowerCase(Locale.ROOT) + " " + p, p);
            }
        }
        return m;
    }

    String nombre(String p) {
        try {
            PackageManager m = contexto.getPackageManager();
            // Con espacios duros, "Google Play Store" se partía a media palabra.
            return m.getApplicationLabel(m.getApplicationInfo(p, 0))
                    .toString()
                    .replace('\u00a0', ' ');
        } catch (PackageManager.NameNotFoundException e) {
            return p;
        }
    }

    String horaTexto(long t) {
        return Equipo.hora(minutoDelDia(t));
    }

    int minutoDelDia(long t) {
        long local = t + zona().getOffset(t);
        return (int) (Reglas.div(local, Reglas.MIN) - Reglas.div(local, Reglas.DIA) * 1440);
    }

    void ponerDoce(boolean si) {
        datos.prefs.edit().putInt("formatoHora", si ? 1 : 0).apply();
        Equipo.doce = si;
    }

    /**
     * Abreviada y sin puntos, que unas versiones de Android ponen y otras no: «Mar, 29 dic 2026».
     */
    String fechaTexto(long t) {
        Locale l = new Locale(t(R.string.k_codigo));
        SimpleDateFormat f = new SimpleDateFormat(t(R.string.k_fecha), l);
        f.setTimeZone(zona());
        String s = f.format(new Date(t)).replace(".", "");
        return s.substring(0, 1).toUpperCase(l) + s.substring(1);
    }
}
