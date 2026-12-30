// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;

import javax.imageio.ImageIO;

/**
 * El control web con un TV simulado: el servidor, el acceso, las reglas y el historial son los de
 * la app. Uso: Demo carpeta puerto [vacio]. Imprime el código para crear la contraseña.
 */
final class Demo implements Web.Fuente, Ordenes.Aparato {
    static final String YT = "com.google.android.youtube.tv";
    static final long ZONA = -5 * Reglas.HORA;
    final Reglas reglas = new Reglas();
    final Historial historial;
    final Ordenes ordenes;
    final Map<String, String> nombres = new LinkedHashMap<String, String>();
    final Map<String, String> guardado = new HashMap<String, String>();
    boolean capturas = true, shorts, enUso = true, completa = true, sinPermisos;
    String vivo = "no", nombreTv = "TV Sala", usuario = Acceso.USUARIO;
    int suspension = 180;
    boolean negro, adb;
    int cuadros;
    String app = YT, ultima = "";
    final long inicio;

    Demo(File carpeta, long ahora) {
        inicio = ahora;
        reglas.zona = ZONA;
        historial = new Historial(carpeta);
        ordenes = new Ordenes(reglas, this, new Historico(new File(carpeta + "-largo.tsv")));
        nombres.put(YT, "YouTube");
        nombres.put("demo.cuentos", "Cuentos en casa");
        nombres.put("demo.dibujos", "Dibujos TV");
        nombres.put("demo.pelis", "Cine familiar");
        nombres.put("demo.musica", "Música");
        nombres.put("demo.juegos", "Juegos de memoria");
        nombres.put("com.android.tv.settings", "Ajustes");
    }

    void llenar() {
        String[] titulos = {
            "Cómo se forman los volcanes", "Canción de los planetas", "Dibujamos un dinosaurio",
            "Animales de la selva peruana", "Experimentos con agua", "Cuento: el zorro y el cóndor"
        };
        String[] canales = {"Ciencia curiosa", "Canta conmigo", "Taller de papel"};
        String[] apps = nombres.keySet().toArray(new String[0]);
        Random z = new Random(7);
        long hoy = reglas.diaDe(inicio);
        for (long d = hoy - 27; d <= hoy; d++) {
            long base = d * Reglas.DIA - ZONA;
            boolean finde = Reglas.semana(d) > 4;
            long libre = 0;
            for (int k = 0; k < (finde ? 6 : 4); k++) {
                long t =
                        base
                                + (finde ? 9 + 2 * k : 15 + k + k / 2) * Reglas.HORA
                                + z.nextInt(20) * Reglas.MIN;
                t = Math.max(t, libre);
                String a = z.nextInt(5) < 2 ? YT : apps[1 + z.nextInt(5)];
                int videos = a.equals(YT) ? 3 : 1;
                for (int i = 0; i < videos; i++) {
                    int n = z.nextInt(6);
                    long fin =
                            t + (a.equals(YT) ? 6 + z.nextInt(9) : 15 + z.nextInt(30)) * Reglas.MIN;
                    if (fin > inicio) break;
                    boolean con = a.equals(YT) || a.equals("demo.pelis");
                    for (long x = t; x <= fin; x += 30000) {
                        // Uno de cada cinco ratos es de alguien que no se identificó.
                        historial.quien =
                                k == 3 ? "" : hijos.get((int) (t / Reglas.HORA % 2)).nombre;
                        historial.anotar(
                                d,
                                x,
                                Historial.USO,
                                a,
                                con ? titulos[n] : null,
                                con ? canales[n % 3] : null);
                        if (con && (x - t) % Reglas.MIN == 0)
                            historial.foto(ultima = String.valueOf(x / 1000));
                        if (d == hoy) {
                            reglas.usado.put(a, Reglas.de(reglas.usado, a) + 30000);
                            reglas.usadoTv += 30000;
                        }
                    }
                    t = fin + 1000;
                }
                if (a.equals(YT) && t < inicio - Reglas.HORA) {
                    for (long x = t; x < t + 10 * Reglas.MIN; x += 30000)
                        historial.anotar(d, x, Historial.BLOQUEO, "ciclo", null, null);
                }
                libre = t + 11 * Reglas.MIN;
            }
        }
        historial.quien = quien;
        historial.anotar(hoy, inicio, Historial.USO, YT, titulos[3], canales[0]);
        historial.foto(ultima = String.valueOf(inicio / 1000));
        reglas.dia = hoy;
        reglas.tv = new int[] {120, 120, 120, 120, 120, 180, 180};
        reglas.ponerNoches(
                new int[] {20 * 60 + 30, 21 * 60 + 30, 22 * 60, 20 * 60 + 30},
                new int[] {420, 480, 480, 420});
        reglas.limites.put(YT, new int[] {60, 60, 60, 60, 60, 90, 90});
        reglas.limites.put("com.android.tv.settings", new int[7]);
        reglas.motor.usado = 12 * Reglas.MIN;
    }

