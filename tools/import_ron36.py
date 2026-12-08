#!/usr/bin/env python3
"""v752: nhập bộ 36 công trình tỉ lệ RoN (tools/art_packs/ron36/<Phe>/NN_Ten.schem, Sponge v3) cho Villager (Human),
Illager (Nomad), The Horde (Horde). Bộ này đã được cắt / thu sẵn theo tỉ lệ Reign of Nether (xem ron36/DOC_TRUOC.txt,
Kich_thuoc_36.csv), nên chỉ chuyển nguyên khối, KHÔNG cắt hay xoay thêm.

Dùng:  python3 tools/import_ron36.py         -> ghi data/aoe2/buildings/<slot>_<civ>.json và in bảng khung
       python3 tools/import_ron36.py --dry   -> chỉ in bảng khung
In ra dòng Java cho Building.VARIANT_FRAMES (khung riêng theo bộ kiến trúc).

Quy ước:
- Lớp y=0 của file là nền đất riêng của mẫu (min y gốc = 0, hoặc file cao hơn gốc vì thêm lớp đất lót) -> y=-1 của mẫu
  (lớp móng, dựng cùng tầng 0). Mẫu Horde lấy từ y=1 của pack (không có nền) thì y giữ nguyên.
- Khung = W x (tầng cao nhất + 2) x L của file. Ô lõi (W/2, 0, L/2) bỏ khối (lõi công trình đặt ở đó).
- Màu phe: len / thảm / cờ / giường màu -> blue_* (PlayerColor đổi màu), kính tím -> kính hồng (như import_packs.py);
  mẫu không có khối màu phe thì thêm 1 khối len xanh trên đỉnh.
- Khối Minecraft 1.21+ đổi sang 1.20.1 bằng to_1201 của import_packs.py.
"""
import csv, json, os, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import import_packs as ip  # noqa: E402

ROOT = os.path.dirname(HERE)
SRC = os.path.join(HERE, "art_packs", "ron36")
OUT = os.path.join(ROOT, "src/main/resources/data/aoe2/buildings")
SLOTS = {
    "Human": ("human", ["town_center", "house", "lumber_camp", "mill", "barracks", "stable", "university", "siege_workshop",
                        "blacksmith", "watch_tower", "guard_tower", "keep"]),
    "Nomad": ("nomad", ["town_center", "house", "lumber_camp", "market", "barracks", "stable", "university", "siege_workshop",
                        "blacksmith", "watch_tower", "guard_tower", "keep"]),
    "Horde": ("horde", ["town_center", "house", "lumber_camp", "witch_hut", "mill", "barracks", "crypt", "swamp_nest", "stable",
                        "siege_workshop", "university", "blacksmith"]),
}
SKIP = {("human", "keep")}            # chủ dự án: bỏ Keep của Villager (giữ mẫu cũ)
ALSO = {"lumber_camp": ["mining_camp"]}


def foundation_rows():
    rows = {}
    with open(os.path.join(SRC, "Kich_thuoc_36.csv"), encoding="utf-8-sig") as f:
        for r in csv.DictReader(f):
            miny = int(r["Hop_goc_XYZ_min_max_trong_pack"].split("/")[0].split(",")[1])
            rows[r["File"]] = miny == 0 or int(r["Moi_Y"]) > int(r["Goc_Y"])
    return rows


def convert(path, has_base):
    a, inv = ip.load(path)
    H, L, W = a.shape
    dy = -1 if has_base else 0
    blocks = []
    for y in range(H):
        for z in range(L):
            for x in range(W):
                st = inv[int(a[y, z, x])]
                if ip.short(st) in ip.AIR: continue
                blocks.append([x, y + dy, z, ip.team_color(st)])
    top = max(b[1] for b in blocks)
    fh = top + 2
    core = (W // 2, 0, L // 2)
    blocks = [b for b in blocks if (b[0], b[1], b[2]) != core]
    if not any("minecraft:blue_" in b[3] for b in blocks):
        t = max(blocks, key=lambda b: (b[1], -abs(b[0] - W // 2) - abs(b[2] - L // 2)))
        blocks.append([t[0], t[1] + 1, t[2], "minecraft:blue_wool"])
    pal, out = [], []
    for x, y, z, st in blocks:
        if st not in pal: pal.append(st)
        out.append([x, y, z, pal.index(st)])
    return {"size": [W, fh, L], "palette": pal, "blocks": out}


def main(argv):
    dry = "--dry" in argv
    base = foundation_rows()
    java = []
    for fam, (civ, slots) in SLOTS.items():
        files = sorted(f for f in os.listdir(os.path.join(SRC, fam)) if f.endswith(".schem"))
        assert len(files) == 12, fam
        rows = []
        for f, slot in zip(files, slots):
            if (civ, slot) in SKIP:
                print(f"{civ:6} {slot:15} <- {f:24} BỎ QUA (giữ mẫu cũ)")
                continue
            t = convert(os.path.join(SRC, fam, f), base[f"{fam}/{f}"])
            w, h, d = t["size"]
            print(f"{civ:6} {slot:15} <- {f:24} khung {w}x{h}x{d}  {len(t['blocks'])} khối  nền={'có' if base[fam + '/' + f] else 'không'}")
            for s in [slot] + ALSO.get(slot, []):
                if not dry:
                    with open(os.path.join(OUT, f"{s}_{civ}.json"), "w") as o:
                        json.dump(t, o, separators=(",", ":"))
                rows.append(f'java.util.Map.entry("{s}", new int[]{{{w}, {h}, {d}}})')
        java.append(f'        java.util.Map.entry("{civ}", java.util.Map.ofEntries(\n            ' + ",\n            ".join(rows) + "))")
    print("\n// Building.VARIANT_FRAMES\n" + ",\n".join(java))


if __name__ == "__main__":
    main(sys.argv[1:])
