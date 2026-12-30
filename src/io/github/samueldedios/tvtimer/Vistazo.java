// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;

/**
 * Lo que un padre quiere saber antes de poner su PIN. A la izquierda, cómo entrar desde el celular.
 * Bajo el PIN, cómo va el día y cómo está el TV: protección, servidor y versión. También lo ven los
 * niños: no lleva códigos ni cuentas.
 */
final class Vistazo extends Pantalla {
    private static final int GRIS = 0xFF9BB6C6;

    /** Una pastilla del estado: un círculo de color con su dibujo y una frase corta. */
    private final class Pastilla {
        private final ImageView dibujo;
        private final TextView dato;

        Pastilla(LinearLayout fila, int icono) {
            LinearLayout f = new LinearLayout(act);
            f.setGravity(Gravity.CENTER_VERTICAL);
            dibujo = new ImageView(act);
            dibujo.setImageResource(icono);
            dibujo.setColorFilter(0xFF0F2230);
            dibujo.setPadding(dp(4), dp(4), dp(4), dp(4));
            LinearLayout.LayoutParams d = new LinearLayout.LayoutParams(dp(22), dp(22));
            d.rightMargin = dp(7);
            f.addView(dibujo, d);
            dato = corta("", 14, Ui.TEXTO, false);
            f.addView(dato);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, -2);
            p.leftMargin = p.rightMargin = dp(9);
            fila.addView(f, p);
        }

