"""Draws the Huawei Watch screens (GT round 466x466, Watch Fit 408x480) as SVGs in docs/design/watch/.
Run: python3 docs/design/watch.py   (then import the SVGs into FigCraft, page "Huawei Watch" in screens.figcraft)"""
import os

from screens import ICONS, SERIF, TIMES, NEXT, P, R, T, icon, pattern
from screens import mihrab as arch_mihrab

OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "watch")
TILE = None  # the palette when drawing the tile version: rosette strapwork instead of the mihrab arch
BLACK, BEZEL = "#000000", "#1C1C1C"  # OLED: true black screen; bezel only shows the screen shape
ICONS.update({
    "phone": '<rect x="8" y="3" width="12" height="22" rx="2.5"/><path d="M12.5 21h3"/>',
    "chev_down": '<path d="M7 11l7 7 7-7"/>',
})
SHAPES = {"gt": (466, 466), "fit": (408, 480)}


class S:
    """One screen: width, height, centre x, y offset so both shapes share the 466-high layout."""
    def __init__(self, shape):
        self.shape = shape
        self.w, self.h = SHAPES[shape]
        self.cx, self.dy = self.w / 2, (self.h - 466) / 2
        self.row = 320 if shape == "gt" else 360  # list row width inside the round safe area / the Fit margins

    def y(self, v):
        return v + self.dy


def mihrab(p, x, y, w, h, stroke=3, line=None, floor=900.0):
    """The arch, or nothing in the tile version (the tile is the backdrop)."""
    return arch_mihrab(p, x, y, w, h, stroke, line, floor) if TILE is None else ""


def tile(s):
    """Rosette strapwork (the TV screensaver's tile) at watch scale, fading out behind the centred text."""
    q = P(TILE.name)
    q.ground = BLACK
    lines = pattern(q, s.w, s.h, 120.0).replace('stroke-width="4"', 'stroke-width="2"').replace('stroke-width="8"', 'stroke-width="4"')
    lines = lines.replace('stroke-opacity="0.09"', 'stroke-opacity="0.34"')
    clip = (f'<circle cx="{s.cx}" cy="{s.h / 2}" r="{s.w / 2}"/>' if s.shape == "gt" else R(0, 0, s.w, s.h, r=72))
    return (f'<defs><clipPath id="screen">{clip}</clipPath>'
            f'<radialGradient id="hush"><stop offset="0" stop-color="{BLACK}" stop-opacity="0.85"/>'
            f'<stop offset="0.5" stop-color="{BLACK}" stop-opacity="0.6"/><stop offset="1" stop-color="{BLACK}" stop-opacity="0"/></radialGradient></defs>'
            f'<g clip-path="url(#screen)">{lines}</g>'
            f'<ellipse cx="{s.cx}" cy="{s.h / 2}" rx="{s.w * 0.48}" ry="{s.h * 0.48}" fill="url(#hush)"/>')


def svg(s, body):
    screen = (f'<circle cx="{s.cx}" cy="{s.h / 2}" r="{s.w / 2}" fill="{BLACK}"/>' if s.shape == "gt"
              else R(0, 0, s.w, s.h, BLACK, 72))
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="{s.w}" height="{s.h}" viewBox="0 0 {s.w} {s.h}">'
            f'<rect width="{s.w}" height="{s.h}" fill="{BEZEL}"/>{screen}{tile(s) if TILE else ""}{body}</svg>')


def pager(p, s, at):
    """Vertical page dots on the right edge: Beranda, Jadwal, Setelan."""
    x = s.w - 16 if s.shape == "gt" else s.w - 14
    return "".join(R(x - 3, s.h / 2 - 26 + i * 18, 6, 16 if i == at else 6, p.gold if i == at else p.mist, 3, op=1 if i == at else 0.5)
                   for i in range(3))


def switch(p, x, y, on):
    if on:
        return R(x, y, 52, 30, p.gold, 15) + f'<circle cx="{x + 37}" cy="{y + 15}" r="11" fill="{BLACK}"/>'
    return R(x + 1, y + 1, 50, 28, r=14, stroke=p.mist, sw=2) + f'<circle cx="{x + 15}" cy="{y + 15}" r="9" fill="{p.mist}"/>'


def row(p, s, y, ic, label, value=None, sw=None, chev=False, active=False, h=64, phone=False):
    x = s.cx - s.row / 2
    out = R(x + 1.5, y + 1.5, s.row - 3, h - 3, p.surface, h / 2, p.gold, 3) if active else R(x, y, s.row, h, p.surface, h / 2)
    tx = x + 24
    if ic:
        out += icon(ic, x + 20, y + h / 2 - 14, p.gold)
        tx = x + 62
    if phone:  # set in the phone app: dimmed, no control, a phone glyph instead
        out += T(tx, y + 28, label, 21, p.ivory, weight=500, op=0.7) + T(tx, y + 50, value, 17, p.mist)
        out += icon("phone", x + s.row - 48, y + h / 2 - 14, p.mist, 1, 2)
    elif value:
        out += T(tx, y + 28, label, 21, p.ivory, weight=500) + T(tx, y + 50, value, 17, p.gold)
    else:
        out += T(tx, y + h / 2 + 7, label, 21, p.ivory, weight=500)
    if sw is not None:
        out += switch(p, x + s.row - 72, y + h / 2 - 15, sw)
    if chev:
        r = x + s.row - 26
        out += f'<path d="M{r - 6},{y + h / 2 - 10} l9,10 l-9,10" fill="none" stroke="{p.mist}" stroke-width="2.6" stroke-linecap="round" stroke-linejoin="round"/>'
    return out


# ---------------------------------------------------------------- 1. Beranda

