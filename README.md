![TV Timer: app para controlar el uso de pantallas de los niños](docs/img/banner-es.png)

**Español** | [English](README.en.md) | [Português](README.pt-BR.md)

# TV Timer

**App para controlar el uso de pantallas de los niños.**

Tú pones la regla una vez y el TV la cumple: avisa antes de terminar, muestra una pantalla de "Vuelve en 2 horas" y solo se desbloquea con tu PIN. Para Android TV y Google TV. Sin cuenta y sin anuncios. Los datos se quedan en el TV, salvo que actives el envío a tu propio servidor.

> Versión 3.36, en pruebas. En un TCL con Google TV se ha visto funcionar la instalación, el bloqueo y la pantalla atenuada. El inicio automático también funciona en ese TV y el bloqueo se mantiene; falta probar un corte de luz. No se han probado otros modelos. Las reglas de tiempo tienen pruebas automáticas. Qué trajo cada versión: [CHANGELOG.md](CHANGELOG.md).

## Pantallas para niños

| | |
|:---:|:---:|
| ![Hora de una pausa: jugar](docs/img/es/n-pelota.gif)<br>Hora de una pausa: jugar | ![Pintar](docs/img/es/n-pintar.gif)<br>Pintar |
| ![Montar bicicleta, con casco](docs/img/es/n-bicicleta.gif)<br>Montar bicicleta, con casco | ![Patinar](docs/img/es/n-patines.gif)<br>Patinar |
| ![Leer un cuento](docs/img/es/n-libro.gif)<br>Leer un cuento | ![Bailar](docs/img/es/n-baile.gif)<br>Bailar |
| ![Hora de dormir](docs/img/es/n-dormir.gif)<br>Hora de dormir | ![Pedir ayuda a un adulto](docs/img/es/n-adulto.png)<br>Pedir ayuda a un adulto |
| ![Cuenta final de 10 segundos](docs/img/es/n-final.gif)<br>Cuenta final de 10 segundos | ![Entrada al encender el TV](docs/img/es/n-intro.gif)<br>Entrada al encender el TV |
| ![Cronómetro sobre YouTube](docs/img/es/n-cronometro.png)<br>Cronómetro sobre YouTube | ![Cronómetro en los últimos 5 minutos](docs/img/es/n-cronometro-5.png)<br>Cronómetro en los últimos 5 minutos |
| ![De día, tema claro](docs/img/es/n-claro.png)<br>De día, tema claro | ![De noche, tema oscuro](docs/img/es/n-oscuro.png)<br>De noche, tema oscuro |

## Primera configuración

Al instalarla, el gato y la osita guían a los padres: bienvenida, PIN y cuatro pasos. Se puede salir y seguir después, o repetirla con el botón **Asistente** del menú.

| | |
|:---:|:---:|
| ![Bienvenida](docs/img/es/guia-0.png)<br>Bienvenida | ![1. Perfil](docs/img/es/guia-1.png)<br>1. Perfil |
| ![2. Permisos](docs/img/es/guia-2.png)<br>2. Permisos | ![3. Tiempos de YouTube y de las apps](docs/img/es/guia-3.png)<br>3. Tiempos de YouTube y de las apps |
| ![4. Resumen y prueba](docs/img/es/guia-4.png)<br>4. Resumen y prueba |  |

## Pantallas para adultos

| | |
|:---:|:---:|
| ![Entrada con PIN y resumen del día](docs/img/es/pin.png)<br>Entrada con PIN y resumen del día | ![Permisos y PIN](docs/img/es/permisos.png)<br>Permisos y PIN |
| ![Inicio](docs/img/es/menu.png)<br>Inicio | ![Configuración rápida](docs/img/es/rapida.png)<br>Configuración rápida |
| ![YouTube: sesión y descanso](docs/img/es/youtube.png)<br>YouTube: sesión y descanso | ![Hoy de un vistazo](docs/img/es/hoy.png)<br>Hoy de un vistazo |
| ![Límites por app, con sus íconos](docs/img/es/apps.png)<br>Límites por app, con sus íconos | ![Tiempo extra con PIN](docs/img/es/n-extra.png)<br>Tiempo extra con PIN |
| ![Operación en lugar del PIN](docs/img/es/n-operacion.png)<br>Operación en lugar del PIN | ![PIN u operación](docs/img/es/acceso.png)<br>PIN u operación |
| ![Pantalla atenuada en un bloqueo largo](docs/img/es/n-reposo.png)<br>Pantalla atenuada en un bloqueo largo | ![Fin del tiempo del día, con el horario de la semana](docs/img/es/n-limite.png)<br>Fin del tiempo del día, con el horario de la semana |
| ![De día, tema claro](docs/img/es/menu-claro.png)<br>De día, tema claro | ![De día, tema claro](docs/img/es/apps-claro.png)<br>De día, tema claro |
| ![Permisos con un botón, comprobados uno por uno](docs/img/es/asistente.png)<br>Permisos con un botón, comprobados uno por uno | ![Acerca de, con novedades y licencia](docs/img/es/acerca.png)<br>Acerca de, con novedades y licencia |

