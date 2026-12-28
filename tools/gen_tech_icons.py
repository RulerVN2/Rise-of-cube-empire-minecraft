#!/usr/bin/env python3
"""32x32 pixel icons for techs (16x16 grid at 2x): Blacksmith techs (sword / arrow / armour / horse armour / archer hat,
background by group, pips = level), Age ups (flag / tower / crown), and unit upgrades (new unit icon + green up arrow).
Out: assets/aoe2/textures/gui/tech/<id>.png. Run AFTER gen_unit_icons.py. Run: python3 tools/gen_tech_icons.py [--sheet out.png]"""
import os, re, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "gui")
OUT = os.path.join(ASSETS, "tech")
UNITS = os.path.join(ASSETS, "unit")
TECHS_JAVA = os.path.join(HERE, "..", "src", "main", "java", "com", "aoe2mod", "tech", "Techs.java")

INK = (28, 22, 18, 255)
GOLD = (236, 190, 64, 255)
WOOD = (160, 108, 62, 255)
WOOD_D = (110, 72, 40, 255)
WHITE = (240, 242, 248, 255)

# group -> (background colour, id list by level)
GROUPS = {
    "melee": ((176, 52, 44), ["forging", "iron_casting", "blast_furnace"]),
    "ranged": ((150, 108, 36), ["fletching", "bodkin_arrow", "bracer"]),
    "inf_armor": ((54, 92, 176), ["scale_mail_armor", "chain_mail_armor", "plate_mail_armor"]),
    "cav_armor": ((126, 70, 170), ["scale_barding_armor", "chain_barding_armor", "plate_barding_armor"]),
    "archer_armor": ((58, 140, 78), ["padded_archer_armor", "leather_archer_armor", "ring_archer_armor"]),
}
METAL = [(176, 182, 196, 255), (228, 232, 240, 255), (96, 226, 228, 255)]      # grey iron / light iron / diamond
LEATHER = [(160, 108, 62, 255), (176, 182, 196, 255), (228, 232, 240, 255)]    # leather / chain / iron


def mix(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)


def frame(bg, last=False):
    """32x32 frame: ink outline + gold border, gradient background."""
    im = Image.new("RGBA", (32, 32), INK)
    d = ImageDraw.Draw(im)
    d.rectangle([1, 1, 30, 30], fill=GOLD if last else (190, 150, 56, 255))
    for y in range(3, 29):
        k = 1.12 - 0.34 * (y - 3) / 26
        d.line([(3, y), (28, y)], fill=mix(bg, k))
    return im


def pips(im, tier, final=False):
    d = ImageDraw.Draw(im)
    for i in range(tier):
        x, y = 4 + i * 5, 25
        col = GOLD if final else WHITE
        d.polygon([(x + 1, y - 1), (x + 2, y), (x + 1, y + 1), (x, y)], fill=col, outline=INK)


def glyph(fn):
    g = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    fn(ImageDraw.Draw(g))
    return g


def outline_glyph(g):
    """1px ink outline (on the 16x16 grid) around shapes."""
    a = g.getchannel("A")
    out = Image.new("RGBA", g.size, (0, 0, 0, 0))
    px, po = a.load(), out.load()
    for y in range(16):
        for x in range(16):
            if px[x, y] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < 16 and 0 <= ny < 16 and px[nx, ny] > 0:
                        po[x, y] = INK
                        break
    out.alpha_composite(g)
    return out


# ------------------------------------------------------------------ shape
def sword(d, tier):
    blade = [(206, 210, 220, 255), (110, 228, 232, 255), (92, 70, 120, 255)][tier]
    edge = mix(blade, 0.7)
    for i in range(9):                                     # blade diagonal from (5,10) up to (13,2)
        x, y = 5 + i, 10 - i
        d.point((x, y), fill=blade)
        if i < 8:
            d.point((x, y + 1), fill=edge)
    d.point((13, 2), fill=WHITE)
    d.line([(3, 8), (7, 12)], fill=GOLD)                   # crossguard
    d.line([(4, 8), (7, 11)], fill=GOLD)
    d.line([(4, 11), (2, 13)], fill=WOOD)                  # grip
    d.point((1, 14), fill=GOLD)
    if tier == 2:
        d.point((13, 1), fill=(200, 120, 255, 255)); d.point((14, 3), fill=(200, 120, 255, 255))


def arrows(d, tier):
    """1-3 parallel diagonal arrows (level = arrow count), light shaft, steel head, white fletching."""
    n = tier + 1
    shaft = (226, 190, 130, 255)
    for k in range(n):
        o = int(round((k - (n - 1) / 2) * 4))
        for i in range(8):
            d.point((4 + i + o, 12 - i + o), fill=shaft)
        hx, hy = 11 + o, 5 + o
        d.polygon([(hx, hy), (hx + 3, hy - 3), (hx + 1, hy - 1), (hx + 3, hy + 1)], fill=(236, 240, 248, 255))
        d.point((hx + 2, hy - 2), fill=WHITE)
        fx, fy = 4 + o, 12 + o
        d.point((fx - 1, fy), fill=WHITE); d.point((fx, fy + 1), fill=WHITE); d.point((fx - 1, fy + 1), fill=WHITE)


def chest(d, tier, mats):
    m = mats[tier]
    dark = mix(m, 0.65)
    d.polygon([(3, 3), (6, 2), (7, 4), (9, 4), (10, 2), (13, 3), (13, 7), (12, 7), (12, 13), (4, 13), (4, 7), (3, 7)], fill=m)
    d.rectangle([4, 8, 11, 13], fill=m)
    d.line([(8, 5), (8, 13)], fill=dark)                   # middle line
    d.line([(4, 13), (12, 13)], fill=dark)
    d.line([(3, 7), (4, 7)], fill=dark); d.line([(12, 7), (13, 7)], fill=dark)
    if tier == 0:                                          # scales: dots
        for (x, y) in ((6, 7), (10, 7), (6, 10), (10, 10), (8, 8), (8, 11)):
            d.point((x, y), fill=dark)
    elif tier == 1:
        d.line([(5, 9), (11, 9)], fill=dark)
    else:
        d.polygon([(8, 7), (9, 9), (8, 11), (7, 9)], fill=WHITE)


