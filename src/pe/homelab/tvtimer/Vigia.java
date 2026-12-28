// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.WindowManager;

/**
 * Mide con "Acceso a uso". En la edición directa aplica todos los límites. En la completa es el
 * respaldo: si alguien desactiva Accesibilidad, mantiene bloqueadas por el resto del día las apps
 * con límite.
 */
public class Vigia extends Service implements Anfitrion {
    private final Handler principal = new Handler(Looper.getMainLooper());
    private Control control;
    private String app = "";
    private long visto, sinAcceso;
    static boolean vivo;
    private boolean iniciado, falta;

    static void iniciar(Context c) {
        iniciar(c, true);
    }

    /**
     * conPantalla: si Android niega el servicio en segundo plano, lo intenta desde una pantalla
     * invisible.
     */
    static void iniciar(Context c, boolean conPantalla) {
        // Ya está en marcha: pedirlo otra vez solo actualiza la notificación, sin abrir otro plazo
        // de Android.
        Vigia v = instancia;
        if (vivo && v != null) {
            v.alFrente();
            return;
        }
        Intent i = new Intent(c, Vigia.class);
        try {
            // startForegroundService existe desde Android 8; el proyecto compila con la API 23.
            if (Build.VERSION.SDK_INT >= 26) {
                Context.class.getMethod("startForegroundService", Intent.class).invoke(c, i);
            } else {
                c.startService(i);
            }
        } catch (Exception e) {
            Registro.error("no se pudo iniciar el servicio", e);
            // Con "Mostrar sobre otras apps", Android sí permite abrir una pantalla propia en
            // segundo plano.
            if (conPantalla && Permisos.superponer(c)) {
                try {
                    c.startActivity(
                            new Intent(c, Iniciar.class)
                                    .addFlags(
                                            Intent.FLAG_ACTIVITY_NEW_TASK
                                                    | Intent.FLAG_ACTIVITY_NO_ANIMATION));
                } catch (RuntimeException x) {
                    Registro.error("tampoco desde una pantalla", x);
                }
            }
        }
    }

