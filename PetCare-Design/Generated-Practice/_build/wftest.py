"""python wftest.py <lf|hf> KEY [KEY ...]  -> renders the selected frames side by side to tmp/wf_<mode>.png"""
import sys, os, subprocess, copy
sys.path.insert(0, os.path.dirname(__file__))
from lib import *
import wf
from wf_parse import parse
from devtest import OUT, DRAWIO

mode = sys.argv[1]
keys = sys.argv[2:]
frames = parse()
by = {f["key"]: f for f in frames}
sel = [copy.deepcopy(by[k]) for k in keys]
x = 40
hmax = 0
for fr in sel:
    fr["x"], fr["y"] = x, 80
    x += 440
    hmax = max(hmax, fr["h"])
pg = Page("test", x, hmax + 420)
wf.ROWS = []
wfby = by
sel_by = {f["key"]: f for f in frames}
# S09 needs S08 rows
orig = wf.render_frame
f_by = sel_by
for fr in sel:
    f, lines = wf.render_frame(pg, fr, mode, f_by)
    key = fr["key"].replace("-", "_")
    text(pg, fr["label"], fr["x"], fr["y"] - 40, 360, 36, size=16, bold=True, valign="bottom")
    nl = len(lines) + 3
    body = "\n".join(lines)
    if body:
        text(pg, body, fr["x"], fr["y"] + fr["h"] + 12, 400, len(lines) * 15 + 6, size=11, color="#3F4948", valign="top")
doc = Doc()
doc.add(pg)
path = os.path.join(OUT, f"wf_{mode}.drawio")
open(path, "w", encoding="utf8").write(doc.xml())
png = os.path.join(OUT, f"wf_{mode}.png")
r = subprocess.run([DRAWIO, "-x", "-f", "png", "-p", "1", "-o", png, path], capture_output=True, text=True, timeout=240)
print(r.returncode, r.stderr.strip()[:300], len(pg.cells), "cells")
