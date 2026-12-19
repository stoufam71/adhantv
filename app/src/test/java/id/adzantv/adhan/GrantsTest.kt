package id.adzantv.adhan

import id.adzantv.adhan.Grants.AdhanPath
import org.junit.Assert.assertEquals
import org.junit.Test

class GrantsTest {
  @Test
  fun ourScreensaverShowsTheCallWhateverIsGranted() {
    assertEquals(AdhanPath.SCREENSAVER, Grants.adhanPath(screensaverRunning = true, canShowCard = true))
    assertEquals(AdhanPath.SCREENSAVER, Grants.adhanPath(screensaverRunning = true, canShowCard = false))
  }

  @Test
  fun cardWhenItCanShow() {
    assertEquals(AdhanPath.CARD, Grants.adhanPath(screensaverRunning = false, canShowCard = true))
  }

  @Test
  fun soundOnlyWhenNoCardCanShow() {
    assertEquals(AdhanPath.AUDIO, Grants.adhanPath(screensaverRunning = false, canShowCard = false))
  }
}
