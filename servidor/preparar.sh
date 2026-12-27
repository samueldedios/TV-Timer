#!/bin/sh
# Crea .env con claves nuevas. Uso: ./preparar.sh sala [dormitorio ...]
set -eu
cd "$(dirname "$0")"
[ $# -gt 0 ] || { echo "Uso: $0 nombre_del_tv [otro_tv ...]"; exit 1; }
[ ! -e .env ] || { echo ".env ya existe; no se modifica"; exit 1; }
umask 077
D=""
for n in "$@"; do
  case "$n" in *[!a-z0-9_-]*|"") echo "Nombre no válido: $n"; exit 1;; esac
  D="$D${D:+,}$n:$(openssl rand -hex 32)"
done
printf 'TVTIMER_DISPOSITIVOS=%s\nTVTIMER_TOKEN_LECTURA=%s\nTVTIMER_RETENCION_DIAS=180\nPUERTO=8088\n' "$D" "$(openssl rand -hex 32)" > .env
echo "Listo. Las claves están en .env"
