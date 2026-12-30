# Publicar en Google Play y en F-Droid

Revisado el 29 de diciembre de 2026 con las normas publicadas por cada tienda. Las normas cambian: vuelve a mirarlas antes de enviar.

## Tres formas de repartir la misma app

| | GitHub | Google Play | F-Droid |
|---|---|---|---|
| Archivo | `TV-Timer-X.Y-directa.apk` | `TV-Timer-google.aab` | Lo compila F-Droid |
| Se arma con | `compilar.sh` | `TIENDA=google BUNDLETOOL=… compilar.sh` | `SIN_FIRMA=1 compilar.sh` |
| Límites, dormir, PIN, web, historial | Sí | Sí | Sí |
| **Activar todas las funciones** | Sí | No | No |
| Dar permisos, reiniciar y apagar por la depuración | Sí | No | Sí |
| Se actualiza | Sola, desde GitHub | Desde la tienda | Desde la tienda |

Google Play no permite que una app [se actualice o baje código por su cuenta](https://support.google.com/googleplay/android-developer/answer/9888379), ni usar el permiso de instalar apps para eso. Por eso su edición no lleva el actualizador ni el cliente `adb`: [`tienda/google/src`](../tienda/google/src) los reemplaza por clases vacías, y `compilar.sh` quita los permisos.

## Google Play

### Listo en el código

- [x] Formato [Android App Bundle](https://developer.android.com/docs/quality-guidelines/tv-app-quality), con los tres idiomas siempre incluidos.
- [x] API 36. Para TV [se pide 34 o más](https://support.google.com/googleplay/android-developer/answer/11926878).
- [x] Sin código nativo: cumple con 64 bits y con páginas de 16 KB.
- [x] `LEANBACK_LAUNCHER`, banner de 320×180 con el nombre, sin exigir pantalla táctil, y todo con flechas.
- [x] [`isMonitoringTool` = `child_monitoring`](https://support.google.com/googleplay/android-developer/answer/12955211), obligatorio en control parental. Play Protect avisará en el TV que hay una app de supervisión: es lo esperado.
- [x] Sin permisos de instalar apps, Accesibilidad, notificaciones ni administrador.
- [x] Explicación y aceptación dentro de la app antes de pedir **Acceso a uso**.
- [x] Política de privacidad [en español](PRIVACIDAD.md), [inglés](PRIVACY.md) y [portugués](PRIVACIDADE.md), y en la app, en **Acerca de**.
- [x] Gráfico de 1024×500, banner de TV de 1280×720 e icono de 512×512, en [`tienda/google/ficha`](../tienda/google/ficha).
- [x] Título, resumen y descripción dentro de los límites (30, 80 y 4000 letras), en [`fastlane`](../fastlane/metadata/android).

### Lo que falta y solo puede hacer el titular

- [ ] **Cuenta de Play Console**, con el pago único y la identidad verificada.
- [ ] **Clave de firma.** Al crear la app, elige subir la misma clave con la que se firman los APK de GitHub. Así quien ya la tiene no debe desinstalarla, y el identificador queda con una sola clave. Antes, cambia la contraseña del almacén y guarda dos copias.
- [ ] **Capturas reales del TV.** Las de la ficha son recreaciones, y Google pide al menos una sin retocar.
- [ ] **Prueba cerrada:** si la cuenta es personal y posterior al 13 de noviembre de 2023, [12 personas durante 14 días seguidos](https://support.google.com/googleplay/android-developer/answer/14151465).
- [ ] **Activar el formato Android TV** en la configuración avanzada, para que revisen la app para TV.
- [ ] **Declaraciones** (abajo) y dos videos cortos grabados en un TV.
- [ ] **Clasificación de contenido** y **público objetivo: 18 años o más**. La configura un adulto; marcar edades de niños la somete además a la política de Familias.

### Qué responder

**Servicio en primer plano, uso especial.** «Control parental: mide el uso de cada app y muestra el bloqueo cuando se acaba el tiempo. Debe seguir activo mientras se usan otras apps; si se interrumpe, los límites dejan de aplicarse». Video: poner 1 minuto de límite, abrir una app y esperar el bloqueo.

**Servicio en primer plano, proyección de pantalla.** «El adulto ve en vivo la pantalla del TV desde su propia red. Viene apagado, lo activa un adulto y Android pide permiso cada vez». Video: activarlo, aceptar el aviso y verlo en el celular.

**Acceso a uso y mostrar sobre otras apps.** Son la función principal: saber qué app está abierta y poner encima la pantalla de bloqueo.

**Seguridad de los datos.** El autor no recibe datos. Con el control web o un servidor propio, los datos van a donde el usuario decide. La hora se pide a time.cloudflare.com o time.google.com sin enviar datos. Si se pone una ciudad, open-meteo.com recibe la ubicación aproximada: decláralo como dato opcional, para el funcionamiento de la app y enviado con cifrado. Lee las definiciones de «recopilar» y «compartir» en el formulario antes de responder; la respuesta debe coincidir con la política de privacidad.

**Acceso para los revisores.** No hay cuentas. El PIN se crea al abrir la app.

### Riesgos

- Google revisa con más cuidado las apps que bloquean a otras. Pueden pedir más explicaciones o rechazarla la primera vez.
- Incluir Accesibilidad (Shorts y canales) es posible, con [una declaración y un video](https://support.google.com/googleplay/android-developer/answer/10964491) aparte. Conviene intentarlo después de que aprueben esta edición.

## F-Droid

La receta, la ficha y los pasos están en [`fdroid/README.md`](../fdroid/README.md).

- [x] Licencia libre (GPL-3.0-or-later) y sin bibliotecas de terceros.
- [x] Sin anuncios, rastreadores ni servicios de Google.
- [x] Se compila con su receta en su propio entorno, dos veces, y sale el mismo archivo. Se comprueba en cada cambio.
- [x] No descarga programas: su edición no lleva los permisos y la función no aparece.
- [x] La temperatura, el control web y el envío a un servidor vienen apagados.
- [ ] **Seis meses de desarrollo público:** desde el 27 de junio de 2027. [La norma](https://f-droid.org/docs/Inclusion_Policy/) admite excepciones, por ejemplo si ya tiene usuarios.
- [ ] Etiqueta `vX.Y`, capturas reales y prueba en un TV del APK de la receta.

Puede llevar el aviso *Non-Free Network Services* por las funciones para YouTube. No impide publicarla; lo deciden ellos.

## Si está en las dos

Cada tienda firma con su clave. Para pasar de una a otra hay que desinstalar y volver a poner los límites, salvo entre GitHub y Google Play si se usa la misma clave.
