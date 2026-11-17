#!/usr/bin/env python3
"""Cắt sprite sheet hiệu ứng cận chiến (ChatGPT, lưới 4x2, nền đen) thành dải dọc 64x512 (8 khung 64x64) trong textures/fx.
Dùng: python3 tools/cut_vfx.py <thư_mục_chứa_png>   (nền đen được giữ, game vẽ cộng sáng nên đen = trong suốt)"""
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
