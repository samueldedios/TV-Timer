// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.util;

public class Log {
    public static int e(String t, String s, Throwable x) {
        throw new AssertionError(s, x);
    }

    public static int w(String t, String s, Throwable x) {
        return 0;
    }

    public static int w(String t, String s) {
        return 0;
    }

    public static int i(String t, String s) {
        return 0;
    }
}
