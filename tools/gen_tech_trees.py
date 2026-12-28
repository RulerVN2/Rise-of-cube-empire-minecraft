#!/usr/bin/env python3
"""Draw each civ's tech tree from Techs.java + the civ's locked list (aoe2_civs.py) with Graphviz.
Run: python3 tools/gen_tech_trees.py [out_folder]  (default: ../../tech_trees outside the project). Needs the `dot` command."""
import html, json, os, re, subprocess, sys
HERE = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, HERE)
from aoe2_civs import CIVS

JAVA = os.path.join(HERE, "..", "src", "main", "java", "com", "aoe2mod", "tech", "Techs.java")
LANG = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "lang", "en_us.json")
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "..", "..", "tech_trees")
AGES = ["Dark Age", "Feudal Age", "Castle Age", "Imperial Age"]
# colour by building (quick read: building groups)
COLORS = {"TOWN_CENTER": "#c9b07a", "MILL": "#9fbf6a", "LUMBER_CAMP": "#5d8a3c", "MINING_CAMP": "#8c8c94", "ARCHERY_RANGE": "#d6b83a",
          "BARRACKS": "#b5483a", "STABLE": "#7a5cb8", "SIEGE_WORKSHOP": "#6b6f78", "UNIVERSITY": "#6080bc", "BLACKSMITH": "#4a5568",
          "MARKET": "#c08a2e", "MONASTERY": "#e0a030", "CASTLE": "#777b88", "DOCK": "#3a7fa6"}


def split_args(s):
    out, cur, q = [], "", False
    for ch in s:
        if ch == '"': q = not q
        if ch == "," and not q:
            out.append(cur.strip()); cur = ""
        else:
            cur += ch
    if cur.strip(): out.append(cur.strip())
    return out


def val(t):
    if t == "null": return None
    if t.startswith('"'): return t.strip('"')
    if t.startswith("AreaKind."): return t.split(".", 1)[1]
    try: return int(t)
    except ValueError: return t


