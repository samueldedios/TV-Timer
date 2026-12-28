// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.util;

public class Base64 {
    public static final int NO_WRAP = 2;

    public static String encodeToString(byte[] b, int x) {
        return java.util.Base64.getEncoder().encodeToString(b);
    }

    public static byte[] decode(String s, int x) {
        return java.util.Base64.getDecoder().decode(s);
    }
}
