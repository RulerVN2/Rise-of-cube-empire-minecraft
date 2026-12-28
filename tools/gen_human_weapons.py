#!/usr/bin/env python3
"""Generate 3D models (a few boxes) for the Human faction's weapons: Musket and Rocket Launcher.

Input : the references folder of the Human_V2 pack (16x16 material tiles). Pass that folder path as the argument.
Output: assets/aoe2/textures/item/human_atlas.png (64x64: 8 materials + 1 red tile),
          assets/aoe2/models/item/human_musket.json, human_rocket_launcher.json.
Sizes from orthographic views (modelling units, 16 units = 1 block). All boxes axis aligned.
Holding: barrel along the model's +x, "up" is +y; display rotation [0,90,0] so the barrel points forward with the arm raised (crossbow/gun pose).
"""
import json, math, os, sys
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, 'src/main/resources/assets/aoe2')
REF = sys.argv[1] if len(sys.argv) > 1 else None

TILES = ['oak', 'dark_wood', 'iron', 'cast_iron', 'brass', 'blue_cloth', 'leather', 'cream', 'red']
WOODS = {'oak', 'dark_wood'}


def make_atlas():
    atlas = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    for i, name in enumerate(TILES):
        c, r = i % 4, i // 4
        if name == 'red':
            t = Image.new('RGBA', (16, 16), (0xA4, 0x4A, 0x3F, 255))
            px = t.load()
            for y in range(16):
                for x in range(16):
                    k = (x * 7 + y * 13 + (x * y) % 5) % 11
                    px[x, y] = (0x5E, 0x24, 0x20, 255) if k < 2 else (0xC8, 0x76, 0x5F, 255) if k > 8 else (0xA4, 0x4A, 0x3F, 255)
        else:
            t = Image.open(os.path.join(REF, name + '_16.png')).convert('RGBA')
        atlas.paste(t, (c * 16, r * 16))
    out = os.path.join(ASSETS, 'textures/item/human_atlas.png')
    atlas.save(out)
    return out


