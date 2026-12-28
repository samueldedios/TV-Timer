// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.content.Intent;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Envío opcional de los datos de uso a un servidor de la casa. */
final class PantallaServidor extends Pantalla {
    PantallaServidor(MainActivity act) {
        super(act);
    }

    private EditText campo(LinearLayout v, String pista, String valor, boolean secreto) {
        EditText e = new EditText(act);
        e.setHint(pista);
        e.setText(valor);
        e.setSingleLine(true);
        e.setTextSize(17);
        e.setTextColor(Ui.TEXTO);
        e.setHintTextColor(Ui.SUAVE);
        e.setBackground(Ui.campo(act));
        e.setPadding(dp(20), dp(12), dp(20), dp(12));
        e.setInputType(
                secreto
                        ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                        : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(8);
        v.addView(e, p);
        return e;
    }

    private final Runnable alWeb =
            new Runnable() {
                @Override
                public void run() {
                    act.pantallaWeb.web();
                }
            };

    void servidor() {
        final Enlace x = control.enlace;
        LinearLayout v = base("servidor", t(R.string.servidor), t(R.string.srv_nota), alWeb);
        final TextView est = Ui.texto(act, x.estado(), 16, Ui.TEXTO, true);
        est.setPadding(0, dp(18), 0, 0);
        act.lado.addView(est);
        fila(
                        v,
                        t(R.string.enviar_t),
                        new AlPulsar() {
                            void pulsar() {
                                if (!x.activo() && !x.listo()) {
                                    avisar(t(R.string.srv_faltan));
                                    return;
                                }
                                x.activar(!x.activo());
                                servidor();
                            }
                        })
                .encendido(x.activo(), siNo(x.activo()));
        Intent i = act.getIntent();
        String u = i.getStringExtra("servidor"),
                d = i.getStringExtra("dispositivo"),
                k = i.getStringExtra("clave");
        if (u != null) nota(v, t(R.string.srv_adb), Ui.ACENTO);
        final EditText url = campo(v, t(R.string.srv_url), u != null ? u : x.url(), false);
        final EditText dis =
                campo(v, t(R.string.srv_nombre), d != null ? d : x.dispositivo(), false);
        final EditText cla =
                campo(
                        v,
                        x.listo() ? t(R.string.srv_clave_ok) : t(R.string.srv_clave),
                        k != null ? k : "",
                        true);
        fila(
                v,
                t(R.string.guardar),
                new AlPulsar() {
                    void pulsar() {
                        String error =
                                x.configurar(
                                        url.getText().toString().trim(),
                                        dis.getText().toString().trim(),
                                        cla.getText().toString().trim());
                        if (error != null) {
                            avisar(error);
                            return;
                        }
                        for (String e : new String[] {"servidor", "dispositivo", "clave"}) {
                            act.getIntent().removeExtra(e);
                        }
                        avisar(t(R.string.guardado));
                        servidor();
                    }
                });
        fila(
                v,
                t(R.string.enviar_ya),
                new AlPulsar() {
                    void pulsar() {
                        if (!x.activo()) {
                            avisar(t(R.string.srv_activa));
                            return;
                        }
                        x.enviar("", 0);
                        est.postDelayed(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        est.setText(x.estado());
                                    }
                                },
                                3000);
                    }
                });
        fila(
                v,
                t(R.string.srv_borrar),
                new AlPulsar() {
                    void pulsar() {
                        x.borrar();
                        servidor();
                    }
                });
    }
}
