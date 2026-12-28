// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class MainActivity extends Activity {
    private static final int ENTRAR = 0, CREAR = 1, CONFIRMAR = 2, DENTRO = 3;
    private static final int[] SESION = {1, 5, 10, 15, 20, 30, 45, 60, 90, 120, 180};
    private static final int[] DESCANSO = {1, 15, 30, 60, 90, 120, 180, 240, 360, 480};
    private static final int[] UNA_MAS = {5, 10, 15, 30, 45, 60, 90, 120};

    private Control control;
    private Reglas r;
    private int modo;
    private String nuevo;
    private PinVista pin;
    private TextView titulo;
    private Runnable volver;
    private LinearLayout lado;
    /** Último renglón enfocado de cada pantalla, para volver al mismo lugar. */
    private final HashMap<String, Integer> foco = new HashMap<String, Integer>();
    private String clave = "";
    private int cuenta;
    private long fuera;

    /** Acción de un botón. */
    private abstract static class Al implements View.OnClickListener {
        abstract void pulsar();
        @Override public void onClick(View v) { pulsar(); }
    }

    @Override protected void attachBaseContext(android.content.Context c) {
        super.attachBaseContext(c);
        applyOverrideConfiguration(Ui.medida(c));
    }

    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e) { if (modo != DENTRO && pin != null) pin.puntero(); return super.dispatchTouchEvent(e); }

    @Override public boolean dispatchGenericMotionEvent(android.view.MotionEvent e) {
        if (modo != DENTRO && pin != null && e.isFromSource(android.view.InputDevice.SOURCE_CLASS_POINTER)) pin.puntero();
        return super.dispatchGenericMotionEvent(e);
    }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        control = Control.de(this);
        r = control.reglas;
        actual = this;
        control.hito("mano");
        Vigia.iniciar(this);
    }

    /** Estado que mira el bloqueo cuando los ajustes se abrieron desde su engranaje. */
    static boolean visible, dentro;
    static long toque;
    private static MainActivity actual;

    static boolean enAndroid() { return actual != null && actual.fuera > 0; }
    static void cerrar() { if (actual != null) actual.finish(); }

    @Override public void onUserInteraction() { super.onUserInteraction(); toque = SystemClock.elapsedRealtime(); }

    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        setIntent(i);
        // Desde el engranaje del bloqueo se pide el PIN siempre, aunque los ajustes ya estuvieran abiertos debajo.
        if (i.getBooleanExtra("pin", false) && control.datos.hayPin()) { fuera = 0; pedirPin(ENTRAR); visible = true; toque = SystemClock.elapsedRealtime(); }
    }

    @Override protected void onStart() {
        super.onStart();
        actual = this;
        visible = true;
        toque = SystemClock.elapsedRealtime();
        // Al volver de los ajustes de Android que abrió la propia app no se pide otra vez el PIN.
        boolean vuelve = modo == DENTRO && fuera > 0 && SystemClock.elapsedRealtime() - fuera < 180000;
        fuera = 0;
        if (modo == DENTRO && clave.equals("asistente") && (vuelve || dando)) {
            asistente();
            if (seguir && depura(Settings.Global.ADB_ENABLED)) trabajar(true);
        } else if (vuelve && pedido > 0) activarInicio(); else if (vuelve) trasPermiso(); else if (control.datos.hayPin()) pedirPin(ENTRAR); else bienvenida();
    }

    @Override protected void onStop() { if (actual == this) visible = false; dejarDeCompartir(); super.onStop(); }

    @Override protected void onDestroy() { if (actual == this) { actual = null; dentro = false; } super.onDestroy(); }

    @Override public void onBackPressed() {
        if (modo == DENTRO && volver != null) volver.run(); else super.onBackPressed();
    }

    // ---- PIN ----

    private void pedirPin(int m) {
        modo = m;
        dentro = false;
        final int op = m == ENTRAR ? control.reto(true) : -1;
        final int ingresa = op < 0 ? R.string.pin_ingresa : R.string.op_ingresa;
        LinearLayout v = base("pin", t(m == ENTRAR ? ingresa : m == CREAR ? R.string.pin_crea : R.string.pin_repite), t(op < 0 ? R.string.d_pin : R.string.d_op), null);
        v.setGravity(Gravity.CENTER);
        LinearLayout cuando = new LinearLayout(this);
        cuando.setGravity(Gravity.CENTER_VERTICAL);
        final TextView hora = Ui.texto(this, "", 40, Ui.TEXTO, false), fecha = Ui.texto(this, "", 19, Ui.SUAVE, false);
        for (TextView x : new TextView[]{hora, fecha}) { x.setTypeface(Ui.redonda(this)); x.setPadding(dp(8), 0, dp(8), 0); cuando.addView(x); }
        v.addView(cuando, new LinearLayout.LayoutParams(-2, -2));
        v.addView(new Ui.Escena(this, R.raw.candado), new LinearLayout.LayoutParams(dp(270), dp(155)));
        pin = new PinVista(this, op, new PinVista.Teclado() {
            @Override public void tecla(int k) { dispatchKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, k)); }
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(12);
        v.addView(pin, p);
        final TextView ayuda = nota(v, t(op < 0 ? R.string.ayuda_pin : R.string.ayuda_op), Ui.SUAVE);
        ayuda.setGravity(Gravity.CENTER);
        if (m == ENTRAR) { datosLado(); masUsadas(v); }
        // La hora y la espera por intentos fallidos avanzan solas mientras se vea esta pantalla.
        final TextView esta = titulo;
        final PinVista mia = pin;
        new Runnable() {
            private boolean esperaba;
            @Override public void run() {
                if (titulo != esta || isFinishing()) return;
                long a = control.ahora();
                hora.setText(control.horaTexto(a));
                fecha.setText(control.fechaTexto(a));
                if (modo == ENTRAR) {
                    int falta = control.intentos.espera(SystemClock.elapsedRealtime());
                    if (falta > 0) esta.setText(t(op < 0 ? R.string.pin_espera : R.string.op_espera, Equipo.corto(falta * 1000L)));
                    else if (esperaba) esta.setText(t(ingresa));
                    esperaba = falta > 0;
                    ayuda.setText(t(op < 0 ? R.string.ayuda_pin : R.string.ayuda_op) + (control.intentos.fallos > 0 && falta == 0 ? "\n" + t(R.string.intentos_quedan, control.intentos.quedan()) : ""));
                }
                mia.postDelayed(this, 1000);
            }
        }.run();
    }

    /** Resumen del día en el panel izquierdo: estado, TV, YouTube y hora de dormir. */
    private void datosLado() {
        boolean ok = Permisos.activa(this);
        TextView e = Ui.texto(this, t(ok ? R.string.activa : R.string.inactiva), 15, Ui.TINTA, true);
        e.setBackground(Ui.caja(this, ok ? Ui.BIEN : Ui.FALLA, 14));
        e.setPadding(dp(14), dp(5), dp(14), dp(5));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.topMargin = dp(16);
        lado.addView(e, p);
        long a = control.ahora();
        int lim = r.tv[r.hoy(a)], noche = r.duermeHoy(a);
        long tope = lim * Motor.MIN + r.bonoTv;
        medidor(t(R.string.usado_hoy) + (lim < 0 ? "" : " \u00b7 " + t(R.string.r_quedan, dur(Math.max(0, tope - r.usadoTv)))), dur(r.usadoTv), lim < 0 ? -1 : tope <= 0 ? 1 : r.usadoTv / (float) tope);
        if (r.ciclo && r.motor.restante > 0) medidor(t(R.string.descanso), t(R.string.r_quedan, dur(r.motor.restante)), 1);
        else if (r.ciclo) medidor(t(R.string.sesion_yt), t(R.string.r_quedan, dur(Math.max(0, r.motor.limite - r.motor.usado))), r.motor.usado / (float) r.motor.limite);
        if (noche >= 0) medidor(t(R.string.hora_dormir), reloj(noche), -1);
    }

    /** Hasta tres apps con más uso hoy, debajo del PIN. */
    private void masUsadas(LinearLayout v) {
        java.util.ArrayList<String> l = new java.util.ArrayList<String>();
        for (String s : r.usado.keySet()) if (Reglas.de(r.usado, s) >= Motor.MIN && !s.equals(getPackageName())) l.add(s);
        if (l.isEmpty()) return;
        java.util.Collections.sort(l, new java.util.Comparator<String>() {
            @Override public int compare(String a, String b) { long x = Reglas.de(r.usado, a), y = Reglas.de(r.usado, b); return x < y ? 1 : x > y ? -1 : 0; }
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
            n.setEllipsize(android.text.TextUtils.TruncateAt.END);
            c.addView(n);
            TextView d = Ui.texto(this, dur(Reglas.de(r.usado, s)), 14, Ui.ACENTO, false);
            d.setSingleLine(true);
            d.setEllipsize(android.text.TextUtils.TruncateAt.END);
            c.addView(d);
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(168), -2);
            q.setMargins(dp(5), 0, dp(5), 0);
            f.addView(tarjeta, q);
        }
        v.addView(f);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean util = PinVista.esOk(k) || (k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT)
                || (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9)
                || (k >= KeyEvent.KEYCODE_NUMPAD_0 && k <= KeyEvent.KEYCODE_NUMPAD_9);
        if (modo == DENTRO || !util) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            boolean flecha = k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT;
            int falta = modo == ENTRAR ? control.intentos.espera(SystemClock.elapsedRealtime()) : 0;
            if (e.getRepeatCount() > 0 && !flecha) return true;
            if (falta > 0) titulo.setText(t(pin.esReto() ? R.string.op_espera : R.string.pin_espera, Equipo.corto(falta * 1000L)));
            else if (pin.tecla(k)) completo(pin.pin.valor());
        }
        return true;
    }

    private void completo(String s) {
        if (modo == CREAR) { nuevo = s; pedirPin(CONFIRMAR); return; }
        if (modo == CONFIRMAR) {
            if (s.equals(nuevo)) {
                boolean primera = !control.datos.hayPin();
                control.datos.ponerPin(s);
                entrar();
                if (primera) guia(1);
            }
            else { pedirPin(CREAR); titulo.setText(t(R.string.pin_distintos)); }
            return;
        }
        if (control.probar(pin)) { entrar(); return; }
        pin.limpiar();
        int falta = control.intentos.espera(SystemClock.elapsedRealtime());
        titulo.setText(falta > 0 ? t(pin.esReto() ? R.string.op_espera : R.string.pin_espera, Equipo.corto(falta * 1000L)) : t(pin.esReto() ? R.string.op_mal : R.string.pin_mal));
    }

    private void entrar() { control.aceptarHora(); modo = DENTRO; dentro = true; guia = control.datos.p.getInt("guia", 0); if (getIntent().hasExtra("servidor")) servidor(); else if (guia > 0 && !verPrueba()) guia(guia); else if (guia == 0) menu(); }

    // ---- Piezas de pantalla ----

    private final Runnable alMenu = new Runnable() { @Override public void run() { if (guia > 0) guia(guia); else menu(); } };
    /** Vuelve de un permiso: al paso 2 de la guía, si está en curso, o a la lista de permisos. */
    private void trasPermiso() { if (guia > 0) guia(2); else permisos(); }

    /** Dos paneles: a la izquierda, dónde estás y qué hace; a la derecha, la lista. */
    private LinearLayout base(String id, String t, String desc, Runnable atras) {
        Ui.tema(control.claro());
        volver = atras;
        clave = id;
        if (!id.equals("registro")) dejarDeCompartir();
        cuenta = 0;
        LinearLayout raiz = new LinearLayout(this);
        raiz.setBackgroundColor(Ui.FONDO);
        lado = new LinearLayout(this);
        lado.setOrientation(LinearLayout.VERTICAL);
        lado.setBackgroundColor(Ui.PANEL);
        lado.setPadding(dp(48), dp(44), dp(28), dp(28));
        raiz.addView(lado, new LinearLayout.LayoutParams(dp(330), -1));
        if (atras != null) lado.addView(Ui.texto(this, "\u2039  TV Timer", 15, Ui.SUAVE, false));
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

    private int dp(int x) { return Ui.dp(this, x); }

    private TextView nota(LinearLayout v, String s, int color) {
        TextView t = Ui.texto(this, s, 16, color, false);
        t.setLineSpacing(dp(3), 1);
        t.setPadding(dp(4), dp(6), dp(4), dp(10));
        v.addView(t);
        return t;
    }

    private void seccion(LinearLayout v, String s) {
        TextView t = Ui.texto(this, s, 15, Ui.ACENTO, true);
        t.setPadding(dp(4), cuenta == 0 ? 0 : dp(12), 0, dp(6));
        v.addView(t);
    }

    private Ui.Fila fila(LinearLayout v, String s, View.OnClickListener c) {
        final Ui.Fila f = new Ui.Fila(this, s);
        f.setOnClickListener(c);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(8);
        v.addView(f, p);
        recordar(f);
        return f;
    }

    /** Vuelve a enfocar el elemento que estaba en uso al regresar a la pantalla. */
    private void recordar(final View f) {
        final int i = cuenta++;
        final String id = clave;
        Integer g = foco.get(id);
        if (i == (g == null ? 0 : g)) f.post(new Runnable() { @Override public void run() { f.requestFocus(); } });
        f.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override public void onFocusChange(View x, boolean si) { if (si) foco.put(id, i); }
        });
    }

    /** Renglón cuyo valor cambia con izquierda y derecha, y se guarda al momento. */
    private void ajuste(LinearLayout v, String s, final Ui.Ajuste a) {
        fila(v, s, null).ajuste(new Ui.Ajuste() {
            @Override public String texto() { return a.texto(); }
            @Override public void mover(int k) { a.mover(k); control.datos.guardarConfig(r); }
        });
    }

    private String siNo(boolean x) { return t(x ? R.string.activado : R.string.desactivado); }

    private void medidor(String s, String valor, float f) {
        TextView a = Ui.texto(this, s, 14, Ui.SUAVE, false);
        a.setPadding(0, dp(18), 0, 0);
        lado.addView(a);
        lado.addView(Ui.texto(this, valor, 20, Ui.TEXTO, true));
        if (f < 0) return;
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(8));
        p.topMargin = dp(6);
        lado.addView(new Ui.Barra(this, f), p);
    }

    private void avisar(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private boolean lista() {
        if (Permisos.activa(this)) return true;
        avisar(t(R.string.activa_primero));
        return false;
    }

    private static int siguiente(int[] op, int actual, int paso) {
        int i = 0;
        while (i < op.length - 1 && op[i] < actual) i++;
        return op[Math.max(0, Math.min(op.length - 1, i + paso))];
    }

    private String t(int id, Object... v) { return Idioma.t(this, id, v); }
    private String dur(long ms) { return Idioma.duracion(this, ms); }
    private String limite(int m) { return m < 0 ? t(R.string.sin_limite) : m == 0 ? t(R.string.bloqueada) : dur(m * Motor.MIN); }
    private static String reloj(int m) { return String.format(java.util.Locale.ROOT, "%02d:%02d", m / 60, m % 60); }

    // ---- Menú ----

    private void menu() {
        if (verPrueba()) return;
        LinearLayout v = base("menu", "TV Timer", t(R.string.d_menu), null);
        boolean ok = Permisos.activa(this);
        datosLado();
        int lim = r.tv[r.hoy(control.ahora())];
        if (ok && Permisos.autoInicio(this) && control.inicio() == 2) fila(v, t(R.string.inicio_no), new Al() { void pulsar() { asistente(); } }).sub(t(R.string.inicio_no_sub));
        if (!ok) fila(v, t(R.string.completar), new Al() { void pulsar() { permisos(); } }).sub(t(R.string.completar_sub));
        renglon = null;
        ficha(v, R.drawable.i_hoy, t(R.string.f_hoy), dur(r.usadoTv), new Al() { void pulsar() { hoy(); } });
        ficha(v, R.drawable.i_unamas, t(R.string.una_mas_t), r.unaMas > 0 ? t(R.string.r_quedan, dur(r.unaMas)) : "", new Al() { void pulsar() { unaMas(); } });
        ficha(v, R.drawable.i_bloquear, t(R.string.f_bloquear), "", new Al() { void pulsar() {
            if (!lista()) return;
            r.unaMas = 0;
            r.manual = true;
            control.finAjustes();
            control.sinEncendido();
            control.guardar();
        }});
        ficha(v, R.drawable.i_youtube, "YouTube", r.ciclo ? r.motor.limite / Motor.MIN + " / " + r.motor.bloqueo / Motor.MIN + " min" : t(R.string.desactivado), new Al() { void pulsar() { ciclo(); } });
        ficha(v, R.drawable.i_apps, t(R.string.f_apps), r.limites.isEmpty() ? t(R.string.sin_limite) : Idioma.n(this, R.plurals.con_limite, r.limites.size(), r.limites.size()), new Al() { void pulsar() { apps(); } });
        ficha(v, R.drawable.i_tv, t(R.string.f_tv), limite(lim), new Al() { void pulsar() { semana(t(R.string.total_tv), null, 0, alMenu); } });
        ficha(v, R.drawable.i_dormir, t(R.string.f_dormir), r.duerme[0] < 0 && r.duerme[1] < 0 ? t(R.string.desactivado) : (r.duerme[0] < 0 ? "–" : reloj(r.duerme[0])) + " / " + (r.duerme[1] < 0 ? "–" : reloj(r.duerme[1])), new Al() { void pulsar() { dormir(); } });
        if (Permisos.completa(this)) ficha(v, R.drawable.i_shorts, "Shorts", siNo(control.sinShorts), new Al() { void pulsar() { contenido(); } });
        ficha(v, R.drawable.i_rapida, t(R.string.rapida), "", new Al() { void pulsar() { rapida(alMenu); } });
        ficha(v, R.drawable.i_permisos, t(R.string.f_permisos), ok ? t(R.string.listo) : t(R.string.f_falta), new Al() { void pulsar() { permisos(); } });
        int i = Math.max(0, java.util.Arrays.asList(Idioma.CODIGOS).indexOf(Idioma.elegido(this)));
        ficha(v, R.drawable.i_idioma, t(R.string.idioma), i == 0 ? t(R.string.f_auto) : Idioma.NOMBRES[i], new Al() { void pulsar() { idiomas(); } });
        ficha(v, R.drawable.i_tema, t(R.string.tema), t(new int[]{R.string.tema_hora, R.string.tema_claro, R.string.tema_oscuro}[control.tema()]), new Al() { void pulsar() { temas(); } });
        ficha(v, R.drawable.i_servidor, t(R.string.f_servidor), siNo(control.enlace.activo()), new Al() { void pulsar() { servidor(); } });
        while (renglon.getChildCount() < 3) renglon.addView(new View(this), hueco());
        // Las 12 tarjetas llenan la pantalla: el asistente y Acerca de van abajo, en el panel izquierdo.
        lado.addView(new View(this), new LinearLayout.LayoutParams(1, 0, 1));
        LinearLayout dos = new LinearLayout(this);
        for (final boolean guiar : new boolean[]{true, false}) {
            Ui.Fila f = new Ui.Fila(this, t(guiar ? R.string.gu_boton : R.string.ac_titulo));
            f.setPadding(dp(12), dp(8), 0, dp(8));
            f.setOnClickListener(new Al() { void pulsar() { if (guiar) repetirGuia(); else acerca(); } });
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            if (guiar) p.rightMargin = dp(8);
            dos.addView(f, p);
        }
        lado.addView(dos, new LinearLayout.LayoutParams(-1, -2));
    }

    private LinearLayout renglon;

    private LinearLayout.LayoutParams hueco() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(104), 1);
        p.setMargins(dp(5), dp(5), dp(5), dp(5));
        return p;
    }

    private void ficha(LinearLayout v, int icono, String s, String valor, View.OnClickListener c) {
        if (renglon == null || renglon.getChildCount() == 3) {
            renglon = new LinearLayout(this);
            renglon.setClipChildren(false);
            v.addView(renglon);
        }
        Ui.Ficha f = new Ui.Ficha(this, icono, s, valor, icono == R.drawable.i_permisos && !Permisos.activa(this));
        f.setOnClickListener(c);
        recordar(f);
        renglon.addView(f, hueco());
    }

    /** Punto de partida en un solo paso. También es la segunda pantalla del primer uso. */
    private static final int[] PERFILES = {R.string.perfil_1, R.string.perfil_2, R.string.perfil_3};
    /** Sesión, descanso y hora de dormir (domingo a jueves, viernes y sábado), en minutos. */
    private static final int[][] TIEMPOS = {{20, 180, 20 * 60, 21 * 60}, {30, 120, 20 * 60 + 30, 22 * 60}, {60, 60, 22 * 60, 23 * 60}};

    private void aplicarPerfil(int i) {
        int[] k = TIEMPOS[i];
        r.ciclo = true;
        r.motor.limite = k[0] * Motor.MIN;
        r.motor.bloqueo = k[1] * Motor.MIN;
        r.duerme = new int[]{k[2], k[3]};
        control.datos.guardarConfig(r);
    }

    private String detallePerfil(int i) {
        int[] k = TIEMPOS[i];
        return t(R.string.perfil_d, dur(k[0] * Motor.MIN), dur(k[1] * Motor.MIN), reloj(k[2]), reloj(k[3]));
    }

    /** Perfil que coincide con los valores actuales, o -1 si se ajustaron a mano. */
    private int perfil() {
        for (int i = 0; i < 3; i++) {
            int[] k = TIEMPOS[i];
            if (r.ciclo && r.motor.limite == k[0] * Motor.MIN && r.motor.bloqueo == k[1] * Motor.MIN && r.duerme[0] == k[2] && r.duerme[1] == k[3]) return i;
        }
        return -1;
    }

    private void rapida(final Runnable atras) {
        foco.put("rapida", 1);
        LinearLayout v = base("rapida", t(R.string.rapida), t(R.string.d_rapida), atras);
        for (int i = 0; i < 3; i++) {
            final int k = i;
            fila(v, t(PERFILES[i]), new Al() { void pulsar() {
                aplicarPerfil(k);
                avisar(t(R.string.guardado));
                if (Permisos.activa(MainActivity.this)) menu(); else permisos();
            }}).sub(detallePerfil(i));
        }
        fila(v, t(R.string.gu_repetir), new Al() { void pulsar() { repetirGuia(); } }).sub(t(R.string.gu_repetir_sub));
        fila(v, t(R.string.perfil_no), new Al() { void pulsar() { if (Permisos.activa(MainActivity.this)) menu(); else permisos(); } });
    }

    private void temas() {
        LinearLayout v = base("temas", t(R.string.tema), t(R.string.d_tema), alMenu);
        final int[] n = {R.string.tema_hora, R.string.tema_claro, R.string.tema_oscuro};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            fila(v, t(n[i]), new Al() { void pulsar() { control.datos.p.edit().putInt("tema", k).apply(); temas(); } }).valor(control.tema() == i ? "\u2713" : "");
        }
        if (control.tema() == 0) {
            hora(v, R.string.claro_desde, "claroDesde", control.temaDesde());
            hora(v, R.string.oscuro_desde, "oscuroDesde", control.temaHasta());
        }
        ajuste(v, t(R.string.reposo), new Ui.Ajuste() {
            @Override public String texto() { int m = control.minutosReposo(); return m == 0 ? t(R.string.nunca) : dur(m * Motor.MIN); }
            @Override public void mover(int k) { control.datos.p.edit().putInt("reposo", siguiente(Equipo.REPOSO, control.minutosReposo(), k)).apply(); }
        });
        nota(v, t(R.string.reposo_nota), Ui.SUAVE);
    }

    private void hora(LinearLayout v, int nombre, final String k, final int inicial) {
        ajuste(v, t(nombre), new Ui.Ajuste() {
            private int m = inicial;
            @Override public String texto() { return reloj(m); }
            @Override public void mover(int p) { m = (m + 30 * p + 1440) % 1440; control.datos.p.edit().putInt(k, m).apply(); }
        });
    }

    private void idiomas() {
        LinearLayout v = base("idiomas", t(R.string.idioma), t(R.string.d_idioma), alMenu);
        String e = Idioma.elegido(this);
        for (int i = 0; i < Idioma.CODIGOS.length; i++) {
            final String k = Idioma.CODIGOS[i];
            fila(v, i == 0 ? t(R.string.idioma_auto) : Idioma.NOMBRES[i], new Al() { void pulsar() {
                Idioma.elegir(MainActivity.this, k);
                Vigia.iniciar(MainActivity.this);
                idiomas();
            }}).valor(k.equals(e) ? "\u2713" : "");
        }
    }

    private void hoy() {
        final Runnable aqui = new Runnable() { @Override public void run() { hoy(); } };
        long t = control.ahora();
        LinearLayout v = base("hoy", t(R.string.hoy), t(R.string.d_hoy) + "\n" + t(R.string.reinicia, reloj(r.reinicio * 60)), alMenu);
        int lim = r.tv[r.hoy(t)];
        uso(fila(v, "TV", new Al() { void pulsar() { semana(t(R.string.total_tv), null, 0, aqui); } }), r.usadoTv, lim, r.bonoTv, null);
        TreeMap<Long, String> orden = new TreeMap<Long, String>(java.util.Collections.reverseOrder());
        HashSet<String> ps = new HashSet<String>(r.usado.keySet());
        ps.addAll(r.limites.keySet());
        int n = 0;
        for (String p : ps) {
            long u = Reglas.de(r.usado, p);
            if ((u >= Motor.MIN || r.limiteApp(t, p) >= 0) && !p.equals(getPackageName())) orden.put(u * 1000 + n++, p);
        }
        for (final String p : orden.values()) {
            final String nombre = control.nombre(p);
            uso(fila(v, nombre, new Al() { void pulsar() { semana(nombre, p, 0, aqui); } }).icono(p), r.usadoApp(p), r.limiteApp(t, p), r.bonoApp(p), r.pausas.get(p));
        }
        if (orden.isEmpty()) nota(v, t(R.string.sin_uso), Ui.SUAVE);
    }

    private void uso(Ui.Fila f, long usado, int lim, long bono, Integer pausas) {
        f.valor(dur(usado));
        long tope = lim * Motor.MIN + bono;
        String s = lim < 0 ? t(R.string.sin_limite) : tope <= 0 ? t(R.string.bloqueada) : t(R.string.r_quedan, dur(Math.max(0, tope - usado)));
        f.sub(pausas == null ? s : s + ", " + Idioma.n(this, R.plurals.pausas, pausas, pausas));
        if (lim >= 0) f.barra(tope <= 0 ? 1 : usado / (float) tope);
    }

    private String ultimaApp;

    /** Cuadrícula con los íconos: primero las que tienen límite, luego las usadas hoy y después el resto. */
    private void apps() {
        List<String> todas = new ArrayList<String>(instaladas().values()), con = new ArrayList<String>(), hoy = new ArrayList<String>(), resto = new ArrayList<String>();
        for (String p : new java.util.LinkedHashSet<String>(todas))
            (r.limites.containsKey(r.clave(p)) ? con : Reglas.de(r.usado, p) >= Motor.MIN ? hoy : resto).add(p);
        java.util.Collections.sort(hoy, new java.util.Comparator<String>() {
            @Override public int compare(String a, String b) { long x = Reglas.de(r.usado, a), y = Reglas.de(r.usado, b); return x < y ? 1 : x > y ? -1 : 0; }
        });
        LinearLayout v = base("apps", t(R.string.limites_app), t(R.string.d_apps), alMenu);
        medidor(t(R.string.s_con), "" + con.size(), -1);
        medidor(t(R.string.usado_hoy), dur(r.usadoTv), -1);
        grupo(v, t(R.string.s_con), con);
        grupo(v, t(R.string.mas_usadas), hoy);
        grupo(v, t(R.string.s_todas), resto);
    }

    private void grupo(LinearLayout v, String titulo, List<String> ps) {
        if (ps.isEmpty()) return;
        seccion(v, titulo);
        long t = control.ahora();
        LinearLayout linea = null;
        for (final String p : ps) {
            if (linea == null || linea.getChildCount() == 4) {
                linea = new LinearLayout(this);
                linea.setClipChildren(false);
                v.addView(linea);
            }
            final String nombre = control.nombre(p);
            int lim = r.limiteApp(t, p);
            long u = r.usadoApp(p), tope = lim * Motor.MIN + r.bonoApp(p);
            boolean usada = u >= Motor.MIN;
            String s = lim < 0 ? (usada ? dur(u) : t(R.string.sin_limite)) : tope <= 0 ? t(R.string.bloqueada) : usada ? t(R.string.r_quedan, dur(Math.max(0, tope - u))) : limite(lim);
            Ui.App a = new Ui.App(this, p, nombre, s, lim < 0 ? -1 : tope <= 0 ? 1 : u / (float) tope, lim >= 0 && tope <= u);
            a.setOnClickListener(new Al() { void pulsar() {
                ultimaApp = p;
                semana(nombre, p, 0, new Runnable() { @Override public void run() { apps(); } });
            }});
            // Al ponerle límite, la app cambia de grupo: el foco la sigue.
            if (p.equals(ultimaApp)) foco.put("apps", cuenta);
            recordar(a);
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(0, dp(138), 1);
            q.setMargins(dp(5), dp(5), dp(5), dp(5));
            linea.addView(a, q);
        }
        while (linea.getChildCount() < 4) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(0, 1, 1);
            q.setMargins(dp(5), 0, dp(5), 0);
            linea.addView(new View(this), q);
        }
    }

    /** Etiqueta -> paquete, en orden alfabético. */
    private TreeMap<String, String> instaladas() {
        TreeMap<String, String> m = new TreeMap<String, String>();
        List<String> ps = new ArrayList<String>(r.limites.keySet());
        for (String c : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER})
            for (ResolveInfo i : getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(c), 0))
                ps.add(i.activityInfo.packageName);
        for (String p : new String[]{"com.android.tv.settings", "com.android.settings", "com.droidlogic.tv.settings", "com.xiaomi.mitv.settings", "com.amazon.tv.settings", "com.amazon.tv.settings.v2"})
            try { getPackageManager().getApplicationInfo(p, 0); ps.add(p); } catch (PackageManager.NameNotFoundException e) { /* no está */ }
        for (String p : ps) control.reconocer(p);
        for (String p : ps) if (!p.equals(getPackageName())) m.put(control.nombre(p).toLowerCase() + " " + p, p);
        return m;
    }

    /** p == null edita el tiempo total. forma: 0 automático, 1 igual, 2 semana y fin de semana, 3 cada día. */
    private void semana(final String nombre, final String p, int forma, final Runnable atras) {
        final boolean hereda = p != null && !r.clave(p).equals(p);
        int[] g = p == null ? r.tv : r.limites.get(r.clave(p));
        // Lo heredado se muestra, pero al cambiarlo la app pasa a tener su propio límite.
        if (hereda && g != null) g = g.clone();
        final int[] s = g == null ? new int[]{-1, -1, -1, -1, -1, -1, -1} : g;
        if (forma == 0) {
            boolean lv = s[0] == s[1] && s[1] == s[2] && s[2] == s[3] && s[3] == s[4], fs = s[5] == s[6];
            forma = !lv || !fs ? 3 : s[4] == s[5] ? 1 : 2;
            foco.remove("semana");
        }
        final int f = forma;
        LinearLayout v = base("semana", nombre, t(p == null ? R.string.nota_tv : R.string.nota_app) + "\n\n" + t(R.string.d_ajuste), atras);
        if (p != null) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(64), dp(64));
            q.topMargin = dp(14);
            lado.addView(Ui.Iconos.crear(this, p), 1, q);
            medidor(t(R.string.usada_hoy), dur(r.usadoApp(p)), -1);
        }
        if (hereda) nota(v, t(R.string.hereda_yt), Ui.ACENTO);
        if (f == 1) dia(v, t(R.string.cada_dia), p, s, 0, 6);
        else if (f == 2) { dia(v, t(R.string.lun_vie), p, s, 0, 4); dia(v, t(R.string.sab_dom), p, s, 5, 6); }
        else for (int i = 0; i < 7; i++) dia(v, Idioma.de(this).getStringArray(R.array.dias)[i], p, s, i, i);
        if (p != null && Equipo.oficial(p) && Equipo.heredaYoutube(p)) {
            final Ui.Fila[] j = new Ui.Fila[1];
            j[0] = fila(v, t(R.string.juntas_yt), new Al() { void pulsar() {
                r.juntas = !r.juntas;
                control.datos.guardarConfig(r);
                j[0].encendido(r.juntas, siNo(r.juntas));
            }}).encendido(r.juntas, siNo(r.juntas)).sub(t(R.string.juntas_yt_sub));
        }
        if (p != null && !Equipo.oficial(p) && Equipo.heredaYoutube(p) && r.limites.containsKey(p))
            fila(v, t(R.string.volver_yt), new Al() { void pulsar() {
                r.limites.remove(p);
                control.datos.guardarConfig(r);
                semana(nombre, p, 0, atras);
            }});
        fila(v, t(R.string.horario), new Al() { void pulsar() {
            if (hereda) r.limites.put(p, s);
            int nueva = f % 3 + 1;
            if (nueva == 1) for (int i = 1; i < 7; i++) s[i] = s[0];
            control.datos.guardarConfig(r);
            foco.put("semana", nueva == 1 ? 1 : nueva == 2 ? 2 : 7);
            semana(nombre, p, nueva, atras);
        }}).valor(t(f == 1 ? R.string.horario_1 : f == 2 ? R.string.horario_2 : R.string.horario_3));
    }

    private void dia(LinearLayout v, String nombre, final String p, final int[] s, final int a, final int b) {
        ajuste(v, nombre, new Ui.Ajuste() {
            @Override public String texto() { return limite(s[a]); }
            @Override public void mover(int paso) {
                int x = s[a] < 0 ? (paso > 0 ? 0 : -1) : s[a] == 0 && paso < 0 ? -1 : Math.min(720, s[a] + 15 * paso);
                for (int i = a; i <= b; i++) s[i] = x;
                if (p == null) return;
                boolean hay = false;
                for (int d : s) hay |= d >= 0;
                boolean aparte = Equipo.heredaYoutube(p) && !Equipo.oficial(p);
                if (hay || aparte) r.limites.put(p, s); else r.limites.remove(p);
            }
        });
    }

    private void ciclo() {
        LinearLayout v = base("ciclo", t(R.string.yt_sesion), t(R.string.ciclo_nota) + "\n\n" + t(R.string.ciclo_apps) + "\n\n" + t(R.string.d_ajuste), alMenu);
        fila(v, t(R.string.yt_sesion), new Al() { void pulsar() {
            r.ciclo = !r.ciclo;
            r.motor.liberar();
            control.datos.guardarConfig(r);
            ciclo();
        }}).encendido(r.ciclo, siNo(r.ciclo));
        if (!r.ciclo) return;
        ajuste(v, t(R.string.sesion), new Ui.Ajuste() {
            @Override public String texto() { return dur(r.motor.limite); }
            @Override public void mover(int k) { r.motor.limite = siguiente(SESION, (int) (r.motor.limite / Motor.MIN), k) * Motor.MIN; }
        });
        ajuste(v, t(R.string.descanso), new Ui.Ajuste() {
            @Override public String texto() { return dur(r.motor.bloqueo); }
            @Override public void mover(int k) { r.motor.bloqueo = siguiente(DESCANSO, (int) (r.motor.bloqueo / Motor.MIN), k) * Motor.MIN; }
        });
        ajuste(v, t(R.string.crono), new Ui.Ajuste() {
            @Override public String texto() { return t(new int[]{R.string.crono_0, R.string.crono_1, R.string.crono_2}[control.modoCrono()]); }
            @Override public void mover(int k) { control.datos.p.edit().putInt("cronometro", Math.max(0, Math.min(2, control.modoCrono() + k))).apply(); }
        });
        fila(v, t(R.string.probar), new Al() { void pulsar() { if (lista()) { control.finAjustes(); r.motor.bloquear(Motor.MIN); control.guardar(); } } });
        fila(v, t(R.string.sesion_cero), new Al() { void pulsar() { r.motor.liberar(); control.guardar(); avisar(t(R.string.listo)); } });
    }

    private void dormir() {
        LinearLayout v = base("dormir", t(R.string.hora_dormir), t(R.string.d_dormir) + "\n\n" + t(R.string.d_ajuste), alMenu);
        String[] g = {t(R.string.noches_semana), t(R.string.noches_finde)};
        for (int i = 0; i < 2; i++) {
            final int k = i;
            seccion(v, g[i]);
            ajuste(v, t(R.string.se_apaga), new Ui.Ajuste() {
                @Override public String texto() { return r.duerme[k] < 0 ? t(R.string.nunca) : reloj(r.duerme[k]); }
                @Override public void mover(int p) {
                    int x = r.duerme[k] < 0 ? (p > 0 ? 17 * 60 : -1) : r.duerme[k] + 15 * p;
                    r.duerme[k] = x < 17 * 60 ? -1 : Math.min(x, 23 * 60 + 45);
                }
            });
            ajuste(v, t(R.string.abre), new Ui.Ajuste() {
                @Override public String texto() { return reloj(r.despierta[k]); }
                @Override public void mover(int p) { r.despierta[k] = Math.max(240, Math.min(720, r.despierta[k] + 15 * p)); }
            });
        }
    }

    private void unaMas() {
        foco.put("unaMas", 3);
        LinearLayout v = base("unaMas", t(R.string.una_mas_t), t(R.string.una_mas_nota), alMenu);
        if (r.unaMas > 0) fila(v, t(R.string.una_mas_cancelar, dur(r.unaMas)), new Al() { void pulsar() { r.unaMas = 0; control.guardar(); menu(); } });
        for (final int m : UNA_MAS) fila(v, dur(m * Motor.MIN), new Al() { void pulsar() {
            if (!lista()) return;
            r.unaMas = m * Motor.MIN;
            control.guardar();
            finish();
        }});
    }

    private void contenido() {
        LinearLayout v = base("contenido", t(R.string.shorts_canales), t(R.string.d_contenido), alMenu);
        if (!Permisos.avisos(this)) nota(v, t(R.string.falta_notif), Ui.ALERTA);
        fila(v, t(R.string.shorts_t), new Al() { void pulsar() {
            control.datos.p.edit().putBoolean("sinShorts", !control.sinShorts).apply();
            control.cargarContenido();
            contenido();
        }}).encendido(control.sinShorts, siNo(control.sinShorts));
        final int m = control.modoCanales;
        fila(v, t(R.string.canales_t), new Al() { void pulsar() {
            control.datos.p.edit().putInt("modoCanales", (m + 1) % 3).apply();
            control.cargarContenido();
            contenido();
        }}).valor(t(m == 0 ? R.string.canales_0 : m == 1 ? R.string.canales_1 : R.string.canales_2));
        if (m == 0) return;
        seccion(v, t(R.string.canales_vistos));
        if (control.vistos.isEmpty()) nota(v, t(R.string.canales_vacio), Ui.SUAVE);
        for (final String c : control.vistos) {
            final Ui.Fila[] f = new Ui.Fila[1];
            f[0] = fila(v, c, new Al() { void pulsar() {
                if (!control.canales.remove(c)) control.canales.add(c);
                control.datos.p.edit().putStringSet("canales", new HashSet<String>(control.canales)).apply();
                f[0].valor(control.canales.contains(c) ? "\u2713" : "");
            }}).valor(control.canales.contains(c) ? "\u2713" : "");
        }
    }

    private void permisos() {
        LinearLayout v = base("permisos", t(R.string.permisos_pin), t(R.string.d_permisos), alMenu);
        final boolean completa = Permisos.completa(this);
        final boolean on = autoListo();
        fila(v, t(R.string.au_titulo), new Al() { void pulsar() { if (on) apagarInicio(); else { pedido = 0; activarInicio(); } } })
                .sub(avisoAuto.length() > 0 ? avisoAuto : t(Permisos.restringe(this) ? R.string.au_tcl : R.string.au_libre)).encendido(on, siNo(on));
        fila(v, t(R.string.as_titulo), new Al() { void pulsar() { asistente(); } }).sub(t(R.string.as_menu_sub));
        boolean acc = BloqueoService.instancia != null;
        if (completa) fila(v, t(R.string.p_acc), new Al() { void pulsar() { consentir(); } }).encendido(acc, siNo(acc));
        permiso(v, t(completa ? R.string.p_sobre : R.string.p_sobre_ob), Permisos.superponer(this), "android.settings.action.MANAGE_OVERLAY_PERMISSION");
        permiso(v, t(completa ? R.string.p_uso : R.string.p_uso_ob), Permisos.uso(this), Settings.ACTION_USAGE_ACCESS_SETTINGS);
        if (!completa && android.os.Build.VERSION.SDK_INT >= 23)
            permiso(v, t(R.string.p_bateria), Permisos.sinAhorro(this), "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS");
        if (!completa && Permisos.sinSuperponer(this)) nota(v, t(R.string.p_go), Ui.ALERTA);
        int ini = control.inicio();
        fila(v, t(R.string.p_inicio), new Al() { void pulsar() { asistente(); } }).encendido(ini == 1 || ini == 3, ini == 0 ? t(R.string.sin_comprobar) : ini == 3 ? t(R.string.inicio_otra) : siNo(ini == 1));
        if (completa) {
            permiso(v, t(R.string.p_notif), Permisos.avisos(this), "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
            final boolean admin = Permisos.admin(this);
            fila(v, t(R.string.p_admin), new Al() { void pulsar() {
                ComponentName c = new ComponentName(MainActivity.this, Admin.class);
                if (admin) { ((DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE)).removeActiveAdmin(c); avisar(t(R.string.listo)); menu(); }
                else abrir(new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, c));
            }}).encendido(admin, siNo(admin));
        }
        ajuste(v, t(R.string.reinicio_dia), new Ui.Ajuste() {
            @Override public String texto() { return reloj(r.reinicio * 60); }
            @Override public void mover(int p) { r.reinicio = Math.max(0, Math.min(12, r.reinicio + p)); }
        });
        ajuste(v, t(R.string.al_encender), new Ui.Ajuste() {
            @Override public String texto() { return t(new int[]{R.string.nunca, R.string.enc_reinicio, R.string.enc_siempre}[control.alEncender()]); }
            @Override public void mover(int p) { control.datos.p.edit().putInt("alEncender", Math.max(0, Math.min(2, control.alEncender() + p))).apply(); }
        });
        fila(v, t(R.string.acceso), new Al() { void pulsar() { acceso(); } })
                .valor(t(new int[]{R.string.acc_pin, R.string.acc_mixto, R.string.acc_op}[control.acceso()]));
        final Ui.Fila[] in = new Ui.Fila[1];
        in[0] = fila(v, t(R.string.intro), new Al() { void pulsar() {
            boolean si = !control.datos.p.getBoolean("intro", true);
            control.datos.p.edit().putBoolean("intro", si).apply();
            in[0].encendido(si, siNo(si));
        }});
        in[0].encendido(control.datos.p.getBoolean("intro", true), siNo(control.datos.p.getBoolean("intro", true)));
        fila(v, t(R.string.cambiar_pin), new Al() { void pulsar() { pedirPin(CREAR); } });
    }

    /** Cómo lograr que el TV deje iniciar la app. Lleva a Safety Guard en los TCL. */
    private void inicioSolo() {
        final Intent tcl = Permisos.guardiaTcl(this);
        LinearLayout v = base("inicio", t(R.string.p_inicio), t(R.string.inicio_1), new Runnable() { @Override public void run() { asistente(); } });
        nota(v, t(tcl != null ? R.string.inicio_tcl : R.string.inicio_otro), Ui.TEXTO);
        if (tcl != null) fila(v, t(R.string.inicio_abrir), new Al() { void pulsar() { abrir(tcl); } });
        fila(v, t(R.string.inicio_desa), new Al() { void pulsar() { abrir(new Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); } }).sub(t(R.string.inicio_desa_sub));
        nota(v, t(R.string.inicio_prueba) + "\n\n" + t(R.string.inicio_alt), Ui.SUAVE);
        TextView d = nota(v, control.diagnostico(), Ui.SUAVE);
        d.setTextSize(14);
        d.setTypeface(android.graphics.Typeface.MONOSPACE);
    }

    // ---- Primera configuración ----

    /** Paso en curso, de 1 a 4; 0 si no hay guía. Se guarda, para seguir donde quedó si se sale o se reinicia el TV. */
    private int guia;
    private static final int[] G_TITULO = {R.string.gu_t0, R.string.gu_t1, R.string.gu_t2, R.string.gu_t3, R.string.gu_t4}, G_DICE = {R.string.gu_d0, R.string.gu_d1, R.string.gu_d2, R.string.gu_d3, R.string.gu_d4},
            G_FRASE = {R.string.gu_f0, R.string.gu_f1, R.string.gu_f2, R.string.gu_f3, R.string.gu_f4}, G_ESCENA = {R.raw.baile, R.raw.libro, R.raw.candado, R.raw.pelota, R.raw.patines};

    private LinearLayout barraGuia;

    /**
     * Marco común: arriba, el avance; luego los personajes, que explican el paso en su globo; en medio, las tarjetas, que
     * se agregan a lo que devuelve; abajo, la frase para los padres y los botones.
     */
    private LinearLayout pasoGuia(final int n) {
        Ui.tema(control.claro());
        volver = n == 0 || (n == 1 && !control.datos.p.getBoolean("guiaRepite", false)) ? null : n == 1 ? new Runnable() { @Override public void run() { salirGuia(); } } : new Runnable() { @Override public void run() { guia(n - 1); } };
        clave = "guia" + n;
        cuenta = 0;
        dejarDeCompartir();
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(Ui.FONDO);
        raiz.setPadding(dp(48), dp(22), dp(48), dp(22));
        raiz.setClipToPadding(false);
        raiz.setClipChildren(false);
        LinearLayout arriba = new LinearLayout(this);
        arriba.setGravity(Gravity.CENTER_VERTICAL);
        android.widget.ImageView logo = new android.widget.ImageView(this);
        logo.setImageResource(R.mipmap.icono);
        arriba.addView(logo, new LinearLayout.LayoutParams(dp(44), dp(44)));
        TextView marca = Ui.texto(this, t(R.string.app), 21, Ui.TEXTO, false);
        marca.setTypeface(Ui.redonda(this));
        marca.setPadding(dp(12), 0, 0, 0);
        arriba.addView(marca, new LinearLayout.LayoutParams(0, -2, 1));
        if (n > 0) arriba.addView(new Guia.Avance(this, n, t(R.string.gu_r1), t(R.string.gu_r2), t(R.string.gu_r3), t(R.string.gu_r4)), new LinearLayout.LayoutParams(dp(500), dp(58)));
        raiz.addView(arriba, new LinearLayout.LayoutParams(-1, dp(58)));

        LinearLayout dicen = new LinearLayout(this);
        dicen.setGravity(Gravity.CENTER_VERTICAL);
        dicen.addView(new Ui.Escena(this, G_ESCENA[n]), new LinearLayout.LayoutParams(dp(254), dp(146)));
        LinearLayout globo = new LinearLayout(this) {
            private final Dibujo d = new Dibujo();
            @Override protected void onDraw(android.graphics.Canvas k) { d.globo(k, getWidth(), getHeight(), getResources().getDisplayMetrics().density); }
        };
        globo.setWillNotDraw(false);
        globo.setOrientation(LinearLayout.VERTICAL);
        globo.setGravity(Gravity.CENTER_VERTICAL);
        globo.setPadding(dp(38), dp(12), dp(24), dp(12));
        titulo = Ui.texto(this, t(G_TITULO[n]), 30, Ui.ACENTO, false);
        TextView d = Ui.texto(this, t(G_DICE[n]), 19, Ui.TEXTO, false);
        for (TextView x : new TextView[]{titulo, d}) { x.setTypeface(Ui.redonda(this)); globo.addView(x); }
        LinearLayout.LayoutParams g = new LinearLayout.LayoutParams(0, dp(118), 1);
        g.leftMargin = dp(8);
        dicen.addView(globo, g);
        raiz.addView(dicen, new LinearLayout.LayoutParams(-1, dp(146)));

        LinearLayout v = new LinearLayout(this);
        v.setGravity(Gravity.CENTER);
        v.setClipChildren(false);
        raiz.addView(v, new LinearLayout.LayoutParams(-1, 0, 1));

        barraGuia = new LinearLayout(this);
        barraGuia.setGravity(Gravity.CENTER_VERTICAL);
        barraGuia.setClipChildren(false);
        TextView c = Ui.texto(this, "\u2665", 26, 0xFFE5484D, false), f = Ui.texto(this, t(G_FRASE[n]), 17, Ui.ACENTO, false);
        f.setTypeface(Ui.redonda(this));
        f.setPadding(dp(10), 0, dp(16), 0);
        barraGuia.addView(c);
        barraGuia.addView(f, new LinearLayout.LayoutParams(0, -2, 1));
        raiz.addView(barraGuia, new LinearLayout.LayoutParams(-1, dp(56)));
        lado = new LinearLayout(this);
        setContentView(raiz);
        return v;
    }

    private Guia.Tarjeta tarjeta(LinearLayout v, int ancho, int alto, View.OnClickListener c) {
        Guia.Tarjeta x = new Guia.Tarjeta(this);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(ancho), dp(alto));
        p.leftMargin = p.rightMargin = dp(5);
        v.addView(x, p);
        if (c == null) { x.setFocusable(false); x.setClickable(false); } else { x.setOnClickListener(c); recordar(x); }
        return x;
    }

    private TextView botonGuia(String s, boolean principal, View.OnClickListener c) {
        final TextView x = Guia.boton(this, s, principal);
        x.setOnClickListener(c);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
        p.leftMargin = dp(10);
        barraGuia.addView(x, p);
        recordar(x);
        final View.OnFocusChangeListener antes = x.getOnFocusChangeListener();
        x.setOnFocusChangeListener(new View.OnFocusChangeListener() { @Override public void onFocusChange(View y, boolean si) { antes.onFocusChange(y, si); ((Runnable) x.getTag()).run(); } });
        return x;
    }

    /** Lo primero que se ve al instalar, antes de crear el PIN. */
    private void bienvenida() {
        // Sin PIN todavía no hay nada que proteger; así las flechas llegan a los botones.
        modo = DENTRO;
        LinearLayout v = pasoGuia(0);
        int[] ic = {R.drawable.i_perfil, R.drawable.i_permisos, R.drawable.i_unamas, R.drawable.i_listo}, no = {R.string.gu_r1, R.string.gu_r2, R.string.gu_r3, R.string.gu_r4}, que = {R.string.gu_t1, R.string.gu_t2, R.string.gu_t3, R.string.gu_t4};
        for (int i = 0; i < 4; i++) {
            Guia.Tarjeta x = tarjeta(v, 206, 176, null).anillo(new Guia.Anillo(this, ic[i]).lleno(Ui.LUZ), 72);
            x.texto(i + 1 + ". " + t(no[i]), 20, false);
            x.texto(t(que[i]), 15, true);
        }
        botonGuia(t(R.string.gu_empezar), true, new Al() { void pulsar() { pedirPin(CREAR); } });
    }

    /** Desde el menú: en el primer paso, Atrás vuelve al menú en vez de cerrar la app. */
    private void repetirGuia() { control.datos.p.edit().putBoolean("guiaRepite", true).apply(); guia(1); }

    private void salirGuia() {
        guia = 0;
        control.datos.p.edit().remove("guia").remove("guiaRepite").apply();
        menu();
    }

    private void guia(int n) {
        guia = n;
        control.datos.p.edit().putInt("guia", n).apply();
        if (n == 1) guiaPerfil(); else if (n == 2) guiaPermisos(); else if (n == 3) guiaTiempos(); else guiaResumen();
    }

    /** Número y unidad para el centro de un anillo: 20 min, 2 h, 1:30 h. */
    private static void enAnillo(Guia.Anillo a, int m, int tope) {
        a.poner(m / (float) tope, m < 60 ? String.valueOf(m) : m % 60 == 0 ? String.valueOf(m / 60) : m / 60 + ":" + (m % 60 < 10 ? "0" : "") + m % 60, m < 60 ? "min" : "h");
    }

    private void guiaPerfil() {
        int p = perfil();
        foco.put("guia1", p < 0 ? 1 : p);
        LinearLayout v = pasoGuia(1);
        for (int i = 0; i < 3; i++) {
            final int k = i;
            int[] x = TIEMPOS[i];
            Guia.Anillo a = new Guia.Anillo(this, R.drawable.i_ver);
            enAnillo(a, x[0], 60);
            Guia.Tarjeta c = tarjeta(v, 274, 214, new Al() { void pulsar() { aplicarPerfil(k); guia(2); } }).anillo(a, 84);
            c.texto(t(PERFILES[i]), 22, false);
            c.dato(R.drawable.i_pausa, t(R.string.gu_despues, Equipo.breve(x[1]))).dato(R.drawable.i_dormir, t(R.string.gu_duerme, reloj(x[2]))).elegida(p == i);
            if (p == i) c.marca(1);
        }
        botonGuia(t(R.string.perfil_no), false, new Al() { void pulsar() { guia(2); } });
    }

    private void guiaPermisos() {
        final boolean completa = Permisos.completa(this), tcl = Permisos.restringe(this), acc = BloqueoService.instancia != null;
        boolean sobre = Permisos.superponer(this), uso = Permisos.uso(this), fondo = Permisos.sinAhorro(this), solo = autoListo(), listo = completa ? acc : sobre && uso, todo = listo && sobre && uso && solo;
        foco.put("guia2", 4);
        LinearLayout v = pasoGuia(2);
        final Al inicio = new Al() { void pulsar() { if (tcl) asistente(); else { pedido = 0; activarInicio(); } } };
        permisoGuia(v, R.drawable.i_tv, R.string.as_sobre, R.string.gu_p1, sobre, "android.settings.action.MANAGE_OVERLAY_PERMISSION", null);
        permisoGuia(v, R.drawable.i_hoy, R.string.as_uso, R.string.gu_p2, uso, Settings.ACTION_USAGE_ACCESS_SETTINGS, null);
        if (completa) permisoGuia(v, R.drawable.i_permisos, R.string.p_acc, R.string.gu_p3, acc, null, new Al() { void pulsar() { consentir(); } });
        else permisoGuia(v, R.drawable.i_rapida, R.string.as_fondo, R.string.gu_p3, fondo, "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS", null);
        permisoGuia(v, R.drawable.i_inicio, R.string.au_titulo, R.string.gu_p4, solo, null, inicio);
        if (todo) botonGuia(t(R.string.gu_continuar), true, new Al() { void pulsar() { guia(3); } });
        else {
            botonGuia(t(R.string.gu_dar), true, inicio);
            botonGuia(t(listo ? R.string.gu_continuar : R.string.gu_sin), false, new Al() { void pulsar() { guia(3); } });
        }
        if (listo) Vigia.iniciar(this);
    }

    private void permisoGuia(LinearLayout v, int icono, int nombre, int para, boolean ok, final String accion, Al c) {
        Guia.Tarjeta x = tarjeta(v, 206, 190, c != null ? c : new Al() { void pulsar() {
            abrir(new Intent(accion).setData(accion.endsWith("OVERLAY_PERMISSION") ? android.net.Uri.parse("package:" + getPackageName()) : null));
        }}).anillo(new Guia.Anillo(this, icono).lleno(ok ? Ui.BIEN : Ui.LUZ), 66).marca(ok ? 1 : 0);
        x.texto(t(nombre), 18, false);
        x.texto(t(para), 15, true);
    }

    private static int otroLimite(int x, int paso) { return x < 0 ? (paso > 0 ? 15 : -1) : x <= 15 && paso < 0 ? -1 : Math.min(720, x + 15 * paso); }

    /** Tarjeta de tiempo: arriba y abajo cambian el valor. tope es el tiempo que llena el anillo. */
    private void tiempoGuia(LinearLayout v, final int icono, final String app, String nombre, final int tope, final Ui.Ajuste a, final java.util.concurrent.Callable<Integer> valor) {
        final Guia.Anillo aro = new Guia.Anillo(this, icono);
        final Guia.Tarjeta x = tarjeta(v, 134, 206, new Al() { void pulsar() { } });
        if (app != null) {
            LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(46), dp(46));
            q.bottomMargin = dp(8);
            x.addView(Ui.Iconos.crear(this, app), q);
        }
        x.anillo(aro, app != null ? 62 : 92);
        final TextView n = x.texto(nombre, 16, false);
        n.setMaxLines(app != null ? 1 : 2);
        final TextView d = app == null ? null : x.texto("", 14, true);
        x.ajuste(a, new Runnable() { @Override public void run() {
            int m;
            try { m = valor.call(); } catch (Exception e) { m = -1; }
            if (m <= 0) aro.poner(0, "", ""); else enAnillo(aro, m, tope);
            if (d != null) d.setText(m < 0 ? t(R.string.sin_limite) : m == 0 ? t(R.string.bloqueada) : t(R.string.gu_al_dia));
            control.datos.guardarConfig(r);
        } });
    }

    private static boolean parejo(int[] d) { for (int x : d) if (x != d[0]) return false; return true; }

    private void guiaTiempos() {
        LinearLayout v = pasoGuia(3);
        int libres = 6;
        if (r.ciclo) {
            tiempoGuia(v, R.drawable.i_ver, null, t(R.string.gu_yt), 60, new Ui.Ajuste() {
                @Override public String texto() { return ""; }
                @Override public void mover(int k) { r.motor.limite = siguiente(SESION, (int) (r.motor.limite / Motor.MIN), k) * Motor.MIN; }
            }, new java.util.concurrent.Callable<Integer>() { @Override public Integer call() { return (int) (r.motor.limite / Motor.MIN); } });
            tiempoGuia(v, R.drawable.i_pausa, null, t(R.string.gu_pausa), 240, new Ui.Ajuste() {
                @Override public String texto() { return ""; }
                @Override public void mover(int k) { r.motor.bloqueo = siguiente(DESCANSO, (int) (r.motor.bloqueo / Motor.MIN), k) * Motor.MIN; }
            }, new java.util.concurrent.Callable<Integer>() { @Override public Integer call() { return (int) (r.motor.bloqueo / Motor.MIN); } });
            libres -= 2;
        }
        // Si cada día tiene su propio tiempo, no se toca aquí: se cambia en su pantalla, para no perderlo.
        if (parejo(r.tv)) {
            tiempoGuia(v, R.drawable.i_tv, null, t(R.string.gu_tv), 240, new Ui.Ajuste() {
                @Override public String texto() { return ""; }
                @Override public void mover(int k) { java.util.Arrays.fill(r.tv, otroLimite(r.tv[0], k)); }
            }, new java.util.concurrent.Callable<Integer>() { @Override public Integer call() { return r.tv[0]; } });
            libres--;
        }
        for (final String p : new java.util.LinkedHashSet<String>(instaladas().values())) {
            if (libres == 0) break;
            // YouTube y las que comparten su límite ya están al inicio; los ajustes del TV se tratan aparte.
            if (control.esYoutube(p) || p.contains("settings") || p.equals(getPackageName()) || (r.limites.containsKey(p) && !parejo(r.limites.get(p)))) continue;
            libres--;
            tiempoGuia(v, R.drawable.i_unamas, p, control.nombre(p), 180, new Ui.Ajuste() {
                @Override public String texto() { return ""; }
                @Override public void mover(int k) {
                    int[] l = r.limites.get(p);
                    int x = otroLimite(l == null ? -1 : l[0], k);
                    if (x < 0) r.limites.remove(p); else r.limites.put(p, new int[]{x, x, x, x, x, x, x});
                }
            }, new java.util.concurrent.Callable<Integer>() { @Override public Integer call() { int[] l = r.limites.get(p); return l == null ? -1 : l[0]; } });
        }
        botonGuia(t(R.string.gu_todas), false, new Al() { void pulsar() { apps(); } });
        TextView sigue = botonGuia(t(R.string.gu_continuar), true, new Al() { void pulsar() { guia(4); } });
        // Desde la última tarjeta, derecha u OK llevan a Continuar.
        sigue.setId(View.generateViewId());
        if (v.getChildCount() > 0) v.getChildAt(v.getChildCount() - 1).setNextFocusRightId(sigue.getId());
    }

    private void guiaResumen() {
        final boolean listo = Permisos.activa(this), solo = control.inicio() == 1 || control.inicio() == 3;
        int p = perfil(), n = r.limites.size();
        foco.put("guia4", listo ? 4 : 1);
        LinearLayout v = pasoGuia(4);
        v.setOrientation(LinearLayout.VERTICAL);
        LinearLayout f = new LinearLayout(this);
        f.setClipChildren(false);
        v.addView(f);
        resumenGuia(f, R.drawable.i_perfil, R.string.gu_r1, t(p < 0 ? R.string.gu_a_mano : PERFILES[p]), 1, new Al() { void pulsar() { guia(1); } });
        resumenGuia(f, R.drawable.i_permisos, R.string.gu_r2, t(listo ? R.string.gu_bien : R.string.gu_faltan), listo ? 1 : 0, new Al() { void pulsar() { guia(2); } });
        resumenGuia(f, R.drawable.i_unamas, R.string.gu_r3, (r.ciclo ? "YouTube " + Equipo.breve((int) (r.motor.limite / Motor.MIN)) : "YouTube: " + t(R.string.sin_limite)) + (n == 0 ? "" : " \u00b7 " + Idioma.n(this, R.plurals.con_limite, n, n)), 1, new Al() { void pulsar() { guia(3); } });
        resumenGuia(f, R.drawable.i_inicio, R.string.au_titulo, t(solo ? R.string.gu_solo_si : R.string.gu_solo_no), solo ? 1 : 2, new Al() { void pulsar() { if (Permisos.restringe(MainActivity.this)) asistente(); else { pedido = 0; activarInicio(); } } });
        int hoy = Reglas.semana(Reglas.div(control.ahora() + r.zona, Reglas.DIA));
        for (int[] g : r.semanal(null)) if (hoy >= g[0] && hoy <= g[1]) {
            TextView x = Ui.texto(this, t(R.string.gu_hoy), 15, Ui.SUAVE, false);
            x.setTypeface(Ui.redonda(this));
            x.setPadding(0, dp(12), 0, dp(6));
            v.addView(x);
            v.addView(new Guia.Dia(this, g[2], g[3]), new LinearLayout.LayoutParams(dp(850), dp(48)));
        }
        botonGuia(t(R.string.gu_probar), listo, new Al() { void pulsar() { if (lista()) { foco.put("guia4", 5); control.finAjustes(); r.motor.bloquear(Motor.MIN); control.guardar(); } } });
        botonGuia(t(R.string.gu_terminar), false, new Al() { void pulsar() {
            salirGuia();
        }});
        if (listo) Vigia.iniciar(this);
    }

    private void resumenGuia(LinearLayout v, int icono, int nombre, String detalle, int marca, Al c) {
        Guia.Tarjeta x = tarjeta(v, 206, 138, c).anillo(new Guia.Anillo(this, icono).lleno(marca == 1 ? Ui.BIEN : marca == 0 ? Ui.FALLA : Ui.LUZ), 46).marca(marca);
        x.texto(t(nombre), 18, false);
        x.texto(detalle, 14, true);
    }

    // ---- Acerca de ----

    private final Runnable alAcerca = new Runnable() { @Override public void run() { acerca(); } };

    private void acerca() {
        LinearLayout v = base("acerca", t(R.string.ac_titulo), t(R.string.lema) + "\n\n" + t(R.string.ac_version, control.version()), alMenu);
        android.widget.ImageView logo = new android.widget.ImageView(this);
        logo.setImageResource(R.mipmap.icono);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(dp(112), dp(112));
        p.topMargin = dp(24);
        lado.addView(logo, p);
        LinearLayout n = new LinearLayout(this);
        n.setGravity(Gravity.CENTER_VERTICAL);
        n.setPadding(dp(20), dp(14), dp(20), dp(14));
        n.setBackground(Ui.caja(this, Ui.TARJETA, 14));
        TextView c = Ui.texto(this, "\u2665", 40, 0xFFE5484D, false);
        c.setPadding(0, 0, dp(18), dp(4));
        n.addView(c);
        TextView nota = Ui.texto(this, t(R.string.ac_nota), 21, Ui.TEXTO, false);
        nota.setTypeface(Ui.redonda(this));
        nota.setLineSpacing(dp(3), 1);
        n.addView(nota, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(-1, -2);
        q.bottomMargin = dp(14);
        v.addView(n, q);
        fila(v, t(R.string.ac_novedades), new Al() { void pulsar() { novedades(); } }).valor(control.version());
        fila(v, t(R.string.rg_titulo), new Al() { void pulsar() { registro(); } });
        fila(v, t(R.string.ac_dev), new Al() { void pulsar() { hoja("desarrollador", R.string.ac_dev, R.string.ac_dev_d); } }).valor(t(R.string.ac_autor));
        fila(v, t(R.string.ac_tec), new Al() { void pulsar() { hoja("tecnologias", R.string.ac_tec, R.string.ac_tec_d); } });
        fila(v, t(R.string.ac_lic), new Al() { void pulsar() { hoja("licencia", R.string.ac_lic, R.string.ac_lic_d); } }).valor("GPL-3.0");
    }

    private Compartir compartir;

    private void dejarDeCompartir() { if (compartir != null) compartir.cerrar(); compartir = null; }

    /** Lo último que anotó la app, y una dirección para leerlo en el celular mientras se vea esta pantalla. */
    private void registro() {
        if (compartir == null) try { compartir = new Compartir(t(R.string.rg_titulo), t(R.string.rg_copiar), t(R.string.rg_copiado), t(R.string.rg_descargar), t(R.string.rg_whatsapp), t(R.string.rg_correo)); } catch (java.io.IOException e) { Registro.error("compartir", e); }
        String ip = Compartir.ip();
        LinearLayout v = base("registro", t(R.string.rg_titulo), t(R.string.rg_d), alAcerca);
        if (compartir != null && ip != null) {
            String u = ip + ":" + compartir.puerto() + "/" + compartir.codigo;
            TextView n = Ui.texto(this, t(R.string.rg_celular), 15, Ui.TEXTO, false);
            n.setPadding(0, dp(12), 0, dp(8));
            lado.addView(n);
            lado.addView(new Ui.CodigoQr(this, "http://" + u), new LinearLayout.LayoutParams(dp(185), dp(185)));
            TextView d = Ui.texto(this, u, 15, Ui.SUAVE, false);
            d.setPadding(0, dp(6), 0, 0);
            lado.addView(d);
        } else {
            TextView n = Ui.texto(this, t(R.string.rg_sinred), 15, Ui.ALERTA, false);
            n.setPadding(0, dp(12), 0, 0);
            lado.addView(n);
        }
        fila(v, t(R.string.rg_tv), new Al() { void pulsar() { traerRegistro(); } }).sub(t(R.string.rg_tv_sub));
        fila(v, t(R.string.rg_borrar), new Al() { void pulsar() { Registro.borrar(); registro(); } });
        java.util.List<String> l = Registro.leer(120);
        if (l.isEmpty()) nota(v, t(R.string.rg_vacio), Ui.SUAVE);
        for (String s : l) {
            TextView x = Ui.texto(this, s, 13, Registro.esProblema(s) ? Ui.ALERTA : Ui.TEXTO, false);
            x.setTypeface(android.graphics.Typeface.MONOSPACE);
            x.setPadding(dp(4), dp(3), dp(4), dp(3));
            v.addView(x);
        }
    }

    /** Copia lo que Android anotó sobre esta app. Necesita la depuración activada. */
    private void traerRegistro() {
        if (dando) return;
        if (!depura(Settings.Global.ADB_ENABLED)) { avisar(t(R.string.as_sin_dep)); return; }
        dando = true;
        avisar(t(R.string.adb_espera));
        new Thread() { @Override public void run() {
            Adb a = null;
            int n = 0;
            try {
                a = control.adb();
                a.conectar(5555, 60000);
                String s = a.orden("logcat -b main,system,events,crash -v time -d | grep -iE 'pe.homelab.tvtimer' | grep -vE 'adbd|appops|grep' | tail -n 60");
                for (String x : s.split("\n")) if (x.trim().length() > 0) { Registro.nota("TV: " + x.trim().substring(0, Math.min(230, x.trim().length()))); n++; }
            } catch (Exception e) { Registro.error("no se pudo leer el registro del TV", e);
            } finally { if (a != null) a.cerrar(); }
            final int total = n;
            runOnUiThread(new Runnable() { @Override public void run() { dando = false; avisar(t(R.string.rg_lineas, String.valueOf(total))); if (clave.equals("registro")) registro(); } });
        }}.start();
    }

    private void hoja(String id, int nombre, int texto) {
        LinearLayout v = base(id, t(nombre), t(R.string.ac_version, control.version()), alAcerca);
        nota(v, t(texto), Ui.TEXTO).setTextSize(18);
    }

    /** Cada elemento es "versión|cambios". El primero debe ser la versión instalada; lo comprueba test/idiomas.py. */
    private void novedades() {
        LinearLayout v = base("novedades", t(R.string.ac_novedades), t(R.string.ac_todas), alAcerca);
        for (String s : Idioma.de(this).getStringArray(R.array.ac_cambios)) {
            int i = s.indexOf('|');
            seccion(v, "TV Timer " + s.substring(0, i));
            nota(v, s.substring(i + 1), Ui.TEXTO).setTextSize(17);
        }
    }

    // ---- Asistente de permisos ----

    /** Depuración, conexión, sobre otras apps, uso, segundo plano e inicio. */
    private final int[] pasos = {-1, -1, -1, -1, -1, -1};
    private static final int[] PASOS = {R.string.as_depura, R.string.as_conecta, R.string.as_sobre, R.string.as_uso, R.string.as_fondo, R.string.p_inicio};
    private final TextView[] marcas = new TextView[6];
    private TextView resultado;
    private String mensaje = "";
    private boolean dando, seguir, confirma;

    private boolean depura(String k) { return Settings.Global.getInt(getContentResolver(), k, 0) == 1; }

    /** Un botón da los permisos por la depuración de este mismo TV y vuelve a leer cada uno para comprobarlo. */
    private void asistente() {
        LinearLayout v = base("asistente", t(R.string.as_titulo), t(R.string.as_d), new Runnable() { @Override public void run() { trasPermiso(); } });
        for (int i = 0; i < 6; i++) {
            marcas[i] = Ui.texto(this, "", 16, Ui.TEXTO, false);
            marcas[i].setPadding(0, dp(i == 0 ? 18 : 5), 0, dp(5));
            lado.addView(marcas[i]);
        }
        confirma = false;
        if (!dando) leerPasos();
        fila(v, t(R.string.as_dar), new Al() { void pulsar() { empezar(); } }).sub(t(R.string.as_dar_sub));
        resultado = nota(v, "", Ui.ACENTO);
        fila(v, t(R.string.as_comprobar), new Al() { void pulsar() { if (depura(Settings.Global.ADB_ENABLED)) trabajar(false); else { mensaje = t(R.string.as_sin_dep); leerPasos(); pintarPasos(); } } }).sub(t(R.string.as_comprobar_sub));
        final Ui.Fila[] re = new Ui.Fila[1];
        re[0] = fila(v, t(R.string.as_reiniciar), new Al() { void pulsar() {
            if (dando) return;
            if (!depura(Settings.Global.ADB_ENABLED)) { mensaje = t(R.string.as_desenchufa); pintarPasos(); return; }
            if (!confirma) { confirma = true; re[0].sub(t(R.string.as_confirma)); return; }
            orden(true);
        }});
        re[0].sub(t(R.string.as_reiniciar_sub));
        if (depura(Settings.Global.ADB_ENABLED)) fila(v, t(R.string.as_apagar), new Al() { void pulsar() { orden(false); } }).sub(t(R.string.as_apagar_sub));
        fila(v, t(R.string.as_ayuda), new Al() { void pulsar() { inicioSolo(); } });
        if (control.alEncender() == 0) nota(v, t(R.string.as_nunca), Ui.ALERTA);
        pintarPasos();
    }

    /** Lo que se puede saber sin conectarse. */
    private void leerPasos() {
        pasos[0] = depura(Settings.Global.ADB_ENABLED) ? Ayudante.SI : Ayudante.NO;
        pasos[2] = Permisos.superponer(this) ? Ayudante.SI : Ayudante.NO;
        pasos[3] = Permisos.uso(this) ? Ayudante.SI : Ayudante.NO;
        pasos[4] = Permisos.sinAhorro(this) ? Ayudante.SI : Ayudante.NO;
    }

    private void pintarPasos() {
        if (!clave.equals("asistente") || resultado == null) return;
        for (int i = 0; i < 6; i++) {
            int p = pasos[i];
            marcas[i].setText((p == Ayudante.SI || p == Ayudante.NO_HACE_FALTA ? "\u2713" : p == Ayudante.NO ? "\u2717" : p == Ayudante.EN_CURSO ? "\u2026" : "\u2013") + "   " + t(PASOS[i]) + (p == Ayudante.NO_HACE_FALTA ? ": " + t(R.string.as_no_aplica) : ""));
            marcas[i].setTextColor(p == Ayudante.NO ? Ui.ALERTA : p == Ayudante.PENDIENTE ? Ui.SUAVE : p == Ayudante.EN_CURSO ? Ui.ACENTO : Ui.TEXTO);
        }
        resultado.setText(mensaje);
        resultado.setVisibility(mensaje.length() == 0 ? View.GONE : View.VISIBLE);
    }

    /** Si falta la depuración, lleva a activarla; al volver, continúa solo. */
    private void empezar() {
        if (dando) return;
        if (depura(Settings.Global.ADB_ENABLED)) { trabajar(true); return; }
        seguir = true;
        boolean des = depura(Settings.Global.DEVELOPMENT_SETTINGS_ENABLED);
        mensaje = t(des ? R.string.as_ve_dep : R.string.as_ve_desa);
        pintarPasos();
        avisar(mensaje);
        abrir(new Intent(des ? Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS : Settings.ACTION_DEVICE_INFO_SETTINGS));
    }

    private void paso(final int i, final int estado) { runOnUiThread(new Runnable() { @Override public void run() { pasos[i] = estado; pintarPasos(); } }); }

    private void trabajar(final boolean dar) {
        if (dando) return;
        dando = true;
        seguir = false;
        leerPasos();
        pasos[1] = Ayudante.EN_CURSO;
        pasos[5] = Ayudante.PENDIENTE;
        mensaje = t(R.string.adb_espera);
        pintarPasos();
        new Thread() { @Override public void run() {
            String s;
            Adb a = null;
            try {
                a = control.adb();
                a.conectar(5555, 60000);
                paso(1, Ayudante.SI);
                paso(5, Ayudante.EN_CURSO);
                String p = getPackageName(), antes = a.orden("appops get " + p);
                int habia = Ayudante.inicio(a, p);
                if (dar) { Ayudante.dar(a, p); SystemClock.sleep(700); }
                int hay = Ayudante.inicio(a, p);
                String ahora = a.orden("appops get " + p);
                paso(5, hay);
                boolean perdido = habia == Ayudante.NO && control.datos.p.getBoolean("inicioDado", false);
                if (dar && hay == Ayudante.SI) control.datos.p.edit().putBoolean("inicioDado", true).apply();
                boolean todo = hay != Ayudante.NO && Permisos.superponer(MainActivity.this) && Permisos.uso(MainActivity.this) && Permisos.sinAhorro(MainActivity.this);
                String log = a.orden("logcat -d -t 4000 | grep TclAppBoot | grep tvtimer | tail -n 1");
                s = t(perdido ? (dar ? R.string.adb_quitado : R.string.as_perdido) : todo ? R.string.as_ok : R.string.as_incompleto)
                        + (hay == Ayudante.NO_HACE_FALTA ? "" : "\n" + t(R.string.adb_cambio, Equipo.permisosInicio(antes), Equipo.permisosInicio(ahora))) + (log.length() == 0 ? "" : "\n" + log.substring(0, Math.min(260, log.length())));
            } catch (Adb.SinPermiso e) { s = t(R.string.adb_negado); paso(1, Ayudante.NO);
            } catch (Exception e) { android.util.Log.w("TVTimer", "adb", e); s = t(R.string.as_puerto) + "\n(" + e.getMessage() + ")"; paso(1, Ayudante.NO);
            } finally { if (a != null) a.cerrar(); }
            terminar(s);
        }}.start();
    }

    private void terminar(final String s) {
        runOnUiThread(new Runnable() { @Override public void run() {
            dando = false;
            mensaje = s;
            leerPasos();
            if (pasos[5] == Ayudante.EN_CURSO) pasos[5] = Ayudante.PENDIENTE;
            pintarPasos();
        }});
    }

    /** Reinicia el TV para comprobar el inicio de verdad, o apaga la depuración al terminar. */
    private void orden(final boolean reinicio) {
        if (dando) return;
        dando = true;
        mensaje = t(reinicio ? R.string.as_reiniciando : R.string.adb_espera);
        pintarPasos();
        new Thread() { @Override public void run() {
            String s;
            Adb a = null;
            try {
                a = control.adb();
                a.conectar(5555, 60000);
                if (reinicio) {
                    control.datos.p.edit().putInt("probando", control.numero()).commit();
                    a.orden("svc power reboot || reboot");
                    SystemClock.sleep(12000);
                    s = t(R.string.as_desenchufa);
                } else {
                    try { a.orden("settings put global adb_enabled 0"); } catch (java.io.IOException e) { /* al apagarse, corta la conexión */ }
                    SystemClock.sleep(500);
                    s = t(depura(Settings.Global.ADB_ENABLED) ? R.string.as_no_apago : R.string.as_apagada);
                }
            } catch (Exception e) { android.util.Log.w("TVTimer", "adb", e); s = t(reinicio ? R.string.as_desenchufa : R.string.as_no_apago);
            } finally { if (a != null) a.cerrar(); }
            terminar(s);
            if (!reinicio) runOnUiThread(new Runnable() { @Override public void run() { if (clave.equals("asistente")) asistente(); } });
        }}.start();
    }

    /** Tras el reinicio de prueba, lo primero que se ve es el resultado. */
    private boolean verPrueba() {
        int de = control.datos.p.getInt("probando", -1), ini = control.inicio();
        avisoAuto = "";
        if (de < 0 || de == control.numero() || ini == 0) return false;
        control.datos.p.edit().remove("probando").apply();
        mensaje = t(ini == 1 ? R.string.as_prueba_si : ini == 3 ? R.string.as_prueba_otra : R.string.as_prueba_no);
        pasos[5] = ini == 1 ? Ayudante.SI : Ayudante.NO;
        asistente();
        return true;
    }

    /** PIN u operación, y dificultad de la operación con un ejemplo. */
    private void acceso() {
        LinearLayout v = base("acceso", t(R.string.acceso), t(R.string.d_acceso), new Runnable() { @Override public void run() { permisos(); } });
        final int[] n = {R.string.acc_pin, R.string.acc_mixto, R.string.acc_op}, d = {R.string.acc_pin_d, R.string.acc_mixto_d, R.string.acc_op_d};
        for (int i = 0; i < 3; i++) {
            final int k = i;
            fila(v, t(n[i]), new Al() { void pulsar() { control.datos.p.edit().putInt("acceso", k).apply(); acceso(); } }).sub(t(d[i])).valor(control.acceso() == i ? "\u2713" : "");
        }
        if (control.acceso() == 0) return;
        seccion(v, t(R.string.dificultad));
        java.util.Random z = new java.util.Random();
        for (int i = 1; i >= 0; i--) {
            final int k = i;
            fila(v, t(i == 1 ? R.string.dif_1 : R.string.dif_0), new Al() { void pulsar() { control.datos.p.edit().putInt("nivelReto", k).apply(); acceso(); } })
                    .sub(Reto.nuevo(z, i).texto).valor(control.nivelReto() == i ? "\u2713" : "");
        }
        nota(v, t(R.string.nota_op), Ui.SUAVE);
    }

    /** Permiso de Android que se acaba de pedir para el inicio automático; 0 si ninguno. */
    private int pedido;
    private String avisoAuto = "";

    /** En un TCL no basta con los permisos de Android: hace falta el suyo, o que ya haya iniciado solo. */
    private boolean autoListo() { return (!Permisos.restringe(this) || control.datos.p.getBoolean("inicioDado", false) || control.inicio() == 1) && Permisos.autoInicio(this) && Permisos.superponer(this) && Permisos.uso(this) && control.alEncender() > 0; }

    /** Para equipos sin restricciones: abre, uno por uno, los permisos de Android que falten. No usa adb. */
    private void activarInicio() {
        android.content.SharedPreferences.Editor e = control.datos.p.edit().putBoolean("autoInicio", true);
        if (control.alEncender() == 0) e.putInt("alEncender", 1);
        e.apply();
        int falta = !Permisos.superponer(this) ? 1 : !Permisos.uso(this) ? 2 : !Permisos.sinAhorro(this) ? 3 : 0;
        // El tercero solo se recomienda: se pide una vez.
        if (falta == 3 && pedido == 3) falta = 0;
        if (falta > 0 && falta != pedido) {
            pedido = falta;
            avisar(t(R.string.au_activa, t(falta == 1 ? R.string.as_sobre : falta == 2 ? R.string.as_uso : R.string.as_fondo)));
            abrir(new Intent(falta == 1 ? "android.settings.action.MANAGE_OVERLAY_PERMISSION" : falta == 2 ? Settings.ACTION_USAGE_ACCESS_SETTINGS : "android.settings.IGNORE_BATTERY_OPTIMIZATION_SETTINGS")
                    .setData(falta == 1 ? android.net.Uri.parse("package:" + getPackageName()) : null));
            return;
        }
        pedido = 0;
        if (falta > 0) avisoAuto = t(R.string.au_falta);
        else {
            Vigia.iniciar(this);
            control.datos.p.edit().putInt("probando", control.numero()).apply();
            avisoAuto = t(Permisos.restringe(this) ? R.string.au_listo_tcl : R.string.au_listo);
        }
        trasPermiso();
    }

    private void apagarInicio() {
        control.datos.p.edit().putBoolean("autoInicio", false).remove("probando").apply();
        avisoAuto = t(R.string.au_apagado);
        permisos();
    }

    private void permiso(LinearLayout v, String s, boolean ok, final String accion) {
        fila(v, s, new Al() { void pulsar() {
            abrir(new Intent(accion).setData(accion.endsWith("OVERLAY_PERMISSION") ? android.net.Uri.parse("package:" + getPackageName()) : null));
        }}).encendido(ok, siNo(ok));
    }

    /** Aviso previo que pide Google Play a las apps que usan Accesibilidad sin ser ayudas técnicas. */
    private void consentir() {
        foco.put("consentir", 1);
        LinearLayout v = base("consentir", t(R.string.acc_t), t(R.string.acc_1), new Runnable() { @Override public void run() { trasPermiso(); } });
        nota(v, t(R.string.acc_2), Ui.TEXTO);
        nota(v, t(R.string.acc_3), Ui.SUAVE);
        fila(v, t(R.string.acc_si), new Al() { void pulsar() { abrir(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } });
        fila(v, t(R.string.acc_no), new Al() { void pulsar() { trasPermiso(); } });
    }

    private EditText campo(LinearLayout v, String pista, String valor, boolean secreto) {
        EditText e = new EditText(this);
        e.setHint(pista);
        e.setText(valor);
        e.setSingleLine(true);
        e.setTextSize(17);
        e.setTextColor(Ui.TEXTO);
        e.setHintTextColor(Ui.SUAVE);
        e.setBackground(Ui.campo(this));
        e.setPadding(dp(20), dp(12), dp(20), dp(12));
        e.setInputType(secreto ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(8);
        v.addView(e, p);
        return e;
    }

    private void servidor() {
        final Enlace x = control.enlace;
        LinearLayout v = base("servidor", t(R.string.servidor), t(R.string.srv_nota), alMenu);
        final TextView est = Ui.texto(this, x.estado(), 16, Ui.TEXTO, true);
        est.setPadding(0, dp(18), 0, 0);
        lado.addView(est);
        fila(v, t(R.string.enviar_t), new Al() { void pulsar() {
            if (!x.activo() && !x.listo()) { avisar(t(R.string.srv_faltan)); return; }
            x.activar(!x.activo());
            servidor();
        }}).encendido(x.activo(), siNo(x.activo()));
        Intent i = getIntent();
        String u = i.getStringExtra("servidor"), d = i.getStringExtra("dispositivo"), k = i.getStringExtra("clave");
        if (u != null) nota(v, t(R.string.srv_adb), Ui.ACENTO);
        final EditText url = campo(v, t(R.string.srv_url), u != null ? u : x.url(), false);
        final EditText dis = campo(v, t(R.string.srv_nombre), d != null ? d : x.dispositivo(), false);
        final EditText cla = campo(v, x.listo() ? t(R.string.srv_clave_ok) : t(R.string.srv_clave), k != null ? k : "", true);
        fila(v, t(R.string.guardar), new Al() { void pulsar() {
            String error = x.configurar(url.getText().toString().trim(), dis.getText().toString().trim(), cla.getText().toString().trim());
            if (error != null) { avisar(error); return; }
            for (String e : new String[]{"servidor", "dispositivo", "clave"}) getIntent().removeExtra(e);
            avisar(t(R.string.guardado));
            servidor();
        }});
        fila(v, t(R.string.enviar_ya), new Al() { void pulsar() {
            if (!x.activo()) { avisar(t(R.string.srv_activa)); return; }
            x.enviar("", 0);
            est.postDelayed(new Runnable() { @Override public void run() { est.setText(x.estado()); } }, 3000);
        }});
        fila(v, t(R.string.srv_borrar), new Al() { void pulsar() { x.borrar(); servidor(); } });
    }

    /** Prueba la pantalla exacta y, si el equipo no la trae, otras cada vez más generales. */
    private void abrir(Intent i) {
        Intent[] l = {i, new Intent(i.getAction()), new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).setData(android.net.Uri.parse("package:" + getPackageName())), new Intent(Settings.ACTION_SETTINGS)};
        for (int n = 0; n < l.length; n++) try {
            ComponentName c = l[n].resolveActivity(getPackageManager());
            if (c != null && Equipo.hueca(c.getPackageName())) continue;
            startActivity(l[n]);
            fuera = SystemClock.elapsedRealtime();
            if (n > 1) avisar(t(R.string.sin_pantalla));
            return;
        } catch (RuntimeException e) { android.util.Log.w("TVTimer", "ajustes " + n, e); }
        avisar(t(R.string.sin_pantalla));
    }
}
