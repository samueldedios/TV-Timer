// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Intent;
import android.media.AudioManager;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.view.KeyEvent;
import android.view.inputmethod.BaseInputConnection;

import java.io.IOException;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/**
 * El control remoto de la web. Dentro de TV Timer y de su bloqueo, las teclas se entregan
 * directamente y no hace falta ningún permiso. En otras apps las manda la Accesibilidad o, si no
 * alcanza, la depuración del propio TV. Con el bloqueo puesto, ninguna tecla llega a lo de atrás.
 */
final class Remoto {
    /** Hay una tecla de la web en curso: {@link PinVista} la trata con más cuidado. */
    static boolean pulsando;

    /** Cuánto se deja abierta la depuración, para que las teclas seguidas no esperen. */
    private static final long OCIO = 45000;

    private final Control control;
    private Adb adb;
    private long usada;

    Remoto(Control control) {
        this.control = control;
    }

    /** Las flechas llegan también a las demás apps, no solo a TV Timer. */
    boolean mandaTodo() {
        return depura() || (BloqueoService.instancia != null && Build.VERSION.SDK_INT >= 33);
    }

    private boolean depura() {
        return Edicion.DEPURACION
                && Settings.Global.getInt(
                                control.contexto.getContentResolver(),
                                Settings.Global.ADB_ENABLED,
                                0)
                        == 1;
    }

    /** Espera al TV, así que nunca desde el hilo principal. De a una, en el orden en que llegan. */
    synchronized Web.Respuesta pulsar(final int k) throws Exception {
        if (!control.energia.isInteractive()) return Web.Respuesta.error(409, "tv_apagado");
        if (enPrincipal(
                new Callable<Boolean>() {
                    @Override
                    public Boolean call() {
                        return aqui(k);
                    }
                })) return Web.Respuesta.json(200, "{}");
        if (!depura()) return Web.Respuesta.error(409, "sin_teclas");
        try {
            porAdb("input keyevent " + k);
            return Web.Respuesta.json(200, "{}");
        } catch (Exception e) {
            soltarAdb();
            return Mando.sinConexion(e);
        }
    }

    private boolean enPrincipal(Callable<Boolean> c) throws Exception {
        FutureTask<Boolean> f = new FutureTask<Boolean>(c);
        control.principal.post(f);
        try {
            return f.get(6, TimeUnit.SECONDS);
        } finally {
            f.cancel(false);
        }
    }

    /** Lo que se puede hacer sin la depuración. Falso si no alcanzó. */
    private boolean aqui(int k) {
        if (Teclas.volumen(k)) return volumen(k);
        if (control.cubierto()) {
            pulsando = true;
            try {
                control.bloqueo.tecla(new KeyEvent(KeyEvent.ACTION_DOWN, k));
            } finally {
                pulsando = false;
            }
            return true;
        }
        if (k == Teclas.REPRODUCIR) {
            long t = SystemClock.uptimeMillis();
            for (int a : new int[] {KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP}) {
                control.audio.dispatchMediaKeyEvent(new KeyEvent(t, t, a, k, 0));
            }
            return true;
        }
        MainActivity m = MainActivity.conFoco();
        if (m != null && k != Teclas.INICIO) {
            enAjustes(m, k);
            return true;
        }
        BloqueoService b = BloqueoService.instancia;
        int accion = Teclas.accion(k, Build.VERSION.SDK_INT);
        if (b != null && accion > 0 && b.performGlobalAction(accion)) return true;
        if (k != Teclas.INICIO) return false;
        control.contexto.startActivity(
                new Intent(Intent.ACTION_MAIN)
                        .addCategory(Intent.CATEGORY_HOME)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        return true;
    }

    /** Los ajustes de la app. Por la vía de un teclado, para que las flechas muevan el foco. */
    private void enAjustes(MainActivity m, int k) {
        MainActivity.toque = SystemClock.elapsedRealtime();
        pulsando = true;
        try {
            if (k == Teclas.ATRAS) {
                m.onBackPressed();
            } else if (m.conPin()) {
                m.dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, k));
            } else {
                BaseInputConnection c = new BaseInputConnection(m.getWindow().getDecorView(), true);
                long t = SystemClock.uptimeMillis();
                c.sendKeyEvent(new KeyEvent(t, t, KeyEvent.ACTION_DOWN, k, 0));
                c.sendKeyEvent(new KeyEvent(t, t + 20, KeyEvent.ACTION_UP, k, 0));
            }
        } finally {
            pulsando = false;
        }
    }

    /** Muchos TV box tienen el volumen fijo y lo cambian por HDMI: ahí va la tecla. */
    private boolean volumen(int k) {
        if (control.audio.isVolumeFixed()) return false;
        int d =
                k == Teclas.SUBIR
                        ? AudioManager.ADJUST_RAISE
                        : k == Teclas.BAJAR
                                ? AudioManager.ADJUST_LOWER
                                : Build.VERSION.SDK_INT >= 23
                                        ? AudioManager.ADJUST_TOGGLE_MUTE
                                        : AudioManager.ADJUST_SAME;
        control.audio.adjustStreamVolume(AudioManager.STREAM_MUSIC, d, AudioManager.FLAG_SHOW_UI);
        return true;
    }

    // ---- Depuración del propio TV ----

    private void porAdb(String orden) throws Exception {
        boolean abierta = adb != null;
        try {
            if (!abierta) conectar();
            adb.orden(orden);
        } catch (IOException e) {
            // Pudo cortarse mientras no se usaba: se intenta una vez más.
            if (!abierta || e instanceof Adb.SinPermiso) throw e;
            soltarAdb();
            conectar();
            adb.orden(orden);
        }
        usada = SystemClock.elapsedRealtime();
    }

    private void conectar() throws Exception {
        Adb a = control.adb();
        try {
            a.conectar(5555, 15000);
        } catch (IOException e) {
            a.cerrar();
            throw e;
        }
        adb = a;
        usada = SystemClock.elapsedRealtime();
        new Thread("remoto") {
            @Override
            public void run() {
                while (sigue()) SystemClock.sleep(5000);
            }
        }.start();
    }

    private synchronized boolean sigue() {
        if (adb != null && SystemClock.elapsedRealtime() - usada > OCIO) soltarAdb();
        return adb != null;
    }

    private void soltarAdb() {
        if (adb != null) adb.cerrar();
        adb = null;
    }

    // ---- Encender ----

    /**
     * Prende la pantalla de un TV en espera. Si el TV cortó la red al apagarse, el pedido no llega:
     * eso no lo puede resolver ninguna app.
     */
    Web.Respuesta encender() {
        if (control.energia.isInteractive()) return Web.Respuesta.json(200, "{}");
        Registro.nota("control web: encender el TV");
        control.principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        Encender.abrir(control.contexto, control.energia);
                    }
                });
        if (seEncendio()) return Web.Respuesta.json(200, "{}");
        if (!depura()) return Web.Respuesta.error(409, "sin_encender");
        try {
            synchronized (this) {
                porAdb("input keyevent 224");
            }
        } catch (Exception e) {
            synchronized (this) {
                soltarAdb();
            }
            Registro.error("encender por la depuración", e);
        }
        return seEncendio()
                ? Web.Respuesta.json(200, "{}")
                : Web.Respuesta.error(409, "sin_encender");
    }

    private boolean seEncendio() {
        for (int i = 0; i < 15 && !control.energia.isInteractive(); i++) SystemClock.sleep(200);
        return control.energia.isInteractive();
    }
}
