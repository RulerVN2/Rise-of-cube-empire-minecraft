"""Shape data of 10 siege weapons (px, y up from ground / part pivot, negative z = front). See siege_render.py for conventions.
Important part names for animation (client/SiegeModel): wheel_* / wheel_s_* (wheels, small ones spin faster), swing (Ram: ramming log; Onager: throwing arm),
rock (stone in the bucket, hidden on throwing), string_l / string_r (Scorpion), bolt (crossbow bolt, hidden on firing), recoil (Bombard barrel), cloth_* (team dyed cloth)."""
import math
from siege_render import Model


def wheel(m, nm, x, y, z, r, rim="wood", spokes=6, wx=3.0, small=False, hub="iron"):
    name = ("wheel_s_" if small else "wheel_") + nm
    m.part(name, None, (x, y, z))
    m.cube(name, hub, -wx / 2 - 1.3, -1.6, -1.6, wx + 2.6, 3.2, 3.2)
    t = 2.4 if r >= 5 else 1.7
    L = 2 * r * math.tan(math.pi / 8) + 0.9
    for i in range(8):
        pn = f"{name}_r{i}"
        m.part(pn, name, (0, 0, 0), (i * math.pi / 4, 0, 0))
        m.cube(pn, rim, -wx / 2, r - t, -L / 2, wx, t, L)
    for i in range(spokes):
        pn = f"{name}_s{i}"
        m.part(pn, name, (0, 0, 0), (i * 2 * math.pi / spokes, 0, 0))
        m.cube(pn, "wood", -0.9, 1.2, -0.8, 1.8, r - t + 0.4, 1.6)


def pole_flag(m, name, x, y, z, pole_h, flag_dz=10.0, flag_h=6.0):
    """Flagpole (wood, in root part `base`) + team dyed cloth flag (root part cloth_*)."""
    m.cube("base", "wood", x - 0.5, y, z - 0.5, 1, pole_h, 1)
    m.part(name, None, (x, y + pole_h - 0.5, z))
    m.cube(name, "cloth", -0.5, -flag_h, 0.5, 1, flag_h, flag_dz)


# =============================================================================== BATTERING RAM (tier 0..2)
def ram(tier):
    m = Model(["battering_ram", "capped_ram", "siege_ram"][tier])
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    for x in (-11, 8):
        c("wood", x, 5, -19, 3, 4, 38)                                    # long beams
    for z in (-16, -6, 6, 16):
        c("wood", -11, 6, z - 1.5, 22, 3, 3)                              # lintel
    c("wood", -8, 8, -19, 16, 1.2, 38)                                    # floor
    for z in (-11, 11):
        c("wood", -13.5, 5, z - 1, 27, 2, 2)                              # axles
    for x in (-11, 8):                                                    # posts
        for z in (-16, -1.5, 13):
            c("wood", x, 9, z, 3, 11, 3)
            if tier >= 1:
                c("iron", x - 0.5, 17.5, z - 0.5, 4, 2.5, 4)              # iron bands on post tops
    roof_reg = "iron" if tier == 2 else "wood"
    layers = [(20, 2, 13), (22, 2, 10), (24, 2, 7), (26, 2, 4), (28, 1.5, 2)]
    for (y, h, hw) in layers:
        c(roof_reg, -hw, y, -21, 2 * hw, h, 42)
    if tier == 2:
        c("wood", -2.5, 29.5, -21, 5, 1.2, 42)                            # wooden ridge
        for z in (-16, -8, 0, 8, 16):                                     # wooden cross beams on the iron roof
            for (y, h, hw) in layers[:4]:
                c("wood", -hw - 0.2, y, z - 0.8, 2 * hw + 0.4, h + 0.15, 1.6)
    if tier == 1:
        for z in (-17, -9, -1, 7, 15):
            for (y, h, hw) in layers[:4]:
                c("iron", -hw - 0.25, y, z - 0.8, 2 * hw + 0.5, h + 0.1, 1.6)
    if tier == 1:                                                         # plank side panels
        for x in (-13.2, 12.2):
            c("wood", x, 12, -18, 1, 8, 36)
    if tier == 2:                                                         # iron clad side panels + frame
        for x in (-13.4, 12.2):
            c("iron", x, 10.5, -18, 1.2, 9.5, 36)
            for z in (-18, -9, 0, 9, 17):
                c("wood", x - 0.1, 10.5, z - 0.8, 1.4, 9.5, 1.6)
        for x in (-10, 4.5):                                              # front shield (gap for the log)
            c("iron", x, 10.5, -21.4, 5.5, 9.5, 1.2)
    # hanging ramming log
    m.part("swing", None, (0, 20, 0))
    s = lambda *a: m.cube("swing", *a)
    for z in (-9.5, 8.5):
        s("rope", -0.6, -3.2, z, 1.2, 3.4, 1.2)
    s("wood", -3, -9, -27, 6, 6, 44)
    if tier == 0:
        s("iron", -3.6, -9.6, -31, 7.2, 7.2, 4)                           # iron capped end
        for z in (-22, 11):
            s("iron", -3.4, -9.4, z, 6.8, 6.8, 1.2)
    elif tier == 1:
        s("iron", -3.7, -9.7, -31, 7.4, 7.4, 4)
        s("iron", -2.6, -8.6, -34.5, 5.2, 5.2, 3.5)                       # spikes
        s("iron", -1.4, -7.4, -36.5, 2.8, 2.8, 2)
        for z in (-22, -10, 2, 12):
            s("iron", -3.4, -9.4, z, 6.8, 6.8, 1.4)
    else:
        s("iron", -4, -10, -32, 8, 8, 5)                                  # iron ram's head
        s("iron", -2.6, -8.6, -35.5, 5.2, 5.2, 3.5)
        s("dark", -1.3, -7.3, -37.5, 2.6, 2.6, 2)
        for sx, base in ((1, 4.0), (-1, -6.4)):                           # curled horns
            s("iron", base, -9.0, -31, 2.4, 3.5, 4.5)
            s("iron", base + sx * 1.2, -7.8, -34, 2.4, 3.2, 3.2)
            s("iron", base + sx * 2.0, -6.4, -35.5, 2.0, 3.0, 2.6)
            s("dark", base + sx * 1.4, -4.8, -35.5, 1.6, 1.8, 2.0)
        for z in (-22, -12, -2, 8, 14):
            s("iron", -3.5, -9.5, z, 7, 7, 1.5)
    pole_flag(m, "cloth_0", 0, 29, -19, 8)
    for x, z in ((-13, -11), (13, -11), (-13, 11), (13, 11)):
        wheel(m, f"{'l' if x < 0 else 'r'}{'f' if z < 0 else 'b'}", x, 6, z, 6, rim="iron" if tier else "wood")
    return m


