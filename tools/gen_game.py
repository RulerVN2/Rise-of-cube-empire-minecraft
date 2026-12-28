#!/usr/bin/env python3
"""Game: Wild Boar, Deer, Wild Elephant. Generates: Java models (client/GameModels.java), entity textures, lang, loot tables,
spawn egg model, biome modifier spawn. Preview 3D: python3 tools/gen_game.py --preview out.png"""
import json, math, os, random, sys
import numpy as np
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
ASSETS = os.path.join(RES, "assets", "aoe2")
DATA = os.path.join(RES, "data")
JAVA = os.path.join(HERE, "..", "src", "main", "java", "com", "aoe2mod", "client", "GameModels.java")


def P(name, box, pos=(0, 0, 0), rot=(0, 0, 0), role="body", parent=None, uv=None):
    return dict(name=name, box=box, pos=pos, rot=rot, role=role, parent=parent, uv=uv or name)


# ----------------------------------------------------------------------------------------------------------
# Model description (pixel units, y axis down, ground at y=24, head facing -z). Box sizes are integers.
def legs4(role, uv, y, xs, zh, zf, upper, lower, lw, lowrot_h=0.0, foot=None):
    """4 legs: upper part (main, rotated by QuadrupedModel) + lower (child); optional foot (wider box)."""
    out = []
    uw, uh, ud = upper
    lw_, lh, ld = lower
    for side, sx in (("right", -xs), ("left", xs)):
        for pos, z in (("hind", zh), ("front", zf)):
            n = f"{side}_{pos}_leg"
            out.append(P(n, (-uw / 2, 0, -ud / 2, uw, uh, ud), (sx, y, z), role="leg", uv="leg"))
            lower_rot = (lowrot_h if pos == "hind" else 0.0, 0, 0)
            out.append(P(f"{side}_{pos}_lower", (-lw_ / 2, 0, -ld / 2, lw_, lh, ld), (0, uh, 0), lower_rot, role="lower", parent=n, uv="lower"))
            if foot:
                fw, fh, fd = foot
                out.append(P(f"{side}_{pos}_foot", (-fw / 2, 0, -fd / 2, fw, fh, fd), (0, lh, 0), role="foot", parent=f"{side}_{pos}_lower", uv="foot"))
    return out


