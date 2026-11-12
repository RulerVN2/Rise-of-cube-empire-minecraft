#!/usr/bin/env python3
"""Ruộng của dân làng: khối đất cày (field_soil) và cây lúa 8 giai đoạn (field_crop) thay cho farmland + wheat của vanilla.
Texture 16x16 vẽ bằng PIL (luống cày theo trục x, hàng lúa mọc dày), model/blockstate/lang đi kèm.
Ra: assets/aoe2/textures/block/field_soil_top.png, field_crop_stage0..7.png, blockstates, models. Chạy: python3 tools/gen_field.py [--preview out.png]"""
import json, os, random, sys
from PIL import Image

HERE = os.path.dirname(os.path.abspath(__file__))
ASSETS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2")
TEX = os.path.join(ASSETS, "textures", "block")


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


# ---------------------------------------------------------------- đất cày
SOIL_FURROW = [hexc("3a2412"), hexc("46301a"), hexc("523a20")]        # rãnh (tối)
SOIL_RIDGE = [hexc("6a4a2a"), hexc("7a5832"), hexc("86633a"), hexc("93703f")]   # luống (sáng hơn, phần đỉnh sáng nhất)


def soil_top():
    rnd = random.Random(2024)
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    for y in range(16):
        phase = y % 4                       # chu kỳ 4 hàng: rãnh, rãnh, luống, luống
        for x in range(16):
            if phase == 0:
                c = SOIL_FURROW[rnd.randrange(2)]
            elif phase == 1:
                c = SOIL_FURROW[1 + rnd.randrange(2)]
            elif phase == 2:
                c = SOIL_RIDGE[2 + rnd.randrange(2)]      # đỉnh luống
            else:
                c = SOIL_RIDGE[rnd.randrange(2)]          # sườn luống
            if rnd.random() < 0.07:                       # hạt đất / sỏi nhỏ
                c = tuple(max(0, min(255, v + rnd.choice((-14, 12)))) for v in c[:3]) + (255,)
            px[x, y] = c
    for x in range(1, 16, 5):                              # vài mảnh rơm khô nằm trên luống
        px[x + rnd.randrange(2), 2 + 4 * rnd.randrange(4)] = hexc("b99a52")
    return im


# ---------------------------------------------------------------- lúa
STALK_LIGHT = [hexc("a6dc5a"), hexc("86c443"), hexc("5fa132")]
STALK_MID = [hexc("93c944"), hexc("7aae35"), hexc("5a8a26")]
STALK_RIPE = [hexc("d9c04a"), hexc("c0a232"), hexc("9c8222")]
GRAIN = [hexc("f4de7a"), hexc("e0c04a"), hexc("c19a2c"), hexc("9a741c")]
HEIGHTS = [2, 4, 6, 8, 10, 12, 13, 14]


