---
title: Adzan for Huawei Watch - Plan
type: feat
date: 2026-11-29
topic: huawei-watch
artifact_contract: ce-unified-plan/v1
product_contract_source: ce-brainstorm
execution: code
---

# Adzan for Huawei Watch - Plan

## Goal Capsule

- **Objective:** A Huawei Watch GT or Watch Fit owner sees today's prayer times on the wrist and feels a vibration at each prayer and before the prayers they choose.
- **Product authority:** This Product Contract. The Adzan TV app is the behavioural reference; the watch and phone apps keep its rules unless a requirement here says otherwise.
- **Open blockers:** None for the simulator build. The watch app is checked in the DevEco liteWearable simulator. Installing on the Watch Fit 5 is unverified and may block the objective on that device (Q7, Q8).

---

## Product Contract

### Summary

Two independent apps. A HarmonyOS watch app for Huawei Watch GT and Watch Fit calculates and shows the clock, dates, today's times and a countdown, with its own settings. A phone app for Android and iPhone fetches the Kemenag schedule and posts ordinary notifications at each prayer and before it; Huawei Health forwards them to the watch, which vibrates. The screens are designed in `docs/design/screens.figcraft`.

### Problem Frame

Adzan TV only helps when the user is near the TV. On GT and Watch Fit a third-party watch app runs only while open and has no link to the phone app. Huawei's Wear Engine, the only phone-to-watch channel, does not support iOS and only works while the phone app is in the foreground, so it cannot deliver an alert at prayer time.

### Key Decisions

- **Two independent apps, no Wear Engine.** (session-settled: user-directed — chosen over an Android-only Wear Engine companion, a watch-only app, and pausing: Wear Engine has no iOS support and needs the phone app in the foreground.) Governs R6, R7, R10, R12.
- **Alerts are phone notifications forwarded by Huawei Health.** The watch vibrates and shows the notification; it does not show the designed alert and reminder cards. (session-settled: user-directed — accepted with the redesign above, replacing vibrate + full-screen card.) Governs R6, R7.
- **Every setting shown in both apps; the watch's alert rows point to the phone.** (session-settled: user-directed — chosen over splitting settings by job and a read-only watch.) Governs R8, R9, R11.
- **City on the watch from the province list, then kabupaten/kota.** No keyboard and no phone link on the watch, so *Deteksi ulang* is phone-only. Governs R8, R11.
- **Rosette tile, not the mihrab arch.** (session-settled: user-directed — chosen over the mihrab-arch design after both were drawn in FigCraft.) Governs R5.
- **Watch app is a lite wearable app (JS/HML/CSS), built in DevEco Studio 6.1.1 with the Lite Empty Ability template.** GT 6 is reported to run lite JS and to reject ArkTS packages; full ArkTS is reported only on the Watch 4/5/Ultimate class. The user's Watch Fit 5 reports HarmonyOS 6.1.0 with API 6.1.1(24), but GT 6 reports the same 6.1 firmware line while running lite JS, so the version number does not imply ArkTS. Governs R1.
- **Watch app verified in the DevEco lite wearable simulator only, for now.** (session-settled: user-directed — chosen over borrowing an Android phone, trying the unofficial iPhone sideload tool, and dropping the watch app.) The user's Fit 5 is paired with an iPhone; Huawei's install route (DevEco Assistant) is Android-only, and the unofficial iPhone tool fails on Fit 4 with firmware 6.1. Real-device install stays open as Q7 and Q8.
- **Phone app on Android and iPhone.** (session-settled: user-directed — chosen over Android only.) Governs R12.

### Actors

- A1. Watch owner: opens the watch app, reads times, changes settings, sets up the phone app once.
- A2. Watch app on the GT 6/7 or Watch Fit 5 (lite wearables).
- A3. Phone app on Android or iPhone.
- A4. Huawei Health on the phone, which forwards the phone app's notifications to the watch.

### Requirements

