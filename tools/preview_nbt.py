#!/usr/bin/env python3
"""v616: preview .nbt buildings (vanilla structure, gzip) with the same renderer as import_litematic.py (not wired into the game).
Use: python3 tools/preview_nbt.py <.nbt folder> <out folder> [name filter prefix]
Writes <name>.png (three views) and prints size / block count."""
import glob, gzip, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from import_litematic import nbt, render

SKIP = {"air", "cave_air", "void_air", "structure_void", "jigsaw", "structure_block"}


def read(path):
    d = nbt(gzip.decompress(open(path, "rb").read()))
    pal = d["palette"] if "palette" in d else d["palettes"][0]
    cells = []
    for b in d["blocks"]:
        e = pal[b["state"]]
        n = e["Name"].replace("minecraft:", "")
        if n in SKIP: continue
        x, y, z = b["pos"]
        cells.append((x, y, z, n))
    return tuple(d["size"]), cells


if __name__ == "__main__":
    src, dst = sys.argv[1], sys.argv[2]
    flt = sys.argv[3] if len(sys.argv) > 3 else ""
    os.makedirs(dst, exist_ok=True)
    for f in sorted(glob.glob(os.path.join(src, "**", "*.nbt"), recursive=True)):
        stem = os.path.basename(f)[:-4]
        if flt and not stem.startswith(flt): continue
        size, cells = read(f)
        if not cells: continue
        render(cells, size, os.path.join(dst, stem + ".png"))
        print(stem, "size", size, "blocks", len(cells))
