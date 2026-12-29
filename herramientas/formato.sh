#!/bin/bash
# Da formato al código Java con google-java-format, estilo AOSP (4 espacios, 100 columnas).
#   ./herramientas/formato.sh             corrige los archivos
#   ./herramientas/formato.sh --revisar   solo avisa; termina con error si falta dar formato
# Necesita Java 17 o posterior. Descarga la herramienta una vez y comprueba su suma.
set -euo pipefail
cd "$(dirname "$0")/.."
V=1.28.0
SUMA=32342e7c1b4600f80df3471da46aee8012d3e1445d5ea1be1fb71289b07cc735
JAR=${XDG_CACHE_HOME:-$HOME/.cache}/tv-timer/google-java-format-$V.jar
if [ ! -f "$JAR" ]; then
  mkdir -p "$(dirname "$JAR")"
  curl -sSLf -o "$JAR.tmp" "https://github.com/google/google-java-format/releases/download/v$V/google-java-format-$V-all-deps.jar"
  mv "$JAR.tmp" "$JAR"
fi
echo "$SUMA  $JAR" | sha256sum -c --quiet

ABRIR=()
for p in api code file parser tree util; do ABRIR+=(--add-exports "jdk.compiler/com.sun.tools.javac.$p=ALL-UNNAMED"); done
MODO=(--replace)
[ "${1:-}" = --revisar ] && MODO=(--dry-run --set-exit-if-changed)
find src tienda test servidor/pruebas -name '*.java' -print0 | xargs -0 java "${ABRIR[@]}" -jar "$JAR" --aosp "${MODO[@]}"
