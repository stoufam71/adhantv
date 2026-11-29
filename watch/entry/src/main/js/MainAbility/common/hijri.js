// Tabular (civil) Hijri date, the same calendar as the TV's ICU "islamic-civil".
var EPOCH = 1948439.5;
var MONTHS = ['Muharam', 'Safar', 'Rabiulawal', 'Rabiulakhir', 'Jumadilawal', 'Jumadilakhir',
  'Rajab', 'Syakban', 'Ramadan', 'Syawal', 'Zulkaidah', 'Zulhijah']; // ICU id_ID names, as the TV shows

function gregorianToJd(y, m, d) {
  var a = Math.floor((14 - m) / 12), yy = y + 4800 - a, mm = m + 12 * a - 3;
  return d + Math.floor((153 * mm + 2) / 5) + 365 * yy + Math.floor(yy / 4) - Math.floor(yy / 100) + Math.floor(yy / 400) - 32045 - 0.5;
}

function hijriToJd(y, m, d) {
  return d + Math.ceil(29.5 * (m - 1)) + (y - 1) * 354 + Math.floor((3 + 11 * y) / 30) + EPOCH - 1;
}

function of(y, m, d) {
  var jd = gregorianToJd(y, m, d);
  var hy = Math.floor((30 * (jd - EPOCH) + 10646) / 10631);
  var hm = Math.min(12, Math.ceil((jd - (29 + hijriToJd(hy, 1, 1))) / 29.5) + 1);
  return { day: jd - hijriToJd(hy, hm, 1) + 1, month: hm, year: hy };
}

export default {
  of: of,
  text: function (y, m, d) { var h = of(y, m, d); return h.day + ' ' + MONTHS[h.month - 1] + ' ' + h.year; }
};
