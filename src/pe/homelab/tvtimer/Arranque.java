package pe.homelab.tvtimer;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class Arranque extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction()) || String.valueOf(i.getAction()).endsWith("QUICKBOOT_POWERON")) { Control.de(c).hito("normal"); Control.de(c).avisoArranque(); }
        Vigia.iniciar(c);
    }
}
