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

    private static final String[] YOUTUBE = {"com.google.android.youtube", "com.google.android.apps.youtube", "com.amazon.firetv.youtube", "com.liskovsoft.",
            "org.smarttube", "app.smarttube", "app.revanced.android.youtube", "app.rvx.android.youtube", "com.vanced.android.youtube"};

    static boolean esYoutube(String p) {
        for (String y : YOUTUBE) if (p.startsWith(y)) return true;
        return false;
    }

    /** App vacía que Android TV pone donde falta una pantalla de ajustes. */
    static boolean hueca(String p) { return p != null && p.endsWith("frameworkpackagestubs"); }
}
