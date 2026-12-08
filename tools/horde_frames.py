#!/usr/bin/env python3
"""Cắt mẫu Horde (<slot>_horde.json) sát phần có khối và in bảng khung riêng của Horde (dán vào Building.HORDE_FRAMES).

Chạy sau tools/import_packs.py. Mỗi mẫu: bỏ hàng/cột trống ở rìa (x, z), dịch về gốc, size = hộp bao tight;
chiều cao khung = tầng cao nhất + 2 (chừa 1 tầng trống), không vượt chiều cao khung chung.
Chỉ xử lý các slot đã nhập từ Pack2; tháp / Keep (mẫu cũ) giữ nguyên.
"""
import json, sys, pathlib
ROOT = pathlib.Path(__file__).resolve().parent.parent
D = ROOT / "src/main/resources/data/aoe2/buildings"
SLOTS = ["town_center", "house", "lumber_camp", "mining_camp", "mill", "barracks", "stable", "blacksmith",
         "siege_workshop", "university", "witch_hut", "crypt", "swamp_nest"]
BASE_H = {"town_center": 12, "house": 9, "lumber_camp": 7, "mining_camp": 7, "mill": 10, "barracks": 10, "stable": 9, "blacksmith": 11,
          "siege_workshop": 13, "university": 14, "witch_hut": 13, "crypt": 13, "swamp_nest": 8}
dry = "--dry" in sys.argv
for s in SLOTS:
    p = D / f"{s}_horde.json"
    t = json.loads(p.read_text())
    b = t["blocks"]
    x0, x1 = min(e[0] for e in b), max(e[0] for e in b)
    z0, z1 = min(e[2] for e in b), max(e[2] for e in b)
    ymax = max(e[1] for e in b)
    w, d = x1 - x0 + 1, z1 - z0 + 1
    h = min(BASE_H[s], ymax + 2)
    t["size"] = [w, h, d]
    cx, cz = w // 2, d // 2                                  # ô lõi của khung: lõi công trình đặt ở đây, nên bỏ khối mẫu trùng ô này (y=0)
    t["blocks"] = [[e[0] - x0, e[1], e[2] - z0, e[3]] for e in b if not (e[0] - x0 == cx and e[1] == 0 and e[2] - z0 == cz)]
    if not dry:
        p.write_text(json.dumps(t, separators=(",", ":")))
    print(f'        entry("{s}", {w}, {h}, {d}),  # {len(t["blocks"])} khối')
