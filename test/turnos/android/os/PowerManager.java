// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.os;

public class PowerManager {
    public static boolean encendida = true;

    public boolean isInteractive() {
        return encendida;
    }
}
