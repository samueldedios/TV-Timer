// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.SystemClock;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * "¿Quién va a ver?": un círculo por niño y uno para el padre, a quien se le pide su código. Va
 * dentro de {@link PantallaBloqueo}, que le pasa las teclas. Solo se usa desde el hilo principal.
 */
final class Quienes extends LinearLayout {
    /** Sin tocar nada, el código se cierra solo. */
    private static final long QUIETO = 20000, QUIETO_OP = 90000;

    private final Control control;
    private final TextView titulo, ayuda;
    private final LinearLayout circulos;
    private final List<Ingreso.Hijo> hijos;

    /** Círculos de niños: uno por hijo, o el general. */
    private final int ninos;

    final PinVista pin;

    /** Las reglas de hoy, en lugar de los círculos. */
    private final Proteccion reglas;

    private final Turno turno;

    private int cual;

    /** El círculo que ya se agrandó. */
    private int crecido = -1;

    private boolean mal;
    private long tocado;

    Quienes(Context c, final Control control) {
        super(c);
        this.control = control;
        hijos = control.conNombres() ? control.hijos() : new ArrayList<Ingreso.Hijo>();
        ninos = Math.max(1, hijos.size());
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        // El círculo elegido crece un poco y no debe cortarse.
        setClipChildren(false);
        titulo = letra(c, 34, Ui.ACENTO);
        titulo.setPadding(0, control.dp(8), 0, 0);
        addView(titulo);
        circulos = new LinearLayout(c);
        circulos.setGravity(Gravity.CENTER);
        circulos.setClipChildren(false);
        for (int i = 0; i <= ninos; i++) circulos.addView(circulo(c, i));
        addView(circulos, new LayoutParams(-2, -2));
        pin =
                new PinVista(
                        c,
                        control.reto(true),
                        new PinVista.Teclado() {
                            @Override
                            public void tecla(int k) {
                                control.bloqueo.pulsar(k);
                            }
                        });
        pin.setVisibility(GONE);
        addView(pin);
        reglas = new Proteccion(c, control);
        reglas.setVisibility(GONE);
        addView(reglas);
        turno = new Turno(c, control);
        turno.setVisibility(GONE);
        addView(turno);
        ayuda = letra(c, 17, Ui.SUAVE);
        ayuda.setPadding(0, control.dp(12), 0, control.dp(14));
        addView(ayuda);
        ocultar();
    }

