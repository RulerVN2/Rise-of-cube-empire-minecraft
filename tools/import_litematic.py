#!/usr/bin/env python3
"""v609: read .litematic (Litematica, gzip NBT) -> draft building + preview image (not wired into the game, no Nether civ yet).
Use: python3 tools/import_litematic.py <folder with .litematic> <out folder>
- Remove floor / terrain blocks (dirt, nylium, bedrock, roots, grass ...): Nether will have its own block conversion zone.
- Building moved to corner (0,0,0) of its bounding box; layer y=0 is the lowest remaining.
- CUT: trim layers by template name (Torch drops 2 middle pillar layers to be shorter).
- Writes <name>.json in the data/aoe2/buildings format (size, palette, blocks [x,y,z,idx]) and <name>.png (three isometric views)."""
import collections, glob, gzip, json, os, struct, sys
from PIL import Image, ImageDraw

GROUND = {"air", "cave_air", "void_air", "dirt", "grass_block", "crimson_nylium", "warped_nylium", "coarse_dirt", "bedrock", "netherrack", "podzol", "dirt_path",
          "crimson_roots", "warped_roots", "short_grass", "grass", "tall_grass", "fern", "stone", "gravel", "sand"}
CUT = {"nether-torch-decoration-2": [9, 10]}          # layers (from the building's lowest) removed
NAMES = {"nether-torch-decoration-2": "flame_spire", "nether-fantasy-hoglin-stable": "hoglin_stable", "fantasy-nether-house": "nether_house",
         "Nether_Portal_Crimson": "portal_red", "Nether_Portal_Warped": "portal_blue", "dark-nether-portal-decoration": "portal_basic"}
# rename / drop blocks on import for 1.20.1: iron_chain (1.21.9+) = chain; a real nether_portal would teleport soldiers to the Nether so replaced by purple glass
REMAP = {"minecraft:iron_chain": "minecraft:chain", "minecraft:nether_portal": "minecraft:purple_stained_glass"}


def nbt(b):
    p = [0]
    def u(f):
        v = struct.unpack_from(f, b, p[0]); p[0] += struct.calcsize(f); return v[0]
    def s():
        n = u(">H"); r = b[p[0]:p[0] + n].decode("utf-8", "replace"); p[0] += n; return r
    def pay(t):
        if t in (1, 2, 3, 4, 5, 6): return u({1: ">b", 2: ">h", 3: ">i", 4: ">q", 5: ">f", 6: ">d"}[t])
        if t == 7: n = u(">i"); v = b[p[0]:p[0] + n]; p[0] += n; return v
        if t == 8: return s()
        if t == 9: it = u(">b"); n = u(">i"); return [pay(it) for _ in range(n)]
        if t == 10:
            d = {}
            while True:
                tt = u(">b")
                if tt == 0: return d
                k = s(); d[k] = pay(tt)
        if t == 11: n = u(">i"); v = list(struct.unpack_from(">%di" % n, b, p[0])); p[0] += 4 * n; return v
        if t == 12: n = u(">i"); v = list(struct.unpack_from(">%dq" % n, b, p[0])); p[0] += 8 * n; return v
        raise ValueError(t)
    t = u(">b"); s(); return pay(t)


def regions(path):
    d = nbt(gzip.decompress(open(path, "rb").read()))
    for reg in d["Regions"].values():
        sx, sy, sz = [abs(reg["Size"][k]) for k in "xyz"]
        pal = reg["BlockStatePalette"]
        bits = max(2, (len(pal) - 1).bit_length()); mask = (1 << bits) - 1; arr = reg["BlockStates"]
        for i in range(sx * sy * sz):
            bi = i * bits; w = bi >> 6; o = bi & 63
            v = (arr[w] & 0xFFFFFFFFFFFFFFFF) >> o
            if o + bits > 64: v |= (arr[w + 1] & 0xFFFFFFFFFFFFFFFF) << (64 - o)
            e = pal[v & mask]
            yield i % sx, i // (sx * sz), (i // sx) % sz, e["Name"], e.get("Properties", {})