**Watch app: screens and shapes**

- R1. Every watch screen has a round 466×466 layout for GT and a rectangular layout for Watch Fit, with no text cut off by the round edge.
- R2. Home shows the clock, the Gregorian and Hijri dates, the next prayer name and time, and a countdown to it.
- R3. A times screen lists Subuh, Terbit, Dzuhur, Ashar, Maghrib and Isya, with the next prayer highlighted.
- R4. The watch calculates the times itself with the TV's Kemenag parameters for the chosen city and marks them *perkiraan*, as the TV does for calculated times.
- R5. The look reuses the TV themes (Kiswah, Hijau Nabawi, Teal Iznik, Lapis Malam) on a true-black base for OLED, with the TV screensaver's rosette tile as the backdrop, faded behind the centred text, and an 8-point khatam star as the small ornament.

**Alerts (phone app)**

- R6. At each of the five prayers, when *Adzan otomatis* is on, the phone app posts a notification with the prayer name, time and city; Huawei Health forwards it so the watch vibrates. No sound on the watch.
- R7. Before the prayers the user chose, the phone app posts a reminder notification the set number of minutes (1–10, default 5) before the prayer, independent of R6.

**Settings**

- R8. The watch's Setelan shows *Adzan otomatis*, *Pengingat*, *Tema warna* and *Kota*. Tema warna and Kota are set on the watch and drive what the watch shows; the city is picked from a province list, then a kabupaten/kota list.
- R9. On the watch, the *Adzan otomatis* and *Pengingat* rows say *atur di ponsel* (set on the phone) and do not change anything.
- R10. The phone app fetches the Kemenag schedule from myQuran per month for its city and keeps a cache for offline use, falling back to on-device calculation like the TV.
- R11. The phone app has the same settings as the TV: *Adzan otomatis*, the reminder (on/off, prayers, minutes), the theme colour, and the city by search or *Deteksi ulang* from the phone's location.

**Platforms**

- R12. The phone app runs on Android and iPhone and delivers R6 and R7 in the background, with no need to keep it open.

### Key Flows

- F1. Prayer alert
  - **Trigger:** The prayer time arrives.
  - **Actors:** A3, A4, A1
  - **Steps:** The phone app's scheduled notification fires; Huawei Health forwards it; the watch vibrates and shows it; A1 dismisses it on the watch or the phone.
  - **Covered by:** R6, R7, R12
- F2. First setup
  - **Trigger:** A1 installs both apps.
  - **Actors:** A1, A2, A3, A4
  - **Steps:** A1 opens the phone app, grants notification (and optionally location) permission, and picks the city; A1 enables the phone app in Huawei Health's notification list; on the watch A1 picks the same city in Setelan › Kota.
  - **Covered by:** R8, R10, R11

### Acceptance Examples

- AE1. **Covers R6, R7.** Given *Adzan otomatis* is off and the reminder is on for Maghrib at 5 minutes, when it is 17:45 the phone posts the Maghrib reminder and the watch vibrates; at 17:50 nothing is posted.
- AE2. **Covers R9.** Given the watch's Setelan, when A1 taps *Adzan otomatis*, nothing toggles and the row still reads *atur di ponsel*.
- AE3. **Covers R1.** Given the GT round screen, the six-row times list scrolls and no row is clipped at the top or bottom curve.
- AE4. **Covers R4, R10.** Given the same city in both apps, the watch's calculated time and the phone's myQuran time for each prayer differ by no more than 2 minutes.

### Scope Boundaries

- Deferred for later: watch faces and complications, adhan audio, Huawei Watch 4/5 (ArkTS smart wearable), qibla, any phone-to-watch sync.
- Dropped by the redesign: the watch's full-screen alert and reminder cards, and *Deteksi ulang* on the watch.
- The TV app does not change.

### Dependencies / Assumptions

