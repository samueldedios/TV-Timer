# Permissions and compatibility

[← Back to the main page](../../../README.en.md)

## Permissions

| Permission | Purpose |
|---|---|
| Accessibility | Know which app is on screen and show the lock |
| Display over other apps and Usage access | Backup if Accessibility is turned off |
| Notifications | See the title and channel playing in YouTube. It does not read notifications |
| Internet | Web control inside your network and sending to your server. Both off by default. The time comes from a public server; you can turn it off. If you set your city, also the temperature from open-meteo.com |
| Install apps | Only so TV Timer can install its own new versions, when you ask |
| Device admin (optional) | Makes uninstalling harder |

## Compatibility

| Device | Just installed | With all features |
|---|---|---|
| Google TV and Android TV, Android 5.0 to 16 (TCL, Sony, Xiaomi, Hisense, Philips, Chromecast, Onn) | Yes | Yes |
| TV boxes with regular Android (Amlogic, Rockchip, Allwinner) | Yes; sometimes permissions need `configurar-inicio` | Yes |
| Low-memory devices with Android 10 or later | No: Android does not allow displaying over other apps | Yes |
| Fire TV with Fire OS | Permissions only through `adb` | Permissions only through `adb` |
| Samsung (Tizen), LG (webOS), Roku, Fire TV with Vega OS | They do not run Android apps | No |

This is what the app is designed for; it has only been seen working on a TCL. It adapts to 720p, 1080p and 4K even if the device reports a tablet density. It has no native code, so it runs on 32- and 64-bit ARM and x86. It works with arrow remotes, keyboards, game controllers, mice and pointers.

## Android 16 and earlier

Works from Android 5.0 (API 21) and targets Android 16 (API 36). The review is in [docs/ANDROID-16.md](../../../docs/ANDROID-16.md) (in Spanish).
