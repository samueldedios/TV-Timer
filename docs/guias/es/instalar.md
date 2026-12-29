# Instalar TV Timer

[← Volver al inicio](../../../README.md)

## Instalar en el TV

1. En el TV, abre el APK de TV Timer con un administrador de archivos.
2. Abre TV Timer, crea el PIN y entra a **Permisos y PIN**.
3. Activa **Mostrar sobre otras apps** y **Acceso a uso**. Activa también **Seguir activa en segundo plano** si tu TV lo permite. En Android 15 o posterior, si salen bloqueados, abre Ajustes > Apps > TV Timer y elige **Permitir ajustes restringidos**; si el TV no ofrece esa opción, usa `configurar-tv`. El menú debe decir "Protección activa".
   O deja que la app lo haga: **Dar permisos con un botón** da los tres y los comprueba.
4. Prueba con **YouTube: sesión y descanso > Probar bloqueo de 1 minuto**.
5. Pon **Ajustes** del TV en cero dentro de **Apps**, para que nadie quite los permisos.

### Inicio automático en otros equipos

En los Android TV y TV box que no restringen el inicio, activa **Permisos y PIN > Inicio automático**. La app abre, uno por uno, los permisos que falten; no usa adb ni PC. Después apaga y enciende el equipo: al abrir TV Timer verás si funcionó. El mismo botón lo apaga.

### Que se inicie en segundos al encender un TCL

Los TCL traen **Protector de Seguridad** (Safety Guard), que puede impedir que otras apps se inicien solas. Haz los pasos en orden y prueba después de cada uno:

1. **Quick start.** En el TV, activa **Ajustes > Sistema > Energía > Quick start** (inicio rápido). El TV queda en espera al apagarlo y TV Timer se bloquea en ese momento, así que la pantalla ya está puesta al encenderlo. Gasta algo más de energía en espera.
2. **Protector de Seguridad.** Abre **Permisos y PIN > Iniciar al encender el TV > Abrir Protector de Seguridad**. Entra a los permisos, busca el inicio automático (Auto Launch), apaga la gestión automática y permite TV Timer. Hace falta para cuando se corta la luz y para que el TV no cierre la app.
3. **Si esa opción no aparece, usa el botón.** En **Permisos y PIN > Dar permisos con un botón**, pulsa **Dar y comprobar permisos**. Si falta la Depuración USB, te lleva a activarla y sigue al volver; cuando el TV pregunte, elige **Permitir siempre**. La app da los permisos por adb en este mismo TV, vuelve a leer cada uno y marca ✓ o ✗. Después pulsa **Reiniciar el TV y probar el inicio**: al volver a abrir TV Timer verás si arrancó solo. Al final, **Terminar y apagar la depuración**. También puedes ejecutar `configurar-inicio` desde una PC. Según otros usuarios, en unos TCL el permiso se conserva y en otros se pierde al reiniciar o al cortarse la luz.
4. **Servidor en casa.** Si el permiso se pierde, un contenedor puede abrir TV Timer cuando el TV se enciende, sin `adb`. Está en [servidor/README.md](../../../servidor/README.md#abrir-tv-timer-al-encender-el-tv).

Como respaldo, la app también programa un repaso cada 15 minutos. **Permisos y PIN** muestra si el último reinicio funcionó.

## Pasar de la 3.37 o una anterior

Desde la 3.38 la app tiene otro identificador y se instala como una app nueva. Haz esto una sola vez:

1. En la app anterior, abre la web del TV y entra a **Historial > Copia del historial > Exportar**. Anota también tus límites y horarios.
2. Si estaba vinculada con el panel, desvincúlala en **Control web > Vincular con el panel**.
3. Instala la versión nueva, crea el PIN, da los permisos y vuelve a poner los límites.
4. En la web de la app nueva, usa **Importar** con el archivo del paso 1.
5. En el menú de la app nueva pulsa **Quitar la versión anterior** y desinstálala. Si no te deja, apaga primero en ella el administrador del dispositivo, en **Permisos y PIN**.

## Activar todas las funciones

Recién instalada, TV Timer aplica límites, horas de dormir y sesiones. Para bloquear Shorts y canales, ver títulos, contar bien las pausas y apagar el TV en un bloqueo largo, hace falta un paso más, una sola vez:

1. Abre **Permisos y PIN > Activar todas las funciones** y pulsa **Activar**.
2. Si la Depuración USB está apagada, te lleva a activarla. Al volver, pulsa **Activar** otra vez.
3. Cuando el TV pregunte, elige **Permitir siempre**.
4. La app se cierra y vuelve a abrirse sola, con el mismo PIN, los hijos y los límites. Ya puedes apagar la depuración.

**Qué hace ese botón.** Baja de este repositorio el APK con todas las funciones, comprueba su huella SHA-256 y lo instala por `adb` en el mismo TV. Son dos archivos porque Android exige que una app declare Accesibilidad y notificaciones al instalarse, y Google Play Protect [bloquea](https://developers.google.com/android/play-protect/warning-dev-guidance) las que lo hacen cuando se abren desde un navegador, un chat o un administrador de archivos. No hace falta desactivar Play Protect.

### Con una PC

Si el botón no funciona en tu TV, hazlo con `adb`:

1. En el TV, activa las opciones de desarrollador y la depuración por red.
2. En una PC con `adb`, descarga este repositorio y ejecuta dentro de su carpeta:

```
configurar-tv.bat IP_DEL_TV:5555      (Windows)
./configurar-tv.sh IP_DEL_TV:5555     (Linux o macOS)
```

Con "Depuración inalámbrica", vincula primero con `adb pair IP:PUERTO` y usa el puerto que muestre el TV.

3. Crea el PIN en el TV y prueba con **YouTube: sesión y descanso > Probar bloqueo de 1 minuto**.
4. Desactiva la depuración.

Para que nadie cambie los permisos, pon **Ajustes** del TV en cero dentro de **Apps**.

## Si tenías una versión 2.x

La app se llamaba Pausa TV. Desde la 3.0 tiene otro identificador y otra firma, así que Android la trata como una app nueva. Anota tus límites, desinstala la anterior e instala esta. Hay que volver a crear el PIN y a dar los permisos. No dejes las dos instaladas: ambas bloquearían el TV.

## Si olvidas el PIN

`adb uninstall io.github.samueldedios.tvtimer` (si activaste el administrador, quítalo primero en los ajustes de seguridad del TV).

## Actualizar desde la app

Desde la 3.43, TV Timer busca versiones nuevas en este repositorio dos veces al día. Cuando hay una, avisa en el menú de ajustes del TV y en la web. Se instala desde **Acerca de > Actualizaciones** con **Actualizar**; no se instala nada sin pedirlo.

- La primera vez, Android puede pedir que permitas a TV Timer instalar apps. **Dar permisos con un botón** también da ese permiso.
- Desde Android 12 suele instalarse sin más preguntas. En los anteriores hay que aceptar en el TV.
- El PIN, los hijos, los límites y el historial se conservan.
- Para dejar de buscar, apaga **Avisar si hay una versión nueva**.
- **Canal:** el **oficial** es el recomendado. **Desarrollo** recibe las versiones antes, y pueden tener errores. Al volver al oficial, el TV se queda con la que tiene hasta que salga una oficial más nueva: Android no deja bajar de versión.

![El canal se elige aquí, en el TV, o en la web](../../../docs/img/es/actualizaciones.png)
