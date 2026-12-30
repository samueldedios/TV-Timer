// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.provider.Settings;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;

/** El menú principal, la configuración rápida y los ajustes de apariencia e idioma. */
final class PantallaMenu extends Pantalla {
    PantallaMenu(MainActivity act) {
        super(act);
    }

    private LinearLayout renglon;

    /** Hasta la 3.37 la app tenía este identificador: Android las trata como dos apps distintas. */
    private static final String ANTERIOR = "pe.homelab.tvtimer";

    private boolean hayAnterior() {
        try {
            act.getPackageManager().getPackageInfo(ANTERIOR, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    void menu() {
        if (act.pantallaPermisos.verPrueba()) return;
        LinearLayout v = base("menu", "TV Timer", t(R.string.d_menu), null);
        boolean ok = Permisos.activa(act);
        act.datosLado();
        renglon = null;
        int lim = reglas.tv[reglas.hoy(control.ahora())];
        if (ok && Permisos.autoInicio(act) && control.inicio() == 2) {
            fila(
                            v,
                            t(R.string.inicio_no),
                            new AlPulsar() {
                                void pulsar() {
                                    act.pantallaPermisos.asistente();
                                }
                            })
                    .sub(t(R.string.inicio_no_sub));
        }
        if (hayAnterior()) {
            fila(
                            v,
                            t(R.string.anterior),
                            new AlPulsar() {
                                void pulsar() {
                                    act.abrir(
                                            new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                                    .setData(Uri.parse("package:" + ANTERIOR)));
                                }
                            })
                    .sub(t(R.string.anterior_sub));
        }
        if (act.pantallaActualizar.nueva().length() > 0) {
            fila(
                            v,
                            t(R.string.up_hay, act.pantallaActualizar.nueva()),
                            new AlPulsar() {
                                void pulsar() {
                                    act.pantallaActualizar.ver();
                                }
                            })
                    .sub(t(R.string.up_hay_sub));
        }
        if (!ok) {
            fila(
                            v,
                            t(R.string.completar),
                            new AlPulsar() {
                                void pulsar() {
                                    act.pantallaPermisos.permisos();
                                }
                            })
                    .sub(t(R.string.completar_sub));
        }
        if (ok && reglas.suspendida(control.ahora())) {
            fila(
                            v,
                            t(R.string.su_reanudar),
                            new AlPulsar() {
                                void pulsar() {
                                    control.suspender(false);
                                    menu();
                                }
                            })
                    .sub(t(R.string.su_hasta, control.horaTexto(reglas.suspendido)));
        }
        grupo(v, R.string.g_ahora);
        ficha(
                v,
                R.drawable.i_hoy,
                t(R.string.f_hoy),
                Equipo.breve((int) (reglas.usadoTv / Motor.MIN)),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.hoy();
                    }
                });
        ficha(
                v,
                R.drawable.i_unamas,
                t(R.string.una_mas_t),
                reglas.unaMas > 0 ? t(R.string.r_quedan, dur(reglas.unaMas)) : "",
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.unaMas();
                    }
                });
        ficha(
                v,
                R.drawable.i_bloquear,
                t(R.string.f_bloquear),
                "",
                new AlPulsar() {
                    void pulsar() {
                        if (!lista()) return;
                        control.bloquear();
                    }
                });
        grupo(v, R.string.g_tiempos);
        ficha(
                v,
                R.drawable.i_tv,
                t(R.string.f_tv),
                limite(lim),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.semana(t(R.string.total_tv), null, 0, act.alMenu);
                    }
                });
        ficha(
                v,
                R.drawable.i_youtube,
                "YouTube",
                reglas.ciclo
                        ? reglas.motor.limite / Motor.MIN
                                + " / "
                                + reglas.motor.bloqueo / Motor.MIN
                                + " min"
                        : t(R.string.desactivado),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.ciclo();
                    }
                });
        ficha(
                v,
                R.drawable.i_apps,
                t(R.string.f_apps),
                reglas.limites.isEmpty()
                        ? t(R.string.sin_limite)
                        : Idioma.n(
                                act,
                                R.plurals.con_limite,
                                reglas.limites.size(),
                                reglas.limites.size()),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.apps();
                    }
                });
        ficha(
                v,
                R.drawable.i_dormir,
                t(R.string.f_dormir),
                noche(),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaTiempos.dormir();
                    }
                });
        if (Permisos.completa(act)) {
            ficha(
                    v,
                    R.drawable.i_shorts,
                    "Shorts",
                    siNo(control.sinShorts),
                    new AlPulsar() {
                        void pulsar() {
                            act.pantallaTiempos.contenido();
                        }
                    });
        } else if (act.pantallaActualizar.puedeCompletar()) {
            ficha(
                    v,
                    R.drawable.i_shorts,
                    "Shorts",
                    t(R.string.up_c_boton),
                    new AlPulsar() {
                        void pulsar() {
                            act.pantallaActualizar.completar();
                        }
                    });
        }
        ficha(
                v,
                R.drawable.i_rapida,
                t(R.string.rapida),
                "",
                new AlPulsar() {
                    void pulsar() {
                        rapida(act.alMenu);
                    }
                });
        grupo(v, R.string.g_ninos);
        ficha(
                v,
                R.drawable.i_perfil,
                t(R.string.in_titulo),
                act.pantallaPermisos.quienes(),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaIngreso.ingreso();
                    }
                });
        ficha(
                v,
                R.drawable.i_permisos,
                t(R.string.f_permisos),
                ok ? t(R.string.listo) : t(R.string.f_falta),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaPermisos.permisos();
                    }
                });
        ficha(
                v,
                R.drawable.i_web,
                t(R.string.w_titulo),
                siNo(control.mando.activo()),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaWeb.web();
                    }
                });
        grupo(v, R.string.g_tv);
        ficha(
                v,
                R.drawable.i_tema,
                t(R.string.tema),
                t(
                        new int[] {R.string.tema_hora, R.string.tema_claro, R.string.tema_oscuro}
                                [control.tema()]),
                new AlPulsar() {
                    void pulsar() {
                        temas();
                    }
                });
        int i = Math.max(0, Arrays.asList(Idioma.CODIGOS).indexOf(Idioma.elegido(act)));
        ficha(
                v,
                R.drawable.i_idioma,
                t(R.string.idioma_hora),
                (i == 0 ? "" : Idioma.NOMBRES[i] + ", ") + control.horaTexto(control.ahora()),
                new AlPulsar() {
                    void pulsar() {
                        idiomas();
                    }
                });
        ficha(
                v,
                R.drawable.i_ayuda,
                t(R.string.ac_titulo),
                control.version(),
                new AlPulsar() {
                    void pulsar() {
                        act.pantallaAcerca.acerca();
                    }
                });
        completar();
    }

    /** El nombre de una categoría; lo que sigue empieza en un renglón nuevo. */
    private void grupo(LinearLayout v, int nombre) {
        boolean primero = renglon == null;
        completar();
        renglon = null;
        TextView x = Ui.texto(act, t(nombre), 14, Ui.ACENTO, true);
        x.setPadding(dp(6), primero ? 0 : dp(8), 0, dp(3));
        v.addView(x);
    }

    /** El último renglón guarda el ancho de las columnas aunque le falten tarjetas. */
    private void completar() {
        while (renglon != null && renglon.getChildCount() < 3) {
            renglon.addView(new View(act), hueco());
        }
    }

    private LinearLayout.LayoutParams hueco() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(64), 1);
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        return p;
    }

    private void ficha(LinearLayout v, int icono, String s, String valor, View.OnClickListener c) {
        if (renglon == null || renglon.getChildCount() == 3) {
            renglon = new LinearLayout(act);
            renglon.setClipChildren(false);
            v.addView(renglon);
        }
        Ui.Ficha f =
                new Ui.Ficha(
                        act,
                        icono,
                        s,
                        valor,
                        icono == R.drawable.i_permisos && !Permisos.activa(act));
        f.setOnClickListener(c);
        recordar(f);
        renglon.addView(f, hueco());
    }

    /** El horario permitido de hoy, o el aviso de que falta elegirlo. */
    private String noche() {
        if (!reglas.conHorario()) return t(R.string.ha_falta);
        int d = reglas.hoy(control.ahora());
        return t(
                R.string.h_hoy,
                MainActivity.reloj(reglas.desde[d])
                        + " \u2013 "
                        + MainActivity.reloj(reglas.cierra[d]));
    }

    void aplicarPerfil(int i) {
        reglas.aplicarPerfil(i);
        control.datos.guardarConfig(reglas);
    }

    private String detallePerfil(int i) {
        int[] k = Reglas.PERFILES[i];
        return t(
                R.string.perfil_d,
                dur(k[0] * Motor.MIN),
                dur(k[1] * Motor.MIN),
                MainActivity.reloj(k[2]),
                MainActivity.reloj(k[3]));
    }

    private void rapida(final Runnable atras) {
        act.foco.put("rapida", 1);
        LinearLayout v = base("rapida", t(R.string.rapida), t(R.string.d_rapida), atras);
        seccion(v, t(R.string.sb_perfiles));
        for (int i = 0; i < 3; i++) {
            final int k = i;
            fila(
                            v,
                            t(MainActivity.PERFILES[i]),
                            new AlPulsar() {
                                void pulsar() {
                                    aplicarPerfil(k);
                                    avisar(t(R.string.guardado));
                                    if (Permisos.activa(act)) {
                                        menu();
                                    } else {
                                        act.pantallaPermisos.permisos();
                                    }
                                }
                            })
                    .sub(detallePerfil(i));
        }
        seccion(v, t(R.string.sb_otras));
        fila(
                        v,
                        t(R.string.gu_repetir),
                        new AlPulsar() {
                            void pulsar() {
                                act.pantallaGuia.repetirGuia();
                            }
                        })
                .sub(t(R.string.gu_repetir_sub));
        fila(
                v,
                t(R.string.perfil_no),
                new AlPulsar() {
                    void pulsar() {
                        if (Permisos.activa(act)) {
                            menu();
                        } else {
                            act.pantallaPermisos.permisos();
                        }
                    }
                });
    }

    private void temas() {
        LinearLayout v = base("temas", t(R.string.tema), t(R.string.d_tema), act.alMenu);
        seccion(v, t(R.string.sb_colores));
        final int[] n = {R.string.tema_hora, R.string.tema_claro, R.string.tema_oscuro};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            fila(
                            v,
                            t(n[i]),
                            new AlPulsar() {
                                void pulsar() {
                                    control.datos.prefs.edit().putInt("tema", k).apply();
                                    temas();
                                }
                            })
                    .valor(control.tema() == i ? "\u2713" : "");
        }
        if (control.tema() == 0) {
            hora(v, R.string.claro_desde, "claroDesde", control.temaDesde());
            hora(v, R.string.oscuro_desde, "oscuroDesde", control.temaHasta());
        }
        seccion(v, t(R.string.color_tv));
        final int[] c = {
            R.string.color_azul, R.string.color_noche, R.string.color_rojo, R.string.color_marino
        };
        for (int i = 0; i < c.length; i++) {
            final int k = i;
            fila(
                            v,
                            t(c[i]),
                            new AlPulsar() {
                                void pulsar() {
                                    control.datos.prefs.edit().putInt("colorTv", k).apply();
                                    temas();
                                }
                            })
                    .figura(Ui.icono(act, i))
                    .valor(control.colorTv() == i ? "\u2713" : "");
        }
        seccion(v, t(R.string.sb_reposo));
        ajuste(
                v,
                t(R.string.reposo),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        int m = control.bloqueo.minutosReposo();
                        return m == 0 ? t(R.string.nunca) : dur(m * Motor.MIN);
                    }

                    @Override
                    public void mover(int k) {
                        control.datos
                                .prefs
                                .edit()
                                .putInt(
                                        "reposo",
                                        MainActivity.siguiente(
                                                Equipo.REPOSO, control.bloqueo.minutosReposo(), k))
                                .apply();
                    }
                });
        nota(v, t(R.string.reposo_nota), Ui.SUAVE);
    }

    private void hora(LinearLayout v, int nombre, final String k, final int inicial) {
        ajuste(
                v,
                t(nombre),
                new Ui.Ajuste() {
                    private int m = inicial;

                    @Override
                    public String texto() {
                        return MainActivity.reloj(m);
                    }

                    @Override
                    public void mover(int p) {
                        m = (m + 30 * p + 1440) % 1440;
                        control.datos.prefs.edit().putInt(k, m).apply();
                    }
                });
    }

    final Runnable alIdioma =
            new Runnable() {
                @Override
                public void run() {
                    idiomas();
                }
            };

    private void idiomas() {
        LinearLayout v = base("idiomas", t(R.string.idioma_hora), t(R.string.d_idioma), act.alMenu);
        fila(
                        v,
                        t(R.string.ho_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                act.pantallaHora.hora();
                            }
                        })
                .sub(control.hora.estado())
                .valor(control.horaTexto(control.ahora()));
        seccion(v, t(R.string.idioma));
        String e = Idioma.elegido(act);
        for (int i = 0; i < Idioma.CODIGOS.length; i++) {
            final String k = Idioma.CODIGOS[i];
            fila(
                            v,
                            i == 0 ? t(R.string.idioma_auto) : Idioma.NOMBRES[i],
                            new AlPulsar() {
                                void pulsar() {
                                    Idioma.elegir(act, k);
                                    Vigia.iniciar(act);
                                    idiomas();
                                }
                            })
                    .valor(k.equals(e) ? "\u2713" : "");
        }
    }
}
