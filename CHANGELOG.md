# Historial de versiones

Son del 27 al 30 de diciembre de 2026 y son versiones de prueba. La **directa** es la que se instala desde el TV; la **completa** es la que baja la app al activar todas las funciones.

## En desarrollo

Sin APK todavía. Falta probarlo en un TV.

- **Horario permitido, en lugar de hora de dormir.** Desde y hasta qué hora se puede usar el TV cada día. Fuera de él queda bloqueado, también de madrugada, aunque sobre tiempo. La hora de dormir que ya tenías se convierte sola; si no había ninguna, el menú y la web avisan que falta elegirla.
- **El día empieza a las 00:00,** ya no a las 4:00, y no se configura. Con el horario permitido, el tiempo renovado se usa desde la mañana.
- **Historial por hijo.** Cada rato y cada bloqueo llevan la etiqueta de quien inició, con su color. La web filtra por hijo la lista, las estadísticas y el informe en PDF, que además compara a todos. Cambiar el nombre o quitar a un hijo no parte su historial. Lo de antes queda con el nombre que tenía, o como «Sin identificar».
- **El historial por hijo también llega a TV Timer Server,** si su versión lo entiende: se ve con el TV apagado o desenchufado. Va quién inició, qué app y a qué hora; nunca títulos, canales ni capturas.
- **Control web con el TV apagado.** Una opción mantiene la red en espera para que la página abra. Depende de cada TV.
- **Corregido:** los sucesos que se envían al servidor llevan la hora de la app y no la del reloj del TV; con uno mal puesto, se perdían.

## 3.49

- **Conexión segura (https) en el control web.** Se activa en **Control web > Conexión segura**, sin permisos nuevos ni internet. El TV crea su propio certificado, que cada celular instala una vez siguiendo los pasos de la misma página; después entra directo, y se renueva solo aunque cambie la IP. Con él activado, por `http` ya no se puede entrar ni leer nada. Además, Android permite instalar el control web como app. Viene apagada.
- **Las animaciones gastan mucho menos.** Los personajes se saludan, se contestan y se quedan quietos: mientras tanto no se redibuja nada. Pasado un minuto saludan una vez por minuto, y las escenas de los bloqueos largos descansan tres de cada cuatro vueltas. El dibujo es el mismo.
- **Corregido:** cada vez que cambiaba el círculo elegido se sumaba un redibujado que no se apagaba.

APK: [completa](apk/TV-Timer-3.49.apk), [directa](apk/TV-Timer-3.49-directa.apk)

## 3.48.2

- **Candado desde la web.** Para cuando el niño no hace caso, aunque le quede tiempo. Se elige cuánto dura, de 5 minutos a 2 horas o hasta que un adulto lo quite. Cierra toda la pantalla con un candado grande y la cuenta, y el control remoto no sirve: solo OK, que pide el código de un adulto. Apagar el TV no lo quita y el tiempo del día no se gasta. Al abrirse vuelve la bienvenida del niño o, si nadie había elegido, la pregunta de quién va a ver.
- **Temperatura en Celsius o Fahrenheit.** Se elige en **Ingreso al TV > Temperatura** o en la web. Si no se elige, se usa la del país del TV.
- **Código QR con el diseño de la app:** tarjeta redondeada, puntos suaves y esquinas azules, dentro de la tarjeta del control web.
- **La pantalla del PIN, reordenada.** A la izquierda, un código QR grande para controlar el TV desde el celular, que se lee desde el sofá. Bajo el PIN, el día en tarjetas: lo visto, YouTube, la hora de dormir y la app más usada. Al pie, si la protección está activa, si **TV Timer Server** recibe los datos y a qué hora fue el último envío, y la versión.
- **El control web se instala en el celular**, con su icono y a pantalla completa. En el iPhone, tal como viene. En Android, Chrome y Firefox lo instalan si se entra con `https`; si no, dejan un icono que abre el navegador. **Ayuda > Ponla en tu celular** dice los pasos de cada uno.
- **Cambiar el PIN desde la web**, en **Configuración > Seguridad**. Pide otra vez la contraseña, y ninguno de los dos viaja a la vista.
- **Abrir TV Timer desde el control de la web**, con un botón al pie. Con Atrás se vuelve a lo que se estaba viendo.
- **Vincular con TV Timer Server: mensajes que dicen la causa.** Distingue una dirección equivocada, un servidor que usa `https`, un error del servidor y una fecha mal puesta en el TV. Antes, varios de esos casos culpaban a la clave del TV.
- **La hora, de internet.** Los límites y la hora de dormir ya no dependen del reloj del TV: se pide a un servidor público cada seis horas. En **Idioma y hora**, o en la web, se puede usar otro servidor, la hora del TV o ponerla a mano, y elegir la zona horaria.
- **Padre: cuánto falta para que vuelva la protección.** Al volver a los círculos después de haber entrado, **Protección activa** pasa a rojo, con el candado abierto y «Sin protección». **Padre** ya no pide el PIN de entrada: muestra la cuenta y deja seguir viendo, activarla ahora o renovarla, que sí lo pide.
- **Corregido: el engranaje no abría.** Pasaba si los ajustes habían quedado abiertos debajo, por ejemplo al salir con Inicio: el PIN aparecía detrás del bloqueo. Con el PIN en espera por varios errores, el engranaje y los círculos de los niños tampoco respondían.
- **Horas en 24 o 12.** «20:30» u «8:30 PM», a elegir en **Idioma y hora** o en **Configuración > Pantalla** de la web. Vale para todas las pantallas del TV, el control web y su informe.
- **Entrar al control web desde la pantalla del PIN.** Al pie salen un código QR que abre la página de ingreso, la dirección fija (`nombre.local:9994`) y la IP actual. Solo si el control web está activado. El QR lleva la dirección, no el código que cambia la contraseña.
- **Corregido:** al agregar, cambiar o quitar un hijo desde la web, los círculos del TV se actualizan al momento. Antes había que entrar a los ajustes y salir. Vale también para el idioma y para la forma de ingresar de los adultos.
- **Los permisos, más simples la primera vez.** En la primera configuración ya no sale la pantalla técnica: **Dar los permisos** trabaja en el mismo paso, el gato y la osita cuentan cómo va, las tarjetas se marcan solas y al final queda **Seguir**. Con la Depuración USB activada, un toque los da todos en cualquier TV. La pantalla con detalles sigue en **Permisos y PIN**.
- **Apps permitidas: Seleccionar todas y Quitar la selección.** Dos botones arriba de la lista, en el TV y en la web. Con la selección vacía, marca solo las que sí.
- **«Hoy» y «Duerme» salen siempre en la pantalla de ingreso**, con hijos o sin ellos. **Mostrar datos del TV** ahora solo oculta el nombre, la dirección y la actividad.
- **Las reglas de hoy, contadas para los niños.** **Protección activa** lleva un candado y, al pulsarla, el gato explica cuánto tiempo queda, el descanso de YouTube, la hora de dormir y las apps permitidas. No pide código, porque solo se mira. Si algo falta, el candado sale abierto y lleva a un adulto a los permisos.
- **Volver a la oficial.** En **Actualizaciones**, una versión de desarrollo ofrece regresar a la oficial aunque sea anterior, sin perder el PIN, los hijos ni los límites.
- **El canal, a la vista.** Una versión de desarrollo muestra una cucaracha y la palabra «Desarrollo» en la pantalla de ingreso. Con la versión oficial no sale nada, aunque el TV tenga elegido el canal de desarrollo.

