package android.graphics;

import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayDeque;

/** Lo justo de Canvas para dibujar Dibujo.java con Java2D en la vista previa. */
public class Canvas {
    final Graphics2D g;
    final ArrayDeque<AffineTransform> pila = new ArrayDeque<>();
    public static Font fuente = new Font("SansSerif", Font.PLAIN, 10);

    public Canvas(Graphics2D g) {
        this.g = g;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
    }

    private void pintar(Shape s, Paint p) {
        g.setColor(new Color(p.color, true));
        if (p.estilo == Paint.Style.FILL) g.fill(s);
        else {
            g.setStroke(new BasicStroke(p.grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(s);
        }
    }

    public int save() {
        pila.push(g.getTransform());
        return 0;
    }

    public void restore() {
        g.setTransform(pila.pop());
    }

    public void translate(float x, float y) {
        g.translate(x, y);
    }

    public void rotate(float a) {
        g.rotate(Math.toRadians(a));
    }

    public void scale(float x, float y) {
        g.scale(x, y);
    }

    public void scale(float x, float y, float a, float b) {
        g.translate(a, b);
        g.scale(x, y);
        g.translate(-a, -b);
    }

    public void drawCircle(float x, float y, float r, Paint p) {
        pintar(new Ellipse2D.Float(x - r, y - r, 2 * r, 2 * r), p);
    }

    public void drawLine(float a, float b, float c, float d, Paint p) {
        pintar(new Line2D.Float(a, b, c, d), p);
    }

    public void drawRoundRect(RectF r, float x, float y, Paint p) {
        pintar(
                new RoundRectangle2D.Float(
                        r.left, r.top, r.right - r.left, r.bottom - r.top, 2 * x, 2 * y),
                p);
    }

    public void drawArc(RectF r, float i, float b, boolean c, Paint p) {
        pintar(
                new Arc2D.Float(
                        r.left, r.top, r.right - r.left, r.bottom - r.top, -i, -b, Arc2D.OPEN),
                p);
    }

    public void drawPath(Path r, Paint p) {
        pintar(r.p, p);
    }

    public void drawText(String s, float x, float y, Paint p) {
        g.setFont(fuente.deriveFont(p.texto));
        g.setColor(new Color(p.color, true));
        g.drawString(s, x - g.getFontMetrics().stringWidth(s) / 2f, y);
    }
}
