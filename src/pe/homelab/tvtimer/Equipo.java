package pe.homelab.tvtimer;

/** Diferencias entre televisores y TV box, sin dependencias de Android. */
final class Equipo {
    /**
     * Densidad con la que la pantalla mide 960 x 540 dp, el tamaño de diseño. Muchos TV box declaran una densidad de
     * tableta o de teléfono, y todo saldría diminuto o cortado.
     */
    static int densidad(int ancho, int alto) {
        int w = Math.max(ancho, alto), h = Math.min(ancho, alto);
        return Math.max(80, (int) Math.min(w * 160L / 960, h * 160L / 540));
    }

    /** YouTube y las apps que muestran sus videos. */
    private static final String[] YOUTUBE = {"com.google.android.youtube", "com.google.android.apps.youtube", "com.amazon.firetv.youtube",
            "com.liskovsoft.", "com.teamsmart.videomanager", "org.smarttube", "app.smarttube", "io.gh.reisxd.tizentube",
            "app.revanced.android.youtube", "app.rvx.android.youtube", "com.vanced.android.youtube", "org.schabi.newpipe", "com.github.libretube"};
    /** Las que se reconocen por su nombre, porque circulan copias con otro identificador. */
    static final java.util.Set<String> POR_NOMBRE = java.util.Collections.newSetFromMap(new java.util.concurrent.ConcurrentHashMap<String, Boolean>());

    static boolean esYoutube(String p) {
        for (String y : YOUTUBE) if (p.startsWith(y)) return true;
        return p.contains("tizentube") || p.contains("smarttube") || POR_NOMBRE.contains(p);
    }

    static boolean oficial(String p) { return p.startsWith("com.google.android.") || p.startsWith("com.amazon."); }

    /** Kids y Music son de YouTube, pero no heredan su límite diario: un adulto puede querer permitirlas. */
    static boolean heredaYoutube(String p) { return esYoutube(p) && !p.contains("kids") && !p.contains("music"); }

    static boolean nombreYoutube(String n) {
        String s = n.toLowerCase(java.util.Locale.ROOT).replace(" ", "");
        return s.contains("tizentube") || s.contains("smarttube") || s.equals("youtube") || s.startsWith("youtuberevanced") || s.startsWith("youtubevanced");
    }

    /** App vacía que Android TV pone donde falta una pantalla de ajustes. */
    static boolean hueca(String p) { return p != null && p.endsWith("frameworkpackagestubs"); }
}
