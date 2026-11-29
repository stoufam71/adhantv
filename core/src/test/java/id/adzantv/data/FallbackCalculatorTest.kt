package id.adzantv.data

import id.adzantv.time.Prayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

class FallbackCalculatorTest {
  private val zone = ZoneId.of("Asia/Jakarta")
  private val official = ScheduleRepository(
    kotlin.io.path.createTempDirectory().toFile(),
    MyQuranClient { javaClass.classLoader!!.getResource("jadwal-1301-2026-10.json")!!.readText() },
  ) { error("fixture must parse") }

  private fun assertWithin2Min(date: LocalDate) {
    val kemenag = official.forDate("1301", date)
    val calc = FallbackCalculator(-6.2146, 106.8451) { zone }.forDate(date)
    assertTrue(calc.estimated)
    for (p in Prayer.entries.filter { it.obligatory }) {
      val diff = Duration.between(kemenag.times[p], calc.times[p]).abs().toMinutes()
      assertTrue("$p on $date: kemenag ${kemenag.times[p]} calc ${calc.times[p]}", diff <= 2)
    }
  }

  @Test fun jakartaOct1WithinTwoMinutes() = assertWithin2Min(LocalDate.of(2026, 10, 1))

  @Test fun jakartaOct31WithinTwoMinutes() = assertWithin2Min(LocalDate.of(2026, 10, 31))

  /** Every January day of [cityId]'s Kemenag fixture, with the row's fitted coordinates and dips from cities.json. */
  private fun assertMonthWithin2Min(cityId: String, lat: Double, lon: Double, dip: Double, twilight: Double, zone: ZoneId) {
    val kemenag = ScheduleRepository(
      kotlin.io.path.createTempDirectory().toFile(),
      MyQuranClient { javaClass.classLoader!!.getResource("jadwal-$cityId-2026-01.json")!!.readText() },
    ) { error("fixture must parse") }
    val calc = FallbackCalculator(lat, lon, dip, twilight) { zone }
    for (d in 1..31) {
      val date = LocalDate.of(2026, 1, d)
      val want = kemenag.forDate(cityId, date)
      val got = calc.forDate(date)
      for (p in Prayer.entries) {
        val diff = Duration.between(want.times[p], got.times[p]).abs().toMinutes()
        assertTrue("$cityId $p on $date: kemenag ${want.times[p]} calc ${got.times[p]}", diff <= 2)
      }
    }
  }

  @Test fun elevatedBandungWithinTwoMinutes() = assertMonthWithin2Min("1219", -6.913, 107.4886, 1.282, 0.0, zone)

  @Test fun highlandPaniaiWithinTwoMinutes() =
    assertMonthWithin2Min("3319", -3.9435, 136.254, 1.281, 1.01, ZoneId.of("Asia/Jayapura"))

  /** The TV passes no dips: its Terbit and Maghrib must stay adhan's own sunrise and Maghrib. */
  @Test fun flatHorizonKeepsAdhanSunriseAndMaghrib() {
    val params = com.batoulapps.adhan.CalculationMethod.OTHER.parameters.apply {
      fajrAngle = 20.0; ishaAngle = 18.0; adjustments.sunrise = -2; adjustments.maghrib = 2
    }
    for (d in 1..28) {
      val date = LocalDate.of(2026, 2, d)
      val ref = com.batoulapps.adhan.PrayerTimes(
        com.batoulapps.adhan.Coordinates(-6.2146, 106.8451),
        com.batoulapps.adhan.data.DateComponents(2026, 2, d),
        params,
      )
      val got = FallbackCalculator(-6.2146, 106.8451) { zone }.forDate(date)
      // adhan's dates carry the wall clock's milliseconds, so compare whole minutes
      fun hm(t: java.time.LocalTime?) = t?.truncatedTo(java.time.temporal.ChronoUnit.MINUTES)
      assertEquals(hm(ref.sunrise.toInstant().atZone(zone).toLocalTime()), hm(got.times[Prayer.TERBIT]))
      assertEquals(hm(ref.maghrib.toInstant().atZone(zone).toLocalTime()), hm(got.times[Prayer.MAGHRIB]))
    }
  }

  @Test fun noStoredCoordinatesStillGivesSixTimes() { // AE3
    val day = FallbackCalculator(null, null) { zone }.forDate(LocalDate.of(2026, 10, 1))
    assertEquals(6, day.times.size)
  }
}
