package id.adzantv.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import id.adzantv.time.Prayer
import kotlin.concurrent.thread

/** Posts the adhan or reminder notification, then arms the next alarm of both chains. */
class AlarmReceiver : BroadcastReceiver() {
  override fun onReceive(ctx: Context, intent: Intent) {
    val prayer = intent.getStringExtra(PhoneScheduler.EXTRA_PRAYER)?.let { runCatching { Prayer.valueOf(it) }.getOrNull() }
    val prayerAt = intent.getLongExtra(PhoneScheduler.EXTRA_PRAYER_AT, 0)
    val reminder = intent.getIntExtra(PhoneScheduler.EXTRA_SLOT, PhoneScheduler.ADHAN_SLOT) == PhoneScheduler.REMINDER_SLOT
    val pending = goAsync()
    thread {
      try {
        // a reminder delivered after its prayer began would say "5 menit lagi" about the past
        if (prayer != null && !(reminder && System.currentTimeMillis() >= prayerAt)) {
          val prefs = PhonePrefs(ctx)
          Notifier.post(ctx, prayer, prayerAt, prefs.cityName, if (reminder) prefs.reminderMinutes else null)
        }
      } catch (e: Exception) {
        Log.e("AdzanPhone", "posting the alert failed", e)
      }
      // re-arm even when posting failed, or every later alert is lost until the app is opened
      try {
        PhoneScheduler.reschedule(ctx)
      } catch (e: Exception) {
        Log.e("AdzanPhone", "re-arming failed", e)
      } finally {
        pending.finish()
      }
    }
  }
}
