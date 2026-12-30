// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.drawable.GradientDrawable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;
import java.util.TimeZone;

/** Ajustes de "¿Quién va a ver?": si se pregunta, los hijos y el turno del padre. */
final class PantallaIngreso extends Pantalla {
    PantallaIngreso(MainActivity act) {
        super(act);
    }

    private final Runnable atras =
            new Runnable() {
                @Override
                public void run() {
                    act.pantallaMenu.menu();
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
        seccion(v, t(R.string.pe_encender));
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
        if (!si) {
            seccion(v, t(R.string.sb_inicio));
            filaClima(v);
            return;
        }
        final boolean ver = control.conDatos();
        if (control.alEncender() == 0) nota(v, t(R.string.in_nunca), Ui.ALERTA);
        seccion(v, t(R.string.in_hijos));
        ponerHijos(v);
        final boolean solo = control.ninoSolo();
        fila(
                        v,
                        t(R.string.in_solo),
                        new AlPulsar() {
                            void pulsar() {
                                poner("ninoSolo", solo ? 0 : 1);
                                ingreso();
                            }
                        })
                .sub(t(R.string.in_solo_sub))
                .encendido(solo, siNo(solo));
        act.pantallaTiempos.filaPermitidas(v, alIngreso);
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
        seccion(v, t(R.string.sb_inicio));
        fila(
                        v,
                        t(R.string.in_datos),
                        new AlPulsar() {
                            void pulsar() {
                                poner("datosTv", ver ? 0 : 1);
                                ingreso();
                            }
                        })
                .sub(t(R.string.in_datos_sub))
                .encendido(ver, siNo(ver));
        filaClima(v);
    }

    private void filaClima(LinearLayout v) {
        String c = control.clima.ciudad();
        fila(
                        v,
                        t(R.string.cl_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                clima();
                            }
                        })
                .sub(t(R.string.cl_sub))
                .valor(c.length() == 0 ? t(R.string.cl_ninguna) : c);
    }

