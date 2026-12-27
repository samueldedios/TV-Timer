package pe.homelab.pausatv;

import android.app.Notification;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.WindowManager;

/**
 * Mide con "Acceso a uso". En la edición directa aplica todos los límites. En la completa es el respaldo:
 * si alguien desactiva Accesibilidad, mantiene bloqueadas por el resto del día las apps con límite.
 */
public class Vigia extends Service implements Anfitrion {
    private final Handler h = new Handler(Looper.getMainLooper());
    private Control control;
    private String app = "";
    private long visto, sinAcceso;
    static boolean vivo;
    private boolean iniciado, protector;

    /** El protector de pantalla no cambia la app en primer plano; sin esto seguiría contando. */
    private final BroadcastReceiver suenos = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) { protector = Intent.ACTION_DREAMING_STARTED.equals(i.getAction()); }
    };

    static void iniciar(Context c) {
        Intent i = new Intent(c, Vigia.class);
        try {
            // startForegroundService existe desde Android 8; el proyecto compila con la API 23.
            if (Build.VERSION.SDK_INT >= 26) Context.class.getMethod("startForegroundService", Intent.class).invoke(c, i);
            else c.startService(i);
        } catch (Exception e) { Log.e("PausaTV", "vigia", e); }
    }

    private final Runnable ciclo = new Runnable() {
        @Override public void run() {
            h.postDelayed(this, 1000);
            try { paso(); } catch (RuntimeException e) { Log.e("PausaTV", "vigia", e); }
        }
    };

    private void paso() {
        long t = SystemClock.elapsedRealtime();
        if (BloqueoService.instancia != null) {
            sinAcceso = 0;
            control.reglas.manipulado = false;
            control.soltar(this);
            return;
        }
        if (!Permisos.superponer(this) || !Permisos.uso(this)) return;
        if (!Permisos.completa(this)) {
            control.reglas.manipulado = false;
            mirarUso();
            control.paso(this, protector ? "dream" : app);
            return;
        }
        if (!control.datos.p.getBoolean("tuvoAcceso", false)) return;
        // Tras encender el TV, Accesibilidad tarda unos segundos en conectarse.
        if (sinAcceso == 0) sinAcceso = t;
        if (t - sinAcceso < 30000) return;
        control.reglas.manipulado = true;
        mirarUso();
        control.paso(this, protector ? "dream" : app);
    }

    private void mirarUso() {
        long ahora = System.currentTimeMillis();
        UsageEvents q = ((UsageStatsManager) getSystemService("usagestats"))
                .queryEvents(visto == 0 || visto > ahora ? ahora - 24 * 3600000L : visto - 2000, ahora);
        visto = ahora;
        UsageEvents.Event e = new UsageEvents.Event();
        while (q != null && q.hasNextEvent()) {
            q.getNextEvent(e);
            if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) app = e.getPackageName();
        }
    }

    @Override public void onCreate() {
        super.onCreate();
        control = Control.de(this);
        try {
            startForeground(1, aviso());
        } catch (RuntimeException e) {
            // Desde Android 12 el sistema puede negarlo si reinicia el servicio en segundo plano.
            // Accesibilidad sigue activa; el respaldo vuelve al abrir la app o al encender el TV.
            Log.w("PausaTV", "respaldo no permitido ahora", e);
            stopSelf();
            return;
        }
        IntentFilter f = new IntentFilter(Intent.ACTION_DREAMING_STARTED);
        f.addAction(Intent.ACTION_DREAMING_STOPPED);
        registerReceiver(suenos, f);
        iniciado = true;
        vivo = true;
        h.post(ciclo);
    }

    @Override public int onStartCommand(Intent i, int f, int id) {
        // Al cambiar el idioma se vuelve a llamar: actualiza el texto de la notificación.
        if (iniciado) ((android.app.NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(1, aviso());
        return START_STICKY;
    }
    @Override public void onDestroy() {
        h.removeCallbacks(ciclo);
        if (iniciado) { unregisterReceiver(suenos); vivo = false; control.guardar(); }
        control.soltar(this); super.onDestroy(); }
    @Override public IBinder onBind(Intent i) { return null; }

    private Notification aviso() {
        Notification.Builder b = new Notification.Builder(this).setSmallIcon(R.drawable.icono_aviso)
                .setContentTitle("Pausa TV").setContentText(Idioma.t(this, R.string.control_activo));
        if (Build.VERSION.SDK_INT >= 26) try {
            Class<?> c = Class.forName("android.app.NotificationChannel");
            Object canal = c.getConstructor(String.class, CharSequence.class, int.class).newInstance("control", Idioma.t(this, R.string.canal_aviso), 2);
            Object nm = getSystemService(NOTIFICATION_SERVICE);
            nm.getClass().getMethod("createNotificationChannel", c).invoke(nm, canal);
            b.getClass().getMethod("setChannelId", String.class).invoke(b, "control");
        } catch (Exception e) { Log.e("PausaTV", "canal", e); }
        return b.build();
    }

    @Override public Context contexto() { return this; }
    @Override public int tipoVentana() {
        return Build.VERSION.SDK_INT >= 26 ? 2038 /* TYPE_APPLICATION_OVERLAY */ : WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
    }
    @Override public void inicio() {
        app = "";
        startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }
    @Override public void atras() { inicio(); }
}
