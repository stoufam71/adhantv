import router from '@system.router';
import cities from '../../common/cities.js';
import schedule from '../../common/schedule.js';
import settings from '../../common/settings.js';
import screen from '../../common/screen.js';

export default {
  data: { s: { w: 466, h: 466, row: 320 }, top: 44, p: {}, provinces: [], current: '' },
  onInit() {
    var self = this;
    screen.get(function (s) {
      self.s = s;
      self.top = Math.round((s.h - 466) / 2 + 44);
      settings.load(function (st) {
        self.p = st.palette;
        self.current = schedule.cityName(st.city[2]);
        var seen = {}, list = [];
        for (var i = 0; i < cities.length; i++) {
          var name = schedule.cityName(cities[i][2]);
          if (!seen[name]) { seen[name] = true; list.push(name); }
        }
        self.provinces = list; // cities.js is sorted by province
      });
    });
  },
  pick(name) {
    router.replace({ uri: 'pages/city/city', params: { province: name } });
  },
  swipe(e) {
    if (e.direction === 'right') router.replace({ uri: 'pages/index/index', params: { page: 2 } });
  }
};
