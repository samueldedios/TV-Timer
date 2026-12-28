// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.app.AppOpsManager;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.PixelFormat;
import android.hardware.display.DisplayManager;
import android.hardware.display.VirtualDisplay;
import android.media.Image;
import android.media.ImageReader;
import android.media.projection.MediaProjection;
import android.media.projection.MediaProjectionManager;
import android.os.Build;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.IBinder;
import android.os.Process;
import android.os.SystemClock;

/**
 * Copia pequeña de la pantalla para la vista en vivo, cuando no hay Accesibilidad que la dé.
 * Android exige que un adulto lo acepte en el TV ({@link PedirPantalla}) y muestra una
 * notificación. Solo copia mientras alguien mira; el resto del tiempo no gasta nada.
 */
public class Espejo extends Service {
    private static final int ANCHO = 480, ALTO = 270;
    private static final long DESCANSO = 12000, PACIENCIA = 2000;

    private static volatile Espejo instancia;

    private HandlerThread hilo;
    private Handler h;
    private MediaProjection permiso;
    private ImageReader lector;
    private VirtualDisplay pantalla;

    // Solo desde el hilo propio.
    private Image cuadro;
    private long pedido;
    private boolean copiando;

    static boolean vivo() {
        return instancia != null;
    }

    /** Un adulto lo permitió por adb y Android ya no pregunta en cada encendido. */
    static boolean siempre(Context c) {
        try {
            return ((AppOpsManager) c.getSystemService(Context.APP_OPS_SERVICE))
                            .checkOpNoThrow(
                                    "android:project_media", Process.myUid(), c.getPackageName())
                    == AppOpsManager.MODE_ALLOWED;
        } catch (IllegalArgumentException e) {
            // Este Android no conoce ese permiso por su nombre.
            return false;
        }
    }

    static void iniciar(Context c, int codigo, Intent dato) {
        Intent i = new Intent(c, Espejo.class).putExtra("codigo", codigo).putExtra("dato", dato);
        try {
            if (Build.VERSION.SDK_INT >= 26) {
                Context.class.getMethod("startForegroundService", Intent.class).invoke(c, i);
            } else {
                c.startService(i);
            }
        } catch (Exception e) {
            Registro.error("vista en vivo", e);
        }
    }

    static void parar(Context c) {
        c.stopService(new Intent(c, Espejo.class));
    }

    /** Entrega el cuadro de ahora, o null si no llega. Responde desde el hilo del espejo. */
    static boolean pedir(Capturas.Receptor r) {
        Espejo e = instancia;
        return e != null && e.h.post(e.new Pedido(r));
    }

    @Override
    public int onStartCommand(Intent i, int f, int id) {
        // Android exige esta llamada tras cada startForegroundService, aunque luego se detenga.
        try {
            startForeground(2, Vigia.aviso(this, R.string.v_notificacion));
        } catch (RuntimeException e) {
            Registro.error("vista en vivo sin primer plano", e);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (instancia != null) return START_NOT_STICKY;
        Intent dato = i == null ? null : (Intent) i.getParcelableExtra("dato");
        if (dato == null || !abrir(i.getIntExtra("codigo", 0), dato)) stopSelf();
        return START_NOT_STICKY;
    }

    private boolean abrir(int codigo, Intent dato) {
        try {
            hilo = new HandlerThread("espejo");
            hilo.start();
            h = new Handler(hilo.getLooper());
            permiso =
                    ((MediaProjectionManager) getSystemService(MEDIA_PROJECTION_SERVICE))
                            .getMediaProjection(codigo, dato);
            // Desde Android 14 hay que escuchar el final antes de empezar.
            permiso.registerCallback(
                    new MediaProjection.Callback() {
                        @Override
                        public void onStop() {
                            Registro.nota("Android terminó la vista en vivo");
                            stopSelf();
                        }
                    },
                    h);
            lector = ImageReader.newInstance(ANCHO, ALTO, PixelFormat.RGBA_8888, 3);
            lector.setOnImageAvailableListener(
                    new ImageReader.OnImageAvailableListener() {
                        @Override
                        public void onImageAvailable(ImageReader l) {
                            guardar(l);
                        }
                    },
                    h);
            pantalla =
                    permiso.createVirtualDisplay(
                            "TV Timer",
                            ANCHO,
                            ALTO,
                            160,
                            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
                            null,
                            null,
                            h);
        } catch (RuntimeException e) {
            Registro.error("vista en vivo", e);
            return false;
        }
        instancia = this;
        Registro.nota("vista en vivo lista");
        return true;
    }

    /** Se queda solo con el cuadro más nuevo, sin copiarlo: la mayoría nadie los pide. */
    private void guardar(ImageReader l) {
        try {
            Image n = l.acquireLatestImage();
            if (n == null) return;
            soltarCuadro();
            cuadro = n;
        } catch (IllegalStateException e) {
            // Se cerró mientras llegaba.
            soltarCuadro();
        }
    }

    private void soltarCuadro() {
        if (cuadro != null) cuadro.close();
        cuadro = null;
    }

    private final class Pedido implements Runnable {
        private final Capturas.Receptor receptor;
        private final long desde = SystemClock.elapsedRealtime();

        Pedido(Capturas.Receptor receptor) {
            this.receptor = receptor;
        }

        @Override
        public void run() {
            pedido = SystemClock.elapsedRealtime();
            if (instancia == null) {
                receptor.imagen(null);
                return;
            }
            if (!copiando) {
                copiando = true;
                pantalla.setSurface(lector.getSurface());
                h.postDelayed(descansar, DESCANSO);
            }
            if (cuadro != null) {
                receptor.imagen(copiar(cuadro));
            } else if (pedido - desde > PACIENCIA) {
                receptor.imagen(null);
            } else {
                h.postDelayed(this, 60);
            }
        }
    }

    private final Runnable descansar =
            new Runnable() {
                @Override
                public void run() {
                    if (instancia == null) return;
                    long falta = pedido + DESCANSO - SystemClock.elapsedRealtime();
                    if (falta > 0) {
                        h.postDelayed(this, falta);
                        return;
                    }
                    copiando = false;
                    pantalla.setSurface(null);
                    soltarCuadro();
                }
            };

    /** Cada renglón de la imagen puede traer relleno al final. */
    private static Bitmap copiar(Image i) {
        try {
            Image.Plane p = i.getPlanes()[0];
            Bitmap b =
                    Bitmap.createBitmap(
                            p.getRowStride() / p.getPixelStride(),
                            i.getHeight(),
                            Bitmap.Config.ARGB_8888);
            p.getBuffer().rewind();
            b.copyPixelsFromBuffer(p.getBuffer());
            return b.getWidth() == i.getWidth()
                    ? b
                    : Bitmap.createBitmap(b, 0, 0, i.getWidth(), i.getHeight());
        } catch (RuntimeException | OutOfMemoryError e) {
            Registro.error("cuadro en vivo", e);
            return null;
        }
    }

    @Override
    public void onDestroy() {
        instancia = null;
        if (h != null) {
            h.post(
                    new Runnable() {
                        @Override
                        public void run() {
                            soltarCuadro();
                            if (pantalla != null) pantalla.release();
                            if (lector != null) lector.close();
                            if (permiso != null) permiso.stop();
                            hilo.quitSafely();
                        }
                    });
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent i) {
        return null;
    }
}
