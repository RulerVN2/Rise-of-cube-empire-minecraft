#!/usr/bin/env python3
"""The owner's neutral building packs -> scenery for the campaign editor.
Use: python3 -I tools/import_scenery.py <folder holding the unpacked packs>
Each pack folder has Danh_muc.csv, Schematics/*.schem (Sponge v2) and Previews/*_front.png.
Writes data/ and assets/reignofnether/structures/scenery_*.nbt, data/reignofnether/scenery.json, textures/hud/scenery/*.png and
the building names in en_us.json and vi_vn.json."""
import collections, csv, glob, gzip, io, json, os, re, struct, sys

sys.dont_write_bytecode = True
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.append(os.path.join(ROOT, "tools"))
from import_schem import read_nbt
from PIL import Image

RES = os.path.join(ROOT, "src/main/resources")
SETS = [(1, 20, "outposts"), (21, 40, "village"), (41, 60, "crown"), (61, 65, "command")]


def text(s):
    b = s.encode()
    return struct.pack(">H", len(b)) + b


def named(t, name, payload):
    return bytes([t]) + text(name) + payload


def listing(t, items):
    return bytes([t]) + struct.pack(">i", len(items)) + b"".join(items)


def structure(size, palette, blocks):
    """a vanilla structure file, as BuildingBlockData reads it"""
    states = []
    for state in palette:
        name, _, props = state.partition("[")
        body = named(8, "Name", text(name))
        if props:
            body += named(10, "Properties", b"".join(named(8, k, text(v)) for k, v in (p.split("=") for p in props[:-1].split(","))) + b"\0")
        states.append(body + b"\0")
    cells = [named(9, "pos", listing(3, [struct.pack(">i", v) for v in (x, y, z)])) + named(3, "state", struct.pack(">i", i)) + b"\0"
             for x, y, z, i in blocks]
    root = (named(3, "DataVersion", struct.pack(">i", 3465)) + named(9, "size", listing(3, [struct.pack(">i", v) for v in size]))
            + named(9, "palette", listing(10, states)) + named(9, "blocks", listing(10, cells)) + named(9, "entities", listing(10, [])) + b"\0")
    out = io.BytesIO()
    with gzip.GzipFile(fileobj=out, mode="wb", mtime=0) as z:
        z.write(named(10, "", root))
    return out.getvalue()


