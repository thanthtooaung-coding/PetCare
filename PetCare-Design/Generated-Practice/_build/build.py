"""Assemble the 14 pages into PetCare-Practice.drawio (only file written outside _build/)."""
import os, sys, subprocess
sys.path.insert(0, os.path.dirname(__file__))
from lib import *
from check import *
import pages_flow, pages_ds, pages_hier, pages_wire, pages_tablet, pages_gesture

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(os.path.dirname(HERE), "PetCare-Practice.drawio")


def build():
    doc = Doc()
    items = []

    def add(out):
        pg, fl = out if isinstance(out, tuple) else (out, None)
        doc.add(pg)
        items.append((pg, fl))

    add(pages_ds.page00())
    add(pages_hier.page01())
    for fn in pages_flow.FLOW_PAGES:
        add(fn())
    for pg in pages_wire.build_wire_pages():
        add(pg)
    add(pages_tablet.page12())
    add(pages_gesture.page13())
    return doc, items


if __name__ == "__main__":
    doc, items = build()
    xml = doc.xml()
    with open(OUT, "w", encoding="utf8", newline="\n") as fh:
        fh.write(xml)
    print("wrote", OUT, len(xml), "bytes;", len(doc.pages), "pages")
    tot = 0
    for k, (pg, fl) in enumerate(items):
        iss = text_fit_issues(pg)
        tot += len(iss)
        print(f"  {k:02d}  {pg.name:45s} {pg.w}x{pg.h}  {len(pg.cells)} cells  text-fit warnings: {len(iss)}")
        for m in iss[:12]:
            print("        ", m)
    print("total text-fit warnings:", tot)
