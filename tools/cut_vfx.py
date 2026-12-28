#!/usr/bin/env python3
"""Cut a melee effect sprite sheet (ChatGPT, 4x2 grid, black background) into vertical 64x512 strips (8 frames of 64x64) in textures/fx.
Use: python3 tools/cut_vfx.py <folder_with_png>   (black background kept, the game draws additively so black = transparent)"""
import os, sys
from PIL import Image
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "fx")
NAMES = ["slash_sword_h", "slash_sword_diag_down", "slash_sword_diag_up", "slash_heavy_down", "impact_ground", "thrust_spear",
         "spin_sweep", "hit_sparks", "hit_heavy", "block_parry"]
src = sys.argv[1]
os.makedirs(OUT, exist_ok=True)
for n in NAMES:
    im = Image.open(os.path.join(src, n + ".png")).convert("RGB")
    cw, ch = im.width / 4.0, im.height / 2.0
    strip = Image.new("RGB", (64, 512))
    for i in range(8):
        c, r = i % 4, i // 4
        cell = im.crop((round(c * cw), round(r * ch), round((c + 1) * cw), round((r + 1) * ch)))
        side = min(cell.width, cell.height)
        cell = cell.crop((0, 0, side, side)).resize((64, 64), Image.BOX)
        strip.paste(cell, (0, i * 64))
    strip.save(os.path.join(OUT, n + ".png"))
    print("fx", n)
