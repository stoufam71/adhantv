// Today's rows, the next prayer and the texts the watch screens show. Pure, so Node tests can drive it.
import prayer from './prayer.js';
import hijri from './hijri.js';

var NAMES = ['Subuh', 'Terbit', 'Dzuhur', 'Ashar', 'Maghrib', 'Isya'];
var DAYS = ['Min', 'Sen', 'Sel', 'Rab', 'Kam', 'Jum', 'Sab'];
var MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];

function two(n) { return n < 10 ? '0' + n : '' + n; }
function hm(min) { return two(Math.floor(min / 60) % 24) + ':' + two(min % 60); }
function minutes(city, y, m, d, tz) { return prayer.times(city[3], city[4], y, m, d, tz, city[5], city[6]); }

function tomorrow(now) {
  var t = new Date(Date.UTC(now.y, now.m - 1, now.d + 1));
  return { y: t.getUTCFullYear(), m: t.getUTCMonth() + 1, d: t.getUTCDate() };
}

// city: a cities.js row [id, name, province, lat, lon, dip, twilight]
// now: { y, m, d, sec (seconds after local midnight), weekday (0 = Sunday), tz (minutes east of UTC) }
function day(city, now) {
  var mins = minutes(city, now.y, now.m, now.d, now.tz);
  var next = -1, rows = [];
  for (var i = 0; i < 6; i++) {
    // Terbit (i = 1) is not a prayer; a prayer whose minute is now has already started, as on the TV
    if (next < 0 && i !== 1 && mins[i] * 60 > now.sec) next = i;
  }
  for (var j = 0; j < 6; j++) {
    rows.push({ name: NAMES[j], time: hm(mins[j]), next: j === next, past: next < 0 || j < next });
  }
  var upcoming;
  if (next >= 0) {
    upcoming = { name: NAMES[next], time: hm(mins[next]), inSec: mins[next] * 60 - now.sec };
  } else { // after Isya: tomorrow's Subuh
    var t = tomorrow(now), subuh = minutes(city, t.y, t.m, t.d, now.tz)[0];
    upcoming = { name: NAMES[0], time: hm(subuh), inSec: 86400 - now.sec + subuh * 60 };
  }
  return { rows: rows, minutes: mins, next: upcoming };
}

function countdown(sec) {
  return Math.floor(sec / 3600) + ':' + two(Math.floor(sec / 60) % 60) + ':' + two(sec % 60);
}

function dateText(now) {
  return DAYS[now.weekday] + ', ' + now.d + ' ' + MONTHS[now.m - 1] + '  ·  ' + hijri.text(now.y, now.m, now.d);
}

// "KOTA BANDUNG" -> "Kota Bandung", "KAB. LAMPUNG TENGAH" -> "Kab. Lampung Tengah"
function cityName(s) {
  return s.toLowerCase().replace(/(^|[\s.(-])([a-z])/g, function (_, p, c) { return p + c.toUpperCase(); });
}

export default { day: day, countdown: countdown, dateText: dateText, cityName: cityName, hm: hm };