    public static void main(String[] a) throws Exception {
        File c = new File(a[0]);
        // Un martes a las 17:40 en Lima.
        final long fijo = 1798497600000L + 22 * Reglas.HORA + 40 * Reglas.MIN;
        Registro.abrir(c.getAbsoluteFile().getParentFile());
        Registro.nota("la app arranca");
        Registro.nota("control web en el puerto " + Web.PUERTO);
        Registro.problema("nombre en la red: sin respuesta");
        final Demo d = new Demo(c, a.length > 3 ? fijo : System.currentTimeMillis());
        if (!(a.length > 2 && a[2].equals("vacio"))) d.llenar();
        Acceso.Almacen almacen =
                new Acceso.Almacen() {
                    public String leer(String k) {
                        return d.guardado.get(k);
                    }

                    public void escribir(String k, String v) {
                        d.guardado.put(k, v);
                    }
                };
        Acceso x = new Acceso(almacen);
        Seguro seguro = new Seguro(almacen);
        Web w = new Web(Integer.parseInt(a[1]), x, d);
        System.out.println(w.puerto() + " " + x.nuevoCodigo(d.reloj()));
        System.out.flush();
        // Órdenes de la prueba: código nuevo, o cambiar el TV simulado.
        java.util.Scanner s = new java.util.Scanner(System.in);
        while (s.hasNextLine()) {
            String l = s.nextLine();
            if (l.equals("codigo")) System.out.println(x.nuevoCodigo(d.reloj()));
            if (l.equals("olvido")) {
                x.reiniciar();
                d.usuario = Acceso.USUARIO;
                System.out.println(x.nuevoCodigo(d.reloj()));
            }
            if (l.equals("directa")) d.completa = d.capturas = false;
            if (l.equals("encendido")) d.enUso = true;
            if (l.equals("apagado")) d.enUso = false;
            if (l.equals("aceptar")) d.vivo = "si";
            if (l.equals("adb")) d.adb = true;
            if (l.equals("negro")) d.negro = true;
            if (l.equals("ciclo")) d.reglas.motor.bloquear(83 * Reglas.MIN);
            if (l.startsWith("version ")) d.version = l.substring(8);
            if (l.equals("libre")) d.reglas.motor.liberar();
            if (l.equals("robada")) {
                System.out.println(d.guardado.get("httpsRaizClave"));
                System.out.flush();
                continue;
            }
            if (l.startsWith("https")) {
                // "https" lo activa; "https IP" es como si el router cambiara la dirección.
                String ip = l.length() > 5 ? l.substring(6) : "127.0.0.1";
                w.soltarSeguro();
                w.asegurar(
                        seguro.abrir(Seguro.PUERTO, d.nombreRed(), ip, d.reloj()), seguro.raiz());
                System.out.println(seguro.huella().replaceAll("\\s", ""));
                System.out.flush();
                continue;
            }
            if (l.equals("pin")) System.out.println("pin" + d.pin);
            if (!l.equals("codigo") && !l.equals("olvido") && !l.equals("pin")) {
                System.out.println("ok");
            }
            System.out.flush();
        }
        w.cerrar();
    }

    public InputStream abrir(String n) throws IOException {
        return new FileInputStream(n.endsWith(".ttf") ? "assets/" + n : "assets/web/" + n);
    }

