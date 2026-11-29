package id.adzantv.data

import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.Madhab
import com.batoulapps.adhan.data.DateComponents
import id.adzantv.time.Prayer
import id.adzantv.time.PrayerTimes
import java.time.LocalDate
import java.time.ZoneId
import java.util.Date
import com.batoulapps.adhan.PrayerTimes as AdhanTimes

/**
 * Offline Kemenag-style times: Fajr 20°, Isha 18°, Shafi'i Asr, plus ihtiyat minutes.
 * [dip] lowers sunrise/sunset and [twilight] lowers Subuh/Isya, in degrees, as Kemenag does for a city's elevation
 * (fitted per city in cities.json); 0 is the TV's flat horizon.
 * shortcut: Jakarta is used before any IP lookup has succeeded; upgrade if an offline first boot ever matters.
 */
class FallbackCalculator(
  lat: Double?,
  lon: Double?,
  dip: Double = 0.0,
  twilight: Double = 0.0,
  private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
  private val coords = Coordinates(lat ?: -6.2146, lon ?: 106.8451)

  private val params = CalculationMethod.OTHER.parameters.apply {
    fajrAngle = 20.0 + twilight
    ishaAngle = 18.0 + twilight
    madhab = Madhab.SHAFI
    adjustments.fajr = 2
    adjustments.sunrise = -2
    adjustments.dhuhr = 2
    adjustments.asr = 2
    adjustments.maghrib = 2
    adjustments.isha = 2
  }

  // adhan has no sunrise/sunset altitude setting, so a second run's Fajr/Isha angles stand in for them:
  // the same solver, rounding and ihtiyat as its own sunrise (-50') and sunset
  private val horizon = CalculationMethod.OTHER.parameters.apply {
    fajrAngle = 50.0 / 60 + dip
    ishaAngle = 50.0 / 60 + dip
    adjustments.fajr = -2
    adjustments.isha = 2
  }

  fun forDate(date: LocalDate): PrayerTimes {
    val dc = DateComponents(date.year, date.monthValue, date.dayOfMonth)
    val t = AdhanTimes(coords, dc, params)
    val h = AdhanTimes(coords, dc, horizon)
    fun local(d: Date) = d.toInstant().atZone(zone()).toLocalTime()
    return PrayerTimes(
      date,
      mapOf(
        Prayer.SUBUH to local(t.fajr),
        Prayer.TERBIT to local(h.fajr),
        Prayer.DZUHUR to local(t.dhuhr),
        Prayer.ASHAR to local(t.asr),
        Prayer.MAGHRIB to local(h.isha),
        Prayer.ISYA to local(t.isha),
      ),
      estimated = true,
    )
  }
}