- Huawei Health forwards notifications from third-party apps to GT and Watch Fit on both Android and iPhone once the user enables the app in Health's notification settings.
- The user has Huawei Health installed and the watch paired.
- Whether iPhone owners can install the published watch app through Huawei Health on iPhone is unverified.

### Outstanding Questions

- Q2. **Answered for the simulator Fit profile (KTD11).** Exact resolution for each Fit model (Fit 2/3/4 differ) stays open.
- Q4. **Deferred to Planning.** DevEco Studio 6.1.1 (6.1.1.280, HarmonyOS SDK 6.1.1(24)) is the toolchain, installed 2026-11-30; it offers the Lite Empty Ability template and a liteWearable previewer. Command Line Tools 6.0.1 (`hvigorw`, `ohpm`) are in `~/Library/Huawei/command-line-tools` for terminal builds. The watch app is checked in the DevEco liteWearable simulator; the user has a Watch Fit 5 paired with an iPhone and no GT. Phone-app testing needs an Android phone and an iPhone.
- Q6. **Deferred to Planning.** How the city list with coordinates ships on the watch within the watch app's package size limit.
- Q7. **Deferred to Planning.** Confirm on the Watch Fit 5 that a Lite Empty Ability build installs and runs; if it rejects lite JS and accepts ArkTS, Fit 5 needs a separate ArkTS build. GT 7 is reported on HarmonyOS 7.0, API 26; no GT is available for testing.
- Q8. **Deferred to Planning.** HarmonyOS 6.1 firmware is reported to add a server-side signature check for watch faces and possibly apps; confirm a debug-signed app can be installed on the Fit 5.

### Sources / Research

- Wear Engine application form in the Huawei Developer console (seen 2026-11-29): "The wearable capability does not support iOS devices" and "capabilities require that your mobile app be running in the foreground".
- AppGallery Connect project "Adzan": Android app `id.adzantv.phone` (APP ID 120042629) and iOS app `id.adzantv.phone` (APP ID 101653523127413049), created 2026-11-29. The watch app package name is `id.adzantv.watch`.
- Watch Fit 5 About screen (reported by the user, 2026-11-30): HarmonyOS 6.1.0, API 6.1.1(24).
- GT 6 runs lite JS and rejects ArkTS packages: https://github.com/gentslava/Home-Assistant-HarmonyOS-Next
- GT 7 on HarmonyOS 7.0, API 26 (user report): https://github.com/burak4arslan/huawei-watch-sideload-ios/issues/10
- GT 6 firmware 6.1 signing change (user report): https://codeberg.org/Freeyourgadget/Gadgetbridge/issues/6199
- `README.md` for TV behaviour these apps mirror; `app/src/main/java/id/adzantv/data/` for the schedule, city and offline-calculation logic.
- `docs/design/screens.figcraft`, page "Huawei Watch": the chosen tile design is the lower two rows (GT at y 1300, Watch Fit at y 1900): Beranda, Jadwal, Setelan and Kota. The upper two rows are the rejected mihrab version, drawn before the redesign. `docs/design/watch.py` generates the screens (`docs/design/watch/tile-*.svg` is the chosen design).

---

## Planning Contract

The Product Contract above is unchanged by planning. It came from `ce-brainstorm` and the session-settled decisions; this section adds the HOW.

### Key Technical Decisions

