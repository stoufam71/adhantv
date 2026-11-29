package id.adzantv.phone

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import id.adzantv.data.FallbackCalculator
import id.adzantv.data.MyQuranClient
import id.adzantv.data.ScheduleRepository
import id.adzantv.time.AlarmPlan
import id.adzantv.time.Prayer
import id.adzantv.time.PrayerTimes
import java.time.LocalDate
import java.time.ZonedDateTime

/** The TV's AdhanScheduler pattern: one alarm per chain, re-armed after each fires. May hit the network: call off the main thread. */
object PhoneScheduler {
  /** [at] is when the alarm fires; [prayerAt] is the prayer's own time (equal for an adhan). */
  data class Alarm(val prayer: Prayer, val at: Long, val prayerAt: Long)

  const val ADHAN_SLOT = 0
  const val REMINDER_SLOT = 1
  const val EXTRA_SLOT = "slot"
  const val EXTRA_PRAYER = "prayer"
  const val EXTRA_PRAYER_AT = "prayerAt"

  /** What each slot should hold; null cancels it. */
  fun plan(
    adhanOn: Boolean,
    reminderOn: Boolean,
    minutes: Int,
    prayers: Set<Prayer>,
    now: ZonedDateTime,
    days: () -> Pair<PrayerTimes, PrayerTimes>,
  ): Map<Int, Alarm?> {
    val p = AlarmPlan.of(adhanOn, reminderOn, now, minutes, prayers, days)
    return mapOf(
      ADHAN_SLOT to p.adhan?.let { Alarm(it.prayer, it.at.toInstant().toEpochMilli(), it.at.toInstant().toEpochMilli()) },
      REMINDER_SLOT to p.reminder?.let { Alarm(it.prayer, it.remindAt.toInstant().toEpochMilli(), it.prayerAt.toInstant().toEpochMilli()) },
    )
  }

  /** [offline]: month cache or calculator only, so it returns without waiting on the network. */
  fun day(ctx: Context, date: LocalDate, offline: Boolean = false): PrayerTimes {
    val prefs = PhonePrefs(ctx)
    val client = if (offline) MyQuranClient { throw java.io.IOException("offline") } else MyQuranClient()
    return ScheduleRepository(ctx.filesDir, client) { FallbackCalculator(prefs.lat, prefs.lon, prefs.dip, prefs.twilight).forDate(it) }
      .forDate(prefs.cityId, date)
  }

  /** Whether a delivered alarm should post, and for which prayer; null drops it. */
  fun alertFor(prayerName: String?, reminder: Boolean, prayerAt: Long, now: Long): Prayer? {
    val prayer = prayerName?.let { runCatching { Prayer.valueOf(it) }.getOrNull() } ?: return null
    // a reminder delivered after its prayer began would say "5 menit lagi" about the past
    return if (reminder && now >= prayerAt) null else prayer
  }

  @Synchronized // settings taps each start a reschedule; the last one in must win
  fun reschedule(ctx: Context, offline: Boolean = false) {
    val prefs = PhonePrefs(ctx)
    val now = ZonedDateTime.now()
    // no city yet: nothing to alert for
    val adhanOn = prefs.cityId != null && prefs.adhanOn
    val reminderOn = prefs.cityId != null && prefs.reminderOn
    plan(adhanOn, reminderOn, prefs.reminderMinutes, prefs.reminderPrayers, now) {
      day(ctx, now.toLocalDate(), offline) to day(ctx, now.toLocalDate().plusDays(1), offline)
    }.forEach { (slot, alarm) -> if (alarm == null) cancel(ctx, slot) else set(ctx, slot, alarm) }
  }

  fun canExact(ctx: Context) = Build.VERSION.SDK_INT < 31 || ctx.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

  private fun set(ctx: Context, slot: Int, a: Alarm) {
    val am = ctx.getSystemService(AlarmManager::class.java)
    val intent = Intent(ctx, AlarmReceiver::class.java)
      .putExtra(EXTRA_SLOT, slot)
      .putExtra(EXTRA_PRAYER, a.prayer.name)
      .putExtra(EXTRA_PRAYER_AT, a.prayerAt)
    val pi = pending(ctx, slot, intent, PendingIntent.FLAG_UPDATE_CURRENT)!! // never null without FLAG_NO_CREATE
    if (canExact(ctx)) am.setAlarmClock(AlarmManager.AlarmClockInfo(a.at, null), pi) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, a.at, pi)
  }

  private fun cancel(ctx: Context, slot: Int) {
    pending(ctx, slot, Intent(ctx, AlarmReceiver::class.java), PendingIntent.FLAG_NO_CREATE)
      ?.let { ctx.getSystemService(AlarmManager::class.java).cancel(it); it.cancel() }
  }

  // one request code per slot, so a new alarm always replaces the previous one; extras do not affect matching
  private fun pending(ctx: Context, slot: Int, intent: Intent, flags: Int): PendingIntent? =
    PendingIntent.getBroadcast(ctx, slot, intent, flags or PendingIntent.FLAG_IMMUTABLE)
}
