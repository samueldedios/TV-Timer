# Permisos y compatibilidad

[← Volver al inicio](../../../README.md)

## Permisos

| Permiso | Para qué |
|---|---|
| Accesibilidad | Saber qué app está en pantalla y mostrar el bloqueo |
| Mostrar sobre otras apps y Acceso a uso | Respaldo si se desactiva Accesibilidad |
| Notificaciones | Ver título y canal de lo que suena en YouTube. No lee notificaciones |
| Internet | Control web dentro de tu red y envío a tu servidor. Los dos vienen apagados. La hora se pide a un servidor público; se puede apagar. Si pones tu ciudad, también la temperatura de open-meteo.com |
| Instalar apps | Solo para que TV Timer instale sus propias versiones nuevas, cuando lo pides |
| Administrador (opcional) | Dificultar la desinstalación |

## Compatibilidad

| Equipo | Recién instalada | Con todas las funciones |
|---|---|---|
| Google TV y Android TV, Android 5.0 a 16 (TCL, Sony, Xiaomi, Hisense, Philips, Chromecast, Onn) | Sí | Sí |
| TV box con Android común (Amlogic, Rockchip, Allwinner) | Sí; a veces hay que dar los permisos con `configurar-inicio` | Sí |
| Equipos de poca memoria con Android 10 o posterior | No: Android no permite mostrar sobre otras apps | Sí |
| Fire TV con Fire OS | Permisos solo con `adb` | Permisos solo con `adb` |
| Samsung (Tizen), LG (webOS), Roku, Fire TV con Vega OS | No usan apps de Android | No |

Es lo que admite el diseño de la app; solo se ha visto funcionar en un TCL. Se adapta a 720p, 1080p y 4K aunque el equipo declare una densidad de tableta. No tiene código nativo, así que sirve en ARM de 32 y 64 bits y en x86. Funciona con control de flechas, teclado, mando de juego, mouse y puntero.

## Android 16 y anteriores

Funciona desde Android 5.0 (API 21) y apunta a Android 16 (API 36). La revisión está en [docs/ANDROID-16.md](../../../docs/ANDROID-16.md).
