![TV Timer: app to manage children’s screen time](docs/img/banner-en.png)

[Español](README.md) | **English** | [Português](README.pt-BR.md)

# TV Timer

**App to manage children’s screen time.**

You set the rule once and the TV keeps it: it warns before time runs out, shows a "Come back in 2 hours" screen, and unlocks only with your PIN. For Android TV and Google TV. No account and no ads. Data stays on the TV unless you turn on sending to your own server.

> Version 3.36, in testing. On a TCL with Google TV, installation, the lock and the dimmed screen have been seen working. Automatic startup also works on that TV and the lock stays on; a power cut is still untested. Other models are untested. The time rules have automated tests. What each version added: [CHANGELOG.md](CHANGELOG.md) (in Spanish).

## Screens for children

| | |
|:---:|:---:|
| ![Time for a break: play](docs/img/en/n-pelota.gif)<br>Time for a break: play | ![Paint](docs/img/en/n-pintar.gif)<br>Paint |
| ![Ride a bike, helmet on](docs/img/en/n-bicicleta.gif)<br>Ride a bike, helmet on | ![Skate](docs/img/en/n-patines.gif)<br>Skate |
| ![Read a story](docs/img/en/n-libro.gif)<br>Read a story | ![Dance](docs/img/en/n-baile.gif)<br>Dance |
| ![Bedtime](docs/img/en/n-dormir.gif)<br>Bedtime | ![Ask a grown-up for help](docs/img/en/n-adulto.png)<br>Ask a grown-up for help |
| ![Final 10-second countdown](docs/img/en/n-final.gif)<br>Final 10-second countdown | ![Intro when the TV turns on](docs/img/en/n-intro.gif)<br>Intro when the TV turns on |
| ![Timer over YouTube](docs/img/en/n-cronometro.png)<br>Timer over YouTube | ![Timer in the last 5 minutes](docs/img/en/n-cronometro-5.png)<br>Timer in the last 5 minutes |
| ![Daytime, light theme](docs/img/en/n-claro.png)<br>Daytime, light theme | ![Nighttime, dark theme](docs/img/en/n-oscuro.png)<br>Nighttime, dark theme |

## First-time setup

After installation, the cat and the bear guide parents: a welcome, the PIN and four steps. You can leave and continue later, or repeat it with the **Setup** button in the menu.

| | |
|:---:|:---:|
| ![Welcome](docs/img/en/guia-0.png)<br>Welcome | ![1. Profile](docs/img/en/guia-1.png)<br>1. Profile |
| ![2. Permissions](docs/img/en/guia-2.png)<br>2. Permissions | ![3. YouTube and app times](docs/img/en/guia-3.png)<br>3. YouTube and app times |
| ![4. Review and test](docs/img/en/guia-4.png)<br>4. Review and test |  |

## Screens for grown-ups

| | |
|:---:|:---:|
| ![PIN screen with a daily summary](docs/img/en/pin.png)<br>PIN screen with a daily summary | ![Permissions and PIN](docs/img/en/permisos.png)<br>Permissions and PIN |
| ![Home](docs/img/en/menu.png)<br>Home | ![Quick setup](docs/img/en/rapida.png)<br>Quick setup |
| ![YouTube: session and break](docs/img/en/youtube.png)<br>YouTube: session and break | ![Today at a glance](docs/img/en/hoy.png)<br>Today at a glance |
| ![Per-app limits, with their icons](docs/img/en/apps.png)<br>Per-app limits, with their icons | ![Extra time with the PIN](docs/img/en/n-extra.png)<br>Extra time with the PIN |
| ![Math problem instead of the PIN](docs/img/en/n-operacion.png)<br>Math problem instead of the PIN | ![PIN or math](docs/img/en/acceso.png)<br>PIN or math |
| ![Dimmed screen during a long lock](docs/img/en/n-reposo.png)<br>Dimmed screen during a long lock | ![Daily time is over, with the weekly schedule](docs/img/en/n-limite.png)<br>Daily time is over, with the weekly schedule |
| ![Daytime, light theme](docs/img/en/menu-claro.png)<br>Daytime, light theme | ![Daytime, light theme](docs/img/en/apps-claro.png)<br>Daytime, light theme |
| ![One-button permissions, checked one by one](docs/img/en/asistente.png)<br>One-button permissions, checked one by one | ![About, with what’s new and the license](docs/img/en/acerca.png)<br>About, with what’s new and the license |

