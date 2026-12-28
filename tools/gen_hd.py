#!/usr/bin/env python3
"""Higher resolution + detail (HD) for weapons, shields, armour icons (16 -> 64), worn armour layers (64x32 -> 128x64)
and soldier skins (64x64 -> 128x128). Run AFTER gen_textures/gen_units (build_all calls it). Only processes images at original size,
so running repeatedly doesn't double. Preview: python3 tools/gen_hd.py --preview out.png

Items: EPX x2 twice (smooth diagonals, keep pixel art) -> remove thick border, redraw a same-tone 1px dark border ->
rounded shading (light from top left) + metal highlights + wood/leather grain.
Armour/skins: EPX x2, real chainmail rings (each cell a ring with a hole, lit top left), emboss + cloth/metal grain."""
import os, sys, zlib
import numpy as np
from PIL import Image, ImageFilter

HERE = os.path.dirname(os.path.abspath(__file__))
TEX = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures")
ITEM_DIR = os.path.join(TEX, "item")
ARMOR_DIR = os.path.join(TEX, "models", "armor")
SKIN_DIR = os.path.join(TEX, "entity", "unit")
MASK_DIR = os.path.join(HERE, "_hdmask")
LUMA = np.array([0.299, 0.587, 0.114])


# ------------------------------------------------------------------ EPX (Scale2x)
def _eq(x, y, tol):
    return np.abs(x.astype(int) - y.astype(int)).sum(axis=2) <= tol


def epx(a, tol=8):
    a = a.copy()
    a[a[..., 3] == 0] = 0
    p = np.pad(a, ((1, 1), (1, 1), (0, 0)), mode="edge")
    P, A, B, C, D = a, p[:-2, 1:-1], p[1:-1, 2:], p[1:-1, :-2], p[2:, 1:-1]

    def e(x, y):
        return _eq(x, y, tol)
    c1 = e(C, A) & ~e(C, D) & ~e(A, B)
    c2 = e(A, B) & ~e(A, C) & ~e(B, D)
    c3 = e(D, C) & ~e(D, B) & ~e(C, A)
    c4 = e(B, D) & ~e(B, A) & ~e(D, C)
    H, W = a.shape[:2]
    out = np.zeros((H * 2, W * 2, 4), np.uint8)
    out[0::2, 0::2] = np.where(c1[..., None], A, P)
    out[0::2, 1::2] = np.where(c2[..., None], B, P)
    out[1::2, 0::2] = np.where(c3[..., None], C, P)
    out[1::2, 1::2] = np.where(c4[..., None], D, P)
    return out


def _blur(arr, sigma):
    im = Image.fromarray(np.clip(arr * 255, 0, 255).astype(np.uint8), "L").filter(ImageFilter.GaussianBlur(sigma))
    return np.asarray(im).astype(float) / 255.0


def _sat(rgb):
    mx, mn = rgb.max(axis=-1), rgb.min(axis=-1)
    return (mx - mn) / np.maximum(mx, 1)


