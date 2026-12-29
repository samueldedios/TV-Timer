// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.os;

public class SystemClock {
    public static long t = 1000000;

    public static long elapsedRealtime() {
        return t;
    }

    public static long uptimeMillis() {
        return t;
    }
}
