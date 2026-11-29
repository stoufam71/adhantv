// Screen shape from the device: a round GT (466x466) keeps rows inside the circle, a Watch Fit uses the width.
import device from '@system.device';

export default {
  get: function (done) {
    function shape(w, h, round) {
      var k = Math.min(w, h) / 466;
      done({ w: w, h: h, round: round, k: k, row: Math.round(round ? 320 * k : w - 48 * k), tileX: Math.round((w - 480) / 2), tileY: Math.round((h - 480) / 2), top: Math.round((h - 466) / 2 + 44) });
    }
    device.getInfo({
      success: function (info) {
        // screenShape is "circle" or "rect"; fall back to the aspect ratio if it is missing
        var round = info.screenShape ? info.screenShape === 'circle' : info.windowWidth === info.windowHeight;
        shape(info.windowWidth, info.windowHeight, round);
      },
      fail: function () { shape(466, 466, true); }
    });
  }
};
