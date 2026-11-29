package id.adzantv.phone

import id.adzantv.phone.PhoneScheduler.Alarm
import id.adzantv.time.Prayer
import id.adzantv.time.PrayerTimes
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

class PhoneSchedulerTest {
  private val zone = ZoneId.of("Asia/Jakarta")
  private val day1 = LocalDate.of(2026, 11, 14)

  private fun day(date: LocalDate) = PrayerTimes(
    date,
    mapOf(
      Prayer.SUBUH to LocalTime.of(4, 3), Prayer.TERBIT to LocalTime.of(5, 20),
      Prayer.DZUHUR to LocalTime.of(11, 38), Prayer.ASHAR to LocalTime.of(15, 0),
      Prayer.MAGHRIB to LocalTime.of(17, 50), Prayer.ISYA to LocalTime.of(19, 3),
    ),
  )

  private fun ms(h: Int, m: Int) = ZonedDateTime.of(day1, LocalTime.of(h, m), zone).toInstant().toEpochMilli()

  /** AE1: adzan off, reminder on for Maghrib at 5 minutes: only the 17:45 reminder is armed, no 17:50 adhan. */
  @Test fun adhanOffReminderMaghribArmsOnlyTheReminder() {
    val now = ZonedDateTime.of(day1, LocalTime.of(16, 0), zone)
    val plan = PhoneScheduler.plan(false, true, 5, setOf(Prayer.MAGHRIB), now) { day(day1) to day(day1.plusDays(1)) }
    assertEquals(
      mapOf(PhoneScheduler.ADHAN_SLOT to null, PhoneScheduler.REMINDER_SLOT to Alarm(Prayer.MAGHRIB, ms(17, 45), ms(17, 50))),
      plan,
    )
  }

  @Test fun adhanOnSkipsTerbit() {
    val now = ZonedDateTime.of(day1, LocalTime.of(4, 30), zone)
    val plan = PhoneScheduler.plan(true, false, 5, setOf(Prayer.MAGHRIB), now) { day(day1) to day(day1.plusDays(1)) }
    assertEquals(Alarm(Prayer.DZUHUR, ms(11, 38), ms(11, 38)), plan[PhoneScheduler.ADHAN_SLOT])
  }

  @Test fun reminderDeliveredLateIsDropped() {
    assertEquals(null, PhoneScheduler.alertFor("MAGHRIB", reminder = true, prayerAt = ms(17, 50), now = ms(17, 50)))
    assertEquals(Prayer.MAGHRIB, PhoneScheduler.alertFor("MAGHRIB", reminder = true, prayerAt = ms(17, 50), now = ms(17, 46)))
  }

  @Test fun lateAdhanStillPosts() {
    assertEquals(Prayer.MAGHRIB, PhoneScheduler.alertFor("MAGHRIB", reminder = false, prayerAt = ms(17, 50), now = ms(17, 52)))
  }

  @Test fun unknownOrMissingPrayerIsDropped() {
    assertEquals(null, PhoneScheduler.alertFor("DHUHA", reminder = false, prayerAt = 0, now = 0))
    assertEquals(null, PhoneScheduler.alertFor(null, reminder = false, prayerAt = 0, now = 0))
  }
}
