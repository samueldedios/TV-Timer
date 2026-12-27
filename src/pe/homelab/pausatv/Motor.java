package pe.homelab.pausatv;

/** Reglas de tiempo, sin dependencias de Android para poder probarlas. */
final class Motor {
    static final int NADA = 0, BLOQUEAR = 1, LIBERAR = 2, AVISO_5 = 5, AVISO_1 = 6;
    static final long MIN = 60000L;

    long limite = 30 * MIN, bloqueo = 120 * MIN;
    long usado, restante, reloj, dia;

    private long ultimo = -1, inicio;
    private boolean pendiente;

    /** Al arrancar: descuenta el tiempo que el TV estuvo apagado. */
    void reanudar(long pared, long elapsed) {
        ultimo = elapsed;
        inicio = elapsed;
        pendiente = reloj > 0;
        ajustarReloj(pared, elapsed);
    }

    /** Si el TV arranca con la hora atrasada, espera a que se sincronice. */
    private void ajustarReloj(long pared, long elapsed) {
        if (pendiente) {
            if (pared < reloj) return;
            long apagado = pared - reloj - (elapsed - inicio);
            if (restante > 0 && apagado > 0) restante = Math.max(1, restante - apagado);
            pendiente = false;
        }
        reloj = pared;
    }

    int tick(long pared, long elapsed, long desfaseZona, boolean youtube) {
        long delta = ultimo < 0 ? 0 : Math.max(0, elapsed - ultimo);
        ultimo = elapsed;
        ajustarReloj(pared, elapsed);
        long hoy = (pared + desfaseZona) / 86400000L;
        if (hoy > dia) { dia = hoy; usado = 0; }

        if (restante > 0) {
            restante -= delta;
            if (restante > 0) return NADA;
            liberar();
            return LIBERAR;
        }
        if (!youtube) return NADA;
        long antes = limite - usado;
        usado += Math.min(delta, 5000);
        long quedan = limite - usado;
        if (quedan <= 0) { bloquear(bloqueo); return BLOQUEAR; }
        if (antes > 5 * MIN && quedan <= 5 * MIN) return AVISO_5;
        if (antes > MIN && quedan <= MIN) return AVISO_1;
        return NADA;
    }

    void bloquear(long ms) { restante = ms; usado = 0; }
    void liberar() { restante = 0; usado = 0; }

    static String texto(long ms) {
        long m = (ms + MIN - 1) / MIN, h = m / 60;
        m %= 60;
        String hs = h == 1 ? "1 hora" : h + " horas";
        String ms2 = m == 1 ? "1 minuto" : m + " minutos";
        return h == 0 ? ms2 : m == 0 ? hs : hs + " y " + ms2;
    }

    static String cuenta(long ms) {
        long s = (ms + 999) / 1000;
        return String.format(java.util.Locale.ROOT, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
