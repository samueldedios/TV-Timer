#!/bin/sh
# Da a TV Timer los permisos que el TV no muestra en sus ajustes y le permite iniciarse al encender. Uso: ./configurar-inicio.sh IP_DEL_TV:PUERTO   (requiere adb)
# El permiso es propio de TCL y se llama distinto segun el modelo. No desactiva ninguna app del TV.
[ -n "$1" ] || { echo "Uso: $0 IP_DEL_TV:PUERTO"; exit 1; }
P=io.github.samueldedios.tvtimer
adb connect "$1"
adb -s "$1" shell monkey -p $P -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null
sleep 3
adb -s "$1" shell appops set $P SYSTEM_ALERT_WINDOW allow
adb -s "$1" shell appops set $P GET_USAGE_STATS allow
adb -s "$1" shell pm grant $P android.permission.POST_NOTIFICATIONS >/dev/null 2>&1
for O in AUTO_START APP_AUTO_START ASSOC_START; do adb -s "$1" shell appops set $P $O allow >/dev/null 2>&1; done
# Guarda los permisos en disco ya; si no, desenchufar el TV puede perderlos.
adb -s "$1" shell appops write-settings
adb -s "$1" shell dumpsys deviceidle whitelist +$P >/dev/null 2>&1
# Edición completa: tras dar el permiso hay que volver a conectar Accesibilidad. Conserva los demás servicios.
A=$(adb -s "$1" shell settings get secure enabled_accessibility_services | tr -d '\r')
case "$A" in *$P/*)
  adb -s "$1" shell settings put secure enabled_accessibility_services null
  sleep 1
  adb -s "$1" shell settings put secure enabled_accessibility_services "$A"
  adb -s "$1" shell settings put secure accessibility_enabled 1;;
esac
echo "TV: $(adb -s "$1" shell getprop ro.product.model | tr -d '\r'), Android $(adb -s "$1" shell getprop ro.build.version.release | tr -d '\r')"
echo "Resultado (debe decir allow):"
adb -s "$1" shell appops get $P | grep -E "AUTO_START|ASSOC_START" || echo "Este TV no tiene ese permiso."
echo "Ahora desenchufa el TV 10 segundos y comprueba si aparece TV Timer."
echo "Despues de reiniciar, esto muestra si el TV bloqueo el inicio:"
echo "  adb -s $1 shell \"logcat -d | grep TclAppBoot | grep tvtimer\""
