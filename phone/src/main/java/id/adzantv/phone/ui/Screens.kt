package id.adzantv.phone.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.adzantv.phone.CityRow
import id.adzantv.phone.Notifier.titleCase
import id.adzantv.time.Prayer
import id.adzantv.time.PrayerClock
import id.adzantv.time.PrayerTimes
import id.adzantv.time.ReminderClock
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

private val TIME = DateTimeFormatter.ofPattern("HH:mm")

enum class Screen { BERANDA, SETELAN, KOTA }

class PhoneState(
  val screen: Screen,
  val cities: List<CityRow>,
  val cityId: String?,
  val cityName: String?,
  val today: PrayerTimes?,
  val tomorrow: PrayerTimes?,
  val message: String?,
  val busy: Boolean,
  val focusSearch: Int,
  val notificationsOn: Boolean,
  val exactOk: Boolean,
  val palette: Palette,
  val adhanOn: Boolean,
  val reminderOn: Boolean,
  val reminderMinutes: Int,
  val reminderPrayers: Set<Prayer>,
)

class PhoneActions(
  val open: (Screen) -> Unit,
  val openNotificationSettings: () -> Unit,
  val refresh: () -> Unit,
  val redetect: () -> Unit,
  val pickCity: (CityRow) -> Unit,
  val pickPalette: (Palette) -> Unit,
  val toggleAdhan: () -> Unit,
  val toggleReminder: () -> Unit,
  val setReminderMinutes: (Int) -> Unit,
  val toggleReminderPrayer: (Prayer?) -> Unit, // null = "Semua shalat"
)

@Composable
fun PhoneApp(s: PhoneState, a: PhoneActions) {
  Column(Modifier.fillMaxSize()) {
    if (s.screen == Screen.KOTA) {
      BackHandler { a.open(Screen.SETELAN) }
      CityScreen(s, a)
    } else {
      PrimaryTabRow(selectedTabIndex = s.screen.ordinal) {
        Tab(s.screen == Screen.BERANDA, { a.open(Screen.BERANDA) }, text = { Text("Beranda") })
        Tab(s.screen == Screen.SETELAN, { a.open(Screen.SETELAN) }, text = { Text("Setelan") })
      }
      if (s.screen == Screen.BERANDA) Home(s, a) else {
        BackHandler { a.open(Screen.BERANDA) }
        Settings(s, a)
      }
    }
  }
}

@Composable
private fun Home(s: PhoneState, a: PhoneActions) {
  Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    if (!s.notificationsOn) {
      Banner("Notifikasi mati: adzan dan pengingat tidak akan muncul", "Buka setelan", a.openNotificationSettings)
    }
    if (!s.exactOk) Text("Izin alarm tepat waktu tidak ada: notifikasi bisa terlambat", color = MaterialTheme.colorScheme.onSurfaceVariant)
    if (s.cityId == null) {
      Text("Belum ada kota", fontSize = 24.sp, fontFamily = FontFamily.Serif)
      Text("Pilih kota agar jadwal dan notifikasi sesuai Kemenag.", color = MaterialTheme.colorScheme.onSurfaceVariant)
      Button({ a.open(Screen.KOTA) }) { Text("Pilih kota") }
      return@Column
    }
    Text(titleCase(s.cityName ?: ""), fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    val today = s.today
    val tomorrow = s.tomorrow
    if (today == null || tomorrow == null) {
      Text("Memuat jadwal…", color = MaterialTheme.colorScheme.onSurfaceVariant)
      return@Column
    }
    var now by remember { mutableStateOf(ZonedDateTime.now()) }
    LaunchedEffect(Unit) { while (true) { delay(1_000); now = ZonedDateTime.now() } }
    // past midnight the loaded days are yesterday's
    LaunchedEffect(now.toLocalDate()) { if (now.toLocalDate() != today.date) a.refresh() }
    val next = PrayerClock.next(today, tomorrow, now)
    Text(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")), fontSize = 56.sp, fontFamily = FontFamily.Serif)
    Text("${next.prayer.label} dalam ${countdown(Duration.between(now, next.at))}", color = MaterialTheme.colorScheme.primary, fontSize = 20.sp)
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
      Prayer.entries.forEach { p ->
        val isNext = next.at.toLocalDate() == today.date && p == next.prayer
        val color = if (isNext) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        val weight = if (isNext) FontWeight.Bold else FontWeight.Normal
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
          Text(p.label, color = color, fontWeight = weight, fontSize = 18.sp, modifier = Modifier.weight(1f))
          if (isNext) Text("berikutnya", color = color, fontSize = 14.sp, modifier = Modifier.padding(end = 12.dp))
          Text(today.times[p]?.format(TIME) ?: "--:--", color = color, fontWeight = weight, fontSize = 20.sp)
        }
      }
    }
    Text(
      if (today.estimated) "Perkiraan, bukan jadwal Kemenag" else "Sumber: Kemenag RI",
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      fontSize = 14.sp,
    )
  }
}

private fun countdown(d: Duration): String {
  val sec = d.seconds.coerceAtLeast(0)
  return "%d:%02d:%02d".format(sec / 3600, sec / 60 % 60, sec % 60)
}

