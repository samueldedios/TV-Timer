// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para mover los turnos en la PC.
package android.content;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Preferencias en memoria. */
public class Memoria implements SharedPreferences, SharedPreferences.Editor {
    public final Map<String, Object> m = new HashMap<String, Object>();

    private Editor pon(String k, Object v) {
        m.put(k, v);
        return this;
    }

    @SuppressWarnings("unchecked")
    private <T> T lee(String k, T o) {
        return m.containsKey(k) ? (T) m.get(k) : o;
    }

    public Editor edit() {
        return this;
    }

    public Map<String, ?> getAll() {
        return m;
    }

    public String getString(String k, String o) {
        return lee(k, o);
    }

    public Set<String> getStringSet(String k, Set<String> o) {
        return lee(k, o);
    }

    public int getInt(String k, int o) {
        return lee(k, o);
    }

    public long getLong(String k, long o) {
        return lee(k, o);
    }

    public float getFloat(String k, float o) {
        return lee(k, o);
    }

    public boolean getBoolean(String k, boolean o) {
        return lee(k, o);
    }

    public boolean contains(String k) {
        return m.containsKey(k);
    }

    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}

    public Editor putString(String k, String v) {
        return pon(k, v);
    }

    public Editor putStringSet(String k, Set<String> v) {
        return pon(k, v);
    }

    public Editor putInt(String k, int v) {
        return pon(k, v);
    }

    public Editor putLong(String k, long v) {
        return pon(k, v);
    }

    public Editor putFloat(String k, float v) {
        return pon(k, v);
    }

    public Editor putBoolean(String k, boolean v) {
        return pon(k, v);
    }

    public Editor remove(String k) {
        m.remove(k);
        return this;
    }

    public Editor clear() {
        m.clear();
        return this;
    }

    public boolean commit() {
        return true;
    }

    public void apply() {}
}
