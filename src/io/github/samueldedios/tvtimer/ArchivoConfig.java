// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * La configuración en un archivo que se lee y se edita a mano: nombres en español, horas como
 * "20:30" y días por su nombre. Al importar, lo que no está en el archivo no cambia. Se recorre dos
 * veces, primero para revisar y después para aplicar: con un solo error no cambia nada, y el
 * mensaje dice dónde está. No lleva el PIN, la contraseña, el vínculo con el panel ni las claves.
 */
final class ArchivoConfig {
    static final String FORMATO = "tvtimer-configuracion";
    static final int VERSION = 2, MAX_LARGO = 256 << 10, MAX_HONDO = 6;

    private static final String[] COLORES = {
        "azul", "turquesa", "verde", "amarillo", "naranja", "rojo", "rosado", "morado"
    };
    private static final String[] PERSONAJES = {"gato", "osita"};
    private static final String[] DIAS = {
        "lunes", "martes", "miercoles", "jueves", "viernes", "sabado", "domingo"
    };
    private static final String[] NOCHES = {"lunes_a_jueves", "viernes", "sabado", "domingo"};
    private static final String[] IDIOMAS = {"", "es", "en", "pt"};
    private static final String[] N_IDIOMAS = {"el_del_tv", "espanol", "ingles", "portugues"};
    private static final String SIN_LIMITE = "sin_limite", BLOQUEADA = "bloqueada", NO = "no";
    private static final String TODO_EL_DIA = "todo_el_dia";

    /** Cómo se escribe cada opción: sí o no, una hora, un número o una palabra de la lista. */
    private static final String[] SI_NO = {}, HORA = {}, NUMERO = {};

    /** Sección, nombre en el archivo, nombre en {@link Ordenes#OPCIONES} y cómo se escribe. */
    private static final Object[][] OPCIONES = {
        {"ingreso", "preguntar_quien_va_a_ver", "ingreso", SI_NO},
        {"ingreso", "un_circulo_por_hijo", "modoHijos", SI_NO},
        {"ingreso", "ninos_entran_sin_codigo", "ninoSolo", SI_NO},
        {"ingreso", "mostrar_datos_del_tv", "datosTv", SI_NO},
        {"ingreso", "por_la_manana_hay_colegio", "colegio", SI_NO},
        {"ingreso", "preguntar_al_padre_cada_minutos", "padreCada", NUMERO},
        {"pantalla", "tema", "tema", new String[] {"segun_la_hora", "claro", "oscuro"}},
        {"pantalla", "color_del_tv", "colorTv", Colores.NOMBRES},
        {"pantalla", "claro_desde", "claroDesde", HORA},
        {"pantalla", "oscuro_desde", "oscuroDesde", HORA},
        {"pantalla", "cronometro", "cronometro", new String[] {NO, "en_youtube", "en_todas"}},
        {"pantalla", "atenuar_en_minutos", "reposo", NUMERO},
        {"pantalla", "animacion_de_entrada", "intro", SI_NO},
        {"pantalla", "formato_de_hora", "formatoHora", new String[] {"24_horas", "12_horas"}},
        {"pantalla", "hora_de", "horaDe", new String[] {"internet", "el_tv", "a_mano"}},
        {"pantalla", "temperatura_en", "unidad", new String[] {"celsius", "fahrenheit"}},
        {
            "proteccion",
            "bloquear_al_encender",
            "alEncender",
            new String[] {"nunca", "al_reiniciar", "siempre"}
        },
        {
            "proteccion",
            "acceso_de_adultos",
            "acceso",
            new String[] {"pin", "operacion_y_pin", "operacion"}
        },
        {"proteccion", "operacion", "nivelReto", new String[] {"basica", "mas_de_12"}},
        {"proteccion", "control_web_con_el_tv_apagado", "enEspera", SI_NO},
        {
            "youtube",
            "canales",
            "modoCanales",
            new String[] {"todos", "bloquear_marcados", "solo_marcados"}
        }
    };

