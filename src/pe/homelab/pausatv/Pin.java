package pe.homelab.pausatv;

/** Ingreso de PIN de 4 dígitos con las flechas o con los números del control. */
final class Pin {
    static final int ARRIBA = 1, ABAJO = 2, IZQ = 3, DER = 4, OK = 5;
    final int[] d = new int[4];
    int pos;

    void limpiar() { for (int i = 0; i < 4; i++) d[i] = 0; pos = 0; }

    /** Devuelve true cuando el PIN está completo. */
    boolean tecla(int t) {
        if (t == ARRIBA) d[pos] = (d[pos] + 1) % 10;
        else if (t == ABAJO) d[pos] = (d[pos] + 9) % 10;
        else if (t == IZQ) { if (pos > 0) pos--; }
        else if (t == DER) { if (pos < 3) pos++; }
        else if (t == OK) { if (pos == 3) return true; pos++; }
        return false;
    }

    boolean numero(int n) {
        d[pos] = n;
        if (pos == 3) return true;
        pos++;
        return false;
    }

    String valor() { return "" + d[0] + d[1] + d[2] + d[3]; }
}
