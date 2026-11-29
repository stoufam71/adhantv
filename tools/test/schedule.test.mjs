import test from 'node:test';
import assert from 'node:assert/strict';
import { load } from './load.mjs';

const schedule = load('schedule.js');
const BANDUNG = ['1219', 'KOTA BANDUNG', 'JAWA BARAT', -6.9175, 107.6191, 0, 0];
// 2026-11-14 is a Saturday
const at = (h, m, s = 0) => ({ y: 2026, m: 11, d: 14, sec: h * 3600 + m * 60 + s, weekday: 6, tz: 420 });

test('day lists six times as HH:MM with the next obligatory prayer', () => {
  const day = schedule.day(BANDUNG, at(14, 21, 48));
  assert.deepEqual(day.rows.map(r => r.name), ['Subuh', 'Terbit', 'Dzuhur', 'Ashar', 'Maghrib', 'Isya']);
  assert.match(day.rows[0].time, /^0[34]:\d\d$/);
  assert.equal(day.next.name, 'Ashar');
  assert.equal(day.rows[3].next, true);
  assert.deepEqual(day.rows.map(r => r.past), [true, true, true, false, false, false]);
});

test('Terbit is never the next prayer', () => {
  const day = schedule.day(BANDUNG, at(5, 0));
  assert.equal(day.next.name, 'Dzuhur');
  assert.equal(day.rows[1].next, false);
});

test('a prayer whose minute is now has started, as on the TV', () => {
  const first = schedule.day(BANDUNG, at(0, 0));
  const ashar = first.minutes[3];
  const day = schedule.day(BANDUNG, at(Math.floor(ashar / 60), ashar % 60, 0));
  assert.equal(day.next.name, 'Maghrib');
});

test('after Isya the next prayer is tomorrow\'s Subuh', () => {
  const day = schedule.day(BANDUNG, at(23, 30));
  assert.equal(day.next.name, 'Subuh');
  assert.ok(day.next.inSec > 0 && day.next.inSec < 6 * 3600, `${day.next.inSec}`);
  assert.ok(day.rows.every(r => !r.next));
});

test('countdown and date text', () => {
  assert.equal(schedule.countdown(38 * 60 + 12), '0:38:12');
  assert.equal(schedule.countdown(3 * 3600 + 5), '3:00:05');
  assert.equal(schedule.dateText(at(9, 0)), 'Sab, 14 Nov  ·  3 Jumadilakhir 1448');
  assert.equal(schedule.cityName('KOTA BANDUNG'), 'Kota Bandung');
  assert.equal(schedule.cityName('KAB. LAMPUNG TENGAH'), 'Kab. Lampung Tengah');
});
