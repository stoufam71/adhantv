# Adzan TV

![Adzan TV banner: crescent with sound bars over a mosque skyline](docs/screenshots/banner.png)

A Google TV screensaver that shows today's prayer times and plays the adhan at each prayer, using the official Kemenag (Bimas Islam) schedule for your kabupaten/kota. The Google TV home screen is not replaced.

- **Screensaver:** the clock, Gregorian and Hijri dates, Subuh–Isya and a countdown to the next prayer.
- **Adhan:** at each of the five prayers, a full-screen card appears over whatever is playing and the adhan plays. Press Back to stop it.
- **Prayer reminder:** 1–10 minutes (default 5) before the prayers you choose (default all five), a silent card shows at the top right for 10 seconds, over whatever is playing. It runs separately from the adhan, so it works with *Adzan otomatis* off.
- **Location:** the city is guessed from your internet IP on first run. You can change it in the app (search or *Deteksi ulang*), and a city you pick is never overwritten.
- **Times:** the [myQuran API](https://api.myquran.com) (Kemenag data), cached per month. Without internet and without a cached schedule, the app calculates times on the TV with Kemenag parameters, marked *perkiraan*.

## Screens

**Home screen:** the Adzan TV icon in the Google TV *Your apps* row.

![Adzan TV icon focused in the Google TV Your apps row](docs/screenshots/home.png)

| Screensaver | Adhan |
| --- | --- |
| ![Screensaver: clock, dates, today's times and countdown](docs/screenshots/screensaver.png) | ![Adhan card over the TV](docs/screenshots/adhan.png) |
| **Reminder card** | **Settings** |
| ![Reminder card a few minutes before a prayer](docs/screenshots/reminder-card.png) | ![Settings](docs/screenshots/settings.png) |
| **City** | **Reminder** |
| ![City chooser](docs/screenshots/city.png) | ![Reminder settings](docs/screenshots/reminder.png) |
| **Theme colours** | |
| ![Theme colours](docs/screenshots/theme.png) | |

## Install on the TV (wireless debugging)

1. On the TV, go to Settings › System › About, then press OK on *Android TV OS build* 7 times. Then go to Settings › System › Developer options › **Wireless debugging** › on, and choose *Pair device with pairing code*.
2. On this computer:

   ```sh
   adb pair <tv-ip>:<pairing-port>        # enter the 6-digit code shown on the TV
   adb connect <tv-ip>:<debug-port>       # the port shown on the Wireless debugging screen
   tools/fetch-adhan.sh                   # the Makkah adhan; skip it to keep the CC0 one
   ./gradlew assembleDebug
   tools/backup.sh   <tv-ip>:<debug-port> # ALWAYS first: snapshots the settings the install changes
   tools/install.sh  <tv-ip>:<debug-port>
   ```

`install.sh` refuses to run unless a snapshot of that TV exists. Snapshots go in `backups/<tv-serial>/<timestamp>/`, which is git-ignored.

## Roll back

```sh
tools/restore.sh <tv-ip>:<debug-port>                      # newest snapshot
tools/restore.sh <tv-ip>:<debug-port> backups/<serial>/<ts> # a specific one
```

This uninstalls the app, which also removes its overlay permission, and puts every snapshot setting back. No other app is ever installed, disabled or removed.

## Develop

```sh
tools/fetch-adhan.sh          # optional: the Makkah adhan (unlicensed, git-ignored)
./gradlew testDebugUnitTest   # schedule, city matching, offline calc, alarms
./gradlew assembleDebug
```

In the app, *Tes adzan (1 menit)* fires the adhan one minute later, so you can check the card over another app or over the screensaver.

## Huawei Watch and phone

The same times on the wrist, for Huawei Watch GT and Watch Fit, with two more apps:

- **Watch app** (`watch/`, HarmonyOS lite wearable, JS): the clock, Gregorian and Hijri dates, the next prayer and a countdown; today's six times; *Tema warna* and *Kota* (province, then kabupaten/kota). The watch calculates the times itself, so they are marked *perkiraan*. They stay within 2 minutes of Kemenag for every city.
- **Phone app** (`phone/` for Android, `ios/` for iPhone): fetches the Kemenag schedule and posts a notification at each prayer and before the prayers you choose, with the TV's settings. Huawei Health forwards these to the watch, which vibrates.

Set it up once:

1. Install the phone app, allow notifications (and location if you want *Deteksi ulang*), and pick your city.
2. In Huawei Health, open your watch › *Notifications* and turn on **Adzan**.
3. On the watch, open Adzan › Setelan › Kota and pick the same city.

The watch's *Adzan otomatis* and *Pengingat* rows say *Atur di ponsel*: set them in the phone app.

Build:

```sh
(cd tools && npm install && npm test)              # watch calculator, Hijri date, city fit
node tools/cities.mjs                              # regenerate the city list (fetches myQuran, cached in tools/.cache)
(cd watch && DEVECO_SDK_HOME=/Applications/DevEco-Studio.app/Contents/sdk \
  /Applications/DevEco-Studio.app/Contents/tools/hvigor/bin/hvigorw assembleHap)
./gradlew :phone:assembleDebug                     # Android phone app
open ios/AdzanPhone.xcodeproj                      # iPhone app
```

Open `watch/` in DevEco Studio 6.1.1 to run it in the lite wearable previewer. Not yet confirmed: installing on a real Watch Fit 5 from an iPhone (Huawei's install route needs an Android phone), and whether HarmonyOS 6.1 accepts a debug-signed lite app.

## Credits

- Adhan recording: "Athan Makkah" from [abodehq/Athan-MP3](https://github.com/abodehq/Athan-MP3), the Makkah voice in Afnon.
  That repo states no licence, so `tools/fetch-adhan.sh` downloads it and it is git-ignored, as Afnon does; run the script before building.
  Without it the app plays the bundled [*Beautiful adhan.ogg*](https://commons.wikimedia.org/wiki/File:Beautiful_adhan.ogg) by Adam-synagda, Wikimedia Commons, **CC0**.
- Arabic type: [Amiri](https://github.com/aliftype/amiri) by Khaled Hosny, SIL Open Font License 1.1 (`licenses/Amiri-OFL.txt`).
- Prayer times: Kemenag RI (Bimas Islam) via [myQuran API](https://api.myquran.com). Offline calculation: [adhan-java](https://github.com/batoulapps/adhan-java), [adhan-swift](https://github.com/batoulapps/adhan-swift), and an ES5 port of [adhan-js](https://github.com/batoulapps/adhan-js) on the watch (MIT).
- IP location: [ipwho.is](https://ipwho.is). The TV's public IP is sent there on first run and on *Deteksi ulang*.
- Design inspired by [Afnon](https://github.com/egyjs/afnon-android-tv-launcher).
