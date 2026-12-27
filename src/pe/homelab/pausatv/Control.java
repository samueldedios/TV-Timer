package pe.homelab.pausatv;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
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
    private TextView titulo, mensaje, cuenta, ayuda, banner;
    private LinearLayout opciones;
    private PinVista pin;
    private int tipo, tipoCapa, opcion, fallos;
    private long esperaHasta, ultimaTecla;

    private final AudioManager.OnAudioFocusChangeListener foco = new AudioManager.OnAudioFocusChangeListener() {
        @Override public void onAudioFocusChange(int c) { }
    };

    private Control(Context c) {
        cx = c;
        datos = new Datos(c);
        audio = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
        energia = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        medios = (MediaSessionManager) c.getSystemService(Context.MEDIA_SESSION_SERVICE);
        reloj.desfase = datos.p.getLong("desfase", 0);
        datos.cargar(reglas);
        cargarContenido();
        enlace = new Enlace(c, this);
        long t = ahora();
        reglas.motor.reanudar(t, SystemClock.elapsedRealtime());
    }

    static boolean esYoutube(String p) {
        return p.startsWith("com.google.android.youtube") || p.startsWith("com.liskovsoft.") || p.startsWith("org.smarttube");
    }

    void cargarContenido() {
        sinShorts = datos.p.getBoolean("sinShorts", false);
        modoCanales = datos.p.getInt("modoCanales", 0);
        canales = datos.conjunto("canales");
        vistos = datos.conjunto("vistos");
    }

    private boolean auto(String k) { return Settings.Global.getInt(cx.getContentResolver(), k, 1) == 1; }

    /** Hora protegida contra cambios manuales del reloj y de la zona horaria. */
    long ahora() {
        long t = reloj.ahora(System.currentTimeMillis(), SystemClock.elapsedRealtime(), auto("auto_time"));
        String z = datos.p.getString("zona", null);
        if (z == null || (auto("auto_time_zone") && !z.equals(TimeZone.getDefault().getID()))) fijarZona();
        reglas.zona = zona().getOffset(t);
        return t;
    }

    private TimeZone zona() { return TimeZone.getTimeZone(datos.p.getString("zona", TimeZone.getDefault().getID())); }
    private void fijarZona() { datos.p.edit().putString("zona", TimeZone.getDefault().getID()).apply(); }

    /** Un adulto entró con PIN: se acepta la hora que muestra el TV. */
    void aceptarHora() { reloj.desfase = 0; fijarZona(); }

    boolean cubierto() { return capa != null; }
    void guardar() { datos.p.edit().putLong("desfase", reloj.desfase).apply(); datos.guardar(reglas); }

    void paso(Anfitrion a, String actual) {
        n++;
        app = actual;
        boolean activo = energia.isInteractive() && !app.contains("dream") && !app.contains("screensaver");
        boolean yt = esYoutube(app);
        long t = ahora();
        reglas.tick(t, SystemClock.elapsedRealtime(), app, activo, yt);
        tipo = reglas.decidir(t, app, yt);
        if (tipo != Reglas.LIBRE) {
            quitarBanner();
            if (capa != null && (dueno != a || tipoCapa != tipo)) quitarCapa();
            if (capa == null) { mostrarCapa(a); guardar(); enlace.evento("bloqueo", MOTIVOS[tipo], 0); enlace.enviar(app, tipo); }
            actualizar();
            if (audio.isMusicActive()) pausar();
        } else {
            if (capa != null) { quitarCapa(); guardar(); enlace.evento("libre", MOTIVOS[tipoCapa], 0); enlace.enviar(app, tipo); }
            if (activo) avisar(a, t, yt);
            medios(a, yt);
        }
        if (n % 10 == 0) guardar();
        if (n % 60 == 0) enlace.enviar(app, tipo);
    }

    private void avisar(Anfitrion a, long t, boolean yt) {
        long q = reglas.queda(t, app, yt);
        if (!app.equals(appAviso)) { appAviso = app; quedaba = Reglas.INF; }
        if (q > 0 && ((quedaba > 5 * Reglas.MIN && q <= 5 * Reglas.MIN) || (quedaba > Reglas.MIN && q <= Reglas.MIN))) {
            mostrarBanner(a, t(R.string.aviso_queda, Idioma.duracion(cx, q)));
        }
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
    private int dp(int x) { return (int) (x * cx.getResources().getDisplayMetrics().density); }

    private void mostrarBanner(Anfitrion a, String s) {
        quitarBanner();
        TextView t = new TextView(a.contexto());
        t.setText(s);
        t.setTextSize(22);
        t.setTextColor(0xFF0F2230);
        t.setBackgroundColor(0xFFFFC857);
        t.setPadding(dp(24), dp(12), dp(24), dp(12));
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-2, -2, a.tipoVentana(),
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.y = dp(32);
        try { wm(a).addView(t, lp); } catch (RuntimeException e) { Log.e("PausaTV", "banner", e); return; }
        banner = t;
        duenoBanner = a;
        h.postDelayed(ocultarBanner, 8000);
    }

    private Anfitrion duenoBanner;
    private final Runnable ocultarBanner = new Runnable() { @Override public void run() { quitarBanner(); } };

    private void quitarBanner() {
        h.removeCallbacks(ocultarBanner);
        if (banner == null) return;
        try { wm(duenoBanner).removeViewImmediate(banner); } catch (RuntimeException e) { Log.e("PausaTV", "banner", e); }
        banner = null;
    }

    private boolean soloApp() { return tipoCapa == Reglas.APP || tipoCapa == Reglas.MANIPULADO; }

    private void mostrarCapa(Anfitrion a) {
        Context c = a.contexto();
        FrameLayout f = new FrameLayout(c) {
            @Override public boolean dispatchKeyEvent(KeyEvent e) { return tecla(e) || super.dispatchKeyEvent(e); }
        };
        f.setBackgroundColor(0xFF0F2230);
        f.setFocusable(true);
        f.setFocusableInTouchMode(true);
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setGravity(Gravity.CENTER);
        titulo = texto(c, v, 24, 0xFFFFC857);
        mensaje = texto(c, v, 44, Color.WHITE);
        cuenta = texto(c, v, 30, 0xFFB9CCD8);
        pin = new PinVista(c);
        pin.setVisibility(View.GONE);
        v.addView(pin);
        opciones = new LinearLayout(c);
        opciones.setGravity(Gravity.CENTER);
        opciones.setVisibility(View.GONE);
        for (long x : EXTRA) texto(c, opciones, 22, Color.WHITE).setText(x < 0 ? t(R.string.quitar_bloqueo) : "+" + x / Reglas.MIN + " min");
        v.addView(opciones);
        ayuda = texto(c, v, 16, 0xFFB9CCD8);
        f.addView(v, new FrameLayout.LayoutParams(-1, -1));
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams(-1, -1, a.tipoVentana(),
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.OPAQUE);
        lp.setTitle("Pausa TV");
        wm(a).addView(f, lp);
        capa = f;
        dueno = a;
        tipoCapa = tipo;
        f.requestFocus();
        audio.requestAudioFocus(foco, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        pausar();
    }

    private TextView texto(Context c, LinearLayout v, int sp, int color) {
        TextView t = new TextView(c);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(14), dp(10), dp(14), dp(10));
        v.addView(t);
        return t;
    }

    private void quitarCapa() {
        if (capa == null) return;
        try { wm(dueno).removeViewImmediate(capa); } catch (RuntimeException e) { Log.e("PausaTV", "quitar", e); }
        capa = null;
        dueno = null;
        audio.abandonAudioFocus(foco);
    }

    /** El servicio se cierra: retira sus ventanas. */
    void soltar(Anfitrion a) {
        if (dueno == a) quitarCapa();
        if (duenoBanner == a) quitarBanner();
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

    private void actualizar() {
        long t = ahora(), e = SystemClock.elapsedRealtime(), hasta = reglas.hasta;
        String s = "", m;
        if (tipo == Reglas.MANUAL) m = t(R.string.pide_adulto);
        else if (tipo == Reglas.CICLO) m = t(R.string.vuelve_en, Idioma.duracion(cx, hasta - t));
        else m = reapertura(hasta, tipo == Reglas.SUENO);
        if (tipo == Reglas.MANUAL) s = t(R.string.tv_bloqueado);
        else if (tipo == Reglas.CICLO) s = t(R.string.fin_youtube);
        else if (tipo == Reglas.SUENO) s = t(R.string.hora_dormir);
        else if (tipo == Reglas.TV) s = t(R.string.fin_tv);
        else if (tipo == Reglas.APP) s = t(reglas.limiteApp(t, app) == 0 ? R.string.app_bloqueada : R.string.fin_app, nombre(app));
        else if (tipo == Reglas.MANIPULADO) s = t(R.string.permiso_quitado);
        titulo.setText(s);
        mensaje.setText(m);
        cuenta.setText(hasta < 0 ? "" : Motor.cuenta(hasta - t));

        boolean p = pin.getVisibility() == View.VISIBLE, o = opciones.getVisibility() == View.VISIBLE;
        if ((p || o) && e - ultimaTecla > 20000) { pin.setVisibility(View.GONE); opciones.setVisibility(View.GONE); p = o = false; }
        if (e < esperaHasta) ayuda.setText(t(R.string.pin_espera, (int) ((esperaHasta - e) / 1000 + 1)));
        else if (o) ayuda.setText(t(R.string.elige));
        else if (p) ayuda.setText((fallos > 0 ? t(R.string.pin_mal) + ". " : "") + t(R.string.ayuda_pin));
        else ayuda.setText(t(R.string.padres) + (soloApp() ? "  \u00b7  " + t(R.string.ir_inicio) : ""));
        for (int i = 0; i < EXTRA.length; i++) {
            TextView x = (TextView) opciones.getChildAt(i);
            x.setBackgroundColor(i == opcion ? 0xFFFFC857 : 0xFF1B3242);
            x.setTextColor(i == opcion ? 0xFF0F2230 : Color.WHITE);
        }
    }

    /** Mientras hay bloqueo consume todo menos encendido y volumen. */
    boolean tecla(KeyEvent ev) {
        int k = ev.getKeyCode();
        if (k == KeyEvent.KEYCODE_POWER || k == KeyEvent.KEYCODE_SLEEP || k == KeyEvent.KEYCODE_WAKEUP
                || k == KeyEvent.KEYCODE_VOLUME_UP || k == KeyEvent.KEYCODE_VOLUME_DOWN || k == KeyEvent.KEYCODE_VOLUME_MUTE) return false;
        if (ev.getAction() != KeyEvent.ACTION_DOWN || capa == null) return true;
        long e = SystemClock.elapsedRealtime();
        boolean p = pin.getVisibility() == View.VISIBLE, o = opciones.getVisibility() == View.VISIBLE;
        if (soloApp() && (k == KeyEvent.KEYCODE_HOME || (k == KeyEvent.KEYCODE_BACK && !p && !o))) {
            final Anfitrion a = dueno;
            h.post(new Runnable() { @Override public void run() { quitarCapa(); a.inicio(); } });
            return true;
        }
        if (e < esperaHasta) return true;
        ultimaTecla = e;
        if (o) {
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) opcion = Math.max(0, opcion - 1);
            else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) opcion = Math.min(EXTRA.length - 1, opcion + 1);
            else if (k == KeyEvent.KEYCODE_BACK) opciones.setVisibility(View.GONE);
            else if (PinVista.esOk(k)) { conceder(EXTRA[opcion]); return true; }
        } else if (!p) {
            if (PinVista.esOk(k)) { pin.limpiar(); pin.setVisibility(View.VISIBLE); }
        } else if (k == KeyEvent.KEYCODE_BACK) {
            pin.setVisibility(View.GONE);
        } else if (pin.tecla(k)) {
            if (datos.pinCorrecto(pin.pin.valor())) {
                fallos = 0;
                opcion = 0;
                pin.setVisibility(View.GONE);
                opciones.setVisibility(View.VISIBLE);
            } else {
                pin.limpiar();
                if (++fallos >= 5) { fallos = 0; esperaHasta = e + 60000; pin.setVisibility(View.GONE); }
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
        guardar();
        // Fuera del despacho de la tecla, para no retirar la vista que la procesa.
        h.post(new Runnable() { @Override public void run() { quitarCapa(); } });
    }
}
