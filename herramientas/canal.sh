#!/bin/bash
# Publica en un canal. El proceso completo: docs/CANALES.md
#
#   ./herramientas/canal.sh alfa      verifica, arma y firma los APK, y los publica en alfa
#   ./herramientas/canal.sh beta      sube a beta lo que hoy está en alfa
#   ./herramientas/canal.sh oficial   sube a oficial (main) lo que hoy está en beta
#
# Subir de canal no compila de nuevo: el APK que llega a oficial es, byte por byte, el que se probó.
set -euo pipefail
cd "$(dirname "$0")/.."
alto() { echo "Alto: $*" >&2; exit 1; }
git fetch -q origin main alfa beta

# subir DESDE HASTA
subir() {
  local c; c=$(git rev-parse "origin/$1")
  [ "$c" != "$(git rev-parse "origin/$2")" ] || alto "$2 ya tiene lo mismo que $1"
  git merge-base --is-ancestor "origin/$2" "$c" || alto "$2 tiene cambios que $1 no tiene. Únelos primero en alfa"
  if command -v gh > /dev/null; then
    local r; r=$(gh run list --commit "$c" --workflow pruebas.yml --json conclusion --jq '.[0].conclusion // "sin terminar"')
    [ "$r" = success ] || alto "las pruebas de GitHub en $1: $r"
  fi
  git push origin "$c:refs/heads/$2"
  echo "En $2: $(git show "$c:apk/actualizacion.json" | python3 -c 'import json, sys; o = json.load(sys.stdin); print(o["version"], o["codigo"])')"
}

case "${1:-}" in
  alfa)
    [ "$(git branch --show-current)" = alfa ] || alto "hay que estar en la rama alfa"
    [ -z "$(git status --porcelain)" ] || alto "hay cambios sin guardar"
    git merge-base --is-ancestor origin/alfa HEAD || alto "a esta copia le faltan cambios de origin/alfa"
    v=$(sed -n 's/.*versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)
    [ ! -f "apk/TV-Timer-$v.apk" ] || alto "la $v ya se publicó: usa herramientas/version.py"
    ./herramientas/verificar.sh
    # Las oficiales se archivan; las que solo fueron alfa o beta quedan en la historia de Git.
    for f in apk/TV-Timer-*.apk apk/TV-Timer-*.sha256; do
      if git cat-file -e "origin/main:$f" 2> /dev/null; then git mv "$f" apk/anteriores/; else git rm -q "$f"; fi
    done
    mv TV-Timer.apk "apk/TV-Timer-$v.apk"; mv TV-Timer-directa.apk "apk/TV-Timer-$v-directa.apk"
    (cd apk && for f in TV-Timer-"$v"*.apk; do sha256sum "$f" > "$f.sha256"; done)
    python3 herramientas/anunciar.py
    python3 test/enlaces.py
    git add -A apk
    git commit -qm "Alfa: TV Timer $v"
    git push origin alfa
    echo "En alfa: $v" ;;
  beta) subir alfa beta ;;
  oficial) subir beta main ;;
  *) sed -n '2,9p' "$0"; exit 1 ;;
esac
