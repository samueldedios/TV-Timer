// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.util.Log;
import android.view.Gravity;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;

/**
 * Los ajustes, siempre detrás del PIN. Guarda lo común a todas las pantallas; cada grupo se dibuja
 * en una clase que extiende {@link Pantalla}.
 */
public class MainActivity extends Activity {
    static final int ENTRAR = 0, CREAR = 1, CONFIRMAR = 2, DENTRO = 3;
    static final int[] SESION = {1, 5, 10, 15, 20, 30, 45, 60, 90, 120, 180};
    static final int[] DESCANSO = {1, 15, 30, 60, 90, 120, 180, 240, 360, 480};
    static final int[] UNA_MAS = {5, 10, 15, 30, 45, 60, 90, 120};

    Control control;

    /** Cada grupo de pantallas está en su propia clase. */
    PantallaMenu pantallaMenu;

    PantallaIngreso pantallaIngreso;

    PantallaTiempos pantallaTiempos;

    PantallaPermisos pantallaPermisos;
    PantallaGuia pantallaGuia;
    PantallaAcerca pantallaAcerca;
    PantallaActualizar pantallaActualizar;
    PantallaServidor pantallaServidor;
    PantallaWeb pantallaWeb;
    PantallaPanel pantallaPanel;
    Reglas reglas;
    int modo;
    private String nuevo;
    private PinVista pin;
    TextView titulo;
    Runnable volver;
    LinearLayout lado;

    /** Último renglón enfocado de cada pantalla, para volver al mismo lugar. */
    final HashMap<String, Integer> foco = new HashMap<String, Integer>();

    String clave = "";
    int cuenta;
    private long fuera;

    @Override
    protected void attachBaseContext(Context c) {
        super.attachBaseContext(c);
        applyOverrideConfiguration(Ui.medida(c));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent e) {
        if (modo != DENTRO && pin != null) pin.puntero();
        return super.dispatchTouchEvent(e);
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent e) {
        if (modo != DENTRO && pin != null && e.isFromSource(InputDevice.SOURCE_CLASS_POINTER)) {
            pin.puntero();
        }
        return super.dispatchGenericMotionEvent(e);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        control = Control.de(this);
        reglas = control.reglas;
        pantallaMenu = new PantallaMenu(this);
        pantallaIngreso = new PantallaIngreso(this);
        pantallaServidor = new PantallaServidor(this);
        pantallaWeb = new PantallaWeb(this);
        pantallaPanel = new PantallaPanel(this);
        pantallaTiempos = new PantallaTiempos(this);
        pantallaPermisos = new PantallaPermisos(this);
        pantallaGuia = new PantallaGuia(this);
        pantallaAcerca = new PantallaAcerca(this);
        pantallaActualizar = new PantallaActualizar(this);
        actual = this;
        control.diagnostico.hito("mano");
        Vigia.iniciar(this);
    }

    /** Estado que mira el bloqueo cuando los ajustes se abrieron desde su engranaje. */
    static boolean visible, dentro;

    static long toque;
    private static MainActivity actual;

    /** Los ajustes, si están a la vista y reciben las teclas. */
    static MainActivity conFoco() {
        return visible && actual != null && actual.hasWindowFocus() ? actual : null;
    }

    /** Se está escribiendo o creando un PIN: lo que se ve no debe salir por la red. */
    static boolean escribePin() {
        return visible && actual != null && actual.conPin();
    }

    boolean conPin() {
        return modo != DENTRO;
    }

    static boolean enAndroid() {
        return actual != null && actual.fuera > 0;
    }

    static void cerrar() {
        if (actual != null) actual.finish();
    }

    @Override
    public void onUserInteraction() {
        super.onUserInteraction();
        toque = SystemClock.elapsedRealtime();
    }