def barding(d, tier, mats):
    m = mats[tier]
    dark = mix(m, 0.6)
    # horse head in profile, facing right
    horse = (150, 96, 56, 255)
    d.polygon([(4, 13), (5, 6), (8, 2), (10, 2), (11, 5), (14, 8), (14, 10), (11, 10), (10, 8), (9, 13)], fill=horse)
    d.polygon([(8, 1), (9, 0), (9, 3)], fill=horse)        # tai
    d.line([(5, 6), (4, 13)], fill=(70, 44, 24, 255))      # mane
    d.point((10, 5), fill=INK)                             # eye
    # head armour
    d.polygon([(7, 3), (10, 3), (11, 6), (13, 8), (12, 9), (10, 7), (8, 8), (6, 8)], fill=m)
    d.line([(7, 4), (10, 7)], fill=dark)
    d.polygon([(5, 9), (9, 9), (9, 13), (4, 13)], fill=m)
    d.line([(5, 11), (9, 11)], fill=dark)
    if tier == 2:
        d.point((9, 4), fill=WHITE)


def helmet(d, tier, mats):
    m = mats[tier]
    dark = mix(m, 0.6)
    d.polygon([(3, 13), (3, 7), (5, 3), (8, 2), (11, 3), (13, 7), (13, 13), (11, 13), (11, 9), (5, 9), (5, 13)], fill=m)
    d.line([(5, 9), (11, 9)], fill=dark)
    d.line([(6, 5), (10, 5)], fill=mix(m, 1.25))
    d.rectangle([6, 7, 10, 8], fill=INK)                   # eye slit
    if tier == 0:
        d.line([(3, 8), (3, 13)], fill=dark); d.line([(13, 8), (13, 13)], fill=dark)      # leather hood
    elif tier == 2:
        d.line([(8, 2), (8, 6)], fill=GOLD)                # hat ridge


def flag(d):
    d.line([(4, 2), (4, 14)], fill=WOOD)
    d.polygon([(5, 2), (13, 3), (11, 6), (13, 9), (5, 8)], fill=(210, 60, 52, 255))
    d.line([(5, 3), (11, 4)], fill=(240, 120, 100, 255))
    d.point((4, 1), fill=GOLD)


def tower(d):
    st, sd = (170, 174, 184, 255), (110, 114, 126, 255)
    d.rectangle([4, 6, 12, 14], fill=st)
    for x in (3, 6, 9, 12):
        d.rectangle([x, 3, x + 1, 6], fill=st)
    d.line([(4, 7), (12, 7)], fill=sd)
    d.rectangle([7, 10, 9, 14], fill=INK)
    d.point((8, 9), fill=INK)
    for y in (9, 11):
        d.point((5, y), fill=sd); d.point((11, y), fill=sd)


def crown(d):
    g2 = (190, 140, 36, 255)
    d.polygon([(2, 12), (2, 4), (5, 8), (8, 2), (11, 8), (14, 4), (14, 12)], fill=GOLD)
    d.rectangle([2, 11, 13, 13], fill=GOLD)
    d.line([(2, 13), (13, 13)], fill=g2)
    for x, c in ((5, (220, 50, 50, 255)), (8, (70, 160, 240, 255)), (11, (220, 50, 50, 255))):
        d.point((x, 11), fill=c)


def target(d):
    d.ellipse([1, 2, 12, 13], fill=(220, 60, 50, 255))
    d.ellipse([3, 4, 10, 11], fill=WHITE)
    d.ellipse([5, 6, 8, 9], fill=(220, 60, 50, 255))
    for i in range(7):                                     # arrow stuck in the centre
        d.point((7 + i, 7 - i), fill=(226, 190, 130, 255))
    d.point((6, 8), fill=(236, 240, 248, 255))
    d.line([(12, 1), (14, 3)], fill=WHITE); d.point((14, 1), fill=WHITE)


def flask(d):
    glass = (214, 230, 240, 255)
    d.polygon([(2, 13), (6, 6), (9, 6), (13, 13)], fill=(96, 220, 120, 255))
    d.line([(2, 13), (13, 13)], fill=(60, 160, 84, 255))
    d.rectangle([6, 2, 9, 6], fill=glass)
    d.line([(5, 2), (10, 2)], fill=WHITE)
    d.line([(6, 3), (6, 5)], fill=WHITE)
    for (x, y) in ((6, 10), (9, 9), (8, 12), (5, 12)):
        d.point((x, y), fill=(200, 255, 210, 255))
    d.point((11, 1), fill=(200, 255, 210, 255)); d.point((4, 3), fill=(200, 255, 210, 255))


def crane(d):
    d.ellipse([2, 1, 12, 11], outline=WOOD, fill=None)
    d.ellipse([3, 2, 11, 10], outline=WOOD_D, fill=None)
    d.line([(7, 1), (7, 11)], fill=WOOD); d.line([(2, 6), (12, 6)], fill=WOOD)
    d.line([(3, 2), (11, 10)], fill=WOOD); d.line([(11, 2), (3, 10)], fill=WOOD)
    d.rectangle([6, 5, 8, 7], fill=GOLD)
    d.line([(13, 6), (13, 12)], fill=WHITE)                # string
    d.rectangle([11, 12, 14, 14], fill=(170, 174, 184, 255))   # raised boulder


def cart(d):
    d.rectangle([2, 6, 11, 10], fill=WOOD); d.line([(2, 6), (11, 6)], fill=(200, 150, 92, 255))
    d.line([(2, 10), (11, 10)], fill=WOOD_D)
    d.rectangle([4, 3, 9, 5], fill=(214, 170, 60, 255)); d.point((6, 3), fill=WHITE)
    d.line([(11, 8), (14, 8)], fill=WOOD_D)                # claw
    d.ellipse([3, 9, 7, 13], fill=WOOD_D, outline=INK); d.point((5, 11), fill=GOLD)
    d.ellipse([8, 9, 12, 13], fill=WOOD_D, outline=INK); d.point((10, 11), fill=GOLD)
    d.line([(14, 6), (14, 8)], fill=WHITE)                 # speed up


def coin(d):
    d.ellipse([2, 3, 11, 12], fill=GOLD, outline=(160, 112, 24, 255))
    d.ellipse([4, 5, 9, 10], outline=(190, 140, 36, 255), fill=None)
    d.line([(6, 6), (6, 9)], fill=(160, 112, 24, 255))
    d.point((12, 2), fill=WHITE); d.point((13, 3), fill=WHITE); d.point((12, 4), fill=WHITE)   # sparkle