APK: [completa](apk/anteriores/TV-Timer-3.48.2.apk), [directa](apk/anteriores/TV-Timer-3.48.2-directa.apk)

## 3.46.1

- **Animación de entrada con el logo nuevo.** El televisor cae entre el gato y la osita, se encienden el «15 min» y el primer cuarto, y las letras del nombre saltan una por una. Usa el dibujo original de la marca y toma los colores de cada TV: de día sale con el tema claro y de noche con el oscuro, según lo elegido en **Apariencia**.

APK: [completa](apk/anteriores/TV-Timer-3.46.1.apk), [directa](apk/anteriores/TV-Timer-3.46.1-directa.apk)

## 3.45

- **Un color para cada TV.** En **Apariencia > Color de este TV**, o en la web en **Configuración > Pantalla del TV**: Azul, Noche, Rojo o Marino, los cuatro del manual de marca. Tiñe los ajustes, la pantalla de bloqueo y la web, y va junto al nombre del TV, para saber cuál estás viendo desde el celular. También se exporta e importa.
- **Logo nuevo,** el televisor que dice «15 min», en el icono, el banner del TV, las pantallas, las notificaciones y la web. En pequeño se usa su versión reducida.
- **Colores de marca:** el tema claro pasa al azul #2C6CB5. Cada color se comprueba para que el texto se lea.

APK: [completa](apk/anteriores/TV-Timer-3.45.apk), [directa](apk/anteriores/TV-Timer-3.45-directa.apk)

## 3.44

- **Una sola descarga.** TV Timer se instala desde el TV y, si quieres bloquear Shorts y canales, **Permisos y PIN > Activar todas las funciones** la completa ahí mismo, una sola vez y sin PC. Usa la Depuración USB del TV y conserva el PIN, los hijos y los límites. Ya no hay que elegir entre dos ediciones.
- **Si el instalador de Android rechaza una versión nueva,** la app prueba por la depuración, si ya estaba aceptada.
- **Preparada para Google Play:** edición propia, sin actualizador ni `adb`, en el formato que pide la tienda. Lo que falta para publicar está en `docs/TIENDAS.md`.
- **Política de privacidad,** en **Acerca de** y en `docs/`.
- **Antes de pedir «Acceso a uso»,** la app explica qué mide y dónde queda.

APK: [completa](apk/anteriores/TV-Timer-3.44.apk), [directa](apk/anteriores/TV-Timer-3.44-directa.apk)

## 3.43.4

- **La app se actualiza desde GitHub.** Busca una versión nueva dos veces al día y avisa en el menú del TV y en la web; se instala desde **Acerca de > Actualizaciones** solo si un adulto lo pide. Comprueba el archivo antes de instalarlo y conserva el PIN y los ajustes. La búsqueda se puede apagar.
- **Dos canales, oficial y desarrollo.** Se elige en **Acerca de > Actualizaciones**, en el TV o en la web. Por defecto, el oficial.
- **Tras actualizar, avisa si la protección volvió,** en el TV y en la web.
- **Logo nuevo:** un televisor con sus antenas. Va en el icono, el banner del TV, la cabecera de las pantallas, las notificaciones y la web. El gato y la osita siguen siendo los personajes. En las pantallas del TV va solo, sin la frase que tenía al costado.
- **Control remoto en la web:** flechas, OK, Atrás, Inicio, Menú, volumen, silencio y pausa, desde **TV > Control remoto**. En TV Timer funciona siempre; en las demás apps, con la edición completa desde Android 13 o con la Depuración USB activada.
- **Encender y apagar el TV** con un botón, en la web. Encender funciona si el TV sigue en la red mientras está en espera.
- **La web explica cada cosa:** cada sección, tema, ajuste y botón dice en una frase para qué sirve. En la lista de Configuración, el valor actual va en azul.
- **Historial con calendario,** como el de un grabador de cámaras (DVR), en vez de una lista: los días con información llevan una esquina de color. Ahora también se puede entrar a los días de hace más de un mes, que muestran su resumen.
- **Ayuda** queda sola en el menú de la web. **Acerca de** pasa junto a la versión: abajo a la izquierda en la PC y al final de cada página en el celular.
- **La temperatura** va debajo de la fecha, con el icono de un termómetro. El título de los círculos es ahora **¿Quién va a ver la tele?**
- **Textos nuevos** en la portada y la ficha, y un eslogan en la web: «Menos pantalla, más tiempo juntos».
- **Pie de la pantalla de inicio más ordenado:** el tiempo de hoy y la hora de dormir van en dos fichas con icono; debajo, en pequeño, los datos del TV.
- **Fecha abreviada** en la pantalla de bienvenida y en la de bloqueo: «Mar, 29 dic 2026».
- **La versión de la app** se ve al pie de la pantalla principal, en letra pequeña.
- **Más seguro:** mientras se escribe un PIN en los ajustes, no hay vista en vivo ni capturas.
- **Los personajes también duermen y se alistan sin el modo hijos** y con **Preguntar quién va a ver** apagado. Antes, si llegaba la hora de dormir con el TV esperando el PIN, no salían.
- **Corregido:** con esa pregunta apagada, el TV quedaba libre por la mañana al terminar la hora de dormir. Ahora pide el PIN, salvo que un adulto haya levantado el horario de esa noche.