# =============================================================================== ONAGER (tier 0..2): Mounted Catapult, Onager, Siege Onager
def onager(tier):
    m = Model(["mounted_catapult", "onager", "siege_onager"][tier])
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    zl = 17 + tier
    for x in (-11, 8):
        c("wood", x, 5, -zl, 3, 4, 2 * zl)
        if tier >= 1:
            for z in (-12, 12):
                c("iron", x - 0.4, 4.8, z - 1, 3.8, 4.4, 2)
    for z in (-zl + 1.5, 0, zl - 1.5):
        c("wood", -11, 6, z - 1.5, 22, 3, 3)
    c("wood", -8, 8, -zl, 16, 1.2, 2 * zl)
    for z in (-10, 10):
        c("wood", -13.5, 5, z - 1, 27, 2, 2)
    # slanted A posts (2 sides, front + back) meeting at the throwing axle
    for sx in (-8, 8):
        for nm, z0, a in (("f", -5, -0.49), ("b", 9, 0.49)):
            pn = f"post_{'l' if sx < 0 else 'r'}{nm}"
            m.part(pn, None, (sx, 9, z0), (a, 0, 0))
            m.cube(pn, "wood", -1.6, 0, -1.6, 3.2, 15.5, 3.2)
            if tier >= 1:
                m.cube(pn, "iron", -2.0, 4, -2.0, 4.0, 1.6, 4.0)
                m.cube(pn, "iron", -2.0, 10, -2.0, 4.0, 1.6, 4.0)
    for z in (-4.5, 5.6):
        c("wood", -6.5, 12.5, z, 13, 2, 2.5)                              # cross brace
    c("wood", -10, 19.2, 0, 20, 3.4, 4.4)                                  # top axle beam
    for sx in (-1, 1):                                                    # two twisted rope bundles (torsion springs)
        x = 4.6 if sx > 0 else -9.2
        c("rope", x, 16.5, -0.8, 4.6, 9, 5.6)
        c("iron" if tier else "wood", x - 0.4, 15.8, -1.2, 5.4, 1.2, 6.4)
        c("iron" if tier else "wood", x - 0.4, 25.2, -1.2, 5.4, 1.2, 6.4)
    # winch at the back + crank + ratchet
    for sx in (-5.5, 4.0):
        c("wood", sx, 9, 9.5, 1.6, 9, 6)
    c("rope", -4, 11, 10.6, 8, 5, 5)
    c("iron", 5.6, 12.4, 12.4, 3.4, 1.6, 1.6); c("iron", 8.4, 9.2, 12.4, 1.6, 5.2, 1.6)
    c("iron", -6.6, 10.6, 10.1, 1.0, 6.5, 6.5)
    # throwing arm
    m.part("swing", None, (0, 21, 2))
    s = lambda *a: m.cube("swing", *a)
    L = 24 + tier * 2
    s("wood", -1.6, -3, -1.6, 3.2, L, 3.2)
    cw = 5 + tier * 0.7                                                   # half bucket width
    s("wood", -cw, L - 3, -cw, 2 * cw, 2, 2 * cw)
    s("wood", -cw, L - 1, -cw, 2 * cw, 3, 1)
    s("wood", -cw, L - 1, cw - 1, 2 * cw, 3, 1)
    s("wood", -cw, L - 1, -cw + 1, 1, 3, 2 * cw - 2)
    s("wood", cw - 1, L - 1, -cw + 1, 1, 3, 2 * cw - 2)
    bs = 6 + tier
    m.part("rock", "swing", (0, 0, 0))
    m.cube("rock", "stone", -bs / 2, L - 1, -bs / 2, bs, bs, bs)
    s("wood", -2.2, 4, -2.2, 4.4, 2.2, 4.4)                               # reinforcing wooden bands
    if tier >= 1:
        for y in (6.5, 15.5):
            s("iron", -2.3, y, -2.3, 4.6, 1.6, 4.6)
        s("iron", -cw - 0.3, L - 3.3, -cw - 0.3, 2 * cw + 0.6, 0.9, 2 * cw + 0.6)
    if tier == 2:
        for (x, z) in ((-0.7, -cw - 1.2), (-0.7, cw - 0.0), (-cw - 1.2, -0.7), (cw, -0.7)):
            s("iron", x, L + 1.0, z, 1.4, 3.2, 1.4)                       # spikes around the bucket
        s("iron", -2.5, 9, -2.5, 5, 1.6, 5)
        s("dark", -1.9, -3.6, -1.9, 3.8, 1.2, 3.8)
    # stop pin + front bar
    for x in (-9.5, 8.5):
        c("wood", x, 9, -10, 1.8, 6, 2.5)
    c("rope", -9.5, 13.5, -10.6, 19, 2.2, 3.6)
    if tier == 2:                                                         # front diagonal braces
        for sx in (-8.6, 7.4):
            pn = f"brace_{'l' if sx < 0 else 'r'}"
            m.part(pn, None, (sx, 9, -11.5), (0.62, 0, 0))
            m.cube(pn, "wood", 0, 0, -0.6, 1.2, 12, 1.2)
            m.cube(pn, "iron", -0.2, 6, -0.8, 1.6, 1.4, 1.6)
    pole_flag(m, "cloth_0", -9.2, 9, -15, 22)
    r = 6
    for x, z in ((-13, -10), (13, -10), (-13, 10), (13, 10)):
        wheel(m, f"{'l' if x < 0 else 'r'}{'f' if z < 0 else 'b'}", x, r, z, r, rim="iron" if tier else "wood")
    return m


