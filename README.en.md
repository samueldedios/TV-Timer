<p align="center"><img alt="TV Timer. Parental control app for Android TV and Google TV. You set the rule once, and the TV keeps it." src="docs/img/banner-en.png"></p>

<h1 align="center">TV Timer</h1>

<p align="center"><b>Decide how long your children use the TV, and which apps they open</b><br>Parental control for Android TV, Google TV and TV boxes: time limits and app blocking, with no Google account.</p>

<p align="center"><i>Less screen, more time together</i></p>

<p align="center"><a href="README.md">Español</a> &nbsp;|&nbsp; <b>English</b> &nbsp;|&nbsp; <a href="README.pt-BR.md">Português</a></p>

<p align="center">
  <a href="CHANGELOG.md"><img alt="Version: 3.43.1" src="https://img.shields.io/badge/Version-3.43.1-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="https://github.com/samueldedios/TV-Timer/actions/workflows/pruebas.yml"><img alt="Tests" src="https://img.shields.io/github/actions/workflow/status/samueldedios/TV-Timer/pruebas.yml?branch=main&style=flat-square&label=Tests&labelColor=14222C"></a>
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/License-GPL--3.0-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="docs/guias/en/funciones.md"><img alt="Languages: ES | EN | PT" src="https://img.shields.io/badge/Languages-ES%20%7C%20EN%20%7C%20PT-1F5FA8?style=flat-square&labelColor=14222C"></a>
  <a href="docs/ARQUITECTURA.md"><img alt="App dependencies: none" src="https://img.shields.io/badge/App%20dependencies-none-2E7D5B?style=flat-square&labelColor=14222C"></a>
  <a href="https://github.com/samueldedios/TV-Timer/commits/main"><img alt="Last change" src="https://img.shields.io/github/last-commit/samueldedios/TV-Timer?style=flat-square&label=Last%20change&color=1F5FA8&labelColor=14222C"></a>
</p>

<p align="center">
  <a href="https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1-directa.apk"><img height="52" alt="Download for the TV. Direct edition, no PC" src="docs/img/en/boton-descargar.svg"></a>
  <a href="https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1.apk"><img height="52" alt="Full edition. With a PC and adb" src="docs/img/en/boton-completa.svg"></a>
  <a href="docs/guias/en/instalar.md"><img height="52" alt="How to install. Step by step guide" src="docs/img/en/boton-instalar.svg"></a>
  <a href="docs/guias/en/control-web.md"><img height="52" alt="Web control. From a phone or PC" src="docs/img/en/boton-web.svg"></a>
  <br>
  <a href="https://github.com/samueldedios/TV-Timer-Server"><img height="52" alt="Local server: TV Timer Server. Your own panel to see all your TVs" src="docs/img/en/boton-servidor.svg"></a>
</p>

