package android.graphics;

import java.awt.geom.*;

public class Path {
    public enum Direction {
        CW
    }

    final Path2D.Float p = new Path2D.Float(Path2D.WIND_NON_ZERO);

    public void moveTo(float x, float y) {
        p.moveTo(x, y);
    }

    public void close() {
        p.closePath();
    }

    public void transform(Matrix t) {
        p.transform(t.m);
    }

    public void reset() {
        p.reset();
    }

    public void lineTo(float x, float y) {
        p.lineTo(x, y);
    }

    public void quadTo(float a, float b, float c, float d) {
        p.quadTo(a, b, c, d);
    }

    public void cubicTo(float a, float b, float c, float d, float e, float f) {
        p.curveTo(a, b, c, d, e, f);
    }

    public void addOval(RectF r, Direction d) {
        p.append(new Ellipse2D.Float(r.left, r.top, r.right - r.left, r.bottom - r.top), false);
    }

    public void addRoundRect(RectF r, float x, float y, Direction d) {
        p.append(
                new RoundRectangle2D.Float(
                        r.left, r.top, r.right - r.left, r.bottom - r.top, 2 * x, 2 * y),
                false);
    }
}