# =============================================================================== SCORPION (tier 0..1)
def scorpion(tier):
    m = Model(["scorpion", "heavy_scorpion"][tier])
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    r = 6 + tier
    c("wood", -3, 6, -13, 6, 3, 31)                                       # main beam
    c("wood", -11, r - 1, 2, 22, 2, 2)                                    # axles
    c("wood", -1.6, 0, -13, 3.2, 6, 3); c("wood", -3.5, 0, -14, 7, 1.5, 5.5)   # front legs
    m.part("tow", None, (0, 8, 18), (-0.5, 0, 0))
    m.cube("tow", "wood", -1.6, -1.6, 0, 3.2, 3.2, 14)
    m.cube("iron", "iron", -2.0, -2.0, 11, 4, 4, 1.8) if False else None
    c("wood", -2.2, 9, -2.2, 4.4, 9, 4.4)                                 # swivel post
    c("wood", -4.5, 18, -3.5, 9, 2, 8); c("iron", -5, 17.4, -4, 10, 1.1, 9)   # turntable
    c("wood", -2.6, 20, -17, 5.2, 4, 33)                                  # body (channel)
    c("iron", -1.2, 24, -17, 2.4, 1, 29)                                  # iron rails
    c("wood", -4.5, 19.5, -14.5, 9, 5.5, 5.5)                             # bow's centre block
    t = tier
    for sx in (-1, 1):
        def X(a, b):
            return (a, b) if sx > 0 else (-b, -a)
        xa, xb = X(4.5, 9)
        c("rope", xa, 17, -14, xb - xa, 9.5, 5.4)                         # twisted rope bundle
        c("iron" if t else "wood", xa - 0.3, 16.4, -14.4, xb - xa + 0.6, 1.0, 6.2)
        c("iron" if t else "wood", xa - 0.3, 25.6, -14.4, xb - xa + 0.6, 1.0, 6.2)
        xa, xb = X(9, 13.5); c("wood", xa, 19.4 - t * 0.4, -18, xb - xa, 5 + t * 1.2, 4.6)
        xa, xb = X(13.5, 18); c("wood", xa, 19.9 - t * 0.2, -20.5, xb - xa, 4 + t * 0.8, 4.6)
        xa, xb = X(18, 21.5); c("wood", xa, 20.4, -23.5, xb - xa, 3 + t * 0.6, 4.6)
        xa, xb = X(21.5, 23.2); c("iron", xa, 19.8, -24.2, xb - xa, 4.6 + t * 0.6, 5.4)
        if t:
            xa, xb = X(9.5, 11); c("iron", xa, 19.0, -18.4, xb - xa, 6.4, 5.4)
            xa, xb = X(15, 16.5); c("iron", xa, 19.6, -21, xb - xa, 5.0, 5.4)
    # bowstring: two halves from both tips to the channel
    for nm, sx in (("string_l", -1), ("string_r", 1)):
        m.part(nm, None, (sx * 22, 22, -22), (0, sx * 0.68, 0))
        if sx < 0:
            m.cube(nm, "rope", 0, -0.6, -0.6, 28.5, 1.2, 1.2)
        else:
            m.cube(nm, "rope", -28.5, -0.6, -0.6, 28.5, 1.2, 1.2)
    # giant crossbow bolt on the rails
    m.part("bolt", None, (0, 0, 0))
    m.cube("bolt", "iron", -0.7, 25, -26, 1.4, 1.4, 25)
    m.cube("bolt", "iron", -1.3, 24.7, -29.5, 2.6, 2.0, 3.8)
    m.cube("bolt", "wood", -2.3, 25.1, -3.5, 4.6, 0.8, 3.2)
    m.cube("bolt", "wood", -0.4, 23.9, -3.5, 0.8, 3.2, 3.2)
    # back winch for the string
    for sx in (-6.4, 4.9):
        c("wood", sx, 14, 8.5, 1.5, 8, 6.5)
    c("rope", -5, 15.6, 9.6, 10, 5, 5)
    c("iron", -7.4, 14.6, 9.4, 1.0, 7, 7)
    c("iron", 6.4, 16.8, 11, 3.2, 1.5, 1.5); c("iron", 8.8, 13.4, 11, 1.5, 5.6, 1.5)
    if tier:                                                              # iron reinforcements + spare bolt quiver
        for z in (-12, -5, 2, 9):
            c("iron", -2.9, 19.9, z, 5.8, 4.2, 1.1)
        c("wood", 6, 9, 5, 5.5, 6.5, 4.5)
        for dx in (0.8, 2.6, 4.2):
            c("iron", 6 + dx, 15.5, 6.2, 0.8, 7, 0.8)
            c("iron", 6 + dx - 0.2, 22, 6.0, 1.2, 1.4, 1.2)
        c("dark", 5.8, 14.8, 4.8, 5.9, 0.9, 5.1)
    pole_flag(m, "cloth_0", 0, 24, 15, 10)
    wheel(m, "l", -12.5, r, 3, r, rim="iron" if tier else "wood")
    wheel(m, "r", 12.5, r, 3, r, rim="iron" if tier else "wood")
    return m


