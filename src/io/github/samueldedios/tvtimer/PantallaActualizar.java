// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.provider.Settings;
import android.widget.LinearLayout;

import java.util.Locale;

/** Buscar e instalar una versión nueva de la app. */
final class PantallaActualizar extends Pantalla {
    private static final String ID = "actualizar", COMPLETAR = "completar";
    private final Actualizador a;
    private boolean pidio;

    PantallaActualizar(MainActivity act) {
        super(act);
        a = Actualizador.de(act);
    }

    boolean puede() {
        return a.puede();
    }

    /** La versión nueva, o vacío. */
    String nueva() {
        return a.hay() ? a.nueva.nombre : "";
    }

    /** Lo que se lee en el menú: la versión nueva o, si no hay, el canal. */
    String resumen() {
        return a.hay() ? a.nueva.nombre : t(canal());
    }

    private int canal() {
        return a.canal() == Version.OFICIAL ? R.string.up_oficial : R.string.up_desarrollo;
    }

    private final Runnable alCambiar =
            new Runnable() {
                @Override
                public void run() {
                    if (!MainActivity.visible) return;
                    if (act.clave.equals(COMPLETAR)) completar();
                    if (!act.clave.equals(ID)) return;
                    // El adulto está delante: se abre de una vez la pregunta de Android.
                    if (pidio && a.estado == Actualizador.CONFIRMAR && a.confirmar != null) {
                        pidio = false;
                        abrir(a.confirmar);
                    }
                    ver();
                }
            };

    void soltar() {
        if (a.alCambiar == alCambiar) a.alCambiar = null;
    }

    void ver() {
        a.alCambiar = alCambiar;
        LinearLayout v =
                base(
                        ID,
                        t(R.string.up_titulo),
                        t(R.string.ac_version, control.version()) + "\n\n" + t(R.string.up_d),
                        act.alMenu);
        String[] u = a.ultima();
        if (u.length == 2) {
            boolean bien = u[1].equals("1");
            nota(
                    v,
                    t(bien ? R.string.up_quedo : R.string.up_quedo_mal, u[0]),
                    bien ? Ui.TEXTO : Ui.ALERTA);
        }
        if (a.hay()) {
            seccion(v, "TV Timer " + a.nueva.nombre);
            nota(v, a.nueva.notas(t(R.string.k_codigo)), Ui.TEXTO).setTextSize(17);
            if (a.estado == Actualizador.BAJANDO || a.estado == Actualizador.INSTALANDO) {
                nota(v, estado(), Ui.ACENTO).setTextSize(17);
            } else {
                fila(
                                v,
                                t(R.string.up_instalar, a.nueva.nombre),
                                new AlPulsar() {
                                    void pulsar() {
                                        pidio = true;
                                        a.actualizar();
                                    }
                                })
                        .sub(
                                t(
                                        R.string.up_instalar_d,
                                        String.format(
                                                Locale.getDefault(),
                                                "%.1f",
                                                a.nueva.bytes / 1048576.0)));
            }
        }
        if (a.regreso != null) volver(v);
        if (a.falla.length() > 0) nota(v, falla(), Ui.ALERTA);
        seccion(v, t(R.string.up_canal));
        int[] n = {R.string.up_oficial, R.string.up_desarrollo},
                d = {R.string.up_oficial_d, R.string.up_desarrollo_d};
        for (int i = 0; i < n.length; i++) {
            final int c = i;
            fila(
                            v,
                            t(n[i]),
                            new AlPulsar() {
                                void pulsar() {
                                    if (!a.ponerCanal(c)) avisar(t(R.string.up_espera));
                                }
                            })
                    .sub(t(d[i]))
                    .valor(a.canal() == i ? "\u2713" : "");
        }
        seccion(v, t(R.string.up_buscar_t));
        fila(
                        v,
                        t(R.string.up_buscar),
                        new AlPulsar() {
                            void pulsar() {
                                a.buscar();
                            }
                        })
                .valor(a.hay() ? "" : estado());
        fila(
                        v,
                        t(R.string.up_avisar),
                        new AlPulsar() {
                            void pulsar() {
                                a.avisar(!a.avisa());
                            }
                        })
                .sub(t(R.string.up_avisar_d))
                .valor(siNo(a.avisa()));
    }

    /** De una versión de desarrollo a la oficial, aunque sea anterior. */
    private void volver(LinearLayout v) {
        seccion(v, t(R.string.up_volver_t));
        if (a.vuelve && (a.estado == Actualizador.BAJANDO || a.estado == Actualizador.INSTALANDO)) {
            nota(v, estado(), Ui.ACENTO).setTextSize(17);
            return;
        }
        fila(
                        v,
                        t(R.string.up_volver, a.regreso.nombre),
                        new AlPulsar() {
                            void pulsar() {
                                pidio = true;
                                if (!a.volver()) avisar(t(R.string.up_espera));
                            }
                        })
                .sub(t(R.string.up_volver_d));
    }

    boolean puedeCompletar() {
        return a.puedeCompletar();
    }

    /** Al volver de los ajustes de Android. */
    void alVolver() {
        if (act.clave.equals(ID)) ver();
        if (act.clave.equals(COMPLETAR)) completar();
    }

    /** De las funciones básicas a todas, con la depuración de este TV. */
    void completar() {
        a.alCambiar = alCambiar;
        LinearLayout v = base(COMPLETAR, t(R.string.up_c_titulo), t(R.string.up_c_d), act.alMenu);
        seccion(v, t(R.string.up_c_gana_t));
        nota(v, t(R.string.up_c_gana), Ui.TEXTO).setTextSize(17);
        seccion(v, t(R.string.up_c_pide_t));
        nota(v, t(R.string.up_c_pide), Ui.SUAVE);
        String s = estado();
        if (a.falla.length() > 0) nota(v, falla(), Ui.ALERTA);
        if (a.estado == Actualizador.BAJANDO || a.estado == Actualizador.INSTALANDO) {
            nota(v, s + "\n" + t(R.string.adb_espera), Ui.ACENTO).setTextSize(17);
            return;
        }
        fila(
                        v,
                        t(R.string.up_c_boton),
                        new AlPulsar() {
                            void pulsar() {
                                if (act.pantallaPermisos.depura(Settings.Global.ADB_ENABLED)) {
                                    if (!a.completar()) avisar(t(R.string.up_espera));
                                } else {
                                    act.pantallaPermisos.abrirDepuracion();
                                }
                            }
                        })
                .sub(t(R.string.up_c_boton_d));
    }

    private String estado() {
        switch (a.estado) {
            case Actualizador.BUSCANDO:
                return t(R.string.up_buscando);
            case Actualizador.BAJANDO:
                return t(R.string.up_bajando, a.avance);
            case Actualizador.INSTALANDO:
                return t(R.string.up_instalando);
            case Actualizador.AL_DIA:
                return t(R.string.up_al_dia);
            default:
                return "";
        }
    }

    private String falla() {
        if (a.falla.equals("canal")) return t(R.string.up_f_canal);
        if (a.falla.equals("adb")) return t(R.string.as_puerto);
        if (a.falla.equals("permiso")) return t(R.string.adb_negado);
        if (a.falla.equals("espacio")) return t(R.string.up_f_espacio);
        return t(
                a.falla.equals("red")
                        ? R.string.up_f_red
                        : a.falla.equals("archivo")
                                ? R.string.up_f_archivo
                                : a.falla.equals("cancelada")
                                        ? R.string.up_f_cancelada
                                        : R.string.up_f_instalar);
    }
}