    public synchronized Web.Respuesta atender(boolean escribe, String ruta, String q, String cuerpo)
            throws Exception {
        return Mandos.atender(
                escribe,
                ruta,
                q,
                cuerpo,
                ordenes,
                historial,
                reglas,
                new Mandos.Imagenes() {
                    public byte[] captura(String id) throws IOException {
                        return escena(Long.parseLong(id));
                    }

                    public byte[] icono(String p) throws IOException {
                        return dibujo(p);
                    }

                    public Web.Respuesta reiniciar() {
                        return adb
                                ? Web.Respuesta.json(200, "{}")
                                : Web.Respuesta.error(409, "sin_adb");
                    }

                    public Web.Respuesta apagar() {
                        if (!completa && !adb) return Web.Respuesta.error(409, "sin_adb");
                        enUso = false;
                        return Web.Respuesta.json(200, "{}");
                    }

                    public Web.Respuesta encender() {
                        enUso = true;
                        return Web.Respuesta.json(200, "{}");
                    }

                    public Web.Respuesta tecla(int k) {
                        if (!enUso) return Web.Respuesta.error(409, "tv_apagado");
                        System.err.println("tecla " + k);
                        return Web.Respuesta.json(200, "{}");
                    }

                    public Web.Respuesta pantalla() {
                        if (!vivo.equals("si")) return Web.Respuesta.error(409, "vivo_" + vivo);
                        if (negro) return Web.Respuesta.error(409, "vivo_negro");
                        try {
                            return Mandos.imagen(escena(++cuadros / 3));
                        } catch (IOException e) {
                            return Web.Respuesta.error(503, "vivo_espera");
                        }
                    }
                });
    }

    public long reloj() {
        return System.currentTimeMillis();
    }

    public String idioma() {
        return "es";
    }

    public long ahora() {
        return inicio;
    }

    public String app() {
        return app;
    }

    public String nombre(String p) {
        String n = nombres.get(p);
        return n == null ? p : n;
    }

    public Collection<String> instaladas() {
        return nombres.keySet();
    }

    public boolean esApp(String p) {
        return Equipo.cuenta(p, java.util.Collections.singleton("demo.inicio"), "demo.timer");
    }

    public boolean mandaTodo() {
        return completa || adb;
    }

    public boolean enUso() {
        return enUso;
    }

    public boolean protegido() {
        return !sinPermisos;
    }

    public boolean completa() {
        return completa;
    }

    public boolean capturas() {
        return capturas;
    }

    public String vivo() {
        return vivo;
    }

    public void ponerVivo(boolean x) {
        vivo = !x ? "no" : completa ? "si" : "permiso";
    }

    public void pedirAviso() {
        vivo = "si";
    }

    public boolean puedeCapturas() {
        return completa || vivo.equals("si");
    }

    public boolean sinShorts() {
        return shorts;
    }

    public String version() {
        return "3.49";
    }

    public String[] contenido() {
        return capturas
                ? new String[] {"Animales de la selva peruana", "Ciencia curiosa", ultima}
                : new String[] {"", "", ""};
    }

    public void bloquear() {
        reglas.manual = true;
    }

    public void abrirTvTimer() {}

    public void candado(int min) {
        reglas.ponerCandado(ahora(), min * Reglas.MIN);
    }

    public void conceder(int tipo, long ms) {
        reglas.extra(tipo, app, ms, inicio);
    }

    public void guardarEstado() {}

    public void guardarConfig() {}

    public void ponerShorts(boolean x) {
        shorts = x;
    }

    public void ponerCapturas(boolean x) {
        capturas = x;
    }

    public boolean capturar() {
        return true;
    }

    public void ponerEnCero() {
        reglas.ponerEnCero();
    }

    public void suspender(boolean si) {
        reglas.suspender(inicio, si ? suspension * Reglas.MIN : 0);
    }

    public int suspension() {
        return suspension;
    }

    public void ponerSuspension(int min) {
        suspension = min;
    }

    final Map<String, Integer> opciones = new HashMap<String, Integer>();
    final java.util.Set<String> marcados = new java.util.TreeSet<String>();
    String idiomaApp = "";