def parse_techs():
    techs = []
    pat = re.compile(r"^\s{8}(eco|up|upw|univ|mil|smith|mkt|mon)\((.*)\);")
    direct = re.compile(r"^\s{8}ALL\.add\(new Tech\((.*)\)\);")
    for line in open(JAVA, encoding="utf-8"):
        d = direct.match(line)
        if d:                                               # Techs written directly: (id, building, minAge, food, wood, gold, _, sec*20, requires, from, to, toAge)
            parts = [val(a) for a in split_args(d.group(1).split("//")[0])]
            if len(parts) >= 9 and isinstance(parts[2], int) and 0 <= parts[2] <= 3:
                sec_txt = split_args(d.group(1).split("//")[0])[7]
                sec = 1
                for n in re.findall(r"\d+", sec_txt): sec *= int(n)
                techs.append(dict(id=parts[0], building=parts[1], age=parts[2], food=parts[3], wood=parts[4], gold=parts[5],
                                  sec=sec // 20, requires=parts[8], frm=parts[9]))
            continue
        m = pat.match(line)
        if not m: continue
        kind, args = m.group(1), [val(a) for a in split_args(m.group(2).split("//")[0])]
        if kind == "eco":                                   # (building, id, minAge, food, wood, gold, seconds, requires)
            b, i, a, f, w, g, sec, req = args; frm = None
        elif kind == "up":                                  # (building, to, minAge, food, gold, seconds, requires, from)
            b, i, a, f, g, sec, req, frm = args; w = 0
        elif kind == "upw":                                 # (building, to, minAge, food, wood, gold, seconds, requires, from)
            b, i, a, f, w, g, sec, req, frm = args
        elif kind == "univ":                                # (id, minAge, food, wood, gold, seconds, requires)
            i, a, f, w, g, sec, req = args; b = "UNIVERSITY"; frm = None
        elif kind == "smith":                               # (id, minAge, food, gold, seconds, requires)
            i, a, f, g, sec, req = args; b = "BLACKSMITH"; w = 0; frm = None
        elif kind == "mkt":                                 # (id, minAge, food, wood, gold, seconds, requires)
            i, a, f, w, g, sec, req = args; b = "MARKET"; frm = None
        elif kind == "mon":                                 # (id, minAge, food, gold, seconds, requires)
            i, a, f, g, sec, req = args; b = "MONASTERY"; w = 0; frm = None
        else:                                               # mil: (building, id, minAge, food, wood, gold, seconds, requires)
            b, i, a, f, w, g, sec, req = args; frm = None
        if not isinstance(a, int) or not 0 <= a <= 3 or not isinstance(i, str) or i == "to":
            continue                                        # skip lines inside helper bodies (up/upw/mil call each other)
        techs.append(dict(id=i, building=b, age=a, food=f, wood=w, gold=g, sec=sec, requires=req, frm=frm))
    return techs


def lang():
    try:
        d = json.load(open(LANG, encoding="utf-8"))
    except OSError:
        return {}
    return d


ICONS = os.path.join(HERE, "..", "src", "main", "resources", "assets", "aoe2", "textures", "gui", "tech")


def _html(t, label, col):
    """Compact cell: 32px icon + name + cost/time, background by building group."""
    icon = os.path.join(ICONS, t["id"] + ".png")
    img = f'<IMG SRC="{os.path.abspath(icon)}" SCALE="TRUE"/>' if os.path.exists(icon) else ""
    cost = " ".join(f"{v}{k}" for v, k in ((t["food"], "F"), (t["wood"], "W"), (t["gold"], "G")) if v) or "free"
    sub = f"{t['sec']}s" + (f" \u00b7 {t['frm'].replace('_', ' ')}" if t["frm"] else "")
    label = html.escape(label)
    return (f'<<TABLE BORDER="1" CELLBORDER="0" CELLSPACING="0" CELLPADDING="2" COLOR="#777777" BGCOLOR="{col}">'
            f'<TR><TD ROWSPAN="2" FIXEDSIZE="TRUE" WIDTH="34" HEIGHT="34">{img}</TD>'
            f'<TD ALIGN="LEFT"><FONT POINT-SIZE="9"><B>{label}</B></FONT></TD></TR>'
            f'<TR><TD ALIGN="LEFT"><FONT POINT-SIZE="7" COLOR="#333333">{cost} | {sub}</FONT></TD></TR></TABLE>>')


def dot_for(civ, techs, names):
    lacks = set(civ["lacks"])
    keep = [t for t in techs if t["id"] not in lacks and (t["frm"] is None or t["frm"] not in lacks)]
    ids = {t["id"] for t in keep}
    lines = ['digraph G {', '  graph [rankdir=LR, bgcolor="#f6f4ef", fontname="Helvetica", fontsize=16, pad=0.2, nodesep=0.08, ranksep=0.35,',
             f'         label="{civ["en"]} - Tech tree (mod)\\n"];',
             '  node [shape=plain, fontname="Helvetica"];',
             '  edge [color="#666666", arrowsize=0.5, penwidth=0.7];']
    for a in range(len(AGES)):
        group = [t for t in keep if t["age"] == a]
        if not group: continue
        lines.append(f'  subgraph cluster_age{a} {{ label="{AGES[a]}"; fontsize=11; style="rounded,dashed"; color="#999999";')
        for t in group:
            label = names.get("tech.aoe2." + t["id"], t["id"].replace("_", " ").title())
            col = COLORS.get(t["building"], "#dddddd") + "55"
            lines.append(f'    "{t["id"]}" [label={_html(t, label, col)}];')
        lines.append("  }")
    for t in keep:
        if t["requires"] and t["requires"] in ids:
            lines.append(f'  "{t["requires"]}" -> "{t["id"]}";')
    lines.append("}")
    return "\n".join(lines)


def main():
    os.makedirs(OUT, exist_ok=True)
    techs = parse_techs()
    names = lang()
    for civ in CIVS:
        civ = dict(civ); civ["en"] = civ.get("en", civ["id"].title())
        src = dot_for(civ, techs, names)
        base = os.path.join(OUT, civ["id"])
        open(base + ".dot", "w", encoding="utf-8").write(src)
        subprocess.run(["dot", "-Tpng", "-Gdpi=110", base + ".dot", "-o", base + ".png"], check=True)
        print("ok", civ["id"], base + ".png")


if __name__ == "__main__":
    main()
