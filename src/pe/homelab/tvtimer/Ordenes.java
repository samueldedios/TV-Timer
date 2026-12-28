// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Lo que el control web puede preguntar y ordenar, traducido a las {@link Reglas}. Revisa cada
 * valor antes de aplicarlo: lo que llega de la red no es de fiar aunque tenga sesión. Solo usa
 * org.json, así que se prueba en la PC.
 */
final class Ordenes {
    /** Lo que depende del TV. */
    interface Aparato {
        long ahora();

        String app();

        String nombre(String app);

        Collection<String> instaladas();

        /** Encendido y sin protector de pantalla. */
        boolean enUso();

        /** Falso para la pantalla de inicio del TV y otras que no son apps. */
        boolean esApp(String app);

        /** Con los permisos dados; sin ellos, bloquear no haría nada. */
        boolean protegido();

        boolean completa();

        boolean capturas();

        boolean sinShorts();

        /** Estado de la vista en vivo; ver {@link Mando#vivo}. */
        String vivo();

        void ponerVivo(boolean x);

        /** Muestra en el TV el aviso de Android para ver la pantalla. */
        void pedirAviso();

        boolean puedeCapturas();

        String version();

        /** Título y canal de lo que suena, y la última captura; vacíos si no se sabe. */
        String[] contenido();

        void bloquear();

        /** ms menor que cero quita el bloqueo por completo. */
        void conceder(int tipo, long ms);

        void guardarEstado();

        void guardarConfig();

        void ponerShorts(boolean x);

        void ponerCapturas(boolean x);

        /** Falso si no se puede ahora. */
        boolean capturar();

        boolean apagar();

        void borrarHistorial();

        void ponerEnCero();

        void suspender(boolean si);

        /** Minutos que dura una suspensión. */
        int suspension();

        void ponerSuspension(int min);

        String nombreTv();

        void ponerNombre(String s);

        void ponerUsuario(String s);
    }

    /** Un valor que no vale; el texto es la clave del mensaje en la página. */
    static final class Mal extends Exception {
        Mal(String s) {
            super(s);
        }
    }

    static final int MAX_LIMITE = 1440, MAX_APPS = 200;
    private final Reglas reglas;
    private final Aparato tv;

    Ordenes(Reglas reglas, Aparato tv) {
        this.reglas = reglas;
        this.tv = tv;
    }

    private static Object tiempo(long ms) {
        return ms >= Reglas.INF ? JSONObject.NULL : (Object) Math.max(0, ms);
    }

    JSONObject estado() throws JSONException {
        long t = tv.ahora();
        String app = tv.app();
        boolean yt = Equipo.esYoutube(app);
        int tipo = reglas.decidir(t, app, yt);
        String[] c = tv.contenido();
        JSONArray apps = new JSONArray();
        List<Map.Entry<String, Long>> l = new ArrayList<Map.Entry<String, Long>>();
        for (Map.Entry<String, Long> e : reglas.usado.entrySet()) {
            if (e.getValue() >= Reglas.MIN / 2) l.add(e);
        }
        for (Map.Entry<String, Long> e : l) {
            apps.put(
                    new JSONObject()
                            .put("app", e.getKey())
                            .put("nombre", tv.nombre(e.getKey()))
                            .put("ms", e.getValue())
                            .put("limite", reglas.limiteApp(t, e.getKey())));
        }
        return new JSONObject()
                .put("version", tv.version())
                .put("ahora", t)
                .put("zona", reglas.zona)
                .put("dia", reglas.diaDe(t))
                .put("inicioDia", reglas.reinicio * 60)
                .put("completa", tv.completa())
                .put("protegido", tv.protegido())
                .put("capturas", tv.capturas())
                .put("vivo", tv.vivo())
                .put("enUso", tv.enUso())
                .put("app", tv.esApp(app) ? app : "")
                .put("nombre", tv.esApp(app) ? tv.nombre(app) : "")
                .put("titulo", c[0])
                .put("canal", c[1])
                .put("foto", c[2])
                .put("bloqueo", Reglas.MOTIVOS[tipo])
                .put("abre", reglas.abre(t, tipo, tipo == Reglas.APP ? app : null))
                .put("queda", tiempo(tipo == Reglas.LIBRE ? reglas.queda(t, app, yt) : 0))
                .put("usadoTv", reglas.usadoTv)
                .put("vistoTv", reglas.vistoTv())
                .put("limiteTv", reglas.tv[reglas.hoy(t)])
                .put("extraTv", Math.max(0, reglas.bonoTv))
                .put("unaMas", reglas.unaMas)
                .put("suspendida", reglas.suspendida(t) ? reglas.suspendido : 0)
                .put("suspension", tv.suspension())
                .put("apps", apps);
    }

