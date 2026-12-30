// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.SparseArray;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.InputStream;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Colores y piezas comunes. Pensado para verse a 3 metros y usarse con las flechas del control. */
final class Ui {
    /** Avisos: iguales en todos los temas. */
    static final int ROJO = 0xFFC62F33, ROJO2 = 0xFF8A1C20, BIEN = 0xFF9BE3B0, FALLA = 0xFFFF9B85;

    /** El relleno de lo elegido, su borde y el texto encima. Cambian con el color del TV. */
    static int LUZ, LUZ2, TINTA, CLARO;

    /** El color de este TV: ver {@link Colores}. */
    static int TV;

    /**
     * Cambian con el tema. ACENTO es para textos e íconos; SOBRE, para lo que va encima del foco.
     */
    static int FONDO,
            PANEL,
            TARJETA,
            CARRIL,
            FOCO,
            TEXTO,
            SUAVE,
            ACENTO,
            ALERTA,
            SOBRE,
            SOBRE2,
            BOTON,
            BOTON2,
            CASILLA,
            CASILLA2;

    static boolean claro;
    private static boolean coral;
    private static int[] entrada;

    static {
        tema(false, 0);
    }

    /** Se llama antes de armar cada pantalla. */
    static void tema(boolean c, int color) {
        int[] t = Colores.tema(color, c);
        claro = c;
        FONDO = t[Colores.FONDO];
        PANEL = t[Colores.PANEL];
        TARJETA = t[Colores.TARJETA];
        CARRIL = t[Colores.CARRIL];
        FOCO = t[Colores.FOCO];
        TEXTO = t[Colores.TEXTO];
        SUAVE = t[Colores.SUAVE];
        ACENTO = t[Colores.ACENTO];
        ALERTA = t[Colores.ALERTA];
        SOBRE = t[Colores.SOBRE];
        SOBRE2 = t[Colores.SOBRE2];
        BOTON = t[Colores.BOTON];
        BOTON2 = t[Colores.BOTON2];
        CASILLA = t[Colores.CASILLA];
        CASILLA2 = t[Colores.CASILLA2];
        LUZ = Colores.luz(color);
        LUZ2 = Colores.luz2(color);
        TINTA = Colores.tinta(color);
        CLARO = Colores.claro(color);
        TV = Colores.tv(color);
        coral = Colores.coral(color);
        entrada = Colores.entrada(color, c);
        Dibujo.claro = c;
        Dibujo.luz = LUZ;
    }

    static int dp(Context c, float x) {
        return Math.round(x * c.getResources().getDisplayMetrics().density);
    }

    /**
     * Configuración con la que esta pantalla mide 960 x 540 dp, sea cual sea la densidad que
     * declare el equipo.
     */
    static Configuration medida(Context c) {
        DisplayMetrics m = new DisplayMetrics();
        ((WindowManager) c.getSystemService(Context.WINDOW_SERVICE))
                .getDefaultDisplay()
                .getRealMetrics(m);
        Configuration f = new Configuration();
        f.densityDpi = Equipo.densidad(m.widthPixels, m.heightPixels);
        // Se respeta la letra grande del sistema hasta donde cabe.
        f.fontScale = Math.max(.9f, Math.min(1.15f, c.getResources().getConfiguration().fontScale));
        return f;
    }

    static Context tele(Context c) {
        return c.createConfigurationContext(medida(c));
    }

    /** El logo con el nombre, en los colores del tema. */
    static ImageView logo(Context c) {
        ImageView v = new ImageView(c);
        v.setImageResource(
                coral
                        ? claro ? R.drawable.logo_coral_claro : R.drawable.logo_coral_oscuro
                        : claro ? R.drawable.logo_claro : R.drawable.logo_oscuro);
        v.setContentDescription(Idioma.t(c, R.string.app));
        return v;
    }

    private static final int[] ICONOS = {
        R.drawable.icono_azul,
        R.drawable.icono_noche,
        R.drawable.icono_rojo,
        R.drawable.icono_marino
    };

    /** El ícono de la marca en el color de un TV. */
    static ImageView icono(Context c, int color) {
        ImageView v = new ImageView(c);
        v.setImageResource(ICONOS[color]);
        return v;
    }

    /** Una etiqueta con el nombre del TV sobre su color. */
    static void etiqueta(TextView t) {
        Context c = t.getContext();
        GradientDrawable g = caja(c, TV, 9);
        // Noche y Marino son también el fondo: el borde los separa.
        g.setStroke(dp(c, 1), CARRIL);
        t.setTextColor(CLARO);
        t.setBackground(g);
        t.setPadding(dp(c, 10), dp(c, 2), dp(c, 10), dp(c, 3));
    }

