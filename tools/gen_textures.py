#!/usr/bin/env python3
"""
Generate textures for all item sets in aoe2_sets.py (v2: material shading).   Needs: pip install pillow

  python3 tools/gen_textures.py                 # write textures into src/main/resources
  python3 tools/gen_textures.py --preview x.png # only output a preview image

DYE MECHANISM (like vanilla leather armour):
  <name>.png            GREY layer, multiplied by dye colour  (cloth)
  <name>_overlay.png    keeps its colour                      (metal, leather, bronze, chainmail)
Worn armour has 4 files: layer_1, layer_1_overlay, layer_2, layer_2_overlay.
"""
import os
import random
import sys

from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from aoe2_sets import SETS, PIECES, SHIELDS, SECOND_WEAPONS  # noqa: E402

TEX = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures")
ITEM_DIR = os.path.join(TEX, "item")
ARMOR_DIR = os.path.join(TEX, "models", "armor")


def hexc(h, a=255):
    if isinstance(h, int):
        return ((h >> 16) & 255, (h >> 8) & 255, h & 255, a)
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def shade(c, f):
    return tuple(min(255, max(0, int(v * f))) for v in c[:3]) + (c[3],)


OUTLINE_T = (40, 40, 44, 255)
CLOTH = (228, 228, 228, 255)          # grey to be multiplied by dye colour
STEEL = hexc("a9b0ba")
STEEL_BLADE = hexc("c3cad2")
BRONZE = hexc("b0843c")
LEATHER = hexc("6e4526")
LEATHER_LT = hexc("8f5e34")
LEATHER_DK = hexc("3a2615")
TRIM = hexc("dccfa4")
WOOD = hexc("8b6a3c")
WOOD_DK = hexc("5e4526")
WOOD_LT = hexc("b08a52")
RED = hexc("c83c3c")
WHITE = hexc("ecece6")
OUT_DARK = hexc("1d1d26")
SLIT = hexc("15151b")
CREAM = hexc("d8d0ba")
FUR = hexc("dcd8cc")
ORANGE = hexc("e27028")        # v202: Fire Lancer's flame crest
DARK = hexc("34363c")          # v202: black cloth (Smoke Bomber)
GLASS = hexc("8ed2e6")
GOLD = shade(BRONZE, 1.4)

KIND_OF = {CLOTH: "cloth", STEEL: "steel", STEEL_BLADE: "steel", LEATHER: "leather", LEATHER_LT: "leather",
           LEATHER_DK: "leather", TRIM: "trim", BRONZE: "bronze"}

KIND_OF[CREAM] = "cloth"
KIND_OF[DARK] = "cloth"
KIND_OF[FUR] = "cloth"

MAIL_TILE = {(0, 0): hexc("bcc4ce"), (1, 0): hexc("8d95a0"), (0, 1): hexc("8d95a0"), (1, 1): hexc("565e69")}


def mail_color(x, y, v=0.0):
    return shade(MAIL_TILE[(x % 2, y % 2)], 1.06 - 0.16 * v)


# =================================================================== ICON 16x16
def rect(x0, y0, x1, y1):
    return {(x, y) for y in range(y0, y1 + 1) for x in range(x0, x1 + 1)}


def _run(mask, x, y, dx, dy):
    n, cx, cy = 0, x + dx, y + dy
    while (cx, cy) in mask:
        n += 1
        cx += dx
        cy += dy
    return n


def shade_mask(mask, base, kind="flat"):
    """Shade a pixel region with light from the top left: light on top/left edges, dark bottom/right,
    plus soft dark patches for volume, and material grain."""
    out = {}
    for (x, y) in mask:
        tl = min(_run(mask, x, y, -1, 0), _run(mask, x, y, 0, -1))
        br = min(_run(mask, x, y, 1, 0), _run(mask, x, y, 0, 1))
        f = 1.0
        if tl == 0 and br > 0:
            f = 1.22
        elif br == 0 and tl > 0:
            f = 0.64
        elif br == 1 and tl >= 1:
            f = 0.84
        elif tl == 1 and br >= 2:
            f = 1.08
        if kind == "cloth":
            f *= 1.0 + (0.022 if (x + y) % 2 == 0 else -0.022)
        elif kind == "steel":
            f *= 1.0 + 0.035 * (((x * 3 + y * 5) % 4) - 1.5) / 1.5
        elif kind == "leather":
            f *= 1.0 + 0.05 * (((x * 7 + y * 13) % 5) - 2) / 2
        out[(x, y)] = shade(base, f)
    return out


class Canvas:
    """Icons have 2 layers: t = dye layer (grey), o = fixed layer."""

    def __init__(self):
        self.t, self.o = {}, {}

    def tint(self, mask, base=CLOTH):
        for p, c in shade_mask(mask, base, "cloth").items():
            self.t[p] = c
            self.o.pop(p, None)

    def over(self, mask, base):
        for p, c in shade_mask(mask, base, KIND_OF.get(base, "flat")).items():
            self.o[p] = c
            self.t.pop(p, None)

    def mail(self, mask):
        ys = [p[1] for p in mask] or [0]
        y0, y1 = min(ys), max(ys)
        for (x, y) in mask:
            self.o[(x, y)] = mail_color(x, y, (y - y0) / max(1, y1 - y0))
            self.t.pop((x, y), None)

    def px_o(self, p, c):
        self.o[p] = c
        self.t.pop(p, None)

    def px_t(self, p, c=CLOTH):
        self.t[p] = c
        self.o.pop(p, None)

    def mod(self, points, f):
        """Lighten/darken existing pixels (folds, seams...)."""
        for p in points:
            if p in self.t:
                self.t[p] = shade(self.t[p], f)
            elif p in self.o:
                self.o[p] = shade(self.o[p], f)

    def render(self):
        T = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        O = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
        for (x, y), c in self.t.items():
            if 0 <= x < 16 and 0 <= y < 16:
                T.putpixel((x, y), c)
        for (x, y), c in self.o.items():
            if 0 <= x < 16 and 0 <= y < 16:
                O.putpixel((x, y), c)
        union = set(self.t) | set(self.o)
        for y in range(16):
            for x in range(16):
                if (x, y) not in union:
                    for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                        if (x + dx, y + dy) in union:
                            T.putpixel((x, y), OUTLINE_T)
                            break
        return T, O