def uvfor(mat, face, dx, dy, dz):
    """uv (0..16 on a 64x64 texture: 1 texel = 0.25) + rotation. Wood grain runs along x."""
    i = TILES.index(mat)
    x0, y0 = (i % 4) * 4.0, (i // 4) * 4.0
    if face in ('north', 'south'):
        u, v = dx, dy
    elif face in ('up', 'down'):
        u, v = dx, dz
    else:
        u, v = dz, dy
    if mat in WOODS and face in ('north', 'south', 'up', 'down'):
        return [x0, y0, x0 + v * 0.25, y0 + u * 0.25], 90
    return [x0, y0, x0 + u * 0.25, y0 + v * 0.25], 0


class Model:
    def __init__(self, origin, grip):
        # origin: from local coords (x along barrel, y up, z across centred 0) to model coords; grip is the hand point (about 8,8,8)
        self.ox, self.oy, self.oz = 8 - grip[0], 8 - grip[1], 8 - grip[2]
        self.elements = []
        self.lo = [1e9, 1e9]
        self.hi = [-1e9, -1e9]

    def box(self, mat, x0, y0, z0, x1, y1, z1, name=None):
        # split along x into pieces ≤ 16 so the texture isn't stretched
        xs = x0
        while xs < x1 - 1e-6:
            xe = min(xs + 16, x1)
            self._box(mat, xs, y0, z0, xe, y1, z1, name)
            xs = xe
        self.lo[0] = min(self.lo[0], x0); self.hi[0] = max(self.hi[0], x1)
        self.lo[1] = min(self.lo[1], y0); self.hi[1] = max(self.hi[1], y1)

    def _box(self, mat, x0, y0, z0, x1, y1, z1, name):
        f = [round(x0 + self.ox, 4), round(y0 + self.oy, 4), round(z0 + self.oz, 4)]
        t = [round(x1 + self.ox, 4), round(y1 + self.oy, 4), round(z1 + self.oz, 4)]
        dx, dy, dz = x1 - x0, y1 - y0, z1 - z0
        faces = {}
        for face in ('north', 'south', 'east', 'west', 'up', 'down'):
            uv, rot = uvfor(mat, face, dx, dy, dz)
            fd = {'uv': [round(v, 4) for v in uv], 'texture': '#atlas'}
            if rot:
                fd['rotation'] = rot
            faces[face] = fd
        e = {'from': f, 'to': t, 'faces': faces}
        if name:
            e['name'] = name
        self.elements.append(e)

    def display(self, scale_hand, scale_gui):
        cx = (self.lo[0] + self.hi[0]) / 2 + self.ox - 8
        cy = (self.lo[1] + self.hi[1]) / 2 + self.oy - 8
        a = math.radians(45)
        rx, ry = cx * math.cos(a) - cy * math.sin(a), cx * math.sin(a) + cy * math.cos(a)
        gui_t = [round(-rx * scale_gui, 2), round(-ry * scale_gui, 2), 0]
        s = [scale_hand] * 3
        return {
            'gui': {'rotation': [0, 0, 45], 'translation': gui_t, 'scale': [scale_gui] * 3},
            'ground': {'rotation': [0, 0, 0], 'translation': [0, 2, 0], 'scale': [0.35, 0.35, 0.35]},
            'fixed': {'rotation': [0, 0, 45], 'translation': gui_t, 'scale': [scale_gui] * 3},
            'thirdperson_righthand': {'rotation': [0, 90, 0], 'translation': [0, 0, 0], 'scale': s},
            'thirdperson_lefthand': {'rotation': [0, 90, 0], 'translation': [0, 0, 0], 'scale': s},
            'firstperson_righthand': {'rotation': [0, 90, 0], 'translation': [0, 0, 0], 'scale': [scale_hand * 0.9] * 3},
            'firstperson_lefthand': {'rotation': [0, 90, 0], 'translation': [0, 0, 0], 'scale': [scale_hand * 0.9] * 3},
        }

    def save(self, name, scale_hand, scale_gui):
        j = {'credit': 'Human weapons (gen_human_weapons.py)', 'textures': {'atlas': 'aoe2:item/human_atlas', 'particle': 'aoe2:item/human_atlas'},
             'elements': self.elements, 'display': self.display(scale_hand, scale_gui)}
        out = os.path.join(ASSETS, 'models/item', name + '.json')
        with open(out, 'w', encoding='utf-8') as f:
            json.dump(j, f, indent=1)
        return out


def musket():
    # Views: length 28, height 5, width 3. x along the barrel (0 = butt), y up (0 = butt bottom), z across (centre 0)
    m = Model(None, grip=(9.0, 1.5, 0.0))
    m.box('oak', 0, 0, -1.5, 6, 5, 1.5, 'butt')
    m.box('oak', 4, 1, -1.25, 16, 3, 1.25, 'stock')
    m.box('iron', 8, 2, -1, 28, 4, 1, 'barrel')
    m.box('cast_iron', 26, 2.3, -0.8, 28, 3.7, 0.8, 'muzzle')
    m.box('brass', 8, 1, -1.5, 10, 3, 1.5, 'lock')
    m.box('brass', 8, 0.5, -0.5, 10, 1, 0.5, 'trigger_guard')
    m.box('brass', 14, 1.8, -1.2, 15, 4.2, 1.2, 'band1')
    m.box('brass', 23, 1.8, -1.2, 24, 4.2, 1.2, 'band2')
    m.box('dark_wood', 11.6, 1.25, -0.25, 27, 1.75, 0.25, 'ramrod')
    return m.save('human_musket', 0.62, 0.62)


def rocket():
    # Views: tube 22x5x5, flared mouth 3x7x7, rocket 5x3x4 + red head 2x1.5x2. y=0 is the tube bottom
    m = Model(None, grip=(11.0, -1.5, 0.0))
    m.box('iron', 0, 0, -2.5, 22, 5, 2.5, 'tube')
    m.box('iron', 22, -1, -3.5, 25, 6, 3.5, 'flare')
    m.box('blue_cloth', 0, -0.2, -2.7, 2, 5.2, 2.7, 'tail_band')
    m.box('brass', 5, -0.2, -2.7, 6, 5.2, 2.7, 'band1')
    m.box('brass', 15, -0.2, -2.7, 16, 5.2, 2.7, 'band2')
    m.box('oak', 10, -3, -1, 12, 0, 1, 'grip')
    m.box('dark_wood', 4, -2, -1, 5, 0, 1, 'strap_rear')
    m.box('dark_wood', 14, -2, -1, 15, 0, 1, 'strap_front')
    m.box('leather', 5, -2.5, -0.5, 14, -2, 0.5, 'strap')
    m.box('cast_iron', 18, 5, -0.75, 19, 7, 0.75, 'sight')
    m.box('cream', 23.1, 1.0, -2, 28, 4.0, 2, 'rocket')
    m.box('red', 28, 1.5, -1, 30, 3.0, 1, 'rocket_tip')
    return m.save('human_rocket_launcher', 0.55, 0.5)


if __name__ == '__main__':
    if not REF:
        sys.exit('dùng: gen_human_weapons.py <thư mục references của gói Human_V2>')
    print(make_atlas())
    print(musket())
    print(rocket())
