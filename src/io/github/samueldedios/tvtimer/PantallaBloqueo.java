// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.SystemClock;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.RelativeSizeSpan;
import android.util.Log;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;

/**
 * La pantalla de bloqueo: la dibuja, atiende el control remoto, la atenúa y la recupera si otra
 * ventana la tapa. Qué se bloquea y cuándo lo decide {@link Control} con {@link Reglas}. Solo se
 * usa desde el hilo principal.
 */
final class PantallaBloqueo {
    private final Control control;

    PantallaBloqueo(Control control) {
        this.control = control;
    }

    private String t(int id, Object... v) {
        return Idioma.t(control.contexto, id, v);
    }

    /** Además de tiempo extra: quitar el bloqueo y suspender la protección. */
    private static final long QUITAR = -1, SUSPENDER = -2;

    private static final long[] EXTRA = {
        15 * Reglas.MIN, 30 * Reglas.MIN, 60 * Reglas.MIN, QUITAR, SUSPENDER
    };
    Anfitrion dueno;
    FrameLayout capa;
    private TextView mensaje, tiempo, ayuda, falta, tituloHorario;
    private LinearLayout tarjetas;
    private int diaHorario;
    private String hoyHorario;
    private Ui.Globo globo;
    private Ui.Escena escena;

    /** Una escena por cada frase de k_frases, en el mismo orden. */
    private static final int[] JUEGOS = {
        R.raw.pelota,
        R.raw.pintar,
        R.raw.bicicleta,
        R.raw.patines,
        R.raw.libro,
        R.raw.baile,
        R.raw.pelota,
        R.raw.pintar,
        R.raw.bicicleta,
        R.raw.patines
    };

    private int desde;
    private TextView hora, fecha, grados;
    private View barraHora;
    private Ui.BarraViva barra;
    private LinearLayout centro;
    LinearLayout opciones;
    PinVista pin;
    int tipoCapa, opcion;
    private long ultimaTecla;
    private boolean pinMal;

    /**
     * El engranaje: ajustes abiertos desde un bloqueo. El bloqueo se aparta mientras se ven y
     * vuelve al salir.
     */
    private ImageView engranaje, cambiar;

    /** "¿Quién va a ver?", en lugar de todo lo que va debajo del encabezado. */
    Quienes quienes;

    /** Las apps de un niño que entró con tiempo; null mientras no toca. */
    private Bienvenida bienvenida;

    /** Abajo a la derecha: volver a elegir quién ve, y los ajustes. */
    private LinearLayout esquina;

    /** Abajo a la izquierda, en los círculos: si la protección está activa. */
    private TextView estado;

    /** El candado que tiene dibujado. */
    private boolean candadoCerrado;

    /** En la bienvenida, el botón elegido de la esquina: 0 cambiar, 1 ajustes. */
    private int botonEsquina = 1;

    private LinearLayout cuerpo;

    /** El candado de un adulto; null con cualquier otro bloqueo. */
    private Candado candado;

    /** Nombre, dirección y tiempos, al pie de los círculos. */
    private PieDeInicio datos;

    private TextView suspender;

    /** Qué botón del pie está elegido. */
    private static final int ADULTOS = 0, SUSPENSION = 1, ENGRANAJE = 2, CAMBIAR = 3;

    private int sitio;

    /** El PIN que se pide es para suspender la protección, no para elegir tiempo extra. */
    private boolean paraSuspender;

    Ui.Intro intro;

    /**
     * Cubierta negra que cuida la pantalla en bloqueos largos, y la hora tenue que lleva encima.
     */
    private FrameLayout reposo;

    private TextView horaTenue;
    private LinearLayout grupoTenue;
    int fase;
    long quieto;

    final AudioManager.OnAudioFocusChangeListener foco =
            new AudioManager.OnAudioFocusChangeListener() {
                @Override
                public void onAudioFocusChange(int c) {}
            };

    boolean capaClara;
    String armado = "";

    /** Se dibujó la mañana, en lugar de la noche. */
    boolean manana;

    /** Fuera de horario, pero de día: juegan en lugar de dormir. */
    private boolean espera;

    private boolean soloApp() {
        return tipoCapa == Reglas.APP || (tipoCapa == Reglas.MANIPULADO && !control.reglas.sinUso);
    }

