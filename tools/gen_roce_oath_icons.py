#!/usr/bin/env python3
"""Face icons for the Villager armour units (Swordman, Musketeer, Knight, Field Medic), RoN style: the FRONT of the head, scaled to fill 64x64.
The head is the villager's own (face + nose from textures/entities/villager_unit.png) under the armour helmet cubes taken from
unit/modelling/renderers/RoceOath.java (256x256 atlas textures/entities/roce/oath_<unit>.png). Orthographic front view, painter's order by depth.
Run from the repo root: python3 tools/gen_roce_oath_icons.py   (idempotent)"""
import os, re
from PIL import Image
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "src/main/resources/assets/reignofnether/textures")
JAVA = os.path.join(ROOT, "src/main/java/com/solegendary/reignofnether/unit/modelling/renderers/RoceOath.java")
S = 16  # px per model unit

def head_cubes(src, method):
    m = re.search(r"static ModelPart %s\(\).*?root\.addOrReplaceChild\(\"head\",(.*?)PartPose\.offset" % method, src, re.S)
    out = []
    for t in re.finditer(r"texOffs\((\d+), (\d+)\)\.addBox\(([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, ([-\d.]+)F, new CubeDeformation\(([-\d.eE]+)F\)", m.group(1)):
        u, v = int(t.group(1)), int(t.group(2))
        x, y, z, w, h, d, g = (float(t.group(i)) for i in range(3, 10))
        out.append((u, v, x, y, z, w, h, d, g))
    return out

def paint(canvas, tex, u, v, x, y, z, w, h, d, g):
    """Front (-Z) face of a box: UV rect at (u+d, v+d) size w x h."""
    iw, ih = int(round(w)), int(round(h))
    if iw <= 0 or ih <= 0: return
    face = tex.crop((u + int(d), v + int(d), u + int(d) + iw, v + int(d) + ih))
    x0, y0 = x - g, y - g
    px, py = int(round((x0 + 8) * S)), int(round((y0 + 16) * S))
    big = face.resize((int(round((w + 2 * g) * S)), int(round((h + 2 * g) * S))), Image.NEAREST)
    canvas.alpha_composite(big, (px, py))

def make(unit, method, own_head=False):
    src = open(JAVA).read()
    base = Image.open(os.path.join(RES, "entities/villager_unit.png")).convert("RGBA")
    arm = Image.open(os.path.join(RES, "entities/roce/oath_%s.png" % unit)).convert("RGBA")
    canvas = Image.new("RGBA", (20 * S, 32 * S), (0, 0, 0, 0))
    layers = []
    if not own_head:   # Raider / Provoker carry their own Illager head (face and nose are cubes of the model itself)
        layers.append((-4.0, base, (0, 0, -4, -10, -4, 8, 10, 8, 0)))          # villager head front face (box texOffs 0,0)
        layers.append((-6.0, base, (24, 0, -1, -3, -6, 2, 4, 2, 0)))            # nose (head part offset y -2: box y -1..3 -> -3..1)
    for c in head_cubes(src, method):
        layers.append((c[4] - c[8], arm, c))
    for z, tex, c in sorted(layers, key=lambda t: -t[0]):
        paint(canvas, tex, *c)
    bbox = canvas.getbbox()
    icon = canvas.crop(bbox)
    side = max(icon.size)
    sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    sq.alpha_composite(icon, ((side - icon.width) // 2, (side - icon.height) // 2))
    return sq.resize((64, 64), Image.NEAREST)

if __name__ == "__main__":
    for unit, method, out in [("swordman", "swordman", "roce_swordman"), ("musketeer", "musketeer", "roce_musketeer"),
                              ("knight", "knight", "roce_knight"), ("field_medic", "field_medic", "roce_field_medic"),
                              ("rocket_soldier", "rocket_soldier", "roce_rocket_soldier"),
                              ("raider", "raider", "roce_raider"), ("provoker", "provoker", "roce_mounted_crossbowman")]:
        make(unit, method, own_head=unit in ("raider", "provoker")).save(os.path.join(RES, "mobheads", out + ".png"))
        print("wrote", out)
