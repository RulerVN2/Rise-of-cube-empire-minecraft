#!/usr/bin/env python3
"""Trade cart preview: rebuild TradeCartModel.java's boxes (same offsets/sizes/UVs) with the real texture, isometric with PIL.
Run: python3 tools/preview_cart.py out.png   (approximate: no Minecraft lighting/outlines; wheels at angle 0)"""
import math, os, sys
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
TEX = Image.open(os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "entity", "trade_cart.png")).convert("RGBA")

# (name, u, v, x, y, z, w, h, d, offx, offy, offz): same as TradeCartModel (model y down, ground at y=24)
CART_SHIFT = 14
BOXES = [
    ("bed", 0, 0, -6, -3, -9, 12, 3, 18, 0, 15, 0),
    ("rail_l", 0, 0, -1, -5, -9, 1, 5, 18, -5, 12, 0),
    ("rail_r", 0, 0, 0, -5, -9, 1, 5, 18, 5, 12, 0),
    ("rail_f", 0, 0, -4, -5, -1, 8, 5, 1, 0, 12, -8),
    ("rail_b", 0, 0, -4, -5, 0, 8, 5, 1, 0, 12, 8),
    ("load", 0, 40, -4, -6, -6, 8, 6, 12, 0, 12, 0),
    ("pole", 0, 0, -1, -1, -13, 2, 2, 13, 0, 16, -9),
    ("wheel_l", 0, 0, -1, -5, -3, 2, 10, 6, -7, 19, 0),
    ("wheel_l", 0, 0, -1, -3, -5, 2, 6, 10, -7, 19, 0),
    ("wheel_l", 0, 0, -1, -4, -4, 2, 8, 8, -7, 19, 0),
    ("wheel_l", 0, 0, -1.5, -1, -1, 3, 2, 2, -7, 19, 0),
    ("wheel_r", 0, 0, -1, -5, -3, 2, 10, 6, 7, 19, 0),
    ("wheel_r", 0, 0, -1, -3, -5, 2, 6, 10, 7, 19, 0),
    ("wheel_r", 0, 0, -1, -4, -4, 2, 8, 8, 7, 19, 0),
    ("wheel_r", 0, 0, -1.5, -1, -1, 3, 2, 2, 7, 19, 0),
]


BR, DK = (140, 92, 52, 255), (60, 40, 24, 255)
H = -19                      # horse model origin along z (HORSE_Z in TradeCartHorseLayer)
HORSE = [
    ("h_body", 0, 0, -5, -8, -19, 10, 10, 24, 0, 11, H + 9, BR),
    ("h_legfl", 0, 0, -2, 0, -2, 4, 11, 4, -4, 13, H - 8, BR),
    ("h_legfr", 0, 0, -2, 0, -2, 4, 11, 4, 4, 13, H - 8, BR),
    ("h_leghl", 0, 0, -2, 0, -2, 4, 11, 4, -4, 13, H + 7, BR),
    ("h_leghr", 0, 0, -2, 0, -2, 4, 11, 4, 4, 13, H + 7, BR),
    ("h_neck", 0, 0, -2, -6, -2, 4, 12, 7, 0, 8, H - 10, BR, -30),
    ("h_head", 0, 0, -3, -11, -2, 6, 5, 7, 0, 8, H - 10, BR, -30),
    ("h_mane", 0, 0, -1, -6, 3, 2, 14, 2, 0, 8, H - 10, DK, -30),
    ("h_tail", 0, 0, -1, 0, 0, 3, 12, 3, 0, 6, H + 14, DK, 25),
]


def faces(u, v, w, h, d):
    """(normal, UV region) by ModelPart.Cube layout."""
    return {
        "up": (u + d, v, w, d), "down": (u + d + w, v, w, d),
        "west": (u, v + d, d, h), "north": (u + d, v + d, w, h),
        "east": (u + d + w, v + d, d, h), "south": (u + 2 * d + w, v + d, w, h),
    }