    /** Un dato que no vale, con el lugar y lo que se esperaba. */
    static final class Error extends Exception {
        final String donde, valor, espera;

        Error(String donde, Object valor, String espera) {
            super("config");
            this.donde = donde;
            this.valor = valor == null ? "" : String.valueOf(valor);
            this.espera = espera;
        }

        JSONObject json() throws JSONException {
            String v = valor.length() > 60 ? valor.substring(0, 60) + "…" : valor;
            return new JSONObject()
                    .put("error", espera.isEmpty() ? "config_clave" : "config")
                    .put("donde", donde)
                    .put("valor", v)
                    .put("espera", espera);
        }
    }

    private final Reglas reglas;
    private final Ordenes.Aparato tv;
    private final Ordenes ordenes;

    ArchivoConfig(Reglas reglas, Ordenes.Aparato tv, Ordenes ordenes) {
        this.reglas = reglas;
        this.tv = tv;
        this.ordenes = ordenes;
    }

    // ---- Exportar ----

    /** El archivo, en el orden en que conviene leerlo y con un hijo o una app por línea. */
    String exportar() {
        Map<String, Object> ingreso = opciones("ingreso", mapa()),
                pantalla = opciones("pantalla", mapa());
        ingreso.put("turno_del_padre_minutos", tv.suspension());
        int i = Arrays.asList(IDIOMAS).indexOf(tv.idiomaApp());
        pantalla.put("idioma", N_IDIOMAS[Math.max(0, i)]);
        pantalla.put("ciudad", tv.ciudad());
        pantalla.put("servidor_de_hora", tv.servidorHora());
        pantalla.put("zona_horaria", tv.zonaElegida());
        Map<String, Object> r =
                mapa(
                        "formato",
                        FORMATO,
                        "version",
                        VERSION,
                        "app",
                        "TV Timer " + tv.version(),
                        "tv",
                        tv.nombreTv(),
                        "ayuda",
                        AYUDA,
                        "hijos",
                        hijos(),
                        "tiempo_de_tv",
                        porDia(reglas.tv),
                        "horario_permitido",
                        horario(),
                        "youtube",
                        youtube(),
                        "ingreso",
                        ingreso,
                        "pantalla",
                        pantalla,
                        "proteccion",
                        opciones("proteccion", mapa()),
                        "solo_apps_permitidas",
                        reglas.permitidas != null,
                        "apps",
                        apps());
        StringBuilder b = new StringBuilder();
        escribir(b, r, 0);
        return b.append('\n').toString();
    }

    private static final List<String> AYUDA =
            Arrays.asList(
                    "Este archivo se puede editar. Lo que borres de él no cambia en el TV.",
                    "hijos: hasta 4. personaje: " + unir(PERSONAJES) + ". color: " + unir(COLORES),
                    "Los tiempos van en minutos: 90 es 1 hora y media. También "
                            + SIN_LIMITE
                            + " o "
                            + BLOQUEADA
                            + ", entre comillas.",
                    "Un tiempo puede ser uno para todos los días o uno por día: " + unir(DIAS),
                    "Las horas van como 20:30, entre comillas. Un día sin horario: " + TODO_EL_DIA,
                    "No incluye el PIN ni las contraseñas.");

    /** Pares de nombre y valor, que conservan su orden; JSONObject no lo promete. */
    private static Map<String, Object> mapa(Object... v) {
        Map<String, Object> r = new LinkedHashMap<String, Object>();
        for (int i = 0; i < v.length; i += 2) r.put((String) v[i], v[i + 1]);
        return r;
    }

