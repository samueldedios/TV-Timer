#!/bin/bash
# Arma dos veces la edición de F-Droid con las órdenes de la receta y comprueba que salga el mismo APK.
# Se ejecuta en la imagen de compilación de F-Droid: registry.gitlab.com/fdroid/fdroidserver:buildserver-trixie
set -euo pipefail
cd "$(dirname "$0")/.."
# shellcheck disable=SC1091
[ ! -f /etc/profile.d/bsenv.sh ] || . /etc/profile.d/bsenv.sh
SDK=${ANDROID_HOME:?falta el SDK de Android}
command -v sdkmanager || { echo "no hay sdkmanager"; exit 1; }
leer() { python3 -c 'import sys, yaml; b = yaml.safe_load(open("fdroid/io.github.samueldedios.tvtimer.yml"))["Builds"][-1]; v = b[sys.argv[1]]; v = "\n".join(v) if isinstance(v, list) else v; print(v.replace("$$SDK$$", sys.argv[2]))' "$1" "$SDK"; }
for n in 1 2; do
  bash -euxc "$(leer prebuild)"
  bash -euxc "$(leer build)"
  sha256sum "$(leer output)" | tee "/tmp/suma$n"
  sleep 3
done
cmp /tmp/suma1 /tmp/suma2
echo "El mismo código da el mismo APK"
