#!/usr/bin/env python3
"""Navy (v414): generates the ship texture (textures/entity/ship.png 256x256), ship / Dock / tech icons (temporary, drawn by code - to be replaced by Gemini art,
see docs/PROMPTS_NAVAL.md), the Dock core texture, summon cards and model / blockstate JSON. Run: python3 tools/gen_naval_art.py"""
import os, json, random
from PIL import Image, ImageDraw

HERE = os.path.dirname(os.path.abspath(__file__))
A = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2")
SHIPS = ["fishing_ship", "galley", "war_galley", "galleon", "fire_galley", "fire_ship", "fast_fire_ship", "hulk", "war_hulk", "carrack", "transport_ship", "catapult_galleon", "cannon_galleon", "elite_cannon_galleon", "longship", "elite_longship", "dromon", "lou_chuan", "dragon_ship", "camara"]
OUT = (30, 22, 16, 255)
WOOD, WOOD_D, WOOD_L = (150, 104, 58), (104, 70, 38), (182, 134, 80)
SAIL, SAIL_D = (236, 232, 220), (196, 190, 176)
BRONZE, BRONZE_D = (190, 132, 60), (128, 84, 36)
IRON = (120, 124, 134)
SEA, SEA_D = (52, 104, 170), (36, 76, 134)


def family(i):
    if "fishing" in i: return "fishing"
    return "fire" if "fire" in i else ("hulk" if ("hulk" in i or i in ("carrack", "transport_ship")) else "galley")


def tier(i):
    return {"galley": 0, "fire_galley": 0, "hulk": 0, "war_galley": 1, "fire_ship": 1, "war_hulk": 1}.get(i, 2)