def color(name):
    n = name.replace("minecraft:", "")
    base = {"crimson": (150, 40, 60), "warped": (30, 130, 120), "blackstone": (45, 40, 50), "basalt": (80, 80, 85), "nether_brick": (70, 30, 35), "glass": (180, 210, 220),
            "lantern": (255, 200, 90), "fire": (255, 140, 30), "wart": (160, 20, 20), "glowstone": (255, 220, 120), "soul": (90, 200, 220), "magma": (190, 70, 20)}
    for k, c in base.items():
        if k in n: return c
    h = sum(ord(ch) for ch in n)
    return (90 + h % 100, 90 + (h * 7) % 100, 90 + (h * 13) % 100)


def render(cells, size, path):
    W, H, D = size
    S = 7
    tiles = []
    for view in range(3):
        im = Image.new("RGB", (W * S + D * S + 20, (H + D // 2) * S + (W // 2) * S + 20), (28, 28, 34))
        dr = ImageDraw.Draw(im)
        order = sorted(cells, key=lambda c: (c[1], c[2] if view != 1 else -c[2], c[0] if view != 2 else -c[0]))
        for (x, y, z, name) in order:
            xx, zz = (x, z) if view == 0 else ((D - 1 - z, x) if view == 1 else (z, W - 1 - x))
            px = 10 + (xx - zz) * S * 0.9 + D * S
            py = 10 + (H - y) * S + (xx + zz) * S * 0.45
            c = color(name)
            top = tuple(min(255, int(v * 1.15)) for v in c); side = tuple(int(v * 0.7) for v in c)
            dr.polygon([(px, py - S), (px + S * 0.9, py - S * 0.55), (px, py - S * 0.1), (px - S * 0.9, py - S * 0.55)], fill=top)
            dr.polygon([(px - S * 0.9, py - S * 0.55), (px, py - S * 0.1), (px, py + S * 0.9), (px - S * 0.9, py + S * 0.45)], fill=side)
            dr.polygon([(px, py - S * 0.1), (px + S * 0.9, py - S * 0.55), (px + S * 0.9, py + S * 0.45), (px, py + S * 0.9)], fill=c)
        tiles.append(im)
    w = sum(t.width for t in tiles); h = max(t.height for t in tiles)
    out = Image.new("RGB", (w, h), (28, 28, 34)); x0 = 0
    for t in tiles: out.paste(t, (x0, 0)); x0 += t.width
    out.save(path)


def main(src, dst):
    os.makedirs(dst, exist_ok=True)
    for f in sorted(glob.glob(os.path.join(src, "*.litematic"))):
        stem = os.path.basename(f)[:-9]
        key = next((k for k in NAMES if stem.endswith(k) or k in stem), None)
        if not key: continue
        blocks = [(x, y, z, REMAP.get(n, n), {} if n in REMAP and n.endswith("nether_portal") else pr) for x, y, z, n, pr in regions(f) if n.replace("minecraft:", "") not in GROUND]
        y0 = min(b[1] for b in blocks); x0 = min(b[0] for b in blocks); z0 = min(b[2] for b in blocks)
        cut = {y0 + c for c in CUT.get(key, [])}
        drop = sorted(cut); shift = lambda y: y - sum(1 for c in drop if c < y)
        cells = [(x - x0, shift(y) - y0, z - z0, n, pr) for x, y, z, n, pr in blocks if y not in cut]
        W = max(c[0] for c in cells) + 1; H = max(c[1] for c in cells) + 1; D = max(c[2] for c in cells) + 1
        pal = {}; out = []
        for x, y, z, n, pr in cells:
            k = n + json.dumps(pr, sort_keys=True)
            if k not in pal: pal[k] = len(pal)
            out.append([x, y, z, pal[k]])
        palette = []
        for k in pal:
            nm = k.split("{", 1)[0]; pr = json.loads("{" + k.split("{", 1)[1]) if "{" in k else {}
            palette.append(nm + ("[" + ",".join("%s=%s" % kv for kv in sorted(pr.items())) + "]" if pr else ""))
        name = NAMES[key]
        json.dump({"size": [W, H, D], "palette": palette, "blocks": out}, open(os.path.join(dst, name + ".json"), "w"), separators=(",", ":"))
        render([(x, y, z, n) for x, y, z, n, _ in cells], (W, H, D), os.path.join(dst, name + ".png"))
        core = (W // 2, 0, D // 2)
        print(name, "size", (W, H, D), "blocks", len(out), "lõi", core, "bị chiếm" if any(c[:3] == core for c in cells) else "trống")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
