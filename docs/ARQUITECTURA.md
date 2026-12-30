# Arquitectura

Para quien va a leer, revisar o cambiar el código. Al final hay un [glosario español–inglés](#glosario--glossary).

## Idea general

Cada segundo, la app mira qué hay en pantalla, suma el tiempo, pregunta a las reglas y, si toca, pone el bloqueo encima.

```mermaid
flowchart TD
    B["BloqueoService<br/>Accesibilidad, con todas las funciones"] --> C
    V["Vigia<br/>Acceso a uso, ambas ediciones"] --> C
    C["Control<br/>paso() cada segundo"] --> R["Reglas, Motor, Equipo<br/>sin Android"]
    R -->|"decidir()"| C
    C --> P["PantallaBloqueo"]
    C --> A["AvisosEnPantalla"]
    C --> D["Datos<br/>SharedPreferences"]
    C -.->|"opcional"| E["Enlace → Cliente<br/>servidor de casa"]
    C -.->|"opcional"| N["Panel → RedPanel<br/>TV Timer Server"]
    W["Web → Mando<br/>control web, con contraseña"] --> C
    C --> H["Historial, Capturas"]
    M["MainActivity y Pantalla*<br/>ajustes, con PIN"] --> R
    M --> C
```

`Vigia` y `BloqueoService` son dos **anfitriones** (`Anfitrion`): averiguan qué app se ve y prestan su ventana. `Control` no sabe cuál de los dos lo llama. Si un aviso del sistema oculta la ventana, el bloqueo pasa a un tercer anfitrión, `Cubierta`, que es una pantalla propia.

## Las ediciones

El usuario baja un solo APK, la **directa**. **Activar todas las funciones** lo reemplaza por la **completa** con `Actualizador.completar()` y `Ayudante.instalar()`. Son dos archivos porque los servicios de Accesibilidad y notificaciones deben estar en el manifiesto, y Play Protect no deja abrir desde el TV un APK que los declare.

| Edición | Manifiesto | Código |
|---|---|---|
| Completa | Entero | `src/` |
| Directa | Sin lo que va entre `<!--completa-->` | `src/` |
| F-Droid | Además, sin `<!--propia-->` | `src/` |
| Google Play | Como F-Droid, con `isMonitoringTool` | `tienda/google/src` reemplaza a los archivos del mismo nombre |

En tiempo de ejecución se distinguen con `Permisos.completa()`, `Actualizador.puede()` y `Edicion.DEPURACION`. Los requisitos de cada tienda están en [TIENDAS.md](TIENDAS.md).

El servicio se declara `dataSync` y `parche_manifiesto.py` lo cambia por `specialUse` en el APK, porque las herramientas de Ubuntu no conocen ese tipo.

## Clases

Las marcadas con ● no usan Android y se prueban en la PC.

| Grupo | Clase | Qué hace |
|---|---|---|
| **Reglas** | `Reglas` ● | Límites, horarios, bloqueo manual. `decidir()` dice qué bloqueo toca y `abre()`, cuándo termina |
| | `Motor` ● | Sesión y descanso de YouTube |
| | `Equipo` ● | Diferencias entre marcas, y qué apps cuentan como YouTube |
| | `Ingreso` ● | Quién usa el TV: un niño o un padre, y cuándo preguntarle si sigue ahí |
| | `Contenido` ● | Shorts y canales |
| | `Reloj` ● | Descarta los cambios manuales de hora |
| | `Pin`, `Reto`, `Intentos` ● | PIN, operación y límite de errores |
| **Centro** | `Control` | Une las reglas con el TV. Único por proceso |
| | `Datos` | Guarda y lee |
| | `Permisos` | Qué permisos hay y cuáles faltan |
| **Bloqueo** | `PantallaBloqueo` | Dibuja, atiende las teclas, atenúa y recupera la pantalla de bloqueo |
| | `Quienes` | Los círculos de «¿Quién va a ver?» y el código del padre |
| **Bienvenida del niño** | `Bienvenida` | Tiempo y apps que puede abrir un niño; el TV sigue bloqueado hasta que elige |
| **Copia de la configuración** | `ArchivoConfig` ● | JSON editable: revisa todo el archivo antes de aplicar algo y dice dónde está el error |
| | `AvisosEnPantalla` | Avisos breves, cuenta final, cronómetro y la pregunta al padre |
| | `Cubierta` | Pantalla propia, por si algo oculta la ventana |
| **Servicios** | `Vigia` | Servicio en primer plano, con «Acceso a uso» |
| | `BloqueoService` | Accesibilidad, solo en la completa |
| | `Avisos`, `Admin` | Exigidos por Android para medios y para dificultar la desinstalación. Solo en la completa |
| **Arranque** | `Temprano`, `Arranque`, `Repaso`, `Iniciar` | Aviso temprano, aviso normal, repaso cada 15 minutos y apertura desde fuera |
| **Ajustes** | `MainActivity` | PIN, foco, botón Atrás y piezas comunes |
| | `Pantalla` y `Pantalla*` | Un grupo de pantallas por clase: menú, tiempos, permisos, guía, control web, servidor, acerca |
| **Dibujo** | `Ui`, `Guia`, `PinVista` | Colores, renglones, tarjetas y casillas |
| | `Lottie`, `Dibujo` | Animaciones, con reproductor propio |
| | `Qr` ● | Código QR |
| | `Idioma` | Textos en el idioma elegido |
| **Permisos por adb** | `Adb`, `Ayudante` ● | Cliente mínimo contra `127.0.0.1` y las órdenes que da |
| **Diagnóstico** | `Registro`, `Compartir` ● | Registro en un archivo y página para verlo en el celular |
| | `Diagnostico`, `Sonido` | Cierres de la app, avisos de arranque y parlantes |
| **Control web** | `Web` ● | Servidor HTTP mínimo en el puerto 9994 |
| | `Acceso` ● | Contraseña, código del TV, sesiones e intentos |
| | `NombreRed` ● | Nombre fijo del TV en la red (mDNS, RFC 6762): responde por él con la IP de ahora |
| | `Mandos`, `Ordenes` ● | Rutas con sesión, y cada orden comprobada antes de tocar las reglas |
| | `Mando` | Lo une con el TV y pasa las órdenes al hilo principal |
| | `Historial` ● | 31 días de uso y bloqueos, un archivo por día |
| | `Historico` ● | Resumen de cada día durante 3 años; lo que se exporta e importa |
| | `Actualizador`, `Version` ●, `Instalado` | Busca la versión nueva en GitHub, la baja, comprueba su huella y la entrega al instalador de Android |
| | `Remoto`, `Teclas` ●, `Encender` | Control remoto de la web: teclas dentro de la app, por Accesibilidad o por la depuración local, y prender la pantalla |
| | `Personas` ● | El identificador fijo de cada hijo, con el que queda su historial |
| | `Capturas` | Miniaturas del historial y vista en vivo, por Accesibilidad, `PantallaAdb` o `Espejo` |
| | `PantallaAdb`, `Cuadro` ● | La pantalla por la depuración local, reducida según llega |
| | `Espejo`, `PedirPantalla` | Copia de la pantalla con el permiso de Android; solo copia mientras alguien mira |
| | `assets/web/` | La página, sin bibliotecas |
| **Servidores** | `Reporte` | Lo que se envía cada minuto y la cola de sucesos sin confirmar |
| | `Enlace`, `Cliente` ● | Envío al servidor de medición, firmado con HMAC |
| | `Panel`, `RedPanel` ● | Vínculo con TV Timer Server: código, PIN, firma ECDSA y certificado propio |

## Tipos de bloqueo

| `Reglas.` | Cuándo | Termina |
|---|---|---|
| `MANUAL` | Un adulto lo pidió, o se encendió el TV | Con el PIN |
| `CICLO` | Acabó la sesión de YouTube | Al cumplirse el descanso |
| `SUENO` | Fuera del horario permitido | Cuando empieza el horario |
| `TV` | Se gastó el tiempo del día | Al día siguiente, a la hora de reinicio |
| `APP` | Se gastó el tiempo de una app | Al día siguiente. Las demás apps siguen |
| `MANIPULADO` | Alguien quitó un permiso | Con el PIN o al día siguiente, según el permiso |

## Hilos

`Control`, las reglas y todas las vistas se usan **solo desde el hilo principal**, y por eso no llevan bloqueos. Trabajan aparte `Web` (4 hilos), `Capturas`, `Enlace` (red), `Adb`, `Compartir` y la carga de íconos en `Ui.Iconos`; devuelven el resultado al hilo principal. `Registro` se llama desde cualquiera y está sincronizado.

## Lo que no se nota al leer

Cada una costó un fallo real en un TV:

- **Tras cada `startForegroundService` hay que llamar `startForeground`,** aunque el servicio ya esté en marcha. Si no, Android cierra la app a los 30 segundos. Lo hace `Vigia.alFrente()` y lo vigila `test/idiomas.py`.
- **Los avisos del sistema, como el de Bluetooth, ocultan las ventanas superpuestas.** Por eso existen `Cubierta` y `PantallaBloqueo.vigilar()`.
- **Una ventana superpuesta no detiene la app de abajo,** y algunas ignoran la orden de pausa: seguían sonando. `Control.callar()` les pone delante `Cubierta`, que sí las detiene, y si hace falta silencia el TV.
- **El TV se bloquea al apagarse, no al encenderse,** para que la pantalla ya esté puesta al despertar.
- **En los TCL, «Protector de Seguridad» puede impedir el inicio automático.** Ver `Permisos.guardiaTcl()` y `Ayudante`.
- **`enableOnBackInvokedCallback="false"`:** con API 36, sin eso, el botón Atrás no llega a la pantalla de bloqueo.
- **La densidad que declara el TV no es fiable.** `Ui.medida()` ajusta todo a un lienzo de 960 × 540 dp.

## Límites conocidos del código

- `PantallaBloqueo` es la clase más grande. Está dividida en métodos, pero el dibujo y las teclas aún comparten estado.
- La pantalla de bloqueo, el foco y el arranque no tienen pruebas automáticas: dependen de un TV real.
- Se compila contra la API 23 con herramientas de Ubuntu, sin Gradle. Lo posterior se usa por reflexión, que el compilador no comprueba.
- Los tipos de bloqueo y los estados son constantes `int`, no enumeraciones.

## Glosario / Glossary

The code is written in Spanish. These are the words you need to read it.

| Español | English | Español | English |
|---|---|---|---|
| `ahora` | now | `horario`, `semana` | schedule, week |
| `anfitrion` | host (window owner) | `intentos` | attempts |
| `aviso` | notice, warning | `lado` | side panel |
| `bloqueo` | lock | `limite` | limit |
| `capa` | overlay | `paso` | step, tick |
| `ciclo` | session/break cycle | `permiso` | permission |
| `cubierta` | cover activity | `quitar` / `poner` | remove / set |
| `datos` | stored data | `reglas` | rules |
| `descanso` | break | `reloj` | clock |
| `desde` / `hasta` | since / until | `reposo` | dimmed screen |
| `dueno` | owner | `reto` | math challenge |
| `encendido` | power-on; enabled | `sueno`, `dormir` | bedtime |
| `enlace` | server link | `tiempo` | time |
| `ficha`, `fila` | card, row | `vigia` | watcher |
| `guardar` | save | `volver` | go back |
