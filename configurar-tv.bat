@echo off
rem Uso: configurar-tv.bat IP_DEL_TV:PUERTO   (requiere adb)
rem Reemplaza otros servicios de accesibilidad que esten activos.
if "%1"=="" (echo Uso: configurar-tv.bat IP_DEL_TV:PUERTO & exit /b 1)
set P=pe.homelab.tvtimer
cd /d "%~dp0"
set APK=TV-Timer.apk
if not exist %APK% set APK=apk\TV-Timer-3.26.apk
adb connect %1
adb -s %1 install -r %APK% || exit /b 1
adb -s %1 shell appops set %P% ACCESS_RESTRICTED_SETTINGS allow
adb -s %1 shell appops set %P% SYSTEM_ALERT_WINDOW allow
adb -s %1 shell appops set %P% GET_USAGE_STATS allow
adb -s %1 shell cmd notification allow_listener %P%/%P%.Avisos
adb -s %1 shell pm grant %P% android.permission.POST_NOTIFICATIONS
adb -s %1 shell dumpsys deviceidle whitelist +%P%
adb -s %1 shell settings put secure enabled_accessibility_services %P%/%P%.BloqueoService
adb -s %1 shell settings put secure accessibility_enabled 1
adb -s %1 shell monkey -p %P% -c android.intent.category.LEANBACK_LAUNCHER 1
echo Listo. Crea el PIN en el TV y desactiva la depuracion.
