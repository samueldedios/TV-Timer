// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.text.InputFilter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Locale;

/** La hora: de dónde sale, el servidor, la zona y, si se pone a mano, la fecha. */
final class PantallaHora extends Pantalla {
    private final Hora h;

    PantallaHora(MainActivity act) {
        super(act);
        h = control.hora;
    }

    private final Runnable alHora =
            new Runnable() {
                @Override
                public void run() {
                    hora();
                }
            };

    void hora() {
        LinearLayout v =
                base("hora", t(R.string.ho_titulo), t(R.string.ho_nota), act.pantallaMenu.alIdioma);
        final TextView reloj = Ui.texto(act, "", 44, Ui.TEXTO, false),
                abajo = Ui.texto(act, "", 15, Ui.SUAVE, false);
        reloj.setTypeface(Ui.redonda(act));
        reloj.setPadding(0, dp(14), 0, 0);
        act.lado.addView(reloj);
        act.lado.addView(abajo);
        // Se detiene al dibujar otra pantalla, que trae otro título.
        final TextView esta = act.titulo;
        new Runnable() {
            @Override
            public void run() {
                if (act.titulo != esta || act.isFinishing()) return;
                long t = control.ahora();
                reloj.setText(control.horaTexto(t));
                String s = control.fechaTexto(t) + "\n" + h.estado();
                if (!s.contentEquals(abajo.getText())) abajo.setText(s);
                reloj.postDelayed(this, 1000);
            }
        }.run();

        final boolean doce = Equipo.doce;
        fila(
                        v,
                        t(R.string.ho_formato),
                        new AlPulsar() {
                            void pulsar() {
                                control.ponerDoce(!doce);
                                hora();
                            }
                        })
                .sub(t(R.string.cl_unidad_d))
                .valor(t(doce ? R.string.ho_12 : R.string.ho_24));
        seccion(v, t(R.string.ho_fuente));
        int[] n = {R.string.ho_internet, R.string.ho_tv, R.string.ho_mano},
                d = {R.string.ho_internet_d, R.string.ho_tv_d, R.string.ho_mano_d};
        for (int i = 0; i < n.length; i++) {
            final int f = i;
            fila(
                            v,
                            t(n[i]),
                            new AlPulsar() {
                                void pulsar() {
                                    h.ponerFuente(f);
                                    hora();
                                }
                            })
                    .sub(t(d[i]))
                    .valor(h.fuente() == i ? "\u2713" : "");
        }
        if (h.fuente() == Hora.INTERNET) servidor(v);
        if (h.fuente() == Hora.MANUAL) aMano(v);
        seccion(v, t(R.string.ho_zona));
        String z = h.zona();
        fila(
                        v,
                        z.length() == 0 ? t(R.string.ho_zona_tv) : t(R.string.ho_zona_otra),
                        new AlPulsar() {
                            void pulsar() {
                                zonas();
                            }
                        })
                .valor(Zonas.nombre(control.zona().getID(), control.ahora()));
    }

    private void servidor(LinearLayout v) {
        seccion(v, t(R.string.ho_servidor));
        final EditText e = campo(v, Ntp.PUBLICOS[0], h.servidor(), false);
        e.setFilters(new InputFilter[] {new InputFilter.LengthFilter(100)});
        fila(
                        v,
                        t(R.string.ho_sincronizar),
                        new AlPulsar() {
                            void pulsar() {
                                String s = e.getText().toString().trim();
                                if (s.length() > 0 && !Ntp.valido(s)) {
                                    avisar(t(R.string.ho_servidor_mal));
                                } else if (s.equals(h.servidor())) {
                                    h.pedir();
                                } else {
                                    h.ponerServidor(s);
                                }
                            }
                        })
                .sub(t(R.string.ho_servidor_d));
    }

    /** Cada fila cambia una parte con izquierda y derecha. */
    private void aMano(LinearLayout v) {
        seccion(v, t(R.string.ho_mano));
        parte(v, R.string.ho_hora, Calendar.HOUR_OF_DAY, "%02d");
        parte(v, R.string.ho_minuto, Calendar.MINUTE, "%02d");
        parte(v, R.string.ho_dia, Calendar.DAY_OF_MONTH, "%d");
        parte(v, R.string.ho_mes, Calendar.MONTH, "%d");
        parte(v, R.string.ho_ano, Calendar.YEAR, "%d");
    }

    private void parte(LinearLayout v, int nombre, final int campo, final String forma) {
        ajuste(
                v,
                t(nombre),
                new Ui.Ajuste() {
                    private Calendar ahora() {
                        Calendar c = Calendar.getInstance(control.zona(), Locale.ROOT);
                        c.setTimeInMillis(control.ahora());
                        return c;
                    }

                    @Override
                    public String texto() {
                        int x = ahora().get(campo);
                        return String.format(
                                Locale.ROOT, forma, campo == Calendar.MONTH ? x + 1 : x);
                    }

                    @Override
                    public void mover(int p) {
                        Calendar c = ahora();
                        // La hora y el minuto dan la vuelta sin cambiar el día.
                        if (campo == Calendar.YEAR) c.add(campo, p);
                        else c.roll(campo, p);
                        if (campo == Calendar.MINUTE) c.set(Calendar.SECOND, 0);
                        if (c.getTimeInMillis() >= Ntp.MINIMA) h.ponerManual(c.getTimeInMillis());
                    }
                });
    }

    private void zonas() {
        LinearLayout v = base("zonas", t(R.string.ho_zona), t(R.string.ho_zona_d), alHora);
        zona(v, "", t(R.string.ho_zona_tv));
        for (String id : Zonas.LISTA) zona(v, id, Zonas.nombre(id, control.ahora()));
    }

    private void zona(LinearLayout v, final String id, String s) {
        fila(
                        v,
                        s,
                        new AlPulsar() {
                            void pulsar() {
                                h.ponerZona(id);
                                hora();
                            }
                        })
                .valor(id.equals(h.zona()) ? "\u2713" : "");
    }
}