APK: [completa](apk/anteriores/TV-Timer-3.43.4.apk), [directa](apk/anteriores/TV-Timer-3.43.4-directa.apk)

## 3.42

- **Menú ordenado por categorías,** iguales en el TV y en la web: **Tiempos**, **Niños y seguridad** y **Este TV**. En el TV, además, lo de ahora mismo va primero.
- **Ingreso al TV** ya no está dentro de Permisos y PIN: tiene su botón en el menú, con los nombres de los niños. En la web también es una sección propia.
- **Permisos y PIN** se divide en permisos, código, al encender y suspender. **El día se reinicia a las** pasó a **Tiempo de TV**.
- **Los submenús también tienen títulos,** en el TV y en la web: lo principal primero, después lo que se cambia poco, y al final probar, reiniciar o cerrar.
- **Pantalla de inicio más fácil de leer:** al pie, lo visto hoy y la hora de dormir van primero y más grandes; el nombre del TV, su dirección y el tiempo de actividad, debajo.
- **Web, sección TV:** el tiempo que queda va destacado, y los botones se separan en **Tiempo de hoy** y **El TV**.
- **Al abrir la app** salen los círculos de «¿Quién va a ver?», igual que al encender. Sirve para cambiar de niño o para que entre un padre. **Atrás** vuelve al TV si ya estaba libre. Los ajustes, con el PIN, están en el engranaje.
- **Al cerrar una app, el niño vuelve a su bienvenida** y no al inicio del TV, ni con el botón Inicio. Para usar el inicio entra un padre con su código.
- **«Protección activa»** se ve abajo a la izquierda en esa pantalla; OK lleva a los permisos.
- **A la hora de dormir,** al entrar a un perfil solo se ven los personajes durmiendo y a qué hora abre el TV. El inicio no cambia: primero se elige quién va a ver.
- **Por la mañana, desde las 06:00** y hasta que abra el TV, los personajes se levantan, toman desayuno, se lavan los dientes y salen con su mochila al colegio. El fin de semana salen a jugar. En vacaciones se apaga **Hora de dormir > Hay colegio**, en el TV o en la web.
- **Con el modo hijos, los mensajes llevan el nombre del niño** que inició: al dormir, por la mañana, en las pausas, al acabarse el día y en el aviso de que falta poco.
- Cuando termina la hora de dormir con el TV encendido, sigue la bienvenida del niño que esperaba, con sus apps. Antes el TV quedaba libre sin preguntar.
- Si la hora de dormir o un descanso empezaba mientras se elegía quién va a ver, al niño le salía la pantalla del código. Ahora ve la que corresponde.
- **Corregido:** con «Un programa más» en marcha, un niño podía quitárselo apagando el TV o volviendo a elegir su círculo. Ahora sigue corriendo y, al terminar, el TV se bloquea hasta que un adulto ponga su código.
- **Corregido:** si los círculos no pueden salir al abrir la app, a los cuatro segundos se pide el PIN y se entra igual a los ajustes.
- Si se apaga **Los niños entran sin código** o el bloqueo al encender durante el turno de un niño, deja de volver a su bienvenida.

APK: [completa](apk/anteriores/TV-Timer-3.42.apk), [directa](apk/anteriores/TV-Timer-3.42-directa.apk)

## 3.41

- **Bienvenida de cada niño.** Si tiene tiempo, su personaje lo saluda por su nombre, le dice cuánto le queda y muestra las apps que puede abrir. Elige una y se abre. Ya no hace falta el código de un adulto; se puede volver a pedir en **Ingreso al TV > Los niños entran sin código**. Si no tiene tiempo, sale el bloqueo de siempre, con su cuenta.
- **Apps permitidas.** Se marcan una por una, en el TV (**Apps > Apps permitidas**) o en la web (**Configuración > Apps y límites**). Las que no están marcadas se bloquean; un adulto puede abrirlas con su código. Mientras no se desmarque ninguna, valen todas.
- **Engranaje abajo a la derecha,** en «¿Quién va a ver?» y en la bienvenida, para ir directo a los ajustes.
- **Exportar e importar la configuración** desde la web: hijos, tiempos, apps permitidas y demás ajustes, en un archivo JSON con nombres claros que se puede editar a mano. Si algo está mal escrito, dice dónde y no cambia nada. No incluye el PIN ni las contraseñas. [Ejemplo](docs/ejemplos/configuracion.json)

APK: [completa](apk/anteriores/TV-Timer-3.41.apk), [directa](apk/anteriores/TV-Timer-3.41-directa.apk)

## 3.40.1

- La página web mostraba la palabra «false» en la sección **TV** cuando el TV estaba bloqueado. Corregido.
- Pantallas de las guías al día: ingreso, hijos, y la fecha con la temperatura debajo de la hora.

APK: [completa](apk/anteriores/TV-Timer-3.40.1.apk), [directa](apk/anteriores/TV-Timer-3.40.1-directa.apk)

## 3.40

