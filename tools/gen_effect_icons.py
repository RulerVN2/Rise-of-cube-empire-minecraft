#!/usr/bin/env python3
"""Icon hiệu ứng (18x18) hiển thị trên HUD người chơi: textures/mob_effect/<id>.png. Hiện có: smoked (đám khói xám)."""
import os
from PIL import Image, ImageDraw
HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "mob_effect")


def smoked():
    im = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    for (x, y, r, c) in ((6, 11, 4, (120, 120, 128, 255)), (11, 10, 5, (140, 140, 148, 255)), (9, 6, 4, (160, 160, 168, 255)),
                         (13, 6, 3, (176, 176, 184, 255)), (5, 6, 3, (150, 150, 158, 255))):
        d.ellipse([x - r, y - r, x + r, y + r], fill=c, outline=(70, 70, 78, 255))
    for (x, y, r, c) in ((9, 9, 3, (176, 176, 184, 255)),):
        d.ellipse([x - r, y - r, x + r, y + r], fill=c)
    return im


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    smoked().save(os.path.join(OUT, "smoked.png"))
