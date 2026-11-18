#!/usr/bin/env python3
"""Cắt bộ sprite Bước 2A (ChatGPT, nền magenta) thành PNG riêng trong textures/gui/ui và sinh client/ui/UiSprites.java.
Dùng: python3 tools/slice_ui_2a.py <thư mục chứa các PNG + sprite_rects_px.json>"""
import json, os, re, sys
from PIL import Image

src = sys.argv[1]
root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
out = os.path.join(root, 'src/main/resources/assets/aoe2/textures/gui/ui')
os.makedirs(out, exist_ok=True)
for f in os.listdir(out):
    if f.endswith('.png'): os.remove(os.path.join(out, f))
J = json.load(open(os.path.join(src, 'sprite_rects_px.json')))
NO_TRIM = {'h1_panel_main', 'h1_panel_inset', 'h1_panel_parchment', 'h1_panel_tooltip'}   # khung 9-slice: giữ nguyên rect
DEPINK = {'h2_locked', 'h2_poor', 'c4_current', 'c5_selection_ring'}                      # vẽ trên nền magenta bị ám hồng: bỏ mọi điểm ám hồng

def key(im, depink):
    px = im.convert('RGBA'); d = px.load(); w, h = px.size
    for y in range(h):
        for x in range(w):
            r, g, b, a = d[x, y]
            if (r > 235 and g < 30 and b > 235) or (depink and b > g + 40 and r > g + 60):
                d[x, y] = (0, 0, 0, 0)
    return px

sprites = []
for sheet, rects in J['sheets'].items():
    img = Image.open(os.path.join(src, sheet)).convert('RGB')
    pre = sheet.split('_')[0]
    for name, (x, y, w, h) in rects.items():
        sid = f'{pre}_{name}'
        im = key(img.crop((x, y, x + w, y + h)), sid in DEPINK)
        if pre == 'b5': im = im.crop((3, 3, im.width - 3, im.height - 3))          # chân dung: bỏ viền tím do nền magenta
        elif sid not in NO_TRIM:
            bb = im.getbbox()
            if bb: im = im.crop(bb)
        im.save(os.path.join(out, sid + '.png'))
        sprites.append((sid, im.size[0], im.size[1]))
for fn, sid in [('c1_background.png', 'bg_campaign'), ('b2_victory_bg.png', 'bg_victory'), ('b3_defeat_bg.png', 'bg_defeat'), ('c3_map_base.png', 'map_base')]:
    im = Image.open(os.path.join(src, fn)).convert('RGB')
    if sid == 'map_base':                                   # nền trắng ngoài mép giấy rách: loang từ các cạnh, bỏ điểm gần trắng
        im = im.convert('RGBA'); d = im.load(); w, h = im.size
        seen = set(); stack = [(x, y) for x in range(w) for y in (0, h - 1)] + [(x, y) for y in range(h) for x in (0, w - 1)]
        while stack:
            x, y = stack.pop()
            if (x, y) in seen or not (0 <= x < w and 0 <= y < h): continue
            r, g, b, a = d[x, y]
            if r < 236 or g < 236 or b < 236: continue
            seen.add((x, y)); d[x, y] = (0, 0, 0, 0)
            stack += [(x + 1, y), (x - 1, y), (x, y + 1), (x, y - 1)]
    im.save(os.path.join(out, sid + '.png'), optimize=True)
    sprites.append((sid, im.size[0], im.size[1]))

jd = ['package com.aoe2mod.client.ui;', '', '/** SINH TỰ ĐỘNG bởi tools/slice_ui_2a.py: không sửa tay. Kích thước (px) của từng ảnh trong textures/gui/ui. */',
      'public final class UiSprites {', '    private UiSprites() {}', '']
for sid, w, h in sprites:
    jd.append(f'    public static final Spr {sid.upper()} = new Spr("{sid}", {w}, {h});')
jd.append('')
jd.append('    public static final int[] H1_INSET_MAIN = {%s};' % ', '.join(map(str, J['h1_panel_insets_px']['panel_main'])))
jd.append('    public static final int[] H1_INSET_TOOLTIP = {%s};' % ', '.join(map(str, J['h1_panel_insets_px']['panel_tooltip'])))
jd.append('}')
d = os.path.join(root, 'src/main/java/com/aoe2mod/client/ui'); os.makedirs(d, exist_ok=True)
open(os.path.join(d, 'UiSprites.java'), 'w').write('\n'.join(jd) + '\n')
print(len(sprites), 'sprites')