<sub>Las animaciones y el dibujo salen del código de la app; las demás pantallas son recreaciones con datos de ejemplo. No son capturas de un TV.</sub>

## Control web

Se maneja desde el celular o la PC, sin tocar el TV y sin instalar nada: la página la sirve la propia app.

![Control web en el celular: ahora, bloqueado, historial y reglas](docs/img/es/web-celular.png)

| | |
|:---:|:---:|
| ![Activarlo en el TV y escanear el código](docs/img/es/web.png)<br>Activarlo en el TV y escanear el código | ![Estadísticas de un mes en la PC](docs/img/es/web-pc.png)<br>Estadísticas de un mes en la PC |

1. En el TV, entra a **Control web** y actívalo. Viene apagado.
2. Escanea el código QR con el celular, en la misma red, y elige tu usuario y crea una contraseña de 8 caracteres o más. El usuario queda fijo al entrar; se cambia en **Reglas** o en el TV.
3. Ponle nombre al TV en **Control web > Nombre del TV**, por ejemplo «TV Sala». Desde entonces lo abres con `http://tv-sala.local:8787`, aunque cambie la IP. Guarda esa dirección en favoritos: la sesión dura 30 días y se renueva con el uso.

**Informe en PDF.** En **Estadísticas**, elige el periodo y pulsa **Informe en PDF**. Son hasta 9 láminas para ver o comentar en familia: lo principal, tiempo por día, apps, horas, días de la semana, bloqueos y tres preguntas para conversar. Se arma en tu navegador; ningún dato sale de tu red.

![Informe en PDF: portada, lo principal y tiempo por día](docs/img/es/informe.png)

**Copia del historial.** El detalle se guarda 31 días y el resumen de cada día, 3 años. En **Historial > Copia del historial**, **Exportar** descarga un archivo e **Importar** lo suma al TV: sirve si reinstalas la app o cambias de TV. Los días repetidos no se duplican. No incluye las capturas.

**Apagar el TV.** Lo deja en espera, como el botón del control. En la edición directa necesita la Depuración USB activada, igual que reiniciar. Para prenderlo se usa el control.

**Si olvidas la contraseña**, en el TV entra a **Control web > Olvidé la contraseña** y pulsa OK dos veces. Se borran el usuario, la contraseña y las sesiones, y aparece un código para crear otros. Las reglas y el historial no cambian.

**Si el nombre no abre**, usa la IP que muestra el TV. Pasa en celulares con un Android antiguo, o si el celular y el TV están en redes separadas. También puedes crear el nombre en tu router; en MikroTik: `/ip dns static add name=tv-sala.lan address=192.168.1.50`, con la IP del TV reservada. La app acepta los finales `.local`, `.lan` y `.home.arpa`.

- **Ahora:** la pantalla del TV **en vivo**, qué se está viendo y cuánto queda. Bloquear, desbloquear, dar 15, 30 o 60 minutos, o poner «un programa más». **Poner el contador en cero** devuelve el tiempo completo del día sin borrar estadísticas; también está en el TV, en **Hoy**. También **reiniciar el TV**: usa la depuración del propio TV, así que la Depuración USB debe quedar activada, con el permiso que se acepta en **Dar permisos con un botón**.
- **Estadísticas:** tiempo por día, por app y por hora, de 7 o 31 días.
- **Historial:** cada día en una línea de tiempo, con lo que se vio, a qué hora y los bloqueos. Se guarda 31 días en el TV, desde que instalas la 3.25.
- **Reglas:** tiempo de TV, sesiones de YouTube, hora de dormir, límite por app y Shorts.

