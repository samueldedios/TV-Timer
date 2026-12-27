package pe.homelab.tvtimer;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.KeyEvent;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Cuatro casillas; solo muestra el dígito que se está editando. */
final class PinVista extends LinearLayout {
    final Pin pin = new Pin();
    private final TextView[] c = new TextView[4];

    PinVista(Context x) {
        super(x);
        setGravity(Gravity.CENTER);
        float dp = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 4; i++) {
            c[i] = new TextView(x);
            c[i].setTextSize(34);
            c[i].setTextColor(Color.WHITE);
            c[i].setGravity(Gravity.CENTER);
            LayoutParams lp = new LayoutParams((int) (60 * dp), (int) (72 * dp));
            lp.setMargins((int) (6 * dp), 0, (int) (6 * dp), 0);
            addView(c[i], lp);
        }
        pintar();
    }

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

    static boolean esOk(int k) {
        return k == KeyEvent.KEYCODE_DPAD_CENTER || k == KeyEvent.KEYCODE_ENTER || k == KeyEvent.KEYCODE_NUMPAD_ENTER;
    }

    private void pintar() {
        float dp = getResources().getDisplayMetrics().density;
        for (int i = 0; i < 4; i++) {
            boolean activo = i == pin.pos;
            c[i].setText(activo ? "" + pin.d[i] : i < pin.pos ? "\u2022" : "");
            GradientDrawable g = new GradientDrawable();
            // La casilla activa es clara con número oscuro: se lee aunque el TV tenga el brillo muy alto.
            g.setColor(activo ? Ui.LUZ : 0xFF1B3242);
            c[i].setTextColor(activo ? Ui.TINTA : Color.WHITE);
            g.setCornerRadius(10 * dp);
            g.setStroke((int) (2 * dp), activo ? 0xFFFFFFFF : 0xFF3A5568);
            c[i].setBackground(g);
        }
    }
}
