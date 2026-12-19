# Permission declarations for Play Console

## USE_EXACT_ALARM

Where: Play Console › App content › Sensitive app permissions › Exact alarm (or the prompt shown after upload).

Core functionality: **Alarm clock**. Suggested text:

> Adzan TV's core function is to sound the adhan, the Islamic call to prayer, at the exact start of each of the five daily prayers, and to show an optional reminder a set number of minutes before. Prayer times change every day, so the app schedules one exact alarm for the next prayer and re-arms it after each one. An inexact alarm can fire minutes late, which defeats the purpose of an adhan.

If Play rejects the declaration: remove `USE_EXACT_ALARM` from `app/src/main/AndroidManifest.xml` and keep `SCHEDULE_EXACT_ALARM` (maxSdk 32). `AdhanScheduler.set` already falls back to `setAndAllowWhileIdle`, which can fire a few minutes late. The sound-only adhan also depends on the exact alarm being allowed, so retest it in that case.

## Foreground service: mediaPlayback

Where: Play Console › App content › Foreground service permissions.

Type: **Media playback**. Suggested text:

> When the user has turned on the automatic adhan and the app may not show its full-screen card over other apps, the adhan audio plays through a media-playback foreground service started by the prayer-time alarm. Playback lasts only as long as the adhan recording, pauses other media through audio focus, and stops when the user opens the app or presses a play/pause media key.

Video: Play asks for a short video showing the feature. Recorded at `app/release/fgs-video.mp4` (56 s, 1920x1080) on a Chromecast with Google TV, Android 14, with *Tampil di atas aplikasi lain* denied:
1. The Adzan TV settings screen showing the overlay as not allowed.
2. The adhan alarm firing (*Tes adzan*, then Home within 5 seconds so another app is in front).
3. The adhan sound playing over the home screen.
4. Opening Adzan TV, which stops it ("Adzan dihentikan").

A video app cannot be shown in front: this device puts video on a protected layer that screen capture records as black. Nor can the dashboard: on this device the adhan's media notification shows neither in the dashboard nor under All notifications. The D-pad does not stop the sound, because the service has no window and the app in front takes the keys; only a play/pause media key reaches its media session.

Upload the video unlisted (YouTube or Drive) and paste the link.

## Notes for reviewer questions

- `WRITE_SECURE_SETTINGS`: only adb can grant this permission (`pm grant`). A Play install never has it, and the app checks for it before using it. Advanced users who install over adb use it to make Adzan TV the screensaver, which most Google TV devices otherwise do not allow. Without it, the screensaver row opens the TV's own screensaver settings.
- `SYSTEM_ALERT_WINDOW`: used only to show the adhan card and the 10-second reminder over the app being watched. The user grants it from a row in the app's settings, which opens the system page. The app works without it: the adhan plays as sound only.
- `RECEIVE_BOOT_COMPLETED`: re-arms the next prayer alarm after the TV restarts or the clock or time zone changes.
