"""Taiko Drummer armour textures (64x32, vanilla humanoid armour UV), drawn texel by texel from the user's reference sheet
(black hair + crimson hachimaki, indigo sleeveless hanten with cream tomoe mon on the back, round taiko drum with red tomoe hung on the chest
by a red/black rope, black sash, bare arms with black wrist wraps, baggy indigo trousers tied with rope, black leg wraps + straw sandals).
Run: python3 gen_taiko_armor.py -> writes ../../art_override/taiko_drummer_layer_{1,2}.png (+ empty _overlay files, see apply_overrides.py)"""
from PIL import Image
import os
HERE = os.path.dirname(os.path.abspath(__file__))
IND = (32, 40, 74, 255); IND_L = (46, 58, 100, 255); IND_D = (22, 27, 52, 255)
BLK = (28, 28, 32, 255); BLK_L = (52, 52, 58, 255); BLK_D = (16, 16, 20, 255)
HAIR = (30, 30, 34, 255); HAIR_L = (54, 54, 60, 255)
RED = (156, 34, 52, 255); RED_D = (104, 22, 38, 255); CREAM = (236, 222, 186, 255); CREAM_D = (196, 178, 140, 255)
WOOD = (128, 82, 46, 255); WOOD_D = (88, 54, 30, 255); WOOD_L = (160, 108, 62, 255)
STRAW = (196, 164, 106, 255); STRAW_D = (150, 122, 72, 255)


def tex(): return Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def face(im, x, y, w, h, fn):
    for j in range(h):
        for i in range(w):
            c = fn(i, j)
            if c is not None: im.putpixel((x + i, y + j), c)


# ---------------------------------------------------------------- head: black hair + crimson hachimaki
def hair(i, j): return HAIR_L if (i * 3 + j) % 5 == 0 else HAIR


def band(i, j): return RED_D if j == 4 else (RED if i % 4 else RED_D)      # rows 3-4


def head_top(i, j): return hair(i, j)


def head_front(i, j):
    if j <= 2: return hair(i, j)
    if j in (3, 4): return CREAM if (j == 3 and i in (3, 4)) else band(i, j)     # cloth knot patch in front
    return None


def head_back(i, j):
    if j <= 2: return hair(i, j)
    if j in (3, 4): return band(i, j)
    if j >= 5 and i in (3, 4): return RED if j < 7 else RED_D              # tied tails
    return hair(i, j)


def head_side(back_edge_left):
    def f(i, j):
        if j <= 2: return hair(i, j)
        if j in (3, 4): return band(i, j)
        back = (i <= 3) if back_edge_left else (i >= 4)
        return hair(i, j) if back else None
    return f


# ---------------------------------------------------------------- hanten + drum
def hanten(i, j, s=0): return IND_L if (i * 2 + j + s) % 7 == 0 else (IND_D if (i + j * 3 + s) % 9 == 0 else IND)


def rope(i, j): return RED if (i + j) % 2 else BLK


def body_front(i, j):
    if j <= 2:                                                   # collar + shoulder ropes
        if (i, j) in ((1, 0), (2, 1), (3, 2), (6, 0), (5, 1), (4, 2)): return rope(i, j)
        if i in (3, 4) and j <= 1: return None                   # bare chest V
        return hanten(i, j)
    if 3 <= j <= 9:
        dx = (i - 2.4) / 2.7; dy = (j - 6.0) / 3.6
        r2 = dx * dx + dy * dy
        if r2 <= 1.0:                                            # drum skin
            if r2 > 0.62: return CREAM_D if (i + j) % 2 else CREAM
            if (i, j) in ((2, 5), (3, 5), (3, 6), (2, 7), (1, 6), (2, 6)) and (i, j) != (2, 6): return CREAM
            return RED
        if i >= 4 and 3 <= j <= 9 and abs(j - 6.0) <= 3.3 - 0.15 * (i - 4) * (i - 4):   # barrel side
            if i == 4 or i == 7: return WOOD_D
            return WOOD_L if (i == 5 and j % 2) else (CREAM if (i == 6 and j in (4, 8)) else WOOD)
        if i in (3, 4, 5) and j in (3, 9) and r2 > 1.0 and False: return None
        if (i + j) % 4 == 0 and 4 <= i <= 6: return rope(i, j)
        return hanten(i, j, 1)
    if j == 10: return BLK
    return hanten(i, j, 2) if j == 11 and i % 2 else IND_D


