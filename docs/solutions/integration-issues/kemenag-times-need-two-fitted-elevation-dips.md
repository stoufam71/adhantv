---
title: "Kemenag schedules need two fitted elevation dips per city, not one"
module: tools/cities.mjs
date: 2026-11-30
problem_type: integration_issue
component: tooling
severity: medium
symptoms:
  - "myQuran (Kemenag) Terbit about 5 min earlier and Maghrib about 5 min later than an adhan-js calculation at the city's true coordinates (Bandung)"
  - "Fitting lat/lon only cannot get every prayer within 2 min of Kemenag"
  - "With one sunrise/sunset dip, Papua highland cities still miss: Subuh about 4 min early, Isya about 5 min late"
  - "Applying the same dip to the Subuh/Isya angles breaks about 50 mid-elevation cities (max 4 min)"
root_cause: data_integrity
resolution_type: code_fix
related_components:
  - watch
  - phone
tags:
  - kemenag
  - myquran
  - prayer-times
  - elevation
  - coordinates
  - fitting
---

# Kemenag schedules need two fitted elevation dips per city, not one

## Problem

The myQuran API (Kemenag/Bimas Islam schedules) publishes no city coordinates. The watch app calculates times on the device, so it needs coordinates. Fitting coordinates to Kemenag times with the TV's flat-horizon calculator (Fajr 20°, Isha 18°, Shafi'i, ihtiyat +2) cannot reproduce Kemenag within 2 minutes, because Kemenag's schedules include each city's elevation.

## Symptoms

- At Bandung's real coordinates, Kemenag Terbit is about 5–6 min earlier and Maghrib about 5–6 min later than the calculation. Subuh, Dzuhur, Ashar and Isya differ by 0–2 min. Measured in this session from `/sholat/jadwal/1219/2026/01`.
- A fit over latitude and longitude alone cannot close that gap, because near the equator latitude barely changes day length.

## What Didn't Work

1. **Fit lat/lon only.** It cannot shift Terbit earlier and Maghrib later at the same time, so the error stays about 5 min.
2. **Fit lat/lon plus one sunrise/sunset dip.** 511 of 517 cities passed. The 6 that failed were Papua highland regencies such as Kab. Paniai, Puncak and Puncak Jaya: Subuh about 4 min early, Isya about 5 min late, RMS 2.6 min.
3. **Apply the dip to every horizon-relative angle** (Subuh -20-dip, Isya -18-dip, sunrise/sunset -0.833-dip). This fixed Papua, but 50 mid-elevation cities failed at 4 min, including Kota Bandung, Kota Bogor and Kab. Garut. Kemenag does not deepen the twilight angles by the same amount as sunrise/sunset.

## Solution

Fit four parameters per city: latitude, longitude, `dip` (lowers sunrise/sunset) and `twilight` (lowers Subuh/Isya). Both dips are bounded to 0–3°.

- Calculator: `watch/entry/src/main/js/MainAbility/common/prayer.js:66` uses `-FAJR - twilight`, `SUN - dip` and `-ISHA - twilight`. `times()` at line 79 takes `(lat, lon, y, m, d, tz, dip, twilight)`, and omitting both gives the TV's flat horizon. That keeps the adhan-js parity tests valid.
- Fitter: `tools/fit.mjs:6` holds the bounds. It does a coarse lat/lon grid, then Gauss-Newton on unrounded minutes over two months (January and June).
- Generator: `tools/cities.mjs` maps each province to WIB/WITA/WIT (`tzOf`, line 20) before fitting. It fails the run if any city has a per-prayer difference above 2 minutes on any fitted day.

Result: all 517 cities are within 2 min. Lowland cities fit with `twilight ≈ 0` and `dip ≈ 0.28`. Bandung fits at `dip 1.28`. Paniai fits at `dip 1.28, twilight 1.01`. Fitted coordinates land about 0.1–0.2° from the real city centres, close enough for nearest-city detection.

## Why This Works

Kemenag adds an elevation correction to sunrise and sunset, and apparently a smaller or separate one to the twilight prayers that only shows at high elevation. Two independent parameters let the fit absorb each effect without forcing one onto the other. Fitting with the same calculator the watch runs means the watch reproduces Kemenag's numbers for that city, even where the fitted lat/lon is not exactly geographic.

Fitting at the wrong UTC offset is absorbed almost exactly by a 15° longitude shift, so it passes the time gate with wrong coordinates. That is why the province-to-zone mapping and the in-Indonesia bounds check both exist.

## Prevention

- The run fails unless every city is within 2 min (AE4 in the plan). Re-run `node tools/cities.mjs` (the cache is in `tools/.cache/`) after any change to `prayer.js` constants, and keep `cd tools && npm test` green.
- myQuran lists ids with no schedule: 3212, a duplicate "KOTA SOFIFI", answers HTTP 400 "Data not found". The generator skips them and reports them (`tools/cities.mjs:33`, `:63`) rather than failing.
- The phone fallbacks apply the same dips: `FallbackCalculator(lat, lon, dip, twilight)` in `core` and `Schedule.calculate` on iOS. Neither adhan library has a sunrise/sunset altitude setting, so each runs adhan a second time with `fajrAngle`/`ishaAngle` set to 50' + dip. That second run uses the same solver and rounding as adhan's own sunrise and sunset. Kemenag fixtures for Kota Bandung (1219) and Kab. Paniai (3319), January 2026, in `core/src/test/resources/` check the watch, Android and iOS calculators. Those months were part of the fit, so they guard regressions; they do not prove other months.
