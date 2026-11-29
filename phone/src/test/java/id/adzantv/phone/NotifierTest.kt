package id.adzantv.phone

import id.adzantv.time.Prayer
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalTime

class NotifierTest {
  @Test fun adhanText() {
    assertEquals(
      "Waktunya Maghrib" to "17:50 · Kota Bandung",
      Notifier.text(Prayer.MAGHRIB, LocalTime.of(17, 50), "KOTA BANDUNG", reminderMinutes = null),
    )
  }

  @Test fun reminderText() {
    assertEquals(
      "Maghrib 5 menit lagi" to "17:50 · Kota Bandung",
      Notifier.text(Prayer.MAGHRIB, LocalTime.of(17, 50), "KOTA BANDUNG", reminderMinutes = 5),
    )
  }

  @Test fun kabupatenIsTitleCased() {
    assertEquals("Kab. Aceh Barat", Notifier.titleCase("KAB. ACEH BARAT"))
  }
}
