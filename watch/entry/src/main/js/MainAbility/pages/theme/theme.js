import router from '@system.router';
import palettes from '../../common/palettes.js';
import settings from '../../common/settings.js';

export default {
  data: { s: { w: 466, h: 466, row: 320, top: 44 }, p: {}, palettes: palettes },
  onInit() {
    settings.boot(this, function () {});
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