KINDS = {
    "boar": dict(tex=(64, 64), scale=1.0, parts=[
        P("body", (-3.5, -4, -6.5, 7, 8, 13), (0, 15, 0), role="body"),
        P("hump", (-3, -3, -3, 6, 3, 6), (0, -3, -2.5), role="hump", parent="body"),
        P("mane", (-1, -2, -7, 2, 2, 12), (0, -5, 0), role="mane", parent="body"),
        P("tail", (-0.5, 0, 0, 1, 4, 1), (0, -3, 6.5), (0.5, 0, 0), role="mane", parent="body"),
        P("head", (-3, -3, -6, 6, 6, 6), (0, 14.5, -6.5), role="head"),
        P("brow", (-3, -1, -3, 6, 1, 3), (0, -3, -3.5), role="head", parent="head"),
        P("jowl", (-2.5, 0, -4, 5, 2, 4), (0, 2.5, -2), role="mane", parent="head"),
        P("snout", (-1.5, 0, -3, 3, 3, 3), (0, 0, -6), role="snout", parent="head"),
        P("tusk_l", (-0.5, -3, -0.5, 1, 3, 1), (2, 2.5, -7.5), (0.2, 0, -0.1), role="tusk", parent="head", uv="tusk"),
        P("tusk_r", (-0.5, -3, -0.5, 1, 3, 1), (-2, 2.5, -7.5), (0.2, 0, 0.1), role="tusk", parent="head", uv="tusk"),
        P("tip_l", (-0.5, -2, -0.5, 1, 2, 1), (0, -3, 0), (0.0, 0, 0.55), role="tusktip", parent="tusk_l", uv="tip"),
        P("tip_r", (-0.5, -2, -0.5, 1, 2, 1), (0, -3, 0), (0.0, 0, -0.55), role="tusktip", parent="tusk_r", uv="tip"),
        P("ear_l", (-1, -3, -0.5, 2, 3, 1), (2.5, -3, -1.5), (0, 0, 0.35), role="ear", parent="head"),
        P("ear_r", (-1, -3, -0.5, 2, 3, 1), (-2.5, -3, -1.5), (0, 0, -0.35), role="ear", parent="head", uv="ear_l"),
    ] + legs4("leg", "leg", 19, 2.3, 4.5, -4, (3, 3, 3), (2, 2, 2), 0)),
    "deer": dict(tex=(64, 64), scale=1.0, parts=[
        P("body", (-3, -3.5, -7, 6, 7, 14), (0, 9.5, 0), role="body"),
        P("chest", (-2.5, -3, -3, 5, 6, 3), (0, 0, -7), role="chest", parent="body"),
        P("tail", (-1, 0, 0, 2, 3, 2), (0, -3, 7), (-0.3, 0, 0), role="tail", parent="body"),
        P("neck", (-1.5, -9, -1.5, 3, 10, 3), (0, 6, -6.5), (0.45, 0, 0), role="neck"),
        P("head", (-2, -2.5, -6, 4, 5, 6), (0, -2, -10.5), role="head"),
        P("nose", (-1, -0.5, -1, 2, 2, 1), (0, 0, -6), role="nose", parent="head"),
        P("ear_l", (0, -3, -1, 1, 3, 2), (2, -2.5, -1), (0, 0, 0.6), role="ear", parent="head"),
        P("ear_r", (-1, -3, -1, 1, 3, 2), (-2, -2.5, -1), (0, 0, -0.6), role="ear", parent="head"),
        P("antler_l", (-0.5, -8, -0.5, 1, 8, 1), (1, -2.5, -1.5), (0, 0, 0.35), role="antler", parent="head", uv="antler"),
        P("antler_r", (-0.5, -8, -0.5, 1, 8, 1), (-1, -2.5, -1.5), (0, 0, -0.35), role="antler", parent="head", uv="antler"),
        P("tine_l", (-0.5, -4, -0.5, 1, 4, 1), (0, -5, 0), (0.6, 0, 0), role="antler", parent="antler_l", uv="tine"),
        P("tine_r", (-0.5, -4, -0.5, 1, 4, 1), (0, -5, 0), (0.6, 0, 0), role="antler", parent="antler_r", uv="tine"),
        P("tine2_l", (-0.5, -3, -0.5, 1, 3, 1), (0, -2, 0), (-0.55, 0, 0), role="antler", parent="antler_l", uv="tine2"),
        P("tine2_r", (-0.5, -3, -0.5, 1, 3, 1), (0, -2, 0), (-0.55, 0, 0), role="antler", parent="antler_r", uv="tine2"),
    ] + legs4("leg", "leg", 13, 1.8, 5.3, -5.3, (2, 5, 2), (1, 6, 1), 0, lowrot_h=-0.18)),
    "elephant": dict(tex=(128, 128), scale=1.5, parts=[
        P("body", (-8, -8, -12, 16, 16, 24), (0, 2, 0), role="body"),
        P("tail", (-1, 0, 0, 2, 9, 1), (0, -5, 12), (0.15, 0, 0), role="trunk", parent="body"),
        P("tuft", (-1.5, 0, -0.5, 3, 3, 2), (0, 9, 0), role="tuft", parent="tail"),
        P("head", (-5, -5, -8, 10, 10, 8), (0, 1, -12), role="head"),
        P("forehead", (-4, -2, -3, 8, 2, 5), (0, -5, -4), role="head", parent="head"),
        P("ear_l", (0, 0, 0, 1, 12, 12), (5.5, -4, -5), (0, 0.3, 0.0), role="ear", parent="head"),
        P("ear_r", (-1, 0, 0, 1, 12, 12), (-5.5, -4, -5), (0, -0.3, 0.0), role="ear", parent="head"),
        P("trunk1", (-3, 0, -2.5, 6, 6, 5), (0, 1, -8), role="trunk", parent="head"),
        P("trunk2", (-2.5, 0, -2, 5, 6, 4), (0, 6, 0), (0.04, 0, 0), role="trunk", parent="trunk1"),
        P("trunk3", (-2, 0, -2, 4, 5, 4), (0, 6, 0), (0.08, 0, 0), role="trunk", parent="trunk2"),
        P("tip", (-2, 0, -2, 4, 2, 4), (0, 5, 0), (0.12, 0, 0), role="tip", parent="trunk3"),
        P("tusk_l", (-1, 0, -1, 2, 7, 2), (4, 3, -8), (-0.2, 0, 0), role="tusk", parent="head", uv="tusk"),
        P("tusk_r", (-1, 0, -1, 2, 7, 2), (-4, 3, -8), (-0.2, 0, 0), role="tusk", parent="head", uv="tusk"),
        P("tusktip_l", (-0.5, 0, -0.5, 1, 3, 1), (0, 7, 0), (-0.25, 0, 0), role="tusktip", parent="tusk_l", uv="tusktip"),
        P("tusktip_r", (-0.5, 0, -0.5, 1, 3, 1), (0, 7, 0), (-0.25, 0, 0), role="tusktip", parent="tusk_r", uv="tusktip"),
    ] + legs4("leg", "leg", 10, 5, 7.5, -7.5, (7, 9, 7), (6, 2, 6), 0, foot=(7, 3, 7))),
}