> [!NOTE]
> **Version 3.43.1, in testing.** Seen working on a TCL with Google TV: installation, locking, dimmed screen and automatic startup. A power cut and other models have not been tested yet. Recent additions have automated tests, but not all have been checked on a TV. [Changes](CHANGELOG.md)
>
> **[Do you have 3.37 or earlier?](docs/guias/en/instalar.md#moving-from-337-or-earlier)** 3.43.1 does not replace it: follow these steps once.

## Why it exists

One night, in the small hours, I found my six-year-old son asleep in front of the TV. He had taken the remote from my room without anyone noticing, and his five-year-old sister was already copying him. I am a dad and an engineer, so I did what I know how to do: I programmed TV Timer. It is not meant to take the screen away from them, but to let them learn with it and, when it turns off, leave us time to play, read and be together.

What better way to share my work than open source, something I am passionate about. If it helps you, [leave a star](https://github.com/samueldedios/TV-Timer) ⭐ and [contribute](CONTRIBUTING.md).

## What it does

<table>
  <tr>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/youtube.svg"><br><b>YouTube in sessions</b><br>30 minutes of use and a 2-hour break. You can change both. SmartTube and TizenTube count too.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/apps.svg"><br><b>Limit per app</b><br>In 15-minute steps, for each day of the week. At zero, the app is blocked.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/dormir.svg"><br><b>Bedtime</b><br>Separate times for Monday to Thursday, Friday, Saturday and Sunday.</td>
  </tr>
  <tr>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/web.svg"><br><b>Web control</b><br>See the TV live, remote control, lock it, give more time and change rules from your phone.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/hoy.svg"><br><b>Report for parents</b><br>Use by day, app and hour. Download it as PDF slides to talk about as a family.</td>
    <td width="33%" valign="top"><img width="40" alt="" src="docs/img/iconos/permisos.svg"><br><b>Private</b><br>No account, no ads and no cloud. Data does not leave your home.</td>
  </tr>
</table>

**[All features and their limits](docs/guias/en/funciones.md)**

## How it looks

| | |
|:---:|:---:|
| ![Who is watching?](docs/img/en/n-ingreso.gif)<br>Who is watching? | ![Each child's welcome](docs/img/en/bienvenida.png)<br>Each child's welcome |
| ![In the morning, getting ready](docs/img/en/n-manana.gif)<br>In the morning, getting ready | ![Bedtime](docs/img/en/n-dormir.gif)<br>Bedtime |
| ![Timer over YouTube](docs/img/en/n-cronometro.png)<br>Timer over YouTube | ![Home, for grown-ups](docs/img/en/menu.png)<br>Home, for grown-ups |

<sub>Animations come from the app code. The other screens are recreations with sample data.</sub>

**[All screens](docs/guias/en/pantallas.md)**

## Web control

From a phone or PC on your network, with nothing to install. The app itself serves the page, with a username and password.

![Web control on a phone: TV, locked, history and settings](docs/img/en/web-celular.png)

![PDF report: cover, main points and time per day](docs/img/en/informe.png)

**[Web control guide](docs/guias/en/control-web.md)**

## Get started

1. Download the **direct edition** and open it on the TV with a file manager.
2. Create the PIN. The cat and the bear guide you through permissions and times.
3. Press **Grant permissions with one button** and check that the menu says protection is on.
4. Try the 1-minute test lock in the YouTube session settings.

**[Full guide, with automatic startup on TCL and the full edition](docs/guias/en/instalar.md)**

| | [Direct](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1-directa.apk) | [Full](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.43.1.apk) |
|---|---|---|
| Installation | On the TV, no computer | With a computer and `adb` |
| Limits, bedtime, sessions, PIN and extra time | Yes | Yes |
| Shorts, channels and pause count | No | Yes |
| Turns the TV off during a long lock | No; leaves the screen black | Yes, from Android 9 |
| Blocks the Home button on the lock screen | No; the screen stays on top | Yes |
| Permissions | Display over other apps and Usage access | Also Accessibility and notifications |

<details>
<summary><b>Check the download</b></summary>
<br>

Each APK has its `.sha256` file in [`apk/`](apk). Both are signed with the same certificate, SHA-256:

```text
a436b11e5e7193a32546c0cb86d17b3d69ab9e44e07290e435a5f79823feb9ef
```

</details>

## Technical summary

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
| **Platform** | Android TV and Google TV, Android 5.0 to 16 (API 21 to 36) |
| **Architecture** | 32 and 64-bit ARM, and x86. No native code |
| **App** | Java, with no external libraries. APK of about 700 KB |
| **Web control** | HTML, CSS and JavaScript, with no frameworks and no internet |
| **Optional server** | Python, FastAPI, SQLite, Prometheus and Docker. Works with Home Assistant |
| **Languages** | Spanish, English and Portuguese |
| **Quality** | More than 240 automated checks of the app and web control, and formatting verified on every change |

**[Permissions and compatibility, device by device](docs/guias/en/compatibilidad.md)**

## How it works

Every second, the app looks at what is on screen, adds up the time, asks the rules and, when needed, puts the lock on top.

```mermaid
flowchart LR
    A["App on screen"] --> C["Control<br/>every second"]
    C <--> R["Rules<br/>limits and times"]
    C --> B["Lock screen"]
    C --> H["History<br/>on the TV"]
    W["Phone or PC<br/>on your network"] <--> C
    C -.-> S["Home server<br/>optional"]
```

## Build

On Ubuntu 24.04 or WSL, without Android Studio:

```bash
git clone --depth 1 https://github.com/samueldedios/TV-Timer
cd TV-Timer
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

It runs the tests and builds both editions. The first run creates `clave.jks`: keep it, because an installed app cannot be updated without it. It is not uploaded to the repository.

## Documentation

- **Families:** [Install](docs/guias/en/instalar.md), [Features](docs/guias/en/funciones.md), [Screens](docs/guias/en/pantallas.md), [Web control](docs/guias/en/control-web.md), [Permissions and compatibility](docs/guias/en/compatibilidad.md)
- **Developers (in Spanish):** [Architecture, with a Spanish–English glossary](docs/ARQUITECTURA.md), [Contributing](CONTRIBUTING.md), [Security](SECURITY.md), [Home server](servidor/README.md), [Android 16](docs/ANDROID-16.md), [Verification and audit](docs/VERIFICACION.md), [Independent review](docs/REVISION.md), [Changes](CHANGELOG.md)

## Help

Something not working? [Open a report](https://github.com/samueldedios/TV-Timer/issues/new/choose), in English or Spanish, and add the log from the About screen. Report security problems privately: see [SECURITY.md](SECURITY.md).

## About

Developed by **Samuel Dedios**, systems and computer engineer, in Lima, Peru.

> With love from Peru for my beloved children Elias and Débora

## License

Copyright © 2026 Samuel Dedios. TV Timer is free software under the [GNU General Public License](LICENSE), version 3 or later. You can use, study, share and modify it; if you distribute a modified version, use the same license and provide the source code. It comes with no warranty.

The Nunito typeface is included under the [SIL Open Font License](licencias/Nunito-OFL.txt).
