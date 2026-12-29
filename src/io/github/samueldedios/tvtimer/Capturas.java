// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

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
 * La imagen la da Accesibilidad (edición completa, Android 11), {@link PantallaAdb} o {@link
 * Espejo}. Si el TV entrega la imagen en negro, como pasa con video protegido, usa la carátula que
 * publica la propia app.
 */
final class Capturas {
    private static final int ANCHO = 480, ALTO = 270, OSCURO = 14;

    /** Una por minuto son unas 60 imágenes por hora de video, cerca de 1 MB. */
    private static final long CADA = Reglas.MIN, TOPE = 150L << 20, LIBRE = 200L << 20;

    /** Revisar la carpeta entera por cada captura sería mucho trabajo para el TV. */
    private static final int REVISAR = 20;

    /** Recibe la imagen de la pantalla, o null si no se pudo. */
    interface Receptor {
        void imagen(Bitmap b);
    }

    private final Control control;
    private final File carpeta;
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private long tomada;
    private int guardadas;
    private boolean sinEspacio;
    private volatile boolean negada;
    String ultima = "";
    private byte[] enVivo;
    private long tomadaVivo;
    private final PantallaAdb depuracion;

    Capturas(Control control) {
        this.control = control;
        carpeta = new File(control.contexto.getFilesDir(), "capturas");
        depuracion = new PantallaAdb(control);
    }

    boolean activas() {
        return control.datos.prefs.getBoolean("capturas", false)
                && (Permisos.completa(control.contexto) || puede());
    }

    /** Se llama cada segundo mientras algo suena en la app visible. */
    void mirar(Bitmap caratula) {
        if (tomada == 0 || SystemClock.elapsedRealtime() - tomada >= CADA) tomar(caratula);
    }

    /** Pide una captura para el historial. Falso si este TV no puede. */
    boolean tomar(final Bitmap caratula) {
        if (!puede() && caratula == null) return false;
        tomada = SystemClock.elapsedRealtime();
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
        return via() != NINGUNA;
    }

    static final int NINGUNA = 0, ACCESIBILIDAD = 1, PERMISO = 2, DEPURACION = 3;

    /** Por dónde sale la imagen ahora. Con PERMISO, Android deja un ícono en la pantalla. */
    int via() {
        return porAccesibilidad()
                ? ACCESIBILIDAD
                : Espejo.vivo() ? PERMISO : depuracion.lista() ? DEPURACION : NINGUNA;
    }

    private static boolean porAccesibilidad() {
        return Build.VERSION.SDK_INT >= 30 && BloqueoService.instancia != null;
    }

    /**
     * La pantalla de ahora en WebP, para la vista en vivo. No se guarda en ningún lado. Vacío si el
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
        if (!llego.await(8, TimeUnit.SECONDS) || r.get() == null) return null;
        tomadaVivo = SystemClock.elapsedRealtime();
        enVivo = negra(r.get()) ? new byte[0] : webp(r.get(), 55);
        return enVivo;
    }

    private void pedir(final Receptor receptor) {
        if (!porAccesibilidad()) {
            if (Espejo.pedir(receptor)) return;
            if (depuracion.lista()) {
                depuracion.pedir(receptor);
            } else {
                receptor.imagen(null);
            }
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
                                        // Una por minuto llenaría el registro: se anota la primera.
                                        if (!negada)
                                            Registro.nota("captura negada, motivo " + a[0]);
                                        negada = true;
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
            // Un TV lleno falla en todo: antes que eso, se deja de guardar.
            boolean lleno = carpeta.getUsableSpace() < LIBRE;
            if (lleno && !sinEspacio) Registro.problema("poco espacio: no se guardan capturas");
            sinEspacio = lleno;
            if (lleno) {
                limpiar();
                return;
            }
            try (FileOutputStream o = new FileOutputStream(archivo(id))) {
                o.write(webp(b, 55));
            }
        } catch (IOException x) {
            Registro.error("guardar captura", x);
            return;
        }
        if (guardadas++ % REVISAR == 0) limpiar();
        control.principal.post(
                new Runnable() {
                    @Override
                    public void run() {
                        ultima = id;
                        control.historial.foto(id);
                    }
                });
    }

    /**
     * WebP ocupa bastante menos que JPEG con el mismo aspecto, y lo crean todos los Android que
     * admite la app. AVIF ahorraría más, pero Android no trae cómo crearlo.
     */
    private static byte[] webp(Bitmap b, int calidad) {
        // Se ajusta sin deformar: una carátula puede ser cuadrada.
        float e = Math.min((float) ANCHO / b.getWidth(), (float) ALTO / b.getHeight());
        Bitmap m =
                Bitmap.createScaledBitmap(
                        b,
                        Math.max(1, Math.round(b.getWidth() * e)),
                        Math.max(1, Math.round(b.getHeight() * e)),
                        true);
        ByteArrayOutputStream o = new ByteArrayOutputStream();
        m.compress(Bitmap.CompressFormat.WEBP, calidad, o);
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
            String n = f.getName().replaceAll("\\.(webp|jpg)$", "");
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
        // Las de la 3.25 y la 3.26 se guardaron en JPEG.
        if (!f.exists()) f = new File(carpeta, id + ".jpg");
        if (!f.exists()) return null;
        try (FileInputStream i = new FileInputStream(f)) {
            return Web.todo(i);
        }
    }

    private File archivo(String id) {
        return new File(carpeta, id + ".webp");
    }
}