    static GradientDrawable caja(Context c, int color, float radio) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radio));
        return g;
    }

    static StateListDrawable campo(Context c) {
        GradientDrawable f = caja(c, TARJETA, 10);
        f.setStroke(dp(c, 3), LUZ);
        StateListDrawable s = new StateListDrawable();
        s.addState(new int[] {android.R.attr.state_focused}, f);
        s.addState(new int[] {}, caja(c, TARJETA, 10));
        return s;
    }

    static TextView texto(Context c, String s, float sp, int color, boolean fuerte) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (fuerte) t.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return t;
    }

    /** Barra de avance. */
    static final class Barra extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private final float f;

        Barra(Context c, float fraccion) {
            super(c);
            f = Math.max(0, Math.min(1, fraccion));
        }

        @Override
        protected void onDraw(Canvas k) {
            float a = getWidth(), h = getHeight();
            r.set(0, 0, a, h);
            p.setColor(CARRIL);
            k.drawRoundRect(r, h / 2, h / 2, p);
            if (f <= 0) return;
            r.set(0, 0, Math.max(h, a * f), h);
            p.setColor(f >= 1 ? ALERTA : LUZ);
            k.drawRoundRect(r, h / 2, h / 2, p);
        }
    }

    /**
     * Vista animada. Se detiene si no se ve o si el TV tiene desactivadas las animaciones, y entre
     * un movimiento y otro no se redibuja: ver {@link #espera}.
     */
    abstract static class Animada extends View {
        /**
         * 30 y 15 cuadros por segundo. Con menos de 18 reales el equipo no puede: se queda en 10.
         */
        static final long FLUIDO = 33, LENTO = 66, MINIMO = 100;

        final Dibujo dibujo = new Dibujo();
        final float dp = getResources().getDisplayMetrics().density;
        final boolean animar;
        final long inicio = SystemClock.uptimeMillis();
        private long previo, pedida;
        private float ritmo = FLUIDO;
        private boolean lento;

        /** Uno solo en espera: si no, cada redibujado por otra causa sumaría una cadena más. */
        private final Runnable siguiente =
                new Runnable() {
                    @Override
                    public void run() {
                        invalidate();
                    }
                };

        Animada(Context c) {
            super(c);
            animar =
                    Settings.Global.getFloat(
                                    c.getContentResolver(),
                                    Settings.Global.ANIMATOR_DURATION_SCALE,
                                    1)
                            > 0;
            dibujo.letra(redonda(c));
        }

        abstract void cuadro(Canvas k, long t);

        /**
         * Milisegundos hasta el próximo cuadro distinto. Por defecto, 30 por segundo y 15 después
         * de 2 minutos, para no calentar el TV en bloqueos largos.
         */
        long espera(long t) {
            return t < 120000 ? FLUIDO : LENTO;
        }

        @Override
        protected void onDraw(Canvas k) {
            long t = SystemClock.uptimeMillis() - inicio;
            cuadro(k, animar ? t : 400);
            // Solo cuentan los cuadros que se pidieron seguidos.
            if (pedida == FLUIDO && t - previo < 1000) {
                ritmo += (t - previo - ritmo) * .05f;
                if (ritmo > 55) lento = true;
            }
            previo = t;
            removeCallbacks(siguiente);
            if (!animar || !isShown()) return;
            long e = espera(t);
            pedida = e;
            postDelayed(siguiente, lento ? Math.max(MINIMO, e) : e);
        }

        @Override
        protected void onWindowVisibilityChanged(int v) {
            super.onWindowVisibilityChanged(v);
            if (v == VISIBLE) invalidate();
            else removeCallbacks(siguiente);
        }

        @Override
        protected void onDetachedFromWindow() {
            super.onDetachedFromWindow();
            removeCallbacks(siguiente);
        }
    }

    static Lottie lottie(Context c, int recurso) {
        try (InputStream i = c.getResources().openRawResource(recurso)) {
            return Lottie.abrir(i);
        } catch (Exception e) {
            Log.e("TVTimer", "animación", e);
            return null;
        }
    }

    /**
     * Animaciones Lottie. Con varias, cambia cada tres bucles, justo cuando una termina. Cada una
     * se lee al usarla.
     */
    static final class Escena extends Animada {
        private static final long TURNO = 3 * Dibujo.BUCLE;

        /** Pasados dos minutos se mueve en un bucle de cada cuatro; empalman, así que no salta. */
        private static final long ATENTO = 25 * Dibujo.BUCLE, RONDA = 4 * Dibujo.BUCLE;

        /** El único dibujo que no cuenta nada nuevo: descansa desde el segundo bucle. */
        private long atento = ATENTO;

        private final int[] recursos;
        private final SparseArray<Lottie> leidas = new SparseArray<Lottie>();
        private int vista;

        Escena(Context c, int... recursos) {
            super(c);
            this.recursos = recursos;
        }

        /** Cuál toca ahora, para que el globo diga lo mismo. */
        int actual() {
            int i = (int) ((SystemClock.uptimeMillis() - inicio) / TURNO % recursos.length);
            if (i != vista) {
                vista = i;
                invalidate();
            }
            return i;
        }

        @Override
        void cuadro(Canvas k, long t) {
            int r = recursos[animar ? (int) (t / TURNO % recursos.length) : vista];
            if (leidas.indexOfKey(r) < 0) leidas.put(r, lottie(getContext(), r));
            Lottie x = leidas.get(r);
            // Sin animaciones se muestra un cuadro con el dibujo ya completo.
            Lottie.claro = claro;
            if (x != null) x.dibujar(k, getWidth() / x.ancho, !animar ? 3600 : quieto(t) ? 0 : t);
            Lottie.claro = false;
        }

        /** Para acompañar una pantalla en la que se hace otra cosa. */
        Escena discreta() {
            atento = 2 * Dibujo.BUCLE;
            return this;
        }

        private boolean quieto(long t) {
            return t >= atento && (t - atento) % RONDA < RONDA - Dibujo.BUCLE;
        }

        @Override
        long espera(long t) {
            if (quieto(t)) return RONDA - Dibujo.BUCLE - (t - atento) % RONDA;
            return t < atento ? FLUIDO : LENTO;
        }
    }

    /**
     * El gato o la osita en su círculo. Al saludar se asoma fuera de él y vuelve a entrar. Con dos
     * personajes, se turnan: uno se oculta para que salga el otro. La vista es más grande que el
     * círculo, para dejarle sitio.
     */
    static final class Personaje extends Animada {
        /** Tamaño de la vista respecto del círculo. */
        static final float AIRE = 1.25f;

        private static final long TURNO = 50000;
        private static final int[] DE_FRENTE = {R.raw.saluda_gato, R.raw.saluda_osita},
                DE_LADO = {R.raw.mira_gato, R.raw.mira_osita},
                FELIZ = {R.raw.feliz_gato, R.raw.feliz_osita};
        private final Path recorte = new Path();
        private final Paint pincel = new Paint(Paint.ANTI_ALIAS_FLAG);
        private Lottie[] l, feliz;
        private int[] adornos;
        private boolean espejo;

        /** Cuánto después saluda; ver {@link Equipo#CONTESTA}. */
        private long desfase;

        /** El color liso que tiene detrás, si lo es: taparlo cuesta mucho menos que recortar. */
        private int liso;

        private final Path tapa = new Path();
        private boolean elegido;

        /** Cuándo empezó a celebrar y quién; 0 si no. */
        private long celebra;

        private int quien;

        /** El círculo general: los dos personajes, con sus colores de siempre. */
        Personaje(Context c) {
            super(c);
            l = new Lottie[] {lottie(c, DE_FRENTE[0]), lottie(c, DE_FRENTE[1])};
            adornos = new int[] {Ingreso.COLORES[0], Ingreso.COLORES[6]};
            feliz = new Lottie[] {lottie(c, FELIZ[0]), lottie(c, FELIZ[1])};
        }

        /**
         * El círculo de un hijo.
         *
         * @param mira hacia dónde: -1 a la izquierda, 1 a la derecha, 0 al frente
         * @param turno 1 si le contesta a su hermano, que saluda primero
         */
        Personaje(Context c, Ingreso.Hijo h, int mira, int turno) {
            super(c);
            poner(h, mira);
            desfase = turno * Equipo.CONTESTA;
        }

        void poner(Ingreso.Hijo h, int mira) {
            l = new Lottie[] {lottie(getContext(), (mira == 0 ? DE_FRENTE : DE_LADO)[h.quien])};
            adornos = new int[] {Ingreso.COLORES[h.color]};
            feliz = new Lottie[] {lottie(getContext(), FELIZ[h.quien])};
            espejo = mira < 0;
            invalidate();
        }

        /** Pulgar arriba: el que está a la vista se alegra porque lo eligieron. */
        void celebrar() {
            long t = SystemClock.uptimeMillis() - inicio;
            quien = (int) (t / TURNO % l.length);
            celebra = Math.max(1, t);
            invalidate();
        }

        Personaje sobre(int color) {
            liso = color;
            return this;
        }

        private boolean turnos() {
            return l.length > 1;
        }

        /** Con dos personajes, el tiempo empieza de nuevo cada vez que sale uno. */
        private long suyo(long t) {
            return turnos() ? t % TURNO + (t < TURNO ? 0 : Equipo.CALMA) : t - desfase;
        }

        @Override
        long espera(long t) {
            if (celebra > 0) return FLUIDO;
            long q = Equipo.quieto(suyo(t)), d = t % TURNO;
            if (turnos()) {
                // Al salir y al ocultarse siempre se mueve.
                if (d < Equipo.SALE || d >= TURNO - Equipo.SE_VA) return FLUIDO;
                q = Math.min(q, TURNO - Equipo.SE_VA - d);
            }
            // Asomarse es lo que se nota; lo demás son movimientos lentos.
            return q > 0 ? q : Equipo.enCiclo(suyo(t)) < 3000 ? FLUIDO : LENTO;
        }

        @Override
        protected void onSizeChanged(int w, int h, int a, int b) {
            super.onSizeChanged(w, h, a, b);
            float r = w / AIRE / 2, x = w / 2f, y = h - r - dp * 2;
            tapa.reset();
            // Todo lo que queda por debajo de la mitad, menos el medio círculo.
            tapa.moveTo(0, y);
            tapa.lineTo(0, h);
            tapa.lineTo(w, h);
            tapa.lineTo(w, y);
            tapa.arcTo(new RectF(x - r + dp, y - r + dp, x + r - dp, y + r - dp), 0, 180);
            tapa.close();
        }

        void elegir(boolean x) {
            if (x == elegido) return;
            elegido = x;
            invalidate();
        }

        @Override
        void cuadro(Canvas k, long t) {
            boolean turnos = l.length > 1;
            boolean alegre = celebra > 0;
            int i = alegre ? quien : turnos && animar ? (int) (t / TURNO % l.length) : 0;
            long d = t % TURNO;
            float w = getWidth(), h = getHeight(), lado = w / AIRE, r = lado / 2;
            float x = w / 2, y = h - r - dp * 2;
            int fondo = fondo(adornos[i]);
            if (turnos && t >= TURNO && !alegre) {
                // El color cambia mientras el personaje está oculto.
                fondo = Dibujo.mezcla(fondo(adornos[1 - i]), fondo, d / 400f);
            }
            pincel.setStyle(Paint.Style.FILL);
            pincel.setColor(fondo);
            k.drawCircle(x, y, r, pincel);
            pincel.setStyle(Paint.Style.STROKE);
            pincel.setStrokeWidth(dp * (elegido ? 6 : 3));
            pincel.setColor(elegido ? LUZ : Dibujo.mezcla(fondo, 0xFFFFFFFF, .22f));
            k.drawCircle(x, y, r - dp, pincel);
            Lottie dibujado = alegre ? feliz[i] : l[i];
            if (dibujado == null) return;
            float fuera = 0, oculto = 0;
            long cuadro = 870;
            if (alegre) {
                cuadro = Math.min(t - celebra, Equipo.ALEGRIA);
                fuera = Math.min(1, cuadro / 250f);
            } else if (animar) {
                long u = Equipo.enCiclo(suyo(t));
                fuera = Equipo.asoma(u);
                cuadro = Equipo.cuadroSaludo(u);
                if (turnos) oculto = Equipo.oculto(d, TURNO);
            }
            k.save();
            boolean tapar = liso != 0 && oculto <= 0;
            if (tapar) {
                k.clipRect(0, 0, w, h);
            } else {
                recorte.reset();
                recorte.addCircle(x, y, r - dp, Path.Direction.CW);
                // Por arriba puede salirse; por abajo, el círculo lo tapa. Al salir y al ocultarse
                // no debe verse fuera del círculo.
                if (oculto <= 0) recorte.addRect(0, 0, w, y, Path.Direction.CW);
                k.clipPath(recorte);
            }
            // En reposo se ve de los hombros arriba; al saludar saca la cabeza del círculo.
            float e = lado / dibujado.ancho * 1.2f;
            k.translate(x, y + r + lado * (.5f - .42f * fuera + oculto));
            k.scale(espejo ? -e : e, e);
            k.translate(-dibujado.ancho / 2, -218);
            Lottie.adorno = adornos[i];
            dibujado.dibujar(k, 1, cuadro);
            Lottie.adorno = 0;
            k.restore();
            if (tapar) {
                pincel.setStyle(Paint.Style.FILL);
                int borde = pincel.getColor();
                pincel.setColor(liso);
                k.drawPath(tapa, pincel);
                pincel.setColor(borde);
                pincel.setStyle(Paint.Style.STROKE);
            }
            // La mitad de abajo del borde queda delante del personaje.
            k.save();
            k.clipRect(0, y, w, h);
            k.drawCircle(x, y, r - dp, pincel);
            k.restore();
        }

        /** Un tono más oscuro del mismo color, para que el adorno resalte y el círculo combine. */
        static int fondo(int adorno) {
            return Dibujo.mezcla(adorno, 0xFF10212E, .48f);
        }
    }

    /**
     * Entrada animada al encender. Cubre la pantalla de bloqueo, que ya está puesta debajo, y se va
     * sola.
     */
    static final class Intro extends View {
        private static final long DURA = 3500, SALIDA = 350;
        private final Lottie l;
        private final PowerManager energia;
        private final Runnable fin;
        private final boolean deDia = claro;
        private final int[] marca = entrada;
        private long inicio;
        private boolean lista;

        Intro(Context c, PowerManager energia, Runnable fin) {
            super(c);
            this.energia = energia;
            this.fin = fin;
            l = lottie(c, R.raw.intro);
        }

        /** Con las animaciones del TV desactivadas no se muestra. */
        static boolean permitida(Context c) {
            return Settings.Global.getFloat(
                            c.getContentResolver(), Settings.Global.ANIMATOR_DURATION_SCALE, 1)
                    > 0;
        }

        /** Ya se ve moverse: cambiarle los colores se notaría. */
        boolean empezo() {
            return inicio > 0 && SystemClock.uptimeMillis() >= inicio;
        }

        void terminar() {
            if (!lista) {
                lista = true;
                post(fin);
            }
        }

        @Override
        protected void onDraw(Canvas k) {
            if (lista) return;
            // Con el TV apagado espera: empieza cuando la pantalla se enciende.
            if (!energia.isInteractive()) {
                k.drawColor(marca[0]);
                inicio = 0;
                postInvalidateDelayed(500);
                return;
            }
            long a = SystemClock.uptimeMillis();
            if (inicio == 0) inicio = a + 300;
            long t = Math.max(0, a - inicio);
            if (l == null || t >= DURA) {
                terminar();
                return;
            }
            setAlpha(t < DURA - SALIDA ? 1 : (DURA - t) / (float) SALIDA);
            k.drawColor(marca[0]);
            float e = Math.max(getWidth() / l.ancho, getHeight() / l.alto);
            k.save();
            k.translate((getWidth() - l.ancho * e) / 2, (getHeight() - l.alto * e) / 2);
            Lottie.claro = deDia;
            Lottie.marca = marca;
            l.dibujar(k, e, t);
            Lottie.marca = null;
            Lottie.claro = false;
            k.restore();
            postInvalidateDelayed(16);
        }
    }

    /** Letra redondeada de las pantallas para niños (Nunito, licencia OFL). */
    private static Typeface nunito;

    static Typeface redonda(Context c) {
        if (nunito == null) {
            try {
                nunito = Typeface.createFromAsset(c.getAssets(), "nunito.ttf");
            } catch (RuntimeException e) {
                nunito = Typeface.DEFAULT_BOLD;
            }
        }
        return nunito;
    }

    static final class BarraViva extends Animada {
        private float f = 1;

        BarraViva(Context c) {
            super(c);
        }

        void poner(float fraccion) {
            f = Math.max(0, Math.min(1, fraccion));
            invalidate();
        }

        @Override
        void cuadro(Canvas k, long t) {
            dibujo.barra(k, getWidth(), getHeight(), f, t);
        }

        /** El brillo solo acompaña los primeros dos minutos. */
        @Override
        long espera(long t) {
            return t < 120000 ? LENTO : 1000;
        }
    }

    static final class Globo extends TextView {
        private final Dibujo dibujo = new Dibujo();

        Globo(Context c) {
            super(c);
            setTypeface(redonda(c));
            setTextSize(28);
            setTextColor(TEXTO);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinHeight(dp(c, 104));
            setPadding(dp(c, 36), dp(c, 16), dp(c, 22), dp(c, 16));
        }

        @Override
        protected void onDraw(Canvas k) {
            dibujo.globo(k, getWidth(), getHeight(), getResources().getDisplayMetrics().density);
            super.onDraw(k);
        }
    }

    /** Código QR, con su tarjeta clara y su margen. */
    static final class CodigoQr extends View {
        private final boolean[][] m;
        private final Dibujo dibujo = new Dibujo();

        CodigoQr(Context c, String s) {
            super(c);
            m = Qr.crear(s);
        }

        /** Cuadrado, y más chico si no hay lugar. */
        @Override
        protected void onMeasure(int w, int h) {
            int l = Math.min(tope(w), tope(h));
            setMeasuredDimension(l, l);
        }

        private int tope(int medida) {
            return MeasureSpec.getMode(medida) == MeasureSpec.UNSPECIFIED
                    ? dp(getContext(), 170)
                    : MeasureSpec.getSize(medida);
        }

        @Override
        protected void onDraw(Canvas k) {
            dibujo.qr(k, m, Math.min(getWidth(), getHeight()));
        }
    }

    /** Botón plano con borde inferior grueso. */
    static Drawable boton(Context c, int color, int borde) {
        LayerDrawable l =
                new LayerDrawable(new Drawable[] {caja(c, borde, 16), caja(c, color, 16)});
        l.setLayerInset(1, 0, 0, 0, dp(c, 4));
        return l;
    }

    /**
     * Cuenta regresiva sobre el video. Se redibuja una vez por segundo, para no quitarle fluidez.
     */
    static final class Cronometro extends LinearLayout {
        private final TextView texto;
        private final View aro;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF r = new RectF();
        private float parte = 1;
        private int nivel = -1, color = CLARO;

        Cronometro(Context c) {
            super(c);
            setGravity(Gravity.CENTER_VERTICAL);
            setPadding(dp(c, 10), dp(c, 6), dp(c, 14), dp(c, 6));
            aro =
                    new View(c) {
                        @Override
                        protected void onDraw(Canvas k) {
                            float a = getWidth(), g = a * .16f;
                            p.setStyle(Paint.Style.STROKE);
                            p.setStrokeWidth(g);
                            p.setStrokeCap(Paint.Cap.ROUND);
                            r.set(g / 2, g / 2, a - g / 2, a - g / 2);
                            p.setColor(color & 0x00FFFFFF | 0x40000000);
                            k.drawArc(r, 0, 360, false, p);
                            p.setColor(color);
                            k.drawArc(r, -90, 360 * parte, false, p);
                        }
                    };
            LayoutParams l = new LayoutParams(dp(c, 22), dp(c, 22));
            l.rightMargin = dp(c, 9);
            addView(aro, l);
            texto = new TextView(c);
            texto.setTypeface(redonda(c));
            texto.setTextSize(21);
            texto.setFontFeatureSettings("tnum");
            texto.setGravity(Gravity.CENTER);
            texto.setMinWidth((int) texto.getPaint().measureText("00:00") + dp(c, 2));
            addView(texto);
        }

        void poner(long ms, long tope) {
            texto.setText(Equipo.corto(ms));
            parte = Math.max(0, Math.min(1, ms / (float) Math.max(tope, 1)));
            int n = Equipo.urgencia(ms);
            if (n != nivel) {
                nivel = n;
                color = n == 0 ? CLARO : n == 1 ? TINTA : 0xFFFFFFFF;
                texto.setTextColor(color);
                setBackground(
                        caja(
                                getContext(),
                                n == 0 ? 0xB314222C : n == 1 ? 0xE6FFC857 : 0xF0D8232F,
                                22));
            }
            aro.invalidate();
        }
    }

    /** Tiempo que falta para el próximo bloqueo. */
    static final class Contador extends Animada {
        private final long fin, tope;
        private final boolean grande;
        private final Lottie reloj;
        private long segundo = -1;
        private String s = "";

        Contador(Context c, long falta, long tope, boolean grande) {
            super(c);
            fin = SystemClock.uptimeMillis() + falta;
            this.tope = tope;
            this.grande = grande;
            reloj = grande ? lottie(c, R.raw.reloj) : null;
        }

        @Override
        void cuadro(Canvas k, long t) {
            long ms = Math.max(0, fin - SystemClock.uptimeMillis()), x = (ms + 999) / 1000;
            if (x != segundo) {
                segundo = x;
                s = Long.toString(x);
            }
            if (!grande) {
                dibujo.contador(k, getWidth(), ms, tope);
                return;
            }
            if (reloj != null) reloj.dibujar(k, getWidth() / reloj.ancho, t);
            dibujo.segundos(k, getWidth(), ms, tope, s);
        }

        /** El chico va sobre el video, y su aro avanza menos de un punto por cuadro. */
        @Override
        long espera(long t) {
            return grande ? FLUIDO : 250;
        }
    }

    interface Ajuste {
        String texto();

        void mover(int paso);
    }

    /** Renglón de una lista. Enfocado, invierte sus colores y crece un poco. */
    static final class Fila extends LinearLayout {
        private final TextView titulo, valor;
        private final LinearLayout textos;
        private TextView sub;
        private Ajuste ajuste;
        private Boolean encendido;

        Fila(Context c, String t) {
            super(c);
            setGravity(Gravity.CENTER_VERTICAL);
            setFocusable(true);
            setClickable(true);
            setMinimumHeight(dp(c, 52));
            setPadding(dp(c, 20), dp(c, 8), dp(c, 20), dp(c, 8));
            textos = new LinearLayout(c);
            textos.setOrientation(VERTICAL);
            addView(textos, new LayoutParams(0, -2, 1));
            titulo = texto(c, t, 18, TEXTO, true);
            textos.addView(titulo);
            valor = texto(c, "", 17, ACENTO, false);
            valor.setGravity(Gravity.END);
            LayoutParams p = new LayoutParams(-2, -2);
            p.leftMargin = dp(c, 16);
            addView(valor, p);
            pintar(false);
        }

        Fila sub(String s) {
            if (sub == null) {
                sub = texto(getContext(), s, 14, SUAVE, false);
                textos.addView(sub);
            }
            sub.setText(s);
            pintar(isFocused());
            return this;
        }

        Fila icono(String paquete) {
            LayoutParams p = new LayoutParams(dp(getContext(), 36), dp(getContext(), 36));
            p.rightMargin = dp(getContext(), 16);
            addView(Iconos.crear(getContext(), paquete), 0, p);
            return this;
        }

        /** Delante del texto. */
        Fila figura(View f) {
            LayoutParams p = new LayoutParams(dp(getContext(), 48), dp(getContext(), 48));
            p.rightMargin = dp(getContext(), 16);
            addView(f, 0, p);
            return this;
        }

        Fila valor(String s) {
            valor.setText(s);
            return this;
        }

        Fila encendido(boolean si, String s) {
            encendido = si;
            valor.setText(s);
            valor.setTextSize(15);
            valor.setPadding(
                    dp(getContext(), 14),
                    dp(getContext(), 4),
                    dp(getContext(), 14),
                    dp(getContext(), 4));
            pintar(isFocused());
            return this;
        }

        Fila barra(float f) {
            LayoutParams p = new LayoutParams(-1, dp(getContext(), 8));
            p.topMargin = dp(getContext(), 8);
            p.bottomMargin = dp(getContext(), 4);
            textos.addView(new Barra(getContext(), f), p);
            return this;
        }

        /** Izquierda y derecha cambian el valor; OK también avanza. */
        Fila ajuste(Ajuste a) {
            ajuste = a;
            pintar(isFocused());
            return this;
        }

        private void mover(int paso) {
            ajuste.mover(paso);
            pintar(isFocused());
        }

        @Override
        public boolean performClick() {
            if (ajuste != null) {
                mover(1);
                return true;
            }
            return super.performClick();
        }

        @Override
        public boolean onKeyDown(int k, KeyEvent e) {
            if (ajuste != null
                    && (k == KeyEvent.KEYCODE_DPAD_LEFT || k == KeyEvent.KEYCODE_DPAD_RIGHT)) {
                mover(k == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1);
                return true;
            }
            return super.onKeyDown(k, e);
        }

        @Override
        protected void onFocusChanged(boolean f, int d, Rect r) {
            super.onFocusChanged(f, d, r);
            pintar(f);
            animate().scaleX(f ? 1.025f : 1).scaleY(f ? 1.025f : 1).setDuration(120);
        }

        private void pintar(boolean f) {
            Context c = getContext();
            setBackground(caja(c, f ? FOCO : TARJETA, 12));
            titulo.setTextColor(f ? SOBRE : TEXTO);
            if (sub != null) sub.setTextColor(f ? SOBRE2 : SUAVE);
            if (ajuste != null) {
                valor.setText(f ? "\u2039   " + ajuste.texto() + "   \u203a" : ajuste.texto());
            }
            valor.setTextColor(f ? SOBRE : ACENTO);
            if (encendido != null) {
                valor.setBackground(caja(c, encendido ? LUZ : f ? 0xFFCBD8DE : CARRIL, 14));
                valor.setTextColor(encendido || f ? TINTA : TEXTO);
            }
        }
    }

    /**
     * Íconos de las apps instaladas. Se leen fuera del hilo de la pantalla y se guardan ya
     * reducidos.
     */
    static final class Iconos {
        private static final ConcurrentHashMap<String, Bitmap> LISTOS =
                new ConcurrentHashMap<String, Bitmap>();
        private static final ExecutorService HILO = Executors.newSingleThreadExecutor();
        private static final Handler H = new Handler(Looper.getMainLooper());

        static ImageView crear(Context c, final String paquete) {
            final ImageView v = new ImageView(c);
            Bitmap b = LISTOS.get(paquete);
            if (b != null) {
                v.setImageBitmap(b);
                return v;
            }
            v.setBackground(caja(c, CARRIL, 12));
            final Context a = c.getApplicationContext();
            final int lado = dp(c, 56);
            HILO.execute(
                    new Runnable() {
                        @Override
                        public void run() {
                            final Bitmap n = leer(a, paquete, lado);
                            if (n == null) return;
                            LISTOS.put(paquete, n);
                            H.post(
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            v.setBackground(null);
                                            v.setImageBitmap(n);
                                        }
                                    });
                        }
                    });
            return v;
        }

        static Bitmap leer(Context c, String p, int lado) {
            try {
                Drawable d = c.getPackageManager().getApplicationIcon(p);
                Bitmap b = Bitmap.createBitmap(lado, lado, Bitmap.Config.ARGB_8888);
                d.setBounds(0, 0, lado, lado);
                d.draw(new Canvas(b));
                return b;
            } catch (Exception | OutOfMemoryError e) {
                return null;
            }
        }
    }

    /** Tarjeta de una app en la cuadrícula de límites: ícono, nombre, límite de hoy y avance. */
    static final class App extends LinearLayout {
        private final TextView nombre, limite;
        private final int color;

        App(Context c, String paquete, String n, String l, float avance, boolean bloqueada) {
            super(c);
            color = bloqueada ? ALERTA : avance >= 0 ? ACENTO : SUAVE;
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER_HORIZONTAL);
            setFocusable(true);
            setClickable(true);
            setPadding(dp(c, 10), dp(c, 12), dp(c, 10), dp(c, 8));
            setContentDescription(n + ", " + l);
            addView(Iconos.crear(c, paquete), new LayoutParams(dp(c, 46), dp(c, 46)));
            nombre = texto(c, n, 14, TEXTO, true);
            nombre.setGravity(Gravity.CENTER);
            nombre.setMaxLines(2);
            nombre.setEllipsize(TextUtils.TruncateAt.END);
            addView(nombre, new LayoutParams(-1, dp(c, 40)));
            limite = texto(c, l, 13, color, avance >= 0);
            limite.setGravity(Gravity.CENTER);
            limite.setSingleLine(true);
            limite.setEllipsize(TextUtils.TruncateAt.END);
            addView(limite, new LayoutParams(-1, -2));
            if (avance >= 0) {
                LayoutParams p = new LayoutParams(-1, dp(c, 6));
                p.topMargin = dp(c, 5);
                addView(new Barra(c, avance), p);
            }
            pintar(false);
        }

        @Override
        protected void onFocusChanged(boolean f, int d, Rect r) {
            super.onFocusChanged(f, d, r);
            pintar(f);
            animate().scaleX(f ? 1.07f : 1).scaleY(f ? 1.07f : 1).setDuration(120);
            setZ(f ? 1 : 0);
        }

        private void pintar(boolean f) {
            setBackground(caja(getContext(), f ? FOCO : TARJETA, 14));
            nombre.setTextColor(f ? SOBRE : TEXTO);
            limite.setTextColor(f ? SOBRE2 : color);
        }
    }

    /** Ficha del inicio: ícono, nombre y valor actual. */
    static final class Ficha extends LinearLayout {
        private final ImageView icono;
        private final TextView titulo, valor;
        private final boolean alerta;

        Ficha(Context c, int dibujo, String t, String v, boolean alerta) {
            super(c);
            this.alerta = alerta;
            setGravity(Gravity.CENTER_VERTICAL);
            setFocusable(true);
            setClickable(true);
            setPadding(dp(c, 12), dp(c, 4), dp(c, 8), dp(c, 4));
            setContentDescription(v.length() == 0 ? t : t + ", " + v);
            icono = new ImageView(c);
            icono.setImageResource(dibujo);
            addView(icono, new LayoutParams(dp(c, 26), dp(c, 26)));
            LinearLayout dice = new LinearLayout(c);
            dice.setOrientation(VERTICAL);
            LayoutParams p = new LayoutParams(0, -2, 1);
            p.leftMargin = dp(c, 10);
            addView(dice, p);
            titulo = texto(c, t, 15, TEXTO, true);
            // Sin un valor debajo, el nombre puede usar los dos renglones.
            titulo.setMaxLines(v.length() == 0 ? 2 : 1);
            titulo.setEllipsize(TextUtils.TruncateAt.END);
            dice.addView(titulo);
            valor = texto(c, v, 13, SUAVE, false);
            valor.setMaxLines(1);
            valor.setEllipsize(TextUtils.TruncateAt.END);
            valor.setVisibility(v.length() == 0 ? GONE : VISIBLE);
            dice.addView(valor);
            pintar(false);
        }

        @Override
        protected void onFocusChanged(boolean f, int d, Rect r) {
            super.onFocusChanged(f, d, r);
            pintar(f);
            animate().scaleX(f ? 1.05f : 1).scaleY(f ? 1.05f : 1).setDuration(120);
        }

        private void pintar(boolean f) {
            setBackground(caja(getContext(), f ? FOCO : TARJETA, 14));
            icono.setColorFilter(f ? SOBRE : alerta ? ALERTA : ACENTO);
            titulo.setTextColor(f ? SOBRE : TEXTO);
            valor.setTextColor(f ? SOBRE2 : alerta ? ALERTA : SUAVE);
        }
    }
}
