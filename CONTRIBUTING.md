# Cómo colaborar

Las propuestas, revisiones y reportes son bienvenidos, en español o en inglés. *Issues and pull requests in English are welcome; [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md) has a Spanish–English glossary of the code.*

## Empezar

En Ubuntu 24.04, o en WSL con esa versión:

```
git clone --depth 1 https://github.com/samueldedios/TV-Timer
cd TV-Timer
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

`--depth 1` evita bajar los APK de versiones antiguas. `compilar.sh` ejecuta las pruebas y deja `TV-Timer.apk` y `TV-Timer-directa.apk`. Van firmados con una clave tuya, así que para instalarlos hay que desinstalar antes la app publicada.

```
adb connect IP_DEL_TV:5555
adb install -r TV-Timer-directa.apk
```

## Antes de tocar el código

Lee [docs/ARQUITECTURA.md](docs/ARQUITECTURA.md). Lo esencial:

- **Las reglas van en clases sin Android** (`Reglas`, `Motor`, `Equipo`, `Intentos`…) y se prueban en la PC. Si una decisión se puede escribir ahí, no la pongas en una pantalla.
- **Sin bibliotecas externas** en la app. El APK pesa poco y se puede revisar entero.
- **Java 8, sin lambdas ni referencias a métodos.** El conversor de Ubuntu, `dalvik-exchange`, no los admite.
- **API nuevas, por reflexión.** Se compila contra la API 23 y funciona desde la 21. Lo posterior va detrás de `Build.VERSION.SDK_INT`.
- **Todo se hace en el hilo principal,** salvo la red, `adb` y el servidor del registro.

## Documentación

- La portada va en `README.md`, `README.en.md` y `README.pt-BR.md`, corta. El detalle va en `docs/guias/<idioma>/`. Un cambio se escribe en los tres idiomas.
- Las versiones pasan por tres canales, alfa, beta y oficial: [docs/CANALES.md](docs/CANALES.md). Los cambios se proponen contra la rama `alfa`.
- Al publicar una versión, `herramientas/anunciar.py` escribe `apk/actualizacion.json`, el anuncio que lee la app. Va en el mismo commit que los APK; `compilar.sh` avisa si no coinciden.
- Al publicar una versión se cambian la etiqueta y los botones de descarga; `test/idiomas.py` avisa si se olvida.
- El logo está en `marca/`; de ahí `animaciones/icono.py` saca el icono, el banner del TV y el logo de la app.
- Los botones e iconos salen de `docs/botones.py`; las pantallas, de `docs/imagenes.py`. No se editan a mano.
- Se espera un trato respetuoso: [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).

## Estilo

- El código se escribe en español, como el resto.
- El formato lo pone `./herramientas/formato.sh`, con google-java-format en estilo AOSP. No se discute a mano.
- Un comentario explica **por qué**, sobre todo si es por una rareza de Android o de una marca de TV.
- Ningún texto que vea el usuario va fijo en el código: se agrega a `res/values`, `res/values-es` y `res/values-pt`. `test/idiomas.py` lo comprueba.
- Un `catch` vacío lleva un comentario que dice por qué se puede ignorar.

## Pruebas

| Qué | Dónde |
|---|---|
| Reglas, PIN, horarios, registro, QR | `test/Prueba.java` |
| Turnos completos, con el `Control` real y un TV simulado: encender, elegir, abrir y cerrar apps, dormir | `test/turnos/` |
| Textos en tres idiomas y textos fijos | `test/idiomas.py` |
| Cliente `adb`, contra un TV simulado | `test/adb/` |
| Animaciones | `test/grafico/` |
| Control web: historial, órdenes, entrada y peticiones hostiles | `test/web/` |
| Servidor, con el cliente Java real | `servidor/pruebas/` |
| Enlaces de la documentación | `test/enlaces.py` |

`./herramientas/verificar.sh` lo corre todo de una vez, con la auditoría. Qué revisa y qué falta mirar en un TV: [docs/VERIFICACION.md](docs/VERIFICACION.md).

Un arreglo en las reglas lleva una prueba que falle sin él. El dibujo de la pantalla de bloqueo, el foco y el arranque **no tienen prueba automática**: si los cambias, pruébalo en un TV y di cuál.

Para trabajar en la página del control web sin TV, tras `./compilar.sh`:

```
java -cp build/web:/usr/share/java/json-android.jar io.github.samueldedios.tvtimer.Demo /tmp/demo 9994
```

Imprime el puerto y el código para crear la contraseña. Lee `assets/web/` en cada visita: basta con recargar.

## Enviar un cambio

1. Crea una rama y haz un cambio por propuesta.
2. Ejecuta `./compilar.sh` y `./herramientas/formato.sh --revisar`. GitHub los repite al abrir la propuesta.
3. No subas APK, claves ni archivos `.env`.

Al colaborar aceptas que tu aporte se publique con la licencia [GPL-3.0 o posterior](LICENSE). Los archivos nuevos llevan la misma cabecera SPDX que los demás.