    /**
     * Los dos primeros niveles van en varias líneas; de ahí hacia adentro, en una sola. Las listas
     * de textos sueltos también se parten, para leerlas.
     */
    private static void escribir(StringBuilder b, Object x, int nivel) {
        boolean m = x instanceof Map;
        if (!m && !(x instanceof Collection)) {
            // Las barras escapadas estorban al leer, y aquí no hacen falta.
            b.append(
                    x instanceof String
                            ? JSONObject.quote((String) x).replace("\\/", "/")
                            : String.valueOf(x));
            return;
        }
        Collection<?> l = m ? ((Map<?, ?>) x).entrySet() : (Collection<?>) x;
        boolean junto = nivel > 1 || l.isEmpty();
        String salto = junto ? "" : "\n" + (nivel == 0 ? "  " : "    ");
        b.append(m ? '{' : '[');
        String antes = salto;
        for (Object e : l) {
            b.append(antes);
            antes = junto ? ", " : "," + salto;
            if (m) {
                Map.Entry<?, ?> p = (Map.Entry<?, ?>) e;
                b.append(JSONObject.quote((String) p.getKey())).append(": ");
                e = p.getValue();
            }
            escribir(b, e, nivel + 1);
        }
        if (!junto) b.append(nivel == 0 ? "\n" : "\n  ");
        b.append(m ? '}' : ']');
    }

    private List<Object> hijos() {
        List<Object> r = new ArrayList<Object>();
        for (Ingreso.Hijo h : tv.hijos()) {
            r.add(
                    mapa(
                            "nombre",
                            h.nombre,
                            "personaje",
                            PERSONAJES[h.quien],
                            "color",
                            COLORES[h.color]));
        }
        return r;
    }

    private static Object limite(int m) {
        return m < 0 ? SIN_LIMITE : m == 0 ? BLOQUEADA : (Object) m;
    }

    private static Object porDia(int[] v) {
        boolean igual = true;
        for (int x : v) igual &= x == v[0];
        if (igual) return limite(v[0]);
        Map<String, Object> r = mapa();
        for (int i = 0; i < 7; i++) r.put(DIAS[i], limite(v[i]));
        return r;
    }

    private Map<String, Object> horario() {
        Map<String, Object> r = mapa();
        for (int d = 0; d < 7; d++) {
            r.put(
                    DIAS[d],
                    reglas.desde[d] == 0 && reglas.cierra[d] == Reglas.TODO
                            ? TODO_EL_DIA
                            : mapa(
                                    "desde",
                                    hora(reglas.desde[d]),
                                    "hasta",
                                    hora(reglas.cierra[d])));
        }
        return r;
    }

    private Map<String, Object> youtube() {
        Map<String, Object> r =
                mapa(
                        "por_sesiones",
                        reglas.ciclo,
                        "sesion_minutos",
                        reglas.motor.limite / Reglas.MIN,
                        "descanso_minutos",
                        reglas.motor.bloqueo / Reglas.MIN,
                        "incluir_smarttube_y_tizentube",
                        reglas.juntas);
        if (!tv.completa()) return r;
        r.put("bloquear_shorts", tv.sinShorts());
        opciones("youtube", r);
        r.put("canales_marcados", new TreeSet<String>(tv.canalesMarcados()));
        return r;
    }

    private List<Object> apps() {
        // Por nombre, para encontrarlas al leer.
        Map<String, String> l = new TreeMap<String, String>();
        Set<String> ps = new TreeSet<String>(tv.instaladas());
        ps.addAll(reglas.limites.keySet());
        if (reglas.permitidas != null) ps.addAll(reglas.permitidas);
        for (String p : ps) l.put(tv.nombre(p).toLowerCase(Locale.ROOT) + " " + p, p);
        List<Object> r = new ArrayList<Object>();
        for (String p : l.values()) {
            int[] m = reglas.limites.get(p);
            r.add(
                    mapa(
                            "nombre",
                            tv.nombre(p),
                            "permitida",
                            reglas.permitidas == null || reglas.permitidas.contains(p),
                            "tiempo",
                            m == null ? SIN_LIMITE : porDia(m),
                            "paquete",
                            p));
        }
        return r;
    }

    private Map<String, Object> opciones(String seccion, Map<String, Object> r) {
        for (Object[] x : OPCIONES) {
            if (!x[0].equals(seccion)) continue;
            int v = tv.opcion((String) x[2]);
            String[] como = (String[]) x[3];
            r.put(
                    (String) x[1],
                    como == SI_NO
                            ? (Object) (v == 1)
                            : como == HORA ? hora(v) : como == NUMERO ? (Object) v : como[v]);
        }
        return r;
    }

