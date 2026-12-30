// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Intent;
import android.graphics.Typeface;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Encender el control web y vincular un celular con el código QR. */
final class PantallaWeb extends Pantalla {
    private String codigo;
    private final Runnable alWeb =
            new Runnable() {
                @Override
                public void run() {
                    web();
                }
            };

    PantallaWeb(MainActivity act) {
        super(act);
    }

    /** El código deja de valer al salir de esta pantalla. */
    void dejarDeVincular() {
        if (codigo != null) control.mando.acceso.quitarCodigo();
        codigo = null;
    }

    void web() {
        final Mando x = control.mando;
        x.revisar();
        LinearLayout v = base("web", t(R.string.w_titulo), t(R.string.w_nota), act.alMenu);
        String ip = Compartir.ip();
        if (x.activo()) ponerEnlace(x, ip);
        seccion(v, t(R.string.sb_acceso));
        fila(
                        v,
                        t(R.string.w_activar),
                        new AlPulsar() {
                            void pulsar() {
                                dejarDeVincular();
                                x.activar(!x.activo());
                                web();
                            }
                        })
                .sub(t(R.string.w_activar_sub))
                .encendido(x.activo(), siNo(x.activo()));
        if (x.activo()) {
            fila(
                            v,
                            t(R.string.w_codigo),
                            new AlPulsar() {
                                void pulsar() {
                                    dejarDeVincular();
                                    web();
                                }
                            })
                    .sub(t(R.string.w_codigo_sub));
        }
        fila(
                        v,
                        t(R.string.us_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                usuario();
                            }
                        })
                .sub(t(R.string.us_sub))
                .valor(x.usuario());
        if (x.activo() && x.acceso.configurado()) ponerOlvido(v, x);
        if (x.activo()) {
            int n = x.acceso.abiertas(x.reloj());
            fila(
                            v,
                            t(R.string.w_cerrar),
                            new AlPulsar() {
                                void pulsar() {
                                    x.acceso.cerrarTodas();
                                    web();
                                }
                            })
                    .sub(t(R.string.w_cerrar_sub))
                    .valor(String.valueOf(n));
        }
        if (x.activo()) {
            fila(
                            v,
                            t(R.string.cs_titulo),
                            new AlPulsar() {
                                void pulsar() {
                                    dejarDeVincular();
                                    https();
                                }
                            })
                    .sub(t(R.string.cs_sub))
                    .valor(siNo(x.conHttps()));
        }
        if (x.activo()) {
            fila(
                            v,
                            t(R.string.es_titulo),
                            new AlPulsar() {
                                void pulsar() {
                                    x.ponerOpcion("enEspera", x.enEspera() ? 0 : 1);
                                    web();
                                }
                            })
                    .sub(t(R.string.es_sub))
                    .encendido(x.enEspera(), siNo(x.enEspera()));
        }
        seccion(v, t(R.string.sb_tv));
        fila(
                        v,
                        t(R.string.nt_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                nombre();
                            }
                        })
                .sub(t(R.string.nt_sub, x.direccionFija()))
                .valor(x.nombreTv());
        seccion(v, t(R.string.sb_vista));
        ponerVivo(v, x);
        final boolean cap = control.datos.prefs.getBoolean("capturas", false);
        if (x.puedeCapturas()) {
            fila(
                            v,
                            t(R.string.w_capturas),
                            new AlPulsar() {
                                void pulsar() {
                                    x.ponerCapturas(!cap);
                                    web();
                                }
                            })
                    .sub(t(R.string.w_capturas_sub))
                    .encendido(cap, siNo(cap));
        }
        if (!Permisos.completa(act))
            nota(
                    v,
                    t(
                            act.pantallaActualizar.puedeCompletar()
                                    ? R.string.w_directa
                                    : R.string.w_directa_no),
                    Ui.SUAVE);
        seccion(v, t(R.string.sb_conexiones));
        fila(
                        v,
                        t(R.string.pn_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                act.pantallaPanel.panel();
                            }
                        })
                .sub(t(R.string.pn_sub))
                .valor(siNo(control.panel.vinculado()));
        fila(
                        v,
                        t(R.string.servidor),
                        new AlPulsar() {
                            void pulsar() {
                                act.pantallaServidor.servidor();
                            }
                        })
                .sub(t(R.string.w_servidor_sub))
                .valor(siNo(control.enlace.activo()));
    }

    private void ponerEnlace(Mando x, String ip) {
        if (ip == null || !x.abierto()) {
            TextView n =
                    Ui.texto(
                            act,
                            t(ip == null ? R.string.w_sinred : R.string.w_ocupado),
                            15,
                            Ui.ALERTA,
                            false);
            n.setPadding(0, dp(12), 0, 0);
            act.lado.addView(n);
            return;
        }
        if (codigo == null || !x.acceso.hayCodigo(x.reloj())) {
            codigo = x.acceso.nuevoCodigo(x.reloj());
        }
        String u = ip + ":" + Web.PUERTO;
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(170), dp(170));
        p.topMargin = dp(10);
        act.lado.addView(new Ui.CodigoQr(act, "http://" + u + "/#" + codigo), p);
        TextView f = Ui.texto(act, x.direccionFija(), 15, Ui.TEXTO, true);
        f.setPadding(0, dp(8), 0, 0);
        act.lado.addView(f);
        TextView d = Ui.texto(act, u, 15, Ui.SUAVE, false),
                c = Ui.texto(act, "", 17, Ui.ACENTO, true);
        c.setText(t(R.string.w_el_codigo, codigo));
        c.setPadding(0, dp(4), 0, 0);
        act.lado.addView(d);
        act.lado.addView(c);
    }

    /** Activar https y la huella que se compara al instalar el certificado en un celular. */
    private void https() {
        final Mando x = control.mando;
        LinearLayout v = base("https", t(R.string.cs_titulo), t(R.string.cs_nota), alWeb);
        fila(
                        v,
                        t(R.string.cs_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                x.ponerHttps(!x.conHttps());
                                https();
                            }
                        })
                .sub(t(R.string.cs_activar_sub))
                .encendido(x.conHttps(), siNo(x.conHttps()));
        if (!x.conHttps()) return;
        if (!x.httpsAbierto()) {
            nota(v, t(R.string.cs_falla), Ui.ALERTA);
            return;
        }
        seccion(v, t(R.string.cs_huella));
        TextView h = Ui.texto(act, x.huella(), 20, Ui.TEXTO, true);
        h.setTypeface(Typeface.MONOSPACE);
        h.setPadding(dp(4), 0, 0, dp(4));
        v.addView(h);
        nota(v, t(R.string.cs_compara), Ui.SUAVE);
        fila(
                        v,
                        t(R.string.cs_otro),
                        new AlPulsar() {
                            void pulsar() {
                                x.otroCertificado();
                                https();
                            }
                        })
                .sub(t(R.string.cs_otro_sub));
    }

    /** Nombre fijo del TV: se escribe o se elige uno de la lista. */
    private void nombre() {
        LinearLayout v = base("nombre", t(R.string.nt_titulo), t(R.string.nt_nota), alWeb);
        final EditText e = campo(v, t(R.string.nt_titulo), control.mando.nombreTv(), false);
        fila(
                v,
                t(R.string.guardar),
                new AlPulsar() {
                    void pulsar() {
                        guardarNombre(e.getText().toString());
                    }
                });
        seccion(v, t(R.string.nt_elige));
        for (final String s : act.getResources().getStringArray(R.array.nt_ideas)) {
            fila(
                            v,
                            s,
                            new AlPulsar() {
                                void pulsar() {
                                    guardarNombre(s);
                                }
                            })
                    .sub(NombreRed.enRed(s) + ".local");
        }
    }

    /** Borra el usuario y la contraseña. Pide OK dos veces y deja a la vista el código nuevo. */
    private void ponerOlvido(LinearLayout v, final Mando x) {
        final Ui.Fila[] f = new Ui.Fila[1];
        f[0] =
                fila(
                        v,
                        t(R.string.ol_titulo),
                        new AlPulsar() {
                            private boolean seguro;

                            void pulsar() {
                                if (!seguro) {
                                    seguro = true;
                                    f[0].sub(t(R.string.ol_seguro));
                                    return;
                                }
                                dejarDeVincular();
                                x.reiniciarAcceso();
                                avisar(t(R.string.ol_listo));
                                web();
                            }
                        });
        f[0].sub(t(R.string.ol_sub));
    }

    private void usuario() {
        LinearLayout v = base("usuario", t(R.string.us_titulo), t(R.string.us_nota), alWeb);
        final EditText e = campo(v, t(R.string.us_titulo), control.mando.usuario(), false);
        fila(
                v,
                t(R.string.guardar),
                new AlPulsar() {
                    void pulsar() {
                        control.mando.ponerUsuario(e.getText().toString());
                        avisar(t(R.string.guardado));
                        web();
                    }
                });
    }

    private void guardarNombre(String s) {
        control.mando.ponerNombre(s);
        avisar(t(R.string.guardado));
        web();
    }

    private void permitir() {
        abrir(new Intent(act, PedirPantalla.class));
    }

    /** Al volver del aviso de Android: el servicio tarda un instante en quedar listo. */
    void alVolver() {
        act.lado.postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.clave.equals("web") && control.mando.vivo().equals("si")) web();
                    }
                },
                900);
    }

    private void ponerVivo(LinearLayout v, final Mando x) {
        final String e = x.vivo();
        final boolean si = !e.equals("no");
        fila(
                        v,
                        t(R.string.v_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                x.guardarVivo(!si);
                                web();
                            }
                        })
                .sub(t(R.string.v_sub))
                .encendido(si, siNo(si));
        if (Edicion.DEPURACION && (e.equals("permiso") || e.equals("adb"))) {
            fila(
                            v,
                            t(R.string.v_siempre),
                            new AlPulsar() {
                                void pulsar() {
                                    act.pantallaPermisos.asistente();
                                }
                            })
                    .sub(t(R.string.v_siempre_sub));
        }
        if (e.equals("permiso")) {
            fila(
                            v,
                            t(R.string.v_permitir),
                            new AlPulsar() {
                                void pulsar() {
                                    permitir();
                                }
                            })
                    .sub(t(R.string.v_permitir_sub));
        }
    }
}
