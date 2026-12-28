#!/usr/bin/env python3
"""64x64 trade cart texture: region (0,0)-(64,24) is planks (box, sides, wheels, shafts), region (0,40)-(64,60) is cargo
(sacks, barrels, green/red cloth, gold). Out: assets/aoe2/textures/entity/trade_cart.png. Run: python3 tools/gen_trade_cart.py"""
import os
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "entity", "trade_cart.png")


def h(x, y):
    return (x * 73856093 ^ y * 19349663) & 0xFFFF


def main():
    im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for y in range(0, 24):                                  # planks: horizontal stripes, dark gap every 4 px, light noise
        for x in range(64):
            n = h(x, y) % 5
            c = (150 - n * 5, 102 - n * 4, 58 - n * 3)
            if y % 4 == 3:
                c = (88, 58, 32)
            elif (x + (y // 4) * 7) % 16 == 0:
                c = (112, 76, 42)
            im.putpixel((x, y), c + (255,))
    pal = [(196, 168, 108), (172, 60, 52), (60, 96, 170), (214, 170, 60), (126, 92, 56), (86, 140, 62)]
    for y in range(40, 60):                                 # cargo: 4x4 colour patches with dark border
        for x in range(64):
            cell = ((x // 4) * 5 + (y // 4) * 3) % len(pal)
            c = pal[cell]
            n = h(x, y) % 4
            c = tuple(max(0, v - n * 6) for v in c)
            if x % 4 == 0 or y % 4 == 0:
                c = tuple(int(v * 0.7) for v in c)
            im.putpixel((x, y), c + (255,))
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    im.save(OUT)
    print("gen_trade_cart: ok")


if __name__ == "__main__":
    main()
