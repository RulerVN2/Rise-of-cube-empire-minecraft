#!/usr/bin/env python3
"""Gives every face of a converted model the same pixel size.

For models whose faces show swatches or crops of a palette texture whatever the size of the face (long beams look smeared, small bolts look noisy).
Every face gets its own piece of texture, as large as the face, made from the pixels it showed before: colours, plank lines, frames, rivets, stripes
and pictures stay the artist's, only their size on the model is even now. Pictures (badges, faces) keep their shape and are centred, never stretched.
Faces with the same source and size share a piece. Plank lines run along the longer side. Shapes and animations are not touched. Run it once per model
on the artist's texture: a second run would repaint its own result.
Usage: even_texels.py <name> <pixels per model unit> [texture file name, default <name>]"""
import hashlib, json, os, sys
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


def picture(sw):
    """a drawing such as a badge or a face: strong contrast that is neither lines nor a frame"""
    g = sw[2:-2, 2:-2, :3].astype(float).mean(-1)
    return g.std() > 28 and g.mean(1).std() > 6 and g.mean(0).std() > 6 and min(g.std(1).mean(), g.std(0).mean()) > 20


def bars(sw):
    """stripes: 'h' when the rows differ and each row is even, 'v' for columns"""
    g = sw[2:-2, 2:-2, :3].astype(float).mean(-1)
    if g.mean(1).std() > 18 and g.std(1).mean() < 10: return "h"
    if g.mean(0).std() > 18 and g.std(0).mean() < 10: return "v"


def hatched(sw):
    """slanted stripes: strong contrast that evens out along every row and column"""
    g = sw[2:-2, 2:-2, :3].astype(float).mean(-1)
    return g.std() > 20 and g.mean(1).std() < 4 and g.mean(0).std() < 4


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


def patch(T, v, dens):
    """what a face shows now, in face space (first corner top left), and the size of its new piece"""
    u = v[:, 3:]; w, h = (max(1, round(float(np.linalg.norm(v[a + 1, :3] - v[a, :3])) * dens)) for a in (0, 1))
    sw_, sh_ = (max(1, round(float(np.linalg.norm(u[a + 1] - u[a])))) for a in (0, 1))
    i, j = np.meshgrid((np.arange(sw_) + .5) / sw_, (np.arange(sh_) + .5) / sh_)
    at = u[0] + i[..., None] * (u[1] - u[0]) + j[..., None] * (u[3] - u[0])
    x = np.clip(at[..., 0].astype(int), 0, T.shape[1] - 1); y = np.clip(at[..., 1].astype(int), 0, T.shape[0] - 1)
    return T[y, x], w, h


def riveted(src):
    """a bright stud near each of the four corners"""
    g = src[..., :3].astype(float).mean(-1); n = len(g); a, b = n // 16, n // 4; mid = np.median(g)
    return all(g[y, x].max() - mid > 30 for y in (slice(a, b), slice(n - b, n - a)) for x in (slice(a, b), slice(n - b, n - a)))


