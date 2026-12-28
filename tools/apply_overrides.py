#!/usr/bin/env python3
"""Override script-generated images with hand drawn / AI pixel art in tools/art_override/ (runs LAST in build_all).
File name = texture name in textures/item (e.g. cataphract_sword.png) or textures/models/armor (names with '_layer_').
Armour layers: the base layer (_layer_N) is MULTIPLIED by dye colour in game (grey 215 is standard), _overlay is not. If an override base is colourful
(mean saturation > 20) merge base + overlay into the overlay and leave the base transparent, so colours aren't multiplied wrong.
Source images keep natural size (16/32/40...), upscaled by integer factor (nearest) to >= 64 px (item) / >= 128x64 (armour)."""
import math, os
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
SRC = os.path.join(HERE, "art_override")
TEX = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures")
ITEM, ARMOR = os.path.join(TEX, "item"), os.path.join(TEX, "models", "armor")
def load(f):
    return Image.open(os.path.join(SRC, f)).convert("RGBA")


def colourful(im):
    px = [p[:3] for p in im.getdata() if p[3] > 0]
    return bool(px) and sum(max(p) - min(p) for p in px) / len(px) > 20


if os.path.isdir(SRC):
    files = sorted(f for f in os.listdir(SRC) if f.endswith(".png") and not f.startswith("portrait_"))   # portrait_*: used by gen_unit_icons.py
    merged = {}   # overlay name -> merged image ; base name -> transparent image
    for f in files:
        if "_layer_" in f and not f.endswith("_overlay.png") and f[:-4] + "_overlay.png" in files and colourful(load(f)):
            base, ov = load(f), load(f[:-4] + "_overlay.png")
            base.alpha_composite(ov)
            merged[f[:-4] + "_overlay.png"] = base
            merged[f] = Image.new("RGBA", base.size, (0, 0, 0, 0))
    for f in files:
        im = merged.get(f) or load(f)
        if f.startswith("entity_"):      # entity_ship.png -> textures/entity/ship.png (ship atlas, size kept)
            k = 1
            dst = os.path.join(TEX, "entity", f[len("entity_"):])
        elif "_layer_" in f:
            k = max(1, math.ceil(128 / im.width)) if im.width < 128 else 1
            dst = os.path.join(ARMOR, f)
        else:
            if im.width != im.height:
                raise SystemExit(f"art_override/{f}: item phải là ảnh vuông, hiện {im.size}")
            k = max(1, math.ceil(64 / im.width)) if im.width < 64 else 1
            dst = os.path.join(ITEM, f)
        if not os.path.exists(dst):
            raise SystemExit(f"art_override/{f}: không có texture gốc tương ứng ({dst})")
        if k > 1:
            im = im.resize((im.width * k, im.height * k), Image.NEAREST)
        im.save(dst)
        print("override", f, im.size)
