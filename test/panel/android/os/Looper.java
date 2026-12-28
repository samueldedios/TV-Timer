// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.os;

public class Looper {
    public static Looper getMainLooper() {
        return new Looper();
    }
}
