// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Piezas ilustradas de la primera configuración: avance, tarjetas, anillos de tiempo y la barra del
 * día.
 */
final class Guia {
    private static int dp(Context c, float x) {
        return Math.round(x * c.getResources().getDisplayMetrics().density);
    }

    private static void dibujar(
            Canvas k, Context c, int icono, float x, float y, int lado, int color) {
        Drawable d = c.getResources().getDrawable(icono).mutate();
        d.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        d.setBounds(
                Math.round(x - lado / 2f),
                Math.round(y - lado / 2f),
                Math.round(x + lado / 2f),
                Math.round(y + lado / 2f));
        d.draw(k);
    }

    /**
     * Los cuatro pasos con su ícono: hechos en verde, el actual en amarillo y los que faltan en
     * gris.
     */
    static final class Avance extends View {
        private static final int[] ICONOS = {
            R.drawable.i_perfil, R.drawable.i_permisos, R.drawable.i_unamas, R.drawable.i_listo
        };
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String[] nombres;
        private final int n;

        Avance(Context c, int n, String... nombres) {
            super(c);
            this.n = n;
            this.nombres = nombres;
            p.setTypeface(Ui.redonda(c));
            p.setTextAlign(Paint.Align.CENTER);
        }

        @Override
        protected void onDraw(Canvas k) {
            Context c = getContext();
            float paso = getWidth() / 4f, r = dp(c, 18), y = r + dp(c, 1);
            for (int i = 1; i <= 4; i++) {
                float x = paso * (i - .5f);
                if (i < 4) {
                    p.setColor(i < n ? Ui.BIEN : Ui.CARRIL);
                    k.drawRect(
                            x + r + dp(c, 6),
                            y - dp(c, 2),
                            x + paso - r - dp(c, 6),
                            y + dp(c, 2),
                            p);
                }
                p.setColor(i < n ? Ui.BIEN : i == n ? Ui.LUZ : Ui.CARRIL);
                k.drawCircle(x, y, r, p);
                dibujar(
                        k,
                        c,
                        i < n ? R.drawable.i_listo : ICONOS[i - 1],
                        x,
                        y,
                        dp(c, 22),
                        i <= n ? Ui.TINTA : Ui.SUAVE);
                p.setColor(i == n ? Ui.TEXTO : Ui.SUAVE);
                p.setTextSize(dp(c, 14));
                k.drawText(nombres[i - 1], x, y + r + dp(c, 17), p);
            }
        }
    }

    /** Aro que se llena según el tiempo, con un número grande o un ícono en el centro. */
    static final class Anillo extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final int icono;
        private float parte;
        private String numero = "", unidad = "";
        private int color = Ui.LUZ;
        private boolean foco;

        /** Sin aro: solo un círculo de fondo con el ícono. */
        private boolean lleno;

        Anillo(Context c, int icono) {
            super(c);
            this.icono = icono;
            p.setTypeface(Ui.redonda(c));
            p.setTextAlign(Paint.Align.CENTER);
        }

        Anillo lleno(int color) {
            lleno = true;
            this.color = color;
            return this;
        }

