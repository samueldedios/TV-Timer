#!/bin/bash
# Publica una versión. El proceso completo: docs/CANALES.md
#
#   ./herramientas/canal.sh develop   verifica, arma y firma los APK, y los publica en develop
#   ./herramientas/canal.sh develop candidata   igual, para la que pasará a oficial: sin el APK de regreso
#   ./herramientas/canal.sh main      pasa a main (oficial) lo que hoy está en develop
#
# Al pasar a main no se compila de nuevo: el APK oficial es, byte por byte, el que se probó.
set -euo pipefail
cd "$(dirname "$0")/.."
alto() { echo "Alto: $*" >&2; exit 1; }
git fetch -q origin main develop

case "${1:-}" in
  develop)
    [ "$(git branch --show-current)" = develop ] || alto "hay que estar en la rama develop"
    [ -z "$(git status --porcelain)" ] || alto "hay cambios sin guardar"
    git merge-base --is-ancestor origin/develop HEAD || alto "a esta copia le faltan cambios de origin/develop"
    v=$(sed -n 's/.*versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)
    [ ! -f "apk/TV-Timer-$v.apk" ] || alto "la $v ya se publicó: usa herramientas/version.py"
    ./herramientas/verificar.sh
    # Las oficiales se archivan; las que solo fueron de desarrollo quedan en la historia de Git.
    for f in apk/TV-Timer-*.apk apk/TV-Timer-*.sha256; do
      if git cat-file -e "origin/main:$f" 2> /dev/null; then git mv "$f" apk/anteriores/; else git rm -q "$f"; fi
    done
    mv TV-Timer.apk "apk/TV-Timer-$v.apk"; mv TV-Timer-directa.apk "apk/TV-Timer-$v-directa.apk"
    (cd apk && for f in TV-Timer-"$v"*.apk; do sha256sum "$f" > "$f.sha256"; done)
    # Para volver desde esta versión a la oficial, que tiene un número interno menor
    o=$(git show origin/main:AndroidManifest.xml | sed -n 's/.*versionName="\([^"]*\)".*/\1/p')
    n=$(sed -n 's/.*versionCode="\([0-9]*\)".*/\1/p' AndroidManifest.xml)
    if [ "${2:-}" != candidata ] && [ "$o" != "$v" ]; then
      for d in "" -directa; do
        git show "origin/main:apk/TV-Timer-$o$d.apk" > build/oficial.apk
        python3 herramientas/regreso.py build/oficial.apk $((n + 1)) "apk/TV-Timer-$o$d-regreso.apk"
        rm -f "apk/TV-Timer-$o$d-regreso.apk.idsig"
      done
    fi
    python3 herramientas/anunciar.py
    python3 test/enlaces.py
    git add -A apk
    git commit -qm "Desarrollo: TV Timer $v"
    git push origin develop
    echo "En develop: $v" ;;
  main)
    c=$(git rev-parse origin/develop)
    [ "$c" != "$(git rev-parse origin/main)" ] || alto "main ya tiene lo mismo que develop"
    git merge-base --is-ancestor origin/main "$c" || alto "main tiene cambios que develop no tiene. Únelos primero en develop"
    r=$(gh run list --commit "$c" --workflow pruebas.yml --json conclusion --jq '.[0].conclusion // "sin terminar"')
    [ "$r" = success ] || alto "las pruebas de GitHub en develop: ${r:-sin terminar}"
    # Quien volvió a la oficial tiene un número interno mayor que el de esta: no podría instalarla.
    ! git show "$c:apk/actualizacion.json" | grep -q '"regreso"' || alto "sube el número con version.py y publica antes: canal.sh develop candidata"
    # Un cambio posterior al último APK llegaría a main sin haberse probado en un TV.
    v=$(git show "$c:AndroidManifest.xml" | sed -n 's/.*versionName="\([^"]*\)".*/\1/p')
    git cat-file -e "$c:apk/TV-Timer-$v.apk" 2> /dev/null || alto "falta publicar la $v en develop"
    a=$(git log -1 --format=%H "$c" -- "apk/TV-Timer-$v.apk")
    git diff --quiet "$a" "$c" -- src res assets AndroidManifest.xml || alto "el código cambió después de armar la $v: publica otra en develop"
    git push origin "$c:refs/heads/main"
    echo "En main: $v" ;;
  *) sed -n '2,8p' "$0"; exit 1 ;;
esac
