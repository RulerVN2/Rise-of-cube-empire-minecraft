#!/usr/bin/env python3
"""Detailed 64x64 skins for soldiers/villagers (HumanoidModel layout): face with brows-eyes-nose-mouth-beard, hair, woven
cloth, collar, belt + buckle, sleeves with cuffs, trousers, wrapped boots. One profile per unit."""
import os, random, zlib
from PIL import Image


def clamp(v): return max(0, min(255, int(v)))
def mul(c, k): return (clamp(c[0] * k), clamp(c[1] * k), clamp(c[2] * k), 255)
def mix(a, b, t): return tuple(clamp(a[i] * (1 - t) + b[i] * t) for i in range(3)) + (255,)
def C(r, g, b): return (r, g, b, 255)


SKINS = {"fair": C(236, 190, 152), "light": C(224, 172, 132), "tan": C(200, 150, 108),
         "olive": C(190, 144, 98), "brown": C(150, 104, 72), "dark": C(110, 74, 52)}
HAIRS = {"black": C(30, 24, 22), "brown": C(84, 56, 36), "dark_brown": C(56, 38, 28), "blond": C(206, 172, 96),
         "red": C(150, 70, 38), "grey": C(150, 148, 144), "auburn": C(110, 56, 34)}


class Skin:
    def __init__(self, seed):
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.rng = random.Random(zlib.crc32(seed.encode()))

    def put(self, x, y, c): self.img.putpixel((x, y), c)

    def face_block(self, x, y, w, h, fn):
        for i in range(w):
            for j in range(h):
                self.put(x + i, y + j, fn(i, j))

    def box(self, x, y, w, h, d, top, bottom, right, front, left, back):
        self.face_block(x + d, y, w, d, top); self.face_block(x + d + w, y, w, d, bottom)
        self.face_block(x, y + d, d, h, right); self.face_block(x + d, y + d, w, h, front)
        self.face_block(x + d + w, y + d, d, h, left); self.face_block(x + 2 * d + w, y + d, w, h, back)

    def noise(self, c, amt=0.05):
        return mul(c, 1 + (self.rng.random() - 0.5) * 2 * amt)


