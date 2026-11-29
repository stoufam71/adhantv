import test from 'node:test';
import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';
import { load } from './load.mjs';

const prayer = load('prayer.js');
const cities = load('cities.js');
const KEYS = ['subuh', 'terbit', 'dzuhur', 'ashar', 'maghrib', 'isya'];

// Real myQuran (Kemenag) months, shared with the Kotlin tests; the watch must stay within 2 min of every day.
for (const [id, tz] of [['1219', 420], ['3319', 540]]) {
  test(`watch times for ${id} within 2 min of Kemenag, January 2026`, () => {
    const url = new URL(`../../core/src/test/resources/jadwal-${id}-2026-01.json`, import.meta.url);
    const days = JSON.parse(readFileSync(url, 'utf8')).data.jadwal;
    const [, , , lat, lon, dip, twilight] = cities.find(c => c[0] === id);
    assert.equal(days.length, 31);
    for (const day of days) {
      const [y, m, d] = day.date.split('-').map(Number);
      const got = prayer.times(lat, lon, y, m, d, tz, dip, twilight);
      KEYS.forEach((k, i) => {
        const [h, mi] = day[k].split(':').map(Number);
        assert.ok(Math.abs(got[i] - (h * 60 + mi)) <= 2, `${id} ${day.date} ${k}: kemenag ${day[k]}, watch ${got[i]}`);
      });
    }
  });
}