        void poner(int color, String s) {
            GradientDrawable o = new GradientDrawable();
            o.setShape(GradientDrawable.OVAL);
            o.setColor(color);
            dibujo.setBackground(o);
            cambiar(dato, s);
        }
    }

    private Pastilla proteccion, servidor, version;

    Vistazo(MainActivity act) {
        super(act);
    }

    private TextView corta(String s, int n, int color, boolean gruesa) {
        TextView x = Ui.texto(act, s, n, color, gruesa);
        x.setSingleLine(true);
        x.setEllipsize(TextUtils.TruncateAt.END);
        return x;
    }

    /** Sin cambiar el texto no se vuelve a medir la pantalla. */
    private static void cambiar(TextView v, String s) {
        if (!s.contentEquals(v.getText())) v.setText(s);
    }

    /** Cómo está el TV, en una línea al pie. */
    void estado(LinearLayout v) {
        LinearLayout f = new LinearLayout(act);
        f.setGravity(Gravity.CENTER);
        f.setPadding(0, dp(14), 0, 0);
        v.addView(f, new LinearLayout.LayoutParams(-1, -2));
        proteccion = new Pastilla(f, R.drawable.i_permisos);
        servidor = new Pastilla(f, R.drawable.i_web);
        version = new Pastilla(f, R.drawable.i_unamas);
        refrescar();
    }

    /** Se llama cada segundo: el servidor puede responder mientras se ve la pantalla. */
    void refrescar() {
        if (proteccion == null) return;
        boolean ok = Permisos.activa(act), libre = reglas.suspendida(control.ahora());
        proteccion.dibujo.setImageResource(
                ok && !libre ? R.drawable.i_candado : R.drawable.i_candado_abierto);
        if (ok && libre) {
            proteccion.poner(Ui.FALLA, t(R.string.su_estado, control.horaTexto(reglas.suspendido)));
        } else {
            proteccion.poner(
                    ok ? Ui.BIEN : Ui.FALLA, t(ok ? R.string.activa : R.string.pi_inactiva));
        }
        Panel p = control.panel;
        switch (p.salud()) {
            case Panel.ENVIA:
                servidor.poner(Ui.BIEN, t(R.string.pi_envia, p.cuando()));
                break;
            case Panel.FALLA:
                servidor.poner(Ui.FALLA, t(R.string.pi_no_envia, p.cuando()));
                break;
            case Panel.ESPERA:
                servidor.poner(Ui.LUZ, t(R.string.pi_espera));
                break;
            default:
                servidor.poner(GRIS, t(R.string.pi_sin_servidor));
        }
        Actualizador a = Actualizador.de(act);
        if (a.hay()) {
            version.poner(Ui.LUZ, t(R.string.pi_nueva, a.nueva.nombre));
        } else {
            version.poner(
                    a.esDesarrollo() ? GRIS : Ui.BIEN,
                    control.version() + (a.esDesarrollo() ? " " + t(R.string.up_desarrollo) : ""));
        }
    }

    /**
     * En el panel izquierdo, cómo abrir el control web desde el celular: un código QR grande, para
     * leerlo desde el sofá, el nombre fijo y la IP. Es solo la dirección, sin el código que cambia
     * la contraseña.
     */
    void celular() {
        String ip = control.mando.abierto() ? Compartir.ip() : null;
        if (ip == null) {
            TextView n = Ui.texto(act, t(R.string.pi_sin_web), 15, Ui.SUAVE, false);
            n.setPadding(0, dp(14), 0, 0);
            act.lado.addView(n);
            return;
        }
        String u = ip + ":" + Web.PUERTO;
        LinearLayout hueco = new LinearLayout(act), f = new LinearLayout(act);
        hueco.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 0, 1);
        p.topMargin = dp(10);
        act.lado.addView(hueco, p);
        f.setOrientation(LinearLayout.VERTICAL);
        f.setGravity(Gravity.CENTER_HORIZONTAL);
        f.setBackground(Ui.caja(act, Ui.TARJETA, 20));
        f.setPadding(dp(14), dp(12), dp(14), dp(12));
        hueco.addView(f, new LinearLayout.LayoutParams(-1, -2));
        TextView h = Ui.texto(act, t(R.string.pi_celular), 17, Ui.TEXTO, true),
                d = Ui.texto(act, t(R.string.pi_apunta), 14, Ui.SUAVE, false),
                n = corta(control.mando.direccionFija(), 16, Ui.ACENTO, true),
                i = corta(u, 14, Ui.SUAVE, false);
        for (TextView x : new TextView[] {h, d, n, i}) x.setGravity(Gravity.CENTER);
        f.addView(h);
        f.addView(d);
        // Va la IP: no todos los celulares entienden ".local".
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(206), dp(206));
        q.topMargin = q.bottomMargin = dp(10);
        f.addView(new Ui.CodigoQr(act, "http://" + u), q);
        f.addView(n);
        f.addView(i);
    }

    /** El día en cuatro tarjetas, debajo del PIN. */
    void hoy(LinearLayout v) {
        String quien = control.nombreDelNino();
        TextView h =
                Ui.texto(
                        act,
                        quien.isEmpty() ? t(R.string.pi_hoy) : t(R.string.pi_hoy_n, quien),
                        15,
                        Ui.SUAVE,
                        false);
        h.setPadding(0, dp(4), 0, dp(6));
        h.setGravity(Gravity.CENTER);
        v.addView(h);
        LinearLayout f = new LinearLayout(act);
        v.addView(f, new LinearLayout.LayoutParams(-1, -2));

        long a = control.ahora();
        int lim = reglas.tv[reglas.hoy(a)], noche = reglas.cierraHoy(a);
        long tope = lim * Motor.MIN + reglas.bonoTv;
        tarjeta(
                f,
                R.drawable.i_hoy,
                R.string.pi_visto,
                breve(reglas.usadoTv),
                lim < 0 ? t(R.string.sin_limite) : queda(tope - reglas.usadoTv),
                lim < 0 ? -1 : tope <= 0 ? 1 : reglas.usadoTv / (float) tope);
        if (reglas.ciclo && reglas.motor.restante > 0) {
            tarjeta(
                    f,
                    R.drawable.i_youtube,
                    R.string.pi_youtube,
                    t(R.string.descanso),
                    queda(reglas.motor.restante),
                    1);
        } else if (reglas.ciclo) {
            tarjeta(
                    f,
                    R.drawable.i_youtube,
                    R.string.pi_youtube,
                    breve(reglas.motor.usado),
                    queda(reglas.motor.limite - reglas.motor.usado),
                    reglas.motor.usado / (float) reglas.motor.limite);
        }
        tarjeta(
                f,
                R.drawable.i_dormir,
                R.string.pi_dormir,
                noche < 0 ? t(R.string.pr_sin_hora) : MainActivity.reloj(noche),
                noche < 0 ? "" : t(R.string.pi_se_apaga),
                -1);
        String mas = masUsada();
        if (mas != null) {
            tarjeta(
                    f,
                    R.drawable.i_apps,
                    R.string.pi_mas_usada,
                    control.nombre(mas),
                    breve(Reglas.de(reglas.usado, mas)),
                    -1);
        }
    }

    private static String breve(long ms) {
        return Equipo.breve((int) (ms / Motor.MIN));
    }

    private String queda(long ms) {
        return t(R.string.r_quedan, breve(Math.max(0, ms)));
    }

    private String masUsada() {
        String r = null;
        long mayor = Motor.MIN - 1;
        for (Map.Entry<String, Long> e : reglas.usado.entrySet()) {
            if (e.getValue() <= mayor || e.getKey().equals(act.getPackageName())) continue;
            r = e.getKey();
            mayor = e.getValue();
        }
        return r;
    }

    private void tarjeta(
            LinearLayout fila, int icono, int titulo, String dato, String detalle, float parte) {
        LinearLayout c = new LinearLayout(act), arriba = new LinearLayout(act);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(Ui.caja(act, Ui.TARJETA, 14));
        c.setPadding(dp(12), dp(10), dp(10), dp(10));
        arriba.setGravity(Gravity.CENTER_VERTICAL);
        ImageView x = new ImageView(act);
        x.setImageResource(icono);
        x.setColorFilter(Ui.ACENTO);
        LinearLayout.LayoutParams i = new LinearLayout.LayoutParams(dp(16), dp(16));
        i.rightMargin = dp(6);
        arriba.addView(x, i);
        arriba.addView(corta(t(titulo), 13, Ui.SUAVE, false));
        c.addView(arriba);
        c.addView(corta(dato, 18, Ui.TEXTO, true));
        c.addView(corta(detalle, 13, Ui.SUAVE, false));
        if (parte >= 0) {
            LinearLayout.LayoutParams b = new LinearLayout.LayoutParams(-1, dp(6));
            b.topMargin = dp(6);
            c.addView(new Ui.Barra(act, parte), b);
        }
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -1, 1);
        p.leftMargin = p.rightMargin = dp(4);
        fila.addView(c, p);
    }
}
