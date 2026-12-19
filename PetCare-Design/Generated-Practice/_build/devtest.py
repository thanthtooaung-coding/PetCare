import sys, subprocess, os
sys.path.insert(0, os.path.dirname(__file__))
from lib import *
from check import *
import pages_flow

OUT = os.path.join(os.path.dirname(__file__), "tmp")
os.makedirs(OUT, exist_ok=True)
DRAWIO = r"C:\Users\thant\AppData\Local\Programs\draw.io\draw.io.exe"


def report(pg, fl=None):
    nodes_abs = {}
    if fl:
        for nid, n in fl.nodes.items():
            if n.cell:
                nodes_abs[nid] = (n.x, n.y, n.w, n.h)
        for k, b in fl.circles.items():
            pass
    msgs = []
    if fl:
        msgs += fl.issues
        msgs += flow_issues(pg, nodes_abs)
    msgs += text_fit_issues(pg)
    if fl:
        ov = overlaps({k: v for k, v in nodes_abs.items()})
        msgs += [f"node overlap {a} / {b}" for a, b in ov]
        n, pairs = edge_crossings(pg)
        msgs.append(f"(info) {n} edge crossings: {pairs[:12]}")
    return msgs


def run(fns, tag="flows", render_pages=True):
    doc = Doc()
    results = []
    for fn in fns:
        out = fn()
        pg, fl = out if isinstance(out, tuple) else (out, None)
        doc.add(pg)
        results.append((pg, fl))
    path = os.path.join(OUT, f"{tag}.drawio")
    open(path, "w", encoding="utf8").write(doc.xml())
    for k, (pg, fl) in enumerate(results):
        print("=== ", pg.name, len(pg.cells), "cells")
        for m in report(pg, fl):
            print("   ", m)
    if render_pages:
        for k, (pg, fl) in enumerate(results):
            png = os.path.join(OUT, f"{tag}_{k+1:02d}.png")
            r = subprocess.run([DRAWIO, "-x", "-f", "png", "-p", str(k + 1), "-o", png, path], capture_output=True, text=True, timeout=240)
            print("render", pg.name, r.returncode, r.stderr.strip()[:200])
    return doc, results


if __name__ == "__main__":
    names = sys.argv[1:]
    fns = [f for f in pages_flow.FLOW_PAGES if not names or f.__name__[-2:] in names]
    run(fns)