- **¿Quién va a ver?** Al encender el TV, después de la animación, salen dos círculos: **Niños** y **Padre**. Entran con suavidad y, en el de niños, el gato y la osita se turnan cada 50 segundos: sacan la cabeza del círculo, saludan con la mano y vuelven a entrar. El elegido se alegra y levanta el pulgar.
- **Niños** abre la bienvenida de siempre, con las mismas reglas. Desde ahí, **Atrás** o el botón de personas vuelve a los círculos.
- **Modo hijos:** de uno a cuatro, cada uno con su círculo y su nombre. El niño es un gato y la niña, una osita; se elige el color del pañuelo o del moño y el círculo combina solo. Los hermanos se miran y se saludan por turnos. Se agregan y se cambian con tarjetas, en el TV y en la web. El tiempo del día sigue siendo uno solo para todos; el nombre dice quién inició y queda en el historial.
- **Padre:** entra con su código y usa el TV sin bloqueos por 3 horas. Cada hora se le pregunta si sigue ahí: cualquier botón continúa, y si nadie responde en un minuto, se bloquea. Lo que ve no gasta el tiempo de los niños. El turno termina al apagar el TV.
- **Datos para los padres,** en letra tenue al pie: nombre del TV, dirección de red, tiempo de actividad, tiempo visto hoy y hora de dormir. Se pueden ocultar.
- **Fecha y temperatura** debajo de la hora. La temperatura es opcional: sale al poner una ciudad, en **Ingreso al TV > Temperatura** o en la web, en **Pantalla del TV**. Se consulta a [Open-Meteo](https://open-meteo.com) cada media hora y solo mientras se ve esa pantalla. Sin ciudad, no se consulta nada.
- Todo se cambia en **Permisos y PIN > Ingreso al TV** o en la web, en **Configuración > Protección**. También se puede apagar.
- **La web cambia de puerto: ahora es el 9994** (antes, el 8787). Hay que actualizar los enlaces guardados.
- La copia del historial incluye quién inició. Las copias y los historiales anteriores se siguen leyendo.

APK: [completa](apk/anteriores/TV-Timer-3.40.apk), [directa](apk/anteriores/TV-Timer-3.40-directa.apk)

## 3.39.1

- **Acerca de > Este dispositivo:** modelo, Android y parche de seguridad, versión del sistema, procesador, memoria y almacenamiento libres, pantalla, red y tiempo encendido. También la edición instalada y cuándo se actualizó.
- Los mismos datos en la web, en **Ayuda**, con un botón para copiarlos. La copia no lleva la dirección de red. No se leen el número de serie, la dirección MAC ni las cuentas.
- Indica por dónde sale la imagen de la pantalla. Si es con el permiso de Android, el sistema muestra un ícono rojo arriba: ahora se explica ahí mismo.
- **Registro de errores > Agregar lo que anotó el TV** anota también qué app tiene abierto ese permiso, por si el ícono es de otra.

APK: [completa](apk/anteriores/TV-Timer-3.39.1.apk), [directa](apk/anteriores/TV-Timer-3.39.1-directa.apk)

## 3.39

- **Control web renovado:** seis secciones, **TV, Estadísticas, Informe, Historial, Configuración y Ayuda / Acerca de TV Timer**. En la PC usa todo el ancho, con la lista a la izquierda; en el celular, los botones van abajo. El estado del TV se ve en todas.
- **Casi todos los ajustes de la app, desde la web:** configuración rápida, reinicio del día, cuentas de YouTube juntas, canales, cronómetro, tema, idioma, reposo, bloqueo al encender y acceso de adultos. Cada tema muestra su valor actual.
- **Solo en el TV:** el PIN, los permisos, el vínculo con el panel y la clave de medición. La página viaja sin cifrar por la red de casa, así que esas claves no pasan por ella.
- **Informe** tiene su propia sección: muestra lo principal antes de abrir o descargar el PDF.
- **Ayuda:** estado de los permisos, preguntas frecuentes, registro de la app (ver, copiar, descargar y borrar) y novedades.
- Se instala encima de la 3.38 y conserva los ajustes. Los enlaces guardados de la página siguen sirviendo.

APK: [completa](apk/anteriores/TV-Timer-3.39.apk), [directa](apk/anteriores/TV-Timer-3.39-directa.apk)

## 3.38

- **Nuevo identificador:** la app pasa de `pe.homelab.tvtimer` a `io.github.samueldedios.tvtimer`. El anterior correspondía a un dominio ajeno.
- **No se instala encima de la 3.37 ni de las anteriores:** Android la trata como otra app. Hay que configurar de nuevo el PIN, los límites, los permisos y el vínculo con el panel. El historial se puede conservar: [pasos para cambiar](docs/guias/es/instalar.md#pasar-de-la-337-o-una-anterior).
- El menú avisa si están instaladas las dos y abre la pantalla para quitar la anterior.

APK: [completa](apk/anteriores/TV-Timer-3.38.apk), [directa](apk/anteriores/TV-Timer-3.38-directa.apk)

## 3.37

- **Vincular con el panel:** en **Control web > Vincular con el panel**, el TV se une a tu [TV Timer Server](https://github.com/samueldedios/TV-Timer-Server). Muestra un código y un QR, se compara un número con el celular y se confirma con el PIN.
- Envía cada minuto el tiempo por app y los bloqueos. No envía capturas ni títulos. El panel no puede dar órdenes al TV, y si se apaga, las reglas siguen igual.
- Funciona con dominio o con la IP de casa. Con un certificado propio, muestra su huella para compararla con la del panel.
- Se desvincula desde el TV o desde el panel. El envío a Prometheus y Home Assistant sigue aparte.

APK: [completa](apk/anteriores/TV-Timer-3.37.apk), [directa](apk/anteriores/TV-Timer-3.37-directa.apk)

## 3.36

- **Informe en PDF para los padres:** en la web, **Estadísticas > Informe en PDF**. Láminas con lo principal, el tiempo por día, las apps, las horas, la semana, los bloqueos y preguntas para conversar. Se arma en el navegador, sin enviar datos a ningún lado.
- **Copia del historial:** exportar e importar desde **Historial**. Los días que ya están no se duplican.
- **Histórico de 3 años:** el resumen de cada día se conserva cuando el detalle vence a los 31 días. Las estadísticas muestran también 90 días y 1 año.
- **Apagar el TV** desde la web, también en la edición directa: queda en espera. Usa la depuración del propio TV. Antes solo la completa podía apagar la pantalla.

APK: [completa](apk/anteriores/TV-Timer-3.36.apk), [directa](apk/anteriores/TV-Timer-3.36-directa.apk)

## 3.35

- **Olvidé la contraseña:** en el TV, dentro de **Control web** y detrás del PIN, un botón borra el usuario y la contraseña de la web y muestra el código para crear otros. Pide OK dos veces.
- Cierra todas las sesiones y quita la espera de 5 minutos por errores. Las reglas, el historial y el nombre del TV se conservan.

APK: [completa](apk/anteriores/TV-Timer-3.35.apk), [directa](apk/anteriores/TV-Timer-3.35-directa.apk)

## 3.34

- **Usuario del control web:** se elige al crear la contraseña y se cambia en **Reglas** o en el TV, en **Control web > Usuario de la web**. Queda guardado en el TV y aparece ya escrito al entrar, así que solo se pone la contraseña. Al inicio es `admin`.
- Cambiarlo no cierra las sesiones ni cambia la contraseña.

APK: [completa](apk/anteriores/TV-Timer-3.34.apk), [directa](apk/anteriores/TV-Timer-3.34-directa.apk)

## 3.33

- **Suspender la protección:** botón en la pantalla de bloqueo, con PIN. El TV queda sin límites ni bloqueos por 3 horas y después las reglas vuelven solas, con un aviso 5 minutos antes. El tiempo se elige en **Permisos y PIN** o en la web, de 15 minutos a 12 horas. También se suspende y se reanuda desde ahí.
- Lo que se ve con la protección suspendida sale en las estadísticas, pero no gasta el tiempo del día ni la sesión de YouTube.
- **Nombre del TV:** una dirección fija para el control web, como `http://tv-sala.local:8787`, que sirve aunque cambie la IP. Se pone en el TV o en la web, y se ve al entrar.
- La web pasa de la IP a la dirección fija sin pedir otra vez la contraseña.
- Permiso nuevo: `CHANGE_WIFI_MULTICAST_STATE`, para responder por ese nombre en la red. Android lo da solo.

APK: [completa](apk/anteriores/TV-Timer-3.33.apk), [directa](apk/anteriores/TV-Timer-3.33-directa.apk)

## 3.32

- **Los permisos dicen al momento si están listos o faltan.** En Google TV los ajustes se abren en un panel al costado y la app no se enteraba al volver: las tarjetas seguían en «!». Ahora se comprueban al volver y cada segundo, también si se dan por `adb`.
- Cada tarjeta de la guía lo dice con palabras (**Listo**, **Falta** o **Por comprobar**) y arriba se ve cuántos van de 4.
- Cada cambio de permisos queda en el registro.

APK: [completa](apk/anteriores/TV-Timer-3.32.apk), [directa](apk/anteriores/TV-Timer-3.32-directa.apk)

## 3.31

- **El tiempo cuenta solo el uso de apps, no el TV encendido.** Antes el total sumaba también la pantalla de inicio y TV Timer.
- Al actualizar se descuenta del día de hoy lo que se había sumado de más, y las estadísticas y el historial dejan fuera la pantalla de inicio, también en los días anteriores.

APK: [completa](apk/anteriores/TV-Timer-3.31.apk), [directa](apk/anteriores/TV-Timer-3.31-directa.apk)

## 3.30

- **Poner el contador en cero:** botón en el TV, en **Hoy**, y en el control web, en **Ahora**. El día vuelve a tener su tiempo completo y se quita el bloqueo si era por el tiempo de hoy. Pide confirmar.
- El historial y las estadísticas se conservan, también las del servidor de casa, que sigue recibiendo el total real del día.
- No cambia la sesión ni el descanso de YouTube.

APK: [completa](apk/anteriores/TV-Timer-3.30.apk), [directa](apk/anteriores/TV-Timer-3.30-directa.apk)

## 3.29

- **La vista en vivo ya no muestra el aviso de grabación de Android.** En la edición directa, la imagen sale por la depuración del propio TV, con el permiso que se acepta una sola vez en **Dar permisos con un botón**. Si ese permiso falta, la app no muestra ningún aviso: la web dice cómo darlo.
- El aviso de Android queda como segunda opción, para quien prefiera apagar la depuración.
- Las capturas por minuto usan la misma vía.
- En **Historial**, un botón activa las capturas ahí mismo, en lugar de un texto que mandaba a Reglas.

APK: [completa](apk/anteriores/TV-Timer-3.29.apk), [directa](apk/anteriores/TV-Timer-3.29-directa.apk)

## 3.28

- **Corregido: YouTube podía seguir sonando detrás del bloqueo.** La app solo le pedía que se pausara, y algunos TV ignoran esa orden. Ahora, segundo y medio después de bloquear, pone una pantalla propia delante, y Android detiene el video.
- Si aun así algo suena a los 6 segundos, el TV queda sin sonido hasta desbloquear. Después el volumen vuelve solo, aunque la app se haya cerrado en medio.
- Vale para el descanso, el límite de una app, la hora de dormir y el bloqueo de un adulto. También se revisa al encender el TV.
- Al redibujar el bloqueo ya no se suelta el audio, lo que podía reanudar el video.

APK: [completa](apk/anteriores/TV-Timer-3.28.apk), [directa](apk/anteriores/TV-Timer-3.28-directa.apk)

## 3.27

- **Una captura por minuto** en el historial mientras se reproduce algo; antes, cada 5 minutos. Cada miniatura muestra su hora.
- **Imágenes en WebP,** más ligeras que JPEG: las capturas, la vista en vivo y los íconos del control web. Las capturas JPEG anteriores se siguen viendo.
- En la pantalla de bloqueo, el botón del PIN se ve en **rojo** cuando está seleccionado.
- **Hora de dormir** con cuatro horarios: lunes a jueves, viernes, sábado y domingo. Los que ya tenías se conservan.
- Botón **Reiniciar el TV** en el control web, con confirmación. Necesita la Depuración USB del TV activada.
- Las capturas pueden ocupar hasta 150 MB, y al llegar ahí se borran las más antiguas. Con menos de 200 MB libres en el TV no se guardan.

APK: [completa](apk/anteriores/TV-Timer-3.27.apk), [directa](apk/anteriores/TV-Timer-3.27-directa.apk)

## 3.26

- **La pantalla del TV en vivo** en el control web: **Ver en vivo**, en la pestaña Ahora. Cambia cada segundo y medio, sin sonido, y no se guarda. Al tocarla se amplía. El TV avisa a quien lo ve.
- Funciona también en la **edición directa**: Android pide aceptarlo en el TV. Con **No volver a preguntar** se da ese permiso una sola vez.
- Con la vista en vivo activa, la edición directa también puede guardar **capturas** en el historial. Los títulos siguen necesitando la completa.
- El TV solo copia su pantalla mientras alguien la mira.

La página se probó con un TV simulado. Falta comprobar en un TV real el aviso de Android y si deja copiar el video de cada app.

APK: [completa](apk/anteriores/TV-Timer-3.26.apk), [directa](apk/anteriores/TV-Timer-3.26-directa.apk)

## 3.25

- **Control web** desde el celular o la PC, dentro de tu red y con contraseña. La página la sirve la propia app. Se activa en el menú, en **Control web**, y se vincula con un código QR.
- **Ahora:** qué se ve y cuánto queda; bloquear, desbloquear, dar tiempo, «un programa más» y, en la edición completa, apagar la pantalla.
- **Estadísticas** de 7 o 31 días: por día, por app y por hora.
- **Historial de 31 días** con las apps, sus horas y los bloqueos. Se guarda solo en el TV y empieza al instalar esta versión.
- **Títulos y capturas en miniatura,** opcionales y apagados al inicio. Al encender el TV se avisa a quien lo ve. Necesitan la edición completa y, para la imagen de la pantalla, Android 11.
- **Reglas** desde la web: tiempo de TV, sesiones, hora de dormir, límites por app y Shorts.
- «Mi servidor» pasa a estar dentro de **Control web**.

La página y el servidor se probaron en una PC con un navegador y un TV simulado. En un TV real falta comprobar todo, sobre todo si el equipo entrega la imagen de los videos.

APK: [completa](apk/anteriores/TV-Timer-3.25.apk), [directa](apk/anteriores/TV-Timer-3.25-directa.apk)

## 3.24

Revisión del código para que otros programadores puedan leerlo y mejorarlo. No cambia el uso de la app.

- **Clases más pequeñas:** los ajustes pasan de una clase a siete, y el bloqueo, los avisos en pantalla y el diagnóstico salen de `Control`. Los métodos más largos se dividieron.
- **Formato único** con google-java-format, nombres de campos completos en lugar de una letra, e importaciones en lugar de nombres largos.
- **Correcciones de los analizadores** PMD y SpotBugs: archivos y conexiones que se cierran siempre, errores que conservan su causa, y el registro se vacía si no se puede rotar.
- La comprobación de textos fijos revisa todas las pantallas, también las llamadas de varias líneas.
- **Guías:** [arquitectura](docs/ARQUITECTURA.md) con glosario en inglés, [cómo colaborar](CONTRIBUTING.md) y [seguridad](SECURITY.md).
- **Pruebas automáticas en GitHub** en cada cambio.
- La clave de firma se puede indicar con variables de entorno.

Mover y formatear el código se comprobó comparando el resultado con el anterior. No se ha probado en un TV.

APK: [completa](apk/anteriores/TV-Timer-3.24.apk), [directa](apk/anteriores/TV-Timer-3.24-directa.apk)

## 3.23

- **Engranaje en la pantalla de bloqueo** para entrar a los ajustes: derecha y OK, el botón Menú del control, o un toque. Siempre pide el PIN.
- El bloqueo se aparta mientras se ven los ajustes y su tiempo sigue corriendo. Vuelve al salir, al apagar el TV, a los 90 segundos sin poner el PIN o a los 5 minutos sin tocar nada.

APK: [completa](apk/anteriores/TV-Timer-3.23.apk), [directa](apk/anteriores/TV-Timer-3.23-directa.apk)

## 3.22

- Al apagar y prender el TV se conserva el bloqueo en curso, con su cuenta y desde cuándo empezó: el descanso de YouTube, la hora de dormir, el límite del día o el de un adulto. Antes lo reemplazaba la pantalla del PIN.
- Si ese bloqueo termina mientras el TV está apagado, al prenderlo se pide el PIN, como siempre.
- Botón **Asistente** en el menú, para abrir la configuración en cuatro pasos.

APK: [completa](apk/anteriores/TV-Timer-3.22.apk), [directa](apk/anteriores/TV-Timer-3.22-directa.apk)

## 3.21

- La primera configuración es más visual: avance con íconos, personajes en grande, tarjetas en lugar de listas, anillos que muestran el tiempo, marcas de listo o falta, y una barra con las horas en que hoy se puede ver TV.
- En los tiempos, arriba y abajo cambian el valor y OK pasa a la siguiente tarjeta, como en el PIN.
- La hora de la pantalla de bloqueo muestra los segundos.

APK: [completa](apk/anteriores/TV-Timer-3.21.apk), [directa](apk/anteriores/TV-Timer-3.21-directa.apk)

## 3.20

- **Primera configuración guiada:** bienvenida, PIN y cuatro pasos (perfil, permisos, tiempos de YouTube y de las apps, y resumen con prueba). El gato y la osita explican cada pantalla, con una frase para los padres.
- Si se sale o se reinicia el TV, continúa en el mismo paso.
- Se puede repetir en **Configuración rápida > Configuración guiada**.

APK: [completa](apk/anteriores/TV-Timer-3.20.apk), [directa](apk/anteriores/TV-Timer-3.20-directa.apk)

## 3.19

- **Corrige un cierre de la app a los 30 segundos de arrancar**, que hacía desaparecer el bloqueo. Android exige confirmar el servicio cada vez que se pide, y la app solo lo hacía la primera. Se vio en el registro de un TCL con Android 14; lo atribuido al Bluetooth en la 3.16 era una coincidencia.
- La entrada animada ya no se corta mientras el TV termina de cargar.
- El registro dice si Android mantiene el servicio en primer plano y ya no marca como problema el primer instante del bloqueo.

APK: [completa](apk/anteriores/TV-Timer-3.19.apk), [directa](apk/anteriores/TV-Timer-3.19-directa.apk)

## 3.18

- El registro de errores muestra un **código QR**: al escanearlo se abre en el celular, en la misma red.
- Desde el celular se puede copiar, descargar o mandar por WhatsApp o correo. El TV no manda nada por su cuenta.

APK: [completa](apk/anteriores/TV-Timer-3.18.apk), [directa](apk/anteriores/TV-Timer-3.18-directa.apk)

## 3.17

- **Registro de errores**, en Acerca de: arranques, bloqueos, avisos que lo tapan, conexión de parlantes, fallos de la app y el motivo de cada cierre según Android. Se escribe al momento, así que queda aunque el TV cierre la app.
- Se puede leer en el celular, en la misma red, mientras se ve esa pantalla. La dirección lleva un código y es de solo lectura.
- **Agregar lo que anotó el TV** copia, por adb, las líneas del sistema sobre TV Timer.

APK: [completa](apk/anteriores/TV-Timer-3.17.apk), [directa](apk/anteriores/TV-Timer-3.17-directa.apk)

## 3.16

- Corrige que el bloqueo desaparecía al conectar un parlante Bluetooth. Los avisos de Bluetooth de Android ocultan las ventanas que se muestran sobre otras apps; ahora, si eso pasa, el bloqueo se traslada en unos segundos a una pantalla propia, que no se puede ocultar así.
- Si el TV cierra la app, lo comprueba cada minuto en vez de cada 15.
- El diagnóstico muestra si algo tapó el bloqueo y por qué Android cerró la app.

APK: [completa](apk/anteriores/TV-Timer-3.16.apk), [directa](apk/anteriores/TV-Timer-3.16-directa.apk)

## 3.15

- **Acerca de**, abajo a la izquierda en el menú: dedicatoria, novedades de cada versión, desarrollador, tecnologías y licencia.
- TV Timer pasa a ser software libre con la GNU General Public License, versión 3 o posterior.

APK: [completa](apk/anteriores/TV-Timer-3.15.apk), [directa](apk/anteriores/TV-Timer-3.15-directa.apk)

## 3.14

- La pantalla de bloqueo muestra el logo, el nombre y el lema a la izquierda, y la fecha y la hora a la derecha.
- Lema nuevo en la app, los banners y los README: «App para controlar el uso de pantallas de los niños».

APK: [completa](apk/anteriores/TV-Timer-3.14.apk), [directa](apk/anteriores/TV-Timer-3.14-directa.apk)

## 3.13

- **Inicio automático**, en Permisos y PIN, para los equipos que no lo restringen: abre los permisos de Android que falten, uno por uno, sin adb ni PC. El mismo botón lo apaga.
- La app reconoce si el equipo es un TCL y dice cuál de los dos botones corresponde.
- Tras encender el equipo, al abrir TV Timer se muestra si el inicio funcionó.

APK: [completa](apk/anteriores/TV-Timer-3.13.apk), [directa](apk/anteriores/TV-Timer-3.13-directa.apk)

## 3.12

- **Dar permisos con un botón**, en Permisos y PIN: la app se da los permisos por adb en el mismo TV, sin PC, vuelve a leer cada uno y marca ✓ o ✗. Si falta la depuración, lleva a activarla y continúa al volver.
- **Solo comprobar** lee el permiso de inicio sin cambiarlo; dice si el TV lo quitó al reiniciar.
- **Reiniciar el TV y probar el inicio** hace la prueba real y muestra el resultado al volver a abrir la app.
- **Terminar y apagar la depuración** la desactiva desde la app.
- Avisa si el PIN al encender está en «nunca», porque entonces no se vería el bloqueo.

APK: [completa](apk/anteriores/TV-Timer-3.12.apk), [directa](apk/anteriores/TV-Timer-3.12-directa.apk)

## 3.11

- La pantalla de bloqueo muestra la cuenta regresiva hasta que se desbloquea, la hora de vuelta, el motivo y el horario permitido de la semana, con el día de hoy resaltado.
- Sin horarios puestos, muestra lo visto hoy: TV, YouTube y la otra app más usada.
- Corrige la hora de vuelta cuando un descanso de YouTube termina dentro de la hora de dormir: ahora indica la de la mañana.
- La pantalla atenuada muestra el icono en negativo, con trazos finos, y el horario de hoy. Ya no cambia el brillo del TV: el negro basta.

APK: [completa](apk/anteriores/TV-Timer-3.11.apk), [directa](apk/anteriores/TV-Timer-3.11-directa.apk)

## 3.10

- Cuida la pantalla durante un bloqueo: a los 2 minutos sin tocar el control queda en negro con la hora tenue, que cambia de lugar cada minuto; 5 minutos después, negro del todo.
- La edición completa además pone el TV en espera, desde Android 9.
- Cualquier botón enciende la pantalla. El tiempo se cambia o se quita en **Apariencia > Atenuar al estar bloqueado**.

APK: [completa](apk/anteriores/TV-Timer-3.10.apk), [directa](apk/anteriores/TV-Timer-3.10-directa.apk)

## 3.9

- "Dar el permiso ahora, sin PC" guarda los permisos en disco al momento, para que no se pierdan al desenchufar el TV, y agrega ASSOC_START, que piden algunos TCL.
- Muestra cómo estaba el permiso antes y después, y avisa si el TV lo quitó al reiniciar.
- `configurar-inicio` hace lo mismo desde una PC.

APK: [completa](apk/anteriores/TV-Timer-3.9.apk), [directa](apk/anteriores/TV-Timer-3.9-directa.apk)

## 3.8

- Tres errores de PIN o de operación bloquean los intentos por 5 minutos, con cuenta regresiva.
- Corrige que apagar el TV o cerrar la app borraba la espera.

APK: [completa](apk/anteriores/TV-Timer-3.8.apk), [directa](apk/anteriores/TV-Timer-3.8-directa.apk)

## 3.7

- Tema claro y oscuro en toda la app, las pantallas de bloqueo y las animaciones. Cambia según la hora, con horario ajustable, o se fija uno en **Apariencia**.
- La pantalla de dormir es siempre oscura.

APK: [completa](apk/anteriores/TV-Timer-3.7.apk), [directa](apk/anteriores/TV-Timer-3.7-directa.apk)

## 3.6

- Cronómetro en cuenta regresiva arriba a la derecha mientras se ve YouTube, SmartTube o TizenTube. Amarillo a los 5 minutos y rojo en el último.
- Se puede mostrar en todas las apps o quitar en **YouTube: sesión y descanso**.

APK: [completa](apk/anteriores/TV-Timer-3.6.apk), [directa](apk/anteriores/TV-Timer-3.6-directa.apk)

## 3.5

- Acceso de adultos con PIN, con operación matemática o con ambos: operación para desbloquear y PIN para los ajustes.
- Dos dificultades: una multiplicación, como en YouTube Kids, o una ecuación para mayores de 12 años.
- Cada error propone otra operación; al tercero hay que esperar.

APK: [completa](apk/anteriores/TV-Timer-3.5.apk), [directa](apk/anteriores/TV-Timer-3.5-directa.apk)

## 3.4

- Bloquear o limitar YouTube también bloquea SmartTube, TizenTube y similares. Comparten el límite, el tiempo usado y el tiempo extra. Se puede desactivar o darle a cada una su propio límite.
- Corrige que TizenTube y el SmartTube estable antiguo no contaban como YouTube.
- Reconoce por el nombre copias con otro identificador.

APK: [completa](apk/anteriores/TV-Timer-3.4.apk), [directa](apk/anteriores/TV-Timer-3.4-directa.apk)

## 3.3

- Límites por app en cuadrícula, con el ícono de cada app, el tiempo que queda y una barra de avance. Primero las que tienen límite y las usadas hoy.
- Íconos también en Hoy, en el PIN y al editar un límite.
- Permiso de inicio automático sin PC, desde el propio TV, con la depuración activada por un adulto.
- Diagnóstico en **Permisos y PIN > Iniciar al encender el TV**.

APK: [completa](apk/anteriores/TV-Timer-3.3.apk), [directa](apk/anteriores/TV-Timer-3.3-directa.apk)

## 3.2

- Entrada animada de 3 segundos al encender: el gato y la osita llegan patinando y cierran el candado. Se salta con cualquier botón y se puede desactivar.
- Funciona desde Android 5.0 y se adapta al tamaño real de la pantalla en TV box.
- Uso con mouse, puntero, pantalla táctil y mando de juego: el PIN muestra los números.
- Reconoce YouTube de Fire TV y otras variantes.
- Si el equipo no trae la pantalla de un permiso, abre la más cercana. `configurar-inicio` también da los permisos.
- Baja el ritmo de las animaciones en equipos lentos.

APK: [completa](apk/anteriores/TV-Timer-3.2.apk), [directa](apk/anteriores/TV-Timer-3.2-directa.apk)

## 3.1

- Arranque más rápido: usa el primer aviso de Android al encender y, si el TV cerró la app, pide el PIN al volver.
- Si Android niega el servicio en segundo plano, lo inicia desde una pantalla invisible.
- Repaso cada 15 minutos que se conserva al reiniciar, como respaldo.
- Servidor: contenedor opcional que abre TV Timer cuando el TV se enciende, sin `adb`, y ejemplo para Home Assistant.

APK: [completa](apk/anteriores/TV-Timer-3.1.apk), [directa](apk/anteriores/TV-Timer-3.1-directa.apk)

## 3.0

- La app pasa a llamarse TV Timer en todo el proyecto, con identificador `pe.homelab.tvtimer` y firma nueva. **No se instala encima de la 2.x:** desinstala Pausa TV primero.
- La pantalla del PIN muestra hora, fecha, uso del día, sesión de YouTube, hora de dormir y las tres apps más usadas.
- Casilla activa del PIN en amarillo, legible con brillo alto.
- Servidor: variables `TVTIMER_`, métricas `tvtimer_` y servicio `tv-timer`. Hay que crear de nuevo el `.env`.

APK: [completa](apk/anteriores/TV-Timer-3.0.apk), [directa](apk/anteriores/TV-Timer-3.0-directa.apk)

## 2.14

- El nombre visible cambia a TV Timer.

APK: [completa](apk/anteriores/TV-Timer-2.14.apk), [directa](apk/anteriores/TV-Timer-2.14-directa.apk)

## 2.13

- Candado rojo en el ícono y el banner.

APK: [completa](apk/anteriores/PausaTV-2.13.apk), [directa](apk/anteriores/PausaTV-2.13-directa.apk)

## 2.12

- Candado violeta con borde blanco.

APK: [completa](apk/anteriores/PausaTV-2.12.apk), [directa](apk/anteriores/PausaTV-2.12-directa.apk)

## 2.11

- El gato y la osita sostienen un candado con reloj.

APK: [completa](apk/anteriores/PausaTV-2.11.apk), [directa](apk/anteriores/PausaTV-2.11-directa.apk)

## 2.10

- Ícono adaptable, versión de un solo color y banner del TV en tres resoluciones.

APK: [completa](apk/anteriores/PausaTV-2.10.apk), [directa](apk/anteriores/PausaTV-2.10-directa.apk)

## 2.9

- Detecta si el TV impide que la app se inicie sola y guía para permitirlo en los TCL.
- Scripts `configurar-inicio`.

APK: [completa](apk/anteriores/PausaTV-2.9.apk), [directa](apk/anteriores/PausaTV-2.9-directa.apk)

## 2.8

- Animaciones de pintar, bicicleta y patines, con 10 frases.
- Hora y fecha en la pantalla de bloqueo.
- Corrige el botón que ocupaba todo el ancho.

APK: [completa](apk/anteriores/PausaTV-2.8.apk), [directa](apk/anteriores/PausaTV-2.8-directa.apk)

## 2.7

- Pide el PIN al encender el TV: siempre, solo al reiniciar o nunca.

APK: [completa](apk/anteriores/PausaTV-2.7.apk), [directa](apk/anteriores/PausaTV-2.7-directa.apk)

## 2.6

- Pantallas para niños con el gato y la osita, e interfaz nueva.
- 13 correcciones de la revisión independiente.

APK: [completa](apk/anteriores/PausaTV-2.6.apk), [directa](apk/anteriores/PausaTV-2.6-directa.apk)

## 2.3

- Edición directa, que se instala sin PC.

APK: [completa](apk/anteriores/PausaTV-2.3.apk), [directa](apk/anteriores/PausaTV-2.3-directa.apk)

## 2.2

- Español, inglés y portugués, automático o a elección.

APK: [completa](apk/anteriores/PausaTV-2.2.apk)

## 2.1

- Compatible con Android 16 (API 36).
- API de mediciones para el home lab.

APK: [completa](apk/anteriores/PausaTV-2.1.apk)

## 2.0

- Primera versión: límites por app y por día, hora de dormir, PIN y bloqueo a pantalla completa.
