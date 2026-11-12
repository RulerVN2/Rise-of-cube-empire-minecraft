"""Ashigaru armour textures (64x32, vanilla humanoid armour UV), drawn texel by texel from the user's reference sheet
(steel jingasa with crimson rim + gold mon, black lacquered lamellar cuirass with brown rivets, powder-flask bandolier,
steel greaves over straw wraps, baggy black trousers).
Run: python3 gen_ashigaru_armor.py -> writes ../../art_override/ashigaru_layer_{1,2}.png (+ empty _overlay files, see apply_overrides.py)"""
from PIL import Image
import os
HERE = os.path.dirname(os.path.abspath(__file__))
BLK = (30, 31, 36, 255); BLK_L = (46, 47, 54, 255); BLK_D = (20, 21, 25, 255)       # black lacquer: base, light, deep
RIV = (156, 98, 58, 255); STRAP = (98, 68, 50, 255); STRAP_D = (68, 46, 34, 255)
FLASK = (132, 86, 54, 255); FLASK_D = (92, 58, 38, 255)
SASH = (116, 58, 50, 255); SASH_D = (80, 40, 36, 255)
ST = (98, 108, 120, 255); ST_L = (142, 154, 166, 255); ST_D = (64, 72, 84, 255)    # steel
RIM = (142, 34, 54, 255); RIM_D = (98, 22, 38, 255); GOLD = (216, 174, 60, 255); GOLD_D = (150, 112, 34, 255)
CORD = (196, 162, 106, 255); STRAW = (190, 160, 98, 255); STRAW_D = (146, 120, 70, 255)
CLOTH = (52, 54, 60, 255); CLOTH_L = (68, 70, 78, 255); CLOTH_D = (38, 40, 46, 255)


def tex(): return Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def face(im, x, y, w, h, fn):
    for j in range(h):
        for i in range(w):
            c = fn(i, j)
            if c is not None: im.putpixel((x + i, y + j), c)


# ---------------------------------------------------------------- jingasa (conical hat on the 8x8 head faces)
def cone(i, j, lit):                                           # steel cone body, light streak toward the upper right
    if (i + j) % 7 == 0 and lit: return ST_L
    return ST if (i * 2 + j) % 5 else ST_D if (i + j) % 3 == 0 else ST


def hat_side(i, j):
    if j <= 2: return ST_L if (j == 1 and i in (4, 5)) else (ST if (i + j) % 4 else ST_D)
    if j == 3: return RIM if i % 4 else RIM_D                  # crimson rim
    if j == 4: return BLK_D                                    # shadow under the brim
    if i in (1, 6) and j in (5, 6): return CORD                # chin cord
    if i == 2 and j in (6, 7) or i == 5 and j in (6, 7): return CORD
    return BLK if (i + j) % 3 else BLK_L


def hat_front(i, j):
    if j <= 2: return ST_L if (j == 1 and i in (2, 3)) else (ST if (i + j) % 4 else ST_D)
    if j == 3: return RIM if i % 4 else RIM_D
    if j == 4: return BLK_D if i in (0, 7) else None           # eyes stay free
    if i == 0 or i == 7: return BLK if j < 7 else CORD         # hood edge + cord
    if j == 7 and i in (1, 6): return CORD
    return None                                                # face shows through


def hat_back(i, j):
    if j <= 2: return ST_L if (j == 1 and i in (4, 5)) else (ST if (i + j) % 4 else ST_D)
    if j == 3: return RIM if i % 4 else RIM_D
    if j == 4: return BLK_D
    if j in (5, 6) and i in (3, 4): return CORD                # tied cord
    return CLOTH if (i + j) % 3 else CLOTH_L                  # neck cloth


def hat_top(i, j):
    d = max(abs(i - 3.5), abs(j - 3.5))
    if d < 1.0: return GOLD if (i, j) in ((3, 3), (4, 4)) else RIM_D if False else (GOLD_D if (i + j) % 2 else GOLD)   # gold mon, centre
    if d < 1.6: return RIM
    if d > 3.2: return RIM_D                                   # outer crimson rim
    return ST_L if (i + j) % 6 == 0 else ST


# ---------------------------------------------------------------- cuirass
def lam(i, j, rowoff=0):                                       # black lamellar: 3-row bands, rivet row in the middle
    k = (j + rowoff) % 3
    if k == 0: return BLK_D
    if k == 1: return RIV if i % 2 == 1 else BLK_L
    return BLK if i % 2 else BLK_L


