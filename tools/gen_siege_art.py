#!/usr/bin/env python3
"""Siege visuals: shared texture (textures/entity/siege.png, 128x216), client/SiegeModels.java (shapes of 9 models),
32x32 icons (textures/gui/unit/<id>.png) built from the 3D models, and projectile items (siege_boulder / siege_cannonball).
Shape data: siege_tex.py, siege_models.py, siege_render.py. Run after gen_unit_icons.py. Preview: --preview out.png"""
import json, os, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
ROOT = os.path.join(HERE, "..")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2")
TEXTURES = os.path.join(ASSETS, "textures")
JAVA = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "client", "SiegeModels.java")
INK = (28, 22, 18, 255)
REST_POSE = {"swing": (-1.3, 0, 0)}


# id: (upgrade level, max level) -> diamond pips at the bottom left, like soldier icons
TIER = {"capped_ram": (1, False), "siege_ram": (2, True), "onager": (1, False), "siege_onager": (2, True),
        "heavy_scorpion": (1, True), "heavy_rocket_cart": (1, True), "bombard_cannon": (0, False), "heavy_fork_cart": (1, True)}
GOLD = (236, 190, 64, 255)


def icon(m, tex, color):
    """32x32 icon from a 3D model: render 640px then downscale in steps (smooth), ink outline, ground shadow,
    gradient background with a glow, grass ground, upgrade level pips."""
    import siege_render
    from PIL import ImageEnhance, ImageFilter
    big = siege_render.render(m, tex, size=(640, 640), yaw=-38, pitch=22, pose=REST_POSE if m.id in ("mounted_catapult", "onager", "siege_onager") else None)
    big = big.crop(big.getbbox())
    W, H = 29, 25                                             # model frame (inside the 32x32 icon, border left)
    s = min(W / big.width, H / big.height)
    tw, th = max(1, round(big.width * s)), max(1, round(big.height * s))
    cur = big
    while cur.width > tw * 2 or cur.height > th * 2:          # halve in steps: less aliasing than one reduction
        cur = cur.resize((max(tw, cur.width // 2), max(th, cur.height // 2)), Image.LANCZOS)
    sm = cur.resize((tw, th), Image.LANCZOS)
    sm = ImageEnhance.Color(sm).enhance(1.25)
    sm = ImageEnhance.Contrast(sm).enhance(1.12)
    img = Image.new("RGBA", (32, 32))
    d = ImageDraw.Draw(img)
    top = tuple(min(255, int(v * 1.28) + 10) for v in color)
    bot = tuple(int(v * 0.55) for v in color)
    for y in range(32):                                       # gradient background + glow top centre
        t = y / 31
        for x in range(32):
            glow = max(0.0, 1.0 - (((x - 16) / 20.0) ** 2 + ((y - 9) / 16.0) ** 2)) * 0.22
            px = tuple(min(255, int((top[i] * (1 - t) + bot[i] * t) * (1 + glow) + glow * 40)) for i in range(3)) + (255,)
            img.putpixel((x, y), px)
    for y in range(25, 32):                                   # grass ground, darkening
        t = (y - 25) / 6
        d.line([(0, y), (31, y)], fill=(int(86 - 30 * t), int(124 - 40 * t), int(62 - 22 * t), 255))
    d.line([(0, 25), (31, 25)], fill=(120, 160, 86, 255)); d.line([(0, 26), (31, 26)], fill=INK)
    ox, oy = (32 - tw) // 2, min(31 - th, 30 - th + 1)
    sh = Image.new("RGBA", (32, 32), (0, 0, 0, 0))            # elliptic shadow under the wheels
    ImageDraw.Draw(sh).ellipse([ox + 1, 27, ox + tw - 2, 30], fill=(0, 0, 0, 110))
    img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(0.6)))
    layer = Image.new("RGBA", (32, 32), (0, 0, 0, 0)); layer.alpha_composite(sm, (ox, oy))
    edge = layer.getchannel("A").point(lambda v: 255 if v > 96 else 0).filter(ImageFilter.MaxFilter(3))
    ink = Image.new("RGBA", (32, 32), INK); ink.putalpha(edge)
    img.alpha_composite(ink)                                  # ink outline
    img.alpha_composite(layer)
    tier, gold = TIER.get(m.id, (0, False))
    for i in range(tier):
        x, y = 5 + i * 5, 29
        d.polygon([(x, y - 2), (x + 2, y), (x, y + 2), (x - 2, y)], fill=GOLD if gold else (236, 236, 242, 255), outline=INK)
    d.rectangle([0, 0, 31, 31], outline=INK)
    d.rectangle([1, 1, 30, 30], outline=GOLD if gold else (150, 120, 60, 255))
    d.line([(2, 2), (29, 2)], fill=(255, 255, 255, 60))        # light line on the top edge
    return img


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2); f.write("\n")


def main(preview=None):
    from aoe2_sets import SIEGE
    import siege_models, siege_render, siege_tex
    os.makedirs(os.path.join(TEXTURES, "entity"), exist_ok=True)
    os.makedirs(os.path.join(TEXTURES, "gui", "unit"), exist_ok=True)
    os.makedirs(os.path.join(TEXTURES, "item"), exist_ok=True)
    tex = siege_tex.texture()
    tex.save(os.path.join(TEXTURES, "entity", "siege.png"))
    with open(JAVA, "w", encoding="utf-8") as f:
        f.write(siege_render.java_file(siege_models.ALL))
    byid = {m.id: m for m in siege_models.ALL}
    sheet = Image.new("RGBA", (128 * len(SIEGE), 128), (40, 40, 48, 255))
    for i, u in enumerate(SIEGE):
        c = tuple((u["egg"][0] >> s) & 255 for s in (16, 8, 0))
        import gen_unit_icons
        im = gen_unit_icons.make_icon(u["id"], "", c + (255,)) if gen_unit_icons.portrait_for(u["id"]) else icon(byid[u["id"]], tex, c)   # use hand drawn/AI art (portrait_<id>.png) if present instead of the 3D model
        im.save(os.path.join(TEXTURES, "gui", "unit", u["id"] + ".png"))
        sheet.alpha_composite(im.resize((128, 128), Image.NEAREST), (i * 128, 0))
    for nm, fn in (("siege_boulder", siege_tex.item_boulder), ("siege_cannonball", siege_tex.item_cannonball)):
        fn().save(os.path.join(TEXTURES, "item", nm + ".png"))
        wj(os.path.join(ASSETS, "models", "item", nm + ".json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "aoe2:item/" + nm}})
    if preview:
        sheet.save(preview)
    print("ok: siege art")


if __name__ == "__main__":
    main(sys.argv[2] if len(sys.argv) > 2 and sys.argv[1] == "--preview" else None)
