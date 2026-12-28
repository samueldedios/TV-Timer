// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Base64;
import android.util.Log;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.json.JSONException;
import org.json.JSONObject;

final class Datos {
    final SharedPreferences p;

    Datos(Context c) { p = c.getSharedPreferences("tvtimer", Context.MODE_PRIVATE); }

    boolean hayPin() { return p.contains("pin"); }

    void cargar(Reglas r) {
        cargarConfig(r);
        Motor m = r.motor;
        m.usado = p.getLong("usado", 0);
        m.restante = p.getLong("restante", 0);
        m.reloj = p.getLong("reloj", 0);
        m.dia = p.getLong("dia", 0);
        m.total = p.getLong("total", 0);
        m.ultimoUso = p.getLong("ultimoUso", 0);
        r.usadoTv = p.getLong("usadoTv", 0);
        r.bonoTv = p.getLong("bonoTv", 0);
        r.dia = p.getLong("diaReglas", 0);
        r.unaMas = p.getLong("unaMas", 0);
        r.permisoSueno = p.getLong("permisoSueno", 0);
        r.permisoManip = p.getLong("permisoManip", 0);
        r.manual = p.getBoolean("manual", false);
        try {
            JSONObject u = json("apps"), b = json("bonos"), z = json("pausas");
            for (Iterator<String> i = u.keys(); i.hasNext();) { String k = i.next(); r.usado.put(k, u.getLong(k)); }
            for (Iterator<String> i = b.keys(); i.hasNext();) { String k = i.next(); r.bono.put(k, b.getLong(k)); }
            for (Iterator<String> i = z.keys(); i.hasNext();) { String k = i.next(); r.pausas.put(k, z.getInt(k)); }
        } catch (JSONException e) { Log.e("TVTimer", "estado", e); }
    }

    void guardar(Reglas r) {
        Motor m = r.motor;
        p.edit().putLong("usado", m.usado).putLong("restante", m.restante).putLong("reloj", m.reloj).putLong("dia", m.dia).putLong("total", m.total).putLong("ultimoUso", m.ultimoUso)
                .putLong("usadoTv", r.usadoTv).putLong("bonoTv", r.bonoTv).putLong("diaReglas", r.dia)
                .putLong("unaMas", r.unaMas).putLong("permisoSueno", r.permisoSueno).putLong("permisoManip", r.permisoManip)
                .putBoolean("manual", r.manual)
                .putString("apps", new JSONObject(r.usado).toString())
                .putString("bonos", new JSONObject(r.bono).toString())
                .putString("pausas", new JSONObject(r.pausas).toString()).apply();
    }

    void cargarConfig(Reglas r) {
        r.ciclo = p.getBoolean("ciclo", true);
        r.motor.limite = p.getInt("limite", 30) * Motor.MIN;
        r.motor.bloqueo = p.getInt("bloqueo", 120) * Motor.MIN;
        r.reinicio = p.getInt("reinicio", 4);
        r.duerme = semana(p.getString("duerme", "-1,-1"));
        r.despierta = semana(p.getString("despierta", "420,480"));
        r.tv = semana(p.getString("tv", "-1,-1,-1,-1,-1,-1,-1"));
        r.limites.clear();
        r.juntas = p.getBoolean("juntas", true);
        try {
            JSONObject l = json("limites");
            for (Iterator<String> i = l.keys(); i.hasNext();) { String k = i.next(); r.limites.put(k, semana(l.getString(k))); }
        } catch (JSONException e) { Log.e("TVTimer", "limites", e); }
    }

    void guardarConfig(Reglas r) {
        Map<String, String> l = new HashMap<String, String>();
        for (Map.Entry<String, int[]> e : r.limites.entrySet()) l.put(e.getKey(), unir(e.getValue()));
        p.edit().putBoolean("ciclo", r.ciclo).putInt("limite", (int) (r.motor.limite / Motor.MIN))
                .putInt("bloqueo", (int) (r.motor.bloqueo / Motor.MIN)).putInt("reinicio", r.reinicio)
                .putString("duerme", unir(r.duerme)).putString("despierta", unir(r.despierta))
                .putBoolean("juntas", r.juntas).putString("tv", unir(r.tv)).putString("limites", new JSONObject(l).toString()).apply();
    }

    Set<String> conjunto(String k) { return new TreeSet<String>(p.getStringSet(k, new TreeSet<String>())); }

    private JSONObject json(String k) throws JSONException { return new JSONObject(p.getString(k, "{}")); }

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
        p.edit().putString("sal", s).putString("pin", resumen(s, pin)).apply();
    }

    boolean pinCorrecto(String pin) {
        return resumen(p.getString("sal", ""), pin).equals(p.getString("pin", null));
    }

    private static String resumen(String sal, String pin) {
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest((sal + pin).getBytes("UTF-8"));
            return Base64.encodeToString(h, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
