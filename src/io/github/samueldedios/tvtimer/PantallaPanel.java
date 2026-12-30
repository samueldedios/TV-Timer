// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Vincular este TV con TV Timer Server: dirección, código, confirmación y estado. */
final class PantallaPanel extends Pantalla {
    private final Panel x;

    /** El reloj de la pantalla que se ve; al dibujar otra, el anterior se detiene. */
    private int vuelta;

    PantallaPanel(MainActivity act) {
        super(act);
        x = control.panel;
    }

    private final Runnable alWeb =
            new Runnable() {
                @Override
                public void run() {
                    act.pantallaWeb.web();
                }
            };

    private final Runnable alCancelar =
            new Runnable() {
                @Override
                public void run() {
                    x.cancelar();
                }
            };

    void panel() {
        vuelta++;
        x.alCambiar =
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.clave.equals("panel") && !act.isFinishing()) panel();
                    }
                };
        switch (x.fase) {
            case Panel.PIDIENDO:
            case Panel.UNIENDO:
                esperar();
                break;
            case Panel.CODIGO:
                codigo();
                break;
            case Panel.CONFIRMAR:
                confirmar();
                break;
            case Panel.VINCULADO:
                vinculado();
                break;
            default:
                direccion();
        }
    }

    private void direccion() {
        LinearLayout v = base("panel", t(R.string.pn_titulo), t(R.string.pn_nota), alWeb);
        if (x.error != null) nota(v, x.error, Ui.ALERTA);
        String traida = act.getIntent().getStringExtra("panel");
        final EditText e =
                campo(v, t(R.string.pn_dir), traida != null ? traida : x.direccion(), false);
        fila(
                        v,
                        t(R.string.pn_pedir),
                        new AlPulsar() {
                            void pulsar() {
                                act.getIntent().removeExtra("panel");
                                x.pedir(e.getText().toString());
                            }
                        })
                .sub(t(R.string.pn_pedir_sub));
        nota(v, t(R.string.pn_sin_servidor), Ui.SUAVE);
    }

    private void esperar() {
        LinearLayout v = base("panel", t(R.string.pn_titulo), t(R.string.pn_nota), alCancelar);
        nota(v, t(R.string.pn_conectando), Ui.TEXTO).setGravity(Gravity.CENTER);
        cancelar(v);
    }

    private void cancelar(LinearLayout v) {
        fila(
                v,
                t(R.string.pn_cancelar),
                new AlPulsar() {
                    void pulsar() {
                        x.cancelar();
                    }
                });
    }

    private TextView grande(LinearLayout v, String s, float letra) {
        TextView g = Ui.texto(act, s, letra, Ui.TEXTO, true);
        g.setTypeface(Ui.redonda(act));
        g.setGravity(Gravity.CENTER);
        g.setPadding(0, dp(4), 0, dp(8));
        v.addView(g, new LinearLayout.LayoutParams(-1, -2));
        return g;
    }

    private void codigo() {
        String donde = x.entrar.replaceFirst("^https?://", "");
        LinearLayout v =
                base("panel", t(R.string.pn_titulo), t(R.string.pn_pasos, donde), alCancelar);
        try {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(220), dp(220));
            p.topMargin = dp(14);
            act.lado.addView(new Ui.CodigoQr(act, x.qr), p);
        } catch (IllegalArgumentException e) {
            // Dirección muy larga para el QR: queda el código escrito.
        }
        grande(v, x.codigo, 64);
        final TextView vence = nota(v, "", Ui.SUAVE);
        vence.setGravity(Gravity.CENTER);
        cancelar(v);
        final int esta = vuelta;
        new Runnable() {
            private int n;

            @Override
            public void run() {
                if (esta != vuelta || !act.clave.equals("panel") || !MainActivity.visible) return;
                vence.setText(t(R.string.pn_vence, Equipo.corto(x.queda())));
                vence.postDelayed(this, 1000);
                if (n++ % 3 == 2) x.consultar();
            }
        }.run();
    }

    private void confirmar() {
        LinearLayout v =
                base("panel", t(R.string.pn_confirma), t(R.string.pn_confirma_nota), alCancelar);
        if (x.error != null) nota(v, x.error, Ui.ALERTA);
        grande(v, String.valueOf(x.numero), 72);
        nota(v, x.correo + "\n" + x.familia, Ui.TEXTO).setGravity(Gravity.CENTER);
        if (!x.cifrado()) nota(v, t(R.string.pn_sin_cifrar), Ui.ALERTA).setGravity(Gravity.CENTER);
        String h = x.huella();
        if (h != null) {
            nota(v, t(R.string.pn_cert, h), Ui.ACENTO).setGravity(Gravity.CENTER);
        }
        fila(
                v,
                t(R.string.pn_si),
                new AlPulsar() {
                    void pulsar() {
                        act.conPin(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        // Entre tanto pudo vencer; confirmar() lo comprueba.
                                        x.confirmar();
                                        panel();
                                    }
                                });
                    }
                });
        cancelar(v);
    }

    private void vinculado() {
        LinearLayout v = base("panel", t(R.string.pn_titulo), t(R.string.pn_nota), alWeb);
        TextView est = Ui.texto(act, x.estado(), 16, Ui.TEXTO, true);
        est.setPadding(0, dp(18), 0, 0);
        act.lado.addView(est);
        nota(v, t(R.string.pn_listo, x.nombre, x.correo, x.direccion()), Ui.TEXTO);
        fila(
                v,
                t(R.string.enviar_ya),
                new AlPulsar() {
                    void pulsar() {
                        x.enviarYa();
                    }
                });
        final Ui.Fila[] f = new Ui.Fila[1];
        f[0] =
                fila(
                        v,
                        t(R.string.pn_quitar),
                        new AlPulsar() {
                            private boolean seguro;

                            void pulsar() {
                                if (!seguro) {
                                    seguro = true;
                                    f[0].sub(t(R.string.pn_quitar_seguro));
                                    return;
                                }
                                x.desvincular();
                            }
                        });
        f[0].sub(t(R.string.pn_quitar_sub));
    }
}
