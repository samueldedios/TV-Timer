package pe.homelab.tvtimer;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Cuatro casillas; solo muestra el dígito que se está editando. Con mouse o pantalla táctil aparecen los números. */
final class PinVista extends LinearLayout {
    interface Teclado { void tecla(int codigo); }

    final Pin pin = new Pin();
    private final TextView[] c = new TextView[4];
    private final LinearLayout numeros;

    PinVista(Context x, final Teclado t) {
        super(x);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        LinearLayout casillas = new LinearLayout(x);
        for (int i = 0; i < 4; i++) {
            c[i] = new TextView(x);
            c[i].setTextSize(34);
            c[i].setTextColor(Color.WHITE);
            c[i].setGravity(Gravity.CENTER);
            LayoutParams lp = new LayoutParams(Ui.dp(x, 60), Ui.dp(x, 72));
            lp.setMargins(Ui.dp(x, 6), 0, Ui.dp(x, 6), 0);
            casillas.addView(c[i], lp);
        }
        addView(casillas, new LayoutParams(-2, -2));
        numeros = new LinearLayout(x);
        numeros.setVisibility(GONE);
        for (int i = 1; i <= 10; i++) {
            final int n = i % 10;
            TextView b = Ui.texto(x, "" + n, 20, Ui.TEXTO, true);
            b.setGravity(Gravity.CENTER);
            b.setBackground(Ui.boton(x, 0xFF22394A, 0xFF0D171E));
            b.setOnClickListener(new OnClickListener() { @Override public void onClick(View v) { t.tecla(KeyEvent.KEYCODE_0 + n); } });
            b.setFocusable(false);
            LayoutParams lp = new LayoutParams(Ui.dp(x, 46), Ui.dp(x, 42));
            lp.setMargins(Ui.dp(x, 3), Ui.dp(x, 8), Ui.dp(x, 3), 0);
            numeros.addView(b, lp);
        }
        addView(numeros, new LayoutParams(-2, -2));
        pintar();
    }

    /** Hay un mouse, un control con puntero o una pantalla táctil. */
    void puntero() { if (numeros.getVisibility() != VISIBLE) numeros.setVisibility(VISIBLE); }

    void limpiar() { pin.limpiar(); pintar(); }

    /** Devuelve true cuando el PIN está completo. */
    boolean tecla(int k) {
        boolean listo = false;
        if (k >= KeyEvent.KEYCODE_0 && k <= KeyEvent.KEYCODE_9) listo = pin.numero(k - KeyEvent.KEYCODE_0);
        else if (k >= KeyEvent.KEYCODE_NUMPAD_0 && k <= KeyEvent.KEYCODE_NUMPAD_9) listo = pin.numero(k - KeyEvent.KEYCODE_NUMPAD_0);
        else if (k == KeyEvent.KEYCODE_DPAD_UP) pin.tecla(Pin.ARRIBA);
        else if (k == KeyEvent.KEYCODE_DPAD_DOWN) pin.tecla(Pin.ABAJO);
        else if (k == KeyEvent.KEYCODE_DPAD_LEFT) pin.tecla(Pin.IZQ);
        else if (k == KeyEvent.KEYCODE_DPAD_RIGHT) pin.tecla(Pin.DER);
        else if (esOk(k)) listo = pin.tecla(Pin.OK);
        pintar();
        return listo;
    }

    /** OK del control, Enter de un teclado o el botón A de un mando de juego. */
    static boolean esOk(int k) {
        return k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER || k == KeyEvent.KEYCODE_BUTTON_A
                || k == KeyEvent.KEYCODE_BUTTON_SELECT;
    }

    private void pintar() {
        for (int i = 0; i < 4; i++) {
            boolean activo = i == pin.pos;
            c[i].setText(activo ? "" + pin.d[i] : i < pin.pos ? "\u2022" : "");
            GradientDrawable g = new GradientDrawable();
            // La casilla activa es clara con número oscuro: se lee aunque el TV tenga el brillo muy alto.
            g.setColor(activo ? Ui.LUZ : 0xFF1B3242);
            c[i].setTextColor(activo ? Ui.TINTA : Color.WHITE);
            g.setCornerRadius(Ui.dp(getContext(), 10));
            g.setStroke(Ui.dp(getContext(), 2), activo ? 0xFFFFFFFF : 0xFF3A5568);
            c[i].setBackground(g);
        }
    }
}