    public int opcion(String k) {
        Integer v = opciones.get(k);
        if (v != null) return v;
        String[] n = {
            "cronometro",
            "alEncender",
            "nivelReto",
            "intro",
            "claroDesde",
            "oscuroDesde",
            "ingreso",
            "modoHijos",
            "ninoSolo",
            "padreCada",
            "datosTv",
            "colegio"
        };
        int[] x = {1, 2, 1, 1, 360, 1080, 1, 1, 1, 60, 1, 1};
        for (int i = 0; i < n.length; i++) if (n[i].equals(k)) return x[i];
        return k.equals("reposo") ? 2 : 0;
    }

    public void ponerOpcion(String k, int v) {
        opciones.put(k, v);
    }

    final List<Ingreso.Hijo> hijos =
            new ArrayList<Ingreso.Hijo>(
                    Arrays.asList(
                            new Ingreso.Hijo("Mateo", Ingreso.GATO, 0),
                            new Ingreso.Hijo("Lucía", Ingreso.OSITA, 6)));
    String quien = "Mateo";

    public String quien() {
        return reglas.suspendida(ahora()) ? Ingreso.PADRE : quien;
    }

    public boolean elige() {
        return false;
    }

    public boolean bienvenida() {
        return false;
    }

    public void permitir(String p, boolean si) {
        if (reglas.permitidas == null) {
            reglas.permitidas = new java.util.TreeSet<String>(nombres.keySet());
        }
        if (si) reglas.permitidas.add(p);
        else reglas.permitidas.remove(p);
    }

    public void permitirTodas(boolean si) {
        reglas.permitidas = si ? null : new TreeSet<String>();
    }

    public List<Ingreso.Hijo> hijos() {
        return hijos;
    }

    final Personas personas = new Personas("");

    public Personas personas() {
        return personas;
    }

    public void guardarPersonas() {}

    public void ponerHijo(int i, Ingreso.Hijo h) {
        h.nombre = Ingreso.unico(Ingreso.limpiar(h.nombre, "Niño " + (i + 1)), hijos, i);
        if (i < hijos.size()) {
            personas.cambiar(hijos.get(i).nombre, h);
            hijos.set(i, h);
        } else {
            personas.agregar(h);
            hijos.add(h);
        }
    }

    public void quitarHijo(int i) {
        Ingreso.Hijo h = hijos.remove(i);
        personas.cambiar(h.nombre, h);
    }

    String ciudad = "";

    public String ciudad() {
        return ciudad;
    }

    String servidorHora = "", zonaElegida = "";
    long puesta;

    public String estadoHora() {
        return "time.cloudflare.com, 16:20";
    }

    public String servidorHora() {
        return servidorHora;
    }

    public void ponerServidorHora(String s) {
        servidorHora = s;
    }

    public java.util.TimeZone zona() {
        return java.util.TimeZone.getTimeZone("America/Lima");
    }

    public String zonaElegida() {
        return zonaElegida;
    }

    public void ponerZona(String id) {
        zonaElegida = id;
    }

    public void ponerHora(long t) {
        opciones.put("horaDe", 2);
        puesta = t;
    }

    public String clima() {
        return ciudad.isEmpty()
                ? ""
                : ciudad + "  \u00b7  " + Pronostico.grados(19, opcion("unidad") == 1);
    }

    public void ponerCiudad(String s) {
        ciudad = s.trim();
    }

    /** nada, hay, bajando, confirmar...: lo cambia la prueba. */
    String version = "al_dia";

    boolean avisa = true;

    public org.json.JSONObject actualizacion() throws org.json.JSONException {
        org.json.JSONObject o =
                new org.json.JSONObject()
                        .put("puede", true)
                        .put("completable", !completa)
                        .put("avisa", avisa)
                        .put("estado", version)
                        .put("avance", 45)
                        .put("falla", "")
                        .put("canal", Version.CANALES[canal])
                        .put("quedo", "9.8")
                        .put("activa", true);
        if (version.equals("nada") || version.equals("al_dia")) return o;
        return o.put("version", "9.9")
                .put("bytes", 870000)
                .put(
                        "notas",
                        new org.json.JSONObject()
                                .put("es", "Lo nuevo de prueba.")
                                .put("en", "Test news.")
                                .put("pt", "Novidade de teste."));
    }

