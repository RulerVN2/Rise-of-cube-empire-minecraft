"""Ninja / Elite Ninja armour textures (64x32, vanilla humanoid armour UV), drawn texel by texel from the user's front/back reference sheets.
Run: python3 gen_ninja_armor.py   -> writes ../../art_override/{ninja,elite_ninja}_layer_{1,2}.png (+ empty _overlay files, see apply_overrides.py)"""
from PIL import Image
import os
HERE = os.path.dirname(os.path.abspath(__file__))
C0 = (57, 62, 68, 255); C1 = (44, 48, 55, 255); C2 = (70, 76, 84, 255); C3 = (33, 36, 42, 255)   # charcoal cloth: base, dark, light, deepest
NAVY = (30, 40, 76, 255); NAVY_L = (46, 62, 108, 255)
BRN = (92, 64, 46, 255); BRN_D = (62, 42, 30, 255); STUD = (170, 176, 184, 255)
STEEL = (120, 128, 142, 255); STEEL_D = (80, 88, 102, 255); STEEL_L = (170, 178, 190, 255)
RED = (150, 22, 52, 255); RED_D = (104, 14, 38, 255); GOLD = (212, 170, 52, 255); GOLD_D = (140, 108, 30, 255)
WRAP = (78, 84, 90, 255); WRAP_D = (58, 63, 70, 255); BLK = (22, 24, 28, 255)
E = False


def tex(): return Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def face(im, x, y, w, h, fn):
    for j in range(h):
        for i in range(w):
            c = fn(i, j)
            if c is not None: im.putpixel((x + i, y + j), c)


