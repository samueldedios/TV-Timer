<p align="center"><img alt="TV Timer. App de control parental para Android TV y Google TV. Tú pones la regla una vez y el TV la cumple." src="docs/img/banner-es.png"></p>

<h1 align="center">TV Timer</h1>

<p align="center"><b>Decide cuánto tiempo y qué aplicaciones usan tus hijos en el televisor</b><br>Control parental para Android TV, Google TV y TV box: límite de tiempo y bloqueo de aplicaciones, sin cuenta de Google.</p>

<p align="center"><i>Menos pantalla, más tiempo juntos</i></p>

<p align="center"><b>Español</b> &nbsp;|&nbsp; <a href="README.en.md">English</a> &nbsp;|&nbsp; <a href="README.pt-BR.md">Português</a></p>

<p align="center">
  <a href="CHANGELOG.md"><img alt="Versión: 3.43.1" src="https://img.shields.io/badge/Versi%C3%B3n-3.43.1-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="https://github.com/samueldedios/TV-Timer/actions/workflows/pruebas.yml"><img alt="Pruebas" src="https://img.shields.io/github/actions/workflow/status/samueldedios/TV-Timer/pruebas.yml?branch=main&style=flat-square&label=Pruebas&labelColor=14222C"></a>
  <a href="LICENSE"><img alt="Licencia: GPL-3.0" src="https://img.shields.io/badge/Licencia-GPL--3.0-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="docs/guias/es/funciones.md"><img alt="Idiomas: ES | EN | PT" src="https://img.shields.io/badge/Idiomas-ES%20%7C%20EN%20%7C%20PT-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="docs/ARQUITECTURA.md"><img alt="Dependencias de la app: ninguna" src="https://img.shields.io/badge/Dependencias%20de%20la%20app-ninguna-2E7D5B?style=flat-square&labelColor=14222C"></a>
  <a href="https://github.com/samueldedios/TV-Timer/commits/main"><img alt="Último cambio" src="https://img.shields.io/github/last-commit/samueldedios/TV-Timer?style=flat-square&label=%C3%9Altimo%20cambio&color=1F5FA8&labelColor=14222C"></a>
</p>

<p align="center">
  <a href="https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1-directa.apk"><img height="52" alt="Descargar para el TV. Edición directa, sin PC" src="docs/img/es/boton-descargar.svg"></a>
  <a href="https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1.apk"><img height="52" alt="Edición completa. Con PC y adb" src="docs/img/es/boton-completa.svg"></a>
  <a href="docs/guias/es/instalar.md"><img height="52" alt="Cómo instalar. Guía paso a paso" src="docs/img/es/boton-instalar.svg"></a>
  <a href="docs/guias/es/control-web.md"><img height="52" alt="Control web. Desde el celular o la PC" src="docs/img/es/boton-web.svg"></a>
  <br>
  <a href="https://github.com/samueldedios/TV-Timer-Server"><img height="52" alt="Servidor local: TV Timer Server. Panel propio para ver todos tus TV" src="docs/img/es/boton-servidor.svg"></a>
</p>