    private String fallo = "";
    private final Runnable ciclo =
            new Runnable() {
                @Override
                public void run() {
                    principal.postDelayed(this, control.proximoSegundo());
                    try {
                        paso();
                        fallo = "";
                    } catch (RuntimeException e) {
                        // El mismo error cada segundo se anota una vez.
                        if (!fallo.equals(String.valueOf(e))) {
                            fallo = String.valueOf(e);
                            Registro.error("ciclo", e);
                        }
                    }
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
        boolean uso = Permisos.uso(this);
        if (!Permisos.completa(this)) {
            boolean listo = uso && Permisos.superponer(this),
                    tuvo = control.datos.prefs.getBoolean("tuvoDirecta", false);
            if (listo && !tuvo) control.datos.prefs.edit().putBoolean("tuvoDirecta", true).apply();
            if (falta != (tuvo && !listo)) {
                falta = tuvo && !listo;
                ((NotificationManager) getSystemService(NOTIFICATION_SERVICE)).notify(1, aviso());
            }
            // Sin "Acceso a uso" no se sabe qué app se ve: se bloquea todo el TV hasta que entre un
            // adulto.
            control.reglas.sinUso = tuvo && !uso;
            control.reglas.manipulado = false;
            if (!Permisos.superponer(this) || (!uso && !tuvo)) return;
            if (!uso) {
                control.paso(this, "");
                return;
            }
            mirarUso();
            control.paso(this, app);
            return;
        }
        if (!uso
                || !Permisos.superponer(this)
                || !control.datos.prefs.getBoolean("tuvoAcceso", false)) {
            return;
        }
        // Tras encender el TV, Accesibilidad tarda unos segundos en conectarse.
        if (sinAcceso == 0) sinAcceso = t;
        if (t - sinAcceso < 30000) return;
        control.reglas.manipulado = true;
        mirarUso();
        control.paso(this, app);
    }

    private void mirarUso() {
        long ahora = System.currentTimeMillis();
        UsageEvents q =
                ((UsageStatsManager) getSystemService("usagestats"))
                        .queryEvents(
                                visto == 0 || visto > ahora ? ahora - 24 * 3600000L : visto - 2000,
                                ahora);
        visto = ahora;
        UsageEvents.Event e = new UsageEvents.Event();
        while (q != null && q.hasNextEvent()) {
            q.getNextEvent(e);
            if (e.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) app = e.getPackageName();
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        control = Control.de(this);
        Registro.nota("servicio creado");
        Repaso.programar(this);
        // Cada minuto comprueba que el servicio siga vivo, por si el sistema lo cerró en medio de
        // un bloqueo.
        ((AlarmManager) getSystemService(ALARM_SERVICE))
                .setInexactRepeating(
                        AlarmManager.ELAPSED_REALTIME,
                        SystemClock.elapsedRealtime() + 60000,
                        60000,
                        PendingIntent.getBroadcast(
                                this,
                                1,
                                new Intent(this, Arranque.class),
                                PendingIntent.FLAG_UPDATE_CURRENT
                                        | (Build.VERSION.SDK_INT >= 23
                                                ? PendingIntent.FLAG_IMMUTABLE
                                                : 0)));
        if (!alFrente()) {
            stopSelf();
            return;
        }
        instancia = this;
        iniciado = true;
        vivo = true;
        principal.post(ciclo);
    }

    private static Vigia instancia;

    /**
     * Android exige esta llamada tras CADA startForegroundService, aunque el servicio ya esté en
     * marcha; si falta, cierra la app a los 30 segundos. También actualiza el texto de la
     * notificación al cambiar el idioma.
     */
    private boolean alFrente() {
        try {
            startForeground(1, aviso());
            return true;
        } catch (RuntimeException e) {
            // Desde Android 12 el sistema puede negarlo si reinicia el servicio en segundo plano.
            // En la edición completa, Accesibilidad sigue activa. En la directa se reintenta con la
            // alarma.
            Registro.error("Android no permitió el servicio", e);
            return false;
        }
    }

    /** Si Android de verdad lo tiene en primer plano; algunos TV lo ignoran sin avisar. */
    private boolean enPrimerPlano() {
        for (ActivityManager.RunningServiceInfo r :
                ((ActivityManager) getSystemService(ACTIVITY_SERVICE)).getRunningServices(50)) {
            if (r.service.getClassName().equals(Vigia.class.getName())) return r.foreground;
        }
        return false;
    }

    @Override
    public int onStartCommand(Intent i, int f, int id) {
        boolean ok = alFrente();
        Registro.nota("servicio pedido, en primer plano=" + (enPrimerPlano() ? 1 : 0));
        if (!ok && !iniciado) stopSelf();
        return START_STICKY;
    }

    @Override
    public void onTaskRemoved(Intent i) {
        Registro.problema("se quitó la app de las recientes");
    }

    @Override
    public void onTrimMemory(int n) {
        if (n >= 10) Registro.nota("el TV pide liberar memoria, nivel " + n);
    }

    @Override
    public void onDestroy() {
        Registro.problema("servicio detenido");
        if (instancia == this) instancia = null;
        principal.removeCallbacks(ciclo);
        if (iniciado) {
            vivo = false;
            control.guardar();
        }
        control.soltar(this);
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }

    private Notification aviso() {
        Notification.Builder b =
                new Notification.Builder(this)
                        .setSmallIcon(R.drawable.icono_aviso)
                        .setContentTitle("TV Timer")
                        .setContentText(
                                Idioma.t(
                                        this,
                                        falta
                                                ? R.string.permiso_quitado
                                                : R.string.control_activo));
        if (Build.VERSION.SDK_INT >= 26) {
            try {
                Class<?> c = Class.forName("android.app.NotificationChannel");
                Object canal =
                        c.getConstructor(String.class, CharSequence.class, int.class)
                                .newInstance("control", Idioma.t(this, R.string.canal_aviso), 2);
                Object nm = getSystemService(NOTIFICATION_SERVICE);
                nm.getClass().getMethod("createNotificationChannel", c).invoke(nm, canal);
                b.getClass().getMethod("setChannelId", String.class).invoke(b, "control");
            } catch (Exception e) {
                Log.e("TVTimer", "canal", e);
            }
        }
        return b.build();
    }

    @Override
    public Context contexto() {
        return this;
    }

    @Override
    public int tipoVentana() {
        return Build.VERSION.SDK_INT >= 26
                ? 2038 /* TYPE_APPLICATION_OVERLAY */
                : WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
    }

    @Override
    public void inicio() {
        app = "";
        startActivity(
                new Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_HOME)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
    }

    @Override
    public boolean apagar() {
        return false;
    }

    @Override
    public void atras() {
        inicio();
    }
}
