"""Render every page of the final file to tmp/final/pNN.png using the Draw.io CLI and report image sizes vs page sizes."""
import os, re, subprocess, sys
from PIL import Image
Image.MAX_IMAGE_PIXELS = None
HERE = os.path.dirname(os.path.abspath(__file__))
FILE = os.path.join(os.path.dirname(HERE), "PetCare-Practice.drawio")
DRAWIO = r"C:\Users\thant\AppData\Local\Programs\draw.io\draw.io.exe"
OUT = os.path.join(HERE, "tmp", "final")
os.makedirs(OUT, exist_ok=True)
s = open(FILE, encoding="utf8").read()
dims = re.findall(r'<diagram id="[^"]+" name="([^"]+)">.*?pageWidth="(\d+)" pageHeight="(\d+)"', s, re.S)
only = [int(a) for a in sys.argv[1:]]
for k, (nm, w, h) in enumerate(dims):
    if only and k not in only:
        continue
    png = os.path.join(OUT, f"p{k:02d}.png")
    r = subprocess.run([DRAWIO, "-x", "-f", "png", "-p", str(k + 1), "-o", png, FILE], capture_output=True, text=True, timeout=300)
    sz = Image.open(png).size if os.path.exists(png) else None
    print(f"{k:02d} {nm:40s} page {w}x{h}  png {sz}  rc={r.returncode} {r.stderr.strip()[:100]}")
