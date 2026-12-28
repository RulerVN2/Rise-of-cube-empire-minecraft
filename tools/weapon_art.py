"""
16x16 weapon drawing in Spartan Weaponry style: slim (1 pixel shaft, 2 pixel blade, small spearhead),
muted colours (dull iron grey, dark brown, red brown wrapping, dull gold), dark outlines by material, few highlights.
Used by gen_textures.py.

Convention: weapons drawn along the diagonal x + y = 15, butt bottom left (0,15), point top right (15,0).
Light from top left: pixels with smaller k = x + y are lighter.
"""
from PIL import Image


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def ramp(*hs):
    return [hexc(h) for h in hs]


# ---------------------------------------------------------------- palette (0 = lightest)
STEEL = ramp("eeeef0", "cfcfd6", "a7a7b1", "7b7b87", "53535f", "353541")
IRON = ramp("c9c9d0", "a0a0ab", "787884", "595965", "3e3e49", "292933")
GOLD = ramp("f2e08a", "d6bc50", "ab923a", "7e6b2a", "55481a")
BRONZE = ramp("e0b078", "c0804a", "98602f", "70441e", "4a2a10")
WOOD = ramp("a37d4a", "80592e", "5f4120", "432b13", "2c1a08")
DARKWOOD = ramp("86643c", "654626", "493117", "33210d", "20140a")
LEATHER = ramp("b8663c", "94502b", "6e3a1e", "4a2412", "2e150a")      # red brown wrapping
CREAM = ramp("f4eed8", "ddd3b0", "b9ad88", "8c8260", "625a40")
HORN = ramp("e6d1a0", "c9aa70", "a6824a", "7e5c30", "553c1c")
RED = ramp("e0605a", "bc3a38", "922628", "651a1e")
RUBY = ramp("f9b0b0", "dc4444", "a62020", "6e1010")
SAPPH = ramp("c0defa", "5c9eec", "2c64c8", "1a3c88")
STRING = ramp("f2f0e4", "d6d4c6", "aeac9e")
WHITE = hexc("fcfcff")

OUTLINE_BASE = (20, 16, 26)


# ---------------------------------------------------------------- canvas
class Sprite:
    def __init__(self):
        self.p = {}

    def px(self, x, y, c):
        if 0 <= x < 16 and 0 <= y < 16:
            self.p[(x, y)] = c

    def d(self, x, k, c):
        """Pixel on diagonal x + y = k (k = 15: main axis, smaller: toward top left)."""
        self.px(x, k - x, c)

    def done(self):
        img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for (x, y), c in self.p.items():
            img.putpixel((x, y), c)
        outline(img)
        return img


def outline(img):
    """Selective outline: outline colour = adjacent pixel darkened (metal -> blue black, wood -> brown black...)."""
    src = img.copy()
    W, H = img.size
    for y in range(H):
        for x in range(W):
            if src.getpixel((x, y))[3]:
                continue
            nb = []
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < W and 0 <= ny < H and src.getpixel((nx, ny))[3]:
                    nb.append(src.getpixel((nx, ny)))
            if not nb:
                continue
            r = sum(c[0] for c in nb) / len(nb)
            g = sum(c[1] for c in nb) / len(nb)
            b = sum(c[2] for c in nb) / len(nb)
            img.putpixel((x, y), (int(r * 0.26 + OUTLINE_BASE[0] * 0.74),
                                  int(g * 0.26 + OUTLINE_BASE[1] * 0.74),
                                  int(b * 0.26 + OUTLINE_BASE[2] * 0.74), 255))


# ---------------------------------------------------------------- parts
def section_idx(o, lo, hi):
    """Ramp tone for position o of section [lo..hi]: light top left edge, dark bottom right edge."""
    if lo == hi:
        return 1
    if o == lo:
        return 1
    if o == hi:
        return 3
    return 2


def blade(s, x0, x1, offs=(-1, 0), rp=STEEL, fuller=None, sparkle=(), tip=1, inlay=None):
    """Slim sword blade: section offs = (lo, hi) pixels around axis k = 15; tapered point; fuller; highlight."""
    lo, hi = offs
    for x in range(x0, x1 + 1):
        l2, h2 = lo, hi
        if x == x1:
            l2 = h2 = 0 if lo <= 0 <= hi else lo          # 1 pixel point
        elif x > x1 - tip:
            h2 = max(lo, hi - 1)                           # taper: drop the bottom right edge
        for o in range(l2, h2 + 1):
            idx = 0 if x == x1 else section_idx(o, l2, h2)
            if fuller and fuller[0] <= x <= fuller[1] and x < x1 - 1 and hi - lo >= 1 and o == hi:
                if inlay:
                    s.d(x, 15 + o, inlay[1] if x % 2 else inlay[2])
                    continue
                idx = 4
            s.d(x, 15 + o, rp[idx])
        if x in sparkle and lo <= -1 and x < x1:
            s.d(x, 15 + lo, rp[0])


def guard(s, cx, n, rp=IRON, curve=0, gem=None, thick=1, tips=None):
    """Thin crossguard perpendicular to the blade; curve = pixels bent toward the point at both ends; tips = end colour ramp."""
    cy = 15 - cx
    for i in range(-n, n + 1):
        side = i / max(1, n)
        for layer in range(thick):
            x, y = cx + i + layer, cy + i - layer
            idx = 1 if side < -0.34 else (2 if side < 0.34 else 3)
            s.px(x, y, rp[idx])
        if abs(i) == n:
            if tips:
                s.px(cx + i, cy + i, tips[1 if i < 0 else 2])
            for c in range(curve):
                s.px(cx + i + thick + c, cy + i - thick - c, (tips or rp)[1 if i < 0 else 3])
    if gem:
        s.px(cx, cy, gem[1])