**En vivo.** Pulsa **Ver en vivo**: la imagen cambia cada segundo y medio, sin sonido, y no se guarda. El TV avisa a quien lo ve. En la edición directa, el permiso se da una sola vez con **Permisos y PIN > Dar permisos con un botón**, sin el aviso de grabación de Android: la imagen sale por la depuración del propio TV, que debe quedar activada. También puedes usar el aviso de Android, pero lo repite en cada encendido. La completa, con Android 11 o posterior, no lo necesita. Algunas apps, como las de películas, no dejan copiar su video y se ven en negro.

**Títulos y capturas.** Son opcionales y vienen apagados. Guardan el título, el canal y una miniatura WebP **por minuto**, solo mientras una app reproduce algo. Ocupan alrededor de 1 MB por hora de video y 150 MB como mucho: al llegar ahí se borran las más antiguas. Si al TV le quedan menos de 200 MB, no se guardan. Al encender el TV, un aviso se lo dice a quien lo ve. Los títulos necesitan la **edición completa**; las capturas funcionan también en la directa con la vista en vivo activa. Si el TV entrega el video en negro, se usa la carátula que publica la app. Para pasar de la directa a la completa sin perder tus ajustes, ejecuta `configurar-tv` encima.

**Fuera de casa** no responde, y no conviene abrir el puerto en el router. Entra con una VPN a tu red, como WireGuard. Con el TV desconectado de la red, la página tampoco responde. Más en [SECURITY.md](SECURITY.md).

## Funciones

- **Pantallas para niños:** un gato y una osita invitan a jugar, pintar, montar bicicleta, patinar, leer, bailar o dormir, con 10 frases que van cambiando. También muestran la hora y la fecha. Son 10 animaciones Lottie originales, en `animaciones/` (JSON) y `res/raw/` (dotLottie).
- **Configuración rápida:** tres perfiles listos: Estricto, Equilibrado y Flexible.
- **Tema claro y oscuro:** cambia solo según la hora, claro de 6:00 a 18:00. Las horas se ajustan, o se puede fijar uno en **Apariencia**. La pantalla de dormir es siempre oscura.
- **Información en el bloqueo:** cuenta regresiva hasta que se desbloquea, la hora de vuelta, el motivo y el horario permitido de la semana, con el día de hoy resaltado. Sin horarios puestos, muestra lo visto hoy.
- **Sin sonido detrás del bloqueo:** al bloquearse, la app de video se pausa y se detiene. Si algo sigue sonando, se silencia el TV y el sonido vuelve al desbloquear.
- **Cuida la pantalla:** tras 2 minutos sin tocar el control, el bloqueo queda en negro con la hora tenue, que cambia de lugar cada minuto. A los 5 minutos siguientes queda negro del todo y la edición completa pone el TV en espera (Android 9 o posterior). Cualquier botón enciende la pantalla. El tiempo se cambia en **Apariencia**.
- **Cronómetro en pantalla:** mientras se ve YouTube, arriba a la derecha se muestra el tiempo que queda. Se pone amarillo a los 5 minutos y rojo en el último. Se puede mostrar en todas las apps o quitar.
- **Registro de errores:** en **Acerca de > Registro de errores** se ve qué hizo la app, cuándo se conectó un parlante, si algo tapó el bloqueo y por qué el TV la cerró. Con el código QR de esa pantalla se abre en el celular, en la misma red, para copiarlo, descargarlo o mandarlo por WhatsApp o correo. No guarda el PIN ni qué videos se ven: eso va en el historial, y solo si lo activas. Anota qué app estaba abierta durante un bloqueo.
- **Engranaje en el bloqueo:** con derecha y OK se abren los ajustes, siempre con el PIN. El bloqueo se aparta mientras se ven y vuelve al salir, o si nadie toca nada.
- **PIN u operación matemática:** se elige en **Permisos y PIN > Acceso de adultos**. Puede ser PIN en todo, operación para desbloquear y PIN para los ajustes, o solo operación. Hay dos dificultades: una multiplicación, como en YouTube Kids, o una ecuación para mayores de 12 años. Cada error cambia la operación. Con PIN u operación, al tercer error hay que esperar 5 minutos, aunque se apague el TV.
- **PIN al encender:** el TV arranca bloqueado hasta que un adulto ingresa el PIN. Se puede pedir siempre, solo al reiniciar o nunca. Si hay un descanso, la hora de dormir o el límite del día en curso, apagar y prender no lo reemplaza: sigue su cuenta. Tras un reinicio, la pantalla aparece cuando Android termina de cargar las apps, no antes.
- **SmartTube y TizenTube incluidos:** el límite de YouTube vale también para ellas y suman el mismo tiempo. YouTube Kids y Music van aparte en el límite diario.
- **YouTube por sesiones:** 30 minutos de uso y 2 horas de descanso con todo el TV bloqueado. Ambos tiempos se cambian.
- **Límite diario por app**, de 15 en 15 minutos. En cero queda bloqueada. Horario igual todos los días, semana y fin de semana, o cada día.
- **Tiempo total de TV** por día. Suma el uso de apps: el TV encendido en la pantalla de inicio no cuenta.
- **Hora de dormir**, con horarios separados para las noches de lunes a jueves, viernes, sábado y domingo.
- **Un programa más:** cuenta de 5 minutos a 2 horas y luego se bloquea.
- **Bloquear el TV ahora**, hasta ingresar el PIN.
- **Tiempo extra** de 15, 30 o 60 minutos desde la pantalla de bloqueo, con PIN.
- **Suspender la protección:** un botón en la pantalla de bloqueo, con PIN, deja el TV sin límites ni bloqueos por 3 horas. El tiempo se cambia en **Permisos y PIN** o en la web, de 15 minutos a 12 horas. Lo que se vea sale en las estadísticas, pero no gasta el tiempo del día. Avisa 5 minutos antes de volver, y se puede reanudar antes. Si apagas y prendes el TV mientras tanto, sigue suspendida y no pide PIN.
- **Avisos** a los 5 minutos y a 1 minuto.
- **Shorts y canales:** bloquear Shorts, bloquear canales o permitir solo los marcados.
- **Español, inglés y portugués:** usa el idioma del TV o el que elijas en **Idioma**. Con otros idiomas aparece en inglés.
- **Hoy de un vistazo:** tiempo usado, restante y pausas por app.
- **Medición opcional en tu home lab:** API propia con Prometheus y Home Assistant. Ver [servidor](servidor/README.md).
- El día se reinicia a las 4:00 (configurable). Cambiar la hora o la zona horaria no reinicia los límites. Si viajas, entra una vez con el PIN para aceptar la hora nueva.
- Una pausa voluntaria tan larga como el descanso también renueva la sesión de YouTube.
- Si se desactiva Accesibilidad, las apps con límite quedan bloqueadas el resto del día (requiere los permisos de respaldo).

