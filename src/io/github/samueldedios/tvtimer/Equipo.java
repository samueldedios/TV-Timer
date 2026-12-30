// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Diferencias entre televisores y TV box, sin dependencias de Android. */
final class Equipo {
    /**
     * Densidad con la que la pantalla mide 960 x 540 dp, el tamaño de diseño. Muchos TV box
     * declaran una densidad de tableta o de teléfono, y todo saldría diminuto o cortado.
     */
    static int densidad(int ancho, int alto) {
        int w = Math.max(ancho, alto), h = Math.min(ancho, alto);
        return Math.max(80, (int) Math.min(w * 160L / 960, h * 160L / 540));
    }

    /** YouTube y las apps que muestran sus videos. */
    private static final String[] YOUTUBE = {
        "com.google.android.youtube",
        "com.google.android.apps.youtube",
        "com.amazon.firetv.youtube",
        "com.liskovsoft.",
        "com.teamsmart.videomanager",
        "org.smarttube",
        "app.smarttube",
        "io.gh.reisxd.tizentube",
        "app.revanced.android.youtube",
        "app.rvx.android.youtube",
        "com.vanced.android.youtube",
        "org.schabi.newpipe",
        "com.github.libretube"
    };

    /** Las que se reconocen por su nombre, porque circulan copias con otro identificador. */
    static final Set<String> POR_NOMBRE =
            Collections.newSetFromMap(new ConcurrentHashMap<String, Boolean>());

    static boolean esYoutube(String p) {
        for (String y : YOUTUBE) if (p.startsWith(y)) return true;
        return p.contains("tizentube") || p.contains("smarttube") || POR_NOMBRE.contains(p);
    }

    static boolean oficial(String p) {
        return p.startsWith("com.google.android.") || p.startsWith("com.amazon.");
    }

    /**
     * Kids y Music son de YouTube, pero no heredan su límite diario: un adulto puede querer
     * permitirlas.
     */
    static boolean heredaYoutube(String p) {
        return esYoutube(p) && !p.contains("kids") && !p.contains("music");
    }

    static boolean nombreYoutube(String n) {
        String s = n.toLowerCase(Locale.ROOT).replace(" ", "");
        return s.contains("tizentube")
                || s.contains("smarttube")
                || s.equals("youtube")
                || s.startsWith("youtuberevanced")
                || s.startsWith("youtubevanced");
    }

    /**
     * Tema de una hora dada, en minutos del día. modo: 0 según la hora, 1 claro, 2 oscuro. El
     * horario puede cruzar la medianoche.
     */
    static boolean esClaro(int modo, int minuto, int desde, int hasta) {
        if (modo != 0) return modo == 1;
        return desde <= hasta
                ? minuto >= desde && minuto < hasta
                : minuto >= desde || minuto < hasta;
    }