# ------------------------------------------------------------------ 16x16 items -> 64x64
def hd_item(img, seed, scale=4, peel=1):
    """peel=0: keep the original border (shields), no new border."""
    rng = np.random.default_rng(zlib.crc32(seed.encode()))
    a = np.array(img.convert("RGBA"))
    H, W = a.shape[:2]
    al = a[..., 3] >= 128
    a[~al] = 0
    rgb = a[..., :3].astype(float)
    lum = rgb @ LUMA
    pa = np.pad(al, 1)
    full = pa[:-2, 1:-1] & pa[2:, 1:-1] & pa[1:-1, :-2] & pa[1:-1, 2:]
    ol = al & ~full & (lum < 95) & (peel > 0)    # original's dark outer edge
    for _ in range(peel - 1):                    # shield: 2 layer thick border
        po = np.pad(ol | ~al, 1, constant_values=True)
        touch = po[:-2, 1:-1] | po[2:, 1:-1] | po[1:-1, :-2] | po[1:-1, 2:]
        ol = ol | (al & touch & (lum < 95))
    inner = al & ~ol
    pi = np.pad(inner, 1)
    prgb = np.pad(rgb, ((1, 1), (1, 1), (0, 0)))
    acc = np.zeros((H, W, 3))
    n = np.zeros((H, W))
    for dy in (-1, 0, 1):
        for dx in (-1, 0, 1):
            if dx or dy:
                m = pi[1 + dy:1 + dy + H, 1 + dx:1 + dx + W]
                acc += prgb[1 + dy:1 + dy + H, 1 + dx:1 + dx + W] * m[..., None]
                n += m
    rep = ol & (n > 0)
    b3 = a[..., :3]
    b3[rep] = np.clip((acc / np.maximum(n, 1)[..., None])[rep] * 0.78, 0, 255).astype(np.uint8)
    base = a
    s = 1
    while s < scale:
        base = epx(base, 10)
        s *= 2
    S = scale
    f = base[..., :3].astype(float)
    sil = base[..., 3] >= 128
    # --- rounded shading from the blurred alpha
    bl = _blur(sil.astype(float), S * 0.42)
    gy, gx = np.gradient(bl)
    shade = np.clip((gx + gy) * 2.1, -0.62, 0.62)
    f *= (1.0 + 0.55 * shade)[..., None]
    lum2 = f @ LUMA
    sat2 = _sat(f / 255.0)
    metal = (sat2 < 0.2) & (lum2 > 110)
    f += (np.clip(shade - 0.16, 0, 1) * 150 * metal)[..., None]             # metal highlight on the top left edge
    # --- v188: Phong style reflection (light top left) on a blurred height + cavity + rim light
    hgt = _blur(sil.astype(float), S * 0.75) * S * 1.6
    hy, hx = np.gradient(hgt)
    nx, ny, nz = -hx, -hy, np.ones_like(hx)
    nl = np.sqrt(nx * nx + ny * ny + nz * nz)
    Hv = np.array([-0.42, -0.42, 0.95]); Hv /= np.linalg.norm(Hv)
    spec = np.clip((nx * Hv[0] + ny * Hv[1] + nz * Hv[2]) / nl, 0, 1) ** 60
    glossy = (sat2 < 0.34) | (lum2 > 150)                       # metal / gold
    f += (spec * np.where(metal, 62.0, np.where(glossy, 34.0, 12.0)))[..., None]
    l01 = (f @ LUMA) / 255.0
    cav = np.clip(_blur(l01, S * 0.6) - l01, 0, 0.5)             # darker than surroundings = cavity, darken more
    f *= (1.0 - 0.9 * cav)[..., None]
    rim = np.clip(bl - _blur(sil.astype(float), S * 1.3), 0, 1)   # bottom right edge slightly darker, top left slightly lighter
    f *= (1.0 - 0.35 * np.clip(-(gx + gy) * 3.0, 0, 1) * (rim > -1))[..., None]
    # --- material grain
    warm = (sat2 > 0.28) & (lum2 < 175)
    noise = rng.normal(0, 1, f.shape[:2])
    streak = np.sin((np.arange(f.shape[0])[:, None] + np.arange(f.shape[1])[None, :]) * 1.7) * 0.5
    f *= (1.0 + (0.035 * noise + 0.03 * streak * warm + 0.012 * noise * ~warm))[..., None]
    # --- same-tone 1px dark border
    pe = np.pad(sil, 1)
    er = pe[:-2, 1:-1] & pe[2:, 1:-1] & pe[1:-1, :-2] & pe[1:-1, 2:] & sil
    edge = sil & ~er
    if peel > 0:
        f[edge] = f[edge] * 0.30 + np.array([14.0, 12.0, 22.0]) * 0.55
    out = np.zeros(f.shape[:2] + (4,), np.uint8)
    out[..., :3] = np.clip(f, 0, 255).astype(np.uint8)
    out[..., 3] = np.where(sil, 255, 0)
    out[~sil] = 0
    return Image.fromarray(out, "RGBA")


