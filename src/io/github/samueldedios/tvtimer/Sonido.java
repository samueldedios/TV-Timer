// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.annotation.TargetApi;
import android.content.Context;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.os.Handler;

/**
 * Anota cuándo se conecta o desconecta un parlante. No pide permiso de Bluetooth. En su propia
 * clase porque exige Android 6.
 */
@TargetApi(23)
final class Sonido {
    static void vigilar(Context c, Handler h) {
        ((AudioManager) c.getSystemService(Context.AUDIO_SERVICE))
                .registerAudioDeviceCallback(
                        new AudioDeviceCallback() {
                            @Override
                            public void onAudioDevicesAdded(AudioDeviceInfo[] d) {
                                anotar("se conecta", d);
                            }

                            @Override
                            public void onAudioDevicesRemoved(AudioDeviceInfo[] d) {
                                anotar("se desconecta", d);
                            }
                        },
                        h);
    }

    private static void anotar(String que, AudioDeviceInfo[] d) {
        for (AudioDeviceInfo x : d) {
            if (x.isSink()) {
                int t = x.getType();
                Registro.nota(
                        que
                                + " una salida de audio: "
                                + (t == 8 || t == 7 || t == 26 || t == 27
                                        ? "Bluetooth"
                                        : t == 2
                                                ? "parlante del TV"
                                                : t == 9 || t == 10 || t == 29
                                                        ? "HDMI"
                                                        : "tipo " + t));
            }
        }
    }
}