PALETTE = {  # role -> (base, dark, light)
    "boar": {"body": ((98, 74, 56), (66, 48, 38), (134, 106, 80)), "hump": ((88, 66, 50), (60, 44, 34), (118, 92, 70)),
             "mane": ((50, 38, 30), (30, 22, 18), (82, 64, 50)),
             "head": ((104, 78, 60), (70, 52, 40), (140, 110, 84)), "snout": ((156, 116, 104), (112, 80, 72), (186, 146, 132)),
             "tusk": ((238, 228, 202), (190, 176, 142), (254, 248, 232)), "tusktip": ((250, 244, 226), (210, 200, 170), (255, 252, 240)),
             "ear": ((72, 54, 42), (46, 34, 28), (150, 104, 94)),
             "leg": ((84, 62, 48), (52, 38, 30), (110, 84, 64)), "lower": ((52, 38, 30), (30, 22, 18), (72, 54, 42))},
    "deer": {"body": ((166, 118, 72), (120, 80, 46), (232, 210, 178)), "chest": ((190, 142, 92), (140, 98, 58), (238, 220, 192)),
             "neck": ((174, 126, 78), (126, 88, 50), (238, 220, 190)),
             "head": ((174, 126, 80), (126, 88, 50), (232, 212, 180)), "ear": ((150, 104, 62), (104, 70, 40), (226, 168, 150)),
             "tail": ((242, 238, 228), (214, 208, 194), (254, 252, 246)), "nose": ((48, 36, 32), (30, 22, 20), (74, 58, 52)),
             "antler": ((200, 180, 138), (122, 96, 66), (236, 222, 188)),
             "leg": ((158, 110, 66), (110, 76, 44), (200, 160, 112)), "lower": ((130, 92, 56), (88, 60, 36), (170, 130, 90))},
    "elephant": {"body": ((122, 118, 120), (92, 86, 90), (150, 146, 148)), "hump": ((122, 118, 120), (92, 86, 90), (150, 146, 148)),
                 "head": ((124, 120, 122), (94, 88, 92), (152, 148, 150)),
                 "ear": ((118, 114, 116), (92, 86, 90), (146, 140, 142)), "trunk": ((118, 114, 116), (88, 82, 86), (146, 142, 144)),
                 "tip": ((150, 126, 130), (112, 90, 96), (190, 156, 160)), "tuft": ((58, 54, 56), (36, 32, 34), (84, 78, 80)),
                 "tusk": ((238, 228, 200), (186, 170, 134), (252, 246, 228)), "tusktip": ((252, 248, 232), (220, 210, 182), (255, 254, 246)),
                 "leg": ((118, 114, 116), (88, 82, 86), (146, 142, 144)), "lower": ((112, 108, 110), (84, 78, 82), (140, 136, 138)),
                 "foot": ((116, 108, 108), (86, 76, 74), (150, 132, 122))},
}


def jnum(v):
    return ("%s" % round(float(v), 4)).rstrip("0").rstrip(".") + "F" if float(v) != int(v) else "%d.0F" % int(v)


# ----------------------------------------------------------------------------------------------------------
# UV layout (shelf packer): each uv group has size (2d+2w) x (d+h)
def pack(kind):
    spec = KINDS[kind]
    W, H = spec["tex"]
    groups = {}
    for p in spec["parts"]:
        w, h, d = p["box"][3:]
        groups.setdefault(p["uv"], (int(2 * d + 2 * w), int(d + h)))
    order = sorted(groups.items(), key=lambda kv: -kv[1][1])
    uv, x, y, rowh = {}, 0, 0, 0
    for g, (gw, gh) in order:
        if x + gw > W:
            x, y, rowh = 0, y + rowh, 0
        assert y + gh <= H, (kind, g)
        uv[g] = (x, y); x += gw; rowh = max(rowh, gh)
    return uv


def hash01(a, b, c=0):
    return ((a * 73856093) ^ (b * 19349663) ^ (c * 83492791)) % 1000 / 1000.0


def shade(c, k):
    return tuple(max(0, min(255, int(x * k))) for x in c[:3])


def mixc(a, b, t):
    return tuple(int(a[i] * (1 - t) + b[i] * t) for i in range(3))


SIDE_LIGHT = {"front": 1.0, "back": 0.86, "west": 0.94, "east": 0.9}


