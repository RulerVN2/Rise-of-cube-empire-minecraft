#!/usr/bin/env python3
"""v619: Sponge Schematic (.schem v2/v3) -> data/aoe2/buildings/<id>.json (size, palette, blocks [x,y,z,idx]).
Use: python3 tools/import_schem_one.py <file.schem> <out.json> [--clear x,y,z] [--swap old_name=new_name ...]
Drop air blocks; --clear empties a cell (the building's core cell); --swap renames blocks (e.g. nether_portal=purple_stained_glass)."""
import gzip, json, os, sys
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from import_litematic import nbt, render

def main():
    src, dst = sys.argv[1], sys.argv[2]
    clear, swap = set(), {}
    a = sys.argv[3:]
    while a:
        k = a.pop(0)
        if k == "--clear": clear.add(tuple(int(v) for v in a.pop(0).split(",")))
        elif k == "--swap":
            while a and "=" in a[0]:
                o, n = a.pop(0).split("="); swap[o] = n
    d = nbt(gzip.decompress(open(src, "rb").read()))
    s = d.get("Schematic", d)
    W, H, L = s["Width"], s["Height"], s["Length"]
    b = s.get("Blocks", s)
    pal = b["Palette"] if "Palette" in b else s["Palette"]          # v3: Blocks.Palette; v2: Palette at root
    names = {v: k for k, v in pal.items()}
    raw = b["Data"] if "Data" in b else s["BlockData"]
    data, i, cur = [], 0, bytes(raw)
    while i < len(cur):
        v = sh = 0
        while True:
            c = cur[i]; i += 1; v |= (c & 127) << sh; sh += 7
            if not c & 128: break
        data.append(v)
    assert len(data) == W * H * L, (len(data), W * H * L)
    out_pal, idx, blocks, cells = [], {}, [], []
    for n, v in enumerate(data):
        st = names[v]
        if st.split("[")[0] in ("minecraft:air", "minecraft:cave_air"): continue
        x, z, y = n % W, (n // W) % L, n // (W * L)
        if (x, y, z) in clear: continue
        base, _, props = st.partition("[")
        if base.replace("minecraft:", "") in swap:
            st = "minecraft:" + swap[base.replace("minecraft:", "")]
        if st not in idx: idx[st] = len(out_pal); out_pal.append(st)
        blocks.append([x, y, z, idx[st]]); cells.append((x, y, z, st.split("[")[0].replace("minecraft:", "")))
    json.dump({"size": [W, H, L], "palette": out_pal, "blocks": blocks}, open(dst, "w"), separators=(",", ":"))
    print("size", (W, H, L), "blocks", len(blocks), "palette", len(out_pal))
    render(cells, (W, H, L), os.path.splitext(dst)[0].split("/")[-1] + "_preview.png")

if __name__ == "__main__": main()
