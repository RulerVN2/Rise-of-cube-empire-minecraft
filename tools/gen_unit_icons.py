#!/usr/bin/env python3
"""RoN style unit icons, 32x32: the unit's real FACE (cut from its skin) + shoulders + hat, background colour by unit,
bottom right badge: sword = melee, bow = ranged. Diamond pips bottom left = upgrade level (gold = max).
Out: assets/aoe2/textures/gui/unit/<id>.png. Must run AFTER gen_units.py and gen_economy.py (needs skins). Run: python3 tools/gen_unit_icons.py"""
import os, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
ENT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "entity")
OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "gui", "unit")

INK = (28, 22, 18, 255)
GOLD = (236, 190, 64, 255)
STEEL = (170, 176, 188, 255)
STEEL_D = (110, 116, 128, 255)

RANGED = {"norse_bowman", "hird_bowman", "marksman_of_the_hird", "archer", "pillager", "arbalester", "longbowman", "elite_longbowman", "skirmisher", "elite_skirmisher", "throwing_axeman",
          "elite_throwing_axeman", "chu_ko_nu", "elite_chu_ko_nu", "rocket_soldier", "ashigaru", "huo_hu_gunner", "mangudai", "elite_mangudai", "cavalry_archer", "heavy_cavalry_archer", "mounted_crossbowman", "heavy_mounted_crossbowman"}
CROSSBOW = {"chu_ko_nu", "elite_chu_ko_nu", "pillager", "arbalester", "mounted_crossbowman", "heavy_mounted_crossbowman"}
# id: (level, max level)
TIER = {
    "axe_raider": (1, False), "bearded_axeman": (2, False), "great_axeman": (3, False), "hirdman": (3, True), "hird_bowman": (2, False), "marksman_of_the_hird": (3, True), "elite_berserk": (1, True),
    "man_at_arms": (1, False), "long_swordsman": (2, False), "two_handed_swordsman": (3, False), "champion": (3, True),
    "pikeman": (1, False), "halberdier": (2, True), "pillager": (1, False), "arbalester": (2, True), "elite_longbowman": (1, True),
    "elite_skirmisher": (1, True), "elite_throwing_axeman": (1, True), "light_cavalry": (1, False), "hussar": (2, True),
    "cavalier": (1, False), "royal_saiones": (1, False), "scara": (1, True), "paladin": (2, True), "heavy_camel_rider": (1, True), "elite_steppe_lancer": (1, True),
    "elite_cataphract": (1, True), "woad_raider": (1, False), "war_engineer": (1, False), "varangian_guard": (1, False), "elite_varangian_guard": (1, True), "elite_chu_ko_nu": (1, True), "fire_lancer": (1, False), "huskarl": (2, False), "elite_huskarl": (2, True), "elite_fire_lancer": (2, True), "highlander": (3, True), "elite_woad_raider": (1, True), "elite_mangudai": (1, True), "heavy_cavalry_archer": (1, True),
    "heavy_mounted_crossbowman": (1, True),
}
VILLAGER_COLOR = 0x8C6A3C


def mix(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)


def face_layers(path):
    """(16x16 head, 16x16 hat/hair layer or None, 16x12 shoulders) from the skin (64x64 layout times factor)."""
    im = Image.open(path).convert("RGBA")
    k = im.width // 64
    head = im.crop((8 * k, 8 * k, 16 * k, 16 * k)).resize((16, 16), Image.NEAREST)
    hat = im.crop((40 * k, 8 * k, 48 * k, 16 * k)).resize((16, 16), Image.NEAREST)
    body = im.crop((20 * k, 20 * k, 28 * k, 26 * k)).resize((16, 12), Image.NEAREST)
    if hat.getchannel("A").getbbox() is None:
        hat = None
    return head, hat, body


SHOW_BADGE = False


