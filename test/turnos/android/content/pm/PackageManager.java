// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.content.pm;

import android.content.Intent;

import java.util.ArrayList;
import java.util.List;

public class PackageManager {
    public static final String INICIO = "com.prueba.launcher";
    public static final List<String> APPS = new ArrayList<String>();

    public static class NameNotFoundException extends Exception {}

    public List<ResolveInfo> queryIntentActivities(Intent i, int x) {
        List<ResolveInfo> r = new ArrayList<ResolveInfo>();
        if (i.categoria.equals(Intent.CATEGORY_HOME)) {
            r.add(new ResolveInfo(INICIO));
        } else {
            for (String s : APPS) r.add(new ResolveInfo(s));
        }
        return r;
    }

    public Intent getLeanbackLaunchIntentForPackage(String p) {
        return null;
    }

    public Intent getLaunchIntentForPackage(String p) {
        if (!APPS.contains(p)) return null;
        Intent i = new Intent(Intent.ACTION_MAIN);
        i.app = p;
        return i;
    }

    public ApplicationInfo getApplicationInfo(String p, int x) throws NameNotFoundException {
        if (!APPS.contains(p)) throw new NameNotFoundException();
        return new ApplicationInfo();
    }

    public CharSequence getApplicationLabel(ApplicationInfo i) {
        return "";
    }

    public PackageInfo getPackageInfo(String p, int x) throws NameNotFoundException {
        return new PackageInfo();
    }
}
