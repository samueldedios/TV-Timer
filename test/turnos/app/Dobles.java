// SPDX-License-Identifier: GPL-3.0-or-later
// Las pantallas y conexiones de la app, sin dibujar ni conectar nada.
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.view.View;

/** Guarda si hay un bloqueo puesto y cuál es. */
final class PantallaBloqueo {
    static final class Pines {
        final Posicion pin = new Posicion();
    }

    static final class Intro extends View {
        boolean va;

        boolean empezo() {
            return va;
        }
    }

    static final class Posicion {
        int pos;
    }

    Object capa;
    Anfitrion dueno;
    Intro intro;
    final Pines pin = new Pines();
    final View opciones = new View();
    final AudioManager.OnAudioFocusChangeListener foco = null;
    int fase, tipoCapa;
    long quieto, puesta;
    boolean capaClara, manana;
    String armado = "";
    int veces;
    private final Control control;

    PantallaBloqueo(Control c) {
        control = c;
    }

    void mostrarCapa(Anfitrion a) {
        capa = this;
        dueno = a;
        tipoCapa = control.tipo;
        capaClara = control.capaClara();
        armado = control.armado();
        veces++;
        manana = control.tipo == Reglas.SUENO && control.reglas.manana(control.ahora());
    }

    void quitarCapa() {
        capa = null;
    }

    boolean ocupado() {
        return false;
    }

    String estadoCapa() {
        return "";
    }

    void actualizar() {}

    void descansar(Anfitrion a) {}

    void vigilar(Anfitrion a) {}

    void despertar() {}
}

final class AvisosEnPantalla {
    Anfitrion duenoBanner, duenoCrono, duenoPregunta;

    /** Se está preguntando al padre si sigue ahí. */
    boolean pregunta;

    AvisosEnPantalla(Control c) {}

    void preguntar(Anfitrion a, long ms) {
        pregunta = true;
    }

    void quitarPregunta() {
        pregunta = false;
    }

    void mostrarBanner(Anfitrion a, String s) {}

    void mostrarCuenta(Anfitrion a, long q, boolean grande) {}

    void cronometro(Anfitrion a, long q, boolean yt, boolean activo) {}

    void quitarBanner() {}

    void quitarCronometro() {}
}

final class Diagnostico {
    Diagnostico(Control c) {}

    void iniciarRegistro() {}

    void registrarCierres() {}
}

final class Capturas {
    Capturas(Control c) {}

    boolean activas() {
        return false;
    }

    void mirar(Bitmap b) {}
}

final class Mando {
    Mando(Control c) {}

    void revisar() {}

    void prepararVivo() {}

    void archivar(long dia, long zona) {}

    String nombreTv() {
        return "TV";
    }
}

/** Los ajustes de verdad, sin red: la prueba corrige la hora. */
final class Hora {
    static final int INTERNET = 0, TV = 1, MANUAL = 2;
    int fuente = TV;
    String zona = "";

    Hora(Control c) {}

    int fuente() {
        return fuente;
    }

    boolean propia() {
        return fuente != TV;
    }

    String zona() {
        return zona;
    }

    void revisar() {}
}

final class Clima {
    Clima(Control c) {}
}

final class Enlace {
    Enlace(Context c, Control k) {}

    void enviar(String app, int tipo) {}

    void evento(String tipo, String motivo, int minutos) {}
}

final class Panel {
    Panel(Context c, Control k) {}

    void enviar(String app, int tipo) {}

    void evento(String tipo, String motivo, int minutos) {}
}

final class Vigia {
    static boolean vivo = true;
}

final class Permisos {
    static boolean activa(Context c) {
        return true;
    }

    static boolean configurada(Context c, Datos d) {
        return true;
    }

    static boolean avisos(Context c) {
        return false;
    }
}

final class Avisos {}

final class Cubierta {
    static Anfitrion actual;

    static boolean puesta() {
        return false;
    }

    static void abrir(Anfitrion a) {}

    static void cerrar() {}
}

final class MainActivity {
    static boolean visible, dentro;
    static long toque;

    static boolean enAndroid() {
        return false;
    }

    static void cerrar() {
        visible = false;
    }
}

final class PinVista {
    final Pin pin = new Pin();

    boolean esReto() {
        return false;
    }

    boolean retoCorrecto() {
        return false;
    }
}

final class Idioma {
    static String elegido(Context c) {
        return "";
    }

    static String t(Context c, int id, Object... v) {
        return "";
    }
}

final class Ui {
    static final int SUAVE = 0;

    static void tema(boolean claro, int color) {}

    static Context tele(Context c) {
        return c;
    }

    static int dp(Context c, int x) {
        return x;
    }
}