# =============================================================================== BOMBARD CANNON
def bombard():
    m = Model("bombard_cannon")
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    for sx in (-7.5, 4.5):                                                # cannon cheeks (both sides) stepped
        c("wood", sx, 6, -11, 3, 7, 7)
        c("wood", sx, 6, -4, 3, 9.5, 7)
        c("wood", sx, 6, 3, 3, 11, 7)
        c("wood", sx, 6, 10, 3, 8, 7)
        c("iron", sx - 0.3, 14.2, -3.5, 3.6, 1.4, 6)                      # trunnion caps
        c("iron", sx - 0.3, 6.5, -11.4, 3.6, 1.2, 7.8)
        c("iron", sx - 0.3, 6.5, 9.6, 3.6, 1.2, 7.8)
    c("wood", -5, 6, -11, 10, 3, 28)                                      # floor between the cheeks
    c("wood", -4, 8.5, -9, 8, 1.4, 6)                                      # shot stop block
    c("wood", -13, 7, 0.5, 26, 2.4, 3)                                    # big wheel axle
    c("wood", -2.5, 6.5, 17, 5, 3, 3)
    m.part("trail", None, (0, 8, 16), (-0.55, 0, 0))                      # trail touching ground
    m.cube("trail", "wood", -2.5, -1.5, 0, 5, 3, 15)
    m.cube("trail", "iron", -3, -2, 12.5, 6, 4, 1.4)
    wheel(m, "l", -12, 8, 2, 8, rim="iron", spokes=8, wx=3.2)
    wheel(m, "r", 12, 8, 2, 8, rim="iron", spokes=8, wx=3.2)
    wheel(m, "t", 0, 3, 26, 3, rim="iron", spokes=4, wx=2.6, small=True)
    # bronze barrel (slides back on firing), pivot at the trunnion
    m.part("recoil", None, (0, 16, 0), (-0.06, 0, 0))
    b = lambda *a: m.cube("recoil", *a)
    def barrel(reg, w, z0, z1):
        b(reg, -w / 2, -w / 2, z0, w, w, z1 - z0)
    barrel("bronze", 10, -26, -22.5)                                      # flared muzzle
    barrel("bronze", 7.4, -22.5, -19)
    barrel("bronze", 7.8, -19, -9)
    barrel("bronze", 8.8, -9, 0)
    barrel("bronze", 10.4, 0, 10)
    barrel("bronze", 5.2, 10, 13.5)                                       # cascabel
    b("bronze", -2.2, -2.2, 13.5, 4.4, 4.4, 2.6)
    for z0, z1, w in ((-17, -15.6, 9.0), (-9, -7.6, 10.0), (-0.2, 1.2, 11.4), (8, 9.4, 11.4), (-24.6, -23.4, 10.8)):
        barrel("dark", w, z0, z1)                                         # reinforcing bands
    b("dark", -0.9, 5.2, 3.0, 1.8, 1.2, 1.8)                              # touch hole
    b("dark", -0.5, 4, -0.2, 1.0, 1.2, 0.9) if False else None
    b("iron", -7.6, -1.5, -2, 15.2, 3, 3.2)                               # trunnion
    for sx in (-8.6, 6.4):
        b("iron", sx, -2.2, -2.6, 2.2, 4.4, 4.4)
    # powder barrel + shot pile + ramrod
    c("wood", 7.6, 0, 14, 7, 7.5, 7); c("dark", 7.3, 1.4, 13.7, 7.6, 1, 7.6); c("dark", 7.3, 5.4, 13.7, 7.6, 1, 7.6)
    c("wood", 7.0, 7.5, 13.5, 8, 1, 8)
    for (x, y, z) in ((-14.5, 0, -9), (-11.2, 0, -9), (-12.9, 0, -6.4), (-12.9, 3, -8.3)):
        c("dark", x, y, z, 3.2, 3.2, 3.2)
    c("wood", 8.1, 12, -9, 1.0, 1.0, 26); c("rope", 7.7, 11.6, -12.5, 1.8, 1.8, 3.6)
    pole_flag(m, "cloth_0", -6, 17, 12, 17, flag_dz=9)
    return m


