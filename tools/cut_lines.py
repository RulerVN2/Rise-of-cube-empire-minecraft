#!/usr/bin/env python3
"""v779: thu nho cong trinh bang cach BO NGUYEN HANG / COT / TANG lap lai (khong lay mau tung o, khong lam mat block le).
Bo theo cap doi xung qua tam (x va W-1-x, z va L-1-z) nen cong trinh doi xung giu duoc doi xung. Moi lan bo hang co chi phi
thap nhat: so o khac hang ke ben (hang giong hang ke = bo khong mat gi). Hang bien (tuong ngoai) khong bao gio bi bo.
Dung: python3 tools/cut_lines.py <src.json> <W> <H> <L> <out.json>"""
import json, sys


def cost_line(m, axis, i, lo, hi, size):
    """Chi phi bo hang i: so o cua hang khac o tuong ung o hang i-1 (hoac i+1, lay min)."""
    def cell(j, a, b):
        k = {0: (j, a, b), 1: (a, j, b), 2: (a, b, j)}[axis]
        return m.get(k)
    rng = {0: (size[1], size[2]), 1: (size[0], size[2]), 2: (size[0], size[1])}[axis]
    best = None
    for nb in (i - 1, i + 1):
        c = 0
        for a in range(rng[0]):
            for b in range(rng[1]):
                v = cell(i, a, b)
                if v is not None and v != cell(nb, a, b):
                    c += 1
        best = c if best is None else min(best, c)
    return best


def remove(m, axis, i):
    out = {}
    for k, v in m.items():
        j = k[axis]
        if j == i: continue
        if j > i: k = tuple(c - 1 if n == axis else c for n, c in enumerate(k))
        out[k] = v
    return out


def cut(d, W, H, L):
    pal = d["palette"]
    m = {(x, y, z): pal[i] for x, y, z, i in d["blocks"]}
    size = list(d["size"])
    # y: tang -1 (mong) co the co -> dich len 1 de lam viec voi chi so khong am
    m = {(x, y + 1, z): v for (x, y, z), v in m.items()}
    size[1] += 1
    for axis, target in ((0, W), (2, L), (1, H + 1)):
        while size[axis] > target:
            n = size[axis]
            need = size[axis] - target
            cands = []
            lo, hi = (1, n - 1) if axis != 1 else (2, n - 1)   # giu hang bien; y: giu mong (0) va tang 1 (san)
            if axis == 1:
                # y: bo tung tang (khong doi xung)
                for i in range(lo, hi):
                    cands.append((cost_line(m, axis, i, lo, hi, size), i, None))
            else:
                for i in range(lo, hi):
                    j = n - 1 - i
                    if i < j and need >= 2:
                        cands.append(((cost_line(m, axis, i, lo, hi, size) + cost_line(m, axis, j, lo, hi, size)), i, j))
                    elif i == j and need == 1:
                        cands.append((cost_line(m, axis, i, lo, hi, size), i, None))
                if need == 1 and not any(c[2] is None for c in cands):   # chan -> bo 1 hang lech tam
                    for i in range(lo, hi):
                        cands.append((cost_line(m, axis, i, lo, hi, size), i, None))
            cost, i, j = min(cands, key=lambda c: (c[0], abs(c[1] - n / 2)))
            if j is not None:
                m = remove(m, axis, j); m = remove(m, axis, i); size[axis] -= 2
            else:
                m = remove(m, axis, i); size[axis] -= 1
    m = {(x, y - 1, z): v for (x, y, z), v in m.items()}
    size[1] -= 1
    core = (size[0] // 2, 0, size[2] // 2)
    m.pop(core, None)
    npal, blocks = [], []
    for (x, y, z), v in sorted(m.items(), key=lambda kv: (kv[0][1], kv[0][2], kv[0][0])):
        if v not in npal: npal.append(v)
        blocks.append([x, y, z, npal.index(v)])
    return {"size": size, "palette": npal, "blocks": blocks}


if __name__ == "__main__":
    src, W, H, L, out = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), int(sys.argv[4]), sys.argv[5]
    d = cut(json.load(open(src)), W, H, L)
    json.dump(d, open(out, "w")); open(out, "a").write("\n")
    print(out, d["size"], len(d["blocks"]))
