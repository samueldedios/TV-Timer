// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.os;

import java.util.concurrent.LinkedBlockingQueue;

public class Handler {
    /** La prueba hace de hilo principal: saca de aquí y ejecuta. */
    public static final LinkedBlockingQueue<Runnable> COLA = new LinkedBlockingQueue<>();

    public Handler(Looper l) {}

    public boolean post(Runnable r) {
        return COLA.add(r);
    }
}
