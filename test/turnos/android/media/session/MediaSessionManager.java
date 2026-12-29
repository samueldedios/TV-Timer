// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.media.session;

import android.content.ComponentName;

import java.util.ArrayList;
import java.util.List;

public class MediaSessionManager {
    public List<MediaController> getActiveSessions(ComponentName c) {
        return new ArrayList<MediaController>();
    }
}
