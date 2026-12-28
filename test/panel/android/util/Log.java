// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.util;

public class Log {
    public static int w(String t, String s, Throwable e) {
        if (System.getenv("VER") != null) e.printStackTrace();
        return 0;
    }

    public static int e(String t, String s, Throwable e) {
        throw new AssertionError(s, e);
    }
}
