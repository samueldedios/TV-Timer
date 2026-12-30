// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * El identificador fijo de cada hijo, con el que queda su historial. Así cambiarle el nombre no
 * parte lo que ya vio, y al quitarlo su etiqueta sigue teniendo nombre. Va aparte de la lista de
 * hijos para que una versión anterior a la 3.50 la siga leyendo. Sin dependencias de Android.
 */
final class Personas {
    /** Lo que se vio sin saber quién era. Un nombre no puede llevar asteriscos. */
    static final String NADIE = "**";

    private static final int MAX = 40;

    private final Map<String, Ingreso.Hijo> todas = new LinkedHashMap<String, Ingreso.Hijo>();

    Personas(String guardado) {
        for (String x : guardado.split("\n")) {
            String[] p = x.split("\t", -1);
            if (p.length != 4) continue;
            try {
                todas.put(
                        p[0],
                        new Ingreso.Hijo(p[3], Integer.parseInt(p[1]), Integer.parseInt(p[2])));
            } catch (NumberFormatException e) {
                Registro.problema("personas: una mal guardada");
            }
        }
    }

    String escribir() {
        StringBuilder b = new StringBuilder();
        for (Map.Entry<String, Ingreso.Hijo> e : todas.entrySet()) {
            Ingreso.Hijo h = e.getValue();
            b.append(e.getKey()).append('\t').append(h.quien).append('\t').append(h.color);
            b.append('\t').append(h.nombre).append('\n');
        }
        return b.toString();
    }

    /**
     * El identificador de quien se llama así. Hasta la 3.49 el historial guardaba el nombre: quien
     * viene de entonces lo conserva como identificador, y lo que ya vio sigue siendo suyo.
     */
    String id(String nombre) {
        if (nombre.isEmpty() || nombre.equals(Ingreso.PADRE)) return nombre;
        String r = conocido(nombre);
        return r == null ? nombre : r;
    }

    private String conocido(String nombre) {
        for (Map.Entry<String, Ingreso.Hijo> e : todas.entrySet()) {
            if (e.getValue().nombre.equals(nombre)) return e.getKey();
        }
        return null;
    }

    /** Se agrega un hijo. Si ya hubo uno con ese nombre, es el mismo que vuelve. */
    void agregar(Ingreso.Hijo h) {
        String id = conocido(h.nombre);
        poner(id == null ? nuevo() : id, h);
    }

    /** Un hijo cambia de nombre, de personaje o de color, y sigue siendo el mismo. */
    void cambiar(String antes, Ingreso.Hijo h) {
        String id = id(antes), otro = conocido(h.nombre);
        // Toma el nombre de uno que ya se quitó: el historial de aquel no se mezcla con el suyo.
        if (otro != null && !otro.equals(id)) todas.get(otro).nombre += " (1)";
        poner(id, h);
    }

    /** Viene en un historial de otro TV. No cambia a quien ya se conoce. */
    void recordar(String id, Ingreso.Hijo h) {
        if (!todas.containsKey(id)) poner(id, h);
    }

    private void poner(String id, Ingreso.Hijo h) {
        todas.put(id, new Ingreso.Hijo(h.nombre, h.quien, h.color));
        for (Iterator<String> i = todas.keySet().iterator(); todas.size() > MAX; i.remove()) {
            i.next();
        }
    }

    private String nuevo() {
        byte[] b = new byte[4];
        new SecureRandom().nextBytes(b);
        String id = "*" + Acceso.hex(b);
        return todas.containsKey(id) ? nuevo() : id;
    }

    static boolean esId(String s) {
        return s.matches("\\*[0-9a-f]{8}");
    }

    /** Primero los hijos de ahora y después los que ya no están, por su identificador. */
    Map<String, Ingreso.Hijo> todas(List<Ingreso.Hijo> ahora) {
        Map<String, Ingreso.Hijo> r = new LinkedHashMap<String, Ingreso.Hijo>();
        for (Ingreso.Hijo h : ahora) r.put(id(h.nombre), h);
        for (String id : new ArrayList<String>(todas.keySet())) {
            if (!r.containsKey(id)) r.put(id, todas.get(id));
        }
        return r;
    }
}
