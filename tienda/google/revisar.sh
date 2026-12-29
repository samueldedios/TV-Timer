#!/bin/bash
# Comprueba en el APK de Google Play lo que la tienda exige o prohíbe. Se ejecuta después de armarlo.
set -euo pipefail
cd "$(dirname "$0")/../.."
A=TV-Timer-google.apk
m=$(aapt dump xmltree "$A" AndroidManifest.xml); mal=0
no() { ! grep -qE "$1" <<< "$2" || { echo "sobra: $1"; mal=1; }; }
si() { grep -qE "$1" <<< "$2" || { echo "falta: $1"; mal=1; }; }
no 'REQUEST_INSTALL_PACKAGES|UPDATE_PACKAGES_WITHOUT|BIND_ACCESSIBILITY|BIND_NOTIFICATION_LISTENER|BIND_DEVICE_ADMIN|QUERY_ALL_PACKAGES|REQUEST_IGNORE_BATTERY' "$m"
si 'isMonitoringTool' "$m"; si 'child_monitoring' "$m"; si 'LEANBACK_LAUNCHER' "$m"
b=$(aapt dump badging "$A")
si "leanback-launchable-activity" "$b"; si "banner='res" "$b"; si "targetSdkVersion:'3[4-9]'" "$b"; no "native-code" "$b"
# Ni el instalador de versiones ni el cliente adb deben quedar en el código
c=$(unzip -p "$A" classes.dex | strings)
no 'pm install|host::tvtimer|PackageInstaller|/data/local/tmp' "$c"
for i in es en pt-BR; do python3 - "$i" << 'P'
import struct, sys
for n, t in (("grafico-1024x500", (1024, 500)), ("banner-tv-1280x720", (1280, 720)), ("icono-512", (512, 512))):
    d = open(f"tienda/google/ficha/{sys.argv[1]}/{n}.png", "rb").read(24)
    assert struct.unpack(">II", d[16:24]) == t, (sys.argv[1], n)
P
done
[ "$mal" = 0 ] && echo "Google Play: manifiesto, código y gráficos en orden"
