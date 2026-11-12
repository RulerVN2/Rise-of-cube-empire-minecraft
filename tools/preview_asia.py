import sys, os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import block_render
from PIL import Image
from asian_buildings import ASIA
from gen_buildings import scene

def main(out, yaw=142, scale=34):
    ims = []
    for bid, fn in ASIA.items():
        g = fn()
        ims.append(block_render.render(scene(g), (g.w, g.h, g.d), scale=scale, yaw=yaw))
    W = sum(i.width for i in ims) + 20 * (len(ims) + 1); H = max(i.height for i in ims) + 40
    sheet = Image.new("RGBA", (W, H), (30, 34, 40, 255)); x = 20
    for im in ims:
        sheet.alpha_composite(im, (x, 20)); x += im.width + 20
    sheet.save(out)

if __name__ == "__main__":
    main(sys.argv[1], int(sys.argv[2]) if len(sys.argv) > 2 else 142)
