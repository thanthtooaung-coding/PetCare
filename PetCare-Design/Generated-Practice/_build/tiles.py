import sys
from PIL import Image
# usage: tiles.py <png> <cols> <rows> <prefix> [x0 y0 x1 y1 as fractions]
src, cols, rows, prefix = sys.argv[1], int(sys.argv[2]), int(sys.argv[3]), sys.argv[4]
im = Image.open(src)
W, H = im.size
f = [float(v) for v in sys.argv[5:9]] if len(sys.argv) >= 9 else [0, 0, 1, 1]
x0, y0, x1, y1 = int(f[0] * W), int(f[1] * H), int(f[2] * W), int(f[3] * H)
tw, th = (x1 - x0) / cols, (y1 - y0) / rows
import time
tag = int(time.time()) % 100000
for r in range(rows):
    for c in range(cols):
        box = (int(x0 + c * tw), int(y0 + r * th), int(x0 + (c + 1) * tw), int(y0 + (r + 1) * th))
        im.crop(box).save(f"tmp/{prefix}_{tag}_{r}{c}.png")
        print(f"tmp/{prefix}_{tag}_{r}{c}.png", box)
