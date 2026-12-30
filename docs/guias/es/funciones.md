# Funciones y límites conocidos

[← Volver al inicio](../../../README.md)

## Funciones

- **Pantallas para niños:** un gato y una osita invitan a jugar, pintar, montar bicicleta, patinar, leer, bailar o dormir, con 10 frases que van cambiando. También muestran la hora y la fecha. Son 10 animaciones Lottie originales, en `animaciones/` (JSON) y `res/raw/` (dotLottie).
- **Configuración rápida:** tres perfiles listos: Estricto, Equilibrado y Flexible.
- **Tema claro y oscuro:** cambia solo según la hora, claro de 6:00 a 18:00. Las horas se ajustan, o se puede fijar uno en **Apariencia**. La pantalla de dormir es siempre oscura.
- **Información en el bloqueo:** cuenta regresiva hasta que se desbloquea, la hora de vuelta, el motivo y el horario permitido de la semana, con el día de hoy resaltado. Sin horarios puestos, muestra lo visto hoy.
- **Sin sonido detrás del bloqueo:** al bloquearse, la app de video se pausa y se detiene. Si algo sigue sonando, se silencia el TV y el sonido vuelve al desbloquear.
- **Cuida la pantalla:** tras 2 minutos sin tocar el control, el bloqueo queda en negro con la hora tenue, que cambia de lugar cada minuto. A los 5 minutos siguientes queda negro del todo y con todas las funciones activas el TV pasa a espera (Android 9 o posterior). Cualquier botón enciende la pantalla. El tiempo se cambia en **Apariencia**.
- **Cronómetro en pantalla:** mientras se ve YouTube, arriba a la derecha se muestra el tiempo que queda. Se pone amarillo a los 5 minutos y rojo en el último. Se puede mostrar en todas las apps o quitar.
- **Registro de errores:** en **Acerca de > Registro de errores** se ve qué hizo la app, cuándo se conectó un parlante, si algo tapó el bloqueo y por qué el TV la cerró. Con el código QR de esa pantalla se abre en el celular, en la misma red, para copiarlo, descargarlo o mandarlo por WhatsApp o correo. No guarda el PIN ni qué videos se ven: eso va en el historial, y solo si lo activas. Anota qué app estaba abierta durante un bloqueo.
- **Engranaje en el bloqueo:** con derecha y OK se abren los ajustes, siempre con el PIN. El bloqueo se aparta mientras se ven y vuelve al salir, o si nadie toca nada.
- **PIN u operación matemática:** se elige en **Permisos y PIN > Acceso de adultos**. Puede ser PIN en todo, operación para desbloquear y PIN para los ajustes, o solo operación. Hay dos dificultades: una multiplicación, como en YouTube Kids, o una ecuación para mayores de 12 años. Cada error cambia la operación. Con PIN u operación, al tercer error hay que esperar 5 minutos, aunque se apague el TV.
- **¿Quién va a ver la tele?:** al encender se elige **Niños** o **Padre**. Con el **modo hijos**, cada uno tiene su círculo, su nombre y su personaje, gato u osita, con el color que elijas, y el historial dice quién inició; el tiempo del día es uno solo. El padre entra con su código y usa el TV 3 horas sin bloqueos. Cada hora se le pregunta si sigue ahí: cualquier botón continúa y, sin respuesta en un minuto, se bloquea. Se cambia en **Ingreso al TV**. También sale al abrir la app; ahí **Atrás** vuelve al TV y el engranaje lleva a los ajustes.
- **Bienvenida de cada niño:** si tiene tiempo, ve cuánto le queda y las apps que puede abrir, y elige una sin pedir el código. Las apps permitidas se marcan en **Apps > Apps permitidas** o en la web; las demás se bloquean. Al cerrar la app vuelve a esa pantalla, no al inicio del TV.
- **Noche y mañana:** a la hora de dormir, cada perfil muestra a los personajes durmiendo. Desde las 06:00 y hasta que abra el TV, se levantan, desayunan, se lavan los dientes y salen al colegio; el fin de semana, a jugar. Sale igual con hijos, sin hijos o sin preguntar quién va a ver; solo hace falta tener puesta la **Hora de dormir**. En vacaciones se apaga **Hay colegio** en **Hora de dormir**.
- **PIN al encender:** el TV arranca bloqueado hasta que un adulto ingresa el PIN. Se puede pedir siempre, solo al reiniciar o nunca. Si hay un descanso, la hora de dormir o el límite del día en curso, apagar y prender no lo reemplaza: sigue su cuenta. Tras un reinicio, la pantalla aparece cuando Android termina de cargar las apps, no antes.
- **SmartTube y TizenTube incluidos:** el límite de YouTube vale también para ellas y suman el mismo tiempo. YouTube Kids y Music van aparte en el límite diario.
- **YouTube por sesiones:** 30 minutos de uso y 2 horas de descanso con todo el TV bloqueado. Ambos tiempos se cambian.
- **Límite diario por app**, de 15 en 15 minutos. En cero queda bloqueada. Horario igual todos los días, semana y fin de semana, o cada día.
- **Tiempo total de TV** por día. Suma el uso de apps: el TV encendido en la pantalla de inicio no cuenta.
- **Horario permitido**, desde y hasta qué hora se puede usar el TV cada día. Fuera de él queda bloqueado, también de madrugada, aunque sobre tiempo del día. Una instalación nueva trae de lunes a jueves de 07:00 a 20:30, viernes y sábado de 08:00 a 22:00 y domingo de 08:00 a 20:30. Un adulto puede dar 15, 30 o 60 minutos más; después se cierra solo.
- **Historial por hijo:** cada rato lleva la etiqueta de quien inició, también los bloqueos. En la web se filtra por hijo la lista, las estadísticas y el informe en PDF. Cambiarle el nombre no parte su historial. El tiempo del día sigue siendo uno solo para todos.
- **Un programa más:** cuenta de 5 minutos a 2 horas y luego se bloquea.
- **Bloquear el TV ahora**, hasta ingresar el PIN.
- **Candado por un tiempo**, desde la web: cierra toda la pantalla aunque quede tiempo.
- **Hora de internet:** los límites y el horario permitido siguen a un servidor público de hora, aunque el reloj del TV esté mal. En **Idioma y hora**, o en la web, se elige otro servidor, la hora del TV o ponerla a mano, y también la zona horaria.
- **Tiempo extra** de 15, 30 o 60 minutos desde la pantalla de bloqueo, con PIN.
- **Suspender la protección:** un botón en la pantalla de bloqueo, con PIN, deja el TV sin límites ni bloqueos por 3 horas. El tiempo se cambia en **Permisos y PIN** o en la web, de 15 minutos a 12 horas. Lo que se vea sale en las estadísticas, pero no gasta el tiempo del día. Avisa 5 minutos antes de volver, y se puede reanudar antes. Si apagas y prendes el TV mientras tanto, sigue suspendida y no pide PIN.
- **Avisos** a los 5 minutos y a 1 minuto.
- **Shorts y canales:** bloquear Shorts, bloquear canales o permitir solo los marcados.
- **Español, inglés y portugués:** usa el idioma del TV o el que elijas en **Idioma**. Con otros idiomas aparece en inglés.
- **Hoy de un vistazo:** tiempo usado, restante y pausas por app.
- **Panel propio para ver el TV desde fuera de casa:** se vincula con [TV Timer Server](https://github.com/samueldedios/TV-Timer-Server) con un código y tu PIN. Solo recibe datos.
- **Medición opcional en tu home lab:** API propia con Prometheus y Home Assistant. Ver [servidor](../../../servidor/README.md).
- El día empieza a las 00:00. Cambiar la hora o la zona horaria no reinicia los límites. Si viajas, entra una vez con el PIN para aceptar la hora nueva.
- Una pausa voluntaria tan larga como el descanso también renueva la sesión de YouTube.
- Si se desactiva Accesibilidad, las apps con límite quedan bloqueadas el resto del día (requiere los permisos de respaldo).

## Límites conocidos

La revisión independiente de la app está en [docs/REVISION.md](../../../docs/REVISION.md).

- **Sin activar todas las funciones es más fácil de saltar:** sin «Ajustes» en cero, se le pueden quitar los permisos o desinstalarla. Si se quita «Acceso a uso», bloquea el TV hasta que entre un adulto; si se quita «Mostrar sobre otras apps», solo puede avisar con una notificación.
- **Shorts es aproximado:** Android no informa si un video es Short. Se bloquean los de hasta 61 segundos o con `#short` en el título, así que también caen videos cortos normales y pueden pasar Shorts más largos.
- Los canales dependen de que la app de YouTube publique el nombre del canal.
- Cuenta el tiempo con la app abierta, aunque esté en pausa. No detecta YouTube dentro de un navegador.
- Un restablecimiento de fábrica elimina la app.