def convert(path):
    d = read_nbt(gzip.open(path).read())
    d = d.get("Schematic", d)
    w, h, l = d["Width"], d["Height"], d["Length"]
    names = {v: k for k, v in d["Palette"].items()}
    data, i, values = d["BlockData"], 0, []
    while i < len(data):
        v = shift = 0
        while True:
            c = data[i] & 0xFF
            i += 1
            v |= (c & 127) << shift
            shift += 7
            if not c & 128:
                break
        values.append(v)
    assert len(values) == w * h * l, path
    palette, index, blocks = [], {}, []
    for n, v in enumerate(values):
        state = names[v]
        base = state.split("[")[0]
        if base in ("minecraft:air", "minecraft:cave_air"):
            continue
        if base.endswith("_leaves"):                       # nothing here is a tree trunk: they must not decay
            state = re.sub(r"persistent=false", "persistent=true", state) if "[" in state else state + "[persistent=true]"
        if state not in index:
            index[state] = len(palette)
            palette.append(state)
        blocks.append((n % w, n // (w * l), (n // w) % l, index[state]))
    return (w, h, l), *settle_mushrooms(palette, blocks)


def settle_mushrooms(palette, blocks):
    """mushroom stem turns a face off when it touches another: write that state, or the building never counts as placed"""
    at = {(x, y, z): palette[i] for x, y, z, i in blocks}
    sides = {"down": (0, -1, 0), "east": (1, 0, 0), "north": (0, 0, -1), "south": (0, 0, 1), "up": (0, 1, 0), "west": (-1, 0, 0)}
    out_palette, out = [], []
    for x, y, z, i in blocks:
        state = palette[i]
        base = state.split("[")[0]
        if base.endswith("mushroom_stem") or base.endswith("mushroom_block"):
            given = dict(p.split("=") for p in state.partition("[")[2].rstrip("]").split(",") if p)
            for side, (dx, dy, dz) in sides.items():
                if at.get((x + dx, y + dy, z + dz), "").split("[")[0] == base:
                    given[side] = "false"
                else:
                    given.setdefault(side, "true")
            state = base + "[" + ",".join("%s=%s" % kv for kv in sorted(given.items())) + "]"
        if state not in out_palette:
            out_palette.append(state)
        out.append((x, y, z, out_palette.index(state)))
    return out_palette, out


def icon(preview, out):
    img = Image.open(preview).convert("RGBA")
    img = img.crop(img.getbbox())
    side = max(img.size)
    square = Image.new("RGBA", (side, side))
    square.paste(img, ((side - img.width) // 2, (side - img.height) // 2))
    square.resize((64, 64), Image.LANCZOS).save(out)


def main(src):
    catalogue, en, vi = [], {}, {}
    icons = os.path.join(RES, "assets/reignofnether/textures/hud/scenery")
    os.makedirs(icons, exist_ok=True)
    for table in glob.glob(os.path.join(src, "**/Danh_muc.csv"), recursive=True):
        pack = os.path.dirname(table)
        for row in csv.reader(open(table, encoding="utf-8-sig")):
            if not row or not row[0].isdigit():
                continue
            number, english, vietnamese = int(row[0]), row[1], row[2]
            slug = "scenery_" + re.sub(r"[^a-z0-9]+", "_", english.lower()).strip("_")
            [schem] = glob.glob(os.path.join(pack, "Schematics", "%02d_*.schem" % number))
            [preview] = glob.glob(os.path.join(pack, "Previews", "%02d_*front*.png" % number))
            size, palette, blocks = convert(schem)
            # the server reads the data copy, the client (preview and placing) the assets copy
            for side in ("data", "assets"):
                with open(os.path.join(RES, side, "reignofnether/structures", slug + ".nbt"), "wb") as f:
                    f.write(structure(size, palette, blocks))
            icon(preview, os.path.join(icons, slug + ".png"))
            floor = sorted({palette[i].split("[")[0] for _, y, _, i in blocks if y == 0})
            # the portrait shows the commonest plain block of the walls and roof
            count = collections.Counter(palette[i].split("[")[0] for _, y, _, i in blocks if y > 0)
            plain = [b for b, _ in count.most_common() if re.search(r"(planks|bricks|_log|_wool|cobblestone|andesite|sandstone|terracotta|deepslate|prismarine)$", b)]
            catalogue.append({"number": number, "id": slug, "name": english, "set": next(n for a, b, n in SETS if a <= number <= b),
                              "floor": floor, "portrait": plain[0] if plain else count.most_common(1)[0][0]})
            en["buildings.reignofnether." + slug] = english
            vi["buildings.reignofnether." + slug] = vietnamese
    catalogue.sort(key=lambda e: e["number"])
    with open(os.path.join(RES, "data/reignofnether/scenery.json"), "w", encoding="utf-8") as f:
        f.write("[\n" + ",\n".join("  " + json.dumps(e) for e in catalogue) + "\n]\n")
    extra = {
        "en_us": {"sandbox.reignofnether.picker.scenery.outposts": "Outposts", "sandbox.reignofnether.picker.scenery.village": "Village life",
                  "sandbox.reignofnether.picker.scenery.crown": "Crown & faith", "sandbox.reignofnether.picker.scenery.command": "Command halls",
                  "buildings.reignofnether.scenery.tooltip": "Scenery for your maps. It has no function."},
        "vi_vn": {"sandbox.reignofnether.picker.scenery.outposts": "Tiền đồn", "sandbox.reignofnether.picker.scenery.village": "Làng quê",
                  "sandbox.reignofnether.picker.scenery.crown": "Hoàng gia & tâm linh", "sandbox.reignofnether.picker.scenery.command": "Sở chỉ huy",
                  "buildings.reignofnether.scenery.tooltip": "Công trình trang trí cho bản đồ. Không có chức năng."},
    }
    for lang, names in (("en_us", en), ("vi_vn", vi)):
        path = os.path.join(RES, "assets/reignofnether/lang", lang + ".json")
        body = open(path, encoding="utf-8").read()
        new = [(k, v) for k, v in list(names.items()) + list(extra[lang].items()) if '"%s"' % k not in body]
        if new:
            end = body.rstrip()
            assert end.endswith("}")
            end = end[:-1].rstrip()
            end += ",\n" + ",\n".join("  %s: %s" % (json.dumps(k), json.dumps(v, ensure_ascii=False)) for k, v in new) + "\n}\n"
            json.loads(end)
            open(path, "w", encoding="utf-8").write(end)
    print(len(catalogue), "buildings", collections.Counter(e["set"] for e in catalogue))


if __name__ == "__main__":
    main(sys.argv[1])
