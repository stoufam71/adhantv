package id.adzantv.phone

import android.content.Context
import androidx.core.content.edit
import id.adzantv.data.CityStore
import id.adzantv.time.Prayer
import id.adzantv.time.ReminderClock

class PhonePrefs(context: Context) : CityStore {
  private val sp = context.getSharedPreferences("adzan", Context.MODE_PRIVATE)

  override var cityId: String?
    get() = sp.getString("cityId", null)
    set(v) = sp.edit { putString("cityId", v) }
  override var cityName: String?
    get() = sp.getString("cityName", null)
    set(v) = sp.edit { putString("cityName", v) }
  override var lat: Double?
    get() = sp.getString("lat", null)?.toDouble()
    set(v) = sp.edit { putString("lat", v?.toString()) }
  override var lon: Double?
    get() = sp.getString("lon", null)?.toDouble()
    set(v) = sp.edit { putString("lon", v?.toString()) }
  /** Degrees that lower sunrise/sunset and Subuh/Isya for the city's elevation; see CityRow. */
  var dip: Double
    get() = sp.getFloat("dip", 0f).toDouble()
    set(v) = sp.edit { putFloat("dip", v.toFloat()) }
  var twilight: Double
    get() = sp.getFloat("twilight", 0f).toDouble()
    set(v) = sp.edit { putFloat("twilight", v.toFloat()) }

  /** Off: no adhan notification; the schedule still shows. */
  var adhanOn: Boolean
    get() = sp.getBoolean("adhanOn", true)
    set(v) = sp.edit { putBoolean("adhanOn", v) }

  /** A notification shortly before each chosen prayer; independent of [adhanOn]. */
  var reminderOn: Boolean
    get() = sp.getBoolean("reminderOn", true)
    set(v) = sp.edit { putBoolean("reminderOn", v) }

  /** Minutes before the prayer, always 1 to 10. */
  var reminderMinutes: Int
    get() = sp.getInt("reminderMinutes", 5).coerceIn(1, 10)
    set(v) = sp.edit { putInt("reminderMinutes", v.coerceIn(1, 10)) }

  /** Prayers that get a reminder. Stored only when it is not all five, so the default stays "all". */
  var reminderPrayers: Set<Prayer>
    get() = sp.getStringSet("reminderPrayers", null)
      ?.mapNotNull { n -> ReminderClock.ALL.firstOrNull { it.name == n } }
      ?.toSet()
      ?.ifEmpty { null }
      ?: ReminderClock.ALL
    set(v) = sp.edit {
      if (v.containsAll(ReminderClock.ALL)) remove("reminderPrayers") else putStringSet("reminderPrayers", v.map { it.name }.toSet())
    }

  /** Id of the chosen colour palette; see id.adzantv.phone.ui.Palettes. */
  var palette: String?
    get() = sp.getString("palette", null)
    set(v) = sp.edit { putString("palette", v) }
  override var manual: Boolean
    get() = sp.getBoolean("manual", false)
    set(v) = sp.edit { putBoolean("manual", v) }
}
