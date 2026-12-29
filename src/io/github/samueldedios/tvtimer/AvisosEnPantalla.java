// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.PixelFormat;
import android.os.SystemClock;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * Avisos sobre el video: mensajes breves, la cuenta final y el cronómetro. No reciben teclas ni
 * toques.
 */
final class AvisosEnPantalla {
    private final Control control;

    AvisosEnPantalla(Control control) {
        this.control = control;
    }

    private String t(int id, Object... v) {
        return Idioma.t(control.contexto, id, v);
    }

    private View banner;

    void mostrarBanner(Anfitrion a, String s) {
        quitarBanner();
        TextView t = new TextView(control.contextoTele);
        t.setText(s);
        t.setTextSize(22);
        t.setTextColor(0xFF0F2230);
        t.setBackground(Ui.caja(control.contextoTele, Ui.LUZ, 28));
        t.setPadding(control.dp(28), control.dp(14), control.dp(28), control.dp(14));
        ponerBanner(a, t, 8000);
    }

    void mostrarCuenta(Anfitrion a, long q, boolean grande) {
        quitarBanner();
        Context c = Ui.tele(a.contexto());
        Ui.Contador x =
                new Ui.Contador(
                        c,
                        q,
                        grande ? 10000 : q > Reglas.MIN ? 5 * Reglas.MIN : Reglas.MIN,
                        grande);
        LinearLayout v = new LinearLayout(c);
        v.setGravity(Gravity.CENTER);
        v.addView(
                x,
                new LinearLayout.LayoutParams(
                        control.dp(grande ? 160 : 36), control.dp(grande ? 160 : 36)));
        if (!grande) {
            String nino = control.nombreDelNino(), falta = Idioma.duracion(control.contexto, q);
            TextView s =
                    Ui.texto(
                            c,
                            nino.isEmpty()
                                    ? t(R.string.k_falta, falta)
                                    : t(R.string.k_falta_n, falta, nino),
                            24,
                            Ui.TINTA,
                            false);
            s.setTypeface(Ui.redonda(c));
            s.setPadding(control.dp(14), 0, control.dp(8), control.dp(4));
            v.addView(s);
            v.setBackground(Ui.boton(c, Ui.LUZ, 0xFFD99A2B));
            v.setPadding(control.dp(18), control.dp(12), control.dp(22), control.dp(16));
        }
        ponerBanner(a, v, grande ? 11000 : 8000);
    }

