// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package pe.homelab.tvtimer;

import android.accessibilityservice.AccessibilityService;
import android.graphics.Bitmap;
import android.os.Build;
import android.os.SystemClock;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Miniaturas de lo que se ve, solo si un adulto las activa y solo mientras una app reproduce algo.
 * La imagen la da Accesibilidad (edición completa, Android 11) o {@link Espejo}. Si el TV entrega
 * la imagen en negro, como pasa con video protegido, usa la carátula que publica la propia app.
 */
final class Capturas {
    private static final int ANCHO = 480, ALTO = 270, OSCURO = 14;
    private static final long CADA = 5 * Reglas.MIN, TOPE = 60L << 20;

    /** Un video nuevo se captura cuando ya empezó, no en la presentación. */
    private static final long ASENTAR = 20000;

    /** Recibe la imagen de la pantalla, o null si no se pudo. */
    interface Receptor {
        void imagen(Bitmap b);
    }

    private final Control control;
    private final File carpeta;
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private String titulo = "";
    private long cambio, tomada;
    private boolean faltaTitulo;
    String ultima = "";
    private byte[] enVivo;
    private long tomadaVivo;

    Capturas(Control control) {
        this.control = control;
        carpeta = new File(control.contexto.getFilesDir(), "capturas");
    }

    boolean activas() {
        return control.datos.prefs.getBoolean("capturas", false)
                && (Permisos.completa(control.contexto) || Espejo.vivo());
    }

    /** Se llama cada segundo mientras algo suena en la app visible. */
    void mirar(String nuevo, Bitmap caratula) {
        long e = SystemClock.elapsedRealtime();
        if (!titulo.equals(nuevo)) {
            titulo = nuevo;
            cambio = e;
            faltaTitulo = true;
        }
        boolean toca = tomada == 0 || e - tomada >= CADA;
        if (e - cambio >= ASENTAR && (toca || (faltaTitulo && e - tomada >= Reglas.MIN))) {
            tomar(caratula);
        }
    }

    /** Pide una captura para el historial. Falso si este TV no puede. */
    boolean tomar(final Bitmap caratula) {
        if (!puede() && caratula == null) return false;
        tomada = SystemClock.elapsedRealtime();
        faltaTitulo = false;
        pedir(
                new Receptor() {
                    @Override
                    public void imagen(Bitmap b) {
                        guardar(b == null || negra(b) ? caratula : b);
                    }
                });
        return true;
    }

    /** Hay de dónde sacar la imagen de la pantalla. */
    boolean puede() {
        return porAccesibilidad() || Espejo.vivo();
    }

    private static boolean porAccesibilidad() {
        return Build.VERSION.SDK_INT >= 30 && BloqueoService.instancia != null;
    }

    /** Esta edición, en este Android, necesita el permiso para ver la pantalla. */
    boolean necesitaEspejo() {
        return Build.VERSION.SDK_INT < 30 || !Permisos.completa(control.contexto);
    }

    /**
     * La pantalla de ahora en JPEG, para la vista en vivo. No se guarda en ningún lado. Vacío si el
     * TV entrega la imagen en negro; null si no hay imagen. Espera, así que nunca desde el hilo
     * principal.
     */
    synchronized byte[] vivo() throws InterruptedException {
        // Android limita a una por segundo; dos personas mirando comparten la misma.
        if (enVivo != null && SystemClock.elapsedRealtime() - tomadaVivo < 1000) return enVivo;
        final AtomicReference<Bitmap> r = new AtomicReference<Bitmap>();
        final CountDownLatch llego = new CountDownLatch(1);
        pedir(
                new Receptor() {
                    @Override
                    public void imagen(Bitmap b) {
                        r.set(b);
                        llego.countDown();
                    }
                });
        if (!llego.await(4, TimeUnit.SECONDS) || r.get() == null) return null;
        tomadaVivo = SystemClock.elapsedRealtime();
        enVivo = negra(r.get()) ? new byte[0] : jpeg(r.get(), 60);
        return enVivo;
    }

    private void pedir(final Receptor receptor) {
        if (!porAccesibilidad()) {
            if (!Espejo.pedir(receptor)) receptor.imagen(null);
            return;
        }
        try {
            final Class<?> aviso =
                    Class.forName(
                            "android.accessibilityservice.AccessibilityService$TakeScreenshotCallback");
            Object respuesta =
                    Proxy.newProxyInstance(
                            aviso.getClassLoader(),
                            new Class<?>[] {aviso},
                            new InvocationHandler() {
                                @Override
                                public Object invoke(Object p, Method m, Object[] a) {
                                    if (m.getName().equals("onSuccess")) {
                                        receptor.imagen(imagen(a[0]));
                                    } else if (m.getName().equals("onFailure")) {
                                        Registro.nota("captura negada, motivo " + a[0]);
                                        receptor.imagen(null);
                                    } else if (m.getName().equals("hashCode")) {
                                        return System.identityHashCode(p);
                                    } else if (m.getName().equals("equals")) {
                                        return p == a[0];
                                    } else if (m.getName().equals("toString")) {
                                        return "Capturas";
                                    }
                                    return null;
                                }
                            });
            AccessibilityService.class
                    .getMethod("takeScreenshot", int.class, Executor.class, aviso)
                    .invoke(BloqueoService.instancia, 0, hilo, respuesta);
        } catch (Exception e) {
            Registro.error("captura", e);
            receptor.imagen(null);
        }
    }

