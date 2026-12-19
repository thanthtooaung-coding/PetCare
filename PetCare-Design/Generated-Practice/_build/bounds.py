"""Check that every top-level cell lies within the page dimensions; list offenders."""
import os, re, sys
import xml.etree.ElementTree as ET
HERE = os.path.dirname(os.path.abspath(__file__))
FILE = os.path.join(os.path.dirname(HERE), "PetCare-Practice.drawio")
root = ET.parse(FILE).getroot()
for k, d in enumerate(root):
    m = d.find("mxGraphModel")
    pw, ph = int(m.get("pageWidth")), int(m.get("pageHeight"))
    bad = []
    mx = my = 0
    ids = {}
    for c in d.iter("mxCell"):
        ids[c.get("id")] = c
    def absxy(c):
        g = c.find("mxGeometry")
        x, y = float(g.get("x", 0)), float(g.get("y", 0))
        p = c.get("parent")
        while p not in ("1", "0", None):
            pg = ids[p].find("mxGeometry")
            x += float(pg.get("x", 0)); y += float(pg.get("y", 0))
            p = ids[p].get("parent")
        return x, y
    for c in d.iter("mxCell"):
        if c.get("vertex") != "1":
            continue
        g = c.find("mxGeometry")
        x, y = absxy(c)
        w, h = float(g.get("width", 0)), float(g.get("height", 0))
        mx, my = max(mx, x + w), max(my, y + h)
        if x < 0 or y < 0 or x + w > pw or y + h > ph:
            bad.append((c.get("id"), round(x), round(y), round(w), round(h), (c.get("value") or "")[:30]))
    print(f"{k:02d} {d.get('name'):40s} page {pw}x{ph} content-max {round(mx)}x{round(my)} outside={len(bad)}")
    for b in bad[:8]:
        print("     ", b)