    @Override
    protected void onNewIntent(final Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        // Desde el engranaje del bloqueo se pide el PIN siempre, aunque los ajustes ya estuvieran
        // abiertos debajo.
        if (i.getBooleanExtra("pin", false) && control.datos.hayPin()) {
            fuera = 0;
            trasPin = null;
            pedirPin(ENTRAR);
            visible = true;
            toque = SystemClock.elapsedRealtime();
            // onStart puede llegar después y también lo mira.
            getWindow()
                    .getDecorView()
                    .postDelayed(
                            new Runnable() {
                                @Override
                                public void run() {
                                    i.removeExtra("pin");
                                }
                            },
                            2000);
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        actual = this;
        visible = true;
        toque = SystemClock.elapsedRealtime();
        // Al volver de los ajustes de Android que abrió la propia app no se pide otra vez el PIN.
        boolean vuelve =
                modo == DENTRO && fuera > 0 && SystemClock.elapsedRealtime() - fuera < 180000;
        fuera = 0;
        tapada = false;
        getWindow().getDecorView().removeCallbacks(mirarPermisos);
        getWindow().getDecorView().post(mirarPermisos);
        if (vuelve || (modo == DENTRO && clave.equals("asistente") && pantallaPermisos.dando)) {
            alVolver();
        } else if (control.datos.hayPin()) {
            // Desde el inicio del TV salen los círculos; el PIN es para el engranaje.
            if (conDestino() || !control.llamarIngreso()) {
                pedirPin(ENTRAR);
                // Vale una vez: Android repite el mismo pedido al volver a abrir la app.
                getIntent().removeExtra("pin");
            } else {
                esperarIngreso();
            }
        } else {
            pantallaGuia.bienvenida();
        }
    }

    /** La abrieron para algo de los ajustes, y no desde el inicio del TV. */
    private boolean conDestino() {
        Intent i = getIntent();
        return i.getBooleanExtra("pin", false) || i.hasExtra("servidor") || i.hasExtra("panel");
    }

    /** Un fondo liso hasta que aparezcan los círculos encima, y se cierra. */
    private void esperarIngreso() {
        modo = ENTRAR;
        dentro = false;
        pin = null;
        final View fondo = new View(this);
        fondo.setBackgroundColor(Ui.FONDO);
        setContentView(fondo);
        final long desde = SystemClock.elapsedRealtime();
        fondo.postDelayed(
                new Runnable() {
                    @Override
                    public void run() {
                        // Entretanto tocaron el engranaje: ya se ve el PIN.
                        if (pin != null || modo != ENTRAR) return;
                        if (control.cubierto()) {
                            finish();
                            overridePendingTransition(0, 0);
                        } else if (SystemClock.elapsedRealtime() - desde > 4000) {
                            // Los círculos no pudieron salir: que un adulto pueda entrar igual.
                            Registro.problema("ingreso: no salieron los círculos");
                            control.volverAlTv();
                            pedirPin(ENTRAR);
                        } else {
                            fondo.postDelayed(this, 100);
                        }
                    }
                },
                300);
    }

    /** Se cerró la pantalla de Android que abrió la app: se muestra cómo quedó. */
    private void alVolver() {
        if (clave.equals("asistente")) {
            pantallaPermisos.asistente();
            seguirPermisos();
        } else if (clave.equals("guia2") && pantallaPermisos.seguir) {
            pantallaGuia.guia(2);
            seguirPermisos();
        } else if (pantallaPermisos.pedido > 0) {
            pantallaPermisos.activarInicio();
        } else if (clave.equals("web")) {
            pantallaWeb.web();
        } else {
            trasPermiso();
        }
    }

    /** Ya se activó la depuración que faltaba: continúa donde quedó. */
    private void seguirPermisos() {
        if (pantallaPermisos.seguir && pantallaPermisos.depura(Settings.Global.ADB_ENABLED)) {
            pantallaPermisos.trabajar(true);
        }
    }

    /**
     * Un permiso puede darse por adb, desde la PC o en un panel que no tapa esta pantalla. Se mira
     * cada segundo para que las marcas digan siempre lo que hay.
     */
    private final Runnable mirarPermisos =
            new Runnable() {
                @Override
                public void run() {
                    if (!visible) return;
                    String n = pantallaPermisos.firma();
                    if (!n.equals(firmaPermisos)) {
                        Registro.nota("permisos: " + n);
                        boolean primera = firmaPermisos.length() == 0;
                        firmaPermisos = n;
                        if (primera) {
                            // Lo que se ve acaba de dibujarse con estos datos.
                        } else if (modo == DENTRO && clave.equals("guia2")) {
                            pantallaGuia.guia(2);
                        } else if (modo == DENTRO && clave.equals("guia4")) {
                            pantallaGuia.guia(4);
                        } else if (modo == DENTRO) {
                            pantallaPermisos.refrescar();
                        }
                    }
                    getWindow().getDecorView().postDelayed(this, 1000);
                }
            };

    private String firmaPermisos = "";

    /** Los ajustes que abrió la app quedaron delante, sin que esta pantalla se detenga. */
    private boolean tapada;

    @Override
    protected void onPause() {
        super.onPause();
        tapada = fuera > 0;
    }

    @Override
    protected void onResume() {
        super.onResume();
        // En Google TV los ajustes se abren como un panel al costado: esta pantalla no llega a
        // detenerse y onStart no se repite.
        if (tapada && modo == DENTRO) {
            fuera = 0;
            alVolver();
        }
        tapada = false;
        if (modo == DENTRO && clave.equals("web")) pantallaWeb.alVolver();
        if (modo == DENTRO) pantallaActualizar.alVolver();
    }

    @Override
    protected void onStop() {
        if (actual == this) visible = false;
        trasPin = null;
        pantallaAcerca.dejarDeCompartir();
        pantallaWeb.dejarDeVincular();
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (pantallaActualizar != null) pantallaActualizar.soltar();
        if (actual == this) {
            actual = null;
            dentro = false;
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (modo == DENTRO && volver != null) {
            volver.run();
        } else if (!seguirTrasPin(false)) {
            super.onBackPressed();
        }
    }

    // ---- PIN ----

    /** Lo que espera a que se ingrese el PIN otra vez, ya dentro de los ajustes. */
    private Runnable trasPin;

    /** Pide el PIN antes de algo delicado. Atrás vuelve a la pantalla anterior. */
    void conPin(Runnable r) {
        trasPin = r;
        pedirPin(ENTRAR);
    }

    private boolean seguirTrasPin(boolean correcto) {
        Runnable r = trasPin;
        trasPin = null;
        if (r == null) return false;
        modo = DENTRO;
        dentro = true;
        if (correcto) {
            r.run();
        } else {
            pantallaPanel.panel();
        }
        return true;
    }

    void pedirPin(int m) {
        modo = m;
        dentro = false;
        final int op = m == ENTRAR ? control.reto(true) : -1;
        final int ingresa = op < 0 ? R.string.pin_ingresa : R.string.op_ingresa;
        LinearLayout v =
                base(
                        "pin",
                        t(
                                m == ENTRAR
                                        ? ingresa
                                        : m == CREAR ? R.string.pin_crea : R.string.pin_repite),
                        t(op < 0 ? R.string.d_pin : R.string.d_op),
                        null);
        v.setGravity(Gravity.CENTER);
        LinearLayout cuando = new LinearLayout(this);
        cuando.setGravity(Gravity.CENTER_VERTICAL);
        final TextView hora = Ui.texto(this, "", 40, Ui.TEXTO, false),
                fecha = Ui.texto(this, "", 19, Ui.SUAVE, false);
        for (TextView x : new TextView[] {hora, fecha}) {
            x.setTypeface(Ui.redonda(this));
            x.setPadding(dp(8), 0, dp(8), 0);
            cuando.addView(x);
        }
        v.addView(cuando, new LinearLayout.LayoutParams(-2, -2));
        v.addView(
                new Ui.Escena(this, R.raw.candado),
                new LinearLayout.LayoutParams(dp(270), dp(155)));
        pin =
                new PinVista(
                        this,
                        op,
                        new PinVista.Teclado() {
                            @Override
                            public void tecla(int k) {
                                dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, k));
                            }
                        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(12);
        v.addView(pin, p);
        final TextView ayuda =
                nota(v, t(op < 0 ? R.string.ayuda_pin : R.string.ayuda_op), Ui.SUAVE);
        ayuda.setGravity(Gravity.CENTER);
        if (m == ENTRAR) {
            datosLado();
            entrarPorWeb();
            masUsadas(v);
        }
        // La hora y la espera por intentos fallidos avanzan solas mientras se vea esta pantalla.
        final TextView esta = titulo;
        final PinVista mia = pin;
        new Runnable() {
            private boolean esperaba;

            @Override
            public void run() {
                if (titulo != esta || isFinishing()) return;
                long a = control.ahora();
                hora.setText(control.horaTexto(a));
                fecha.setText(control.fechaTexto(a));
                if (modo == ENTRAR) {
                    int falta = control.intentos.espera(SystemClock.elapsedRealtime());
                    if (falta > 0) {
                        esta.setText(
                                t(
                                        op < 0 ? R.string.pin_espera : R.string.op_espera,
                                        Equipo.corto(falta * 1000L)));
                    } else if (esperaba) {
                        esta.setText(t(ingresa));
                    }
                    esperaba = falta > 0;
                    ayuda.setText(
                            t(op < 0 ? R.string.ayuda_pin : R.string.ayuda_op)
                                    + (control.intentos.fallos > 0 && falta == 0
                                            ? "\n"
                                                    + t(
                                                            R.string.intentos_quedan,
                                                            control.intentos.quedan())
                                            : ""));
                }
                mia.postDelayed(this, 1000);
            }
        }.run();
    }

    /** Resumen del día en el panel izquierdo: estado, TV, YouTube y hora de dormir. */
    void datosLado() {
        boolean ok = Permisos.activa(this), suspendida = ok && reglas.suspendida(control.ahora());
        TextView e =
                Ui.texto(
                        this,
                        suspendida
                                ? t(R.string.su_estado, control.horaTexto(reglas.suspendido))
                                : t(ok ? R.string.activa : R.string.inactiva),
                        15,
                        Ui.TINTA,
                        true);
        e.setBackground(Ui.caja(this, suspendida ? Ui.LUZ : ok ? Ui.BIEN : Ui.FALLA, 14));
        e.setPadding(dp(14), dp(5), dp(14), dp(5));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(16);
        lado.addView(e, p);
        long a = control.ahora();
        int lim = reglas.tv[reglas.hoy(a)], noche = reglas.duermeHoy(a);
        long tope = lim * Motor.MIN + reglas.bonoTv;
        medidor(
                t(R.string.usado_hoy)
                        + (lim < 0
                                ? ""
                                : " \u00b7 "
                                        + t(
                                                R.string.r_quedan,
                                                dur(Math.max(0, tope - reglas.usadoTv)))),
                dur(reglas.usadoTv),
                lim < 0 ? -1 : tope <= 0 ? 1 : reglas.usadoTv / (float) tope);
        if (reglas.ciclo && reglas.motor.restante > 0) {
            medidor(t(R.string.descanso), t(R.string.r_quedan, dur(reglas.motor.restante)), 1);
        } else if (reglas.ciclo) {
            medidor(
                    t(R.string.sesion_yt),
                    t(
                            R.string.r_quedan,
                            dur(Math.max(0, reglas.motor.limite - reglas.motor.usado))),
                    reglas.motor.usado / (float) reglas.motor.limite);
        }
        if (noche >= 0) medidor(t(R.string.hora_dormir), reloj(noche), -1);
    }

    /**
     * Al pie, cómo abrir el control web desde el celular: el código QR, el nombre fijo y la IP. Es
     * solo la dirección: esta pantalla la ven los niños, así que no lleva el código que cambia la
     * contraseña.
     */
    private void entrarPorWeb() {
        String ip = control.mando.abierto() ? Compartir.ip() : null;
        if (ip == null) return;
        String u = ip + ":" + Web.PUERTO;
        LinearLayout hueco = new LinearLayout(this),
                f = new LinearLayout(this),
                c = new LinearLayout(this);
        // El alto lo pone lo que quede libre: si es poco, el código se achica.
        hueco.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 0, 1);
        p.topMargin = dp(12);
        lado.addView(hueco, p);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setBackground(Ui.caja(this, Ui.TARJETA, 18));
        f.setPadding(dp(10), dp(10), dp(12), dp(10));
        hueco.addView(f, new LinearLayout.LayoutParams(-1, -2));
        // Va la IP: no todos los celulares entienden ".local".
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(104), -2);
        q.rightMargin = dp(14);
        f.addView(new Ui.CodigoQr(this, "http://" + u), q);
        c.setOrientation(LinearLayout.VERTICAL);
        f.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        c.addView(Ui.texto(this, t(R.string.w_titulo), 14, Ui.SUAVE, false));
        // Un nombre largo se parte antes de ".local", y no en cualquier letra.
        String fija = control.mando.direccionFija().replace(".local", "\u200b.local");
        c.addView(Ui.texto(this, fija, 15, Ui.TEXTO, true));
        c.addView(Ui.texto(this, u, 14, Ui.SUAVE, false));
    }