    private TextView letra(Context c, int n, int color) {
        TextView t = Ui.texto(c, "", n, color, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private boolean esPadre(int i) {
        return i == ninos;
    }

    /** El nombre del hijo, o el general de ese círculo. */
    private String nombre(int i, int general) {
        return i < hijos.size() ? hijos.get(i).nombre : Idioma.t(control.contexto, general);
    }

    private View circulo(Context c, final int i) {
        LinearLayout v = new LinearLayout(c);
        v.setOrientation(VERTICAL);
        v.setGravity(Gravity.CENTER_HORIZONTAL);
        // Con cuatro niños y el padre, cinco círculos caben en el ancho de la pantalla.
        int lado = control.dp(ninos > 3 ? 124 : ninos > 2 ? 144 : 168);
        int marco = Math.round(lado * Ui.Personaje.AIRE);
        if (esPadre(i)) {
            ImageView x = new ImageView(c);
            x.setImageResource(R.drawable.i_perfil);
            x.setColorFilter(Ui.TINTA);
            x.setPadding(lado / 4, lado / 4, lado / 4, lado / 4);
            FrameLayout f = new FrameLayout(c);
            FrameLayout.LayoutParams p =
                    new FrameLayout.LayoutParams(lado, lado, Gravity.BOTTOM | Gravity.CENTER);
            p.bottomMargin = control.dp(2);
            f.addView(x, p);
            v.addView(f, new LayoutParams(marco, marco));
        } else {
            v.addView(
                    hijos.isEmpty()
                            ? new Ui.Personaje(c).sobre(Ui.FONDO)
                            : new Ui.Personaje(c, hijos.get(i), Ingreso.mira(i, ninos), i % 2)
                                    .sobre(Ui.FONDO),
                    new LayoutParams(marco, marco));
        }
        TextView n = letra(c, ninos > 2 ? 20 : 24, Ui.TEXTO);
        n.setText(nombre(i, esPadre(i) ? R.string.in_padre : R.string.in_nino));
        n.setMaxLines(1);
        n.setEllipsize(TextUtils.TruncateAt.END);
        n.setPadding(0, control.dp(8), 0, 0);
        v.addView(n, new LayoutParams(marco, -2));
        LayoutParams p = new LayoutParams(-2, -2);
        p.leftMargin = p.rightMargin = control.dp(ninos > 2 ? 2 : 8);
        v.setLayoutParams(p);
        v.setFocusable(false);
        v.setOnClickListener(
                new OnClickListener() {
                    @Override
                    public void onClick(View x) {
                        cual = i;
                        control.bloqueo.pulsar(KeyEvent.KEYCODE_DPAD_CENTER);
                    }
                });
        return v;
    }

    /** La entrada: baja el título y suben los círculos, uno tras otro. */
    private static final long DURA = 600, ENTRE = 140;

    private boolean entro;

    /** Entre que se elige a un niño y se abre su bienvenida. */
    private boolean celebra;

    /** Deja todo invisible, a la espera de {@link #entrar}. */
    void ocultar() {
        entro = celebra = false;
        if (!Ui.Intro.permitida(getContext())) return;
        preparar(titulo, -18);
        preparar(ayuda, 0);
        for (int i = 0; i < circulos.getChildCount(); i++) preparar(circulos.getChildAt(i), 46);
    }

    private void preparar(View v, int baja) {
        v.animate().cancel();
        v.setAlpha(0);
        v.setTranslationY(control.dp(baja));
    }

    /** Entrada suave, una vez por cada vez que aparece la pantalla. */
    void entrar() {
        if (entro) return;
        entro = true;
        if (!Ui.Intro.permitida(getContext())) return;
        int n = circulos.getChildCount();
        llegar(titulo, 0);
        for (int i = 0; i < n; i++) llegar(circulos.getChildAt(i), ENTRE * (i + 1));
        llegar(ayuda, ENTRE * (n + 2));
    }

    private void llegar(View v, long espera) {
        v.animate()
                .alpha(1)
                .translationY(0)
                .setStartDelay(espera)
                .setDuration(DURA)
                .setInterpolator(new DecelerateInterpolator(2));
    }

    /** El foco está en el engranaje, abajo a la derecha. */
    boolean enEsquina() {
        return cual == ninos + 1;
    }

    /** El foco está en "Protección activa", abajo a la izquierda. */
    boolean enEstado() {
        return cual == ninos + 2;
    }

    boolean conReglas() {
        return reglas.getVisibility() == VISIBLE;
    }

    /** Se ve cuánto le queda a un padre que ya había entrado. */
    boolean conTurno() {
        return turno.getVisibility() == VISIBLE;
    }

    private void verTurno() {
        turno.cual = Turno.SEGUIR;
        turno.setVisibility(VISIBLE);
    }

    private void teclaTurno(int k) {
        turno.mover(k);
        if (k == KeyEvent.KEYCODE_BACK) turno.setVisibility(GONE);
        if (!PinVista.esOk(k)) return;
        turno.setVisibility(GONE);
        if (turno.cual == Turno.SEGUIR) {
            control.volverAlTv();
        } else if (turno.cual == Turno.ACTIVAR) {
            control.activarYa();
        } else {
            pedirCodigo();
        }
    }

    private void pedirCodigo() {
        mal = false;
        pin.limpiar();
        pin.setVisibility(VISIBLE);
    }

    /**
     * "Protección activa" cuenta las reglas a los niños. Si algo falta, lleva a un adulto a los
     * permisos.
     */
    void verEstado() {
        if (!Permisos.activa(control.contexto)) {
            control.abrirAjustes(true);
            return;
        }
        tocado = SystemClock.elapsedRealtime();
        if (control.padreHasta() > 0) {
            verTurno();
            return;
        }
        reglas.contarApps();
        reglas.setVisibility(VISIBLE);
    }

    /** Durante la espera por códigos errados solo se cierra el círculo del adulto. */
    boolean pideCodigo(int k) {
        if (conTurno()) return turno.cual == Turno.RENOVAR && PinVista.esOk(k);
        return conPin() || (esPadre(cual) && PinVista.esOk(k) && control.padreHasta() == 0);
    }

    boolean conPin() {
        return pin.getVisibility() == VISIBLE;
    }

    /** Hay algo escrito a medias: no conviene redibujar. */
    boolean ocupado() {
        return celebra || conPin() && pin.pin.pos > 0;
    }

    /** ahora viene de elapsedRealtime. */
    void tecla(int k, long ahora) {
        tocado = ahora;
        if (celebra) return;
        if (conReglas()) {
            if (k == KeyEvent.KEYCODE_BACK || PinVista.esOk(k)) reglas.setVisibility(GONE);
        } else if (conTurno()) {
            teclaTurno(k);
        } else if (conPin()) {
            if (k == KeyEvent.KEYCODE_BACK) {
                cerrarPin();
            } else if (pin.tecla(k)) {
                mal = !control.probar(pin);
                pin.limpiar();
                if (!mal) {
                    control.entrarPadre();
                } else if (control.intentos.espera(ahora) > 0) {
                    cerrarPin();
                }
            }
        } else if (k == KeyEvent.KEYCODE_BACK) {
            control.volverAlTv();
        } else if (k == KeyEvent.KEYCODE_DPAD_LEFT) {
            cual = enEsquina() ? ninos + 2 : Math.max(0, cual - 1);
        } else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) {
            cual = enEstado() ? ninos + 1 : Math.min(ninos + 1, cual + 1);
        } else if (k == KeyEvent.KEYCODE_DPAD_DOWN) {
            // Abajo hay dos botones: se va al del lado en que se está.
            if (cual <= ninos) cual = cual * 2 < ninos ? ninos + 2 : ninos + 1;
        } else if (k == KeyEvent.KEYCODE_DPAD_UP) {
            if (cual > ninos) cual = enEstado() ? 0 : ninos;
        } else if (enEstado() && PinVista.esOk(k)) {
            verEstado();
        } else if (k == KeyEvent.KEYCODE_MENU
                || k == KeyEvent.KEYCODE_SETTINGS
                || (enEsquina() && PinVista.esOk(k))) {
            control.abrirAjustes();
        } else if (PinVista.esOk(k)) {
            if (esPadre(cual) && control.padreHasta() > 0) {
                verTurno();
            } else if (esPadre(cual)) {
                pedirCodigo();
            } else {
                elegir(cual);
            }
        }
    }

    /** El personaje elegido se alegra un momento, y entra. */
    private void elegir(final int i) {
        final String s = nombre(i, R.string.in_nino);
        if (!Ui.Intro.permitida(getContext())) {
            control.entrarNino(s);
            return;
        }
        celebra = true;
        ((Ui.Personaje) ((LinearLayout) circulos.getChildAt(i)).getChildAt(0)).celebrar();
        postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        boolean sigue = celebra;
                        celebra = false;
                        if (sigue && isAttachedToWindow()) control.entrarNino(s);
                    }
                },
                Equipo.ALEGRIA);
    }

    private void cerrarPin() {
        pin.setVisibility(GONE);
    }

    /**
     * Aparte de la entrada, que puede seguir en curso: aquella mueve la altura, y esto, el tamaño.
     */
    private static void crecer(View v, float a) {
        ObjectAnimator.ofPropertyValuesHolder(
                        v,
                        PropertyValuesHolder.ofFloat(View.SCALE_X, a),
                        PropertyValuesHolder.ofFloat(View.SCALE_Y, a))
                .setDuration(180)
                .start();
    }

    void actualizar(long ahora) {
        if (conPin() && ahora - tocado > (pin.esReto() ? QUIETO_OP : QUIETO)) cerrarPin();
        int espera = control.intentos.espera(ahora);
        if (conReglas() && ahora - tocado > QUIETO_OP) reglas.setVisibility(GONE);
        long fin = control.padreHasta();
        if (conTurno() && (fin == 0 || ahora - tocado > QUIETO_OP)) turno.setVisibility(GONE);
        boolean p = conPin(), u = conTurno(), r = conReglas();
        if (u) turno.actualizar(fin);
        if (r) reglas.actualizar();
        titulo.setVisibility(r ? GONE : VISIBLE);
        titulo.setText(
                Idioma.t(
                        control.contexto,
                        !p
                                ? (u ? R.string.tu_titulo : R.string.in_quien)
                                : pin.esReto() ? R.string.in_padre_op : R.string.in_padre_pin,
                        Equipo.breve(control.suspension())));
        circulos.setVisibility(p || r || u ? GONE : VISIBLE);
        String s;
        if (espera > 0) {
            s =
                    Idioma.t(
                            control.contexto,
                            pin.esReto() ? R.string.op_espera : R.string.pin_espera,
                            Equipo.corto(espera * 1000L));
        } else if (p) {
            s =
                    (mal
                                    ? Idioma.t(
                                                    control.contexto,
                                                    pin.esReto()
                                                            ? R.string.op_mal
                                                            : R.string.pin_mal)
                                            + ". "
                                    : "")
                            + Idioma.t(
                                    control.contexto,
                                    pin.esReto() ? R.string.ayuda_op : R.string.ayuda_pin);
        } else {
            s =
                    Idioma.t(
                            control.contexto,
                            r
                                    ? R.string.pr_volver
                                    : u
                                            ? R.string.in_ayuda
                                            : enEsquina()
                                                    ? R.string.ni_ayuda_esquina
                                                    : enEstado()
                                                            ? (Permisos.activa(control.contexto)
                                                                    ? fin > 0
                                                                            ? R.string.tu_ayuda
                                                                            : R.string.pr_ayuda
                                                                    : R.string.in_ayuda_estado)
                                                            : control.puedeVolver()
                                                                    ? R.string.in_ayuda_volver
                                                                    : R.string.in_ayuda);
        }
        ayuda.setText(s);
        for (int i = 0; i < circulos.getChildCount(); i++) {
            LinearLayout v = (LinearLayout) circulos.getChildAt(i);
            boolean es = i == cual;
            if (esPadre(i)) {
                GradientDrawable g = new GradientDrawable();
                g.setShape(GradientDrawable.OVAL);
                g.setColor(es ? Ui.LUZ : 0xFF9BB6C6);
                ((FrameLayout) v.getChildAt(0)).getChildAt(0).setBackground(g);
            } else {
                ((Ui.Personaje) v.getChildAt(0)).elegir(es);
            }
            ((TextView) v.getChildAt(1)).setTextColor(es ? Ui.ACENTO : Ui.TEXTO);
            if (cual != crecido && (es || i == crecido)) crecer(v, es ? 1.08f : 1);
        }
        crecido = cual;
    }
}