def home(s, p):
    cx, y = s.cx, s.y
    b = mihrab(p, cx - 150, y(146), 300, 284, 2, floor=284 * 600 / 300)
    b = b.replace(f'fill="{p.surface}"', f'fill="{p.surface}" fill-opacity="0.55"', 1)
    b += T(cx, y(96), "14:21", 44, p.ivory, "middle", 600, SERIF)
    b += T(cx, y(126), "Sab, 14 Nov  ·  4 Jum. Akhir 1448", 18, p.mist, "middle")
    b += T(cx, y(214), "SHALAT BERIKUTNYA", 15, p.mist, "middle", 500, ls=0.12)
    b += T(cx, y(274), NEXT, 62, p.gold, "middle", 700, SERIF)
    b += T(cx, y(340), "0:38:12", 58, p.ivory, "middle", 400, SERIF)
    b += T(cx, y(374), "Adzan 15:00  ·  perkiraan", 17, p.mist, "middle")
    b += icon("chev_down", cx - 14, y(398), p.mist, 1, 2.4)
    return svg(s, b + pager(p, s, 0))


# ---------------------------------------------------------------- 2. Jadwal hari ini

def times(s, p):
    cx, y = s.cx, s.y
    b = T(cx, y(68), "Jadwal hari ini", 22, p.ivory, "middle", 600, SERIF)
    x, w, h = cx - s.row / 2, s.row, 46
    for i, (name, at) in enumerate(TIMES):
        ry = y(88 + i * 52)
        nxt, past = name == NEXT, i < 3
        c = p.gold if nxt else (p.mist if past else p.ivory)
        if nxt:
            b += R(x + 1.5, ry + 1.5, w - 3, h - 3, p.surface, h / 2, p.gold, 3)
            b += T(x + 112, ry + 29, "BERIKUT", 12, p.gold, weight=600, ls=0.12)
        elif not past:
            b += R(x, ry, w, h, p.surface, h / 2)
        b += T(x + 24, ry + 30, name, 20, c, weight=600 if nxt else 400)
        b += T(x + w - 24, ry + 31, at, 22, c, "end", 600 if nxt else 400)
    b += T(cx, y(420), "Perkiraan  ·  Kota Bandung", 15, p.mist, "middle")
    return svg(s, b + pager(p, s, 1))


# ---------------------------------------------------------------- 3. Setelan

def settings(s, p):
    cx, y = s.cx, s.y
    b = T(cx, y(68), "Setelan", 24, p.ivory, "middle", 600, SERIF)
    b += row(p, s, y(90), "bell", "Adzan otomatis", "Atur di ponsel", phone=True)
    b += row(p, s, y(162), "alarm", "Pengingat", "Atur di ponsel", phone=True)
    b += row(p, s, y(234), "palette", "Tema warna", "Kiswah", chev=True)
    b += row(p, s, y(306), "pin", "Kota", "Kota Bandung", chev=True)
    b += T(cx, y(410), "Getar adzan dari notifikasi ponsel", 14, p.mist, "middle")
    return svg(s, b + pager(p, s, 2))


# ---------------------------------------------------------------- 4. Pilih kota

def city(s, p):
    cx, y = s.cx, s.y
    b = T(cx, y(68), "Kota", 24, p.ivory, "middle", 600, SERIF)
    b += T(cx, y(96), "PILIH PROVINSI", 13, p.mist, "middle", 500, ls=0.12)
    for i, name in enumerate(["DKI Jakarta", "Jawa Barat", "Jawa Tengah", "Jawa Timur"]):
        b += row(p, s, y(112 + i * 60), None, name, chev=True, active=name == "Jawa Barat", h=52)
    b += T(cx, y(410), "Kota terpilih: Kota Bandung", 14, p.mist, "middle")
    return svg(s, b)


def backdrop(p):
    """The tile alone, 480x480, for the watch app's background image (common/images/tile-*.png); both shapes show its centre."""
    s = S("gt")
    s.w = s.h = 480
    s.cx = 240
    q = P(p.name)
    q.ground = BLACK
    lines = pattern(q, 480, 480, 120.0).replace('stroke-width="4"', 'stroke-width="2"').replace('stroke-width="8"', 'stroke-width="4"')
    lines = lines.replace('stroke-opacity="0.09"', 'stroke-opacity="0.34"')
    return (f'<svg xmlns="http://www.w3.org/2000/svg" width="480" height="480" viewBox="0 0 480 480">'
            f'<defs><radialGradient id="hush"><stop offset="0" stop-color="{BLACK}" stop-opacity="0.85"/>'
            f'<stop offset="0.5" stop-color="{BLACK}" stop-opacity="0.6"/><stop offset="1" stop-color="{BLACK}" stop-opacity="0"/></radialGradient></defs>'
            f'<rect width="480" height="480" fill="{BLACK}"/>{lines}'
            f'<ellipse cx="240" cy="240" rx="{466 * 0.48}" ry="{466 * 0.48}" fill="url(#hush)"/></svg>')


SCREENS = [("1-beranda", home), ("2-jadwal", times), ("3-setelan", settings), ("4-kota", city)]

if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    p = P("Kiswah")
    for prefix, TILE in [("", None), ("tile-", p)]:
        for shape in SHAPES:
            for name, fn in SCREENS:
                open(os.path.join(OUT, f"{prefix}{shape}-{name}.svg"), "w", encoding="utf-8").write(fn(S(shape), p))
                print(f"{prefix}{shape}-{name}")
    for name in ("Kiswah", "Teal Iznik"):  # the only two ornament colours (gold, teal)
        open(os.path.join(OUT, f"backdrop-{'teal' if name == 'Teal Iznik' else 'gold'}.svg"), "w", encoding="utf-8").write(backdrop(P(name)))
