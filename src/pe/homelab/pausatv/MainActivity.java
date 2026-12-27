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
    private static final String[] DIAS = {"Lunes", "Martes", "Miércoles", "Jueves", "Viernes", "Sábado", "Domingo"};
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
        LinearLayout v = base(m == ENTRAR ? "Ingresa el PIN" : m == CREAR ? "Crea un PIN de padres" : "Repite el PIN", null);
        pin = new PinVista(this);
        v.addView(pin);
        texto(v, "Arriba y abajo cambian el número. OK avanza.", 16, 0xFFB9CCD8);
    }

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        int k = e.getKeyCode();
        boolean util = PinVista.esOk(k) || (k >= KeyEvent.KEYCODE_DPAD_UP && k <= KeyEvent.KEYCODE_DPAD_RIGHT)
                || (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9)
                || (k >= KeyEvent.KEYCODE_NUMPAD_0 && k <= KeyEvent.KEYCODE_NUMPAD_9);
        if (modo == DENTRO || !util) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN) {
            if (SystemClock.elapsedRealtime() < esperaHasta) titulo.setText("Demasiados intentos. Espera un minuto.");
            else if (pin.tecla(k)) completo(pin.pin.valor());
        }
        return true;
    }

    private void completo(String s) {
        if (modo == CREAR) { nuevo = s; pedirPin(CONFIRMAR); return; }
        if (modo == CONFIRMAR) {
            if (s.equals(nuevo)) { control.datos.ponerPin(s); entrar(); }
            else { pedirPin(CREAR); titulo.setText("No coinciden. Crea el PIN otra vez"); }
            return;
        }
        if (control.datos.pinCorrecto(s)) { fallos = 0; entrar(); return; }
        pin.limpiar();
        titulo.setText("PIN incorrecto");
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
        final Runnable pintar = new Runnable() { @Override public void run() { t[0].setText(nombre + ": " + x.texto()); } };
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

    private static String limite(int m) {
        return m < 0 ? "sin límite" : m == 0 ? "bloqueada" : Motor.texto(m * Motor.MIN);
    }

    private static String reloj(int m) { return String.format(java.util.Locale.ROOT, "%02d:%02d", m / 60, m % 60); }

    // ---- Menú ----

    private void menu() {
        LinearLayout v = base("Pausa TV", null);
        boolean ok = BloqueoService.instancia != null;
        texto(v, ok ? "Protección activa" : "Protección INACTIVA: actívala en Permisos", 18, ok ? 0xFF9BE3B0 : 0xFFFF9B85);
        boton(v, "Hoy de un vistazo", new Al() { void pulsar() { hoy(); } });
        boton(v, "Límites por app", new Al() { void pulsar() { apps(); } });
        boton(v, "Tiempo total de TV", new Al() { void pulsar() { semana("Tiempo total de TV", null, 0, alMenu); } });
        boton(v, "YouTube: sesión y descanso", new Al() { void pulsar() { ciclo(); } });
        boton(v, "Hora de dormir", new Al() { void pulsar() { dormir(); } });
        boton(v, r.unaMas > 0 ? "Cancelar \u201cun programa más\u201d (" + Motor.texto(r.unaMas) + ")" : "Un programa más y se bloquea", new Al() { void pulsar() {
            if (r.unaMas > 0) { r.unaMas = 0; control.guardar(); menu(); } else unaMas();
        }});
        boton(v, "Bloquear el TV ahora", new Al() { void pulsar() {
            if (BloqueoService.instancia == null) { avisar("Primero activa Pausa TV en Permisos"); return; }
            r.unaMas = 0;
            r.manual = true;
            control.guardar();
        }});
        boton(v, "Shorts y canales de YouTube", new Al() { void pulsar() { contenido(); } });
        boton(v, "Medición en mi servidor", new Al() { void pulsar() { servidor(); } });
        boton(v, "Permisos y PIN", new Al() { void pulsar() { permisos(); } });
    }

    private void hoy() {
        LinearLayout v = base("Hoy de un vistazo", alMenu);
        long t = control.ahora();
        int lim = r.tv[r.hoy(t)];
        texto(v, "TV: " + Motor.texto(r.usadoTv) + " usados" + (lim < 0 ? "" : ", quedan " + Motor.texto(Math.max(0, lim * Motor.MIN + r.bonoTv - r.usadoTv))), 22, Color.WHITE);
        if (r.ciclo) texto(v, "YouTube: " + Motor.texto(Math.max(0, r.motor.limite - r.motor.usado)) + " antes del descanso", 20, Color.WHITE);
        HashSet<String> ps = new HashSet<String>(r.usado.keySet());
        ps.addAll(r.limites.keySet());
        for (String p : ps) {
            long u = Reglas.de(r.usado, p);
            int l = r.limiteApp(t, p);
            if ((u < Motor.MIN && l < 0) || p.equals(getPackageName())) continue;
            Integer k = r.pausas.get(p);
            texto(v, control.nombre(p) + ": " + Motor.texto(u) + " usados"
                    + (l < 0 ? "" : l == 0 ? ", bloqueada" : ", quedan " + Motor.texto(Math.max(0, l * Motor.MIN + Reglas.de(r.bono, p) - u)))
                    + (k == null ? "" : ", " + k + (k == 1 ? " pausa" : " pausas")), 18, 0xFFB9CCD8);
        }
        texto(v, "Se reinicia a las " + reloj(r.reinicio * 60), 16, 0xFFB9CCD8);
        boton(v, "Volver", new Al() { void pulsar() { menu(); } }).requestFocus();
    }

    private void apps() {
        LinearLayout v = base("Límites por app", alMenu);
        long t = control.ahora();
        for (Map.Entry<String, String> e : instaladas().entrySet()) {
            final String p = e.getValue();
            final String nombre = control.nombre(p);
            boton(v, nombre + "  \u00b7  hoy: " + limite(r.limiteApp(t, p)), new Al() { void pulsar() {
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
        boton(v, "Horario: " + (f == 1 ? "igual todos los días" : f == 2 ? "semana y fin de semana" : "cada día"), new Al() { void pulsar() {
            int nueva = f % 3 + 1;
            if (nueva == 1) for (int i = 1; i < 7; i++) s[i] = s[0];
            control.datos.guardarConfig(r);
            semana(nombre, p, nueva, atras);
        }}).requestFocus();
        if (f == 1) dia(v, "Cada día", p, s, 0, 6);
        else if (f == 2) { dia(v, "Lunes a viernes", p, s, 0, 4); dia(v, "Sábado y domingo", p, s, 5, 6); }
        else for (int i = 0; i < 7; i++) dia(v, DIAS[i], p, s, i, i);
        texto(v, "De 15 en 15 minutos. En cero queda " + (p == null ? "bloqueado el TV." : "bloqueada."), 16, 0xFFB9CCD8);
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
        LinearLayout v = base("YouTube: sesión y descanso", alMenu);
        texto(v, "Al terminar la sesión se bloquea todo el TV hasta que pase el descanso.", 16, 0xFFB9CCD8);
        boton(v, r.ciclo ? "Activado" : "Desactivado", new Al() { void pulsar() {
            r.ciclo = !r.ciclo;
            r.motor.liberar();
            control.datos.guardarConfig(r);
            ciclo();
        }}).requestFocus();
        if (!r.ciclo) return;
        fila(v, "Sesión", new Valor() {
            @Override public String texto() { return Motor.texto(r.motor.limite); }
            @Override public void mover(int k) { r.motor.limite = siguiente(SESION, (int) (r.motor.limite / Motor.MIN), k) * Motor.MIN; }
        });
        fila(v, "Descanso", new Valor() {
            @Override public String texto() { return Motor.texto(r.motor.bloqueo); }
            @Override public void mover(int k) { r.motor.bloqueo = siguiente(DESCANSO, (int) (r.motor.bloqueo / Motor.MIN), k) * Motor.MIN; }
        });
        boton(v, "Probar bloqueo de 1 minuto", new Al() { void pulsar() {
            if (BloqueoService.instancia == null) avisar("Primero activa Pausa TV en Permisos");
            else { r.motor.bloquear(Motor.MIN); control.guardar(); }
        }});
        boton(v, "Poner la sesión en cero", new Al() { void pulsar() { r.motor.liberar(); control.guardar(); avisar("Listo"); } });
    }

    private void dormir() {
        LinearLayout v = base("Hora de dormir", alMenu);
        String[] g = {"Noches de domingo a jueves", "Noches de viernes y sábado"};
        for (int i = 0; i < 2; i++) {
            final int k = i;
            texto(v, g[i], 20, 0xFFFFC857);
            fila(v, "Se apaga", new Valor() {
                @Override public String texto() { return r.duerme[k] < 0 ? "nunca" : reloj(r.duerme[k]); }
                @Override public void mover(int p) {
                    int x = r.duerme[k] < 0 ? (p > 0 ? 17 * 60 : -1) : r.duerme[k] + 15 * p;
                    r.duerme[k] = x < 17 * 60 ? -1 : Math.min(x, 23 * 60 + 45);
                }
            });
            fila(v, "Abre", new Valor() {
                @Override public String texto() { return reloj(r.despierta[k]); }
                @Override public void mover(int p) { r.despierta[k] = Math.max(240, Math.min(720, r.despierta[k] + 15 * p)); }
            });
        }
    }

    private void unaMas() {
        LinearLayout v = base("Un programa más", alMenu);
        texto(v, "Al terminar, el TV se bloquea hasta que ingreses el PIN.", 16, 0xFFB9CCD8);
        for (final int m : UNA_MAS) boton(v, Motor.texto(m * Motor.MIN), new Al() { void pulsar() {
            if (BloqueoService.instancia == null) { avisar("Primero activa Pausa TV en Permisos"); return; }
            r.unaMas = m * Motor.MIN;
            control.guardar();
            finish();
        }});
    }

    private void contenido() {
        LinearLayout v = base("Shorts y canales de YouTube", alMenu);
        if (!Permisos.avisos(this)) texto(v, "Falta el acceso a notificaciones. Actívalo en Permisos.", 18, 0xFFFF9B85);
        boton(v, "Shorts: " + (control.sinShorts ? "bloqueados" : "permitidos"), new Al() { void pulsar() {
            control.datos.p.edit().putBoolean("sinShorts", !control.sinShorts).apply();
            control.cargarContenido();
            contenido();
        }}).requestFocus();
        final int m = control.modoCanales;
        boton(v, "Canales: " + (m == 0 ? "todos permitidos" : m == 1 ? "bloquear los marcados" : "permitir solo los marcados"), new Al() { void pulsar() {
            control.datos.p.edit().putInt("modoCanales", (m + 1) % 3).apply();
            control.cargarContenido();
            contenido();
        }});
        if (m == 0) return;
        texto(v, control.vistos.isEmpty() ? "Aún no hay canales. Aparecen aquí después de verlos en este TV." : "Canales vistos en este TV", 16, 0xFFB9CCD8);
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
        LinearLayout v = base("Permisos y PIN", alMenu);
        final boolean acc = BloqueoService.instancia != null;
        boton(v, (acc ? "\u2713  " : "\u25cb  ") + "Accesibilidad (obligatorio)", new Al() { void pulsar() { consentir(); } });
        permiso(v, "Mostrar sobre otras apps (respaldo)", Permisos.superponer(this), "android.settings.action.MANAGE_OVERLAY_PERMISSION");
        permiso(v, "Acceso a uso (respaldo)", Permisos.uso(this), Settings.ACTION_USAGE_ACCESS_SETTINGS);
        permiso(v, "Notificaciones (Shorts, canales y pausas)", Permisos.avisos(this), "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS");
        final boolean admin = Permisos.admin(this);
        boton(v, (admin ? "\u2713  " : "\u25cb  ") + "Dificultar la desinstalación (opcional)", new Al() { void pulsar() {
            ComponentName c = new ComponentName(MainActivity.this, Admin.class);
            if (admin) { ((DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE)).removeActiveAdmin(c); avisar("Desactivado"); menu(); }
            else abrir(new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, c));
        }});
        fila(v, "El día se reinicia a las", new Valor() {
            @Override public String texto() { return reloj(r.reinicio * 60); }
            @Override public void mover(int p) { r.reinicio = Math.max(0, Math.min(12, r.reinicio + p)); }
        });
        boton(v, "Cambiar PIN", new Al() { void pulsar() { pedirPin(CREAR); } });
    }

    /** Aviso previo que pide Google Play a las apps que usan Accesibilidad sin ser ayudas técnicas. */
    private void consentir() {
        LinearLayout v = base("Uso de Accesibilidad", new Runnable() { @Override public void run() { permisos(); } });
        texto(v, "Pausa TV usa el servicio de Accesibilidad para:", 20, Color.WHITE);
        texto(v, "\u2022 saber qué app está en pantalla y medir su tiempo\n\u2022 mostrar la pantalla de bloqueo\n\u2022 leer las teclas del control remoto solo durante un bloqueo, para el PIN", 18, 0xFFB9CCD8).setGravity(Gravity.START);
        texto(v, "No lee lo que escribes ni el contenido de otras apps. Los datos quedan en el TV, salvo que actives el envío a tu propio servidor.", 18, 0xFFB9CCD8);
        boton(v, "Acepto, abrir Accesibilidad", new Al() { void pulsar() { abrir(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)); } });
        boton(v, "Ahora no", new Al() { void pulsar() { permisos(); } }).requestFocus();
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
        LinearLayout v = base("Medición en mi servidor", alMenu);
        texto(v, "Envía cada minuto el tiempo por app, los límites, las pausas y los bloqueos. No envía títulos ni canales.", 16, 0xFFB9CCD8);
        final TextView est = texto(v, x.estado(), 18, Color.WHITE);
        boton(v, x.activo() ? "Envío activado" : "Envío desactivado", new Al() { void pulsar() {
            if (!x.activo() && !x.listo()) { avisar("Primero guarda la dirección, el nombre y la clave"); return; }
            x.activar(!x.activo());
            servidor();
        }}).requestFocus();
        Intent i = getIntent();
        String u = i.getStringExtra("servidor"), d = i.getStringExtra("dispositivo"), k = i.getStringExtra("clave");
        if (u != null) texto(v, "Datos recibidos por adb. Revísalos y pulsa Guardar.", 18, 0xFFFFC857);
        final EditText url = campo(v, "Dirección: http://192.168.1.50:8088", u != null ? u : x.url(), false);
        final EditText dis = campo(v, "Nombre de este TV: sala", d != null ? d : x.dispositivo(), false);
        final EditText cla = campo(v, x.listo() ? "Clave guardada. Escribe otra para cambiarla" : "Clave del dispositivo", k != null ? k : "", true);
        boton(v, "Guardar", new Al() { void pulsar() {
            String error = x.configurar(url.getText().toString().trim(), dis.getText().toString().trim(), cla.getText().toString().trim());
            if (error != null) { avisar(error); return; }
            for (String e : new String[]{"servidor", "dispositivo", "clave"}) getIntent().removeExtra(e);
            avisar("Guardado");
            servidor();
        }});
        boton(v, "Enviar ahora", new Al() { void pulsar() {
            if (!x.activo()) { avisar("Activa el envío primero"); return; }
            x.enviar("", 0);
            est.postDelayed(new Runnable() { @Override public void run() { est.setText(x.estado()); } }, 3000);
        }});
        boton(v, "Borrar conexión", new Al() { void pulsar() { x.borrar(); servidor(); } });
    }

    private void permiso(LinearLayout v, String s, boolean ok, final String accion) {
        boton(v, (ok ? "\u2713  " : "\u25cb  ") + s, new Al() { void pulsar() { abrir(new Intent(accion)); } });
    }

    private void abrir(Intent i) {
        try { startActivity(i); }
        catch (RuntimeException e) { avisar("Este TV no tiene esa pantalla. Usa configurar-tv desde una PC."); }
    }
}