@Composable
private fun Banner(text: String, button: String, onClick: () -> Unit) {
  Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
    Column(Modifier.padding(16.dp)) {
      Text(text, color = MaterialTheme.colorScheme.onErrorContainer)
      TextButton(onClick) { Text(button) }
    }
  }
}

@Composable
private fun Settings(s: PhoneState, a: PhoneActions) {
  Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(vertical = 8.dp)) {
    SettingRow(
      "Kota",
      hint = s.cityName?.let(::titleCase) ?: "Belum diatur",
      onClick = { a.open(Screen.KOTA) },
    )
    SettingRow(
      "Adzan otomatis",
      hint = if (s.adhanOn) "Notifikasi di setiap waktu shalat wajib" else "Tidak ada notifikasi. Jadwal tetap tampil",
      toggle = s.adhanOn,
      onClick = a.toggleAdhan,
    )
    SettingRow(
      "Pengingat",
      hint = if (s.reminderOn) "${s.reminderMinutes} menit sebelum · ${prayersLabel(s.reminderPrayers)}" else "Tidak ada pengingat sebelum adzan",
      toggle = s.reminderOn,
      onClick = a.toggleReminder,
    )
    if (s.reminderOn) {
      Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
          Text("Waktu pengingat")
          Text("sebelum adzan", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        }
        OutlinedButton({ a.setReminderMinutes(s.reminderMinutes - 1) }, enabled = s.reminderMinutes > 1) { Text("−") }
        Text("${s.reminderMinutes} menit", Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold)
        OutlinedButton({ a.setReminderMinutes(s.reminderMinutes + 1) }, enabled = s.reminderMinutes < 10) { Text("+") }
      }
      Text("Ingatkan untuk shalat", Modifier.padding(start = 16.dp, top = 12.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
      Check("Semua shalat", s.reminderPrayers.containsAll(ReminderClock.ALL)) { a.toggleReminderPrayer(null) }
      ReminderClock.ALL.sortedBy { it.ordinal }.forEach { p -> Check(p.label, p in s.reminderPrayers) { a.toggleReminderPrayer(p) } }
    }
    HorizontalDivider(Modifier.padding(vertical = 8.dp))
    Text("Tema warna", Modifier.padding(horizontal = 16.dp, vertical = 8.dp), fontWeight = FontWeight.Medium)
    Palettes.forEach { p ->
      Row(Modifier.fillMaxWidth().clickable { a.pickPalette(p) }.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(p.id == s.palette.id, { a.pickPalette(p) })
        Text(p.name)
      }
    }
    s.message?.let { Text(it, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.primary) }
  }
}

private fun prayersLabel(prayers: Set<Prayer>) =
  if (prayers.containsAll(ReminderClock.ALL)) "Semua shalat" else "${prayers.size} dari ${ReminderClock.ALL.size} shalat"

@Composable
private fun SettingRow(label: String, hint: String, toggle: Boolean? = null, onClick: () -> Unit) {
  Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f)) {
      Text(label, fontSize = 18.sp)
      Text(hint, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
    }
    if (toggle != null) Switch(toggle, { onClick() })
  }
}

@Composable
private fun Check(label: String, checked: Boolean, onClick: () -> Unit) {
  Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
    Checkbox(checked, { onClick() })
    Text(label)
  }
}

@Composable
private fun CityScreen(s: PhoneState, a: PhoneActions) {
  var query by remember { mutableStateOf("") }
  val search = remember { FocusRequester() }
  LaunchedEffect(s.focusSearch) { if (s.focusSearch > 0) search.requestFocus() }
  val shown = remember(query, s.cities) { s.cities.filter { it.name.contains(query.trim(), ignoreCase = true) } }
  Column(Modifier.fillMaxSize().imePadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      TextButton({ a.open(Screen.SETELAN) }) { Text("Kembali") }
      Text("Pilih kota", fontSize = 22.sp, modifier = Modifier.weight(1f))
      Text("${s.cities.size} kota", color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    OutlinedButton(a.redetect, Modifier.fillMaxWidth(), enabled = !s.busy) {
      Text(if (s.busy) "Memproses…" else "Deteksi ulang dari lokasi ponsel")
    }
    s.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
    OutlinedTextField(
      query,
      { query = it },
      Modifier.fillMaxWidth().focusRequester(search),
      placeholder = { Text("Cari nama kota") },
      singleLine = true,
      shape = RoundedCornerShape(12.dp),
    )
    if (shown.isEmpty()) Text("Kota tidak ditemukan", color = MaterialTheme.colorScheme.onSurfaceVariant)
    LazyColumn(Modifier.weight(1f)) {
      items(shown, key = { it.id }) { c ->
        val selected = c.id == s.cityId
        Row(Modifier.fillMaxWidth().clickable { a.pickCity(c) }.padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
          Column(Modifier.weight(1f)) {
            Text(titleCase(c.name), fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
            Text(titleCase(c.province), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
          }
          if (selected) Text("dipilih", color = MaterialTheme.colorScheme.primary)
        }
      }
    }
    Spacer(Modifier.height(4.dp))
  }
}
