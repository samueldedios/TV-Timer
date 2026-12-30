// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParsePosition;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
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

        /** El control remoto de la web llega a todas las apps, y no solo a TV Timer. */
        boolean mandaTodo();

        String version();

        /** Título y canal de lo que suena, y la última captura; vacíos si no se sabe. */
        String[] contenido();

        void bloquear();

        /** Abre TV Timer en el TV, como desde su inicio. */
        void abrirTvTimer();

        /** Cierra el TV con candado por esos minutos; 0, hasta que se quite. */
        void candado(int min);

        /** ms menor que cero quita el bloqueo por completo. */
        void conceder(int tipo, long ms);

        void guardarEstado();

        void guardarConfig();

        void ponerShorts(boolean x);

        void ponerCapturas(boolean x);

        /** Falso si no se puede ahora. */
        boolean capturar();

        void borrarHistorial();

        void ponerEnCero();

        void suspender(boolean si);

        /** Minutos que dura una suspensión. */
        int suspension();

        void ponerSuspension(int min);

        String nombreTv();

        void ponerNombre(String s);

        void ponerUsuario(String s);

        /** Ajuste guardado con un número; los nombres están en {@link #OPCIONES}. */
        int opcion(String k);

        void ponerOpcion(String k, int v);

        /** "" es el idioma del TV. */
        String idiomaApp();

        void ponerIdioma(String s);

        /** Canales de YouTube vistos en este TV, y los que el adulto marcó. */
        Collection<String> canalesVistos();

        Collection<String> canalesMarcados();

        void marcarCanal(String canal, boolean si);

        /** Quién inició; ver {@link Ingreso#quien}. */
        String quien();

        /** El TV espera que se elija quién va a ver. */
        boolean elige();

        /** Un niño está eligiendo qué app abrir. */
        boolean bienvenida();

        void permitir(String app, boolean si);

        /** Todas las apps, y deja de haber una lista; o ninguna. */
        void permitirTodas(boolean si);

        List<Ingreso.Hijo> hijos();

        /** Los hijos y quienes ya no están, por el id con que queda su historial. */
        Personas personas();

        void guardarPersonas();

        /** Cambia uno, o lo agrega si el lugar es el que sigue al último. */
        void ponerHijo(int i, Ingreso.Hijo h);

        void quitarHijo(int i);

        /** La ciudad de la temperatura, con su estado; vacío si no hay. */
        String clima();

        String ciudad();

        /** De dónde salió la hora y si está al día. */
        String estadoHora();

        /** El servidor de hora elegido; vacío, los públicos. */
        String servidorHora();

        void ponerServidorHora(String s);

        TimeZone zona();

        /** La zona elegida; vacía, la del TV. */
        String zonaElegida();

        void ponerZona(String id);

        /** La fecha y la hora puestas a mano. */
        void ponerHora(long t);

        /** Busca la ciudad en segundo plano; vacía, la quita. */
        void ponerCiudad(String s);

        /** Milisegundos de actividad desde el último reinicio, sin contar el reposo. */
        long despierto();

        /** Cómo va la búsqueda de una versión nueva; ver {@link Actualizador#json}. */
        JSONObject actualizacion() throws JSONException;

        void buscarVersion();

        void avisarVersion(boolean si);

        /** Uno de {@link Version#CANALES}, por su lugar. Falso si se está bajando una versión. */
        boolean canalVersion(int canal);

        /** Baja e instala la versión nueva. Falso si no hay o ya está en eso. */
        boolean actualizar();

        /** Bloquea YouTube un minuto, para ver cómo queda. */
        void probar();

        /** Versión, permisos, conexiones, novedades y créditos, en el idioma de la página. */
        JSONObject ayuda(String idioma) throws JSONException;
    }

    /** Un valor que no vale; el texto es la clave del mensaje en la página. */
    static final class Mal extends Exception {
        Mal(String s) {
            super(s);
        }
    }

    /** Nombre y mayor valor de cada ajuste; el menor es cero. */
    static final Object[][] OPCIONES = {
        {"cronometro", 2},
        {"alEncender", 2},
        {"acceso", 2},
        {"nivelReto", 1},
        {"intro", 1},
        {"tema", 2},
        {"colorTv", Colores.NOMBRES.length - 1},
        {"claroDesde", 1439},
        {"oscuroDesde", 1439},
        {"reposo", 10},
        {"modoCanales", 2},
        {"ingreso", 1},
        {"modoHijos", 1},
        {"ninoSolo", 1},
        {"datosTv", 1},
        {"colegio", 1},
        {"unidad", 1},
        {"horaDe", 2},
        {"formatoHora", 1},
        {"padreCada", 120},
        {"enEspera", 1}
    };

    /** Cada cuántos minutos se le puede preguntar al padre. */
    static final int[] CADA = {0, 30, 60, 120};

    static final int MAX_LIMITE = 1440, MAX_APPS = 200, MAX_REGISTRO = 600, MAX_PERSONAS = 50;
    private final Reglas reglas;
    private final Aparato tv;
    final Historico historico;
    final ArchivoConfig config;

    Ordenes(Reglas reglas, Aparato tv, Historico historico) {
        this.historico = historico;
        this.reglas = reglas;
        this.tv = tv;
        config = new ArchivoConfig(reglas, tv, this);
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
                .put("conHorario", reglas.conHorario())
                .put("completa", tv.completa())
                .put("protegido", tv.protegido())
                .put("capturas", tv.capturas())
                .put("vivo", tv.vivo())
                .put("enUso", tv.enUso())
                .put("color", Colores.NOMBRES[tv.opcion("colorTv")])
                .put("mandaTodo", tv.mandaTodo())
                .put("depurable", Edicion.DEPURACION)
                .put("app", tv.esApp(app) ? app : "")
                .put("nombre", tv.esApp(app) ? tv.nombre(app) : "")
                .put("titulo", c[0])
                .put("canal", c[1])
                .put("foto", c[2])
                .put("bloqueo", Reglas.MOTIVOS[tipo])
                .put("candado", reglas.conCandado())
                .put("doce", tv.opcion("formatoHora") == 1)
                .put("abre", reglas.abre(t, tipo, tipo == Reglas.APP ? app : null))
                .put("queda", tiempo(tipo == Reglas.LIBRE ? reglas.queda(t, app, yt) : 0))
                .put("usadoTv", reglas.usadoTv)
                .put("vistoTv", reglas.vistoTv())
                .put("limiteTv", reglas.tv[reglas.hoy(t)])
                .put("extraTv", Math.max(0, reglas.bonoTv))
                .put("unaMas", reglas.unaMas)
                .put("suspendida", reglas.suspendida(t) ? reglas.suspendido : 0)
                .put("suspension", tv.suspension())
                .put("quien", tv.quien())
                .put("elige", tv.elige())
                .put("bienvenida", tv.bienvenida())
                .put("despierto", tv.despierto())
                .put("actualizacion", tv.actualizacion())
                .put("apps", apps);
    }

    private JSONObject hora() throws JSONException {
        JSONArray l = new JSONArray();
        long t = tv.ahora();
        for (String id : Zonas.LISTA) l.put(new JSONArray().put(id).put(Zonas.nombre(id, t)));
        String z = tv.zonaElegida();
        return new JSONObject()
                .put("estado", tv.estadoHora())
                .put("servidor", tv.servidorHora())
                .put("publico", Ntp.PUBLICOS[0])
                .put("zona", z)
                .put("nombreZona", z.length() == 0 ? "" : Zonas.nombre(z, t))
                .put("ahora", t)
                .put("desfase", reglas.zona)
                .put("zonas", l);
    }

    /** Un dato a la vez: el servidor, la zona o la fecha y la hora, como las ve quien las pone. */
    private void hora(JSONObject o) throws JSONException, Mal {
        if (o.has("servidor")) {
            String s = o.getString("servidor").trim();
            if (s.length() > 0 && !Ntp.valido(s)) throw new Mal("servidor_hora");
            tv.ponerServidorHora(s);
        } else if (o.has("zona")) {
            String z = o.getString("zona");
            if (z.length() > 0 && !Zonas.valida(z)) throw new Mal("valor");
            tv.ponerZona(z);
        } else {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.ROOT);
            String z = tv.zonaElegida();
            f.setTimeZone(z.length() > 0 ? TimeZone.getTimeZone(z) : tv.zona());
            f.setLenient(false);
            Date d = f.parse(o.getString("manual"), new ParsePosition(0));
            if (d == null || d.getTime() < Ntp.MINIMA) throw new Mal("valor");
            tv.ponerHora(d.getTime());
        }
    }

    JSONObject ajustes() throws JSONException {
        JSONArray apps = new JSONArray();
        for (String p : new TreeSet<String>(tv.instaladas())) {
            int[] l = reglas.limites.get(p);
            apps.put(
                    new JSONObject()
                            .put("app", p)
                            .put("nombre", tv.nombre(p))
                            .put(
                                    "permitida",
                                    reglas.permitidas == null || reglas.permitidas.contains(p))
                            .put("comoYoutube", !reglas.clave(p).equals(p))
                            .put("limite", l == null ? JSONObject.NULL : lista(l)));
        }
        return new JSONObject()
                .put("tv", lista(reglas.tv))
                .put("ciclo", reglas.ciclo)
                .put("sesion", reglas.motor.limite / Reglas.MIN)
                .put("descanso", reglas.motor.bloqueo / Reglas.MIN)
                .put("desde", lista(reglas.desde))
                .put("cierra", lista(reglas.cierra))
                .put("completa", tv.completa())
                .put("sinShorts", tv.sinShorts())
                .put("capturas", tv.capturas())
                .put("puedeCapturas", tv.puedeCapturas())
                .put("vivo", !tv.vivo().equals("no"))
                .put("suspension", tv.suspension())
                .put("nombre", tv.nombreTv())
                .put("perfil", reglas.perfil())
                .put("perfiles", perfiles())
                .put("juntas", reglas.juntas)
                .put("idioma", tv.idiomaApp())
                .put("opciones", opciones())
                .put("canales", canales())
                .put("hijos", hijos())
                .put("colores", lista(Ingreso.COLORES))
                .put("hora", hora())
                .put("ciudad", tv.ciudad())
                .put("clima", tv.clima())
                .put("soloPermitidas", reglas.permitidas != null)
                .put("apps", apps);
    }

    private static JSONArray perfiles() {
        JSONArray r = new JSONArray();
        for (int[] k : Reglas.PERFILES) r.put(lista(k));
        return r;
    }

    private JSONObject opciones() throws JSONException {
        JSONObject r = new JSONObject();
        for (Object[] x : OPCIONES) r.put((String) x[0], tv.opcion((String) x[0]));
        return r;
    }

    private JSONArray hijos() throws JSONException {
        JSONArray r = new JSONArray();
        for (Ingreso.Hijo h : tv.hijos()) {
            r.put(
                    new JSONObject()
                            .put("nombre", h.nombre)
                            .put("quien", h.quien)
                            .put("color", h.color));
        }
        return r;
    }

    private JSONArray canales() throws JSONException {
        Collection<String> marcados = tv.canalesMarcados();
        TreeSet<String> todos = new TreeSet<String>(tv.canalesVistos());
        todos.addAll(marcados);
        JSONArray r = new JSONArray();
        for (String c : todos) {
            r.put(new JSONObject().put("canal", c).put("marcado", marcados.contains(c)));
        }
        return r;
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
            } else if (que.equals("abrirTvTimer")) {
                tv.abrirTvTimer();
            } else if (que.equals("candado")) {
                if (!tv.protegido()) throw new Mal("sin_permisos");
                tv.candado(entero(o, "min", 0, 720));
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
            } else if (que.equals("suspender")) {
                boolean si = o.getBoolean("activo");
                if (si && !tv.protegido()) throw new Mal("sin_permisos");
                tv.suspender(si);
            } else if (que.equals("ponerEnCero")) {
                tv.ponerEnCero();
            } else if (que.equals("perfil")) {
                reglas.aplicarPerfil(entero(o, "cual", 0, Reglas.PERFILES.length - 1));
                tv.guardarConfig();
            } else if (que.equals("sesionCero")) {
                reglas.motor.liberar();
                tv.guardarEstado();
            } else if (que.equals("probar")) {
                if (!tv.protegido()) throw new Mal("sin_permisos");
                if (!reglas.ciclo) throw new Mal("sin_ciclo");
                tv.probar();
            } else if (que.equals("canal")) {
                marcar(o.getString("canal"), o.getBoolean("marcado"));
            } else if (que.equals("opcion")) {
                opcion(o);
            } else if (que.equals("hijo")) {
                int cual = entero(o, "cual", 0, Ingreso.MAX_HIJOS - 1);
                // Se cambia uno que existe o se agrega el siguiente, sin dejar huecos.
                if (cual > tv.hijos().size()) throw new Mal("valor");
                tv.ponerHijo(
                        cual,
                        new Ingreso.Hijo(
                                o.getString("nombre"),
                                entero(o, "quien", Ingreso.GATO, Ingreso.OSITA),
                                entero(o, "color", 0, Ingreso.COLORES.length - 1)));
            } else if (que.equals("quitarHijo")) {
                tv.quitarHijo(entero(o, "cual", 0, tv.hijos().size() - 1));
            } else if (que.equals("permitir")) {
                String app = o.getString("app");
                if (!tv.instaladas().contains(app)) throw new Mal("valor");
                tv.permitir(app, o.getBoolean("si"));
            } else if (que.equals("permitirTodas")) {
                tv.permitirTodas(o.optBoolean("si", true));
            } else if (que.equals("hora")) {
                hora(o);
            } else if (que.equals("ciudad")) {
                String s = o.getString("nombre");
                if (s.length() > Pronostico.MAX_CIUDAD) throw new Mal("valor");
                tv.ponerCiudad(s);
            } else if (que.equals("buscarVersion")) {
                tv.buscarVersion();
            } else if (que.equals("avisarVersion")) {
                tv.avisarVersion(o.getBoolean("activo"));
            } else if (que.equals("canalVersion")) {
                int c = Arrays.asList(Version.CANALES).indexOf(o.getString("canal"));
                if (c < 0) throw new Mal("valor");
                if (!tv.canalVersion(c)) throw new Mal("bajando");
            } else if (que.equals("actualizar")) {
                if (!tv.actualizar()) throw new Mal("sin_version");
            } else if (que.equals("borrarRegistro")) {
                Registro.borrar();
            } else if (que.equals("borrarHistorial")) {
                tv.borrarHistorial();
            } else {
                throw new Mal("orden");
            }
        } catch (JSONException e) {
            throw new Mal("orden");
        }
    }

    private void marcar(String canal, boolean si) throws Mal {
        if (!tv.completa()) throw new Mal("completa");
        // Solo los que ya salieron en este TV: así nadie llena la lista desde fuera.
        if (!tv.canalesVistos().contains(canal) && !tv.canalesMarcados().contains(canal)) {
            throw new Mal("valor");
        }
        tv.marcarCanal(canal, si);
    }

    private void opcion(JSONObject o) throws JSONException, Mal {
        String k = o.getString("cual");
        for (Object[] x : OPCIONES) {
            if (!x[0].equals(k)) continue;
            int v = entero(o, "valor", 0, (Integer) x[1]);
            if (k.equals("reposo") && Arrays.binarySearch(Equipo.REPOSO, v) < 0) {
                throw new Mal("valor");
            }
            if (k.equals("padreCada") && Arrays.binarySearch(CADA, v) < 0) throw new Mal("valor");
            if (k.equals("modoCanales") && !tv.completa()) throw new Mal("completa");
            tv.ponerOpcion(k, v);
            return;
        }
        throw new Mal("orden");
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

    void ajustar(JSONObject o) throws JSONException, Mal {
        // Primero se revisa todo; después se cambia.
        int[] tvN = o.has("tv") ? dias(o.getJSONArray("tv"), 7, -1, MAX_LIMITE) : null,
                desde = o.has("desde") ? dias(o.getJSONArray("desde"), 7, 0, 1439) : reglas.desde,
                cierra =
                        o.has("cierra")
                                ? dias(o.getJSONArray("cierra"), 7, 1, Reglas.TODO)
                                : reglas.cierra;
        int sesion = o.has("sesion") ? entero(o, "sesion", 1, 480) : 0,
                descanso = o.has("descanso") ? entero(o, "descanso", 1, 1440) : 0;
        int suspension = o.has("suspension") ? entero(o, "suspension", 5, 720) : 0;
        boolean juntas = o.has("juntas") ? o.getBoolean("juntas") : reglas.juntas;
        String idioma = o.has("idioma") ? o.getString("idioma") : null;
        if (idioma != null && !idioma.matches("(es|en|pt)?")) throw new Mal("valor");
        String nombre = o.has("nombre") ? o.getString("nombre") : null,
                usuario = o.has("usuario") ? o.getString("usuario") : null;
        for (int i = 0; i < 7; i++) if (cierra[i] <= desde[i]) throw new Mal("horas");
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
        System.arraycopy(desde, 0, reglas.desde, 0, 7);
        System.arraycopy(cierra, 0, reglas.cierra, 0, 7);
        reglas.ciclo = ciclo;
        reglas.juntas = juntas;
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
        if (idioma != null) tv.ponerIdioma(idioma);
        if (shorts != null) tv.ponerShorts(shorts);
        if (capturas != null) tv.ponerCapturas(capturas);
    }

    JSONObject ayuda(String idioma) throws JSONException {
        return tv.ayuda(idioma);
    }

    /** Lo último que anotó la app, de lo más nuevo a lo más viejo. */
    static JSONObject registro() throws JSONException {
        return new JSONObject().put("lineas", new JSONArray(Registro.leer(MAX_REGISTRO)));
    }

    /** Hasta la 3.30 se anotaba también la pantalla de inicio: se deja fuera al leer. */
    private List<Historial.Tramo> tramos(Historial h, long d) {
        List<Historial.Tramo> r = new ArrayList<Historial.Tramo>();
        for (Historial.Tramo x : h.dia(d)) {
            if (x.tipo != Historial.USO || tv.esApp(x.app)) r.add(x);
        }
        return r;
    }

    /** Quién es quién en el historial: su nombre y su color. */
    private JSONArray personas() throws JSONException {
        JSONArray r = new JSONArray();
        int ahora = tv.hijos().size();
        for (Map.Entry<String, Ingreso.Hijo> e : tv.personas().todas(tv.hijos()).entrySet()) {
            Ingreso.Hijo x = e.getValue();
            r.put(
                    new JSONObject()
                            .put("id", e.getKey())
                            .put("nombre", x.nombre)
                            .put("quien", x.quien)
                            .put("color", x.color)
                            .put(
                                    "tinte",
                                    String.format(
                                            Locale.ROOT,
                                            "#%06x",
                                            Ingreso.COLORES[x.color] & 0xFFFFFF))
                            .put("ahora", ahora-- > 0));
        }
        return r;
    }

    /** Tramos de un día, para la línea de tiempo. quien: solo el resumen de uno; null, todos. */
    JSONObject dia(Historial h, long d, String quien) throws JSONException {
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
            if (x.quien.length() > 0) o.put("quien", x.quien);
            if (!x.fotos.isEmpty()) o.put("fotos", new JSONArray(x.fotos));
            r.put(o);
            if (x.tipo == Historial.USO && !nombres.has(x.app)) {
                nombres.put(x.app, nombre(x.app));
            }
        }
        JSONObject o =
                new JSONObject()
                        .put("dia", d)
                        .put("tramos", r)
                        .put("nombres", nombres)
                        .put("personas", personas());
        // Sin detalle, porque es de hace más de un mes, queda su resumen.
        Historico.Dia x = r.length() > 0 ? null : historico.dia(d);
        if (x != null && conDatos(x)) {
            JSONArray hay = new JSONArray(x.hijos.keySet());
            if (conDatos(x.de(Personas.NADIE))) hay.put(Personas.NADIE);
            o.put("hay", hay);
            if (quien != null) x = x.de(quien);
            JSONArray horas = new JSONArray();
            for (long y : x.horas) horas.put(y);
            for (String p : x.apps.keySet()) nombres.put(p, nombre(p));
            o.put(
                    "resumen",
                    new JSONObject()
                            .put("apps", new JSONObject(x.apps))
                            .put("horas", horas)
                            .put("bloqueos", x.bloqueos));
        }
        return o;
    }

    private static boolean conDatos(Historico.Dia x) {
        return !x.apps.isEmpty() || x.bloqueos > 0;
    }

    /** Los días con información y cuánto se vio en cada uno, para el calendario. */
    JSONObject calendario(Historial h, long hoy, long zona) throws JSONException {
        JSONObject dias = new JSONObject();
        long desde = hoy - Historial.DIAS + 1;
        for (long d : historico.cuales()) {
            Historico.Dia x = historico.dia(d);
            if (d < desde && x != null && conDatos(x)) dias.put(String.valueOf(d), x.total());
        }
        for (long d = desde; d <= hoy; d++) {
            Historico.Dia x = resumen(h, d, zona);
            if (conDatos(x)) dias.put(String.valueOf(d), x.total());
        }
        return new JSONObject().put("dias", dias);
    }

    /** El resumen de un día: del detalle si lo hay; si no, del histórico. */
    private Historico.Dia resumen(Historial h, long d, long zona) {
        List<Historial.Tramo> l = tramos(h, d);
        if (l.isEmpty()) {
            Historico.Dia x = historico.dia(d);
            return x == null ? new Historico.Dia() : x;
        }
        Historico.Dia r = resumir(l, zona);
        Map<String, List<Historial.Tramo>> de = new HashMap<String, List<Historial.Tramo>>();
        for (Historial.Tramo x : l) {
            if (x.quien.isEmpty()) continue;
            if (!de.containsKey(x.quien)) de.put(x.quien, new ArrayList<Historial.Tramo>());
            de.get(x.quien).add(x);
        }
        for (Map.Entry<String, List<Historial.Tramo>> e : de.entrySet()) {
            r.hijos.put(e.getKey(), resumir(e.getValue(), zona));
        }
        return r;
    }

    private static Historico.Dia resumir(List<Historial.Tramo> l, long zona) {
        Historico.Dia r = new Historico.Dia();
        r.apps.putAll(Historial.porApp(l));
        Historial.porHora(l, zona, r.horas);
        for (Historial.Tramo x : l) if (x.tipo == Historial.BLOQUEO) r.bloqueos++;
        return r;
    }

    /** Pasa al histórico los días ya terminados que faltan. Lee archivos: fuera de la pantalla. */
    void archivar(Historial h, long hoy, long zona) {
        boolean hay = false;
        for (long d = hoy - Historial.DIAS + 1; d < hoy; d++) {
            if (historico.dia(d) == null && !h.dia(d).isEmpty()) {
                archivar(h, d, zona, historico);
                hay = true;
            }
        }
        if (hay) historico.guardar(hoy);
    }

    private void archivar(Historial h, long d, long zona, Historico donde) {
        Historico.Dia x = resumen(h, d, zona);
        for (String p : x.apps.keySet()) {
            // Sin instalar, el TV solo sabe el nombre del paquete: no reemplaza uno mejor.
            String n = tv.nombre(p);
            if (!n.equals(p) || donde.nombre(p) == null) donde.llamar(p, n);
        }
        donde.poner(d, x);
    }

    private String nombre(String app) {
        String n = tv.nombre(app), g = n.equals(app) ? historico.nombre(app) : null;
        return g == null ? n : g;
    }

    /**
     * Tiempo por día, por app y por hora de los días que terminan en "fin". quien: solo lo de uno;
     * null, lo de todos. "porQuien" compara a todos en cualquier caso.
     */
    JSONObject estadisticas(Historial h, long fin, int cuantos, long zona, String quien)
            throws JSONException {
        Map<String, Historico.Dia> por = new HashMap<String, Historico.Dia>();
        JSONArray dias = new JSONArray();
        JSONObject nombres = new JSONObject(), motivos = new JSONObject();
        Map<String, Long> videos = new HashMap<String, Long>(),
                canales = new HashMap<String, Long>();
        long[] horas = new long[24];
        for (long d = fin - cuantos + 1; d <= fin; d++) {
            Historico.Dia x = resumen(h, d, zona);
            for (Map.Entry<String, Historico.Dia> e : x.hijos.entrySet()) {
                acumular(por, e.getKey(), e.getValue());
            }
            acumular(por, Personas.NADIE, x.de(Personas.NADIE));
            for (String p : x.apps.keySet()) {
                if (!nombres.has(p)) nombres.put(p, nombre(p));
            }
            if (quien != null) x = x.de(quien);
            for (int i = 0; i < 24; i++) horas[i] += x.horas[i];
            dias.put(
                    new JSONObject()
                            .put("dia", d)
                            .put("semana", Reglas.semana(d))
                            .put("apps", new JSONObject(x.apps))
                            .put("bloqueos", x.bloqueos));
            for (Historial.Tramo y : tramos(h, d)) {
                String de = y.quien.isEmpty() ? Personas.NADIE : y.quien;
                if (quien != null && !quien.equals(de)) continue;
                if (y.tipo == Historial.BLOQUEO) motivos.put(y.app, motivos.optInt(y.app) + 1);
                if (y.titulo.length() > 0) sumar(videos, y.titulo, y.dura());
                if (y.canal.length() > 0) sumar(canales, y.canal, y.dura());
            }
        }
        JSONArray hs = new JSONArray();
        for (long x : horas) hs.put(x);
        return new JSONObject()
                .put("dias", dias)
                .put("horas", hs)
                .put("nombres", nombres)
                .put("motivos", motivos)
                .put("personas", personas())
                .put("porQuien", comparar(por))
                .put("videos", mayores(videos))
                .put("canales", mayores(canales));
    }

    private static void acumular(Map<String, Historico.Dia> por, String quien, Historico.Dia x) {
        if (!conDatos(x)) return;
        Historico.Dia r = por.get(quien);
        if (r == null) por.put(quien, r = new Historico.Dia());
        for (Map.Entry<String, Long> e : x.apps.entrySet()) {
            sumar(r.apps, e.getKey(), e.getValue());
        }
        r.bloqueos += x.bloqueos;
    }

    private static JSONObject comparar(Map<String, Historico.Dia> por) throws JSONException {
        JSONObject r = new JSONObject();
        for (Map.Entry<String, Historico.Dia> e : por.entrySet()) {
            Historico.Dia x = e.getValue();
            r.put(
                    e.getKey(),
                    new JSONObject()
                            .put("ms", x.total())
                            .put("bloqueos", x.bloqueos)
                            .put("apps", mayores(x.apps)));
        }
        return r;
    }

    private static void sumar(Map<String, Long> m, String k, long ms) {
        m.put(k, Reglas.de(m, k) + ms);
    }

    /** Los ocho con más tiempo: [nombre, milisegundos]. */
    private static JSONArray mayores(Map<String, Long> m) {
        List<Map.Entry<String, Long>> l = new ArrayList<Map.Entry<String, Long>>(m.entrySet());
        Collections.sort(
                l,
                new Comparator<Map.Entry<String, Long>>() {
                    @Override
                    public int compare(Map.Entry<String, Long> a, Map.Entry<String, Long> b) {
                        return b.getValue().compareTo(a.getValue());
                    }
                });
        JSONArray r = new JSONArray();
        for (int i = 0; i < l.size() && i < 8; i++) {
            r.put(new JSONArray().put(l.get(i).getKey()).put(l.get(i).getValue()));
        }
        return r;
    }

    // ---- Exportar e importar ----

    static final String FORMATO = "tvtimer-historial";
    static final int VERSION_ARCHIVO = 1, MAX_HONDO = 8;

    /** Todo el historial en un archivo, sin las capturas. */
    JSONObject exportar(Historial h, long hoy, long zona) throws JSONException {
        TreeSet<Long> cuales = new TreeSet<Long>(historico.cuales());
        for (long d = hoy - Historial.DIAS + 1; d <= hoy; d++) cuales.add(d);
        JSONArray dias = new JSONArray();
        JSONObject nombres = new JSONObject();
        for (long d : cuales) {
            Historico.Dia x = resumen(h, d, zona);
            if (!conDatos(x)) continue;
            JSONArray horas = new JSONArray(), tr = new JSONArray();
            for (long y : x.horas) horas.put(y);
            for (String p : x.apps.keySet()) nombres.put(p, nombre(p));
            for (Historial.Tramo y : tramos(h, d)) {
                tr.put(
                        new JSONArray()
                                .put(y.desde)
                                .put(y.hasta)
                                .put(String.valueOf(y.tipo))
                                .put(y.app)
                                .put(y.titulo)
                                .put(y.canal)
                                .put(y.quien));
            }
            JSONObject o =
                    new JSONObject()
                            .put("dia", d)
                            .put("apps", new JSONObject(x.apps))
                            .put("horas", horas)
                            .put("bloqueos", x.bloqueos);
            if (!x.hijos.isEmpty()) {
                JSONObject de = new JSONObject();
                for (Map.Entry<String, Historico.Dia> e : x.hijos.entrySet()) {
                    Historico.Dia y = e.getValue();
                    JSONArray hs = new JSONArray();
                    for (long z : y.horas) hs.put(z);
                    de.put(
                            e.getKey(),
                            new JSONObject()
                                    .put("apps", new JSONObject(y.apps))
                                    .put("horas", hs)
                                    .put("bloqueos", y.bloqueos));
                }
                o.put("hijos", de);
            }
            if (tr.length() > 0) o.put("tramos", tr);
            dias.put(o);
        }
        return new JSONObject()
                .put("formato", FORMATO)
                .put("version", VERSION_ARCHIVO)
                .put("tv", tv.nombreTv())
                .put("creado", tv.ahora())
                .put("personas", personas())
                .put("nombres", nombres)
                .put("dias", dias);
    }

    /** "tv-sala-2026-12-28", para nombrar lo que se descarga. */
    String archivo() {
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return NombreRed.enRed(tv.nombreTv()) + "-" + f.format(new Date(tv.ahora() + reglas.zona));
    }

    /** Un día del archivo, ya revisado. */
    private static final class Entrante {
        long dia;
        final Historico.Dia resumen = new Historico.Dia();
        final List<Historial.Tramo> tramos = new ArrayList<Historial.Tramo>();
    }

    /**
     * Suma un archivo exportado al historial. Primero lo revisa entero: si algo no vale, no cambia
     * nada. Un día que ya estaba no se duplica: del detalle se agrega lo que falta y, si solo hay
     * resumen, queda el que tenga más tiempo.
     */
    JSONObject importar(String cuerpo, Historial h, long hoy, long zona) throws Mal {
        List<Entrante> l = new ArrayList<Entrante>();
        Map<String, String> nombres = new HashMap<String, String>();
        Map<String, Ingreso.Hijo> ajenas = new HashMap<String, Ingreso.Hijo>();
        try {
            if (hondo(cuerpo) > MAX_HONDO) throw new Mal("archivo");
            JSONObject o = new JSONObject(cuerpo);
            if (!FORMATO.equals(o.getString("formato"))) throw new Mal("archivo");
            if (o.getInt("version") > VERSION_ARCHIVO) throw new Mal("archivo_nuevo");
            JSONObject ns = o.getJSONObject("nombres");
            for (Iterator<String> i = ns.keys(); i.hasNext(); ) {
                String p = i.next();
                nombres.put(paquete(p), NombreRed.limpiar(ns.getString(p), p));
            }
            quienes(o.optJSONArray("personas"), ajenas);
            JSONArray dias = o.getJSONArray("dias");
            if (dias.length() > Historico.DIAS + 1) throw new Mal("archivo");
            for (int i = 0; i < dias.length(); i++) {
                Entrante e = revisar(dias.getJSONObject(i), ajenas);
                // Lo de un reloj adelantado, o de hace más de tres años, no se guarda.
                if (e.dia <= hoy && e.dia > hoy - Historico.DIAS) l.add(e);
            }
        } catch (JSONException e) {
            throw new Mal("archivo");
        }
        for (Map.Entry<String, Ingreso.Hijo> e : ajenas.entrySet()) {
            if (Personas.esId(e.getKey())) tv.personas().recordar(e.getKey(), e.getValue());
        }
        tv.guardarPersonas();
        int nuevos = 0, completados = 0;
        for (Entrante e : l) {
            Historico.Dia antes = resumen(h, e.dia, zona);
            boolean habia = antes.total() > 0 || antes.bloqueos > 0, cambia;
            if (e.dia > hoy - Historial.DIAS && !e.tramos.isEmpty()) {
                cambia = h.unir(e.dia, e.tramos) > 0;
                if (cambia && e.dia < hoy) archivar(h, e.dia, zona, historico);
            } else {
                cambia = e.resumen.total() > antes.total() && tramos(h, e.dia).isEmpty();
                if (cambia) historico.poner(e.dia, e.resumen);
            }
            if (cambia && habia) completados++;
            if (cambia && !habia) nuevos++;
        }
        for (Map.Entry<String, String> e : nombres.entrySet()) {
            if (tv.nombre(e.getKey()).equals(e.getKey())) {
                historico.llamar(e.getKey(), e.getValue());
            }
        }
        historico.guardar(hoy);
        try {
            return new JSONObject()
                    .put("nuevos", nuevos)
                    .put("completados", completados)
                    .put("iguales", l.size() - nuevos - completados);
        } catch (JSONException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Las personas de un historial exportado, por el id que tenían allí. */
    private static void quienes(JSONArray l, Map<String, Ingreso.Hijo> r)
            throws JSONException, Mal {
        if (l == null) return;
        if (l.length() > MAX_PERSONAS) throw new Mal("archivo");
        for (int i = 0; i < l.length(); i++) {
            JSONObject x = l.getJSONObject(i);
            r.put(
                    x.getString("id"),
                    new Ingreso.Hijo(
                            Ingreso.limpiar(x.getString("nombre"), "?"),
                            x.optInt("quien"),
                            x.optInt("color")));
        }
    }

    /**
     * De quién es un rato que llega en un archivo. Si aquí hay alguien con ese nombre, es suyo; si
     * no, conserva el id que traía. Los archivos de antes de la 3.50 traen el nombre.
     */
    private String deQuien(String q, Map<String, Ingreso.Hijo> ajenas) {
        if (q.equals(Ingreso.PADRE)) return q;
        Ingreso.Hijo h = ajenas.get(q);
        String nombre = h != null ? h.nombre : Personas.esId(q) ? "" : Ingreso.limpiar(q, "");
        String id = tv.personas().id(nombre);
        return id.equals(nombre) && Personas.esId(q) ? q : id;
    }

    private static void contar(JSONObject o, Historico.Dia r) throws JSONException, Mal {
        r.bloqueos = (int) entre(o.get("bloqueos"), 0, Historial.TOPE_TRAMOS);
        JSONObject apps = o.getJSONObject("apps");
        for (Iterator<String> i = apps.keys(); i.hasNext(); ) {
            String p = i.next();
            r.apps.put(paquete(p), entre(apps.get(p), 0, Reglas.DIA));
        }
        if (r.total() > Reglas.DIA + Reglas.HORA) throw new Mal("archivo");
        JSONArray horas = o.getJSONArray("horas");
        if (horas.length() != 24) throw new Mal("archivo");
        for (int i = 0; i < 24; i++) r.horas[i] = entre(horas.get(i), 0, Reglas.DIA);
    }

    private Entrante revisar(JSONObject o, Map<String, Ingreso.Hijo> ajenas)
            throws JSONException, Mal {
        Entrante e = new Entrante();
        e.dia = entre(o.get("dia"), 0, 100000);
        contar(o, e.resumen);
        JSONObject de = o.optJSONObject("hijos");
        if (de != null) {
            if (de.length() > MAX_PERSONAS) throw new Mal("archivo");
            for (Iterator<String> i = de.keys(); i.hasNext(); ) {
                String q = i.next(), id = deQuien(q, ajenas);
                if (id.isEmpty()) continue;
                Historico.Dia x = new Historico.Dia();
                contar(de.getJSONObject(q), x);
                e.resumen.hijos.put(id, x);
            }
        }
        JSONArray t = o.optJSONArray("tramos");
        if (t == null) return e;
        if (t.length() > Historial.TOPE_TRAMOS) throw new Mal("archivo");
        // Antes de la 3.50 el día iba de 4:00 a 4:00, y la zona mueve hasta 14 horas.
        long ini = (e.dia - 1) * Reglas.DIA, fin = (e.dia + 3) * Reglas.DIA, ultimo = ini;
        for (int i = 0; i < t.length(); i++) {
            JSONArray x = t.getJSONArray(i);
            Historial.Tramo y = new Historial.Tramo();
            y.desde = entre(x.get(0), ini, fin);
            y.hasta = entre(x.get(1), y.desde, fin);
            // Si el reloj retrocedió, dos ratos se cruzan: contar ambos sumaría de más.
            if (y.desde < ultimo) continue;
            ultimo = y.hasta;
            String tipo = x.getString(2);
            if (!tipo.equals("u") && !tipo.equals("b")) throw new Mal("archivo");
            y.tipo = tipo.charAt(0);
            y.app = paquete(x.getString(3));
            y.titulo = x.getString(4);
            y.canal = x.getString(5);
            // Los archivos de antes de la 3.40 no lo traen, y las versiones viejas lo ignoran.
            y.quien = deQuien(x.optString(6, ""), ajenas);
            e.tramos.add(y);
        }
        return e;
    }

    private static String paquete(String p) throws Mal {
        if (!p.matches("[A-Za-z0-9_.]{1,150}")) throw new Mal("archivo");
        return p;
    }

    private static long entre(Object x, long min, long max) throws Mal {
        if (!(x instanceof Integer || x instanceof Long)) throw new Mal("archivo");
        long n = ((Number) x).longValue();
        if (n < min || n > max) throw new Mal("archivo");
        return n;
    }

    /** Cuántas llaves se abren unas dentro de otras. Demasiadas agotarían la pila al leerlas. */
    static int hondo(String s) {
        int n = 0, max = 0;
        boolean texto = false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (texto && c == '\\') i++;
            else if (c == '"') texto = !texto;
            else if (!texto && (c == '{' || c == '[')) max = Math.max(max, ++n);
            else if (!texto && (c == '}' || c == ']')) n--;
        }
        return max;
    }

    static boolean sinLimite(int[] l) {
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
