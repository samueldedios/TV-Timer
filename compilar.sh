#!/bin/bash
# Ubuntu: apt install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 default-jdk
set -e
cd "$(dirname "$0")"
J=${ANDROID_JAR:-/usr/lib/android-sdk/platforms/android-23/android.jar}
rm -rf build; mkdir -p build/gen build/cls build/t
[ -f clave.jks ] || keytool -genkeypair -keystore clave.jks -storepass pausatv -keypass pausatv -alias pausa -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Pausa TV"
aapt package -f -m -J build/gen -M AndroidManifest.xml -S res -I "$J"
javac -nowarn -encoding UTF-8 -source 8 -target 8 -bootclasspath "$J" -d build/cls $(find src build/gen -name '*.java')
javac -nowarn -encoding UTF-8 -d build/t src/pe/homelab/pausatv/{Motor,Pin,Reglas,Reloj,Contenido}.java test/Prueba.java
java -cp build/t pe.homelab.pausatv.Prueba
dalvik-exchange --dex --output=build/classes.dex build/cls
aapt package -f -0 arsc -M AndroidManifest.xml -S res -I "$J" -F build/a.apk
(cd build && aapt add a.apk classes.dex)
zipalign -f -p 4 build/a.apk build/b.apk
apksigner sign --ks clave.jks --ks-pass pass:pausatv --out PausaTV.apk build/b.apk
apksigner verify -v --min-sdk-version 22 PausaTV.apk