# =============================================================================== TREBUCHET (Castle)
def trebuchet():
    """Giant counterweight: tall A frame, very long arm with bucket + sling, counterweight box of stones on the short end, four big wheels."""
    m = Model("trebuchet")
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    zl = 25
    for x in (-12, 9):
        c("wood", x, 5, -zl, 3, 4, 2 * zl)                                     # two long beams
        for z in (-17, 17):
            c("iron", x - 0.4, 4.8, z - 1, 3.8, 4.4, 2)
    for z in (-zl + 1.5, -12, 0, 12, zl - 1.5):
        c("wood", -12, 6, z - 1.5, 24, 3, 3)                                   # lintel
    c("wood", -9, 8, -zl, 18, 1.2, 2 * zl)                                     # floor
    for z in (-17, 17):
        c("wood", -15.5, 5, z - 1, 31, 2, 2)                                   # axles
    # two A frames (left / right), each 2 slanted posts meeting on the axle
    for sx in (-8.5, 7.5):
        for nm, z0, a in (("f", -13.9, -0.5), ("b", 13.9, 0.5)):
            pn = f"post_{'l' if sx < 0 else 'r'}{nm}"
            m.part(pn, None, (sx, 9, z0), (a, 0, 0))
            m.cube(pn, "wood", -1.7, 0, -1.7, 3.4, 29.5, 3.4)
            m.cube(pn, "iron", -2.1, 6, -2.1, 4.2, 1.6, 4.2)
            m.cube(pn, "iron", -2.1, 17, -2.1, 4.2, 1.6, 4.2)
        c("wood", sx - 1.5, 19, -6, 3, 2.2, 12)                                # cross brace between the posts
        c("wood", sx - 1.7, 31.5, -3, 3.4, 4.4, 6)                             # bearings on top
        c("iron", sx - 2.0, 31.0, -3.4, 4.0, 1.2, 6.8)
    c("wood", -12, 27, -1.0, 24, 1.8, 2)                                       # cross tie between frames
    c("iron", -10.5, 32.7, -1.6, 21, 3.2, 3.2)                                 # main axle
    # arm: long end +y, short end -y carrying the counterweight box
    m.part("swing", None, (0, 34, 0))
    s = lambda *a: m.cube("swing", *a)
    L = 42
    s("wood", -1.8, -14, -1.8, 3.6, 14 + L, 3.6)
    s("wood", -2.6, -2.5, -2.6, 5.2, 5, 5.2)                                   # around the axle
    s("iron", -2.7, 10, -2.7, 5.4, 1.4, 5.4); s("iron", -2.7, 26, -2.7, 5.4, 1.4, 5.4)
    # counterweight box hanging at the short end
    s("wood", -6.5, -26, -5.5, 13, 12, 11)
    s("iron", -6.9, -26.4, -5.9, 13.8, 1.6, 11.8); s("iron", -6.9, -15.4, -5.9, 13.8, 1.6, 11.8)
    s("stone", -5.2, -24.8, -4.2, 10.4, 9.0, 8.4)
    s("rope", -0.6, -16, -0.6, 1.2, 4, 1.2)
    # bucket and sling at the long end
    s("rope", -0.5, L, -0.5, 1, 11, 1)
    m.part("rock", "swing", (0, 0, 0))
    m.cube("rock", "stone", -3.4, L + 11, -3.4, 6.8, 6.8, 6.8)
    s("wood", -3.2, L + 9.5, -3.2, 6.4, 1.6, 6.4)
    # stop pin + back ladder
    for x in (-10.5, 9.5):
        c("wood", x, 9, -17, 1.8, 6, 2.5)
    c("rope", -10.5, 13.5, -17.6, 22, 2.2, 3.6)
    for sx in (-5.5, 3.5):
        c("wood", sx, 9, 19, 2, 8, 6)
    c("rope", -4, 11, 20, 8, 5, 5)
    pole_flag(m, "cloth_0", -13.5, 9, -23, 24)
    r = 7
    for x, z in ((-16.5, -17), (16.5, -17), (-16.5, 17), (16.5, 17)):
        wheel(m, f"{'l' if x < 0 else 'r'}{'f' if z < 0 else 'b'}", x, r, z, r, rim="wood")
    return m


