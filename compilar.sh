#!/bin/bash
# Prueba y arma las dos ediciones. Deja TV-Timer.apk (completa) y TV-Timer-directa.apk en esta carpeta.
#
# Ubuntu 24.04: sudo apt install $(cat herramientas/paquetes.txt)
#
# Variables opcionales:
#   ALMACEN, CLAVE_ALMACEN, ALIAS   almacén de firma. Sin ellas usa clave.jks, y la crea si no existe.
#   SIN_FIRMA=1   arma solo la edición directa, sin pruebas ni firma, para F-Droid: TV-Timer-directa-sin-firma.apk
#   TIENDA=google   arma solo la edición de Google Play, sin pruebas: TV-Timer-google.aab y, para probar en un TV, TV-Timer-google.apk.
#                   Necesita BUNDLETOOL=ruta/de/bundletool-all.jar (github.com/google/bundletool)
#   SDK_HERRAMIENTAS   carpeta build-tools del SDK de Android: usa su aapt, zipalign y d8 en vez de los de Ubuntu
#   ANDROID_JAR, FRAMEWORK_RES, JSON_JAR   rutas de las herramientas, si no son las de Ubuntu.
set -euo pipefail
F=${FRAMEWORK_RES:-/usr/share/android-framework-res/framework-res.apk}
cd "$(dirname "$0")"
J=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
JSON=${JSON_JAR:-/usr/share/java/json-android.jar}
export ALMACEN=${ALMACEN:-clave.jks}
# La clave por defecto solo protege un archivo local que nunca se sube. Para publicar, usa la tuya.
export CLAVE_ALMACEN=${CLAVE_ALMACEN:-tvtimer}
export ALIAS=${ALIAS:-tvtimer}

export LC_ALL=C.UTF-8 TZ=UTC
SIN_FIRMA=${SIN_FIRMA:-}
TIENDA=${TIENDA:-}
[ -z "$TIENDA" ] || { [ "$TIENDA" = google ] && [ -f "${BUNDLETOOL:-}" ]; } || { echo "TIENDA solo puede ser google, y necesita BUNDLETOOL"; exit 1; }
SDK_HERRAMIENTAS=${SDK_HERRAMIENTAS:-}
PATH=${SDK_HERRAMIENTAS:+$SDK_HERRAMIENTAS:}$PATH

rm -rf build; mkdir -p build/gen build/cls build/t
[ -n "$SIN_FIRMA" ] || [ -f "$ALMACEN" ] || keytool -genkeypair -keystore "$ALMACEN" -storepass:env CLAVE_ALMACEN -keypass:env CLAVE_ALMACEN -alias "$ALIAS" -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=TV Timer"
# 1. Código de la app
FUENTES=()
while IFS= read -r x; do
  # La edición de Google Play cambia estos archivos por los suyos
  [ -n "$TIENDA" ] && [ -f "tienda/$TIENDA/src/$(basename "$x")" ] && x="tienda/$TIENDA/src/$(basename "$x")"
  FUENTES+=("$x")
done < <(find src -name '*.java' | sort)
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$F"
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$J" -d build/cls "${FUENTES[@]}" $(find build/gen -name '*.java')

