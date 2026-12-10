#!/usr/bin/env python3
"""v765: chuyển 2 cấu trúc phe Monsters của Reign of Nether (GPL-3.0, SoLegendary) sang mẫu công trình The Horde:
dark_watchtower -> watch_tower_horde and guard_tower_horde (RoN Monsters has no guard tower tier), stronghold -> keep_horde, laboratory -> university_horde, dungeon -> siege_workshop_horde. Dùng lại bộ chuyển của import_ron_nether.py.

Dùng:  python3 tools/import_ron_horde.py <thư mục chứa dark_watchtower.nbt, stronghold.nbt> [--dry]
"""
import json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import import_ron_nether as n

JOBS = [("dark_watchtower", "watch_tower_horde"), ("dark_watchtower", "guard_tower_horde"), ("stronghold", "keep_horde"), ("laboratory", "university_horde"), ("dungeon", "siege_workshop_horde"), ("graveyard", "barracks_horde"), ("iron_golem", "iron_golem_building"), ("mausoleum", "town_center_horde"), ("spider_lair", "swamp_nest_horde"), ("haunted_house", "house_horde")]   # v847: Haunted House = The Horde house (RoN); the old Bone House is in tools/art_packs/custom/bone_house_horde.json   # v838: Mausoleum = The Horde main building (RoN), Spider Lair = Swamp Nest   # v817: Iron Golem of RoN is a small structure that becomes the unit when built   # v787: Graveyard of RoN = basic monster building of The Horde


def add_team_marker(t):
    """Mẫu RoN không có khối màu người chơi: thêm một khối len xanh (blue_wool, PlayerColor đổi màu) lên đỉnh, như import_ron36.py."""
    if any("minecraft:blue_" in p for p in t["palette"]): return
    w, h, d = t["size"]
    top = max(t["blocks"], key=lambda b: (b[1], -abs(b[0] - w // 2) - abs(b[2] - d // 2)))
    if "minecraft:blue_wool" not in t["palette"]: t["palette"].append("minecraft:blue_wool")
    t["blocks"].append([top[0], top[1] + 1, top[2], t["palette"].index("minecraft:blue_wool")])
    t["size"] = [w, top[1] + 3, d]


def main(argv):
    src = next(a for a in argv if not a.startswith("--"))   # --only=mausoleum,spider_lair: chỉ chuyển những mẫu này
    only = [a[len("--only="):] for a in argv if a.startswith("--only=")]
    for ron, name in JOBS:
        if only and ron not in only[0].split(","): continue
        t = n.convert(os.path.join(src, ron + ".nbt"), None)
        t["palette"] = [("minecraft:iron_bars" if x == "minecraft:spawner" else x) for x in t["palette"]]   # spawner trống sẽ sinh heo: thay bằng song sắt
        add_team_marker(t)
        w, h, d = t["size"]
        print(f"{ron:16} -> {name:18} khung {w}x{h}x{d}  {len(t['blocks'])} khối  {len(t['palette'])} loại")
        special = sorted({p.split('[')[0] for p in t['palette'] if any(k in p for k in ('banner', 'sign', 'chest', 'barrel', 'head', 'skull', 'bed', 'spawner', 'lava', 'fire', 'blue_'))})
        print("   đặc biệt:", special)
        if "--dry" not in argv:
            with open(os.path.join(n.OUT, name + ".json"), "w") as o:
                json.dump(t, o, separators=(",", ":"))


if __name__ == "__main__":
    main(sys.argv[1:])