# ----------------------------------------------------------------- hat
def dome(y0=2, y1=8, cy=8.5, ry=6.5, rx=6.0):
    return {(x, y) for y in range(y0, y1 + 1) for x in range(16)
            if ((x - 7.5) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0}


def cone(y0=1, y1=8):
    return {(x, y) for y in range(y0, y1 + 1) for x in range(16) if abs(x - 7.5) <= 1 + (y - y0) * 0.62}


def ellipse(cx, cy, rx, ry):
    return {(x, y) for y in range(16) for x in range(16) if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0}


LION = [(1, 0), (2, 0), (1, 1), (2, 1), (3, 1), (0, 2), (1, 2), (2, 2), (1, 3), (2, 3), (3, 3), (1, 4), (3, 4)]


def helmet_icon(style):
    c = Canvas()
    if style == "cap":                     # Militia: round iron helmet + cloth band
        c.over(dome(), STEEL)
        c.tint(rect(2, 9, 13, 10))
        c.over(rect(2, 11, 4, 13) | rect(11, 11, 13, 13) | rect(7, 11, 8, 13), STEEL)
        for x in (4, 7, 8, 11):
            c.px_o((x, 9), BRONZE)
        for p in ((7, 3), (6, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "nasal":                 # Man-at-Arms: conical helm with nasal + chain aventail
        c.mail(rect(2, 11, 4, 13) | rect(11, 11, 13, 13) | rect(5, 12, 10, 13))
        c.over(cone(1, 8), STEEL)
        c.tint(rect(2, 9, 13, 10))
        c.over(rect(7, 11, 8, 13), STEEL)
        for p in ((7, 2), (7, 3), (7, 4), (6, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        for x in (3, 7, 8, 12):
            c.px_o((x, 9), BRONZE)
    elif style == "bascinet":              # Long Swordsman: visored bascinet + mail collar + cloth crest
        c.mail(rect(2, 9, 13, 14))
        c.over(dome(1, 9, 9.0, 8.0, 6.2), STEEL)
        visor = rect(4, 7, 11, 8) | rect(5, 9, 10, 10) | rect(6, 11, 9, 12)
        c.over(visor, shade(STEEL, 1.08))
        for x in range(5, 11):
            c.px_o((x, 8), SLIT)
        for p in ((7, 10), (8, 10), (7, 12), (8, 12)):
            c.px_o(p, SLIT)
        c.tint({(7, 0), (8, 0), (7, 1), (8, 1), (7, 2), (8, 2)})
        for p in ((5, 3), (4, 4), (4, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        for p in ((4, 7), (11, 7)):
            c.px_o(p, BRONZE)
    elif style == "kettle":                # Pikeman: wide brimmed kettle hat
        c.over(ellipse(7.5, 9.0, 7.4, 2.7), STEEL)
        c.over(dome(2, 8, 8.5, 6.2, 4.6), STEEL)
        c.tint(rect(4, 7, 11, 8))
        for x in (5, 7, 8, 10):
            c.px_o((x, 8), BRONZE)
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        for x in (4, 11):
            for y in (12, 13):
                c.px_o((x, y), LEATHER)
        c.mod([(x, 11) for x in range(2, 14)], 0.78)
    elif style in ("hood_cap", "hood"):    # Spearman: hood + iron cap / Archer: pointed hood + feather
        top = dome() if style == "hood_cap" else cone(1, 8)
        hood = top | rect(2, 9, 13, 11) | rect(2, 12, 4, 13) | rect(11, 12, 13, 13)
        hood -= rect(5, 10, 10, 13)
        c.tint(hood)
        c.mod([(7, y) for y in range(5, 9)] + [(8, y) for y in range(5, 9)], 0.88)
        if style == "hood_cap":
            c.over({p for p in dome() if p[1] <= 5}, STEEL)
            for p in ((6, 3), (5, 4)):
                c.px_o(p, shade(STEEL, 1.4))
        else:
            for p, col in (((12, 2), RED), ((13, 1), RED), ((12, 3), WHITE), ((11, 4), WHITE)):
                c.px_o(p, col)
    elif style in ("robin", "robin_elite"):   # Longbowman: round iron helmet with small brim / Elite: helm with nasal + mail coif
        if style == "robin_elite":
            c.mail((rect(2, 9, 13, 13)) - rect(5, 9, 10, 12))
        c.over(dome(1, 8, 9.0, 7.4, 6.0) if style == "robin" else cone(2, 8), STEEL)
        c.over(rect(1, 8, 14, 9) if style == "robin" else rect(2, 8, 13, 8), shade(STEEL, 0.92))
        c.tint(rect(3, 7, 12, 7))                                  # coloured cloth band around the helmet
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        if style == "robin_elite":
            c.over(rect(7, 9, 8, 11), STEEL)                        # nasal
            c.px_o((7, 2), BRONZE)
        else:
            c.mod([(x, 9) for x in range(1, 15)], 0.78)
    elif style in ("frank", "frank_elite"):   # Throwing Axeman: gold banded iron helm + nasal / Elite: gold helm, green plume, mail coif
        gold = (216, 176, 74, 255)
        elite = style == "frank_elite"
        if elite:
            c.mail(rect(2, 9, 13, 13) - rect(5, 9, 10, 12))
        c.over(dome(1, 8, 9.0, 7.0, 5.8), gold if elite else STEEL)
        c.over(rect(3, 7, 12, 7), gold if not elite else shade(gold, 0.85))
        c.over(rect(7, 8, 8, 11), gold if elite else STEEL)
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(gold if elite else STEEL, 1.35))
        if elite:
            c.tint({(4, 0), (5, 0), (3, 1), (4, 1), (2, 2), (3, 2), (2, 3), (2, 4)})
        else:
            c.tint(rect(2, 10, 4, 12) | rect(11, 10, 13, 12))
            c.mod([(x, 8) for x in range(2, 14)], 0.8)
    elif style in ("cata", "cata_elite"):     # Cataphract: gold banded steel helm, green plume, chain veil
        elite = style == "cata_elite"
        c.mail(rect(3, 8, 12, 13) - rect(5, 8, 10, 8))
        c.over(dome(1, 8, 9.0, 7.0, 5.8), STEEL)
        c.over(rect(3, 7, 12, 7), (216, 176, 74, 255))
        c.over(rect(7, 8, 8, 10), STEEL)
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.35))
        c.tint({(8, 0), (9, 0), (7, 1), (8, 1), (6, 2), (7, 2), (6, 3), (6, 4)} if not elite else
               {(8, 0), (9, 0), (10, 0), (7, 1), (8, 1), (9, 1), (6, 2), (7, 2), (6, 3), (5, 4)})
        if elite:
            c.over(rect(2, 8, 3, 9) | rect(12, 8, 13, 9), (216, 176, 74, 255))
    elif style in ("mangudai", "mangudai_elite"):   # Mangudai: gold pointed cap + red plume / Elite: ridged gold helm, green spike
        gold = (216, 176, 74, 255)
        elite = style == "mangudai_elite"
        c.mail(rect(2, 10, 13, 13) - rect(5, 10, 10, 12))
        c.over(cone(1, 8) if not elite else cone(0, 8), gold)
        c.over(rect(2, 8, 13, 9), shade(gold, 0.82))
        for x in range(3, 13, 2):
            c.px_o((x, 8), shade(gold, 1.25))
        if elite:
            for y in range(2, 8, 2):
                c.mod([(x, y) for x in range(5, 11)], 0.8)
            c.tint({(7, 0), (8, 0)})
        else:
            c.over(rect(7, 4, 8, 5), shade(gold, 1.3))
            c.tint({(8, 0), (9, 0), (10, 1), (10, 2), (9, 1), (11, 2)})
        for p in ((6, 3), (5, 5)):
            c.px_o(p, shade(gold, 1.35))
    elif style == "light_cav":             # Light Cavalry: round iron helmet + cloth face wrap
        c.over(dome(2, 8, 8.5, 6.2, 5.4), STEEL)
        c.over(rect(3, 7, 12, 7), shade(STEEL, 0.9))
        c.tint(rect(4, 9, 11, 12) | rect(3, 8, 4, 10) | rect(11, 8, 12, 10))
        c.mod([(x, 12) for x in range(4, 12)], 0.82)
        c.mod([(7, y) for y in range(9, 12)], 0.9)
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        c.px_o((7, 2), BRONZE)
    elif style == "headwrap":              # Skirmisher: head wrap
        c.tint(dome(3, 8, 8.5, 5.5, 5.8) | rect(2, 9, 13, 10))
        c.over(rect(2, 8, 13, 8), LEATHER)
        c.tint(rect(12, 11, 13, 13))
        c.mod([(x, y) for x, y in ((6, 4), (7, 5), (9, 4), (10, 5))], 0.85)
    elif style == "brim":                  # Scout Cavalry: cloth cap with leather brim
        c.tint(dome(3, 8, 8.5, 5.5, 5.5))
        c.over(rect(1, 9, 14, 10), LEATHER_LT)
        for p in ((7, 6), (8, 6)):
            c.px_o(p, BRONZE)
        c.mod([(x, 10) for x in range(1, 15)], 0.8)
    elif style == "coif":                  # Pillager: mail coif + padded cloth cap
        coif = (dome() | rect(2, 9, 13, 12)) - rect(5, 9, 10, 12)
        c.mail(coif)
        c.tint({p for p in dome() if p[1] <= 5})
        c.over(rect(3, 6, 12, 6), LEATHER)
        c.mod([(7, y) for y in range(3, 6)], 0.88)
    elif style == "turban":                # Elite Skirmisher: small iron cap with a wrap
        c.over(dome(3, 8, 8.5, 5.5, 5.5), STEEL)
        c.tint(dome(1, 6, 6.5, 4.8, 6.4))
        c.mod([(5, 3), (6, 4), (7, 5), (8, 3), (9, 4), (10, 5)], 0.82)
        c.tint(rect(12, 8, 13, 11))
        c.over(rect(7, 9, 8, 12), STEEL)
    elif style == "conical":               # Cavalry Archer: fur trimmed pointed hat
        c.tint(cone(1, 8))
        c.over(rect(2, 9, 13, 10), FUR)
        c.mod([(x, 9) for x in range(3, 13, 2)] + [(x, 10) for x in range(2, 13, 2)], 0.9)
        c.tint(rect(2, 11, 3, 13)); c.tint(rect(12, 11, 13, 13))
        c.mod([(7, y) for y in range(3, 8)], 0.88)
    elif style == "cervelliere":           # Mounted Crossbowman: round steel cap, coloured knob, mail collar
        c.mail((rect(2, 9, 13, 13)) - rect(5, 9, 10, 12))
        c.over(dome(), STEEL)
        c.tint({p for p in dome() if p[1] <= 5})
        c.over(rect(3, 6, 12, 7), STEEL)
        for x in (4, 7, 8, 11):
            c.px_o((x, 7), BRONZE)
        for p in ((6, 3), (5, 4)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "greathelm":             # Knight: closed great helm, player colour crest
        shape = (rect(3, 3, 12, 12) - {(3, 3), (12, 3)}) | rect(4, 2, 11, 2)
        c.over(shape, STEEL)
        for x in range(4, 12):
            c.px_o((x, 6), SLIT)
        for p in ((6, 9), (9, 9), (7, 10), (8, 10), (6, 11), (9, 11)):
            c.px_o(p, SLIT)
        for p in ((4, 3), (11, 3), (4, 12), (11, 12)):
            c.px_o(p, BRONZE)
        c.mod([(x, 12) for x in range(3, 13)] + [(x, 11) for x in range(3, 13)], 0.85)
        c.tint({(7, 0), (8, 0), (6, 1), (7, 1), (8, 1), (9, 1), (7, 2), (8, 2)})
    elif style == "turban_helm":           # Camel Rider: pointed cap with wrap, mail collar
        c.mail(rect(2, 10, 13, 13) - rect(5, 10, 10, 12))
        c.over(cone(0, 8), STEEL)
        c.over({(7, 0), (8, 0)}, shade(STEEL, 1.3))
        c.tint(rect(2, 7, 13, 9))
        c.mod([(x, 8) for x in range(3, 13, 2)], 0.82)
        c.tint({(12, 10), (13, 10), (13, 11), (13, 12)})
        for p in ((6, 3), (6, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "plume_conical":         # Steppe Lancer: pointed steel helm, horsehair plume
        c.mail(rect(2, 9, 13, 13) - rect(5, 9, 10, 12))
        c.over(cone(2, 8), STEEL)
        c.over(rect(3, 8, 12, 8), LEATHER)
        c.over(rect(7, 9, 8, 12), STEEL)
        c.tint({(7, 0), (8, 0), (7, 1), (8, 1), (9, 1), (7, 2), (8, 2), (9, 2), (10, 3), (10, 4), (11, 5)})
        c.mod([(8, 1), (9, 2)], 0.82)
        for p in ((6, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "sallet":                # Two-Handed Swordsman: sallet with chin guard + cloth band + feather
        c.mail(rect(3, 10, 12, 13) - rect(6, 10, 9, 12))
        c.over(dome(1, 9, 9.0, 8.2, 6.4), STEEL)
        c.over(rect(4, 8, 11, 9), shade(STEEL, 1.08))              # eye guard
        for x in range(5, 11):
            c.px_o((x, 8), SLIT)
        c.over(rect(6, 10, 9, 12), shade(STEEL, 0.95))             # bevor covering the chin
        for p in ((7, 11), (8, 11)):
            c.px_o(p, SLIT)
        c.tint(rect(3, 6, 12, 6))                                  # cloth band around the helmet
        c.mod([(x, 6) for x in range(4, 12, 2)], 0.82)
        c.tint({(11, 0), (12, 1), (12, 2), (13, 3), (13, 4), (12, 4)})   # feather
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        for p in ((4, 8), (11, 8)):
            c.px_o(p, BRONZE)
    elif style == "champion_helm":         # Champion: closed gold trimmed armet, big plume
        shape = (rect(3, 4, 12, 13) - {(3, 4), (12, 4), (3, 13), (12, 13)}) | rect(4, 3, 11, 3)
        c.over(shape, STEEL)
        c.over(rect(7, 3, 8, 12), shade(STEEL, 1.12))              # hat ridge
        for x in range(4, 12):
            c.px_o((x, 7), SLIT)
        for p in ((5, 10), (10, 10), (5, 12), (10, 12), (6, 11), (9, 11)):
            c.px_o(p, SLIT)
        for x in range(4, 12):
            c.px_o((x, 4), BRONZE)
            c.px_o((x, 13), shade(BRONZE, 0.8))
        for p in ((3, 8), (12, 8)):
            c.px_o(p, BRONZE)
        c.tint({(6, 1), (7, 0), (8, 0), (9, 0), (10, 1), (11, 2), (11, 3), (12, 4), (12, 5), (12, 6), (11, 7), (7, 1),
                (8, 1), (9, 1), (7, 2), (8, 2), (9, 2), (10, 2)})
        c.mod([(8, 1), (9, 2), (11, 4), (12, 6)], 0.82)
        c.px_o((7, 3), shade(BRONZE, 1.2))
    elif style == "morion":                # Halberdier: morion with steel comb, curved brim
        c.mail(rect(3, 11, 4, 13) | rect(11, 11, 12, 13))
        brim = ellipse(7.5, 9.0, 7.4, 2.4)
        c.over(brim | {(0, 7), (15, 7), (1, 8), (14, 8)}, STEEL)   # brim curved at both ends
        c.over(dome(3, 8, 8.5, 6.0, 4.6), STEEL)
        c.over(rect(7, 0, 8, 6), shade(STEEL, 1.15))               # steel comb
        c.over({(6, 3), (9, 3), (6, 4), (9, 4)}, shade(STEEL, 0.9))
        c.tint(rect(4, 7, 11, 7))                                  # cloth band
        for x in (4, 7, 8, 11):
            c.px_o((x, 8), BRONZE)
        for x in (4, 11):
            for y in (12, 13):
                c.px_o((x, y), LEATHER)
        c.mod([(x, 10) for x in range(2, 14)], 0.78)
        for p in ((5, 4), (5, 5), (4, 6)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "paladin_helm":          # Paladin: closed armet with gold cross, tall plume
        shape = (rect(3, 3, 12, 13) - {(3, 3), (12, 3), (3, 13), (12, 13)}) | rect(4, 2, 11, 2)
        c.over(shape, STEEL)
        for x in range(4, 12):
            c.px_o((x, 6), SLIT)                                   # eye slit
        c.over(rect(7, 7, 8, 12) | rect(5, 9, 10, 9), BRONZE)      # gold cross on the face
        for x in range(4, 12):
            c.px_o((x, 13), shade(BRONZE, 0.8))
        for p in ((4, 3), (11, 3)):
            c.px_o(p, BRONZE)
        c.tint({(6, 0), (7, 0), (8, 0), (9, 0), (5, 1), (6, 1), (7, 1), (8, 1), (9, 1), (10, 1), (10, 2), (11, 2),
                (11, 3), (12, 4), (12, 5)})
        c.mod([(8, 0), (9, 1), (11, 3)], 0.84)
        c.mod([(x, 12) for x in range(4, 12)], 0.85)
    elif style == "shako":                 # Hussar: tall shako with gold braid, feather
        c.tint(rect(4, 2, 11, 9))
        c.over(rect(4, 1, 11, 1), LEATHER)                         # hat top
        c.over(rect(3, 10, 12, 10), LEATHER)                       # visor
        c.over(rect(3, 10, 4, 12) | rect(11, 10, 12, 12), LEATHER) # chinstrap
        for x in range(4, 12):
            c.px_o((x, 5), BRONZE if x % 2 == 0 else shade(BRONZE, 0.8))   # gold braid
        for p in ((7, 7), (8, 7)):
            c.px_o(p, BRONZE)                                      # badge
        c.mod([(5, y) for y in range(3, 9)] + [(10, y) for y in range(3, 9)], 0.9)
        for p, col in (((12, 0), WHITE), ((13, 1), WHITE), ((12, 1), RED), ((13, 2), RED), ((12, 2), WHITE)):
            c.px_o(p, col)
    elif style == "saracen_helm":          # Heavy Camel Rider: spiked steel pointed helm, thick wrap, mail collar
        c.mail(rect(2, 10, 13, 13) - rect(5, 10, 10, 12))
        c.over(dome(2, 9, 9.0, 7.2, 5.4), STEEL)
        c.over({(7, 0), (8, 0), (7, 1), (8, 1)}, shade(STEEL, 1.3))   # spike on top
        c.tint(rect(3, 6, 12, 8))                                  # wrap
        c.mod([(x, 7) for x in range(3, 13, 2)] + [(x, 6) for x in range(4, 13, 2)], 0.8)
        c.over(rect(7, 9, 8, 12), STEEL)                           # nasal
        for p in ((7, 4), (8, 4)):
            c.px_o(p, BRONZE)
        for p in ((6, 3), (5, 4), (4, 5)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "horsehair_helm":        # Elite Steppe Lancer: fur trimmed steel pointed helm, long horsehair
        c.mail(rect(2, 10, 13, 13) - rect(5, 10, 10, 12))
        c.over(cone(1, 9), STEEL)
        c.over(rect(2, 8, 13, 9), FUR)
        c.mod([(x, 9) for x in range(3, 13, 2)] + [(x, 8) for x in range(2, 13, 2)], 0.88)
        c.over(rect(7, 10, 8, 12), STEEL)
        c.tint({(7, 0), (8, 0), (8, 1), (9, 1), (9, 2), (10, 2), (10, 3), (11, 3), (11, 4), (12, 4), (12, 5),
                (13, 5), (13, 6), (13, 7), (12, 6)})
        c.mod([(9, 2), (11, 4), (13, 6)], 0.82)
        for p in ((6, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "barbute":               # Arbalester: barbute with T slot, cloth band, mail collar
        c.mail(rect(3, 11, 12, 13) - rect(6, 11, 9, 12))
        shape = ellipse(7.5, 6.3, 5.7, 5.4) | rect(4, 8, 11, 11) - {(4, 11), (11, 11)}
        c.over(shape, STEEL)
        c.tint(rect(3, 3, 12, 3))                                  # cloth band around the forehead
        c.mod([(x, 3) for x in range(4, 12, 2)], 0.82)
        for x in (4, 5, 6, 9, 10, 11):
            c.px_o((x, 6), SLIT)                                   # eye slit (the T's horizontal arm)
        for y in (7, 8, 9, 10):
            c.px_o((7, y), SLIT)                                   # nasal (vertical arm, thin)
        for y in (7, 8, 9, 10):
            c.px_o((8, y), shade(STEEL, 1.15))
        c.tint({(7, 0), (8, 0), (7, 1), (8, 1)})
        for p in ((5, 3), (4, 4), (4, 5)):
            c.px_o(p, shade(STEEL, 1.4))
        for p in ((3, 6), (12, 6)):
            c.px_o(p, BRONZE)
    elif style == "kalpak":                # Heavy Cavalry Archer: fur trimmed steel pointed helm, coloured cloth tail
        c.mail(rect(2, 10, 13, 13) - rect(5, 10, 10, 12))
        c.over(cone(0, 8), STEEL)
        c.over({(7, 0), (8, 0)}, shade(STEEL, 1.3))
        c.over(rect(2, 8, 13, 9), FUR)                             # fur trim
        c.mod([(x, 9) for x in range(3, 13, 2)] + [(x, 8) for x in range(2, 13, 2)], 0.88)
        c.tint({(12, 10), (13, 10), (13, 11), (13, 12), (12, 11)})   # cloth tails hanging by the ears
        c.mod([(13, 11)], 0.82)
        c.over(rect(7, 10, 8, 12), STEEL)                          # nasal
        for p in ((6, 3), (6, 4), (5, 5), (4, 6)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "highland":              # Highlander: round iron helmet, striped dyed band, upright feather
        c.over(dome(2, 9, 9.0, 6.6, 5.8), STEEL)
        c.tint(rect(3, 8, 12, 9))
        c.over(rect(7, 9, 8, 10), STEEL)
        for p_ in ((6, 4), (5, 5), (5, 6)):
            c.px_o(p_, shade(STEEL, 1.4))
        c.tint(rect(10, 0, 11, 4) | {(12, 1), (12, 2)})
    elif style == "bare":                  # Woad Raider: no helmet, only a neck ring/leather headband (forehead band icon)
        c.over(rect(3, 6, 12, 8), LEATHER)
        c.tint(rect(3, 7, 12, 7))
        for x in (4, 7, 11):
            c.px_o((x, 6), BRONZE)
    elif style == "celtic_helm":           # Elite Woad Raider: rounded gold helm, upright green feathers, cheek guards
        gold = (216, 176, 74, 255)
        c.over(dome(2, 9, 9.0, 6.4, 5.6), gold)
        c.over(rect(3, 8, 12, 8), shade(gold, 0.85))
        c.over(rect(2, 9, 3, 12) | rect(12, 9, 13, 12), gold)
        c.over(rect(7, 9, 8, 11), gold)
        for p_ in ((6, 4), (5, 5), (5, 6)):
            c.px_o(p_, shade(gold, 1.35))
        c.tint(rect(7, 0, 8, 3) | {(9, 1), (9, 2), (6, 1), (6, 2), (10, 3), (5, 3)})
    elif style == "huskarl":               # Huskarl: round steel helm with nasal, team dyed plume on top
        c.over(dome(2, 8, 8.0, 6.2, 5.0), STEEL)
        c.over(rect(2, 9, 13, 10), shade(STEEL, 0.82))
        c.over(rect(7, 9, 8, 12), STEEL)
        c.over(rect(7, 2, 9, 3), BRONZE)
        c.tint(rect(7, 0, 9, 2) | {(9, 1), (10, 2), (6, 2)})
        c.mod([(x, 9) for x in range(3, 13)], 1.12)
    elif style == "huskarl_elite":         # Elite Huskarl: gilded scale helm, rounded cone, team dyed plume
        gold = shade(BRONZE, 1.35)
        c.over(dome(1, 8, 8.2, 6.6, 6.4), gold)
        c.mod([(x, y) for x in range(2, 14) for y in range(2, 9) if (x + y) % 2 == 0], 0.86)
        c.over(rect(2, 9, 13, 11), shade(gold, 0.8))
        c.over(rect(7, 9, 8, 12), gold)
        c.over(rect(7, 0, 9, 2), BRONZE)
        c.tint(rect(9, 1, 11, 4) | {(11, 2), (12, 3), (10, 0)})
    elif style == "huohu":                 # Huo Hu Gunner: narrow brimmed round hat dyed team colour, small knob on top
        c.tint(ellipse(7.5, 9.5, 7.0, 1.8))
        c.tint(dome(2, 8, 8.0, 6.4, 5.4))
        c.mod([(x, 10) for x in range(1, 15)], 0.78)
        c.mod([(x, 9) for x in range(4, 12)], 0.9)
        c.over(rect(7, 1, 9, 3), BRONZE)
        c.px_o((8, 1), shade(BRONZE, 1.3))
    elif style == "chu_dome":              # Chu Ko Nu: round iron helmet with bronze rim, plume + team colour cloth hanging both sides (very unlike a pointed cap)
        c.tint(rect(3, 9, 12, 12) - rect(5, 9, 10, 11))
        c.over(dome(2, 8, 8.2, 6.0, 5.6), STEEL)
        c.over(rect(2, 8, 13, 8), BRONZE)
        c.over(rect(7, 1, 8, 2), BRONZE)
        c.tint({(7, 0), (8, 0), (9, 0), (7, 1), (8, 1), (9, 1), (10, 1), (10, 2), (11, 3)})
        c.mod([(9, 1), (10, 2)], 0.82)
        for p in ((6, 3), (5, 4), (5, 5)):
            c.px_o(p, shade(STEEL, 1.4))
    elif style == "chu_dome_elite":        # Elite Chu Ko Nu: gilded bronze helm with steel ridge, tall plume, team colour cloth
        c.tint(rect(3, 9, 12, 12) - rect(5, 9, 10, 11))
        c.over(dome(1, 8, 8.2, 6.6, 6.0), GOLD)
        c.over(rect(7, 1, 8, 8), STEEL)
        c.over(rect(2, 8, 13, 8), shade(GOLD, 0.78))
        c.tint(rect(9, 0, 11, 3) | {(8, 0), (12, 1), (12, 2)})
        c.mod([(10, 2), (11, 3)], 0.82)
        for p in ((5, 3), (4, 4), (4, 5)):
            c.px_o(p, shade(GOLD, 1.25))
    elif style == "fire_helm":             # Fire Lancer: round steel helmet with bronze rim, orange flame crest, mail collar
        c.mail(rect(2, 9, 13, 12) - rect(5, 9, 10, 11))
        c.over(dome(2, 8, 8.2, 6.0, 5.6), STEEL)
        c.over(rect(2, 8, 13, 8), BRONZE)
        c.over({(8, 0), (7, 1), (8, 1), (9, 1), (6, 2), (7, 2), (8, 2), (9, 2), (10, 2), (7, 3), (8, 3), (9, 3)}, ORANGE)
        c.mod([(8, 0), (8, 1)], 1.25)
    elif style == "fire_helm_elite":       # Elite Fire Lancer: gilded helm, tall two tier flame crest, mail collar
        c.mail(rect(2, 9, 13, 12) - rect(5, 9, 10, 11))
        c.over(dome(2, 8, 8.2, 6.2, 5.8), GOLD)
        c.over(rect(2, 8, 13, 8), shade(GOLD, 0.78))
        c.over({(8, 0), (7, 1), (8, 1), (9, 1), (6, 2), (7, 2), (8, 2), (9, 2), (10, 2), (7, 3), (8, 3), (9, 3), (6, 4), (7, 4), (8, 4), (9, 4)}, ORANGE)
        c.px_o((8, 0), hexc("f2c14a")); c.px_o((8, 1), hexc("f2c14a"))
    elif style == "bomber_hood":           # Smoke Bomber: team colour cloth hood + black face mask + goggles
        c.tint(dome(2, 9, 8.4, 6.8, 6.2) | rect(2, 9, 13, 12))
        c.over(rect(3, 9, 12, 12), DARK)
        c.over(rect(3, 6, 6, 8) | rect(9, 6, 12, 8), BRONZE)
        c.px_o((4, 7), GLASS); c.px_o((5, 7), GLASS); c.px_o((10, 7), GLASS); c.px_o((11, 7), GLASS)
        c.mod([(4, 10), (7, 10), (10, 10)], 1.25)
    elif style == "saiones":               # Royal Saiones: steel spangenhelm with crossed bronze bands + coloured cloth band, nasal, mail collar
        c.mail(rect(2, 9, 13, 13) - rect(5, 9, 10, 12))
        c.over(dome(1, 8, 8.4, 7.0, 6.0), STEEL)
        c.over(rect(7, 1, 8, 9), BRONZE)
        c.over(rect(2, 6, 13, 6), BRONZE)
        c.tint(rect(2, 7, 13, 8))
        c.over(rect(7, 9, 8, 12), STEEL)
        c.mod([(x, 7) for x in range(3, 13, 2)], 0.82)
    elif style == "slouch":                # Rocket Soldier: wide brimmed cloth hat, leather band, feather
        c.tint(ellipse(7.5, 9.0, 7.5, 2.4))
        c.tint(dome(2, 8, 8.5, 6.2, 4.8))
        c.mod([(x, 10) for x in range(1, 15)], 0.78)
        c.over(rect(4, 8, 11, 8), LEATHER)                         # leather band around the hat
        for x in (5, 8, 10):
            c.px_o((x, 8), BRONZE)
        c.mod([(7, y) for y in range(3, 7)], 0.88)                 # dent in the middle of the crown
        for p, col in (((11, 2), WHITE), ((12, 3), WHITE), ((12, 4), RED), ((11, 5), RED), ((13, 2), WHITE)):
            c.px_o(p, col)
    return c.render()


# ----------------------------------------------------------------- torso
def chest_icon(s):
    c = Canvas()
    body = rect(4, 3, 11, 14) - {(6, 3), (7, 3), (8, 3), (9, 3), (7, 4), (8, 4)}
    mode = s["sleeves"]
    short = (rect(1, 4, 3, 7) | {(2, 3), (3, 3)}, rect(12, 4, 14, 7) | {(12, 3), (13, 3)})
    long_ = (rect(1, 4, 3, 11) | {(2, 3), (3, 3)}, rect(12, 4, 14, 11) | {(12, 3), (13, 3)})
    kind = s["body"]
    if kind == "tint":
        c.tint(body)
        c.mod([(6, y) for y in range(6, 10)] + [(9, y) for y in range(6, 10)], 0.86)   # cloth folds
    elif kind == "cream":
        c.over(body, CREAM)
    elif kind == "mail":
        c.mail(body)
    elif kind in ("grey", "dark"):
        c.over(body, DARK if kind == "dark" else (96, 98, 104, 255))
    else:
        c.over(body, LEATHER_LT)
        if s.get("collar_tint"):
            for p in ((6, 3), (9, 3), (7, 4), (8, 4)):
                c.px_t(p)
    if s.get("quilt"):                              # gambeson quilting
        c.mod([(x, y) for (x, y) in body if y in (5, 8)], 0.86)
        c.mod([(x, y) for (x, y) in body if x in (6, 9) and 5 <= y <= 9], 0.9)
    if s.get("skirt_mail"):
        c.mail(rect(4, 12, 11, 14))
    if s.get("tassets"):                            # steel fauld (tiered plates)
        for i, y in enumerate((12, 13, 14)):
            c.over(rect(4, y, 11, y), shade(STEEL, 1.12 - 0.12 * i))
        c.px_o((7, 13), BRONZE); c.px_o((8, 13), BRONZE)
    cuff_y = None
    if mode == "short":
        c.tint(short[0]); c.tint(short[1]); cuff_y = 7
    elif mode == "long":
        c.tint(long_[0]); c.tint(long_[1]); cuff_y = 11
    elif mode == "long_cream":
        c.over(long_[0], CREAM); c.over(long_[1], CREAM)
        c.mod([(x, y) for x in (1, 2, 3, 12, 13, 14) for y in (6, 9)], 0.86)
    elif mode == "mail":
        c.mail(long_[0]); c.mail(long_[1])
    if s.get("sash"):                               # sash across the chest (player colour)
        for i in range(1, 11):
            dx = round(i * 0.5)
            c.px_t((5 + dx, 3 + i)); c.px_t((6 + dx, 3 + i))
    if s.get("ornate"):                             # embroidered gold flowers (Elite Chu Ko Nu)
        for p in ((6, 6), (9, 6), (6, 9), (9, 9), (7, 7), (8, 8)):
            c.px_o(p, GOLD)
    if s.get("flame"):                              # fiery orange trim / sash (Fire Lancer)
        for x in range(4, 12):
            c.px_o((x, 14), ORANGE)
        for i in range(1, 11):
            c.px_o((5 + round(i * 0.5), 3 + i), ORANGE)
    if s.get("trim"):
        for p in ((6, 3), (9, 3), (7, 4), (8, 4)):
            c.px_o(p, TRIM)
        if cuff_y:
            for x in (1, 2, 3, 12, 13, 14):
                c.px_o((x, cuff_y), TRIM)
        for x in range(4, 12):
            c.px_o((x, 14), TRIM)
        c.mod([(x, 14) for x in range(5, 12, 2)], 0.8)   # seams
    if s.get("kaftan_edge"):
        for i in range(10):
            c.px_o((6 + round(i * 0.4), 4 + i), TRIM)
    if s.get("frogging"):                           # gold braided cords across the chest (Hussar tunic)
        for y in (5, 7, 9):
            for x in (5, 6, 9, 10):
                c.px_o((x, y), BRONZE if (x + y) % 2 else shade(BRONZE, 0.8))
            c.px_o((7, y), shade(BRONZE, 1.2)); c.px_o((8, y), shade(BRONZE, 0.9))
    if s.get("emblem") == "cross":
        c.over(rect(7, 5, 8, 9) | rect(5, 6, 10, 7), TRIM)
    if s.get("emblem") in ("lion", "lion_gold"):          # rampant lion on the surcoat (Longbowman)
        col = (232, 190, 70, 255) if s["emblem"] == "lion_gold" else WHITE
        for dx, dy in LION:
            c.px_o((6 + dx, 4 + dy), col)
    if s.get("plates"):
        for (x0, y0) in ((5, 5), (8, 5), (5, 8), (8, 8)):
            c.over(rect(x0, y0, x0 + 1, y0 + 1), STEEL)
            c.px_o((x0, y0), BRONZE)
    strap = s.get("strap")
    if strap in ("diag", "x"):
        for i in range(11):
            c.px_o((5 + round(i * 0.5), 3 + i), LEATHER)
    if strap == "x":
        for i in range(11):
            c.px_o((10 - round(i * 0.5), 3 + i), LEATHER)
    if s.get("bracer"):
        c.over(rect(1, 8, 3, 10), LEATHER)
        c.over(rect(12, 8, 14, 10), LEATHER)
        if mode == "short":
            c.over(rect(1, 8, 3, 9), LEATHER)
            c.over(rect(12, 8, 14, 9), LEATHER)
    if s.get("pauldron"):
        c.over(rect(2, 3, 4, 5), LEATHER)
        c.over(rect(11, 3, 13, 5), LEATHER)
    if s.get("pauldron_steel"):
        c.over(rect(1, 3, 3, 5) | {(2, 6)}, STEEL)
        c.over(rect(12, 3, 14, 5) | {(13, 6)}, STEEL)
        for p in ((2, 4), (13, 4)):
            c.px_o(p, BRONZE)
    if s.get("gorget"):
        c.over({(5, 3), (6, 3), (9, 3), (10, 3), (5, 4), (6, 4), (9, 4), (10, 4), (6, 5), (9, 5)}, STEEL)
    if s.get("mail_collar"):
        c.mail({(5, 3), (6, 3), (9, 3), (10, 3), (5, 4), (6, 4), (9, 4), (10, 4), (6, 5), (7, 5), (8, 5), (9, 5)})
    if s.get("fur_collar"):                         # fur collar
        c.over({(4, 3), (5, 3), (6, 3), (9, 3), (10, 3), (11, 3), (5, 4), (6, 4), (9, 4), (10, 4), (6, 5), (7, 5),
                (8, 5), (9, 5)}, FUR)
        c.mod([(5, 3), (10, 3), (6, 4), (9, 4), (7, 5)], 0.86)
    if s.get("cuirass"):                            # steel breastplate + colour stripe in the middle
        c.over(rect(5, 5, 10, 9) - {(5, 5), (10, 5)}, STEEL)
        if s.get("stripe"):
            c.tint(rect(7, 5, 8, 9))
        for p in ((5, 6), (10, 6), (5, 8), (10, 8)):
            c.px_o(p, BRONZE)
    if s.get("gold_trim"):                          # gold trim: breastplate bottom, hem, shoulder edges
        for x in range(5, 11):
            c.px_o((x, 9), shade(BRONZE, 1.1))
        for x in range(4, 12):
            c.px_o((x, 14), shade(BRONZE, 1.15 if x % 2 == 0 else 0.9))
        for p in ((1, 6), (2, 6), (13, 6), (14, 6)):
            c.px_o(p, BRONZE)
    lam = s.get("lamellar")                         # scale armour
    if lam:
        base = STEEL if lam == "steel" else shade(BRONZE, 1.35) if lam == "gold" else LEATHER_LT
        for y in range(5, 10):
            for x in range(5, 11):
                c.px_o((x, y), shade(base, 1.14 if y % 2 == 0 else 0.8))
    if s.get("waist_tint"):
        for x in range(4, 12):
            c.px_t((x, 10)); c.px_t((x, 11))
        c.mod([(x, 11) for x in range(4, 12)], 0.8)
        for p in ((7, 10), (8, 10)):
            c.px_o(p, BRONZE)
    elif s.get("belt"):
        for x in range(4, 12):
            c.px_o((x, 10), LEATHER)
            c.px_o((x, 11), LEATHER_DK)
        c.mod([(x, 10) for x in range(5, 12, 2)], 0.8)
        for p in ((7, 10), (8, 10), (7, 11), (8, 11)):
            c.px_o(p, BRONZE)
        c.px_o((8, 11), shade(BRONZE, 0.7))
    return c.render()


# ----------------------------------------------------------------- trousers
def legs_icon(s):
    c = Canvas()
    shorts = s.get("shorts")
    if shorts:
        left, right, bottom = rect(3, 5, 7, 9), rect(8, 5, 12, 9), 9
    else:
        left = rect(3, 5, 7, 8) | rect(3, 9, 6, 14)
        right = rect(8, 5, 12, 8) | rect(9, 9, 12, 14)
        bottom = 14
    if s.get("cream"):
        c.over(left, CREAM); c.over(right, CREAM)
    else:
        c.tint(left); c.tint(right)
    c.mod([(5, 6), (5, 7), (10, 6), (10, 7)], 0.88)
    if s.get("hem_tint"):
        for (x, y) in list(left | right):
            if y >= bottom - 2:
                c.px_t((x, y))
    if s.get("chausses"):
        c.mail(rect(3, 10, 6, 14) | rect(9, 10, 12, 14))
        c.over(rect(3, 8, 6, 9), STEEL)
        c.over(rect(9, 8, 12, 9), STEEL)
        c.px_o((4, 8), shade(STEEL, 1.4)); c.px_o((10, 8), shade(STEEL, 1.4))
    if s.get("belt"):
        c.over(rect(3, 2, 12, 4), LEATHER)
        c.mod([(x, 2) for x in range(4, 12, 2)], 0.8)
        for p in ((7, 3), (8, 3)):
            c.px_o(p, BRONZE)
    else:
        c.tint(rect(3, 2, 12, 4))
    if s.get("hem"):
        for (x, y) in list(left | right):
            if y == bottom:
                c.px_o((x, y), TRIM)
    if s.get("cuisses"):
        c.over(rect(3, 5, 6, 7), STEEL)
        c.over(rect(9, 5, 12, 7), STEEL)
        c.px_o((4, 5), shade(STEEL, 1.4)); c.px_o((10, 5), shade(STEEL, 1.4))
    if s.get("knee"):
        c.over(rect(3, 8, 6, 9), STEEL)
        c.over(rect(9, 8, 12, 9), STEEL)
        c.px_o((4, 8), shade(STEEL, 1.4)); c.px_o((10, 8), shade(STEEL, 1.4))
    if s.get("wraps"):
        for y in (11, 13):
            for x in (3, 4, 5, 6, 9, 10, 11, 12):
                c.px_o((x, y), LEATHER)
        c.mod([(x, 11) for x in (4, 6, 10, 12)], 0.8)
    if s.get("patches"):
        c.over(rect(5, 5, 6, 8), LEATHER_LT)
        c.over(rect(9, 5, 10, 8), LEATHER_LT)
    return c.render()


# ----------------------------------------------------------------- boots
def boots_icon(s):
    c = Canvas()
    top = 10 - (s["h"] + 2)
    for ox in (0, 6):
        c.over(rect(3 + ox, top, 6 + ox, 9) | rect(2 + ox, 10, 7 + ox, 12), LEATHER_LT)
        c.over(rect(2 + ox, 13, 7 + ox, 13), LEATHER_DK)
        for r in s.get("tint_rows", []):
            for x in range(3 + ox, 7 + ox):
                c.px_t((x, top + r))
        steel = [(x, top + r) for r in s.get("steel_rows", []) for x in range(3 + ox, 7 + ox)]
        if steel:
            c.over(set(steel), STEEL)
        if s.get("buckle"):
            c.px_o((4 + ox, top + 3), BRONZE)
        c.mod([(2 + ox, 12), (4 + ox, 12), (6 + ox, 12)], 0.82)
    return c.render()


# ----------------------------------------------------------------- weapons
def outline_img(img):
    src = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if src.getpixel((x, y))[3] == 0:
                for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                    nx, ny = x + dx, y + dy
                    if 0 <= nx < img.width and 0 <= ny < img.height and src.getpixel((nx, ny))[3] > 0:
                        img.putpixel((x, y), OUT_DARK)
                        break


def dl(img, xs, k, color):
    for x in xs:
        y = k - x
        if 0 <= x < 16 and 0 <= y < 16:
            img.putpixel((x, y), color)


def pts(img, points, color):
    for p in points:
        if 0 <= p[0] < 16 and 0 <= p[1] < 16:
            img.putpixel(p, color)


def blank():
    return Image.new("RGBA", (16, 16), (0, 0, 0, 0))























def kite_mask(top, bottom, hw):
    m = set()
    for y in range(top, bottom + 1):
        t = (y - top) / max(1, bottom - top)
        w = hw if t < 0.4 else hw * max(0.0, 1 - (t - 0.4) / 0.6) + 0.4
        if y == top:
            w -= 1.4
        for x in range(16):
            if abs(x - 7.5) <= w:
                m.add((x, y))
    return m


def erode(mask):
    return {(x, y) for (x, y) in mask
            if all(n in mask for n in ((x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)))}


def shield_icon(kind):
    """Shield: rim (metal/wood/leather) keeps its colour, the face is the dye layer."""
    c = Canvas()
    if kind == "highland_round":               # Highlander: dark wood round shield, leather rim, dyed central boss
        outer = ellipse(7.5, 7.5, 6.9, 6.9)
        inner = erode(outer)
        rim = outer - inner
        c.over(rim, LEATHER)
        c.over(inner, shade(WOOD, 0.62))
        c.mod([(x, y) for (x, y) in inner if x in (5, 10)], 0.85)
        c.tint(ellipse(7.5, 7.5, 2.6, 2.6) & inner)
        c.px_o((7, 7), shade(BRONZE, 1.5))
        for p_ in ((7, 1), (7, 14), (1, 7), (14, 7)):
            if p_ in rim:
                c.px_o(p_, BRONZE)
        return c.render()
    if kind == "woad":                         # Woad Raider: tall rounded wooden shield, dyed cross + bronze boss
        mask = rect(3, 1, 12, 14) | rect(4, 0, 11, 15)
        inner = erode(mask)
        rim = mask - inner
        c.over(rim, LEATHER)
        c.over(inner, WOOD)
        c.mod([(x, y) for (x, y) in inner if x in (6, 9)], 0.84)         # plank joints
        c.tint((rect(7, 2, 8, 13) | rect(4, 6, 11, 7)) & inner)
        c.over(rect(7, 6, 8, 7), BRONZE)
        c.px_o((7, 6), shade(BRONZE, 1.5))
        return c.render()
    if kind in ("huskarl", "huskarl_elite"):   # Huskarl: white round shield with alternating green (team) spokes, bronze / gold rim, steel boss
        outer = ellipse(7.5, 7.5, 6.9, 6.9)
        inner = erode(outer)
        rim = outer - inner
        c.over(rim, shade(BRONZE, 1.35) if kind == "huskarl_elite" else BRONZE)
        c.over(inner, FUR)
        import math as _m
        wedge = {(x, y) for (x, y) in inner if int(((_m.atan2(y - 7.5, x - 7.5) + _m.pi) / (_m.pi / 4)) % 2) == 0}
        c.tint(wedge)
        c.over(ellipse(7.5, 7.5, 1.8, 1.8) & inner, STEEL)
        c.px_o((7, 7), shade(STEEL, 1.4))
        return c.render()
    if kind == "woad_elite":                   # Elite: stone grey round shield, dyed centre, gold spirals
        outer = ellipse(7.5, 7.5, 6.9, 6.9)
        inner = erode(outer)
        rim = outer - inner
        c.over(rim, STEEL)
        c.over(inner, shade(STEEL, 0.9))
        c.tint(ellipse(7.5, 7.5, 3.6, 3.6) & inner)
        for (cx, cy) in ((4, 4), (11, 4), (4, 11), (11, 11)):            # four small gold spirals
            c.over({(cx, cy), (cx + 1, cy), (cx + 1, cy + 1), (cx, cy + 1)} & inner, TRIM)
            c.px_o((cx, cy), shade(BRONZE, 0.7))
        c.over(rect(7, 7, 8, 8), BRONZE)
        c.px_o((7, 7), shade(BRONZE, 1.6))
        return c.render()
    if kind in ("round", "buckler", "elite", "targe", "targe_heavy"):
        r = 5.4 if kind == "buckler" else 6.7
        outer = ellipse(7.5, 7.5, r, r)
        inner = erode(outer)
        rim = outer - inner
        c.over(rim, {"round": WOOD, "buckler": LEATHER, "elite": STEEL, "targe": BRONZE,
                    "targe_heavy": STEEL}[kind])
        c.tint(inner)
        if kind == "round":
            c.mod([(x, y) for (x, y) in inner if x in (5, 10)], 0.86)      # plank joints
        if kind in ("targe", "targe_heavy"):                                   # concentric rings
            c.mod([(x, y) for (x, y) in inner if 9 <= (x - 7.5) ** 2 + (y - 7.5) ** 2 <= 15], 0.84)
        if kind == "elite":
            star = rect(7, 4, 8, 11) | rect(4, 7, 11, 8) | {(5, 5), (10, 5), (5, 10), (10, 10)}
            c.over(star & inner, TRIM)
        c.over(rect(7, 7, 8, 8), BRONZE if kind in ("elite", "targe_heavy") else STEEL)
        c.px_o((7, 7), shade(STEEL, 1.4))
        if kind == "targe_heavy":                                              # pointed central boss + rivets
            c.over(rect(6, 6, 9, 9) - {(6, 6), (9, 9), (6, 9), (9, 6)}, BRONZE)
            c.px_o((7, 7), shade(BRONZE, 1.6))
            for p in ((7, 3), (8, 3), (3, 7), (12, 8), (7, 12), (8, 12), (4, 4), (11, 4), (4, 11), (11, 11)):
                if p in inner:
                    c.px_o(p, STEEL)
        for p in ((7, 1), (7, 14), (1, 7), (14, 7), (7, 2), (8, 13)):
            if p in rim:
                c.px_o(p, BRONZE)
    else:
        mask = kite_mask(1, 14, 6.4) if kind == "kite" else kite_mask(0, 15, 7.0)  # heater / heater_bar
        inner = erode(mask)
        rim = mask - inner
        c.over(rim, BRONZE if kind == "heater_gold" else STEEL)
        c.tint(inner)
        if kind == "kite":
            chev = set()
            for i in range(4):
                chev |= {(4 + i, 5 + i), (4 + i, 6 + i), (11 - i, 5 + i), (11 - i, 6 + i)}
            c.over(chev & inner, TRIM)
        elif kind == "heater_bar":
            c.over(rect(3, 5, 12, 7) & inner, TRIM)
            c.mod([(x, 7) for x in range(3, 13)], 0.8)
        elif kind == "heater_gold":                                            # Paladin: gold cross + gem
            c.over((rect(7, 2, 8, 12) | rect(4, 5, 11, 6)) & inner, TRIM)
            c.over(rect(7, 5, 8, 6), BRONZE)
            c.px_o((7, 5), shade(RED, 1.1)); c.px_o((8, 6), shade(RED, 0.8))
            for p in ((5, 3), (10, 3), (5, 9), (10, 9)):
                if p in inner:
                    c.px_o(p, BRONZE)
        else:
            c.over((rect(7, 3, 8, 12) | rect(4, 6, 11, 7)) & inner, TRIM)
        for p in ((4, 1), (11, 1), (4, 0), (11, 0), (3, 2), (12, 2)):
            if p in rim:
                c.px_o(p, BRONZE)
    return c.render()


# ---------------------------------------------------------------- WEAPONS
# All weapon sprites are in weapon_art.py (5-6 tone ramps, selective outlines, hilt/spearhead details...)
from weapon_art import BUILDERS as WEAPONS, make_bow, make_crossbow


# =================================================================== ARMOUR 64x32
HEAD_T = (8, 0, 16, 8)
HEAD_R, HEAD_F, HEAD_L, HEAD_B = (0, 8, 8, 16), (8, 8, 16, 16), (16, 8, 24, 16), (24, 8, 32, 16)
HEAD_SIDES = [HEAD_R, HEAD_F, HEAD_L, HEAD_B]
BODY_F, BODY_B, BODY_R, BODY_L = (20, 20, 28, 32), (32, 20, 40, 32), (16, 20, 20, 32), (28, 20, 32, 32)
BODY_T = (20, 16, 28, 20)
BODY_SIDES = [BODY_F, BODY_B, BODY_R, BODY_L]
ARM_T = (44, 16, 48, 20)
ARM_SIDES = [(40, 20, 44, 32), (44, 20, 48, 32), (48, 20, 52, 32), (52, 20, 56, 32)]
LEG_T, LEG_BOT = (4, 16, 8, 20), (8, 16, 12, 20)
LEG_O, LEG_F, LEG_I, LEG_B = (0, 20, 4, 32), (4, 20, 8, 32), (8, 20, 12, 32), (12, 20, 16, 32)
LEG_SIDES = [LEG_O, LEG_F, LEG_I, LEG_B]


def fr(f, r0, r1):
    return (f[0], f[1] + r0, f[2], f[1] + r1)


class Armor:
    def __init__(self, seed):
        self.rng = random.Random(seed)
        self.im = {(l, t): Image.new("RGBA", (64, 32), (0, 0, 0, 0)) for l in (1, 2) for t in (True, False)}
        self.mailpx = {1: set(), 2: set()}      # chainmail cells: tools/hd.py redraws them as rings in HD

    def _px(self, kind, base, x, y, box):
        x0, y0, x1, y1 = box
        w, h = x1 - x0, y1 - y0
        u = (x - x0) / max(1, w - 1)
        v = (y - y0) / max(1, h - 1)
        f = 1.0
        if h > 2:
            f *= 1.05 - 0.15 * v          # light on top, darkening downward
        if w > 2:
            f *= 1.03 - 0.07 * u          # light on the left, dark on the right
        r = self.rng
        if kind == "cloth":
            f *= 1.0 + (0.025 if (x + y) % 2 == 0 else -0.025) + r.uniform(-0.02, 0.02)
            if y % 3 == 0 and x % 2 == 0:
                f *= 0.97
        elif kind == "steel":
            f *= 1.0 + 0.035 * (((y * 5 + x) % 4) - 1.5) / 1.5 + r.uniform(-0.025, 0.025)
            if h > 3 and y == y0:
                f *= 1.12
            if h > 3 and y == y1 - 1:
                f *= 0.84
        elif kind == "leather":
            f *= 1.0 + r.uniform(-0.07, 0.07)
        else:
            f *= 1.0 + r.uniform(-0.03, 0.03)
        return shade(base, f)

    def fill(self, layer, box, color, tint, var=None):
        kind = KIND_OF.get(color, "flat")
        x0, y0, x1, y1 = box
        for y in range(y0, y1):
            for x in range(x0, x1):
                self.im[(layer, tint)].putpixel((x, y), self._px(kind, color, x, y, box))
                self.im[(layer, not tint)].putpixel((x, y), (0, 0, 0, 0))

    def px(self, layer, x, y, color, tint=False):
        self.im[(layer, tint)].putpixel((x, y), color)
        self.im[(layer, not tint)].putpixel((x, y), (0, 0, 0, 0))

    def mail(self, layer, box):
        x0, y0, x1, y1 = box
        for y in range(y0, y1):
            for x in range(x0, x1):
                self.px(layer, x, y, mail_color(x, y, (y - y0) / max(1, y1 - y0 - 1)))
                self.mailpx[layer].add((x, y))

    def mod(self, layer, box, f, step=1):
        """Multiply brightness of existing pixels in a box (folds, seams, wear)."""
        x0, y0, x1, y1 = box
        for y in range(y0, y1):
            for x in range(x0, x1):
                if (x + y) % step:
                    continue
                for t in (True, False):
                    im = self.im[(layer, t)]
                    p = im.getpixel((x, y))
                    if p[3]:
                        im.putpixel((x, y), shade(p, f))
                        break

    def rivet(self, layer, x, y):
        self.px(layer, x, y, shade(BRONZE, 1.3))


def armor_helmet(A, style):
    S = HEAD_SIDES
    if style == "cap":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False); A.fill(1, fr(f, 4, 6), CLOTH, True)
        A.fill(1, fr(HEAD_B, 6, 8), STEEL, False)
        for b in ((11, 14, 13, 16), (6, 14, 8, 16), (16, 14, 18, 16)):
            A.fill(1, b, STEEL, False)
        for x in (9, 14, 1, 6, 17, 22, 25, 30):
            A.rivet(1, x, 12)
        A.mod(1, (8, 8, 16, 9), 1.12)
    elif style == "nasal":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 5), STEEL, False); A.fill(1, fr(f, 5, 6), CLOTH, True)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 6, 8))
        A.fill(1, (11, 14, 13, 16), STEEL, False)
        A.mail(1, (8, 14, 10, 16)); A.mail(1, (14, 14, 16, 16))
        for x in (9, 14, 1, 6, 17, 22, 25, 30):
            A.rivet(1, x, 13)
        A.mod(1, (11, 8, 13, 13), 1.15)          # cone ridge lighter
    elif style == "bascinet":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):                       # cloth crest on top
            A.fill(1, (x, 0, x + 1, 8), CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 5), STEEL, False)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.fill(1, (10, 13, 14, 16), shade(STEEL, 1.06), False)       # visor
        for x in range(10, 14):
            A.px(1, x, 12, SLIT)                  # eye slit
        A.px(1, 11, 14, SLIT); A.px(1, 12, 14, SLIT)
        A.px(1, 11, 15, SLIT); A.px(1, 12, 15, SLIT)
        for x in (9, 14, 1, 6, 17, 22):
            A.rivet(1, x, 12)
        A.mod(1, (8, 8, 16, 9), 1.14)
    elif style == "kettle":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), STEEL, False)
            A.fill(1, fr(f, 3, 4), CLOTH, True)
            A.fill(1, fr(f, 4, 5), shade(STEEL, 1.12), False)        # brim
            A.fill(1, fr(f, 5, 6), shade(STEEL, 0.6), False)         # shadow under the brim
        A.fill(1, fr(HEAD_B, 6, 8), CLOTH, True)                     # neck curtain
        for f in (HEAD_R, HEAD_L):
            A.fill(1, (f[0] + 6, 14, f[0] + 8, 16), LEATHER, False) if f == HEAD_R else \
                A.fill(1, (f[0], 14, f[0] + 2, 16), LEATHER, False)  # chin strap
        for x in (9, 12, 14, 1, 6, 17, 22):
            A.rivet(1, x, 11)
    elif style in ("hood_cap", "hood"):
        A.fill(1, HEAD_T, CLOTH, True)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.fill(1, fr(f, 0, 8), CLOTH, True)
        A.fill(1, fr(HEAD_F, 0, 4), CLOTH, True)
        A.fill(1, (8, 12, 10, 16), CLOTH, True); A.fill(1, (14, 12, 16, 16), CLOTH, True)
        A.mod(1, (10, 8, 11, 12), 0.88); A.mod(1, (13, 8, 14, 12), 0.88)
        if style == "hood_cap":
            A.fill(1, HEAD_T, STEEL, False)
            for f in S:
                A.fill(1, fr(f, 0, 3), STEEL, False)
            A.rivet(1, 11, 10); A.rivet(1, 12, 10)
        else:
            for x, y, col in ((21, 9, RED), (22, 9, RED), (21, 10, WHITE), (22, 10, RED), (22, 11, WHITE)):
                A.px(1, x, y, col)
    elif style in ("robin", "robin_elite"):
        A.fill(1, HEAD_T, STEEL, False)
        if style == "robin_elite":
            for f in (HEAD_R, HEAD_L, HEAD_B):
                A.mail(1, fr(f, 4, 8))
            A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
            A.fill(1, (11, 13, 13, 16), STEEL, False)                # nasal
        for f in S:
            A.fill(1, fr(f, 0, 3), STEEL, False)
            A.fill(1, fr(f, 3, 4), CLOTH, True)                      # coloured cloth band
            if style == "robin":
                A.fill(1, fr(f, 4, 5), shade(STEEL, 0.9), False)     # small brim
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style in ("frank", "frank_elite"):
        elite = style == "frank_elite"
        g = (216, 176, 74, 255)
        A.fill(1, HEAD_T, g if elite else STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), g if elite else STEEL, False)
            A.fill(1, fr(f, 3, 4), shade(g, 0.85) if elite else g, False)
        A.fill(1, (11, 13, 13, 16), g if elite else STEEL, False)        # nasal
        if elite:
            for f in (HEAD_R, HEAD_L, HEAD_B):
                A.mail(1, fr(f, 4, 8))
            A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
            A.fill(1, (11, 0, 13, 8), CLOTH, True)                         # plume
        else:
            for f in (HEAD_R, HEAD_L, HEAD_B):
                A.fill(1, fr(f, 5, 8), CLOTH, True)                        # neck curtain
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style in ("cata", "cata_elite"):
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), STEEL, False)
            A.fill(1, fr(f, 3, 4), (216, 176, 74, 255), False)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 4, 8))
        A.mail(1, fr(HEAD_F, 4, 8))                                    # face veil
        A.fill(1, (11, 13, 13, 16), STEEL, False)
        A.fill(1, (11, 0, 13, 8), CLOTH, True)                         # plume
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style in ("mangudai", "mangudai_elite"):
        g = (216, 176, 74, 255)
        elite = style == "mangudai_elite"
        A.fill(1, HEAD_T, g, False)
        for f in S:
            A.fill(1, fr(f, 0, 4), g, False)
            A.fill(1, fr(f, 4, 5), shade(g, 0.82), False)
            A.mod(1, fr(f, 0, 4), 0.86, 2)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.fill(1, (11, 0, 13, 8) if not elite else (11, 3, 13, 5), CLOTH, True)    # green plume / spike
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style == "light_cav":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), STEEL, False)
            A.fill(1, fr(f, 3, 4), shade(STEEL, 0.9), False)
        A.fill(1, fr(HEAD_F, 5, 8), CLOTH, True)                      # face cloth
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.fill(1, fr(f, 5, 8), CLOTH, True)
        A.mod(1, (10, 12, 14, 13), 0.82)
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style == "headwrap":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 4), CLOTH, True); A.fill(1, fr(f, 4, 5), LEATHER, False)
        A.fill(1, fr(HEAD_B, 5, 8), CLOTH, True)
        A.mod(1, (8, 8, 32, 12), 0.9, 3)
    elif style == "brim":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 4), CLOTH, True); A.fill(1, fr(f, 4, 6), LEATHER_LT, False)
        A.fill(1, fr(HEAD_B, 6, 8), LEATHER_LT, False)
        A.fill(1, (11, 9, 13, 11), BRONZE, False)
        A.mod(1, (0, 13, 32, 14), 0.82)
    elif style == "coif":
        A.mail(1, HEAD_T)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 0, 8))
        A.mail(1, fr(HEAD_F, 0, 4))
        A.mail(1, (8, 12, 10, 16)); A.mail(1, (14, 12, 16, 16))
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 3), CLOTH, True)
            A.fill(1, fr(f, 3, 4), LEATHER, False)
        A.mod(1, (11, 0, 13, 3), 0.9)
    elif style == "turban":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 4), CLOTH, True)
            A.fill(1, fr(f, 4, 5), STEEL, False)
        A.fill(1, fr(HEAD_B, 5, 8), CLOTH, True)
        A.fill(1, (11, 13, 13, 16), STEEL, False)                    # nasal
        A.mod(1, (8, 8, 32, 12), 0.9, 3)
    elif style == "conical":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 5), CLOTH, True)
            A.fill(1, fr(f, 5, 7 if f != HEAD_F else 6), FUR, False)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.fill(1, fr(f, 7, 8), CLOTH, True)
        A.mod(1, (0, 13, 32, 15), 0.92, 2)
    elif style == "cervelliere":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 3), CLOTH, True)
            A.fill(1, fr(f, 3, 5), STEEL, False)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        for x in (9, 12, 14, 1, 6, 17, 22, 25, 30):
            A.rivet(1, x, 12)
    elif style == "greathelm":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):                                           # player colour crest
            A.fill(1, (x, 0, x + 1, 8), CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 8), STEEL, False)
        for x in range(9, 15):
            A.px(1, x, 11, SLIT)                                     # eye slit
        for (x, y) in ((11, 13), (12, 13), (10, 14), (13, 14), (11, 15), (12, 15)):
            A.px(1, x, y, SLIT)                                      # breathing holes
        for x in (9, 14, 1, 6, 17, 22, 25, 30):
            A.rivet(1, x, 9)
        A.mod(1, (0, 14, 32, 16), 0.85)
    elif style == "turban_helm":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), STEEL, False)
            A.fill(1, fr(f, 3, 5), CLOTH, True)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.mod(1, (0, 11, 32, 12), 0.84, 2)
    elif style == "plume_conical":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):
            A.fill(1, (x, 0, x + 1, 8), CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 5), LEATHER, False)
        for f in (HEAD_R, HEAD_L):
            A.mail(1, fr(f, 5, 8))
        A.fill(1, fr(HEAD_B, 5, 8), CLOTH, True)                     # horsehair tail behind
        A.mod(1, (24, 13, 32, 16), 0.88, 2)
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.fill(1, (11, 13, 13, 16), STEEL, False)                    # nasal
    elif style == "sallet":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 5), STEEL, False)
            A.fill(1, fr(f, 5, 6), CLOTH, True)                      # cloth band around the helmet
            A.mod(1, fr(f, 5, 6), 0.86, 2)
        for f in (HEAD_R, HEAD_L):
            A.mail(1, fr(f, 6, 8))
        A.fill(1, fr(HEAD_B, 6, 8), shade(STEEL, 0.9), False)         # sallet tail flaring behind
        A.fill(1, fr(HEAD_F, 6, 8), shade(STEEL, 0.95), False)        # bevor covering the chin
        A.mail(1, (8, 14, 10, 16)); A.mail(1, (14, 14, 16, 16))
        for x in range(9, 15):
            A.px(1, x, 11, SLIT)                                     # eye slit
        A.px(1, 11, 14, SLIT); A.px(1, 12, 14, SLIT)
        for x in (12, 13):                                           # feather on top
            A.fill(1, (x, 0, x + 1, 5), CLOTH, True)
        for x in (9, 14, 1, 6, 17, 22):
            A.rivet(1, x, 9)
        A.mod(1, (8, 8, 16, 9), 1.12)
    elif style == "champion_helm":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):                                           # plume along the top
            A.fill(1, (x, 0, x + 1, 8), CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 8), STEEL, False)
            A.fill(1, fr(f, 7, 8), BRONZE, False)                    # gold collar trim
            A.mod(1, fr(f, 7, 8), 0.85, 2)
        for x in (27, 28):                                           # hair hanging behind
            A.fill(1, (x, 8, x + 1, 16), CLOTH, True)
        A.mod(1, (27, 10, 29, 11), 0.84); A.mod(1, (27, 13, 29, 14), 0.84)
        for x in range(9, 15):
            A.px(1, x, 11, SLIT)                                     # eye slit
        for (x, y) in ((11, 13), (12, 13), (10, 14), (13, 14), (11, 15), (12, 15)):
            A.px(1, x, y, SLIT)
        A.fill(1, (11, 8, 13, 15), shade(STEEL, 1.12), False)        # hat ridge
        for x in range(9, 15):
            A.px(1, x, 8, BRONZE)                                    # gold brow trim
        for x in (9, 14, 1, 6, 17, 22):
            A.rivet(1, x, 9)
    elif style == "morion":
        A.fill(1, HEAD_T, STEEL, False)
        A.fill(1, (11, 0, 13, 8), shade(STEEL, 1.18), False)         # steel comb along the top
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 5), CLOTH, True)                      # cloth band
            A.fill(1, fr(f, 5, 6), shade(STEEL, 1.12), False)        # brim
            A.fill(1, fr(f, 6, 7), shade(STEEL, 0.6), False)         # shadow under the brim
        for f in (HEAD_F, HEAD_B):
            A.fill(1, (f[0] + 3, f[1], f[0] + 5, f[1] + 4), shade(STEEL, 1.18), False)
        for f in (HEAD_R, HEAD_L):
            A.mail(1, fr(f, 7, 8))
        A.fill(1, fr(HEAD_B, 7, 8), CLOTH, True)
        for x in (9, 12, 14, 1, 6, 17, 22):
            A.rivet(1, x, 12)
    elif style == "paladin_helm":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):                                           # plume along the top
            A.fill(1, (x, 0, x + 1, 8), CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 8), STEEL, False)
            A.fill(1, fr(f, 7, 8), BRONZE, False)                    # gold collar trim
            A.mod(1, fr(f, 7, 8), 0.85, 2)
        for x in range(9, 15):
            A.px(1, x, 11, SLIT)                                     # eye slit
        for y in range(12, 16):
            A.px(1, 11, y, BRONZE); A.px(1, 12, y, shade(BRONZE, 0.85))   # vertical gold cross
        for x in range(9, 15):
            A.px(1, x, 13, BRONZE if x in (11, 12) else shade(BRONZE, 0.9))   # horizontal gold cross
        for x in (9, 14, 1, 6, 17, 22):
            A.rivet(1, x, 9)
    elif style == "shako":
        A.fill(1, HEAD_T, LEATHER, False)
        for f in S:
            A.fill(1, fr(f, 0, 6), CLOTH, True)
            A.mod(1, fr(f, 0, 6), 0.92, 2)
            A.fill(1, fr(f, 3, 4), BRONZE, False)                    # gold braid
            A.mod(1, fr(f, 3, 4), 0.85, 2)
        A.fill(1, fr(HEAD_F, 6, 7), LEATHER, False)                  # visor
        A.fill(1, (11, 14, 13, 15), LEATHER_DK, False)               # chin strap
        for x, y, col in ((11, 0, WHITE), (12, 0, RED), (11, 1, RED), (12, 1, WHITE)):
            A.px(1, x, y, col)                                       # feathers on top
        A.rivet(1, 11, 11); A.rivet(1, 12, 11)
    elif style == "saracen_helm":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), STEEL, False)
            A.fill(1, fr(f, 3, 5), CLOTH, True)                      # wrap
            A.mod(1, fr(f, 3, 5), 0.84, 2)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.fill(1, (11, 13, 13, 16), STEEL, False)                    # nasal
        for x in (11, 12):
            A.fill(1, (x, 0, x + 1, 2), shade(STEEL, 1.3), False)    # spike on top
        for x in (9, 14, 1, 6, 17, 22):
            A.rivet(1, x, 10)
    elif style == "horsehair_helm":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):
            A.fill(1, (x, 0, x + 1, 8), CLOTH, True)                 # horsehair along the top
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 6), FUR, False)
            A.mod(1, fr(f, 4, 6), 0.9, 2)
        for f in (HEAD_R, HEAD_L):
            A.mail(1, fr(f, 6, 8))
        for x in (27, 28):                                           # long horsehair hanging behind
            A.fill(1, (x, 8, x + 1, 16), CLOTH, True)
        A.mod(1, (27, 10, 29, 11), 0.84); A.mod(1, (27, 13, 29, 14), 0.84)
        A.mail(1, (8, 14, 10, 16)); A.mail(1, (14, 14, 16, 16))
        A.fill(1, (11, 13, 13, 16), STEEL, False)
    elif style == "barbute":
        A.fill(1, HEAD_T, STEEL, False)
        for x in (11, 12):
            A.fill(1, (x, 0, x + 1, 3), CLOTH, True)                 # cloth knob on top
        for f in S:
            A.fill(1, fr(f, 0, 8), STEEL, False)
            A.fill(1, fr(f, 2, 3), CLOTH, True)                      # cloth band around the forehead
            A.mod(1, fr(f, 2, 3), 0.86, 2)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 6, 8))
        for x in (9, 10, 11, 12, 13, 14):
            A.px(1, x, 11, SLIT)                                     # T's horizontal arm
        A.px(1, 11, 11, shade(STEEL, 1.1)); A.px(1, 12, 11, shade(STEEL, 1.1))
        for y in (12, 13, 14, 15):
            A.px(1, 11, y, SLIT)                                     # T's vertical arm (thin)
        for x in (9, 14, 1, 6, 17, 22):
            A.rivet(1, x, 9)
        A.mod(1, (8, 8, 16, 9), 1.12)
    elif style == "kalpak":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 6), FUR, False)                       # fur trim
            A.mod(1, fr(f, 4, 6), 0.9, 2)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 6, 8))
        A.mail(1, (8, 14, 10, 16)); A.mail(1, (14, 14, 16, 16))
        A.fill(1, (11, 14, 13, 16), STEEL, False)                    # nasal
        for f in (HEAD_R, HEAD_L):
            A.fill(1, (f[0] + 5, f[1] + 5, f[0] + 7, f[1] + 8), CLOTH, True)   # cloth tails hanging by the ears
        A.mod(1, (11, 8, 13, 12), 1.12)
    elif style == "highland":                          # Highlander: iron helmet, dyed band, upright feather
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 5), CLOTH, True)
        A.fill(1, (11, 13, 13, 16), STEEL, False)
        A.fill(1, (11, 0, 13, 4), CLOTH, True)
        A.mod(1, (8, 8, 16, 9), 1.12)
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style == "bare":                              # Woad Raider: no helmet (head armour layer transparent)
        pass
    elif style == "celtic_helm":                       # Elite Woad Raider: gold helm, green feathers along the top, cheek guards
        g = (216, 176, 74, 255)
        A.fill(1, HEAD_T, g, False)
        for f in S:
            A.fill(1, fr(f, 0, 3), g, False)
            A.fill(1, fr(f, 3, 4), shade(g, 0.85), False)
        for f in (HEAD_R, HEAD_L):
            A.fill(1, fr(f, 4, 6), g, False)
        A.fill(1, (11, 13, 13, 16), g, False)           # nasal
        A.fill(1, (11, 0, 13, 8), CLOTH, True)          # green feathers on top
        A.fill(1, (28, 8, 30, 13), CLOTH, True)         # hair hanging behind
        A.rivet(1, 11, 10); A.rivet(1, 12, 10)
    elif style == "huskarl":
        A.fill(1, HEAD_T, STEEL, False)
        for f in S:
            A.fill(1, fr(f, 0, 5), STEEL, False)
            A.fill(1, fr(f, 5, 6), shade(STEEL, 0.82), False)
        A.fill(1, (11, 8, 13, 13), STEEL, False)                      # nasal
        A.fill(1, (11, 0, 13, 8), CLOTH, True)                        # plume on top
        A.fill(1, (28, 8, 30, 13), CLOTH, True)                       # hair hanging behind
        for x in (9, 14, 17, 22):
            A.rivet(1, x, 12)
    elif style == "huskarl_elite":
        g = shade(BRONZE, 1.35)
        A.fill(1, HEAD_T, g, False)
        for f in S:
            A.fill(1, fr(f, 0, 6), g, False)
            for r in range(0, 6):
                for dx in range(f[2] - f[0]):
                    if (dx + r) % 2 == 0 and f[0] + dx < f[2]:
                        A.mod(1, (f[0] + dx, f[1] + r, f[0] + dx + 1, f[1] + r + 1), 0.86)
            A.fill(1, fr(f, 6, 7), shade(g, 0.8), False)
        A.fill(1, (11, 8, 13, 13), g, False)
        A.fill(1, (11, 0, 13, 5), CLOTH, True)
        A.fill(1, (28, 8, 30, 14), CLOTH, True)
    elif style == "huohu":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 5), CLOTH, True)
            A.fill(1, fr(f, 5, 7), CLOTH, True)                      # narrow brim
            A.mod(1, fr(f, 6, 7), 0.78)
        A.fill(1, (11, 0, 13, 1), BRONZE, False)                     # bronze knob on top
        for x in (4, 9, 14, 17, 22, 28):
            A.rivet(1, x, 12)
    elif style == "chu_dome":
        A.fill(1, HEAD_T, STEEL, False)
        A.fill(1, (11, 0, 13, 8), CLOTH, True)                       # plume along the top
        for f in S:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 5), BRONZE, False)                    # bronze rim
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.fill(1, fr(f, 5, 8), CLOTH, True)                      # cloth over ears and nape
            A.mod(1, fr(f, 6, 7), 0.86, 2)
        A.fill(1, (27, 8, 29, 14), CLOTH, True)                      # hair hanging behind
        for x in (9, 14, 17, 22):
            A.rivet(1, x, 12)
    elif style == "chu_dome_elite":
        A.fill(1, HEAD_T, GOLD, False)
        A.fill(1, (11, 3, 13, 8), STEEL, False)                      # steel ridge mid top
        A.fill(1, (11, 0, 13, 3), CLOTH, True)                       # plume base
        for f in S:
            A.fill(1, fr(f, 0, 5), GOLD, False)
            A.fill(1, fr(f, 5, 6), shade(GOLD, 0.78), False)
        for f in (HEAD_R, HEAD_L):
            A.fill(1, fr(f, 6, 8), STEEL, False)                     # cheek guards
        A.fill(1, fr(HEAD_B, 6, 8), CLOTH, True)
        A.fill(1, (27, 8, 29, 15), CLOTH, True)                      # hair hanging behind
        for x in (9, 14, 17, 22):
            A.rivet(1, x, 12)
    elif style in ("fire_helm", "fire_helm_elite"):
        base = STEEL if style == "fire_helm" else GOLD
        A.fill(1, HEAD_T, base, False)
        A.fill(1, (11, 0, 13, 8), ORANGE, False)                     # flame crest along the top
        for f in S:
            A.fill(1, fr(f, 0, 4), base, False)
            A.fill(1, fr(f, 4, 5), BRONZE if style == "fire_helm" else shade(GOLD, 0.78), False)
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.fill(1, (27, 8, 29, 14 if style == "fire_helm" else 16), ORANGE, False)    # crest hanging behind
        if style == "fire_helm_elite":
            A.fill(1, (11, 0, 13, 2), hexc("f2c14a"), False)
    elif style == "bomber_hood":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 8), CLOTH, True)
        A.mod(1, (0, 12, 32, 13), 0.86, 2)
        A.fill(1, fr(HEAD_F, 3, 5), BRONZE, False)                   # goggle frame
        for x in (9, 10, 13, 14):
            A.px(1, x, 12, GLASS)
        A.fill(1, fr(HEAD_F, 5, 8), DARK, False)                     # black face mask
        A.mod(1, (9, 14, 15, 15), 1.2, 2)
        for f in (HEAD_R, HEAD_L):
            A.fill(1, fr(f, 4, 6), BRONZE, False)                    # goggle straps by the ears
    elif style == "saiones":
        A.fill(1, HEAD_T, STEEL, False)
        A.fill(1, (11, 0, 13, 8), BRONZE, False)                     # bronze band along the top
        for f in S:
            A.fill(1, fr(f, 0, 5), STEEL, False)
            A.fill(1, fr(f, 2, 3), BRONZE, False)                    # horizontal bronze band
            A.fill(1, fr(f, 4, 5), CLOTH, True)                      # team colour cloth band
        for f in (HEAD_R, HEAD_L, HEAD_B):
            A.mail(1, fr(f, 5, 8))
        A.mail(1, (8, 13, 10, 16)); A.mail(1, (14, 13, 16, 16))
        A.fill(1, (11, 13, 13, 16), STEEL, False)                    # nasal
        for x in (9, 14, 17, 22):
            A.rivet(1, x, 10)
    elif style == "slouch":
        A.fill(1, HEAD_T, CLOTH, True)
        for f in S:
            A.fill(1, fr(f, 0, 4), CLOTH, True)
            A.fill(1, fr(f, 4, 5), LEATHER, False)                   # leather band
            A.fill(1, fr(f, 5, 7), CLOTH, True)                      # brim
            A.mod(1, fr(f, 6, 7), 0.78)
        A.mod(1, (10, 8, 11, 12), 0.88)
        for x, y, col in ((5, 10, WHITE), (6, 10, WHITE), (6, 11, RED), (5, 11, RED)):
            A.px(1, x, y, col)                                       # feather tucked into the hat
        for x in (9, 12, 1, 22):
            A.rivet(1, x, 12)