    private void ponerBanner(Anfitrion a, View t, long dura) {
        WindowManager.LayoutParams lp =
                new WindowManager.LayoutParams(
                        -2,
                        -2,
                        a.tipoVentana(),
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.y = control.dp(32);
        try {
            control.wm(a).addView(t, lp);
        } catch (RuntimeException e) {
            Log.e("TVTimer", "banner", e);
            return;
        }
        banner = t;
        duenoBanner = a;
        control.principal.postDelayed(ocultarBanner, dura);
    }

    private LinearLayout pregunta;
    private TextView textoPregunta;
    Anfitrion duenoPregunta;

    /**
     * Al padre: ¿sigue ahí? Cualquier botón, menos encendido y volumen, responde que sí. El video
     * no se detiene. A diferencia de los demás avisos, este sí recibe las teclas.
     */
    void preguntar(Anfitrion a, long falta) {
        if (pregunta != null && duenoPregunta != a) quitarPregunta();
        if (pregunta == null && !ponerPregunta(a, falta)) return;
        textoPregunta.setText(t(R.string.in_sigue_d, (falta + 999) / 1000));
    }

    private boolean ponerPregunta(Anfitrion a, long falta) {
        quitarBanner();
        Context c = Ui.tele(a.contexto());
        LinearLayout v =
                new LinearLayout(c) {
                    /**
                     * Se responde al soltar, para que la app de abajo no reciba media pulsación.
                     */
                    private int pulsada = -1;

                    @Override
                    public boolean dispatchKeyEvent(KeyEvent e) {
                        int k = e.getKeyCode();
                        if (PantallaBloqueo.delTv(k)) return false;
                        if (e.getAction() == KeyEvent.ACTION_DOWN) {
                            pulsada = k;
                        } else if (k == pulsada) {
                            control.siguePadre();
                        }
                        return true;
                    }

                    @Override
                    public boolean dispatchTouchEvent(MotionEvent e) {
                        if (e.getAction() == MotionEvent.ACTION_UP) control.siguePadre();
                        return true;
                    }
                };
        v.setFocusable(true);
        v.setFocusableInTouchMode(true);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setBackground(Ui.boton(c, Ui.LUZ, 0xFFD99A2B));
        v.setPadding(control.dp(22), control.dp(16), control.dp(30), control.dp(20));
        v.addView(
                new Ui.Contador(c, falta, Ingreso.PLAZO, false),
                new LinearLayout.LayoutParams(control.dp(54), control.dp(54)));
        LinearLayout s = new LinearLayout(c);
        s.setOrientation(LinearLayout.VERTICAL);
        s.setPadding(control.dp(18), 0, 0, 0);
        TextView q = Ui.texto(c, t(R.string.in_sigue), 26, Ui.TINTA, false);
        q.setTypeface(Ui.redonda(c));
        s.addView(q);
        textoPregunta = Ui.texto(c, "", 18, Ui.TINTA, false);
        textoPregunta.setTypeface(Ui.redonda(c));
        s.addView(textoPregunta);
        v.addView(s);
        WindowManager.LayoutParams lp =
                new WindowManager.LayoutParams(
                        -2,
                        -2,
                        a.tipoVentana(),
                        WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                        PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        lp.y = control.dp(32);
        lp.setTitle("TV Timer pregunta");
        try {
            control.wm(a).addView(v, lp);
        } catch (RuntimeException e) {
            Registro.error("no se pudo preguntar al padre", e);
            return false;
        }
        Registro.nota("ingreso: se pregunta si el padre sigue ahí");
        pregunta = v;
        duenoPregunta = a;
        v.requestFocus();
        return true;
    }

    void quitarPregunta() {
        if (pregunta == null) return;
        try {
            control.wm(duenoPregunta).removeViewImmediate(pregunta);
        } catch (RuntimeException e) {
            Log.w("TVTimer", "pregunta", e);
        }
        pregunta = null;
        duenoPregunta = null;
    }

    private Ui.Cronometro crono;
    Anfitrion duenoCrono;
    private WindowManager.LayoutParams lugarCrono;
    private String appCrono = "";
    private long topeCrono;

    int modoCrono() {
        return control.datos.prefs.getInt("cronometro", 1);
    }

    /** Cuenta regresiva arriba a la derecha mientras se ve YouTube. No recibe teclas ni toques. */
    void cronometro(Anfitrion a, long falta, boolean yt, boolean activo) {
        if (!Equipo.cronometro(modoCrono(), yt, activo, falta)
                || control.app.length() == 0
                || control.app.equals(control.contexto.getPackageName())) {
            quitarCronometro();
            return;
        }
        if (crono != null && (duenoCrono != a || !control.app.equals(appCrono))) quitarCronometro();
        if (crono == null) {
            Ui.Cronometro n = new Ui.Cronometro(Ui.tele(a.contexto()));
            WindowManager.LayoutParams lp =
                    new WindowManager.LayoutParams(
                            -2,
                            -2,
                            a.tipoVentana(),
                            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                    | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                                    | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                                    | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                            PixelFormat.TRANSLUCENT);
            lp.gravity = Gravity.TOP | Gravity.RIGHT;
            lp.x = control.dp(36);
            lp.y = control.dp(24);
            lp.setTitle("TV Timer cronometro");
            appCrono = control.app;
            topeCrono =
                    yt && control.reglas.ciclo
                            ? Math.max(control.reglas.motor.limite, falta)
                            : falta;
            n.poner(falta, topeCrono);
            try {
                control.wm(a).addView(n, lp);
            } catch (RuntimeException e) {
                Log.e("TVTimer", "cronometro", e);
                return;
            }
            crono = n;
            duenoCrono = a;
            lugarCrono = lp;
            return;
        }
        // Si un adulto da más tiempo, el aro vuelve a empezar lleno.
        topeCrono = Math.max(topeCrono, falta);
        crono.poner(falta, topeCrono);
        // Se mueve unos puntos cada minuto para no marcar la pantalla.
        int x = control.dp(36 + (int) (SystemClock.elapsedRealtime() / 60000 % 4) * 3);
        if (x != lugarCrono.x) {
            lugarCrono.x = x;
            try {
                control.wm(a).updateViewLayout(crono, lugarCrono);
            } catch (RuntimeException e) {
                Log.w("TVTimer", "cronometro", e);
            }
        }
    }

    void quitarCronometro() {
        if (crono == null) return;
        try {
            control.wm(duenoCrono).removeViewImmediate(crono);
        } catch (RuntimeException e) {
            Log.w("TVTimer", "cronometro", e);
        }
        crono = null;
        duenoCrono = null;
    }

    Anfitrion duenoBanner;
    private final Runnable ocultarBanner =
            new Runnable() {
                @Override
                public void run() {
                    quitarBanner();
                }
            };

    void quitarBanner() {
        control.principal.removeCallbacks(ocultarBanner);
        if (banner == null) return;
        try {
            control.wm(duenoBanner).removeViewImmediate(banner);
        } catch (RuntimeException e) {
            Log.e("TVTimer", "banner", e);
        }
        banner = null;
    }
}