# =============================================================================== OIL SMITHY (Britons): a cart with a boiling oil cauldron over a coal fire
def oil_smithy():
    m = Model("oil_smithy")
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    for x in (-11, 8):                                                    # long beams
        c("wood", x, 5, -16, 3, 4, 32)
        c("iron", x - 0.4, 4.8, -9, 3.8, 4.4, 2); c("iron", x - 0.4, 4.8, 7, 3.8, 4.4, 2)
    for z in (-14.5, 0, 14.5):
        c("wood", -11, 6, z - 1.5, 22, 3, 3)                              # lintel
    c("wood", -8, 8, -16, 16, 1.2, 32)                                    # floor
    for z in (-9, 9):
        c("wood", -13.5, 5, z - 1, 27, 2, 2)                              # axles
    # coal stove under the cauldron
    c("iron", -6.5, 9.2, -6.5, 13, 6, 13)
    c("dark", -5, 15.2, -5, 10, 1.4, 10)                                  # embers
    c("bronze", -4, 16.4, -4, 8, 0.8, 8)
    # two tilting axle posts
    for sx in (-10.5, 7.5):
        c("wood", sx, 9, -1.6, 3, 20, 3.2)
        c("iron", sx - 0.4, 24, -2.0, 3.8, 1.8, 4)
    # lever + winch at the back
    for sx in (-5.5, 4.0):
        c("wood", sx, 9, 9.5, 1.6, 9, 6)
    c("rope", -4, 11, 10.6, 8, 5, 5)
    c("iron", 5.6, 12.4, 12.4, 3.4, 1.6, 1.6); c("iron", 8.4, 9.2, 12.4, 1.6, 5.2, 1.6)
    # spare oil barrels at the back
    c("wood", -4.5, 9.2, 5.5, 9, 7, 8)
    c("iron", -4.8, 11.0, 5.2, 9.6, 1.0, 8.6); c("iron", -4.8, 14.0, 5.2, 9.6, 1.0, 8.6)
    # oil cauldron: rotates on a horizontal axle, pours forward (-z) on firing
    m.part("tilt", None, (0, 25, 0))
    t = lambda *a: m.cube("tilt", *a)
    t("iron", -12, -1.0, -1.0, 24, 2, 2)                                  # axle through the two posts
    t("iron", -7.5, -10, -7.5, 15, 2.2, 15)                               # cauldron bottom
    t("iron", -7.5, -8, -7.5, 15, 10, 1.8)                                # front wall
    t("iron", -7.5, -8, 5.7, 15, 10, 1.8)                                 # back wall
    t("iron", -7.5, -8, -5.7, 1.8, 10, 11.4)                              # left wall
    t("iron", 5.7, -8, -5.7, 1.8, 10, 11.4)                               # right wall
    t("dark", -5.7, -3.0, -5.7, 11.4, 1.2, 11.4)                          # boiling oil surface
    t("bronze", -8.3, 2.0, -8.3, 16.6, 1.2, 2.0)                          # bronze rim
    t("bronze", -8.3, 2.0, 6.3, 16.6, 1.2, 2.0)
    t("bronze", -8.3, 2.0, -6.3, 2.0, 1.2, 12.6)
    t("bronze", 6.3, 2.0, -6.3, 2.0, 1.2, 12.6)
    t("iron", -2.5, -6.5, -12.5, 5, 3, 5)                                 # front spout
    t("iron", -1.6, -5.8, -16.5, 3.2, 1.8, 4.2)
    t("wood", -1.0, -3, 7.5, 2, 2, 11)                                    # tipping handle at the back
    pole_flag(m, "cloth_0", -9.2, 9, -15, 22)
    r = 6
    for x, z in ((-13, -9), (13, -9), (-13, 9), (13, 9)):
        wheel(m, f"{'l' if x < 0 else 'r'}{'f' if z < 0 else 'b'}", x, r, z, r, rim="iron")
    return m