def make_unit_skin(path, p):
    """p: dict(skin, hair, hair_style, beard, tunic, tunic2, pants, boots, belt, trim, brow)"""
    S = Skin(path + str(p))
    skin = SKINS[p.get("skin", "light")]
    hair = HAIRS[p.get("hair", "brown")]
    hs = p.get("hair_style", "short")
    beard = p.get("beard", "none")
    tun, tun2 = p["tunic"], p.get("tunic2") or mul(p["tunic"], 0.78)
    pants = p["pants"]
    boots = p.get("boots", C(62, 44, 30))
    belt = p.get("belt", C(70, 46, 28))
    trim = p.get("trim") or mul(tun, 1.25)
    skin_d, skin_l = mul(skin, 0.86), mul(skin, 1.08)
    hair_d, hair_l = mul(hair, 0.72), mul(hair, 1.25)
    rnd = S.rng.random

    def skin_px(i, j): return S.noise(skin, 0.025)
    def hair_px(i, j): return mix(hair, hair_d, 0.5) if rnd() < 0.3 else (hair_l if rnd() < 0.12 else hair)

    # ---------------- head
    def front(i, j):
        if hs != "bald" and (j < 2 or (hs in ("long", "braid", "mop") and j < 3 and i in (0, 7))
                             or (j == 2 and (i in (0, 1, 6, 7) or (hs == "mop" and i in (2, 5))))):
            return hair_px(i, j)
        if hs == "bald" and j < 1: return skin_l
        base = skin_px(i, j)
        if i in (0, 7): base = mul(base, 0.94)
        if j == 3 and i in (1, 2, 5, 6): return mul(hair, 0.9)               # eyebrows
        if j == 4:
            if i in (1, 6): return C(238, 236, 228)                              # eye white
            if i in (2, 5): return C(52, 70, 96) if p.get("eyes", "dark") == "blue" else C(40, 28, 24)
        if j == 5 and i in (3, 4): base = mul(skin, 0.8 if i == 3 else 0.72)    # nose
        if j == 5 and i in (1, 6): base = mul(skin, 0.95)
        if j == 6 and i in (3, 4): base = mix(skin, C(150, 70, 66), 0.7)         # mouth
        if beard != "none":
            if beard in ("full", "long") and (j >= 6 or (j == 5 and i in (0, 1, 6, 7))) and not (j == 6 and i in (3, 4) and beard == "full"):
                return hair_px(i, j) if rnd() < 0.85 else hair_d
            if beard == "long" and j == 7: return hair_px(i, j)
            if beard in ("stache", "full") and j == 5 and i in (2, 3, 4, 5): return mul(hair, 0.85)
            if beard == "goatee" and j >= 6 and i in (3, 4): return hair_px(i, j)
        return base
    def side(near_front):                                                       # near_front(i) -> i near the face
        def f(i, j):
            if hs == "bald": return skin_px(i, j) if j > 0 else skin_l
            back = i if not near_front(0) else 7 - i                           # 0 = back of head
            if j < 3 or back < 3 and (j < 5 or hs in ("long", "braid")) or (hs in ("long", "braid") and back < 2):
                return hair_px(i, j)
            if j in (4, 5) and back in (5,): return mul(skin, 0.8)              # tai
            if beard in ("full", "long") and j >= 6 and back >= 4: return hair_px(i, j)
            return skin_px(i, j)
        return f
    def back_head(i, j):
        if hs == "bald": return skin_px(i, j) if j > 1 else mul(skin, 0.9)
        if hs in ("long", "braid") or j < 5 or i in (0, 7) and j < 6: return hair_px(i, j)
        return skin_px(i, j) if j > 5 else hair_px(i, j)
    def top_head(i, j): return hair_px(i, j) if hs != "bald" else skin_l
    S.box(0, 0, 8, 8, 8, top_head, lambda i, j: mul(skin, 0.8),
          side(lambda i: False), front, side(lambda i: True), back_head)
    if hs == "braid":                                                           # braid at the back (Mongol)
        for j in range(5, 8):
            for i in (3, 4): S.put(24 + i, 8 + j, hair_px(i, j))

    # ---------------- body 8x12x4: woven cloth, collar, belt, buckle
    def cloth(c, i, j, weave=True):
        v = S.noise(c, 0.035)
        if weave and (i + j) % 2 == 0: v = mul(v, 0.96)
        return v
    bare = p.get("bare", False)
    stripes = p.get("stripes")
    def stripe_px(i, j):
        if not stripes: return cloth(pants, i, j)
        return cloth(C(232, 228, 214) if i % 2 else stripes, i, j)
    def bare_front(i, j):                                                   # bare chest: pecs + abs
        if j in (8, 9):
            if j == 8 and i in (3, 4): return C(212, 178, 84)
            if j == 9 and i in (3, 4): return C(150, 120, 52)
            return mul(belt, 1.1 if j == 8 else 0.9)
        if j > 9: return stripe_px(i, j)
        b = skin_px(i, j)
        if j == 0: return skin_l
        if j in (3, 4) and i in (0, 1, 6, 7) or (j == 4 and i in (1, 6)): return mul(b, 0.88)    # pec bottom
        if i in (3, 4) and j in (2, 3, 4, 5, 6, 7): return mul(b, 0.9 if (j % 2) else 0.96)   # chest / abdomen groove
        if j in (6, 7) and i in (2, 5): return mul(b, 0.93)                                      # abs
        return b
    def bare_back(i, j):
        if j in (8, 9): return mul(belt, 1.0 if j == 8 else 0.88)
        if j > 9: return stripe_px(i, j)
        if i in (3, 4) and j in (1, 2, 3, 4, 5, 6, 7): return mul(skin_px(i, j), 0.9)           # spine
        return skin_px(i, j)
    def bare_side(i, j):
        if j in (8, 9): return mul(belt, 1.0 if j == 8 else 0.88)
        if j > 9: return mul(stripe_px(i, j), 0.9)
        return mul(skin_px(i, j), 0.92)
    def torso_front(i, j):
        if j <= 1 and 2 <= i <= 5:                                              # V neck showing skin
            if j == 0 or i in (3, 4): return skin_l if j == 0 else skin_d
            return trim
        if j == 0 or (j == 1 and i in (0, 1, 6, 7)): return trim                # neck/shoulder trim
        if j in (8, 9):                                                         # belt
            if j == 8 and i in (3, 4): return C(212, 178, 84)
            if j == 9 and i in (3, 4): return C(150, 120, 52)
            return mul(belt, 1.1 if j == 8 else 0.9)
        if j > 9: return cloth(tun2 if i % 4 else mul(tun2, 0.9), i, j)         # tunic skirt below the belt
        if i in (0, 7): return mul(cloth(tun, i, j), 0.92)
        return cloth(tun, i, j)
    def torso_back(i, j):
        if j in (8, 9): return mul(belt, 1.0 if j == 8 else 0.88)
        if j == 0: return trim
        if i in (3, 4) and j in (1, 2, 3, 4, 5, 6, 7, 10, 11): return mul(cloth(tun, i, j), 0.9)   # back centre seam
        return cloth(tun if j < 8 else tun2, i, j)
    def torso_side(i, j):
        if j in (8, 9): return mul(belt, 1.0 if j == 8 else 0.88)
        return mul(cloth(tun if j < 8 else tun2, i, j), 0.9)
    if bare:
        S.box(16, 16, 8, 12, 4, lambda i, j: skin_l, lambda i, j: mul(tun2, 0.8), bare_side, bare_front, bare_side, bare_back)
    else:
        S.box(16, 16, 8, 12, 4, lambda i, j: trim, lambda i, j: mul(tun2, 0.8), torso_side, torso_front, torso_side, torso_back)

    # ---------------- right arm (left mirrored): sleeve, cuff, glove/leather
    sleeve = p.get("sleeve")
    def arm(i, j):
        if sleeve is not None:                                                  # short sleeve, bare forearm
            return mul(cloth(tun, i, j), 1.0 - 0.07 * (i == 0 or i == 3)) if j <= sleeve else skin_px(i, j)
        if j <= 1: return trim if j == 0 else cloth(tun, i, j)
        if j <= 7: return mul(cloth(tun, i, j), 1.0 - 0.07 * (i == 0 or i == 3))
        if j == 8: return trim                                                  # sleeve cuff
        if j in (9, 10): return mul(belt, 1.15) if j == 9 else mul(belt, 0.95)  # leather bracer/glove
        return skin_px(i, j)
    def bare_arm(i, j):                                                         # bare arm: light biceps, dark inner side
        b = skin_px(i, j)
        if j in (2, 3, 4) and i in (1, 2): return mul(b, 1.06)
        return mul(b, 0.92) if i in (0, 3) else b
    if bare:
        S.box(40, 16, 4, 12, 4, lambda i, j: skin_l, lambda i, j: skin_d, bare_arm, bare_arm, bare_arm, bare_arm)
    else:
        S.box(40, 16, 4, 12, 4, lambda i, j: trim, lambda i, j: skin_d, arm, arm, arm, arm)

    # ---------------- right leg: trousers, wrapped boots
    def leg(i, j):
        if stripes and j <= 7: return mul(stripe_px(i, j), 1.0 - 0.06 * (i == 0))     # vertically striped trousers (Celt)
        if j <= 6: return mul(cloth(pants, i, j), 1.0 - 0.06 * (i == 0))
        if j == 7: return mul(pants, 0.82)
        if j == 8: return mul(boots, 1.35)                                       # folded boot top
        if j in (9, 10): return mul(boots, 1.0 if (i + j) % 2 else 0.88)
        return mul(boots, 0.7)                                                   # sole
    S.box(0, 16, 4, 12, 4, lambda i, j: mul(pants, 0.9), lambda i, j: mul(boots, 0.6), leg, leg, leg, leg)

    os.makedirs(os.path.dirname(path), exist_ok=True)
    S.img.save(path)
    return S.img