# ------------------------------------------------------------------ armour layer 64x32 -> 128x64 / skin 64x64 -> 128x128
RING = np.array([[0.74, 1.14, 1.22, 0.80],
                 [1.10, 0.46, 0.52, 0.88],
                 [1.04, 0.50, 0.48, 0.76],
                 [0.72, 0.92, 0.82, 0.60]])


def _emboss(f, alpha, k):
    lum = f @ LUMA
    pl = np.pad(lum, 1, mode="edge")
    pa = np.pad(alpha, 1)
    tl = np.where(pa[:-2, :-2], pl[:-2, :-2], lum)
    br = np.where(pa[2:, 2:], pl[2:, 2:], lum)
    e = np.clip(tl - br, -45, 45)
    return f + k * e[..., None]


def hd_layer(img, seed, mail=None, emboss=0.40, grain=0.02):
    rng = np.random.default_rng(zlib.crc32(seed.encode()))
    a = np.array(img.convert("RGBA"))
    h, w = a.shape[:2]
    up = epx(a, 7)
    f = up[..., :3].astype(float)
    al = up[..., 3] > 0
    if mail is not None:
        m1 = np.asarray(mail) > 0
        m1 &= a[..., 3] > 0
        rgb1 = a[..., :3].astype(float)
        sat1 = _sat(rgb1 / 255.0)
        lum1 = rgb1 @ LUMA
        m1 &= (sat1 < 0.30) & (lum1 < 232) & (lum1 > 40)
        # average colour per 2x2 ring cell (original integer points)
        mean = np.zeros((h, w, 3))
        cnt = np.zeros((h, w))
        for y in range(0, h, 2):
            for x in range(0, w, 2):
                blk = m1[y:y + 2, x:x + 2]
                if blk.any():
                    cols = rgb1[y:y + 2, x:x + 2][blk]
                    mean[y:y + 2, x:x + 2] = cols.mean(axis=0)
                    cnt[y:y + 2, x:x + 2] = 1
        m2 = np.repeat(np.repeat(m1 & (cnt > 0), 2, 0), 2, 1)
        mean2 = np.repeat(np.repeat(mean, 2, 0), 2, 1)
        pat = np.tile(RING, (h // 2 + 1, w // 2 + 1))[:h * 2, :w * 2]
        f = np.where(m2[..., None], mean2 * pat[..., None], f)
        emb_mask = ~m2
    else:
        emb_mask = np.ones(al.shape, bool)
    f2 = _emboss(f, al, emboss)
    f = np.where(emb_mask[..., None], f2, f)
    f *= (1.0 + grain * rng.normal(0, 1, f.shape[:2]))[..., None]
    out = np.zeros(up.shape, np.uint8)
    out[..., :3] = np.clip(f, 0, 255).astype(np.uint8)
    out[..., 3] = up[..., 3]
    out[~al] = 0
    return Image.fromarray(out, "RGBA")


def hd_skin(img, seed):
    return hd_layer(img, seed, None, emboss=0.30, grain=0.015)


# ------------------------------------------------------------------ run everything
ITEM_SKIP = ("summon_card", "spawn_egg", "lumber_camp", "mining_camp", "mill", "town_center")


def is_gear_item(name):
    if any(k in name for k in ITEM_SKIP):
        return False
    return True


def run():
    n = 0
    for f in sorted(os.listdir(ITEM_DIR)):
        if not f.endswith(".png") or not is_gear_item(f):
            continue
        p = os.path.join(ITEM_DIR, f)
        im = Image.open(p)
        if im.size != (16, 16):
            continue
        hd_item(im, f, peel=0 if 'shield' in f else 1).save(p)
        n += 1
    for f in sorted(os.listdir(ARMOR_DIR)):
        if not f.endswith(".png"):
            continue
        p = os.path.join(ARMOR_DIR, f)
        im = Image.open(p)
        if im.size != (64, 32):
            continue
        sid, rest = f[:-4].split("_layer_")
        layer = rest[0]
        overlay = rest.endswith("overlay")
        mp = os.path.join(MASK_DIR, f"{sid}_layer_{layer}.png")
        mail = Image.open(mp) if (overlay and os.path.exists(mp)) else None
        hd_layer(im, f, mail).save(p)
        n += 1
    for f in sorted(os.listdir(SKIN_DIR)):
        p = os.path.join(SKIN_DIR, f)
        im = Image.open(p)
        if im.size == (64, 64):
            hd_skin(im, f).save(p)
            n += 1
    print(f"ok: HD ({n} textures)")


# ------------------------------------------------------------------ preview
def _dye(T, O, color):
    r, g, b = (color >> 16) & 255, (color >> 8) & 255, color & 255
    t = np.array(T.convert("RGBA")).astype(float)
    t[..., 0] *= r / 255.0; t[..., 1] *= g / 255.0; t[..., 2] *= b / 255.0
    out = Image.fromarray(t.astype(np.uint8), "RGBA")
    out.alpha_composite(O.convert("RGBA"))
    return out


def _doll(sid, color, k, root=None):
    root = root or TEX
    skin = Image.open(os.path.join(root, "entity", "unit", sid + ".png")).convert("RGBA")
    body = skin.copy()
    for l in (1, 2):
        T = Image.open(os.path.join(root, "models", "armor", f"{sid}_layer_{l}.png"))
        O = Image.open(os.path.join(root, "models", "armor", f"{sid}_layer_{l}_overlay.png"))
        body.alpha_composite(_dye(T, O, color))

    def crop(x, y, w, h):
        return body.crop((x * k, y * k, (x + w) * k, (y + h) * k))
    out = Image.new("RGBA", (16 * k, 32 * k), (0, 0, 0, 0))
    out.paste(crop(8, 8, 8, 8), (4 * k, 0)); out.paste(crop(20, 20, 8, 12), (4 * k, 8 * k))
    arm = crop(44, 20, 4, 12)
    out.paste(arm, (0, 8 * k)); out.paste(arm.transpose(Image.FLIP_LEFT_RIGHT), (12 * k, 8 * k))
    leg = crop(4, 20, 4, 12)
    out.paste(leg, (4 * k, 20 * k)); out.paste(leg.transpose(Image.FLIP_LEFT_RIGHT), (8 * k, 20 * k))
    return out


def preview(path, ids=None, color=0x2F5FD0, old_root=None):
    """Top row: 1x version (if old_root), bottom row: current HD."""
    ids = ids or ["militia", "long_swordsman", "elite_longbowman", "elite_throwing_axeman", "elite_cataphract",
                  "elite_mangudai", "champion", "rocket_soldier"]
    rows = 2 if old_root else 1
    sheet = Image.new("RGBA", (len(ids) * 176, rows * 340 + 10), (46, 52, 60, 255))
    for n, i in enumerate(ids):
        r = 0
        if old_root:
            d = _doll(i, color, 1, old_root)
            sheet.alpha_composite(d.resize((16 * 10, 32 * 10), Image.NEAREST), (n * 176 + 8, 8))
            r = 1
        d = _doll(i, color, 2)
        sheet.alpha_composite(d.resize((16 * 10, 32 * 10), Image.NEAREST), (n * 176 + 8, r * 340 + 8))
    sheet.save(path)


if __name__ == "__main__":
    if len(sys.argv) > 2 and sys.argv[1] == "--preview":
        preview(sys.argv[2], old_root=sys.argv[3] if len(sys.argv) > 3 else None)
    else:
        run()
