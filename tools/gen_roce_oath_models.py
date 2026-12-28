#!/usr/bin/env python3
"""Convert the 4 Villager armour models (Swordman, Musketeer, Knight, Field Medic) from .bbmodel (Blockbench, per face UV) into RoceOath Java code.
Use: python3 tools/gen_roce_oath_models.py <folder with *.bbmodel> [--write]
Prints only by default; --write replaces the 4 static functions in RoceOath.java and rewrites textures (Knight.png → oath_knight*.png, with 3 team colours)."""
import json, sys, os, re, base64, io
from PIL import Image

PARTS = ['head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg']
MODELS = [('Swordman', 'swordman'), ('Musketeer', 'musketeer'), ('Knight', 'knight'), ('Field_Medic', 'field_medic'), ('Rocket_Soldier', 'rocket_soldier')]
JAVA = 'src/main/java/com/solegendary/reignofnether/unit/modelling/renderers/RoceOath.java'
TEX = 'src/main/resources/assets/reignofnether/textures/entities/roce/'

def f(x):
    x = round(x, 4)
    s = ('%g' % x) if abs(x) < 1e6 else repr(x)
    return s + 'F'

def model_java(name, meth, d):
    byid = {e['uuid']: e for e in d['elements']}
    out = ['    static ModelPart %s() {' % meth, '        MeshDefinition mesh = new MeshDefinition();', '        PartDefinition root = mesh.getRoot();']
    seen = set()
    for g in d['outliner']:
        if g['name'] not in PARTS: raise SystemExit('nhóm lạ ' + g['name'])
        ox, oy, oz = g['origin']; seen.add(g['name'])
        cubes = []
        for c in g['children']:
            if not isinstance(c, str): raise SystemExit('nhóm lồng trong ' + g['name'])
            e = byid[c]
            if e.get('type', 'cube') != 'cube': continue
            if {fc.get('texture') for fc in e['faces'].values()} - {0, None}: continue  # reference Villager face (texture 1), not armour
            if e.get('mirror_uv'): raise SystemExit('mirror_uv: ' + e['name'])
            if any(e.get('rotation', [0, 0, 0])): raise SystemExit('cube xoay: ' + e['name'])
            fr, to = e['from'], e['to']
            up, west = e['faces']['up']['uv'], e['faces']['west']['uv']
            w, dp, h = round(up[2] - up[0]), round(up[3] - up[1]), round(west[3] - west[1])
            u, v = round(up[0] - dp), round(up[1])
            dx, dy, dz = ((to[0] - fr[0]) - w) / 2, ((to[1] - fr[1]) - h) / 2, ((to[2] - fr[2]) - dp) / 2
            if max(abs(dx - dy), abs(dx - dz)) > 0.01: raise SystemExit('deform không đều: %s %s' % (e['name'], (dx, dy, dz)))
            # Blockbench -> Java: x negated, y negated (axis down), z kept
            x0 = -(to[0] - ox) + dx
            y0 = (oy - to[1]) + dy
            z0 = (fr[2] - oz) + dz
            cubes.append('.texOffs(%d, %d).addBox(%s, %s, %s, %s, %s, %s, new CubeDeformation(%s))' % (u, v, f(x0), f(y0), f(z0), f(w), f(h), f(dp), f(dx)))
        pose = 'PartPose.offset(%s, %s, %s)' % (f(-ox), f(24 - oy), f(oz))
        body = '\n            '.join(cubes)
        out.append('        root.addOrReplaceChild("%s", CubeListBuilder.create()\n            %s, %s);' % (g['name'], body, pose))
    if seen != set(PARTS): raise SystemExit('thiếu nhóm: %s' % (set(PARTS) - seen))
    out.append('        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);')
    out.append('        return LayerDefinition.create(mesh, 256, 256).bakeRoot();')
    out.append('    }')
    return '\n'.join(out)

def team_variants(old_base, old_variants, new_base):
    """old_* are old textures (already in 3 team colours); infer the colour map from old pairs and apply to new textures (unknown colours kept)."""
    P = list(old_base.getdata())
    res = {}
    for c, vim in old_variants.items():
        table = {p: q for p, q in zip(P, vim.getdata()) if p[3] and p != q}
        nv = new_base.copy(); px = nv.load(); w, h = nv.size
        for y in range(h):
            for x in range(w):
                p = px[x, y]
                if p in table: px[x, y] = table[p]
        res[c] = nv
    return res

def main():
    src = sys.argv[1]; write = '--write' in sys.argv
    java = open(JAVA, encoding='utf-8').read()
    for name, meth in MODELS:
        d = json.load(open(os.path.join(src, name + '.bbmodel'), encoding='utf-8'))
        code = model_java(name, meth, d)
        print(name, code.count('addBox'), 'cubes')
        if write:
            m = re.search(r'    static ModelPart %s\(\) \{.*?\n    \}\n' % meth, java, re.S)
            java = java[:m.start()] + code + '\n' + java[m.end():]
            t = [t for t in d['textures'] if t['name'] == name + '.png'][0]
            new = Image.open(io.BytesIO(base64.b64decode(t['source'].split(',', 1)[1]))).convert('RGBA')
            base = TEX + 'oath_%s.png' % meth
            old = Image.open(base).convert('RGBA')
            if list(old.getdata()) != list(new.getdata()):
                vs = team_variants(old, {c: Image.open(TEX + 'oath_%s_%s.png' % (meth, c)).convert('RGBA') for c in ('red', 'green', 'purple')}, new)
                new.save(base)
                for c, im in vs.items(): im.save(TEX + 'oath_%s_%s.png' % (meth, c))
                print('  texture mới:', meth)
    if write: open(JAVA, 'w', encoding='utf-8', newline='\n').write(java)

if __name__ == '__main__':
    main()
