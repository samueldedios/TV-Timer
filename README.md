![Pausa TV: tiempo de TV con reglas claras](docs/img/banner-es.png)

**Español** | [English](README.en.md) | [Português](README.pt-BR.md)

# Pausa TV

**Ayuda a madres y padres a controlar el tiempo y las apps del TV box.**

Tú pones la regla una vez y el TV la cumple: avisa antes de terminar, muestra una pantalla de "Vuelve en 2 horas" y solo se desbloquea con tu PIN. Para Android TV y Google TV. Sin cuenta y sin anuncios. Los datos se quedan en el TV, salvo que actives el envío a tu propio servidor.

> Versión 2.3, en pruebas. Las reglas de tiempo tienen pruebas automáticas; aún no se ha validado en un TV real.

## Pantallas

| | |
|:---:|:---:|
| ![Bloqueo al terminar la sesión](docs/img/es/bloqueo.png)<br>Bloqueo al terminar la sesión | ![PIN de padres](docs/img/es/pin.png)<br>PIN de padres |
| ![Tiempo extra con PIN](docs/img/es/tiempo-extra.png)<br>Tiempo extra con PIN | ![Menú principal](docs/img/es/menu.png)<br>Menú principal |
| ![Límite por app](docs/img/es/limites.png)<br>Límite por app | ![Hoy de un vistazo](docs/img/es/hoy.png)<br>Hoy de un vistazo |

<sub>Recreaciones hechas a partir del código de la app, con datos de ejemplo. No son capturas de un TV; se reemplazarán con <code>docs/capturas.sh</code>.</sub>

## Funciones

- **YouTube por sesiones:** 30 minutos de uso y 2 horas de descanso con todo el TV bloqueado. Ambos tiempos se cambian.
- **Límite diario por app**, de 15 en 15 minutos. En cero queda bloqueada. Horario igual todos los días, semana y fin de semana, o cada día.
- **Tiempo total de TV** por día.
- **Hora de dormir**, distinta para noches de domingo a jueves y de viernes y sábado.
- **Un programa más:** cuenta de 5 minutos a 2 horas y luego se bloquea.
- **Bloquear el TV ahora**, hasta ingresar el PIN.
- **Tiempo extra** de 15, 30 o 60 minutos desde la pantalla de bloqueo, con PIN.
- **Avisos** a los 5 minutos y a 1 minuto.
- **Shorts y canales:** bloquear Shorts, bloquear canales o permitir solo los marcados.
- **Español, inglés y portugués:** usa el idioma del TV o el que elijas en **Idioma**. Con otros idiomas aparece en inglés.
- **Hoy de un vistazo:** tiempo usado, restante y pausas por app.
- **Medición opcional en tu home lab:** API propia con Prometheus y Home Assistant. Ver [servidor](servidor/README.md).
- El día se reinicia a las 4:00 (configurable). Cambiar la hora a mano no reinicia los límites.
- Si se desactiva Accesibilidad, las apps con límite quedan bloqueadas el resto del día (requiere los permisos de respaldo).

## Descargar

| | [Directa](https://github.com/samueldedios/TV-Timer/raw/main/apk/PausaTV-2.3-directa.apk) | [Completa](https://github.com/samueldedios/TV-Timer/raw/main/apk/PausaTV-2.3.apk) |
|---|---|---|
| Instalación | En el TV, sin PC | Con una PC y `adb` |
| Límites, dormir, sesiones, PIN y tiempo extra | Sí | Sí |
| Shorts, canales y conteo de pausas | No | Sí |
| Bloqueo del botón Inicio en la pantalla de bloqueo | No; la pantalla sigue encima | Sí |
| Permisos | Mostrar sobre otras apps y Acceso a uso | Además, Accesibilidad y notificaciones |

Son versiones de prueba para Android 5.1 o posterior. Certificado de firma, SHA-256: `1eec33f5758c36ed4bfb35b535b00ef318ecbcd7fc2cd9e759c508629240c279`

## Instalar la edición directa

1. En el TV, abre `PausaTV-2.3-directa.apk` con un administrador de archivos.
2. Abre Pausa TV, crea el PIN y entra a **Permisos y PIN**.
3. Activa **Mostrar sobre otras apps** y **Acceso a uso**. El menú debe decir "Protección activa".
4. Prueba con **YouTube: sesión y descanso > Probar bloqueo de 1 minuto**.

## Instalar la edición completa

1. En el TV, activa las opciones de desarrollador y la depuración por red.
2. En una PC con `adb`, descarga este repositorio y ejecuta dentro de su carpeta:

```
configurar-tv.bat IP_DEL_TV:5555      (Windows)
./configurar-tv.sh IP_DEL_TV:5555     (Linux o macOS)
```

Con "Depuración inalámbrica", vincula primero con `adb pair IP:PUERTO` y usa el puerto que muestre el TV.

3. Crea el PIN en el TV y prueba con **YouTube: sesión y descanso > Probar bloqueo de 1 minuto**.
4. Desactiva la depuración.

Para que nadie cambie los permisos, pon **Ajustes** del TV en cero dentro de **Límites por app**.

### Si aparece "Se bloqueó la app para proteger tu dispositivo"

Google Play Protect [bloquea](https://developers.google.com/android/play-protect/warning-dev-guidance) las apps abiertas desde un navegador, un chat o un administrador de archivos cuando declaran acceso a Accesibilidad o a notificaciones. La edición completa necesita ambos: instálala con `configurar-tv` (adb), como se indica arriba. No hace falta desactivar Play Protect.

## Permisos

| Permiso | Para qué |
|---|---|
| Accesibilidad | Saber qué app está en pantalla y mostrar el bloqueo |
| Mostrar sobre otras apps y Acceso a uso | Respaldo si se desactiva Accesibilidad |
| Notificaciones | Ver título y canal de lo que suena en YouTube. No lee notificaciones |
| Internet | Solo se usa si activas el envío a tu servidor. Apagado por defecto |
| Administrador (opcional) | Dificultar la desinstalación |

## Android 16 y anteriores

Funciona desde Android 5.1 (API 22) y apunta a Android 16 (API 36). La revisión está en [docs/ANDROID-16.md](docs/ANDROID-16.md).

## Límites conocidos

- **Shorts es aproximado:** Android no informa si un video es Short. Se bloquean los de hasta 61 segundos o con `#short` en el título, así que también caen videos cortos normales y pueden pasar Shorts más largos.
- Los canales dependen de que la app de YouTube publique el nombre del canal.
- Cuenta el tiempo con la app abierta, aunque esté en pausa. No detecta YouTube dentro de un navegador.
- Un restablecimiento de fábrica elimina la app.

## Si olvidas el PIN

`adb uninstall pe.homelab.pausatv` (si activaste el administrador, quítalo primero en los ajustes de seguridad del TV).

## Compilar

`./compilar.sh` en Ubuntu ejecuta las pruebas y genera `PausaTV.apk`. La primera vez crea `clave.jks`. Guárdala: sin ella no se puede actualizar una app instalada. No se sube al repositorio.