if [ -z "$SIN_FIRMA$TIENDA" ]; then
# 2. Pruebas: reglas, idiomas, cliente adb y animaciones. Corren en la PC, sin Android
javac -nowarn -encoding UTF-8 -d build/t src/io/github/samueldedios/tvtimer/{Colores,Ntp,Zonas,Motor,Pin,Teclas,Intentos,Reglas,Ingreso,Personas,Reloj,Contenido,Equipo,Reto,Ayudante,Registro,Compartir,Qr,Adb,Cuadro,NombreRed,Web,Acceso}.java test/Prueba.java
java -cp build/t io.github.samueldedios.tvtimer.Prueba
python3 test/idiomas.py
python3 test/ficha.py
python3 herramientas/anunciar.py --revisar
# Los turnos: el Control de la app, con un TV simulado
mkdir -p build/turnos
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$J" -d build/turnos $(find test/turnos build/gen -name '*.java') src/io/github/samueldedios/tvtimer/{Colores,Control,Datos,Personas,Acceso,Zonas,Reglas,Motor,Ingreso,Intentos,Reloj,Equipo,Registro,Reto,Contenido,Anfitrion,Pin,Historial,Compartir,Adb,Ayudante}.java
java -cp "build/turnos:$JSON:$J" io.github.samueldedios.tvtimer.PruebaTurnos 100
mkdir -p build/adb
javac -nowarn -encoding UTF-8 -d build/adb src/io/github/samueldedios/tvtimer/{Adb,Ayudante}.java test/adb/PruebaAdb.java
python3 test/adb/prueba_adb.py
mkdir -p build/web
javac -nowarn -encoding UTF-8 -cp "$JSON" -d build/web src/io/github/samueldedios/tvtimer/{Motor,Reglas,Ingreso,Personas,Equipo,Pronostico,Ntp,Zonas,Intentos,Registro,Acceso,Seguro,Web,Historial,ArchivoConfig,Version,Edicion,Colores,Ordenes,Historico,Mandos,Teclas,NombreRed}.java test/web/*.java
java -cp "build/web:$JSON" io.github.samueldedios.tvtimer.PruebaWeb
python3 test/web/prueba_web.py "build/web:$JSON"
python3 test/web/prueba_https.py "build/web:$JSON"
mkdir -p build/panel
javac -nowarn -encoding UTF-8 -cp "$JSON" -d build/panel $(find test/panel build/gen -name '*.java') src/io/github/samueldedios/tvtimer/{Panel,RedPanel,Reporte,Cliente,Reglas,Motor,Equipo,Historial,Personas,Ingreso,Acceso,Intentos}.java
java -cp "build/panel:$JSON" io.github.samueldedios.tvtimer.PruebaPanel
mkdir -p build/g
javac -nowarn -encoding UTF-8 -cp "$JSON" -d build/g test/grafico/android/graphics/*.java src/io/github/samueldedios/tvtimer/{Colores,Dibujo,Lottie}.java test/grafico/Previa.java
java -Djava.awt.headless=true -cp "build/g:$JSON" io.github.samueldedios.tvtimer.Previa res/raw
mkdir -p build/claro; java -Djava.awt.headless=true -cp "build/g:$JSON" io.github.samueldedios.tvtimer.Previa res/raw build/claro assets/nunito.ttf claro
fi

# 3. Las dos ediciones comparten el mismo código y cambian el manifiesto
if [ -n "$SDK_HERRAMIENTAS" ]; then
  d8 --release --min-api 21 --lib "$J" --output build $(find build/cls -name '*.class' | sort)
else
  dalvik-exchange --dex --output=build/classes.dex build/cls
fi

# armar MANIFIESTO RECURSOS SALIDA
armar() {
  # shellcheck disable=SC2086
  aapt package -f -0 arsc -M "$1" ${PROPIOS:-} -S "$2" -A assets -I "$F" -F build/a.apk
  (cd build && aapt add a.apk classes.dex)
  python3 parche_manifiesto.py build/a.apk build/p.apk
  zipalign -f -p 4 build/p.apk build/b.apk
  if [ -n "$SIN_FIRMA" ]; then cp build/b.apk "$3"; return; fi
  apksigner sign --ks "$ALMACEN" --ks-pass env:CLAVE_ALMACEN --ks-key-alias "$ALIAS" --out "$3" build/b.apk
  apksigner verify -v --min-sdk-version 21 "$3"
}
[ -n "$SIN_FIRMA$TIENDA" ] || armar AndroidManifest.xml res TV-Timer.apk

# Edición directa: sin Accesibilidad, notificaciones ni administrador
mkdir -p build/directa
sed '/<!--completa-->/,/<!--\/completa-->/d' AndroidManifest.xml > build/directa/AndroidManifest.xml
# Las tiendas actualizan ellas mismas: sus ediciones no pueden instalar nada
[ -z "$SIN_FIRMA$TIENDA" ] || sed -i '/<!--propia-->/,/<!--\/propia-->/d' build/directa/AndroidManifest.xml
cp -r res build/directa/res
rm build/directa/res/xml/accesibilidad.xml build/directa/res/xml/admin.xml
if [ -n "$TIENDA" ]; then
  # Google pide declarar así las apps de control parental
  sed -i 's|<!--tienda-->|<meta-data android:name="isMonitoringTool" android:value="child_monitoring" />|' build/directa/AndroidManifest.xml
  # Los textos propios de la tienda van primero: ganan a los de res/
  PROPIOS="-S tienda/$TIENDA/res" armar build/directa/AndroidManifest.xml build/directa/res "TV-Timer-$TIENDA.apk"
  herramientas/paquete.sh build/b.apk "TV-Timer-$TIENDA.aab"
  exit
fi
armar build/directa/AndroidManifest.xml build/directa/res "TV-Timer-directa${SIN_FIRMA:+-sin-firma}.apk"