def stack(d):
    for i, y in enumerate((11, 8, 5)):
        d.rectangle([3, y, 12, y + 2], fill=GOLD if i % 2 == 0 else (206, 160, 44, 255))
        d.line([(3, y + 2), (12, y + 2)], fill=(160, 112, 24, 255))
    d.point((14, 3), fill=WHITE); d.point((13, 2), fill=WHITE); d.point((13, 4), fill=WHITE)


def guild(d):
    d.polygon([(3, 2), (12, 2), (12, 9), (7, 14), (3, 9)], fill=(240, 232, 200, 255), outline=(150, 96, 40, 255))
    d.line([(7, 3), (7, 12)], fill=(200, 60, 52, 255)); d.line([(4, 6), (11, 6)], fill=(200, 60, 52, 255))
    d.point((7, 6), fill=GOLD)


# ------------------------------------------------------------------ assemble the icon
def compose(bg, g, tier=0, final=False):
    im = frame(bg, final)
    big = outline_glyph(g).resize((32, 32), Image.NEAREST)
    im.alpha_composite(big)
    if tier:
        pips(im, tier, final)
    return im


def smith_icons():
    out = {}
    for grp, (bg, ids) in GROUPS.items():
        for tier, tid in enumerate(ids):
            if grp == "melee":
                g = glyph(lambda d, t=tier: sword(d, t))
            elif grp == "ranged":
                g = glyph(lambda d, t=tier: arrows(d, t))
            elif grp == "inf_armor":
                g = glyph(lambda d, t=tier: chest(d, t, METAL))
            elif grp == "cav_armor":
                g = glyph(lambda d, t=tier: barding(d, t, LEATHER))
            else:
                g = glyph(lambda d, t=tier: helmet(d, t, LEATHER))
            out[tid] = compose(bg, g, tier + 1, tier == 2)
    return out


def age_icons():
    return {
        "feudal_age": compose((92, 140, 70), glyph(flag), 0),
        "castle_age": compose((120, 124, 140), glyph(tower), 0),
        "imperial_age": compose((126, 60, 150), glyph(crown), 0, True),
    }


ST_ = (170, 174, 184, 255)
SD_ = (110, 114, 126, 255)


def g_bricks(d):
    for y in (3, 6, 9, 12):
        d.rectangle([2, y, 13, y + 2], fill=ST_, outline=SD_)
    for y, xs in ((3, (7,)), (6, (4, 10)), (9, (7,)), (12, (4, 10))):
        for x in xs:
            d.line([(x, y), (x, y + 2)], fill=SD_)


def g_arch(d):
    d.rectangle([2, 4, 13, 14], fill=ST_, outline=SD_)
    d.ellipse([4, 3, 11, 10], fill=INK)
    d.rectangle([4, 7, 11, 14], fill=INK)
    d.line([(2, 4), (13, 4)], fill=WHITE)


def g_tower2(d, tall=False, ball=False):
    tower(d)
    d.polygon([(3, 3), (8, 0), (13, 3)], fill=(150, 70, 60, 255)) if tall else None
    if ball:
        d.ellipse([10, 0, 14, 4], fill=(46, 46, 52, 255), outline=WHITE)
        d.point((11, 1), fill=WHITE)