    JSONObject ajustes() throws JSONException {
        JSONArray apps = new JSONArray();
        for (String p : new TreeSet<String>(tv.instaladas())) {
            int[] l = reglas.limites.get(p);
            apps.put(
                    new JSONObject()
                            .put("app", p)
                            .put("nombre", tv.nombre(p))
                            .put("comoYoutube", !reglas.clave(p).equals(p))
                            .put("limite", l == null ? JSONObject.NULL : lista(l)));
        }
        return new JSONObject()
                .put("tv", lista(reglas.tv))
                .put("ciclo", reglas.ciclo)
                .put("sesion", reglas.motor.limite / Reglas.MIN)
                .put("descanso", reglas.motor.bloqueo / Reglas.MIN)
                .put("duerme", lista(reglas.duerme))
                .put("despierta", lista(reglas.despierta))
                .put("completa", tv.completa())
                .put("sinShorts", tv.sinShorts())
                .put("capturas", tv.capturas())
                .put("puedeCapturas", tv.puedeCapturas())
                .put("vivo", !tv.vivo().equals("no"))
                .put("suspension", tv.suspension())
                .put("nombre", tv.nombreTv())
                .put("apps", apps);
    }

    /** Aplica una orden. Lanza {@link Mal} sin haber cambiado nada si algún valor no vale. */
    void aplicar(String cuerpo) throws Mal {
        // Las órdenes son planas. Miles de llaves anidadas agotarían la pila al leerlas.
        int anidado = 0;
        for (int i = 0; i < cuerpo.length(); i++) {
            if (cuerpo.charAt(i) == '{' || cuerpo.charAt(i) == '[') anidado++;
        }
        if (anidado > 8) throw new Mal("orden");
        try {
            JSONObject o = new JSONObject(cuerpo);
            String que = o.getString("que");
            if (que.equals("bloquear")) {
                if (!tv.protegido()) throw new Mal("sin_permisos");
                tv.bloquear();
            } else if (que.equals("conceder")) {
                conceder(entero(o, "min", -1, 240));
            } else if (que.equals("unaMas")) {
                unaMas(entero(o, "min", 0, 240));
            } else if (que.equals("ajustes")) {
                ajustar(o);
            } else if (que.equals("capturar")) {
                if (!tv.capturas() || !tv.capturar()) throw new Mal("sin_captura");
            } else if (que.equals("vivo")) {
                boolean aviso = o.has("aviso") && o.getBoolean("aviso");
                tv.ponerVivo(o.getBoolean("activo"));
                if (aviso) tv.pedirAviso();
            } else if (que.equals("apagar")) {
                if (!tv.completa() || !tv.apagar()) throw new Mal("sin_apagar");
            } else if (que.equals("suspender")) {
                boolean si = o.getBoolean("activo");
                if (si && !tv.protegido()) throw new Mal("sin_permisos");
                tv.suspender(si);
            } else if (que.equals("ponerEnCero")) {
                tv.ponerEnCero();
            } else if (que.equals("borrarHistorial")) {
                tv.borrarHistorial();
            } else {
                throw new Mal("orden");
            }
        } catch (JSONException e) {
            throw new Mal("orden");
        }
    }

    private void conceder(int min) throws Mal {
        if (min == 0) throw new Mal("valor");
        long t = tv.ahora();
        String app = tv.app();
        int tipo = reglas.decidir(t, app, Equipo.esYoutube(app));
        if (tipo == Reglas.LIBRE) throw new Mal("libre");
        tv.conceder(tipo, min < 0 ? -1 : min * Reglas.MIN);
    }

    private void unaMas(int min) throws Mal {
        if (min > 0) {
            if (!tv.protegido()) throw new Mal("sin_permisos");
            long t = tv.ahora();
            String app = tv.app();
            if (reglas.decidir(t, app, Equipo.esYoutube(app)) != Reglas.LIBRE) {
                throw new Mal("bloqueado");
            }
        }
        reglas.unaMas = min * Reglas.MIN;
        tv.guardarEstado();
    }

