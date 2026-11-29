package id.adzantv.phone

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import id.adzantv.time.Prayer
import java.time.Instant
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Plain high-importance vibrating notifications; Huawei Health forwards them to the watch. */
object Notifier {
  private const val ADHAN_CHANNEL = "adzan"
  private const val REMINDER_CHANNEL = "pengingat"
  private val TIME = DateTimeFormatter.ofPattern("HH:mm")

  /** Title and body; [reminderMinutes] null is the adhan itself. */
  fun text(prayer: Prayer, at: LocalTime, city: String?, reminderMinutes: Int?): Pair<String, String> {
    val title = if (reminderMinutes == null) "Waktunya ${prayer.label}" else "${prayer.label} $reminderMinutes menit lagi"
    val body = listOfNotNull(at.format(TIME), city?.let(::titleCase)).joinToString(" · ")
    return title to body
  }

  /** "KAB. ACEH BARAT" to "Kab. Aceh Barat". */
  fun titleCase(s: String) = s.lowercase().split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }

  @SuppressLint("MissingPermission") // checked by areNotificationsEnabled
  fun post(ctx: Context, prayer: Prayer, prayerAt: Long, city: String?, reminderMinutes: Int?) {
    val nm = NotificationManagerCompat.from(ctx)
    if (!nm.areNotificationsEnabled()) return
    createChannels(ctx)
    val at = Instant.ofEpochMilli(prayerAt).atZone(ZoneId.systemDefault()).toLocalTime()
    val (title, body) = text(prayer, at, city, reminderMinutes)
    val open = PendingIntent.getActivity(
      ctx, 0, Intent(ctx, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )
    val adhan = reminderMinutes == null
    val n = NotificationCompat.Builder(ctx, if (adhan) ADHAN_CHANNEL else REMINDER_CHANNEL)
      .setSmallIcon(R.drawable.ic_notify)
      .setContentTitle(title)
      .setContentText(body)
      .setWhen(prayerAt)
      .setShowWhen(true)
      .setCategory(NotificationCompat.CATEGORY_REMINDER)
      .setPriority(NotificationCompat.PRIORITY_HIGH)
      .setDefaults(NotificationCompat.DEFAULT_VIBRATE)
      .setContentIntent(open)
      .setAutoCancel(true)
      .build()
    nm.notify(if (adhan) 1 else 2, n)
  }

  private fun createChannels(ctx: Context) {
    val nm = ctx.getSystemService(NotificationManager::class.java)
    listOf(ADHAN_CHANNEL to "Adzan", REMINDER_CHANNEL to "Pengingat").forEach { (id, name) ->
      nm.createNotificationChannel(
        NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
          enableVibration(true)
        },
      )
    }
  }
}