def armor_chest(A, s):
    kind = s["body"]
    tint = kind == "tint"
    col = {"tint": CLOTH, "cream": CREAM, "leather": LEATHER_LT, "mail": CREAM, "none": None, "grey": (96, 98, 104, 255), "dark": DARK}[kind]
    for f in ([] if kind == "none" else BODY_SIDES + [BODY_T]):      # "none": bare chest (Woad Raider), only belt / jewellery
        if kind == "mail":
            A.mail(1, f)
        else:
            A.fill(1, f, col, tint)
    if tint:                                      # hanging cloth folds
        for f, xs in ((BODY_F, (22, 25)), (BODY_B, (34, 37))):
            for x in xs:
                A.mod(1, (x, 22, x + 1, 28), 0.88)
    if s.get("quilt"):                            # gambeson quilting
        for f in BODY_SIDES:
            for r in (3, 6):
                A.mod(1, fr(f, r, r + 1), 0.88)
            for dx in (2, 5):
                if f[0] + dx < f[2]:
                    A.mod(1, (f[0] + dx, f[1], f[0] + dx + 1, f[1] + 9), 0.92)
    if s.get("sash"):                             # sash across the chest (player colour)
        for i in range(12):
            dx = round(i * 7 / 11)
            for x in (20 + dx, 21 + dx):
                if x < 28:
                    A.px(1, x, 20 + i, CLOTH, True)
    if s.get("collar_tint"):
        for f in BODY_SIDES:
            A.fill(1, fr(f, 0, 2), CLOTH, True)
        A.fill(1, BODY_T, CLOTH, True)
    if s.get("skirt_mail"):
        for f in BODY_SIDES:
            A.mail(1, fr(f, 9, 12))
    if s.get("tassets"):                          # tiered steel fauld
        for f in BODY_SIDES:
            for r in range(9, 12):
                A.fill(1, fr(f, r, r + 1), shade(STEEL, 1.1 if r % 2 else 0.88), False)
    mode = s["sleeves"]
    if mode == "short":
        for f in ARM_SIDES:
            A.fill(1, fr(f, 0, 5), CLOTH, True)
            if s.get("trim"):
                A.fill(1, fr(f, 5, 6), TRIM, False)
            else:
                A.fill(1, fr(f, 5, 6), CLOTH, True)
        A.fill(1, ARM_T, CLOTH, True)
    elif mode == "long":
        for f in ARM_SIDES:
            A.fill(1, fr(f, 0, 12), CLOTH, True)
            A.mod(1, (f[0], 26, f[2], 27), 0.9)   # creases at the elbows
        A.fill(1, ARM_T, CLOTH, True)
    elif mode == "long_cream":
        for f in ARM_SIDES:
            A.fill(1, fr(f, 0, 12), CREAM, False)
            for r in (3, 6, 9):
                A.mod(1, fr(f, r, r + 1), 0.88)
            A.mod(1, (f[0], 26, f[2], 27), 0.9)
        A.fill(1, ARM_T, CREAM, False)
    elif mode == "mail":
        for f in ARM_SIDES:
            A.mail(1, fr(f, 0, 12))
        A.mail(1, ARM_T)
    if s.get("pauldron"):
        A.fill(1, ARM_T, LEATHER, False)
        for f in ARM_SIDES:
            A.fill(1, fr(f, 0, 4), LEATHER, False)
    if s.get("pauldron_steel"):
        A.fill(1, ARM_T, STEEL, False)
        for f in ARM_SIDES:
            A.fill(1, fr(f, 0, 4), STEEL, False)
            A.fill(1, fr(f, 4, 5), shade(STEEL, 0.62), False)
        A.rivet(1, 41, 21); A.rivet(1, 53, 21)
    if s.get("bracer"):
        for f in ARM_SIDES:
            A.fill(1, fr(f, 7, 10), LEATHER, False)
            A.mod(1, (f[0], 7, f[2], 8), 0.78, 2)
    if s.get("bracer_gold"):                      # Elite Woad Raider: gold armbands
        for f in ARM_SIDES:
            A.fill(1, fr(f, 7, 10), (216, 176, 74, 255), False)
            A.mod(1, (f[0], 7, f[2], 8), 0.82, 2)
    if s.get("torc"):                             # the Celts' gold torc
        for f in (BODY_F, BODY_B, BODY_R, BODY_L):
            A.fill(1, fr(f, 0, 1), (216, 176, 74, 255), False)
        A.fill(1, BODY_T, (216, 176, 74, 255), False)
    if s.get("gorget"):
        for f in (BODY_F, BODY_B):
            A.fill(1, fr(f, 0, 2), STEEL, False)
        A.fill(1, BODY_T, STEEL, False)
    if s.get("fur_collar"):                       # fur collar over the shoulders
        A.fill(1, BODY_T, FUR, False)
        for f in (BODY_F, BODY_B):
            A.fill(1, fr(f, 0, 2), FUR, False)
            A.mod(1, fr(f, 1, 2), 0.88, 2)
    if s.get("mail_collar"):                      # chain gorget over the shoulders
        A.mail(1, BODY_T)
        for f in (BODY_F, BODY_B):
            A.mail(1, fr(f, 0, 3))
        A.mail(1, ARM_T)
    strap = s.get("strap")
    if strap:
        for i in range(12):
            dx = round(i * 7 / 11)
            for x in (20 + dx, 21 + dx):
                if x < 28:
                    A.px(1, x, 20 + i, LEATHER)
            if strap == "x":
                for x in (27 - dx, 26 - dx):
                    A.px(1, x, 20 + i, LEATHER)
            for x in ((39 - dx, 38 - dx) if strap == "diag" else (32 + dx, 33 + dx, 39 - dx, 38 - dx)):
                if 32 <= x < 40:
                    A.px(1, x, 20 + i, LEATHER)
    if s.get("kaftan_edge"):                      # embroidered kaftan edges
        for i in range(12):
            A.px(1, 22 + round(i * 4 / 11), 20 + i, TRIM)
    if s.get("frogging"):                         # gold braided cords across the chest
        for y in (22, 24, 26):
            for x in (21, 22, 25, 26):
                A.px(1, x, y, BRONZE if (x + y) % 2 else shade(BRONZE, 0.8))
            A.px(1, 23, y, shade(BRONZE, 1.2)); A.px(1, 24, y, shade(BRONZE, 0.9))
    if s.get("plates"):                           # brigandine: riveted steel plates
        for (x0, x1) in ((20, 23), (24, 27), (32, 35), (36, 39)):
            for (y0, y1) in ((21, 24), (25, 28)):
                A.fill(1, (x0, y0, x1, y1), STEEL, False)
                A.rivet(1, x0, y0)
                A.mod(1, (x1 - 1, y0, x1, y1), 0.8)
    if s.get("emblem") in ("lion", "lion_gold"):
        col = (232, 190, 70, 255) if s["emblem"] == "lion_gold" else WHITE
        for dx, dy in LION:
            A.px(1, 22 + dx, 22 + dy, col)
    if s.get("ornate"):                           # v202: embroidered gold flower pattern all over (Elite Chu Ko Nu)
        for f in (BODY_F, BODY_B):
            for (cx, cy) in ((f[0] + 2, f[1] + 2), (f[0] + 5, f[1] + 2), (f[0] + 2, f[1] + 6), (f[0] + 5, f[1] + 6)):
                for (dx, dy) in ((0, 0), (-1, 0), (1, 0), (0, -1), (0, 1)):
                    A.px(1, cx + dx, cy + dy, shade(GOLD, 1.25 if (dx, dy) == (0, 0) else 1.0))
        for f in (BODY_R, BODY_L):
            for r in (2, 6):
                A.px(1, f[0] + 1, f[1] + r, GOLD); A.px(1, f[0] + 2, f[1] + r, GOLD)
    if s.get("flame"):                            # v202: fiery orange trim + sash (Fire Lancer)
        for f in BODY_SIDES:
            A.fill(1, fr(f, 11, 12), ORANGE, False)
        for i in range(12):
            dx = round(i * 7 / 11)
            for x in (20 + dx, 21 + dx):
                if x < 28:
                    A.px(1, x, 20 + i, ORANGE)
    if s.get("emblem") == "cross":
        for y in range(22, 28):
            A.px(1, 23, y, TRIM); A.px(1, 24, y, TRIM)
        for y in (23, 24):
            for x in range(21, 27):
                A.px(1, x, y, TRIM)
        A.mod(1, (23, 27, 25, 28), 0.75)
    if s.get("trim"):
        A.fill(1, (22, 20, 26, 21), TRIM, False)
        for f in BODY_SIDES:
            A.fill(1, fr(f, 11, 12), TRIM, False)
            A.mod(1, fr(f, 11, 12), 0.8, 2)
    if s.get("cuirass"):                          # steel breastplate + colour stripe in the middle
        for f in (BODY_F, BODY_B):
            A.fill(1, (f[0] + 1, f[1] + 1, f[2] - 1, f[1] + 8), STEEL, False)
            if s.get("stripe"):
                A.fill(1, (f[0] + 3, f[1] + 1, f[0] + 5, f[1] + 8), CLOTH, True)
            for (dx, dy) in ((1, 1), (6, 1), (1, 7), (6, 7)):
                A.rivet(1, f[0] + dx, f[1] + dy)
        for f in (BODY_R, BODY_L):
            A.fill(1, (f[0], f[1] + 1, f[2], f[1] + 8), shade(STEEL, 0.9), False)
    if s.get("gold_trim"):                        # gold trim: hem + pauldron edges
        for f in BODY_SIDES:
            A.fill(1, fr(f, 11, 12), BRONZE, False)
            A.mod(1, fr(f, 11, 12), 0.85, 2)
        for f in ARM_SIDES:
            A.fill(1, fr(f, 4, 5), BRONZE, False)
            A.mod(1, fr(f, 4, 5), 0.85, 2)
    lam = s.get("lamellar")                       # scale armour
    if lam:
        base = STEEL if lam == "steel" else shade(BRONZE, 1.35) if lam == "gold" else LEATHER_LT
        for f in BODY_SIDES:
            for r in range(0, 9):
                A.fill(1, (f[0], f[1] + r, f[2], f[1] + r + 1), shade(base, 1.1 if r % 2 == 0 else 0.82), False)
    if s.get("waist_tint"):
        for f in BODY_SIDES:
            A.fill(1, fr(f, 8, 10), CLOTH, True)
            A.mod(1, fr(f, 9, 10), 0.85)
        A.fill(1, (23, 28, 25, 30), BRONZE, False)
    elif s.get("belt"):
        for f in BODY_SIDES:
            A.fill(1, fr(f, 8, 10), LEATHER, False)
            A.mod(1, fr(f, 8, 9), 0.8, 2)
        A.fill(1, (23, 28, 25, 30), BRONZE, False)
        A.px(1, 24, 29, shade(BRONZE, 0.6))


