// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.media;

import android.view.KeyEvent;

public class AudioManager {
    public static final int STREAM_MUSIC = 3, ADJUST_MUTE = -100, ADJUST_UNMUTE = 100;

    public interface OnAudioFocusChangeListener {
        void onAudioFocusChange(int c);
    }

    public boolean isMusicActive() {
        return false;
    }

    public boolean isStreamMute(int s) {
        return false;
    }

    public void adjustStreamVolume(int s, int d, int f) {}

    public int abandonAudioFocus(OnAudioFocusChangeListener f) {
        return 0;
    }

    public void dispatchMediaKeyEvent(KeyEvent e) {}
}
