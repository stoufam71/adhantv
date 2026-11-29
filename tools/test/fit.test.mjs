import test from 'node:test';
import assert from 'node:assert/strict';
import { fit, prayer } from '../fit.mjs';

function schedule(lat, lon, dip, twilight, tz) {
  const days = [];
  for (let t = Date.UTC(2026, 0, 1); t < Date.UTC(2026, 2, 1); t += 86400000) {
    const d = new Date(t), y = d.getUTCFullYear(), m = d.getUTCMonth() + 1, dd = d.getUTCDate();
    days.push({ y, m, d: dd, times: prayer.times(lat, lon, y, m, dd, tz, dip, twilight) });
  }
  return days;
}

for (const [name, lat, lon, dip, twilight, tz] of [['Bandung', -6.9175, 107.6191, 0.8, 0, 420], ['Kupang', -10.1772, 123.607, 0.1, 0, 480], ['Paniai', -3.9, 136.3, 1.3, 1.1, 540]]) {
  test(`recovers ${name} from its own rounded times`, () => {
    const f = fit(schedule(lat, lon, dip, twilight, tz), tz);
    assert.ok(Math.abs(f.lat - lat) < 0.05, `lat ${f.lat}`);
    assert.ok(Math.abs(f.lon - lon) < 0.05, `lon ${f.lon}`);
    assert.ok(f.maxDiff <= 1, `max ${f.maxDiff}`);
  });
}