def grip(s, x0, x1, rp=LEATHER, width=1, cord=None):
    for x in range(x0, x1 + 1):
        a = (x - x0) % 2 == 0
        s.d(x, 15, rp[1] if a else rp[2])
        if width >= 2:
            s.d(x, 16, rp[3])
        if cord and a:
            s.d(x, 15, cord[2])


def pommel(s, x, rp=IRON, gem=None, size=1):
    s.d(x, 15, gem[1] if gem else rp[1])
    if size >= 2:
        s.d(x, 14, gem[0] if gem else rp[0])
        s.d(x, 16, rp[3])


GRAIN = [1, 1, 2, 1, 2, 1, 1, 2]


def shaft(s, x0, x1, rp=WOOD, w=1, stripes=None, wraps=()):
    """Slim wooden shaft: w = 1 (spear, pike...) or 2 (lance). wraps = (a, b) segments of red brown cord."""
    for x in range(x0, x1 + 1):
        r = stripes if (stripes and (x // 2) % 2 == 0) else rp
        wrapped = any(a <= x <= b for a, b in wraps)
        if wrapped:
            s.d(x, 15, LEATHER[1] if x % 2 == 0 else LEATHER[2])
            if w >= 2:
                s.d(x, 16, LEATHER[3])
        else:
            s.d(x, 15, r[GRAIN[x % len(GRAIN)]])
            if w >= 2:
                s.d(x, 14, r[0])
                s.d(x, 16, r[3])


def band(s, x, rp=GOLD, wide=False):
    """Band around the shaft (slightly wider)."""
    s.d(x, 15, rp[1])
    if wide:
        s.d(x, 14, rp[0]); s.d(x, 16, rp[2])


def langets(s, x0, x1, rp=IRON):
    """Thin metal langets along the shaft holding the spearhead."""
    for x in range(x0, x1 + 1):
        s.d(x, 14, rp[1])
        s.d(x, 15, rp[2])


def head(s, x0, cols, rp=STEEL):
    """Spearhead: cols[i] = (lo, hi) width at x0 + i (last column is the point)."""
    for i, (lo, hi) in enumerate(cols):
        x = x0 + i
        for o in range(lo, hi + 1):
            idx = section_idx(o, lo, hi)
            if i == len(cols) - 1:
                idx = 0
            s.d(x, 15 + o, rp[idx])


def disc(s, cx, r=1, rp=IRON, rivet=None):
    """Vamplate around the axis, radius r pixels."""
    cy = 15 - cx
    for dx in range(-r, r + 1):
        for dy in range(-r, r + 1):
            if dx * dx + dy * dy > r * r + 1:
                continue
            t = dx + dy
            idx = 1 if t < 0 else (2 if t == 0 else 3)
            s.px(cx + dx, cy + dy, rp[idx])
    if rivet:
        s.px(cx, cy, rivet)


def flag(s, pts, rp=RED):
    for (x, y, i) in pts:
        s.px(x, y, rp[i])


# ================================================================ SWORDS
def make_mace_militia():
    """Militia: spiked wooden club, big head with iron bands, studded/iron spikes."""
    s = Sprite()
    shaft(s, 0, 8, wraps=((2, 4),))
    cols = {9: (-1, 1), 10: (-2, 2), 11: (-2, 2), 12: (-2, 2), 13: (-1, 1)}
    for x, (lo, hi) in cols.items():                         # wooden club head: light top left, dark bottom right
        for o in range(lo, hi + 1):
            t = (o - lo) / max(1, hi - lo)
            s.d(x, 15 + o, WOOD[0 if t < 0.25 else (1 if t < 0.55 else (2 if t < 0.85 else 3))])
    for x in (9, 13):                                        # two iron bands
        lo, hi = cols[x]
        for o in range(lo, hi + 1):
            s.d(x, 15 + o, IRON[1 if o <= 0 else 3])
    for (x, o) in ((11, -1), (12, 1), (10, 1)):              # studs on the head
        s.d(x, 15 + o, STEEL[1])
    for (x, k) in ((11, 12), (12, 12), (10, 18), (11, 18), (12, 18), (10, 12)):   # spikes on both sides
        s.d(x, k, STEEL[2] if k < 15 else IRON[2])
    s.d(14, 15, IRON[1]); s.d(15, 15, STEEL[0])              # spikes on the end
    return s.done()


def make_sword_maa():
    s = Sprite()
    blade(s, 6, 13, offs=(-1, 0), fuller=(7, 11))
    grip(s, 3, 4)
    guard(s, 5, 3, rp=IRON, tips=BRONZE)
    pommel(s, 2, rp=BRONZE, size=2)
    return s.done()


def make_sword_long():
    s = Sprite()
    blade(s, 6, 14, offs=(-1, 0), fuller=(7, 12), sparkle=(10,))
    grip(s, 3, 4)
    guard(s, 5, 3, rp=IRON, curve=1)
    pommel(s, 2, rp=GOLD, size=2)
    pommel(s, 1, rp=GOLD)
    return s.done()


def make_sword_knight():
    s = Sprite()
    blade(s, 6, 13, offs=(-1, 0), fuller=(7, 11), sparkle=(9,))
    grip(s, 3, 4, cord=GOLD)
    guard(s, 5, 3, rp=GOLD, curve=1, gem=SAPPH)
    pommel(s, 2, rp=GOLD, gem=SAPPH, size=2)
    return s.done()


def make_sword_two_handed():
    s = Sprite()
    blade(s, 7, 15, offs=(-1, 1), fuller=(8, 13), sparkle=(10, 12), tip=2)
    grip(s, 2, 5, width=2)
    guard(s, 6, 3, rp=IRON, curve=1, thick=2)
    pommel(s, 1, rp=IRON, size=2)
    s.d(0, 15, IRON[3])
    return s.done()


def make_sword_dirk():
    """Highlander's short sword: broad short blade, small guard, brown leather grip, bronze pommel."""
    s = Sprite()
    blade(s, 5, 11, offs=(-1, 1), fuller=(6, 9), sparkle=(8,), tip=2)
    grip(s, 1, 3, width=1, cord=GOLD)
    guard(s, 4, 3, rp=BRONZE if "BRONZE" in globals() else IRON, curve=0, thick=1)
    pommel(s, 0, rp=IRON, size=1)
    return s.done()


def make_sword_champion():
    s = Sprite()
    blade(s, 7, 15, offs=(-1, 1), fuller=(8, 14), sparkle=(10, 13), tip=2, inlay=(None, GOLD[1], GOLD[3]))
    grip(s, 2, 5, width=2, cord=GOLD)
    guard(s, 6, 4, rp=GOLD, curve=2, thick=2, gem=RUBY)
    pommel(s, 1, rp=GOLD, gem=SAPPH, size=2)
    s.d(0, 15, GOLD[3])
    return s.done()


def make_axe_woad(elite=False):
    """Woad Raider's Celtic war axe: leather wrapped haft, broad crescent blade with a "beard"; Elite adds a gold band + two bigger blades."""
    s = Sprite()
    shaft(s, 0, 11, rp=DARKWOOD if elite else WOOD, wraps=((1, 4),))
    band(s, 11, rp=GOLD if elite else IRON)
    up = {9: (11, 12, 13, 14), 10: (9, 10, 11, 12, 13, 14), 11: (8, 9, 10, 11, 12, 13), 12: (8, 9, 10, 11, 12), 13: (9, 10, 11)}
    for x, ks in up.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[1] if j == 0 else (STEEL[2] if j < len(ks) - 1 else STEEL[3]))
    low = {9: (16, 17), 10: (16, 17, 18), 11: (16, 17, 18), 12: (17, 18)}
    for x, ks in low.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[2] if j == 0 else STEEL[3])
    s.d(11, 14, IRON[3]); s.d(12, 15, GOLD[2] if elite else IRON[2])
    if elite:
        s.d(10, 15, GOLD[1]); s.d(12, 14, GOLD[3])
    return s.done()