# ---------------------------------------------------------------- each unit's profile
def P(**k): return k

PROFILES = {
    "monk": P(skin="light", hair="grey", hair_style="bald", beard="long", tunic=C(232, 226, 206), tunic2=C(204, 196, 172), pants=C(222, 214, 192),
              boots=C(96, 70, 44), belt=C(176, 62, 40), trim=C(190, 52, 40), eyes="blue"),
    "militia": P(skin="light", hair="brown", hair_style="short", beard="stache", tunic=C(168, 150, 112), pants=C(92, 72, 52)),
    "man_at_arms": P(skin="fair", hair="dark_brown", hair_style="short", beard="none", tunic=C(150, 60, 56), pants=C(70, 62, 58), trim=C(214, 190, 120)),
    "spearman": P(skin="tan", hair="black", hair_style="mop", beard="none", tunic=C(120, 128, 76), pants=C(96, 76, 54)),
    "long_swordsman": P(skin="light", hair="auburn", hair_style="short", beard="full", tunic=C(60, 82, 138), pants=C(70, 64, 60), trim=C(220, 210, 170)),
    "pikeman": P(skin="fair", hair="blond", hair_style="short", beard="none", tunic=C(140, 112, 60), pants=C(84, 66, 48)),
    "archer": P(skin="light", hair="brown", hair_style="mop", beard="none", tunic=C(86, 120, 70), pants=C(98, 78, 54)),
    "longbowman": P(skin="fair", hair="red", hair_style="long", beard="full", tunic=C(52, 100, 70), pants=C(84, 66, 46), trim=C(190, 170, 90)),
    "elite_longbowman": P(skin="fair", hair="red", hair_style="long", beard="full", tunic=C(40, 112, 76), pants=C(70, 58, 44), trim=C(224, 190, 90), eyes="blue"),
    "throwing_axeman": P(skin="fair", hair="blond", hair_style="long", beard="stache", tunic=C(52, 76, 150), pants=C(90, 70, 50), trim=C(216, 200, 150), eyes="blue"),
    "elite_throwing_axeman": P(skin="fair", hair="blond", hair_style="long", beard="stache", tunic=C(40, 62, 160), pants=C(80, 64, 48), trim=C(230, 210, 130), eyes="blue"),
    "chu_ko_nu": P(skin="light", hair="black", hair_style="short", beard="stache", tunic=C(214, 204, 172), pants=C(214, 204, 172), trim=C(40, 92, 168)),
    "elite_chu_ko_nu": P(skin="light", hair="black", hair_style="short", beard="goatee", tunic=C(28, 70, 140), pants=C(222, 212, 176), trim=C(240, 200, 80)),
    "highlander": P(skin="fair", hair="red", hair_style="braid", beard="full", tunic=C(186, 38, 44), pants=C(58, 112, 62), belt=C(96, 62, 34), trim=C(120, 82, 46), eyes="blue", sleeve=3),
    "woad_raider": P(skin="fair", hair="auburn", hair_style="long", beard="stache", tunic=C(60, 140, 96), pants=C(96, 72, 46), trim=C(70, 110, 190), eyes="blue",
                     bare=True, stripes=C(52, 86, 172)),
    "elite_woad_raider": P(skin="fair", hair="auburn", hair_style="long", beard="stache", tunic=C(44, 124, 82), pants=C(84, 62, 40), trim=C(230, 200, 100), eyes="blue",
                           bare=True, stripes=C(44, 76, 164)),
    "raider": P(skin="fair", hair="brown", hair_style="long", beard="full", tunic=C(120, 96, 60), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "axe_raider": P(skin="fair", hair="brown", hair_style="long", beard="full", tunic=C(104, 92, 64), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "bearded_axeman": P(skin="fair", hair="auburn", hair_style="long", beard="full", tunic=C(80, 96, 80), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "great_axeman": P(skin="fair", hair="auburn", hair_style="long", beard="full", tunic=C(56, 96, 92), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "hirdman": P(skin="fair", hair="blond", hair_style="long", beard="full", tunic=C(40, 110, 98), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "norse_bowman": P(skin="fair", hair="blond", hair_style="long", beard="full", tunic=C(130, 110, 66), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "hird_bowman": P(skin="fair", hair="brown", hair_style="long", beard="full", tunic=C(90, 108, 70), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "marksman_of_the_hird": P(skin="fair", hair="auburn", hair_style="long", beard="full", tunic=C(48, 110, 98), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "berserk": P(skin="fair", hair="brown", hair_style="long", beard="full", tunic=C(120, 60, 50), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "elite_berserk": P(skin="fair", hair="dark_brown", hair_style="long", beard="full", tunic=C(110, 40, 40), pants=C(86, 70, 52), belt=C(110, 76, 44), trim=C(176, 176, 184), eyes="blue"),
    "varangian_guard": P(skin="fair", hair="brown", hair_style="short", beard="full", tunic=C(44, 90, 166), pants=C(110, 86, 60), belt=C(120, 84, 50), trim=C(170, 170, 178)),
    "elite_varangian_guard": P(skin="fair", hair="brown", hair_style="short", beard="full", tunic=C(30, 66, 140), pants=C(100, 78, 54), belt=C(190, 150, 60), trim=C(226, 190, 80)),
    "war_engineer": P(skin="olive", hair="black", hair_style="short", beard="none", tunic=C(160, 52, 44), pants=C(70, 66, 60), belt=C(120, 84, 50), trim=C(226, 190, 80)),
    "cataphract": P(skin="olive", hair="black", hair_style="short", beard="full", tunic=C(102, 52, 128), pants=C(70, 50, 70), trim=C(222, 190, 80)),
    "elite_cataphract": P(skin="olive", hair="black", hair_style="short", beard="full", tunic=C(116, 44, 146), pants=C(64, 44, 74), trim=C(236, 200, 70)),
    "mangudai": P(skin="tan", hair="black", hair_style="braid", beard="stache", tunic=C(52, 124, 140), pants=C(96, 70, 46), trim=C(210, 180, 100)),
    "elite_mangudai": P(skin="tan", hair="black", hair_style="braid", beard="stache", tunic=C(36, 138, 160), pants=C(84, 60, 40), trim=C(230, 190, 90)),
    "light_cavalry": P(skin="tan", hair="dark_brown", hair_style="short", beard="stache", tunic=C(150, 100, 56), pants=C(100, 78, 56)),
    "cavalier": P(skin="light", hair="brown", hair_style="short", beard="none", tunic=C(120, 44, 52), pants=C(70, 58, 54), trim=C(214, 190, 120)),
    "skirmisher": P(skin="light", hair="brown", hair_style="mop", beard="none", tunic=C(120, 100, 70), pants=C(90, 74, 52)),
    "scout_cavalry": P(skin="light", hair="brown", hair_style="short", beard="none", tunic=C(138, 112, 70), pants=C(94, 74, 54)),
    "pillager": P(skin="fair", hair="dark_brown", hair_style="short", beard="goatee", tunic=C(126, 84, 56), pants=C(80, 66, 54)),
    "elite_skirmisher": P(skin="tan", hair="black", hair_style="mop", beard="stache", tunic=C(100, 90, 54), pants=C(80, 66, 46), trim=C(190, 160, 80)),
    "cavalry_archer": P(skin="tan", hair="black", hair_style="short", beard="stache", tunic=C(112, 56, 46), pants=C(90, 70, 48)),
    "mounted_crossbowman": P(skin="light", hair="brown", hair_style="short", beard="goatee", tunic=C(110, 74, 50), pants=C(80, 62, 48)),
    "heavy_mounted_crossbowman": P(skin="light", hair="brown", hair_style="short", beard="full", tunic=C(96, 60, 40), pants=C(70, 54, 42), trim=C(214, 184, 96)),
    "knight": P(skin="fair", hair="blond", hair_style="short", beard="none", tunic=C(70, 80, 130), pants=C(72, 66, 62), trim=C(220, 205, 150)),
    "camel_rider": P(skin="olive", hair="black", hair_style="short", beard="full", tunic=C(190, 150, 70), pants=C(170, 140, 90), trim=C(80, 120, 90)),
    "smoke_bomber": P(skin="tan", hair="black", hair_style="braid", beard="full", tunic=C(52, 54, 60), pants=C(40, 40, 46), trim=C(196, 96, 40)),
    "carnyx_player": P(skin="light", hair="red", hair_style="mop", beard="full", tunic=C(44, 120, 84), pants=C(120, 84, 52), trim=C(214, 176, 80)),
    "oriflamme_bearer": P(skin="fair", hair="brown", hair_style="short", beard="stache", tunic=C(176, 40, 40), pants=C(226, 214, 190), trim=C(230, 190, 80)),
    "scara": P(skin="fair", hair="brown", hair_style="short", beard="stache", tunic=C(42, 79, 160), pants=C(214, 206, 190), trim=C(222, 180, 70)),
    "royal_saiones": P(skin="fair", hair="brown", hair_style="short", beard="full", tunic=C(170, 40, 40), pants=C(220, 214, 200), trim=C(222, 180, 70)),
    "steppe_lancer": P(skin="tan", hair="black", hair_style="braid", beard="none", tunic=C(150, 70, 44), pants=C(88, 64, 44), trim=C(216, 176, 80)),
    "two_handed_swordsman": P(skin="light", hair="dark_brown", hair_style="long", beard="full", tunic=C(96, 84, 74), pants=C(64, 56, 52), trim=C(180, 150, 90)),
    "champion": P(skin="fair", hair="grey", hair_style="short", beard="full", tunic=C(120, 36, 40), pants=C(60, 52, 50), trim=C(236, 200, 90)),
    "fire_lancer": P(skin="light", hair="black", hair_style="short", beard="none", tunic=C(40, 86, 150), pants=C(40, 58, 96), trim=C(170, 120, 70)),
    "elite_fire_lancer": P(skin="light", hair="black", hair_style="short", beard="stache", tunic=C(26, 62, 122), pants=C(34, 48, 84), trim=C(214, 176, 80)),
    "halberdier": P(skin="light", hair="grey", hair_style="short", beard="stache", tunic=C(92, 104, 84), pants=C(72, 64, 54), trim=C(200, 180, 120)),
    "arbalester": P(skin="fair", hair="grey", hair_style="short", beard="goatee", tunic=C(100, 66, 44), pants=C(70, 58, 48), trim=C(200, 170, 100)),
    "heavy_cavalry_archer": P(skin="tan", hair="black", hair_style="short", beard="stache", tunic=C(122, 46, 40), pants=C(80, 60, 44), trim=C(224, 180, 80)),
    "huskarl": P(skin="light", hair="brown", hair_style="short", beard="full", tunic=C(40, 84, 160), pants=C(224, 224, 230), belt=C(120, 84, 50), trim=C(220, 220, 228)),
    "taiko_drummer": P(skin="tan", hair="black", hair_style="short", beard="none", tunic=C(30, 38, 70), pants=C(30, 38, 70), belt=C(30, 30, 34), trim=C(140, 36, 52)),
    "ninja": P(skin="tan", hair="black", hair_style="short", beard="none", tunic=C(44, 48, 62), pants=C(34, 38, 52), belt=C(60, 74, 110), trim=C(70, 86, 128)),
    "elite_ninja": P(skin="tan", hair="black", hair_style="short", beard="none", tunic=C(30, 32, 44), pants=C(26, 28, 40), belt=C(150, 30, 46), trim=C(210, 170, 70)),
    "samurai": P(skin="light", hair="black", hair_style="short", beard="none", tunic=C(60, 60, 70), pants=C(32, 34, 46), belt=C(40, 40, 46), trim=C(176, 40, 48)),
    "elite_samurai": P(skin="light", hair="black", hair_style="short", beard="stache", tunic=C(52, 52, 62), pants=C(28, 30, 42), belt=C(190, 150, 60), trim=C(226, 190, 80)),
    "elite_huskarl": P(skin="light", hair="brown", hair_style="short", beard="full", tunic=C(30, 66, 140), pants=C(214, 214, 222), belt=C(190, 150, 60), trim=C(226, 190, 80)),
    "huo_hu_gunner": P(skin="light", hair="black", hair_style="short", beard="none", tunic=C(98, 100, 106), pants=C(88, 90, 96), belt=C(176, 60, 44), trim=C(176, 60, 44)),
    "ashigaru": P(skin="tan", hair="black", hair_style="short", beard="none", tunic=C(40, 40, 46), pants=C(34, 36, 42), belt=C(110, 56, 48), trim=C(138, 34, 52)),
    "rocket_soldier": P(skin="olive", hair="black", hair_style="short", beard="full", tunic=C(138, 40, 36), pants=C(54, 44, 40), belt=C(40, 30, 24), trim=C(226, 190, 90)),
    "paladin": P(skin="fair", hair="grey", hair_style="short", beard="full", tunic=C(56, 66, 124), pants=C(64, 62, 62), trim=C(240, 214, 120), eyes="blue"),
    "hussar": P(skin="light", hair="dark_brown", hair_style="short", beard="stache", tunic=C(54, 92, 80), pants=C(110, 90, 66), trim=C(224, 186, 90)),
    "heavy_camel_rider": P(skin="brown", hair="black", hair_style="short", beard="full", tunic=C(180, 120, 56), pants=C(160, 130, 84), trim=C(60, 130, 100)),
    "elite_steppe_lancer": P(skin="tan", hair="black", hair_style="braid", beard="stache", tunic=C(160, 56, 36), pants=C(80, 56, 40), trim=C(236, 190, 80)),
}


def doll(skin_img, scale=8):
    """Front view of a person from the skin (head, body, 2 arms, 2 legs) for preview."""
    def crop(x, y, w, h): return skin_img.crop((x, y, x + w, y + h))
    out = Image.new("RGBA", (16, 32), (0, 0, 0, 0))
    out.paste(crop(8, 8, 8, 8), (4, 0)); out.paste(crop(20, 20, 8, 12), (4, 8))
    arm = crop(44, 20, 4, 12)
    out.paste(arm, (0, 8)); out.paste(arm.transpose(Image.FLIP_LEFT_RIGHT), (12, 8))
    leg = crop(4, 20, 4, 12)
    out.paste(leg, (4, 20)); out.paste(leg.transpose(Image.FLIP_LEFT_RIGHT), (8, 20))
    return out.resize((16 * scale, 32 * scale), Image.NEAREST)


def preview(path, ids=None):
    ids = ids or list(PROFILES)
    cols = 8
    rows = (len(ids) + cols - 1) // cols
    sheet = Image.new("RGBA", (cols * 112, rows * 280), (46, 52, 60, 255))
    for n, i in enumerate(ids):
        im = make_unit_skin("/tmp/_s.png", PROFILES[i])
        d = doll(im, 6)
        sheet.paste(d, ((n % cols) * 112 + 8, (n // cols) * 280 + 40), d)
    sheet.save(path)
