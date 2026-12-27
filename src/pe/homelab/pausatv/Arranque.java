package pe.homelab.pausatv;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class Arranque extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(i.getAction())) Control.de(c).avisoArranque();
        Vigia.iniciar(c);
    }
}