def make_axe_dane(elite=False):
    """Varangian Guard's two handed Dane axe: long leather wrapped haft, broad crescent blade; Elite adds gold band and bigger blade."""
    s = Sprite()
    shaft(s, 0, 13, rp=DARKWOOD if elite else WOOD, wraps=((1, 4),))
    band(s, 12, rp=GOLD if elite else IRON)
    up = {10: (12, 13, 14, 15), 11: (10, 11, 12, 13, 14, 15), 12: (9, 10, 11, 12, 13, 14), 13: (9, 10, 11, 12, 13), 14: (10, 11, 12)}
    for x, ks in up.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[1] if j == 0 else (STEEL[2] if j < len(ks) - 1 else STEEL[3]))
    low = {10: (16, 17), 11: (16, 17, 18), 12: (16, 17, 18), 13: (17, 18)}
    for x, ks in low.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[2] if j == 0 else STEEL[3])
    s.d(12, 15, IRON[3]); s.d(13, 15, GOLD[2] if elite else IRON[2])
    if elite:
        s.d(11, 16, GOLD[1]); s.d(13, 14, GOLD[3])
    return s.done()


def make_axe_dane_elite():
    return make_axe_dane(True)


def make_axe_woad_elite():
    return make_axe_woad(True)


# ================================================================ SPEARS / LANCES / AXES
LEAF = [(-1, 0), (-1, 1), (-1, 0), (0, 0)]


def make_spear():
    s = Sprite()
    shaft(s, 0, 11, wraps=((5, 7),))
    band(s, 11, rp=IRON)
    head(s, 12, LEAF, rp=IRON)
    return s.done()


def make_pike():
    s = Sprite()
    shaft(s, 0, 12, rp=DARKWOOD, wraps=((4, 6),))
    langets(s, 9, 12)
    head(s, 13, [(-1, 0), (0, 0), (0, 0)], rp=STEEL)
    return s.done()


def make_halberd():
    s = Sprite()
    shaft(s, 0, 11, rp=DARKWOOD, wraps=((3, 5),))
    langets(s, 8, 11)
    head(s, 12, [(0, 0), (0, 0), (0, 0), (0, 0)], rp=STEEL)           # point on top
    # axe blade top left: column x -> k values from outside (light) to inside (dark)
    cols = {9: (12, 13, 14), 10: (10, 11, 12, 14), 11: (11, 12, 13)}
    for x, ks in cols.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[1] if j == 0 else (STEEL[2] if j < len(ks) - 1 else STEEL[3]))
    s.d(10, 13, IRON[3])                                               # gap between blade and haft
    for (x, k, i) in ((11, 16, 2), (12, 17, 3)):                       # back hook
        s.d(x, k, IRON[i])
    return s.done()


