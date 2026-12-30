// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.os.SystemClock;
import android.view.View;
import android.widget.LinearLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

/** Uso de hoy, límites por app, sesiones de YouTube, hora de dormir y contenido. */
final class PantallaTiempos extends Pantalla {
    PantallaTiempos(MainActivity act) {
        super(act);
    }

    private long ceroPedido;

    void hoy() {
        final Runnable aqui =
                new Runnable() {
                    @Override
                    public void run() {
                        hoy();
                    }
                };
        long t = control.ahora();
        LinearLayout v =
                base(
                        "hoy",
                        t(R.string.hoy),
                        t(R.string.d_hoy)
                                + "\n"
                                + t(R.string.reinicia, MainActivity.reloj(reglas.reinicio * 60)),
                        act.alMenu);
        int lim = reglas.tv[reglas.hoy(t)];
        uso(
                fila(
                        v,
                        "TV",
                        new AlPulsar() {
                            void pulsar() {
                                semana(t(R.string.total_tv), null, 0, aqui);
                            }
                        }),
                reglas.usadoTv,
                lim,
                reglas.bonoTv,
                null);
        TreeMap<Long, String> orden = new TreeMap<Long, String>(Collections.reverseOrder());
        HashSet<String> ps = new HashSet<String>(reglas.usado.keySet());
        ps.addAll(reglas.limites.keySet());
        int n = 0;
        for (String p : ps) {
            long u = Reglas.de(reglas.usado, p);
            if ((u >= Motor.MIN || reglas.limiteApp(t, p) >= 0)
                    && !p.equals(act.getPackageName())) {
                orden.put(u * 1000 + n++, p);
            }
        }
        for (final String p : orden.values()) {
            final String nombre = control.nombre(p);
            uso(
                    fila(
                                    v,
                                    nombre,
                                    new AlPulsar() {
                                        void pulsar() {
                                            semana(nombre, p, 0, aqui);
                                        }
                                    })
                            .icono(p),
                    reglas.usadoApp(p),
                    reglas.limiteApp(t, p),
                    reglas.bonoApp(p),
                    reglas.pausas.get(p));
        }
        if (orden.isEmpty()) nota(v, t(R.string.sin_uso), Ui.SUAVE);
        ponerCero(v);
    }

    /** Pide pulsar dos veces: un toque sin querer daría el día entero otra vez. */
    private void ponerCero(LinearLayout v) {
        final boolean seguro = ceroPedido > 0 && SystemClock.elapsedRealtime() - ceroPedido < 8000;
        String dice = t(seguro ? R.string.cero_seguro : R.string.cero_sub);
        if (!seguro && reglas.previoTv >= Reglas.MIN) {
            dice += " " + t(R.string.cero_visto, dur(reglas.vistoTv()));
        }
        fila(
                        v,
                        t(R.string.cero),
                        new AlPulsar() {
                            void pulsar() {
                                ceroPedido = seguro ? 0 : SystemClock.elapsedRealtime();
                                if (seguro) {
                                    control.ponerEnCero();
                                    avisar(t(R.string.cero_listo));
                                }
                                hoy();
                            }
                        })
                .sub(dice);
    }

    private void uso(Ui.Fila f, long usado, int lim, long bono, Integer pausas) {
        f.valor(dur(usado));
        long tope = lim * Motor.MIN + bono;
        String s =
                lim < 0
                        ? t(R.string.sin_limite)
                        : tope <= 0
                                ? t(R.string.bloqueada)
                                : t(R.string.r_quedan, dur(Math.max(0, tope - usado)));
        f.sub(pausas == null ? s : s + ", " + Idioma.n(act, R.plurals.pausas, pausas, pausas));
        if (lim >= 0) f.barra(tope <= 0 ? 1 : usado / (float) tope);
    }

    private String ultimaApp;