<sub>The animations and drawings come from the app's code; the other screens are recreations with sample data. They are not captures from a TV.</sub>

## Web control

Manage it from a phone or PC without touching the TV or installing anything: the app itself serves the page.

![Web control on a phone: now, locked, history and rules](docs/img/en/web-celular.png)

| | |
|:---:|:---:|
| ![Turn it on on the TV and scan the code](docs/img/en/web.png)<br>Turn it on on the TV and scan the code | ![A month of statistics on a PC](docs/img/en/web-pc.png)<br>A month of statistics on a PC |

1. On the TV, open **Web control** and turn it on. It is off by default.
2. Scan the QR code with your phone, on the same network, and choose your username and create a password of 8 characters or more. The username stays filled in when you sign in; change it in **Rules** or on the TV.
3. Name the TV in **Web control > TV name**, for example “TV Bedroom”. From then on you open it at `http://tv-bedroom.local:8787`, even if its IP changes. Bookmark that address: the session lasts 30 days and renews as you use it.

**PDF report.** In **Statistics**, choose the period and press **PDF report**. It has up to 9 slides to look at or discuss as a family: the main points, time per day, apps, hours, days of the week, locks and three questions to talk about. It is built in your browser; no data leaves your network.

![PDF report: cover, main points and time per day](docs/img/en/informe.png)

**History backup.** Details are kept for 31 days, and a summary of each day for 3 years. In **History > History backup**, **Export** downloads a file and **Import** adds it to the TV: useful if you reinstall the app or change TVs. Repeated days are not duplicated. Captures are not included.

**Turn off the TV.** It goes to standby, as with the power button on the remote. The direct edition needs USB debugging on, as for restarting. Use the remote to turn it on.

**If you forget the password**, on the TV go to **Web control > I forgot the password** and press OK twice. The username, password and sessions are deleted, and a code appears to create new ones. Rules and history do not change.

**If the name does not open**, use the IP shown on the TV. It happens on phones with an old Android, or when the phone and the TV are on separate networks. You can also create the name on your router; on MikroTik: `/ip dns static add name=tv-bedroom.lan address=192.168.1.50`, with the TV's IP reserved. The app accepts names ending in `.local`, `.lan` and `.home.arpa`.

- **Now:** the TV screen **live**, what is being watched and how much time is left. Lock, unlock, give 15, 30 or 60 minutes, or set "one more show". **Reset the counter to zero** gives the full day's time back without deleting statistics; it is also on the TV, in **Today**. Also **restart the TV**: it uses the TV's own debugging, so USB debugging must stay on, with the permission accepted in **Grant permissions with one button**.
- **Statistics:** time per day, per app and per hour, over 7 or 31 days.
- **History:** each day on a timeline, with what was watched, when, and the locks. Kept on the TV for 31 days, starting when you install 3.25.
- **Rules:** TV time, YouTube sessions, bedtime, limit per app and Shorts.

**Live.** Press **View live**: the image changes every second and a half, without sound, and is not saved. The TV tells whoever is watching. In the direct edition, permission is given only once with **Permissions and PIN > Grant permissions with one button**, without Android's recording notice: the image comes through the TV's own debugging, which must stay on. You can also use the Android notice, but it repeats each time the TV turns on. The full edition, with Android 11 or later, does not need it. Some apps, such as movie services, do not allow copying their video and appear black.

**Titles and captures.** Optional and off by default. They save the title, the channel and a WebP thumbnail **every minute**, only while an app is playing something. They take about 1 MB per hour of video and 150 MB at most: after that, the oldest are deleted. If the TV has less than 200 MB free, none are saved. When the TV turns on, a notice tells whoever is watching. Titles need the **full edition**; captures also work in the direct one with live view on. If the TV returns a black video, the artwork published by the app is used. To move from the direct to the full edition without losing your settings, run `configurar-tv` on top.

**Away from home** it does not answer, and opening the port on your router is not a good idea. Use a VPN to your network, such as WireGuard. If the TV is disconnected from the network, the page does not answer either. More in [SECURITY.md](SECURITY.md).

