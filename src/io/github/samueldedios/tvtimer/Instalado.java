// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInstaller;

/** El instalador de Android avisa cómo va la actualización. */
public class Instalado extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Control.de(c);
        Actualizador.de(c)
                .respondio(
                        i.getIntExtra(
                                PackageInstaller.EXTRA_STATUS, PackageInstaller.STATUS_FAILURE),
                        i.getStringExtra(PackageInstaller.EXTRA_STATUS_MESSAGE),
                        (Intent) i.getParcelableExtra(Intent.EXTRA_INTENT));
    }
}
