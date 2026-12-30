// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.content;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SharedPreferences {
    public final Map<String, Object> m = new ConcurrentHashMap<>();

    public class Editor {
        public Editor putString(String k, String v) {
            m.put(k, v);
            return this;
        }

        public Editor putLong(String k, long v) {
            m.put(k, v);
            return this;
        }

        public Editor putInt(String k, int v) {
            m.put(k, v);
            return this;
        }

        public Editor remove(String k) {
            m.remove(k);
            return this;
        }

        public void apply() {}
    }

    public Editor edit() {
        return new Editor();
    }

    public boolean contains(String k) {
        return m.containsKey(k);
    }

    public String getString(String k, String o) {
        return (String) m.getOrDefault(k, o == null ? "\0" : o) == "\0"
                ? null
                : (String) m.getOrDefault(k, o);
    }

    public int getInt(String k, int o) {
        return (Integer) m.getOrDefault(k, o);
    }

    public long getLong(String k, long o) {
        return (Long) m.getOrDefault(k, o);
    }
}
