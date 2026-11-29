package id.adzantv.phone

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationManagerCompat
import androidx.core.location.LocationManagerCompat
import id.adzantv.phone.ui.Palette
import id.adzantv.phone.ui.PhoneActions
import id.adzantv.phone.ui.PhoneApp
import id.adzantv.phone.ui.PhoneState
import id.adzantv.phone.ui.Screen
import id.adzantv.phone.ui.paletteOf
import id.adzantv.phone.ui.scheme
import id.adzantv.time.Prayer
import id.adzantv.time.PrayerTimes
import id.adzantv.time.ReminderClock
import java.time.LocalDate
import kotlin.concurrent.thread

class MainActivity : ComponentActivity() {
  private val prefs by lazy { PhonePrefs(this) }
  private val screen = mutableStateOf(Screen.BERANDA)
  private val cities = mutableStateOf<List<CityRow>>(emptyList())
  private val cityId = mutableStateOf<String?>(null)
  private val cityName = mutableStateOf<String?>(null)
  private val days = mutableStateOf<Pair<PrayerTimes, PrayerTimes>?>(null)
  private val message = mutableStateOf<String?>(null)
  private val busy = mutableStateOf(false)
  private val focusSearch = mutableStateOf(0) // bumped to focus the city search again
  private val notificationsOn = mutableStateOf(true)
  private val exactOk = mutableStateOf(true)
  private val palette = mutableStateOf(paletteOf(null))
  private val adhanOn = mutableStateOf(true)
  private val reminderOn = mutableStateOf(true)
  private val reminderMinutes = mutableStateOf(5)
  private val reminderPrayers = mutableStateOf(ReminderClock.ALL)

