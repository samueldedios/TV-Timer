#!/bin/sh
# Permite que Pausa TV se inicie al encender un TV TCL. Uso: ./configurar-inicio.sh IP_DEL_TV:PUERTO   (requiere adb)
# El permiso es propio de TCL y se llama distinto segun el modelo. No desactiva ninguna app del TV.
[ -n "$1" ] || { echo "Uso: $0 IP_DEL_TV:PUERTO"; exit 1; }
P=pe.homelab.pausatv
adb connect "$1"
adb -s "$1" shell monkey -p $P -c android.intent.category.LEANBACK_LAUNCHER 1 >/dev/null
sleep 3
for O in AUTO_START APP_AUTO_START; do adb -s "$1" shell appops set $P $O allow >/dev/null 2>&1; done
adb -s "$1" shell dumpsys deviceidle whitelist +$P >/dev/null 2>&1
echo "Resultado (debe decir allow):"
adb -s "$1" shell appops get $P | grep AUTO_START || echo "Este TV no tiene ese permiso."
echo "Ahora desenchufa el TV 10 segundos y comprueba si aparece Pausa TV."
