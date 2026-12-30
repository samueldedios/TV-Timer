# TV Timer privacy policy

In effect since December 29, 2026. [Español](PRIVACIDAD.md) · [Português](PRIVACIDADE.md)

TV Timer is a parental control app for the TV. It is made by Samuel Dedios, in Lima, Peru. It has no accounts, ads, analytics or trackers, and **the author receives none of your data**.

## What it stores on the TV

| Data | What for | How long |
|---|---|---|
| Which apps are used, when, for how long and which child started | Applying limits and building the history | Detail: 31 days. Daily totals: about 3 years |
| List of installed apps | So you can choose their limits | Not stored; read when shown |
| Limits, schedules and names you type | Applying your rules | Until you change them |
| Your PIN and the web password | So only a grown-up gets in | Stored in a form that cannot be read back |
| Title and channel of what is watched, and one thumbnail per minute | Seeing what was watched. **Off by default** and not in every version | 31 days or 150 MB |
| Error log | Finding problems | The latest entries |

## What leaves the TV

Only the time request and the check for new versions, and you can turn both off. The rest, only if you turn it on:

- **Time:** requested from time.cloudflare.com or, if it does not answer, from time.google.com every six hours. The request carries none of your data. You can turn it off or use your own server in **Language and time**.
- **Web control:** shows this data on a phone or computer in your network, with a user name and password. The connection is http and does not leave your home.
- **Your server:** if you link the TV to a TV Timer Server or turn on metrics, data only goes to the address you enter. A TV Timer Server also receives each child's name and which app was watched at each hour, without titles or images.
- **Temperature:** if you type your city, its name and then its approximate location are sent to [open-meteo.com](https://open-meteo.com/en/terms).
- **New versions:** the app downloaded from GitHub checks there for new versions. You can turn it off. The store versions do not do this.

As with any connection, those services see your home's IP address. TV Timer does not sell or share data with anyone.

## Permissions

- **Usage access:** knowing which app is on screen and counting its time, also when TV Timer is closed.
- **Display over other apps:** the lock screen and the countdown.
- **Accessibility and notification access,** only if you turn on all features: recognizing Shorts, titles and pauses. What you type is not read and your notifications are not stored.
- **Screen capture,** only if you turn on live view. The TV tells whoever is watching.

## Children

A grown-up sets it up, and the children's data stays on their TV. You can use it without typing names.

## Deleting data

The history, totals and captures are deleted on the web page, in **History > History backup**. Uninstalling the app deletes everything. Android does not back this data up to the cloud. What you sent to your own server is deleted on your server.

## Questions

Write at [github.com/samueldedios/TV-Timer/issues](https://github.com/samueldedios/TV-Timer/issues). It is public: do not include personal data. Changes to this policy are kept in the [history of this file](https://github.com/samueldedios/TV-Timer/commits/main/docs/PRIVACY.md).
