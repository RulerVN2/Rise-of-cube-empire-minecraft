#!/usr/bin/env python3
"""Each civ's tech tree image, AoE2 table layout: one card per building, columns = ages, arrows = upgrade / prerequisite.
Red X + faded = the civ does NOT have it (common things the civ lacks); OTHER civs' unique things aren't shown; gold border + star = the civ's unique unit / tech.
Data: Techs.java (techs + upgrades), TrainRecipe.java (trained units + ages), aoe2_civs.py (lacks, unique), lang en_us.json (names).
Icons: the mod's textures/gui/unit and textures/gui/tech (mod art, not the original game's).
Run: python3 tools/gen_tech_tree_images.py [out_folder]   (default ../../tech_trees_aoe_style)."""
import json, os, re, sys
from PIL import Image, ImageDraw, ImageFont, ImageEnhance

HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
import aoe2_civs as C
from gen_tech_trees import parse_techs

ROOT = os.path.join(HERE, "..")
RES = os.path.join(ROOT, "src", "main", "resources", "assets", "aoe2")
TRAIN = os.path.join(ROOT, "src", "main", "java", "com", "aoe2mod", "economy", "TrainRecipe.java")
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(ROOT, "..", "tech_trees_aoe_style")
AGES = ["Dark Age", "Feudal Age", "Castle Age", "Imperial Age"]
AGE_COL = [(150, 140, 124), (112, 184, 96), (100, 150, 228), (226, 172, 70)]

# card: title, building type (enum name in Techs / TrainRecipe)
CARDS = [
    ("Town Center / Economy", ["TOWN_CENTER", "MILL", "LUMBER_CAMP", "MINING_CAMP", "MARKET"]),
    ("Barracks", ["BARRACKS"]),
    ("Archery Range", ["ARCHERY_RANGE"]),
    ("Stable", ["STABLE"]),
    ("Siege Workshop", ["SIEGE_WORKSHOP"]),
    ("Blacksmith", ["BLACKSMITH"]),
    ("University", ["UNIVERSITY"]),
    ("Monastery", ["MONASTERY"]),
    ("Castle", ["CASTLE"]),
]
GRID = [["Town Center / Economy", "Blacksmith", "University"],
        ["Barracks", "Archery Range", "Stable"],
        ["Siege Workshop", "Monastery"]]
WIDE = "Castle"

CELL_W, CELL_H, ICON = 92, 104, 64
PAD = 12
BG, CARD_BG, EDGE = (34, 30, 27), (52, 46, 40), (150, 118, 62)
TXT, DIM = (236, 226, 204), (128, 120, 108)


def font(size, bold=False):
    try:
        return ImageFont.truetype("DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf", size)
    except OSError:
        return ImageFont.load_default()


# ---------------------------------------------------------------- data
def load_lang():
    return json.load(open(os.path.join(RES, "lang", "en_us.json"), encoding="utf-8"))


def parse_train():
    """[(id, building, minAge)] of trainable units (excluding Xenon, trade cart, villager; spearman at Monastery duplicates Barracks)."""
    out, cur, seen = [], None, set()
    for line in open(TRAIN, encoding="utf-8"):
        m = re.search(r"List<TrainRecipe>\s+([A-Z_]+)\s*=", line)
        if m: cur = m.group(1)
        for r in re.finditer(r'new TrainRecipe\("([a-z_]+)",\s*\d+,\s*\d+,\s*\d+,\s*\d+,\s*\d+,\s*(\d)\)', line):
            uid, age = r.group(1), int(r.group(2))
            if cur in ("XENON_HOSPITAL", "MARKET", "TOWN_CENTER") or uid in seen: continue
            seen.add(uid); out.append((uid, cur, age))
    return out


def build_nodes():
    """{id: dict(id, building, age, parent, kind)}: basic units (TrainRecipe) + techs / unit upgrades (Techs)."""
    nodes = {}
    for uid, b, age in parse_train():
        nodes[uid] = dict(id=uid, building=b, age=age, parent=None, kind="unit")
    for t in parse_techs():
        nodes[t["id"]] = dict(id=t["id"], building=t["building"], age=t["age"], parent=t["frm"] or t["requires"], kind="unit" if t["frm"] else "tech")
    return nodes


