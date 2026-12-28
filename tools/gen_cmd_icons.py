#!/usr/bin/env python3
"""32x32 icons for RTS order buttons and unit stats -> assets/aoe2/textures/gui/cmd/<key>.png. Run: python3 tools/gen_cmd_icons.py [--preview out.png]"""
import os, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "gui", "cmd")
S = 4  # drawn at 128x128 then reduced to 32x32 (smooth edges)
N = 32 * S

OUTLINE = (20, 12, 6, 255)
GOLD = (236, 190, 60, 255); GOLD_D = (170, 120, 30, 255)
STEEL = (205, 212, 222, 255); STEEL_D = (120, 130, 145, 255)
WOOD = (150, 96, 48, 255); WOOD_D = (96, 58, 26, 255)
RED = (214, 52, 44, 255); RED_D = (140, 28, 24, 255)
BLUE = (60, 110, 200, 255); BLUE_D = (30, 60, 130, 255)
GREEN = (84, 190, 70, 255); GREEN_D = (40, 120, 40, 255)
WHITE = (245, 245, 245, 255); GREY = (150, 150, 150, 255)
SKIN = (232, 190, 150, 255)


def P(pts):
    return [(x * S, y * S) for x, y in pts]


class Cv:
    def __init__(self):
        self.im = Image.new("RGBA", (N, N), (0, 0, 0, 0))
        self.d = ImageDraw.Draw(self.im)

    def poly(self, pts, fill, outline=OUTLINE, w=1):
        self.d.polygon(P(pts), fill=fill)
        if outline:
            self.d.line(P(pts + [pts[0]]), fill=outline, width=w * S, joint="curve")

    def line(self, a, b, col, w=2):
        self.d.line(P([a, b]), fill=col, width=int(w * S))

    def circ(self, c, r, fill, outline=OUTLINE):
        x, y = c
        self.d.ellipse([(x - r) * S, (y - r) * S, (x + r) * S, (y + r) * S], fill=fill, outline=outline, width=S if outline else 0)

    def rect(self, x1, y1, x2, y2, fill, outline=OUTLINE):
        self.d.rectangle([x1 * S, y1 * S, x2 * S, y2 * S], fill=fill, outline=outline, width=S if outline else 0)

    def done(self):
        return self.im.resize((32, 32), Image.LANCZOS)


def shield(c, col, col_d, mark=None):
    pts = [(7, 5), (25, 5), (25, 15), (22, 23), (16, 28), (10, 23), (7, 15)]
    c.poly(pts, col)
    c.poly([(10, 8), (22, 8), (22, 15), (19.5, 21), (16, 24.5), (12.5, 21), (10, 15)], col_d, outline=None)
    if mark == "cross":
        c.rect(15, 8, 17, 24, STEEL, outline=None); c.rect(10, 13, 22, 15, STEEL, outline=None)
    return c


def sword(c, x0, y0, x1, y1, blade=STEEL, hilt=WOOD):
    c.line((x0, y0), (x1, y1), OUTLINE, 5)
    c.line((x0, y0), (x1, y1), blade, 3)


def icon_follow():
    c = Cv()
    c.poly([(4, 12), (18, 12), (18, 6), (29, 16), (18, 26), (18, 20), (4, 20)], GREEN)
    c.poly([(7, 14), (18, 14), (18, 10), (25, 16), (18, 22), (18, 18), (7, 18)], (140, 230, 120, 255), outline=None)
    return c.done()


def icon_hold():
    return shield(Cv(), BLUE, BLUE_D, "cross").done()


def icon_stop():
    c = Cv()
    o = [(11, 3), (21, 3), (29, 11), (29, 21), (21, 29), (11, 29), (3, 21), (3, 11)]
    c.poly(o, RED, w=1)
    c.poly([(11, 6), (21, 6), (26, 11), (26, 21), (21, 26), (11, 26), (6, 21), (6, 11)], RED_D, outline=None)
    c.rect(9, 14, 23, 18, WHITE, outline=None)
    return c.done()


def icon_plant():
    """Plant the wagon: two sharp wooden stakes driven into the ground, arrow pointing down."""
    c = Cv()
    c.rect(2, 22, 30, 29, (96, 70, 40, 255))                       # ground
    c.rect(2, 22, 30, 24, GREEN_D, outline=None)
    for x in (8, 18):
        c.poly([(x, 4), (x + 6, 4), (x + 6, 20), (x + 3, 27), (x, 20)], WOOD)
        c.poly([(x + 1, 5), (x + 3, 5), (x + 3, 20), (x + 1.5, 23), (x + 1, 20)], WOOD_D, outline=None)
    c.poly([(26, 7), (30, 7), (30, 12), (32, 12), (28, 18), (24, 12), (26, 12)], GOLD)   # down arrow
    return c.done()


