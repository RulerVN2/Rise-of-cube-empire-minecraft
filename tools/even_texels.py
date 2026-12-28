#!/usr/bin/env python3
"""Gives every face of a converted model the same pixel size.

For models whose faces each show one whole swatch of a palette texture, whatever the size of the face (long beams look smeared, small bolts look noisy).
Every face gets its own piece of texture, as large as the face, made from the pixels of the swatch it had: colours, plank lines, frames and rivets stay the
artist's, only their size on the model is even now. Faces of the same size and swatch share a piece. Plank lines run along the longer side of a face.
Shapes and animations are not touched. Run it once per model: the result has no swatches left, so a second run stops with a message.
Usage: even_texels.py <name> <pixels per model unit> [swatch size, default 16]"""
import json, os, sys
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src/main/resources/assets/reignofnether")


def kind(sw):
    """glow: bright middle; frame: border + rivets; planks: dark lines from side to side; plain: grain only"""
    c = sw[..., :3].astype(float); n = len(c); ring = lambda k: np.concatenate([c[k, k:n - k], c[n - 1 - k, k:n - k], c[k:n - k, k], c[k:n - k, n - 1 - k]]).mean(0)
    mid = c[n // 2 - 2:n // 2 + 2, n // 2 - 2:n // 2 + 2].mean((0, 1)); far = lambda k: np.abs(ring(k) - mid).max()
    if far(4) > 14 and far(1) > far(4): return "glow"                       # gets brighter all the way to the middle
    side = lambda x: np.abs(c[3:-3, x].mean(0) - mid).max()
    if side(0) > 12 and side(-1) > 12: return "frame"
    return "planks" if len(plank_lines(sw)) >= 2 else "plain"


def plank_lines(sw):
    g = sw[..., :3].astype(float).mean((1, 2)); n = len(g)
    return [i for i in range(1, n) if g[i] < g[i - 1] - 8 and (i == n - 1 or g[i] < g[i + 1] - 8)]


def spread(k, n):
    """positions 0..k-1 -> swatch rows for shaded plain faces: light top, dark bottom, the middle repeated"""
    top = min(n // 4, max(1, k // 4)) if k > 2 else 0
    return [i if i < top else n // 4 + (i - top) % (n - n // 4) for i in range(k)]


def streaks(row, w, rng):
    """w pixels of one swatch row; neighbours often share a pixel, so the grain runs along the face"""
    n = len(row); out = np.zeros((w, 4), np.uint8); x = 0
    while x < w:
        k = int(rng.integers(2, 7)); out[x:x + k] = row[rng.integers(0, n)]; x += k
    return out


def paint(sw, w, h, rng):
    n = len(sw); k = kind(sw)
    if k == "glow":
        return np.array(Image.fromarray(sw).resize((w, h), Image.BOX))
    if k == "planks":
        turn = h > w
        if turn: w, h = h, w
        lines = plank_lines(sw); step = lines[1] - lines[0]
        count = max(1, round(h / step)); out = np.zeros((h, w, 4), np.uint8); body = [i for i in range(n) if i not in lines]
        for p in range(count):                          # whole boards only, one line under each board but the last
            a, b = round(p * h / count), round((p + 1) * h / count); src = rng.integers(0, 3) * step
            board = [i for i in range(src, src + step) if i in body] or body
            for y in range(a, b):
                r = lines[0] if y == b - 1 and p < count - 1 else board[min(len(board) - 1, (y - a) * len(board) // max(1, b - a))]
                out[y] = sw[r, rng.integers(0, n, w)] if r == lines[0] else streaks(sw[r], w, rng)
        return out.transpose(1, 0, 2) if turn else out
    if k == "plain":
        turn = h > w
        if turn: w, h = h, w                            # light side: top, or left on an upright face
        out = np.array([streaks(sw[y], w, rng) for y in spread(h, n)])
        return out.transpose(1, 0, 2) if turn else out
    if k == "frame":
        mid = sw[3:-3, 3:-3].reshape(-1, 4); lum = mid[:, :3].astype(float).mean(1); mid = mid[np.abs(lum - np.median(lum)) < 12]
        out = mid[rng.integers(0, len(mid), (h, w))]
        if min(w, h) >= 3:                              # the drawn frame: one pixel all round, light from the top left as on the swatch
            out[0] = sw[0, n // 2]; out[-1] = sw[-1, n // 2]; out[:, 0] = sw[n // 2, 0]; out[:, -1] = sw[n // 2, -1]
        if min(w, h) >= 6:
            out[1, 1:-1] = sw[1, n // 2]; out[1:-1, 1] = sw[n // 2, 1]
        if min(w, h) >= 8:
            edge = sw[2:4, 2:4].reshape(-1, 4); rivet = edge[np.argmax(edge[:, :3].astype(int).sum(1))]
            for y in (2, h - 3):
                for x in (2, w - 3): out[y, x] = rivet
    return out


def main():
    name, dens = sys.argv[1], float(sys.argv[2]); n = int(sys.argv[3]) if len(sys.argv) > 3 else 16
    mp, tp = os.path.join(ASSETS, "models/entity/roce", name + ".json"), os.path.join(ASSETS, "textures/entities/roce", name + ".png")
    d = json.load(open(mp)); T = np.array(Image.open(tp).convert("RGBA")); TH, TW = T.shape[:2]
    assert [TW, TH] == d["tex"], "texture size differs from the model"
    jobs, keep = {}, 0
    for b in d["bones"]:
        q = np.array(b["q"], float).reshape(-1, 23)
        for i, r in enumerate(q):
            v = r[:20].reshape(4, 5); u = v[:, 3:]; lo, hi = u.min(0), u.max(0)
            if not (np.allclose(hi - lo, n) and np.allclose(lo % n, 0)): keep += 1; continue
            w, h = (max(1, round(float(np.linalg.norm(v[a + 1, :3] - v[a, :3])) * dens)) for a in (0, 1))
            jobs.setdefault((int(lo[0]), int(lo[1]), w, h), []).append((b, i))
    if not jobs or keep: sys.exit("%s: %d faces do not show a whole %d px swatch, nothing done" % (name, keep, n))
    order = sorted(jobs, key=lambda k: (-k[3], -k[2], k)); size = 64
    while True:                                         # shelves, highest pieces first; smallest square texture that holds them
        x = y = row = 0; at = {}
        for k in order:
            if x + k[2] > size: x, y, row = 0, y + row, 0
            if k[2] > size or y + k[3] > size: break
            at[k] = (x, y); x += k[2]; row = max(row, k[3])
        else: break
        size *= 2
    out = np.zeros((size, size, 4), np.uint8)
    for j, k in enumerate(order):
        sx, sy, w, h = k; x, y = at[k]; out[y:y + h, x:x + w] = paint(T[sy:sy + n, sx:sx + n], w, h, np.random.default_rng([sx, sy, w, h]))
        for b, i in jobs[k]:
            q = b["q"]; base = i * 23
            for c, (cu, cv) in enumerate(((0, 0), (w, 0), (w, h), (0, h))): q[base + c * 5 + 3] = x + cu; q[base + c * 5 + 4] = y + cv
    d["tex"] = [size, size]
    json.dump(d, open(mp, "w"), separators=(",", ":")); Image.fromarray(out).save(tp, optimize=True)
    print(name, "faces", sum(map(len, jobs.values())), "pieces", len(jobs), "texture %dx%d" % (size, size), {(k[0] // n, k[1] // n): kind(T[k[1]:k[1] + n, k[0]:k[0] + n]) for k in order})


main()
