// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.graphics.drawable.GradientDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Map;

/**
 * Lo que un padre quiere saber antes de poner su PIN. A la izquierda, cómo está el TV: protección,
 * servidor, versión y cómo entrar desde el celular. Bajo el PIN, cómo va el día. También lo ven los
 * niños: no lleva códigos ni cuentas.
 */
final class Vistazo extends Pantalla {
    private static final int GRIS = 0xFF9BB6C6;

    /** Una línea del estado: un círculo de color con su dibujo, qué es y cómo está. */
    private final class Linea {
        private final ImageView dibujo;
        private final TextView dato, detalle;

        Linea(int icono, int titulo) {
            LinearLayout f = new LinearLayout(act), c = new LinearLayout(act);
            f.setGravity(Gravity.CENTER_VERTICAL);
            dibujo = new ImageView(act);
            dibujo.setImageResource(icono);
            dibujo.setColorFilter(0xFF0F2230);
            dibujo.setPadding(dp(8), dp(8), dp(8), dp(8));
            LinearLayout.LayoutParams d = new LinearLayout.LayoutParams(dp(36), dp(36));
            d.rightMargin = dp(12);
            f.addView(dibujo, d);
            c.setOrientation(LinearLayout.VERTICAL);
            c.addView(corta(t(titulo), 13, Ui.SUAVE, false));
            dato = corta("", 16, Ui.TEXTO, true);
            detalle = Ui.texto(act, "", 13, Ui.SUAVE, false);
            detalle.setMaxLines(2);
            detalle.setEllipsize(TextUtils.TruncateAt.END);
            c.addView(dato);
            c.addView(detalle);
            f.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
            p.topMargin = dp(12);
            act.lado.addView(f, p);
        }

        void poner(int color, String s, String mas) {
            GradientDrawable o = new GradientDrawable();
            o.setShape(GradientDrawable.OVAL);
            o.setColor(color);
            dibujo.setBackground(o);
            cambiar(dato, s);
            cambiar(detalle, mas);
            detalle.setVisibility(mas.length() == 0 ? View.GONE : View.VISIBLE);
        }
    }

    private Linea proteccion, servidor, version;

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

    /** El panel izquierdo. */
    void estado() {
        proteccion = new Linea(R.drawable.i_permisos, R.string.pi_proteccion);
        servidor = new Linea(R.drawable.i_web, R.string.pi_servidor);
        version = new Linea(R.drawable.i_unamas, R.string.pi_version);
        refrescar();
        celular();
    }

    /** Se llama cada segundo: el servidor puede responder mientras se ve la pantalla. */
    void refrescar() {
        if (proteccion == null) return;
        boolean ok = Permisos.activa(act);
        if (ok && reglas.suspendida(control.ahora())) {
            proteccion.poner(
                    Ui.LUZ, t(R.string.su_estado, control.horaTexto(reglas.suspendido)), "");
        } else {
            proteccion.poner(
                    ok ? Ui.BIEN : Ui.FALLA,
                    t(ok ? R.string.pi_activa : R.string.pi_inactiva),
                    ok ? "" : t(R.string.pi_inactiva_d));
        }
        Panel p = control.panel;
        switch (p.salud()) {
            case Panel.ENVIA:
                servidor.poner(Ui.BIEN, t(R.string.pi_envia), p.estado());
                break;
            case Panel.FALLA:
                servidor.poner(Ui.FALLA, t(R.string.pi_no_envia), p.estado());
                break;
            case Panel.ESPERA:
                servidor.poner(Ui.LUZ, t(R.string.pi_espera), "");
                break;
            default:
                servidor.poner(GRIS, t(R.string.pi_sin_servidor), t(R.string.pi_sin_servidor_d));
        }
        Actualizador a = Actualizador.de(act);
        boolean nueva = a.hay();
        version.poner(
                nueva ? Ui.LUZ : a.esDesarrollo() ? GRIS : Ui.BIEN,
                control.version() + (a.esDesarrollo() ? " " + t(R.string.up_desarrollo) : ""),
                nueva ? t(R.string.up_hay, a.nueva.nombre) : "");
    }

    /**
     * Cómo abrir el control web desde el celular: el código QR, el nombre fijo y la IP. Es solo la
     * dirección, sin el código que cambia la contraseña.
     */
    private void celular() {
        String ip = control.mando.abierto() ? Compartir.ip() : null;
        if (ip == null) return;
        String u = ip + ":" + Web.PUERTO;
        LinearLayout hueco = new LinearLayout(act),
                f = new LinearLayout(act),
                c = new LinearLayout(act);
        // El alto lo pone lo que quede libre: si es poco, el código se achica.
        hueco.setGravity(Gravity.BOTTOM);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, 0, 1);
        p.topMargin = dp(12);
        act.lado.addView(hueco, p);
        f.setGravity(Gravity.CENTER_VERTICAL);
        f.setBackground(Ui.caja(act, Ui.TARJETA, 18));
        f.setPadding(dp(10), dp(10), dp(12), dp(10));
        hueco.addView(f, new LinearLayout.LayoutParams(-1, -2));
        // Va la IP: no todos los celulares entienden ".local".
        LinearLayout.LayoutParams q = new LinearLayout.LayoutParams(dp(104), -2);
        q.rightMargin = dp(14);
        f.addView(new Ui.CodigoQr(act, "http://" + u), q);
        c.setOrientation(LinearLayout.VERTICAL);
        f.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        c.addView(Ui.texto(act, t(R.string.pi_celular), 14, Ui.SUAVE, false));
        // Un nombre largo se parte antes de ".local", y no en cualquier letra.
        String fija = control.mando.direccionFija().replace(".local", "\u200b.local");
        c.addView(Ui.texto(act, fija, 15, Ui.TEXTO, true));
        c.addView(Ui.texto(act, u, 14, Ui.SUAVE, false));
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
        int lim = reglas.tv[reglas.hoy(a)], noche = reglas.duermeHoy(a);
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
