import test from 'node:test';
import assert from 'node:assert/strict';
import adhan from 'adhan';
import { load } from './load.mjs';

const prayer = load('prayer.js');

// Same parameters as app/.../data/FallbackCalculator.kt
const params = adhan.CalculationMethod.Other();
params.fajrAngle = 20; params.ishaAngle = 18; params.madhab = adhan.Madhab.Shafi;
Object.assign(params.adjustments, { fajr: 2, sunrise: -2, dhuhr: 2, asr: 2, maghrib: 2, isha: 2 });

const CITIES = [
  ['Bandung', -6.9175, 107.6191, 420],
  ['Jakarta', -6.2146, 106.8451, 420],
  ['Banda Aceh', 5.5483, 95.3238, 420],
  ['Jayapura', -2.5337, 140.7181, 540],
];
const DATES = [[2026, 1, 15], [2026, 4, 1], [2026, 6, 21], [2026, 11, 14]];
const KEYS = ['fajr', 'sunrise', 'dhuhr', 'asr', 'maghrib', 'isha'];

for (const [name, lat, lon, tz] of CITIES) {
  for (const [y, m, d] of DATES) {
    test(`${name} ${y}-${m}-${d} matches adhan`, () => {
      const ref = new adhan.PrayerTimes(new adhan.Coordinates(lat, lon), new Date(y, m - 1, d), params);
      const day = Date.UTC(y, m - 1, d) / 60000;
      const want = KEYS.map(k => Math.round(ref[k].getTime() / 60000 + tz - day));
      assert.deepEqual(prayer.times(lat, lon, y, m, d, tz), want);
    });
  }
}

test('every 3rd day of 2026 matches adhan in Bandung and Jayapura', () => {
  for (const [, lat, lon, tz] of [CITIES[0], CITIES[3]]) {
    for (let t = Date.UTC(2026, 0, 1); t < Date.UTC(2027, 0, 1); t += 3 * 86400000) {
      const d = new Date(t), y = d.getUTCFullYear(), m = d.getUTCMonth() + 1, dd = d.getUTCDate();
      const ref = new adhan.PrayerTimes(new adhan.Coordinates(lat, lon), new Date(y, m - 1, dd), params);
      const want = KEYS.map(k => Math.round(ref[k].getTime() / 60000 + tz - t / 60000));
      assert.deepEqual(prayer.times(lat, lon, y, m, dd, tz), want, d.toISOString());
    }
  }
});
