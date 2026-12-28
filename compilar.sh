#!/bin/bash
# Ubuntu: apt install aapt android-framework-res apksigner zipalign dalvik-exchange android-sdk-platform-23 default-jdk libandroid-json-org-java
set -e
F=${FRAMEWORK_RES:-/usr/share/android-framework-res/framework-res.apk}
cd "$(dirname "$0")"
J=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
JSON=${JSON_JAR:-/usr/share/java/json-android.jar}
rm -rf build; mkdir -p build/gen build/cls build/t
[ -f clave.jks ] || keytool -genkeypair -keystore clave.jks -storepass tvtimer -keypass tvtimer -alias tvtimer -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=TV Timer"
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$F"
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$J" -d build/cls $(find src build/gen -name '*.java')
javac -nowarn -encoding UTF-8 -d build/t src/pe/homelab/tvtimer/{Motor,Pin,Intentos,Reglas,Reloj,Contenido,Equipo,Reto,Ayudante,Registro,Compartir,Qr}.java test/Prueba.java
java -cp build/t pe.homelab.tvtimer.Prueba
python3 test/idiomas.py
mkdir -p build/adb
javac -nowarn -encoding UTF-8 -d build/adb src/pe/homelab/tvtimer/{Adb,Ayudante}.java test/adb/PruebaAdb.java
python3 test/adb/prueba_adb.py
mkdir -p build/g
javac -nowarn -encoding UTF-8 -cp "$JSON" -d build/g test/grafico/android/graphics/*.java src/pe/homelab/tvtimer/{Dibujo,Lottie}.java test/grafico/Previa.java
java -Djava.awt.headless=true -cp "build/g:$JSON" pe.homelab.tvtimer.Previa res/raw
mkdir -p build/claro; java -Djava.awt.headless=true -cp "build/g:$JSON" pe.homelab.tvtimer.Previa res/raw build/claro assets/nunito.ttf claro
dalvik-exchange --dex --output=build/classes.dex build/cls

# armar MANIFIESTO RECURSOS SALIDA
armar() {
  aapt package -f -0 arsc -M "$1" -S "$2" -A assets -I "$F" -F build/a.apk
  (cd build && aapt add a.apk classes.dex)
  python3 parche_manifiesto.py build/a.apk build/p.apk
  zipalign -f -p 4 build/p.apk build/b.apk
  apksigner sign --ks clave.jks --ks-pass pass:tvtimer --out "$3" build/b.apk
  apksigner verify -v --min-sdk-version 21 "$3"
}
armar AndroidManifest.xml res TV-Timer.apk

# Edición directa: sin Accesibilidad, notificaciones ni administrador
mkdir -p build/directa
sed '/<!--completa-->/,/<!--\/completa-->/d' AndroidManifest.xml > build/directa/AndroidManifest.xml
cp -r res build/directa/res
rm build/directa/res/xml/accesibilidad.xml build/directa/res/xml/admin.xml
armar build/directa/AndroidManifest.xml build/directa/res TV-Timer-directa.apk