        void poner(float parte, String numero, String unidad) {
            this.parte = Math.max(0, Math.min(1, parte));
            this.numero = numero;
            this.unidad = unidad;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas k) {
            Context c = getContext();
            float a = Math.min(getWidth(), getHeight()),
                    x = getWidth() / 2f,
                    y = getHeight() / 2f,
                    g = a * .11f;
            if (lleno) {
                p.setStyle(Paint.Style.FILL);
                p.setColor(color);
                k.drawCircle(x, y, a / 2, p);
                dibujar(k, c, icono, x, y, Math.round(a * .56f), Ui.TINTA);
                return;
            }
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(g);
            p.setStrokeCap(Paint.Cap.ROUND);
            r.set(x - a / 2 + g / 2, y - a / 2 + g / 2, x + a / 2 - g / 2, y + a / 2 - g / 2);
            p.setColor(foco ? 0xFFCBD8DE : Ui.CARRIL);
            k.drawArc(r, 0, 360, false, p);
            // Sobre la tarjeta enfocada, el amarillo no contrasta: se usa uno más oscuro.
            p.setColor(foco ? 0xFFE09B1A : Ui.LUZ);
            if (parte > 0) k.drawArc(r, -90, 360 * parte, false, p);
            p.setStyle(Paint.Style.FILL);
            if (numero.length() == 0) {
                dibujar(k, c, icono, x, y, Math.round(a * .42f), foco ? Ui.SOBRE : Ui.SUAVE);
                return;
            }
            p.setColor(foco ? Ui.SOBRE : Ui.TEXTO);
            p.setTextSize(a * (numero.length() > 3 ? .24f : .34f));
            k.drawText(numero, x, y + a * .07f, p);
            p.setTextSize(Math.max(dp(c, 13), a * .14f));
            k.drawText(unidad, x, y + a * .25f, p);
        }
    }

    /**
     * Tarjeta grande y enfocable. Si tiene un ajuste, arriba y abajo lo cambian y OK pasa a la
     * siguiente, igual que en el PIN.
     */
    static final class Tarjeta extends LinearLayout {
        private final List<TextView> textos = new ArrayList<TextView>();
        private final List<Boolean> suaves = new ArrayList<Boolean>();
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path f = new Path();
        private Anillo anillo;
        private Ui.Ajuste ajuste;
        private Runnable cambia;
        private int marca = -1;
        private boolean elegida;

        Tarjeta(Context c) {
            super(c);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER);
            setPadding(dp(c, 10), dp(c, 14), dp(c, 10), dp(c, 14));
            setFocusable(true);
            setClickable(true);
            setWillNotDraw(false);
            pintar(false);
        }

        TextView texto(String s, int sp, boolean suave) {
            TextView t = Ui.texto(getContext(), s, sp, Ui.TEXTO, false);
            t.setTypeface(Ui.redonda(getContext()));
            t.setGravity(Gravity.CENTER);
            t.setMaxLines(2);
            t.setEllipsize(TextUtils.TruncateAt.END);
            textos.add(t);
            suaves.add(suave);
            addView(t);
            pintar(isFocused());
            return t;
        }

        Tarjeta anillo(Anillo a, int lado) {
            anillo = a;
            LayoutParams q = new LayoutParams(dp(getContext(), lado), dp(getContext(), lado));
            q.bottomMargin = dp(getContext(), 8);
            addView(a, q);
            return this;
        }

        /** Renglón con un ícono pequeño y un dato. */
        Tarjeta dato(final int icono, String s) {
            final Context c = getContext();
            LinearLayout l = new LinearLayout(c);
            l.setGravity(Gravity.CENTER);
            View i =
                    new View(c) {
                        @Override
                        protected void onDraw(Canvas k) {
                            dibujar(
                                    k,
                                    c,
                                    icono,
                                    getWidth() / 2f,
                                    getHeight() / 2f,
                                    getWidth(),
                                    Tarjeta.this.isFocused() ? Ui.SOBRE : Ui.ACENTO);
                        }
                    };
            LayoutParams q = new LayoutParams(dp(c, 20), dp(c, 20));
            q.rightMargin = dp(c, 8);
            l.addView(i, q);
            TextView t = Ui.texto(c, s, 16, Ui.TEXTO, false);
            t.setTypeface(Ui.redonda(c));
            textos.add(t);
            suaves.add(false);
            l.addView(t);
            LayoutParams m = new LayoutParams(-1, -2);
            m.topMargin = dp(c, 5);
            addView(l, m);
            return this;
        }

        /** Cómo está, con palabras y no solo con color. */
        void estado(String s, int color) {
            Context c = getContext();
            TextView t = Ui.texto(c, s, 15, Ui.TINTA, false);
            t.setTypeface(Ui.redonda(c));
            t.setBackground(Ui.caja(c, color, 11));
            t.setPadding(dp(c, 12), dp(c, 1), dp(c, 12), dp(c, 1));
            LayoutParams q = new LayoutParams(-2, -2);
            q.topMargin = dp(c, 7);
            addView(t, q);
        }

        /** Esquina superior: 1 listo, 0 falta, 2 por comprobar. */
        Tarjeta marca(int m) {
            marca = m;
            invalidate();
            return this;
        }

        Tarjeta elegida(boolean si) {
            elegida = si;
            pintar(isFocused());
            return this;
        }

        Tarjeta ajuste(Ui.Ajuste a, Runnable cambia) {
            ajuste = a;
            this.cambia = cambia;
            cambia.run();
            return this;
        }

        private void mover(int k) {
            ajuste.mover(k);
            cambia.run();
            invalidate();
        }

        @Override
        public boolean onKeyDown(int k, KeyEvent e) {
            if (ajuste != null
                    && (k == KeyEvent.KEYCODE_DPAD_UP || k == KeyEvent.KEYCODE_DPAD_DOWN)) {
                mover(k == KeyEvent.KEYCODE_DPAD_UP ? 1 : -1);
                return true;
            }
            return super.onKeyDown(k, e);
        }

        /** Con mouse o pantalla táctil, el tercio de arriba suma y el de abajo resta. */
        @Override
        public boolean onTouchEvent(MotionEvent e) {
            if (ajuste == null) return super.onTouchEvent(e);
            if (e.getAction() == MotionEvent.ACTION_UP) {
                requestFocusFromTouch();
                if (e.getY() < getHeight() / 3f) {
                    mover(1);
                } else if (e.getY() > getHeight() * 2 / 3f) {
                    mover(-1);
                }
            }
            return true;
        }

        @Override
        public boolean performClick() {
            if (ajuste == null) return super.performClick();
            View s = focusSearch(FOCUS_RIGHT);
            if (s == null || s == this) s = focusSearch(FOCUS_DOWN);
            if (s != null) s.requestFocus();
            return true;
        }

        @Override
        protected void onFocusChanged(boolean f, int d, Rect r) {
            super.onFocusChanged(f, d, r);
            pintar(f);
            animate().scaleX(f ? 1.05f : 1).scaleY(f ? 1.05f : 1).setDuration(120);
        }

        private void pintar(boolean f) {
            GradientDrawable b = Ui.caja(getContext(), f ? Ui.FOCO : Ui.TARJETA, 18);
            if (elegida && !f) b.setStroke(dp(getContext(), 3), Ui.LUZ);
            setBackground(b);
            for (int i = 0; i < textos.size(); i++) {
                textos.get(i)
                        .setTextColor(
                                f
                                        ? (suaves.get(i) ? Ui.SOBRE2 : Ui.SOBRE)
                                        : suaves.get(i) ? Ui.SUAVE : Ui.TEXTO);
            }
            if (anillo != null) {
                anillo.foco = f;
                anillo.invalidate();
            }
        }

        @Override
        protected void dispatchDraw(Canvas k) {
            super.dispatchDraw(k);
            Context c = getContext();
            if (ajuste != null && isFocused()) {
                for (int s = -1; s <= 1; s += 2) {
                    float x = getWidth() / 2f,
                            y = s < 0 ? dp(c, 6) : getHeight() - dp(c, 6),
                            h = dp(c, 9);
                    f.reset();
                    f.moveTo(x, y);
                    f.lineTo(x - h, y - s * h);
                    f.lineTo(x + h, y - s * h);
                    f.close();
                    p.setColor(Ui.SOBRE);
                    k.drawPath(f, p);
                }
            }
            if (marca < 0) return;
            float r = dp(c, 13), x = getWidth() - r - dp(c, 8), y = r + dp(c, 8);
            p.setColor(marca == 1 ? Ui.BIEN : marca == 0 ? Ui.FALLA : Ui.LUZ);
            k.drawCircle(x, y, r, p);
            if (marca == 1) {
                dibujar(k, c, R.drawable.i_listo, x, y, dp(c, 18), Ui.TINTA);
                return;
            }
            p.setColor(Ui.TINTA);
            p.setTextAlign(Paint.Align.CENTER);
            p.setTypeface(Ui.redonda(c));
            p.setTextSize(dp(c, 18));
            k.drawText(marca == 0 ? "!" : "?", x, y + dp(c, 6), p);
        }
    }

    /**
     * El día de hoy en una barra de 24 horas: en amarillo, cuándo se puede usar el TV; en gris, la
     * noche.
     */
    static final class Dia extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final int abre, cierra;

        Dia(Context c, int abre, int cierra) {
            super(c);
            this.abre = abre;
            this.cierra = cierra;
            p.setTypeface(Ui.redonda(c));
        }

        private static String hora(int m) {
            return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60);
        }

        @Override
        protected void onDraw(Canvas k) {
            Context c = getContext();
            float w = getWidth(), h = dp(c, 26), a = w * abre / 1440, b = w * cierra / 1440;
            r.set(0, 0, w, h);
            p.setColor(Ui.CARRIL);
            k.drawRoundRect(r, h / 2, h / 2, p);
            r.set(a, 0, b, h);
            p.setColor(Ui.LUZ);
            k.drawRoundRect(r, h / 2, h / 2, p);
            dibujar(k, c, R.drawable.i_tema, (a + b) / 2, h / 2, dp(c, 18), Ui.TINTA);
            if (abre > 90) dibujar(k, c, R.drawable.i_dormir, a / 2, h / 2, dp(c, 16), Ui.SUAVE);
            if (cierra < 1350) {
                dibujar(k, c, R.drawable.i_dormir, (b + w) / 2, h / 2, dp(c, 16), Ui.SUAVE);
            }
            p.setColor(Ui.TEXTO);
            p.setTextSize(dp(c, 15));
            p.setTextAlign(Paint.Align.CENTER);
            float margen = dp(c, 22);
            if (abre > 0) k.drawText(hora(abre), Math.max(margen, a), h + dp(c, 18), p);
            if (cierra < 1440) k.drawText(hora(cierra), Math.min(w - margen, b), h + dp(c, 18), p);
        }
    }

    /** Botón de la guía: amarillo si es el principal. */
    static TextView boton(final Context c, String s, final boolean principal) {
        final TextView t = Ui.texto(c, s, 19, Ui.TINTA, false);
        t.setTypeface(Ui.redonda(c));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 26), dp(c, 11), dp(c, 26), dp(c, 15));
        t.setFocusable(true);
        t.setClickable(true);
        t.setSingleLine(true);
        final Runnable pintar =
                new Runnable() {
                    @Override
                    public void run() {
                        boolean f = t.isFocused();
                        t.setBackground(
                                f
                                        ? Ui.boton(c, Ui.FOCO, 0xFF9DB4C6)
                                        : principal
                                                ? Ui.boton(c, Ui.LUZ, 0xFFD99A2B)
                                                : Ui.boton(c, Ui.BOTON, Ui.BOTON2));
                        t.setTextColor(f ? Ui.SOBRE : principal ? Ui.TINTA : Ui.TEXTO);
                        t.setPadding(dp(c, 26), dp(c, 11), dp(c, 26), dp(c, 15));
                        t.animate().scaleX(f ? 1.05f : 1).scaleY(f ? 1.05f : 1).setDuration(120);
                    }
                };
        t.setTag(pintar);
        pintar.run();
        return t;
    }
}
