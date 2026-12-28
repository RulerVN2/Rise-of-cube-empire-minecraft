#!/usr/bin/env python3
"""Split ChatGPT armour (art_override/<set>_layer_N.png + _overlay.png merged back) into a team dyed cloth layer (base, grey ~215) and a fixed colour layer (overlay).
Cloth = grey, smooth (little noise), light pixels; median filter + drop small specks so steel / mail isn't dyed in spots. Sets whose torso isn't dyed aren't split."""
import os, sys
import numpy as np
from PIL import Image, ImageFilter
HERE = os.path.dirname(os.path.abspath(__file__)); sys.path.insert(0, HERE)
import aoe2_sets as s
D = os.path.join(HERE, "art_override") + os.sep
METAL = ("cuirass", "plates", "lamellar", "pauldron_steel", "skirt_mail", "tassets", "gorget", "mail_collar")


def box(a, r):
    p = np.pad(a.astype(np.float64), r, mode="edge")
    out = np.zeros_like(a, dtype=np.float64)
    n = 2 * r + 1
    for dy in range(n):
        for dx in range(n):
            out += p[dy:dy + a.shape[0], dx:dx + a.shape[1]]
    return out / (n * n)


SRC = sys.argv[1] if len(sys.argv) > 1 else ""      # ChatGPT's 1024x512 source folder (armor/<set>_layer_N.png)


def down(path, f):
    a = np.asarray(Image.open(path).convert("RGB")).astype(np.float32)
    mag = (a[..., 0] > 230) & (a[..., 1] < 40) & (a[..., 2] > 230)
    al = (~mag).astype(np.float32)
    h, w = al.shape; sh, sw = h // f, w // f
    def bx(v): return v.reshape(sh, f, sw, f, *v.shape[2:]).mean(axis=(1, 3))
    A = bx(al); C = bx(a * al[..., None]) / np.maximum(A[..., None], 1e-6)
    out = np.zeros((sh, sw, 4), np.uint8); m = A > 0.5
    out[..., :3] = np.clip(C, 0, 255).astype(np.uint8); out[..., 3] = np.where(m, 255, 0); out[~m, :3] = 0
    return out


ACC = []


def accent(base, ov, full):
    """Shoulder band (top 6 rows of the arm faces) + belt (4 rows round the torso) drawn grey 215 so the game dyes team colour; only painted on pixels with armour."""
    for (x0, x1, y0, y1) in ((80, 112, 40, 46), (32, 80, 51, 55)):
        for y in range(y0, y1):
            shade = 1.0 if y == y0 else 0.94 if y == y1 - 1 else 0.98
            for x in range(x0, x1):
                if full[y, x, 3] > 0:
                    base[y, x] = (int(215 * shade),) * 3 + (255,); ov[y, x] = 0


def run():
    for x in s.SETS:
        name = x["id"]
        c = x["chest"]
        tint = c.get("body") == "tint"
        metal = c.get("sleeves") == "mail" or any(c.get(k) for k in METAL)
        for L in (1, 2):
            full = down(os.path.join(SRC, f"{name}_layer_{L}.png"), 8)
            mask = np.zeros(full.shape[:2], bool)
            if tint:
                rgb = full[..., :3].astype(float)
                lum = rgb.mean(2)
                sat = rgb.max(2) - rgb.min(2)
                m1 = box(lum, 1); sd = np.sqrt(np.maximum(box(lum * lum, 1) - m1 * m1, 0))
                lo = 130
                mask = (full[..., 3] > 0) & (sat < 14) & (lum >= lo) & (sd < 26)
                mi = Image.fromarray((mask * 255).astype(np.uint8)).filter(ImageFilter.MedianFilter(5))
                mask = np.asarray(mi) > 127
                mask &= full[..., 3] > 0
                if L == 1:
                    mask[:32, :64] = False
            base = np.zeros_like(full); ov = full.copy()
            if mask.any():
                g = full[mask][:, :3].astype(float)
                k = 215 / max(g.mean(), 1)
                base[mask, :3] = np.clip(g * k, 0, 255).astype(np.uint8); base[mask, 3] = 255
                if metal:                      # steel / mail: keep 30% real colour, 70% team colour (uniform by region, not spotty)
                    ov[mask, 3] = 80
                else:
                    ov[mask] = 0
            if L == 1 and (base[40:64, 32:112, 3] > 0).sum() < 0.08 * (full[40:64, 32:112, 3] > 0).sum():
                accent(base, ov, full)       # sets with no dyeable cloth: add a team colour belt + shoulder band
                ACC.append(name)
            Image.fromarray(base).save(D + f"{name}_layer_{L}.png"); Image.fromarray(ov).save(D + f"{name}_layer_{L}_overlay.png")


if __name__ == "__main__":
    run()
    print("accent added:", len(ACC), ACC)
