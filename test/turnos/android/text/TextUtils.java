// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.text;

public class TextUtils {
    public static String join(CharSequence s, Iterable<?> l) {
        StringBuilder b = new StringBuilder();
        for (Object x : l) b.append(b.length() == 0 ? "" : s).append(x);
        return b.toString();
    }
}
