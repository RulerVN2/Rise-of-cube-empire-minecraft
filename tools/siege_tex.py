"""Shared 128x216 siege texture. Regions (rows v): wood 0-63, iron 64-95, rope 96-111, stone 112-127, bronze 128-183, cloth 184-199 (team dyed), black iron 200-215.
Each box takes a whole region as texture so regions must be uniform in every direction."""
import random
from PIL import Image

W, H = 128, 216


def clamp(v):
    return max(0, min(255, int(v)))


def wood(px, rnd):
    pal = [(156, 108, 62), (142, 96, 54), (128, 86, 48), (164, 118, 70), (118, 80, 44)]
    plank_h = 6
    for y in range(64):
        row = y // plank_h
        shift = (row * 37) % 48
        for x in range(W):
            seg = ((x + shift) // 48) + row * 3
            base = pal[(seg * 7 + row) % len(pal)]
            # horizontal grain: noise along y within a plank, stretched along x
            g = ((y * 5 + (x + shift) // 6 * 3 + seg * 11) % 7) - 3
            n = rnd.randint(-5, 5)
            c = tuple(clamp(v + g * 4 + n) for v in base)
            if y % plank_h == plank_h - 1:
                c = tuple(clamp(v * 0.55) for v in base)               # plank gaps
            elif y % plank_h == 0:
                c = tuple(clamp(v * 1.08) for v in base)               # light edge
            if (x + shift) % 48 == 0:
                c = tuple(clamp(v * 0.6) for v in base)                # vertical joints
            if (x + shift) % 48 in (3, 44) and y % plank_h == 2:
                c = (62, 52, 46)                                       # nails
            px[x, y] = c + (255,)


def iron(px, rnd):
    for y in range(64, 96):
        for x in range(W):
            lx, ly = x % 16, (y - 64) % 16
            base = 112 + ((x // 16 + (y - 64) // 16) % 2) * 8
            n = rnd.randint(-5, 5)
            v = base + n - ly // 4 * 3
            c = (v, v + 3, v + 12)
            if lx in (0, 15) or ly in (0, 15):
                c = (62, 66, 76)                                       # plate joints
            elif lx in (1,) or ly in (1,):
                c = (150, 156, 168)                                    # light edges
            if (lx, ly) in ((3, 3), (12, 3), (3, 12), (12, 12)):
                c = (176, 182, 192) if (lx + ly) % 2 else (70, 74, 84)  # rivets
            px[x, y] = tuple(clamp(t) for t in c) + (255,)


def rope(px, rnd):
    pal = [(206, 176, 112), (178, 148, 90), (150, 120, 72)]
    for y in range(96, 112):
        for x in range(W):
            k = ((x + y) // 2 + (y // 4)) % 3
            c = pal[k]
            n = rnd.randint(-6, 6)
            px[x, y] = tuple(clamp(v + n) for v in c) + (255,)


def stone(px, rnd):
    for y in range(112, 128):
        for x in range(W):
            cell = ((x // 5) * 13 + ((y - 112) // 5) * 29) % 5
            base = (118 + cell * 7, 118 + cell * 7, 124 + cell * 6)
            n = rnd.randint(-9, 9)
            c = tuple(clamp(v + n) for v in base)
            if x % 5 == 0 or (y - 112) % 5 == 0:
                c = tuple(clamp(v * 0.72) for v in c)
            px[x, y] = c + (255,)


def bronze(px, rnd):
    for y in range(128, 184):
        for x in range(W):
            t = ((y - 128) % 14) / 13.0                                # horizontal light band like a cylinder
            hl = 1.0 - abs(t - 0.35) * 1.6
            base = (150 + 70 * max(0, hl), 100 + 52 * max(0, hl), 40 + 26 * max(0, hl))
            n = rnd.randint(-6, 6)
            c = tuple(clamp(v + n) for v in base)
            if rnd.random() < 0.018:
                c = (84, 128, 98)                                      # verdigris
            px[x, y] = c + (255,)


def cloth(px, rnd):
    for y in range(184, 200):
        for x in range(W):
            weave = 18 if (x + y) % 2 == 0 else 0
            n = rnd.randint(-5, 5)
            v = 222 - weave + n
            if (y - 184) % 5 == 0:
                v -= 14
            px[x, y] = (clamp(v), clamp(v), clamp(v)) + (255,)


def dark(px, rnd):
    for y in range(200, 216):
        for x in range(W):
            n = rnd.randint(-6, 6)
            v = 52 + n + (4 if (x // 3 + y // 3) % 2 else 0)
            px[x, y] = (clamp(v), clamp(v), clamp(v + 5), 255)


def texture():
    rnd = random.Random(87)
    im = Image.new("RGBA", (W, H), (0, 0, 0, 0))
    px = im.load()
    for f in (wood, iron, rope, stone, bronze, cloth, dark):
        f(px, rnd)
    return im


def item_boulder():
    """16x16 stone sprite (item shown as Mangonel/Onager projectile)."""
    rnd = random.Random(5)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.8
            r = (dx * dx / 40 + dy * dy / 36)
            if r < 1.0:
                sh = 150 - int(dx * 4 + dy * 7) + rnd.randint(-10, 10)
                if r > 0.8:
                    sh -= 30
                if (x * 3 + y * 5) % 11 == 0:
                    sh -= 25
                px[x, y] = (clamp(sh), clamp(sh), clamp(sh + 6), 255)
    return im


def item_cannonball():
    rnd = random.Random(6)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    for y in range(16):
        for x in range(16):
            dx, dy = x - 7.5, y - 7.5
            r = (dx * dx + dy * dy) ** 0.5
            if r < 6.2:
                sh = 62 - int(dx * 3 + dy * 4) + rnd.randint(-4, 4)
                if r > 5.2:
                    sh -= 18
                px[x, y] = (clamp(sh), clamp(sh), clamp(sh + 6), 255)
    for (x, y) in ((4, 4), (5, 3), (4, 5)):
        px[x, y] = (150, 152, 162, 255)                                 # highlight
    return im
