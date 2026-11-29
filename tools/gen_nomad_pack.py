#!/usr/bin/env python3
"""Nhập gói Nomad (tools/art_nomad): bản vẽ công trình -> data/aoe2/buildings/<id>_nomad.json, icon và trang phục -> assets.
Dùng: python3 tools/gen_nomad_pack.py [thư mục gói Nomad_Tron_bo để chép icon native]
Bản vẽ (tools/art_nomad/blueprints/*.txt): dòng SIZE, bảng ký hiệu, các lớp LAYER y=N (z=0 ở dòng đầu, x=0 ở ký tự đầu), dòng CHECK."""
import json, os, re, shutil, sys

HERE = os.path.dirname(os.path.abspath(__file__))
RES = os.path.join(HERE, "..", "src", "main", "resources")
DATA = os.path.join(RES, "data", "aoe2", "buildings")
ASSETS = os.path.join(RES, "assets", "aoe2")
ART = os.path.join(HERE, "art_nomad")

# tên bản vẽ -> id công trình của mod
BUILDING_ID = {"tent": "house", "great_tent": "town_center", "lumber_camp": "lumber_camp", "mining_camp": "mining_camp",
               "loot_market": "mill", "war_camp": "barracks", "beast_pen": "stable", "shaman_hut": "university",
               "siege_camp": "siege_workshop", "forge_tent": "blacksmith", "outpost_1": "watch_tower",
               "outpost_2": "guard_tower", "outpost_3": "keep"}


def parse_blueprint(path):
    lines = [l.rstrip("\n").rstrip("\r") for l in open(path, encoding="utf-8")]
    m = re.fullmatch(r"SIZE:\s*(\d+)\s*x\s*(\d+)\s*x\s*(\d+)", lines[0].strip())
    w, h, d = map(int, m.groups())
    legend, layers, i = {}, {}, 1
    while i < len(lines) and not lines[i].startswith("LAYER"):
        if "=" in lines[i]:
            k, v = lines[i].split("=", 1)
            legend[k.strip()] = v.strip()
        i += 1
    check = None
    while i < len(lines):
        l = lines[i]
        if l.startswith("LAYER"):
            y = int(re.search(r"y=(-?\d+)", l).group(1))
            rows = lines[i + 1:i + 1 + d]
            assert len(rows) == d and all(len(r) == w for r in rows), (path, y, "kích thước lớp sai")
            layers[y] = rows
            i += 1 + d
        elif l.startswith("CHECK"):
            check = int(re.search(r"=\s*(\d+)", l).group(1)); i += 1
        else:
            i += 1
    assert set(layers) == set(range(-1, h)), (path, "thiếu lớp", sorted(layers))
    return w, h, d, legend, layers, check


def blueprint_json(path):
    w, h, d, legend, layers, check = parse_blueprint(path)
    assert legend.get(".") == "minecraft:air", path
    palette, idx, blocks = [], {}, []
    for y in sorted(layers):
        for z, row in enumerate(layers[y]):
            for x, ch in enumerate(row):
                blk = legend[ch]
                if blk == "minecraft:air":
                    continue
                assert re.fullmatch(r"minecraft:[a-z_]+(\[[a-z_]+=[a-z0-9_]+(,[a-z_]+=[a-z0-9_]+)*\])?", blk), (path, blk)
                if blk not in idx:
                    idx[blk] = len(palette); palette.append(blk)
                blocks.append([x, y, z, idx[blk]])
    cx, cz = w // 2, d // 2
    assert not any(b[0] == cx and b[1] == 0 and b[2] == cz for b in blocks), (path, "ô lõi phải trống")
    assert check is None or check == sum(1 for b in blocks if b[1] >= 0) + sum(1 for b in blocks if b[1] < 0), (path, "CHECK", check, len(blocks))
    assert any(legend[k] == "minecraft:blue_wool" for k in legend), (path, "thiếu blue_wool")
    blocks.sort(key=lambda b: (b[1], b[0], b[2]))
    return {"size": [w, h, d], "palette": palette, "blocks": blocks}


def write_buildings():
    base = {}
    for name, bid in BUILDING_ID.items():
        j = blueprint_json(os.path.join(ART, "blueprints", name + ".txt"))
        ref = json.load(open(os.path.join(DATA, bid + ".json"), encoding="utf-8"))["size"]
        assert j["size"][0] == ref[0] and j["size"][2] == ref[2] and j["size"][1] <= ref[1], (name, j["size"], ref)
        with open(os.path.join(DATA, bid + "_nomad.json"), "w", encoding="utf-8") as f:
            json.dump(j, f); f.write("\n")
        print("ok", name, "->", bid + "_nomad.json", j["size"], len(j["blocks"]))


def copy_icons(pack):
    """native/<nhóm>/<id>.png -> textures/gui/nomad/<nhóm>/<id>.png (item: textures/item/nomad_<id>.png). Dùng khi có đơn vị / công nghệ Nomad thật."""
    for grp in ("units", "skills", "technology", "buildings"):
        out = os.path.join(ASSETS, "textures", "gui", "nomad", grp)
        os.makedirs(out, exist_ok=True)
        for f in sorted(os.listdir(os.path.join(pack, "native", grp))):
            shutil.copy(os.path.join(pack, "native", grp, f), os.path.join(out, f))
    out = os.path.join(ASSETS, "textures", "item")
    for f in sorted(os.listdir(os.path.join(pack, "native", "items"))):
        shutil.copy(os.path.join(pack, "native", "items", f), os.path.join(out, f if f.startswith("nomad_") else "nomad_" + f))


def copy_wear():
    out = os.path.join(ASSETS, "textures", "entity", "nomad")
    os.makedirs(out, exist_ok=True)
    for f in sorted(os.listdir(os.path.join(ART, "wear"))):
        shutil.copy(os.path.join(ART, "wear", f), os.path.join(out, f))


if __name__ == "__main__":
    write_buildings()
    if len(sys.argv) > 1:
        copy_icons(sys.argv[1])
    copy_wear()