> [!NOTE]
> **Versión 3.43.1, en pruebas.** Se ha visto funcionar en un TCL con Google TV: instalación, bloqueo, pantalla atenuada e inicio automático. Falta probar un corte de luz y otros modelos. Las novedades recientes tienen pruebas automáticas, pero no todas se han comprobado en un TV. [Cambios](CHANGELOG.md)
>
> **[¿Tienes la 3.37 o una anterior?](docs/guias/es/instalar.md#pasar-de-la-337-o-una-anterior)** La 3.43.1 no la reemplaza: sigue estos pasos una sola vez.

## Por qué existe

Una madrugada encontré a mi hijo de seis años dormido frente al televisor. Había sacado el control de mi cuarto sin que nadie lo notara, y su hermanita de cinco ya lo estaba copiando. Soy papá e ingeniero, así que hice lo que sé hacer: programé TV Timer. No es para quitarles la pantalla, sino para que aprendan con ella y, cuando se apague, nos quede tiempo para jugar, leer y estar juntos.

Qué mejor manera de compartir mi trabajo que con el código abierto, algo que me apasiona. Si te ayuda, [deja una estrella](https://github.com/samueldedios/TV-Timer) ⭐ y [colabora con tus aportes](CONTRIBUTING.md).

## Qué hace

<table>
  <tr>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/youtube.svg"><br><b>YouTube por sesiones</b><br>30 minutos de uso y 2 horas de descanso. Los tiempos se cambian. Cuenta también SmartTube y TizenTube.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/apps.svg"><br><b>Límite por app</b><br>De 15 en 15 minutos, por día de la semana. En cero, la app queda bloqueada.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/dormir.svg"><br><b>Hora de dormir</b><br>Horarios separados para lunes a jueves, viernes, sábado y domingo.</td>
  </tr>
  <tr>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/web.svg"><br><b>Control web</b><br>El TV en vivo, control remoto, bloquear, dar tiempo y cambiar reglas desde el celular.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/hoy.svg"><br><b>Informe para padres</b><br>Uso por día, app y hora. Se descarga en PDF, en láminas para comentar en familia.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/permisos.svg"><br><b>Privado</b><br>Sin cuenta, sin anuncios y sin nube. Los datos no salen de tu casa.</td>
  </tr>
</table>

**[Todas las funciones y sus límites](docs/guias/es/funciones.md)**

## Así se ve

| | |
|:---:|:---:|
| ![¿Quién va a ver la tele?](docs/img/es/n-ingreso.gif)<br>¿Quién va a ver la tele? | ![La bienvenida de cada niño](docs/img/es/bienvenida.png)<br>La bienvenida de cada niño |
| ![A la mañana, a alistarse](docs/img/es/n-manana.gif)<br>A la mañana, a alistarse | ![Hora de dormir](docs/img/es/n-dormir.gif)<br>Hora de dormir |
| ![Cronómetro sobre YouTube](docs/img/es/n-cronometro.png)<br>Cronómetro sobre YouTube | ![Inicio, para adultos](docs/img/es/menu.png)<br>Inicio, para adultos |

<sub>Las animaciones salen del código de la app. Las demás pantallas son recreaciones con datos de ejemplo.</sub>

**[Todas las pantallas](docs/guias/es/pantallas.md)**

## Control web

Desde el celular o la PC, en tu red, sin instalar nada. La página la sirve la propia app, con usuario y contraseña.

![Control web en el celular: TV, bloqueado, historial y configuración](docs/img/es/web-celular.png)

![Informe en PDF: portada, lo principal y tiempo por día](docs/img/es/informe.png)

**[Guía del control web](docs/guias/es/control-web.md)**

## Empezar

1. Descarga la **edición directa** y ábrela en el TV con un administrador de archivos.
2. Crea el PIN. El gato y la osita te guían por los permisos y los tiempos.
3. Pulsa **Dar permisos con un botón** y comprueba que el menú diga «Protección activa».
4. Prueba con **YouTube: sesión y descanso > Probar bloqueo de 1 minuto**.

**[Guía completa, con el inicio automático en TCL y la edición completa](docs/guias/es/instalar.md)**

| | [Directa](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1-directa.apk) | [Completa](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1.apk) |
|---|---|---|
| Instalación | En el TV, sin PC | Con una PC y `adb` |
| Límites, dormir, sesiones, PIN y tiempo extra | Sí | Sí |
| Shorts, canales y conteo de pausas | No | Sí |
| Apagar el TV en un bloqueo largo | No; deja la pantalla en negro | Sí, desde Android 9 |
| Bloqueo del botón Inicio en la pantalla de bloqueo | No; la pantalla sigue encima | Sí |
| Permisos | Mostrar sobre otras apps y Acceso a uso | Además, Accesibilidad y notificaciones |

<details>
<summary><b>Comprobar la descarga</b></summary>
<br>

Cada APK tiene su archivo `.sha256` en [`apk/`](apk). Los dos van firmados con el mismo certificado, SHA-256:

```text
a436b11e5e7193a32546c0cb86d17b3d69ab9e44e07290e435a5f79823feb9ef
```

</details>

## Ficha técnica

<p>
  <img alt="Android TV 5.0–16" src="https://img.shields.io/badge/Android%20TV%205.0%E2%80%9316-3DDC84?style=for-the-badge&logo=androidtv&logoColor=000000">
  <img alt="Java 8" src="https://img.shields.io/badge/Java%208-E76F00?style=for-the-badge&logo=openjdk&logoColor=FFFFFF">
  <img alt="JavaScript" src="https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=000000">
  <img alt="Python 3.12" src="https://img.shields.io/badge/Python%203.12-3776AB?style=for-the-badge&logo=python&logoColor=FFFFFF">
  <img alt="FastAPI" src="https://img.shields.io/badge/FastAPI-009688?style=for-the-badge&logo=fastapi&logoColor=FFFFFF">
  <img alt="Docker" src="https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=FFFFFF">
  <img alt="Home Assistant" src="https://img.shields.io/badge/Home%20Assistant-18BCF2?style=for-the-badge&logo=homeassistant&logoColor=FFFFFF">
</p>

| | |
|---|---|
| **Plataforma** | Android TV y Google TV, Android 5.0 a 16 (API 21 a 36) |
| **Arquitectura** | ARM de 32 y 64 bits, y x86. Sin código nativo |
| **App** | Java, sin bibliotecas externas. APK de unos 700 KB |
| **Control web** | HTML, CSS y JavaScript, sin frameworks ni internet |
| **Servidor opcional** | Python, FastAPI, SQLite, Prometheus y Docker. Se integra con Home Assistant |
| **Idiomas** | Español, inglés y portugués |
| **Calidad** | Más de 240 comprobaciones automáticas de la app y el control web, y formato revisado en cada cambio |

**[Permisos y compatibilidad, equipo por equipo](docs/guias/es/compatibilidad.md)**

## Cómo funciona

Cada segundo, la app mira qué hay en pantalla, suma el tiempo, pregunta a las reglas y, si toca, pone el bloqueo encima.

```mermaid
flowchart LR
    A["Qué app se ve"] --> C["Control<br/>cada segundo"]
    C <--> R["Reglas<br/>límites y horarios"]
    C --> B["Pantalla de bloqueo"]
    C --> H["Historial<br/>en el TV"]
    W["Celular o PC<br/>en tu red"] <--> C
    C -.-> S["Servidor de casa<br/>opcional"]
```

## Compilar

En Ubuntu 24.04 o WSL, sin Android Studio:

```bash
git clone --depth 1 https://github.com/samueldedios/TV-Timer
cd TV-Timer
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

Ejecuta las pruebas y genera las dos ediciones. La primera vez crea `clave.jks`: guárdala, porque sin ella no se puede actualizar una app instalada. No se sube al repositorio.

## Documentación

- **Familias:** [Instalar](docs/guias/es/instalar.md), [Funciones](docs/guias/es/funciones.md), [Pantallas](docs/guias/es/pantallas.md), [Control web](docs/guias/es/control-web.md), [Permisos y compatibilidad](docs/guias/es/compatibilidad.md)
- **Programadores:** [Arquitectura](docs/ARQUITECTURA.md), [Cómo colaborar](CONTRIBUTING.md), [Seguridad](SECURITY.md), [Servidor en casa](servidor/README.md), [Android 16](docs/ANDROID-16.md), [Verificación y auditoría](docs/VERIFICACION.md), [Revisión independiente](docs/REVISION.md), [Cambios](CHANGELOG.md)

## Ayuda

¿Algo falla? [Abre un reporte](https://github.com/samueldedios/TV-Timer/issues/new/choose) y agrega el registro de **Acerca de > Registro de errores**. Los problemas de seguridad se avisan en privado: mira [SECURITY.md](SECURITY.md).

## Acerca de

Desarrollado por **Samuel Dedios**, ingeniero de sistemas e informática, en Lima, Perú.

> Con amor desde Perú para mis amados hijos Elias y Débora

## Licencia

Copyright © 2026 Samuel Dedios. TV Timer es software libre, con la [GNU General Public License](LICENSE) versión 3 o posterior. Puedes usarlo, estudiarlo, compartirlo y modificarlo; si distribuyes una versión modificada, usa la misma licencia y entrega el código. Se ofrece sin garantía.

La letra Nunito se incluye con la [SIL Open Font License](licencias/Nunito-OFL.txt).