- **KTD1. The watch has its own small ES5 prayer calculator.** Lite wearables run JerryScript (ES5.1) with no npm packages, so `watch/.../common/prayer.js` ports the batoulapps/adhan algorithm (sun position, hour angle, Shafi'i shadow ratio). It uses `FallbackCalculator`'s Kemenag parameters: Fajr 20°, Isha 18°, Shafi'i Asr, and minute adjustments Subuh +2, Terbit −2, Dzuhur +2, Ashar +2, Maghrib +2, Isya +2. Node tests compare it with the `adhan` npm package (devDependency of `tools/`, never shipped). Governs R4 and AE4.
- **KTD2. The city list with coordinates is generated at build time.** myQuran gives no coordinates. `tools/cities.mjs` fetches every city from `/sholat/kota/semua`, and for each city fetches two months of `/sholat/jadwal/{id}/{yyyy}/{mm}`. It reads the province from `daerah`, maps the province to its UTC offset (WIB +7, WITA +8, WIT +9), and fits lat/lon by least-squares on the six daily times with the KTD1 calculator at that offset, then writes `cities.json` as `[id, name, province, lat, lon]` rows. The watch, Android and iOS apps all ship the same file. It answers Q6: about 517 rows, about 25 KB. The RMS error per city is printed. The run fails when any city has a per-prayer difference of more than 2 minutes on any fitted day, or a fitted point outside Indonesia's bounds. This is the same tolerance as AE4. Phone *Deteksi ulang* (R11) picks the nearest city in this file.
- **KTD3. The watch shows times in the device's local time zone.** WIB, WITA and WIT come from the phone's clock.
- **KTD4. The watch's Hijri date is tabular (civil) arithmetic**, which matches the TV's ICU `islamic-civil`.
- **KTD5. Watch settings use `@system.storage`** under the keys `cityId` and `palette`. The default is Kota Bandung and Kiswah until a city is chosen.
- **KTD6. `:core` Android library.** `data/` (minus Android UI) and `time/` move from `:app` into a new `:core` module so the TV app and the new `:phone` app share `ScheduleRepository`, `MyQuranClient`, `FallbackCalculator`, `CityMatcher`, `AlarmPlan`, `ReminderClock` and `PrayerTimes`. Packages stay `id.adzantv.data` and `id.adzantv.time`, so TV code compiles unchanged. TV unit tests for moved classes move with them. TV behaviour does not change.
- **KTD7. Android phone alerts use the TV's alarm chain.** `:phone` reuses `AlarmPlan` and the `AdhanScheduler` pattern: one exact alarm for the next adhan and one for the next reminder, re-armed after each one fires and on boot, time change and settings change. The receiver posts a high-importance notification with vibration on its own channel. No full-screen activity and no audio.
- **KTD8. iOS app is SwiftUI in `ios/`, generated with XcodeGen.** `brew install xcodegen` (no sudo); `ios/project.yml` is the source and the generated `.xcodeproj` is committed so Xcode opens it without the tool. The fallback uses adhan-swift through SPM with the same parameters. Location uses CoreLocation for *Deteksi ulang*.
- **KTD9. iOS schedules local notifications as a rolling window.** iOS allows 64 pending notifications. The app schedules the next days' adhan and reminder notifications up to 63, plus one last notification that asks the user to open the app. It reschedules on launch, on foreground, on settings change and in a `BGAppRefreshTask`. This meets R12 without a server.
- **KTD10. Palettes are copied per platform** from TV `ui/Theme.kt` (Kiswah, Hijau Nabawi, Teal Iznik, Lapis Malam). Four small tables are not worth a shared format.
- **KTD11. One watch layout, two shapes.** The watch app uses a 466×466 base and checks the device shape at start (`@system.device` `screenShape`). A round screen gets the inset rows from `docs/design/watch.py` (row width 320); a rectangular screen gets width 360. This answers Q2 for now: the simulator's Fit profile is the target and other Fit resolutions scale by percentage widths.
- **KTD12. Next prayer skips Terbit,** as the TV's `PrayerClock` does (obligatory prayers only). Terbit is listed in Jadwal but is never highlighted or counted down to.
- **KTD13. Phone UI is minimal and matches the TV's settings.** Android uses Compose with Material 3. Screens: Beranda (today's times, next prayer, countdown) and Setelan (Adzan otomatis, Pengingat with prayers and minutes, Tema warna, Kota with search and *Deteksi ulang*). iOS mirrors it with SwiftUI. No phone design was drawn, so the phone apps follow the TV settings' order and wording. Required states on both platforms:
  - No city yet: Beranda asks the user to pick a city and opens Kota.
  - Notification permission denied: a banner on Beranda says alerts are off, with a button that opens system settings.
  - Android exact alarm not allowed: a note that alerts may come late.
  - Location refused on *Deteksi ulang*: a message, then city search.
  - myQuran fetch failed with no cache: show calculated times marked *perkiraan*.
  - The last iOS notification in the window reads "Buka Adzan untuk memperbarui jadwal". Tapping it opens the app, which reschedules.

