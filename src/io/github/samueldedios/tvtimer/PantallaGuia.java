// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Intent;
import android.graphics.Canvas;
import android.net.Uri;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.concurrent.Callable;

/** Primera configuración: bienvenida y cuatro pasos ilustrados. */
final class PantallaGuia extends Pantalla {
    PantallaGuia(MainActivity act) {
        super(act);
    }

    // ---- Primera configuración ----

    /**
     * Paso en curso, de 1 a 4; 0 si no hay guía. Se guarda, para seguir donde quedó si se sale o se
     * reinicia el TV.
     */
    int guia;

    private static final int[]
            G_TITULO =
                    {
                        R.string.gu_t0,
                        R.string.gu_t1,
                        R.string.gu_t2,
                        R.string.gu_t3,
                        R.string.gu_t4
                    },
            G_DICE =
                    {
                        R.string.gu_d0,
                        R.string.gu_d1,
                        R.string.gu_d2,
                        R.string.gu_d3,
                        R.string.gu_d4
                    },
            G_FRASE =
                    {
                        R.string.gu_f0,
                        R.string.gu_f1,
                        R.string.gu_f2,
                        R.string.gu_f3,
                        R.string.gu_f4
                    },
            G_ESCENA = {R.raw.baile, R.raw.libro, R.raw.candado, R.raw.pelota, R.raw.patines};

    private LinearLayout barraGuia;

    /**
     * Marco común: arriba, el avance; luego los personajes, que explican el paso en su globo; en
     * medio, las tarjetas, que se agregan a lo que devuelve; abajo, la frase para los padres y los
     * botones.
     */
    /** Lo que dicen los personajes. */
    private TextView dice;

    private LinearLayout pasoGuia(final int n) {
        Ui.tema(control.claro(), control.colorTv());
        act.volver =
                n == 0 || (n == 1 && !control.datos.prefs.getBoolean("guiaRepite", false))
                        ? null
                        : n == 1
                                ? new Runnable() {
                                    @Override
                                    public void run() {
                                        salirGuia();
                                    }
                                }
                                : new Runnable() {
                                    @Override
                                    public void run() {
                                        guia(n - 1);
                                    }
                                };
        act.clave = "guia" + n;
        act.cuenta = 0;
        act.pantallaAcerca.dejarDeCompartir();
        LinearLayout raiz = new LinearLayout(act);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(Ui.FONDO);
        raiz.setPadding(dp(48), dp(22), dp(48), dp(22));
        raiz.setClipToPadding(false);
        raiz.setClipChildren(false);
        LinearLayout arriba = new LinearLayout(act);
        arriba.setGravity(Gravity.CENTER_VERTICAL);
        arriba.addView(Ui.logo(act), new LinearLayout.LayoutParams(dp(170), dp(34)));
        arriba.addView(new View(act), new LinearLayout.LayoutParams(0, 1, 1));
        if (n > 0) {
            arriba.addView(
                    new Guia.Avance(
                            act,
                            n,
                            t(R.string.gu_r1),
                            t(R.string.gu_r2),
                            t(R.string.gu_r3),
                            t(R.string.gu_r4)),
                    new LinearLayout.LayoutParams(dp(500), dp(58)));
        }
        raiz.addView(arriba, new LinearLayout.LayoutParams(-1, dp(58)));

        LinearLayout dicen = new LinearLayout(act);
        dicen.setGravity(Gravity.CENTER_VERTICAL);
        dicen.addView(
                new Ui.Escena(act, G_ESCENA[n]), new LinearLayout.LayoutParams(dp(254), dp(146)));
        LinearLayout globo =
                new LinearLayout(act) {
                    private final Dibujo d = new Dibujo();

                    @Override
                    protected void onDraw(Canvas k) {
                        d.globo(
                                k,
                                getWidth(),
                                getHeight(),
                                getResources().getDisplayMetrics().density);
                    }
                };
        globo.setWillNotDraw(false);
        globo.setOrientation(LinearLayout.VERTICAL);
        globo.setGravity(Gravity.CENTER_VERTICAL);
        globo.setPadding(dp(38), dp(12), dp(24), dp(12));
        act.titulo = Ui.texto(act, t(G_TITULO[n]), 30, Ui.ACENTO, false);
        dice = Ui.texto(act, n == 2 ? "" : t(G_DICE[n]), 19, Ui.TEXTO, false);
        for (TextView x : new TextView[] {act.titulo, dice}) {
            x.setTypeface(Ui.redonda(act));
            globo.addView(x);
        }
        LinearLayout.LayoutParams g = new LinearLayout.LayoutParams(0, dp(118), 1);
        g.leftMargin = dp(8);
        dicen.addView(globo, g);
        raiz.addView(dicen, new LinearLayout.LayoutParams(-1, dp(146)));

        LinearLayout v = new LinearLayout(act);
        v.setGravity(Gravity.CENTER);
        v.setClipChildren(false);
        raiz.addView(v, new LinearLayout.LayoutParams(-1, 0, 1));

        barraGuia = new LinearLayout(act);
        barraGuia.setGravity(Gravity.CENTER_VERTICAL);
        barraGuia.setClipChildren(false);
        TextView c = Ui.texto(act, "\u2665", 26, 0xFFE5484D, false),
                f = Ui.texto(act, t(G_FRASE[n]), 17, Ui.ACENTO, false);
        f.setTypeface(Ui.redonda(act));
        f.setPadding(dp(10), 0, dp(16), 0);
        barraGuia.addView(c);
        barraGuia.addView(f, new LinearLayout.LayoutParams(0, -2, 1));
        raiz.addView(barraGuia, new LinearLayout.LayoutParams(-1, dp(56)));
        act.lado = new LinearLayout(act);
        act.setContentView(raiz);
        return v;
    }