def icon_wander():
    c = Cv()
    c.circ((16, 16), 12, (60, 90, 50, 255))
    c.circ((16, 16), 9, (90, 140, 70, 255), outline=None)
    for dx, dy in ((0, -1), (1, 0), (0, 1), (-1, 0)):
        cx, cy = 16 + dx * 7, 16 + dy * 7
        if dx == 0:
            c.poly([(cx - 3, cy + dy * -1.5), (cx + 3, cy + dy * -1.5), (cx, cy + dy * 3)], GOLD, w=1)
        else:
            c.poly([(cx + dx * -1.5, cy - 3), (cx + dx * -1.5, cy + 3), (cx + dx * 3, cy)], GOLD, w=1)
    c.circ((16, 16), 2, WHITE, outline=None)
    return c.done()


def icon_disband():
    c = Cv()
    c.circ((16, 16), 13, RED_D)
    c.circ((16, 16), 11, RED, outline=None)
    c.line((10, 10), (22, 22), WHITE, 3.2); c.line((22, 10), (10, 22), WHITE, 3.2)
    return c.done()


def icon_farm():
    c = Cv()
    c.rect(3, 22, 29, 29, WOOD, outline=OUTLINE)
    for x in (6, 12, 18, 24):
        c.line((x, 23), (x, 28), WOOD_D, 1.4)
    for x, h in ((8, 0), (16, -1), (24, 0)):
        c.line((x, 24), (x, 9 + h), GREEN_D, 1.6)
        for k in range(3):
            y = 8 + h + k * 4
            c.poly([(x, y), (x - 3.2, y + 2), (x - 3, y + 4.4)], GOLD, w=1)
            c.poly([(x, y), (x + 3.2, y + 2), (x + 3, y + 4.4)], GOLD, w=1)
    return c.done()


def icon_aggressive():
    c = Cv()
    sword(c, 6, 26, 26, 6); sword(c, 26, 26, 6, 6)
    c.line((4, 22), (10, 28), OUTLINE, 5); c.line((4, 22), (10, 28), GOLD, 3)
    c.line((28, 22), (22, 28), OUTLINE, 5); c.line((28, 22), (22, 28), GOLD, 3)
    c.circ((16, 16), 2.5, RED)
    return c.done()


def icon_defensive():
    return shield(Cv(), STEEL_D, (80, 90, 105, 255), "cross").done()


def icon_passive():
    c = Cv()
    c.line((8, 4), (8, 29), OUTLINE, 4); c.line((8, 4), (8, 29), WOOD, 2.2)
    c.poly([(9, 5), (28, 8), (22, 13), (28, 18), (9, 20)], WHITE)
    return c.done()


def icon_build():
    c = Cv()
    c.line((8, 26), (22, 12), OUTLINE, 6); c.line((8, 26), (22, 12), WOOD, 3.6)
    c.poly([(16, 4), (28, 10), (25, 16), (13, 10)], STEEL)
    c.poly([(16, 4), (20, 6), (17, 12), (13, 10)], STEEL_D, outline=None)
    return c.done()


def icon_diplomacy():
    c = Cv()
    c.rect(5, 6, 27, 26, (232, 214, 170, 255))
    c.rect(5, 6, 27, 9, (190, 160, 100, 255)); c.rect(5, 23, 27, 26, (190, 160, 100, 255))
    for y in (13, 16, 19):
        c.line((9, y), (23, y), WOOD_D, 1.2)
    c.circ((22, 21), 3, RED)
    return c.done()


def icon_idle():
    c = Cv()
    c.poly([(7, 4), (25, 4), (25, 8), (18, 16), (25, 24), (25, 28), (7, 28), (7, 24), (14, 16), (7, 8)], (230, 230, 230, 120))
    c.poly([(10, 6), (22, 6), (16, 14)], GOLD, outline=None)
    c.poly([(10, 26), (22, 26), (16, 20)], GOLD, outline=None)
    c.rect(5, 3, 27, 5, WOOD); c.rect(5, 27, 27, 29, WOOD)
    return c.done()


def icon_civinfo():
    """Civ banner + small tree: button opening the civ info panel (bonuses, tech tree)."""
    c = Cv()
    c.line((6, 3), (6, 30), OUTLINE, 4); c.line((6, 3), (6, 30), WOOD, 2.2)
    c.poly([(7, 4), (28, 4), (28, 18), (17.5, 25), (7, 18)], BLUE)
    c.poly([(7, 4), (12, 4), (12, 20), (7, 18)], BLUE_D, outline=None)
    c.rect(16, 8, 20, 12, GOLD); c.rect(12, 14, 16, 18, GOLD); c.rect(20, 14, 24, 18, GOLD)
    c.line((18, 12), (18, 14), GOLD_D, 1.2); c.line((14, 14), (22, 14), GOLD_D, 1.0)
    return c.done()