## Descargar

| | [Directa](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.36-directa.apk) | [Completa](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.36.apk) |
|---|---|---|
| Instalación | En el TV, sin PC | Con una PC y `adb` |
| Límites, dormir, sesiones, PIN y tiempo extra | Sí | Sí |
| Shorts, canales y conteo de pausas | No | Sí |
| Apagar el TV en un bloqueo largo | No; deja la pantalla en negro | Sí, desde Android 9 |
| Bloqueo del botón Inicio en la pantalla de bloqueo | No; la pantalla sigue encima | Sí |
| Permisos | Mostrar sobre otras apps y Acceso a uso | Además, Accesibilidad y notificaciones |

Son versiones de prueba para Android 5.0 o posterior. Certificado de firma, SHA-256: `a436b11e5e7193a32546c0cb86d17b3d69ab9e44e07290e435a5f79823feb9ef`

Los cambios de cada versión están en [CHANGELOG.md](CHANGELOG.md).

### Si tenías una versión 2.x

La app se llamaba Pausa TV. Desde la 3.0 tiene otro identificador y otra firma, así que Android la trata como una app nueva. Anota tus límites, desinstala la anterior e instala esta. Hay que volver a crear el PIN y a dar los permisos. No dejes las dos instaladas: ambas bloquearían el TV.

## Instalar la edición directa