def crop_stage(stage):
    rnd = random.Random(77 + stage)
    im = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = im.load()
    h = HEIGHTS[stage]
    if stage < 3:
        pal = STALK_LIGHT
    elif stage < 5:
        pal = STALK_MID
    elif stage == 5:
        pal = [tuple((a + b) // 2 for a, b in zip(m, r)) for m, r in zip(STALK_MID, STALK_RIPE)]
    else:
        pal = STALK_RIPE
    xs = [1, 4, 7, 10, 13]                                # 5 bụi lúa, mỗi bụi 2-3 thân
    for bx in xs:
        for k, dx in enumerate((0, 1, -1) if stage >= 2 else (0, 1)):
            x = bx + dx
            if not 0 <= x < 16:
                continue
            hh = h - (0 if k == 0 else rnd.randrange(1, 3)) + rnd.randrange(-1, 2)
            hh = max(2, min(15, hh))
            for i in range(hh):
                y = 15 - i
                t = i / max(1, hh - 1)
                c = pal[0] if t > 0.66 else pal[1] if t > 0.25 else pal[2]
                px[x, y] = c
            if stage >= 3 and hh >= 6:                      # lá bẹ chéo ra hai bên
                ly = 15 - hh // 2
                lx = x + (1 if (x + k) % 2 else -1)
                if 0 <= lx < 16:
                    px[lx, ly] = pal[0]
                    if stage >= 5 and 0 <= lx + (lx - x) < 16:
                        px[lx + (lx - x), ly - 1] = pal[1]
            if stage >= 6:                                  # bông lúa: dày dần, cúi xuống khi chín
                top = 15 - hh
                for j in range(2 if stage == 6 else 4):
                    gy = top + j
                    if gy < 0:
                        continue
                    c = GRAIN[min(3, j + (0 if stage == 7 else 1))]
                    px[x, gy] = c
                    if stage == 7 and j >= 1:
                        for ox in (-1, 1):
                            if 0 <= x + ox < 16 and rnd.random() < 0.85:
                                px[x + ox, gy] = GRAIN[min(3, j + 1)]
                if stage == 7 and 0 <= top - 1 and rnd.random() < 0.9:
                    px[x, top - 1] = GRAIN[0]               # ria nhọn trên đỉnh
    return im


def write_json(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(obj, open(path, "w", encoding="utf-8"), indent=2)
    open(path, "a").write("\n")


def main():
    os.makedirs(TEX, exist_ok=True)
    soil_top().save(os.path.join(TEX, "field_soil_top.png"))
    for s in range(8):
        crop_stage(s).save(os.path.join(TEX, f"field_crop_stage{s}.png"))
    write_json(os.path.join(ASSETS, "blockstates", "field_soil.json"), {"variants": {"": {"model": "aoe2:block/field_soil"}}})
    write_json(os.path.join(ASSETS, "models", "block", "field_soil.json"),
               {"parent": "minecraft:block/template_farmland", "textures": {"dirt": "minecraft:block/dirt", "top": "aoe2:block/field_soil_top"}})
    write_json(os.path.join(ASSETS, "blockstates", "field_crop.json"),
               {"variants": {f"age={s}": {"model": f"aoe2:block/field_crop_stage{s}"} for s in range(8)}})
    for s in range(8):
        write_json(os.path.join(ASSETS, "models", "block", f"field_crop_stage{s}.json"),
                   {"parent": "minecraft:block/crop", "render_type": "minecraft:cutout", "textures": {"crop": f"aoe2:block/field_crop_stage{s}"}})
    lang = os.path.join(ASSETS, "lang", "en_us.json")
    d = json.load(open(lang, encoding="utf-8"))
    d["block.aoe2.field_soil"] = "Field Soil"
    d["block.aoe2.field_crop"] = "Field Wheat"
    json.dump(d, open(lang, "w", encoding="utf-8"), ensure_ascii=False, indent=2)
    open(lang, "a").write("\n")


def preview(path):
    """Ruộng 5x5 (giữa là nước) nhìn từ trên xuống + dải 8 giai đoạn lúa, phóng 6x."""
    S = 6
    soil = soil_top()
    stages = [crop_stage(s) for s in range(8)]
    W = 5 * 16 * S + 30
    im = Image.new("RGBA", (W, 5 * 16 * S + 16 * S + 40), (84, 150, 70, 255))
    def paste(img, x, y):
        big = img.resize((16 * S, 16 * S), Image.NEAREST)
        im.alpha_composite(big, (x, y))
    for r in range(5):
        for c in range(5):
            x, y = 15 + c * 16 * S, 15 + r * 16 * S
            if (r, c) == (2, 2):
                im.paste((52, 102, 200, 255), [x, y, x + 16 * S, y + 16 * S])
                continue
            paste(soil, x, y)
            paste(stages[7 if (r + c) % 3 else 5], x, y)
    for s in range(8):
        x = 10 + s * 52
        small = soil.resize((48, 48), Image.NEAREST)
        im.alpha_composite(small, (x, 5 * 16 * S + 30))
        im.alpha_composite(stages[s].resize((48, 48), Image.NEAREST), (x, 5 * 16 * S + 30))
    im.convert("RGB").save(path)


if __name__ == "__main__":
    main()
    if "--preview" in sys.argv:
        preview(sys.argv[sys.argv.index("--preview") + 1])