    private void ajustar(JSONObject o) throws JSONException, Mal {
        // Primero se revisa todo; después se cambia.
        int[] tvN = o.has("tv") ? dias(o.getJSONArray("tv"), 7, -1, MAX_LIMITE) : null,
                duerme = o.has("duerme") ? dias(o.getJSONArray("duerme"), 4, -1, 1439) : null,
                despierta =
                        o.has("despierta") ? dias(o.getJSONArray("despierta"), 4, 0, 1439) : null;
        int sesion = o.has("sesion") ? entero(o, "sesion", 1, 480) : 0,
                descanso = o.has("descanso") ? entero(o, "descanso", 1, 1440) : 0;
        int suspension = o.has("suspension") ? entero(o, "suspension", 5, 720) : 0;
        String nombre = o.has("nombre") ? o.getString("nombre") : null,
                usuario = o.has("usuario") ? o.getString("usuario") : null;
        int[] d = duerme == null ? reglas.duerme : duerme,
                p = despierta == null ? reglas.despierta : despierta;
        for (int i = 0; i < 4; i++) if (d[i] >= 0 && d[i] == p[i]) throw new Mal("horas");
        String app = o.optString("app", "");
        int[] limite = null;
        if (app.length() > 0) {
            if (!app.matches("[A-Za-z0-9_.]{1,150}")) throw new Mal("valor");
            if (!o.isNull("limite")) {
                limite = dias(o.getJSONArray("limite"), 7, -1, MAX_LIMITE);
                if (!reglas.limites.containsKey(app) && reglas.limites.size() >= MAX_APPS) {
                    throw new Mal("valor");
                }
            }
        }
        boolean ciclo = o.has("ciclo") ? o.getBoolean("ciclo") : reglas.ciclo;
        Boolean shorts = o.has("sinShorts") ? (Boolean) o.getBoolean("sinShorts") : null,
                capturas = o.has("capturas") ? (Boolean) o.getBoolean("capturas") : null;
        if (shorts != null && !tv.completa()) throw new Mal("completa");
        if (capturas != null && capturas && !tv.puedeCapturas()) throw new Mal("sin_vivo");

        if (tvN != null) reglas.tv = tvN;
        reglas.duerme = d;
        reglas.despierta = p;
        reglas.ciclo = ciclo;
        if (sesion > 0) reglas.motor.limite = sesion * Reglas.MIN;
        if (descanso > 0) reglas.motor.bloqueo = descanso * Reglas.MIN;
        if (app.length() > 0) {
            if (limite == null || sinLimite(limite)) {
                reglas.limites.remove(app);
            } else {
                reglas.limites.put(app, limite);
            }
        }
        tv.guardarConfig();
        if (suspension > 0) tv.ponerSuspension(suspension);
        if (nombre != null) tv.ponerNombre(nombre);
        if (usuario != null) tv.ponerUsuario(usuario);
        if (shorts != null) tv.ponerShorts(shorts);
        if (capturas != null) tv.ponerCapturas(capturas);
    }

    /** Hasta la 3.30 se anotaba también la pantalla de inicio: se deja fuera al leer. */
    private List<Historial.Tramo> tramos(Historial h, long d) {
        List<Historial.Tramo> r = new ArrayList<Historial.Tramo>();
        for (Historial.Tramo x : h.dia(d)) {
            if (x.tipo != Historial.USO || tv.esApp(x.app)) r.add(x);
        }
        return r;
    }

    /** Tramos de un día, para la línea de tiempo. */
    JSONObject dia(Historial h, long d) throws JSONException {
        JSONArray r = new JSONArray();
        JSONObject nombres = new JSONObject();
        for (Historial.Tramo x : tramos(h, d)) {
            JSONObject o =
                    new JSONObject()
                            .put("desde", x.desde)
                            .put("hasta", x.hasta)
                            .put("tipo", String.valueOf(x.tipo))
                            .put("app", x.app);
            if (x.titulo.length() > 0) o.put("titulo", x.titulo);
            if (x.canal.length() > 0) o.put("canal", x.canal);
            if (!x.fotos.isEmpty()) o.put("fotos", new JSONArray(x.fotos));
            r.put(o);
            if (x.tipo == Historial.USO && !nombres.has(x.app)) {
                nombres.put(x.app, tv.nombre(x.app));
            }
        }
        return new JSONObject().put("dia", d).put("tramos", r).put("nombres", nombres);
    }

    /** Tiempo por día, por app y por hora de los últimos días. */
    JSONObject estadisticas(Historial h, long hoy, int cuantos, long zona) throws JSONException {
        JSONArray dias = new JSONArray();
        JSONObject nombres = new JSONObject();
        long[] horas = new long[24];
        for (long d = hoy - cuantos + 1; d <= hoy; d++) {
            List<Historial.Tramo> l = tramos(h, d);
            Historial.porHora(l, zona, horas);
            JSONObject apps = new JSONObject();
            int bloqueos = 0;
            for (Historial.Tramo x : l) if (x.tipo == Historial.BLOQUEO) bloqueos++;
            for (Map.Entry<String, Long> e : Historial.porApp(l).entrySet()) {
                apps.put(e.getKey(), e.getValue());
                if (!nombres.has(e.getKey())) nombres.put(e.getKey(), tv.nombre(e.getKey()));
            }
            dias.put(
                    new JSONObject()
                            .put("dia", d)
                            .put("semana", Reglas.semana(d))
                            .put("apps", apps)
                            .put("bloqueos", bloqueos));
        }
        JSONArray hs = new JSONArray();
        for (long x : horas) hs.put(x);
        return new JSONObject().put("dias", dias).put("horas", hs).put("nombres", nombres);
    }

    private static boolean sinLimite(int[] l) {
        for (int x : l) if (x >= 0) return false;
        return true;
    }

    private static int entero(JSONObject o, String k, int min, int max) throws JSONException, Mal {
        return dentro(o.get(k), min, max);
    }

    private static int[] dias(JSONArray a, int n, int min, int max) throws JSONException, Mal {
        if (a.length() != n) throw new Mal("valor");
        int[] r = new int[n];
        for (int i = 0; i < n; i++) r[i] = dentro(a.get(i), min, max);
        return r;
    }

    private static int dentro(Object x, int min, int max) throws Mal {
        if (!(x instanceof Integer) || (Integer) x < min || (Integer) x > max) {
            throw new Mal("valor");
        }
        return (Integer) x;
    }

    private static JSONArray lista(int[] v) {
        JSONArray r = new JSONArray();
        for (int x : v) r.put(x);
        return r;
    }
}
