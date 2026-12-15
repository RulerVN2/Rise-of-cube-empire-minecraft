import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image
import siege_models, siege_render, siege_tex
OUT = sys.argv[1]
ids = sys.argv[2].split(",") if len(sys.argv) > 2 else None
yaw = float(sys.argv[3]) if len(sys.argv) > 3 else -35
tex = siege_tex.texture()
R = {'swing': (-1.3, 0, 0)}
POSE = {k: R for k in ('mounted_catapult', 'onager', 'siege_onager', 'trebuchet')}
ms = [m for m in siege_models.ALL if ids is None or m.id in ids]
ims = []
for m in ms:
    n, k = m.count()
    print(m.id, n, "parts", k, "cubes")
    ims.append(siege_render.render(m, tex, size=(560, 460), yaw=yaw, bg=(150, 190, 120, 255), pose=POSE.get(m.id)))
cols = 3 if len(ims) > 3 else len(ims)
rows = (len(ims) + cols - 1) // cols
sheet = Image.new("RGBA", (cols * 560, rows * 460))
for i, im in enumerate(ims):
    sheet.alpha_composite(im, ((i % cols) * 560, (i // cols) * 460))
sheet.save(OUT)
