package android.graphics;

public class Paint {
    public static final int ANTI_ALIAS_FLAG = 1;

    public enum Style {
        FILL,
        STROKE
    }

    public enum Cap {
        ROUND
    }

    public enum Join {
        ROUND
    }

    public enum Align {
        CENTER
    }

    int color;
    Style estilo = Style.FILL;
    float grosor, texto;

    public Paint(int f) {}

    public void setColor(int c) {
        color = c;
    }

    public void setStyle(Style s) {
        estilo = s;
    }

    public void setStrokeCap(Cap c) {}

    public void setStrokeJoin(Join j) {}

    public void setStrokeWidth(float g) {
        grosor = g;
    }

    public void setTextAlign(Align a) {}

    public void setTextSize(float t) {
        texto = t;
    }

    public Typeface setTypeface(Typeface t) {
        return t;
    }
}
