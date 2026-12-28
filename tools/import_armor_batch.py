#!/usr/bin/env python3
"""Import a batch of armour drawn by ChatGPT: python3 tools/import_armor_batch.py <unpacked folder>.
The folder holds <id>_layer_1.png, <id>_layer_2.png, *_overlay.png, <id>_extra.png and Thiet_ke.csv.
- Check sizes (128x64 for layers, 128x192 for extra), copy into textures/models/armor/.
- Update assets/aoe2/armor_extras.json (id -> own boxes) from the CSV column 'khối riêng / màu'."""
import csv, json, os, re, shutil, sys
from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
ARM = os.path.join(ROOT, "src/main/resources/assets/aoe2/textures/models/armor")
EXTRAS = os.path.join(ROOT, "src/main/resources/assets/aoe2/armor_extras.json")
PARTS = {"PAULDRON": ["pauldron_r", "pauldron_l"], "CREST": ["crest"], "PLUME": ["plume"], "HORN": ["horn_r", "horn_l"],
         "CAPE": ["cape"], "TASSET": ["tasset"], "BRACER": ["bracer_r", "bracer_l"]}

def main(src):
    extras = json.load(open(EXTRAS, encoding="utf-8")) if os.path.exists(EXTRAS) else {}
    ids = []
    with open(os.path.join(src, "Thiet_ke.csv"), encoding="utf-8-sig") as f:
        for row in csv.DictReader(f):
            uid = row["id"].strip()
            ids.append(uid)
            cell = row.get("khối riêng / màu", "")
            parts = []
            for key, names in PARTS.items():
                if key in cell.upper():
                    parts += names
            if parts: extras[uid] = parts
            else: extras.pop(uid, None)
    for uid in ids:
        for n, size in (("_layer_1", (128, 64)), ("_layer_2", (128, 64)), ("_layer_1_overlay", (128, 64)), ("_layer_2_overlay", (128, 64))):
            p = os.path.join(src, uid + n + ".png")
            if not os.path.exists(p): print("THIẾU", p); continue
            im = Image.open(p)
            if im.size != size: print("SAI KÍCH THƯỚC", p, im.size); continue
            shutil.copy(p, os.path.join(ARM, uid + n + ".png"))
        if uid in extras:
            p = os.path.join(src, uid + "_extra.png")
            if os.path.exists(p) and Image.open(p).size == (128, 192): shutil.copy(p, os.path.join(ARM, uid + "_extra.png"))
            else: print("extra lỗi / thiếu cho", uid); extras.pop(uid)
    json.dump(extras, open(EXTRAS, "w", encoding="utf-8"), ensure_ascii=False, indent=1, sort_keys=True)
    print("đã nhập", len(ids), "đơn vị; có khối riêng:", sorted(k for k in extras if k in ids))

if __name__ == "__main__":
    main(sys.argv[1])