    public void buscarVersion() {
        version = version.equals("hay") ? "hay" : "al_dia";
    }

    public void avisarVersion(boolean si) {
        avisa = si;
    }

    int canal;

    public boolean canalVersion(int c) {
        if (version.equals("bajando")) return false;
        canal = c;
        return true;
    }

    public boolean actualizar() {
        if (!version.equals("hay")) return false;
        version = "bajando";
        return true;
    }

    public long despierto() {
        return 3 * Reglas.HORA + 12 * Reglas.MIN;
    }

    public String idiomaApp() {
        return idiomaApp;
    }

    public void ponerIdioma(String s) {
        idiomaApp = s;
    }

    public Collection<String> canalesVistos() {
        return java.util.Arrays.asList(
                "Canta conmigo", "Ciencia curiosa", "Juguetes sin parar", "Taller de papel");
    }

    public Collection<String> canalesMarcados() {
        return marcados;
    }

    public void marcarCanal(String c, boolean si) {
        if (si) marcados.add(c);
        else marcados.remove(c);
    }

    public void probar() {
        reglas.motor.bloquear(Reglas.MIN);
    }

    /** Los textos salen de los mismos archivos que usa la app. */
    public org.json.JSONObject ayuda(String idioma) throws org.json.JSONException {
        org.json.JSONArray p = new org.json.JSONArray(), n = new org.json.JSONArray();
        String[] todos = {"acc", "superponer", "uso", "bateria", "notif", "admin", "depuracion"};
        for (String k : todos) {
            if (!completa && (k.equals("acc") || k.equals("notif") || k.equals("admin"))) continue;
            p.put(
                    new org.json.JSONObject()
                            .put("cual", k)
                            .put("ok", !sinPermisos && !k.equals("admin")));
        }
        try {
            org.w3c.dom.Element e =
                    javax.xml.parsers.DocumentBuilderFactory.newInstance()
                            .newDocumentBuilder()
                            .parse(
                                    "res/values"
                                            + (idioma.equals("en") ? "" : "-" + idioma)
                                            + "/strings.xml")
                            .getDocumentElement();
            org.w3c.dom.NodeList l = e.getElementsByTagName("item");
            for (int i = 0; i < l.getLength(); i++) {
                org.w3c.dom.Element x = (org.w3c.dom.Element) l.item(i).getParentNode();
                if (!x.getAttribute("name").equals("ac_cambios")) continue;
                String[] v = l.item(i).getTextContent().split("\\|", 2);
                n.put(new org.json.JSONArray().put(v[0]).put(v[1]));
            }
            org.json.JSONObject r = new org.json.JSONObject();
            l = e.getElementsByTagName("string");
            for (int i = 0; i < l.getLength(); i++) {
                org.w3c.dom.Element x = (org.w3c.dom.Element) l.item(i);
                String k = x.getAttribute("name"), t = x.getTextContent().replace("\\n", "\n");
                if (k.equals("lema")) r.put("lema", t);
                if (k.equals("ac_nota")) r.put("nota", t);
                if (k.equals("ac_dev_d")) r.put("autor", t);
                if (k.equals("ac_tec_d")) r.put("tecnologias", t);
                if (k.equals("ac_lic_d")) r.put("licencia", t);
            }
            return r.put("version", version())
                    .put("completa", completa)
                    .put("protegido", !sinPermisos)
                    .put("dispositivo", dispositivo(e))
                    .put("inicio", 1)
                    .put("permisos", p)
                    .put(
                            "panel",
                            new org.json.JSONObject().put("activo", false).put("direccion", ""))
                    .put("medicion", new org.json.JSONObject().put("activo", false))
                    .put("novedades", n);
        } catch (Exception e) {
            throw new org.json.JSONException(e.toString());
        }
    }