    /** 24:35, o 1:05:00 si falta una hora o más. */
    static String corto(long ms) {
        long s = (ms + 999) / 1000;
        return s < 3600 ? String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60) : Motor.cuenta(ms);
    }

    /** Color del cronómetro: 0 normal, 1 quedan 5 minutos o menos, 2 el último minuto. */
    static int urgencia(long ms) {
        return ms <= 60000 ? 2 : ms <= 300000 ? 1 : 0;
    }

    /**
     * Si se muestra el cronómetro. modo: 0 nunca, 1 en YouTube y similares, 2 en cualquier app.
     * falta es lo que queda hasta el próximo bloqueo; sin ningún límite no hay nada que contar.
     */
    static boolean cronometro(int modo, boolean youtube, boolean activo, long falta) {
        return activo && falta > 0 && falta < Reglas.DIA && (modo == 2 || (modo == 1 && youtube));
    }

    /** App vacía que Android TV pone donde falta una pantalla de ajustes. */
    static boolean hueca(String p) {
        return p != null && p.endsWith("frameworkpackagestubs");
    }

    /** 150 es "2 h 30 min": cabe en las tarjetas y se lee igual en los tres idiomas. */
    /** Las horas se escriben con AM y PM. Lo elige un adulto; lo lee Control al arrancar. */
    static boolean doce;

    /** Una hora del día, en minutos: "20:30" o "8:30 PM". */
    static String hora(int min) {
        return sinSufijo(min) + sufijo(min);
    }

    static String sinSufijo(int min) {
        // El cierre a la medianoche se lee mejor como 24:00 que como 00:00.
        int h = min == Reglas.TODO && !doce ? 24 : min / 60 % 24, m = min % 60;
        return doce
                ? String.format(Locale.ROOT, "%d:%02d", h % 12 == 0 ? 12 : h % 12, m)
                : String.format(Locale.ROOT, "%02d:%02d", h, m);
    }

    static String sufijo(int min) {
        return !doce ? "" : min / 60 % 24 < 12 ? " AM" : " PM";
    }

    static String breve(int min) {
        return min < 60
                ? min + " min"
                : min / 60 + " h" + (min % 60 == 0 ? "" : " " + min % 60 + " min");
    }

    /** Fabricante y modelo, sin repetir la marca cuando el modelo ya la trae. */
    static String modelo(String marca, String modelo) {
        String a = marca == null ? "" : marca.trim(), b = modelo == null ? "" : modelo.trim();
        if (b.toLowerCase(Locale.ROOT).startsWith(a.toLowerCase(Locale.ROOT))) return b;
        return (a + " " + b).trim();
    }

    /** 1.9 GB; con coma decimal en portugués. */
    static String gigas(long bytes, long giga, boolean coma) {
        String s = String.format(Locale.ROOT, "%.1f", (double) bytes / giga);
        if (s.endsWith(".0")) s = s.substring(0, s.length() - 2);
        return (coma ? s.replace('.', ',') : s) + " GB";
    }

    /** 45 min, 3 h 20 min o 2 d 5 h. */
    static String lleva(long min) {
        return min < 1440 ? breve((int) min) : min / 1440 + " d " + min % 1440 / 60 + " h";
    }

    /** Lo que tarda un personaje en salir y en ocultarse. */
    static final long SALE = 800, SE_VA = 500;

    /**
     * Personajes que se turnan en un mismo lugar. Cuánto está oculto el de ahora: 1 del todo, 0 a
     * la vista, y un poco menos que 0 al llegar, para que rebote suave. t es el tiempo dentro de su
     * turno.
     */
    static float oculto(long t, long turno) {
        if (t < SALE) {
            float a = 1 - t / (float) SALE;
            return a * a * (2.5f * a - 1.5f);
        }
        float b = (t - (turno - SE_VA)) / (float) SE_VA;
        return b <= 0 ? 0 : Math.min(1, b * b);
    }

    /** Cuánto dura un saludo, que es la animación entera, y un vaivén de descanso. */
    static final long SALUDO = 4800, VAIVEN = 3734;

    /** Lo que dura la alegría del personaje elegido, antes de entrar. */
    static final long ALEGRIA = 1700;

    /**
     * Cada cuánto saluda y cuánto espera quieto antes de su vaivén. Entre un movimiento y otro no
     * hay nada que redibujar, y el procesador queda libre.
     */
    static final long CICLO = 20000, QUIETO = 5000;

    /** Desde aquí nadie los está mirando de cerca: saludan una vez por minuto y nada más. */
    static final long CALMA = 60000;

    /** Lo que tarda el hermano en contestar: empieza cuando el primero ya volvió. */
    static final long CONTESTA = 3200;

    /** En qué momento de su ciclo está; t cuenta desde su primer saludo y puede ser negativo. */
    static long enCiclo(long t) {
        return t < 0 ? SALUDO : t < CALMA ? t % CICLO : Math.min(SALUDO, t % CALMA);
    }

    /** Milisegundos que seguirá sin moverse; 0 si se mueve. */
    static long quieto(long t) {
        if (t < 0) return -t;
        long u = enCiclo(t), v = SALUDO + QUIETO;
        if (u < SALUDO) return 0;
        if (t >= CALMA) return CALMA - t % CALMA;
        return u < v ? v - u : u < v + VAIVEN ? 0 : CICLO - u;
    }

    /** Cuánto sale del círculo al saludar, de 0 a 1. t cuenta desde que empieza el saludo. */
    static float asoma(long t) {
        if (t < 200 || t > 2900) return 0;
        float a = Math.min(1, (t - 200) / 450f), b = Math.min(1, (2900 - t) / 450f);
        float x = Math.min(a, b);
        return x * x * (3 - 2 * x);
    }

    /** Cuadro de la animación, en milisegundos: el saludo, una pausa y un vaivén. */
    static long cuadroSaludo(long t) {
        if (t < SALUDO) return t;
        long u = t - SALUDO - QUIETO;
        return u <= 0 || u >= VAIVEN ? SALUDO : SALUDO - Math.min(u, VAIVEN - u);
    }

    static final int OTRA = 0, WIFI = 1, CABLE = 2;

    /** Tipo de conexión según el nombre que Android le da: wlan0, eth0. */
    static int via(String interfaz) {
        return interfaz.startsWith("wlan") ? WIFI : interfaz.startsWith("eth") ? CABLE : OTRA;
    }

    /**
     * Si el bloqueo sigue apartado para los ajustes. Se da 8 segundos para que abran, 90 para el
     * PIN, 5 minutos sin tocar nada una vez dentro, y 3 si la propia app llevó a una pantalla de
     * Android.
     */
    static boolean siguenAjustes(
            boolean visible, boolean vistos, boolean dentro, boolean enAndroid, long quietos) {
        if (visible) return quietos < (dentro ? 300000 : 90000);
        return vistos ? enAndroid && quietos < 180000 : quietos < 8000;
    }

    /**
     * El bloqueo perdió la pantalla y hay que recuperarla. Espera 2 segundos, por si es un aviso
     * que se va solo; con la entrada animada, 8.
     */
    static boolean recuperar(long sinFoco, long desdeIntento, boolean entrada) {
        return sinFoco >= (entrada ? 8000 : 2000) && desdeIntento >= 4000;
    }

    /** Minutos sin tocar el control antes de atenuar un bloqueo; 0 es nunca. */
    static final int[] REPOSO = {0, 1, 2, 5, 10};

    /** 0: pantalla normal; 1: negra con la hora tenue; 2, cinco minutos después: negra del todo. */
    static int reposo(long quieto, int minutos) {
        if (minutos <= 0 || quieto < minutos * Reglas.MIN) return 0;
        return quieto < (minutos + 5) * Reglas.MIN ? 1 : 2;
    }

    /**
     * Lugar de la hora tenue, de 0 a 1. Cambia cada minuto y reparte el desgaste por toda la
     * pantalla.
     */
    static float lugar(long minuto, boolean alto) {
        return (float) (minuto * (alto ? 0.7548776662 : 0.5698402910) % 1);
    }

    /**
     * Lee "appops get" y resume en una línea los permisos de inicio de TCL, para la pantalla y las
     * fotos de diagnóstico.
     */
    static String permisosInicio(String ops) {
        Matcher m =
                Pattern.compile("(?m)^\\s*((?:APP_)?AUTO_START|ASSOC_START): (\\w+)").matcher(ops);
        StringBuilder r = new StringBuilder();
        while (m.find()) {
            r.append(r.length() == 0 ? "" : ", ").append(m.group(1)).append(' ').append(m.group(2));
        }
        return r.length() == 0 ? "-" : r.toString();
    }

    /** Lee "dumpsys media_projection": qué app tiene abierto el permiso de la pantalla, o "". */
    static String leePantalla(String volcado) {
        Matcher m = Pattern.compile("\\(([\\w.]+), uid=").matcher(volcado);
        return m.find() ? m.group(1) : "";
    }

    static final int NADA = 0, PAUSAR = 1, TAPAR = 2, SILENCIAR = 4;

    /**
     * Cómo callar lo que quedó detrás del bloqueo, de lo más suave a lo más firme. Algunas apps
     * ignoran la orden de pausa, y algunos TV no informan que un video suena: por eso a la app
     * abierta se la tapa siempre con una pantalla propia, lo que en Android la detiene.
     *
     * @param lleva milisegundos desde que empezó el bloqueo o se encendió la pantalla
     * @param abierta hay una app, no la pantalla de inicio del TV
     * @param tapada ya hay una pantalla propia delante
     * @return suma de PAUSAR, TAPAR y SILENCIAR
     */
    static int callar(long lleva, boolean abierta, boolean suena, boolean tapada) {
        int r = suena || (abierta && lleva < 1500) ? PAUSAR : NADA;
        if (!tapada && lleva >= 1500 && (abierta || suena)) r += TAPAR;
        if (suena && lleva >= 6000) r += SILENCIAR;
        return r;
    }

    /**
     * El tiempo se cuenta por uso de apps, no por tener el TV encendido: no suman la pantalla de
     * inicio, los avisos del sistema ni TV Timer.
     */
    static boolean cuenta(String app, Set<String> inicios, String propia) {
        return app.length() > 0
                && !app.equals(propia)
                && !inicios.contains(app)
                && !app.equals("android")
                && !app.equals("com.android.systemui")
                && !app.endsWith(".permissioncontroller")
                && !app.endsWith(".packageinstaller");
    }

    /** Ajustes, tiendas y similares: no se le ofrecen a un niño si nadie las marcó. */
    static boolean herramienta(String p) {
        for (String x :
                new String[] {
                    "settings", "vending", "market", "appstore", "store", "launcher", "file",
                    "installer", "browser", "chrome", "setup", "update", "adb", "vpn"
                }) {
            if (p.toLowerCase(Locale.ROOT).contains(x)) return true;
        }
        return false;
    }
}
