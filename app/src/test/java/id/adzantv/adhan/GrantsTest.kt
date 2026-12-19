package id.adzantv.adhan

import id.adzantv.adhan.Grants.AdhanPath
import org.junit.Assert.assertEquals
import org.junit.Test

class GrantsTest {
  @Test
  fun ourScreensaverShowsTheCallWhateverIsGranted() {
    assertEquals(AdhanPath.SCREENSAVER, Grants.adhanPath(screensaverRunning = true, canDrawOverlays = true))
    assertEquals(AdhanPath.SCREENSAVER, Grants.adhanPath(screensaverRunning = true, canDrawOverlays = false))
  }

  @Test
  fun overlayGrantShowsTheCard() {
    assertEquals(AdhanPath.CARD, Grants.adhanPath(screensaverRunning = false, canDrawOverlays = true))
  }

  @Test
  fun withoutOverlayGrantTheAdhanIsSoundOnly() {
    assertEquals(AdhanPath.AUDIO, Grants.adhanPath(screensaverRunning = false, canDrawOverlays = false))
  }
}
