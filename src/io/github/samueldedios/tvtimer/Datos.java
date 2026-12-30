// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Lo que se guarda en el TV: límites, tiempo usado y PIN. Lee y escribe las {@link Reglas}. */
final class Datos {
    final SharedPreferences prefs;

    Datos(Context c) {
        prefs = c.getSharedPreferences("tvtimer", Context.MODE_PRIVATE);
    }

    boolean hayPin() {
        return prefs.contains("pin");
    }

    void cargar(Reglas r) {
        cargarConfig(r);
        Motor m = r.motor;
        m.usado = prefs.getLong("usado", 0);
        m.restante = prefs.getLong("restante", 0);
        m.reloj = prefs.getLong("reloj", 0);
        m.dia = prefs.getLong("dia", 0);
        m.total = prefs.getLong("total", 0);
        m.ultimoUso = prefs.getLong("ultimoUso", 0);
        r.usadoTv = prefs.getLong("usadoTv", 0);
        r.bonoTv = prefs.getLong("bonoTv", 0);
        r.previoTv = prefs.getLong("previoTv", 0);
        r.dia = prefs.getLong("diaReglas", 0);
        r.unaMas = prefs.getLong("unaMas", 0);
        r.permisoSueno = prefs.getLong("permisoSueno", 0);
        r.permisoManip = prefs.getLong("permisoManip", 0);
        r.suspendido = prefs.getLong("suspendido", 0);
        r.manual = prefs.getBoolean("manual", false);
        r.leerCandado(prefs.getLong("candado", 0));
        try {
            JSONObject u = json("apps"), b = json("bonos"), z = json("pausas"), v = json("previo");
            for (Iterator<String> i = v.keys(); i.hasNext(); ) {
                String k = i.next();
                r.previo.put(k, v.getLong(k));
            }
            for (Iterator<String> i = u.keys(); i.hasNext(); ) {
                String k = i.next();
                r.usado.put(k, u.getLong(k));
            }
            for (Iterator<String> i = b.keys(); i.hasNext(); ) {
                String k = i.next();
                r.bono.put(k, b.getLong(k));
            }
            for (Iterator<String> i = z.keys(); i.hasNext(); ) {
                String k = i.next();
                r.pausas.put(k, z.getInt(k));
            }
        } catch (JSONException e) {
            Log.e("TVTimer", "estado", e);
        }
    }

    void guardar(Reglas r) {
        Motor m = r.motor;
        prefs.edit()
                .putLong("usado", m.usado)
                .putLong("restante", m.restante)
                .putLong("reloj", m.reloj)
                .putLong("dia", m.dia)
                .putLong("total", m.total)
                .putLong("ultimoUso", m.ultimoUso)
                .putLong("usadoTv", r.usadoTv)
                .putLong("bonoTv", r.bonoTv)
                .putLong("previoTv", r.previoTv)
                .putString("previo", new JSONObject(r.previo).toString())
                .putLong("diaReglas", r.dia)
                .putLong("unaMas", r.unaMas)
                .putLong("permisoSueno", r.permisoSueno)
                .putLong("permisoManip", r.permisoManip)
                .putLong("suspendido", r.suspendido)
                .putBoolean("manual", r.manual)
                .putLong("candado", r.candado())
                .putString("apps", new JSONObject(r.usado).toString())
                .putString("bonos", new JSONObject(r.bono).toString())
                .putString("pausas", new JSONObject(r.pausas).toString())
                .apply();
    }

    void cargarConfig(Reglas r) {
        r.ciclo = prefs.getBoolean("ciclo", true);
        r.motor.limite = prefs.getInt("limite", 30) * Motor.MIN;
        r.motor.bloqueo = prefs.getInt("bloqueo", 120) * Motor.MIN;
        cargarHorario(r);
        r.tv = semana(prefs.getString("tv", "-1,-1,-1,-1,-1,-1,-1"));
        r.limites.clear();
        r.juntas = prefs.getBoolean("juntas", true);
        r.permitidas = prefs.contains("permitidas") ? conjunto("permitidas") : null;
        try {
            JSONObject l = json("limites");
            for (Iterator<String> i = l.keys(); i.hasNext(); ) {
                String k = i.next();
                r.limites.put(k, semana(l.getString(k)));
            }
        } catch (JSONException e) {
            Log.e("TVTimer", "limites", e);
        }
    }

    /**
     * El horario de cada día. Antes de la 3.50 había una hora de dormir por noche, que se convierte
     * sin cambiar cuándo se puede usar. Una app recién instalada trae el recomendado; una que ya se
     * usaba sin hora de dormir sigue sin horario hasta que un adulto lo elija.
     */
    private void cargarHorario(Reglas r) {
        if (prefs.contains("desde")) {
            System.arraycopy(semana(prefs.getString("desde", "")), 0, r.desde, 0, 7);
            System.arraycopy(semana(prefs.getString("cierra", "")), 0, r.cierra, 0, 7);
        } else if (prefs.contains("duerme") || hayPin()) {
            r.ponerNoches(
                    semana(prefs.getString("duerme", "-1,-1")),
                    semana(prefs.getString("despierta", "420,480")));
        } else {
            r.horarioInicial();
            // Se guarda ya: al crear el PIN dejaría de parecer una instalación nueva.
            prefs.edit()
                    .putString("desde", unir(r.desde))
                    .putString("cierra", unir(r.cierra))
                    .apply();
        }
    }

    void guardarConfig(Reglas r) {
        Map<String, String> l = new HashMap<String, String>();
        for (Map.Entry<String, int[]> x : r.limites.entrySet()) {
            l.put(x.getKey(), unir(x.getValue()));
        }
        SharedPreferences.Editor e = prefs.edit();
        if (r.permitidas == null) {
            e.remove("permitidas");
        } else {
            e.putStringSet("permitidas", new TreeSet<String>(r.permitidas));
        }
        e.putBoolean("ciclo", r.ciclo)
                .putInt("limite", (int) (r.motor.limite / Motor.MIN))
                .putInt("bloqueo", (int) (r.motor.bloqueo / Motor.MIN))
                .putString("desde", unir(r.desde))
                .putString("cierra", unir(r.cierra))
                .putBoolean("juntas", r.juntas)
                .putString("tv", unir(r.tv))
                .putString("limites", new JSONObject(l).toString())
                .apply();
    }

    Set<String> conjunto(String k) {
        return new TreeSet<String>(prefs.getStringSet(k, new TreeSet<String>()));
    }

    private JSONObject json(String k) throws JSONException {
        return new JSONObject(prefs.getString(k, "{}"));
    }

    private static int[] semana(String s) {
        String[] x = s.split(",");
        int[] r = new int[x.length];
        for (int i = 0; i < r.length; i++) r[i] = Integer.parseInt(x[i]);
        return r;
    }

    private static String unir(int[] v) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < v.length; i++) b.append(i > 0 ? "," : "").append(v[i]);
        return b.toString();
    }

    void ponerPin(String pin) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        String s = Base64.encodeToString(sal, Base64.NO_WRAP);
        prefs.edit().putString("sal", s).putString("pin", resumen(s, pin)).apply();
    }

    boolean pinCorrecto(String pin) {
        return resumen(prefs.getString("sal", ""), pin).equals(prefs.getString("pin", null));
    }

    private static String resumen(String sal, String pin) {
        try {
            byte[] h =
                    MessageDigest.getInstance("SHA-256")
                            .digest((sal + pin).getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
