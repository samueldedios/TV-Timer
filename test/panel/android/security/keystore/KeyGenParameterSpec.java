// SPDX-License-Identifier: GPL-3.0-or-later
// Lo mínimo de Android para probar el vínculo en la PC.
package android.security.keystore;

import java.security.spec.AlgorithmParameterSpec;

public class KeyGenParameterSpec implements AlgorithmParameterSpec {
    public static class Builder {
        public Builder(String a, int p) {}

        public Builder setAlgorithmParameterSpec(AlgorithmParameterSpec s) {
            return this;
        }

        public Builder setDigests(String... d) {
            return this;
        }

        public KeyGenParameterSpec build() {
            return new KeyGenParameterSpec();
        }
    }
}
