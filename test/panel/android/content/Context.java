// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.content;

public class Context {
    public static final int MODE_PRIVATE = 0;
    private final java.util.Map<String, SharedPreferences> todas = new java.util.HashMap<>();

    public static class Info {
        public String versionName = "3.47.10";
    }

    public static class Paquetes {
        public Info getPackageInfo(String p, int x) {
            return new Info();
        }
    }

    public SharedPreferences getSharedPreferences(String n, int m) {
        return todas.computeIfAbsent(n, k -> new SharedPreferences());
    }

    public Paquetes getPackageManager() {
        return new Paquetes();
    }

    public String getPackageName() {
        return "prueba";
    }
}