# =============================================================================== ROCKET CART (Chinese, tier 0..1)
def rocket_cart(tier):
    """Two wheel cart with a forward tilted rocket rack: wooden rocket tubes with iron tips in a honeycomb grid; the Heavy version bigger, more tubes, iron clad."""
    m = Model(["rocket_cart", "heavy_rocket_cart"][tier])
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    r = 7 + tier
    w = 11 + tier * 1.5
    c("wood", -w, 6, -14, 2 * w, 3, 31)                                   # cart floor
    for z in (-12, -2, 8, 14):
        c("wood", -w - 1, 5, z - 1, 2 * w + 2, 1.8, 2)                    # cross beam under the floor
    c("wood", -r - w + 4.5, r - 1, 0.5, 2 * (r + w - 4.5), 2, 2)          # axles
    c("wood", -1.2, 6.2, -28, 2.4, 2, 15)                                 # front shafts
    c("iron", -1.5, 5.8, -28.5, 3, 2.6, 2)
    c("rope", -2.6, 6, -22, 5.2, 3, 1.4)                                  # shaft lashing
    for sx in (-w + 1, w - 3):
        c("wood", sx, 9, -9, 2, 6 + tier, 2)                              # front rack posts
        c("wood", sx, 9, 8, 2, 4, 2)                                      # back posts
    # rocket rack: tilted nose up toward the front
    m.part("rack", None, (0, 16 + tier, -1), (-0.42 - 0.03 * tier, 0, 0))
    k = lambda *a: m.cube("rack", *a)
    cols = 6 + tier
    rows = 4 + tier
    gx = (2 * w - 4) / cols
    for i in range(cols):
        for j in range(rows):
            x = -w + 2 + i * gx + (gx - 2.4) / 2
            y = 1.2 + j * 3.1
            k("wood", x, y, -20, 2.4, 2.4, 29)                            # rocket tubes
            k("iron" if tier else "bronze", x + 0.3, y + 0.3, -25, 1.8, 1.8, 5)   # pointed tip
            k("rope", x - 0.15, y - 0.15, -9, 2.7, 2.7, 1.6)              # wrapping
    top = 1.2 + rows * 3.1
    k("wood", -w - 0.5, -1, 8.2, 2 * w + 1, top + 1.5, 2)                 # back board
    k("wood", -w - 0.5, -1.6, -20, 2 * w + 1, 1.6, 30)                    # lower tray
    for z in (-6.5, -17):
        for sx in (-w - 0.6, w - 1.4):
            k("wood", sx, -1, z, 2, top + 1.2, 2)                         # upright frame
        k("iron" if tier else "wood", -w - 0.6, top, z, 2 * w + 1.2, 1.4, 2)   # top bar
        k("iron" if tier else "wood", -w - 0.6, -1.4, z, 2 * w + 1.2, 1.4, 2)  # bottom bar
    if tier:
        k("iron", -w - 0.6, top + 1.4, -12, 2 * w + 1.2, 1.0, 22)         # iron cap over the rocket tails
    pole_flag(m, "cloth_0", -w + 1, 9, 12, 18 + tier * 2, flag_dz=10.0, flag_h=7.0)
    for sx, nm in ((-1, "l"), (1, "r")):
        wheel(m, nm, sx * (w + 2.5), r, 0, r, rim="iron" if tier else "wood", spokes=8, wx=3.0)
    return m