    /**
     * Cuadrícula con los íconos: primero las que tienen límite, luego las usadas hoy y después el
     * resto.
     */
    void apps() {
        List<String> todas = new ArrayList<String>(control.instaladas().values()),
                con = new ArrayList<String>(),
                hoy = new ArrayList<String>(),
                resto = new ArrayList<String>();
        for (String p : new LinkedHashSet<String>(todas)) {
            (reglas.limites.containsKey(reglas.clave(p))
                            ? con
                            : Reglas.de(reglas.usado, p) >= Motor.MIN ? hoy : resto)
                    .add(p);
        }
        Collections.sort(
                hoy,
                new Comparator<String>() {
                    @Override
                    public int compare(String a, String b) {
                        long x = Reglas.de(reglas.usado, a), y = Reglas.de(reglas.usado, b);
                        return x < y ? 1 : x > y ? -1 : 0;
                    }
                });
        LinearLayout v = base("apps", t(R.string.limites_app), t(R.string.d_apps), act.alMenu);
        medidor(t(R.string.s_con), "" + con.size(), -1);
        medidor(t(R.string.usado_hoy), dur(reglas.usadoTv), -1);
        filaPermitidas(
                v,
                new Runnable() {
                    @Override
                    public void run() {
                        apps();
                    }
                });
        grupo(v, t(R.string.s_con), con);
        grupo(v, t(R.string.mas_usadas), hoy);
        grupo(v, t(R.string.s_todas), resto);
    }