def cut(k, size, edge):
    """positions 0..size-1 -> art rows: both edges kept, the middle repeated"""
    if size <= 2 * edge: return [i if i < (size + 1) // 2 else k - size + i for i in range(size)]
    return [i if i < edge else k - size + i if i >= size - edge else edge + (i - edge) % (k - 2 * edge) for i in range(size)]


def fine(src, sw, w, h):
    """32 px art keeps its own pixels: cut and repeated, never repainted (studs, ropes and badges are too thin for that)"""
    n = len(src); k = kind(sw); tiled = lambda a: a[np.ix_(np.arange(h) % len(a), np.arange(w) % len(a))]
    if picture(sw) and k != "glow" and not hatched(sw):
        edge = np.concatenate([src[2], src[-3], src[:, 2], src[:, -3]]); out = np.tile(np.median(edge, 0).astype(np.uint8), (h, w, 1))
        m = min(w, h, n); x, y = (w - m) // 2, (h - m) // 2
        out[y:y + m, x:x + m] = np.array(Image.fromarray(src).resize((m, m), Image.NEAREST)); return out
    if hatched(sw): return tiled(src)
    lum = src[..., :3].astype(float).mean(-1); lamp = lum[12:20, 12:20].mean() - np.concatenate([lum[2], lum[-3], lum[:, 2], lum[:, -3]]).mean() > 30
    if k == "glow" or lamp: return np.array(Image.fromarray(src).resize((w, h), Image.NEAREST))
    if k == "planks":                                   # lines along the longer side, board ends only at the ends of the face
        turn = h > w; a = src.transpose(1, 0, 2) if turn else src
        if turn: w, h = h, w
        out = a[np.ix_(np.arange(h) % n, cut(n, w, n // 8))]
        return out.transpose(1, 0, 2).copy() if turn else out
    edge = n // 4 if (k == "frame" or riveted(src)) and min(w, h) >= 3 * n // 4 else n // 8   # studs only where there is room for them
    return src[np.ix_(cut(n, h, edge), cut(n, w, edge))]


def make(src, w, h, rng):
    small = lambda a, b: np.array(Image.fromarray(src).resize((a, b), Image.NEAREST))
    if min(src.shape[:2]) < 8 or min(w, h) < 1: return small(w, h)
    sw = np.array(Image.fromarray(src).resize((16, 16), Image.BOX))
    if (sw[..., 3] < 250).any(): return small(w, h)
    if len(src) == 32 and src.shape[1] == 32: return fine(src, sw, w, h)
    if picture(sw) and kind(sw) != "glow":
        edge = np.concatenate([sw[1], sw[-2], sw[:, 1], sw[:, -2]]); back = np.median(edge, 0).astype(np.uint8)
        out = np.tile(back, (h, w, 1)); m = min(w, h); x, y = (w - m) // 2, (h - m) // 2
        how = Image.BOX if len(src) == 2 * m else Image.NEAREST   # from the art itself, not from the 16 px copy
        out[y:y + m, x:x + m] = np.array(Image.fromarray(src).resize((m, m), how)); return out
    if hatched(sw): return np.tile(sw[2:14, 2:14], (h // 12 + 1, w // 12 + 1, 1))[:h, :w]
    b = bars(sw)
    if b == "h": return np.array([[sw[y % 16, 8] for _ in range(w)] for y in range(h)])
    if b == "v": return np.array([[sw[8, x % 16] for x in range(w)] for _ in range(h)])
    return paint(sw, w, h, rng)


def main():
    name, dens = sys.argv[1], float(sys.argv[2]); tex = sys.argv[3] if len(sys.argv) > 3 else name
    mp, tp = os.path.join(ASSETS, "models/entity/roce", name + ".json"), os.path.join(ASSETS, "textures/entities/roce", tex + ".png")
    d = json.load(open(mp)); T = np.array(Image.open(tp).convert("RGBA")); TH, TW = T.shape[:2]
    assert [TW, TH] == d["tex"], "texture size differs from the model"
    jobs = {}
    for b in d["bones"]:
        for i, r in enumerate(np.array(b["q"], float).reshape(-1, 23)):
            src, w, h = patch(T, r[:20].reshape(4, 5), dens)
            jobs.setdefault((w, h, src.shape, src.tobytes()), (src, []))[1].append((b, i))
    order = sorted(jobs, key=lambda k: (-k[1], -k[0], hashlib.sha1(k[3]).hexdigest())); size = 64
    while True:                                         # shelves, highest pieces first; smallest square texture that holds them
        x = y = row = 0; at = {}
        for k in order:
            if x + k[0] > size: x, y, row = 0, y + row, 0
            if k[0] > size or y + k[1] > size: break
            at[k] = (x, y); x += k[0]; row = max(row, k[1])
        else: break
        size *= 2
    out = np.zeros((size, size, 4), np.uint8)
    for k in order:
        w, h = k[0], k[1]; x, y = at[k]; src, faces = jobs[k]
        out[y:y + h, x:x + w] = make(src, w, h, np.random.default_rng(list(hashlib.sha1(k[3]).digest()[:8]) + [w, h]))
        for b, i in faces:
            q = b["q"]; base = i * 23
            for c, (cu, cv) in enumerate(((0, 0), (w, 0), (w, h), (0, h))): q[base + c * 5 + 3] = x + cu; q[base + c * 5 + 4] = y + cv
    d["tex"] = [size, size]
    json.dump(d, open(mp, "w"), separators=(",", ":")); Image.fromarray(out).save(tp, optimize=True)
    print(name, "faces", sum(len(v[1]) for v in jobs.values()), "pieces", len(jobs), "texture %dx%d" % (size, size))


main()