    private Guia.Tarjeta tarjeta(LinearLayout v, int ancho, int alto, View.OnClickListener c) {
        Guia.Tarjeta x = new Guia.Tarjeta(act);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(ancho), dp(alto));
        p.leftMargin = p.rightMargin = dp(5);
        v.addView(x, p);
        if (c == null) {
            x.setFocusable(false);
            x.setClickable(false);
        } else {
            x.setOnClickListener(c);
            recordar(x);
        }
        return x;
    }

    private TextView botonGuia(String s, boolean principal, View.OnClickListener c) {
        final TextView x = Guia.boton(act, s, principal);
        x.setOnClickListener(c);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = dp(10);
        barraGuia.addView(x, p);
        recordar(x);
        final View.OnFocusChangeListener antes = x.getOnFocusChangeListener();
        x.setOnFocusChangeListener(
                new View.OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View y, boolean si) {
                        antes.onFocusChange(y, si);
                        ((Runnable) x.getTag()).run();
                    }
                });
        return x;
    }

    /** Lo primero que se ve al instalar, antes de crear el PIN. */
    void bienvenida() {
        // Sin PIN todavía no hay nada que proteger; así las flechas llegan a los botones.
        act.modo = MainActivity.DENTRO;
        LinearLayout v = pasoGuia(0);
        int[]
                ic =
                        {
                            R.drawable.i_perfil,
                            R.drawable.i_permisos,
                            R.drawable.i_unamas,
                            R.drawable.i_listo
                        },
                no = {R.string.gu_r1, R.string.gu_r2, R.string.gu_r3, R.string.gu_r4},
                que = {R.string.gu_t1, R.string.gu_t2, R.string.gu_t3, R.string.gu_t4};
        for (int i = 0; i < 4; i++) {
            Guia.Tarjeta x =
                    tarjeta(v, 206, 176, null)
                            .anillo(new Guia.Anillo(act, ic[i]).lleno(Ui.LUZ), 72);
            x.texto(i + 1 + ". " + t(no[i]), 20, false);
            x.texto(t(que[i]), 15, true);
        }
        botonGuia(
                t(R.string.gu_empezar),
                true,
                new AlPulsar() {
                    void pulsar() {
                        act.pedirPin(MainActivity.CREAR);
                    }
                });
    }

    /** Desde el menú: en el primer paso, Atrás vuelve al menú en vez de cerrar la app. */
    void repetirGuia() {
        control.datos.prefs.edit().putBoolean("guiaRepite", true).apply();
        guia(1);
    }

    private void salirGuia() {
        guia = 0;
        control.datos.prefs.edit().remove("guia").remove("guiaRepite").apply();
        act.pantallaMenu.menu();
    }

    void guia(int n) {
        guia = n;
        if (n != 2) act.pantallaPermisos.corto = "";
        control.datos.prefs.edit().putInt("guia", n).apply();
        if (n == 1) {
            guiaPerfil();
        } else if (n == 2) {
            guiaPermisos();
        } else if (n == 3) {
            guiaTiempos();
        } else {
            guiaResumen();
        }
    }

    /** Número y unidad para el centro de un anillo: 20 min, 2 h, 1:30 h. */
    private static void enAnillo(Guia.Anillo a, int m, int tope) {
        a.poner(
                m / (float) tope,
                m < 60
                        ? String.valueOf(m)
                        : m % 60 == 0
                                ? String.valueOf(m / 60)
                                : m / 60 + ":" + (m % 60 < 10 ? "0" : "") + m % 60,
                m < 60 ? "min" : "h");
    }

    private void guiaPerfil() {
        int p = reglas.perfil();
        act.foco.put("guia1", p < 0 ? 1 : p);
        LinearLayout v = pasoGuia(1);
        for (int i = 0; i < 3; i++) {
            final int k = i;
            int[] x = Reglas.PERFILES[i];
            Guia.Anillo a = new Guia.Anillo(act, R.drawable.i_ver);
            enAnillo(a, x[0], 60);
            Guia.Tarjeta c =
                    tarjeta(
                                    v,
                                    274,
                                    214,
                                    new AlPulsar() {
                                        void pulsar() {
                                            act.pantallaMenu.aplicarPerfil(k);
                                            guia(2);
                                        }
                                    })
                            .anillo(a, 84);
            c.texto(t(MainActivity.PERFILES[i]), 22, false);
            c.dato(R.drawable.i_pausa, t(R.string.gu_despues, Equipo.breve(x[1])))
                    .dato(R.drawable.i_dormir, t(R.string.gu_duerme, MainActivity.reloj(x[2])))
                    .elegida(p == i);
            if (p == i) c.marca(1);
        }
        botonGuia(
                t(R.string.perfil_no),
                false,
                new AlPulsar() {
                    void pulsar() {
                        guia(2);
                    }
                });
    }

    private void guiaPermisos() {
        final boolean completa = Permisos.completa(act),
                tcl = Permisos.restringe(act),
                acc = BloqueoService.instancia != null;
        boolean sobre = Permisos.superponer(act),
                uso = Permisos.uso(act),
                fondo = Permisos.sinAhorro(act),
                solo = act.pantallaPermisos.autoListo(),
                // Dado desde la PC no hay cómo saberlo sin preguntarle al TV.
                sinVer = tcl && !solo && sobre && uso && control.alEncender() > 0,
                listo = completa ? acc : sobre && uso,
                todo = listo && sobre && uso && solo;
        // Si el TV no dejó dar alguno, lo siguiente es seguir y no insistir.
        String corto = act.pantallaPermisos.corto;
        act.foco.put("guia2", !todo && corto.equals(t(R.string.gu_incompletos)) ? 5 : 4);
        LinearLayout v = pasoGuia(2);
        int listos = (sobre ? 1 : 0) + (uso ? 1 : 0) + ((completa ? acc : fondo) ? 1 : 0);
        dice.setText(corto.length() > 0 ? corto : t(R.string.gu_d2, listos + (solo ? 1 : 0)));
        final AlPulsar inicio =
                new AlPulsar() {
                    void pulsar() {
                        // Con la depuración ya activada, un toque los da todos en cualquier TV.
                        if (Edicion.DEPURACION
                                && (tcl
                                        || act.pantallaPermisos.depura(
                                                Settings.Global.ADB_ENABLED))) {
                            act.pantallaPermisos.empezar();
                        } else {
                            act.pantallaPermisos.pedido = 0;
                            act.pantallaPermisos.activarInicio();
                        }
                    }
                };
        permisoGuia(
                v,
                R.drawable.i_tv,
                R.string.as_sobre,
                R.string.gu_p1,
                sobre ? 1 : 0,
                "android.settings.action.MANAGE_OVERLAY_PERMISSION",
                null);
        permisoGuia(
                v,
                R.drawable.i_hoy,
                R.string.as_uso,
                R.string.gu_p2,
                uso ? 1 : 0,
                null,
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaPermisos.abrirUso();
                    }
                });
        if (completa) {
            permisoGuia(
                    v,
                    R.drawable.i_permisos,
                    R.string.p_acc,
                    R.string.gu_p3,
                    acc ? 1 : 0,
                    null,
                    new AlPulsar() {
                        void pulsar() {
                            act.pantallaPermisos.consentir();
                        }
                    });
        } else {
            permisoGuia(
                    v,
                    R.drawable.i_rapida,
                    R.string.as_fondo,
                    R.string.gu_p3,
                    fondo ? 1 : 0,
                    "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS",
                    null);
        }
        permisoGuia(
                v,
                R.drawable.i_inicio,
                R.string.au_titulo,
                R.string.gu_p4,
                solo ? 1 : sinVer ? 2 : 0,
                null,
                inicio);
        if (todo) {
            botonGuia(
                    t(R.string.gu_continuar),
                    true,
                    new AlPulsar() {
                        void pulsar() {
                            guia(3);
                        }
                    });
        } else {
            if (!act.pantallaPermisos.dando) botonGuia(t(R.string.gu_dar), true, inicio);
            botonGuia(
                    t(listo ? R.string.gu_continuar : R.string.gu_sin),
                    false,
                    new AlPulsar() {
                        void pulsar() {
                            guia(3);
                        }
                    });
        }
        if (listo) Vigia.iniciar(act);
    }

    private void permisoGuia(
            LinearLayout v,
            int icono,
            int nombre,
            int para,
            int estado,
            final String accion,
            AlPulsar c) {
        Guia.Tarjeta x =
                tarjeta(
                                v,
                                206,
                                212,
                                c != null
                                        ? c
                                        : new AlPulsar() {
                                            void pulsar() {
                                                abrir(
                                                        new Intent(accion)
                                                                .setData(
                                                                        accion.endsWith(
                                                                                        "OVERLAY_PERMISSION")
                                                                                ? Uri.parse(
                                                                                        "package:"
                                                                                                + act
                                                                                                        .getPackageName())
                                                                                : null));
                                            }
                                        })
                        .anillo(
                                new Guia.Anillo(act, icono).lleno(estado == 1 ? Ui.BIEN : Ui.LUZ),
                                58);
        x.texto(t(nombre), 18, false);
        x.texto(t(para), 15, true);
        x.estado(
                t(
                        estado == 1
                                ? R.string.gu_listo
                                : estado == 2 ? R.string.gu_ver : R.string.gu_falta),
                estado == 1 ? Ui.BIEN : estado == 2 ? Ui.LUZ : Ui.FALLA);
    }

    private static int otroLimite(int x, int paso) {
        return x < 0
                ? (paso > 0 ? 15 : -1)
                : x <= 15 && paso < 0 ? -1 : Math.min(720, x + 15 * paso);
    }

    /**
     * Tarjeta de tiempo: arriba y abajo cambian el valor. tope es el tiempo que llena el anillo.
     */
    private void tiempoGuia(
            LinearLayout v,
            final int icono,
            final String app,
            String nombre,
            final int tope,
            final Ui.Ajuste a,
            final Callable<Integer> valor) {
        final Guia.Anillo aro = new Guia.Anillo(act, icono);
        final Guia.Tarjeta x =
                tarjeta(
                        v,
                        134,
                        206,
                        new AlPulsar() {
                            void pulsar() {}
                        });
        if (app != null) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(46), dp(46));
            q.bottomMargin = dp(8);
            x.addView(Ui.Iconos.crear(act, app), q);
        }
        x.anillo(aro, app != null ? 62 : 92);
        final TextView n = x.texto(nombre, 16, false);
        n.setMaxLines(app != null ? 1 : 2);
        final TextView d = app == null ? null : x.texto("", 14, true);
        x.ajuste(
                a,
                new Runnable() {
                    @Override
                    public void run() {
                        int m;
                        try {
                            m = valor.call();
                        } catch (Exception e) {
                            m = -1;
                        }
                        if (m <= 0) {
                            aro.poner(0, "", "");
                        } else {
                            enAnillo(aro, m, tope);
                        }
                        if (d != null) {
                            d.setText(
                                    m < 0
                                            ? t(R.string.sin_limite)
                                            : m == 0
                                                    ? t(R.string.bloqueada)
                                                    : t(R.string.gu_al_dia));
                        }
                        control.datos.guardarConfig(reglas);
                    }
                });
    }

    private static boolean parejo(int[] d) {
        for (int x : d) if (x != d[0]) return false;
        return true;
    }

    private void guiaTiempos() {
        LinearLayout v = pasoGuia(3);
        int libres = 6;
        if (reglas.ciclo) {
            tiempoGuia(
                    v,
                    R.drawable.i_ver,
                    null,
                    t(R.string.gu_yt),
                    60,
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return "";
                        }

                        @Override
                        public void mover(int k) {
                            reglas.motor.limite =
                                    MainActivity.siguiente(
                                                    MainActivity.SESION,
                                                    (int) (reglas.motor.limite / Motor.MIN),
                                                    k)
                                            * Motor.MIN;
                        }
                    },
                    new Callable<Integer>() {
                        @Override
                        public Integer call() {
                            return (int) (reglas.motor.limite / Motor.MIN);
                        }
                    });
            tiempoGuia(
                    v,
                    R.drawable.i_pausa,
                    null,
                    t(R.string.gu_pausa),
                    240,
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return "";
                        }

                        @Override
                        public void mover(int k) {
                            reglas.motor.bloqueo =
                                    MainActivity.siguiente(
                                                    MainActivity.DESCANSO,
                                                    (int) (reglas.motor.bloqueo / Motor.MIN),
                                                    k)
                                            * Motor.MIN;
                        }
                    },
                    new Callable<Integer>() {
                        @Override
                        public Integer call() {
                            return (int) (reglas.motor.bloqueo / Motor.MIN);
                        }
                    });
            libres -= 2;
        }
        // Si cada día tiene su propio tiempo, no se toca aquí: se cambia en su pantalla, para no
        // perderlo.
        if (parejo(reglas.tv)) {
            tiempoGuia(
                    v,
                    R.drawable.i_tv,
                    null,
                    t(R.string.gu_tv),
                    240,
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return "";
                        }

                        @Override
                        public void mover(int k) {
                            Arrays.fill(reglas.tv, otroLimite(reglas.tv[0], k));
                        }
                    },
                    new Callable<Integer>() {
                        @Override
                        public Integer call() {
                            return reglas.tv[0];
                        }
                    });
            libres--;
        }
        for (final String p : new LinkedHashSet<String>(control.instaladas().values())) {
            if (libres == 0) break;
            // YouTube y las que comparten su límite ya están al inicio; los ajustes del TV se
            // tratan aparte.
            if (control.esYoutube(p)
                    || p.contains("settings")
                    || p.equals(act.getPackageName())
                    || (reglas.limites.containsKey(p) && !parejo(reglas.limites.get(p)))) {
                continue;
            }
            libres--;
            tiempoGuia(
                    v,
                    R.drawable.i_unamas,
                    p,
                    control.nombre(p),
                    180,
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return "";
                        }

                        @Override
                        public void mover(int k) {
                            int[] l = reglas.limites.get(p);
                            int x = otroLimite(l == null ? -1 : l[0], k);
                            if (x < 0) {
                                reglas.limites.remove(p);
                            } else {
                                reglas.limites.put(p, new int[] {x, x, x, x, x, x, x});
                            }
                        }
                    },
                    new Callable<Integer>() {
                        @Override
                        public Integer call() {
                            int[] l = reglas.limites.get(p);
                            return l == null ? -1 : l[0];
                        }
                    });
        }
        botonGuia(
                t(R.string.gu_todas),
                false,
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.apps();
                    }
                });
        TextView sigue =
                botonGuia(
                        t(R.string.gu_continuar),
                        true,
                        new AlPulsar() {
                            void pulsar() {
                                guia(4);
                            }
                        });
        // Desde la última tarjeta, derecha u OK llevan a Continuar.
        sigue.setId(View.generateViewId());
        if (v.getChildCount() > 0) {
            v.getChildAt(v.getChildCount() - 1).setNextFocusRightId(sigue.getId());
        }
    }

    private void guiaResumen() {
        final boolean listo = Permisos.activa(act),
                solo = control.inicio() == 1 || control.inicio() == 3;
        int p = reglas.perfil(), n = reglas.limites.size();
        act.foco.put("guia4", listo ? 4 : 1);
        LinearLayout v = pasoGuia(4);
        v.setOrientation(LinearLayout.VERTICAL);
        LinearLayout f = new LinearLayout(act);
        f.setClipChildren(false);
        v.addView(f);
        resumenGuia(
                f,
                R.drawable.i_perfil,
                R.string.gu_r1,
                t(p < 0 ? R.string.gu_a_mano : MainActivity.PERFILES[p]),
                1,
                new AlPulsar() {
                    void pulsar() {
                        guia(1);
                    }
                });
        resumenGuia(
                f,
                R.drawable.i_permisos,
                R.string.gu_r2,
                t(listo ? R.string.gu_bien : R.string.gu_faltan),
                listo ? 1 : 0,
                new AlPulsar() {
                    void pulsar() {
                        guia(2);
                    }
                });
        resumenGuia(
                f,
                R.drawable.i_unamas,
                R.string.gu_r3,
                (reglas.ciclo
                                ? "YouTube " + Equipo.breve((int) (reglas.motor.limite / Motor.MIN))
                                : "YouTube: " + t(R.string.sin_limite))
                        + (n == 0 ? "" : " \u00b7 " + Idioma.n(act, R.plurals.con_limite, n, n)),
                1,
                new AlPulsar() {
                    void pulsar() {
                        guia(3);
                    }
                });
        resumenGuia(
                f,
                R.drawable.i_inicio,
                R.string.au_titulo,
                t(solo ? R.string.gu_solo_si : R.string.gu_solo_no),
                solo ? 1 : 2,
                new AlPulsar() {
                    void pulsar() {
                        if (Permisos.restringe(act) && Edicion.DEPURACION) {
                            guia(2);
                        } else {
                            act.pantallaPermisos.pedido = 0;
                            act.pantallaPermisos.activarInicio();
                        }
                    }
                });
        int hoy = Reglas.semana(Reglas.div(control.ahora() + reglas.zona, Reglas.DIA));
        for (int[] g : reglas.semanal(null)) {
            if (hoy >= g[0] && hoy <= g[1]) {
                TextView x = Ui.texto(act, t(R.string.gu_hoy), 15, Ui.SUAVE, false);
                x.setTypeface(Ui.redonda(act));
                x.setPadding(0, dp(12), 0, dp(6));
                v.addView(x);
                v.addView(
                        new Guia.Dia(act, g[2], g[3]),
                        new LinearLayout.LayoutParams(dp(850), dp(48)));
            }
        }
        botonGuia(
                t(R.string.gu_probar),
                listo,
                new AlPulsar() {
                    void pulsar() {
                        if (lista()) {
                            act.foco.put("guia4", 5);
                            control.finAjustes();
                            reglas.motor.bloquear(Motor.MIN);
                            control.guardar();
                        }
                    }
                });
        botonGuia(
                t(R.string.gu_terminar),
                false,
                new AlPulsar() {
                    void pulsar() {
                        salirGuia();
                    }
                });
        if (listo) Vigia.iniciar(act);
    }

    private void resumenGuia(
            LinearLayout v, int icono, int nombre, String detalle, int marca, AlPulsar c) {
        Guia.Tarjeta x =
                tarjeta(v, 206, 138, c)
                        .anillo(
                                new Guia.Anillo(act, icono)
                                        .lleno(
                                                marca == 1
                                                        ? Ui.BIEN
                                                        : marca == 0 ? Ui.FALLA : Ui.LUZ),
                                46)
                        .marca(marca);
        x.texto(t(nombre), 18, false);
        x.texto(detalle, 14, true);
    }
}
