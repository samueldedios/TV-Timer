#!/bin/sh
# Reemplaza las recreaciones por capturas reales. Elige antes el idioma en la app.
# Uso: docs/capturas.sh IP_DEL_TV:PUERTO es|en|pt-BR
set -eu
[ $# -eq 2 ] || { echo "Uso: $0 IP_DEL_TV:PUERTO es|en|pt-BR"; exit 1; }
case "$2" in es|en|pt-BR) ;; *) echo "Idioma no válido: $2"; exit 1;; esac
cd "$(dirname "$0")/img/$2"
adb connect "$1"
for n in pin menu rapida youtube limites dormir hoy permisos; do
  printf 'Abre en el TV la pantalla "%s" (mira %s.png) y pulsa Enter. ' "$n" "$n"
  read -r _
  adb -s "$1" exec-out screencap -p > "$n.tmp"
  [ -s "$n.tmp" ] && mv "$n.tmp" "$n.png" && echo "Guardada"
done
echo "Listo. Quita del README la nota sobre recreaciones."
