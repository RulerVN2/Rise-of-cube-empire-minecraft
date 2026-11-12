#!/usr/bin/env python3
"""Biểu tượng công trình kiểu phẳng, tự thiết kế (32x32) -> assets/aoe2/textures/gui/bicon/<id>.png, và icon 'chest' cho ô mang đồ.
Chạy: python3 tools/gen_building_icons.py [--preview out.png]"""
import os, sys
from PIL import Image
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from gen_cmd_icons import *   # Cv, màu, P ...

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "gui")
OUT = os.path.join(ROOT, "bicon")

STONE = (168, 170, 176, 255); STONE_D = (108, 110, 120, 255); STONE_L = (206, 208, 214, 255)
ROOF = (190, 74, 52, 255); ROOF_D = (128, 44, 32, 255)
PLANK = (196, 142, 82, 255); PLANK_D = (132, 88, 44, 255)
CLOTH = (60, 110, 200, 255); CREAM = (236, 222, 184, 255); DARK = (40, 28, 18, 255)


def crenels(c, x1, x2, y, n, col=STONE, col_d=STONE_D):
    w = (x2 - x1) / (2 * n - 1)
    for i in range(n):
        c.rect(x1 + 2 * i * w, y - 3, x1 + (2 * i + 1) * w, y + 1, col)


def door(c, x, y, w, h, col=DARK):
    c.rect(x, y + w / 2, x + w, y + h, col, outline=None)
    c.circ((x + w / 2, y + w / 2), w / 2, col, outline=None)


def flag(c, x, y, col=CLOTH):
    c.line((x, y), (x, y + 8), OUTLINE, 2)
    c.poly([(x, y), (x + 7, y + 2.5), (x, y + 5)], col)


def i_lumber_camp():
    c = Cv()
    for i, (x, y) in enumerate([(5, 21), (15, 21), (10, 14)]):
        c.rect(x, y, x + 12, y + 7, WOOD)
        c.circ((x + 12, y + 3.5), 3.5, PLANK, OUTLINE)
        c.circ((x + 12, y + 3.5), 1.4, WOOD_D, outline=None)
    c.line((8, 12), (26, 4), OUTLINE, 4); c.line((8, 12), (26, 4), WOOD, 2)
    c.poly([(21, 3), (29, 1), (28, 9), (23, 8)], STEEL)
    return c.done()


def i_mining_camp():
    c = Cv()
    c.poly([(3, 28), (8, 16), (14, 12), (21, 17), (29, 28)], STONE)
    c.poly([(8, 28), (11, 20), (15, 17), (20, 21), (24, 28)], STONE_D, outline=None)
    for p in [(13, 22), (19, 25), (10, 26)]:
        c.circ(p, 2.2, GOLD, OUTLINE)
    c.line((20, 4), (6, 18), OUTLINE, 4); c.line((20, 4), (6, 18), WOOD, 2)
    c.poly([(12, 4), (19, 2), (27, 8), (28, 12), (22, 8), (16, 6)], STEEL)
    return c.done()


def i_mill():
    c = Cv()
    c.poly([(11, 28), (13, 12), (19, 12), (21, 28)], CREAM)
    c.poly([(10, 12), (16, 5), (22, 12)], ROOF)
    door(c, 14, 21, 4, 7)
    for a, b in [((16, 11), (4, 3)), ((16, 11), (28, 19)), ((16, 11), (28, 3)), ((16, 11), (4, 19))]:
        c.line(a, b, OUTLINE, 4); c.line(a, b, WOOD, 2)
    c.circ((16, 11), 2.2, STEEL_D)
    return c.done()


def i_town_center():
    c = Cv()
    c.poly([(2, 28), (2, 17), (30, 17), (30, 28)], STONE)
    c.poly([(2, 17), (6, 12), (26, 12), (30, 17)], ROOF)
    c.poly([(11, 12), (11, 6), (21, 6), (21, 12)], STONE_L)
    c.poly([(10, 6), (16, 1), (22, 6)], CLOTH)
    door(c, 13, 19, 6, 9)
    c.rect(5, 20, 9, 24, CREAM, outline=None); c.rect(23, 20, 27, 24, CREAM, outline=None)
    return c.done()