def body_back(i, j):
    if j == 0: return IND_D
    if (i, j) in ((3, 2), (4, 2), (3, 3), (4, 3)):                # cream tomoe mon
        return BLK if (i, j) in ((4, 2), (3, 3)) else CREAM
    if j in (7, 8): return BLK if j == 8 else BLK_L              # sash
    if j == 11: return IND_D if i % 2 else IND
    return hanten(i, j, 3)


def body_side(i, j):
    if j in (7, 8): return BLK if j == 8 else BLK_L
    if j >= 10: return IND_D
    return hanten(i, j, 5)


def arm(i, j):
    if j <= 1: return IND if j == 0 else IND_D                    # sleeveless: just the shoulder edge
    if j <= 5: return None                                        # bare arm (skin shows through)
    if j <= 10:                                                   # black wrist wrap with cream lacing
        if (i + j) % 3 == 0 and j in (7, 9): return STRAW
        return BLK_L if j % 2 else BLK
    return None


def boot(i, j):                                                   # lower 5 rows: black leg wraps + straw sandal
    if j < 7: return None
    if j in (7, 8, 9):
        if (i + j) % 4 == 0: return STRAW_D
        return BLK_L if j % 2 else BLK
    if j == 10: return BLK_D
    return STRAW if (i + j) % 2 else STRAW_D


def layer1():
    im = tex()
    face(im, 8, 0, 8, 8, head_top)
    face(im, 0, 8, 8, 8, head_side(True)); face(im, 16, 8, 8, 8, head_side(False))
    face(im, 8, 8, 8, 8, head_front); face(im, 24, 8, 8, 8, head_back)
    face(im, 20, 16, 8, 4, lambda i, j: IND_D); face(im, 28, 16, 8, 4, lambda i, j: IND_D)
    face(im, 20, 20, 8, 12, body_front); face(im, 32, 20, 8, 12, body_back)
    face(im, 16, 20, 4, 12, body_side); face(im, 28, 20, 4, 12, body_side)
    face(im, 44, 16, 4, 4, lambda i, j: IND)
    for x in (40, 44, 48, 52): face(im, x, 20, 4, 12, arm)
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, boot)
    return im


# ---------------------------------------------------------------- layer 2: baggy indigo trousers with rope ties, black waist
def pants(i, j):
    if j == 0: return BLK
    if j == 6: return STRAW if i % 2 else STRAW_D                 # rope tie at the shin
    return hanten(i, j, 4)


def layer2():
    im = tex()
    face(im, 4, 16, 4, 4, lambda i, j: BLK_D)
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, lambda i, j: pants(i, j) if j < 7 else None)
    def waist(i, j):
        if j == 0: return BLK
        if j == 1: return CREAM if i in (3, 4) else BLK_L          # sash knot
        return hanten(i, j, 6)
    for (x, w) in ((20, 8), (32, 8), (16, 4), (28, 4)):
        face(im, x, 20, w, 12, lambda i, j: waist(i, j) if j < 4 else None)
    return im


if __name__ == "__main__":
    OUT = os.path.join(HERE, "..", "..", "art_override")
    l1, l2 = layer1(), layer2()
    for k, im in (("1", l1), ("2", l2)):
        im.save(os.path.join(HERE, "taiko_drummer_layer_%s.png" % k))
        im.save(os.path.join(OUT, "taiko_drummer_layer_%s.png" % k))
        tex().save(os.path.join(OUT, "taiko_drummer_layer_%s_overlay.png" % k))
    big = Image.new("RGBA", (1024, 256), (70, 80, 90, 255))
    big.alpha_composite(l1.resize((512, 256), Image.NEAREST), (0, 0)); big.alpha_composite(l2.resize((512, 256), Image.NEAREST), (512, 0))
    big.save(os.path.join(HERE, "preview_big.png"))