## Features

- **No sound behind the lock:** when the TV locks, the video app is paused and stopped. If something keeps playing, the TV is muted and the sound returns on unlock.
- **Screens for children:** a cat and a little bear invite them to play, paint, ride bikes, skate, read, dance or sleep, with 10 rotating phrases. The time and date are shown too. There are 10 original Lottie animations, in `animaciones/` (JSON) and `res/raw/` (dotLottie).
- **Quick setup:** three ready profiles: Strict, Balanced and Flexible.
- **Light and dark themes:** they switch by time of day, light from 6:00 to 18:00. You can change the hours or keep one in **Appearance**. The bedtime screen is always dark.
- **Lock screen details:** a countdown to unlock, the time to come back, the reason and the allowed hours for the week, with today highlighted. With no schedule set, it shows what was watched today.
- **Protects the screen:** after 2 minutes without touching the remote, the lock screen turns black with a faint clock that moves every minute. After 5 more minutes it is fully black, and the full edition puts the TV in standby (Android 9 or later). Any button brings the screen back. Change the time in **Appearance**.
- **On-screen timer:** while YouTube is on, the time left shows at the top right. It turns yellow at 5 minutes and red in the last one. It can also show in every app, or be turned off.
- **Error log:** **About > Error log** shows what the app did, when a speaker connected, whether something covered the lock and why the TV closed the app. The QR code on that screen opens it on a phone on the same network, to copy it, download it or send it by WhatsApp or email. It does not store the PIN or which videos are watched. It records which app was open during a lock. Entries are in Spanish.
- **Gear on the lock screen:** right and OK open the settings, always with the PIN. The lock steps aside while they are on screen and comes back on exit, or if nobody touches anything.
- **PIN or math problem:** choose it in **Permissions and PIN > Grown-up access**. PIN for everything, math to unlock and PIN for the settings, or math only. There are two levels: a multiplication, like YouTube Kids, or an equation for people over 12. Each mistake changes the problem. With either one, three mistakes mean a 5-minute wait, even if the TV is turned off.
- **PIN at power-on:** the TV starts locked until a grown-up enters the PIN. Ask always, only after a restart, or never. After a restart, the screen appears once Android finishes loading apps, not before. If a break, bedtime or the daily limit is under way, turning the TV off and on does not replace it: its countdown goes on.
- **SmartTube and TizenTube included:** the YouTube limit also applies to them and they share the same time. YouTube Kids and Music are separate in the daily limit.
- **YouTube in sessions:** 30 minutes of viewing, then a 2-hour break with the whole TV locked. You can change both.
- **Daily limit per app**, in 15-minute steps. Zero blocks the app. Use the same schedule every day, weekdays and weekend, or a different one each day.
- **Total TV time** per day. It adds up app use: the TV sitting on its home screen does not count.
- **Bedtime**, with separate times for Monday to Thursday, Friday, Saturday and Sunday nights.
- **One more show:** a countdown of 5 minutes to 2 hours, then the TV locks.
- **Lock the TV now**, until the PIN is entered.
- **Suspend protection:** a button on the lock screen, with PIN, leaves the TV with no limits or locks for 3 hours. Change the time in **Permissions and PIN** or on the web, from 15 minutes to 12 hours. Viewing shows in the statistics but does not use up the daily time. It warns 5 minutes before returning, and you can resume it early. If the TV is turned off and on meanwhile, it stays suspended and does not ask for the PIN.
- **Extra time** of 15, 30 or 60 minutes from the lock screen, with the PIN.
- **Warnings** at 5 minutes and 1 minute.
- **Shorts and channels:** block Shorts, block channels, or allow only the ones you mark.
- **English, Spanish and Portuguese:** follows the TV's language, or choose one under **Language**. Other languages fall back to English.
- **Today at a glance:** time used, time left and pauses for each app.
- **Optional home lab metrics:** your own API with Prometheus and Home Assistant. See [server](servidor/README.md) (in Spanish).
- The day resets at 4:00 (configurable). Changing the clock or the time zone does not reset the limits. When you travel, enter the PIN once to accept the new time.
- A voluntary pause as long as the break also renews the YouTube session.
- If Accessibility is turned off, apps with a limit stay locked for the rest of the day (needs the backup permissions).

