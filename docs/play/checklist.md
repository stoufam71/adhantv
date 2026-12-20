# Google Play submission checklist

Work top to bottom. Items marked **you** need your account, your TV or a decision only you can make.

## Before the first upload

- [ ] **you** Create a Play Console developer account and pay the registration fee.
- [ ] **you** Check that the application ID `id.adzantv` is free: create the app in Play Console and upload a build. The ID is permanent once published. If it is taken, change `applicationId` in `app/build.gradle.kts` before going further.
- [ ] **you** Create the upload key (command in `keystore.properties.example`), copy that file to `keystore.properties` and fill it in. Keep the `.jks` and its passwords backed up outside the repo; both are git-ignored.
- [ ] **you** Opt in to Play App Signing when Play Console offers it; Google then holds the app signing key.
- [ ] Build the bundle: `./gradlew bundleRelease`, which writes `app/build/outputs/bundle/release/adzantv-<version>-release.aab`.
- [ ] Bump `versionCode` in `app/build.gradle.kts` for every later upload.

## App content forms

- [ ] Privacy policy URL: https://adhantv-28a70.web.app/privacy (Firebase Hosting, `hosting/privacy.html` generated from `docs/play/privacy-policy.md`; redeploy with `firebase deploy --only hosting`).
- [ ] Ads: No.
- [ ] App access: no login needed.
- [ ] Content rating questionnaire (`data-safety.md`, last section).
- [ ] Target audience (`data-safety.md`).
- [ ] Data safety (`data-safety.md`).
- [ ] Exact alarm declaration (`declarations.md`).
- [ ] Foreground service declaration and video (`declarations.md`).
- [ ] News, government, health and financial declarations: No or None.

## Store listing

- [ ] Default language Indonesian, text from `listing-id.md`.
- [ ] English translation from `listing-en.md`.
- [ ] Category: Lifestyle (confirm; Tools also fits).
- [ ] Contact email.

## Graphic assets

Confirm each size in Play Console when uploading; Google changes these occasionally.

- [ ] App icon, 512 × 512 PNG. **you** Export from `docs/design/ic_launcher.vectorcraft`; no ready file exists in the repo.
- [ ] Feature graphic, 1024 × 500. **you** Make one from the banner design (`docs/design/banner.svg`).
- [ ] Android TV banner, 1280 × 720. `docs/screenshots/banner.png` is only 640 × 360, so export `docs/design/banner.svg` at 1280 × 720.
- [ ] Android TV screenshots, 1920 × 1080 (or at least 1280 × 720, 16:9). **you** Capture on the TV with `adb exec-out screencap -p > shot.png`. Several current files in `docs/screenshots/` are 960 × 540 and too small: `adhan.png`, `reminder-card.png`, `screensaver.png`. `settings.png`, `city.png`, `reminder.png` and `theme.png` are 1280 × 720, but retake them anyway: the settings screen changed in this release.
- [ ] Phone screenshots: Play may still ask for at least two. Use TV screenshots if the form accepts them.

## Android TV

- [ ] Advanced settings › Form factors › add **Android TV**, and accept the TV terms.
- [ ] Answer the TV review questions: the app runs on the remote alone, has a leanback launcher entry and a banner, and needs no touchscreen. All four are already true in the manifest.
- [ ] Expect a separate TV quality review; it can take longer than the phone review.

## Release

- [ ] Start with an internal testing track and install from Play on your own TV.
- [ ] On that Play install, check: the adhan plays as sound with no grant; it stops by opening the app (and by a play/pause key, where the remote has one; the D-pad and the Chromecast with Google TV dashboard do not stop it); after allowing *Tampil di atas aplikasi lain*, the card appears over a video; the screensaver row opens the TV's settings or explains the adb route.
- [ ] Promote to production.