def make_axe_throw(elite):
    """Throwing Axeman's throwing axe: short leather wrapped haft, broad crescent blade; Elite has two blades + gold band."""
    s = Sprite()
    shaft(s, 0, 10, rp=DARKWOOD if elite else WOOD, wraps=((2, 4),))
    band(s, 10, rp=GOLD if elite else IRON)
    up = {8: (11, 12, 13, 14), 9: (9, 10, 11, 12, 13), 10: (8, 9, 10, 11, 13), 11: (9, 10, 11, 12)}
    for x, ks in up.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[1] if j == 0 else (STEEL[2] if j < len(ks) - 1 else STEEL[3]))
    s.d(10, 12, IRON[3])
    low = {9: (16, 17), 10: (16, 17, 18), 11: (17, 18)} if elite else {10: (16, 17), 11: (17,)}
    for x, ks in low.items():
        for j, k in enumerate(ks):
            s.d(x, k, STEEL[2] if j == 0 else STEEL[3])
    s.d(12, 15, GOLD[2] if elite else IRON[2])
    return s.done()


def make_axe_throw_plain():
    return make_axe_throw(False)


def make_axe_throw_elite():
    return make_axe_throw(True)


def make_lance():
    """Scout Cavalry's light lance: red pennant, small vamplate."""
    s = Sprite()
    shaft(s, 0, 12, w=2)
    disc(s, 3, r=1, rp=BRONZE)
    head(s, 13, [(-1, 0), (0, 0), (0, 0)], rp=STEEL)
    band(s, 12, rp=IRON)
    flag(s, [(11, 4, 0), (10, 4, 1), (9, 4, 1), (8, 4, 2), (11, 3, 2), (10, 3, 2), (9, 3, 3)], RED)
    return s.done()


def make_lance_knight():
    """Knight's lance: cream-wood stripes, steel vamplate."""
    s = Sprite()
    shaft(s, 0, 11, w=2, stripes=CREAM)
    disc(s, 4, r=2, rp=IRON, rivet=GOLD[1])
    head(s, 12, [(-1, 0), (-1, 1), (0, 0), (0, 0)], rp=STEEL)
    band(s, 11, rp=GOLD)
    return s.done()


def make_lance_long():
    """Steppe long lance: slim shaft, long point, red-white pennant."""
    s = Sprite()
    shaft(s, 0, 12, wraps=((3, 5),))
    band(s, 12, rp=IRON)
    head(s, 13, [(0, 0), (-1, 0), (0, 0)], rp=STEEL)
    flag(s, [(10, 4, 1), (9, 4, 1), (8, 4, 2), (7, 4, 3)], RED)
    for (x, y) in ((10, 3), (9, 3), (8, 3)):
        s.px(x, y, CREAM[x - 8])
    return s.done()


def make_lance_paladin():
    """Paladin lance: cream-wood stripes, gold vamplate with ruby, gold band, red-gold pennant."""
    s = Sprite()
    shaft(s, 0, 11, w=2, stripes=CREAM)
    disc(s, 3, r=1, rp=GOLD, rivet=RUBY[1])
    band(s, 7, rp=GOLD)
    band(s, 11, rp=GOLD, wide=True)
    head(s, 12, [(-1, 0), (-1, 1), (-1, 0), (0, 0)], rp=STEEL)
    flag(s, [(10, 4, 0), (9, 4, 1), (8, 4, 1), (7, 4, 2), (10, 3, 1), (9, 3, 2), (8, 3, 3)], RED)
    for x, i in ((10, 1), (9, 1), (8, 2)):
        s.px(x, 5, GOLD[i])
    return s.done()


def make_sword_cata():
    """Cataphract sword: straight bronze gold blade, straight gold guard."""
    s = Sprite()
    blade(s, 6, 14, offs=(-1, 0), rp=GOLD, fuller=(7, 12), sparkle=(10,))
    grip(s, 3, 4, cord=BRONZE)
    guard(s, 5, 3, rp=GOLD, curve=0)
    pommel(s, 2, rp=GOLD, size=2)
    return s.done()


def make_sword_cata_elite():
    """Elite Cataphract sword: long steel blade, curved gold guard, green gem pommel."""
    s = Sprite()
    blade(s, 6, 15, offs=(-1, 0), fuller=(7, 13), sparkle=(9, 12), inlay=(None, GOLD[1], GOLD[3]))
    grip(s, 3, 4, cord=GOLD)
    guard(s, 5, 4, rp=GOLD, curve=1, gem=SAPPH)
    pommel(s, 2, rp=GOLD, gem=SAPPH, size=2)
    return s.done()


def make_sword_light():
    """Light Cavalry sword: straight steel blade, gold cross guard."""
    s = Sprite()
    blade(s, 6, 14, offs=(-1, 0), fuller=(7, 11), sparkle=(10,))
    grip(s, 3, 4, cord=LEATHER)
    guard(s, 5, 4, rp=GOLD, curve=0)
    pommel(s, 2, rp=GOLD, size=2)
    return s.done()


def make_sword_cavalier():
    """Cavalier sword: broad fullered blade, curved gold guard, gold pommel."""
    s = Sprite()
    blade(s, 6, 14, offs=(-1, 0), fuller=(7, 12), sparkle=(9, 12))
    grip(s, 3, 4, cord=GOLD)
    guard(s, 5, 4, rp=GOLD, curve=1)
    pommel(s, 2, rp=GOLD, size=2)
    return s.done()


def make_sword_paladin():
    """Paladin sword: ornate knightly sword, curved gold guard with ruby, sapphire pommel."""
    s = Sprite()
    blade(s, 6, 14, offs=(-1, 0), fuller=(7, 12), sparkle=(9, 12), inlay=(None, GOLD[1], GOLD[3]))
    grip(s, 3, 4, cord=GOLD)
    guard(s, 5, 4, rp=GOLD, curve=2, gem=RUBY)
    pommel(s, 2, rp=GOLD, gem=SAPPH, size=2)
    s.d(1, 15, GOLD[3])
    return s.done()


