# Features and known limits

[← Back to the main page](../../../README.en.md)

## Features

- **No sound behind the lock:** when the TV locks, the video app is paused and stopped. If something keeps playing, the TV is muted and the sound returns on unlock.
- **Screens for children:** a cat and a little bear invite them to play, paint, ride bikes, skate, read, dance or sleep, with 10 rotating phrases. The time and date are shown too. There are 10 original Lottie animations, in `animaciones/` (JSON) and `res/raw/` (dotLottie).
- **Quick setup:** three ready profiles: Strict, Balanced and Flexible.
- **Light and dark themes:** they switch by time of day, light from 6:00 to 18:00. You can change the hours or keep one in **Appearance**. The bedtime screen is always dark.
- **Lock screen details:** a countdown to unlock, the time to come back, the reason and the allowed hours for the week, with today highlighted. With no schedule set, it shows what was watched today.
- **Protects the screen:** after 2 minutes without touching the remote, the lock screen turns black with a faint clock that moves every minute. After 5 more minutes it is fully black, and with all features on the TV goes to standby (Android 9 or later). Any button brings the screen back. Change the time in **Appearance**.
- **On-screen timer:** while YouTube is on, the time left shows at the top right. It turns yellow at 5 minutes and red in the last one. It can also show in every app, or be turned off.
- **Error log:** **About > Error log** shows what the app did, when a speaker connected, whether something covered the lock and why the TV closed the app. The QR code on that screen opens it on a phone on the same network, to copy it, download it or send it by WhatsApp or email. It does not store the PIN or which videos are watched. It records which app was open during a lock. Entries are in Spanish.
- **Gear on the lock screen:** right and OK open the settings, always with the PIN. The lock steps aside while they are on screen and comes back on exit, or if nobody touches anything.
- **PIN or math problem:** choose it in **Permissions and PIN > Grown-up access**. PIN for everything, math to unlock and PIN for the settings, or math only. There are two levels: a multiplication, like YouTube Kids, or an equation for people over 12. Each mistake changes the problem. With either one, three mistakes mean a 5-minute wait, even if the TV is turned off.
- **Who is watching?:** at power-on, choose **Children** or **Parent**. In **children mode**, each one has a circle, a name and a character, cat or bear, in the color you pick, and the history shows who started; there is one daily time for everyone. The parent signs in with their code and uses the TV for 3 hours without locks. Every hour it asks if they are still there: any button continues, and with no answer in a minute it locks. Change it in **TV sign-in**. It also shows when you open the app; there, **Back** returns to the TV and the gear opens the settings.
- **Each child's welcome:** if they have time, they see how much is left and which apps they can open, and choose one without asking for the code. Check the allowed apps in **Apps > Allowed apps** or on the web; the rest are blocked. When they close the app they return to that screen, not to the TV home.
- **Night and morning:** at bedtime, each profile shows the characters asleep. From 06:00 until the TV opens, they get up, have breakfast, brush their teeth and leave for school; on weekends, to play. It is the same with or without named children, or without asking who is watching; only **Bedtime** needs to be set. On holidays, turn off **There is school** in **Bedtime**.
- **PIN at power-on:** the TV starts locked until a grown-up enters the PIN. Ask always, only after a restart, or never. After a restart, the screen appears once Android finishes loading apps, not before. If a break, bedtime or the daily limit is under way, turning the TV off and on does not replace it: its countdown goes on.
- **SmartTube and TizenTube included:** the YouTube limit also applies to them and they share the same time. YouTube Kids and Music are separate in the daily limit.
- **YouTube in sessions:** 30 minutes of viewing, then a 2-hour break with the whole TV locked. You can change both.
- **Daily limit per app**, in 15-minute steps. Zero blocks the app. Use the same schedule every day, weekdays and weekend, or a different one each day.
- **Total TV time** per day. It adds up app use: the TV sitting on its home screen does not count.
- **Allowed hours**, from when and until when the TV can be used each day. Outside them it stays locked, also late at night, even with time left. A new installation comes with 07:00 to 20:30 from Monday to Thursday, 08:00 to 22:00 on Friday and Saturday, and 08:00 to 20:30 on Sunday. A grown-up can give 15, 30 or 60 more minutes; then it locks by itself.
- **History by child:** every entry is tagged with who started, including locks. On the web you can filter the list, the statistics and the PDF report by child. Renaming a child does not split their history. Everyone still shares one daily time.
- **One more show:** a countdown of 5 minutes to 2 hours, then the TV locks.
- **Lock the TV now**, until the PIN is entered.
- **Padlock for a while**, from the web: closes the whole screen even with time left.
- **Internet time:** limits and allowed hours follow a public time server, even if the TV clock is wrong. In **Language and time**, or on the web, choose another server, the TV time or set it by hand, and also the time zone.
- **Suspend protection:** a button on the lock screen, with PIN, leaves the TV with no limits or locks for 3 hours. Change the time in **Permissions and PIN** or on the web, from 15 minutes to 12 hours. Viewing shows in the statistics but does not use up the daily time. It warns 5 minutes before returning, and you can resume it early. If the TV is turned off and on meanwhile, it stays suspended and does not ask for the PIN.
- **Extra time** of 15, 30 or 60 minutes from the lock screen, with the PIN.
- **Warnings** at 5 minutes and 1 minute.
- **Shorts and channels:** block Shorts, block channels, or allow only the ones you mark.
- **English, Spanish and Portuguese:** follows the TV's language, or choose one under **Language**. Other languages fall back to English.
- **Today at a glance:** time used, time left and pauses for each app.
- **Your own panel to check the TV from anywhere:** link it to [TV Timer Server](https://github.com/samueldedios/TV-Timer-Server) with a code and your PIN. It only receives data.
- **Optional home lab metrics:** your own API with Prometheus and Home Assistant. See [server](../../../servidor/README.md) (in Spanish).
- The day starts at 00:00. Changing the clock or the time zone does not reset the limits. When you travel, enter the PIN once to accept the new time.
- A voluntary pause as long as the break also renews the YouTube session.
- If Accessibility is turned off, apps with a limit stay locked for the rest of the day (needs the backup permissions).

## Known limits

The independent review of the app is in [docs/REVISION.md](../../../docs/REVISION.md) (in Spanish).

- **Without all features on it is easier to bypass:** unless Settings is set to zero, its permissions can be removed or it can be uninstalled. If Usage access is removed, it locks the TV until a grown-up enters the PIN; if Display over other apps is removed, it can only show a notification.
- **Shorts detection is approximate:** Android does not say whether a video is a Short. The app blocks videos of up to 61 seconds or with `#short` in the title, so some normal short videos are blocked and longer Shorts can get through.
- Channel rules depend on the YouTube app reporting the channel name.
- Time counts while the app is open, even when paused. YouTube inside a browser is not detected.
- A factory reset removes the app.
