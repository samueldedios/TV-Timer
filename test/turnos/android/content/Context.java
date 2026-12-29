// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.content;

import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.session.MediaSessionManager;
import android.os.PowerManager;

import java.io.File;

public class Context {
    public static final int MODE_PRIVATE = 0;
    public static final String AUDIO_SERVICE = "audio", POWER_SERVICE = "power";
    public static final String MEDIA_SESSION_SERVICE = "media_session", WINDOW_SERVICE = "window";
    public static SharedPreferences guardado = new Memoria();

    /** Lo último que se pidió abrir. */
    public static String abierta = "";

    public static BroadcastReceiver avisos;

    public Context getApplicationContext() {
        return this;
    }

    public String getPackageName() {
        return "io.github.samueldedios.tvtimer";
    }

    public SharedPreferences getSharedPreferences(String n, int m) {
        return guardado;
    }

    public PackageManager getPackageManager() {
        return new PackageManager();
    }

    public ContentResolver getContentResolver() {
        return new ContentResolver();
    }

    public File getFilesDir() {
        return new File(System.getProperty("java.io.tmpdir"), "tvtimer-turnos");
    }

    public Object getSystemService(String n) {
        if (n.equals(AUDIO_SERVICE)) return new AudioManager();
        if (n.equals(POWER_SERVICE)) return new PowerManager();
        return n.equals(MEDIA_SESSION_SERVICE) ? new MediaSessionManager() : null;
    }

    public Intent registerReceiver(BroadcastReceiver r, IntentFilter f) {
        avisos = r;
        return null;
    }

    public void startActivity(Intent i) {
        abierta = i.app;
    }
}
