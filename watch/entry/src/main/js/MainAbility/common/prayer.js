// Kemenag-style prayer times in ES5 for the lite wearable (JerryScript, no npm).
// A port of batoulapps/adhan (MIT) with the TV FallbackCalculator parameters:
// Fajr 20°, Isha 18°, Shafi'i Asr, ihtiyat +2 (sunrise -2) minutes, rounded to the nearest minute.
// shortcut: no high-latitude/polar safeguards, fine for Indonesia (|lat| < 11°); add them if the city list ever leaves the tropics.

var RAD = Math.PI / 180;
var FAJR = 20, ISHA = 18, SHADOW = 1, SUN = -50 / 60; // SUN: sunrise/sunset altitude on a flat horizon
var ADJUST = [2, -2, 2, 2, 2, 2]; // Subuh, Terbit, Dzuhur, Ashar, Maghrib, Isya

function unwind(a) { return a - 360 * Math.floor(a / 360); }
function quadrantShift(a) { return a >= -180 && a <= 180 ? a : a - 360 * Math.round(a / 360); }
function trunc(x) { return x < 0 ? Math.ceil(x) : Math.floor(x); }

function julianDay(y, m, d) {
  var Y = m > 2 ? y : y - 1, M = m > 2 ? m : m + 12;
  var A = trunc(Y / 100), B = trunc(2 - A + trunc(A / 4));
  return trunc(365.25 * (Y + 4716)) + trunc(30.6001 * (M + 1)) + d + B - 1524.5;
}

function solar(jd) {
  var T = (jd - 2451545) / 36525;
  var L0 = unwind(280.4664567 + 36000.76983 * T + 0.0003032 * T * T);
  var Lp = unwind(218.3165 + 481267.8813 * T);
  var Om = unwind(125.04452 - 1934.136261 * T + 0.0020708 * T * T + T * T * T / 450000);
  var M = unwind(357.52911 + 35999.05029 * T - 0.0001537 * T * T) * RAD;
  var C = (1.914602 - 0.004817 * T - 0.000014 * T * T) * Math.sin(M) + (0.019993 - 0.000101 * T) * Math.sin(2 * M) + 0.000289 * Math.sin(3 * M);
  var O = 125.04 - 1934.136 * T;
  var lambda = unwind(L0 + C - 0.00569 - 0.00478 * Math.sin(O * RAD)) * RAD;
  var e0 = 23.439291 - 0.013004167 * T - 0.0000001639 * T * T + 0.0000005036 * T * T * T;
  var e = (e0 + 0.00256 * Math.cos(O * RAD)) * RAD;
  var JD = T * 36525 + 2451545;
  var theta0 = unwind(280.46061837 + 360.98564736629 * (JD - 2451545) + 0.000387933 * T * T - T * T * T / 38710000);
  var dPsi = -17.2 / 3600 * Math.sin(Om * RAD) - 1.32 / 3600 * Math.sin(2 * L0 * RAD) - 0.23 / 3600 * Math.sin(2 * Lp * RAD) + 0.21 / 3600 * Math.sin(2 * Om * RAD);
  var dEps = 9.2 / 3600 * Math.cos(Om * RAD) + 0.57 / 3600 * Math.cos(2 * L0 * RAD) + 0.1 / 3600 * Math.cos(2 * Lp * RAD) - 0.09 / 3600 * Math.cos(2 * Om * RAD);
  return {
    dec: Math.asin(Math.sin(e) * Math.sin(lambda)) / RAD,
    ra: unwind(Math.atan2(Math.cos(e) * Math.sin(lambda), Math.cos(lambda)) / RAD),
    sidereal: theta0 + dPsi * 3600 * Math.cos((e0 + dEps) * RAD) / 3600
  };
}

function interpolate(y2, y1, y3, n) { var a = y2 - y1, b = y3 - y2; return y2 + n / 2 * (a + b + n * (b - a)); }
function interpolateAngles(y2, y1, y3, n) { var a = unwind(y2 - y1), b = unwind(y3 - y2); return y2 + n / 2 * (a + b + n * (b - a)); }

function day(lat, lon, y, m, d, dip, twilight) {
  var jd = julianDay(y, m, d);
  var s = solar(jd), p = solar(jd - 1), n = solar(jd + 1);
  var Lw = -lon;
  var m0 = unwind(s.ra + Lw - s.sidereal) / 360;
  m0 = m0 - Math.floor(m0);
  function hourAngle(h0, after) {
    var H0 = Math.acos((Math.sin(h0 * RAD) - Math.sin(lat * RAD) * Math.sin(s.dec * RAD)) / (Math.cos(lat * RAD) * Math.cos(s.dec * RAD))) / RAD;
    var mm = after ? m0 + H0 / 360 : m0 - H0 / 360;
    var theta = unwind(s.sidereal + 360.985647 * mm);
    var a = unwind(interpolateAngles(s.ra, p.ra, n.ra, mm));
    var delta = interpolate(s.dec, p.dec, n.dec, mm);
    var H = theta - Lw - a;
    var h = Math.asin(Math.sin(lat * RAD) * Math.sin(delta * RAD) + Math.cos(lat * RAD) * Math.cos(delta * RAD) * Math.cos(H * RAD)) / RAD;
    return (mm + (h - h0) / (360 * Math.cos(delta * RAD) * Math.cos(lat * RAD) * Math.sin(H * RAD))) * 24;
  }
  var theta = unwind(s.sidereal + 360.985647 * m0);
  var a = unwind(interpolateAngles(s.ra, p.ra, n.ra, m0));
  var transit = (m0 - quadrantShift(theta - Lw - a) / 360) * 24;
  var asrAngle = Math.atan(1 / (SHADOW + Math.tan(Math.abs(lat - s.dec) * RAD))) / RAD;
  // dip lowers sunrise/sunset and twilight lowers Subuh/Isya, as Kemenag's schedules do for a city's elevation
  return [hourAngle(-FAJR - twilight, false), hourAngle(SUN - dip, false), transit, hourAngle(asrAngle, true), hourAngle(SUN - dip, true), hourAngle(-ISHA - twilight, true)];
}

// Hours (UTC, fractional) to whole seconds, truncated the way adhan's TimeComponents does.
function seconds(hours) {
  var h = Math.floor(hours), mi = Math.floor((hours - h) * 60);
  return h * 3600 + mi * 60 + Math.floor((hours - (h + mi / 60)) * 3600);
}

export default {
  // Minutes after local midnight for Subuh, Terbit, Dzuhur, Ashar, Maghrib, Isya. tz: minutes east of UTC.
  // dip, twilight: degrees that lower sunrise/sunset and Subuh/Isya for the city's elevation (fitted in cities.js);
  // leave them out for the TV's flat horizon.
  times: function (lat, lon, y, m, d, tz, dip, twilight) {
    var hours = day(lat, lon, y, m, d, dip || 0, twilight || 0), out = [];
    for (var i = 0; i < 6; i++) {
      var s = seconds(hours[i]) + ADJUST[i] * 60;
      out.push(Math.round(s / 60) + tz); // adhan rounds :30 s up, as Math.round does
    }
    return out;
  },
  // Unrounded minutes (with ihtiyat) for fitting coordinates in tools/cities.mjs.
  exact: function (lat, lon, y, m, d, tz, dip, twilight) {
    var hours = day(lat, lon, y, m, d, dip, twilight), out = [];
    for (var i = 0; i < 6; i++) out.push(hours[i] * 60 + ADJUST[i] + tz);
    return out;
  }
};
