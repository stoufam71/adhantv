package id.adzantv.adhan

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings

/**
 * What this install may do. tools/install.sh grants both over adb; a Play install starts with neither, and the
 * user can grant the overlay later, so these are read live every time, never stored.
 */
object Grants {
  /** The screensaver switch writes screensaver_components; only adb can grant this. */
  fun canSetScreensaver(ctx: Context) =
    ctx.checkSelfPermission(Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED

  /** "Display over other apps": the adhan card and the reminder card need it to appear over another app. */
  fun canDrawOverlays(ctx: Context) = Settings.canDrawOverlays(ctx)

  enum class AdhanPath { SCREENSAVER, CARD, AUDIO }

  /**
   * Our running screensaver shows the call itself. Otherwise the card can only start over another app with the
   * overlay grant (or while our own settings screen is open), because a blocked background activity start is
   * dropped without an error. Without that the adhan is sound only.
   */
  fun adhanPath(screensaverRunning: Boolean, canShowCard: Boolean) = when {
    screensaverRunning -> AdhanPath.SCREENSAVER
    canShowCard -> AdhanPath.CARD
    else -> AdhanPath.AUDIO
  }
}