def i_house():
    c = Cv()
    c.rect(6, 15, 26, 28, CREAM)
    c.poly([(3, 16), (16, 4), (29, 16)], ROOF)
    c.poly([(7, 16), (16, 8), (25, 16)], ROOF_D, outline=None)
    door(c, 13, 19, 6, 9, WOOD_D)
    c.rect(8, 19, 11, 22, CLOTH, outline=None)
    return c.done()


def i_blacksmith():
    c = Cv()
    c.poly([(4, 13), (26, 13), (26, 16), (20, 19), (20, 23), (24, 27), (24, 29), (8, 29), (8, 27), (12, 23), (12, 19), (6, 17)], STEEL_D)
    c.poly([(5, 14), (25, 14), (25, 15.5), (19, 18), (13, 18), (6.5, 16)], STEEL, outline=None)
    c.poly([(26, 14), (30, 13), (29, 16), (26, 16)], STEEL_D)
    c.line((10, 3), (20, 11), OUTLINE, 4); c.line((10, 3), (20, 11), WOOD, 2)
    c.poly([(4, 1), (13, 1), (16, 8), (8, 8)], STEEL)
    return c.done()


def i_market():
    c = Cv()
    c.rect(5, 15, 27, 28, WOOD)
    c.rect(5, 15, 27, 19, PLANK, outline=None)
    for i in range(6):
        c.poly([(3 + i * 4.3, 6), (3 + (i + 1) * 4.3, 6), (3 + (i + 1) * 4.3 + .4, 15), (3 + i * 4.3 - .4, 15)], RED if i % 2 == 0 else WHITE)
    c.circ((16, 24), 3.6, GOLD, OUTLINE); c.line((16, 22), (16, 26), GOLD_D, 1.4)
    return c.done()


def i_monastery():
    c = Cv()
    c.poly([(4, 28), (4, 15), (28, 15), (28, 28)], STONE_L)
    c.poly([(2, 16), (16, 8), (30, 16)], CLOTH)
    c.rect(15, 0, 17, 9, GOLD, outline=None); c.rect(12, 3, 20, 5, GOLD, outline=None)
    door(c, 12.5, 18, 7, 10, DARK)
    c.circ((8, 21), 2, CLOTH, OUTLINE); c.circ((24, 21), 2, CLOTH, OUTLINE)
    return c.done()


def i_xenon_hospital():
    c = Cv()
    c.poly([(4, 28), (4, 15), (28, 15), (28, 28)], WHITE)
    c.poly([(2, 16), (16, 7), (30, 16)], RED)
    c.rect(14, 18, 18, 26, RED, outline=None); c.rect(11, 21, 21, 23, RED, outline=None)
    return c.done()


def i_siege_workshop():
    c = Cv()
    c.line((4, 27), (24, 27), OUTLINE, 5); c.line((4, 27), (24, 27), WOOD, 3)
    c.poly([(6, 27), (12, 15), (14, 15), (11, 27)], WOOD)
    c.poly([(18, 27), (15, 15), (17, 15), (23, 27)], WOOD)
    c.line((26, 6), (10, 18), OUTLINE, 4); c.line((26, 6), (10, 18), PLANK, 2)
    c.circ((8, 8), 4, STONE, OUTLINE)
    c.line((8, 12), (10, 18), DARK, 1)
    c.circ((9, 28), 3, WOOD_D); c.circ((23, 28), 3, WOOD_D)
    return c.done()


def i_castle():
    c = Cv()
    c.rect(3, 12, 11, 28, STONE); c.rect(21, 12, 29, 28, STONE)
    c.rect(10, 16, 22, 28, STONE_L)
    crenels(c, 3, 11, 12, 2); crenels(c, 21, 29, 12, 2)
    crenels(c, 10, 22, 16, 3)
    c.rect(12.5, 4, 19.5, 16, STONE)
    crenels(c, 12.5, 19.5, 5, 2)
    flag(c, 16, -2, CLOTH)
    door(c, 13.5, 20, 5, 8, DARK)
    c.rect(6, 17, 8, 21, DARK, outline=None); c.rect(24, 17, 26, 21, DARK, outline=None)
    return c.done()


def i_watch_tower():
    c = Cv()
    c.poly([(11, 28), (12, 10), (20, 10), (21, 28)], STONE)
    c.poly([(9, 10), (16, 2), (23, 10)], ROOF)
    c.rect(14, 14, 18, 19, DARK, outline=None)
    c.rect(8, 28, 24, 30, STONE_D)
    return c.done()


