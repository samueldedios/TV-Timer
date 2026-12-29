// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.os;

public class Handler {
    public Handler(Looper l) {}

    public boolean post(Runnable r) {
        r.run();
        return true;
    }
}
