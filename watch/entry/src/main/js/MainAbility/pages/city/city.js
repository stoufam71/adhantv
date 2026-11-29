import router from '@system.router';
import cities from '../../common/cities.js';
import schedule from '../../common/schedule.js';
import settings from '../../common/settings.js';
import screen from '../../common/screen.js';

export default {
  data: { province: '', s: { w: 466, h: 466, row: 320 }, top: 44, p: {}, rows: [], current: '' },
  onInit() {
    var self = this;
    screen.get(function (s) {
      self.s = s;
      self.top = Math.round((s.h - 466) / 2 + 44);
      settings.load(function (st) {
        self.p = st.palette;
        self.current = st.city[0];
        var list = [];
        for (var i = 0; i < cities.length; i++) {
          if (schedule.cityName(cities[i][2]) === self.province) list.push({ id: cities[i][0], name: schedule.cityName(cities[i][1]) });
        }
        self.rows = list;
      });
    });
  },
  pick(id) {
    settings.save('cityId', id, function () {
      router.replace({ uri: 'pages/index/index', params: { page: 2 } });
    });
  },
  swipe(e) {
    if (e.direction === 'right') router.replace({ uri: 'pages/province/province' });
  }
};
