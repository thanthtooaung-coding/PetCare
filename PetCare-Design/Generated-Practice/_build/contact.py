import os, sys
from PIL import Image
Image.MAX_IMAGE_PIXELS = None
HERE = os.path.dirname(os.path.abspath(__file__))
D = os.path.join(HERE, "tmp", "final")
ids = [int(a) for a in sys.argv[2:]]
H = 700
ims = []
for i in ids:
    im = Image.open(os.path.join(D, f"p{i:02d}.png")).convert("RGB")
    r = H / im.height
    if im.width * r > 900:
        r = 900 / im.width
    ims.append(im.resize((int(im.width * r), int(im.height * r)), Image.LANCZOS))
W = sum(i.width for i in ims) + 10 * (len(ims) + 1)
sheet = Image.new("RGB", (W, H + 20), "#888")
x = 10
for im in ims:
    sheet.paste(im, (x, 10)); x += im.width + 10
sheet.save(os.path.join(HERE, "tmp", sys.argv[1]))
