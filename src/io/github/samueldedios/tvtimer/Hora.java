// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import java.io.IOException;

/**
 * De dónde sale la hora con que se aplican los límites: un servidor público, el TV o la que ponga
 * un adulto. No cambia el reloj de Android, que una app no puede tocar. Todo se llama desde el hilo
 * principal.
 */
final class Hora {
    static final int INTERNET = 0, TV = 1, MANUAL = 2;
    private static final long CADA = 6 * 3600000L, REINTENTO = 30000L, REINTENTO_MAX = 30 * 60000L;

    private final Control control;
    private final Handler principal = new Handler(Looper.getMainLooper());

    /** elapsedRealtime de la próxima consulta. */
    private long proxima;

    private int fallos;
    private boolean ocupado;

    /** Cambia con los ajustes: lo que responda una consulta anterior ya no sirve. */
    private int vuelta;

    /** A qué hora respondió y quién; vacío si aún no. */
    private String cuando = "", quien = "";

    Hora(Control control) {
        this.control = control;
    }

    int fuente() {
        return Math.max(0, Math.min(MANUAL, control.datos.prefs.getInt("horaDe", INTERNET)));
    }

    /** El que escribió un adulto; vacío si se usan los públicos. */
    String servidor() {
        return control.datos.prefs.getString("servidorHora", "");
    }

    /** La zona elegida; vacía si es la del TV. */
    String zona() {
        return control.datos.prefs.getString("zonaElegida", "");
    }

    /** Ya no se acepta la hora del TV cuando un adulto entra con su PIN. */
    boolean propia() {
        return fuente() == MANUAL || (fuente() == INTERNET && cuando.length() > 0);
    }

    void ponerFuente(int f) {
        if (f == fuente()) return;
        Registro.nota("hora: " + new String[] {"internet", "TV", "manual"}[f]);
        control.datos.prefs.edit().putInt("horaDe", f).apply();
        // La puesta a mano empieza en la que hay: así nada salta al elegirla.
        if (f == MANUAL) {
            control.corregirHora(control.ahora());
        } else if (f == TV) {
            control.horaDelTv();
        }
        otraVez();
    }

    void ponerServidor(String s) {
        control.datos.prefs.edit().putString("servidorHora", s).apply();
        otraVez();
    }

    void ponerZona(String id) {
        control.datos.prefs.edit().putString("zonaElegida", id).apply();
        control.cambioZona();
    }

    /** La fecha y la hora que puso un adulto. */
    void ponerManual(long t) {
        control.datos.prefs.edit().putInt("horaDe", MANUAL).apply();
        control.corregirHora(t);
        otraVez();
    }

    private void otraVez() {
        vuelta++;
        ocupado = false;
        cuando = quien = "";
        fallos = 0;
        proxima = 0;
        revisar();
    }

    /** Consulta ahora, sin esperar el turno. */
    void pedir() {
        proxima = 0;
        revisar();
    }

    /** Lo llama el servicio cada segundo; consulta cada seis horas. */
    void revisar() {
        if (fuente() != INTERNET || ocupado || SystemClock.elapsedRealtime() < proxima) return;
        ocupado = true;
        final int esta = vuelta;
        final String elegido = servidor();
        new Thread("hora") {
            @Override
            public void run() {
                String[] l = elegido.length() > 0 ? new String[] {elegido} : Ntp.PUBLICOS;
                long[] r = null;
                String de = "", mal = "";
                for (int i = 0; i < l.length && r == null; i++) {
                    try {
                        r = Ntp.pedir(l[i], Ntp.PUERTO);
                        de = l[i];
                    } catch (IOException | RuntimeException e) {
                        mal = e.toString();
                    }
                }
                final long[] hora = r;
                final String servidor = de, falla = mal;
                principal.post(
                        new Runnable() {
                            @Override
                            public void run() {
                                if (esta == vuelta) llego(hora, servidor, falla);
                            }
                        });
            }
        }.start();
    }

    private void llego(long[] r, String servidor, String falla) {
        ocupado = false;
        long e = SystemClock.elapsedRealtime();
        if (r == null) {
            // Sin internet se insiste cada vez menos. Mientras tanto vale la hora que había.
            proxima = e + Math.min(REINTENTO_MAX, REINTENTO << Math.min(6, fallos++));
            if (fallos == 1) Registro.problema("hora: " + falla);
        } else {
            fallos = 0;
            proxima = e + CADA;
            control.corregirHora(r[0] + (System.nanoTime() - r[1]) / 1000000);
            quien = servidor;
            cuando = control.horaTexto(control.ahora());
        }
    }

    /** Una frase: de dónde salió la hora y si está al día. */
    String estado() {
        if (fuente() == TV) return control.t(R.string.ho_de_tv);
        if (fuente() == MANUAL) return control.t(R.string.ho_de_mano);
        if (cuando.length() > 0) return control.t(R.string.ho_bien, quien, cuando);
        return control.t(fallos > 0 ? R.string.ho_falla : R.string.ho_buscando);
    }
}