1. En el TV, abre `TV-Timer-3.36-directa.apk` con un administrador de archivos.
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
4. **Servidor en casa.** Si el permiso se pierde, un contenedor puede abrir TV Timer cuando el TV se enciende, sin `adb`. Está en [servidor/README.md](servidor/README.md#abrir-tv-timer-al-encender-el-tv).

Como respaldo, la app también programa un repaso cada 15 minutos. **Permisos y PIN** muestra si el último reinicio funcionó.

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

Para que nadie cambie los permisos, pon **Ajustes** del TV en cero dentro de **Apps**.

### Si aparece "Se bloqueó la app para proteger tu dispositivo"

Google Play Protect [bloquea](https://developers.google.com/android/play-protect/warning-dev-guidance) las apps abiertas desde un navegador, un chat o un administrador de archivos cuando declaran acceso a Accesibilidad o a notificaciones. La edición completa necesita ambos: instálala con `configurar-tv` (adb), como se indica arriba. No hace falta desactivar Play Protect.

## Permisos

| Permiso | Para qué |
|---|---|
| Accesibilidad | Saber qué app está en pantalla y mostrar el bloqueo |
| Mostrar sobre otras apps y Acceso a uso | Respaldo si se desactiva Accesibilidad |
| Notificaciones | Ver título y canal de lo que suena en YouTube. No lee notificaciones |
| Internet | Control web dentro de tu red y envío a tu servidor. Los dos vienen apagados |
| Administrador (opcional) | Dificultar la desinstalación |

## Compatibilidad

| Equipo | Edición directa | Edición completa |
|---|---|---|
| Google TV y Android TV, Android 5.0 a 16 (TCL, Sony, Xiaomi, Hisense, Philips, Chromecast, Onn) | Sí | Sí |
| TV box con Android común (Amlogic, Rockchip, Allwinner) | Sí; a veces hay que dar los permisos con `configurar-inicio` | Sí |
| Equipos de poca memoria con Android 10 o posterior | No: Android no permite mostrar sobre otras apps | Sí |
| Fire TV con Fire OS | Permisos solo con `adb` | Permisos solo con `adb` |
| Samsung (Tizen), LG (webOS), Roku, Fire TV con Vega OS | No usan apps de Android | No |

Es lo que admite el diseño de la app; solo se ha visto funcionar en un TCL. Se adapta a 720p, 1080p y 4K aunque el equipo declare una densidad de tableta. No tiene código nativo, así que sirve en ARM de 32 y 64 bits y en x86. Funciona con control de flechas, teclado, mando de juego, mouse y puntero.

## Android 16 y anteriores

Funciona desde Android 5.0 (API 21) y apunta a Android 16 (API 36). La revisión está en [docs/ANDROID-16.md](docs/ANDROID-16.md).

## Límites conocidos

La revisión independiente de la app está en [docs/REVISION.md](docs/REVISION.md).

- **La edición directa es más fácil de saltar:** sin «Ajustes» en cero, se le pueden quitar los permisos o desinstalarla. Si se quita «Acceso a uso», bloquea el TV hasta que entre un adulto; si se quita «Mostrar sobre otras apps», solo puede avisar con una notificación.
- **Shorts es aproximado:** Android no informa si un video es Short. Se bloquean los de hasta 61 segundos o con `#short` en el título, así que también caen videos cortos normales y pueden pasar Shorts más largos.
- Los canales dependen de que la app de YouTube publique el nombre del canal.
- Cuenta el tiempo con la app abierta, aunque esté en pausa. No detecta YouTube dentro de un navegador.
- Un restablecimiento de fábrica elimina la app.

## Si olvidas el PIN

`adb uninstall pe.homelab.tvtimer` (si activaste el administrador, quítalo primero en los ajustes de seguridad del TV).

## Para programadores

El código está en Java, sin bibliotecas externas, y se compila en Ubuntu sin Android Studio:

```
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

Eso ejecuta las pruebas y genera `TV-Timer.apk` y `TV-Timer-directa.apk`. La primera vez crea `clave.jks`. Guárdala: sin ella no se puede actualizar una app instalada. No se sube al repositorio.

- [Arquitectura](docs/ARQUITECTURA.md): cómo está hecho, qué hace cada clase, y un glosario español–inglés.
- [Cómo colaborar](CONTRIBUTING.md): estilo, pruebas y cómo enviar un cambio.
- [Seguridad](SECURITY.md): contra qué protege y cómo avisar de un problema.

## Acerca de

Desarrollado por **Samuel Dedios**, ingeniero de sistemas e informática, en Lima, Perú.

> Con amor desde Perú para mis amados hijos Elias y Débora

**Tecnologías:** Java y Android SDK sin bibliotecas externas, animaciones Lottie con reproductor propio, y un servidor opcional en Python con FastAPI, SQLite, Prometheus y Docker.

## Licencia

Copyright © 2026 Samuel Dedios. TV Timer es software libre, con la [GNU General Public License](LICENSE) versión 3 o posterior. Puedes usarlo, estudiarlo, compartirlo y modificarlo; si distribuyes una versión modificada, usa la misma licencia y entrega el código. Se ofrece sin garantía.

La letra Nunito se incluye con la [SIL Open Font License](licencias/Nunito-OFL.txt).