def i_guard_tower():
    c = Cv()
    c.poly([(10, 28), (11, 9), (21, 9), (22, 28)], STONE)
    c.poly([(7, 9), (7, 6), (25, 6), (25, 9)], STONE_D)
    crenels(c, 7, 25, 6, 4)
    c.rect(14, 13, 18, 19, DARK, outline=None)
    c.poly([(8, 28), (24, 28), (26, 30), (6, 30)], STONE_D)
    c.line((16, 22), (16, 27), STONE_D, 1)
    return c.done()


def i_keep():
    c = Cv()
    c.rect(5, 10, 27, 28, STONE)
    c.rect(5, 10, 9, 28, STONE_D, outline=None)
    crenels(c, 5, 27, 10, 4)
    c.rect(13, 14, 19, 18, DARK, outline=None)
    door(c, 13, 21, 6, 7, DARK)
    flag(c, 16, 0, RED)
    return c.done()


def i_bombard_tower():
    c = Cv()
    c.poly([(7, 29), (9, 9), (23, 9), (25, 29)], STONE)
    c.poly([(7, 29), (9, 9), (13, 9), (12, 29)], STONE_D, outline=None)
    c.poly([(7, 9), (7, 5), (25, 5), (25, 9)], STONE_D)
    crenels(c, 7, 25, 5, 4)
    c.line((15, 18), (30, 13), OUTLINE, 7); c.line((15, 18), (30, 13), STEEL_D, 4.5)
    c.circ((30, 13), 2.2, DARK, outline=None)
    c.circ((15, 18), 3.6, STEEL_D, OUTLINE)
    c.circ((4, 27), 2.6, DARK, OUTLINE)
    return c.done()


def i_university():
    c = Cv()
    c.poly([(2, 12), (16, 3), (30, 12)], STONE_L)
    c.circ((16, 9), 2.4, CLOTH, OUTLINE)
    for x in (5, 11, 17, 23):
        c.rect(x, 13, x + 4, 25, CREAM)
    c.rect(2, 25, 30, 29, STONE)
    return c.done()


def i_barracks():
    c = Cv()
    c.poly([(3, 28), (3, 16), (16, 5), (29, 16), (29, 28)], PLANK)
    c.poly([(3, 16), (16, 5), (29, 16), (16, 13)], ROOF, outline=None)
    c.poly([(3, 16), (16, 5), (29, 16)], None, OUTLINE, 1)
    c.line((9, 26), (23, 14), OUTLINE, 4); c.line((9, 26), (23, 14), STEEL, 2)
    c.line((23, 26), (9, 14), OUTLINE, 4); c.line((23, 26), (9, 14), STEEL, 2)
    return c.done()


def i_archery_range():
    c = Cv()
    c.line((8, 30), (14, 18), OUTLINE, 3); c.line((24, 30), (18, 18), OUTLINE, 3)
    c.circ((16, 12), 11, WHITE, OUTLINE)
    c.circ((16, 12), 8, BLUE, OUTLINE); c.circ((16, 12), 5.5, WHITE, OUTLINE)
    c.circ((16, 12), 3.5, RED, OUTLINE); c.circ((16, 12), 1.3, GOLD, outline=None)
    c.line((3, 28), (17, 13), OUTLINE, 3); c.line((3, 28), (17, 13), WOOD, 1.4)
    c.poly([(2, 26), (6, 26), (4, 30)], RED, outline=None)
    return c.done()


def i_stable():
    c = Cv()
    c.poly([(3, 28), (3, 14), (16, 4), (29, 14), (29, 28)], ROOF)
    c.poly([(7, 28), (7, 15), (16, 8), (25, 15), (25, 28)], PLANK_D, outline=None)
    box = [9 * S, 10 * S, 23 * S, 25 * S]
    c.d.arc(box, -35, 215, fill=OUTLINE, width=int(6.5 * S))
    c.d.arc(box, -35, 215, fill=STEEL, width=int(4 * S))
    for a in ((10.2, 20.5), (21.8, 20.5)):
        c.circ(a, 0.9, DARK, outline=None)
    c.rect(2, 28, 30, 30, WOOD_D, outline=None)
    return c.done()


