// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.os;

public class SystemClock {
    public static long mas;

    public static long elapsedRealtime() {
        return System.nanoTime() / 1000000 + mas;
    }
}
