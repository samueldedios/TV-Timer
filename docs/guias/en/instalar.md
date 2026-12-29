# Install TV Timer

[← Back to the main page](../../../README.en.md)

## Install on the TV

1. On the TV, open the TV Timer APK with a file manager.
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
4. **Home server.** If the permission is lost, a container can open TV Timer when the TV turns on, without `adb`. See [servidor/README.md](../../../servidor/README.md#abrir-tv-timer-al-encender-el-tv) (in Spanish).

As a fallback, the app also schedules a check every 15 minutes. **Permissions and PIN** shows whether the last restart worked.

## Moving from 3.37 or earlier

From 3.38 on, the app has a different ID and installs as a new app. Do this once:

1. In the old app, open the TV web page and go to **History > History backup > Export**. Write down your limits and schedules too.
2. If it was linked to the panel, unlink it in **Web control > Link to the panel**.
3. Install the new version, create the PIN, grant the permissions and set the limits again.
4. In the web page of the new app, use **Import** with the file from step 1.
5. In the menu of the new app press **Remove the previous version** and uninstall it. If it is not allowed, first turn off its device administrator in **Permissions and PIN**.

## Turn on all features

Just installed, TV Timer applies limits, bedtimes and sessions. To block Shorts and channels, see titles, count pauses correctly and turn the TV off during a long lock, one more step is needed, only once:

1. Open **Permissions and PIN > Turn on all features** and press **Turn on**.
2. If USB debugging is off, it takes you there. When you come back, press **Turn on** again.
3. When the TV asks, choose **Always allow**.
4. The app closes and opens again by itself, with the same PIN, children and limits. You can turn debugging off now.

**What that button does.** It downloads the APK with all the features from this repository, checks its SHA-256 and installs it through `adb` on the same TV. There are two files because Android requires an app to declare Accessibility and notification access when it is installed, and Google Play Protect [blocks](https://developers.google.com/android/play-protect/warning-dev-guidance) apps that do so when they are opened from a browser, a chat or a file manager. You do not need to turn Play Protect off.

### With a PC

If the button does not work on your TV, use `adb`:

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

## If you had a 2.x version

The app used to be called Pausa TV. Since 3.0 it has a new identifier and signature, so Android treats it as a new app. Write down your limits, uninstall the old one and install this one. You need to create the PIN and grant the permissions again. Do not keep both installed: each would lock the TV.

## If you forget the PIN

`adb uninstall io.github.samueldedios.tvtimer` (if you turned on device admin, remove it first in the TV's security settings).

## Update from the app

Since 3.43, TV Timer looks for new versions in this repository twice a day. When there is one, it says so in the TV settings menu and on the web page. Install it from **About > Updates** with **Update**; nothing is installed unless you ask.

- The first time, Android may ask you to allow TV Timer to install apps. The one-button permission step also grants it.
- From Android 12 it usually installs with no more questions. On earlier versions you must accept on the TV.
- The PIN, the children, the limits and the history are kept.
- To stop checking, turn off **Tell me when there is a new version**.
- **Channel:** **official** is the recommended one. **Development** gets versions earlier, and they may have errors. When you go back to official, the TV keeps the version it has until a newer official one comes out: Android does not allow going back.

![Choose the channel here, on the TV, or on the web page](../../../docs/img/en/actualizaciones.png)
