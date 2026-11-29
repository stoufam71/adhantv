import app from '@system.app';
import router from '@system.router';
import schedule from '../../common/schedule.js';
import settings from '../../common/settings.js';
import screen from '../../common/screen.js';

function now() {
  var d = new Date();
  return {
    y: d.getFullYear(), m: d.getMonth() + 1, d: d.getDate(), weekday: d.getDay(),
    sec: d.getHours() * 3600 + d.getMinutes() * 60 + d.getSeconds(), tz: -d.getTimezoneOffset()
  };
}
function two(n) { return n < 10 ? '0' + n : '' + n; }

export default {
  data: {
    page: 0, // set by router params: 2 when coming back from a Setelan sub-page
    ready: false,
    s: { w: 466, h: 466, k: 1, row: 320, tileX: -7, tileY: -7 },
    p: {}, tile: '',
    clock: '', date: '', nextName: '', countdown: '', nextLine: '',
    rows: [], footer: '', cityName: '', paletteName: ''
  },
  onInit() {
    var self = this;
    screen.get(function (s) {
      self.s = s;
      settings.load(function (st) {
        self.city = st.city;
        self.p = st.palette;
        self.tile = '/common/images/tile-' + st.palette.tile + '.png';
        self.cityName = schedule.cityName(st.city[1]);
        self.paletteName = st.palette.name;
        self.footer = 'Perkiraan  ·  ' + self.cityName;
        self.tick();
        self.ready = true;
        self.timer = setInterval(function () { self.tick(); }, 1000);
      });
    });
  },
  onDestroy() {
    if (this.timer) clearInterval(this.timer);
  },
  tick() {
    var n = now();
    var day = schedule.day(this.city, n);
    this.clock = two(Math.floor(n.sec / 3600)) + ':' + two(Math.floor(n.sec / 60) % 60);
    this.date = schedule.dateText(n);
    this.nextName = day.next.name;
    this.countdown = schedule.countdown(day.next.inSec);
    this.nextLine = 'Adzan ' + day.next.time + '  ·  perkiraan';
    if (!this.rows.length || n.sec % 60 === 0) this.rows = day.rows;
  },
  paged(e) {
    this.page = e.index;
  },
  openTheme() {
    router.replace({ uri: 'pages/theme/theme' });
  },
  openCity() {
    router.replace({ uri: 'pages/province/province' });
  },
  swipe(e) {
    if (e.direction === 'right') app.terminate();
  }
};