def cloth(i, j, seed=0):                                   # charcoal cloth with soft vertical folds
    return C2 if (i * 3 + seed + j // 3) % 5 == 0 else (C1 if (i + seed) % 3 == 0 else C0)


def sash(): return RED if E else NAVY
def sash_l(): return RED_D if E else NAVY_L


# ---------------------------------------------------------------- layer 1
def hood_side(i, j):
    if E and j == 0: return GOLD
    return cloth(i, j, 1) if j < 6 else (C3 if j == 7 else cloth(i, j, 2))


def hood_front(i, j):
    if j == 0: return GOLD if E else C3                          # hood brim
    if j == 1: return C1
    if j == 2: return (GOLD_D if E else C3) if 1 <= i <= 6 else C1   # headband
    if j in (3, 4):                                              # eye slit: transparent (skin shows through)
        return None if 1 <= i <= 6 else (GOLD if E and i in (0, 7) else C1)
    if E and j == 5 and i in (3, 4): return STEEL_L              # steel nose guard
    if j == 5: return C3 if 1 <= i <= 6 else C1
    return C0 if 1 <= i <= 6 else cloth(i, j)                    # face mask + scarf


def hood_back(i, j):
    if j in (3, 4) and 1 <= i <= 6: return C2 if j == 3 else C1  # tied headband
    if j == 3 and i in (3, 4): return C3                         # knot
    if j in (5, 6) and i in (3, 4, 5): return C2 if (i + j) % 2 else C1   # band tails
    return cloth(i, j, 3)


def body_front(i, j):
    if j <= 1: return C3 if i in (3, 4) else cloth(i, j)         # collar opening
    if j <= 6:
        d1 = i == j - 1 or i == j; d2 = i == 7 - (j - 1) or i == 7 - j     # crossed wraps (V)
        if d1 or d2: return C2
        if E and (i + j) % 4 == 0 and j in (2, 3, 4, 5): return STEEL_D
        return cloth(i, j)
    if j in (7, 8):
        if j == 8 and i in (3, 4): return STEEL_L if not E else GOLD   # buckle plate
        if j == 8: return BRN
        return sash() if i % 4 else sash_l()
    if i == 1 and j >= 9: return sash_l()                        # hanging sash tail
    if E and j >= 9 and i in (0, 7): return GOLD_D
    return cloth(i, j, 4)


def body_back(i, j):
    if j <= 8:
        s = i == 7 - j or i == 8 - j                              # sword strap diagonal
        if s and j <= 7: return BRN if i % 2 else BRN_D
        if j in (7, 8):
            if j == 8: return BRN
            return sash() if i % 4 else sash_l()
        return cloth(i, j, 5)
    return cloth(i, j, 6)


def body_side(i, j):
    if j in (7, 8): return BRN if j == 8 else sash()
    return cloth(i, j, 7)


def arm(i, j):
    if j <= 1 and E: return STEEL if (i + j) % 3 else STEEL_L     # elite: steel pauldron plates
    if E and j in (2, 3): return GOLD_D if j == 3 else STEEL_D
    if j <= 5: return cloth(i, j, 8)
    if j <= 9:                                                    # studded leather bracer (steel + gold on elite)
        if E: return GOLD if j in (6, 9) else (STEEL if (i + j) % 2 else STEEL_D)
        return STUD if (i % 2 == 0 and j % 2 == 0) else (BRN if j % 2 else BRN_D)
    return None                                                   # hands stay bare


def boot(i, j):
    if j < 7: return None
    if E and j in (7, 8):
        return GOLD if (j == 7 and i in (0, 3)) else (STEEL if i in (1, 2) else STEEL_D)     # steel greaves
    if j <= 9: return WRAP if (i + j) % 2 else WRAP_D             # leg wraps
    if j == 9: return RED_D
    return BLK


def layer1():
    im = tex()
    face(im, 8, 0, 8, 8, lambda i, j: cloth(i, j, 9))                     # hood top
    face(im, 0, 8, 8, 8, hood_side); face(im, 16, 8, 8, 8, hood_side)
    face(im, 8, 8, 8, 8, hood_front); face(im, 24, 8, 8, 8, hood_back)
    face(im, 20, 16, 8, 4, lambda i, j: C3); face(im, 28, 16, 8, 4, lambda i, j: C3)
    face(im, 20, 20, 8, 12, body_front); face(im, 32, 20, 8, 12, body_back)
    face(im, 16, 20, 4, 12, body_side); face(im, 28, 20, 4, 12, body_side)
    face(im, 44, 16, 4, 4, lambda i, j: STEEL if E else C1)
    for x in (40, 44, 48, 52): face(im, x, 20, 4, 12, arm)
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, boot)
    if E:                                                                  # shuriken bandolier (chest front diagonal)
        for k in range(8):
            im.putpixel((20 + k, 20 + 2 + k // 1 if 2 + k < 9 else 28), BRN if k % 2 else BRN_D) if 2 + k < 9 else None
        for (i, j) in ((2, 3), (4, 5), (6, 7)): im.putpixel((20 + i, 20 + j), STEEL_L)
    return im


# ---------------------------------------------------------------- layer 2 (leggings + waist)
def pants(i, j):
    if j in (7, 8): return None                                  # covered by wraps / greaves (layer 1)
    if j == 9: return C3 if False else cloth(i, j, 2)
    return cloth(i, j, 10 + i // 2) if j != 6 else C3


def layer2():
    im = tex()
    face(im, 4, 16, 4, 4, lambda i, j: C3)
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, lambda i, j: pants(i, j) if j < 7 else None)
    def waist(i, j):
        if j in (0, 1): return sash() if j == 0 else (sash_l() if i % 3 else BRN)
        return cloth(i, j, 11)
    face(im, 20, 20, 8, 12, lambda i, j: waist(i, j) if j < 4 else None); face(im, 32, 20, 8, 12, lambda i, j: waist(i, j) if j < 4 else None)
    face(im, 16, 20, 4, 12, lambda i, j: waist(i, j) if j < 4 else None); face(im, 28, 20, 4, 12, lambda i, j: waist(i, j) if j < 4 else None)
    return im


def build(elite):
    global E
    E = elite
    return layer1(), layer2()


if __name__ == "__main__":
    OUT = os.path.join(HERE, "..", "..", "art_override")
    prev = Image.new("RGBA", (512, 2 * 264), (70, 80, 90, 255))
    for n, (name, elite) in enumerate((("ninja", False), ("elite_ninja", True))):
        l1, l2 = build(elite)
        for k, im in (("1", l1), ("2", l2)):
            im.save(os.path.join(HERE, "%s_layer_%s.png" % (name, k)))
            im.save(os.path.join(OUT, "%s_layer_%s.png" % (name, k)))
            tex().save(os.path.join(OUT, "%s_layer_%s_overlay.png" % (name, k)))
        prev.alpha_composite(l1.resize((256, 128), Image.NEAREST), (0, n * 264))
        prev.alpha_composite(l2.resize((256, 128), Image.NEAREST), (260, n * 264))
        prev.alpha_composite(l1.resize((512, 128), Image.NEAREST).crop((0, 0, 512, 128)), (0, n * 264 + 132)) if False else None
    prev.save(os.path.join(HERE, "preview.png"))
