import test from 'node:test';
import assert from 'node:assert/strict';
import { load } from './load.mjs';

const hijri = load('hijri.js');
const icu = new Intl.DateTimeFormat('en-u-ca-islamic-civil', { day: 'numeric', month: 'numeric', year: 'numeric', timeZone: 'UTC' });
const parts = date => Object.fromEntries(icu.formatToParts(date).map(p => [p.type, p.value]));

test('2026-11-14 is 3 Jumadilakhir 1448 (TV islamic-civil)', () => {
  assert.deepEqual(hijri.of(2026, 11, 14), { day: 3, month: 6, year: 1448 });
  assert.equal(hijri.text(2026, 11, 14), '3 Jumadilakhir 1448');
});

test('matches ICU islamic-civil every day for three years', () => {
  for (let t = Date.UTC(2025, 0, 1); t < Date.UTC(2028, 0, 1); t += 86400000) {
    const d = new Date(t);
    const p = parts(d);
    assert.deepEqual(hijri.of(d.getUTCFullYear(), d.getUTCMonth() + 1, d.getUTCDate()),
      { day: +p.day, month: +p.month, year: parseInt(p.year, 10) }, d.toISOString());
  }
});