def civ_unique(civ_id):
    u = set(C.UNIQUE_TECHS.get(civ_id, []))
    if civ_id in C.UNIQUE: u |= {C.UNIQUE[civ_id], "elite_" + C.UNIQUE[civ_id]}
    u |= set(C.SIEGE_UNIQUE.get(civ_id, [])) | set(C.CIV_ONLY_UPGRADES.get(civ_id, []))
    u.discard("xenon_hospital")
    return u


# ---------------------------------------------------------------- layout
def _children(items):
    ids = {n["id"] for n in items}
    kids = {n["id"]: [] for n in items}
    roots = []
    for n in items:
        if n["parent"] in ids: kids[n["parent"]].append(n)
        else: roots.append(n)
    return kids, roots


def layout_cols(items):
    """Columns = ages. Each upgrade line (chain) sits on one row; short chains pack into empty rows. Returns (pos, row count)."""
    kids, roots = _children(items)
    pos, used = {}, set()

    def sim(n, row, taken, out, ok):
        col = min(n["age"], 3)
        r = row
        while (col, r) in used or (col, r) in taken: r += 1
        taken.add((col, r)); out[n["id"]] = (col, r)
        for k in sorted(kids[n["id"]], key=lambda k: k["age"]):
            kc = min(k["age"], 3)
            if kc > col and (kc, r) in used: ok[0] = False                  # this row already has a cell in the child column: try the next row
            sim(k, r if kc > col else r + 1, taken, out, ok)
    for root in sorted(roots, key=lambda n: n["age"]):
        row = 0
        while True:
            out, ok = {}, [True]
            sim(root, row, set(), out, ok)
            if ok[0] and out[root["id"]][1] == row: break
            row += 1
        pos.update(out); used.update(out.values())
    return pos, max((r for _, r in pos.values()), default=0) + 1


def layout_rows(items, max_cols):
    """Rows = ages (Castle / Imperial) per band; columns = chains (unique unit and Elite same column). Returns (pos, row count)."""
    kids, roots = _children(items)
    pos, used = {}, set()

    def row_of(n, band): return band * 2 + (0 if n["age"] <= 2 else 1)
    chains = [r for r in roots if kids[r["id"]]]
    singles = [r for r in roots if not kids[r["id"]]]
    for n in sorted(chains, key=lambda n: n["age"]):
        band, col = 0, 0
        while True:
            if col >= max_cols: band, col = band + 1, 0
            cells = [(col, row_of(n, band))] + [(col, row_of(k, band)) for k in kids[n["id"]]]
            if not any(c in used for c in cells): break
            col += 1
        pos[n["id"]] = cells[0]
        for k, c in zip(kids[n["id"]], cells[1:]): pos[k["id"]] = c
        used.update(cells)
    for n in sorted(singles, key=lambda n: n["age"]):
        band, col = 0, 0
        while True:
            if col >= max_cols: band, col = band + 1, 0
            if (col, row_of(n, band)) not in used: break
            col += 1
        pos[n["id"]] = (col, row_of(n, band)); used.add(pos[n["id"]])
    return pos, max((r for _, r in pos.values()), default=0) + 1


# ---------------------------------------------------------------- draw
_icons = {}


