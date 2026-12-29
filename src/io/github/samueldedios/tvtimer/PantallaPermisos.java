// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Permisos, inicio automático y asistente que los da por la depuración del propio TV. */
final class PantallaPermisos extends Pantalla {
    PantallaPermisos(MainActivity act) {
        super(act);
    }

    void permisos() {
        LinearLayout v =
                base("permisos", t(R.string.permisos_pin), t(R.string.d_permisos), act.alMenu);
        final boolean completa = Permisos.completa(act);
        final boolean on = autoListo();
        seccion(v, t(R.string.pe_permisos));
        fila(
                        v,
                        t(R.string.au_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                if (on) {
                                    apagarInicio();
                                } else {
                                    pedido = 0;
                                    activarInicio();
                                }
                            }
                        })
                .sub(
                        avisoAuto.length() > 0
                                ? avisoAuto
                                : t(Permisos.restringe(act) ? R.string.au_tcl : R.string.au_libre))
                .encendido(on, siNo(on));
        if (Edicion.DEPURACION) {
            fila(
                            v,
                            t(R.string.as_titulo),
                            new AlPulsar() {
                                void pulsar() {
                                    asistente();
                                }
                            })
                    .sub(t(R.string.as_menu_sub));
        }
        if (act.pantallaActualizar.puedeCompletar()) {
            fila(
                            v,
                            t(R.string.up_c_titulo),
                            new AlPulsar() {
                                void pulsar() {
                                    act.pantallaActualizar.completar();
                                }
                            })
                    .sub(t(R.string.up_c_corto));
        }
        boolean acc = BloqueoService.instancia != null;
        if (completa) {
            fila(
                            v,
                            t(R.string.p_acc),
                            new AlPulsar() {
                                void pulsar() {
                                    consentir();
                                }
                            })
                    .encendido(acc, siNo(acc));
        }
        permiso(
                v,
                t(completa ? R.string.p_sobre : R.string.p_sobre_ob),
                Permisos.superponer(act),
                "android.settings.action.MANAGE_OVERLAY_PERMISSION");
        permiso(
                v,
                t(completa ? R.string.p_uso : R.string.p_uso_ob),
                Permisos.uso(act),
                Settings.ACTION_USAGE_ACCESS_SETTINGS);
        if (!completa && Build.VERSION.SDK_INT >= 23) {
            permiso(
                    v,
                    t(R.string.p_bateria),
                    Permisos.sinAhorro(act),
                    "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS");
        }
        if (!completa && Permisos.sinSuperponer(act))
            nota(
                    v,
                    t(act.pantallaActualizar.puedeCompletar() ? R.string.p_go : R.string.p_go_no),
                    Ui.ALERTA);
        int ini = control.inicio();
        fila(
                        v,
                        t(R.string.p_inicio),
                        new AlPulsar() {
                            void pulsar() {
                                asistente();
                            }
                        })
                .encendido(
                        ini == 1 || ini == 3,
                        ini == 0
                                ? t(R.string.sin_comprobar)
                                : ini == 3 ? t(R.string.inicio_otra) : siNo(ini == 1));
        if (completa) {
            permiso(
                    v,
                    t(R.string.p_notif),
                    Permisos.avisos(act),
                    "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            final boolean admin = Permisos.admin(act);
            fila(
                            v,
                            t(R.string.p_admin),
                            new AlPulsar() {
                                void pulsar() {
                                    ComponentName c = new ComponentName(act, Admin.class);
                                    if (admin) {
                                        ((DevicePolicyManager)
                                                        act.getSystemService(
                                                                Context.DEVICE_POLICY_SERVICE))
                                                .removeActiveAdmin(c);
                                        avisar(t(R.string.listo));
                                        act.pantallaMenu.menu();
                                    } else {
                                        abrir(
                                                new Intent(
                                                                DevicePolicyManager
                                                                        .ACTION_ADD_DEVICE_ADMIN)
                                                        .putExtra(
                                                                DevicePolicyManager
                                                                        .EXTRA_DEVICE_ADMIN,
                                                                c));
                                    }
                                }
                            })
                    .encendido(admin, siNo(admin));
        }
        seccion(v, t(R.string.pe_codigo));
        fila(
                        v,
                        t(R.string.acceso),
                        new AlPulsar() {
                            void pulsar() {
                                acceso();
                            }
                        })
                .valor(
                        t(
                                new int[] {R.string.acc_pin, R.string.acc_mixto, R.string.acc_op}
                                        [control.acceso()]));
        fila(
                v,
                t(R.string.cambiar_pin),
                new AlPulsar() {
                    void pulsar() {
                        act.pedirPin(MainActivity.CREAR);
                    }
                });
        seccion(v, t(R.string.pe_encender));
        ajuste(
                v,
                t(R.string.al_encender),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return t(
                                new int[] {
                                            R.string.nunca,
                                            R.string.enc_reinicio,
                                            R.string.enc_siempre
                                        }
                                        [control.alEncender()]);
                    }

                    @Override
                    public void mover(int p) {
                        control.datos
                                .prefs
                                .edit()
                                .putInt(
                                        "alEncender",
                                        Math.max(0, Math.min(2, control.alEncender() + p)))
                                .apply();
                    }
                });
        final Ui.Fila[] in = new Ui.Fila[1];
        in[0] =
                fila(
                        v,
                        t(R.string.intro),
                        new AlPulsar() {
                            void pulsar() {
                                boolean si = !control.datos.prefs.getBoolean("intro", true);
                                control.datos.prefs.edit().putBoolean("intro", si).apply();
                                in[0].encendido(si, siNo(si));
                            }
                        });
        in[0].encendido(
                control.datos.prefs.getBoolean("intro", true),
                siNo(control.datos.prefs.getBoolean("intro", true)));
        seccion(v, t(R.string.pe_pausa));
        ponerSuspension(v);
    }

    /** Los nombres de los hijos o, sin ellos, si se pregunta quién va a ver. */
    String quienes() {
        return control.conIngreso() && control.conNombres()
                ? nombres()
                : siNo(control.conIngreso());
    }

    /** Cómo lograr que el TV deje iniciar la app. Lleva a Safety Guard en los TCL. */
    private void inicioSolo() {
        final Intent tcl = Permisos.guardiaTcl(act);
        LinearLayout v =
                base(
                        "inicio",
                        t(R.string.p_inicio),
                        t(R.string.inicio_1),
                        new Runnable() {
                            @Override
                            public void run() {
                                if (Edicion.DEPURACION) {
                                    asistente();
                                } else {
                                    permisos();
                                }
                            }
                        });
        nota(v, t(tcl != null ? R.string.inicio_tcl : R.string.inicio_otro), Ui.TEXTO);
        if (tcl != null) {
            fila(
                    v,
                    t(R.string.inicio_abrir),
                    new AlPulsar() {
                        void pulsar() {
                            abrir(tcl);
                        }
                    });
        }
        if (Edicion.DEPURACION) {
            fila(
                            v,
                            t(R.string.inicio_desa),
                            new AlPulsar() {
                                void pulsar() {
                                    abrir(
                                            new Intent(
                                                    Settings
                                                            .ACTION_APPLICATION_DEVELOPMENT_SETTINGS));
                                }
                            })
                    .sub(t(R.string.inicio_desa_sub));
        }
        nota(v, t(R.string.inicio_prueba) + "\n\n" + t(R.string.inicio_alt), Ui.SUAVE);
        TextView d = nota(v, control.diagnostico.texto(), Ui.SUAVE);
        d.setTextSize(14);
        d.setTypeface(Typeface.MONOSPACE);
    }

    /** Permiso de Android que se acaba de pedir para el inicio automático; 0 si ninguno. */
    int pedido;

    private String avisoAuto = "";

    /**
     * En un TCL no basta con los permisos de Android: hace falta el suyo, o que ya haya iniciado
     * solo.
     */
    boolean autoListo() {
        return (!Permisos.restringe(act)
                        || control.datos.prefs.getBoolean("inicioDado", false)
                        || control.inicio() == 1)
                && Permisos.autoInicio(act)
                && Permisos.superponer(act)
                && Permisos.uso(act)
                && control.alEncender() > 0;
    }

    /**
     * Para equipos sin restricciones: abre, uno por uno, los permisos de Android que falten. No usa
     * adb.
     */
    void activarInicio() {
        SharedPreferences.Editor e = control.datos.prefs.edit().putBoolean("autoInicio", true);
        if (control.alEncender() == 0) e.putInt("alEncender", 1);
        e.apply();
        int falta =
                !Permisos.superponer(act)
                        ? 1
                        : !Permisos.uso(act) ? 2 : !Permisos.sinAhorro(act) ? 3 : 0;
        // El tercero solo se recomienda: se pide una vez.
        if (falta == 3 && pedido == 3) falta = 0;
        if (falta == 2 && faltaAceptar()) {
            aceptarUso(
                    new Runnable() {
                        @Override
                        public void run() {
                            activarInicio();
                        }
                    });
            return;
        }
        if (falta > 0 && falta != pedido) {
            pedido = falta;
            avisar(
                    t(
                            R.string.au_activa,
                            t(
                                    falta == 1
                                            ? R.string.as_sobre
                                            : falta == 2 ? R.string.as_uso : R.string.as_fondo)));
            abrir(
                    new Intent(
                                    falta == 1
                                            ? "android.settings.action.MANAGE_OVERLAY_PERMISSION"
                                            : falta == 2
                                                    ? Settings.ACTION_USAGE_ACCESS_SETTINGS
                                                    : "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS")
                            .setData(
                                    falta == 1
                                            ? Uri.parse("package:" + act.getPackageName())
                                            : null));
            return;
        }
        pedido = 0;
        if (falta > 0) {
            avisoAuto = t(R.string.au_falta);
        } else {
            Vigia.iniciar(act);
            control.datos.prefs.edit().putInt("probando", control.numero()).apply();
            avisoAuto = t(Permisos.restringe(act) ? R.string.au_listo_tcl : R.string.au_listo);
        }
        act.trasPermiso();
    }

    private void apagarInicio() {
        control.datos.prefs.edit().putBoolean("autoInicio", false).remove("probando").apply();
        avisoAuto = t(R.string.au_apagado);
        permisos();
    }

    private void permiso(LinearLayout v, String s, boolean ok, final String accion) {
        fila(
                        v,
                        s,
                        new AlPulsar() {
                            void pulsar() {
                                if (accion.equals(Settings.ACTION_USAGE_ACCESS_SETTINGS)) {
                                    abrirUso();
                                    return;
                                }
                                abrir(
                                        new Intent(accion)
                                                .setData(
                                                        accion.endsWith("OVERLAY_PERMISSION")
                                                                ? Uri.parse(
                                                                        "package:"
                                                                                + act
                                                                                        .getPackageName())
                                                                : null));
                            }
                        })
                .encendido(ok, siNo(ok));
    }

    /**
     * Aviso previo que pide Google Play a las apps que usan Accesibilidad sin ser ayudas técnicas.
     */
    boolean faltaAceptar() {
        return !control.datos.prefs.getBoolean("aceptaUso", false) && !Permisos.uso(act);
    }

    /** Qué se mide y dónde queda, justo antes de pedir "Acceso a uso". */
    void aceptarUso(final Runnable luego) {
        act.foco.put("aceptarUso", 1);
        LinearLayout v =
                base(
                        "aceptarUso",
                        t(R.string.us_t),
                        t(R.string.us_1),
                        new Runnable() {
                            @Override
                            public void run() {
                                act.trasPermiso();
                            }
                        });
        nota(v, t(R.string.us_2), Ui.TEXTO);
        nota(v, t(R.string.us_3), Ui.SUAVE);
        fila(
                v,
                t(R.string.us_si),
                new AlPulsar() {
                    void pulsar() {
                        control.datos.prefs.edit().putBoolean("aceptaUso", true).apply();
                        luego.run();
                    }
                });
        fila(
                v,
                t(R.string.acc_no),
                new AlPulsar() {
                    void pulsar() {
                        pedido = 0;
                        act.trasPermiso();
                    }
                });
    }

    /** Abre "Acceso a uso"; la primera vez, después de explicar para qué. */
    void abrirUso() {
        Runnable r =
                new Runnable() {
                    @Override
                    public void run() {
                        abrir(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS));
                    }
                };
        if (faltaAceptar()) {
            aceptarUso(r);
        } else {
            r.run();
        }
    }

    void consentir() {
        act.foco.put("consentir", 1);
        LinearLayout v =
                base(
                        "consentir",
                        t(R.string.acc_t),
                        t(R.string.acc_1),
                        new Runnable() {
                            @Override
                            public void run() {
                                act.trasPermiso();
                            }
                        });
        nota(v, t(R.string.acc_2), Ui.TEXTO);
        nota(v, t(R.string.acc_3), Ui.SUAVE);
        fila(
                v,
                t(R.string.acc_si),
                new AlPulsar() {
                    void pulsar() {
                        abrir(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
                    }
                });
        fila(
                v,
                t(R.string.acc_no),
                new AlPulsar() {
                    void pulsar() {
                        act.trasPermiso();
                    }
                });
    }

    // ---- Asistente de permisos ----

    /** Depuración, conexión, sobre otras apps, uso, segundo plano e inicio. */
    private final int[] pasos = {-1, -1, -1, -1, -1, -1};

    private static final int[] PASOS = {
        R.string.as_depura,
        R.string.as_conecta,
        R.string.as_sobre,
        R.string.as_uso,
        R.string.as_fondo,
        R.string.p_inicio
    };
    private final TextView[] marcas = new TextView[6];
    private TextView resultado;
    private String mensaje = "";

    /** Lo mismo que mensaje, en una frase y sin detalles: es para la primera configuración. */
    String corto = "";

    /** La primera configuración muestra el avance en su propio paso. */
    private void contarEnGuia(String s) {
        corto = s;
        if (act.clave.equals("guia2")) act.pantallaGuia.guia(2);
    }

    boolean dando, seguir, confirma;

    boolean depura(String k) {
        return Edicion.DEPURACION && Settings.Global.getInt(act.getContentResolver(), k, 0) == 1;
    }

    /**
     * Un botón da los permisos por la depuración de este mismo TV y vuelve a leer cada uno para
     * comprobarlo.
     */
    static final int[] SUSPENSIONES = {15, 30, 60, 90, 120, 180, 240, 300, 360, 480, 720};

    private String nombres() {
        List<String> l = new ArrayList<String>();
        for (Ingreso.Hijo h : control.hijos()) l.add(h.nombre);
        return TextUtils.join(", ", l);
    }

    /** Suspender o reanudar ahora, y cuánto dura; el mismo tiempo que usa el botón del bloqueo. */
    private void ponerSuspension(LinearLayout v) {
        final boolean si = reglas.suspendida(control.ahora());
        fila(
                        v,
                        t(R.string.su_titulo),
                        new AlPulsar() {
                            void pulsar() {
                                if (!si && !lista()) return;
                                control.suspender(!si);
                                permisos();
                            }
                        })
                .sub(
                        si
                                ? t(R.string.su_hasta, control.horaTexto(reglas.suspendido))
                                : t(R.string.su_sub))
                .encendido(si, siNo(si));
        ajuste(
                v,
                t(R.string.su_dura),
                new Ui.Ajuste() {
                    @Override
                    public String texto() {
                        return Equipo.breve(control.suspension());
                    }

                    @Override
                    public void mover(int p) {
                        int i = 0;
                        while (i < SUSPENSIONES.length - 1
                                && SUSPENSIONES[i] < control.suspension()) {
                            i++;
                        }
                        i = Math.max(0, Math.min(SUSPENSIONES.length - 1, i + p));
                        control.ponerSuspension(SUSPENSIONES[i]);
                    }
                });
    }

    /** Resumen de los permisos: si cambia, hay que redibujar. También queda en el registro. */
    String firma() {
        return "sobre="
                + (Permisos.superponer(act) ? 1 : 0)
                + " uso="
                + (Permisos.uso(act) ? 1 : 0)
                + " fondo="
                + (Permisos.sinAhorro(act) ? 1 : 0)
                + " inicio="
                + (autoListo() ? 1 : 0)
                + (Permisos.completa(act)
                        ? " accesibilidad="
                                + (BloqueoService.instancia != null ? 1 : 0)
                                + " avisos="
                                + (Permisos.avisos(act) ? 1 : 0)
                        : "");
    }

    void refrescar() {
        if (act.clave.equals("permisos")) {
            permisos();
        } else if (act.clave.equals("asistente") && !dando) {
            leerPasos();
            pintarPasos();
        }
    }

    void asistente() {
        if (!Edicion.DEPURACION) {
            inicioSolo();
            return;
        }
        LinearLayout v =
                base(
                        "asistente",
                        t(R.string.as_titulo),
                        t(R.string.as_d),
                        new Runnable() {
                            @Override
                            public void run() {
                                act.trasPermiso();
                            }
                        });
        for (int i = 0; i < 6; i++) {
            marcas[i] = Ui.texto(act, "", 16, Ui.TEXTO, false);
            marcas[i].setPadding(0, dp(i == 0 ? 18 : 5), 0, dp(5));
            act.lado.addView(marcas[i]);
        }
        confirma = false;
        if (!dando) leerPasos();
        fila(
                        v,
                        t(R.string.as_dar),
                        new AlPulsar() {
                            void pulsar() {
                                empezar();
                            }
                        })
                .sub(t(R.string.as_dar_sub));
        resultado = nota(v, "", Ui.ACENTO);
        fila(
                        v,
                        t(R.string.as_comprobar),
                        new AlPulsar() {
                            void pulsar() {
                                if (depura(Settings.Global.ADB_ENABLED)) {
                                    trabajar(false);
                                } else {
                                    mensaje = t(R.string.as_sin_dep);
                                    leerPasos();
                                    pintarPasos();
                                }
                            }
                        })
                .sub(t(R.string.as_comprobar_sub));
        final Ui.Fila[] re = new Ui.Fila[1];
        re[0] =
                fila(
                        v,
                        t(R.string.as_reiniciar),
                        new AlPulsar() {
                            void pulsar() {
                                if (dando) return;
                                if (!depura(Settings.Global.ADB_ENABLED)) {
                                    mensaje = t(R.string.as_desenchufa);
                                    pintarPasos();
                                    return;
                                }
                                if (!confirma) {
                                    confirma = true;
                                    re[0].sub(t(R.string.as_confirma));
                                    return;
                                }
                                orden(true);
                            }
                        });
        re[0].sub(t(R.string.as_reiniciar_sub));
        if (depura(Settings.Global.ADB_ENABLED)) {
            fila(
                            v,
                            t(R.string.as_apagar),
                            new AlPulsar() {
                                void pulsar() {
                                    orden(false);
                                }
                            })
                    .sub(t(R.string.as_apagar_sub));
        }
        fila(
                v,
                t(R.string.as_ayuda),
                new AlPulsar() {
                    void pulsar() {
                        inicioSolo();
                    }
                });
        if (control.alEncender() == 0) nota(v, t(R.string.as_nunca), Ui.ALERTA);
        pintarPasos();
    }

    /** Lo que se puede saber sin conectarse. */
    private void leerPasos() {
        pasos[0] = depura(Settings.Global.ADB_ENABLED) ? Ayudante.SI : Ayudante.NO;
        pasos[2] = Permisos.superponer(act) ? Ayudante.SI : Ayudante.NO;
        pasos[3] = Permisos.uso(act) ? Ayudante.SI : Ayudante.NO;
        pasos[4] = Permisos.sinAhorro(act) ? Ayudante.SI : Ayudante.NO;
    }

    private void pintarPasos() {
        if (!act.clave.equals("asistente") || resultado == null) return;
        for (int i = 0; i < 6; i++) {
            int p = pasos[i];
            marcas[i].setText(
                    (p == Ayudante.SI || p == Ayudante.NO_HACE_FALTA
                                    ? "\u2713"
                                    : p == Ayudante.NO
                                            ? "\u2717"
                                            : p == Ayudante.EN_CURSO ? "\u2026" : "\u2013")
                            + "   "
                            + t(PASOS[i])
                            + (p == Ayudante.NO_HACE_FALTA ? ": " + t(R.string.as_no_aplica) : ""));
            marcas[i].setTextColor(
                    p == Ayudante.NO
                            ? Ui.ALERTA
                            : p == Ayudante.PENDIENTE
                                    ? Ui.SUAVE
                                    : p == Ayudante.EN_CURSO ? Ui.ACENTO : Ui.TEXTO);
        }
        resultado.setText(mensaje);
        resultado.setVisibility(mensaje.length() == 0 ? View.GONE : View.VISIBLE);
    }

    /** Si falta la depuración, lleva a activarla; al volver, continúa solo. */
    void empezar() {
        if (dando) return;
        if (depura(Settings.Global.ADB_ENABLED)) {
            trabajar(true);
            return;
        }
        seguir = true;
        abrirDepuracion();
        pintarPasos();
    }

    /** Lleva a activar la Depuración USB, o antes las opciones de desarrollador. */
    void abrirDepuracion() {
        boolean des = depura(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED);
        mensaje = t(des ? R.string.as_ve_dep : R.string.as_ve_desa);
        contarEnGuia(mensaje);
        avisar(mensaje);
        abrir(
                new Intent(
                        des
                                ? Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS
                                : Settings.ACTION_DEVICE_INFO_SETTINGS));
    }

    private void paso(final int i, final int estado) {
        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        pasos[i] = estado;
                        pintarPasos();
                    }
                });
    }

    void trabajar(final boolean dar) {
        if (dando) return;
        dando = true;
        seguir = false;
        leerPasos();
        pasos[1] = Ayudante.EN_CURSO;
        pasos[5] = Ayudante.PENDIENTE;
        mensaje = t(R.string.adb_espera);
        contarEnGuia(mensaje);
        pintarPasos();
        new Thread() {
            @Override
            public void run() {
                String s, c;
                Adb a = null;
                try {
                    a = control.adb();
                    a.conectar(5555, 60000);
                    paso(1, Ayudante.SI);
                    paso(5, Ayudante.EN_CURSO);
                    String p = act.getPackageName(), antes = a.orden("appops get " + p);
                    int habia = Ayudante.inicio(a, p);
                    if (dar) {
                        // Solo si se activó la vista en vivo: nadie da este permiso sin pedirlo.
                        if (!control.mando.vivo().equals("no")) Ayudante.verPantalla(a, p);
                        Ayudante.dar(a, p);
                        SystemClock.sleep(700);
                    }
                    int hay = Ayudante.inicio(a, p);
                    String ahora = a.orden("appops get " + p);
                    paso(5, hay);
                    boolean perdido =
                            habia == Ayudante.NO
                                    && control.datos.prefs.getBoolean("inicioDado", false);
                    if (dar && hay == Ayudante.SI) {
                        control.datos.prefs.edit().putBoolean("inicioDado", true).apply();
                    }
                    boolean todo =
                            hay != Ayudante.NO
                                    && Permisos.superponer(act)
                                    && Permisos.uso(act)
                                    && Permisos.sinAhorro(act);
                    c = t(todo ? R.string.gu_dados : R.string.gu_incompletos);
                    String log =
                            a.orden(
                                    "logcat -d -t 4000 | grep TclAppBoot | grep tvtimer | tail -n"
                                            + " 1");
                    s =
                            t(
                                            perdido
                                                    ? (dar
                                                            ? R.string.adb_quitado
                                                            : R.string.as_perdido)
                                                    : todo
                                                            ? R.string.as_ok
                                                            : R.string.as_incompleto)
                                    + (hay == Ayudante.NO_HACE_FALTA
                                            ? ""
                                            : "\n"
                                                    + t(
                                                            R.string.adb_cambio,
                                                            Equipo.permisosInicio(antes),
                                                            Equipo.permisosInicio(ahora)))
                                    + (log.length() == 0
                                            ? ""
                                            : "\n" + log.substring(0, Math.min(260, log.length())));
                } catch (Adb.SinPermiso e) {
                    s = c = t(R.string.adb_negado);
                    paso(1, Ayudante.NO);
                } catch (Exception e) {
                    Log.w("TVTimer", "adb", e);
                    s = t(R.string.as_puerto) + "\n(" + e.getMessage() + ")";
                    c = t(R.string.gu_sin_adb);
                    paso(1, Ayudante.NO);
                } finally {
                    if (a != null) a.cerrar();
                }
                terminar(s, c);
            }
        }.start();
    }

    private void terminar(final String s, final String c) {
        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        dando = false;
                        mensaje = s;
                        leerPasos();
                        if (pasos[5] == Ayudante.EN_CURSO) pasos[5] = Ayudante.PENDIENTE;
                        contarEnGuia(c);
                        pintarPasos();
                    }
                });
    }

    /** Reinicia el TV para comprobar el inicio de verdad, o apaga la depuración al terminar. */
    private void orden(final boolean reinicio) {
        if (dando) return;
        dando = true;
        mensaje = t(reinicio ? R.string.as_reiniciando : R.string.adb_espera);
        pintarPasos();
        new Thread() {
            @Override
            public void run() {
                String s;
                Adb a = null;
                try {
                    a = control.adb();
                    a.conectar(5555, 60000);
                    if (reinicio) {
                        control.datos.prefs.edit().putInt("probando", control.numero()).commit();
                        a.orden("svc power reboot || reboot");
                        SystemClock.sleep(12000);
                        s = t(R.string.as_desenchufa);
                    } else {
                        try {
                            a.orden("settings put global adb_enabled 0");
                        } catch (IOException e) {
                            /* al apagarse, corta la conexión */
                        }
                        SystemClock.sleep(500);
                        s =
                                t(
                                        depura(Settings.Global.ADB_ENABLED)
                                                ? R.string.as_no_apago
                                                : R.string.as_apagada);
                    }
                } catch (Exception e) {
                    Log.w("TVTimer", "adb", e);
                    s = t(reinicio ? R.string.as_desenchufa : R.string.as_no_apago);
                } finally {
                    if (a != null) a.cerrar();
                }
                terminar(s, "");
                if (!reinicio) {
                    act.runOnUiThread(
                            new Runnable() {
                                @Override
                                public void run() {
                                    if (act.clave.equals("asistente")) asistente();
                                }
                            });
                }
            }
        }.start();
    }

    /** Tras el reinicio de prueba, lo primero que se ve es el resultado. */
    boolean verPrueba() {
        int de = control.datos.prefs.getInt("probando", -1), ini = control.inicio();
        avisoAuto = "";
        if (de < 0 || de == control.numero() || ini == 0) return false;
        control.datos.prefs.edit().remove("probando").apply();
        mensaje =
                t(
                        ini == 1
                                ? R.string.as_prueba_si
                                : ini == 3 ? R.string.as_prueba_otra : R.string.as_prueba_no);
        pasos[5] = ini == 1 ? Ayudante.SI : Ayudante.NO;
        asistente();
        return true;
    }

    /** PIN u operación, y dificultad de la operación con un ejemplo. */
    void acceso() {
        LinearLayout v =
                base(
                        "acceso",
                        t(R.string.acceso),
                        t(R.string.d_acceso),
                        new Runnable() {
                            @Override
                            public void run() {
                                permisos();
                            }
                        });
        final int[] n = {R.string.acc_pin, R.string.acc_mixto, R.string.acc_op},
                d = {R.string.acc_pin_d, R.string.acc_mixto_d, R.string.acc_op_d};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            fila(
                            v,
                            t(n[i]),
                            new AlPulsar() {
                                void pulsar() {
                                    control.datos.prefs.edit().putInt("acceso", k).apply();
                                    acceso();
                                }
                            })
                    .sub(t(d[i]))
                    .valor(control.acceso() == i ? "\u2713" : "");
        }
        if (control.acceso() == 0) return;
        seccion(v, t(R.string.dificultad));
        Random z = new Random();
        for (int i = 1; i >= 0; i--) {
            final int k = i;
            fila(
                            v,
                            t(i == 1 ? R.string.dif_1 : R.string.dif_0),
                            new AlPulsar() {
                                void pulsar() {
                                    control.datos.prefs.edit().putInt("nivelReto", k).apply();
                                    acceso();
                                }
                            })
                    .sub(Reto.nuevo(z, i).texto)
                    .valor(control.nivelReto() == i ? "\u2713" : "");
        }
        nota(v, t(R.string.nota_op), Ui.SUAVE);
    }
}