  private val askNotifications = registerForActivityResult(RequestPermission()) { checkPermissions() }
  private val askLocation = registerForActivityResult(RequestPermission()) { granted ->
    if (granted) locate() else failDetect("Izin lokasi ditolak. Pilih kota dari daftar")
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    cityId.value = prefs.cityId
    cityName.value = prefs.cityName
    palette.value = paletteOf(prefs.palette)
    adhanOn.value = prefs.adhanOn
    reminderOn.value = prefs.reminderOn
    reminderMinutes.value = prefs.reminderMinutes
    reminderPrayers.value = prefs.reminderPrayers
    val actions = PhoneActions(
      open = { message.value = null; screen.value = it },
      openNotificationSettings = {
        startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName))
      },
      refresh = { work { refresh() } },
      redetect = ::detect,
      pickCity = { pick(it); screen.value = Screen.BERANDA },
      pickPalette = ::choosePalette,
      toggleAdhan = ::toggleAdhan,
      toggleReminder = ::toggleReminder,
      setReminderMinutes = ::setReminderMinutes,
      toggleReminderPrayer = ::toggleReminderPrayer,
    )
    setContent {
      MaterialTheme(colorScheme = palette.value.scheme()) {
        Scaffold(containerColor = palette.value.ground) { inner ->
          Box(Modifier.fillMaxSize().padding(inner)) {
            PhoneApp(
              PhoneState(
                screen = screen.value,
                cities = cities.value,
                cityId = cityId.value,
                cityName = cityName.value,
                today = days.value?.first,
                tomorrow = days.value?.second,
                message = message.value,
                busy = busy.value,
                focusSearch = focusSearch.value,
                notificationsOn = notificationsOn.value,
                exactOk = exactOk.value,
                palette = palette.value,
                adhanOn = adhanOn.value,
                reminderOn = reminderOn.value,
                reminderMinutes = reminderMinutes.value,
                reminderPrayers = reminderPrayers.value,
              ),
              actions,
            )
          }
        }
      }
    }
    if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
      askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
    work {
      val list = CityList.load(this)
      runOnUiThread { cities.value = list }
      refresh()
    }
  }

  override fun onResume() {
    super.onResume()
    // both can change in system settings while the app is away
    checkPermissions()
  }

  private fun checkPermissions() {
    notificationsOn.value = NotificationManagerCompat.from(this).areNotificationsEnabled()
    exactOk.value = PhoneScheduler.canExact(this)
  }

  private fun toggleAdhan() {
    prefs.adhanOn = !prefs.adhanOn
    adhanOn.value = prefs.adhanOn
    message.value = if (adhanOn.value) "Adzan aktif kembali" else "Adzan dimatikan. Jadwal tetap tampil"
    work { PhoneScheduler.reschedule(this) }
  }

  private fun toggleReminder() {
    prefs.reminderOn = !prefs.reminderOn
    reminderOn.value = prefs.reminderOn
    message.value = if (reminderOn.value) "Pengingat ${prefs.reminderMinutes} menit sebelum adzan" else "Pengingat dimatikan"
    work { PhoneScheduler.reschedule(this) }
  }

  private fun setReminderMinutes(minutes: Int) {
    if (minutes.coerceIn(1, 10) == prefs.reminderMinutes) return
    prefs.reminderMinutes = minutes
    reminderMinutes.value = prefs.reminderMinutes
    message.value = "Pengingat ${prefs.reminderMinutes} menit sebelum adzan"
    work { PhoneScheduler.reschedule(this) }
  }

  /** [prayer] null is "Semua shalat". The last selected prayer stays: an active reminder always has one. */
  private fun toggleReminderPrayer(prayer: Prayer?) {
    val before = prefs.reminderPrayers
    val after = ReminderClock.toggle(before, prayer)
    if (after == before) {
      if (prayer != null) message.value = "Pilih minimal satu shalat"
      return
    }
    prefs.reminderPrayers = after
    reminderPrayers.value = after
    message.value = "Pengingat diperbarui"
    work { PhoneScheduler.reschedule(this) }
  }

  private fun choosePalette(p: Palette) {
    prefs.palette = p.id
    palette.value = p
    message.value = "Tema ${p.name} dipakai"
  }

  private fun detect() {
    if (checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
      locate()
    } else {
      askLocation.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
    }
  }

  /** shortcut: network provider only (coarse permission); with location services off it fails to the city search. */
  @SuppressLint("MissingPermission") // checked in detect()
  private fun locate() {
    val lm = getSystemService(LocationManager::class.java)
    if (!lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) return failDetect("Lokasi ponsel mati. Pilih kota dari daftar")
    message.value = "Mendeteksi lokasi…"
    busy.value = true
    LocationManagerCompat.getCurrentLocation(lm, LocationManager.NETWORK_PROVIDER, null as CancellationSignal?, mainExecutor) { loc ->
      busy.value = false
      if (loc == null || cities.value.isEmpty()) return@getCurrentLocation failDetect("Kota tidak terdeteksi, pilih manual")
      pick(CityList.nearest(cities.value, loc.latitude, loc.longitude))
    }
  }

  private fun failDetect(text: String) {
    message.value = text
    focusSearch.value++
  }

  /** The row's fitted coordinates feed the offline calculator, so a failed fetch still matches Kemenag closely. */
  private fun pick(c: CityRow) {
    prefs.cityId = c.id
    prefs.cityName = c.name
    prefs.lat = c.lat
    prefs.lon = c.lon
    prefs.dip = c.dip
    prefs.twilight = c.twilight
    prefs.manual = true
    cityId.value = c.id
    cityName.value = c.name
    days.value = null
    message.value = "Kota diubah ke ${titleCase(c.name)}"
    work { refresh() }
  }

  /** Off the main thread: reload today's and tomorrow's times for the current city and re-arm the alarms. */
  private fun refresh() {
    val id = prefs.cityId ?: return PhoneScheduler.reschedule(this)
    val today = LocalDate.now()
    val loaded = PhoneScheduler.day(this, today) to PhoneScheduler.day(this, today.plusDays(1))
    PhoneScheduler.reschedule(this)
    runOnUiThread { if (prefs.cityId == id) days.value = loaded }
  }

  private fun work(block: () -> Unit) {
    busy.value = true
    thread {
      try {
        block()
      } finally {
        runOnUiThread { busy.value = false }
      }
    }
  }
}
