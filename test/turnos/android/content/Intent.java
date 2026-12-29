// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.content;

public class Intent {
    public static final String ACTION_MAIN = "main", CATEGORY_HOME = "home";
    public static final String CATEGORY_LAUNCHER = "app", CATEGORY_LEANBACK_LAUNCHER = "tv";
    public static final String ACTION_SCREEN_ON = "android.intent.action.SCREEN_ON";
    public static final String ACTION_SCREEN_OFF = "android.intent.action.SCREEN_OFF";
    public static final String ACTION_DREAMING_STARTED = "android.intent.action.DREAMING_STARTED";
    public static final String ACTION_DREAMING_STOPPED = "android.intent.action.DREAMING_STOPPED";
    public static final int FLAG_ACTIVITY_NEW_TASK = 1, FLAG_ACTIVITY_CLEAR_TOP = 2;
    public static final int FLAG_ACTIVITY_SINGLE_TOP = 4;
    public final String accion;
    public String categoria = "", app = "";

    public Intent(String a) {
        accion = a;
    }

    public Intent(Context c, Class<?> k) {
        accion = "";
        app = c.getPackageName();
    }

    public String getAction() {
        return accion;
    }

    public Intent addCategory(String c) {
        categoria = c;
        return this;
    }

    public Intent addFlags(int f) {
        return this;
    }

    public Intent putExtra(String k, boolean v) {
        return this;
    }
}