    /** Hasta tres apps con más uso hoy, debajo del PIN. */
    private void masUsadas(LinearLayout v) {
        ArrayList<String> l = new ArrayList<String>();
        for (String s : reglas.usado.keySet()) {
            if (Reglas.de(reglas.usado, s) >= Motor.MIN && !s.equals(getPackageName())) l.add(s);
        }
        if (l.isEmpty()) return;
        Collections.sort(
                l,
                new Comparator<String>() {
                    @Override
                    public int compare(String a, String b) {
                        long x = Reglas.de(reglas.usado, a), y = Reglas.de(reglas.usado, b);
                        return x < y ? 1 : x > y ? -1 : 0;
                    }
                });
        TextView h = Ui.texto(this, t(R.string.mas_usadas), 14, Ui.SUAVE, false);
        h.setPadding(0, dp(6), 0, dp(6));
        h.setGravity(Gravity.CENTER);
        v.addView(h);
        LinearLayout f = new LinearLayout(this);
        f.setGravity(Gravity.CENTER);
        for (String s : l.subList(0, Math.min(3, l.size()))) {
            LinearLayout tarjeta = new LinearLayout(this), c = new LinearLayout(this);
            tarjeta.setGravity(Gravity.CENTER_VERTICAL);
            tarjeta.setBackground(Ui.caja(this, Ui.TARJETA, 12));
            tarjeta.setPadding(dp(12), dp(8), dp(10), dp(8));
            LinearLayout.LayoutParams ic = new LinearLayout.LayoutParams(dp(32), dp(32));
            ic.rightMargin = dp(10);
            tarjeta.addView(Ui.Iconos.crear(this, s), ic);
            c.setOrientation(LinearLayout.VERTICAL);
            tarjeta.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
            TextView n = Ui.texto(this, control.nombre(s), 15, Ui.TEXTO, true);
            n.setSingleLine(true);
            n.setEllipsize(TextUtils.TruncateAt.END);
            c.addView(n);
            TextView d = Ui.texto(this, dur(Reglas.de(reglas.usado, s)), 14, Ui.ACENTO, false);
            d.setSingleLine(true);
            d.setEllipsize(TextUtils.TruncateAt.END);
            c.addView(d);
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(168), -2);
            q.setMargins(dp(5), 0, dp(5), 0);
            f.addView(tarjeta, q);
        }
        v.addView(f);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean util =
                PinVista.esOk(k)
                        || (k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT)
                        || (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9)
                        || (k >= KeyEvent.KEYCODE_NUMPAD_0 && k <= KeyEvent.KEYCODE_NUMPAD_9);
        if (modo == DENTRO || !util) return super.dispatchKeyEvent(e);
        // Mientras aparecen los círculos todavía no hay dónde escribir.
        if (pin == null) return true;
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            boolean flecha = k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT;
            int falta = modo == ENTRAR ? control.intentos.espera(SystemClock.elapsedRealtime()) : 0;
            if (e.getRepeatCount() > 0 && !flecha) return true;
            if (falta > 0) {
                titulo.setText(
                        t(
                                pin.esReto() ? R.string.op_espera : R.string.pin_espera,
                                Equipo.corto(falta * 1000L)));
            } else if (pin.tecla(k)) {
                completo(pin.pin.valor());
            }
        }
        return true;
    }

    private void completo(String s) {
        if (modo == CREAR) {
            nuevo = s;
            pedirPin(CONFIRMAR);
            return;
        }
        if (modo == CONFIRMAR) {
            if (s.equals(nuevo)) {
                boolean primera = !control.datos.hayPin();
                control.datos.ponerPin(s);
                entrar();
                if (primera) pantallaGuia.guia(1);
            } else {
                pedirPin(CREAR);
                titulo.setText(t(R.string.pin_distintos));
            }
            return;
        }
        if (control.probar(pin)) {
            entrar();
            return;
        }
        pin.limpiar();
        int falta = control.intentos.espera(SystemClock.elapsedRealtime());
        titulo.setText(
                falta > 0
                        ? t(
                                pin.esReto() ? R.string.op_espera : R.string.pin_espera,
                                Equipo.corto(falta * 1000L))
                        : t(pin.esReto() ? R.string.op_mal : R.string.pin_mal));
    }

    void entrar() {
        if (seguirTrasPin(true)) return;
        control.aceptarHora();
        modo = DENTRO;
        dentro = true;
        pantallaGuia.guia = control.datos.prefs.getInt("guia", 0);
        if (getIntent().hasExtra("servidor")) {
            pantallaServidor.servidor();
        } else if (getIntent().hasExtra("panel")) {
            pantallaPanel.panel();
        } else if (getIntent().getBooleanExtra("permisos", false)) {
            getIntent().removeExtra("permisos");
            pantallaPermisos.permisos();
        } else if (pantallaGuia.guia > 0 && !pantallaPermisos.verPrueba()) {
            pantallaGuia.guia(pantallaGuia.guia);
        } else if (pantallaGuia.guia == 0) {
            pantallaMenu.menu();
        }
    }

    // ---- Piezas de pantalla ----

    final Runnable alMenu =
            new Runnable() {
                @Override
                public void run() {
                    if (pantallaGuia.guia > 0) {
                        pantallaGuia.guia(pantallaGuia.guia);
                    } else {
                        pantallaMenu.menu();
                    }
                }
            };

    /** Vuelve de un permiso: al paso 2 de la guía, si está en curso, o a la lista de permisos. */
    void trasPermiso() {
        if (pantallaGuia.guia > 0) {
            pantallaGuia.guia(2);
        } else {
            pantallaPermisos.permisos();
        }
    }

    /** Dos paneles: a la izquierda, dónde estás y qué hace; a la derecha, la lista. */
    LinearLayout base(String id, String t, String desc, Runnable atras) {
        Ui.tema(control.claro(), control.colorTv());
        volver = atras;
        clave = id;
        if (!id.equals("registro")) pantallaAcerca.dejarDeCompartir();
        if (!id.equals("web")) pantallaWeb.dejarDeVincular();
        cuenta = 0;
        LinearLayout raiz = new LinearLayout(this);
        raiz.setBackgroundColor(Ui.FONDO);
        lado = new LinearLayout(this);
        lado.setOrientation(LinearLayout.VERTICAL);
        lado.setBackgroundColor(Ui.PANEL);
        lado.setPadding(dp(40), dp(44), dp(28), dp(28));
        View franja = new View(this);
        franja.setBackgroundColor(Ui.TV);
        raiz.addView(franja, new LinearLayout.LayoutParams(dp(8), -1));
        raiz.addView(lado, new LinearLayout.LayoutParams(dp(322), -1));
        if (atras != null) {
            lado.addView(Ui.texto(this, "\u2039  TV Timer", 15, Ui.SUAVE, false));
        } else {
            TextView n = Ui.texto(this, control.mando.nombreTv(), 14, Ui.CLARO, true);
            n.setSingleLine(true);
            n.setEllipsize(TextUtils.TruncateAt.END);
            Ui.etiqueta(n);
            lado.addView(n, new LinearLayout.LayoutParams(-2, -2));
        }
        titulo = Ui.texto(this, t, 30, Ui.ACENTO, true);
        titulo.setPadding(0, dp(6), 0, dp(10));
        lado.addView(titulo);
        TextView d = Ui.texto(this, desc, 16, Ui.SUAVE, false);
        d.setLineSpacing(dp(3), 1);
        lado.addView(d);

        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setGravity(Gravity.CENTER_VERTICAL);
        v.setPadding(dp(28), dp(28), dp(48), dp(28));
        v.setClipToPadding(false);
        v.setClipChildren(false);
        ScrollView s = new ScrollView(this);
        s.setFillViewport(true);
        s.setVerticalScrollBarEnabled(false);
        s.setClipChildren(false);
        s.addView(v);
        raiz.addView(s, new LinearLayout.LayoutParams(0, -1, 1));
        setContentView(raiz);
        return v;
    }

    int dp(int x) {
        return Ui.dp(this, x);
    }

    TextView nota(LinearLayout v, String s, int color) {
        TextView t = Ui.texto(this, s, 16, color, false);
        t.setLineSpacing(dp(3), 1);
        t.setPadding(dp(4), dp(6), dp(4), dp(10));
        v.addView(t);
        return t;
    }

    void seccion(LinearLayout v, String s) {
        TextView t = Ui.texto(this, s, 15, Ui.ACENTO, true);
        t.setPadding(dp(4), cuenta == 0 ? 0 : dp(12), 0, dp(6));
        v.addView(t);
    }

    Ui.Fila fila(LinearLayout v, String s, View.OnClickListener c) {
        final Ui.Fila f = new Ui.Fila(this, s);
        f.setOnClickListener(c);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(8);
        v.addView(f, p);
        recordar(f);
        return f;
    }

    /** Vuelve a enfocar el elemento que estaba en uso al regresar a la pantalla. */
    void recordar(final View f) {
        final int i = cuenta++;
        final String id = clave;
        Integer g = foco.get(id);
        if (i == (g == null ? 0 : g)) {
            f.post(
                    new Runnable() {
                        @Override
                        public void run() {
                            f.requestFocus();
                        }
                    });
        }
        f.setOnFocusChangeListener(
                new View.OnFocusChangeListener() {
                    @Override
                    public void onFocusChange(View x, boolean si) {
                        if (si) foco.put(id, i);
                    }
                });
    }

    /** Renglón cuyo valor cambia con izquierda y derecha, y se guarda al momento. */
    void ajuste(LinearLayout v, String s, final Ui.Ajuste a) {
        fila(v, s, null)
                .ajuste(
                        new Ui.Ajuste() {
                            @Override
                            public String texto() {
                                return a.texto();
                            }

                            @Override
                            public void mover(int k) {
                                a.mover(k);
                                control.datos.guardarConfig(reglas);
                            }
                        });
    }

    String siNo(boolean x) {
        return t(x ? R.string.activado : R.string.desactivado);
    }

    void medidor(String s, String valor, float f) {
        TextView a = Ui.texto(this, s, 14, Ui.SUAVE, false);
        a.setPadding(0, dp(18), 0, 0);
        lado.addView(a);
        lado.addView(Ui.texto(this, valor, 20, Ui.TEXTO, true));
        if (f < 0) return;
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(8));
        p.topMargin = dp(6);
        lado.addView(new Ui.Barra(this, f), p);
    }

    void avisar(String s) {
        Toast.makeText(this, s, Toast.LENGTH_LONG).show();
    }

    boolean lista() {
        if (Permisos.activa(this)) return true;
        avisar(t(R.string.activa_primero));
        return false;
    }

    static int siguiente(int[] op, int actual, int paso) {
        int i = 0;
        while (i < op.length - 1 && op[i] < actual) i++;
        return op[Math.max(0, Math.min(op.length - 1, i + paso))];
    }

    String t(int id, Object... v) {
        return Idioma.t(this, id, v);
    }

    String dur(long ms) {
        return Idioma.duracion(this, ms);
    }

    String limite(int m) {
        return m < 0 ? t(R.string.sin_limite) : m == 0 ? t(R.string.bloqueada) : dur(m * Motor.MIN);
    }

    static String reloj(int m) {
        return String.format(Locale.ROOT, "%02d:%02d", m / 60, m % 60);
    }

    // ---- Menú ----

    /** Punto de partida en un solo paso. También es la segunda pantalla del primer uso. */
    static final int[] PERFILES = {R.string.perfil_1, R.string.perfil_2, R.string.perfil_3};

    /** Prueba la pantalla exacta y, si el equipo no la trae, otras cada vez más generales. */
    void abrir(Intent i) {
        Intent[] l = {
            i,
            new Intent(i.getAction()),
            new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                    .setData(Uri.parse("package:" + getPackageName())),
            new Intent(Settings.ACTION_SETTINGS)
        };
        for (int n = 0; n < l.length; n++) {
            try {
                ComponentName c = l[n].resolveActivity(getPackageManager());
                if (c != null && Equipo.hueca(c.getPackageName())) continue;
                startActivity(l[n]);
                fuera = SystemClock.elapsedRealtime();
                if (n > 1) avisar(t(R.string.sin_pantalla));
                return;
            } catch (RuntimeException e) {
                Log.w("TVTimer", "ajustes " + n, e);
            }
        }
        avisar(t(R.string.sin_pantalla));
    }
}