def armor_legs(A, s):
    maxrow = 9 if s.get("shorts") else 12
    A.fill(2, LEG_T, CLOTH, True)
    for f in LEG_SIDES:
        A.fill(2, fr(f, 0, maxrow), CLOTH, True)
        A.mod(2, (f[0] + 1, f[1] + 3, f[0] + 2, f[1] + 7), 0.9)      # cloth folds
    for f in BODY_SIDES:
        A.fill(2, fr(f, 8, 12), CLOTH, True)
    if s.get("cream"):                                                # v202: fixed cream trousers / long tunic (Chu Ko Nu)
        for f in LEG_SIDES:
            A.fill(2, fr(f, 0, maxrow), CREAM, False)
            A.mod(2, (f[0] + 1, f[1] + 3, f[0] + 2, f[1] + 7), 0.9)
        for f in BODY_SIDES:
            A.fill(2, fr(f, 8, 12), CREAM, False)
    if s.get("hem_tint"):                                             # team colour trouser hem
        for f in LEG_SIDES:
            A.fill(2, fr(f, maxrow - 3, maxrow), CLOTH, True)
            A.mod(2, fr(f, maxrow - 3, maxrow - 2), 0.86)
    if s.get("robe"):                                                 # fixed grey long tunic nearly to the ankles (Huo Hu Gunner)
        for f in LEG_SIDES:
            for r in range(0, 11):
                A.fill(2, (f[0], f[1] + r, f[2], f[1] + r + 1), shade((96, 98, 104, 255), 1.0 if r % 3 else 0.88), False)
        for f in BODY_SIDES:
            A.fill(2, fr(f, 8, 12), (96, 98, 104, 255), False)
    if s.get("kilt") == "tartan":                                     # fixed green tartan (dark stripes + red line), not dyed
        def tartan(x, y):
            if x % 4 == 0 or y % 4 == 0:
                return (30, 66, 40, 255)
            if x % 8 == 2 and y % 8 == 2:
                return (170, 52, 44, 255)
            return (58, 112, 62, 255) if (x + y) % 2 else (52, 102, 56, 255)
        for f in LEG_SIDES:
            for x in range(f[0], f[2]):
                for y in range(f[1], f[1] + maxrow):
                    A.fill(2, (x, y, x + 1, y + 1), tartan(x, y), False)
        for f in BODY_SIDES:
            for x in range(f[0], f[2]):
                for y in range(f[1] + 8, f[1] + 12):
                    A.fill(2, (x, y, x + 1, y + 1), tartan(x, y), False)
    if s.get("argyle"):                                               # argyle socks: player colour / black
        for f in LEG_SIDES:
            for x in range(f[0], f[2]):
                for y in range(f[1] + maxrow, f[1] + 12):
                    on = (x + y) % 4 < 2
                    A.fill(2, (x, y, x + 1, y + 1), CLOTH if on else (34, 26, 26, 255), on)
    if s.get("kilt") is True:                                                 # tartan kilt: player colour / white squares + dark lines
        def plaid(x, y):
            return ((x // 2) + (y // 2)) % 2 == 0
        for f in LEG_SIDES:
            for x in range(f[0], f[2]):
                for y in range(f[1], f[1] + maxrow):
                    on = plaid(x, y)
                    A.fill(2, (x, y, x + 1, y + 1), CLOTH if on else CREAM, on)
                    if (x + y) % 4 == 0:
                        A.mod(2, (x, y, x + 1, y + 1), 0.8)
        for f in BODY_SIDES:
            for x in range(f[0], f[2]):
                for y in range(f[1] + 8, f[1] + 12):
                    on = plaid(x, y)
                    A.fill(2, (x, y, x + 1, y + 1), CLOTH if on else CREAM, on)
                    if (x + y) % 4 == 0:
                        A.mod(2, (x, y, x + 1, y + 1), 0.8)
    if s.get("stripes"):                                              # vertically striped trousers player colour / white (Celt)
        for f in LEG_SIDES:
            for x in range(f[0], f[2]):
                odd = (x - f[0]) % 2 == 1
                A.fill(2, (x, f[1], x + 1, f[1] + maxrow), CREAM if odd else CLOTH, not odd)
        for f in BODY_SIDES:
            for x in range(f[0], f[2]):
                odd = (x - f[0]) % 2 == 1
                A.fill(2, (x, f[1] + 8, x + 1, f[1] + 12), CREAM if odd else CLOTH, not odd)
    if s.get("chausses"):
        for f in LEG_SIDES:
            A.mail(2, fr(f, 7, 12))
        for f in (LEG_F, LEG_O, LEG_I):
            A.fill(2, fr(f, 4, 7), STEEL, False)
            A.rivet(2, f[0] + 1, f[1] + 5)
    if s.get("cuisses"):
        for f in LEG_SIDES:
            A.fill(2, fr(f, 0, 5), STEEL, False)
            A.rivet(2, f[0] + 1, f[1] + 1)
    if s.get("hem"):
        for f in LEG_SIDES:
            A.fill(2, fr(f, maxrow - 1, maxrow), TRIM, False)
            A.mod(2, fr(f, maxrow - 1, maxrow), 0.8, 2)
    if s.get("knee"):
        for f in (LEG_F, LEG_O, LEG_I):
            A.fill(2, fr(f, 5, 8), STEEL, False)
            A.rivet(2, f[0] + 1, f[1] + 6)
    if s.get("wraps"):
        for f in LEG_SIDES:
            for r in (8, 10):
                A.fill(2, fr(f, r, r + 1), LEATHER, False)
            A.mod(2, fr(f, 8, 9), 0.8, 2)
    if s.get("patches"):
        for f in (LEG_I, LEG_O):
            A.fill(2, fr(f, 0, 7), LEATHER_LT, False)
            A.mod(2, fr(f, 6, 7), 0.78, 2)
    if s.get("belt"):
        for f in BODY_SIDES:
            A.fill(2, fr(f, 8, 10), LEATHER, False)
            A.mod(2, fr(f, 8, 9), 0.8, 2)
        A.fill(2, (23, 28, 25, 30), BRONZE, False)
        A.px(2, 24, 29, shade(BRONZE, 0.6))


def armor_boots(A, s):
    top = 12 - s["h"]
    for f in LEG_SIDES:
        A.fill(1, fr(f, top, 12), LEATHER, False)
        for r in s.get("tint_rows", []):
            A.fill(1, fr(f, top + r, top + r + 1), CLOTH, True)
        for r in s.get("steel_rows", []):
            A.fill(1, fr(f, top + r, top + r + 1), STEEL, False)
        A.fill(1, fr(f, 11, 12), LEATHER_DK, False)
        A.mod(1, fr(f, 10, 11), 0.85, 2)
    A.fill(1, LEG_BOT, LEATHER_DK, False)
    if s.get("buckle"):
        A.rivet(1, 5, 20 + top + 3); A.rivet(1, 6, 20 + top + 3)
    if s.get("steel_rows") and len(s["steel_rows"]) > 2:
        A.rivet(1, 5, 20 + top + 1)               # rivets on the greaves


# =================================================================== ASSEMBLE SETS
def make_set(s):
    """Return a dict of one set's images (no file written yet)."""
    out = {"icons": {}, "weapon": {}}
    w = s["weapon"]
    if w["kind"] in ("bow", "bow_composite", "bow_heavy", "bow_long", "bow_long_elite", "bow_mangudai", "bow_mangudai_elite"):
        variant = {"bow": "bow", "bow_composite": "composite", "bow_heavy": "heavy",
                   "bow_long": "long", "bow_long_elite": "long_elite",
                   "bow_mangudai": "mangudai", "bow_mangudai_elite": "mangudai_elite"}[w["kind"]]
        for i in range(4):
            out["weapon"][w["id"] if i == 0 else f"{w['id']}_pulling_{i - 1}"] = make_bow(i, variant)
    elif w["kind"] in ("crossbow", "cranequin", "arbalest", "repeater", "repeater_elite"):
        for st in ("standby", "pulling_0", "pulling_1", "pulling_2", "arrow", "firework"):
            out["weapon"][w["id"] if st == "standby" else f"{w['id']}_{st}"] = make_crossbow(st, w["kind"])
    else:
        out["weapon"][w["id"]] = WEAPONS[w["kind"]]()
    w2 = SECOND_WEAPONS.get(s["id"])
    if w2:
        out["weapon"][w2["id"]] = WEAPONS[w2["kind"]]()
    out["icons"]["helmet"] = helmet_icon(s["helmet"])
    out["icons"]["chestplate"] = chest_icon(s["chest"])
    out["icons"]["leggings"] = legs_icon(s["legs"])
    out["icons"]["boots"] = boots_icon(s["boots"])
    sh = SHIELDS.get(s["id"])
    if sh:
        out["shield"] = (sh["id"],) + shield_icon(sh["kind"])
    A = Armor(sum(map(ord, s["id"])))
    armor_helmet(A, s["helmet"]); armor_chest(A, s["chest"])
    armor_legs(A, s["legs"]); armor_boots(A, s["boots"])
    out["layers"] = {1: (A.im[(1, True)], A.im[(1, False)]), 2: (A.im[(2, True)], A.im[(2, False)])}
    out["mail"] = A.mailpx
    return out


def enhance(img, seed, strength=0.45, grain=0.035):
    """More detail: 3x3 unsharp mask (sharper edges/studs) + cloth/metal grain, alpha kept."""
    import random, zlib
    rng = random.Random(zlib.crc32(seed.encode()))
    src = img.convert("RGBA")
    W, H = src.size
    px = src.load()
    out = src.copy()
    po = out.load()
    for y in range(H):
        for x in range(W):
            r, g, b, a = px[x, y]
            if a < 200:
                continue
            acc = [0, 0, 0]; n = 0
            for dy in (-1, 0, 1):
                for dx in (-1, 0, 1):
                    if (dx or dy) and 0 <= x + dx < W and 0 <= y + dy < H and px[x + dx, y + dy][3] >= 200:
                        q = px[x + dx, y + dy]
                        acc[0] += q[0]; acc[1] += q[1]; acc[2] += q[2]; n += 1
            k = 1 + (rng.random() - 0.5) * 2 * grain
            if n:
                r2 = r + strength * (r - acc[0] / n); g2 = g + strength * (g - acc[1] / n); b2 = b + strength * (b - acc[2] / n)
            else:
                r2, g2, b2 = r, g, b
            po[x, y] = (max(0, min(255, int(r2 * k))), max(0, min(255, int(g2 * k))), max(0, min(255, int(b2 * k))), a)
    return out


def write_all():
    os.makedirs(ITEM_DIR, exist_ok=True)
    os.makedirs(ARMOR_DIR, exist_ok=True)
    for s in SETS:
        d = make_set(s)
        for name, img in d["weapon"].items():
            img.save(os.path.join(ITEM_DIR, f"{name}.png"))
        for p, (T, O) in d["icons"].items():
            T.save(os.path.join(ITEM_DIR, f"{s['id']}_{p}.png"))
            O.save(os.path.join(ITEM_DIR, f"{s['id']}_{p}_overlay.png"))
        for l, (T, O) in d["layers"].items():
            enhance(T, f"{s['id']}{l}T", 0.30, 0.03).save(os.path.join(ARMOR_DIR, f"{s['id']}_layer_{l}.png"))
            enhance(O, f"{s['id']}{l}O", 0.55, 0.04).save(os.path.join(ARMOR_DIR, f"{s['id']}_layer_{l}_overlay.png"))
        mdir = os.path.join(HERE, "_hdmask")
        os.makedirs(mdir, exist_ok=True)
        for l, pxs in d["mail"].items():
            m = Image.new("L", (64, 32), 0)
            for p_ in pxs:
                m.putpixel(p_, 255)
            m.save(os.path.join(mdir, f"{s['id']}_layer_{l}.png"))
        if "shield" in d:
            sid_, T, O = d["shield"]
            T.save(os.path.join(ITEM_DIR, f"{sid_}.png"))
            O.save(os.path.join(ITEM_DIR, f"{sid_}_overlay.png"))
        print("wrote", s["id"])


# =================================================================== PREVIEW
def dye(T, O, color):
    """Like in game: layer T multiplied by dye colour, layer O drawn over."""
    r, g, b = (color >> 16) & 255, (color >> 8) & 255, color & 255
    out = Image.new("RGBA", T.size, (0, 0, 0, 0))
    for y in range(T.height):
        for x in range(T.width):
            pr, pg, pb, pa = T.getpixel((x, y))
            if pa:
                out.putpixel((x, y), (pr * r // 255, pg * g // 255, pb * b // 255, pa))
    out.alpha_composite(O)
    return out


VIEWS = {
    "front": dict(head=(8, 8, 16, 16), body=(20, 20, 28, 32), arm=(44, 20, 48, 32), leg=(4, 20, 8, 32)),
    "side": dict(head=(0, 8, 8, 16), body=(16, 20, 20, 32), arm=(40, 20, 44, 32), leg=(0, 20, 4, 32)),
    "back": dict(head=(24, 8, 32, 16), body=(32, 20, 40, 32), arm=(52, 20, 56, 32), leg=(12, 20, 16, 32)),
}


def doll_view(layers, color, view):
    v = VIEWS[view]
    if view == "side":
        W = 8
        parts = [("head", (0, 0), False), ("body", (2, 8), False), ("leg", (2, 20), False), ("arm", (2, 8), False)]
    else:
        W = 16
        parts = [("head", (4, 0), False), ("body", (4, 8), False), ("arm", (0, 8), False), ("arm", (12, 8), True),
                 ("leg", (4, 20), False), ("leg", (8, 20), True)]
    D = Image.new("RGBA", (W, 32), (0, 0, 0, 0))
    skin, shirt = (205, 160, 128, 255), (88, 92, 110, 255)
    for name, dst, flip in parts:
        box = v[name]
        D.alpha_composite(Image.new("RGBA", (box[2] - box[0], box[3] - box[1]), shirt if name == "body" else skin), dst)
    for l in (2, 1):
        full = dye(*layers[l], color)
        for name, dst, flip in parts:
            piece = full.crop(v[name])
            if flip:
                piece = piece.transpose(Image.FLIP_LEFT_RIGHT)
            D.alpha_composite(piece, dst)
    return D


def build_preview(path, hero=("pillager", "elite_skirmisher", "cavalry_archer", "mounted_crossbowman")):
    BG = (74, 78, 88, 255)
    sets = {s["id"]: (s, make_set(s)) for s in SETS}
    DYES = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
    W, H = 1180, 1500
    sheet = Image.new("RGB", (W, H), (46, 50, 58))
    d = ImageDraw.Draw(sheet)

    def paste_scaled(img, xy, scale):
        im = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
        bg = Image.new("RGBA", (im.width + 6, im.height + 6), BG)
        bg.alpha_composite(im, (3, 3))
        sheet.paste(bg.convert("RGB"), xy)
        return im.width + 6

    y = 8
    for sid in hero:
        s, m = sets[sid]
        d.text((10, y), f"{s['building']} - {s['age']}: {s['id']}", fill=(240, 240, 245))
        x = 10
        icons = [list(m["weapon"].values())[0]]
        if "shield" in m:
            icons.append(dye(m["shield"][1], m["shield"][2], s["color"]))
        icons += [dye(*m["icons"][p], s["color"]) for p in PIECES]
        for ic in icons:
            x += paste_scaled(ic, (x, y + 16), 6) + 8
        x = max(x + 10, 720)
        for view in ("front", "side", "back"):
            x += paste_scaled(doll_view(m["layers"], s["color"], view), (x, y + 16), 5) + 8
        y += 196

    d.text((10, y), "Khien (nhuom duoc): Militia, Man-at-Arms, Long Swordsman, Skirmisher, Elite Skirmisher", fill=(240, 240, 245))
    x = 10
    for sid in SHIELDS:
        sh = sets[sid][1]["shield"]
        x += paste_scaled(dye(sh[1], sh[2], sets[sid][0]["color"]), (x, y + 16), 7) + 10
    y += 150
    T, O = sets["long_swordsman"][1]["shield"][1:]
    d.text((10, y), "Nhuom khien Long Swordsman bang 16 mau", fill=(240, 240, 245))
    for j, col in enumerate(DYES):
        t = Image.new("RGBA", (68, 68), BG)
        t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
        sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
    y += 92
    T, O = sets["mounted_crossbowman"][1]["icons"]["chestplate"]
    d.text((10, y), "Nhuom ao Mounted Crossbowman (khan choang + dai that lung doi mau, ao do giu mau kem)", fill=(240, 240, 245))
    for j, col in enumerate(DYES):
        t = Image.new("RGBA", (68, 68), BG)
        t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
        sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
    y += 92

    d.text((10, y), "No: nghi / keo 1-2-3 / len ten / phao (Crossbow roi Cranequin)  -  Cung: nghi / keo 1-2-3 (Archer roi Composite)", fill=(240, 240, 245))
    y += 16
    for sid in ("pillager", "mounted_crossbowman"):
        x = 10
        for name, img in sets[sid][1]["weapon"].items():
            x += paste_scaled(img, (x, y), 5) + 6
        x += 20
        y2 = y
        if sid == "pillager":
            for sid2 in ("archer", "cavalry_archer"):
                for name, img in sets[sid2][1]["weapon"].items():
                    x += paste_scaled(img, (x, y2), 3) + 4
                x += 16
    y += 96
    sheet.crop((0, 0, W, y + 6)).save(path)
    print("preview ->", path)


def build_preview_stable(path):
    BG = (74, 78, 88, 255)
    sets = {s["id"]: (s, make_set(s)) for s in SETS}
    DYES = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
    W = 1180
    sheet = Image.new("RGB", (W, 1100), (46, 50, 58))
    d = ImageDraw.Draw(sheet)

    def paste_scaled(img, xy, scale):
        im = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
        bg = Image.new("RGBA", (im.width + 6, im.height + 6), BG)
        bg.alpha_composite(im, (3, 3))
        sheet.paste(bg.convert("RGB"), xy)
        return im.width + 6

    y = 8
    for sid in ("knight", "camel_rider", "steppe_lancer", "scout_cavalry"):
        s, m = sets[sid]
        d.text((10, y), f"{s['building']} - {s['age']}: {s['id']}", fill=(240, 240, 245))
        x = 10
        icons = [list(m["weapon"].values())[0]]
        if "shield" in m:
            icons.append(dye(m["shield"][1], m["shield"][2], s["color"]))
        icons += [dye(*m["icons"][p], s["color"]) for p in PIECES]
        for ic in icons:
            x += paste_scaled(ic, (x, y + 16), 6) + 8
        x = max(x + 10, 720)
        for view in ("front", "side", "back"):
            x += paste_scaled(doll_view(m["layers"], s["color"], view), (x, y + 16), 5) + 8
        y += 196
    for sid, piece, label in (("knight", "chestplate", "Nhuom giap nguc Knight (dai mau giua + chan giap)"),
                              ("camel_rider", "chestplate", "Nhuom ao Camel Rider (ao + dai that lung)")):
        T, O = sets[sid][1]["icons"][piece]
        d.text((10, y), label, fill=(240, 240, 245))
        for j, col in enumerate(DYES):
            t = Image.new("RGBA", (68, 68), BG)
            t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
            sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
        y += 92
    sheet.crop((0, 0, W, y + 6)).save(path)
    print("preview ->", path)


def build_preview_stable_imperial(path):
    BG = (74, 78, 88, 255)
    sets = {s["id"]: (s, make_set(s)) for s in SETS}
    DYES = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
    W = 1180
    sheet = Image.new("RGB", (W, 1500), (46, 50, 58))
    d = ImageDraw.Draw(sheet)

    def paste_scaled(img, xy, scale):
        im = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
        bg = Image.new("RGBA", (im.width + 6, im.height + 6), BG)
        bg.alpha_composite(im, (3, 3))
        sheet.paste(bg.convert("RGB"), xy)
        return im.width + 6

    y = 8
    for sid in ("paladin", "hussar", "heavy_camel_rider", "elite_steppe_lancer", "knight", "camel_rider"):
        s, m = sets[sid]
        d.text((10, y), f"{s['building']} - {s['age']}: {s['id']}", fill=(240, 240, 245))
        x = 10
        icons = list(m["weapon"].values())[:2]
        if "shield" in m:
            icons.append(dye(m["shield"][1], m["shield"][2], s["color"]))
        icons += [dye(*m["icons"][p], s["color"]) for p in PIECES]
        for ic in icons:
            x += paste_scaled(ic, (x, y + 16), 6) + 8
        x = max(x + 10, 800)
        for view in ("front", "side", "back"):
            x += paste_scaled(doll_view(m["layers"], s["color"], view), (x, y + 16), 5) + 8
        y += 196
    for sid, piece, label in (("paladin", "helmet", "Nhuom mu Paladin (chum long)"),
                              ("hussar", "chestplate", "Nhuom ao Hussar (ao + day tet)"),
                              ("elite_steppe_lancer", "helmet", "Nhuom mu Elite Steppe Lancer (long ngua)")):
        T, O = sets[sid][1]["icons"][piece]
        d.text((10, y), label, fill=(240, 240, 245))
        for j, col in enumerate(DYES):
            t = Image.new("RGBA", (68, 68), BG)
            t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
            sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
        y += 92
    sheet.crop((0, 0, W, y + 6)).save(path)
    print("preview ->", path)


def build_preview_britons(path, ids=("longbowman", "elite_longbowman", "archer")):
    BG = (74, 78, 88, 255)
    sets = {s["id"]: (s, make_set(s)) for s in SETS}
    DYES = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
    W = 1180
    sheet = Image.new("RGB", (W, 820), (46, 50, 58))
    d = ImageDraw.Draw(sheet)

    def paste_scaled(img, xy, scale):
        im = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
        bg = Image.new("RGBA", (im.width + 6, im.height + 6), BG)
        bg.alpha_composite(im, (3, 3))
        sheet.paste(bg.convert("RGB"), xy)
        return im.width + 6

    y = 8
    for sid in ids:
        s, m = sets[sid]
        d.text((10, y), f"{s['building']} - {s['age']}: {s['id']}", fill=(240, 240, 245))
        x = 10
        icons = list(m["weapon"].values())[:4]
        if "shield" in m:
            icons.append(dye(m["shield"][1], m["shield"][2], s["color"]))
        icons += [dye(*m["icons"][p], s["color"]) for p in PIECES]
        for ic in icons:
            x += paste_scaled(ic, (x, y + 16), 5) + 6
        x = max(x + 10, 800)
        for view in ("front", "side", "back"):
            x += paste_scaled(doll_view(m["layers"], s["color"], view), (x, y + 16), 5) + 8
        y += 196
    for sid, piece, label in ((ids[0], "helmet", "Dye " + ids[0] + " helmet"), (ids[1], "helmet", "Dye " + ids[1] + " helmet")):
        T, O = sets[sid][1]["icons"][piece]
        d.text((10, y), label, fill=(240, 240, 245))
        for j, col in enumerate(DYES):
            t = Image.new("RGBA", (68, 68), BG)
            t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
            sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
        y += 92
    sheet.crop((0, 0, W, y + 6)).save(path)
    print("preview ->", path)


def build_preview_imperial(path):
    BG = (74, 78, 88, 255)
    sets = {s["id"]: (s, make_set(s)) for s in SETS}
    DYES = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
    W = 1180
    sheet = Image.new("RGB", (W, 1400), (46, 50, 58))
    d = ImageDraw.Draw(sheet)

    def paste_scaled(img, xy, scale):
        im = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
        bg = Image.new("RGBA", (im.width + 6, im.height + 6), BG)
        bg.alpha_composite(im, (3, 3))
        sheet.paste(bg.convert("RGB"), xy)
        return im.width + 6

    y = 8
    for sid in ("two_handed_swordsman", "champion", "halberdier", "long_swordsman", "pikeman"):
        s, m = sets[sid]
        d.text((10, y), f"{s['building']} - {s['age']}: {s['id']}", fill=(240, 240, 245))
        x = 10
        icons = [list(m["weapon"].values())[0]]
        if "shield" in m:
            icons.append(dye(m["shield"][1], m["shield"][2], s["color"]))
        icons += [dye(*m["icons"][p], s["color"]) for p in PIECES]
        for ic in icons:
            x += paste_scaled(ic, (x, y + 16), 6) + 8
        x = max(x + 10, 720)
        for view in ("front", "side", "back"):
            x += paste_scaled(doll_view(m["layers"], s["color"], view), (x, y + 16), 5) + 8
        y += 196
    for sid, piece, label in (("champion", "chestplate", "Nhuom giap Champion (dai mau giua + khan ao)"),
                              ("halberdier", "helmet", "Nhuom mu Morion Halberdier (dai vai)"),
                              ("two_handed_swordsman", "chestplate", "Nhuom ao Two-Handed Swordsman (ao + dai that lung)")):
        T, O = sets[sid][1]["icons"][piece]
        d.text((10, y), label, fill=(240, 240, 245))
        for j, col in enumerate(DYES):
            t = Image.new("RGBA", (68, 68), BG)
            t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
            sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
        y += 92
    sheet.crop((0, 0, W, y + 6)).save(path)
    print("preview ->", path)


def build_preview_archery(path):
    BG = (74, 78, 88, 255)
    sets = {s["id"]: (s, make_set(s)) for s in SETS}
    DYES = [0xF9FFFE, 0xF9801D, 0xC74EBD, 0x3AB3DA, 0xFED83D, 0x80C71F, 0xF38BAA, 0x474F52,
            0x9D9D97, 0x169C9C, 0x8932B8, 0x3C44AA, 0x835432, 0x5E7C16, 0xB02E26, 0x1D1D21]
    W = 1180
    sheet = Image.new("RGB", (W, 1500), (46, 50, 58))
    d = ImageDraw.Draw(sheet)

    def paste_scaled(img, xy, scale):
        im = img.resize((img.width * scale, img.height * scale), Image.NEAREST)
        bg = Image.new("RGBA", (im.width + 6, im.height + 6), BG)
        bg.alpha_composite(im, (3, 3))
        sheet.paste(bg.convert("RGB"), xy)
        return im.width + 6

    y = 8
    for sid in ("arbalester", "heavy_cavalry_archer", "rocket_soldier", "pillager", "cavalry_archer"):
        s, m = sets[sid]
        d.text((10, y), f"{s['building']} - {s['age']}: {s['id']}", fill=(240, 240, 245))
        x = 10
        icons = [list(m["weapon"].values())[0]]
        icons += [dye(*m["icons"][p], s["color"]) for p in PIECES]
        for ic in icons:
            x += paste_scaled(ic, (x, y + 16), 6) + 8
        x = max(x + 10, 720)
        for view in ("front", "side", "back"):
            x += paste_scaled(doll_view(m["layers"], s["color"], view), (x, y + 16), 5) + 8
        y += 196
    for sid, piece, label in (("arbalester", "helmet", "Nhuom mu Barbute Arbalester (dai vai + chom vai)"),
                              ("heavy_cavalry_archer", "chestplate", "Nhuom ao Heavy Cavalry Archer (ao + vai)"),
                              ("rocket_soldier", "helmet", "Nhuom mu rong vanh Rocket Soldier"),
                              ("rocket_soldier", "chestplate", "Nhuom ao khoac Rocket Soldier")):
        T, O = sets[sid][1]["icons"][piece]
        d.text((10, y), label, fill=(240, 240, 245))
        for j, col in enumerate(DYES):
            t = Image.new("RGBA", (68, 68), BG)
            t.alpha_composite(dye(T, O, col).resize((64, 64), Image.NEAREST), (2, 2))
            sheet.paste(t.convert("RGB"), (10 + j * 72, y + 16))
        y += 92
    d.text((10, y), "Cung: nghi / keo 1-2-3 (Heavy Cavalry Archer)  -  No: nghi / keo 1-2-3 / len ten / phao (Arbalest)", fill=(240, 240, 245))
    y += 16
    x = 10
    for sid in ("heavy_cavalry_archer", "arbalester"):
        for name, img in sets[sid][1]["weapon"].items():
            x += paste_scaled(img, (x, y), 5) + 6
        x += 20
    y += 100
    sheet.crop((0, 0, W, y + 6)).save(path)
    print("preview ->", path)


def build_preview_weapons(path):
    """Sheet of all weapons (8x), one cell each."""
    BG = (74, 78, 88, 255)
    sets = {x["id"]: x for x in SETS}
    order = []
    for st in SETS:
        order.append((st["id"], 0))
        if st["id"] in SECOND_WEAPONS:
            order.append((st["id"], 1))
    S, cell, cols = 8, 16 * 8 + 12, 6
    rows = (len(order) + cols - 1) // cols
    sheet = Image.new("RGB", (cols * (cell + 24) + 10, rows * (cell + 24) + 10), (46, 50, 58))
    d = ImageDraw.Draw(sheet)
    for i, (sid, idx) in enumerate(order):
        m = make_set(sets[sid])
        name, img = list(m["weapon"].items())[idx]
        x, y = 10 + (i % cols) * (cell + 24), 10 + (i // cols) * (cell + 24)
        d.text((x, y), name, fill=(240, 240, 245))
        t = Image.new("RGBA", (cell, cell), BG)
        t.alpha_composite(img.resize((16 * S, 16 * S), Image.NEAREST), (6, 6))
        sheet.paste(t.convert("RGB"), (x, y + 14))
    sheet.save(path)
    print("preview ->", path)


if __name__ == "__main__":
    if "--preview-weapons" in sys.argv:
        build_preview_weapons(sys.argv[sys.argv.index("--preview-weapons") + 1])
    elif "--preview-franks" in sys.argv:
        build_preview_britons(sys.argv[sys.argv.index("--preview-franks") + 1], ("throwing_axeman", "elite_throwing_axeman", "long_swordsman"))
    elif "--preview-byzantines" in sys.argv:
        build_preview_britons(sys.argv[sys.argv.index("--preview-byzantines") + 1], ("cataphract", "elite_cataphract", "knight"))
    elif "--preview-mongols" in sys.argv:
        build_preview_britons(sys.argv[sys.argv.index("--preview-mongols") + 1], ("mangudai", "elite_mangudai", "cavalry_archer"))
    elif "--preview-stable2" in sys.argv:
        build_preview_britons(sys.argv[sys.argv.index("--preview-stable2") + 1], ("light_cavalry", "cavalier", "hussar"))
    elif "--preview-britons" in sys.argv:
        build_preview_britons(sys.argv[sys.argv.index("--preview-britons") + 1])
    elif "--preview-stable-imperial" in sys.argv:
        build_preview_stable_imperial(sys.argv[sys.argv.index("--preview-stable-imperial") + 1])
    elif "--preview-archery" in sys.argv:
        build_preview_archery(sys.argv[sys.argv.index("--preview-archery") + 1])
    elif "--preview-imperial" in sys.argv:
        build_preview_imperial(sys.argv[sys.argv.index("--preview-imperial") + 1])
    elif "--preview-stable" in sys.argv:
        build_preview_stable(sys.argv[sys.argv.index("--preview-stable") + 1])
    elif "--preview" in sys.argv:
        build_preview(sys.argv[sys.argv.index("--preview") + 1])
    else:
        write_all()
