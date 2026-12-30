# Control web

[← Volver al inicio](../../../README.md)

Se maneja desde el celular o la PC, sin tocar el TV y sin instalar nada: la página la sirve la propia app.

![Control web en el celular: TV, bloqueado, historial y configuración](../../../docs/img/es/web-celular.png)

| | |
|:---:|:---:|
| ![Activarlo en el TV y escanear el código](../../../docs/img/es/web.png)<br>Activarlo en el TV y escanear el código | ![Estadísticas de un mes en la PC](../../../docs/img/es/web-pc.png)<br>Estadísticas de un mes en la PC |

![Hijos, desde el celular: nombre, personaje y color](../../../docs/img/es/web-hijos.png)

![Apps permitidas y copia de la configuración](../../../docs/img/es/web-apps.png)

1. En el TV, entra a **Control web** y actívalo. Viene apagado.
2. Escanea el código QR con el celular, en la misma red, y elige tu usuario y crea una contraseña de 8 caracteres o más. El usuario queda fijo al entrar; se cambia en **Configuración > Este TV y tu cuenta** o en el TV.
3. Ponle nombre al TV en **Control web > Nombre del TV**, por ejemplo «TV Sala». Desde entonces lo abres con `http://tv-sala.local:9994`, aunque cambie la IP. Guarda esa dirección en favoritos: la sesión dura 30 días y se renueva con el uso.

**Informe en PDF.** En **Informe**, elige el periodo. Ves lo principal ahí mismo y puedes abrir el PDF o descargarlo. Son hasta 9 láminas para ver o comentar en familia: lo principal, tiempo por día, apps, horas, días de la semana, bloqueos y tres preguntas para conversar. Se arma en tu navegador; ningún dato sale de tu red.

![Informe en PDF: portada, lo principal y tiempo por día](../../../docs/img/es/informe.png)

**Copia de la configuración.** En **Configuración > Exportar e importar** se descarga un archivo JSON con los hijos, los tiempos, las apps permitidas y los demás ajustes. Sirve para otro TV o para no repetirlos si reinstalas. Se puede editar a mano: los nombres están en español, trae una ayuda al inicio y acepta solo una parte, por ejemplo la lista de hijos. Si algo está mal escrito, dice en qué línea o en qué dato, y no cambia nada. No incluye el PIN, las contraseñas ni el vínculo con el panel. [Ver un ejemplo](../../ejemplos/configuracion.json)

**Copia del historial.** El detalle se guarda 31 días y el resumen de cada día, 3 años. En **Historial > Copia del historial**, **Exportar** descarga un archivo e **Importar** lo suma al TV: sirve si reinstalas la app o cambias de TV. Los días repetidos no se duplican. No incluye las capturas.

**Para entrar rápido.** Al abrir TV Timer en el TV, la pantalla del PIN muestra un código QR, la dirección fija y la IP. Escanéalo con el celular y escribe tu contraseña.

**Color de cada TV.** Si tienes varios, dale a cada uno su color en **Configuración > Pantalla del TV**, o en el TV en **Apariencia**: Azul, Noche, Rojo o Marino. Tiñe la página, la pestaña del navegador, los ajustes y la pantalla de bloqueo, y va junto al nombre del TV.

![El menú en los cuatro colores](../../../docs/img/es/colores.png)

**Control remoto.** En **TV > Control remoto**: flechas, OK, Atrás, Inicio, Menú, volumen, silencio y pausa. Mantener pulsada una flecha o el volumen lo repite; en la PC sirven las flechas del teclado, Enter y Escape. En TV Timer y en su bloqueo funciona siempre. En las demás apps necesita todas las funciones activas y Android 13 o más, o la Depuración USB activada. Con el TV bloqueado, ningún botón llega a la app de atrás. No trae números: el PIN se elige con las flechas, y cada casilla empieza en una cifra al azar que solo se ve en el TV, así que lo que viaja por la red no lo delata.

![Encender, apagar y control remoto, desde el celular](../../../docs/img/es/web-control.png)

**Encender y apagar.** Apagar deja el TV en espera, como el botón del control. Si no activaste todas las funciones, necesita la Depuración USB activada, igual que reiniciar. **Encender** funciona si el TV sigue conectado a la red mientras está en espera: ayuda activar el inicio rápido (**Quick start**). Desenchufado, o si corta la red al apagarse, hay que usar su control.

**Con el TV apagado.** La página la sirve el propio TV: si se duerme, no abre. En **Control web > Seguir con el TV apagado** (o **Configuración > Seguridad** en la web), el TV mantiene la red en espera. Gasta algo más de luz, y algunos TV cortan la red igual: activa también el inicio rápido (**Quick start**). Desenchufado no hay forma; para ver los datos siempre está TV Timer Server.

**Si olvidas la contraseña**, en el TV entra a **Control web > Olvidé la contraseña** y pulsa OK dos veces. Se borran el usuario, la contraseña y las sesiones, y aparece un código para crear otros. Las reglas y el historial no cambian.

**Si el nombre no abre**, usa la IP que muestra el TV. Pasa en celulares con un Android antiguo, o si el celular y el TV están en redes separadas. También puedes crear el nombre en tu router; en MikroTik: `/ip dns static add name=tv-sala.lan address=192.168.1.50`, con la IP del TV reservada. La app acepta los finales `.local`, `.lan` y `.home.arpa`.

