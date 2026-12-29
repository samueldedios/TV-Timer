// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.provider;

import android.content.ContentResolver;

public class Settings {
    public static class Global {
        public static int arranques = 1;

        /** Sin hora automática: el reloj de la app sigue al de la prueba. */
        public static int getInt(ContentResolver c, String k, int o) {
            return k.equals("boot_count") ? arranques : 0;
        }
    }
}
