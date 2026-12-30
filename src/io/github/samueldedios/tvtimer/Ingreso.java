// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.ArrayList;
import java.util.List;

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

    /** Colores del pañuelo del gato y del moño de la osita, en el orden de {@code in_colores}. */
    static final int[] COLORES = {
        0xFF3E8EDB,
        0xFF35B6C8,
        0xFF3FB573,
        0xFFF2C230,
        0xFFF08A3C,
        0xFFE5484D,
        0xFFFF6F9F,
        0xFF9B6BE0
    };

    static final int GATO = 0, OSITA = 1;

    /** Un hijo: su nombre, su personaje y el color de su adorno. */
    static final class Hijo {
        String nombre;

        /** {@link #GATO} si es niño, {@link #OSITA} si es niña. */
        int quien;

        /** Lugar en {@link #COLORES}. */
        int color;

        Hijo(String nombre, int quien, int color) {
            this.nombre = nombre;
            this.quien = quien == OSITA ? OSITA : GATO;
            this.color = color >= 0 && color < COLORES.length ? color : 0;
        }

        /** El siguiente que se agrega: alterna personaje y no repite color. */
        static Hijo nuevo(int lugar) {
            return new Hijo("", lugar % 2, new int[] {0, 6, 2, 7}[lugar % 4]);
        }
    }

    /** Dos hijos no pueden llamarse igual: no se sabría de quién es cada rato del historial. */
    static String unico(String nombre, List<Hijo> l, int lugar) {
        String r = nombre;
        for (int n = 2; repetido(r, l, lugar); n++) {
            r = nombre.substring(0, Math.min(nombre.length(), MAX_NOMBRE - 2)).trim() + " " + n;
        }
        return r;
    }

    private static boolean repetido(String nombre, List<Hijo> l, int lugar) {
        for (int i = 0; i < l.size(); i++) {
            if (i != lugar && l.get(i).nombre.equalsIgnoreCase(nombre)) return true;
        }
        return false;
    }

    /** Una línea por hijo, para guardarlos juntos. */
    static String escribir(List<Hijo> l) {
        StringBuilder b = new StringBuilder();
        for (Hijo h : l) {
            b.append(h.quien).append('\t').append(h.color).append('\t').append(h.nombre);
            b.append('\n');
        }
        return b.toString();
    }

    static List<Hijo> leer(String s) {
        List<Hijo> r = new ArrayList<Hijo>();
        for (String x : s.split("\n")) {
            String[] p = x.split("\t", -1);
            if (p.length != 3 || r.size() == MAX_HIJOS) continue;
            try {
                r.add(new Hijo(p[2], Integer.parseInt(p[0]), Integer.parseInt(p[1])));
            } catch (NumberFormatException e) {
                Registro.problema("ingreso: un hijo mal guardado");
            }
        }
        return r;
    }

    /**
     * Hacia dónde mira cada personaje: de dos en dos, frente a frente. El último sin pareja mira a
     * los demás, y el que está solo, al frente.
     */
    static int mira(int i, int cuantos) {
        return cuantos < 2 ? 0 : i % 2 == 0 && i < cuantos - 1 ? 1 : -1;
    }

    /** Lo que puede tardar en abrirse una app en un equipo lento. */
    static final long ESPERA = 20000;

    static final int NADA = 0, PREGUNTAR = 1, VENCIDO = 2;

    /** Falta elegir quién va a ver: se muestran los círculos en lugar de la bienvenida. */
    boolean pregunta;

    /** Entró un padre y nadie ha terminado su turno. */
    boolean padre;

    /** Un niño con tiempo está eligiendo qué app abrir. */
    boolean bienvenida;

    /** Turno de un niño que entró solo: al cerrar una app vuelve a su bienvenida. */
    boolean sesion;

    /** La app que eligió ya se vio en pantalla, y cuándo la eligió. */
    private boolean vista = true;

    private long abierta;

    /** Se está abriendo una app: hasta que aparezca se sigue viendo el inicio del TV. */
    void abre(long ahora) {
        vista = false;
        abierta = ahora;
    }

    /**
     * Si toca volver a la bienvenida: cerró la app, o la que eligió no llegó a abrirse. ahora no
     * depende del reloj del TV.
     */
    boolean volvio(boolean enInicio, boolean enApp, long ahora) {
        if (enApp) vista = true;
        return sesion && enInicio && (vista || ahora - abierta > ESPERA);
    }

    /** Cuándo toca preguntarle si sigue ahí. */
    long proxima;

    /** El niño que inició, {@link #PADRE}, o "" si no se sabe. */
    String quien = "";

    /** El TV acaba de encender: lo anterior ya no vale. */
    void encender() {
        pregunta = true;
        bienvenida = sesion = false;
        padre = false;
        quien = "";
    }

    void nino(String nombre) {
        bienvenida = sesion = false;
        pregunta = false;
        padre = false;
        quien = nombre;
    }

    /** cada: minutos entre preguntas; 0 no pregunta. */
    void padre(long ahora, int cada) {
        bienvenida = sesion = false;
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
        bienvenida = sesion = false;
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
