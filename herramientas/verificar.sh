#!/bin/bash
# Verificación y auditoría completas, en un solo paso. Uso: ./herramientas/verificar.sh
# Qué revisa cada parte, y qué falta mirar en un TV: docs/VERIFICACION.md
#
# Lo que falta instalar se salta y se dice. Termina con error si algo falla.
cd "$(dirname "$0")/.." || exit 1
fallas=0 saltos=0 registro=$(mktemp -d)
trap 'rm -rf "$registro"' EXIT

# paso NOMBRE ORDEN...
paso() {
  local n=$1; shift
  if "$@" > "$registro/salida" 2>&1; then
    printf '  bien   %s\n' "$n"
  else
    printf '  FALLA  %s\n' "$n"; tail -n 15 "$registro/salida" | sed 's/^/         /'; fallas=$((fallas + 1))
  fi
}
# si PROGRAMA NOMBRE ORDEN...   solo si está instalado
si() {
  if command -v "$1" > /dev/null; then shift; paso "$@"; else printf '  salta  %s: falta %s\n' "$2" "$1"; saltos=$((saltos + 1)); fi
}
modulo() { python3 -c "import $1" 2> /dev/null; }
sin_claves() { ! git ls-files | grep -E '\.(jks|p12|pem|env)$'; }
# La edición directa no puede pedir los permisos más delicados.
directa_limpia() {
  aapt dump xmltree TV-Timer-directa.apk AndroidManifest.xml > "$registro/m" &&
    ! grep -E 'BIND_ACCESSIBILITY_SERVICE|BIND_NOTIFICATION_LISTENER_SERVICE|BIND_DEVICE_ADMIN' "$registro/m"
}
mismas_versiones() {
  local v; v=$(sed -n 's/.*versionName="\([^"]*\)".*/\1/p' AndroidManifest.xml)
  for a in TV-Timer.apk TV-Timer-directa.apk; do aapt dump badging $a 2> /dev/null | grep -q "versionName='$v'" || return 1; done
}

echo "Código"
paso "formato" ./herramientas/formato.sh --revisar
echo "Pruebas y armado"
rm -f TV-Timer.apk TV-Timer-directa.apk
paso "reglas, turnos, textos, adb, web, panel, animaciones, firma" ./compilar.sh
paso "los APK llevan la versión del manifiesto" mismas_versiones
paso "la edición directa no pide permisos sensibles" directa_limpia
if modulo playwright; then paso "página web, en celular y PC, en tres idiomas" python3 test/web/prueba_pagina.py; else echo "  salta  página web: falta playwright"; saltos=$((saltos + 1)); fi
if modulo fastapi && modulo pytest; then paso "servidor de medición" python3 -m pytest -q servidor/pruebas; else echo "  salta  servidor de medición: falta pytest o fastapi"; saltos=$((saltos + 1)); fi
# Al final: vuelve a llenar build/
if [ -f "${BUNDLETOOL:-}" ]; then
  paso "edición de Google Play" env TIENDA=google ./compilar.sh
  paso "la edición de Google Play cumple con la tienda" ./tienda/google/revisar.sh
else echo "  salta  edición de Google Play: falta BUNDLETOOL"; saltos=$((saltos + 1)); fi
echo "Auditoría"
paso "enlaces de la documentación" python3 test/enlaces.py
paso "sin archivos de claves" sin_claves
si gitleaks "sin contraseñas ni claves en el historial" gitleaks detect --no-banner
si pip-audit "dependencias del servidor sin fallos conocidos" pip-audit -r servidor/requirements.txt

echo
[ "$fallas" -eq 0 ] || { echo "$fallas con fallas."; exit 1; }
echo "Todo bien$([ "$saltos" -eq 0 ] || echo ", con $saltos sin revisar"). Falta la lista del TV: docs/VERIFICACION.md"