    /** Un TV de ejemplo, con los nombres de cada dato en el idioma pedido. */
    private org.json.JSONArray dispositivo(org.w3c.dom.Element e) {
        java.util.Map<String, String> t = new java.util.HashMap<String, String>();
        org.w3c.dom.NodeList l = e.getElementsByTagName("string");
        for (int i = 0; i < l.getLength(); i++) {
            org.w3c.dom.Element x = (org.w3c.dom.Element) l.item(i);
            t.put(x.getAttribute("name"), x.getTextContent());
        }
        String[][] d = {
            {"modelo", "TCL Smart TV Pro"},
            {"android", "14 (API 34)"},
            {"parche", "2026-09-05"},
            {"sistema", "UTT2.240625.001"},
            {"chip", "MediaTek MT9653, 4 × armeabi-v7a"},
            {"memoria", String.format(t.get("dv_libre"), "1.2 GB", "2.8 GB")},
            {"espacio", String.format(t.get("dv_libre"), "18.4 GB", "25.1 GB")},
            {
                "pantalla",
                "1920 × 1080, 60 Hz (" + String.format(t.get("dv_hasta"), "3840 × 2160") + ")"
            },
            {"red", "Wi-Fi, 192.168.1.50"},
            {"encendido", "3 h 20 min"},
            {"app", version() + ", " + t.get(completa ? "dv_completa" : "dv_directa")},
            {"id", "io.github.samueldedios.tvtimer"},
            {"imagen", t.get("dv_img_acc")}
        };
        org.json.JSONArray r = new org.json.JSONArray();
        for (String[] x : d) {
            String n = t.get("dv_" + (x[0].equals("app") ? "version" : x[0]));
            r.put(new org.json.JSONArray().put(x[0]).put(n).put(x[1]));
        }
        return r;
    }

    public String nombreTv() {
        return nombreTv;
    }

    public String nombreRed() {
        return NombreRed.enRed(nombreTv);
    }

    String pin = "";

    public void ponerPin(String p) {
        pin = p;
    }

    public String color() {
        return Colores.NOMBRES[opcion("colorTv")];
    }

    public String usuario() {
        return usuario;
    }

    public void ponerUsuario(String s) {
        usuario = NombreRed.limpiar(s, Acceso.USUARIO);
    }

    public void ponerNombre(String s) {
        nombreTv = NombreRed.limpiar(s, NombreRed.INICIAL);
    }

    public void borrarHistorial() {
        historial.borrar();
        ordenes.historico.borrar();
    }

    /** Paisaje inventado, en lugar de un video real. */
    static byte[] escena(long n) throws IOException {
        BufferedImage b = new BufferedImage(480, 270, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Random z = new Random(n);
        float h = z.nextFloat();
        g.setPaint(
                new GradientPaint(
                        0,
                        0,
                        Color.getHSBColor(h, .45f, .95f),
                        0,
                        270,
                        Color.getHSBColor(h + .1f, .3f, 1)));
        g.fillRect(0, 0, 480, 270);
        g.setColor(new Color(0xFFF3C4));
        g.fill(new Ellipse2D.Float(60 + z.nextInt(300), 30, 60, 60));
        for (int i = 0; i < 3; i++) {
            g.setColor(Color.getHSBColor(.35f + z.nextFloat() * .1f, .5f, .75f - i * .18f));
            for (int k = -1; k < 4; k++)
                g.fill(new Ellipse2D.Float(k * 150 + z.nextInt(80), 130 + i * 40, 260, 260));
        }
        g.dispose();
        return bytes(b, "jpg");
    }

    private byte[] dibujo(String p) throws IOException {
        BufferedImage b = new BufferedImage(96, 96, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = b.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int i = new java.util.ArrayList<String>(nombres.keySet()).indexOf(p);
        g.setColor(
                new Color(
                        new int[] {
                                    0x8E5BD0, 0x2F9E77, 0xD9822B, 0x3E6FB5, 0xC2557A, 0x5E7D2E,
                                    0x5B6B77, 0x5B6B77
                                }
                                [i < 0 ? 7 : i]));
        g.fillRoundRect(0, 0, 96, 96, 26, 26);
        g.setColor(Color.WHITE);
        g.setFont(new Font("SansSerif", Font.BOLD, 52));
        g.drawString(
                nombre(p).substring(0, 1),
                48 - g.getFontMetrics().stringWidth(nombre(p).substring(0, 1)) / 2,
                67);
        g.dispose();
        return bytes(b, "png");
    }

    private static byte[] bytes(BufferedImage b, String f) throws IOException {
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        ImageIO.write(b, f, o);
        return o.toByteArray();
    }
}