def quads(spin_deg=0.0):
    out = []
    for box in BOXES + HORSE:
        name, u, v, x, y, z, w, h, d, ox, oy, oz = box[:12]
        flat = box[12] if len(box) > 12 else None
        static_rot = box[13] if len(box) > 13 else 0
        if box in BOXES:
            oz += CART_SHIFT
        uv = faces(u, v, w, h, d)
        rot = math.radians(spin_deg) if name.startswith("wheel") else math.radians(static_rot)
        c, s = math.cos(rot), math.sin(rot)

        def P(px, py, pz):                       # local point -> world (x right, y up, z forward toward +z)
            qy = py * c - pz * s
            qz = py * s + pz * c
            return (px + ox, 24 - (qy + oy), qz + oz)
        x0, x1, y0, y1, z0, z1 = x, x + w, y, y + h, z, z + d
        spec = {
            "up": ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), (0, 1, 0)),
            "down": ((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1), (0, -1, 0)),
            "west": ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), (-1, 0, 0)),
            "east": ((x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0), (1, 0, 0)),
            "north": ((x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (0, 0, -1)),
            "south": ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), (0, 0, 1)),
        }
        for fn, (a, b, c2, d2, n) in spec.items():
            fu, fv, fw, fh = uv[fn]
            # split faces into a texel grid: texel (i,j) between a..b (i) and a..d2 (j)
            for j in range(fh):
                for i in range(fw):
                    def lerp(p, q, t): return tuple(p[k] + (q[k] - p[k]) * t for k in range(3))
                    def pt(ti, tj):
                        top = lerp(a, b, ti / fw) if fn in ("up", "down", "north", "south") else lerp(a, b, ti / fw)
                        bot = lerp(d2, c2, ti / fw)
                        return lerp(top, bot, tj / fh)
                    pts = [P(*pt(i, j)), P(*pt(i + 1, j)), P(*pt(i + 1, j + 1)), P(*pt(i, j + 1))]
                    out.append((pts, flat if flat else TEX.getpixel((fu + i, fv + j)), fn))
    return out


def render(path, yaw=35.0, pitch=28.0, spin=0.0, scale=9, size=(560, 420)):
    ya, pa = math.radians(yaw), math.radians(pitch)
    shade = {"up": 1.0, "north": 0.82, "south": 0.82, "east": 0.68, "west": 0.68, "down": 0.5}

    def proj(p):
        x, y, z = p[0], p[1] - 6, p[2] + 14
        x1 = x * math.cos(ya) + z * math.sin(ya)
        z1 = -x * math.sin(ya) + z * math.cos(ya)
        y2 = y * math.cos(pa) - z1 * math.sin(pa)
        z2 = y * math.sin(pa) + z1 * math.cos(pa)
        return (size[0] / 2 + x1 * scale, size[1] * 0.62 - y2 * scale, z2)

    items = []
    for pts, col, fn in quads(spin):
        pp = [proj(p) for p in pts]
        # only draw faces toward the camera
        ax, ay = pp[1][0] - pp[0][0], pp[1][1] - pp[0][1]
        bx, by = pp[3][0] - pp[0][0], pp[3][1] - pp[0][1]
        cross = ax * by - ay * bx
        depth = sum(p[2] for p in pp) / 4
        items.append((depth, pp, col, fn, cross))
    items.sort(key=lambda t: t[0])           # far first
    # drop back faces: use the normal computed from view direction
    im = Image.new("RGBA", size, (176, 208, 232, 255))
    d = ImageDraw.Draw(im)
    d.rectangle([0, int(size[1] * 0.62) + 2 * scale, size[0], size[1]], fill=(96, 150, 70, 255))
    for depth, pp, col, fn, cross in items:
        nrm = {"up": (0, 1, 0), "down": (0, -1, 0), "west": (-1, 0, 0), "east": (1, 0, 0), "north": (0, 0, -1), "south": (0, 0, 1)}[fn]
        x1 = nrm[0] * math.cos(ya) + nrm[2] * math.sin(ya)
        z1 = -nrm[0] * math.sin(ya) + nrm[2] * math.cos(ya)
        z2 = nrm[1] * math.sin(pa) + z1 * math.cos(pa)
        if z2 >= 0: continue                  # facing away from the camera (camera looks toward +z2)
        k = shade[fn]
        c = tuple(int(v * k) for v in col[:3])
        d.polygon([(p[0], p[1]) for p in pp], fill=c + (255,), outline=c + (255,))
    return im


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else "cart.png"
    a = render(out, yaw=35, spin=0)
    b = render(out, yaw=-130, spin=30)
    sheet = Image.new("RGBA", (a.width * 2, a.height), (0, 0, 0, 255))
    sheet.paste(a, (0, 0)); sheet.paste(b, (a.width, 0))
    sheet.save(out)


if __name__ == "__main__":
    main()
