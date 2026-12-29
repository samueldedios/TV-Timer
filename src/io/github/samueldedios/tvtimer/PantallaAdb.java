// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.Bitmap;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * La imagen de la pantalla por la depuración del propio TV, con el permiso que un adulto aceptó una
 * vez en "Dar permisos con un botón". Nunca muestra un aviso: si ese permiso falta, no insiste.
 */
final class PantallaAdb {
    private static final long REINTENTO = 30000, OCIO = 20000;

    private final Control control;
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private Adb conexion;
    private volatile long fallo, usada;

    PantallaAdb(Control control) {
        this.control = control;
    }

    /** La depuración está activada y no acaba de fallar. */
    boolean lista() {
        boolean activa =
                Edicion.DEPURACION
                        && Settings.Global.getInt(
                                        control.contexto.getContentResolver(),
                                        Settings.Global.ADB_ENABLED,
                                        0)
                                == 1;
        return activa && (fallo == 0 || SystemClock.elapsedRealtime() - fallo > REINTENTO);
    }

    void pedir(final Capturas.Receptor r) {
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        r.imagen(tomar());
                        cerrarSiSobra();
                    }
                });
    }

    private Bitmap tomar() {
        usada = SystemClock.elapsedRealtime();
        // Una conexión guardada puede haberse cortado: se prueba otra vez con una nueva.
        for (int i = 0; i < 2; i++) {
            boolean nueva = conexion == null;
            try {
                if (nueva) {
                    conexion = control.adb();
                    conexion.conectar(5555, 0);
                }
                Cuadro c = new Cuadro(Build.VERSION.SDK_INT >= 28);
                conexion.flujo("exec:screencap 2>/dev/null", c);
                if (!c.completo()) {
                    Registro.nota("la depuración no dio la imagen de la pantalla");
                    break;
                }
                fallo = 0;
                return Bitmap.createBitmap(c.puntos, c.ancho, c.alto, Bitmap.Config.ARGB_8888);
            } catch (Exception | OutOfMemoryError e) {
                cerrar();
                if (nueva) {
                    if (fallo == 0) Registro.error("pantalla por la depuración", e);
                    break;
                }
            }
        }
        fallo = SystemClock.elapsedRealtime();
        return null;
    }

    /** No deja la conexión abierta cuando ya nadie mira. */
    private void cerrarSiSobra() {
        control.principal.postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        hilo.execute(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        long sin = SystemClock.elapsedRealtime() - usada;
                                        if (sin >= OCIO) cerrar();
                                    }
                                });
                    }
                },
                OCIO + TimeUnit.SECONDS.toMillis(1));
    }

    private void cerrar() {
        if (conexion != null) conexion.cerrar();
        conexion = null;
    }
}