    /** "Apps permitidas: 5 de 12", que abre la lista para marcarlas. */
    void filaPermitidas(LinearLayout v, final Runnable atras) {
        Set<String> todas = new LinkedHashSet<String>(control.instaladas().values());
        int n = 0;
        for (String p : todas) if (reglas.permitidas == null || !reglas.negada(p)) n++;
        fila(
                        v,
                        t(R.string.ap_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                permitidas(atras);
                            }
                        })
                .sub(t(R.string.ap_sub))
                .valor(
                        reglas.permitidas == null
                                ? t(R.string.ap_vale)
                                : t(R.string.ap_valor, "" + n, "" + todas.size()));
    }

    /** Una tarjeta por app: OK la marca o la desmarca. */
    void permitidas(final Runnable atras) {
        LinearLayout v = base("permitidas", t(R.string.ap_titulo), t(R.string.ap_nota), atras);
        final boolean libre = reglas.permitidas == null;
        LinearLayout dos = linea(v);
        paraTodas(dos, true, R.string.ap_todas, R.string.ap_todas_sub, atras);
        paraTodas(dos, false, R.string.ap_ninguna, R.string.ap_ninguna_sub, atras);
        LinearLayout linea = null;
        for (final String p : new LinkedHashSet<String>(control.instaladas().values())) {
            if (linea == null || linea.getChildCount() == 4) linea = linea(v);
            final boolean si = libre || reglas.permitidas.contains(p);
            Ui.App a =
                    new Ui.App(
                            act,
                            p,
                            control.nombre(p),
                            t(si ? R.string.ap_si : R.string.ap_no),
                            -1,
                            !si);
            a.setOnClickListener(
                    new AlPulsar() {
                        void pulsar() {
                            control.permitir(p, !si);
                            permitidas(atras);
                        }
                    });
            recordar(a);
            enCuadro(linea, a);
        }
        completar(linea);
    }

    /** Uno de los dos botones de arriba: marca todas las apps o las desmarca. */
    private void paraTodas(
            LinearLayout linea, final boolean si, int s, int sub, final Runnable atras) {
        Ui.Fila f = new Ui.Fila(act, t(s)).sub(t(sub));
        f.setOnClickListener(
                new AlPulsar() {
                    void pulsar() {
                        control.permitirTodas(si);
                        permitidas(atras);
                    }
                });
        recordar(f);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        p.setMargins(dp(5), dp(5), dp(5), dp(5));
        linea.addView(f, p);
    }

    private LinearLayout linea(LinearLayout v) {
        LinearLayout r = new LinearLayout(act);
        r.setClipChildren(false);
        v.addView(r);
        return r;
    }

    private void enCuadro(LinearLayout linea, View a) {
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(0, dp(138), 1);
        q.setMargins(dp(5), dp(5), dp(5), dp(5));
        linea.addView(a, q);
    }

    /** Rellena la última línea, para que sus tarjetas no se estiren. */
    private void completar(LinearLayout linea) {
        while (linea != null && linea.getChildCount() < 4) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(0, 1, 1);
            q.setMargins(dp(5), 0, dp(5), 0);
            linea.addView(new View(act), q);
        }
    }

    private void grupo(LinearLayout v, String titulo, List<String> ps) {
        if (ps.isEmpty()) return;
        seccion(v, titulo);
        long t = control.ahora();
        LinearLayout linea = null;
        for (final String p : ps) {
            if (linea == null || linea.getChildCount() == 4) linea = linea(v);
            final String nombre = control.nombre(p);
            int lim = reglas.limiteApp(t, p);
            long u = reglas.usadoApp(p), tope = lim * Motor.MIN + reglas.bonoApp(p);
            boolean usada = u >= Motor.MIN;
            String s =
                    lim < 0
                            ? (usada ? dur(u) : t(R.string.sin_limite))
                            : tope <= 0
                                    ? t(R.string.bloqueada)
                                    : usada
                                            ? t(R.string.r_quedan, dur(Math.max(0, tope - u)))
                                            : limite(lim);
            Ui.App a =
                    new Ui.App(
                            act,
                            p,
                            nombre,
                            s,
                            lim < 0 ? -1 : tope <= 0 ? 1 : u / (float) tope,
                            lim >= 0 && tope <= u);
            a.setOnClickListener(
                    new AlPulsar() {
                        void pulsar() {
                            ultimaApp = p;
                            semana(
                                    nombre,
                                    p,
                                    0,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            apps();
                                        }
                                    });
                        }
                    });
            // Al ponerle límite, la app cambia de grupo: el foco la sigue.
            if (p.equals(ultimaApp)) act.foco.put("apps", act.cuenta);
            recordar(a);
            enCuadro(linea, a);
        }
        completar(linea);
    }

    /**
     * p == null edita el tiempo total. forma: 0 automático, 1 igual, 2 semana y fin de semana, 3
     * cada día.
     */
    void semana(final String nombre, final String p, int forma, final Runnable atras) {
        final boolean hereda = p != null && !reglas.clave(p).equals(p);
        int[] g = p == null ? reglas.tv : reglas.limites.get(reglas.clave(p));
        // Lo heredado se muestra, pero al cambiarlo la app pasa a tener su propio límite.
        if (hereda && g != null) g = g.clone();
        final int[] s = g == null ? new int[] {-1, -1, -1, -1, -1, -1, -1} : g;
        if (forma == 0) {
            boolean lv = s[0] == s[1] && s[1] == s[2] && s[2] == s[3] && s[3] == s[4],
                    fs = s[5] == s[6];
            forma = !lv || !fs ? 3 : s[4] == s[5] ? 1 : 2;
            act.foco.remove("semana");
        }
        final int f = forma;
        LinearLayout v =
                base(
                        "semana",
                        nombre,
                        t(p == null ? R.string.nota_tv : R.string.nota_app)
                                + "\n\n"
                                + t(R.string.d_ajuste),
                        atras);
        if (p != null) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(64), dp(64));
            q.topMargin = dp(14);
            act.lado.addView(Ui.Iconos.crear(act, p), 1, q);
            medidor(t(R.string.usada_hoy), dur(reglas.usadoApp(p)), -1);
        }
        if (hereda) nota(v, t(R.string.hereda_yt), Ui.ACENTO);
        if (p == null) seccion(v, t(R.string.sb_por_dia));
        if (f == 1) {
            dia(v, t(R.string.cada_dia), p, s, 0, 6);
        } else if (f == 2) {
            dia(v, t(R.string.lun_vie), p, s, 0, 4);
            dia(v, t(R.string.sab_dom), p, s, 5, 6);
        } else {
            for (int i = 0; i < 7; i++) {
                dia(v, Idioma.de(act).getStringArray(R.array.dias)[i], p, s, i, i);
            }
        }
        if (p != null && Equipo.oficial(p) && Equipo.heredaYoutube(p)) {
            final Ui.Fila[] j = new Ui.Fila[1];
            j[0] =
                    fila(
                                    v,
                                    t(R.string.juntas_yt),
                                    new AlPulsar() {
                                        void pulsar() {
                                            reglas.juntas = !reglas.juntas;
                                            control.datos.guardarConfig(reglas);
                                            j[0].encendido(reglas.juntas, siNo(reglas.juntas));
                                        }
                                    })
                            .encendido(reglas.juntas, siNo(reglas.juntas))
                            .sub(t(R.string.juntas_yt_sub));
        }
        if (p != null
                && !Equipo.oficial(p)
                && Equipo.heredaYoutube(p)
                && reglas.limites.containsKey(p)) {
            fila(
                    v,
                    t(R.string.volver_yt),
                    new AlPulsar() {
                        void pulsar() {
                            reglas.limites.remove(p);
                            control.datos.guardarConfig(reglas);
                            semana(nombre, p, 0, atras);
                        }
                    });
        }
        fila(
                        v,
                        t(R.string.horario),
                        new AlPulsar() {
                            void pulsar() {
                                if (hereda) reglas.limites.put(p, s);
                                int nueva = f % 3 + 1;
                                if (nueva == 1) for (int i = 1; i < 7; i++) s[i] = s[0];
                                control.datos.guardarConfig(reglas);
                                act.foco.put("semana", nueva == 1 ? 1 : nueva == 2 ? 2 : 7);
                                semana(nombre, p, nueva, atras);
                            }
                        })
                .valor(
                        t(
                                f == 1
                                        ? R.string.horario_1
                                        : f == 2 ? R.string.horario_2 : R.string.horario_3));
        if (p == null) {
            seccion(v, t(R.string.sb_cambio));
            ajuste(
                    v,
                    t(R.string.reinicio_dia),
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return MainActivity.reloj(reglas.reinicio * 60);
                        }

                        @Override
                        public void mover(int p) {
                            reglas.reinicio = Math.max(0, Math.min(12, reglas.reinicio + p));
                        }
                    });
        }
    }

    private void dia(
            LinearLayout v,
            String nombre,
            final String p,
            final int[] s,
            final int a,
            final int b) {
        ajuste(
                v,
                nombre,
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return limite(s[a]);
                    }

                    @Override
                    public void mover(int paso) {
                        int x =
                                s[a] < 0
                                        ? (paso > 0 ? 0 : -1)
                                        : s[a] == 0 && paso < 0
                                                ? -1
                                                : Math.min(720, s[a] + 15 * paso);
                        for (int i = a; i <= b; i++) s[i] = x;
                        if (p == null) return;
                        boolean hay = false;
                        for (int d : s) hay |= d >= 0;
                        boolean aparte = Equipo.heredaYoutube(p) && !Equipo.oficial(p);
                        if (hay || aparte) {
                            reglas.limites.put(p, s);
                        } else {
                            reglas.limites.remove(p);
                        }
                    }
                });
    }

    void ciclo() {
        LinearLayout v =
                base(
                        "ciclo",
                        t(R.string.yt_sesion),
                        t(R.string.ciclo_nota)
                                + "\n\n"
                                + t(R.string.ciclo_apps)
                                + "\n\n"
                                + t(R.string.d_ajuste),
                        act.alMenu);
        seccion(v, t(R.string.sb_limite));
        fila(
                        v,
                        t(R.string.yt_sesion),
                        new AlPulsar() {
                            void pulsar() {
                                reglas.ciclo = !reglas.ciclo;
                                reglas.motor.liberar();
                                control.datos.guardarConfig(reglas);
                                ciclo();
                            }
                        })
                .encendido(reglas.ciclo, siNo(reglas.ciclo));
        if (!reglas.ciclo) return;
        ajuste(
                v,
                t(R.string.sesion),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return dur(reglas.motor.limite);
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
                });
        ajuste(
                v,
                t(R.string.descanso),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return dur(reglas.motor.bloqueo);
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
                });
        seccion(v, t(R.string.sb_pantalla));
        ajuste(
                v,
                t(R.string.crono),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return t(
                                new int[] {R.string.crono_0, R.string.crono_1, R.string.crono_2}
                                        [control.avisos.modoCrono()]);
                    }

                    @Override
                    public void mover(int k) {
                        control.datos
                                .prefs
                                .edit()
                                .putInt(
                                        "cronometro",
                                        Math.max(0, Math.min(2, control.avisos.modoCrono() + k)))
                                .apply();
                    }
                });
        seccion(v, t(R.string.sb_probar));
        fila(
                v,
                t(R.string.probar),
                new AlPulsar() {
                    void pulsar() {
                        if (lista()) {
                            control.finAjustes();
                            reglas.motor.bloquear(Motor.MIN);
                            control.guardar();
                        }
                    }
                });
        fila(
                v,
                t(R.string.sesion_cero),
                new AlPulsar() {
                    void pulsar() {
                        reglas.motor.liberar();
                        control.guardar();
                        avisar(t(R.string.listo));
                    }
                });
    }

    void dormir() {
        LinearLayout v =
                base(
                        "dormir",
                        t(R.string.hora_dormir),
                        t(R.string.d_dormir) + "\n\n" + t(R.string.d_ajuste),
                        act.alMenu);
        int[] g = {
            R.string.noche_lun_jue, R.string.noche_vie, R.string.noche_sab, R.string.noche_dom
        };
        for (int i = 0; i < g.length; i++) {
            final int k = i;
            seccion(v, t(g[i]));
            ajuste(
                    v,
                    t(R.string.se_apaga),
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return reglas.duerme[k] < 0
                                    ? t(R.string.nunca)
                                    : MainActivity.reloj(reglas.duerme[k]);
                        }

                        @Override
                        public void mover(int p) {
                            int x =
                                    reglas.duerme[k] < 0
                                            ? (p > 0 ? 17 * 60 : -1)
                                            : reglas.duerme[k] + 15 * p;
                            reglas.duerme[k] = x < 17 * 60 ? -1 : Math.min(x, 23 * 60 + 45);
                        }
                    });
            ajuste(
                    v,
                    t(R.string.abre),
                    new Ui.Ajuste() {
                        @Override
                        public String texto() {
                            return MainActivity.reloj(reglas.despierta[k]);
                        }

                        @Override
                        public void mover(int p) {
                            reglas.despierta[k] =
                                    Math.max(240, Math.min(720, reglas.despierta[k] + 15 * p));
                        }
                    });
        }
        seccion(v, t(R.string.ma_titulo, Equipo.hora(360)));
        final boolean si = control.conColegio();
        fila(
                        v,
                        t(R.string.ma_colegio),
                        new AlPulsar() {
                            void pulsar() {
                                control.datos.prefs.edit().putInt("colegio", si ? 0 : 1).apply();
                                dormir();
                            }
                        })
                .sub(t(R.string.ma_colegio_sub))
                .encendido(si, siNo(si));
    }

    void unaMas() {
        act.foco.put("unaMas", 3);
        LinearLayout v =
                base("unaMas", t(R.string.una_mas_t), t(R.string.una_mas_nota), act.alMenu);
        if (reglas.unaMas > 0) {
            fila(
                    v,
                    t(R.string.una_mas_cancelar, dur(reglas.unaMas)),
                    new AlPulsar() {
                        void pulsar() {
                            reglas.unaMas = 0;
                            control.guardar();
                            act.pantallaMenu.menu();
                        }
                    });
        }
        for (final int m : MainActivity.UNA_MAS) {
            fila(
                    v,
                    dur(m * Motor.MIN),
                    new AlPulsar() {
                        void pulsar() {
                            if (!lista()) return;
                            reglas.unaMas = m * Motor.MIN;
                            control.guardar();
                            act.finish();
                        }
                    });
        }
    }

    void contenido() {
        LinearLayout v =
                base("contenido", t(R.string.shorts_canales), t(R.string.d_contenido), act.alMenu);
        if (!Permisos.avisos(act)) nota(v, t(R.string.falta_notif), Ui.ALERTA);
        fila(
                        v,
                        t(R.string.shorts_t),
                        new AlPulsar() {
                            void pulsar() {
                                control.datos
                                        .prefs
                                        .edit()
                                        .putBoolean("sinShorts", !control.sinShorts)
                                        .apply();
                                control.cargarContenido();
                                contenido();
                            }
                        })
                .encendido(control.sinShorts, siNo(control.sinShorts));
        final int m = control.modoCanales;
        fila(
                        v,
                        t(R.string.canales_t),
                        new AlPulsar() {
                            void pulsar() {
                                control.datos
                                        .prefs
                                        .edit()
                                        .putInt("modoCanales", (m + 1) % 3)
                                        .apply();
                                control.cargarContenido();
                                contenido();
                            }
                        })
                .valor(
                        t(
                                m == 0
                                        ? R.string.canales_0
                                        : m == 1 ? R.string.canales_1 : R.string.canales_2));
        if (m == 0) return;
        seccion(v, t(R.string.canales_vistos));
        if (control.vistos.isEmpty()) nota(v, t(R.string.canales_vacio), Ui.SUAVE);
        for (final String c : control.vistos) {
            final Ui.Fila[] f = new Ui.Fila[1];
            f[0] =
                    fila(
                                    v,
                                    c,
                                    new AlPulsar() {
                                        void pulsar() {
                                            if (!control.canales.remove(c)) control.canales.add(c);
                                            control.datos
                                                    .prefs
                                                    .edit()
                                                    .putStringSet(
                                                            "canales",
                                                            new HashSet<String>(control.canales))
                                                    .apply();
                                            f[0].valor(control.canales.contains(c) ? "\u2713" : "");
                                        }
                                    })
                            .valor(control.canales.contains(c) ? "\u2713" : "");
        }
    }
}