    private static String hora(int m) {
        return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60);
    }

    // ---- Importar ----

    /** Devuelve cuántos hijos y apps quedaron, y qué apps del archivo no están en este TV. */
    JSONObject importar(String cuerpo) throws Error, Ordenes.Mal {
        if (cuerpo.length() > MAX_LARGO || Ordenes.hondo(cuerpo) > MAX_HONDO) {
            throw new Ordenes.Mal("archivo_config");
        }
        JSONObject o;
        try {
            o = new JSONObject(cuerpo);
        } catch (JSONException e) {
            throw new Ordenes.Mal("archivo_config");
        }
        if (!FORMATO.equals(o.opt("formato"))) throw new Ordenes.Mal("archivo_config");
        if (o.optInt("version", VERSION) > VERSION) throw new Ordenes.Mal("archivo_nuevo");
        try {
            new Lectura(false).todo(o);
            JSONArray faltan = new Lectura(true).todo(o);
            return new JSONObject()
                    .put("hijos", tv.hijos().size())
                    .put("apps", o.has("apps") ? o.getJSONArray("apps").length() : 0)
                    .put("faltan", faltan);
        } catch (JSONException e) {
            throw new Ordenes.Mal("archivo_config");
        }
    }

    /** Una pasada por el archivo. aplica: esta vez se guarda. */
    private final class Lectura {
        private final boolean aplica;

        Lectura(boolean aplica) {
            this.aplica = aplica;
        }

        JSONArray todo(JSONObject o) throws Error, Ordenes.Mal, JSONException {
            claves(
                    o,
                    "",
                    "formato,version,app,tv,ayuda,hijos,tiempo_de_tv,el_dia_se_reinicia,"
                        + "horario_permitido,hora_de_dormir,youtube,solo_apps_permitidas,apps,ingreso,pantalla,"
                        + "proteccion");
            JSONArray faltan = apps(o);
            JSONObject r = new JSONObject();
            if (o.has("tiempo_de_tv")) {
                r.put("tv", new JSONArray(lista(porDia(o.get("tiempo_de_tv"), "tiempo_de_tv"))));
            }
            // "el_dia_se_reinicia", de los archivos de antes, ya no hace nada: el día va de 0 a 24.
            if (o.has("hora_de_dormir")) dormir(seccion(o, "hora_de_dormir"), r);
            horario(seccion(o, "horario_permitido"), r);
            youtube(seccion(o, "youtube"), r);
            JSONObject i = seccion(o, "ingreso");
            if (i.has("turno_del_padre_minutos")) {
                r.put("suspension", numero(i, "turno_del_padre_minutos", "ingreso", 5, 720));
            }
            JSONObject p = seccion(o, "pantalla");
            if (p.has("idioma")) {
                r.put("idioma", IDIOMAS[palabra(p, "idioma", "pantalla", N_IDIOMAS)]);
            }
            // Los hijos van antes que las opciones: agregar uno activa su círculo.
            if (o.has("hijos")) hijos(o);
            opciones(i, "ingreso", ",turno_del_padre_minutos");
            opciones(p, "pantalla", ",idioma,ciudad,servidor_de_hora,zona_horaria");
            opciones(seccion(o, "proteccion"), "proteccion", "");
            if (aplica) {
                ordenes.ajustar(r);
                tv.guardarConfig();
            }
            if (p.has("servidor_de_hora")) {
                String s = texto(p, "servidor_de_hora", "pantalla", 100);
                if (s.length() > 0 && !Ntp.valido(s)) {
                    throw new Error("pantalla, servidor_de_hora", s, Ntp.PUBLICOS[0]);
                }
                if (aplica && !s.equals(tv.servidorHora())) tv.ponerServidorHora(s);
            }
            if (p.has("zona_horaria")) {
                String z = texto(p, "zona_horaria", "pantalla", 60);
                if (z.length() > 0 && !Zonas.valida(z)) {
                    throw new Error("pantalla, zona_horaria", z, "America/Lima");
                }
                if (aplica && !z.equals(tv.zonaElegida())) tv.ponerZona(z);
            }
            if (p.has("ciudad")) {
                String c = texto(p, "ciudad", "pantalla", Pronostico.MAX_CIUDAD);
                if (aplica && !c.equals(tv.ciudad())) tv.ponerCiudad(c);
            }
            return faltan;
        }

        private JSONObject seccion(JSONObject o, String k) throws Error, JSONException {
            if (!o.has(k)) return new JSONObject();
            JSONObject x = o.optJSONObject(k);
            if (x == null) throw new Error(k, o.get(k), "{ … }");
            return x;
        }

        private void hijos(JSONObject o) throws Error, JSONException {
            JSONArray l = o.optJSONArray("hijos");
            if (l == null) throw new Error("hijos", o.get("hijos"), "[ … ]");
            if (l.length() > Ingreso.MAX_HIJOS) {
                throw new Error("hijos", l.length(), "0 – " + Ingreso.MAX_HIJOS);
            }
            List<Ingreso.Hijo> r = new ArrayList<Ingreso.Hijo>();
            for (int i = 0; i < l.length(); i++) {
                String d = "hijos " + (i + 1);
                JSONObject x = l.optJSONObject(i);
                if (x == null) throw new Error(d, l.get(i), "{ … }");
                claves(x, d, "nombre,personaje,color");
                Ingreso.Hijo h = Ingreso.Hijo.nuevo(i);
                h.nombre = texto(x, "nombre", d, Ingreso.MAX_NOMBRE);
                if (x.has("personaje")) h.quien = palabra(x, "personaje", d, PERSONAJES);
                if (x.has("color")) h.color = palabra(x, "color", d, COLORES);
                r.add(h);
            }
            if (!aplica) return;
            // Cada uno sigue siendo quien era por su nombre, aunque el archivo cambie el orden.
            int habia = tv.hijos().size(), circulos = tv.opcion("modoHijos");
            boolean igual = habia == r.size();
            for (int i = 0; igual && i < habia; i++) {
                igual = tv.hijos().get(i).nombre.equals(r.get(i).nombre);
            }
            for (int i = igual ? 0 : habia; i > 0; i--) tv.quitarHijo(i - 1);
            for (int i = 0; i < r.size(); i++) tv.ponerHijo(i, r.get(i));
            if (!igual && r.size() <= habia) tv.ponerOpcion("modoHijos", circulos);
        }

        private void dormir(JSONObject o, JSONObject r) throws Error, JSONException {
            claves(o, "hora_de_dormir", unir(NOCHES).replace(" ", ""));
            // Los archivos de antes de la 3.50 traen una hora por noche, no un horario por día.
            int[] d = {-1, -1, -1, -1}, p = {7 * 60, 8 * 60, 8 * 60, 7 * 60};
            for (int i = 0; i < 4; i++) {
                if (!o.has(NOCHES[i])) continue;
                String donde = "hora_de_dormir, " + NOCHES[i];
                JSONObject x = o.optJSONObject(NOCHES[i]);
                if (x == null) {
                    if (!NO.equals(llano(o.get(NOCHES[i])))
                            && !Boolean.FALSE.equals(o.get(NOCHES[i]))) {
                        throw new Error(
                                donde,
                                o.get(NOCHES[i]),
                                "\"no\", {\"duerme\": \"20:30\", \"despierta\": \"07:00\"}");
                    }
                    d[i] = -1;
                    continue;
                }
                claves(x, donde, "duerme,despierta");
                d[i] = hora(x, "duerme", donde);
                p[i] = hora(x, "despierta", donde);
                if (d[i] == p[i]) throw new Error(donde, x.get("duerme"), "duerme ≠ despierta");
            }
            Reglas x = new Reglas();
            x.ponerNoches(d, p);
            r.put("desde", new JSONArray(lista(x.desde)))
                    .put("cierra", new JSONArray(lista(x.cierra)));
        }

        private void horario(JSONObject o, JSONObject r) throws Error, JSONException {
            if (o.length() == 0) return;
            claves(o, "horario_permitido", unir(DIAS).replace(" ", ""));
            int[] a = reglas.desde.clone(), c = reglas.cierra.clone();
            for (int i = 0; i < 7; i++) {
                if (!o.has(DIAS[i])) continue;
                String donde = "horario_permitido, " + DIAS[i];
                JSONObject x = o.optJSONObject(DIAS[i]);
                if (x == null) {
                    if (!TODO_EL_DIA.equals(llano(o.get(DIAS[i])))) {
                        throw new Error(
                                donde,
                                o.get(DIAS[i]),
                                "\"todo_el_dia\", {\"desde\": \"07:00\", \"hasta\": \"20:30\"}");
                    }
                    a[i] = 0;
                    c[i] = Reglas.TODO;
                    continue;
                }
                claves(x, donde, "desde,hasta");
                a[i] = hora(x, "desde", donde);
                // La medianoche del final se escribe 24:00 o 00:00.
                boolean fin = "24:00".equals(x.opt("hasta"));
                c[i] = fin ? 0 : hora(x, "hasta", donde);
                if (c[i] == 0) c[i] = Reglas.TODO;
                if (c[i] <= a[i]) throw new Error(donde, x.opt("hasta"), "desde < hasta");
            }
            r.put("desde", new JSONArray(lista(a))).put("cierra", new JSONArray(lista(c)));
        }

        private void youtube(JSONObject o, JSONObject r) throws Error, Ordenes.Mal, JSONException {
            String d = "youtube";
            opciones(
                    o,
                    d,
                    ",por_sesiones,sesion_minutos,descanso_minutos,incluir_smarttube_y_tizentube,"
                            + "bloquear_shorts,canales_marcados");
            if (o.has("por_sesiones")) r.put("ciclo", siNo(o, "por_sesiones", d));
            if (o.has("sesion_minutos")) r.put("sesion", numero(o, "sesion_minutos", d, 1, 480));
            if (o.has("descanso_minutos")) {
                r.put("descanso", numero(o, "descanso_minutos", d, 1, 1440));
            }
            if (o.has("incluir_smarttube_y_tizentube")) {
                r.put("juntas", siNo(o, "incluir_smarttube_y_tizentube", d));
            }
            if (o.has("bloquear_shorts")) {
                boolean x = siNo(o, "bloquear_shorts", d);
                // La edición directa no puede; el resto del archivo sí le sirve.
                if (tv.completa()) r.put("sinShorts", x);
            }
            if (!o.has("canales_marcados")) return;
            JSONArray l = o.optJSONArray("canales_marcados");
            if (l == null || l.length() > 300) {
                throw new Error("youtube, canales_marcados", o.get("canales_marcados"), "[ … ]");
            }
            Set<String> n = new HashSet<String>();
            for (int i = 0; i < l.length(); i++) {
                Object x = l.get(i);
                if (!(x instanceof String) || ((String) x).length() > 100) {
                    throw new Error("youtube, canales_marcados " + (i + 1), x, "\"…\"");
                }
                if (((String) x).trim().length() > 0) n.add(((String) x).trim());
            }
            if (!aplica || !tv.completa()) return;
            for (String x : new ArrayList<String>(tv.canalesMarcados())) {
                if (!n.contains(x)) tv.marcarCanal(x, false);
            }
            for (String x : n) tv.marcarCanal(x, true);
        }

        private JSONArray apps(JSONObject o) throws Error, JSONException {
            JSONArray faltan = new JSONArray(), l = o.optJSONArray("apps");
            Set<String> permitidas =
                    reglas.permitidas == null ? null : new TreeSet<String>(reglas.permitidas);
            Collection<String> hay = tv.instaladas();
            boolean solo =
                    o.has("solo_apps_permitidas")
                            ? siNo(o, "solo_apps_permitidas", "")
                            : permitidas != null;
            if (o.has("apps") && l == null) throw new Error("apps", o.get("apps"), "[ … ]");
            if (solo && permitidas == null) permitidas = new TreeSet<String>(hay);
            for (int i = 0; l != null && i < l.length(); i++) {
                String d = "apps " + (i + 1);
                JSONObject x = l.optJSONObject(i);
                if (x == null) throw new Error(d, l.get(i), "{ … }");
                claves(x, d, "nombre,paquete,permitida,tiempo");
                String p = paquete(x, d, hay);
                if (l.length() > Ordenes.MAX_APPS) {
                    throw new Error("apps", l.length(), "0 – " + Ordenes.MAX_APPS);
                }
                if (p == null || !hay.contains(p)) {
                    faltan.put(x.optString("nombre", x.optString("paquete")));
                }
                if (p == null) continue;
                boolean si = !x.has("permitida") || siNo(x, "permitida", d);
                if (permitidas != null && x.has("permitida")) {
                    if (si) permitidas.add(p);
                    else permitidas.remove(p);
                }
                if (!x.has("tiempo")) continue;
                int[] m = porDia(x.get("tiempo"), d + ", tiempo");
                if (!aplica) continue;
                if (Ordenes.sinLimite(m)) reglas.limites.remove(p);
                else reglas.limites.put(p, m);
            }
            if (aplica) reglas.permitidas = solo ? permitidas : null;
            return faltan;
        }

        /** Por su identificador o, si no lo pusieron, por el nombre que se ve; null si no está. */
        private String paquete(JSONObject x, String d, Collection<String> hay) throws Error {
            Object p = x.opt("paquete");
            if (p != null) {
                if (!(p instanceof String) || !((String) p).matches("[A-Za-z0-9_.]{1,150}")) {
                    throw new Error(d + ", paquete", p, "com.google.android.youtube.tv");
                }
                return (String) p;
            }
            String n = llano(x.opt("nombre"));
            if (n.isEmpty()) throw new Error(d, "", "nombre, paquete");
            for (String q : hay) if (llano(tv.nombre(q)).equals(n)) return q;
            return null;
        }

        private void opciones(JSONObject o, String s, String otras)
                throws Error, Ordenes.Mal, JSONException {
            StringBuilder b = new StringBuilder();
            for (Object[] x : OPCIONES) if (x[0].equals(s)) b.append(',').append(x[1]);
            claves(o, s, (b + otras).substring(1));
            for (Object[] x : OPCIONES) {
                String k = (String) x[1];
                if (!x[0].equals(s) || !o.has(k)) continue;
                String[] como = (String[]) x[3];
                int v =
                        como == SI_NO
                                ? siNo(o, k, s) ? 1 : 0
                                : como == HORA
                                        ? hora(o, k, s)
                                        : como == NUMERO
                                                ? numero(o, k, s, 0, 1440)
                                                : palabra(o, k, s, como);
                int[] solo =
                        k.equals("atenuar_en_minutos")
                                ? Equipo.REPOSO
                                : x[2].equals("padreCada") ? Ordenes.CADA : null;
                if (solo != null && Arrays.binarySearch(solo, v) < 0) {
                    throw new Error(
                            s + ", " + k, v, Arrays.toString(solo).replaceAll("[\\[\\]]", ""));
                }
                // Los canales solo existen en la edición completa.
                if (aplica && (tv.completa() || !x[2].equals("modoCanales"))) {
                    tv.ponerOpcion((String) x[2], v);
                }
            }
        }

        // ---- Valores ----

        /** Un nombre mal escrito no debe pasar en silencio. */
        private void claves(JSONObject o, String donde, String validas) throws Error {
            Set<String> v = new HashSet<String>(Arrays.asList(validas.split(",")));
            for (Iterator<String> i = o.keys(); i.hasNext(); ) {
                String k = i.next();
                if (!v.contains(k)) throw new Error(lugar(donde, k), "", "");
            }
        }

        private String lugar(String donde, String k) {
            return donde.isEmpty() ? k : donde + ", " + k;
        }

        private String texto(JSONObject o, String k, String d, int max) throws Error {
            Object x = o.opt(k);
            if (!(x instanceof String) || ((String) x).trim().length() > max) {
                throw new Error(lugar(d, k), x, "\"…\", 1 – " + max);
            }
            return ((String) x).trim();
        }

        private boolean siNo(JSONObject o, String k, String d) throws Error {
            Object x = o.opt(k);
            String s = llano(x);
            if (Boolean.TRUE.equals(x) || s.equals("si") || s.equals("true")) return true;
            if (Boolean.FALSE.equals(x) || s.equals(NO) || s.equals("false")) return false;
            throw new Error(lugar(d, k), x, "true, false");
        }

        private int numero(JSONObject o, String k, String d, int min, int max) throws Error {
            Object x = o.opt(k);
            int n = entero(x);
            if (n < min || n > max) throw new Error(lugar(d, k), x, min + " – " + max);
            return n;
        }

        private int palabra(JSONObject o, String k, String d, String[] l) throws Error {
            String s = llano(o.opt(k));
            for (int i = 0; i < l.length; i++) if (l[i].equals(s)) return i;
            throw new Error(lugar(d, k), o.opt(k), unir(l));
        }

        private int hora(JSONObject o, String k, String d) throws Error {
            Object x = o.opt(k);
            String s = x == null ? "" : x.toString().trim();
            if (!s.matches("([01]?\\d|2[0-3]):[0-5]\\d")) {
                throw new Error(lugar(d, k), x, "\"20:30\"");
            }
            String[] p = s.split(":");
            return Integer.parseInt(p[0]) * 60 + Integer.parseInt(p[1]);
        }

        private int[] porDia(Object x, String d) throws Error, JSONException {
            int[] r = new int[7];
            if (!(x instanceof JSONObject)) {
                Arrays.fill(r, limite(x, d));
                return r;
            }
            JSONObject o = (JSONObject) x;
            // Con o sin tilde: "miércoles" y "sábado" también valen.
            JSONObject n = new JSONObject();
            for (Iterator<String> i = o.keys(); i.hasNext(); ) {
                String k = i.next();
                n.put(llano(k), o.get(k));
            }
            claves(n, d, unir(DIAS).replace(" ", ""));
            for (int i = 0; i < 7; i++) {
                if (!n.has(DIAS[i])) throw new Error(d, "", unir(DIAS));
                r[i] = limite(n.get(DIAS[i]), d + ", " + DIAS[i]);
            }
            return r;
        }

        private int limite(Object x, String d) throws Error {
            String s = llano(x);
            if (s.equals(SIN_LIMITE)) return -1;
            if (s.equals(BLOQUEADA)) return 0;
            int n = entero(x);
            if (n >= 0 && n <= Ordenes.MAX_LIMITE) return n;
            throw new Error(
                    d, x, "0 – " + Ordenes.MAX_LIMITE + ", " + SIN_LIMITE + ", " + BLOQUEADA);
        }
    }

    /** -1 si no es un entero. Acepta también "90", entre comillas. */
    private static int entero(Object x) {
        String s = x == null ? "" : x.toString().trim();
        return s.matches("\\d{1,5}") ? Integer.parseInt(s) : -1;
    }

    /** Sin tildes, en minúsculas y con guion bajo: "Sin límite" y "sin_limite" son lo mismo. */
    private static String llano(Object x) {
        if (!(x instanceof String)) return "";
        return Normalizer.normalize((String) x, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .trim()
                .replaceAll("[\\s-]+", "_");
    }

    private static List<Integer> lista(int[] v) {
        List<Integer> r = new ArrayList<Integer>();
        for (int x : v) r.add(x);
        return r;
    }

    private static String unir(String[] v) {
        return Arrays.toString(v).replaceAll("[\\[\\]]", "");
    }
}
