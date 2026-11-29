// Watch settings in @system.storage: the city id and the palette id. Kota Bandung and Kiswah until chosen.
import storage from '@system.storage';
import cities from './cities.js';
import palettes from './palettes.js';
import screen from './screen.js';

var DEFAULT_CITY = '1219'; // KOTA BANDUNG

function find(list, test) {
  for (var i = 0; i < list.length; i++) if (test(list[i])) return list[i];
  return null;
}
function cityById(id) { return find(cities, function (c) { return c[0] === id; }) || find(cities, function (c) { return c[0] === DEFAULT_CITY; }); }
function paletteById(id) { return find(palettes, function (p) { return p.id === id; }) || palettes[0]; }
function read(key, fallback, next) {
  storage.get({ key: key, default: fallback, success: next, fail: function () { next(fallback); } });
}

// done({ city, palette }) once both are read; storage is asynchronous on the watch.
function load(done) {
  read('cityId', DEFAULT_CITY, function (cityId) {
    read('palette', 'kiswah', function (paletteId) {
      done({ city: cityById(cityId), palette: paletteById(paletteId) });
    });
  });
}

export default {
  // Every page starts the same way: the screen shape into vm.s, the palette into vm.p, then done(settings).
  boot: function (vm, done) {
    screen.get(function (s) {
      vm.s = s;
      load(function (st) {
        vm.p = st.palette;
        done(st);
      });
    });
  },
  save: function (key, value, done) {
    storage.set({ key: key, value: value, success: done, fail: done });
  }
};
