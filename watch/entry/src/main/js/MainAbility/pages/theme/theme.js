import router from '@system.router';
import palettes from '../../common/palettes.js';
import settings from '../../common/settings.js';
import screen from '../../common/screen.js';

export default {
  data: { s: { w: 466, h: 466, row: 320 }, top: 44, p: {}, palettes: palettes },
  onInit() {
    var self = this;
    screen.get(function (s) {
      self.s = s;
      self.top = Math.round((s.h - 466) / 2 + 44);
      settings.load(function (st) { self.p = st.palette; });
    });
  },
  pick(id) {
    settings.save('palette', id, function () {
      router.replace({ uri: 'pages/index/index', params: { page: 2 } });
    });
  },
  swipe(e) {
    if (e.direction === 'right') router.replace({ uri: 'pages/index/index', params: { page: 2 } });
  }
};