def paint_box(img, kind, p, u, v, seed):
    x0, y0, z0, w, h, d = p["box"]; w, h, d = int(w), int(h), int(d)
    role, name = p["role"], p["name"]
    base, dark, light = PALETTE[kind][role]
    faces = {"top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d), "west": (u, v + d, d, h), "front": (u + d, v + d, w, h),
             "east": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h)}
    fur = not (kind == "elephant") and role not in ("tusk", "tusktip", "antler", "nose", "snout")
    for fname, (fu, fv, fw, fh) in faces.items():
        for j in range(fh):
            t = j / max(1, fh - 1)
            for i in range(fw):
                n1 = hash01(fu + i, fv + j, seed)
                n2 = hash01((fu + i) // 2, (fv + j) // 2, seed + 5)
                if fname == "top":
                    c = shade(base, 1.10)
                    if kind in ("boar",) and role in ("body", "hump", "head"):
                        c = mixc(c, dark, 0.35)           # dark back
                elif fname == "bottom":
                    c = light if kind == "deer" and role in ("body", "chest", "neck", "head") else shade(dark, 1.05)
                else:
                    c = base
                    if kind == "deer" and role in ("body", "chest", "neck", "head"):
                        k = max(0.0, (t - 0.45) / 0.55) ** 1.4
                        c = mixc(base, light, k)
                    elif kind == "boar" and role in ("body", "hump"):
                        c = mixc(base, light, 0.25 * t) if t > 0.55 else mixc(base, dark, 0.2 * (1 - t))
                    elif kind == "elephant":
                        c = mixc(base, light, 0.3 * (1 - t)) if role not in ("leg", "lower", "foot") else mixc(base, dark, 0.25 * t)
                    elif role in ("leg", "lower"):
                        c = mixc(base, dark, 0.45 * t)
                    c = shade(c, SIDE_LIGHT[fname])
                    if j == fh - 1 and role not in ("leg", "lower", "foot"):
                        c = shade(c, 0.86)                  # bottom AO
                    if j == 0:
                        c = shade(c, 1.07)
                    if i in (0, fw - 1) and fw > 3:
                        c = shade(c, 0.94)
                amp = 16 if fur else 11
                streak = 0.0
                if fur and fname not in ("top", "bottom"):
                    streak = (hash01(fu + i, 777, seed) - 0.5) * 14      # vertical fur stripes
                s = (n1 - 0.5) * amp + (n2 - 0.5) * 8 + streak
                c = tuple(max(0, min(255, int(k + s))) for k in c)
                if kind == "elephant" and fname not in ("top", "bottom") and role in ("body", "leg", "lower", "trunk", "head", "hump"):
                    band = hash01(j, (fu + i) // 7, seed + 21)
                    if band > 0.72:
                        c = mixc(c, (150, 130, 128), 0.28)   # grey brown streaks
                    elif band < 0.2:
                        c = shade(c, 0.86)
                    if j % 5 == 3 and n1 > 0.5:
                        c = shade(c, 0.88)
                img.putpixel((fu + i, fv + j), c + (255,))
    detail(img, kind, p, faces, seed)


def px_(img, x, y, c):
    img.putpixel((x, y), tuple(c[:3]) + (255,))


def detail(img, kind, p, faces, seed):
    role, name = p["role"], p["name"]
    base, dark, light = PALETTE[kind][role]
    fu, fv, fw, fh = faces["front"]
    tu, tv, tw, th = faces["top"]
    w, h, d = int(p["box"][3]), int(p["box"][4]), int(p["box"][5])
    # ---------------- BOAR
    if kind == "boar":
        if name == "head":
            ey = fv + 2
            for ex in (fu + 1, fu + fw - 2):
                px_(img, ex, ey, (20, 14, 12)); px_(img, ex, ey - 1, (60, 44, 34))
            for i in range(fw):                               # light cheek band + dark forehead stripe
                px_(img, fu + i, fv + fh - 1, shade(light, 0.95)); px_(img, fu + i, fv + fh - 2, shade(light, 0.85))
            px_(img, fu + fw // 2 - 1, fv, dark); px_(img, fu + fw // 2, fv, dark); px_(img, fu + fw // 2, fv + 1, dark)
        if name == "snout":
            for j in range(fh):
                for i in range(fw):
                    px_(img, fu + i, fv + j, (172, 128, 116) if j < fh - 1 else (140, 100, 90))
            px_(img, fu, fv + 1, (50, 30, 30)); px_(img, fu + fw - 1, fv + 1, (50, 30, 30))
            px_(img, fu + 1, fv, (196, 156, 142))
        if name == "mane":
            for j in range(th):
                for i in range(tw):
                    px_(img, tu + i, tv + j, dark if (i + j) % 2 == 0 else shade(base, 1.2))
        if name in ("body", "hump"):                         # mottled grey fur
            for _ in range(10):
                i, j = int(hash01(_, seed, 1) * (fw - 1)), int(hash01(_, seed, 2) * (fh - 1))
                px_(img, fu + i, fv + j, shade(light, 1.05))
        if name in ("tusk_l", "tusk_r"):
            for j in range(fh):
                for i in range(fw):
                    px_(img, fu + i, fv + j, mixc(dark, light, 1 - j / max(1, fh - 1)))
    # ---------------- DEER
    if kind == "deer":
        if name == "body":
            for i in range(0, w):                              # white spots along the back
                for j in range(0, d):
                    if hash01(i, j, seed + 9) > 0.80:
                        px_(img, tu + i, tv + j, (236, 214, 176))
            bu, bv, bw, bh = faces["back"]
            for j in range(bh):                               # white rump patch
                for i in range(bw):
                    if (i - bw / 2 + 0.5) ** 2 / (bw / 2.2) ** 2 + (j - bh / 2 + 0.5) ** 2 / (bh / 2.0) ** 2 < 1:
                        px_(img, bu + i, bv + j, (240, 232, 214))
            eu, ev, ew, eh = faces["east"]
            wu, wv, ww, wh = faces["west"]
            for (fx, fy, fw_) in ((eu, ev, ew), (wu, wv, ww)):
                for _ in range(7):
                    i, j = int(hash01(_, seed, 3) * (fw_ - 1)), int(hash01(_, seed, 4) * (eh * 0.6))
                    px_(img, fx + i, fy + j, (236, 214, 176))
        if name == "head":
            ey = fv + 2
            for ex in (fu, fu + fw - 1):
                px_(img, ex, ey, (24, 18, 16)); px_(img, ex, ey - 1, (236, 224, 200))
            for j in range(fh):                               # dark nose stripe down the face
                px_(img, fu + fw // 2 - (1 if fw > 3 else 0), fv + j, shade(base, 0.82))
            for i in range(fw):
                px_(img, fu + i, fv + fh - 1, (236, 224, 200))
            for face in ("west", "east"):                     # dark eye streak to the nose
                a, b, c_, d_ = faces[face]
                for i in range(c_):
                    px_(img, a + i, b + 2, shade(base, 0.7))
                px_(img, a + 2, b + 1, (236, 224, 200))
        if name == "neck":
            a, b, c_, d_ = faces["front"]
            for j in range(d_):
                for i in range(c_):
                    px_(img, a + i, b + j, mixc((232, 214, 184), (176, 130, 84), min(1, j / max(1, d_) * 0.9)))
            for i in range(tw):
                for j in range(th):
                    px_(img, tu + i, tv + j, shade(base, 0.72))
        if name in ("ear_l", "ear_r"):
            for face in ("front", "back"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        px_(img, a + i, b + j, (232, 176, 160) if j < d_ - 1 else (90, 60, 40))
        if name in ("antler_l", "antler_r", "tine_l", "tine_r", "tine2_l", "tine2_r"):
            for face in ("front", "back", "west", "east"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        px_(img, a + i, b + j, mixc(dark, light, j / max(1, d_ - 1)))
        if name == "tail":
            for face in ("front", "back", "west", "east"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        px_(img, a + i, b + j, (244, 240, 230) if j > 0 else (150, 106, 64))
    # ---------------- ELEPHANT
    if kind == "elephant":
        if name == "head":
            ey = fv + 4
            for ex in (fu, fu + fw - 1):
                px_(img, ex, ey, (16, 12, 14)); px_(img, ex, ey - 1, shade(base, 0.7)); px_(img, ex + (1 if ex < fu + fw // 2 else -1), ey, shade(base, 0.8))
                px_(img, ex, ey + 1, (200, 190, 196))
            for i in range(fw):
                px_(img, fu + i, fv + 3, shade(base, 0.78))   # forehead wrinkles
            for face in ("west", "east"):
                a, b, c_, d_ = faces[face]
                px_(img, a + c_ - 3, b + 5, (16, 12, 14)); px_(img, a + c_ - 3, b + 4, shade(base, 0.7))
        if name in ("ear_l", "ear_r"):
            for face in ("west", "east"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        edge = min(i, c_ - 1 - i, j, d_ - 1 - j)
                        col = mixc((138, 132, 134), (118, 112, 114), min(1, j / d_))
                        if edge == 0:
                            col = (92, 86, 90)
                        elif (i * 3 + j * 2) % 7 == 0 and edge > 1:
                            col = (104, 98, 102)             # ear veins
                        px_(img, a + i, b + j, col)
        if name in ("tusk_l", "tusk_r", "tusktip_l", "tusktip_r"):
            for face in ("front", "back", "west", "east", "top", "bottom"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        t = (j / max(1, d_ - 1)) if face in ("west", "east", "front", "back") else 0.5
                        px_(img, a + i, b + j, mixc((206, 190, 150), (252, 246, 226), (i + j) / max(1, c_ + d_)) if face in ("top", "bottom") else mixc(base, dark, 0.35 * (1 - t) if name.startswith("tusk_") else 0.0))
        if name in ("trunk1", "trunk2", "trunk3"):
            for face in ("front", "back", "west", "east"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        k = 0.80 if j % 2 == 0 else 1.0
                        r, g, bb = img.getpixel((a + i, b + j))[:3]
                        px_(img, a + i, b + j, shade((r, g, bb), k))
        if name == "tip":
            a, b, c_, d_ = faces["bottom"]
            for j in range(d_):
                for i in range(c_):
                    px_(img, a + i, b + j, (84, 52, 56) if (i, j) in ((0, 1), (2, 1), (c_ - 1, 1)) else (140, 100, 106))
        if name in ("right_hind_foot", "left_hind_foot", "right_front_foot", "left_front_foot"):
            for face in ("front", "west", "east", "back"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        px_(img, a + i, b + j, (150, 130, 112) if j < d_ - 1 else (204, 196, 176))
            a, b, c_, d_ = faces["front"]
            for i in (1, 3, 5):
                px_(img, a + i, b + d_ - 1, (230, 224, 206)); px_(img, a + i, b + d_ - 2, (210, 202, 184))
        if name in ("right_hind_lower", "left_hind_lower", "right_front_lower", "left_front_lower"):
            pass
        if name in ("right_hind_leg", "left_hind_leg", "right_front_leg", "left_front_leg"):
            for face in ("west", "east", "front"):           # skin wrinkle swirls on legs
                a, b, c_, d_ = faces[face]
                cx, cy = c_ // 2, d_ // 2 - 1
                for k in range(0, 10):
                    ring = k // 2 + 1
                    for (dx, dy) in ((ring, 0), (0, ring), (-ring, 0), (0, -ring)):
                        x_, y_ = cx + dx, cy + dy + (k % 2)
                        if 0 <= x_ < c_ and 1 <= y_ < d_ - 1:
                            px_(img, a + x_, b + y_, shade(base, 0.78))
        if name == "body":
            for face in ("west", "east"):
                a, b, c_, d_ = faces[face]
                for _ in range(14):
                    i, j = int(hash01(_, seed, 11) * (c_ - 1)), int(hash01(_, seed, 12) * (d_ - 1))
                    px_(img, a + i, b + j, shade(base, 0.85))
        if name == "tuft":
            for face in ("front", "back", "west", "east"):
                a, b, c_, d_ = faces[face]
                for j in range(d_):
                    for i in range(c_):
                        px_(img, a + i, b + j, (60, 56, 58) if (i + j) % 2 == 0 else (38, 34, 36))
    # shared legs/claws for boar & deer: dark hooves
    if role == "lower" and kind in ("boar", "deer"):
        for face in ("front", "back", "west", "east"):
            a, b, c_, d_ = faces[face]
            for j in range(d_ - 1, d_):
                for i in range(c_):
                    px_(img, a + i, b + j, (28, 22, 18))
    if role == "leg" and kind == "deer":
        pass


def make_texture(kind):
    spec = KINDS[kind]
    img = Image.new("RGBA", spec["tex"], (0, 0, 0, 0))
    uv = pack(kind)
    done = set()
    for idx, p in enumerate(spec["parts"]):
        key = p["uv"]
        if key in done and key not in ("ear_l",):
            continue
        done.add(key)
        paint_box(img, kind, p, uv[key][0], uv[key][1], idx)
    return img, uv


# ----------------------------------------------------------------------------------------------------------
# Java
def java_layer(kind, uv):
    spec = KINDS[kind]
    out = [f"    public static LayerDefinition create{kind.capitalize()}() {{",
           "        MeshDefinition mesh = new MeshDefinition();",
           "        PartDefinition root = mesh.getRoot();"]
    for p in spec["parts"]:
        x, y, z, w, h, d = p["box"]; px, py, pz = p["pos"]; rx, ry, rz = p["rot"]
        u, v = uv[p["uv"]]
        parent = "root" if not p["parent"] else "p_" + p["parent"]
        pose = f"PartPose.offsetAndRotation({jnum(px)}, {jnum(py)}, {jnum(pz)}, {jnum(rx)}, {jnum(ry)}, {jnum(rz)})"
        out.append(f"        PartDefinition p_{p['name']} = {parent}.addOrReplaceChild(\"{p['name']}\", CubeListBuilder.create()"
                   f".texOffs({u}, {v}).addBox({jnum(x)}, {jnum(y)}, {jnum(z)}, {jnum(w)}, {jnum(h)}, {jnum(d)}), {pose});")
    W, H = spec["tex"]
    out += [f"        return LayerDefinition.create(mesh, {W}, {H});", "    }", ""]
    return "\n".join(out)


def write_java(uvs):
    body = "\n".join(java_layer(k, uvs[k]) for k in KINDS)
    src = f"""package com.aoe2mod.client;

import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.PartPose;

/** AUTO-GENERATED by tools/gen_game.py - don't edit by hand. Game animal models (boar, deer, elephant). */
public final class GameModels {{
    private GameModels() {{}}

{body}}}
"""
    with open(JAVA, "w", encoding="utf-8") as f:
        f.write(src)


# ----------------------------------------------------------------------------------------------------------
def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, ensure_ascii=False, indent=2); f.write("\n")


ENTITIES = [  # id, kind, EN name, egg colours, meat, amount, hide, spawn (tag, weight, min, max)
    ("wild_boar", "boar", "Wild Boar", (0x5C4836, 0xEEE4CA), ("minecraft:porkchop", 2, 4), None, ("aoe2:boar_biomes", 8, 2, 4)),
    ("deer", "deer", "Deer", (0xA47446, 0xE6D0B0), ("minecraft:beef", 1, 3), (0, 2), ("aoe2:deer_biomes", 10, 2, 5)),
    ("wild_elephant", "elephant", "Wild Elephant", (0x7E7E88, 0xF0E8D0), ("minecraft:beef", 6, 10), (2, 4), ("aoe2:elephant_biomes", 3, 1, 3)),
]

BIOME_TAGS = {
    "boar_biomes": ["#minecraft:is_forest", "#minecraft:is_taiga", "#minecraft:is_jungle", "minecraft:swamp"],
    "deer_biomes": ["#minecraft:is_forest", "#minecraft:is_taiga", "minecraft:plains", "minecraft:sunflower_plains",
                    "minecraft:meadow", "minecraft:savanna"],
    "elephant_biomes": ["#minecraft:is_savanna", "#minecraft:is_jungle"],
}


def loot(meat, hide):
    smelt = {"function": "minecraft:furnace_smelt", "conditions": [{"condition": "minecraft:entity_properties", "entity": "this",
                                                                       "predicate": {"flags": {"is_on_fire": True}}}]}
    pools = [{"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": meat[0], "functions": [
        {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": float(meat[1]), "max": float(meat[2])}, "add": False},
        smelt, {"function": "minecraft:looting_enchant", "count": {"min": 0.0, "max": 1.0}}]}]}]
    if hide:
        pools.append({"rolls": 1.0, "bonus_rolls": 0.0, "entries": [{"type": "minecraft:item", "name": "minecraft:leather", "functions": [
            {"function": "minecraft:set_count", "count": {"type": "minecraft:uniform", "min": float(hide[0]), "max": float(hide[1])}, "add": False}]}]})
    return {"type": "minecraft:entity", "pools": pools}


def main_generate():
    uvs = {}
    for kind in KINDS:
        img, uvs[kind] = make_texture(kind)
        tid = {e[1]: e[0] for e in ENTITIES}[kind]
        os.makedirs(os.path.join(ASSETS, "textures", "entity"), exist_ok=True)
        img.save(os.path.join(ASSETS, "textures", "entity", tid + ".png"))
    write_java(uvs)
    lang_p = os.path.join(ASSETS, "lang", "en_us.json")
    lang = json.load(open(lang_p, encoding="utf-8"))
    for eid, kind, name, egg, meat, hide, spawn in ENTITIES:
        lang[f"entity.aoe2.{eid}"] = name
        lang[f"item.aoe2.{eid}_spawn_egg"] = name + " Spawn Egg"
        wj(os.path.join(ASSETS, "models", "item", f"{eid}_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
        wj(os.path.join(DATA, "aoe2", "loot_tables", "entities", eid + ".json"), loot(meat, hide))
        wj(os.path.join(DATA, "aoe2", "forge", "biome_modifier", "spawn_" + eid + ".json"), {
            "type": "forge:add_spawns", "biomes": "#" + spawn[0],
            "spawners": {"type": f"aoe2:{eid}", "weight": spawn[1], "minCount": spawn[2], "maxCount": spawn[3]}})
    wj(os.path.join(ASSETS, "models", "item", "dummy_target_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
    wj(os.path.join(ASSETS, "models", "item", "villager_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
    for name, values in BIOME_TAGS.items():
        wj(os.path.join(DATA, "aoe2", "tags", "worldgen", "biome", name + ".json"), {"replace": False, "values": values})
    with open(lang_p, "w", encoding="utf-8") as f:
        json.dump(lang, f, ensure_ascii=False, indent=2); f.write("\n")


# ----------------------------------------------------------------------------------------------------------
# Simple 3D preview (z-buffer, surface sampling) to check model shape before running the game.
def rotm(rx, ry, rz):
    cx, sx, cy, sy, cz, sz = math.cos(rx), math.sin(rx), math.cos(ry), math.sin(ry), math.cos(rz), math.sin(rz)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


def world_transforms(kind):
    spec = KINDS[kind]; mats = {}
    for p in spec["parts"]:
        M = np.eye(4); R = rotm(*p["rot"])
        L = np.eye(4); L[:3, :3] = R; L[:3, 3] = p["pos"]
        mats[p["name"]] = (mats[p["parent"]] if p["parent"] else np.eye(4)) @ L
    return mats


def render(kind, img_tex, uv, yaw, pitch, S=10, size=(420, 400), swing=0.0):
    spec = KINDS[kind]; mats = world_transforms(kind)
    W, H = size
    zbuf = np.full((H, W), -1e9); out = np.zeros((H, W, 4), dtype=np.uint8)
    tex = np.array(img_tex)
    cy, sy_, cp, sp = math.cos(yaw), math.sin(yaw), math.cos(pitch), math.sin(pitch)
    for p in spec["parts"]:
        x0, y0, z0, w, h, d = p["box"]; w, h, d = int(w), int(h), int(d)
        u, v = uv[p["uv"]]
        M = mats[p["name"]]
        anc = p
        pm = {q["name"]: q for q in spec["parts"]}
        while anc and not anc["name"].endswith("_leg"):
            anc = pm[anc["parent"]] if anc["parent"] else None
        if swing and anc:
            a = swing * (1 if anc["name"] in ("right_front_leg", "left_hind_leg") else -1)
            piv = mats[anc["name"]][:3, 3]
            Rl = np.eye(4); Rl[:3, :3] = rotm(a, 0, 0)
            T1 = np.eye(4); T1[:3, 3] = piv
            T0 = np.eye(4); T0[:3, 3] = -piv
            M = T1 @ Rl @ T0 @ M
        faces = {  # name: (rect), axis config
            "front": (u + d, v + d, w, h), "back": (u + 2 * d + w, v + d, w, h), "west": (u, v + d, d, h),
            "east": (u + d + w, v + d, d, h), "top": (u + d, v, w, d), "bottom": (u + d + w, v, w, d)}
        step = 1.0 / (S * spec['scale'] * 2.2)
        for name, (fu, fv, fw, fh) in faces.items():
            a = np.arange(0, 1, step / max(fw, 1)) if False else None
            ts = np.arange(0.0, 1.0, step / 1.0)
            for tj in ts if name in ("top", "bottom") else ts:
                pass
            ni, nj = int(max(fw, 1) / step) + 1, int(max(fh, 1) / step) + 1
            I = (np.arange(ni) + 0.5) / ni; J = (np.arange(nj) + 0.5) / nj
            II, JJ = np.meshgrid(I, J)
            tx = fu + np.minimum((II * fw).astype(int), fw - 1); ty = fv + np.minimum((JJ * fh).astype(int), fh - 1)
            if name == "front": pts = np.stack([x0 + w - II * w, y0 + JJ * h, np.full_like(II, z0)], -1)
            elif name == "back": pts = np.stack([x0 + II * w, y0 + JJ * h, np.full_like(II, z0 + d)], -1)
            elif name == "west": pts = np.stack([np.full_like(II, x0), y0 + JJ * h, z0 + II * d], -1)
            elif name == "east": pts = np.stack([np.full_like(II, x0 + w), y0 + JJ * h, z0 + d - II * d], -1)
            elif name == "top": pts = np.stack([x0 + w - II * w, np.full_like(II, y0), z0 + JJ * d], -1)
            else: pts = np.stack([x0 + II * w, np.full_like(II, y0 + h), z0 + JJ * d], -1)
            P4 = np.concatenate([pts.reshape(-1, 3), np.ones((pts.size // 3, 1))], 1) @ M.T
            X, Y, Z = P4[:, 0], 24 - P4[:, 1], -P4[:, 2]               # y up, front = +Z... (head toward -z)
            Xr = X * cy + Z * sy_; Zr = -X * sy_ + Z * cy
            Yr = Y * cp - Zr * sp; Zr2 = Y * sp + Zr * cp
            sxp = (W / 2 + Xr * S * spec["scale"]).astype(int); syp = (H - 30 - Yr * S * spec["scale"]).astype(int)
            col = tex[ty.reshape(-1), tx.reshape(-1)]
            ok = (sxp >= 0) & (sxp < W) & (syp >= 0) & (syp < H) & (col[:, 3] > 0)
            for xx, yy, zz, cc in zip(sxp[ok], syp[ok], Zr2[ok], col[ok]):
                if zz > zbuf[yy, xx]:
                    zbuf[yy, xx] = zz; out[yy, xx] = cc
    return Image.fromarray(out, "RGBA")


def preview(path):
    sheets = []
    for kind in KINDS:
        img, uv = make_texture(kind)
        views = [render(kind, img, uv, math.radians(a), math.radians(18), S=(5 if kind == "elephant" else 11), swing=s)
                 for a, s in ((90, 0.0), (35, 0.0), (-35, 0.5))]
        sheets.append(views)
    W = sum(v.width for v in sheets[0]); H = sum(row[0].height for row in sheets)
    sheet = Image.new("RGBA", (W, H), (134, 190, 120, 255))
    y = 0
    for row in sheets:
        x = 0
        for v in row:
            sheet.alpha_composite(v, (x, y)); x += v.width
        y += row[0].height
    sheet.save(path)


if __name__ == "__main__":
    if len(sys.argv) > 2 and sys.argv[1] == "--preview":
        preview(sys.argv[2])
    else:
        main_generate(); print("ok: game")
