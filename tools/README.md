# tools

- `install.sh`, `backup.sh`, `restore.sh`, `fetch-adhan.sh`: TV install and rollback (see the main README).
- `cities.mjs`: builds the city list for the watch and phone apps. myQuran publishes no coordinates, so for each city it fetches two months of the Kemenag schedule and fits latitude, longitude and two elevation dips (sunrise/sunset and Subuh/Isya) with the watch calculator (`fit.mjs`). The run fails if any city is more than 2 minutes off. Fetches are cached in `tools/.cache/` (git-ignored). Output goes to `watch/.../common/cities.js`, `phone/src/main/assets/cities.json` and `ios/AdzanPhone/cities.json`.
- `test/`: Node tests for the watch's pure modules (`npm install && npm test`). The calculator is checked against the `adhan` npm package, and the Hijri date against ICU `islamic-civil`.
