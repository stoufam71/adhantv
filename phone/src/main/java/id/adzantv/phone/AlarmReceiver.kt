package id.adzantv.phone

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import kotlin.concurrent.thread

/** Posts the adhan or reminder notification, then arms the next alarm of both chains. */
class AlarmReceiver : BroadcastReceiver() {
  override fun onReceive(ctx: Context, intent: Intent) {
    val prayerAt = intent.getLongExtra(PhoneScheduler.EXTRA_PRAYER_AT, 0)
    val reminder = intent.getIntExtra(PhoneScheduler.EXTRA_SLOT, PhoneScheduler.ADHAN_SLOT) == PhoneScheduler.REMINDER_SLOT
    val prayer = PhoneScheduler.alertFor(intent.getStringExtra(PhoneScheduler.EXTRA_PRAYER), reminder, prayerAt, System.currentTimeMillis())
    val pending = goAsync()
    thread {
      try {
        if (prayer != null) {
          val prefs = PhonePrefs(ctx)
          Notifier.post(ctx, prayer, prayerAt, prefs.cityName, if (reminder) prefs.reminderMinutes else null)
        }
      } catch (e: Exception) {
        Log.e("AdzanPhone", "posting the alert failed", e)
      }
      // re-arm even when posting failed, or every later alert is lost until the app is opened
      try {
        // arm from the cache or calculator first: a slow fetch must not outlast the goAsync window unarmed
        PhoneScheduler.reschedule(ctx, offline = true)
        PhoneScheduler.reschedule(ctx)
      } catch (e: Exception) {
        Log.e("AdzanPhone", "re-arming failed", e)
      } finally {
        pending.finish()
      }
    }
  }
}
