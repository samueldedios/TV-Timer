# Web control

[← Back to the main page](../../../README.en.md)

Manage it from a phone or PC without touching the TV or installing anything: the app itself serves the page.

![Web control on a phone: TV, locked, history and settings](../../../docs/img/en/web-celular.png)

| | |
|:---:|:---:|
| ![Turn it on on the TV and scan the code](../../../docs/img/en/web.png)<br>Turn it on on the TV and scan the code | ![A month of statistics on a PC](../../../docs/img/en/web-pc.png)<br>A month of statistics on a PC |

![Children, from the phone: name, character and color](../../../docs/img/en/web-hijos.png)

![Allowed apps and settings backup](../../../docs/img/en/web-apps.png)

1. On the TV, open **Web control** and turn it on. It is off by default.
2. Scan the QR code with your phone, on the same network, and choose your username and create a password of 8 characters or more. The username stays filled in when you sign in; change it in **Settings > This TV and your account** or on the TV.
3. Name the TV in **Web control > TV name**, for example “TV Bedroom”. From then on you open it at `http://tv-bedroom.local:9994`, even if its IP changes. Bookmark that address: the session lasts 30 days and renews as you use it.

**PDF report.** In **Report**, choose the period. The main points appear right there, and you can open or download the PDF. It has up to 9 slides to look at or discuss as a family: the main points, time per day, apps, hours, days of the week, locks and three questions to talk about. It is built in your browser; no data leaves your network.

![PDF report: cover, main points and time per day](../../../docs/img/en/informe.png)

**Settings backup.** In **Settings > Export and import** you download a JSON file with the children, times, allowed apps and the other settings. Use it on another TV, or to avoid repeating them if you reinstall. You can edit it by hand: names are in Spanish, help comes at the top, and it accepts just one part, such as the list of children. If something is misspelled, it tells you the line or the item and changes nothing. It does not include the PIN, passwords or the panel link. [See an example](../../ejemplos/configuracion.json)

**History backup.** Details are kept for 31 days, and a summary of each day for 3 years. In **History > History backup**, **Export** downloads a file and **Import** adds it to the TV: useful if you reinstall the app or change TVs. Repeated days are not duplicated. Captures are not included.

**To get in quickly.** When you open TV Timer on the TV, the PIN screen shows a QR code, the fixed address and the IP. Scan it with your phone and type your password.

**A color for each TV.** If you have several, give each one its own color in **Settings > TV screen**, or on the TV in **Appearance**: Blue, Night, Red or Navy. It tints the page, the browser tab, the settings and the lock screen, and goes next to the TV's name.

![The menu in the four colors](../../../docs/img/en/colores.png)

**Remote control.** In **TV > Remote control**: arrows, OK, Back, Home, Menu, volume, mute and pause. Holding an arrow or the volume repeats it; on a computer the arrow keys, Enter and Escape work too. It always works in TV Timer and on its lock screen. In other apps it needs all features on and Android 13 or later, or USB debugging on. While the TV is locked, no button reaches the app behind. There are no numbers: the PIN is picked with the arrows, and each box starts at a random digit that is only seen on the TV, so what travels over the network does not reveal it.

![Turning on, turning off and the remote control, from a phone](../../../docs/img/en/web-control.png)

**Turn on and off.** Turning off leaves the TV in standby, as with the power button on the remote. Without all features on, it needs USB debugging on, as for restarting. **Turn on** works if the TV stays on the network in standby: turning on **Quick start** helps. If it is unplugged, or drops the network when off, use its remote.

**With the TV off.** The TV itself serves the page: when it sleeps, the page does not open. In **Web control > Keep it on with the TV off** (or **Settings > Security** on the web), the TV keeps the network on standby. It uses a little more power, and some TVs still cut the network: turn on **Quick start** too. Unplugged, there is no way; TV Timer Server is there to see the data at any time.

**If you forget the password**, on the TV go to **Web control > I forgot the password** and press OK twice. The username, password and sessions are deleted, and a code appears to create new ones. Rules and history do not change.

**If the name does not open**, use the IP shown on the TV. It happens on phones with an old Android, or when the phone and the TV are on separate networks. You can also create the name on your router; on MikroTik: `/ip dns static add name=tv-bedroom.lan address=192.168.1.50`, with the TV's IP reserved. The app accepts names ending in `.local`, `.lan` and `.home.arpa`.