- **TV:** la pantalla del TV **en vivo**, qué se está viendo y cuánto queda. Bloquear, desbloquear, dar 15, 30 o 60 minutos, o poner «un programa más». **Poner el contador en cero** devuelve el tiempo completo del día sin borrar estadísticas; también está en el TV, en **Hoy**. También **reiniciar el TV**: usa la depuración del propio TV, así que la Depuración USB debe quedar activada, con el permiso que se acepta en **Dar permisos con un botón**.
- **Candado:** para cuando el niño no hace caso, aunque le quede tiempo. Cierra toda la pantalla por 5 minutos, 2 horas o hasta que lo quites. El control remoto no sirve, apagar el TV no lo quita y su tiempo de hoy no se gasta. Se abre solo al terminar, con **Quitar el candado** o con OK y tu código en el TV.
- **Estadísticas:** tiempo por día, por app y por hora, de 7, 31 y 90 días o 1 año.
- **Historial:** un calendario como el de un grabador de cámaras. Los días con información llevan una esquina de color; al tocar uno sale su línea de tiempo, con lo que se vio, a qué hora y los bloqueos. El detalle se guarda 31 días en el TV; de los días más antiguos queda el resumen, hasta 3 años.
- **Informe:** lo principal del periodo y el PDF para ver o descargar.
- **Configuración:** configuración rápida, tiempo de TV, YouTube, límites por app, horario permitido, contenido y canales, pantalla e idioma, protección, nombre y cuenta. Cada tema muestra su valor actual.
- **Ayuda:** permisos que faltan, preguntas frecuentes y registro de la app.
- **Acerca de:** versión, datos del dispositivo, novedades y licencia. En la PC está abajo a la izquierda; en el celular, al final de cada página.

**Cambiar el PIN.** En **Configuración > Seguridad**. Pide otra vez la contraseña de la página, y ni ella ni el PIN viajan a la vista.

**Solo en el TV.** Los permisos, el vínculo con el panel y la clave de medición se cambian con el control remoto. La página viaja sin cifrar por la red de casa, así que esas claves no pasan por ella.

**En vivo.** Pulsa **Ver en vivo**: la imagen cambia cada segundo y medio, sin sonido, y no se guarda. El TV avisa a quien lo ve. Si no activaste todas las funciones, el permiso se da una sola vez con **Permisos y PIN > Dar permisos con un botón**, sin el aviso de grabación de Android: la imagen sale por la depuración del propio TV, que debe quedar activada. También puedes usar el aviso de Android, pero lo repite en cada encendido. Con todas las funciones activas y Android 11 o posterior, no hace falta. Algunas apps, como las de películas, no dejan copiar su video y se ven en negro.

**Títulos y capturas.** Son opcionales y vienen apagados. Guardan el título, el canal y una miniatura WebP **por minuto**, solo mientras una app reproduce algo. Ocupan alrededor de 1 MB por hora de video y 150 MB como mucho: al llegar ahí se borran las más antiguas. Si al TV le quedan menos de 200 MB, no se guardan. Al encender el TV, un aviso se lo dice a quien lo ve. Los títulos necesitan **Activar todas las funciones**; las capturas funcionan también sin eso, con la vista en vivo activa. Si el TV entrega el video en negro, se usa la carátula que publica la app. **Permisos y PIN > Activar todas las funciones** conserva tus ajustes.

**Fuera de casa** no responde, y no conviene abrir el puerto en el router. Entra con una VPN a tu red, como WireGuard. Con el TV desconectado de la red, la página tampoco responde. Más en [SECURITY.md](../../../SECURITY.md).

## Ponerla en el celular

En **Ayuda > Ponla en tu celular** la página dice los pasos de tu navegador.

| Celular | Por `http`, como viene | Por `https` |
|---|---|---|
| iPhone | App a pantalla completa | App a pantalla completa |
| Android con Chrome o Firefox | Un icono que abre el navegador | App a pantalla completa, que abre aunque el TV no responda |

## Conexión segura

El control web viene por `http`: la contraseña y el PIN no viajan a la vista, pero alguien en tu red podría copiar una sesión abierta. **Conexión segura** cifra todo.

1. En el TV, entra a **Control web > Conexión segura (https)** y actívala. Se cierran las sesiones.
2. En el celular, abre la dirección de siempre. La página dice cómo instalar el certificado en tu navegador.
3. Antes de aceptarlo, compara la huella SHA-256 con la que muestra el TV.

Se hace una vez por celular. El certificado se renueva solo, también si cambia la IP, y solo sirve para direcciones de casa. Sin instalarlo la página abre igual, con una advertencia del navegador.

Ningún celular deja que una página o una app instale el certificado por su cuenta: Android 11 y posteriores solo lo aceptan desde sus Ajustes.

## Con tu propio dominio

Si tienes un dominio y un servidor en casa, un proxy inverso evita instalar nada en los celulares. Usa esta opción con **Conexión segura** apagada. Con [Caddy](https://caddyserver.com):

```
tv.tudominio.com {
	reverse_proxy 192.168.1.50:9994 {
		header_up Host {upstream_hostport}
		header_up Origin http://{upstream_hostport}
	}
}
```

Cambia el dominio y la IP del TV. Las dos líneas `header_up` hacen falta: el TV rechaza los nombres que no son suyos. **No publiques esa dirección en internet:** úsala solo dentro de casa o por VPN. El TV acepta visitas de la red de casa, y a través del proxy todas parecen serlo.