# =============================================================================== FORK CART (tier 0..1): Chinese, thay Ram line
def fork_cart(tier):
    """Empire Earth: a two wheel cart with a tall frame, a lever arm (part `swing`, rotating on the frame's axle) carrying a heavy iron blade on the end and a counterweight at the back.
    The blade is raised then slams down into the building, then hauled up again (animation in SiegeModel). Heavy version: wide blade, three prongs."""
    m = Model(["fork_cart", "heavy_fork_cart"][tier])
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    for x in (-9, 6):
        c("wood", x, 5, -15, 3, 3, 32)                                    # long beams
    for z in (-12, 0, 12):
        c("wood", -9, 6, z - 1.5, 18, 3, 3)                               # lintel
    c("wood", -7, 8, -15, 14, 1.2, 32)                                    # floor
    c("wood", -11.5, 5, -1, 23, 2, 2)                                     # axles
    for x in (-8.5, 6.5):                                                 # frame holding the arm axle: two posts + diagonal braces
        c("wood", x, 9, -5, 2, 31, 2)
        c("wood", x, 9, 3, 2, 22, 2)
        c("wood", x, 28, -4, 2, 2, 8)
    c("wood", -8.5, 38, -5, 17, 2.4, 2.4)                                 # cross beam on the frame
    c("iron", -9, 37.6, -5.4, 18, 3.2, 3.2) if tier else None
    m.part("swing", None, (0, 39, -4))
    s = lambda *a: m.cube("swing", *a)
    s("iron", -6.2, -1.2, -1.2, 12.4, 2.4, 2.4)                           # axle through the frame
    s("wood", -1.6, -1.6, -26, 3.2, 3.2, 40)                              # lever arm (arm tip toward -z)
    s("wood", -4, -5, 8, 8, 8, 8)                                         # counterweight (stone box) at the arm's tail
    s("iron", -4.2, -5.2, 8, 8.4, 1.2, 8.4) if tier else None
    s("rope", -0.6, -22, -25.6, 1.2, 21, 1.2)                             # rope/chain holding the blade
    s("wood", -1.6, -33, -26.4, 3.2, 12, 2.4)                             # blade body
    hw = 7.5 if tier else 5.5
    s("iron", -hw, -37, -27, 2 * hw, 6, 2.4)                              # broad iron blade
    for px in ((-hw + 1.2, 0, hw - 3.2) if tier else (-hw + 1.2, hw - 3.2)):
        s("iron", px, -41, -26.8, 2, 5, 2)                                # prongs pointing down
    s("dark", -hw, -37.6, -27.2, 2 * hw, 1.0, 2.8)                        # blade edge
    pole_flag(m, "cloth_0", -7.5, 9, 12, 14)
    for x, z in ((-12, 0), (12, 0)):
        wheel(m, f"{'l' if x < 0 else 'r'}f", x, 6, z, 6, rim="iron" if tier else "wood", spokes=8)
    return m


def wagon_laager():
    """Goths' wagon fort: wide plank floor on four wheels, waist high plank walls with round shields on both sides, pull shaft in front, two props
    at each end (driven into the ground in Hold). The floor holds 4 archers shooting over the walls."""
    m = Model("wagon_laager")
    m.part("base")
    c = lambda *a: m.cube("base", *a)
    for x in (-11, 8):
        c("wood", x, 5, -20, 3, 4, 40)                                    # long beams
    for z in (-17, -6, 6, 17):
        c("wood", -11, 6, z - 1.5, 22, 3, 3)                              # lintel
    c("wood", -9, 8, -20, 18, 1.4, 40)                                    # floor
    for z in (-12, 12):
        c("wood", -13.5, 5, z - 1, 27, 2, 2)                              # axles
    for x in (-10, 8):                                                    # side plank walls (open at front and back)
        c("wood", x, 9.4, -20, 2, 7, 40)
        c("iron", x - 0.2, 15.6, -20, 2.4, 1.2, 40)                       # iron straps on the walls
    for z in (-14, -5, 5, 14):                                            # round shields hung outside
        c("iron", -11.2, 10.5, z - 2, 1.2, 4, 4)
        c("iron", 9.6, 10.5, z - 2, 1.2, 4, 4)
        c("cloth", -11.8, 11.5, z - 1, 0.8, 2, 2)
        c("cloth", 10.8, 11.5, z - 1, 0.8, 2, 2)
    c("wood", -9, 9.4, -22, 18, 6, 2)                                     # front board
    c("wood", -1.2, 6, -34, 2.4, 2.4, 14)                                 # front pull shaft
    c("iron", -2, 5.6, -35, 4, 3.2, 2)
    for z in (-19, 19):                                                   # props planted in Hold
        c("wood", -9, 0, z - 1, 2, 8, 2); c("wood", 7, 0, z - 1, 2, 8, 2)
        c("iron", -9.2, 0, z - 1.2, 2.4, 1.2, 2.4); c("iron", 6.8, 0, z - 1.2, 2.4, 1.2, 2.4)
    pole_flag(m, "cloth_0", -8, 15, 18, 16, flag_dz=9.0, flag_h=6.0)
    for sx, nm in ((-1, "l"), (1, "r")):
        for z, p in ((-12, "f"), (12, "b")):
            wheel(m, nm + p, sx * 14.5, 6, z, 6, rim="iron", spokes=8, wx=3.0)
    return m


ALL = [wagon_laager(), ram(0), ram(1), ram(2), onager(0), onager(1), onager(2), scorpion(0), scorpion(1), bombard(), trebuchet(), oil_smithy(), rocket_cart(0), rocket_cart(1), fork_cart(0), fork_cart(1)]