def g_slit(d):
    d.rectangle([2, 2, 13, 13], fill=ST_, outline=SD_)
    d.rectangle([7, 4, 8, 11], fill=INK)
    for i in range(6):
        d.point((9 + i // 2 + 0, 8 - i // 2), fill=(226, 190, 130, 255)) if i < 3 else None
    d.line([(4, 8), (11, 8)], fill=(226, 190, 130, 255)); d.point((12, 8), fill=WHITE)


def g_holes(d):
    d.rectangle([1, 2, 14, 7], fill=ST_, outline=SD_)
    d.rectangle([5, 4, 10, 7], fill=INK)
    for (x, y) in ((6, 9), (8, 11), (7, 13), (9, 10)):
        d.point((x, y), fill=(230, 120, 40, 255)); d.point((x, y + 1), fill=(250, 200, 70, 255))


def g_engineer(d):
    d.line([(2, 12), (13, 12)], fill=WOOD_D)
    d.line([(4, 12), (7, 5)], fill=WOOD); d.line([(10, 12), (7, 5)], fill=WOOD)
    d.line([(7, 6), (12, 1)], fill=WOOD); d.ellipse([11, 0, 14, 3], fill=ST_, outline=SD_)
    d.ellipse([1, 9, 5, 13], outline=GOLD, fill=None)



def univ_icons():
    bg = (86, 120, 178)
    return {
        "ballistics": compose(bg, glyph(target), 0),
        "treadmill_crane": compose(bg, glyph(crane), 0),
        "chemistry": compose(bg, glyph(flask), 0, True),
        "masonry": compose(bg, glyph(g_bricks), 0),
        "fortified_wall": compose(bg, glyph(g_bricks), 0, True),
        "architecture": compose(bg, glyph(g_arch), 0, True),
        "guard_tower": compose(bg, glyph(lambda d: g_tower2(d)), 0),
        "keep": compose(bg, glyph(lambda d: g_tower2(d, tall=True)), 0, True),
        "bombard_tower": compose(bg, glyph(lambda d: g_tower2(d, ball=True)), 0, True),
        "arrowslits": compose(bg, glyph(g_slit), 0, True),
        "murder_holes": compose(bg, glyph(g_holes), 0),
        "siege_engineers": compose(bg, glyph(g_engineer), 0, True),
    }


def market_icons():
    bg = (176, 138, 44)
    return {
        "caravan": compose(bg, glyph(cart), 0),
        "coinage": compose(bg, glyph(coin), 0),
        "banking": compose(bg, glyph(stack), 0, True),
        "guilds": compose(bg, glyph(guild), 0, True),
    }


# ------------------------------------------------------------------ Monastery
RED_ = (210, 62, 52, 255)
CREAM_ = (244, 236, 208, 255)
GREEN_ = (96, 190, 90, 255)
PURPLE_ = (150, 90, 190, 255)


def m_cross(d, cx, cy, col=GOLD, r=4):
    d.line([(cx, cy - r), (cx, cy + r)], fill=col); d.line([(cx - r + 1, cy - 1), (cx + r - 1, cy - 1)], fill=col)


def m_flame(d):
    d.polygon([(7, 1), (11, 7), (11, 11), (8, 14), (4, 11), (4, 7), (6, 5)], fill=(240, 130, 40, 255))
    d.polygon([(7, 6), (9, 9), (9, 12), (7, 13), (5, 11), (5, 9)], fill=(250, 210, 80, 255))
    d.line([(12, 12), (14, 12)], fill=WHITE); d.line([(12, 9), (14, 9)], fill=WHITE)     # speed


def m_heart(d):
    d.polygon([(2, 5), (4, 3), (7, 4), (8, 6), (9, 4), (12, 3), (14, 5), (14, 8), (8, 14), (2, 8)], fill=RED_)
    m_cross(d, 8, 8, CREAM_, 3)


def m_hand(d):
    d.rectangle([4, 6, 11, 13], fill=CREAM_, outline=(150, 96, 40, 255))
    d.line([(5, 6), (5, 2)], fill=CREAM_); d.line([(7, 6), (7, 1)], fill=CREAM_); d.line([(9, 6), (9, 2)], fill=CREAM_)
    m_cross(d, 8, 10, GOLD, 2)


def m_halo(d):
    d.ellipse([3, 1, 12, 5], outline=GOLD, fill=None); d.ellipse([4, 2, 11, 4], outline=(250, 226, 120, 255), fill=None)
    d.ellipse([5, 6, 10, 11], fill=CREAM_, outline=(150, 96, 40, 255)); d.rectangle([3, 11, 12, 14], fill=CREAM_)


def m_leaf(d):
    d.polygon([(3, 12), (4, 5), (9, 2), (13, 3), (13, 8), (9, 12)], fill=GREEN_, outline=(40, 110, 50, 255))
    d.line([(4, 12), (12, 4)], fill=(40, 110, 50, 255))
    d.line([(2, 13), (4, 11)], fill=(120, 80, 40, 255))


def m_heresy(d):
    d.line([(8, 2), (8, 14)], fill=(70, 50, 80, 255)); d.line([(5, 9), (11, 9)], fill=(70, 50, 80, 255))      # inverted cross
    d.line([(3, 3), (13, 13)], fill=RED_); d.line([(13, 3), (3, 13)], fill=RED_)


def m_candle(d):
    d.rectangle([6, 5, 9, 14], fill=CREAM_, outline=(150, 96, 40, 255))
    d.polygon([(8, 0), (10, 3), (8, 5), (6, 3)], fill=(250, 190, 60, 255))
    d.line([(3, 14), (12, 14)], fill=GOLD)


def m_star(d):
    m_cross(d, 8, 8, GOLD, 6)
    d.line([(3, 3), (13, 13)], fill=(250, 226, 120, 255)); d.line([(13, 3), (3, 13)], fill=(250, 226, 120, 255))
    d.rectangle([7, 7, 9, 9], fill=WHITE)


def m_book(d, glow=False, stamp=False):
    d.rectangle([2, 4, 14, 13], fill=(120, 60, 40, 255), outline=INK)
    d.rectangle([3, 5, 7, 12], fill=CREAM_); d.rectangle([8, 5, 13, 12], fill=CREAM_)
    d.line([(8, 4), (8, 13)], fill=(150, 96, 40, 255))
    if glow:
        d.line([(8, 0), (8, 2)], fill=(250, 226, 120, 255)); d.line([(4, 1), (5, 3)], fill=(250, 226, 120, 255)); d.line([(12, 1), (11, 3)], fill=(250, 226, 120, 255))
    if stamp:
        d.rectangle([9, 6, 12, 8], fill=(40, 40, 50, 255)); d.line([(4, 7), (6, 7)], fill=(60, 50, 40, 255)); d.line([(4, 9), (6, 9)], fill=(60, 50, 40, 255))


def m_mitre(d):
    d.polygon([(4, 12), (4, 6), (8, 1), (12, 6), (12, 12)], fill=CREAM_, outline=(150, 96, 40, 255))
    m_cross(d, 8, 7, GOLD, 3)
    d.rectangle([4, 11, 12, 13], fill=PURPLE_)


def monastery_icons():
    bg = (122, 134, 170)
    return {
        "fervor": compose(bg, glyph(m_flame), 0),
        "sanctity": compose(bg, glyph(m_heart), 0),
        "redemption": compose(bg, glyph(m_hand), 0),
        "atonement": compose(bg, glyph(m_halo), 0),
        "herbal_medicine": compose(bg, glyph(m_leaf), 0),
        "heresy": compose(bg, glyph(m_heresy), 0),
        "devotion": compose(bg, glyph(m_candle), 0),
        "faith": compose(bg, glyph(m_star), 0, True),
        "illumination": compose(bg, glyph(lambda d: m_book(d, glow=True)), 0, True),
        "block_printing": compose(bg, glyph(lambda d: m_book(d, stamp=True)), 0, True),
        "theocracy": compose(bg, glyph(m_mitre), 0, True),
    }


# ------------------------------------------------------------------ economy
def e_loom(d):
    d.rectangle([2, 3, 13, 4], fill=WOOD); d.rectangle([2, 12, 13, 13], fill=WOOD)
    d.rectangle([3, 3, 4, 13], fill=WOOD_D); d.rectangle([11, 3, 12, 13], fill=WOOD_D)
    for x in (5, 7, 9):
        d.line([(x, 5), (x, 11)], fill=(236, 226, 196, 255))
    d.line([(5, 8), (10, 8)], fill=(200, 60, 52, 255)); d.line([(5, 10), (10, 10)], fill=(60, 110, 200, 255))


def e_wheel(d, cart=False):
    d.ellipse([2, 6, 10, 14], outline=WOOD_D, fill=None); d.ellipse([3, 7, 9, 13], outline=WOOD, fill=None)
    d.line([(6, 7), (6, 13)], fill=WOOD); d.line([(3, 10), (9, 10)], fill=WOOD); d.point((6, 10), fill=GOLD)
    if cart:
        d.rectangle([8, 3, 14, 8], fill=WOOD, outline=WOOD_D); d.line([(9, 5), (13, 5)], fill=WOOD_D)
        d.line([(1, 12), (4, 9)], fill=WOOD_D)
    else:
        d.polygon([(9, 5), (14, 5), (13, 9), (9, 9)], fill=WOOD, outline=WOOD_D)
        d.line([(10, 10), (14, 12)], fill=WOOD_D)


def e_collar(d):
    d.arc([2, 3, 13, 14], 0, 360, fill=(120, 76, 40, 255), width=3)
    d.ellipse([5, 6, 10, 11], outline=(70, 46, 24, 255), fill=None)
    d.rectangle([6, 1, 9, 3], fill=GOLD)


def e_plow(d, big=False):
    d.line([(2, 12), (13, 6)], fill=WOOD_D, width=2)
    d.polygon([(8, 14), (14, 14), (11, 9)], fill=(176, 182, 196, 255), outline=INK)
    d.line([(3, 6), (3, 11)], fill=WOOD)
    if big:
        d.line([(5, 3), (5, 5)], fill=(236, 200, 70, 255)); d.line([(8, 2), (8, 4)], fill=(236, 200, 70, 255)); d.line([(11, 3), (11, 5)], fill=(236, 200, 70, 255))


def e_wheat(d):
    for x in (4, 8, 12):
        d.line([(x, 14), (x, 5)], fill=(190, 150, 60, 255))
        for y in (3, 5, 7):
            d.point((x - 1, y), fill=GOLD); d.point((x + 1, y + 1), fill=GOLD)
        d.point((x, 2), fill=GOLD)
    d.arc([1, 6, 15, 16], 200, 340, fill=(96, 190, 90, 255))


def e_axe(d, tier):
    d.line([(3, 14), (11, 4)], fill=WOOD_D, width=2)
    d.polygon([(8, 2), (14, 4), (13, 9), (10, 8)], fill=(200, 206, 218, 255), outline=INK)
    if tier >= 2:
        d.polygon([(5, 5), (2, 8), (5, 9)], fill=(200, 206, 218, 255), outline=INK)


def e_saw(d, two=False):
    d.rectangle([2, 7, 14, 10], fill=(200, 206, 218, 255), outline=INK)
    for x in range(3, 14, 2):
        d.point((x, 11), fill=INK); d.point((x, 12), fill=(200, 206, 218, 255))
    d.rectangle([1, 5, 3, 8], fill=WOOD_D)
    if two:
        d.rectangle([13, 5, 15, 8], fill=WOOD_D)
    else:
        d.arc([1, 1, 15, 9], 200, 340, fill=WOOD, width=1)


def e_pick(d, ore, shaft=False):
    d.line([(3, 14), (12, 5)], fill=WOOD_D, width=2)
    d.arc([5, 1, 15, 10], 270, 90, fill=(200, 206, 218, 255), width=2)
    d.polygon([(1, 11), (6, 9), (8, 14), (2, 14)], fill=ore, outline=INK)
    if shaft:
        d.rectangle([10, 11, 14, 14], fill=(70, 50, 36, 255), outline=INK); d.line([(12, 11), (12, 14)], fill=WOOD)


def e_eye(d, patrol=False):
    d.polygon([(1, 8), (5, 4), (11, 4), (15, 8), (11, 12), (5, 12)], fill=(240, 236, 220, 255), outline=INK)
    d.ellipse([5, 5, 10, 11], fill=(60, 120, 200, 255), outline=INK); d.rectangle([7, 7, 8, 9], fill=INK)
    d.point((6, 6), fill=WHITE)
    if patrol:
        d.line([(2, 14), (13, 14)], fill=GOLD)


def eco_icons():
    tc, mill, lum, mine = (70, 140, 140), (150, 150, 54), (84, 120, 60), (132, 124, 108)
    GOLDORE = (236, 190, 64, 255); STONEORE = (150, 154, 164, 255)
    return {
        "loom": compose(tc, glyph(e_loom), 0),
        "wheelbarrow": compose(tc, glyph(lambda d: e_wheel(d, False)), 0),
        "town_watch": compose(tc, glyph(lambda d: e_eye(d, False)), 0),
        "town_patrol": compose(tc, glyph(lambda d: e_eye(d, True)), 0, True),
        "hand_cart": compose(tc, glyph(lambda d: e_wheel(d, True)), 0, True),
        "horse_collar": compose(mill, glyph(e_collar), 1),
        "heavy_plow": compose(mill, glyph(lambda d: e_plow(d, False)), 2),
        "crop_rotation": compose(mill, glyph(e_wheat), 3, True),
        "double_bit_axe": compose(lum, glyph(lambda d: e_axe(d, 1)), 1),
        "bow_saw": compose(lum, glyph(lambda d: e_saw(d, False)), 2),
        "two_man_saw": compose(lum, glyph(lambda d: e_saw(d, True)), 3, True),
        "gold_mining": compose(mine, glyph(lambda d: e_pick(d, GOLDORE)), 1),
        "gold_shaft_mining": compose(mine, glyph(lambda d: e_pick(d, GOLDORE, True)), 2, True),
        "stone_mining": compose(mine, glyph(lambda d: e_pick(d, STONEORE)), 1),
        "stone_shaft_mining": compose(mine, glyph(lambda d: e_pick(d, STONEORE, True)), 2, True),
    }


def upgrade_icons():
    """Unit upgrades: the new unit's icon + a green up arrow badge at the top right."""
    src = open(TECHS_JAVA, encoding="utf-8").read()
    out = {}
    for to in re.findall(r'upw?\(AreaKind\.\w+,\s*"(\w+)"', src):
        p = os.path.join(UNITS, to + ".png")
        if not os.path.exists(p):
            continue
        im = Image.open(p).convert("RGBA")
        d = ImageDraw.Draw(im)
        d.ellipse([19, 0, 31, 12], fill=(20, 40, 18, 240), outline=(120, 220, 90, 255))
        d.polygon([(25, 2), (29, 7), (26, 7), (26, 10), (24, 10), (24, 7), (21, 7)], fill=(130, 235, 100, 255))
        out[to] = im
    return out


# ------------------------------------------------------------------ v111: Barracks / Archery Range / Stable + unique tech
ST2 = (176, 180, 190, 255); SD2 = (96, 100, 112, 255); RED2 = (214, 64, 52, 255); FIRE = (244, 140, 40, 255); FIRE2 = (252, 214, 80, 255)
LEATH = (150, 100, 56, 255); CLOTH2 = (226, 214, 180, 255); GREEN2 = (100, 190, 90, 255)


def k_sack(d):
    d.polygon([(4, 5), (11, 5), (13, 13), (2, 13)], fill=LEATH, outline=WOOD_D)
    d.line([(5, 5), (7, 2), (9, 2), (10, 5)], fill=WOOD_D)
    d.line([(5, 9), (10, 9)], fill=CLOTH2)


def k_gambeson(d):
    d.polygon([(4, 2), (11, 2), (14, 6), (12, 7), (12, 14), (3, 14), (3, 7), (1, 6)], fill=CLOTH2, outline=WOOD_D)
    for y in (6, 9, 12):
        d.line([(4, y), (11, y)], fill=LEATH)


def k_boot(d):
    d.polygon([(5, 1), (10, 1), (10, 10), (14, 11), (14, 14), (5, 14)], fill=LEATH, outline=WOOD_D)
    d.line([(1, 6), (3, 6)], fill=WHITE); d.line([(0, 9), (3, 9)], fill=WHITE); d.line([(1, 12), (3, 12)], fill=WHITE)


def k_torch(d):
    d.line([(4, 14), (9, 6)], fill=WOOD); d.line([(5, 14), (10, 6)], fill=WOOD_D)
    d.polygon([(10, 0), (14, 4), (12, 8), (8, 7), (8, 3)], fill=FIRE); d.polygon([(10, 3), (12, 5), (11, 7), (9, 6)], fill=FIRE2)


def k_ring(d):
    d.ellipse([3, 3, 12, 12], outline=GOLD, fill=None); d.ellipse([4, 4, 11, 11], outline=(250, 226, 120, 255), fill=None)
    d.line([(1, 14), (14, 1)], fill=WOOD); d.polygon([(14, 1), (11, 2), (13, 4)], fill=WHITE)


def k_parthian(d):
    """Cavalry archer shooting backward after galloping (Parthian shot): horse facing right, rider shoots leftward."""
    HORSE, HORSE_D, SKIN, CLOTH = (150, 98, 52, 255), (98, 60, 30, 255), (236, 188, 140, 255), (196, 52, 48, 255)
    d.ellipse([6, 8, 13, 12], fill=HORSE)                                          # horse body
    d.polygon([(12, 8), (14, 5), (15, 6), (15, 9), (13, 10)], fill=HORSE)          # neck + head
    d.point((14, 6), fill=HORSE_D)
    d.line([(6, 9), (4, 11)], fill=HORSE_D); d.line([(4, 11), (3, 12)], fill=HORSE_D)  # flying tail
    d.line([(7, 12), (6, 15)], fill=HORSE_D); d.line([(8, 12), (9, 14)], fill=HORSE_D)  # hind leg
    d.line([(12, 12), (13, 15)], fill=HORSE_D); d.line([(11, 12), (10, 14)], fill=HORSE_D)  # front leg
    d.rectangle([8, 4, 10, 8], fill=CLOTH)                                          # rider
    d.rectangle([8, 1, 10, 3], fill=SKIN)                                           # head
    d.line([(8, 1), (10, 1)], fill=HORSE_D)                                         # hat
    d.arc([2, 0, 7, 9], 270, 90, fill=(120, 80, 40, 255), width=1)                  # bow behind
    d.line([(4, 4), (4, 4)], fill=(120, 80, 40, 255))
    d.line([(0, 5), (8, 5)], fill=(255, 255, 255, 255))                              # arrow shot backward
    d.polygon([(0, 5), (2, 3), (2, 7)], fill=(210, 214, 222, 255))


def k_blood(d):
    d.polygon([(8, 1), (12, 7), (12, 10), (8, 14), (4, 10), (4, 7)], fill=RED2, outline=(120, 20, 20, 255))
    d.line([(6, 7), (6, 10)], fill=(250, 150, 140, 255))


def k_horseshoe(d):
    d.arc([2, 1, 13, 14], 200, 340, fill=ST2, width=3)
    d.line([(3, 8), (3, 14)], fill=ST2, width=2); d.line([(12, 8), (12, 14)], fill=ST2, width=2)
    d.line([(0, 4), (2, 4)], fill=WHITE); d.line([(13, 4), (15, 4)], fill=WHITE)


def k_longbow(d):
    d.arc([0, 0, 12, 15], 280, 80, fill=WOOD, width=2); d.line([(8, 0), (8, 15)], fill=WHITE)
    d.line([(1, 8), (14, 8)], fill=WOOD_D); d.polygon([(14, 8), (11, 6), (11, 10)], fill=ST2)


def k_wolf(d):
    d.polygon([(2, 13), (3, 5), (5, 1), (7, 5), (9, 5), (11, 1), (13, 5), (14, 13), (8, 15)], fill=(120, 120, 130, 255), outline=SD2)
    d.point((5, 8), fill=RED2); d.point((10, 8), fill=RED2); d.line([(7, 12), (9, 12)], fill=INK)


def k_yurt(d):
    d.polygon([(1, 8), (8, 2), (15, 8)], fill=CLOTH2, outline=WOOD_D)
    d.rectangle([2, 8, 13, 14], fill=CLOTH2, outline=WOOD_D); d.rectangle([6, 10, 9, 14], fill=RED2)


def k_drill(d):
    d.ellipse([1, 8, 7, 14], fill=WOOD, outline=WOOD_D); d.ellipse([9, 8, 15, 14], fill=WOOD, outline=WOOD_D)
    d.rectangle([2, 5, 14, 9], fill=(130, 90, 50, 255), outline=WOOD_D)
    d.line([(0, 2), (4, 2)], fill=WHITE); d.line([(2, 0), (6, 0)], fill=WHITE)


def k_axe(d):
    d.line([(3, 14), (11, 3)], fill=WOOD); d.polygon([(9, 1), (15, 2), (14, 8), (10, 6)], fill=ST2, outline=SD2)
    d.line([(0, 5), (4, 5)], fill=WHITE)


def k_lance(d):
    d.line([(1, 14), (13, 2)], fill=WOOD); d.polygon([(13, 2), (15, 0), (14, 3)], fill=ST2)
    d.polygon([(4, 9), (8, 7), (7, 12)], fill=RED2)


def k_fire(d):
    d.polygon([(2, 12), (14, 12), (12, 15), (4, 15)], fill=WOOD, outline=WOOD_D)
    d.polygon([(8, 1), (12, 7), (11, 11), (5, 11), (4, 7)], fill=FIRE); d.polygon([(8, 5), (10, 8), (9, 11), (7, 11), (6, 8)], fill=FIRE2)


def k_trample(d):
    d.polygon([(3, 2), (12, 2), (12, 10), (8, 14), (3, 10)], fill=(106, 60, 150, 255), outline=INK)
    d.line([(7, 3), (7, 12)], fill=GOLD); d.line([(4, 6), (11, 6)], fill=GOLD)
    d.point((1, 13), fill=WHITE); d.point((14, 13), fill=WHITE); d.point((0, 9), fill=WHITE); d.point((15, 9), fill=WHITE)


def k_ordonnance(d):
    d.polygon([(2, 9), (5, 6), (11, 6), (13, 8), (13, 11), (3, 11)], fill=LEATH, outline=WOOD_D)      # horse
    d.line([(3, 11), (3, 14)], fill=WOOD_D); d.line([(12, 11), (12, 14)], fill=WOOD_D)
    d.line([(4, 3), (12, 3)], fill=WOOD); d.line([(8, 1), (8, 5)], fill=ST2)                       # crossbow
    d.ellipse([11, 0, 15, 4], fill=GOLD, outline=INK)                                               # gold coin (discount)


def k_cranequin(d):
    d.line([(2, 4), (13, 4)], fill=WOOD); d.line([(2, 4), (2, 6)], fill=WOOD_D); d.line([(13, 4), (13, 6)], fill=WOOD_D)
    d.line([(7, 2), (7, 14)], fill=WOOD_D)
    d.ellipse([9, 9, 14, 14], outline=ST2, fill=None); d.line([(11, 11), (14, 8)], fill=ST2)      # winch


def k_hoarding(d):
    d.rectangle([1, 6, 14, 8], fill=WOOD, outline=WOOD_D)                                           # wooden platform jutting from the wall
    for x in (2, 7, 12):
        d.line([(x, 9), (x, 14)], fill=WOOD_D)                                                      # buttress
    d.line([(2, 13), (7, 9)], fill=WOOD_D); d.line([(12, 13), (7, 9)], fill=WOOD_D)
    d.rectangle([1, 3, 3, 5], fill=ST2); d.rectangle([6, 3, 8, 5], fill=ST2); d.rectangle([11, 3, 13, 5], fill=ST2)   # crenels


def k_sapper(d):
    d.line([(3, 14), (11, 4)], fill=WOOD); d.line([(4, 14), (12, 4)], fill=WOOD_D)                  # hoe handle
    d.polygon([(8, 1), (15, 4), (13, 6), (10, 4), (7, 6), (6, 4)], fill=ST2)                         # hoe blade
    d.ellipse([1, 9, 6, 14], fill=(60, 60, 66, 255)); d.point((3, 8), fill=FIRE); d.point((2, 7), fill=FIRE2)   # small bomb


def k_conscript(d):
    d.line([(3, 14), (3, 2)], fill=WOOD); d.polygon([(3, 0), (5, 3), (1, 3)], fill=ST2)              # spear
    d.polygon([(7, 4), (13, 4), (14, 9), (10, 14), (6, 9)], fill=RED2, outline=WOOD_D)               # shields
    d.line([(10, 5), (10, 12)], fill=GOLD); d.line([(7, 8), (13, 8)], fill=GOLD)


def k_spy(d):
    d.polygon([(1, 8), (5, 4), (11, 4), (15, 8), (11, 12), (5, 12)], fill=WHITE)                    # eye
    d.ellipse([5, 5, 10, 11], fill=(60, 120, 200, 255)); d.ellipse([7, 7, 8, 9], fill=INK)


def _crown(d, base, light, dark, gem):
    d.polygon([(1, 12), (1, 4), (4, 8), (8, 2), (12, 8), (15, 4), (15, 12)], fill=base)            # ring + five prongs
    d.polygon([(1, 12), (15, 12), (15, 14), (1, 14)], fill=dark)                                   # lower rim
    d.line([(3, 12), (3, 7)], fill=light); d.line([(8, 12), (8, 5)], fill=light); d.line([(13, 12), (13, 7)], fill=light)
    for x, y in ((1, 3), (8, 1), (15, 3)):
        d.point((x, y), fill=light)                                                                # jewel on top
    d.point((8, 10), fill=gem); d.point((4, 11), fill=gem); d.point((12, 11), fill=gem)


def k_crown_silver(d):
    _crown(d, (200, 206, 218, 255), (246, 248, 252, 255), (128, 136, 152, 255), (90, 150, 230, 255))     # silver crown: Castle Age unique tech


def k_crown_gold(d):
    _crown(d, (240, 190, 60, 255), (255, 232, 130, 255), (170, 118, 30, 255), (220, 60, 60, 255))        # gold crown: Imperial Age unique tech


def art_icon(tid, bg):
    """Hand drawn / AI art (tools/art_tech/<id>.png) shrunk into the gold frame; None if absent."""
    import os
    path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "art_tech", f"{tid}.png")
    if not os.path.exists(path):
        return None
    im = frame(bg, True)
    art = Image.open(path).convert("RGBA").resize((26, 26), Image.BOX)
    im.alpha_composite(art, (3, 3))
    return im


def mil_icons():
    bar, arc, sta, cas = (61, 99, 184), (176, 150, 46), (120, 70, 160), (120, 120, 132)
    return {
        "gambesons": compose(bar, glyph(k_gambeson), 0),
        "squires": compose(bar, glyph(k_boot), 0),
        "arson": compose(bar, glyph(k_torch), 0),
        "thumb_ring": compose(arc, glyph(k_ring), 0),
        "parthian_tactics": art_icon("parthian_tactics", arc) or compose(arc, glyph(k_parthian), 0, True),
        "cranequins": compose(arc, glyph(k_cranequin), 0, True),
        "bloodlines": compose(sta, glyph(k_blood), 0),
        "husbandry": compose(sta, glyph(k_horseshoe), 0),
        "chieftains": compose(cas, glyph(k_crown_silver), 0),
        "bogsveigar": compose(cas, glyph(k_crown_gold), 0, True),
        "yeomen": compose(cas, glyph(k_crown_silver), 0),
        "warwolf": compose(cas, glyph(k_crown_gold), 0, True),
        "yam_network": compose(cas, glyph(k_crown_silver), 0),
        "drill": compose(cas, glyph(k_crown_gold), 0, True),
        "ordonnance_companies": compose(cas, glyph(k_crown_silver), 0),
        "chivalry": compose(cas, glyph(k_crown_gold), 0, True),
        "greek_fire": compose(cas, glyph(k_crown_silver), 0),
        "logistica": compose(cas, glyph(k_crown_gold), 0, True),
        "great_wall": compose(cas, glyph(k_crown_silver), 0),
        "rocketry": compose(cas, glyph(k_crown_gold), 0, True),
        "yasama": compose(cas, glyph(k_crown_silver), 0),
        "kataparuto": compose(cas, glyph(k_crown_gold), 0, True),
        "anarchy": compose(cas, glyph(k_crown_silver), 0),
        "perfusion": compose(cas, glyph(k_crown_gold), 0, True),
        "stronghold": compose(cas, glyph(k_crown_silver), 0),
        "furor_celtica": compose(cas, glyph(k_crown_gold), 0, True),
        "hoardings": compose(cas, glyph(k_hoarding), 0),
        "sappers": compose(cas, glyph(k_sapper), 0),
        "conscription": compose(cas, glyph(k_conscript), 0, True),
        "spies": compose(cas, glyph(k_spy), 0, True),
    }


# ---- v425 Navy (University: Carvel Hull, Clinker, Siphons, Incendiaries; Dock: Careening, Dry Dock, Shipwright)
SEA_ = (70, 130, 200, 255); SEA_D = (40, 86, 150, 255); FL1 = (250, 200, 70, 255); FL2 = (230, 120, 40, 255)


def _hull(d, y=9, sail=True):
    d.polygon([(1, y), (14, y), (12, y + 4), (3, y + 4)], fill=WOOD, outline=INK)
    d.line([(3, y + 2), (12, y + 2)], fill=WOOD_D)
    if sail:
        d.line([(7, y), (7, 1)], fill=INK)
        d.polygon([(8, 2), (13, 7), (8, 7)], fill=(236, 230, 214, 255), outline=SD_)


def g_carvel(d):
    _hull(d)
    d.line([(3, 12), (12, 12)], fill=SEA_)


def g_clinker(d):
    _hull(d, 8, False)
    for k in (0, 1, 2):
        d.line([(2 + k, 9 + k), (13 - k, 9 + k)], fill=WOOD_D)
    d.line([(7, 8), (7, 1)], fill=INK); d.polygon([(8, 2), (12, 6), (8, 6)], fill=(236, 230, 214, 255))


def g_siphon(d):
    d.rectangle([1, 7, 6, 10], fill=ST_, outline=SD_)
    d.rectangle([6, 8, 9, 9], fill=SD_)
    for (x, y) in ((10, 8), (11, 7), (12, 8), (13, 7), (11, 9), (12, 10), (13, 9)):
        d.point((x, y), fill=FL2); d.point((x + 1, y), fill=FL1) if x < 14 else None


def g_incend(d):
    _hull(d, 10, False)
    for (x, y, c) in ((7, 3, FL1), (6, 5, FL2), (8, 5, FL2), (7, 7, FL2), (5, 7, FL1), (9, 7, FL1), (7, 5, FL1)):
        d.point((x, y), fill=c)
    d.rectangle([6, 4, 8, 8], fill=FL2); d.rectangle([7, 5, 7, 7], fill=FL1)


def g_careen(d):
    d.polygon([(1, 5), (14, 8), (12, 13), (3, 11)], fill=WOOD, outline=INK)
    d.line([(4, 8), (11, 10)], fill=WOOD_D)
    d.line([(10, 1), (14, 4)], fill=WOOD_D); d.rectangle([13, 3, 15, 5], fill=ST_, outline=SD_)


def g_drydock(d):
    d.rectangle([1, 5, 3, 14], fill=ST_, outline=SD_); d.rectangle([12, 5, 14, 14], fill=ST_, outline=SD_)
    _hull(d, 7, False)
    d.line([(4, 14), (11, 14)], fill=SEA_D)


def g_shipwright(d):
    _hull(d, 9, False)
    d.line([(10, 1), (6, 7)], fill=WOOD_D); d.rectangle([9, 0, 13, 2], fill=ST_, outline=SD_)


def naval_icons():
    uni, dk = (86, 120, 178), (46, 120, 130)
    return {
        "carvel_hull": compose(uni, glyph(g_carvel), 0),
        "clinker_construction": compose(uni, glyph(g_clinker), 0, True),
        "siphons": compose(uni, glyph(g_siphon), 0),
        "incendiaries": compose(uni, glyph(g_incend), 0, True),
        "careening": compose(dk, glyph(g_careen), 0),
        "dry_dock": compose(dk, glyph(g_drydock), 0, True),
        "shipwright": compose(dk, glyph(g_shipwright), 0, True),
    }


def all_icons():
    icons = {}
    icons.update(smith_icons()); icons.update(univ_icons()); icons.update(market_icons()); icons.update(monastery_icons()); icons.update(eco_icons()); icons.update(mil_icons()); icons.update(naval_icons()); icons.update(age_icons()); icons.update(upgrade_icons())
    return icons


def main():
    os.makedirs(OUT, exist_ok=True)
    icons = all_icons()
    for k, im in icons.items():
        im.save(os.path.join(OUT, k + ".png"))
    print(f"gen_tech_icons: {len(icons)} icon")
    if len(sys.argv) > 2 and sys.argv[1] == "--sheet":
        cols = 9
        names = list(icons)
        rows = (len(names) + cols - 1) // cols
        sheet = Image.new("RGBA", (cols * 100 + 10, rows * 100 + 10), (30, 34, 40, 255))
        for i, n in enumerate(names):
            sheet.alpha_composite(icons[n].resize((96, 96), Image.NEAREST), (10 + (i % cols) * 100 - 6, 10 + (i // cols) * 100 - 6))
        sheet.save(sys.argv[2])


if __name__ == "__main__":
    main()
