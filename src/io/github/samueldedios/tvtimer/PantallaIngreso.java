// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.widget.EditText;
import android.widget.LinearLayout;

/** Ajustes de "¿Quién va a ver?": si se pregunta, los hijos y el turno del padre. */
final class PantallaIngreso extends Pantalla {
    PantallaIngreso(MainActivity act) {
        super(act);
    }

    private final Runnable atras =
            new Runnable() {
                @Override
                public void run() {
                    act.pantallaPermisos.permisos();
                }
            };

    private final Runnable alIngreso =
            new Runnable() {
                @Override
                public void run() {
                    ingreso();
                }
            };

    private void poner(String k, int v) {
        control.datos.prefs.edit().putInt(k, v).apply();
    }

    void ingreso() {
        LinearLayout v = base("ingreso", t(R.string.in_titulo), t(R.string.in_nota), atras);
        final boolean si = control.conIngreso();
        fila(
                        v,
                        t(R.string.in_preguntar),
                        new AlPulsar() {
                            void pulsar() {
                                poner("ingreso", si ? 0 : 1);
                                ingreso();
                            }
                        })
                .sub(t(R.string.in_preguntar_sub))
                .encendido(si, siNo(si));
        if (!si) return;
        if (control.alEncender() == 0) nota(v, t(R.string.in_nunca), Ui.ALERTA);
        seccion(v, t(R.string.in_hijos));
        final boolean con = control.conNombres();
        fila(
                        v,
                        t(R.string.in_modo),
                        new AlPulsar() {
                            void pulsar() {
                                poner("hijos", con ? 0 : 2);
                                ingreso();
                            }
                        })
                .sub(t(R.string.in_modo_sub))
                .encendido(con, siNo(con));
        if (con) ponerHijos(v);
        seccion(v, t(R.string.in_padre));
        ajuste(
                v,
                t(R.string.in_dura),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return Equipo.breve(control.suspension());
                    }

                    @Override
                    public void mover(int p) {
                        control.ponerSuspension(
                                paso(PantallaPermisos.SUSPENSIONES, control.suspension(), p));
                    }
                });
        ajuste(
                v,
                t(R.string.in_cada),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        int m = control.padreCada();
                        return m == 0 ? t(R.string.nunca) : Equipo.breve(m);
                    }

                    @Override
                    public void mover(int p) {
                        poner("padreCada", paso(Ordenes.CADA, control.padreCada(), p));
                    }
                });
    }

    private void ponerHijos(LinearLayout v) {
        final int cuantos = control.hijos();
        fila(
                        v,
                        t(R.string.in_cuantos),
                        new AlPulsar() {
                            void pulsar() {
                                poner("hijos", cuantos % Ingreso.MAX_HIJOS + 1);
                                ingreso();
                            }
                        })
                .valor(String.valueOf(cuantos));
        for (int i = 0; i < cuantos; i++) {
            final int cual = i;
            fila(
                            v,
                            t(R.string.in_nino_n, i + 1),
                            new AlPulsar() {
                                void pulsar() {
                                    nombre(cual);
                                }
                            })
                    .valor(control.hijo(i));
        }
    }

    private void nombre(final int i) {
        LinearLayout v =
                base("hijo", t(R.string.in_nino_n, i + 1), t(R.string.in_nombre_d), alIngreso);
        final EditText e = campo(v, t(R.string.in_nombre), control.hijo(i), false);
        fila(
                v,
                t(R.string.guardar),
                new AlPulsar() {
                    void pulsar() {
                        control.ponerHijo(i, e.getText().toString());
                        avisar(t(R.string.guardado));
                        ingreso();
                    }
                });
    }

    /** El valor vecino en una lista de menor a mayor. */
    private static int paso(int[] l, int x, int p) {
        int i = 0;
        while (i < l.length - 1 && l[i] < x) i++;
        return l[Math.max(0, Math.min(l.length - 1, i + p))];
    }
}
