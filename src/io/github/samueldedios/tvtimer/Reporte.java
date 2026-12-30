// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Calendar;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

/** Lo que se envía cada minuto, y los sucesos que esperan a que un servidor confirme. */
final class Reporte {
    private static final int MAX_EVENTOS = 200, MAX_APPS = 300, MAX_NOMBRE = 150;

    final String version;
    private final SharedPreferences prefs;
    private final Control control;

    /** Cada destino tiene sus preferencias, y con ellas su propia cola. */
    Reporte(Context c, SharedPreferences prefs, Control control) {
        this.prefs = prefs;
        this.control = control;
        String v = "?";
        try {
            v = c.getPackageManager().getPackageInfo(c.getPackageName(), 0).versionName;
        } catch (Exception e) {
            /* queda "?" */
        }
        version = v;
    }

    private JSONArray eventos() throws JSONException {
        return new JSONArray(prefs.getString("eventos", "[]"));
    }

    /** Guarda un evento hasta que el servidor confirme su recepción. */
    void evento(String tipo, String motivo, int minutos) {
        try {
            JSONArray v = eventos(), n = new JSONArray();
            for (int i = Math.max(0, v.length() - MAX_EVENTOS + 1); i < v.length(); i++) {
                n.put(v.get(i));
            }
            n.put(
                    new JSONObject()
                            .put("id", UUID.randomUUID().toString())
                            // La hora de la app: con la del TV mal puesta, el servidor los
                            // descartaba.
                            .put("t", control.ahora() / 1000)
                            .put("tipo", tipo)
                            .put("motivo", motivo)
                            .put("minutos", minutos));
            prefs.edit().putString("eventos", n.toString()).apply();
        } catch (JSONException e) {
            Log.e("TVTimer", "evento", e);
        }
    }

    void olvidar() {
        prefs.edit().remove("eventos").apply();
    }

    static final int MAX_TRAMOS = 200;

    /**
     * El historial con quién vio cada rato, para un servidor que lo entiende. Lleva lo que cambió
     * desde el último envío, del más antiguo al más nuevo: si faltan días, llegan de a poco. Sin
     * títulos ni canales, que no salen del TV. Devuelve hasta dónde llega.
     */
    long historial(JSONObject resumen, long enviado) throws JSONException {
        Reglas r = control.reglas;
        long hoy = r.diaDe(control.ahora()), hasta = enviado;
        JSONArray tramos = new JSONArray(), personas = new JSONArray();
        long d = Math.max(hoy - Historial.DIAS + 1, r.diaDe(enviado) - 1);
        for (; d <= hoy && tramos.length() < MAX_TRAMOS; d++) {
            for (Historial.Tramo x : control.historial.dia(d)) {
                if (tramos.length() == MAX_TRAMOS) break;
                if (x.hasta <= enviado || x.dura() < Historial.MINIMO) continue;
                boolean uso = x.tipo == Historial.USO;
                String n = uso ? control.nombre(x.app) : x.app;
                tramos.put(
                        new JSONObject()
                                .put("desde", x.desde / 1000)
                                .put("hasta", x.hasta / 1000)
                                .put("tipo", uso ? "uso" : "bloqueo")
                                .put("app", x.app)
                                .put("nombre", limpio(n, x.app, MAX_NOMBRE))
                                .put("quien", x.quien));
                hasta = Math.max(hasta, x.hasta);
            }
        }
        for (Map.Entry<String, Ingreso.Hijo> e :
                control.personas().todas(control.hijos()).entrySet()) {
            personas.put(
                    new JSONObject()
                            .put("id", e.getKey())
                            .put("nombre", limpio(e.getValue().nombre, "?", 40))
                            .put("color", e.getValue().color));
        }
        resumen.put("esquema", 2).put("personas", personas).put("tramos", tramos);
        return hasta;
    }

    static HashSet<String> ids(JSONObject resumen) throws JSONException {
        HashSet<String> ids = new HashSet<String>();
        JSONArray v = resumen.getJSONArray("eventos");
        for (int i = 0; i < v.length(); i++) ids.add(v.getJSONObject(i).getString("id"));
        return ids;
    }

    /** El servidor ya los tiene. Los que llegaron mientras tanto se quedan. */
    void confirmar(HashSet<String> ids) {
        try {
            JSONArray v = eventos(), n = new JSONArray();
            for (int i = 0; i < v.length(); i++) {
                if (!ids.contains(v.getJSONObject(i).getString("id"))) n.put(v.get(i));
            }
            prefs.edit().putString("eventos", n.toString()).apply();
        } catch (JSONException e) {
            Log.e("TVTimer", "eventos", e);
        }
    }

    private static Object limite(int min) {
        return min < 0 ? JSONObject.NULL : (Object) (min * 60);
    }

    /** Una app puede llamarse con saltos de línea o no tener nombre. */
    static String limpio(String s, String otro, int max) {
        s = s == null ? "" : s.replaceAll("\\p{Cntrl}+", " ").trim();
        if (s.length() > max) s = s.substring(0, max);
        return s.length() == 0 ? otro : s;
    }

    JSONObject resumen(String app, int tipo, long seg) throws JSONException {
        Reglas r = control.reglas;
        long t = control.ahora();
        JSONArray apps = new JSONArray();
        HashSet<String> ps = new HashSet<String>(r.usado.keySet());
        ps.addAll(r.previo.keySet());
        ps.addAll(r.limites.keySet());
        for (String k : ps) {
            if (apps.length() == MAX_APPS) break;
            Integer z = r.pausas.get(k);
            apps.put(
                    new JSONObject()
                            .put("paquete", k)
                            .put("nombre", limpio(control.nombre(k), k, MAX_NOMBRE))
                            .put("usado_s", r.vistoApp(k) / 1000)
                            .put("limite_s", limite(r.limiteApp(t, k)))
                            .put("pausas", z == null ? 0 : z));
        }
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.setTimeInMillis(r.diaDe(t) * Reglas.DIA);
        return new JSONObject()
                .put("esquema", 1)
                .put("id", UUID.randomUUID().toString())
                .put("enviado", seg)
                .put("version", version)
                .put(
                        "dia",
                        String.format(
                                Locale.ROOT,
                                "%04d-%02d-%02d",
                                c.get(Calendar.YEAR),
                                c.get(Calendar.MONTH) + 1,
                                c.get(Calendar.DAY_OF_MONTH)))
                .put("app_actual", app)
                .put("bloqueo", Reglas.MOTIVOS[tipo])
                .put(
                        "tv",
                        new JSONObject()
                                .put("usado_s", r.vistoTv() / 1000)
                                .put("limite_s", limite(r.tv[r.hoy(t)])))
                .put(
                        "ciclo",
                        new JSONObject()
                                .put("activo", r.ciclo)
                                .put("usado_s", Math.max(0, r.motor.usado / 1000))
                                .put("restante_s", r.motor.restante / 1000))
                .put("apps", apps)
                .put("eventos", eventos());
    }
}
