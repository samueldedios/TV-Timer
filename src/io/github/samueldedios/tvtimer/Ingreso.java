// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

/**
 * Quién usa el TV: un niño, con las reglas de siempre, o un padre, sin bloqueos por un tiempo y con
 * una pregunta cada cierto rato. El tiempo del día es uno solo para todos; el nombre del niño solo
 * dice quién inició. Sin dependencias de Android.
 */
final class Ingreso {
    /** Quién ve, en el historial, cuando es un padre. */
    static final String PADRE = "*";

    /** Lo que se espera una respuesta antes de volver a bloquear. */
    static final long PLAZO = Reglas.MIN;

    static final int MAX_HIJOS = 4, MAX_NOMBRE = 14;
    static final int NADA = 0, PREGUNTAR = 1, VENCIDO = 2;

    /** Falta elegir quién va a ver: se muestran los círculos en lugar de la bienvenida. */
    boolean pregunta;

    /** Entró un padre y nadie ha terminado su turno. */
    boolean padre;

    /** Cuándo toca preguntarle si sigue ahí. */
    long proxima;

    /** El niño que inició, {@link #PADRE}, o "" si no se sabe. */
    String quien = "";

    /** El TV acaba de encender: lo anterior ya no vale. */
    void encender() {
        pregunta = true;
        padre = false;
        quien = "";
    }

    void nino(String nombre) {
        pregunta = false;
        padre = false;
        quien = nombre;
    }

    /** cada: minutos entre preguntas; 0 no pregunta. */
    void padre(long ahora, int cada) {
        pregunta = false;
        padre = true;
        quien = PADRE;
        sigue(ahora, cada);
    }

    /** El padre respondió: la siguiente pregunta es dentro de otro rato. */
    void sigue(long ahora, int cada) {
        proxima = cada > 0 ? ahora + cada * Reglas.MIN : Long.MAX_VALUE;
    }

    /** Se decidió desde otro lado, como la web o los ajustes: ya no hay nada que elegir. */
    void salir() {
        pregunta = false;
        padre = false;
        if (quien.equals(PADRE)) quien = "";
    }

    /**
     * Qué toca hacer con el turno del padre. fin es cuándo termina entero: ahí se bloquea sin
     * preguntar, y si la pregunta cae a esa misma hora, no se hace.
     */
    int revisar(long ahora, long fin, int cada) {
        if (!padre) return NADA;
        if (ahora >= fin) return VENCIDO;
        // El reloj retrocedió: la pregunta no puede quedar más lejos que un rato entero.
        if (cada > 0 && proxima - ahora > cada * Reglas.MIN) sigue(ahora, cada);
        if (proxima >= fin || ahora < proxima) return NADA;
        return ahora < proxima + PLAZO ? PREGUNTAR : VENCIDO;
    }

    /** Milisegundos que quedan para responder. */
    long plazo(long ahora) {
        return Math.max(0, proxima + PLAZO - ahora);
    }

    /** Nombre escrito por un adulto, sin espacios de más ni signos que estorben. */
    static String limpiar(String s, String otro) {
        String x =
                s == null
                        ? ""
                        : s.replaceAll("[\\p{Cntrl}<>*\"\\\\]+", " ")
                                .replaceAll("\\s+", " ")
                                .trim();
        if (x.length() > MAX_NOMBRE) x = x.substring(0, MAX_NOMBRE).trim();
        return x.isEmpty() ? otro : x;
    }
}
