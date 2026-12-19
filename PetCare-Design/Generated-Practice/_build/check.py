"""Structural validators for generated pages (geometry-level, independent of rendering)."""
import re
from PIL import ImageFont

_FONTS = {}


def font(size, bold=False):
    k = (size, bold)
    if k not in _FONTS:
        _FONTS[k] = ImageFont.truetype(r"C:\Windows\Fonts\arialbd.ttf" if bold else r"C:\Windows\Fonts\arial.ttf", int(round(size)))
    return _FONTS[k]


def strip_html(s):
    return re.sub(r"<[^>]+>", "", s)


def wrap_lines(text, width, size, bold=False):
    f = font(size, bold)
    lines = 0
    for para in text.split("\n"):
        words = para.split(" ")
        cur = ""
        n = 1
        for w in words:
            t = (cur + " " + w).strip()
            if f.getlength(t) <= width or not cur:
                cur = t
            else:
                n += 1
                cur = w
        longest = max((f.getlength(w) for w in words), default=0)
        lines += n
        if longest > width:
            lines += 100  # single word does not fit
    return lines


def abs_rect(pg, i):
    g = pg.geo[i]
    if "abs" in g:
        return g["abs"]
    x, y = pg.abs_xy(i)
    return (x, y, g["w"], g["h"])


def style_val(st, key, default=None):
    m = re.findall(rf"(?:^|;){key}=([^;]*)", st)
    return m[-1] if m else default


def inner_size(st, w, h, kind=""):
    if st.startswith("rhombus") or "rhombus" in st.split(";")[0]:
        iw, ih = w * 0.66, h * 0.55
    elif "shape=parallelogram" in st:
        iw, ih = w - 38, h - 10
    elif "shape=mxgraph.flowchart.terminator" in st:
        iw, ih = w - 52, h - 10
    elif "ellipse" in st.split(";")[0]:
        iw, ih = w * 0.8, h * 0.8
    elif "shape=process" in st:
        iw, ih = w - 0.16 * w - 8, h - 4
    else:
        sl = float(style_val(st, "spacingLeft", 0) or 0)
        sr = float(style_val(st, "spacingRight", 0) or 0)
        sp = float(style_val(st, "spacing", 2) or 2)
        if kind == "note":
            sp = 10
        iw = w - sl - sr - 2 * (sp if "spacing=" in st else 4)
        ih = h - 2 * (sp if "spacing=" in st else 2)
    if "shape=note" in st:
        ih = h - 14
    return iw, ih


def fit_font(st, w, h, label, sizes=(11, 10.5, 10, 9.5), kind=""):
    """largest font size from `sizes` at which `label` fits the shape, else None"""
    bold = (int(style_val(st, "fontStyle", "0")) & 1) == 1
    iw, ih = inner_size(st, w, h, kind)
    for s in sizes:
        lines = wrap_lines(strip_html(label.replace("**", "")), iw, s, bold)
        if lines < 100 and lines * s * 1.22 <= ih + 1:
            return s
    return None


def text_fit_issues(pg, min_size=0):
    out = []
    for i, g in pg.geo.items():
        lab = g["label"]
        if not lab or g["kind"] in ("container",):
            continue
        st = g["style"]
        size = float(style_val(st, "fontSize", 12))
        bold = (int(style_val(st, "fontStyle", "0")) & 1) == 1
        w, h = g["w"], g["h"]
        iw, ih = inner_size(st, w, h, g["kind"])
        lines = wrap_lines(strip_html(lab.replace("**", "")), iw, size, bold)
        need = lines * size * 1.22
        if lines >= 100 or need > ih + 1:
            out.append(f"{i} [{pg.name}] text may not fit ({lines if lines<100 else 'word'} lines @{size:g}px need {need:.0f} > {ih:.0f}): {lab[:60]!r}")
    return out


def seg_hits_rect(p, q, r, eps=2):
    x0, y0, w, h = r
    x1, y1, x2, y2 = x0 + eps, y0 + eps, x0 + w - eps, y0 + h - eps
    if abs(p[0] - q[0]) < 0.5:  # vertical
        x = p[0]
        lo, hi = min(p[1], q[1]), max(p[1], q[1])
        return x1 < x < x2 and hi > y1 and lo < y2
    if abs(p[1] - q[1]) < 0.5:
        y = p[1]
        lo, hi = min(p[0], q[0]), max(p[0], q[0])
        return y1 < y < y2 and hi > x1 and lo < x2
    return True  # diagonal


def flow_issues(pg, nodes_abs, skip_obstacles=()):
    """nodes_abs: dict id-> (x,y,w,h) for real flow nodes (not lanes)."""
    out = []
    for e in pg.edges:
        poly = e["meta"].get("poly")
        if not poly:
            continue
        for a, b in zip(poly, poly[1:]):
            if abs(a[0] - b[0]) > 0.5 and abs(a[1] - b[1]) > 0.5:
                out.append(f"{e['id']}: diagonal segment {a}->{b}")
        src, tgt = e["meta"].get("src"), e["meta"].get("tgt")
        for nid, r in nodes_abs.items():
            if nid in (src, tgt):
                # allow touching own endpoints; check middle segments only
                inner = list(zip(poly, poly[1:]))
                if len(inner) > 2:
                    for a, b in inner[1:-1]:
                        if seg_hits_rect(a, b, r, eps=3):
                            out.append(f"{e['id']}: middle segment passes through its own node {nid}")
                            break
                continue
            for a, b in zip(poly, poly[1:]):
                if seg_hits_rect(a, b, r):
                    out.append(f"{e['id']}: passes through node {nid} ({a}->{b})")
                    break
        # last segment length (arrowhead room)
        if len(poly) >= 2:
            a, b = poly[-2], poly[-1]
            seglen = abs(a[0] - b[0]) + abs(a[1] - b[1])
            if seglen < 14 and len(poly) > 2:
                out.append(f"{e['id']}: last segment only {seglen:.0f}px (arrowhead room)")
    return out


def edge_crossings(pg):
    """count proper crossings between edge polylines of different edges (info only)."""
    segs = []
    for e in pg.edges:
        poly = e["meta"].get("poly")
        if not poly:
            continue
        for a, b in zip(poly, poly[1:]):
            segs.append((e["id"], a, b))
    n = 0
    pairs = []
    for i in range(len(segs)):
        for j in range(i + 1, len(segs)):
            ei, a, b = segs[i]
            ej, c, d = segs[j]
            if ei == ej:
                continue
            av = abs(a[0] - b[0]) < 0.5
            cv = abs(c[0] - d[0]) < 0.5
            if av == cv:
                continue
            if av:
                x, (y0, y1) = a[0], sorted((c[1], c[1]))
                v, h = (a, b), (c, d)
            else:
                v, h = (c, d), (a, b)
            vx = v[0][0]
            hy = h[0][1]
            if min(h[0][0], h[1][0]) + 1 < vx < max(h[0][0], h[1][0]) - 1 and min(v[0][1], v[1][1]) + 1 < hy < max(v[0][1], v[1][1]) - 1:
                n += 1
                pairs.append((ei, ej, (vx, hy)))
    return n, pairs


def overlaps(rects, ids=None, eps=1):
    out = []
    items = list(rects.items())
    for i in range(len(items)):
        for j in range(i + 1, len(items)):
            (a, ra), (b, rb) = items[i], items[j]
            if not (ra[0] + ra[2] <= rb[0] + eps or rb[0] + rb[2] <= ra[0] + eps or ra[1] + ra[3] <= rb[1] + eps or rb[1] + rb[3] <= ra[1] + eps):
                out.append((a, b))
    return out
