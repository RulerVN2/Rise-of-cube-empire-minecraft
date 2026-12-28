#!/usr/bin/env python3
"""Soldier preview: own skin + armour dyed by player colour (front/back). python3 tools/preview_units.py out.png [hex colour] [id...]"""
import os, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import gen_textures as G, skins

def worn(skin, layers, color, enh):
    out = skin.copy()
    for l in (1, 2):
        T, O = layers[l]
        if enh:
            T, O = G.enhance(T, "t", 0.30, 0.03), G.enhance(O, "o", 0.55, 0.04)
        out.alpha_composite(G.dye(T, O, color))
    return out

def main(path, color=0x2F5FD0, ids=None):
    ids = ids or ["militia", "long_swordsman", "elite_longbowman", "elite_throwing_axeman", "elite_cataphract",
                  "elite_mangudai", "champion", "rocket_soldier"]
    sets = {s["id"]: s for s in G.SETS}
    sheet = Image.new("RGBA", (len(ids) * 112, 2 * 232 + 8), (46, 52, 60, 255))
    for n, i in enumerate(ids):
        sk = skins.make_unit_skin("/tmp/_p.png", skins.PROFILES[i])
        m = G.make_set(sets[i])
        for row, enh in enumerate((False, True)):
            body = worn(sk, m["layers"], color, enh)
            d = skins.doll(body, 6)
            sheet.paste(d, (n * 112 + 8, row * 232 + 20), d)
    sheet.save(path)

if __name__ == "__main__":
    a = sys.argv[1:]
    main(a[0], int(a[1], 16) if len(a) > 1 else 0x2F5FD0, a[2:] or None)
