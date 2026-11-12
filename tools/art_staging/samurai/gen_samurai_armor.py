"""Samurai armour textures (64x32, vanilla humanoid armour UV) drawn texel by texel, palette taken from the user's AI sheet.
The AI sheet did not follow the UV template, so layer_1 / layer_2 are generated here. Run: python3 gen_samurai_armor.py"""
from PIL import Image
import os
HERE = os.path.dirname(os.path.abspath(__file__))
BLK = (28, 28, 34, 255); BLK2 = (44, 44, 52, 255); IRON = (62, 62, 72, 255); IRON_L = (92, 94, 106, 255)
STEEL = (142, 148, 158, 255); STEEL_D = (96, 100, 110, 255)
RED = (140, 26, 34, 255); RED_D = (92, 16, 24, 255); GOLD = (212, 167, 44, 255); GOLD_D = (138, 106, 26, 255)
CLOTH = (32, 34, 46, 255); CLOTH_L = (44, 47, 62, 255); CORD = (232, 223, 200, 255)


def tex(): return Image.new("RGBA", (64, 32), (0, 0, 0, 0))


def rect(im, x, y, w, h, c):
    for j in range(h):
        for i in range(w): im.putpixel((x + i, y + j), c)


def face(im, x, y, w, h, fn):
    for j in range(h):
        for i in range(w):
            c = fn(i, j)
            if c is not None: im.putpixel((x + i, y + j), c)


ELITE = False


def lace(j, a=None, b=None):
    if ELITE: return GOLD if j % 3 == 2 else (RED if j % 2 == 0 else RED_D)       # Elite: gold lacing row every third row
    a = a or RED; b = b or RED_D
    return a if j % 2 == 0 else b


# ---------- helmet (kabuto): top(8,0) bottom(16,0) right(0,8) front(8,8) left(16,8) back(24,8), each 8x8
def dome(i, j):                      # bowl with rivet grid
    return IRON_L if (i % 2 == 1 and j % 2 == 1) else IRON


def helm_side(i, j):
    if j <= 3: return dome(i, j)
    if j == 4: return GOLD if True else None
    return lace(j - 5) if j < 8 else GOLD_D


def helm_front(i, j):
    if j <= 3:
        crescent = {(3, 1), (4, 1), (2, 2), (5, 2), (1, 2), (6, 2)}
        if (i, j) in crescent or (j == 0 and i in (3, 4)) and False: return GOLD
        return dome(i, j)
    if j == 4: return GOLD if i in (0, 7) else STEEL_D          # brow plate
    if j == 5 and i in (3, 4): return STEEL                       # nasal ridge
    if i in (0, 1, 6, 7): return lace(j) if j < 8 else RED_D      # cheek guards (fukigaeshi) laced red
    return None                                                   # face stays visible


def helm_back(i, j):
    if j <= 3: return dome(i, j)
    return GOLD if j == 4 else lace(j)


