package pe.homelab.pausatv;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.InputType;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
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
    private int modo, fallos;
    private long esperaHasta;
    private String nuevo;
    private PinVista pin;
    private TextView titulo;
    private Runnable volver;

    /** Acción de un botón. */
    private abstract static class Al implements View.OnClickListener {
        abstract void pulsar();
        @Override public void onClick(View v) { pulsar(); }
    }

    /** Valor que se cambia con los botones menos y más. */
    private interface Valor { String texto(); void mover(int paso); }

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        control = Control.de(this);
        r = control.reglas;
        Vigia.iniciar(this);
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); }

    @Override protected void onStart() {
        super.onStart();
        pedirPin(control.datos.hayPin() ? ENTRAR : CREAR);
    }

    @Override public void onBackPressed() {
        if (modo == DENTRO && volver != null) volver.run(); else super.onBackPressed();
    }

    // ---- PIN ----

    private void pedirPin(int m) {
        modo = m;
        LinearLayout v = base(m == ENTRAR ? t(R.string.pin_ingresa) : m == CREAR ? t(R.string.pin_crea) : t(R.string.pin_repite), null);
        pin = new PinVista(this);
        v.addView(pin);
        texto(v, t(R.string.ayuda_pin), 16, 0xFFB9CCD8);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean util = PinVista.esOk(k) || (k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT)
                || (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9)
                || (k >= KeyEvent.KEYCODE_NUMPAD_0 && k <= KeyEvent.KEYCODE_NUMPAD_9);
        if (modo == DENTRO || !util) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            if (SystemClock.elapsedRealtime() < esperaHasta) titulo.setText(t(R.string.pin_intentos));
            else if (pin.tecla(k)) completo(pin.pin.valor());
        }
        return true;
    }

    private void completo(String s) {
        if (modo == CREAR) { nuevo = s; pedirPin(CONFIRMAR); return; }
        if (modo == CONFIRMAR) {
            if (s.equals(nuevo)) { control.datos.ponerPin(s); entrar(); }
            else { pedirPin(CREAR); titulo.setText(t(R.string.pin_distintos)); }
            return;
        }
        if (control.datos.pinCorrecto(s)) { fallos = 0; entrar(); return; }
        pin.limpiar();
        titulo.setText(t(R.string.pin_mal));
        if (++fallos >= 5) { fallos = 0; esperaHasta = SystemClock.elapsedRealtime() + 60000; }
    }

    private void entrar() { control.aceptarHora(); modo = DENTRO; if (getIntent().hasExtra("servidor")) servidor(); else menu(); }

    // ---- Piezas de pantalla ----

    private final Runnable alMenu = new Runnable() { @Override public void run() { menu(); } };

    private LinearLayout base(String t, Runnable atras) {
        volver = atras;
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setGravity(Gravity.CENTER);
        v.setPadding(dp(48), dp(28), dp(48), dp(28));
        ScrollView s = new ScrollView(this);
        s.setFillViewport(true);
        s.setBackgroundColor(0xFF0F2230);
        s.addView(v);
        setContentView(s);
        titulo = texto(v, t, 28, 0xFFFFC857);
        return v;
    }

    private int dp(int x) { return (int) (x * getResources().getDisplayMetrics().density); }

    private TextView texto(LinearLayout v, String s, int sp, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(8), dp(6), dp(8), dp(6));
        v.addView(t);
        return t;
    }

    private Button boton(LinearLayout v, String s, int ancho, View.OnClickListener c) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(18);
        b.setOnClickListener(c);
        v.addView(b, new LinearLayout.LayoutParams(dp(ancho), -2));
        return b;
    }

    private Button boton(LinearLayout v, String s, View.OnClickListener c) { return boton(v, s, 520, c); }

    private void fila(LinearLayout v, final String nombre, final Valor x) {
        LinearLayout f = new LinearLayout(this);
        f.setGravity(Gravity.CENTER);
        v.addView(f);
        final TextView[] t = new TextView[1];
        final Runnable pintar = new Runnable() { @Override public void run() { t[0].setText(t(R.string.fila, nombre, x.texto())); } };
        boton(f, "\u2212", 64, new Al() { void pulsar() { x.mover(-1); control.datos.guardarConfig(r); pintar.run(); } });
        t[0] = texto(f, "", 20, Color.WHITE);
        t[0].setWidth(dp(440));
        boton(f, "+", 64, new Al() { void pulsar() { x.mover(1); control.datos.guardarConfig(r); pintar.run(); } });
        pintar.run();
    }

    private void avisar(String s) { Toast.makeText(this, s, Toast.LENGTH_LONG).show(); }

    private static int siguiente(int[] op, int actual, int paso) {
        int i = 0;
        while (i < op.length - 1 && op[i] < actual) i++;
        return op[Math.max(0, Math.min(op.length - 1, i + paso))];
    }

    private String t(int id, Object... v) { return Idioma.t(this, id, v); }
    private String dur(long ms) { return Idioma.duracion(this, ms); }

    private String limite(int m) {
        return m < 0 ? t(R.string.sin_limite) : m == 0 ? t(R.string.bloqueada) : dur(m * Motor.MIN);
    }

    private static String reloj(int m) { return String.format(java.util.Locale.ROOT, "%02d:%02d", m / 60, m % 60); }

    // ---- Menú ----

    private void menu() {
        LinearLayout v = base(t(R.string.app), null);
        boolean ok = Permisos.activa(this);
        texto(v, ok ? t(R.string.activa) : t(R.string.inactiva), 18, ok ? 0xFF9BE3B0 : 0xFFFF9B85);
        boton(v, t(R.string.hoy), new Al() { void pulsar() { hoy(); } });
        boton(v, t(R.string.limites_app), new Al() { void pulsar() { apps(); } });
        boton(v, t(R.string.total_tv), new Al() { void pulsar() { semana(t(R.string.total_tv), null, 0, alMenu); } });
        boton(v, t(R.string.yt_sesion), new Al() { void pulsar() { ciclo(); } });
        boton(v, t(R.string.hora_dormir), new Al() { void pulsar() { dormir(); } });
        boton(v, r.unaMas > 0 ? t(R.string.una_mas_cancelar, dur(r.unaMas)) : t(R.string.una_mas), new Al() { void pulsar() {
            if (r.unaMas > 0) { r.unaMas = 0; control.guardar(); menu(); } else unaMas();
        }});
        boton(v, t(R.string.bloquear_ya), new Al() { void pulsar() {
            if (!Permisos.activa(MainActivity.this)) { avisar(t(R.string.activa_primero)); return; }
            r.unaMas = 0;
            r.manual = true;
            control.guardar();
        }});
        if (Permisos.completa(this)) boton(v, t(R.string.shorts_canales), new Al() { void pulsar() { contenido(); } });
        boton(v, t(R.string.servidor), new Al() { void pulsar() { servidor(); } });
        boton(v, idiomaActual(), new Al() { void pulsar() { idiomas(); } });
        boton(v, t(R.string.permisos_pin), new Al() { void pulsar() { permisos(); } });
    }

    private String idiomaActual() {
        int i = java.util.Arrays.asList(Idioma.CODIGOS).indexOf(Idioma.elegido(this));
        return t(R.string.fila, t(R.string.idioma), i <= 0 ? t(R.string.idioma_auto) : Idioma.NOMBRES[i]);
    }

    private void idiomas() {
        LinearLayout v = base(t(R.string.idioma), alMenu);
        String e = Idioma.elegido(this);
        for (int i = 0; i < Idioma.CODIGOS.length; i++) {
            final String k = Idioma.CODIGOS[i];
            Button b = boton(v, (k.equals(e) ? "\u2713  " : "\u25cb  ") + (i == 0 ? t(R.string.idioma_auto) : Idioma.NOMBRES[i]), new Al() { void pulsar() {
                Idioma.elegir(MainActivity.this, k);
                Vigia.iniciar(MainActivity.this);
                idiomas();
            }});
            if (k.equals(e)) b.requestFocus();
        }
    }

    private void hoy() {
        LinearLayout v = base(t(R.string.hoy), alMenu);
        long t = control.ahora();
        int lim = r.tv[r.hoy(t)];
        texto(v, t(R.string.r_usado, "TV", dur(r.usadoTv)) + (lim < 0 ? "" : ", " + t(R.string.r_quedan, dur(Math.max(0, lim * Motor.MIN + r.bonoTv - r.usadoTv)))), 22, Color.WHITE);
        if (r.ciclo) texto(v, t(R.string.antes_descanso, dur(Math.max(0, r.motor.limite - r.motor.usado))), 20, Color.WHITE);
        HashSet<String> ps = new HashSet<String>(r.usado.keySet());
        ps.addAll(r.limites.keySet());
        for (String p : ps) {
            long u = Reglas.de(r.usado, p);
            int l = r.limiteApp(t, p);
            if ((u < Motor.MIN && l < 0) || p.equals(getPackageName())) continue;
            Integer k = r.pausas.get(p);
            texto(v, t(R.string.r_usado, control.nombre(p), dur(u))
                    + (l < 0 ? "" : ", " + (l == 0 ? t(R.string.bloqueada) : t(R.string.r_quedan, dur(Math.max(0, l * Motor.MIN + Reglas.de(r.bono, p) - u)))))
                    + (k == null ? "" : ", " + Idioma.n(this, R.plurals.pausas, k, k)), 18, 0xFFB9CCD8);
        }
        texto(v, t(R.string.reinicia, reloj(r.reinicio * 60)), 16, 0xFFB9CCD8);
        boton(v, t(R.string.volver), new Al() { void pulsar() { menu(); } }).requestFocus();
    }

    private void apps() {
        LinearLayout v = base(t(R.string.limites_app), alMenu);
        final long ahora = control.ahora();
        for (Map.Entry<String, String> e : instaladas().entrySet()) {
            final String p = e.getValue();
            final String nombre = control.nombre(p);
            boton(v, t(R.string.app_hoy, nombre, limite(r.limiteApp(ahora, p))), new Al() { void pulsar() {
                semana(nombre, p, 0, new Runnable() { @Override public void run() { apps(); } });
            }});
        }
    }

    /** Etiqueta -> paquete, en orden alfabético. */
    private TreeMap<String, String> instaladas() {
        TreeMap<String, String> m = new TreeMap<String, String>();
        List<String> ps = new ArrayList<String>(r.limites.keySet());
        for (String c : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER})
            for (ResolveInfo i : getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(c), 0))
                ps.add(i.activityInfo.packageName);
        for (String p : new String[]{"com.android.tv.settings", "com.android.settings"})
            try { getPackageManager().getApplicationInfo(p, 0); ps.add(p); } catch (PackageManager.NameNotFoundException e) { /* no está */ }
        for (String p : ps) if (!p.equals(getPackageName())) m.put(control.nombre(p).toLowerCase() + " " + p, p);
        return m;
    }

    /** p == null edita el tiempo total. forma: 0 automático, 1 igual, 2 semana y fin de semana, 3 cada día. */
    private void semana(final String nombre, final String p, int forma, final Runnable atras) {
        int[] g = p == null ? r.tv : r.limites.get(p);
        final int[] s = g == null ? new int[]{-1, -1, -1, -1, -1, -1, -1} : g;
        if (forma == 0) {
            boolean lv = s[0] == s[1] && s[1] == s[2] && s[2] == s[3] && s[3] == s[4], fs = s[5] == s[6];
            forma = !lv || !fs ? 3 : s[4] == s[5] ? 1 : 2;
        }
        final int f = forma;
        LinearLayout v = base(nombre, atras);
        boton(v, t(f == 1 ? R.string.horario_1 : f == 2 ? R.string.horario_2 : R.string.horario_3), new Al() { void pulsar() {
            int nueva = f % 3 + 1;
            if (nueva == 1) for (int i = 1; i < 7; i++) s[i] = s[0];
            control.datos.guardarConfig(r);
            semana(nombre, p, nueva, atras);
        }}).requestFocus();
        if (f == 1) dia(v, t(R.string.cada_dia), p, s, 0, 6);
        else if (f == 2) { dia(v, t(R.string.lun_vie), p, s, 0, 4); dia(v, t(R.string.sab_dom), p, s, 5, 6); }
        else for (int i = 0; i < 7; i++) dia(v, Idioma.de(this).getStringArray(R.array.dias)[i], p, s, i, i);
        texto(v, t(p == null ? R.string.nota_tv : R.string.nota_app), 16, 0xFFB9CCD8);
    }

    private void dia(LinearLayout v, String nombre, final String p, final int[] s, final int a, final int b) {
        fila(v, nombre, new Valor() {
            @Override public String texto() { return limite(s[a]); }
            @Override public void mover(int paso) {
                int x = s[a] < 0 ? (paso > 0 ? 0 : -1) : s[a] == 0 && paso < 0 ? -1 : Math.min(720, s[a] + 15 * paso);
                for (int i = a; i <= b; i++) s[i] = x;
                if (p == null) return;
                boolean hay = false;
                for (int d : s) hay |= d >= 0;
                if (hay) r.limites.put(p, s); else r.limites.remove(p);
            }
        });
    }

    private void ciclo() {
        LinearLayout v = base(t(R.string.yt_sesion), alMenu);
        texto(v, t(R.string.ciclo_nota), 16, 0xFFB9CCD8);
        boton(v, r.ciclo ? t(R.string.activado) : t(R.string.desactivado), new Al() { void pulsar() {
            r.ciclo = !r.ciclo;
            r.motor.liberar();
            control.datos.guardarConfig(r);
            ciclo();
        }}).requestFocus();
        if (!r.ciclo) return;
        fila(v, t(R.string.sesion), new Valor() {
            @Override public String texto() { return dur(r.motor.limite); }
            @Override public void mover(int k) { r.motor.limite = siguiente(SESION, (int) (r.motor.limite / Motor.MIN), k) * Motor.MIN; }
        });
        fila(v, t(R.string.descanso), new Valor() {
            @Override public String texto() { return dur(r.motor.bloqueo); }
            @Override public void mover(int k) { r.motor.bloqueo = siguiente(DESCANSO, (int) (r.motor.bloqueo / Motor.MIN), k) * Motor.MIN; }
        });
        boton(v, t(R.string.probar), new Al() { void pulsar() {
            if (!Permisos.activa(MainActivity.this)) avisar(t(R.string.activa_primero));
            else { r.motor.bloquear(Motor.MIN); control.guardar(); }
        }});
        boton(v, t(R.string.sesion_cero), new Al() { void pulsar() { r.motor.liberar(); control.guardar(); avisar(t(R.string.listo)); } });
    }

    private void dormir() {
        LinearLayout v = base(t(R.string.hora_dormir), alMenu);
        String[] g = {t(R.string.noches_semana), t(R.string.noches_finde)};
        for (int i = 0; i < 2; i++) {
            final int k = i;
            texto(v, g[i], 20, 0xFFFFC857);
            fila(v, t(R.string.se_apaga), new Valor() {
                @Override public String texto() { return r.duerme[k] < 0 ? t(R.string.nunca) : reloj(r.duerme[k]); }
                @Override public void mover(int p) {
                    int x = r.duerme[k] < 0 ? (p > 0 ? 17 * 60 : -1) : r.duerme[k] + 15 * p;
                    r.duerme[k] = x < 17 * 60 ? -1 : Math.min(x, 23 * 60 + 45);
                }
            });
            fila(v, t(R.string.abre), new Valor() {
                @Override public String texto() { return reloj(r.despierta[k]); }
                @Override public void mover(int p) { r.despierta[k] = Math.max(240, Math.min(720, r.despierta[k] + 15 * p)); }
            });
        }
    }

    private void unaMas() {
        LinearLayout v = base(t(R.string.una_mas_t), alMenu);
        texto(v, t(R.string.una_mas_nota), 16, 0xFFB9CCD8);
        for (final int m : UNA_MAS) boton(v, dur(m * Motor.MIN), new Al() { void pulsar() {
            if (!Permisos.activa(MainActivity.this)) { avisar(t(R.string.activa_primero)); return; }
            r.unaMas = m * Motor.MIN;
            control.guardar();
            finish();
        }});
    }

    private void contenido() {
        LinearLayout v = base(t(R.string.shorts_canales), alMenu);
        if (!Permisos.avisos(this)) texto(v, t(R.string.falta_notif), 18, 0xFFFF9B85);
        boton(v, t(control.sinShorts ? R.string.shorts_no : R.string.shorts_si), new Al() { void pulsar() {
            control.datos.p.edit().putBoolean("sinShorts", !control.sinShorts).apply();
            control.cargarContenido();
            contenido();
        }}).requestFocus();
        final int m = control.modoCanales;
        boton(v, t(m == 0 ? R.string.canales_0 : m == 1 ? R.string.canales_1 : R.string.canales_2), new Al() { void pulsar() {
            control.datos.p.edit().putInt("modoCanales", (m + 1) % 3).apply();
            control.cargarContenido();
            contenido();
        }});
        if (m == 0) return;
        texto(v, control.vistos.isEmpty() ? t(R.string.canales_vacio) : t(R.string.canales_vistos), 16, 0xFFB9CCD8);
        for (final String c : control.vistos) {
            final Button[] b = new Button[1];
            b[0] = boton(v, marca(c), new Al() { void pulsar() {
                if (!control.canales.remove(c)) control.canales.add(c);
                control.datos.p.edit().putStringSet("canales", new HashSet<String>(control.canales)).apply();
                b[0].setText(marca(c));
            }});
        }
    }

    private String marca(String c) { return (control.canales.contains(c) ? "\u2611  " : "\u2610  ") + c; }

    private void permisos() {
        LinearLayout v = base(t(R.string.permisos_pin), alMenu);
        final boolean acc = BloqueoService.instancia != null;
        if (Permisos.completa(this)) boton(v, (acc ? "\u2713  " : "\u25cb  ") + t(R.string.p_acc), new Al() { void pulsar() { consentir(); } });
        final boolean completa = Permisos.completa(this);
        permiso(v, t(completa ? R.string.p_sobre : R.string.p_sobre_ob), Permisos.superponer(this), "android.settings.action.MANAGE_OVERLAY_PERMISSION");
        permiso(v, t(completa ? R.string.p_uso : R.string.p_uso_ob), Permisos.uso(this), Settings.ACTION_USAGE_ACCESS_SETTINGS);
        if (completa) permiso(v, t(R.string.p_notif), Permisos.avisos(this), "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
        final boolean admin = Permisos.admin(this);
        if (completa) boton(v, (admin ? "\u2713  " : "\u25cb  ") + t(R.string.p_admin), new Al() { void pulsar() {
            ComponentName c = new ComponentName(MainActivity.this, Admin.class);
            if (admin) { ((DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE)).removeActiveAdmin(c); avisar(t(R.string.listo)); menu(); }
            else abrir(new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, c));
        }});
        fila(v, t(R.string.reinicio_dia), new Valor() {
            @Override public String texto() { return reloj(r.reinicio * 60); }
            @Override public void mover(int p) { r.reinicio = Math.max(0, Math.min(12, r.reinicio + p)); }
        });
        boton(v, t(R.string.cambiar_pin), new Al() { void pulsar() { pedirPin(CREAR); } });
    }

    /** Aviso previo que pide Google Play a las apps que usan Accesibilidad sin ser ayudas técnicas. */
    private void consentir() {
        LinearLayout v = base(t(R.string.acc_t), new Runnable() { @Override public void run() { permisos(); } });
        texto(v, t(R.string.acc_1), 20, Color.WHITE);
        texto(v, t(R.string.acc_2), 18, 0xFFB9CCD8).setGravity(Gravity.START);
        texto(v, t(R.string.acc_3), 18, 0xFFB9CCD8);
        boton(v, t(R.string.acc_si), new Al() { void pulsar() { abrir(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } });
        boton(v, t(R.string.acc_no), new Al() { void pulsar() { permisos(); } }).requestFocus();
    }

    private EditText campo(LinearLayout v, String pista, String valor, boolean secreto) {
        EditText e = new EditText(this);
        e.setHint(pista);
        e.setText(valor);
        e.setSingleLine(true);
        e.setTextSize(18);
        e.setInputType(secreto ? InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD
                : InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_URI);
        v.addView(e, new LinearLayout.LayoutParams(dp(520), -2));
        return e;
    }

    private void servidor() {
        final Enlace x = control.enlace;
        LinearLayout v = base(t(R.string.servidor), alMenu);
        texto(v, t(R.string.srv_nota), 16, 0xFFB9CCD8);
        final TextView est = texto(v, x.estado(), 18, Color.WHITE);
        boton(v, x.activo() ? t(R.string.srv_on) : t(R.string.srv_off), new Al() { void pulsar() {
            if (!x.activo() && !x.listo()) { avisar(t(R.string.srv_faltan)); return; }
            x.activar(!x.activo());
            servidor();
        }}).requestFocus();
        Intent i = getIntent();
        String u = i.getStringExtra("servidor"), d = i.getStringExtra("dispositivo"), k = i.getStringExtra("clave");
        if (u != null) texto(v, t(R.string.srv_adb), 18, 0xFFFFC857);
        final EditText url = campo(v, t(R.string.srv_url), u != null ? u : x.url(), false);
        final EditText dis = campo(v, t(R.string.srv_nombre), d != null ? d : x.dispositivo(), false);
        final EditText cla = campo(v, x.listo() ? t(R.string.srv_clave_ok) : t(R.string.srv_clave), k != null ? k : "", true);
        boton(v, t(R.string.guardar), new Al() { void pulsar() {
            String error = x.configurar(url.getText().toString().trim(), dis.getText().toString().trim(), cla.getText().toString().trim());
            if (error != null) { avisar(error); return; }
            for (String e : new String[]{"servidor", "dispositivo", "clave"}) getIntent().removeExtra(e);
            avisar(t(R.string.guardado));
            servidor();
        }});
        boton(v, t(R.string.enviar_ya), new Al() { void pulsar() {
            if (!x.activo()) { avisar(t(R.string.srv_activa)); return; }
            x.enviar("", 0);
            est.postDelayed(new Runnable() { @Override public void run() { est.setText(x.estado()); } }, 3000);
        }});
        boton(v, t(R.string.srv_borrar), new Al() { void pulsar() { x.borrar(); servidor(); } });
    }

    private void permiso(LinearLayout v, String s, boolean ok, final String accion) {
        boton(v, (ok ? "\u2713  " : "\u25cb  ") + s, new Al() { void pulsar() { abrir(new Intent(accion).setData(accion.endsWith("OVERLAY_PERMISSION") ? android.net.Uri.parse("package:" + getPackageName()) : null)); } });
    }

    private void abrir(Intent i) {
        try { startActivity(i); }
        catch (RuntimeException e) {
            if (i.getData() != null) { abrir(new Intent(i.getAction())); return; }
            avisar(t(R.string.sin_pantalla));
        }
    }
}
