#!/bin/sh
# Uso: ./configurar-tv.sh IP_DEL_TV:PUERTO   (requiere adb)
set -e
[ -n "$1" ] || { echo "Uso: $0 IP_DEL_TV:PUERTO"; exit 1; }
P=io.github.samueldedios.tvtimer
cd "$(dirname "$0")"
APK=TV-Timer.apk; [ -f "$APK" ] || APK=apk/TV-Timer-3.47.10.apk
adb connect "$1"
adb -s "$1" install -r "$APK"
adb -s "$1" shell appops set $P ACCESS_RESTRICTED_SETTINGS allow || true
adb -s "$1" shell appops set $P SYSTEM_ALERT_WINDOW allow
adb -s "$1" shell appops set $P GET_USAGE_STATS allow
adb -s "$1" shell cmd notification allow_listener $P/$P.Avisos || true
adb -s "$1" shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
adb -s "$1" shell dumpsys deviceidle whitelist +$P >/dev/null 2>&1 || true
A=$(adb -s "$1" shell settings get secure enabled_accessibility_services | tr -d '\r')
case "$A" in *$P/*) N="$A";; ""|null) N="$P/$P.BloqueoService";; *) N="$A:$P/$P.BloqueoService";; esac
adb -s "$1" shell settings put secure enabled_accessibility_services "$N"
adb -s "$1" shell settings put secure accessibility_enabled 1
adb -s "$1" shell monkey -p $P -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null
echo "Listo. Crea el PIN en el TV y desactiva la depuracion."