def icon_of(nid):
    if nid in _icons: return _icons[nid]
    for sub in ("unit", "tech"):
        p = os.path.join(RES, "textures", "gui", sub, nid + ".png")
        if os.path.exists(p):
            _icons[nid] = Image.open(p).convert("RGBA").resize((ICON, ICON), Image.NEAREST)
            return _icons[nid]
    im = Image.new("RGBA", (ICON, ICON), (70, 70, 80, 255))
    ImageDraw.Draw(im).text((ICON // 2, ICON // 2), "?", fill=TXT, font=font(24, True), anchor="mm")
    _icons[nid] = im
    return im


def wrap(text, f, width, d):
    lines, cur = [], ""
    for w in text.split():
        t = (cur + " " + w).strip()
        if d.textlength(t, font=f) <= width or not cur: cur = t
        else: lines.append(cur); cur = w
    if cur: lines.append(cur)
    if len(lines) > 2:
        lines = [lines[0], " ".join(lines[1:])]
        while d.textlength(lines[1] + "…", font=f) > width and len(lines[1]) > 3: lines[1] = lines[1][:-1]
        lines[1] = lines[1].rstrip() + "…"
    return lines


def draw_node(card, d, nid, x, y, have, unique, name, f):
    """Cell at (x, y): ICON px icon + 2 line label. Missing -> dark grey icon + red X."""
    ix, iy = x + (CELL_W - ICON) // 2, y + 4
    ic = icon_of(nid)
    if not have:
        ic = ImageEnhance.Brightness(ImageEnhance.Color(ic).enhance(0.15)).enhance(0.45)
    card.alpha_composite(ic, (ix, iy))
    border = (232, 190, 70) if unique and have else (20, 16, 14) if have else (60, 54, 50)
    d.rectangle([ix - 1, iy - 1, ix + ICON, iy + ICON], outline=border, width=3 if unique and have else 1)
    if unique and have:
        d.text((ix + ICON - 3, iy + 1), "★", fill=(255, 214, 80), font=font(15, True), anchor="ra", stroke_width=2, stroke_fill=(20, 16, 14))
    if not have:
        a, b, c, e = ix + 6, iy + 6, ix + ICON - 6, iy + ICON - 6
        for wdt, col in ((10, (30, 8, 8)), (6, (236, 56, 48))):
            d.line([(a, b), (c, e)], fill=col, width=wdt)
            d.line([(c, b), (a, e)], fill=col, width=wdt)
    for i, ln in enumerate(wrap(name, f, CELL_W - 4, d)):
        d.text((x + CELL_W // 2, iy + ICON + 5 + i * 13), ln, fill=TXT if have else DIM, font=f, anchor="mt")


def draw_arrow(d, p0, p1, col):
    (x0, y0), (x1, y1) = p0, p1
    if x1 > x0 + 1:                                   # to the right column: horizontal - vertical - horizontal
        mx = (x0 + x1) // 2
        d.line([(x0, y0), (mx, y0), (mx, y1), (x1 - 3, y1)], fill=col, width=2)
        d.polygon([(x1, y1), (x1 - 7, y1 - 4), (x1 - 7, y1 + 4)], fill=col)
    else:                                             # same column: go around the left of the icon (not over the label), down to the cell below
        gx = x0 - (CELL_W - ICON) // 2 - 7
        d.line([(x0, y0), (gx, y0), (gx, y1), (x1 - 3, y1)], fill=col, width=2)
        d.polygon([(x1, y1), (x1 - 7, y1 - 4), (x1 - 7, y1 + 4)], fill=col)


def draw_card(title, items, lacks, uniq, names, kind, max_cols=4, fixed_w=None):
    if kind == "cols":
        pos, extent = layout_cols(items)
        w, h = 4 * CELL_W + 2 * PAD, 44 + extent * CELL_H + PAD
    else:
        pos, extent = layout_rows(items, max_cols)
        w, h = fixed_w or max_cols * CELL_W + 2 * PAD, 44 + extent * CELL_H + PAD
    card = Image.new("RGBA", (w, h), CARD_BG + (255,))
    d = ImageDraw.Draw(card)
    d.rectangle([0, 0, w - 1, h - 1], outline=EDGE, width=2)
    d.rectangle([0, 0, w - 1, 28], fill=(86, 66, 38))
    d.text((PAD, 14), title, fill=(250, 236, 200), font=font(15, True), anchor="lm")
    f = font(10)
    if kind == "cols":
        for a in range(4):
            x = PAD + a * CELL_W
            d.rectangle([x + 3, 33, x + CELL_W - 3, 43], fill=AGE_COL[a])
            d.text((x + CELL_W // 2, 38), AGES[a].replace(" Age", ""), fill=(18, 14, 10), font=font(9, True), anchor="mm")
    else:
        for r in range(extent):
            d.rectangle([3, 44 + r * CELL_H, 8, 44 + r * CELL_H + CELL_H - 8], fill=AGE_COL[2 + r % 2])

    def cell(nid):
        c, r = pos[nid]
        return PAD + c * CELL_W, 44 + r * CELL_H

    ids = {n["id"] for n in items}
    for n in items:                                    # arrows drawn first, cells on top
        par = n["parent"]
        if par in ids and par in pos:
            (px, py), (cx, cy) = cell(par), cell(n["id"])
            if cx > px:
                p0 = (px + (CELL_W + ICON) // 2, py + 4 + ICON // 2); p1 = (cx + (CELL_W - ICON) // 2, cy + 4 + ICON // 2)
            else:
                p0 = (px + (CELL_W - ICON) // 2, py + 4 + ICON // 2); p1 = (cx + (CELL_W - ICON) // 2, cy + 4 + ICON // 2)
            draw_arrow(d, p0, p1, (196, 176, 130))
    for n in items:
        x, y = cell(n["id"])
        draw_node(card, d, n["id"], x, y, n["id"] not in lacks, n["id"] in uniq, names[n["id"]], f)
    return card


def display_names(lang, nodes):
    return {nid: lang.get("entity.aoe2." + nid) or lang.get("tech.aoe2." + nid) or nid.replace("_", " ").title() for nid in nodes}


def banner(civ, width, lang, names):
    h = 150
    im = Image.new("RGBA", (width, h), (46, 40, 34, 255))
    d = ImageDraw.Draw(im)
    col = tuple((civ["color"] >> s) & 255 for s in (16, 8, 0))
    d.rectangle([0, 0, 18, h], fill=col)
    d.text((40, 24), civ["en"], fill=(252, 238, 204), font=font(34, True), anchor="lm")
    d.text((40, 58), "Tech tree (mod)   |   red X = not available   |   gold star = unique to this civ", fill=(196, 184, 156), font=font(13), anchor="lm")
    uu = names.get(C.UNIQUE.get(civ["id"], ""), civ.get("unique_en", ""))
    ut = [names.get(t, t) for t in C.UNIQUE_TECHS.get(civ["id"], [])]
    d.text((40, 86), f"Unique unit: {uu}   |   Unique techs: {', '.join(ut)}", fill=TXT, font=font(14, True), anchor="lm")
    extra = [names.get(u, u) for u in C.SIEGE_UNIQUE.get(civ["id"], []) + [x for x in C.CIV_ONLY_UPGRADES.get(civ["id"], []) if x != "xenon_hospital"]]
    if extra:
        d.text((40, 110), "Civ-only units/techs: " + ", ".join(extra), fill=(210, 196, 160), font=font(12), anchor="lm")
    d.text((40, 132), f"Not available to this civ: {len([x for x in civ['lacks'] if x in names])} units/techs", fill=(170, 150, 130), font=font(11), anchor="lm")
    return im


def render(civ, nodes, names, lang):
    lacks, uniq = set(civ["lacks"]), civ_unique(civ["id"])
    cols, gap = 3, 18
    card_w = 4 * CELL_W + 2 * PAD
    width = cols * card_w + (cols + 1) * gap
    others = set().union(*[civ_unique(c["id"]) for c in C.CIVS if c["id"] != civ["id"]]) - uniq      # OTHER civs' unique units / techs: not shown (not even X)
    nodes = {k: v for k, v in nodes.items() if k not in others}
    cards = {}
    for title, kinds in CARDS:
        items = [n for n in nodes.values() if n["building"] in kinds]
        if title != WIDE:
            cards[title] = draw_card(title, items, lacks, uniq, names, "cols")
    items = [n for n in nodes.values() if n["building"] == "CASTLE"]
    wide = draw_card(WIDE, items, lacks, uniq, names, "rows", max_cols=(width - 2 * gap - 2 * PAD) // CELL_W, fixed_w=width - 2 * gap)
    rows_h = [max(cards[t].height for t in row) for row in GRID]
    ban = banner(civ, width, lang, names)
    total_h = ban.height + gap + sum(h + gap for h in rows_h) + wide.height + gap
    page = Image.new("RGBA", (max(width, wide.width + 2 * gap), total_h), BG + (255,))
    page.alpha_composite(ban, (0, 0))
    y = ban.height + gap
    for row, rh in zip(GRID, rows_h):
        for i, t in enumerate(row):
            page.alpha_composite(cards[t], (gap + i * (card_w + gap), y))
        y += rh + gap
    page.alpha_composite(wide, (gap, y))
    return page.convert("RGB")


def main():
    os.makedirs(OUT, exist_ok=True)
    lang = load_lang()
    nodes = build_nodes()
    names = display_names(lang, nodes)
    for civ in C.CIVS:
        im = render(civ, nodes, names, lang)
        path = os.path.join(OUT, f"{civ['id']}_tech_tree.png")
        im.save(path)
        print("ok", civ["id"], im.size, path)


if __name__ == "__main__":
    main()
