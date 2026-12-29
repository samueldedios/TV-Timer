#!/bin/bash
# Convierte un APK ya armado en un Android App Bundle, el formato que pide Google Play. Lo llama compilar.sh.
#   herramientas/paquete.sh ENTRADA.apk SALIDA.aab
# Firma con ALMACEN, CLAVE_ALMACEN y ALIAS: en Google Play esa es la clave de subida.
set -euo pipefail
b=$(mktemp -d); trap 'rm -rf "$b"' EXIT
aapt2 convert --output-format proto -o "$b/p.apk" "$1"
mkdir -p "$b/base/manifest" "$b/base/dex"
unzip -q "$b/p.apk" -d "$b/base"
mv "$b/base/AndroidManifest.xml" "$b/base/manifest/"; mv "$b"/base/*.dex "$b/base/dex/"
(cd "$b/base" && find . -type f | sort | zip -q -X "$b/base.zip" -@)
# El idioma se elige dentro de la app: sin esto, Google Play entregaría solo el del TV.
echo '{"optimizations":{"splitsConfig":{"splitDimension":[{"value":"LANGUAGE","negate":true}]}}}' > "$b/c.json"
rm -f "$2"
java -jar "$BUNDLETOOL" build-bundle --config="$b/c.json" --modules="$b/base.zip" --output="$2"
jarsigner -keystore "$ALMACEN" -storepass:env CLAVE_ALMACEN -keypass:env CLAVE_ALMACEN -sigalg SHA256withRSA -digestalg SHA-256 "$2" "$ALIAS" > /dev/null
java -jar "$BUNDLETOOL" validate --bundle="$2" > /dev/null
echo "Listo: $2"
