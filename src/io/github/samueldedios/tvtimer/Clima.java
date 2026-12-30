// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

import org.json.JSONException;

import java.io.IOException;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * La temperatura que acompaña a la fecha. Solo se consulta si un adulto eligió una ciudad y
 * mientras se ve la pantalla que la muestra. Todo se llama desde el hilo principal.
 */
final class Clima {
    private static final long CADA = 30 * 60000L, REINTENTO = 5 * 60000L, VALE = 2 * 3600000L;

    private final Control control;
    private final Handler principal = new Handler(Looper.getMainLooper());
    private ExecutorService hilo;
    private double grados;

    /** Horas de elapsedRealtime; 0 si todavía no hay dato o consulta. */
    private long leida, pedida;

    private boolean ocupado, noEsta;

    /** Se avisa al terminar una búsqueda, para redibujar el ajuste. */
    Runnable alTerminar;

    Clima(Control control) {
        this.control = control;
    }

    private Pronostico.Lugar lugar() {
        return Pronostico.Lugar.leer(control.datos.prefs.getString("lugar", ""));
    }

    String ciudad() {
        Pronostico.Lugar l = lugar();
        return l == null ? "" : l.nombre;
    }

    /** Buscando, no encontrada, o la ciudad con su temperatura. */
    String estado() {
        if (ocupado && lugar() == null) return control.t(R.string.cl_buscando);
        if (noEsta) return control.t(R.string.cl_no_esta);
        String g = texto();
        return ciudad() + (g.length() == 0 ? "" : "  \u00b7  " + g);
    }

    /** La ciudad de la zona horaria del TV, para no tener que escribirla. */
    static String sugerida(String zona) {
        int i = zona.lastIndexOf('/');
        return i < 0 || zona.startsWith("Etc/") ? "" : zona.substring(i + 1).replace('_', ' ');
    }

    /** Vacía la quita. Si no, la busca y la guarda cuando aparece. */
    void poner(String ciudad) {
        final String s = ciudad.trim();
        control.datos.prefs.edit().remove("lugar").apply();
        leida = pedida = 0;
        noEsta = false;
        if (s.length() == 0) return;
        final String idioma = control.t(R.string.k_codigo);
        correr(
                new Consulta() {
                    @Override
                    public void hacer() throws IOException, JSONException {
                        final Pronostico.Lugar l =
                                Pronostico.ciudad(
                                        Pronostico.pedir(Pronostico.urlCiudad(s, idioma)));
                        final double g =
                                l == null
                                        ? 0
                                        : Pronostico.temperatura(
                                                Pronostico.pedir(Pronostico.urlTemperatura(l)));
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        noEsta = l == null;
                                        if (l == null) return;
                                        String x = l.escribir();
                                        control.datos.prefs.edit().putString("lugar", x).apply();
                                        anotar(g);
                                    }
                                });
                    }
                });
    }

    private void anotar(double g) {
        grados = g;
        leida = SystemClock.elapsedRealtime();
    }

    /** "22 °C", o vacío si no hay ciudad o el dato ya es viejo. */
    String texto() {
        if (leida == 0 || SystemClock.elapsedRealtime() - leida > VALE) return "";
        return Pronostico.grados(grados, fahrenheit());
    }

    /** Lo que eligió un adulto o, si no, lo que se usa en el país del TV. */
    boolean fahrenheit() {
        int deEsteTv = Locale.getDefault().getCountry().equals("US") ? 1 : 0;
        return control.datos.prefs.getInt("unidad", deEsteTv) == 1;
    }

    /** Lo llama la pantalla que la muestra; consulta como mucho cada media hora. */
    void refrescar() {
        long e = SystemClock.elapsedRealtime();
        if (ocupado || leida > 0 && e - leida < CADA) return;
        if (pedida > 0 && e - pedida < REINTENTO) return;
        final Pronostico.Lugar l = lugar();
        if (l == null) return;
        correr(
                new Consulta() {
                    @Override
                    public void hacer() throws IOException, JSONException {
                        final double g =
                                Pronostico.temperatura(
                                        Pronostico.pedir(Pronostico.urlTemperatura(l)));
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        // Pudo cambiarse la ciudad mientras respondía.
                                        if (ciudad().equals(l.nombre)) anotar(g);
                                    }
                                });
                    }
                });
    }

    private interface Consulta {
        void hacer() throws IOException, JSONException;
    }

    private void correr(final Consulta q) {
        ocupado = true;
        pedida = SystemClock.elapsedRealtime();
        if (hilo == null) hilo = Executors.newSingleThreadExecutor();
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        boolean falla = false;
                        try {
                            q.hacer();
                        } catch (IOException | JSONException e) {
                            falla = true;
                            Registro.problema("temperatura: " + e.getClass().getSimpleName());
                        }
                        final boolean mal = falla;
                        principal.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        ocupado = false;
                                        if (mal && lugar() == null) noEsta = true;
                                        if (alTerminar != null) alTerminar.run();
                                    }
                                });
                    }
                });
    }

    void cerrar() {
        if (hilo != null) hilo.shutdownNow();
        hilo = null;
    }
}
