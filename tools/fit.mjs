// Fits a city's latitude, longitude and elevation dips to its Kemenag schedule,
// using the watch's own calculator so the watch reproduces those times.
import { load } from './test/load.mjs';

export const prayer = load('prayer.js');
const BOUNDS = [[-11.5, 6.5], [94.5, 141.5], [0, 3], [0, 3]]; // Indonesia, and dips of at most 3°

// days: [{ y, m, d, times: [6 minutes] }]
function residuals(x, days, tz) {
  const out = [];
  for (const { y, m, d, times } of days) {
    const c = prayer.exact(x[0], x[1], y, m, d, tz, x[2], x[3]);
    for (let i = 0; i < 6; i++) out.push(c[i] - times[i]);
  }
  return out;
}

const sse = r => r.reduce((s, v) => s + v * v, 0);

function solve(A, b) { // Gaussian elimination for the normal equations
  const M = A.map((row, i) => [...row, b[i]]);
  const n = b.length;
  for (let c = 0; c < n; c++) {
    const p = M.slice(c).reduce((best, row, i) => Math.abs(row[c]) > Math.abs(M[best][c]) ? i + c : best, c);
    [M[c], M[p]] = [M[p], M[c]];
    if (Math.abs(M[c][c]) < 1e-12) continue; // a parameter the data does not move
    for (let r = 0; r < n; r++) if (r !== c) {
      const f = M[r][c] / M[c][c];
      for (let k = c; k <= n; k++) M[r][k] -= f * M[c][k];
    }
  }
  return M.map((row, i) => (Math.abs(row[i]) < 1e-12 ? 0 : row[n] / row[i]));
}

export function fit(days, tz) {
  // coarse grid on a few days, then Gauss-Newton on all of them
  const few = days.filter((_, i) => i % 10 === 0);
  let x = null, best = Infinity;
  for (let lat = BOUNDS[0][0]; lat <= BOUNDS[0][1]; lat += 1) {
    for (let lon = BOUNDS[1][0]; lon <= BOUNDS[1][1]; lon += 1) {
      const e = sse(residuals([lat, lon, 0, 0], few, tz));
      if (e < best) { best = e; x = [lat, lon, 0, 0]; }
    }
  }
  for (let iter = 0; iter < 30; iter++) {
    const r = residuals(x, days, tz), h = 1e-5;
    const J = x.map((_, k) => {
      const xs = x.slice(); xs[k] += h;
      return residuals(xs, days, tz).map((v, i) => (v - r[i]) / h);
    });
    const A = J.map(a => J.map(b => a.reduce((s, v, i) => s + v * b[i], 0)));
    const g = J.map(a => -a.reduce((s, v, i) => s + v * r[i], 0));
    const step = solve(A, g);
    x = x.map((v, k) => Math.min(BOUNDS[k][1], Math.max(BOUNDS[k][0], v + step[k])));
    if (Math.max(...step.map(Math.abs)) < 1e-7) break;
  }
  const rounded = days.map(({ y, m, d, times }) => prayer.times(x[0], x[1], y, m, d, tz, x[2], x[3]).map((t, i) => t - times[i]));
  const flat = residuals(x, days, tz);
  return {
    lat: x[0], lon: x[1], dip: x[2], twilight: x[3],
    rms: Math.sqrt(sse(flat) / flat.length),
    maxDiff: Math.max(...rounded.flat().map(Math.abs)),
  };
}
