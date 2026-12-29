// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.Typeface;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.util.List;

/** Acerca de: novedades, desarrollador, licencia y registro de errores. */
final class PantallaAcerca extends Pantalla {
    PantallaAcerca(MainActivity act) {
        super(act);
    }

    // ---- Acerca de ----

    private final Runnable alAcerca =
            new Runnable() {
                @Override
                public void run() {
                    acerca();
                }
            };

    void acerca() {
        LinearLayout v =
                base(
                        "acerca",
                        t(R.string.ac_titulo),
                        t(R.string.lema) + "\n\n" + t(R.string.ac_version, control.version()),
                        act.alMenu);
        ImageView logo = new ImageView(act);
        logo.setImageResource(R.mipmap.icono);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(112), dp(112));
        p.topMargin = dp(24);
        act.lado.addView(logo, p);
        LinearLayout n = new LinearLayout(act);
        n.setGravity(Gravity.CENTER_VERTICAL);
        n.setPadding(dp(20), dp(14), dp(20), dp(14));
        n.setBackground(Ui.caja(act, Ui.TARJETA, 14));
        TextView c = Ui.texto(act, "\u2665", 40, 0xFFE5484D, false);
        c.setPadding(0, 0, dp(18), dp(4));
        n.addView(c);
        TextView nota = Ui.texto(act, t(R.string.ac_nota), 21, Ui.TEXTO, false);
        nota.setTypeface(Ui.redonda(act));
        nota.setLineSpacing(dp(3), 1);
        n.addView(nota, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(-1, -2);
        q.bottomMargin = dp(14);
        v.addView(n, q);
        seccion(v, t(R.string.sb_app));
        fila(
                        v,
                        t(R.string.ac_novedades),
                        new AlPulsar() {
                            void pulsar() {
                                novedades();
                            }
                        })
                .valor(control.version());
        if (act.pantallaActualizar.puede()) {
            fila(
                            v,
                            t(R.string.up_titulo),
                            new AlPulsar() {
                                void pulsar() {
                                    act.pantallaActualizar.ver();
                                }
                            })
                    .valor(act.pantallaActualizar.resumen());
        }
        fila(
                        v,
                        t(R.string.dv_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                dispositivo();
                            }
                        })
                .valor(Dispositivo.modelo());
        fila(
                v,
                t(R.string.rg_titulo),
                new AlPulsar() {
                    void pulsar() {
                        registro();
                    }
                });
        fila(
                v,
                t(R.string.pv_titulo),
                new AlPulsar() {
                    void pulsar() {
                        privacidad();
                    }
                });
        seccion(v, t(R.string.sb_creditos));
        fila(
                        v,
                        t(R.string.ac_dev),
                        new AlPulsar() {
                            void pulsar() {
                                hoja("desarrollador", R.string.ac_dev, R.string.ac_dev_d);
                            }
                        })
                .valor(t(R.string.ac_autor));
        fila(
                v,
                t(R.string.ac_tec),
                new AlPulsar() {
                    void pulsar() {
                        hoja("tecnologias", R.string.ac_tec, R.string.ac_tec_d);
                    }
                });
        fila(
                        v,
                        t(R.string.ac_lic),
                        new AlPulsar() {
                            void pulsar() {
                                hoja("licencia", R.string.ac_lic, R.string.ac_lic_d);
                            }
                        })
                .valor("GPL-3.0");
    }

    private Compartir compartir;

    void dejarDeCompartir() {
        if (compartir != null) compartir.cerrar();
        compartir = null;
    }

    /**
     * Lo último que anotó la app, y una dirección para leerlo en el celular mientras se vea esta
     * pantalla.
     */
    private void registro() {
        if (compartir == null) {
            try {
                compartir =
                        new Compartir(
                                t(R.string.rg_titulo),
                                t(R.string.rg_copiar),
                                t(R.string.rg_copiado),
                                t(R.string.rg_descargar),
                                t(R.string.rg_whatsapp),
                                t(R.string.rg_correo));
            } catch (IOException e) {
                Registro.error("compartir", e);
            }
        }
        String ip = Compartir.ip();
        LinearLayout v = base("registro", t(R.string.rg_titulo), t(R.string.rg_d), alAcerca);
        if (compartir != null && ip != null) {
            String u = ip + ":" + compartir.puerto() + "/" + compartir.codigo;
            TextView n = Ui.texto(act, t(R.string.rg_celular), 15, Ui.TEXTO, false);
            n.setPadding(0, dp(12), 0, dp(8));
            act.lado.addView(n);
            act.lado.addView(
                    new Ui.CodigoQr(act, "http://" + u),
                    new LinearLayout.LayoutParams(dp(185), dp(185)));
            TextView d = Ui.texto(act, u, 15, Ui.SUAVE, false);
            d.setPadding(0, dp(6), 0, 0);
            act.lado.addView(d);
        } else {
            TextView n = Ui.texto(act, t(R.string.rg_sinred), 15, Ui.ALERTA, false);
            n.setPadding(0, dp(12), 0, 0);
            act.lado.addView(n);
        }
        if (Edicion.DEPURACION) {
            fila(
                            v,
                            t(R.string.rg_tv),
                            new AlPulsar() {
                                void pulsar() {
                                    traerRegistro();
                                }
                            })
                    .sub(t(R.string.rg_tv_sub));
        }
        fila(
                v,
                t(R.string.rg_borrar),
                new AlPulsar() {
                    void pulsar() {
                        Registro.borrar();
                        registro();
                    }
                });
        List<String> l = Registro.leer(120);
        if (l.isEmpty()) nota(v, t(R.string.rg_vacio), Ui.SUAVE);
        for (String s : l) {
            TextView x = Ui.texto(act, s, 13, Registro.esProblema(s) ? Ui.ALERTA : Ui.TEXTO, false);
            x.setTypeface(Typeface.MONOSPACE);
            x.setPadding(dp(4), dp(3), dp(4), dp(3));
            v.addView(x);
        }
    }

    /** Copia lo que Android anotó sobre esta app. Necesita la depuración activada. */
    private void traerRegistro() {
        if (act.pantallaPermisos.dando) return;
        if (!act.pantallaPermisos.depura(Settings.Global.ADB_ENABLED)) {
            avisar(t(R.string.as_sin_dep));
            return;
        }
        act.pantallaPermisos.dando = true;
        avisar(t(R.string.adb_espera));
        new Thread() {
            @Override
            public void run() {
                Adb a = null;
                int n = 0;
                try {
                    a = control.adb();
                    a.conectar(5555, 60000);
                    String lee = Equipo.leePantalla(a.orden("dumpsys media_projection"));
                    Registro.nota(
                            "permiso para leer la pantalla en uso por: "
                                    + (lee.isEmpty() ? "ninguna app" : lee));
                    String s =
                            a.orden(
                                    "logcat -b main,system,events,crash -v time -d | grep -iE"
                                            + " 'io.github.samueldedios.tvtimer' | grep -vE"
                                            + " 'adbd|appops|grep' | tail -n 60");
                    for (String x : s.split("\n")) {
                        if (x.trim().length() > 0) {
                            Registro.nota(
                                    "TV: "
                                            + x.trim()
                                                    .substring(
                                                            0, Math.min(230, x.trim().length())));
                            n++;
                        }
                    }
                } catch (Exception e) {
                    Registro.error("no se pudo leer el registro del TV", e);
                } finally {
                    if (a != null) a.cerrar();
                }
                final int total = n;
                act.runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                act.pantallaPermisos.dando = false;
                                avisar(t(R.string.rg_lineas, String.valueOf(total)));
                                if (act.clave.equals("registro")) registro();
                            }
                        });
            }
        }.start();
    }

    private void dispositivo() {
        LinearLayout v = base("dispositivo", t(R.string.dv_titulo), t(R.string.dv_nota), alAcerca);
        seccion(v, t(R.string.dv_equipo));
        for (String[] x : Dispositivo.leer(control, Idioma.de(act))) {
            if (x[0].equals(Dispositivo.APP)) seccion(v, "TV Timer");
            LinearLayout f = new LinearLayout(act);
            f.setPadding(dp(4), dp(5), dp(4), dp(5));
            f.addView(
                    Ui.texto(act, x[1], 16, Ui.SUAVE, false),
                    new LinearLayout.LayoutParams(dp(190), -2));
            f.addView(
                    Ui.texto(act, x[2], 16, Ui.TEXTO, false),
                    new LinearLayout.LayoutParams(0, -2, 1));
            v.addView(f);
        }
    }

    /** El resumen, y un código para leer la política completa en el celular. */
    private void privacidad() {
        hoja("privacidad", R.string.pv_titulo, R.string.pv_d);
        act.lado.addView(
                new Ui.CodigoQr(act, t(R.string.pv_url)),
                new LinearLayout.LayoutParams(dp(185), dp(185)));
        TextView d = Ui.texto(act, t(R.string.pv_celular), 15, Ui.SUAVE, false);
        d.setPadding(0, dp(8), 0, 0);
        act.lado.addView(d);
    }

    private void hoja(String id, int nombre, int texto) {
        LinearLayout v = base(id, t(nombre), t(R.string.ac_version, control.version()), alAcerca);
        nota(v, t(texto), Ui.TEXTO).setTextSize(18);
    }

    /**
     * Cada elemento es "versión|cambios". El primero debe ser la versión instalada; lo comprueba
     * test/idiomas.py.
     */
    private void novedades() {
        LinearLayout v =
                base("novedades", t(R.string.ac_novedades), t(R.string.ac_todas), alAcerca);
        for (String s : Idioma.de(act).getStringArray(R.array.ac_cambios)) {
            int i = s.indexOf('|');
            seccion(v, "TV Timer " + s.substring(0, i));
            nota(v, s.substring(i + 1), Ui.TEXTO).setTextSize(17);
        }
    }
}
