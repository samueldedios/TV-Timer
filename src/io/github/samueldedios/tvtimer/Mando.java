// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.net.wifi.WifiManager;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.security.GeneralSecurityException;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * El control web del lado del TV: enciende y apaga el servidor, y ejecuta sus órdenes. {@link Web}
 * atiende en otros hilos; todo lo que toca las reglas o la pantalla pasa aquí al hilo principal.
 */
final class Mando implements Web.Fuente, Ordenes.Aparato, Mandos.Imagenes {
    private final Control control;
    private final Ordenes ordenes;
    final Acceso acceso;
    private Web web;
    private final Seguro seguro;
    private String falloSeguro = "";
    private String fallo = "", falloNombre = "";
    private volatile NombreRed red;
    private WifiManager.MulticastLock antena;
    private final AtomicBoolean reiniciando = new AtomicBoolean();

    private final Remoto remoto;

    Mando(final Control control) {
        remoto = new Remoto(control);
        this.control = control;
        ordenes =
                new Ordenes(
                        control.reglas,
                        this,
                        new Historico(new File(control.contexto.getFilesDir(), "historico.tsv")));
        Acceso.Almacen almacen =
                new Acceso.Almacen() {
                    @Override
                    public String leer(String k) {
                        return control.datos.prefs.getString(k, null);
                    }

                    @Override
                    public void escribir(String k, String v) {
                        SharedPreferences.Editor e = control.datos.prefs.edit();
                        e.putString(k, v).apply();
                    }
                };
        acceso = new Acceso(almacen);
        seguro = new Seguro(almacen);
    }

    /** Una vez al día y al empezar, en otro hilo: guarda el resumen de los días terminados. */
    void archivar(final long hoy, final long zona) {
        new Thread("historico") {
            @Override
            public void run() {
                ordenes.archivar(control.historial, hoy, zona);
            }
        }.start();
    }

    boolean activo() {
        return control.datos.prefs.getBoolean("web", false);
    }

    boolean abierto() {
        return web != null && web.abierto();
    }

    void activar(boolean si) {
        control.datos.prefs.edit().putBoolean("web", si).apply();
        if (!si) acceso.quitarCodigo();
        revisar();
    }

    /** Deja el servidor como pide el ajuste. Se repite por si el puerto estaba ocupado. */
    void revisar() {
        revisarServidor();
        revisarNombre();
        revisarSeguro();
        revisarEspera();
    }

    private void revisarServidor() {
        if (activo() == abierto()) return;
        if (!activo()) {
            web.cerrar();
            web = null;
            Registro.nota("control web apagado");
            return;
        }
        try {
            web = new Web(Web.PUERTO, acceso, this);
            if (conHttps()) web.soltarSeguro();
            fallo = "";
            Registro.nota("control web en el puerto " + Web.PUERTO);
        } catch (IOException e) {
            // El mismo error en cada intento se anota una vez.
            if (!fallo.equals(String.valueOf(e))) Registro.error("control web", e);
            fallo = String.valueOf(e);
        }
    }

    /** El control web sigue atendiendo con el TV en espera. */
    boolean enEspera() {
        return control.datos.prefs.getInt("enEspera", 0) == 1;
    }

    private PowerManager.WakeLock despierta;
    private WifiManager.WifiLock wifi;