def icon_rally():
    c = Cv()
    c.line((9, 3), (9, 30), OUTLINE, 4); c.line((9, 3), (9, 30), WOOD, 2.2)
    c.poly([(10, 4), (28, 8), (10, 15)], RED)
    c.circ((9, 29), 2.5, STEEL_D)
    return c.done()


# --- stats ---
def icon_hp():
    c = Cv()
    c.poly([(16, 28), (4, 15), (4, 9), (9, 5), (14, 6), (16, 9), (18, 6), (23, 5), (28, 9), (28, 15)], RED)
    c.poly([(7, 8), (10, 7), (12, 9), (9, 11)], (255, 150, 140, 255), outline=None)
    return c.done()


def icon_attack():
    c = Cv()
    c.line((6, 26), (24, 8), OUTLINE, 6); c.line((6, 26), (24, 8), STEEL, 3.6)
    c.poly([(24, 3), (29, 3), (29, 8), (25, 12), (21, 8)], STEEL, w=1)
    c.line((8, 18), (14, 24), OUTLINE, 5); c.line((8, 18), (14, 24), GOLD, 3)
    c.line((4, 28), (8, 24), OUTLINE, 5); c.line((4, 28), (8, 24), WOOD, 3)
    return c.done()


def icon_range():
    c = Cv()
    c.d.arc([4 * S, 3 * S, 22 * S, 29 * S], 270, 90, fill=OUTLINE, width=5 * S)
    c.d.arc([4 * S, 3 * S, 22 * S, 29 * S], 270, 90, fill=WOOD, width=3 * S)
    c.line((13, 4), (13, 28), STEEL, 1)
    c.line((7, 16), (28, 16), OUTLINE, 4); c.line((7, 16), (28, 16), WOOD, 2)
    c.poly([(27, 12), (31, 16), (27, 20)], STEEL)
    return c.done()


def icon_armor_melee():
    c = Cv()
    shield(c, STEEL_D, (96, 108, 128, 255))
    sword(c, 12, 22, 20, 10, STEEL, WOOD)
    return c.done()


def icon_armor_pierce():
    c = Cv()
    shield(c, STEEL_D, (96, 108, 128, 255))
    c.line((10, 24), (22, 11), OUTLINE, 3.6); c.line((10, 24), (22, 11), WOOD, 1.6)
    c.poly([(21, 8), (26, 7), (24, 13)], STEEL, w=1)
    return c.done()


def icon_speed():
    c = Cv()
    c.poly([(9, 4), (19, 4), (19, 17), (28, 21), (28, 28), (6, 28), (6, 21), (9, 17)], WOOD)
    c.poly([(11, 6), (17, 6), (17, 18), (26, 22), (26, 26), (8, 26), (8, 22), (11, 18)], (190, 130, 70, 255), outline=None)
    c.rect(6, 26, 28, 29, WOOD_D)
    c.poly([(2, 8), (9, 10), (3, 12)], WHITE, w=1)
    c.poly([(1, 14), (8, 16), (2, 18)], WHITE, w=1)
    return c.done()


def icon_lobby():
    """Command block (v440): back to lobby button at the top right. Orange-brown block with border, > _ in the middle."""
    c = Cv()
    ORANGE = (214, 128, 52, 255); ORANGE_D = (150, 82, 28, 255); ORANGE_L = (240, 170, 90, 255)
    c.rect(4, 4, 28, 28, ORANGE_D)
    c.rect(6, 6, 26, 26, ORANGE, outline=None)
    c.rect(6, 6, 26, 8, ORANGE_L, outline=None)           # light top edge
    c.rect(6, 24, 26, 26, ORANGE_D, outline=None)         # dark bottom edge
    for x, y in ((8, 8), (22, 8), (8, 22), (22, 22)):      # studs at four corners
        c.rect(x, y, x + 2, y + 2, ORANGE_D, outline=None)
    c.line((11, 11), (17, 16), WHITE, 3)                   # > sign
    c.line((17, 16), (11, 21), WHITE, 3)
    c.line((19, 22), (24, 22), WHITE, 3)                   # _ sign
    return c.done()


ICONS = {k[5:]: v for k, v in list(globals().items()) if k.startswith("icon_")}


def main():
    os.makedirs(OUT, exist_ok=True)
    for k, f in ICONS.items():
        f().save(os.path.join(OUT, k + ".png"))
    print(len(ICONS), "icons ->", OUT)
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        keys = list(ICONS)
        sheet = Image.new("RGBA", (len(keys) * 36 * 3 + 4, 36 * 3 + 4), (42, 30, 16, 255))
        for i, k in enumerate(keys):
            sheet.alpha_composite(ICONS[k]().resize((96, 96), Image.NEAREST), (4 + i * 108, 4))
        sheet.save(out)


if __name__ == "__main__":
    main()