def make_sword_hussar():
    """Hussar sword: slim straight light cavalry sword, bronze guard, leather grip."""
    s = Sprite()
    blade(s, 6, 14, offs=(-1, 0), fuller=(7, 11), sparkle=(10,))
    grip(s, 3, 4, cord=BRONZE)
    guard(s, 5, 3, rp=BRONZE, curve=1)
    pommel(s, 2, rp=BRONZE, size=2)
    return s.done()


def scimitar(heavy):
    """Camel Rider's curved sword: blade curving toward bottom right, small guard, leather wrapped grip."""
    s = Sprite()
    x0, x1 = 6, (15 if heavy else 14)
    bend = 3.2 if heavy else 2.6
    for x in range(x0, x1 + 1):
        t = (x - x0) / (x1 - x0)
        c = 15 + round(bend * t * t)                      # blade axis curving
        if x == x1:
            s.d(x, c, STEEL[0])
            continue
        tail = 1 if x > x1 - 2 else 0                     # clipped point: trim the dark edge
        s.d(x, c - 1, STEEL[1] if x % 4 else STEEL[0])    # light spine/edge top left
        s.d(x, c, STEEL[2])
        if heavy and not tail and 8 <= x <= 12:
            s.d(x, c + 1, STEEL[3])                        # broad belly
        elif not tail and x >= x0 + 1:
            s.d(x, c + 1, STEEL[4] if not heavy else STEEL[3])
    if heavy:                                              # gold engraving on the blade
        for x in (8, 10, 12):
            s.d(x, 15 + round(bend * ((x - x0) / (x1 - x0)) ** 2), GOLD[2])
    grip(s, 3, 4, cord=GOLD if heavy else None)
    guard(s, 5, 2, rp=GOLD if heavy else BRONZE, curve=1, gem=RUBY if heavy else None)
    pommel(s, 2, rp=GOLD if heavy else BRONZE, size=2)
    return s.done()


def make_scimitar_camel():
    return scimitar(False)


def make_scimitar_camel_heavy():
    return scimitar(True)


def make_lance_steppe_elite():
    """Elite Steppe Lancer lance: long slim shaft, long point, two red-black horsehair tails, grip bands."""
    s = Sprite()
    shaft(s, 0, 12, wraps=((2, 4), (6, 7)))
    band(s, 12, rp=GOLD)
    head(s, 13, [(0, 0), (-1, 0), (0, 0)], rp=STEEL)
    flag(s, [(11, 4, 0), (10, 4, 1), (9, 4, 1), (8, 4, 2), (7, 4, 3), (6, 4, 3),
             (11, 3, 2), (10, 3, 3), (9, 3, 3), (8, 3, 3)], RED)
    for x, i in ((11, 5), (10, 4), (9, 4), (8, 4)):
        s.px(x, 5, IRON[i])
    return s.done()


