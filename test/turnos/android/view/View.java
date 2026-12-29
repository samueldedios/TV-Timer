// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.view;

public class View {
    public static final int VISIBLE = 0, GONE = 8;

    public int getVisibility() {
        return GONE;
    }

    public void invalidate() {}
}