def i_chest():
    c = Cv()
    c.poly([(3, 14), (5, 6), (27, 6), (29, 14)], WOOD)
    c.rect(3, 14, 29, 28, PLANK)
    c.rect(3, 14, 29, 17, WOOD_D, outline=None)
    c.rect(3, 22, 29, 24, WOOD_D, outline=None)
    c.rect(13, 14, 19, 21, GOLD, OUTLINE)
    c.rect(15, 16, 17, 19, DARK, outline=None)
    return c.done()


def i_palisade_wall():
    c = Cv()
    for i, x in enumerate(range(3, 29, 5)):
        top = 6 + (i % 2) * 2
        c.poly([(x, 28), (x, top + 3), (x + 2, top), (x + 4, top + 3), (x + 4, 28)], PLANK if i % 2 else WOOD)
    c.rect(2, 16, 30, 18, PLANK_D, outline=None)
    c.rect(2, 24, 30, 26, PLANK_D, outline=None)
    return c.done()


def i_stone_wall():
    c = Cv()
    c.rect(3, 12, 29, 28, STONE)
    crenels(c, 3, 29, 12, 4)
    for y in (17, 22):
        c.line((3, y), (29, y), STONE_D, 1)
    for x, y0 in ((9, 12), (18, 17), (12, 22), (23, 12), (25, 22)):
        c.line((x, y0), (x, y0 + 5), STONE_D, 1)
    return c.done()


def i_fortified_wall():
    c = Cv()
    c.rect(3, 10, 29, 28, STONE_D)
    c.rect(3, 20, 29, 28, (70, 72, 82, 255))
    crenels(c, 3, 29, 10, 5)
    for y in (15, 20):
        c.line((3, y), (29, y), OUTLINE, 1)
    for x, y0 in ((9, 10), (18, 15), (12, 20), (23, 10), (25, 20)):
        c.line((x, y0), (x, y0 + 5), OUTLINE, 1)
    c.rect(3, 15, 29, 16, STONE, outline=None)
    return c.done()


def i_palisade_gate():
    c = Cv()
    for x in (3, 22):
        for i, xx in enumerate((x, x + 4)):
            top = 6 + (i % 2) * 2
            c.poly([(xx, 28), (xx, top + 3), (xx + 2, top), (xx + 4, top + 3), (xx + 4, 28)], PLANK if i % 2 else WOOD)
    c.rect(11, 8, 21, 12, PLANK_D, outline=None)                       # xà ngang
    c.rect(11, 14, 21, 28, PLANK, OUTLINE)                             # cánh cổng
    c.line((16, 14), (16, 28), PLANK_D, 1)
    c.line((11, 19), (21, 19), PLANK_D, 1)
    return c.done()


def i_stone_gate():
    c = Cv()
    c.rect(3, 8, 11, 28, STONE)
    c.rect(21, 8, 29, 28, STONE)
    crenels(c, 3, 11, 8, 3)
    crenels(c, 21, 29, 8, 3)
    c.rect(11, 8, 21, 14, STONE)                                       # vòm
    for x in range(12, 21, 3):
        c.line((x, 14), (x, 28), DARK, 1)                              # chấn song
    c.line((11, 19), (21, 19), DARK, 1)
    for y in (13, 19, 24):
        c.line((3, y), (11, y), STONE_D, 1)
        c.line((21, y), (29, y), STONE_D, 1)
    return c.done()


ICONS = {n[2:]: f for n, f in list(globals().items()) if n.startswith("i_")}


def main():
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(os.path.join(ROOT, "cmd"), exist_ok=True)
    sheet = []
    for k, f in ICONS.items():
        im = f()
        if k == "chest":
            im.save(os.path.join(ROOT, "cmd", "chest.png"))
        else:
            im.save(os.path.join(OUT, k + ".png"))
        sheet.append(im)
    if "--preview" in sys.argv:
        p = sys.argv[sys.argv.index("--preview") + 1]
        W = 6
        sh = Image.new("RGBA", (W * 76, ((len(sheet) + W - 1) // W) * 76), (46, 34, 22, 255))
        for i, im in enumerate(sheet):
            t = im.resize((72, 72), Image.NEAREST)
            sh.alpha_composite(t, ((i % W) * 76 + 2, (i // W) * 76 + 2))
        sh.save(p)


if __name__ == "__main__":
    main()
