// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.content.pm;

public class ResolveInfo {
    public ActivityInfo activityInfo = new ActivityInfo();

    public ResolveInfo(String p) {
        activityInfo.packageName = p;
    }

    public CharSequence loadLabel(PackageManager m) {
        return activityInfo.packageName;
    }
}
