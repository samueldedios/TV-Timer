package android.graphics;

import java.awt.geom.AffineTransform;

public class Matrix {
    final AffineTransform m = new AffineTransform();

    private void despues(AffineTransform x) {
        m.preConcatenate(x);
    }

    public void setTranslate(float x, float y) {
        m.setToTranslation(x, y);
    }

    public void postTranslate(float x, float y) {
        despues(AffineTransform.getTranslateInstance(x, y));
    }

    public void postScale(float x, float y) {
        despues(AffineTransform.getScaleInstance(x, y));
    }

    public void postRotate(float g) {
        despues(AffineTransform.getRotateInstance(Math.toRadians(g)));
    }
}