### High-Level Technical Design

```
                  build time
 myQuran API ──► tools/cities.mjs ──► cities.json ─┬─► watch (bundled)
                     (uses prayer.js)               ├─► :phone assets
                                                    └─► ios bundle
 run time
 Watch app: storage(cityId, palette) → prayer.js(lat, lon, date) → Beranda / Jadwal / Setelan / Kota
 Phone app: myQuran month (cache) ─fallback─► calculator → AlarmPlan → notification → Huawei Health → watch vibrates
```

### Assumptions

- Inferred: a least-squares fit on two months of six daily times places each city within a few kilometres, which keeps watch and phone within 2 minutes (AE4). The generator checks this and fails on larger errors.
- Inferred: the DevEco liteWearable previewer reports `screenShape` for both profiles; if not, the app uses the width/height ratio.
- Inferred: lite wearable projects build from the terminal with Command Line Tools 6.0.1 `hvigorw assembleHap` when `DEVECO_SDK_HOME` points at the DevEco 6.1.1 SDK. If they do not, the build runs from DevEco Studio and the plan records it.
- Inferred: no iPhone or Android phone is used for tests in this run; phone apps are checked with unit tests, a debug build and the Android emulator or iOS simulator only.

### Sequencing

U2 → U3 (the generator uses the calculator) → U1/U4 (watch app). U5 → U6 (Android phone needs `:core`). U3 → U6, U7 (both ship `cities.json`). U8 last.

---

## Implementation Units