## Download

| | [Direct](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.36-directa.apk) | [Full](https://github.com/samueldedios/TV-Timer/raw/main/apk/TV-Timer-3.36.apk) |
|---|---|---|
| Installation | On the TV, no computer | With a computer and `adb` |
| Limits, bedtime, sessions, PIN and extra time | Yes | Yes |
| Shorts, channels and pause count | No | Yes |
| Turns the TV off during a long lock | No; leaves the screen black | Yes, from Android 9 |
| Blocks the Home button on the lock screen | No; the screen stays on top | Yes |
| Permissions | Display over other apps and Usage access | Also Accessibility and notifications |

These are test versions for Android 5.0 or later. Signing certificate, SHA-256: `a436b11e5e7193a32546c0cb86d17b3d69ab9e44e07290e435a5f79823feb9ef`

See what changed in each version in [CHANGELOG.md](CHANGELOG.md) (in Spanish).

### If you had a 2.x version

The app used to be called Pausa TV. Since 3.0 it has a new identifier and signature, so Android treats it as a new app. Write down your limits, uninstall the old one and install this one. You need to create the PIN and grant the permissions again. Do not keep both installed: each would lock the TV.

## Set up the direct edition

1. On the TV, open `TV-Timer-3.36-directa.apk` with a file manager.
2. Open TV Timer, create the PIN and go to **Permissions and PIN**.
3. Turn on **Display over other apps** and **Usage access**. Also turn on **Keep running in the background** if your TV allows it. On Android 15 or later, if they are blocked, open Settings > Apps > TV Timer and choose **Allow restricted settings**; if the TV does not offer it, use `configurar-tv`. The menu should say "Protection is on".
   Or let the app do it: **Grant permissions with one button** grants all three and checks them.
4. Test it with **YouTube: session and break > Test a 1-minute lock**.
5. Set the TV's **Settings** app to zero under **Apps**, so nobody can remove the permissions.

### Automatic startup on other devices

On Android TV devices and TV boxes that do not restrict startup, turn on **Permissions and PIN > Automatic startup**. The app opens each missing permission in turn, with no adb or PC. Then turn the device off and on: open TV Timer to see whether it worked. The same button turns it off.

### Start within seconds when a TCL turns on

TCL TVs include **Safety Guard**, which can stop other apps from starting by themselves. Follow the steps in order and test after each one:

1. **Quick start.** On the TV, turn on **Settings > System > Power and energy > Quick start**. The TV goes to standby when turned off and TV Timer locks right then, so the screen is already there when it turns on. It uses a bit more standby power.
2. **Safety Guard.** Open **Permissions and PIN > Start when the TV turns on > Open Safety Guard**. Go to **Permission Shield > Auto Launch Permission**, turn off **Auto Manager** and allow TV Timer. This is needed after a power cut and so the TV does not close the app.
3. **If that option is missing, use the button.** In **Permissions and PIN > Grant permissions with one button**, press **Grant and check permissions**. If USB debugging is off, it takes you there and continues when you return; when the TV asks, choose **Always allow**. The app grants the permissions through adb on this same TV, reads each one again and marks ✓ or ✗. Then press **Restart the TV and test startup**: open TV Timer again to see whether it started by itself. Last, **Finish and turn debugging off**. You can also run `configurar-inicio` from a computer. Other users report that the permission lasts on some TCL TVs and is lost after a restart or power cut on others.
4. **Home server.** If the permission is lost, a container can open TV Timer when the TV turns on, without `adb`. See [servidor/README.md](servidor/README.md#abrir-tv-timer-al-encender-el-tv) (in Spanish).

As a fallback, the app also schedules a check every 15 minutes. **Permissions and PIN** shows whether the last restart worked.

## Install the full edition

1. On the TV, turn on developer options and network debugging.
2. On a computer with `adb`, download this repository and run this inside its folder:

```
configurar-tv.bat TV_IP:5555      (Windows)
./configurar-tv.sh TV_IP:5555     (Linux or macOS)
```

With "Wireless debugging", pair first with `adb pair IP:PORT` and use the port shown on the TV.

3. Create the PIN on the TV and test it with **YouTube: session and break > Test a 1-minute lock**.
4. Turn debugging off.

To stop anyone from changing the permissions, set the TV's **Settings** app to zero under **Apps**.

### If you see "App blocked to protect your device"

Google Play Protect [blocks](https://developers.google.com/android/play-protect/warning-dev-guidance) apps opened from a browser, a chat or a file manager when they declare Accessibility or notification access. The full edition needs both, so install it with `configurar-tv` (adb), as described above. You do not need to turn Play Protect off.

## Permissions

| Permission | Purpose |
|---|---|
| Accessibility | Know which app is on screen and show the lock |
| Display over other apps and Usage access | Backup if Accessibility is turned off |
| Notifications | See the title and channel playing in YouTube. It does not read notifications |
| Internet | Web control inside your network and sending to your server. Both off by default |
| Device admin (optional) | Makes uninstalling harder |

## Compatibility

| Device | Direct edition | Full edition |
|---|---|---|
| Google TV and Android TV, Android 5.0 to 16 (TCL, Sony, Xiaomi, Hisense, Philips, Chromecast, Onn) | Yes | Yes |
| TV boxes with regular Android (Amlogic, Rockchip, Allwinner) | Yes; sometimes permissions need `configurar-inicio` | Yes |
| Low-memory devices with Android 10 or later | No: Android does not allow displaying over other apps | Yes |
| Fire TV with Fire OS | Permissions only through `adb` | Permissions only through `adb` |
| Samsung (Tizen), LG (webOS), Roku, Fire TV with Vega OS | They do not run Android apps | No |

This is what the app is designed for; it has only been seen working on a TCL. It adapts to 720p, 1080p and 4K even if the device reports a tablet density. It has no native code, so it runs on 32- and 64-bit ARM and x86. It works with arrow remotes, keyboards, game controllers, mice and pointers.

## Android 16 and earlier

Works from Android 5.0 (API 21) and targets Android 16 (API 36). The review is in [docs/ANDROID-16.md](docs/ANDROID-16.md) (in Spanish).

## Known limits

The independent review of the app is in [docs/REVISION.md](docs/REVISION.md) (in Spanish).

- **The direct edition is easier to bypass:** unless Settings is set to zero, its permissions can be removed or it can be uninstalled. If Usage access is removed, it locks the TV until a grown-up enters the PIN; if Display over other apps is removed, it can only show a notification.
- **Shorts detection is approximate:** Android does not say whether a video is a Short. The app blocks videos of up to 61 seconds or with `#short` in the title, so some normal short videos are blocked and longer Shorts can get through.
- Channel rules depend on the YouTube app reporting the channel name.
- Time counts while the app is open, even when paused. YouTube inside a browser is not detected.
- A factory reset removes the app.

## If you forget the PIN

`adb uninstall pe.homelab.tvtimer` (if you turned on device admin, remove it first in the TV's security settings).

## For developers

Plain Java with no external libraries. It builds on Ubuntu without Android Studio:

```
sudo apt install $(cat herramientas/paquetes.txt)
./compilar.sh
```

This runs the tests and creates `TV-Timer.apk` and `TV-Timer-directa.apk`. The first run creates `clave.jks`. Keep it safe: without it you cannot update an installed app. It is not uploaded to the repository.

- [Architecture](docs/ARQUITECTURA.md) (in Spanish, with a Spanish–English glossary of the code).
- [Contributing](CONTRIBUTING.md) (in Spanish). Issues and pull requests in English are welcome.
- [Security](SECURITY.md) (in Spanish): what it protects against and how to report a problem.

## About

Developed by **Samuel Dedios**, systems and computer engineer, in Lima, Peru.

> With love from Peru for my beloved children Elias and Débora

**Technologies:** Java and Android SDK with no external libraries, Lottie animations with our own player, and an optional Python server with FastAPI, SQLite, Prometheus and Docker.

## License

Copyright © 2026 Samuel Dedios. TV Timer is free software under the [GNU General Public License](LICENSE), version 3 or later. You can use, study, share and modify it; if you distribute a modified version, use the same license and provide the source code. It comes with no warranty.

The Nunito typeface is included under the [SIL Open Font License](licencias/Nunito-OFL.txt).