    void mostrarCapa(Anfitrion a) {
        Context c = Ui.tele(a.contexto());
        capaClara = control.capaClara();
        armado = control.armado();
        manana = control.tipo == Reglas.SUENO && control.reglas.manana(control.ahora());
        espera = control.tipo == Reglas.SUENO && control.reglas.espera(control.ahora());
        Ui.tema(capaClara, control.colorTv());
        FrameLayout f = crearMarco(c);
        LinearLayout v = centro = new LinearLayout(c);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setGravity(Gravity.CENTER);
        ponerEncabezado(c, v);
        cuerpo = new LinearLayout(c);
        cuerpo.setOrientation(LinearLayout.VERTICAL);
        cuerpo.setGravity(Gravity.CENTER_HORIZONTAL);
        v.setClipChildren(false);
        v.addView(cuerpo, new LinearLayout.LayoutParams(-2, -2));
        ponerMensajes(c, cuerpo);
        ponerCajaHorario(c, cuerpo);
        ponerPin(c, cuerpo);
        ponerOpciones(c, cuerpo);
        ponerPie(c, cuerpo);
        candado = null;
        if (conCandado()) {
            candado = new Candado(c, control);
            v.addView(candado, new LinearLayout.LayoutParams(-2, -2));
        }
        quienes = new Quienes(c, control);
        v.addView(quienes, new LinearLayout.LayoutParams(-2, -2));
        f.addView(v, new FrameLayout.LayoutParams(-1, -1));
        datos = new PieDeInicio(c, control);
        // Entre "Protección activa" y el engranaje, aunque el TV tenga un nombre largo.
        FrameLayout.LayoutParams pd = new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM);
        pd.leftMargin = control.dp(225);
        pd.rightMargin = control.dp(225);
        pd.bottomMargin = control.dp(10);
        f.addView(datos, pd);
        ponerEsquina(c, f);
        ponerEntrada(c, f);
        ponerVentana(a, f);
        capa = f;
        anotarBloqueo(a);
        // Si el bloqueo es el mismo y solo se redibuja, sigue contando desde la última tecla.
        if (quieto == 0 || control.tipo != tipoCapa) quieto = SystemClock.elapsedRealtime();
        dueno = a;
        tipoCapa = control.tipo;
        f.requestFocus();
        control.audio.requestAudioFocus(
                foco, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN);
        control.pausar();
    }

    private boolean conCandado() {
        return control.tipo == Reglas.MANUAL && control.reglas.conCandado();
    }

    private void ponerEsquina(Context c, FrameLayout f) {
        bienvenida = null;
        botonEsquina = 1;
        esquina = new LinearLayout(c);
        int[] dibujos = {R.drawable.i_perfil, R.drawable.i_ajustes},
                dicen = {R.string.in_quien, R.string.ajustes};
        for (int i = 0; i < 2; i++) {
            final int cual = i;
            ImageView v = new ImageView(c);
            v.setImageResource(dibujos[i]);
            v.setContentDescription(t(dicen[i]));
            v.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View x) {
                            if (cual == 1) {
                                control.abrirAjustes();
                            } else {
                                control.elegirOtro();
                                actualizar();
                            }
                        }
                    });
            v.setFocusable(false);
            LinearLayout.LayoutParams p =
                    new LinearLayout.LayoutParams(control.dp(52), control.dp(50));
            p.leftMargin = control.dp(10);
            esquina.addView(v, p);
        }
        FrameLayout.LayoutParams p =
                new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.RIGHT);
        p.rightMargin = control.dp(48);
        p.bottomMargin = control.dp(12);
        f.addView(esquina, p);
        estado = Ui.texto(c, "", 15, Ui.TINTA, true);
        estado.setTypeface(Ui.redonda(c));
        estado.setPadding(control.dp(14), control.dp(6), control.dp(14), control.dp(6));
        estado.setCompoundDrawablePadding(control.dp(7));
        estado.setGravity(Gravity.CENTER_VERTICAL);
        estado.setFocusable(false);
        estado.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View x) {
                        quienes.verEstado();
                        actualizar();
                    }
                });
        FrameLayout.LayoutParams pe =
                new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.LEFT);
        pe.leftMargin = control.dp(54);
        pe.bottomMargin = control.dp(20);
        f.addView(estado, pe);
    }

    /** elige: se ven los círculos; ve: las apps de un niño. */
    private void actualizarEsquina(boolean elige, boolean ve) {
        esquina.setVisibility(
                fase == 0
                                && (ve
                                        || (elige
                                                && intro == null
                                                && !quienes.conPin()
                                                && !quienes.conTurno()
                                                && !quienes.conReglas()))
                        ? View.VISIBLE
                        : View.GONE);
        esquina.getChildAt(0).setVisibility(ve ? View.VISIBLE : View.GONE);
        estado.setVisibility(ve ? View.GONE : esquina.getVisibility());
        // En rojo y con el candado abierto si falta un permiso o si un padre la desactivó.
        boolean permisos = Permisos.activa(control.contexto),
                activa = permisos && control.padreHasta() == 0;
        estado.setText(
                t(activa ? R.string.activa : permisos ? R.string.tu_estado : R.string.in_inactiva));
        GradientDrawable fondo = Ui.caja(control.contextoTele, activa ? Ui.BIEN : Ui.FALLA, 14);
        if (quienes.enEstado()) fondo.setStroke(control.dp(3), Ui.LUZ);
        estado.setBackground(fondo);
        if (activa != candadoCerrado || estado.getCompoundDrawables()[0] == null) {
            candadoCerrado = activa;
            Drawable d =
                    control.contextoTele
                            .getDrawable(
                                    activa ? R.drawable.i_candado : R.drawable.i_candado_abierto)
                            .mutate();
            d.setColorFilter(estado.getCurrentTextColor(), PorterDuff.Mode.SRC_IN);
            d.setBounds(0, 0, control.dp(18), control.dp(18));
            estado.setCompoundDrawables(d, null, null, null);
        }
        boolean foco = ve ? bienvenida.enEsquina() : quienes.enEsquina();
        for (int i = 0; i < 2; i++) {
            ImageView v = (ImageView) esquina.getChildAt(i);
            boolean es = foco && i == (ve ? botonEsquina : 1);
            v.setBackground(
                    es
                            ? Ui.boton(control.contextoTele, Ui.LUZ, Ui.LUZ2)
                            : Ui.boton(control.contextoTele, Ui.BOTON, Ui.BOTON2));
            v.setPadding(control.dp(12), control.dp(10), control.dp(12), control.dp(14));
            v.setColorFilter(es ? Ui.TINTA : Ui.TEXTO);
        }
    }

    /** Alguien está escribiendo o acaba de elegir: no conviene redibujar. */
    boolean ocupado() {
        return quienes.ocupado() || (bienvenida != null && bienvenida.ocupado());
    }

    private void teclaBienvenida(int k) {
        if (bienvenida == null || bienvenida.tecla(k)) return;
        if (k == KeyEvent.KEYCODE_BACK) {
            control.elegirOtro();
        } else if (k == KeyEvent.KEYCODE_MENU || k == KeyEvent.KEYCODE_SETTINGS) {
            control.abrirAjustes();
        } else if (bienvenida.enEsquina()) {
            if (k == KeyEvent.KEYCODE_DPAD_LEFT) botonEsquina = 0;
            if (k == KeyEvent.KEYCODE_DPAD_RIGHT) botonEsquina = 1;
            if (!PinVista.esOk(k)) return;
            if (botonEsquina == 1) control.abrirAjustes();
            else control.elegirOtro();
        }
    }

    /** El fondo, que recibe las teclas, los toques y el puntero antes que nada. */
    private FrameLayout crearMarco(Context c) {
        FrameLayout f =
                new FrameLayout(c) {
                    @Override
                    public boolean dispatchKeyEvent(KeyEvent e) {
                        return tecla(e) || super.dispatchKeyEvent(e);
                    }

                    @Override
                    public boolean dispatchTouchEvent(MotionEvent e) {
                        pin.puntero();
                        quienes.pin.puntero();
                        if (intro != null) {
                            intro.terminar();
                            return true;
                        }
                        if (fase > 0) {
                            if (e.getAction() == MotionEvent.ACTION_UP) despertar();
                            return true;
                        }
                        if (control.ingreso.pregunta
                                || control.ingreso.bienvenida
                                || pin.getVisibility() == VISIBLE
                                || opciones.getVisibility() == VISIBLE) {
                            super.dispatchTouchEvent(e);
                            return true;
                        }
                        if (e.getAction() == MotionEvent.ACTION_UP) {
                            sitio =
                                    toca(engranaje, e)
                                            ? ENGRANAJE
                                            : toca(suspender, e)
                                                    ? SUSPENSION
                                                    : toca(cambiar, e) ? CAMBIAR : ADULTOS;
                            pulsar(KeyEvent.KEYCODE_DPAD_CENTER);
                        }
                        return true;
                    }

                    @Override
                    public boolean dispatchGenericMotionEvent(MotionEvent e) {
                        if (e.isFromSource(InputDevice.SOURCE_CLASS_POINTER)) {
                            pin.puntero();
                            quienes.pin.puntero();
                            if (fase > 0) despertar();
                        }
                        return super.dispatchGenericMotionEvent(e);
                    }
                };
        f.setBackgroundColor(Ui.FONDO);
        View franja = new View(c);
        franja.setBackgroundColor(Ui.TV);
        f.addView(franja, new FrameLayout.LayoutParams(-1, control.dp(8), Gravity.TOP));
        f.setFocusable(true);
        f.setFocusableInTouchMode(true);
        return f;
    }

    private static boolean toca(View v, MotionEvent e) {
        Rect q = new Rect();
        return v.getVisibility() == View.VISIBLE
                && v.getGlobalVisibleRect(q)
                && q.contains((int) e.getX(), (int) e.getY());
    }

    /** "Suspender 3 h", con el tiempo elegido en los ajustes. */
    private String textoSuspender() {
        return t(R.string.su_boton, Equipo.breve(control.suspension()));
    }

    /** El logo, la hora, la fecha y la temperatura. */
    private void ponerEncabezado(Context c, LinearLayout v) {
        // Encabezado: a la izquierda, la marca; a la derecha, la hora. Mismo ancho que el
        // contenido.
        LinearLayout cuando = new LinearLayout(c);
        barraHora = cuando;
        cuando.setGravity(Gravity.CENTER_VERTICAL);
        cuando.addView(Ui.logo(c), new LinearLayout.LayoutParams(control.dp(180), control.dp(36)));
        cuando.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1));
        LinearLayout reloj = new LinearLayout(c);
        reloj.setOrientation(LinearLayout.VERTICAL);
        reloj.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        // Con la temperatura son tres renglones: sobresalen un poco del alto del encabezado.
        cuando.setClipChildren(false);
        cuando.addView(reloj, new LinearLayout.LayoutParams(-2, control.dp(72)));
        hora = texto(c, reloj, 40, Ui.TEXTO);
        fecha = texto(c, reloj, 14, Ui.SUAVE);
        // La temperatura, con su termómetro, debajo de la fecha.
        grados = texto(c, reloj, 13, Ui.TEXTO);
        Drawable termometro = c.getDrawable(R.drawable.i_grados).mutate();
        termometro.setColorFilter(Ui.ACENTO, PorterDuff.Mode.SRC_IN);
        termometro.setBounds(0, 0, control.dp(16), control.dp(16));
        grados.setCompoundDrawables(termometro, null, null, null);
        grados.setCompoundDrawablePadding(control.dp(3));
        for (TextView x : new TextView[] {hora, fecha, grados}) {
            x.setGravity(Gravity.END);
            x.setIncludeFontPadding(false);
        }
        // Las cifras no bajan de la línea: ese hueco lo aprovecha la fecha.
        ((LinearLayout.LayoutParams) fecha.getLayoutParams()).topMargin = control.dp(-9);
        // Cifras del mismo ancho, para que nada se mueva cada segundo.
        hora.setFontFeatureSettings("tnum");
        for (TextView x : new TextView[] {hora, fecha, grados}) {
            x.setTypeface(Ui.redonda(c));
        }
        fecha.setPadding(0, 0, 0, 0);
        hora.setPadding(0, 0, 0, 0);
        grados.setPadding(0, 0, 0, 0);
        v.addView(cuando, new LinearLayout.LayoutParams(control.dp(852), control.dp(66)));
    }

    /** El personaje, su globo y cuánto falta. */
    private void ponerMensajes(Context c, LinearLayout v) {
        LinearLayout fila = new LinearLayout(c);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        escena = crearEscena(c);
        fila.addView(escena, new LinearLayout.LayoutParams(control.dp(440), control.dp(253)));
        LinearLayout lado = new LinearLayout(c);
        lado.setOrientation(LinearLayout.VERTICAL);
        globo = new Ui.Globo(c);
        // Alto fijo, para que nada se mueva al cambiar de frase.
        globo.setMinLines(
                control.tipo == Reglas.CICLO
                                || control.tipo == Reglas.TV
                                || control.tipo == Reglas.APP
                                || !control.nombreDelNino().isEmpty()
                        ? 3
                        : 2);
        lado.addView(globo, new LinearLayout.LayoutParams(-1, -2));
        falta = texto(c, lado, 26, Ui.ACENTO);
        falta.setFontFeatureSettings("tnum");
        barra = new Ui.BarraViva(c);
        LinearLayout.LayoutParams pb = new LinearLayout.LayoutParams(-1, control.dp(22));
        pb.leftMargin = control.dp(14);
        lado.addView(barra, pb);
        mensaje =
                texto(
                        c,
                        lado,
                        control.tipo == Reglas.MANUAL || control.tipo == Reglas.MANIPULADO
                                ? 24
                                : 20,
                        control.tipo == Reglas.MANUAL || control.tipo == Reglas.MANIPULADO
                                ? Ui.ACENTO
                                : Ui.TEXTO);
        tiempo = texto(c, lado, 17, Ui.SUAVE);
        for (TextView x : new TextView[] {falta, mensaje, tiempo}) {
            x.setPadding(control.dp(14), control.dp(5), control.dp(14), control.dp(5));
            x.setTypeface(Ui.redonda(c));
            x.setGravity(Gravity.START);
        }
        LinearLayout.LayoutParams pl = new LinearLayout.LayoutParams(control.dp(400), -2);
        pl.leftMargin = control.dp(12);
        fila.addView(lado, pl);
        LinearLayout.LayoutParams pf = new LinearLayout.LayoutParams(-2, -2);
        pf.bottomMargin = control.dp(10);
        v.addView(fila, pf);
    }

    /** La animación que corresponde al motivo del bloqueo. */
    private Ui.Escena crearEscena(Context c) {
        if (manana) {
            // En el orden en que se hace, y al final, a dónde se va.
            return new Ui.Escena(
                    c,
                    R.raw.levantar,
                    R.raw.desayuno,
                    R.raw.dientes,
                    hayColegio() ? R.raw.colegio : R.raw.pelota);
        }
        if (!espera && (control.tipo == Reglas.SUENO || control.tipo == Reglas.MANIPULADO)) {
            return new Ui.Escena(c, control.tipo == Reglas.SUENO ? R.raw.dormir : R.raw.candado);
        }
        // Empieza en una frase distinta cada vez. El bloqueo de un adulto muestra primero el
        // candado.
        int n = JUEGOS.length, x = control.tipo == Reglas.MANUAL ? 1 : 0;
        int[] r = new int[n + x];
        desde = (int) (SystemClock.uptimeMillis() / 1000 % n);
        r[0] = R.raw.candado;
        for (int i = 0; i < n; i++) r[i + x] = JUEGOS[(desde + i) % n];
        return new Ui.Escena(c, r);
    }

    /** Lugar del horario; lo llena ponerHorario. */
    private void ponerCajaHorario(Context c, LinearLayout v) {
        tituloHorario = texto(c, v, 16, Ui.SUAVE);
        tituloHorario.setTypeface(Ui.redonda(c));
        tituloHorario.setPadding(control.dp(14), 0, control.dp(14), control.dp(5));
        tarjetas = new LinearLayout(c);
        LinearLayout.LayoutParams ph = new LinearLayout.LayoutParams(-2, -2);
        ph.bottomMargin = control.dp(12);
        v.addView(tarjetas, ph);
        diaHorario = -1;
    }

    /** PIN u operación. Al encender el TV aparece ya abierto, salvo que antes se elija quién ve. */
    private void ponerPin(Context c, LinearLayout v) {
        pin =
                new PinVista(
                        c,
                        control.reto(false),
                        new PinVista.Teclado() {
                            @Override
                            public void tecla(int k) {
                                pulsar(k);
                            }
                        });
        if (!control.reglas.manual) control.encendido = false;
        pin.setVisibility(control.encendido && !control.conIngreso() ? View.VISIBLE : View.GONE);
        pinMal = false;
        v.addView(pin);
    }

    /** Botones de tiempo extra, ocultos hasta acertar el PIN. */
    private void ponerOpciones(Context c, LinearLayout v) {
        opciones = new LinearLayout(c);
        opciones.setGravity(Gravity.CENTER);
        opciones.setVisibility(View.GONE);
        for (int i = 0; i < EXTRA.length; i++) {
            final int cual = i;
            long x = EXTRA[i];
            TextView o = texto(c, opciones, 20, Ui.TEXTO);
            o.setText(
                    x == SUSPENDER
                            ? textoSuspender()
                            : x < 0 ? t(R.string.quitar_bloqueo) : "+" + x / Reglas.MIN + " min");
            o.setTypeface(Ui.redonda(c));
            o.setPadding(control.dp(20), control.dp(12), control.dp(20), control.dp(16));
            ((LinearLayout.LayoutParams) o.getLayoutParams())
                    .setMargins(control.dp(6), 0, control.dp(6), 0);
            o.setFocusable(false);
            o.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            opcion = cual;
                            pulsar(KeyEvent.KEYCODE_DPAD_CENTER);
                        }
                    });
        }
        v.addView(opciones);
    }

    /** El botón de los padres, el de suspender y el engranaje. */
    private void ponerPie(Context c, LinearLayout v) {
        LinearLayout pie = new LinearLayout(c);
        pie.setGravity(Gravity.CENTER_VERTICAL);
        v.addView(pie, new LinearLayout.LayoutParams(-2, -2));
        ayuda = texto(c, pie, 17, Ui.TEXTO);
        suspender = texto(c, pie, 17, Ui.TEXTO);
        suspender.setText(textoSuspender());
        suspender.setTypeface(Ui.redonda(c));
        ((LinearLayout.LayoutParams) suspender.getLayoutParams()).leftMargin = control.dp(10);
        engranaje = new ImageView(c);
        engranaje.setImageResource(R.drawable.i_ajustes);
        engranaje.setContentDescription(t(R.string.ajustes));
        LinearLayout.LayoutParams pg =
                new LinearLayout.LayoutParams(control.dp(56), control.dp(51));
        pg.leftMargin = control.dp(10);
        pie.addView(engranaje, pg);
        cambiar = new ImageView(c);
        cambiar.setImageResource(R.drawable.i_perfil);
        cambiar.setContentDescription(t(R.string.in_quien));
        LinearLayout.LayoutParams pc =
                new LinearLayout.LayoutParams(control.dp(56), control.dp(51));
        pc.leftMargin = control.dp(10);
        pie.addView(cambiar, pc);
        sitio = ADULTOS;
        paraSuspender = false;
        ayuda.setTypeface(Ui.redonda(c));
    }

    /** La entrada animada, una vez por encendido. */
    private void ponerEntrada(Context c, FrameLayout f) {
        if (control.faltaIntro && control.encendido && Ui.Intro.permitida(c)) {
            final FrameLayout marco = f;
            intro =
                    new Ui.Intro(
                            c,
                            control.energia,
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (intro == null) return;
                                    marco.removeView(intro);
                                    intro = null;
                                    control.faltaIntro = false;
                                    if (capa == marco) actualizar();
                                }
                            });
            f.addView(intro, new FrameLayout.LayoutParams(-1, -1));
        }
    }

    /** Pone la vista encima de todo, según lo que permita la edición. */
    private void ponerVentana(Anfitrion a, FrameLayout f) {
        WindowManager.LayoutParams lp =
                new WindowManager.LayoutParams(
                        -1,
                        -1,
                        a.tipoVentana(),
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                                | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                        PixelFormat.OPAQUE);
        lp.setTitle("TV Timer");
        control.wm(a).addView(f, lp);
    }

    /** Deja constancia en el registro y guarda desde cuándo está bloqueado. */
    private void anotarBloqueo(Anfitrion a) {
        puesta = SystemClock.elapsedRealtime();
        Registro.nota(
                "aparece el bloqueo: "
                        + Reglas.MOTIVOS[control.tipo]
                        + ", en "
                        + a.getClass().getSimpleName()
                        + (control.encendido ? ", por encendido" : ""));
        if (control.tipo != control.datos.prefs.getInt("bloqueoTipo", -1)
                || !control.datos.prefs.contains("bloqueoDesde")) {
            control.datos
                    .prefs
                    .edit()
                    .putInt("bloqueoTipo", control.tipo)
                    .putLong("bloqueoDesde", control.ahora())
                    .apply();
        }
    }

    private static final int TENUE = 0xFF46525B;

    int minutosReposo() {
        return control.datos.prefs.getInt("reposo", 2);
    }

    /**
     * Cuida la pantalla si nadie toca el control. Primero la deja negra con la hora tenue, que
     * cambia de lugar cada minuto; después, negra del todo, y pide el apagado al TV. El negro apaga
     * los puntos en OLED y baja la luz en LED con atenuación por zonas.
     */
    void descansar(Anfitrion a) {
        if (capa == null) return;
        long e = SystemClock.elapsedRealtime();
        if (intro != null || !control.energia.isInteractive()) quieto = e;
        int x = Equipo.reposo(e - quieto, minutosReposo());
        if (x == 0) {
            if (fase > 0) despertar();
            return;
        }
        if (reposo == null) {
            final FrameLayout r = reposo = new FrameLayout(control.contextoTele);
            r.setBackgroundColor(0xFF000000);
            horaTenue = new TextView(control.contextoTele);
            horaTenue.setTypeface(Ui.redonda(control.contextoTele));
            horaTenue.setTextSize(20);
            horaTenue.setTextColor(TENUE);
            horaTenue.setPadding(control.dp(18), 0, 0, 0);
            // Icono en negativo: solo trazos encendidos sobre negro.
            ImageView n = new ImageView(control.contextoTele);
            n.setImageResource(R.drawable.icono_negativo);
            n.setColorFilter(TENUE);
            grupoTenue = new LinearLayout(control.contextoTele);
            grupoTenue.setGravity(Gravity.CENTER_VERTICAL);
            grupoTenue.addView(n, new LinearLayout.LayoutParams(control.dp(101), control.dp(110)));
            grupoTenue.addView(horaTenue, new LinearLayout.LayoutParams(-2, -2));
            r.addView(grupoTenue, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.LEFT));
            capa.addView(r, new FrameLayout.LayoutParams(-1, -1));
            r.setAlpha(x == 2 ? 1 : 0);
            // Al terminar se oculta lo de abajo, y con eso se detienen las animaciones.
            r.animate()
                    .alpha(1)
                    .setDuration(2000)
                    .withEndAction(
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (reposo != r) return;
                                    centro.setVisibility(View.INVISIBLE);
                                    datos.setVisibility(View.GONE);
                                    esquina.setVisibility(View.GONE);
                                    estado.setVisibility(View.GONE);
                                }
                            });
        }
        if (x == 1) {
            SpannableString s =
                    new SpannableString(
                            control.horaTexto(control.ahora())
                                    + "\n"
                                    + mensaje.getText()
                                    + (hoyHorario == null
                                            ? ""
                                            : "\n" + t(R.string.h_hoy, hoyHorario)));
            int min = control.minutoDelDia(control.ahora());
            s.setSpan(new RelativeSizeSpan(1.9f), 0, Equipo.sinSufijo(min).length(), 0);
            horaTenue.setText(s);
            grupoTenue.setTranslationX(
                    control.dp(48)
                            + Equipo.lugar(e / 60000, false)
                                    * Math.max(
                                            0,
                                            capa.getWidth()
                                                    - control.dp(96)
                                                    - grupoTenue.getWidth()));
            grupoTenue.setTranslationY(
                    control.dp(27)
                            + Equipo.lugar(e / 60000, true)
                                    * Math.max(
                                            0,
                                            capa.getHeight()
                                                    - control.dp(54)
                                                    - grupoTenue.getHeight()));
        }
        if (x == fase) return;
        fase = x;
        if (x == 2) {
            grupoTenue.setVisibility(View.GONE);
            if (!a.apagar()) {
                Log.i("TVTimer", "este servicio no puede apagar el TV; queda en negro");
            }
        }
    }

    void despertar() {
        quieto = SystemClock.elapsedRealtime();
        if (fase == 0 || capa == null) return;
        fase = 0;
        centro.setVisibility(View.VISIBLE);
        if (reposo != null) {
            reposo.animate().cancel();
            capa.removeView(reposo);
            reposo = null;
        }
        actualizar();
    }

    private String hora(int m) {
        return Equipo.hora(m);
    }

    private String franja(int[] g) {
        if (g[4] == 0) return t(R.string.h_nada);
        if (g[2] == 0 && g[3] == 1440) return t(R.string.h_todo);
        return g[2] == 0
                ? t(R.string.h_hasta, hora(g[3]))
                : g[3] == 1440
                        ? t(R.string.h_desde, hora(g[2]))
                        : t(R.string.h_de, hora(g[2]), hora(g[3]));
    }

    private String nombreDia(int d) {
        Locale l = new Locale(t(R.string.k_codigo));
        SimpleDateFormat f = new SimpleDateFormat("EEE", l);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        // El 5 de enero de 1970 fue lunes.
        String s = f.format(new Date((d + 4) * Reglas.DIA)).replace(".", "");
        return s.substring(0, 1).toUpperCase(l) + s.substring(1);
    }

    /** En inglés los días van siempre con mayúscula. */
    private String minuscula(String d) {
        Locale l = new Locale(t(R.string.k_codigo));
        return l.getLanguage().equals("en") ? d : d.toLowerCase(l);
    }

    /** Una tarjeta por cada grupo de días con el mismo horario; la de hoy va resaltada. */
    private void ponerHorario(int hoy) {
        tarjetas.removeAllViews();
        List<int[]> s = control.reglas.semanal(tipoCapa == Reglas.APP ? control.app : null);
        for (int[] g : s) {
            boolean es = hoy >= g[0] && hoy <= g[1];
            String f = franja(g), lim = g[4] > 0 ? "  \u00b7  " + Equipo.breve(g[4]) : "";
            if (es) hoyHorario = f + lim;
            String n =
                    g[0] == 0 && g[1] == 6
                            ? t(R.string.h_dias)
                            : g[0] == g[1]
                                    ? nombreDia(g[0])
                                    : t(R.string.h_de, nombreDia(g[0]), minuscula(nombreDia(g[1])));
            tarjeta(n + (s.size() > 4 ? lim.replace("  ", " ") : lim), f, es, s.size() > 4);
        }
        // Sin horario ni límite se muestra lo visto hoy.
        if (s.size() == 1 && s.get(0)[2] == 0 && s.get(0)[3] == 1440 && s.get(0)[4] < 0) {
            tarjetas.removeAllViews();
            hoyHorario = null;
            long y = 0;
            String mas = null;
            for (Map.Entry<String, Long> u : control.reglas.usado.entrySet()) {
                if (Control.esYoutube(u.getKey())) {
                    y += u.getValue();
                } else if (!u.getKey().equals(control.contexto.getPackageName())
                        && (mas == null || u.getValue() > Reglas.de(control.reglas.usado, mas))) {
                    mas = u.getKey();
                }
            }
            tarjeta(
                    t(R.string.usado_hoy),
                    Equipo.breve((int) (control.reglas.usadoTv / Reglas.MIN)),
                    false,
                    false);
            if (y >= Reglas.MIN) {
                tarjeta("YouTube", Equipo.breve((int) (y / Reglas.MIN)), false, false);
            }
            if (mas != null && Reglas.de(control.reglas.usado, mas) >= Reglas.MIN) {
                tarjeta(
                        control.nombre(mas),
                        Equipo.breve((int) (Reglas.de(control.reglas.usado, mas) / Reglas.MIN)),
                        false,
                        false);
            }
            tarjeta(t(R.string.h_titulo), t(R.string.h_todo), false, false);
        }
    }

    private void tarjeta(String arriba, String abajo, boolean hoy, boolean chica) {
        LinearLayout x = new LinearLayout(control.contextoTele);
        x.setOrientation(LinearLayout.VERTICAL);
        x.setGravity(Gravity.CENTER_HORIZONTAL);
        x.setPadding(control.dp(8), control.dp(6), control.dp(8), control.dp(8));
        x.setMinimumWidth(control.dp(chica ? 116 : 196));
        GradientDrawable b = Ui.caja(control.contextoTele, Ui.TARJETA, 14);
        if (hoy) b.setStroke(control.dp(2), Ui.ACENTO);
        x.setBackground(b);
        for (int i = 0; i < 2; i++) {
            TextView y =
                    texto(
                            control.contextoTele,
                            x,
                            chica ? (i == 0 ? 13 : 15) : (i == 0 ? 15 : 18),
                            i == 0 ? (hoy ? Ui.ACENTO : Ui.SUAVE) : Ui.TEXTO);
            y.setText(i == 0 ? arriba : abajo);
            y.setPadding(0, 0, 0, 0);
            y.setMaxLines(1);
            y.setEllipsize(TextUtils.TruncateAt.END);
            y.setMaxWidth(control.dp(chica ? 116 : 210));
            y.setTypeface(Ui.redonda(control.contextoTele));
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = p.rightMargin = control.dp(4);
        tarjetas.addView(x, p);
    }

    private TextView texto(Context c, LinearLayout v, int sp, int color) {
        TextView t = new TextView(c);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(control.dp(14), control.dp(10), control.dp(14), control.dp(10));
        // En una columna, addView sin medidas estira el texto a todo el ancho.
        v.addView(t, new LinearLayout.LayoutParams(-2, -2));
        return t;
    }

    void quitarCapa() {
        if (capa == null) return;
        Registro.nota(
                "se retira el bloqueo: "
                        + Reglas.MOTIVOS[tipoCapa]
                        + ", ahora toca "
                        + Reglas.MOTIVOS[control.tipo]);
        try {
            control.wm(dueno).removeViewImmediate(capa);
        } catch (RuntimeException e) {
            Registro.error("quitar", e);
        }
        capa = null;
        dueno = null;
        intro = null;
        reposo = null;
        fase = 0;
        Ui.tema(control.claro(), control.colorTv());
    }

    private String reapertura(long t, boolean abre) {
        long d =
                Reglas.div(t + control.reglas.zona, Reglas.DIA)
                        - Reglas.div(control.ahora() + control.reglas.zona, Reglas.DIA);
        String h = control.horaTexto(t);
        if (d <= 0) return t(abre ? R.string.abre_hoy : R.string.vuelve_hoy, h);
        if (d == 1) return t(abre ? R.string.abre_manana : R.string.vuelve_manana, h);
        return Idioma.n(control.contexto, R.plurals.vuelve_dias, (int) d, (int) d, h);
    }

    private String frase(int i) {
        String[] f = Idioma.de(control.contexto).getStringArray(R.array.k_frases);
        return f[(desde + i) % f.length];
    }

    void actualizar() {
        Ui.tema(capaClara, control.colorTv());
        long t = control.ahora(),
                e = SystemClock.elapsedRealtime(),
                hasta =
                        control.reglas.abre(
                                t, control.tipo, control.tipo == Reglas.APP ? control.app : null);
        actualizarReloj(t);
        // Mueve el contenido unos puntos cada minuto para no marcar la pantalla en bloqueos largos.
        long min = e / 60000;
        centro.setTranslationX(control.dp((int) (min % 5 - 2) * 6));
        centro.setTranslationY(control.dp((int) (min / 5 % 5 - 2) * 3));
        boolean elige = control.ingreso.pregunta,
                ve = !elige && control.ingreso.bienvenida && control.tipo == Reglas.MANUAL;
        if (ve && bienvenida == null) {
            bienvenida = new Bienvenida(capa.getContext(), control);
            centro.addView(bienvenida, new LinearLayout.LayoutParams(-2, -2));
        } else if (!ve && bienvenida != null) {
            centro.removeView(bienvenida);
            bienvenida = null;
        }
        actualizarEsquina(elige, ve);
        // Con el candado no hay nada más en pantalla, hasta que un adulto pide su código.
        boolean cerrado =
                candado != null
                        && pin.getVisibility() != View.VISIBLE
                        && opciones.getVisibility() != View.VISIBLE;
        if (candado != null) candado.setVisibility(cerrado ? View.VISIBLE : View.GONE);
        cuerpo.setVisibility(elige || ve || cerrado ? View.GONE : View.VISIBLE);
        quienes.setVisibility(elige ? View.VISIBLE : View.GONE);
        // Con la entrada del encendido encima, los círculos esperan a que termine.
        if (elige && intro == null) {
            quienes.entrar();
        } else {
            quienes.ocultar();
        }
        datos.setVisibility(elige && !quienes.conReglas() ? View.VISIBLE : View.GONE);
        if (elige) {
            datos.actualizar();
            datos.setTranslationX(centro.getTranslationX());
            barraHora.setVisibility(View.VISIBLE);
            mensaje.setText(t(R.string.in_quien));
            quienes.actualizar(e);
            return;
        }
        if (ve) {
            barraHora.setVisibility(View.VISIBLE);
            mensaje.setText(t(R.string.ni_elige));
            bienvenida.actualizar(t);
            return;
        }
        if (cerrado) {
            barraHora.setVisibility(View.VISIBLE);
            mensaje.setText(t(R.string.ca_titulo));
            candado.actualizar(t, hasta);
            return;
        }
        String s = motivo(t), m;
        if (control.tipo == Reglas.MANUAL
                && control.encendido
                && pin.getVisibility() == View.VISIBLE) {
            m = t(pin.esReto() ? R.string.k_encender_op : R.string.k_encender);
        } else if (control.tipo == Reglas.MANUAL || hasta < 0) {
            m = t(R.string.pide_adulto);
        } else {
            m = reapertura(hasta, control.tipo == Reglas.SUENO);
        }
        // Los niños leen el globo; el detalle va debajo.
        globo.setText(saludo(s));
        mensaje.setText(m);
        falta.setVisibility(hasta > t ? View.VISIBLE : View.GONE);
        if (hasta > t) falta.setText(t(R.string.abre_en, Motor.cuenta(hasta - t)));
        // Solo el descanso de YouTube tiene una duración conocida. Si termina de noche, abre por la
        // mañana y la barra no aplica.
        barra.setVisibility(
                control.tipo == Reglas.CICLO && hasta == t + control.reglas.motor.restante
                        ? View.VISIBLE
                        : View.GONE);
        barra.poner(
                control.reglas.motor.restante
                        / (float)
                                Math.max(
                                        control.reglas.motor.total > 0
                                                ? control.reglas.motor.total
                                                : control.reglas.motor.bloqueo,
                                        1));
        // Por qué está bloqueado. El descanso ya lo dice con la barra, y dormir, con el globo.
        long desde = control.datos.prefs.getLong("bloqueoDesde", t);
        tiempo.setText(
                control.tipo != Reglas.MANUAL
                        ? s
                        : control.encendido
                                ? t(R.string.h_encendido)
                                : t(R.string.h_desde_las, control.horaTexto(desde)));
        tiempo.setVisibility(
                control.tipo == Reglas.CICLO
                                || control.tipo == Reglas.SUENO
                                || control.tipo == Reglas.MANIPULADO
                        ? View.GONE
                        : View.VISIBLE);
        boolean p = pin.getVisibility() == View.VISIBLE,
                o = opciones.getVisibility() == View.VISIBLE;
        if ((o || (p && (!control.encendido || control.conIngreso())))
                && e - ultimaTecla > (p && pin.esReto() ? 90000 : 20000)) {
            pin.setVisibility(View.GONE);
            opciones.setVisibility(View.GONE);
            p = o = false;
        }
        barraHora.setVisibility(p && pin.esReto() && pin.conNumeros() ? View.GONE : View.VISIBLE);
        actualizarHorario(t, p, o);
        actualizarAyuda(e, p, o);
        actualizarOpciones();
    }

    private void actualizarReloj(long t) {
        int min = control.minutoDelDia(t);
        String hm = Equipo.sinSufijo(min),
                sg =
                        String.format(Locale.ROOT, ":%02d", Reglas.div(t, 1000) % 60)
                                + Equipo.sufijo(min);
        // Los segundos van más pequeños: se lee primero la hora.
        SpannableString reloj = new SpannableString(hm + sg);
        reloj.setSpan(new RelativeSizeSpan(.55f), hm.length(), hm.length() + sg.length(), 0);
        hora.setText(reloj);
        control.clima.refrescar();
        String g = control.clima.texto();
        grados.setText(g);
        grados.setVisibility(g.length() == 0 ? View.GONE : View.VISIBLE);
        hora.setTextSize(g.length() == 0 ? 40 : 32);
        // Así el tercer renglón no toca el globo, que en algunos bloqueos empieza justo debajo.
        ((View) hora.getParent()).setTranslationY(g.length() == 0 ? 0 : -control.dp(5));
        fecha.setText(control.fechaTexto(t));
    }

    /** Por qué está bloqueado, en pocas palabras. */
    private String motivo(long t) {
        if (control.tipo == Reglas.MANUAL) return t(R.string.tv_bloqueado);
        if (control.tipo == Reglas.CICLO) return t(R.string.fin_youtube);
        if (control.tipo == Reglas.SUENO) return t(R.string.hora_dormir);
        if (control.tipo == Reglas.TV) return t(R.string.fin_tv);
        if (control.tipo == Reglas.APP) {
            return t(
                    control.reglas.limiteApp(t, control.app) == 0
                            ? R.string.app_bloqueada
                            : R.string.fin_app,
                    control.nombre(control.app));
        }
        if (control.tipo == Reglas.MANIPULADO) return t(R.string.permiso_quitado);
        return "";
    }

    /** Lo que dice el personaje. Con el modo hijos, llama por su nombre al que inició. */
    private String saludo(String motivo) {
        if (manana) return buenosDias(escena.actual());
        if (espera) {
            return nombrar(R.string.k_espera, R.string.k_espera_n) + "\n" + frase(escena.actual());
        }
        if (control.tipo == Reglas.SUENO) return nombrar(R.string.k_dormir, R.string.k_dormir_n);
        if (control.tipo == Reglas.MANUAL) {
            int i = escena.actual();
            if (i == 0) {
                return control.encendido
                        ? nombrar(R.string.k_hola, R.string.in_hola)
                        : nombrar(R.string.k_adulto, R.string.k_adulto_n);
            }
            String q = control.nombreDelNino();
            return (q.isEmpty() ? "" : t(R.string.k_llamar, q) + "\n") + frase(i - 1);
        }
        if (control.tipo == Reglas.TV || control.tipo == Reglas.APP) {
            return nombrar(R.string.k_hoy, R.string.k_hoy_n) + "\n" + frase(escena.actual());
        }
        if (control.tipo == Reglas.CICLO) {
            return nombrar(R.string.k_pausa, R.string.k_pausa_n) + "\n" + frase(escena.actual());
        }
        return motivo;
    }

    /** sin: el texto para cualquiera; con: el que lleva el nombre del niño. */
    private String nombrar(int sin, int con) {
        String q = control.nombreDelNino();
        return q.isEmpty() ? t(sin) : t(con, q);
    }

    private boolean hayColegio() {
        return control.conColegio() && !control.reglas.finde(control.ahora());
    }

    /** Lo que toca hacer en cada escena de la mañana. */
    private String buenosDias(int i) {
        String q = control.nombreDelNino();
        String[] f =
                Idioma.de(control.contexto)
                        .getStringArray(q.isEmpty() ? R.array.k_manana : R.array.k_manana_n);
        return String.format(Locale.ROOT, f[i == 3 && !hayColegio() ? 4 : i], q);
    }

    /**
     * Tarjetas del horario y su título. p: el PIN está abierto; o: se está eligiendo el tiempo
     * extra.
     */
    private void actualizarHorario(long t, boolean p, boolean o) {
        int hoy = Reglas.semana(Reglas.div(t + control.reglas.zona, Reglas.DIA));
        int clave = hoy + 7 * (int) (control.reglas.usadoTv / Reglas.MIN);
        if (clave != diaHorario) {
            diaHorario = clave;
            ponerHorario(hoy);
        }
        // Con el PIN abierto solo cabe el horario de hoy; con la operación, ninguno. A la hora de
        // dormir solo se ven los personajes.
        boolean sueno = control.tipo == Reglas.SUENO;
        tarjetas.setVisibility(p || o || sueno ? View.GONE : View.VISIBLE);
        String regla =
                control.tipo == Reglas.CICLO
                        ? t(
                                R.string.h_ciclo,
                                Equipo.breve((int) (control.reglas.motor.limite / Reglas.MIN)),
                                Equipo.breve((int) (control.reglas.motor.bloqueo / Reglas.MIN)))
                        : "";
        String cab =
                hoyHorario == null && (p || o || regla.length() == 0)
                        ? ""
                        : p || o
                                ? t(R.string.h_hoy, hoyHorario)
                                : (hoyHorario == null ? "" : t(R.string.h_titulo) + "  \u00b7  ")
                                        + (regla.length() > 0
                                                ? regla
                                                : t(
                                                        R.string.h_visto,
                                                        Equipo.breve(
                                                                (int)
                                                                        (control.reglas.usadoTv
                                                                                / Reglas.MIN))));
        tituloHorario.setText(cab);
        tituloHorario.setVisibility(
                cab.length() == 0 || sueno || (p && pin.esReto()) ? View.GONE : View.VISIBLE);
    }

    /** Botón de ayuda y engranaje, al pie. */
    private void actualizarAyuda(long e, boolean p, boolean o) {
        if (control.intentos.espera(e) > 0) {
            ayuda.setText(
                    t(
                            pin.esReto() ? R.string.op_espera : R.string.pin_espera,
                            Equipo.corto(control.intentos.espera(e) * 1000L)));
        } else if (o) {
            ayuda.setText(t(R.string.elige));
        } else if (p) {
            ayuda.setText(
                    (paraSuspender ? textoSuspender() + ". " : "")
                            + (pinMal
                                    ? t(pin.esReto() ? R.string.op_mal : R.string.pin_mal) + ". "
                                    : "")
                            + t(pin.esReto() ? R.string.ayuda_op : R.string.ayuda_pin));
        } else {
            ayuda.setText(
                    t(pin.esReto() ? R.string.k_padres_op : R.string.k_padres)
                            + (soloApp() ? "  \u00b7  " + t(R.string.ir_inicio) : ""));
        }
        // Nada abierto y el foco no está en otro botón: OK pedirá el PIN.
        boolean espera = control.intentos.espera(e) > 0,
                elegido = !p && !o && !espera && sitio == ADULTOS;
        ayuda.setBackground(
                p || o
                        ? null
                        : elegido
                                ? Ui.boton(control.contextoTele, Ui.ROJO, Ui.ROJO2)
                                : Ui.boton(control.contextoTele, Ui.BOTON, Ui.BOTON2));
        ayuda.setTextColor(elegido ? 0xFFFFFFFF : Ui.TEXTO);
        ayuda.setPadding(
                control.dp(24), control.dp(12), control.dp(24), control.dp(p || o ? 12 : 16));
        engranaje.setVisibility(p || o || espera ? View.GONE : View.VISIBLE);
        suspender.setVisibility(engranaje.getVisibility());
        boolean enEngranaje = sitio == ENGRANAJE, enSuspender = sitio == SUSPENSION;
        suspender.setBackground(
                enSuspender
                        ? Ui.boton(control.contextoTele, Ui.LUZ, Ui.LUZ2)
                        : Ui.boton(control.contextoTele, Ui.BOTON, Ui.BOTON2));
        suspender.setTextColor(enSuspender ? Ui.TINTA : Ui.TEXTO);
        suspender.setPadding(control.dp(22), control.dp(12), control.dp(22), control.dp(16));
        engranaje.setBackground(
                enEngranaje
                        ? Ui.boton(control.contextoTele, Ui.LUZ, Ui.LUZ2)
                        : Ui.boton(control.contextoTele, Ui.BOTON, Ui.BOTON2));
        engranaje.setPadding(control.dp(13), control.dp(10), control.dp(13), control.dp(14));
        engranaje.setColorFilter(enEngranaje ? Ui.TINTA : Ui.TEXTO);
        boolean enCambiar = sitio == CAMBIAR;
        cambiar.setVisibility(puedeCambiar() ? engranaje.getVisibility() : View.GONE);
        cambiar.setBackground(
                enCambiar
                        ? Ui.boton(control.contextoTele, Ui.LUZ, Ui.LUZ2)
                        : Ui.boton(control.contextoTele, Ui.BOTON, Ui.BOTON2));
        cambiar.setPadding(control.dp(13), control.dp(10), control.dp(13), control.dp(14));
        cambiar.setColorFilter(enCambiar ? Ui.TINTA : Ui.TEXTO);
    }

    private void actualizarOpciones() {
        for (int i = 0; i < EXTRA.length; i++) {
            TextView x = (TextView) opciones.getChildAt(i);
            x.setBackground(
                    i == opcion
                            ? Ui.boton(control.contextoTele, Ui.LUZ, Ui.LUZ2)
                            : Ui.boton(control.contextoTele, Ui.BOTON, Ui.BOTON2));
            x.setTextColor(i == opcion ? Ui.TINTA : Ui.TEXTO);
            x.setScaleX(i == opcion ? 1.05f : 1);
            x.setScaleY(i == opcion ? 1.05f : 1);
        }
    }

    /** Un clic o un toque hace lo mismo que la tecla. */
    void pulsar(int k) {
        tecla(new KeyEvent(KeyEvent.ACTION_DOWN, k));
    }

    /** Encendido y volumen los atiende siempre el TV. */
    static boolean delTv(int k) {
        return k == KeyEvent.KEYCODE_POWER
                || k == KeyEvent.KEYCODE_SLEEP
                || k == KeyEvent.KEYCODE_WAKEUP
                || k == KeyEvent.KEYCODE_VOLUME_UP
                || k == KeyEvent.KEYCODE_VOLUME_DOWN
                || k == KeyEvent.KEYCODE_VOLUME_MUTE;
    }

    /** Mientras hay bloqueo consume todo menos encendido y volumen. */
    boolean tecla(KeyEvent ev) {
        int k = ev.getKeyCode();
        if (delTv(k)) return false;
        if (ev.getAction() != KeyEvent.ACTION_DOWN || capa == null) return true;
        // Cualquier botón salta la entrada.
        if (intro != null) {
            intro.terminar();
            return true;
        }
        long e = SystemClock.elapsedRealtime();
        // Con la pantalla en negro, el primer botón solo la enciende.
        if (fase > 0) {
            despertar();
            return true;
        }
        quieto = e;
        boolean p = pin.getVisibility() == View.VISIBLE,
                o = opciones.getVisibility() == View.VISIBLE;
        if (soloApp()
                && !control.ingreso.pregunta
                && (k == KeyEvent.KEYCODE_HOME || (k == KeyEvent.KEYCODE_BACK && !p && !o))) {
            final Anfitrion a = dueno;
            control.principal.post(
                    new Runnable() {
                        @Override
                        public void run() {
                            quitarCapa();
                            a.inicio();
                        }
                    });
            return true;
        }
        // Mantener pulsado OK o un número no debe completar el PIN.
        if (ev.getRepeatCount() > 0
                && k != KeyEvent.KEYCODE_DPAD_UP
                && k != KeyEvent.KEYCODE_DPAD_DOWN) {
            return true;
        }
        // Tras varios errores no se aceptan códigos; elegir a un niño o ir a los ajustes, que piden
        // el suyo con la misma espera, sí.
        if (control.intentos.espera(e) > 0
                && !(control.ingreso.pregunta
                        ? !quienes.pideCodigo(k)
                        : control.ingreso.bienvenida)) {
            return true;
        }
        ultimaTecla = e;
        if (control.ingreso.pregunta) {
            quienes.tecla(k, e);
            // Al entrar un padre el bloqueo se retira: no se dibuja la bienvenida por un instante.
            // Lo mismo si el bloqueo cambió o terminó: lo muestra el siguiente paso.
            if (control.ingreso.pregunta || control.ingreso.bienvenida) actualizar();
            return true;
        }
        if (control.ingreso.bienvenida) {
            teclaBienvenida(k);
            actualizar();
            return true;
        }
        if (o ? teclaOpciones(k) : p ? teclaPin(k, e) : teclaInicio(k)) actualizar();
        return true;
    }

    /** Se elige cuánto tiempo extra dar. Estos tres métodos devuelven si hay que redibujar. */
    private boolean teclaOpciones(int k) {
        if (k == KeyEvent.KEYCODE_DPAD_LEFT) {
            opcion = Math.max(0, opcion - 1);
        } else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            opcion = Math.min(EXTRA.length - 1, opcion + 1);
        } else if (k == KeyEvent.KEYCODE_BACK) {
            opciones.setVisibility(View.GONE);
        } else if (PinVista.esOk(k)) {
            if (EXTRA[opcion] == SUSPENDER) {
                control.suspender(true);
            } else {
                conceder(EXTRA[opcion]);
            }
            return false;
        }
        return true;
    }

    /** El bloqueo de una sola app no cubre el TV: ahí no se elige quién ve. */
    private boolean puedeCambiar() {
        return control.conIngreso() && !soloApp();
    }

    /** Nada abierto: los botones del pie. */
    private boolean teclaInicio(int k) {
        if (candado != null) {
            // Ningún botón hace nada, salvo OK, que pide el código de un adulto.
            if (!PinVista.esOk(k)) return false;
            sitio = ADULTOS;
        }
        if (k == KeyEvent.KEYCODE_DPAD_RIGHT || k == KeyEvent.KEYCODE_DPAD_LEFT) {
            int x = k == KeyEvent.KEYCODE_DPAD_RIGHT ? 1 : -1;
            sitio = Math.max(ADULTOS, Math.min(puedeCambiar() ? CAMBIAR : ENGRANAJE, sitio + x));
        } else if (k == KeyEvent.KEYCODE_MENU
                || k == KeyEvent.KEYCODE_SETTINGS
                || (sitio == ENGRANAJE && PinVista.esOk(k))) {
            control.abrirAjustes();
            return false;
        } else if (puedeCambiar()
                && (k == KeyEvent.KEYCODE_BACK || (sitio == CAMBIAR && PinVista.esOk(k)))) {
            sitio = ADULTOS;
            control.elegirOtro();
        } else if (PinVista.esOk(k)) {
            pinMal = false;
            paraSuspender = sitio == SUSPENSION;
            pin.limpiar();
            pin.setVisibility(View.VISIBLE);
        }
        return true;
    }

    /** Se escribe el PIN o la respuesta de la operación. */
    private boolean teclaPin(int k, long e) {
        if (k == KeyEvent.KEYCODE_BACK) {
            pin.setVisibility(View.GONE);
        } else if (pin.tecla(k)) {
            pinMal = !control.probar(pin);
            if (!pinMal && paraSuspender) {
                pin.setVisibility(View.GONE);
                control.suspender(true);
                return false;
            }
            if (!pinMal) {
                // Al encender, lo normal es querer usar el TV: viene elegido quitar el bloqueo.
                opcion = control.encendido || candado != null ? 3 : 0;
                pin.setVisibility(View.GONE);
                opciones.setVisibility(View.VISIBLE);
            } else {
                pin.limpiar();
                if (control.intentos.espera(e) > 0) pin.setVisibility(View.GONE);
            }
        }
        return true;
    }

    private void conceder(long ms) {
        // Se vuelve a decidir para que "hasta" corresponda al bloqueo visible.
        int ahora =
                control.reglas.decidir(
                        control.ahora(), control.app, Control.esYoutube(control.app));
        if (ahora == tipoCapa) {
            control.conceder(tipoCapa, ms);
        } else {
            control.sinEncendido();
            control.principal.post(
                    new Runnable() {
                        @Override
                        public void run() {
                            quitarCapa();
                        }
                    });
        }
    }

    String estadoCapa() {
        return "foco="
                + Diagnostico.si(capa.hasWindowFocus())
                + " puesta="
                + Diagnostico.si(capa.isAttachedToWindow())
                + " visible="
                + Diagnostico.si(capa.getWindowVisibility() == View.VISIBLE)
                + " en="
                + dueno.getClass().getSimpleName()
                + " app="
                + control.app
                + " fase="
                + fase
                + " pantalla="
                + Diagnostico.si(control.energia.isInteractive())
                + " protector="
                + Diagnostico.si(control.protector)
                + " sobre="
                + Diagnostico.si(Permisos.superponer(control.contexto));
    }

    long sinFoco, intento, puesta;
    private boolean perdida;

    /**
     * Si otra ventana tapa u oculta el bloqueo, lo pasa a una pantalla propia y la trae al frente.
     */
    void vigilar(Anfitrion a) {
        long e = SystemClock.elapsedRealtime();
        if (capa == null
                || capa.hasWindowFocus()
                || !control.energia.isInteractive()
                || control.protector) {
            if (sinFoco > 0 && perdida) {
                Registro.nota(
                        "el bloqueo recuperó la pantalla tras " + (e - sinFoco) / 1000 + " s");
            }
            sinFoco = 0;
            return;
        }
        // Recién puesto tarda un instante en tomar la pantalla: eso no es un problema.
        if (sinFoco == 0) {
            sinFoco = e;
            perdida = false;
            return;
        }
        if (!perdida && e - sinFoco >= 900) {
            perdida = true;
            Registro.problema("el bloqueo perdió la pantalla: " + estadoCapa());
        }
        if (!Equipo.recuperar(e - sinFoco, e - intento, intro != null)) return;
        intento = e;
        Registro.problema("se intenta recuperar el bloqueo con una pantalla propia");
        control.datos
                .prefs
                .edit()
                .putInt("tapado", control.datos.prefs.getInt("tapado", 0) + 1)
                .putString("tapadoPor", control.app + " " + control.horaTexto(control.ahora()))
                .apply();
        control.tapar(a);
    }
}
