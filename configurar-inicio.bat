@echo off
rem Da a TV Timer los permisos que el TV no muestra en sus ajustes y le permite iniciarse al encender. Uso: configurar-inicio.bat IP_DEL_TV:PUERTO   (requiere adb)
if "%1"=="" (echo Uso: configurar-inicio.bat IP_DEL_TV:PUERTO & exit /b 1)
set P=io.github.samueldedios.tvtimer
adb connect %1
adb -s %1 shell monkey -p %P% -c android.intent.category.LEANBACK_LAUNCHER 1
timeout /t 3 >nul
adb -s %1 shell appops set %P% SYSTEM_ALERT_WINDOW allow
adb -s %1 shell appops set %P% GET_USAGE_STATS allow
adb -s %1 shell pm grant %P% android.permission.POST_NOTIFICATIONS
adb -s %1 shell appops set %P% AUTO_START allow
adb -s %1 shell appops set %P% APP_AUTO_START allow
adb -s %1 shell appops set %P% ASSOC_START allow
adb -s %1 shell appops write-settings
adb -s %1 shell dumpsys deviceidle whitelist +%P%
echo Una de las dos ordenes puede dar error: el nombre cambia segun el modelo.
echo Resultado (debe decir allow):
adb -s %1 shell appops get %P% | findstr "AUTO_START ASSOC_START"
echo Ahora desenchufa el TV 10 segundos y comprueba si aparece TV Timer.
echo Despues de reiniciar, esto muestra si el TV bloqueo el inicio:
echo   adb -s %1 shell "logcat -d | grep TclAppBoot | grep tvtimer"