### U1. Watch project scaffold
- **Goal:** A lite wearable project that builds and opens in the liteWearable previewer.
- **Requirements:** R1.
- **Files:** `watch/` (Lite Empty Ability layout: `AppScope/`, `entry/src/main/js/MainAbility/{app.js,pages/,common/}`, `entry/src/main/config.json`, `build-profile.json5`, `hvigorfile.ts`, `oh-package.json5`), `.gitignore` entries for `watch/build`, `watch/.hvigor`, `watch/oh_modules`, and the root `.hvigor/`.
- **Approach:** Bundle name `id.adzantv.watch`; device types `liteWearable`. Pages: `index` (Beranda/Jadwal/Setelan as a vertical swiper, matching the design's pager dots), `province`, `city`, `theme`.
- **Test scenarios:** the build produces a `.hap` or the previewer loads the project without errors.
- **Verification:** `DEVECO_SDK_HOME=/Applications/DevEco-Studio.app/Contents/sdk hvigorw assembleHap` in `watch/` succeeds (the Command Line Tools bundle only SDK API 21). Use a DevEco build as the recorded fallback if it fails. Load the city data on the previewer's Fit profile here, and record any heap or import error. If it fails, ship the watch copy as a JS module split by province.

### U2. ES5 calculator and Hijri
- **Goal:** Watch-side times and Hijri date matching the TV fallback.
- **Requirements:** R2, R4, AE4.
- **Files:** `watch/entry/src/main/js/MainAbility/common/prayer.js`, `watch/.../common/hijri.js`, `tools/package.json` (devDependency `adhan`), `tools/test/prayer.test.mjs`, `tools/test/hijri.test.mjs`.
- **Approach:** Plain ES5 functions with a CommonJS-or-global export shim, so Node tests can load the same file. `prayer.times(lat, lon, y, m, d, tzOffsetMin)` returns minutes since midnight for the six times.
- **Test scenarios:** Bandung, Jakarta, Jayapura and Banda Aceh on four dates across the year match the `adhan` package with the same parameters to the minute. Hijri for 2026-11-14 is "3 Jumadil Akhir 1448" (ICU `islamic-civil`), and a month boundary and a year boundary are checked against ICU civil dates computed in the test.
- **Verification:** `node --test tools/test`.

### U3. City dataset generator
- **Goal:** `cities.json` with province and coordinates.
- **Requirements:** R8, R11, Q6.
- **Files:** `tools/cities.mjs`, `tools/test/fit.test.mjs`, generated `watch/.../common/cities.json`, `phone/src/main/assets/cities.json`, `ios/AdzanPhone/cities.json` (copies of one output).
- **Approach:** Rate-limited fetches (about 4 per second) with a local cache in `tools/.cache/` (gitignored), Gauss-Newton fit over lat/lon starting from Indonesia's centre with a coarse grid start, and an RMS error report.
- **Test scenarios:** the fitter recovers known coordinates from synthetic times generated by `prayer.js` within 0.05°. On real data, no city has a per-prayer difference over 2 minutes.
- **Verification:** `node --test tools/test`; `node tools/cities.mjs` prints RMS per city and fails on a per-prayer difference over 2 minutes.

### U4. Watch screens
- **Goal:** Beranda, Jadwal, Setelan, Kota (province then city) and Tema per the FigCraft tile design.
- **Requirements:** R1, R2, R3, R5, R8, R9, AE2, AE3.
- **Files:** `watch/.../pages/index/index.{hml,css,js}`, `pages/province/*`, `pages/city/*`, `pages/theme/*`, `common/palettes.js`, `common/images/tile-*.png` (rosette backdrop exported per palette from `docs/design/watch.py`), `docs/design/watch.py` (export the backdrop PNG).
- **Approach:** Beranda and Jadwal show the city name. A 1-second timer updates the clock and countdown only while the page is visible. The next prayer rolls to tomorrow's Subuh after Isya. *Adzan otomatis* and *Pengingat* rows are plain text with "Atur di ponsel" and no `onclick`. The Kota list is a `list` element grouped by province. Lite JS has no SVG, so the tile is a PNG background.
- **Test scenarios:** pure helpers (next prayer, countdown text, Indonesian date text) have Node tests; layout is checked in the previewer for the GT and Fit profiles against the FigCraft frames.
- **Verification:** `node --test tools/test`; previewer screenshots match the design; AE2 and AE3 checked by hand in the previewer.

### U5. `:core` module extraction
- **Goal:** Shared schedule logic for TV and phone.
- **Requirements:** R10 (enabler). The TV app does not change.
- **Files:** `settings.gradle.kts`, `core/build.gradle.kts`, `core/src/main/java/id/adzantv/{data,time}/...` (moved with `git mv`), moved tests under `core/src/test/...`, `app/build.gradle.kts` (adds `implementation(project(":core"))`), `gradle/libs.versions.toml` if a library alias is needed.
- **Approach:** Move only classes the phone needs and that have no TV UI dependency. `Prefs` stays per app because keys and defaults differ.
- **Test scenarios:** every existing unit test still passes in its new module.
- **Verification:** `./gradlew :core:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebug`.

### U6. Android phone app
- **Goal:** Background notifications at prayer and reminder times, with TV-equivalent settings.
- **Requirements:** R6, R7, R10, R11, R12, AE1.
- **Files:** `phone/build.gradle.kts`, `phone/src/main/AndroidManifest.xml`, `phone/src/main/java/id/adzantv/phone/{MainActivity,PhonePrefs,Notifier,PhoneScheduler,AlarmReceiver,BootReceiver,CityList,ui/*}.kt`, `phone/src/main/assets/cities.json`, `phone/src/test/...`.
- **Approach:** Application id `id.adzantv.phone`, minSdk 26. Permissions: `POST_NOTIFICATIONS`, `SCHEDULE_EXACT_ALARM` with `maxSdkVersion` 32 plus `USE_EXACT_ALARM` (the TV manifest's pair; inexact fallback only when `canScheduleExactAlarms()` is false), `RECEIVE_BOOT_COMPLETED`, `INTERNET`, `ACCESS_COARSE_LOCATION`. Notifications: "Waktunya Maghrib — 17:50 · Kota Bandung" and "Maghrib 5 menit lagi — 17:50".
- **Test scenarios:** AE1 as a unit test on the scheduler's next-alarm choice (adzan off, reminder Maghrib at 5 min ⇒ 17:45 reminder armed, no 17:50 adzan). Nearest-city lookup returns Kota Bandung for (-6.91, 107.61). Notification text for each prayer.
- **Verification:** `./gradlew :phone:testDebugUnitTest :phone:assembleDebug`.

### U7. iOS phone app
- **Goal:** Same behaviour on iPhone.
- **Requirements:** R6, R7, R10, R11, R12, AE1.
- **Files:** `ios/project.yml`, `ios/AdzanPhone.xcodeproj` (generated), `ios/AdzanPhone/{AdzanPhoneApp,HomeView,SettingsView,CityPicker,Prefs,Schedule,MyQuran,Notifications,Palette}.swift`, `ios/AdzanPhone/cities.json`, `ios/AdzanPhoneTests/*.swift`.
- **Approach:** Bundle id `id.adzantv.phone`, iOS 17+, SPM package `adhan-swift`. `Notifications.plan(...)` is a pure function that builds the ≤64 requests, which makes KTD9 testable.
- **Test scenarios:** AE1 on `plan(...)`; the window never exceeds 64 and ends with the "open the app" notification; the nearest city; myQuran JSON decoding from a fixture.
- **Verification:** `xcodebuild test -project ios/AdzanPhone.xcodeproj -scheme AdzanPhone -destination 'platform=iOS Simulator,name=<available iPhone>'`.

### U8. Docs
- **Goal:** Users and developers know how to build, install and set up.
- **Requirements:** F2.
- **Files:** `README.md` (a short "Huawei Watch & phone" section), `watch/README.md`, `tools/README.md`.
- **Approach:** Include the Huawei Health notification-forwarding step from F2 and the open install questions Q7 and Q8.
- **Verification:** links and commands in the docs match the repo.

---

## Verification Contract

| Gate | Command / check | Covers |
|---|---|---|
| JS unit tests | `node --test tools/test` | U2, U3, U4 helpers, AE4 (calculator vs reference) |
| City data | `node tools/cities.mjs`: per-prayer difference ≤ 2 min for every city | Q6, AE4 |
| Android | `./gradlew :core:testDebugUnitTest :app:testDebugUnitTest :phone:testDebugUnitTest :app:assembleDebug :phone:assembleDebug` | U5, U6, AE1, TV unchanged |
| Watch build | `DEVECO_SDK_HOME=/Applications/DevEco-Studio.app/Contents/sdk hvigorw assembleHap` in `watch/` (or a DevEco build, recorded) | U1 |
| Watch look | DevEco liteWearable previewer, GT and Fit profiles, compared with FigCraft tile frames | U4, R1, R5, AE2, AE3 |
| iOS | `xcodebuild test` on an iOS simulator | U7, AE1 |

Not verified in this run: real-watch install (Q7, Q8), Huawei Health forwarding on real phones, background delivery on real devices (including OEM battery managers), and whether iOS alerts stop after the rolling window (about 6 days) when the background refresh does not run and the app is not opened.

## Definition of Done

- All gates in the Verification Contract pass, or a gate that needs the user's GUI (watch previewer) is recorded with what was checked.
- TV app builds and its tests pass with no behaviour change.
- `cities.json` is generated, committed and identical across the three apps.
- Open items Q7 and Q8 stay listed in the plan and README.
