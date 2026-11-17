#!/usr/bin/env python3
"""Ghi đè ảnh do script sinh bằng ảnh pixel art vẽ tay / AI trong tools/art_override/ (chạy CUỐI build_all).
Tên file = tên texture trong textures/item (vd cataphract_sword.png) hoặc textures/models/armor (tên có '_layer_').
Lớp giáp: lớp nền (_layer_N) trong game bị NHÂN màu nhuộm (xám 215 là chuẩn), lớp _overlay thì không. Nếu lớp nền ghi đè là ảnh nhiều màu
(độ bão hòa trung bình > 20) thì gộp nền + overlay thành overlay và để nền trong suốt, để màu không bị nhân sai.
Ảnh gốc giữ ở kích thước tự nhiên (16/32/40...), được phóng nguyên số lần (nearest) tới >= 64 px (item) / >= 128x64 (giáp)."""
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
    files = sorted(f for f in os.listdir(SRC) if f.endswith(".png") and not f.startswith("portrait_"))   # portrait_*: do gen_unit_icons.py dùng
    merged = {}   # tên overlay -> ảnh gộp ; tên nền -> ảnh trong suốt
    for f in files:
        if "_layer_" in f and not f.endswith("_overlay.png") and f[:-4] + "_overlay.png" in files and colourful(load(f)):
            base, ov = load(f), load(f[:-4] + "_overlay.png")
            base.alpha_composite(ov)
            merged[f[:-4] + "_overlay.png"] = base
            merged[f] = Image.new("RGBA", base.size, (0, 0, 0, 0))
    for f in files:
        im = merged.get(f) or load(f)
        if f.startswith("entity_"):      # entity_ship.png -> textures/entity/ship.png (atlas tàu, giữ nguyên kích thước)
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