def entity_texture():
    rnd = random.Random(414)
    im = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = im.load()
    for y in range(128):                       # wood: 4px horizontal planks, grain + nails
        for x in range(256):
            base = WOOD if (y // 4) % 2 == 0 else (140, 96, 52)
            k = rnd.randint(-8, 8)
            c = tuple(max(0, min(255, v + k)) for v in base)
            if y % 4 == 3: c = WOOD_D
            if y % 4 == 1 and (x + (y // 4) * 7) % 16 == 0: c = (70, 48, 28)
            px[x, y] = c + (255,)
    for y in range(128, 256):                  # white cloth: faint vertical seams (tinted team colour in game)
        for x in range(128):
            k = rnd.randint(-4, 4)
            c = SAIL_D if x % 12 == 0 else SAIL
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    for y in range(128, 192):                  # dark wood (mast, oars)
        for x in range(128, 256):
            k = rnd.randint(-6, 6)
            c = (86, 58, 34) if x % 3 else (70, 46, 26)
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    for y in range(192, 256):                  # bronze (fire tube, hooks)
        for x in range(128, 256):
            k = rnd.randint(-8, 8)
            c = BRONZE if (x + y) % 7 else BRONZE_D
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    os.makedirs(os.path.join(A, "textures", "entity"), exist_ok=True)
    im.save(os.path.join(A, "textures", "entity", "ship.png"))


def entity_texture_cn():
    """v428: red lacquer + gold trim textures for Lou Chuan / Dragon Ship (same 4 region layout as ship.png): red hull, dark green mast, gold, white cloth."""
    rnd = random.Random(428)
    im = Image.new("RGBA", (256, 256), (0, 0, 0, 0))
    px = im.load()
    RED, RED_D, GOLD, GOLD_D, GRN = (176, 56, 40), (126, 36, 28), (222, 178, 70), (170, 126, 40), (48, 92, 62)
    STRAW, STRAW_D = (206, 172, 92), (150, 118, 56)
    for y in range(92, 128):                                      # v432: thatched roof region (Dragon Ship)
        for x in range(256):
            k = rnd.randint(-10, 10)
            c = STRAW_D if (x + y * 3) % 5 == 0 else STRAW
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    for y in range(92):
        for x in range(256):
            c = RED if (y // 4) % 2 == 0 else (164, 50, 36)
            k = rnd.randint(-6, 6)
            c = tuple(max(0, min(255, v + k)) for v in c)
            if y % 4 == 3: c = RED_D
            if y % 16 == 0: c = GOLD_D
            if y % 4 == 1 and (x + (y // 4) * 7) % 16 == 0: c = GOLD
            px[x, y] = c + (255,)
    for y in range(128, 256):
        for x in range(128):
            k = rnd.randint(-4, 4)
            c = SAIL_D if x % 12 == 0 else SAIL
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    for y in range(128, 192):
        for x in range(128, 256):
            k = rnd.randint(-6, 6)
            c = GRN if x % 3 else (38, 74, 50)
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    for y in range(192, 256):
        for x in range(128, 256):
            k = rnd.randint(-8, 8)
            c = GOLD if (x + y) % 7 else GOLD_D
            px[x, y] = tuple(max(0, min(255, v + k)) for v in c) + (255,)
    im.save(os.path.join(A, "textures", "entity", "ship_cn.png"))


def painted_icon(i, size=32):
    """v415: hand drawn / AI art (tools/art_override/portrait_<id>.png, background removed) on a dark blue-grey background like soldier portraits; None if no art yet."""
    path = os.path.join(HERE, "art_override", f"portrait_{i}.png")
    if not os.path.exists(path):
        return None
    por = Image.open(path).convert("RGBA")
    por = por.crop(por.getbbox())
    side = max(por.size)
    sq = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    sq.alpha_composite(por, ((side - por.width) // 2, (side - por.height) // 2))
    N = 32
    img = Image.new("RGBA", (N, N))
    d = ImageDraw.Draw(img)
    top, bot = (66, 84, 108, 255), (28, 38, 56, 255)
    for y in range(N):
        t = y / (N - 1)
        d.line([(0, y), (N, y)], fill=tuple(int(top[k] * (1 - t) + bot[k] * t) for k in range(3)) + (255,))
    img.alpha_composite(sq.resize((28, 28), Image.BOX), (2, 2))
    d.rectangle([0, 0, N - 1, N - 1], outline=OUT)
    return img if size == N else img.resize((size, size), Image.NEAREST)


def ship_icon(i, size=32):
    """Side view ship icon (bow to the right), drawn at 4x then downscaled. Uses art from art_override if present (painted_icon)."""
    pic = painted_icon(i, size)
    if pic is not None:
        return pic
    S = 4
    im = Image.new("RGBA", (32 * S, 32 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    f, t = family(i), tier(i)
    P = lambda pts: [(x * S, y * S) for x, y in pts]
    d.rectangle([0, 0, 32 * S, 32 * S], fill=(26, 34, 52, 255))
    d.rectangle([0, 23 * S, 32 * S, 32 * S], fill=SEA + (255,))
    for x in range(0, 32, 6):
        d.line(P([(x, 25), (x + 3, 24.3), (x + 6, 25)]), fill=(120, 170, 220, 255), width=S // 2)
    if f == "fishing":                           # v415 fishing ship: small boat, low sail, nets + fish on the side
        d.polygon(P([(7, 20), (25, 20), (27, 18.5), (24, 24.5), (10, 24.5), (8, 22.5)]), fill=WOOD + (255,), outline=OUT)
        d.line(P([(9, 22), (24.5, 22)]), fill=WOOD_D + (255,), width=S)
        d.line(P([(15, 7), (15, 20)]), fill=WOOD_D + (255,), width=S)
        d.polygon(P([(10.5, 9), (19.5, 9), (19, 16.5), (11, 16.5)]), fill=(200, 60, 50, 255), outline=OUT)
        d.polygon(P([(15, 5), (18.5, 6), (15, 7)]), fill=(200, 60, 50, 255), outline=OUT)
        d.line(P([(22, 18.5), (29, 14.5)]), fill=WOOD_L + (255,), width=S // 2 + 1)        # net pole
        d.line(P([(29, 14.5), (29, 25.5)]), fill=(230, 230, 220, 255), width=S // 2)
        d.ellipse([27 * S, 25 * S, 31 * S, 27.5 * S], fill=(150, 200, 230, 255), outline=OUT)   # fish
        d.polygon(P([(27, 26.2), (25.6, 25.2), (25.6, 27.2)]), fill=(150, 200, 230, 255), outline=OUT)
        d.rectangle([11 * S, 17.5 * S, 14 * S, 20 * S], fill=WOOD_L + (255,), outline=OUT)      # fish barrels
        return im.resize((size, size), Image.LANCZOS)
    # body
    if f == "hulk":
        hull = [(4, 17), (28, 17), (27, 22), (24, 25), (8, 25), (5, 22)]
    else:
        hull = [(3, 19), (27, 19), (30, 17), (27, 24), (7, 24), (4, 22)]
    d.polygon(P(hull), fill=WOOD + (255,), outline=OUT)
    d.line(P([(5, 21.5), (27, 21.5)]), fill=WOOD_D + (255,), width=S)
    if f == "hulk":                              # bow castle + stern castle
        d.rectangle([4 * S, 13 * S, 9 * S, 17 * S], fill=WOOD_L + (255,), outline=OUT)
        d.rectangle([23 * S, 14 * S, 28 * S, 17 * S], fill=WOOD_L + (255,), outline=OUT)
        if t >= 1:
            for x in (11, 15, 19):
                d.rectangle([x * S, 17.5 * S, (x + 1.5) * S, 20 * S], fill=IRON + (255,))
    # mast + sail
    masts = [15] if t < 2 else [11, 20]
    for mx in masts:
        d.line(P([(mx, 4), (mx, 19)]), fill=WOOD_D + (255,), width=S)
        w = 6 if t < 2 else 5
        d.polygon(P([(mx - w, 6), (mx + w, 6), (mx + w - 0.5, 15), (mx - w + 0.5, 15)]), fill=(200, 60, 50, 255), outline=OUT)
        d.polygon(P([(mx, 2), (mx + 4, 3), (mx, 4)]), fill=(200, 60, 50, 255), outline=OUT)
    if f == "galley":                            # oars
        for x in (9, 13, 17, 21):
            d.line(P([(x, 22), (x - 2, 27)]), fill=WOOD_L + (255,), width=S // 2 + 1)
        if t >= 1:
            for x in (8, 12, 16, 20, 24):
                d.ellipse([x * S, 19.3 * S, (x + 2) * S, 21.3 * S], fill=(210, 190, 90, 255), outline=OUT)
    if f == "fire":                              # fire tube + flame
        d.rectangle([24 * S, 15.5 * S, 30 * S, 17 * S], fill=BRONZE + (255,), outline=OUT)
        d.polygon(P([(30, 14), (32, 16), (30, 18.5), (31, 16.3)]), fill=(255, 150, 40, 255))
        d.polygon(P([(30, 15), (31.5, 16.2), (30, 17.5)]), fill=(255, 230, 120, 255))
        if t >= 1:
            d.ellipse([8 * S, 15 * S, 11 * S, 19 * S], fill=(90, 60, 30, 255), outline=OUT)
    return im.resize((size, size), Image.LANCZOS)


def dock_icon(size=32):
    S = 4
    im = Image.new("RGBA", (32 * S, 32 * S), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    P = lambda pts: [(x * S, y * S) for x, y in pts]
    d.rectangle([0, 22 * S, 32 * S, 32 * S], fill=SEA + (255,))
    for x in range(0, 32, 7):
        d.line(P([(x, 27), (x + 3, 26.2), (x + 6, 27)]), fill=(130, 180, 225, 255), width=S // 2)
    d.rectangle([2 * S, 19 * S, 30 * S, 22 * S], fill=WOOD + (255,), outline=OUT)                 # jetty deck
    for x in (4, 12, 20, 27):
        d.rectangle([x * S, 22 * S, (x + 1.6) * S, 29 * S], fill=WOOD_D + (255,), outline=OUT)    # posts
    d.rectangle([5 * S, 10 * S, 19 * S, 19 * S], fill=(232, 222, 196, 255), outline=OUT)          # boathouse
    d.polygon(P([(3, 10.5), (12, 3.5), (21, 10.5)]), fill=(150, 70, 52, 255), outline=OUT)        # roof
    d.rectangle([9.5 * S, 13 * S, 14.5 * S, 19 * S], fill=(46, 32, 22, 255))                      # door
    d.line(P([(25, 6), (25, 19)]), fill=WOOD_D + (255,), width=S)                                  # crane
    d.line(P([(25, 6), (30, 8)]), fill=WOOD_D + (255,), width=S)
    d.line(P([(30, 8), (30, 13)]), fill=(60, 60, 70, 255), width=S // 2)
    d.rectangle([28.5 * S, 13 * S, 31.5 * S, 16 * S], fill=WOOD_L + (255,), outline=OUT)
    d.polygon(P([(12, 1), (16, 2), (12, 3.2)]), fill=(60, 110, 200, 255), outline=OUT)            # flag
    return im.resize((size, size), Image.LANCZOS)


def tech_icon(heavy):
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    base = ship_icon("galleon" if heavy else "war_galley", 32)
    im.alpha_composite(base)
    d = ImageDraw.Draw(im)
    for k in range(2 if heavy else 1):           # upgrade arrow
        x = 3 + k * 7
        d.polygon([(x, 9), (x + 3, 4), (x + 6, 9), (x + 4, 9), (x + 4, 13), (x + 2, 13), (x + 2, 9)], fill=(250, 210, 70, 255), outline=OUT)
    return im


def fish_tech_icon(level):
    """Fishing Lines (1 arrow) / Gillnets (2 arrows): fishing ship icon + upgrade arrow."""
    im = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    im.alpha_composite(ship_icon("fishing_ship", 32))
    d = ImageDraw.Draw(im)
    for k in range(level):
        x = 2 + k * 7
        d.polygon([(x, 8), (x + 3, 3), (x + 6, 8), (x + 4, 8), (x + 4, 12), (x + 2, 12), (x + 2, 8)], fill=(250, 210, 70, 255), outline=OUT)
    return im


def card(i):
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    d.rectangle([2, 1, 13, 14], fill=(232, 220, 190, 255), outline=OUT)
    im.alpha_composite(ship_icon(i, 32).crop((2, 2, 30, 26)).resize((10, 9), Image.LANCZOS), (3, 3))
    return im


def core_tex():
    side = Image.new("RGBA", (16, 16), WOOD + (255,))
    d = ImageDraw.Draw(side)
    for y in (0, 5, 10, 15):
        d.line([(0, y), (15, y)], fill=WOOD_D + (255,))
    d.rectangle([0, 11, 15, 15], fill=SEA + (255,))
    d.line([(1, 12), (4, 11), (7, 12), (10, 11), (14, 12)], fill=(150, 195, 235, 255))
    top = Image.new("RGBA", (16, 16), WOOD_L + (255,))
    d = ImageDraw.Draw(top)
    for x in (0, 5, 10, 15):
        d.line([(x, 0), (x, 15)], fill=WOOD_D + (255,))
    top.alpha_composite(ship_icon("galley", 32).crop((2, 2, 30, 26)).resize((10, 9), Image.LANCZOS), (3, 4))
    bottom = Image.new("RGBA", (16, 16), WOOD_D + (255,))
    return side, top, bottom


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(obj, f, indent=2); f.write("\n")


def main():
    entity_texture()
    entity_texture_cn()
    T = os.path.join(A, "textures")
    for i in SHIPS:
        ship_icon(i).save(os.path.join(T, "gui", "unit", i + ".png"))
        card(i).save(os.path.join(T, "item", i + "_summon_card.png"))
        wj(os.path.join(A, "models", "item", i + "_spawn_egg.json"), {"parent": "minecraft:item/template_spawn_egg"})
        wj(os.path.join(A, "models", "item", i + "_summon_card.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "aoe2:item/" + i + "_summon_card"}})
    dk = dock_icon(32)
    dk.save(os.path.join(T, "gui", "bicon", "dock.png"))
    dk.save(os.path.join(T, "gui", "building", "dock.png"))
    dock_icon(64).save(os.path.join(T, "item", "dock.png"))
    tech_icon(False).save(os.path.join(T, "gui", "tech", "medium_warships.png"))
    tech_icon(True).save(os.path.join(T, "gui", "tech", "heavy_warships.png"))
    fish_tech_icon(1).save(os.path.join(T, "gui", "tech", "fishing_lines.png"))
    fish_tech_icon(2).save(os.path.join(T, "gui", "tech", "gillnets.png"))
    side, top, bottom = core_tex()
    side.save(os.path.join(T, "block", "dock_core_side.png")); top.save(os.path.join(T, "block", "dock_core_top.png")); bottom.save(os.path.join(T, "block", "dock_core_bottom.png"))
    wj(os.path.join(A, "blockstates", "dock_core.json"), {"variants": {"": {"model": "aoe2:block/dock_core"}}})
    wj(os.path.join(A, "models", "block", "dock_core.json"), {"parent": "minecraft:block/cube_bottom_top", "textures": {
        "top": "aoe2:block/dock_core_top", "bottom": "aoe2:block/dock_core_bottom", "side": "aoe2:block/dock_core_side"}})
    wj(os.path.join(A, "models", "item", "dock.json"), {"parent": "minecraft:item/generated", "textures": {"layer0": "aoe2:item/dock"}})
    # preview sheet
    sheet = Image.new("RGBA", (len(SHIPS) * 68 + 4 + 140, 72), (20, 20, 26, 255))
    for k, i in enumerate(SHIPS):
        sheet.alpha_composite(ship_icon(i, 32).resize((64, 64), Image.NEAREST), (4 + k * 68, 4))
    sheet.alpha_composite(dock_icon(32).resize((64, 64), Image.NEAREST), (4 + len(SHIPS) * 68, 4))
    sheet.alpha_composite(tech_icon(True).resize((64, 64), Image.NEAREST), (4 + len(SHIPS) * 68 + 68, 4))
    return sheet


if __name__ == "__main__":
    import sys
    s = main()
    if len(sys.argv) > 1:
        s.save(sys.argv[1])
