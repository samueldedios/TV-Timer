package pe.homelab.tvtimer;

/** Servicio que presta su ventana a Control. */
interface Anfitrion {
    android.content.Context contexto();
    int tipoVentana();
    void inicio();
    void atras();
}