def make_fire_lance(elite):
    """Fire Lancer: long spear with a green painted powder tube with white bands, bronze tip; Elite: gold bands, red tassel, steel tip."""
    s = Sprite()
    shaft(s, 0, 9, rp=DARKWOOD, wraps=((2, 3), (6, 6)))
    for x in range(8, 14):                                    # fire tube: 3 pixels thick, blue green
        for o, i in ((-1, 0), (0, 1), (1, 3)):
            s.d(x, 15 + o, SAPPH[i])
    for x in (9, 12):                                         # bands around the tube
        for o in (-1, 0, 1):
            s.d(x, 15 + o, GOLD[1 + (o + 1) // 2] if elite else CREAM[1 + (o + 1) // 2])
    s.d(14, 15, GOLD[2] if elite else IRON[1])                # tube mouth
    head(s, 14, [(0, 0), (0, 0)] if elite else [(-1, 0), (0, 0)], rp=STEEL if elite else BRONZE)
    for x, k, c in ((7, 17, RED[1] if elite else STRING[1]), (6, 18, RED[2] if elite else STRING[2]), (5, 17, RED[3] if elite else STRING[2])):
        s.d(x, k, c)                                          # dangling tassels
    return s.done()


def make_fire_lance_plain():
    return make_fire_lance(False)


def make_fire_lance_elite():
    return make_fire_lance(True)


def make_javelin():
    s = Sprite()
    shaft(s, 3, 12, wraps=((6, 8),))
    head(s, 13, [(-1, 0), (0, 0), (0, 0)], rp=IRON)
    flag(s, [(1, 13, 1), (2, 12, 1), (2, 14, 2), (3, 13, 2), (1, 14, 2), (2, 13, 0)], CREAM)
    s.px(1, 15, RED[1]); s.px(2, 14, RED[2]); s.px(3, 12, RED[1])
    return s.done()


def make_javelin_elite():
    s = Sprite()
    shaft(s, 2, 11, wraps=((5, 7),))
    band(s, 4, rp=GOLD); band(s, 8, rp=GOLD); band(s, 11, rp=GOLD)
    head(s, 12, [(-1, 0), (-1, 1), (0, 0), (0, 0)], rp=STEEL)
    flag(s, [(1, 13, 1), (2, 12, 1), (1, 15, 2), (2, 14, 2), (3, 11, 1), (0, 14, 2)], CREAM)
    s.px(1, 14, RED[1]); s.px(2, 13, RED[2]); s.px(3, 12, RED[1])
    return s.done()


# ================================================================ HANDGUNS (Rocket Soldier)
def make_huohu_gun():
    """Huo Hu Gunner: short barrelled fire tiger gun with wide flared mouth, red painted stock, two bronze bands ('tiger gun' firing shrapnel)."""
    s = Sprite()
    for x in range(0, 6):                                    # straight long red stock
        s.d(x, 15, RED[1 if x % 2 else 0])
        s.d(x, 16, RED[2])
    s.d(0, 14, RED[1]); s.d(1, 14, RED[0]); s.d(1, 17, RED[3]); s.d(2, 17, RED[3])
    s.d(6, 15, IRON[2]); s.d(6, 16, IRON[4]); s.d(6, 14, IRON[1]); s.d(6, 13, STEEL[2])   # lock box
    for x in range(7, 12):                                   # short iron barrel, 3 pixels thick
        s.d(x, 14, IRON[1 if x % 3 else 0])
        s.d(x, 15, IRON[2])
        s.d(x, 16, IRON[4])
    for x in (8, 10):
        s.d(x, 14, GOLD[0]); s.d(x, 15, GOLD[1]); s.d(x, 16, GOLD[3])
    for k, i2 in ((12, 2), (13, 1), (14, 0), (15, 2), (16, 3), (17, 4), (18, 4)):     # 7 pixel wide flared mouth
        s.d(12, k, IRON[i2])
    for k in (13, 14, 15, 16, 17):
        s.d(13, k, IRON[1] if k in (13, 14) else IRON[4])
    s.d(13, 15, hexc("1c1620"))
    s.d(14, 15, IRON[2])
    return s.done()


def make_hand_cannon():
    s = Sprite()
    # wooden gun stock
    for x in range(0, 5):
        s.d(x, 15, DARKWOOD[1 if x % 2 else 2])
        s.d(x, 16, DARKWOOD[3])
    s.d(0, 14, DARKWOOD[1]); s.d(1, 14, DARKWOOD[0])
    s.d(1, 17, DARKWOOD[4]); s.d(2, 17, DARKWOOD[3])
    # lock + hammer
    s.d(5, 15, IRON[2]); s.d(5, 16, IRON[4]); s.d(6, 16, IRON[3]); s.d(5, 14, IRON[1])
    s.d(5, 13, STEEL[2]); s.d(4, 13, IRON[3])
    s.d(6, 17, IRON[4])                                      # trigger
    # barrel: dark iron, two bronze bands, flared muzzle
    for x in range(6, 13):
        s.d(x, 14, IRON[1 if x % 3 else 0])
        s.d(x, 15, IRON[2])
        s.d(x, 16, IRON[4])
    for x in (8, 11):
        s.d(x, 14, GOLD[0]); s.d(x, 15, GOLD[1]); s.d(x, 16, GOLD[3])
    for k, i2 in ((13, 1), (14, 0), (15, 2), (16, 3), (17, 4)):
        s.d(13, k, IRON[i2])
    s.d(14, 14, IRON[1]); s.d(14, 15, hexc("1c1620")); s.d(14, 16, IRON[4])
    s.d(15, 15, IRON[2])
    return s.done()


# ================================================================ CUNG
def make_bow(pull, variant="bow"):
    """pull = 0 (rest), 1..3 = draw frames. variant: 'bow' | 'composite' | 'heavy'."""
    s = Sprite()
    half, bulge, curl = {"bow": (9, 7.0, 0.0), "composite": (11, 8.5, 3.5), "heavy": (11, 8.8, 3.8),
                         "long": (12, 5.6, 0.0), "long_elite": (12, 5.9, 0.0),
                         "mangudai": (11, 8.6, 3.6), "mangudai_elite": (11, 8.8, 3.9)}[variant]

    def limb_v(t):
        return -2 + bulge * (1 - t * t) + curl * max(0.0, (abs(t) - 0.5) / 0.5) ** 2

    def put(u, v, col):
        x, y = round((u + v) / 2), round((u - v) / 2)
        s.px(x, y, col)

    tip = limb_v(1)
    nock = tip - [0, 2, 4, 6][pull]
    for seg in ((15 - half, tip, 15, nock), (15, nock, 15 + half, tip)):
        for i in range(0, 41):
            t = i / 40
            put(seg[0] + (seg[2] - seg[0]) * t, seg[1] + (seg[3] - seg[1]) * t, STRING[1])
    n = 220
    for i in range(0, n + 1):
        t = -1 + 2 * i / n
        u, v = 15 + half * t, limb_v(t)
        a = abs(t)
        if a < 0.14:
            col = IRON[2]                                      # metal / grey leather wrapped grip like Spartan
        elif variant == "bow":
            col = WOOD[1] if (i // 9) % 5 else WOOD[2]
            if t < -0.45:
                col = WOOD[0] if (i // 9) % 5 else WOOD[1]
        elif variant == "long":                                # yew longbow, slim straight
            col = WOOD[2] if (i // 8) % 6 else WOOD[1]
            if t < -0.5:
                col = WOOD[1] if (i // 8) % 6 else WOOD[0]
        elif variant == "long_elite":                          # elite longbow: dark wood wrapped in gold
            col = DARKWOOD[2] if t < 0 else DARKWOOD[3]
            if a > 0.3 and (i // 7) % 4 == 0:
                col = GOLD[2]
        elif variant == "mangudai":                            # light recurve bow, gold capped tips
            col = WOOD[0] if t < 0 else WOOD[1]
            if a > 0.3 and (i // 9) % 4 == 0:
                col = HORN[1]
        elif variant == "mangudai_elite":                      # brown bow with green wrapping
            col = WOOD[1] if t < 0 else WOOD[2]
            if a > 0.3 and (i // 8) % 3 == 0:
                col = SAPPH[2]
        elif variant == "composite":
            col = HORN[1] if t < 0 else HORN[2]
        else:
            col = HORN[2] if t < 0 else HORN[3]
            if a > 0.35 and (i // 10) % 3 == 0:
                col = RED[1]
        put(u, v, col)
    for t in (-1, 1):                                          # metal capped tips
        put(15 + half * t, limb_v(t), IRON[1] if variant in ("bow", "long") else GOLD[1])
    if pull:
        for i in range(0, 121):
            v = nock + i * 0.1
            if v > 11:
                break
            put(15, v, STEEL[2] if v > 9.4 else DARKWOOD[0])
        put(14, nock + 1.2, CREAM[1]); put(16, nock + 1.2, RED[1])
        put(15, 10.6, STEEL[1])
    return s.done()


# ================================================================ CROSSBOWS
def make_crossbow(state, variant="crossbow"):
    """state: standby | pulling_0..2 | arrow | firework. variant: crossbow | cranequin | arbalest."""
    s = Sprite()
    pull = {"standby": 4.8, "pulling_0": 4.0, "pulling_1": 2.8, "pulling_2": 1.6,
            "arrow": 1.0, "firework": 1.0}[state]
    half = {"crossbow": 10, "cranequin": 9, "arbalest": 10, "repeater": 9, "repeater_elite": 9}[variant]
    prod = {"crossbow": WOOD, "cranequin": IRON, "arbalest": IRON, "repeater": DARKWOOD, "repeater_elite": DARKWOOD}[variant]
    flex = max(0.0, 6.0 - pull) * 0.05

    def put(u, v, col):
        x, y = round((u + v) / 2), round((u - v) / 2)
        s.px(x, y, col)

    def prod_v(du):
        return 9.0 - 0.03 * du * du - flex * abs(du)

    for i in range(0, 90):                                     # wooden stock
        v = -9.5 + i * 0.2
        put(15, v, DARKWOOD[1] if int(i / 3) % 2 == 0 else DARKWOOD[2])
        put(16, v, DARKWOOD[3])
    for i in range(0, 81):                                     # prod
        du = -half + i * (2 * half) / 80
        put(15 + du, prod_v(du), prod[1] if du < 0 else prod[2])
        put(15 + du, prod_v(du) - 1, prod[3])
    for (du, v) in ((-1, 9.6), (1, 9.6), (0, 10.8), (-1, 10.4), (1, 10.4)):   # stirrup
        put(15 + du, v, IRON[1] if du <= 0 else IRON[3])
    put(15, 7.6, GOLD[1]); put(15, -8.2, GOLD[2])                # bronze rings
    if variant == "arbalest":
        for du in (-6, 6):                                     # bronze bands on the prod
            put(15 + du, prod_v(du), GOLD[1]); put(15 + du, prod_v(du) - 1, GOLD[3])
    put(16, -2.8, STEEL[2]); put(17, -3.2, IRON[3])            # crossbow trigger
    tip = prod_v(half)
    for seg in ((15 - half, tip, 15, pull), (15, pull, 15 + half, tip)):
        for i in range(0, 41):
            t = i / 40
            put(seg[0] + (seg[2] - seg[0]) * t, seg[1] + (seg[3] - seg[1]) * t, STRING[1])
    if state in ("arrow", "firework"):
        for i in range(0, 131):
            v = pull + i * 0.1
            if v > 12.2:
                break
            if state == "arrow":
                put(15, v, STEEL[1] if v > 10.6 else DARKWOOD[0])
            else:
                put(15, v, hexc("e2c040") if v > 11.2 else RED[1])
    if variant in ("repeater", "repeater_elite"):               # Chu Ko Nu: repeating magazine on the stock + lever
        for i in range(0, 9):
            v = -4.0 + i * 0.7
            put(13, v, WOOD[1] if i % 2 == 0 else WOOD[2])
            put(14, v, WOOD[2]); put(12, v, WOOD[3])
        for v in (-4.2, 1.8):
            put(12, v, GOLD[1] if variant == "repeater_elite" else IRON[2]); put(13, v, GOLD[2] if variant == "repeater_elite" else IRON[3])
        put(17, -5.4, IRON[1]); put(18, -6.2, IRON[2])         # lever to draw / load bolts
        if variant == "repeater_elite":
            for du in (-5, 5):
                put(15 + du, prod_v(du), GOLD[1]); put(15 + du, prod_v(du) - 1, GOLD[3])
    if variant == "cranequin":                                 # cranequin crank at the stock end
        for (du, v, col) in ((0, -8, GOLD[1]), (-2, -7, IRON[1]), (2, -7, IRON[3]), (0, -6, IRON[2]),
                             (-2, -9, IRON[2]), (2, -9, IRON[4])):
            put(15 + du, v, col)
    put(15, -1, IRON[1])
    return s.done()


def make_monk_staff():
    """Monk staff: cord wrapped wooden shaft, gold top with a cross."""
    s = Sprite()
    shaft(s, 0, 11, rp=WOOD, wraps=((4, 6),))
    band(s, 10, rp=GOLD)
    s.d(12, 15, GOLD[1]); s.d(13, 15, GOLD[2]); s.d(14, 15, GOLD[1])      # cross axis
    s.d(13, 14, GOLD[0]); s.d(13, 16, GOLD[3])                             # thanh ngang
    return s.done()


def make_smoke_pot():
    """Clay smoke bomb pot: round red brown striped body, narrow neck with wooden stopper, burning fuse with sparks."""
    s = Sprite()
    clay = BRONZE
    cx, cy, R = 7.5, 9.5, 5.2
    for y in range(16):
        for x in range(16):
            dx, dy = x - cx, (y - cy) * 1.05
            if dx * dx + dy * dy <= R * R:
                k = (dx + dy) / (2 * R)                                # light top left, dark bottom right
                idx = 0 if k < -0.45 else 1 if k < -0.05 else 2 if k < 0.35 else 3
                s.px(x, y, clay[idx])
    for x in range(3, 13):                                             # iron band around the belly
        if (x, 9) in s.p: s.px(x, 9, IRON[2])
        if (x, 10) in s.p: s.px(x, 10, IRON[3])
    for (x, y) in ((5, 6), (6, 7), (9, 12), (10, 13)):                 # stripes / firing marks
        if (x, y) in s.p: s.px(x, y, clay[4])
    for x in (6, 7, 8, 9):                                             # neck and mouth
        s.px(x, 4, clay[1]); s.px(x, 3, clay[2])
    s.px(5, 3, clay[3]); s.px(10, 3, clay[3])
    for x in (6, 7, 8, 9):
        s.px(x, 2, WOOD[1] if x < 8 else WOOD[2])                      # wooden stopper
    s.px(8, 1, STRING[1]); s.px(9, 0, STRING[2])                       # fuse
    s.px(10, 0, GOLD[0]); s.px(10, 1, RED[1])                          # spark
    return s.done()


def make_banner():
    """Oriflamme: long wooden pole, gold finial, red banner with gold trim hanging along the pole, forked tail (Frankish royal war banner)."""
    s = Sprite()
    shaft(s, 0, 12, wraps=((3, 4),))
    band(s, 11, rp=GOLD)
    s.d(13, 15, GOLD[1]); s.d(14, 15, GOLD[0])                             # gold pole top
    for x in range(5, 14):
        base = 15 - x
        rows = 4 if x < 11 else 3
        for o in range(1, rows + 1):
            if x <= 6 and o in (2, 3):                                     # forked banner tail
                continue
            c = RED[min(3, o - 1)]
            if o == rows or x == 13:
                c = GOLD[2] if o == rows else GOLD[1]                      # gold trim
            s.px(x, base + o, c)
    s.px(10, 7, GOLD[0]); s.px(9, 8, GOLD[1])                              # gold pattern on the banner
    return s.done()


def make_carnyx():
    """Carnyx: Celtic bronze war horn, long upright tube, animal head mouth on top with red eyes and tongue."""
    s = Sprite()
    for y in range(4, 16):                                                 # upright horn tube
        s.px(7, y, BRONZE[1]); s.px(8, y, BRONZE[2]); s.px(9, y, BRONZE[3])
    for y in (7, 11):                                                      # gold bands on the tube
        s.px(6, y, GOLD[1]); s.px(7, y, GOLD[0]); s.px(8, y, GOLD[1]); s.px(9, y, GOLD[2]); s.px(10, y, GOLD[3])
    for (x, y, c) in ((5, 0, 1), (6, 0, 1), (7, 0, 0), (8, 0, 1), (9, 0, 2), (10, 0, 3), (11, 0, 3),      # animal head: flared mouth
                      (4, 1, 1), (5, 1, 1), (6, 1, 1), (7, 1, 1), (8, 1, 2), (9, 1, 2), (10, 1, 3), (11, 1, 3), (12, 1, 3),
                      (5, 2, 2), (6, 2, 2), (7, 2, 2), (8, 2, 2), (9, 2, 3), (10, 2, 3), (11, 2, 3),
                      (6, 3, 2), (7, 3, 3), (8, 3, 3), (9, 3, 3), (10, 3, 3)):
        s.px(x, y, BRONZE[c])
    s.px(6, 1, RED[0]); s.px(10, 1, RED[1])                                # eye
    s.px(4, 2, RED[1]); s.px(3, 2, RED[2])                                 # tongue
    s.px(7, 15, BRONZE[4]); s.px(8, 15, BRONZE[4])                         # mouthpiece
    return s.done()


BUILDERS = {
    "carnyx": make_carnyx,
    "banner": make_banner,
    "smoke_pot": make_smoke_pot,
    "monk_staff": make_monk_staff,
    "mace_militia": make_mace_militia, "sword_maa": make_sword_maa, "sword_long": make_sword_long,
    "sword_knight": make_sword_knight, "sword_two_handed": make_sword_two_handed,
    "sword_champion": make_sword_champion, "sword_dirk": make_sword_dirk, "axe_woad": make_axe_woad, "axe_woad_elite": make_axe_woad_elite, "axe_dane": make_axe_dane, "axe_dane_elite": make_axe_dane_elite, "spear": make_spear, "pike": make_pike, "halberd": make_halberd,
    "lance": make_lance, "lance_knight": make_lance_knight, "scimitar_camel": make_scimitar_camel,
    "lance_long": make_lance_long, "javelin": make_javelin, "javelin_elite": make_javelin_elite,
    "hand_cannon": make_hand_cannon, "huohu_gun": make_huohu_gun,
    "lance_paladin": make_lance_paladin, "sword_paladin": make_sword_paladin,
    "sword_hussar": make_sword_hussar, "sword_light": make_sword_light, "sword_cavalier": make_sword_cavalier, "sword_cata": make_sword_cata, "sword_cata_elite": make_sword_cata_elite, "axe_throw": make_axe_throw_plain, "axe_throw_elite": make_axe_throw_elite, "scimitar_camel_heavy": make_scimitar_camel_heavy,
    "lance_steppe_elite": make_lance_steppe_elite,
    "fire_lance": make_fire_lance_plain, "fire_lance_elite": make_fire_lance_elite,
}