- **TV:** the TV screen **live**, what is being watched and how much time is left. Lock, unlock, give 15, 30 or 60 minutes, or set "one more show". **Reset the counter to zero** gives the full day's time back without deleting statistics; it is also on the TV, in **Today**. Also **restart the TV**: it uses the TV's own debugging, so USB debugging must stay on, with the permission accepted in **Grant permissions with one button**.
- **Padlock:** for when the child will not listen, even with time left. It closes the whole screen for 5 minutes, 2 hours or until you remove it. The remote does nothing, turning the TV off does not remove it, and today's time is not used up. It opens by itself at the end, with **Remove the padlock**, or with OK and your code on the TV.
- **Statistics:** time per day, per app and per hour, over 7, 31 or 90 days, or 1 year.
- **History:** a calendar like the one on a camera recorder. Days with information have a colored corner; tap one to see its timeline, with what was watched, when, and the locks. Details are kept on the TV for 31 days; older days keep a summary, for up to 3 years.
- **Report:** the main points of the period and the PDF to view or download.
- **Settings:** quick setup, TV time, YouTube, app limits, allowed hours, content and channels, screen and language, protection, name and account. Each topic shows its current value.
- **Help:** missing permissions, frequent questions and app log.
- **About:** version, device details, what's new and license. On a PC it is at the bottom left; on a phone, at the end of every page.

**Change the PIN.** In **Settings > Security**. It asks for the page password again, and neither the password nor the PIN travels in plain sight.

**Only on the TV.** Permissions, the link with the panel and the metrics key are changed with the remote. The page travels unencrypted over your home network, so those keys never go through it.

**Live.** Press **View live**: the image changes every second and a half, without sound, and is not saved. The TV tells whoever is watching. Without all features on, permission is given only once with **Permissions and PIN > Grant permissions with one button**, without Android's recording notice: the image comes through the TV's own debugging, which must stay on. You can also use the Android notice, but it repeats each time the TV turns on. With all features on and Android 11 or later, it is not needed. Some apps, such as movie services, do not allow copying their video and appear black.

**Titles and captures.** Optional and off by default. They save the title, the channel and a WebP thumbnail **every minute**, only while an app is playing something. They take about 1 MB per hour of video and 150 MB at most: after that, the oldest are deleted. If the TV has less than 200 MB free, none are saved. When the TV turns on, a notice tells whoever is watching. Titles need **Turn on all features**; captures also work without it, with live view on. If the TV returns a black video, the artwork published by the app is used. **Permissions and PIN > Turn on all features** keeps your settings.

**Away from home** it does not answer, and opening the port on your router is not a good idea. Use a VPN to your network, such as WireGuard. If the TV is disconnected from the network, the page does not answer either. More in [SECURITY.md](../../../SECURITY.md).

## Put it on your phone

In **Help > Put it on your phone** the page shows the steps for your browser.

| Phone | Over `http`, as it comes | Over `https` |
|---|---|---|
| iPhone | Full-screen app | Full-screen app |
| Android with Chrome or Firefox | An icon that opens the browser | Full-screen app that opens even if the TV does not respond |

## Secure connection

The web control comes over `http`: the password and the PIN never travel in the clear, but someone on your network could copy an open session. **Secure connection** encrypts everything.

1. On the TV, go to **Web control > Secure connection (https)** and turn it on. All sessions are closed.
2. On the phone, open the usual address. The page explains how to install the certificate in your browser.
3. Before accepting it, compare the SHA-256 fingerprint with the one on the TV.

You do this once per phone. The certificate renews itself, even if the IP changes, and it is only valid for home addresses. Without it the page still opens, with a browser warning.

No phone lets a page or an app install the certificate by itself: Android 11 and later only accept it from Settings.

## With your own domain

If you have a domain and a server at home, a reverse proxy avoids installing anything on the phones. Use it with **Secure connection** off. With [Caddy](https://caddyserver.com):

```
tv.yourdomain.com {
	reverse_proxy 192.168.1.50:9994 {
		header_up Host {upstream_hostport}
		header_up Origin http://{upstream_hostport}
	}
}
```

Change the domain and the TV's IP. Both `header_up` lines are needed: the TV rejects names that are not its own. **Do not publish that address on the internet:** use it only at home or over a VPN. The TV accepts visits from the home network, and through the proxy they all look like that.