    /**
     * Al apagar la pantalla, Android duerme el procesador y el wifi, y la página deja de abrir. Si
     * un adulto lo pidió, se mantienen los dos mientras el control web esté abierto. Hay TV que
     * cortan la corriente de la red al apagarse: eso no lo puede evitar una app.
     */
    private void revisarEspera() {
        boolean si = enEspera() && abierto();
        try {
            if (despierta == null) {
                if (!si) return;
                despierta =
                        control.energia.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "tvtimer:web");
                despierta.setReferenceCounted(false);
                WifiManager w =
                        (WifiManager) control.contexto.getSystemService(Context.WIFI_SERVICE);
                if (w != null) {
                    wifi = w.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "tvtimer:web");
                    wifi.setReferenceCounted(false);
                }
            }
            if (si == despierta.isHeld()) return;
            Registro.nota("control web con el TV en espera: " + si);
            if (si) {
                despierta.acquire();
                if (wifi != null) wifi.acquire();
            } else {
                despierta.release();
                if (wifi != null) wifi.release();
            }
        } catch (RuntimeException e) {
            Registro.error("control web en espera", e);
        }
    }

    /** El control web solo por https; ver {@link Seguro}. */
    boolean conHttps() {
        return control.datos.prefs.getBoolean("https", false);
    }

    boolean httpsAbierto() {
        return abierto() && web.conSeguro();
    }

    /** Las sesiones de antes viajaron sin cifrar: hay que entrar otra vez. */
    void ponerHttps(boolean si) {
        Registro.nota("control web: https " + si);
        control.datos.prefs.edit().putBoolean("https", si).apply();
        acceso.cerrarTodas();
        reabrir();
    }

    /** Otra raíz: los celulares deben instalarla de nuevo. */
    void otroCertificado() {
        Registro.nota("control web: certificado nuevo");
        seguro.olvidar();
        acceso.cerrarTodas();
        reabrir();
    }

    String huella() {
        return seguro.huella();
    }

    private void reabrir() {
        falloSeguro = "";
        if (web != null) {
            web.cerrar();
            web = null;
        }
        revisar();
    }

    /** Lo abre, y lo cambia si el TV tiene otra dirección u otro nombre o si está por vencer. */
    private void revisarSeguro() {
        if (!conHttps() || !abierto()) return;
        String ips = Compartir.direcciones();
        if (ips.length() == 0) return;
        long t = control.ahora();
        if (web.conSeguro() && seguro.alDia(nombreRed(), ips, t)) return;
        try {
            // El puerto es el mismo: primero se suelta.
            web.soltarSeguro();
            web.asegurar(seguro.abrir(Seguro.PUERTO, nombreRed(), ips, t), seguro.raiz());
            falloSeguro = "";
            Registro.nota("control web por https en el puerto " + Seguro.PUERTO);
        } catch (IOException | GeneralSecurityException | RuntimeException e) {
            if (!falloSeguro.equals(String.valueOf(e))) Registro.error("https", e);
            falloSeguro = String.valueOf(e);
        }
    }

    /** Publica el nombre mientras el control web esté abierto, y otra vez si cambia la red. */
    private void revisarNombre() {
        String ip = abierto() ? Compartir.ip() : null, base = NombreRed.enRed(nombreTv());
        NombreRed r = red;
        if (r != null && !r.fallo().equals(falloNombre)) {
            falloNombre = r.fallo();
            if (falloNombre.length() > 0) Registro.problema("nombre en la red: " + falloNombre);
        }
        if (r == null ? ip == null : r.vale(base, ip)) return;
        if (r != null) r.cerrar();
        red = null;
        antena(ip != null);
        if (ip == null) return;
        try {
            red = new NombreRed(base, InetAddress.getByName(ip));
        } catch (IOException e) {
            Registro.error("nombre en la red", e);
        }
    }

    /** Sin esto, muchos equipos con wifi no entregan a las apps lo que va para todos. */
    private void antena(boolean si) {
        try {
            if (antena == null) {
                WifiManager w =
                        (WifiManager) control.contexto.getSystemService(Context.WIFI_SERVICE);
                if (w == null) return;
                antena = w.createMulticastLock("tvtimer");
                antena.setReferenceCounted(false);
            }
            if (si) {
                antena.acquire();
            } else {
                antena.release();
            }
        } catch (RuntimeException e) {
            Registro.error("wifi", e);
        }
    }

    @Override
    public String nombreTv() {
        return control.datos.prefs.getString("nombreTv", NombreRed.INICIAL);
    }

    @Override
    public String nombreRed() {
        NombreRed r = red;
        return r == null ? NombreRed.enRed(nombreTv()) : r.nombre();
    }

    String direccionFija() {
        return nombreRed() + ".local:" + Web.PUERTO;
    }

    @Override
    public void ponerPin(final String pin) {
        control.principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        control.datos.ponerPin(pin);
                        control.intentos.bien();
                        control.guardarIntentos();
                    }
                });
    }

    @Override
    public String color() {
        return Colores.NOMBRES[control.colorTv()];
    }

    @Override
    public String usuario() {
        return control.datos.prefs.getString("webUsuario", Acceso.USUARIO);
    }

    /** Se olvidó la contraseña: se empieza de nuevo, sin tocar las reglas ni el historial. */
    void reiniciarAcceso() {
        acceso.reiniciar();
        control.datos.prefs.edit().remove("webUsuario").apply();
        Registro.nota("control web: se reinician el usuario y la contraseña");
    }

    @Override
    public void ponerUsuario(String s) {
        String n = NombreRed.limpiar(s, Acceso.USUARIO);
        control.datos.prefs.edit().putString("webUsuario", n).apply();
        Registro.nota("control web: cambia el usuario");
    }

    @Override
    public void ponerNombre(String s) {
        String n = NombreRed.limpiar(s, NombreRed.INICIAL);
        Registro.nota("el TV se llama " + n);
        control.datos.prefs.edit().putString("nombreTv", n).apply();
        revisarNombre();
    }

    // ---- Lo que pide el servidor, desde sus hilos ----

    @Override
    public InputStream abrir(String n) throws IOException {
        return control.contexto.getAssets().open(n.endsWith(".ttf") ? n : "web/" + n);
    }

    @Override
    public long reloj() {
        return System.currentTimeMillis();
    }

    @Override
    public String idioma() {
        return control.t(R.string.k_codigo);
    }

    @Override
    public Web.Respuesta atender(
            final boolean escribe, final String ruta, final String q, final String cuerpo)
            throws Exception {
        Callable<Web.Respuesta> c =
                new Callable<Web.Respuesta>() {
                    @Override
                    public Web.Respuesta call() throws Exception {
                        return Mandos.atender(
                                escribe,
                                ruta,
                                q,
                                cuerpo,
                                ordenes,
                                control.historial,
                                control.reglas,
                                Mando.this);
                    }
                };
        // Leer un mes de historial o una imagen no debe detener la pantalla.
        boolean aparte =
                !escribe
                        && !ruta.equals("estado")
                        && !ruta.equals("ajustes")
                        && !ruta.equals("exportar-configuracion")
                        && !ruta.equals("ayuda");
        boolean espera =
                ruta.equals("reiniciar")
                        || ruta.equals("apagar")
                        || ruta.equals("encender")
                        || ruta.equals("tecla")
                        || ruta.equals("importar");
        if (aparte || espera) return c.call();
        FutureTask<Web.Respuesta> f = new FutureTask<Web.Respuesta>(c);
        control.principal.post(f);
        try {
            return f.get(6, TimeUnit.SECONDS);
        } finally {
            f.cancel(false);
        }
    }

    @Override
    public byte[] captura(String id) throws IOException {
        return control.capturas.leer(id);
    }

    /** "no", "si", "permiso" si falta aceptarlo en el TV, o "adb" si este TV no trae el aviso. */
    @Override
    public String vivo() {
        if (!control.datos.prefs.getBoolean("vivo", false)) return "no";
        if (control.capturas.puede()) return "si";
        return PedirPantalla.sinAviso && !Espejo.siempre(control.contexto) ? "adb" : "permiso";
    }

    @Override
    public Web.Respuesta pantalla() throws InterruptedException {
        String v = vivo();
        if (v.equals("no")) return Web.Respuesta.error(409, "vivo_no");
        if (!enUso() || control.tipo != Reglas.LIBRE || MainActivity.escribePin()) {
            return Web.Respuesta.error(409, "vivo_nada");
        }
        if (!v.equals("si")) {
            // Si ya se dio por adb, Android no pregunta y se abre solo.
            if (Espejo.siempre(control.contexto) && PedirPantalla.toca()) pedirPantalla();
            return Web.Respuesta.error(409, "vivo_" + v);
        }
        control.mirado = SystemClock.elapsedRealtime();
        byte[] b = control.capturas.vivo();
        if (b == null) return Web.Respuesta.error(503, "vivo_espera");
        if (b.length == 0) return Web.Respuesta.error(409, "vivo_negro");
        return Mandos.imagen(b);
    }

    /**
     * Android no deja que una app reinicie el equipo. Se hace por la depuración del propio TV, con
     * la clave que un adulto ya aceptó en "Dar permisos con un botón".
     */
    @Override
    public Web.Respuesta reiniciar() {
        if (!depura()) return Web.Respuesta.error(409, "sin_adb");
        if (!reiniciando.compareAndSet(false, true)) return Web.Respuesta.json(200, "{}");
        Adb a;
        try {
            a = conectar();
        } catch (Exception e) {
            reiniciando.set(false);
            return sinConexion(e);
        }
        Registro.nota("control web: se reinicia el TV");
        reiniciarPronto(a);
        return Web.Respuesta.json(200, "{}");
    }

    private boolean depura() {
        return Edicion.DEPURACION
                && Settings.Global.getInt(
                                control.contexto.getContentResolver(),
                                Settings.Global.ADB_ENABLED,
                                0)
                        == 1;
    }

    private Adb conectar() throws Exception {
        Adb a = control.adb();
        try {
            a.conectar(5555, 15000);
            return a;
        } catch (Exception e) {
            a.cerrar();
            throw e;
        }
    }

    static Web.Respuesta sinConexion(Exception e) {
        Registro.error("control web: no se pudo conectar con la depuración", e);
        return Web.Respuesta.error(409, e instanceof Adb.SinPermiso ? "adb_negado" : "adb");
    }

    /**
     * La completa puede apagar la pantalla sola, desde Android 9. La directa manda la tecla de
     * espera por la depuración del propio TV; si este TV no la atiende, la de encendido.
     */
    @Override
    public Web.Respuesta apagar() {
        if (!control.energia.isInteractive()) return Web.Respuesta.json(200, "{}");
        BloqueoService b = BloqueoService.instancia;
        Registro.nota("control web: apagar el TV");
        if (b != null && b.apagar() && seApago()) return Web.Respuesta.json(200, "{}");
        if (!depura()) return Web.Respuesta.error(409, "sin_adb");
        Adb a = null;
        try {
            a = conectar();
            a.orden("input keyevent 223");
            if (seApago()) return Web.Respuesta.json(200, "{}");
            // Esta tecla también enciende: solo se manda si la pantalla sigue prendida.
            a.orden("input keyevent 26");
            return seApago()
                    ? Web.Respuesta.json(200, "{}")
                    : Web.Respuesta.error(409, "sin_apagar");
        } catch (Exception e) {
            // Al apagarse, el TV puede cortar la conexión antes de responder.
            return control.energia.isInteractive() ? sinConexion(e) : Web.Respuesta.json(200, "{}");
        } finally {
            if (a != null) a.cerrar();
        }
    }

    @Override
    public Web.Respuesta encender() {
        return remoto.encender();
    }

    @Override
    public Web.Respuesta tecla(int k) throws Exception {
        return remoto.pulsar(k);
    }

    @Override
    public boolean mandaTodo() {
        return remoto.mandaTodo();
    }

    /** Espera hasta tres segundos a que la pantalla se apague. */
    private boolean seApago() {
        for (int i = 0; i < 15 && control.energia.isInteractive(); i++) SystemClock.sleep(200);
        return !control.energia.isInteractive();
    }

    /** Un momento después, para que la página alcance a recibir la respuesta. */
    private void reiniciarPronto(final Adb a) {
        control.principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        control.guardar();
                        control.historial.guardar();
                    }
                });
        new Thread("reinicio") {
            @Override
            public void run() {
                SystemClock.sleep(1200);
                try {
                    a.orden("svc power reboot || reboot");
                } catch (IOException e) {
                    /* al reiniciarse, corta la conexión */
                } finally {
                    a.cerrar();
                }
                // Si en 20 segundos sigue encendido, se puede volver a pedir.
                SystemClock.sleep(20000);
                Registro.problema("el TV no se reinició");
                reiniciando.set(false);
            }
        }.start();
    }

    private void pedirPantalla() {
        control.principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        PedirPantalla.abrir(control.contexto);
                    }
                });
    }

    /** Al encender, con el bloqueo puesto, abre el espejo sin interrumpir ningún video. */
    void prepararVivo() {
        if (activo()
                && vivo().equals("permiso")
                && control.bloqueo.capa != null
                && Espejo.siempre(control.contexto)
                && PedirPantalla.toca()) {
            PedirPantalla.abrir(control.contexto);
        }
    }

    @Override
    public void ponerVivo(boolean x) {
        guardarVivo(x);
    }

    /** Solo si alguien lo elige: el aviso de Android se repite en cada encendido. */
    @Override
    public void pedirAviso() {
        if (!control.capturas.puede()) pedirPantalla();
    }

    void guardarVivo(boolean x) {
        Registro.nota("vista en vivo " + (x ? "activada" : "apagada"));
        control.datos.prefs.edit().putBoolean("vivo", x).apply();
        if (!x) Espejo.parar(control.contexto);
    }

    @Override
    public boolean puedeCapturas() {
        return completa() || control.capturas.puede();
    }

    @Override
    public byte[] icono(String app) {
        Bitmap b = Ui.Iconos.leer(control.contexto, app, 96);
        if (b == null) return null;
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        b.compress(Bitmap.CompressFormat.WEBP, 90, o);
        return o.toByteArray();
    }

    // ---- El TV, desde el hilo principal ----

    @Override
    public long ahora() {
        return control.ahora();
    }

    @Override
    public String app() {
        return control.app;
    }

    @Override
    public String nombre(String app) {
        return control.nombre(app);
    }

    @Override
    public Collection<String> instaladas() {
        return control.instaladas().values();
    }

    @Override
    public boolean esApp(String p) {
        return control.esApp(p);
    }

    @Override
    public boolean enUso() {
        return control.energia.isInteractive() && !control.protector;
    }

    @Override
    public boolean protegido() {
        return Permisos.activa(control.contexto);
    }

    @Override
    public boolean completa() {
        return Permisos.completa(control.contexto);
    }

    @Override
    public boolean capturas() {
        return control.capturas.activas();
    }

    @Override
    public boolean sinShorts() {
        return control.sinShorts;
    }

    @Override
    public String version() {
        return control.version();
    }

    @Override
    public String[] contenido() {
        return capturas()
                ? new String[] {control.titulo, control.canal, control.capturas.ultima}
                : new String[] {control.titulo, control.canal, ""};
    }

    @Override
    public void bloquear() {
        Registro.nota("control web: bloquear");
        control.bloquear();
    }

    @Override
    public void abrirTvTimer() {
        control.abrirTvTimer();
    }

    @Override
    public void candado(int min) {
        control.candado(min);
    }

    @Override
    public void conceder(int tipo, long ms) {
        Registro.nota("control web: tiempo extra o desbloqueo");
        control.conceder(tipo, ms);
    }

    @Override
    public void guardarEstado() {
        control.guardar();
    }

    @Override
    public void guardarConfig() {
        Registro.nota("control web: cambian los ajustes");
        control.datos.guardarConfig(control.reglas);
    }

    @Override
    public void ponerShorts(boolean x) {
        control.datos.prefs.edit().putBoolean("sinShorts", x).apply();
        control.cargarContenido();
    }

    @Override
    public void ponerCapturas(boolean x) {
        Registro.nota("control web: capturas " + (x ? "activadas" : "apagadas"));
        control.datos.prefs.edit().putBoolean("capturas", x).apply();
        control.avisoCapturas = false;
    }

    @Override
    public boolean capturar() {
        return enUso()
                && !MainActivity.escribePin()
                && control.suena
                && control.capturas.tomar(control.caratula);
    }

    @Override
    public void ponerEnCero() {
        control.ponerEnCero();
    }

    @Override
    public void suspender(boolean si) {
        Registro.nota("control web: suspender o reanudar");
        control.suspender(si);
    }

    @Override
    public int opcion(String k) {
        if (k.equals("cronometro")) return control.avisos.modoCrono();
        if (k.equals("alEncender")) return control.alEncender();
        if (k.equals("acceso")) return control.acceso();
        if (k.equals("nivelReto")) return control.nivelReto();
        if (k.equals("intro")) return control.datos.prefs.getBoolean("intro", true) ? 1 : 0;
        if (k.equals("tema")) return control.tema();
        if (k.equals("colorTv")) return control.colorTv();
        if (k.equals("claroDesde")) return control.temaDesde();
        if (k.equals("oscuroDesde")) return control.temaHasta();
        if (k.equals("reposo")) return control.bloqueo.minutosReposo();
        if (k.equals("modoCanales")) return control.modoCanales;
        if (k.equals("ingreso")) return control.conIngreso() ? 1 : 0;
        if (k.equals("modoHijos")) return control.modoHijos() ? 1 : 0;
        if (k.equals("ninoSolo")) return control.ninoSolo() ? 1 : 0;
        if (k.equals("colegio")) return control.conColegio() ? 1 : 0;
        if (k.equals("horaDe")) return control.hora.fuente();
        if (k.equals("formatoHora")) return Equipo.doce ? 1 : 0;
        if (k.equals("unidad")) return control.clima.fahrenheit() ? 1 : 0;
        if (k.equals("datosTv")) return control.conDatos() ? 1 : 0;
        if (k.equals("padreCada")) return control.padreCada();
        if (k.equals("enEspera")) return enEspera() ? 1 : 0;
        throw new IllegalArgumentException(k);
    }

    @Override
    public void ponerOpcion(String k, int v) {
        Registro.nota("control web: " + k + " = " + v);
        if (k.equals("formatoHora")) {
            control.ponerDoce(v == 1);
            return;
        }
        if (k.equals("horaDe")) {
            control.hora.ponerFuente(v);
            return;
        }
        SharedPreferences.Editor e = control.datos.prefs.edit();
        if (k.equals("intro")) {
            e.putBoolean(k, v == 1).apply();
        } else {
            e.putInt(k, v).apply();
        }
        if (k.equals("modoCanales")) control.cargarContenido();
        if (k.equals("enEspera")) revisarEspera();
    }

    @Override
    public String idiomaApp() {
        return Idioma.elegido(control.contexto);
    }

    @Override
    public void ponerIdioma(String s) {
        Idioma.elegir(control.contexto, s);
        Vigia.iniciar(control.contexto);
    }

    @Override
    public Collection<String> canalesVistos() {
        return control.vistos;
    }

    @Override
    public Collection<String> canalesMarcados() {
        return control.canales;
    }

    @Override
    public void marcarCanal(String canal, boolean si) {
        Set<String> n = new HashSet<String>(control.canales);
        if (si) {
            n.add(canal);
        } else {
            n.remove(canal);
        }
        control.datos.prefs.edit().putStringSet("canales", n).apply();
        control.cargarContenido();
    }

    @Override
    public String quien() {
        return control.ingreso.quien;
    }

    @Override
    public boolean elige() {
        return control.ingreso.pregunta;
    }

    @Override
    public boolean bienvenida() {
        return control.ingreso.bienvenida;
    }

    @Override
    public void permitir(String app, boolean si) {
        Registro.nota("control web: " + (si ? "permite " : "no permite ") + app);
        control.permitir(app, si);
    }

    @Override
    public void permitirTodas(boolean si) {
        control.permitirTodas(si);
    }

    @Override
    public List<Ingreso.Hijo> hijos() {
        return control.hijos();
    }

    @Override
    public Personas personas() {
        return control.personas();
    }

    @Override
    public void guardarPersonas() {
        control.guardarPersonas();
    }

    @Override
    public void ponerHijo(int i, Ingreso.Hijo h) {
        control.ponerHijo(i, h);
    }

    @Override
    public void quitarHijo(int i) {
        control.quitarHijo(i);
    }

    @Override
    public String estadoHora() {
        return control.hora.estado();
    }

    @Override
    public String servidorHora() {
        return control.hora.servidor();
    }

    @Override
    public void ponerServidorHora(String s) {
        control.hora.ponerServidor(s);
    }

    @Override
    public TimeZone zona() {
        return control.zona();
    }

    @Override
    public String zonaElegida() {
        return control.hora.zona();
    }

    @Override
    public void ponerZona(String id) {
        control.hora.ponerZona(id);
    }

    @Override
    public void ponerHora(long t) {
        control.hora.ponerManual(t);
    }

    @Override
    public String clima() {
        return control.clima.estado();
    }

    @Override
    public String ciudad() {
        return control.clima.ciudad();
    }

    @Override
    public void ponerCiudad(String s) {
        control.clima.poner(s);
    }

    @Override
    public long despierto() {
        return SystemClock.uptimeMillis();
    }

    @Override
    public JSONObject actualizacion() throws JSONException {
        return Actualizador.de(control.contexto).json();
    }

    @Override
    public void buscarVersion() {
        Actualizador.de(control.contexto).buscar();
    }

    @Override
    public void avisarVersion(boolean si) {
        Actualizador.de(control.contexto).avisar(si);
    }

    @Override
    public boolean canalVersion(int canal) {
        return Actualizador.de(control.contexto).ponerCanal(canal);
    }

    @Override
    public boolean actualizar() {
        Registro.nota("control web: actualizar la app");
        return Actualizador.de(control.contexto).actualizar();
    }

    @Override
    public void probar() {
        Registro.nota("control web: probar el bloqueo");
        control.finAjustes();
        control.reglas.motor.bloquear(Motor.MIN);
        control.guardar();
    }

    @Override
    public JSONObject ayuda(String idioma) throws JSONException {
        Context c = control.contexto;
        Resources r = Idioma.en(c, idioma);
        JSONArray p = new JSONArray(), novedades = new JSONArray();
        if (completa()) p.put(permiso("acc", BloqueoService.instancia != null));
        p.put(permiso("superponer", Permisos.superponer(c)));
        p.put(permiso("uso", Permisos.uso(c)));
        p.put(permiso("bateria", Permisos.sinAhorro(c)));
        if (completa()) {
            p.put(permiso("notif", Permisos.avisos(c)));
            p.put(permiso("admin", Permisos.admin(c)));
        }
        if (Edicion.DEPURACION) p.put(permiso("depuracion", depura()));
        for (String s : r.getStringArray(R.array.ac_cambios)) {
            int i = s.indexOf('|');
            novedades.put(new JSONArray().put(s.substring(0, i)).put(s.substring(i + 1)));
        }
        return new JSONObject()
                .put("version", version())
                .put("completa", completa())
                .put("protegido", protegido())
                .put("dispositivo", dispositivo(r))
                .put("inicio", control.inicio())
                .put("permisos", p)
                .put(
                        "panel",
                        new JSONObject()
                                .put("activo", control.panel.vinculado())
                                .put("direccion", control.panel.direccion()))
                .put("medicion", new JSONObject().put("activo", control.enlace.activo()))
                .put("novedades", novedades)
                .put("lema", r.getString(R.string.lema))
                .put("nota", r.getString(R.string.ac_nota))
                .put("autor", r.getString(R.string.ac_dev_d))
                .put("tecnologias", r.getString(R.string.ac_tec_d))
                .put("licencia", r.getString(R.string.ac_lic_d));
    }

    private JSONArray dispositivo(Resources r) {
        JSONArray l = new JSONArray();
        for (String[] x : Dispositivo.leer(control, r)) {
            l.put(new JSONArray().put(x[0]).put(x[1]).put(x[2]));
        }
        return l;
    }

    private static JSONObject permiso(String k, boolean ok) throws JSONException {
        return new JSONObject().put("cual", k).put("ok", ok);
    }

    @Override
    public int suspension() {
        return control.suspension();
    }

    @Override
    public void ponerSuspension(int min) {
        control.ponerSuspension(min);
    }

    @Override
    public void borrarHistorial() {
        Registro.nota("control web: se borra el historial");
        control.historial.borrar();
        ordenes.historico.borrar();
        control.capturas.borrar();
    }
}
