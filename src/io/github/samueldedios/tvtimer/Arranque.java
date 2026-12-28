// SPDX-License-Identifier: GPL-3.0-or-later
// Copyright (C) 2026 Samuel Dedios
package io.github.samueldedios.tvtimer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Android avisa que el TV terminó de encender: pone en marcha la protección. */
public class Arranque extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        // Sin inicio automático, la alarma de respaldo sigue sirviendo mientras el TV esté
        // encendido.
        boolean enciende = String.valueOf(i.getAction()).contains("BOOT");
        if (enciende && !Permisos.autoInicio(c)) return;
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())
                || String.valueOf(i.getAction()).endsWith("QUICKBOOT_POWERON")) {
            Control.de(c).diagnostico.hito("normal");
            Control.de(c).avisoArranque();
        }
        // La alarma de cada minuto no hace nada si el servicio sigue vivo.
        if (i.getAction() != null || !Vigia.vivo) {
            Control.de(c);
            if (i.getAction() == null) {
                Registro.problema("la alarma encontró el servicio detenido y lo inicia");
            }
            Vigia.iniciar(c);
        }
    }
}