    /** La imagen llega en memoria de la GPU: se copia, se reduce y se suelta enseguida. */
    private static Bitmap imagen(Object resultado) {
        try {
            Object g = resultado.getClass().getMethod("getHardwareBuffer").invoke(resultado),
                    c = resultado.getClass().getMethod("getColorSpace").invoke(resultado);
            Class<?> tipo = Class.forName("android.hardware.HardwareBuffer"),
                    color = Class.forName("android.graphics.ColorSpace");
            try {
                Bitmap b =
                        (Bitmap)
                                Bitmap.class
                                        .getMethod("wrapHardwareBuffer", tipo, color)
                                        .invoke(null, g, c);
                return b == null ? null : b.copy(Bitmap.Config.ARGB_8888, false);
            } finally {
                tipo.getMethod("close").invoke(g);
            }
        } catch (Exception | OutOfMemoryError e) {
            Registro.error("captura sin imagen", e);
            return null;
        }
    }

    /** Casi todo negro: el TV no deja copiar ese video. */
    private static boolean negra(Bitmap b) {
        int claros = 0;
        for (int y = 1; y < 12; y++) {
            for (int x = 1; x < 20; x++) {
                int c = b.getPixel(x * b.getWidth() / 20, y * b.getHeight() / 12);
                if ((c >> 16 & 255) > OSCURO || (c >> 8 & 255) > OSCURO || (c & 255) > OSCURO) {
                    claros++;
                }
            }
        }
        return claros < 8;
    }

    private void guardar(final Bitmap b) {
        if (b == null) return;
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        escribir(b);
                    }
                });
    }

    private void escribir(Bitmap b) {
        final String id = String.valueOf(System.currentTimeMillis() / 1000);
        try {
            if (!carpeta.isDirectory() && !carpeta.mkdirs()) throw new IOException("sin carpeta");
            try (FileOutputStream o = new FileOutputStream(archivo(id))) {
                o.write(jpeg(b, 72));
            }
        } catch (IOException x) {
            Registro.error("guardar captura", x);
            return;
        }
        limpiar();
        control.principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        ultima = id;
                        control.historial.foto(id);
                    }
                });
    }

    private static byte[] jpeg(Bitmap b, int calidad) {
        // Se ajusta sin deformar: una carátula puede ser cuadrada.
        float e = Math.min((float) ANCHO / b.getWidth(), (float) ALTO / b.getHeight());
        Bitmap m =
                Bitmap.createScaledBitmap(
                        b,
                        Math.max(1, Math.round(b.getWidth() * e)),
                        Math.max(1, Math.round(b.getHeight() * e)),
                        true);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        m.compress(Bitmap.CompressFormat.JPEG, calidad, o);
        return o.toByteArray();
    }

    /** Quita las de hace más de un mes y, si ocupan demasiado, las más viejas. */
    private void limpiar() {
        File[] l = carpeta.listFiles();
        if (l == null) return;
        Arrays.sort(l);
        long total = 0, vence = System.currentTimeMillis() / 1000 - Historial.DIAS * 86400L;
        for (File f : l) total += f.length();
        for (File f : l) {
            String n = f.getName().replace(".jpg", "");
            boolean vieja = !n.matches("\\d{1,12}") || Long.parseLong(n) < vence;
            if (!vieja && total <= TOPE) break;
            total -= f.length();
            if (!f.delete()) Registro.problema("no se pudo borrar una captura");
        }
    }

    void borrar() {
        ultima = "";
        hilo.execute(
                new Runnable() {
                    @Override
                    public void run() {
                        File[] l = carpeta.listFiles();
                        if (l == null) return;
                        for (File f : l) {
                            if (!f.delete()) Registro.problema("no se pudo borrar una captura");
                        }
                    }
                });
    }

    /** id ya viene comprobado: solo cifras. */
    byte[] leer(String id) throws IOException {
        File f = archivo(id);
        if (!f.exists()) return null;
        try (FileInputStream i = new FileInputStream(f)) {
            return Web.todo(i);
        }
    }

    private File archivo(String id) {
        return new File(carpeta, id + ".jpg");
    }
}
