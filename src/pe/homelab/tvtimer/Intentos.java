package pe.homelab.tvtimer;

/** Límite de intentos de PIN, común a los ajustes y al bloqueo. Cada cinco errores (tres en las operaciones) la espera crece. */
final class Intentos {
    private static final int[] MINUTOS = {1, 5, 15, 30};
    int fallos, cada = 5;
    private long hasta;

    /** Segundos que faltan para volver a intentar; 0 si ya se puede. */
    int espera(long elapsed) { return elapsed >= hasta ? 0 : (int) ((hasta - elapsed) / 1000 + 1); }

    void mal(long elapsed) {
        if (++fallos % cada == 0) hasta = elapsed + MINUTOS[Math.min(MINUTOS.length, fallos / cada) - 1] * 60000L;
    }

    /** Errores que faltan para la próxima espera. */
    int quedan() { return cada - fallos % cada; }

    void bien() { fallos = 0; hasta = 0; }
}