def body_front(i, j):
    if j == 0: return STRAP_D if i in (0, 7) else BLK_D        # collar
    if j == 1: return BLK_D if i in (3, 4) else BLK_L
    if j >= 9: return SASH if (i + j) % 3 else SASH_D          # sash at the waist
    if i == j - 1 and 1 <= j <= 8: return STRAP                # bandolier strap (diagonal)
    if i == j - 2 and 2 <= j <= 8 and j % 2 == 0: return STRAP_D
    for (fx, fy) in ((2, 3), (4, 5), (6, 7)):                  # powder flasks hang from the strap
        if i == fx and fy <= j <= fy + 1: return FLASK_D if j == fy else FLASK
    return lam(i, j)


def body_back(i, j):
    if j >= 9: return SASH if (i + j) % 3 else SASH_D
    if i == 7 - (j - 1) and 1 <= j <= 8: return STRAP          # strap from the other shoulder
    if j == 0: return BLK_D
    return lam(i, j, 1)


def body_side(i, j):
    if j >= 9: return SASH if (i + j) % 3 else SASH_D
    return lam(i, j)


def arm(i, j):
    if j <= 1: return ST_L if (j == 0 and i % 2 == 0) else (ST if (i + j) % 2 else ST_D)    # steel shoulder guard
    if j in (2, 3): return RIV if (j == 2 and i % 2 == 1) else (STRAP if j == 2 else STRAP_D)
    if j <= 6: return CLOTH if (i + j) % 3 else CLOTH_L
    if j <= 9: return STRAP if i % 2 == 0 else STRAP_D       # leather wrap
    return None                                               # hands stay bare


def boot(i, j):                                               # lower 5 rows: greaves + straw wraps + sandals
    if j < 7: return None
    if j == 7: return ST_L if i in (1, 2) else ST
    if j == 8: return ST if i in (1, 2) else ST_D
    if j in (9, 10): return STRAW if (i + j) % 2 else STRAW_D
    return BLK if i % 2 else STRAW_D


def layer1():
    im = tex()
    face(im, 8, 0, 8, 8, hat_top)
    face(im, 0, 8, 8, 8, hat_side); face(im, 16, 8, 8, 8, hat_side)
    face(im, 8, 8, 8, 8, hat_front); face(im, 24, 8, 8, 8, hat_back)
    face(im, 20, 16, 8, 4, lambda i, j: BLK_D); face(im, 28, 16, 8, 4, lambda i, j: BLK_D)
    face(im, 20, 20, 8, 12, body_front); face(im, 32, 20, 8, 12, body_back)
    face(im, 16, 20, 4, 12, body_side); face(im, 28, 20, 4, 12, body_side)
    face(im, 44, 16, 4, 4, lambda i, j: ST)
    for x in (40, 44, 48, 52): face(im, x, 20, 4, 12, arm)
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, boot)
    return im


# ---------------------------------------------------------------- layer 2 (leggings + waist): baggy black trousers
def pants(i, j):
    if j == 0: return CLOTH_L                                    # waistband
    if j == 6: return BLK_D                                      # tie at the shin
    return CLOTH if (i * 2 + j) % 5 else CLOTH_D if j % 2 else CLOTH_L


def layer2():
    im = tex()
    face(im, 4, 16, 4, 4, lambda i, j: BLK_D)
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, lambda i, j: pants(i, j) if j < 7 else None)
    def waist(i, j):
        if j in (0, 1): return SASH if j == 0 else (SASH_D if i % 3 else STRAP)
        return CLOTH if (i + j) % 3 else CLOTH_D
    for (x, w) in ((20, 8), (32, 8), (16, 4), (28, 4)):
        face(im, x, 20, w, 12, lambda i, j: waist(i, j) if j < 4 else None)
    return im


if __name__ == "__main__":
    OUT = os.path.join(HERE, "..", "..", "art_override")
    prev = Image.new("RGBA", (512, 140), (70, 80, 90, 255))
    l1, l2 = layer1(), layer2()
    for k, im in (("1", l1), ("2", l2)):
        im.save(os.path.join(HERE, "ashigaru_layer_%s.png" % k))
        im.save(os.path.join(OUT, "ashigaru_layer_%s.png" % k))
        tex().save(os.path.join(OUT, "ashigaru_layer_%s_overlay.png" % k))
    prev.alpha_composite(l1.resize((256, 128), Image.NEAREST), (0, 0))
    prev.alpha_composite(l2.resize((256, 128), Image.NEAREST), (260, 0))
    prev.save(os.path.join(HERE, "preview.png"))
    big = Image.new("RGBA", (1024, 256), (70, 80, 90, 255))
    big.alpha_composite(l1.resize((512, 256), Image.NEAREST), (0, 0)); big.alpha_composite(l2.resize((512, 256), Image.NEAREST), (512, 0))
    big.save(os.path.join(HERE, "preview_big.png"))