    /** La ciudad de la temperatura. No se consulta nada hasta que se guarda una. */
    private void clima() {
        LinearLayout v = base("clima", t(R.string.cl_titulo), t(R.string.cl_nota), alIngreso);
        final Clima k = control.clima;
        String c = k.ciudad();
        final EditText e =
                campo(
                        v,
                        t(R.string.cl_ciudad),
                        c.length() == 0 ? Clima.sugerida(TimeZone.getDefault().getID()) : c,
                        false);
        e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(Pronostico.MAX_CIUDAD)});
        final TextView estado = nota(v, k.estado(), Ui.ACENTO);
        k.alTerminar =
                new Runnable() {
                    @Override
                    public void run() {
                        estado.setText(k.estado());
                    }
                };
        fila(
                v,
                t(R.string.guardar),
                new AlPulsar() {
                    void pulsar() {
                        k.poner(e.getText().toString());
                        estado.setText(k.estado());
                    }
                });
        final boolean f = k.fahrenheit();
        fila(
                        v,
                        t(R.string.cl_unidad),
                        new AlPulsar() {
                            void pulsar() {
                                poner("unidad", f ? 0 : 1);
                                clima();
                            }
                        })
                .sub(t(R.string.cl_unidad_d))
                .valor(t(f ? R.string.cl_f : R.string.cl_c));
        if (c.length() == 0) return;
        fila(
                v,
                t(R.string.in_quitar),
                new AlPulsar() {
                    void pulsar() {
                        k.poner("");
                        ingreso();
                    }
                });
    }

    /** Una tarjeta por hijo, con su personaje, y otra para agregar. */
    private void ponerHijos(LinearLayout v) {
        List<Ingreso.Hijo> l = control.hijos();
        LinearLayout f = renglon(v);
        for (int i = 0; i < l.size(); i++) {
            final int cual = i;
            final Ingreso.Hijo h = l.get(i);
            f.addView(
                    tarjeta(
                            new Ui.Personaje(act, h, Ingreso.mira(i, l.size()), i % 2),
                            h.nombre,
                            false,
                            new AlPulsar() {
                                void pulsar() {
                                    act.foco.remove("hijo");
                                    editar(cual, h);
                                }
                            }));
        }
        if (l.size() < Ingreso.MAX_HIJOS) {
            final int lugar = l.size();
            TextView mas = Ui.texto(act, "+", 54, Ui.ACENTO, false);
            mas.setGravity(Gravity.CENTER);
            f.addView(
                    tarjeta(
                            mas,
                            t(R.string.in_agregar),
                            false,
                            new AlPulsar() {
                                void pulsar() {
                                    act.foco.remove("hijo");
                                    editar(lugar, Ingreso.Hijo.nuevo(lugar));
                                }
                            }));
        }
        if (l.isEmpty()) {
            nota(v, t(R.string.in_sin_hijos), Ui.SUAVE);
            return;
        }
        final boolean con = control.modoHijos();
        fila(
                        v,
                        t(R.string.in_modo),
                        new AlPulsar() {
                            void pulsar() {
                                poner("modoHijos", con ? 0 : 1);
                                ingreso();
                            }
                        })
                .sub(t(R.string.in_modo_sub))
                .encendido(con, siNo(con));
    }

    private LinearLayout renglon(LinearLayout v) {
        LinearLayout f = new LinearLayout(act);
        f.setClipChildren(false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10);
        v.addView(f, p);
        return f;
    }

    /** Dibujo arriba y nombre abajo. Se elige con OK; la marcada lleva un borde. */
    private View tarjeta(View dibujo, String s, final boolean marcada, View.OnClickListener c) {
        final LinearLayout x = new LinearLayout(act);
        x.setOrientation(LinearLayout.VERTICAL);
        x.setGravity(Gravity.CENTER_HORIZONTAL);
        x.setPadding(dp(8), dp(6), dp(8), dp(8));
        x.setFocusable(true);
        x.setOnClickListener(c);
        x.setContentDescription(s);
        x.addView(dibujo, new LinearLayout.LayoutParams(dp(92), dp(92)));
        final TextView n = Ui.texto(act, s, 16, Ui.TEXTO, true);
        n.setMaxLines(1);
        n.setEllipsize(TextUtils.TruncateAt.END);
        n.setPadding(0, dp(4), 0, 0);
        x.addView(n);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(120), -2);
        p.rightMargin = dp(8);
        x.setLayoutParams(p);
        enfocable(
                x,
                new Runnable() {
                    @Override
                    public void run() {
                        boolean f = x.isFocused();
                        GradientDrawable g = Ui.caja(act, f ? Ui.FOCO : Ui.TARJETA, 14);
                        if (marcada) g.setStroke(dp(3), Ui.ACENTO);
                        x.setBackground(g);
                        n.setTextColor(f ? Ui.SOBRE : Ui.TEXTO);
                    }
                });
        return x;
    }

    /** Recuerda el foco y repinta al cambiar; pintar lee si la vista lo tiene. */
    private void enfocable(final View x, final Runnable pintar) {
        recordar(x);
        final View.OnFocusChangeListener antes = x.getOnFocusChangeListener();
        x.setOnFocusChangeListener(
                new View.OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View v, boolean si) {
                        antes.onFocusChange(v, si);
                        pintar.run();
                    }
                });
        pintar.run();
    }

    /** h se va cambiando a la vista y no se guarda hasta pulsar Guardar. */
    private void editar(final int lugar, final Ingreso.Hijo h) {
        final boolean nuevo = lugar >= control.hijos().size();
        LinearLayout v =
                base(
                        "hijo",
                        nuevo ? t(R.string.in_agregar) : h.nombre,
                        t(R.string.in_editar_d),
                        alIngreso);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(190), dp(190));
        p.topMargin = dp(20);
        act.lado.addView(new Ui.Personaje(act, h, 0, 0), p);
        seccion(v, t(R.string.in_nombre));
        final EditText e = campo(v, t(R.string.in_nombre), h.nombre, false);
        e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(Ingreso.MAX_NOMBRE)});
        seccion(v, t(R.string.in_quien_es));
        LinearLayout f = renglon(v);
        for (int i = 0; i < 2; i++) {
            final int q = i;
            f.addView(
                    tarjeta(
                            new Ui.Personaje(act, new Ingreso.Hijo("", q, h.color), 0, q),
                            t(q == Ingreso.GATO ? R.string.in_es_nino : R.string.in_es_nina),
                            q == h.quien,
                            new AlPulsar() {
                                void pulsar() {
                                    h.nombre = e.getText().toString();
                                    h.quien = q;
                                    editar(lugar, h);
                                }
                            }));
        }
        seccion(v, t(h.quien == Ingreso.GATO ? R.string.in_panuelo : R.string.in_mono));
        LinearLayout c = renglon(v);
        String[] colores = Idioma.de(act).getStringArray(R.array.in_colores);
        for (int i = 0; i < Ingreso.COLORES.length; i++) {
            final int k = i;
            c.addView(
                    muestra(
                            i,
                            colores[i],
                            i == h.color,
                            new AlPulsar() {
                                void pulsar() {
                                    h.nombre = e.getText().toString();
                                    h.color = k;
                                    editar(lugar, h);
                                }
                            }));
        }
        fila(
                v,
                t(R.string.guardar),
                new AlPulsar() {
                    void pulsar() {
                        h.nombre = e.getText().toString();
                        control.ponerHijo(lugar, h);
                        avisar(t(R.string.guardado));
                        ingreso();
                    }
                });
        if (nuevo) return;
        final Ui.Fila[] q = new Ui.Fila[1];
        q[0] =
                fila(
                        v,
                        t(R.string.in_quitar),
                        new AlPulsar() {
                            private boolean seguro;

                            void pulsar() {
                                if (!seguro) {
                                    seguro = true;
                                    q[0].sub(t(R.string.in_quitar_seguro));
                                    return;
                                }
                                control.quitarHijo(lugar);
                                ingreso();
                            }
                        });
    }

    /** Un color para elegir. */
    private View muestra(
            final int i, String nombre, final boolean marcada, View.OnClickListener c) {
        final TextView x = Ui.texto(act, marcada ? "\u2713" : "", 20, 0xFFFFFFFF, true);
        x.setGravity(Gravity.CENTER);
        x.setFocusable(true);
        x.setOnClickListener(c);
        x.setContentDescription(nombre);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(44), dp(44));
        p.rightMargin = dp(10);
        x.setLayoutParams(p);
        enfocable(
                x,
                new Runnable() {
                    @Override
                    public void run() {
                        GradientDrawable g = new GradientDrawable();
                        g.setShape(GradientDrawable.OVAL);
                        g.setColor(Ingreso.COLORES[i]);
                        if (x.isFocused()) g.setStroke(dp(4), Ui.TEXTO);
                        x.setBackground(g);
                    }
                });
        return x;
    }

    /** El valor vecino en una lista de menor a mayor. */
    private static int paso(int[] l, int x, int p) {
        int i = 0;
        while (i < l.length - 1 && l[i] < x) i++;
        return l[Math.max(0, Math.min(l.length - 1, i + p))];
    }
}
