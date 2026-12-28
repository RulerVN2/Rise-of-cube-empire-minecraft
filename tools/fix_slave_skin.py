"""v680: fix the Slave (Nomad) skin. The remap from the Pillager lumberjack model (CC BY 4.0) lacked face and arms (head ~30%, arms 0% pixels),
so the Villager frame showed only clothes. The script repaints face / hair / nose / arms / legs on the Villager UV layout and keeps the existing body."""
from PIL import Image
P = 'src/main/resources/assets/aoe2/textures/entity/unit/art/slave_lumberjack_skin.png'
im = Image.open(P).convert('RGBA')
px = im.load()
SKIN, SKIN_D, SKIN_L = (200, 158, 122, 255), (176, 134, 102, 255), (214, 174, 138, 255)
HAIR, HAIR2 = (30, 29, 28, 255), (53, 54, 55, 255)
RED, RED2, BELT = (154, 8, 15, 255), (98, 25, 29, 255), (95, 54, 33, 255)
DARK, DARK2 = (42, 42, 41, 255), (26, 26, 27, 255)
EYE_W, EYE_P, BROW, MOUTH = (232, 232, 232, 255), (40, 30, 26, 255), (60, 44, 34, 255), (150, 100, 84, 255)

def rect(x, y, w, h, c):
    for i in range(x, x + w):
        for j in range(y, y + h):
            px[i, j] = c(i, j) if callable(c) else c

def fill_gaps(x, y, w, h, c):
    for i in range(x, x + w):
        for j in range(y, y + h):
            if px[i, j][3] == 0:
                px[i, j] = c(i, j) if callable(c) else c

# --- head 8x10x8 (Villager UV): wipe the head area and repaint ---
rect(0, 0, 32, 18, (0, 0, 0, 0))
rect(8, 0, 8, 8, lambda i, j: HAIR if (i + j) % 5 else HAIR2)            # top of head: hair / hat
rect(8, 8, 8, 10, SKIN)                                                  # front
rect(8, 8, 8, 3, lambda i, j: HAIR if (i * 3 + j) % 4 else HAIR2)        # fringe
px[10, 12] = EYE_W; px[11, 12] = EYE_P; px[13, 12] = EYE_P; px[14, 12] = EYE_W
for x in (10, 11, 13, 14): px[x, 11] = BROW                              # eyebrows
rect(11, 16, 2, 1, MOUTH)
rect(8, 17, 8, 1, SKIN_D)
for (x0) in (0, 16):                                                    # sides of head
    rect(x0, 8, 8, 10, SKIN_D)
    rect(x0, 8, 8, 4, lambda i, j: HAIR if (i + j) % 3 else HAIR2)
rect(24, 8, 8, 10, lambda i, j: HAIR if j < 15 and (i + j) % 4 else (HAIR2 if j < 15 else SKIN_D))   # back of neck
rect(16, 0, 8, 8, SKIN_D)                                                # chin underside
# nose 2x4x2 at (24,0): top (26,0), front (26,2), sides (24,2),(28,2)
rect(26, 0, 2, 2, SKIN_L); rect(26, 2, 2, 4, SKIN_D); rect(24, 2, 2, 4, SKIN_D); rect(28, 2, 2, 4, SKIN_D); rect(30, 2, 2, 4, SKIN_D)
rect(28, 0, 2, 2, SKIN_D)

# --- body 8x12x6 at (16,20): paint empty spots alternating dark red shirt ---
fill_gaps(16, 20, 26, 18, lambda i, j: RED if (i + j) % 3 else RED2)
rect(22, 36, 8, 1, BELT)                                                  # belt (last row of the front)
fill_gaps(0, 38, 28, 18, lambda i, j: RED if (i + j) % 3 else RED2)       # jacket layer
# --- arms: two 4x8x4 columns at (44,22) and the crossed 8x4x4 at (40,38) ---
fill_gaps(44, 22, 16, 12, lambda i, j: SKIN if j >= 32 and j < 34 else (RED2 if (i + j) % 3 else RED))
fill_gaps(40, 38, 24, 8, lambda i, j: RED2 if (i + j) % 3 else RED)
for (x, y) in ((44, 42), (45, 42), (50, 42), (51, 42), (44, 43), (45, 43), (50, 43), (51, 43)): px[x, y] = SKIN   # hands at both ends
# --- legs 4x12x4 at (0,22) ---
fill_gaps(0, 22, 16, 16, lambda i, j: DARK if (i + j) % 3 else DARK2)
im.save(P)
print('saved', P)
