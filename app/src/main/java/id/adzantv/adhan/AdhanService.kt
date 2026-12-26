package id.adzantv.adhan

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import androidx.core.app.ServiceCompat
import id.adzantv.R
import id.adzantv.settings.SettingsActivity
import id.adzantv.time.Prayer

/**
 * The adhan as sound only, when no card can appear over another app (no "display over other apps" grant, as on a
 * Play install). Opening the app stops it. The media session also lets a play/pause key stop it, where the remote
 * has one; the D-pad goes to the app in front, and the Chromecast with Google TV dashboard shows no control for it.
 * Choosing the system media control, or the notification, opens the app, which stops the adhan (TV-PA).
 */
class AdhanService : Service() {
  private var player: AdhanPlayer? = null
  private var session: MediaSession? = null

  override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
    if (player != null) return START_NOT_STICKY // already calling; a second alarm in the same minute adds nothing
    val title = intent?.getStringExtra(AdhanScheduler.EXTRA_PRAYER)
      ?.let { runCatching { Prayer.valueOf(it).label }.getOrNull() }
      ?.let { "Adzan $it" } ?: "Adzan"
    val s = MediaSession(this, "AdzanTV").apply {
      setSessionActivity(openApp())
      setCallback(
        object : MediaSession.Callback() {
          override fun onPause() = stopSelf()
          override fun onStop() = stopSelf()
          override fun onPlay() = stopSelf() // a single play/pause key sends play or pause depending on the TV
        },
      )
      setMetadata(MediaMetadata.Builder().putString(MediaMetadata.METADATA_KEY_TITLE, title).build())
      setPlaybackState(
        PlaybackState.Builder()
          .setActions(PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_PLAY_PAUSE or PlaybackState.ACTION_STOP)
          .setState(PlaybackState.STATE_PLAYING, 0, 1f)
          .build(),
      )
      isActive = true
    }
    session = s
    ServiceCompat.startForeground(this, NOTIFICATION, notification(title, s), ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
    running = true
    player = AdhanPlayer(this) { stopSelf() }.also { it.start() }
    return START_NOT_STICKY
  }

  private fun notification(title: String, s: MediaSession): Notification {
    val nm = getSystemService(NotificationManager::class.java)
    nm.createNotificationChannel(NotificationChannel(CHANNEL, "Adzan", NotificationManager.IMPORTANCE_LOW))
    return Notification.Builder(this, CHANNEL)
      .setSmallIcon(R.drawable.ic_launcher_monochrome)
      .setContentTitle(title)
      .setContentText("Buka Adzan TV untuk menghentikan")
      .setStyle(Notification.MediaStyle().setMediaSession(s.sessionToken))
      .setContentIntent(openApp())
      .setOngoing(true)
      .build()
  }

  /** Settings stops the sound-only adhan in onResume, so opening it is the stop screen the system controls lead to. */
  private fun openApp(): PendingIntent = PendingIntent.getActivity(
    this,
    0,
    Intent(this, SettingsActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
  )

  override fun onDestroy() {
    player?.stop()
    player = null
    session?.release()
    session = null
    running = false
    super.onDestroy()
  }

  override fun onBind(intent: Intent?) = null

  companion object {
    private const val CHANNEL = "adhan"
    private const val NOTIFICATION = 1

    /** True while the sound-only adhan plays. */
    @Volatile var running = false
      private set

    /** From the alarm only: the alarm-clock alarm is what lets a foreground service start from the background. */
    fun start(ctx: Context, prayer: String) {
      ctx.startForegroundService(Intent(ctx, AdhanService::class.java).putExtra(AdhanScheduler.EXTRA_PRAYER, prayer))
    }

    fun stop(ctx: Context) {
      ctx.stopService(Intent(ctx, AdhanService::class.java))
    }
  }
}
