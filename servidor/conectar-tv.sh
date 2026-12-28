#!/bin/sh
# Carga en el TV la dirección y la clave. Uso: ./conectar-tv.sh IP_DEL_TV:PUERTO nombre http://IP_SERVIDOR:8088
set -eu
cd "$(dirname "$0")"
[ $# -eq 3 ] || { echo "Uso: $0 IP_DEL_TV:PUERTO nombre http://IP_SERVIDOR:8088"; exit 1; }
K=$(sed -n 's/^TVTIMER_DISPOSITIVOS=//p' .env | tr ',' '\n' | sed -n "s/^$2://p")
[ -n "$K" ] || { echo "No hay un TV llamado $2 en .env"; exit 1; }
adb connect "$1"
adb -s "$1" shell am start -n io.github.samueldedios.tvtimer/.MainActivity --es servidor "$3" --es dispositivo "$2" --es clave "$K" >/dev/null
echo "En el TV: ingresa el PIN, pulsa Guardar y luego activa el envío."
