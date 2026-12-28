// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.accessibilityservice.AccessibilityService;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Servicio de Accesibilidad, solo en la edición completa. Sabe al instante qué app se ve, recibe
 * las teclas durante un bloqueo y puede volver al Inicio o poner el TV en espera.
 */
public class BloqueoService extends AccessibilityService implements Anfitrion {
    static BloqueoService instancia;

    private Control control;
    private final Handler principal = new Handler(Looper.getMainLooper());
    private String app = "";
    private int pasos;
    private long gracia;

    private final Runnable ciclo =
            new Runnable() {
                @Override
                public void run() {
                    principal.postDelayed(this, control.proximoSegundo());
                    try {
                        if (pasos++ % 3 == 0
                                && !control.cubierto()
                                && SystemClock.elapsedRealtime() > gracia) {
                            mirarVentana();
                        }
                        control.paso(BloqueoService.this, app);
                    } catch (RuntimeException e) {
                        if (pasos % 60 == 1) Registro.error("ciclo", e);
                    }
                }
            };

    @Override
    protected void onServiceConnected() {
        instancia = this;
        Registro.abrir(getFilesDir());
        Registro.nota("Accesibilidad conectada");
        control = Control.de(this);
        control.datos.prefs.edit().putBoolean("tuvoAcceso", true).apply();
        principal.removeCallbacks(ciclo);
        principal.post(ciclo);
        Vigia.iniciar(this);
    }

    @Override
    public boolean onUnbind(Intent i) {
        cerrar();
        return super.onUnbind(i);
    }

    @Override
    public void onDestroy() {
        cerrar();
        super.onDestroy();
    }

    @Override
    public void onInterrupt() {}

    private void cerrar() {
        principal.removeCallbacks(ciclo);
        if (instancia != this) return;
        instancia = null;
        control.guardar();
        control.soltar(this);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (e.getEventType() == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
                && e.getPackageName() != null
                && !ventanaPropia(e)) {
            ponerApp(e.getPackageName().toString());
        }
    }

    /** Los avisos y la pantalla de bloqueo no cuentan como cambio de app; los ajustes sí. */
    private boolean ventanaPropia(AccessibilityEvent e) {
        return getPackageName().contentEquals(e.getPackageName())
                && !MainActivity.class
                        .getName()
                        .contentEquals(e.getClassName() == null ? "" : e.getClassName());
    }

    private void ponerApp(String p) {
        if (control == null || p.equals("android") || p.equals("com.android.systemui")) return;
        if (control.cubierto() && p.equals(getPackageName())) return;
        app = p;
    }

    private void mirarVentana() {
        AccessibilityNodeInfo r = getRootInActiveWindow();
        if (r == null) return;
        if (r.getPackageName() != null) ponerApp(r.getPackageName().toString());
        r.recycle();
    }

    @Override
    protected boolean onKeyEvent(KeyEvent e) {
        return control != null && control.cubierto() && control.bloqueo.tecla(e);
    }

    @Override
    public Context contexto() {
        return this;
    }

    @Override
    public int tipoVentana() {
        return Build.VERSION.SDK_INT >= 22
                ? WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
                : WindowManager.LayoutParams.TYPE_SYSTEM_ALERT;
    }

    @Override
    public void inicio() {
        app = "";
        gracia = SystemClock.elapsedRealtime() + 2000;
        performGlobalAction(GLOBAL_ACTION_HOME);
    }

    // 8 es GLOBAL_ACTION_LOCK_SCREEN, de Android 9: en un TV apaga la pantalla.
    @Override
    public boolean apagar() {
        return Build.VERSION.SDK_INT >= 28 && performGlobalAction(8);
    }

    @Override
    public void atras() {
        performGlobalAction(GLOBAL_ACTION_BACK);
    }
}