def badge(ranged, villager, crossbow, monk=False):
    """14x14 round badge: sword (melee) / bow (ranged) / hoe (villager); drawn 8x then downscaled."""
    S = 8
    im = Image.new("RGBA", (14 * S, 14 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.ellipse([0, 0, 14 * S - 1, 14 * S - 1], fill=(24, 18, 12, 235), outline=GOLD, width=S)
    if monk:                                       # gold cross
        d.line([(56, 18), (56, 94)], fill=(244, 214, 110, 255), width=14)
        d.line([(28, 40), (84, 40)], fill=(244, 214, 110, 255), width=14)
    elif villager:                                 # hoe
        d.line([(34, 92), (80, 26)], fill=(160, 112, 66, 255), width=10)
        d.line([(60, 22), (92, 34)], fill=STEEL, width=12)
    elif not ranged:                               # crossed swords
        d.line([(30, 86), (84, 28)], fill=(235, 238, 245, 255), width=11)
        d.line([(28, 62), (52, 90)], fill=GOLD, width=10)
        d.line([(24, 96), (36, 84)], fill=(150, 100, 60, 255), width=10)
    elif crossbow:                                 # crossbow
        d.line([(24, 56), (88, 56)], fill=(160, 112, 66, 255), width=11)
        d.line([(70, 22), (70, 90)], fill=(160, 112, 66, 255), width=10)
        d.line([(70, 22), (34, 56), (70, 90)], fill=(240, 240, 240, 255), width=5)
    else:                                          # bow (bulging left) + diagonal arrow
        d.arc([22, 10, 100, 102], 100, 260, fill=(190, 136, 76, 255), width=14)
        d.line([(60, 14), (60, 98)], fill=(245, 245, 245, 255), width=5)
        d.line([(34, 84), (92, 30)], fill=(235, 238, 245, 255), width=8)
        d.polygon([(80, 24), (102, 20), (96, 44)], fill=(235, 238, 245, 255))
    return im.resize((14, 14), Image.LANCZOS)


def helmet(img, villager, gold):
    d = ImageDraw.Draw(img)
    if villager:                                   # wide brimmed straw hat
        d.rectangle([4, 7, 27, 8], fill=(214, 182, 110, 255)); d.rectangle([4, 9, 27, 9], fill=(150, 118, 64, 255))
        d.rectangle([9, 3, 22, 6], fill=(226, 196, 124, 255)); d.rectangle([9, 6, 22, 6], fill=(170, 136, 78, 255))
        return
    d.rectangle([7, 3, 24, 6], fill=STEEL)                   # iron helmet: top + brim
    d.rectangle([9, 2, 22, 2], fill=STEEL)
    d.rectangle([6, 7, 25, 7], fill=STEEL_D)
    d.rectangle([14, 2, 17, 7], fill=mix(STEEL, 1.15))        # hat ridge
    if gold:
        d.rectangle([7, 5, 24, 5], fill=GOLD)


CROP_FRAC = {"taiko_drummer": (0.06, 0.04, 0.96, 0.94), "ashigaru": (0.12, 0.06, 0.92, 0.86), "ninja": (0.30, 0.04, 0.90, 0.64), "elite_ninja": (0.22, 0.02, 0.78, 0.58), "samurai": (0.22, 0.04, 0.82, 0.64), "elite_samurai": (0.24, 0.02, 0.84, 0.62), "bombard_cannon": (0.08, 0.08, 0.96, 0.96), "mangudai": (0.12, 0.08, 0.96, 0.62), "elite_mangudai": (0.12, 0.02, 0.96, 0.62), "hussar": (0.20, 0.0, 0.80, 0.60), "royal_saiones": (0.42, 0.0, 0.92, 0.50), "scara": (0.26, 0.06, 0.80, 0.60), "villager": (0.07, 0.07, 0.93, 0.93), "elite_longbowman": (0.12, 0.08, 0.92, 0.70), "oriflamme_bearer": (0.10, 0.10, 0.60, 0.50), "fire_lancer": (0.12, 0.04, 0.95, 0.72), "elite_fire_lancer": (0.12, 0.0, 0.92, 0.70), "smoke_bomber": (0.10, 0.04, 0.95, 0.72), "huo_hu_gunner": (0.06, 0.03, 0.96, 0.80), "war_engineer": (0.12, 0.04, 0.96, 0.80), "steppe_lancer": (0.30, 0.0, 0.80, 0.50), "elite_steppe_lancer": (0.12, 0.0, 0.96, 0.72), "monk": (0.30, 0.0, 0.94, 0.52), "cavalry_archer": (0.10, 0.03, 0.98, 0.62), "heavy_cavalry_archer": (0.30, 0.0, 1.0, 0.62), "mounted_crossbowman": (0.02, 0.04, 0.80, 0.68), "heavy_mounted_crossbowman": (0.06, 0.04, 1.0, 0.66), "spearman": (0.18, 0.04, 0.86, 0.62), "pikeman": (0.16, 0.0, 1.0, 0.62), "highlander": (0.12, 0.0, 0.88, 0.56), "heavy_camel_rider": (0.10, 0.0, 1.0, 0.60), "camel_rider": (0.04, 0.0, 0.98, 0.64), "rocket_soldier": (0.04, 0.15, 0.96, 0.62), "elite_skirmisher": (0.08, 0.0, 0.86, 0.56), "skirmisher": (0.06, 0.02, 0.74, 0.62), "champion": (0.26, 0.08, 0.95, 0.50), "two_handed_swordsman": (0.06, 0.03, 0.96, 0.66), "long_swordsman": (0.24, 0.11, 0.88, 0.58), "man_at_arms": (0.28, 0.06, 0.98, 0.50), "militia": (0.24, 0.0, 0.96, 0.60), "scout_cavalry": (0.0, 0.04, 0.72, 0.62), "light_cavalry": (0.18, 0.0, 0.98, 0.78), "paladin": (0.12, 0.0, 1.0, 0.76), "scorpion": (0.10, 0.10, 0.94, 0.90), "heavy_scorpion": (0.10, 0.10, 0.94, 0.90), "cavalier": (0.22, 0.0, 0.96, 0.74), "knight": (0.22, 0.0, 1.0, 0.78), "arbalester": (0.10, 0.05, 0.98, 0.93), "pillager": (0.04, 0.12, 0.96, 0.92), "archer": (0.04, 0.02, 0.88, 0.86), "woad_raider": (0.10, 0.04, 0.95, 0.74), "elite_woad_raider": (0.08, 0.04, 0.95, 0.74), "varangian_guard": (54 / 128, 0.0, 116 / 128, 62 / 128), "elite_cataphract": (0.14, 0.02, 0.96, 0.70), "cataphract": (0.14, 0.02, 0.96, 0.70), "halberdier": (0.12, 0.04, 0.96, 0.66), "huskarl": (0.06, 0.0, 0.94, 0.88), "longbowman": (0.15, 0.12, 0.92, 0.89), "chu_ko_nu": (0.17, 0.12, 0.85, 0.84)}   # (left, top, right, bottom) as image fractions


def portrait_for(uid):
    """Hand drawn / AI portrait (128x128, tools/art_override/portrait_<id>.png); elite shares the normal portrait if none of its own."""
    base = os.path.join(HERE, "art_override")
    for name in (uid, uid[6:] if uid.startswith("elite_") else None):
        if name and os.path.exists(os.path.join(base, f"portrait_{name}.png")):
            return os.path.join(base, f"portrait_{name}.png")
    return None


def make_icon(uid, path, color, villager=False):
    por = portrait_for(uid)
    head, hat, body = face_layers(path) if por is None else (None, None, None)
    img = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(img)
    top, bot = mix(color, 1.2), mix(color, 0.65)
    if por is not None:                                                     # portrait: neutral dark grey background (green/brown clothes don't sink in)
        top, bot = (74, 78, 92, 255), (34, 36, 46, 255)
        if uid in ("mangudai", "elite_mangudai", "scout_cavalry", "man_at_arms", "rocket_soldier", "heavy_mounted_crossbowman", "elite_steppe_lancer", "huo_hu_gunner"):                           # black horse needs a lighter background to stand out
            top, bot = (150, 140, 120, 255), (92, 84, 72, 255)
    for y in range(32):
        t = y / 31
        d.line([(0, y), (32, y)], fill=tuple(int(top[i] * (1 - t) + bot[i] * t) for i in range(3)) + (255,))
    if por is not None:                                                     # portrait: crop hat + shoulders, shrink to 28x28 (area average)
        pim = Image.open(por).convert("RGBA")
        W = pim.width
        if uid in CROP_FRAC or (uid.startswith("elite_") and uid[6:] in CROP_FRAC):                       # fixed crop (fractions), e.g. only hat + shoulders
            f = CROP_FRAC.get(uid) or CROP_FRAC[uid[6:]]
            pim = pim.crop(tuple(int(v * W) for v in f))
        else:                                                              # default: whole image (cropped to bounding box), padded square
            pim = pim.crop(pim.getbbox())
            side = max(pim.size); sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
            sq.alpha_composite(pim, ((side - pim.width) // 2, (side - pim.height) // 2)); pim = sq
        img.alpha_composite(pim.resize((28, 28), Image.BOX), (2, 2))
    else:
        img.alpha_composite(body.resize((26, 12), Image.NEAREST), (3, 20))      # shoulders
        d.rectangle([3, 20, 28, 20], fill=INK)
        img.alpha_composite(head, (8, 5))
        d.rectangle([7, 5, 7, 20], fill=INK); d.rectangle([24, 5, 24, 20], fill=INK)
        if hat is not None:
            img.alpha_composite(hat, (8, 5))
    tier, gold = TIER.get(uid, (0, False))
    if por is not None:
        pass
    elif uid == "monk":                                                       # cream hood instead of iron helmet
        d.rectangle([7, 3, 24, 6], fill=(236, 226, 196, 255)); d.rectangle([9, 2, 22, 2], fill=(236, 226, 196, 255))
        d.rectangle([6, 7, 25, 7], fill=(176, 162, 124, 255))
    else:
        helmet(img, villager, gold)
    for i in range(tier):                                                   # level pips
        x, y = 5 + i * 5, 28
        d.polygon([(x, y - 2), (x + 2, y), (x, y + 2), (x - 2, y)], fill=GOLD if gold else (236, 236, 242, 255), outline=INK)
    if SHOW_BADGE:                                                          # weapon type badge (bottom right): off since it covers the soldier image
        img.alpha_composite(badge(uid in RANGED, villager, uid in CROSSBOW, uid == "monk"), (17, 17))
    d.rectangle([0, 0, 31, 31], outline=INK)
    d.rectangle([1, 1, 30, 30], outline=GOLD if gold else (150, 120, 60, 255))
    return img


def main():
    from aoe2_sets import UNITS
    os.makedirs(OUT, exist_ok=True)
    n = 0
    for u in UNITS:
        c = tuple((u["egg"][0] >> s) & 255 for s in (16, 8, 0)) + (255,)
        make_icon(u["id"], os.path.join(ENT, "unit", u["id"] + ".png"), c).save(os.path.join(OUT, u["id"] + ".png")); n += 1
    vil = os.path.join(ENT, "villager.png")
    c = tuple((VILLAGER_COLOR >> s) & 255 for s in (16, 8, 0)) + (255,)
    make_icon("villager", vil if os.path.exists(vil) else os.path.join(ENT, "unit.png"), c, villager=True).save(os.path.join(OUT, "villager.png"))
    make_icon("trade_cart", os.path.join(ENT, "unit.png"), (150, 110, 60, 255)).save(os.path.join(OUT, "trade_cart.png"))      # v299: trade cart (not in UNITS)
    print("ok: unit icons", n + 2)


if __name__ == "__main__":
    main()