def layer1():
    im = tex()
    face(im, 8, 0, 8, 8, lambda i, j: dome(i, j) if (i, j) != (3, 3) and (i, j) != (4, 3) else GOLD)
    face(im, 0, 8, 8, 8, helm_side); face(im, 16, 8, 8, 8, helm_side)
    face(im, 8, 8, 8, 8, helm_front); face(im, 24, 8, 8, 8, helm_back)
    # crescent crest (maedate) over the dome front
    for (i, j) in [(1, 1), (2, 2), (3, 3), (4, 3), (5, 2), (6, 1)]: im.putpixel((8 + i, 8 + j), GOLD)
    im.putpixel((8 + 0, 8 + 0), GOLD_D); im.putpixel((8 + 7, 8 + 0), GOLD_D)

    # ---------- body (do): top(20,16 8x4) bottom(28,16) right(16,20 4x12) front(20,20 8x12) left(28,20) back(32,20)
    def do_front(i, j, back=False):
        if i in (0, 7) and j >= 2: return GOLD_D if j % 3 == 2 else GOLD
        if j <= 1: return CLOTH if i not in (2, 5) else RED_D           # shoulder straps / collar
        if j == 2: return BLK2 if i not in (3, 4) else GOLD             # collar plate
        if j in (3, 6, 9): return BLK                                   # lacquered plate rows
        if j == 11: return CORD if (i % 2 == 0) else RED_D              # hem with cord knots
        if j == 10: return GOLD_D
        return lace(j)
    face(im, 20, 16, 8, 4, lambda i, j: BLK); face(im, 28, 16, 8, 4, lambda i, j: BLK)
    face(im, 20, 20, 8, 12, do_front); face(im, 32, 20, 8, 12, lambda i, j: do_front(i, j, True) if not (j == 4 and i in (3, 4)) else GOLD)
    side = lambda i, j: (GOLD if j == 2 else BLK if j in (3, 6, 9) else CLOTH if j <= 1 else GOLD_D if j == 10 else (RED_D if j == 11 else lace(j)))
    face(im, 16, 20, 4, 12, side); face(im, 28, 20, 4, 12, side)

    # ---------- arms (sode + kote): top(44,16 4x4) bottom(48,16) right(40,20 4x12) front(44,20) left(48,20) back(52,20)
    def arm(i, j):
        if j == 0: return GOLD
        if j <= 4: return BLK if j in (2,) else lace(j)                # layered shoulder plate
        if j == 5: return GOLD_D
        if j <= 8: return CLOTH if (i + j) % 3 else CLOTH_L            # cloth sleeve
        if j == 9: return RED
        return STEEL if i % 2 == 0 else STEEL_D                         # iron vambrace / glove
    face(im, 44, 16, 4, 4, lambda i, j: BLK); face(im, 48, 16, 4, 4, lambda i, j: None)
    for x in (40, 44, 48, 52): face(im, x, 20, 4, 12, arm)

    # ---------- boots (suneate): right leg origin (0,16): top(4,16) bottom(8,16) right(0,20) front(4,20) left(8,20) back(12,20)
    def shin(i, j):
        if j < 7: return None
        if j == 7: return RED
        if j <= 10: return STEEL if i in (1, 2) else STEEL_D
        return BLK                                                      # sandal
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, shin)
    return im


def layer2():
    im = tex()
    # leggings: hakama with laced thigh guards (kusazuri), legs origin (0,16) same faces as above
    def leg(i, j):
        if j <= 3: return lace(j) if i not in (0,) else GOLD_D           # laced thigh plate
        if j == 4: return GOLD_D
        return CLOTH if (i + j // 2) % 2 else CLOTH_L                    # pleated hakama
    for x in (0, 4, 8, 12): face(im, x, 20, 4, 12, leg)
    face(im, 4, 16, 4, 4, lambda i, j: BLK)
    # waist: belt row + hakama, body box faces
    def waist(i, j):
        if j == 0: return BLK
        if j == 1: return GOLD if i in (3, 4) else BLK2
        return CLOTH if (i + j // 2) % 2 else CLOTH_L
    face(im, 20, 20, 8, 12, waist); face(im, 32, 20, 8, 12, waist)
    face(im, 16, 20, 4, 12, waist); face(im, 28, 20, 4, 12, waist)
    return im


def build(elite):
    global ELITE
    ELITE = elite
    return layer1(), layer2()


if __name__ == "__main__":
    OUT = os.path.join(HERE, "..", "..", "art_override")
    for name, elite in (("samurai", False), ("elite_samurai", True)):
        l1, l2 = build(elite)
        for k, im in (("1", l1), ("2", l2)):
            im.save(os.path.join(HERE, "%s_layer_%s.png" % (name, k)))
            im.save(os.path.join(OUT, "%s_layer_%s.png" % (name, k)))                       # base carries the colours; apply_overrides merges it into the overlay
            tex().save(os.path.join(OUT, "%s_layer_%s_overlay.png" % (name, k)))           # empty overlay (merge target)
    l1, l2 = build(False)
    for n, im in (("layer_1", l1), ("layer_2", l2)):
        bg = Image.new("RGBA", (64 * 8, 32 * 8), (70, 80, 90, 255)); bg.alpha_composite(im.resize((512, 256), Image.NEAREST)); bg.save(os.path.join(HERE, "preview_%s.png" % n))
