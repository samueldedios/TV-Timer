// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.io.File;
import java.net.InetAddress;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.List;

/** Historial y órdenes del control web, sin red. */
final class PruebaWeb {
    static int n;

    static void ok(boolean x, String s) {
        if (!x) throw new AssertionError("FALLA " + s);
        n++;
        System.out.println("OK  " + s);
    }

    static String tipo(String s) {
        return Mandos.imagen(s.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1)).tipo;
    }

    static String error(Demo d, String o) {
        try {
            d.ordenes.aplicar(o);
            return null;
        } catch (Ordenes.Mal e) {
            return e.getMessage();
        }
    }

    /** El anuncio de la app, con un campo cambiado. */
    private static Version anuncio(String de, String a, int instalada, int sdk, boolean completa)
            throws Exception {
        String s =
                new String(
                        Files.readAllBytes(new File("apk/actualizacion.json").toPath()), "UTF-8");
        if (!s.contains(de)) throw new AssertionError("no esta " + de);
        return Version.leer(Version.OFICIAL, s.replace(de, a), instalada, sdk, completa);
    }

    private static org.json.JSONObject apk(String archivo) throws Exception {
        return new org.json.JSONObject()
                .put("archivo", archivo)
                .put("sha256", new String(new char[64]).replace('\0', 'a'))
                .put("bytes", 1000);
    }

    private static void versiones() throws Exception {
        Version c = anuncio("{", "{", 1, 34, true), d = anuncio("{", "{", 1, 34, false);
        ok(
                c.url()
                                .startsWith(
                                        "https://raw.githubusercontent.com/samueldedios/TV-Timer/main/apk/")
                        && !c.archivo.contains("directa")
                        && d.archivo.endsWith("-directa.apk"),
                "version nueva: cada edicion baja la suya");
        String j =
                new String(
                        Files.readAllBytes(new File("apk/actualizacion.json").toPath()), "UTF-8");
        Version b = Version.leer(Version.OFICIAL, j, 1, 34, true),
                f =
                        Version.leer(
                                Version.DESARROLLO,
                                j.replace("\"codigo\": ", "\"codigo\": 9"),
                                1,
                                34,
                                true);
        ok(
                b.url().contains("/TV-Timer/main/apk/")
                        && f.url().contains("/TV-Timer/develop/apk/")
                        && Version.anuncio(Version.DESARROLLO).contains("/develop/apk/"),
                "canales: cada uno sale de su rama");
        ok(
                Version.mejor(c, b) == c
                        && Version.mejor(c, f) == f
                        && Version.mejor(f, null) == f
                        && Version.mejor(null, b) == b
                        && Version.mejor(null, null) == null,
                "canales: gana la mas nueva y, si es la misma, la del canal mas probado");
        ok(
                anuncio("{", "{", c.codigo, 34, true) == null
                        && anuncio("{", "{", c.codigo + 1, 34, true) == null
                        && anuncio("{", "{", c.codigo - 1, 34, true) != null
                        && anuncio("{", "{", 1, 20, true) == null,
                "version nueva: ni la misma, ni una anterior, ni una que el TV no admite");
        ok(
                c.notas("es").length() > 0
                        && c.notas("xx").equals(c.notas("en"))
                        && c.notas().length() == 3,
                "version nueva: novedades en su idioma");
        org.json.JSONObject r =
                new org.json.JSONObject(j)
                        .put(
                                "regreso",
                                new org.json.JSONObject()
                                        .put("codigo", 75)
                                        .put("version", "3.46.1")
                                        .put("completa", apk("TV-Timer-3.46.1-regreso.apk"))
                                        .put(
                                                "directa",
                                                apk("TV-Timer-3.46.1-directa-regreso.apk")));
        Version v = Version.regreso(r.toString(), 74, false);
        ok(
                v.nombre.equals("3.46.1")
                        && v.codigo == 75
                        && v.url().endsWith("/develop/apk/TV-Timer-3.46.1-directa-regreso.apk")
                        && Version.regreso(r.toString(), 74, true)
                                .archivo
                                .equals("TV-Timer-3.46.1-regreso.apk")
                        && Version.regreso(r.toString(), 75, false) == null
                        && Version.regreso("{}", 1, false) == null,
                "volver a la oficial: con numero mayor, de su edicion, y solo si hace falta");
        String[][] malos = {
            {"\"TV-Timer-" + c.nombre + ".apk", "\"../TV-Timer-" + c.nombre + ".apk"},
            {"\"TV-Timer-" + c.nombre + ".apk", "\"https://otro.sitio/x.apk"},
            {c.sha256, "1234"},
            {"\"bytes\": " + c.bytes, "\"bytes\": 999999999"},
            {"\"bytes\": " + c.bytes, "\"bytes\": 0"},
            {"tvtimer-version", "otro"},
            {"\"" + c.nombre + "\"", "\"<b>9</b>\""},
            {"{", "["}
        };
        for (String[] m : malos) {
            boolean mal = false;
            try {
                anuncio(m[0], m[1], 1, 34, true);
            } catch (org.json.JSONException e) {
                mal = true;
            }
            ok(mal, "version nueva: se rechaza un anuncio con " + m[1]);
        }
    }

    public static void main(String[] a) throws Exception {
        File c = Files.createTempDirectory("tv").toFile();
        historial(new File(c, "h"));
        quien(new File(c, "q"));
        ordenes(new File(c, "o"));
        Demo e = new Demo(new File(c, "i"), 1798497600000L);
        for (int i = 0; i <= 600; i += 30) {
            long t = 1798497600000L + i * 1000;
            e.historial.anotar(9, t, 'u', i < 300 ? "demo.inicio" : "demo.cuentos", null, null);
        }
        org.json.JSONObject x =
                e.ordenes
                        .estadisticas(e.historial, 9, 1, 0, null)
                        .getJSONArray("dias")
                        .getJSONObject(0);
        ok(
                x.getJSONObject("apps").length() == 1
                        && x.getJSONObject("apps").getLong("demo.cuentos") == 300000
                        && e.ordenes.dia(e.historial, 9, null).getJSONArray("tramos").length() == 1,
                "estadisticas: la pantalla de inicio no cuenta");
        porHijo(c);
        versiones();
        ok(
                tipo("RIFF....WEBPVP8 ").equals("image/webp")
                        && tipo("\u0089PNG........").equals("image/png")
                        && tipo("\u00ff\u00d8\u00ff.........").equals("image/jpeg")
                        && Mandos.imagen(new byte[3]) == null,
                "imagenes: cada formato con su tipo");
        ok(
                Web.deCasa(InetAddress.getByName("192.168.1.5"))
                        && Web.deCasa(InetAddress.getByName("10.0.0.9"))
                        && !Web.deCasa(InetAddress.getByName("8.8.8.8"))
                        && !Web.deCasa(InetAddress.getByName("172.32.0.1")),
                "solo la red de casa");
        System.out.println(n + " pruebas del control web correctas");
    }

    private static long ms(Demo d, String quien, String id) throws Exception {
        org.json.JSONObject x = d.ordenes.estadisticas(d.historial, 20, 3, 0, quien);
        if (id != null) {
            x = x.getJSONObject("porQuien").optJSONObject(id);
            return x == null ? 0 : x.getLong("ms");
        }
        long t = 0;
        for (int i = 0; i < 3; i++) {
            org.json.JSONObject apps =
                    x.getJSONArray("dias").getJSONObject(i).getJSONObject("apps");
            for (java.util.Iterator<String> k = apps.keys(); k.hasNext(); )
                t += apps.getLong(k.next());
        }
        return t;
    }

    private static void ve(Demo d, long dia, int hora, int min, String quien, char tipo) {
        d.historial.quien = quien.isEmpty() ? "" : d.personas.id(quien);
        long t = dia * Reglas.DIA + hora * Reglas.HORA;
        for (int i = 0; i <= min * 60; i += 30) {
            d.historial.anotar(
                    dia, t + i * 1000L, tipo, tipo == 'u' ? "demo.cuentos" : "dormir", null, null);
        }
    }

    /** Cada hijo con su historial, aunque cambie de nombre, se vaya o pase el mes de detalle. */
    static void porHijo(File c) throws Exception {
        Demo d = new Demo(new File(c, "ph"), 20 * Reglas.DIA + 20 * Reglas.HORA);
        String nadie = Personas.NADIE;
        ve(d, 19, 10, 10, "Mateo", 'u');
        ve(d, 19, 11, 20, "Luc\u00eda", 'u');
        ve(d, 19, 12, 5, "", 'u');
        ve(d, 19, 13, 2, "Mateo", 'b');
        ve(d, 20, 10, 40, Ingreso.PADRE, 'u');
        long m = Reglas.MIN;
        ok(
                ms(d, "Mateo", null) == 10 * m
                        && ms(d, "Luc\u00eda", null) == 20 * m
                        && ms(d, nadie, null) == 5 * m
                        && ms(d, Ingreso.PADRE, null) == 40 * m
                        && ms(d, null, null) == 75 * m,
                "por hijo: cada filtro suma lo suyo, y todos juntos el total");
        ok(
                ms(d, "Mateo", "Luc\u00eda") == 20 * m,
                "por hijo: la comparacion no depende del filtro");
        d.ponerHijo(0, new Ingreso.Hijo("Sof\u00eda", Ingreso.OSITA, 3));
        ve(d, 20, 12, 7, "Sof\u00eda", 'u');
        ok(
                ms(d, "Mateo", null) == 17 * m && d.personas.id("Sof\u00eda").equals("Mateo"),
                "por hijo: al cambiarle el nombre, su historial sigue entero");
        d.ponerHijo(2, new Ingreso.Hijo("Mateo", Ingreso.GATO, 1));
        String nuevo = d.personas.id("Mateo");
        ok(
                Personas.esId(nuevo) && ms(d, nuevo, null) == 0,
                "por hijo: uno nuevo con un nombre ya usado empieza de cero");
        ve(d, 20, 14, 3, "Mateo", 'u');
        d.quitarHijo(2);
        ok(
                ms(d, nuevo, null) == 3 * m
                        && new Personas(d.personas.escribir())
                                .todas(d.hijos)
                                .get(nuevo)
                                .nombre
                                .equals("Mateo"),
                "por hijo: al quitarlo, lo que vio conserva su nombre");
        d.ponerHijo(2, new Ingreso.Hijo("Mateo", Ingreso.GATO, 1));
        ok(d.personas.id("Mateo").equals(nuevo), "por hijo: si vuelve, es el mismo");
        d.ponerHijo(2, new Ingreso.Hijo("luc\u00eda", Ingreso.GATO, 1));
        ok(d.hijos.get(2).nombre.equals("luc\u00eda 2"), "por hijo: dos no pueden llamarse igual");
        // Pasa el mes: solo queda el resumen, también por hijo, y sobrevive a guardarlo y leerlo.
        d.ordenes.archivar(d.historial, 21, 0);
        Historico.Dia x = new Historico(new File(c, "ph-resumen")).dia(19);
        File f = new File(c, "ph-resumen");
        Historico a = new Historico(f);
        a.poner(19, d.ordenes.historico.dia(19));
        a.guardar(21);
        Historico.Dia y = new Historico(f).dia(19);
        ok(
                x == null
                        && y.de("Mateo").total() == 10 * m
                        && y.de("Mateo").bloqueos == 1
                        && y.de(nadie).total() == 5 * m
                        && y.de(nadie).horas[12] == 5 * m
                        && y.total() == 35 * m,
                "por hijo: el resumen de cada dia guarda lo de cada uno");
        String todo = new String(Files.readAllBytes(f.toPath()), "UTF-8");
        Files.write(f.toPath(), todo.replaceAll("(?m)^h\t.*\n", "").getBytes("UTF-8"));
        y = new Historico(f).dia(19);
        ok(
                y.total() == 35 * m && y.de(nadie).total() == 35 * m,
                "por hijo: un resumen de antes queda sin identificar, y no se pierde");
        // A otro TV: quien se llama igual es el mismo; quien no está, conserva su nombre.
        String copia = d.ordenes.exportar(d.historial, 20, 0).toString();
        Demo o = new Demo(new File(c, "ph2"), 20 * Reglas.DIA + 20 * Reglas.HORA);
        o.quitarHijo(0);
        o.ordenes.importar(copia, o.historial, 20, 0);
        ok(
                ms(o, "Luc\u00eda", null) == 20 * m
                        && ms(o, null, null) == ms(d, null, null)
                        && ms(o, nuevo, null) == 3 * m
                        && o.personas.todas(o.hijos).get(nuevo).nombre.startsWith("luc\u00eda 2"),
                "por hijo: el historial exportado llega a otro TV con sus nombres");
    }

    /** Quién vio, y los historiales de antes de la 3.40, que no lo traían. */
    static void quien(File c) throws Exception {
        c.mkdirs();
        Historial h = new Historial(c);
        long t = 1000000;
        h.quien = "Mateo";
        for (int i = 0; i < 60; i++) h.anotar(7, t += 1000, 'u', "a", null, null);
        h.quien = "Luc\u00eda";
        for (int i = 0; i < 60; i++) h.anotar(7, t += 1000, 'u', "a", null, null);
        h.guardar();
        List<Historial.Tramo> r = new Historial(c).dia(7);
        ok(
                r.size() == 2
                        && r.get(0).quien.equals("Mateo")
                        && r.get(1).quien.equals("Luc\u00eda"),
                "historial: cada rato queda a nombre de quien inicio");
        File[] l = c.listFiles();
        String s = new String(Files.readAllBytes(l[0].toPath()), "UTF-8");
        String viejo = s.replaceAll("\t[^\t\n]*\n", "\n");
        Files.write(l[0].toPath(), viejo.getBytes("UTF-8"));
        r = new Historial(c).dia(7);
        ok(
                l.length == 1 && r.size() == 2 && r.get(0).quien.isEmpty(),
                "historial: los dias guardados por versiones anteriores se leen enteros");
    }

    static void historial(File c) {
        Historial h = new Historial(c);
        long t = 1000000000000L;
        for (int i = 0; i < 100; i++) h.anotar(5, t += 1000, 'u', "a", "uno", null);
        h.foto("77");
        for (int i = 0; i < 3; i++) h.anotar(5, t += 1000, 'u', "b", null, null);
        for (int i = 0; i < 50; i++) h.anotar(5, t += 1000, 'u', "a", "dos\tcon\nraros", "canal");
        List<Historial.Tramo> l = h.dia(5);
        ok(
                l.size() == 2 && l.get(0).dura() == 99000,
                "historial: junta lo seguido y descarta lo breve");
        ok(l.get(1).titulo.equals("dos con raros"), "historial: un titulo no rompe el archivo");
        h.anotar(5, t += 120000, 'u', "a", "dos con raros", "canal");
        h.anotar(5, t += 10000, 'u', "a", "dos con raros", "canal");
        ok(h.dia(5).size() == 3, "historial: un apagado corta el tramo");
        h.guardar();
        List<Historial.Tramo> r = new Historial(c).dia(5);
        ok(
                r.size() == 3
                        && r.get(0).fotos.equals(Arrays.asList("77"))
                        && r.get(1).canal.equals("canal"),
                "historial: se conserva al reiniciar");
        h.anotar(5 + Historial.DIAS - 1, t, 'u', "a", null, null);
        ok(h.dia(5).size() == 3, "historial: el dia 31 sigue");
        h.anotar(5 + Historial.DIAS, t, 'u', "a", null, null);
        ok(h.dia(5).isEmpty(), "historial: el dia 32 se borra");
        long[] horas = new long[24];
        Historial.Tramo x = new Historial.Tramo();
        x.desde = 10 * Reglas.HORA + 50 * Reglas.MIN;
        x.hasta = 12 * Reglas.HORA + 5 * Reglas.MIN;
        Historial.porHora(Arrays.asList(x), -5 * Reglas.HORA, horas);
        ok(
                horas[5] == 10 * Reglas.MIN
                        && horas[6] == Reglas.HORA
                        && horas[7] == 5 * Reglas.MIN,
                "historial: reparte entre las horas, en la zona del TV");
        h.borrar();
        ok(c.list().length == 0, "historial: borrar no deja archivos");
    }

    static void ordenes(File c) throws Exception {
        Demo d = new Demo(c, 1798497600000L + 22 * Reglas.HORA);
        Reglas r = d.reglas;
        ok(error(d, "{\"que\":\"bloquear\"}") == null && r.manual, "orden: bloquear");
        ok(
                "bloqueado".equals(error(d, "{\"que\":\"unaMas\",\"min\":30}")),
                "orden: un programa mas exige estar libre");
        ok(
                error(d, "{\"que\":\"conceder\",\"min\":-1}") == null && !r.manual,
                "orden: quitar el bloqueo");
        ok("libre".equals(error(d, "{\"que\":\"conceder\",\"min\":15}")), "orden: nada que quitar");
        r.motor.bloquear(Reglas.HORA);
        ok(
                error(d, "{\"que\":\"conceder\",\"min\":15}") == null
                        && r.motor.restante == 0
                        && r.motor.limite - r.motor.usado == 15 * Reglas.MIN,
                "orden: 15 minutos en el descanso");
        ok(
                error(d, "{\"que\":\"unaMas\",\"min\":30}") == null && r.unaMas == 30 * Reglas.MIN,
                "orden: un programa mas");
        r.unaMas = 0;
        ok(
                error(d, "{\"que\":\"ajustes\",\"tv\":[60,60,60,60,60,90,-1],\"sesion\":20}")
                                == null
                        && r.tv[5] == 90
                        && r.motor.limite == 20 * Reglas.MIN,
                "orden: ajustes");
        for (String m :
                new String[] {
                    "{\"que\":\"ajustes\",\"sesion\":45,\"tv\":[1,2,3]}",
                    "{\"que\":\"ajustes\",\"sesion\":45,\"tv\":[60,60,60,60,60,60,1441]}",
                    "{\"que\":\"ajustes\",\"sesion\":45,\"desde\":[420,420,420,420,420,420,420],\"cierra\":[1200,420,1200,1200,1200,1200,1200]}",
                    "{\"que\":\"ajustes\",\"sesion\":45,\"cierra\":[1200,1300]}",
                    "{\"que\":\"ajustes\",\"sesion\":45,\"app\":\"../x\",\"limite\":null}",
                    "{\"que\":\"ajustes\",\"sesion\":\"45\"}",
                    "{\"que\":\"ajustes\",\"sesion\":45.5}",
                    "{\"que\":\"ajustes\",\"sesion\":0}",
                    "{\"que\":\"otra\"}",
                    "[]",
                    ""
                }) {
            if (error(d, m) == null) throw new AssertionError("FALLA acepta " + m);
        }
        ok(
                r.motor.limite == 20 * Reglas.MIN && r.tv[0] == 60,
                "orden: un valor malo no cambia nada");
        error(d, "{\"que\":\"ajustes\",\"app\":\"a.b\",\"limite\":[0,0,0,0,0,0,0]}");
        boolean puesto = r.limites.containsKey("a.b");
        error(d, "{\"que\":\"ajustes\",\"app\":\"a.b\",\"limite\":null}");
        ok(puesto && !r.limites.containsKey("a.b"), "orden: poner y quitar el limite de una app");
        d.sinPermisos = true;
        ok(
                "sin_permisos".equals(error(d, "{\"que\":\"bloquear\"}")),
                "orden: avisa si faltan permisos");
        d.completa = false;
        Pronostico.Lugar l =
                Pronostico.ciudad(
                        "{\"results\":[{\"name\":\"Lima\",\"latitude\":-12.04318,"
                                + "\"longitude\":-77.02824,\"admin1\":\"Lima\","
                                + "\"country\":\"Perú\"}]}");
        ok(
                l.nombre.equals("Lima, Perú")
                        && Pronostico.urlTemperatura(l).contains("latitude=-12.0&longitude=-77.0&")
                        && Pronostico.Lugar.leer(l.escribir()).lon == -77
                        && Pronostico.Lugar.leer("x\ty\tz") == null
                        && Pronostico.ciudad("{}") == null
                        && Pronostico.urlCiudad("São Paulo, x&y", "pt")
                                .endsWith("S%C3%A3o+Paulo%2C+x%26y"),
                "temperatura: la ciudad se busca y se guarda sin su punto exacto");
        double g = Pronostico.temperatura("{\"current\":{\"temperature_2m\":19.6}}");
        ok(
                Pronostico.grados(g, false).equals("20 °C")
                        && Pronostico.grados(g, true).equals("67 °F")
                        && Pronostico.grados(-.2, false).equals("0 °C"),
                "temperatura: grados enteros, en Celsius o Fahrenheit");
        ok(
                "sin_vivo".equals(error(d, "{\"que\":\"ajustes\",\"capturas\":true}")),
                "orden: las capturas necesitan ver la pantalla");
    }
}
