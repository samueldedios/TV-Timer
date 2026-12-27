#!/bin/sh
# Reemplaza las recreaciones por capturas reales. Uso: docs/capturas.sh IP_DEL_TV:PUERTO
set -eu
[ $# -eq 1 ] || { echo "Uso: $0 IP_DEL_TV:PUERTO"; exit 1; }
cd "$(dirname "$0")/img"
adb connect "$1"
for n in bloqueo pin tiempo-extra menu limites hoy; do
  printf 'Abre en el TV la pantalla "%s" (mira %s.png) y pulsa Enter. ' "$n" "$n"
  read -r _
  adb -s "$1" exec-out screencap -p > "$n.tmp"
  [ -s "$n.tmp" ] && mv "$n.tmp" "$n.png" && echo "Guardada"
done
echo "Listo. Quita del README la nota sobre recreaciones."
