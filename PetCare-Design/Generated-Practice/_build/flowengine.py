"""Flowchart engine: parses the node / connector tables of the existing walkthrough documents
(06-Drawing-Preparation/walkthrough-0X-*.md), builds native draw.io shapes and routes orthogonal connectors.

The walkthroughs remain the single source of truth for step IDs, labels, geometry and connector routes.
"""
import re, io
from lib import *

DOCS = r"D:\GitHub\PetCare\PetCare-Design\06-Drawing-Preparation"

# ------------------------------------------------------------------ styles (walkthrough-09 Step 2 / page-organisation)
FS = 11
BASE = f"whiteSpace=wrap;html=1;fontFamily={FONT};fontSize={FS};fontColor={C['on_surface']};strokeWidth=1.5;"
KIND_STYLE = {
    "term": f"shape=mxgraph.flowchart.terminator;{BASE}fillColor={C['primary_c']};strokeColor={C['primary']};fontColor={C['on_primary_c']};fontStyle=1;",
    "proc": f"rounded=0;{BASE}fillColor=#FFFFFF;strokeColor={C['on_surf_var']};",
    "predef": f"shape=process;backgroundOutline=1;size=0.08;{BASE}fillColor=#FFFFFF;strokeColor={C['primary']};",
    "dec": f"rhombus;{BASE}fillColor={C['secondary_c']};strokeColor={C['secondary']};",
    "data": f"shape=parallelogram;perimeter=parallelogramPerimeter;fixedSize=1;size=16;{BASE}fillColor={C['tertiary_c']};strokeColor={C['tertiary']};",
}
ERR = f"fillColor={C['error_c']};strokeColor={C['error']};"
OK = f"fillColor={C['success_c']};strokeColor={C['success']};"
EDGE = (f"edgeStyle=orthogonalEdgeStyle;rounded=1;orthogonalLoop=1;jettySize=auto;html=1;strokeColor={C['on_surf_var']};"
        f"strokeWidth=1.5;endArrow=block;endFill=1;endSize=7;fontFamily={FONT};fontSize=11;fontColor={C['on_surface']};"
        f"labelBackgroundColor=#FFFFFF;jumpStyle=arc;jumpSize=8;")

SIDE_PIN = {"B": (0.5, 1), "T": (0.5, 0), "R": (1, 0.5), "L": (0, 0.5)}
MOVE_SIDE_EXIT = {"D": "B", "U": "T", "R": "R", "L": "L"}
MOVE_SIDE_ENTRY = {"D": "T", "U": "B", "R": "L", "L": "R"}   # moving down enters through top, etc.


class Node:
    def __init__(self, id, kind, x, y, w, h, label, key=False, flavor=None, tag=None):
        self.id, self.kind, self.x, self.y, self.w, self.h = id, kind, x, y, w, h
        self.label, self.key, self.flavor, self.tag = label, key, flavor, tag
        self.cell = None
        self.parent = "1"

    @property
    def cx(self): return self.x + self.w / 2
    @property
    def cy(self): return self.y + self.h / 2


def _kind(shape):
    s = shape.lower()
    if "terminator" in s or "oval" in s: return "term"
    if "predefined" in s: return "predef"
    if "decision" in s or "diam" in s: return "dec"
    if "data" in s or "para" in s: return "data"
    return "proc"


def clean(s):
    return re.sub(r"\*\*", "", s).strip()


def parse_walkthrough(fname):
    text_ = open(f"{DOCS}\\{fname}", encoding="utf8").read()
    nodes, edges = {}, []
    order = []
    node_re = re.compile(r"^\|\s*([A-Za-z][\w\-]*)\s*\|\s*([^|]+?)\s*\|\s*(\d+)\s*\|\s*(\d+)\s*\|\s*\**\s*(\d+)\s*×\s*(\d+)\s*\**\s*\|\s*([^|]*?)\s*\|(.*)$")
    edge_re = re.compile(r"^\|\s*(\d+[a-z]?)\s*\|\s*([\w\-]+)\s*→\s*([\w\-]+)\s*\|(.*)$")
    for ln in text_.splitlines():
        m = node_re.match(ln)
        if m:
            nid, shape, x, y, w, h, label, rest = m.groups()
            flavor = None
            r = rest.lower()
            sh = shape.lower()
            if "error" in sh or "error" in r: flavor = "err"
            if "success" in sh or "success" in r: flavor = "ok"
            key = "2 px" in sh
            n = Node(nid, _kind(shape), int(x), int(y), int(w), int(h), label.strip(), key, flavor)
            nodes[nid] = n
            order.append(nid)
            continue
        m = edge_re.match(ln)
        if m:
            num, a, b, rest = m.groups()
            cells = [c.strip() for c in rest.strip().rstrip("|").split("|")]
            while len(cells) < 3: cells.append("")
            dirc, label, route = cells[0], cells[1], " | ".join(cells[2:])
            edges.append(dict(num=num, src=a, tgt=b, dir=dirc, label=label, route=route))
    return nodes, order, edges


# ------------------------------------------------------------------ routing
_STRIP = re.compile(r"(?:\w+'s\s+)?\*{0,2}(?:left|right|top|bottom)\*{0,2}\s+(?:side|vertex)(?:-?\w+)?|top-right|top-left", re.I)
_MOVE = re.compile(r"\b(right|left|up|down)\b", re.I)
_VIA = re.compile(r"\b([xy])\s*(\d{2,5})\b")
_PIN = re.compile(r"(exitX|exitY|entryX|entryY)\s*=\s*([\d.]+)")
_INTO = re.compile(r"into\s+(?:\w+'s\s+)?\*{0,2}(left|right|top|bottom)\*{0,2}\s+side", re.I)
_ENTRYSIDE = re.compile(r"(?:into|from|leave)\s+\w+'s\s+\*{0,2}(left|right|top|bottom)\*{0,2}\s+(?:side|vertex)", re.I)
ARROWS = {"↓": "D", "↑": "U", "→": "R", "←": "L"}


def analyse(edge):
    dirc, route = edge["dir"], edge["route"]
    both = dirc + " | " + route
    pins = {k: float(v) for k, v in _PIN.findall(both)}
    # explicit entry side
    entry_side = None
    mi = _INTO.search(both)
    if mi:
        entry_side = {"left": "L", "right": "R", "top": "T", "bottom": "B"}[mi.group(1).lower()]
    # moves
    r2 = _STRIP.sub(" ", _PIN.sub(" ", both))
    r2 = re.sub(r"into\s+\w+'s", " ", r2)
    moves = [m.upper()[0] if m.lower() != "up" else "U" for m in _MOVE.findall(r2)]
    moves = ["U" if m == "U" else m for m in moves]
    # arrows in dir column
    arrows = [ARROWS[c] for c in dirc if c in ARROWS]
    vias = [(a, int(v)) for a, v in _VIA.findall(_PIN.sub(" ", route))]
    return dict(pins=pins, entry_side=entry_side, moves=moves, arrows=arrows, vias=vias)


def side_point(n, side, pins=None, prefix="exit"):
    fx, fy = SIDE_PIN[side]
    if pins:
        if f"{prefix}X" in pins: fx = pins[f"{prefix}X"]
        if f"{prefix}Y" in pins: fy = pins[f"{prefix}Y"]
    return (n.x + fx * n.w, n.y + fy * n.h), (fx, fy)


def side_from_pin(fx, fy):
    if fy == 0: return "T"
    if fy == 1: return "B"
    if fx == 0: return "L"
    return "R"


def route_edge(src, tgt, info, force_exit=None, force_entry=None):
    pins = info["pins"]
    moves, arrows = info["moves"], info["arrows"]
    # exit side
    if force_exit:
        ex_side = force_exit
    elif "exitX" in pins or "exitY" in pins:
        ex_side = side_from_pin(pins.get("exitX", 0.5), pins.get("exitY", 0.5))
        if "exitX" in pins and "exitY" not in pins:
            ex_side = "B" if (moves and moves[0] == "D") or (not moves and arrows and arrows[0] == "D") else ex_side
    elif moves:
        ex_side = MOVE_SIDE_EXIT[moves[0]]
    elif arrows:
        ex_side = MOVE_SIDE_EXIT[arrows[0]]
    else:
        ex_side = "B"
    # entry side
    if force_entry:
        en_side = force_entry
    elif "entryX" in pins or "entryY" in pins:
        en_side = side_from_pin(pins.get("entryX", 0.5), pins.get("entryY", 0.0 if "entryY" not in pins else pins["entryY"]))
        if "entryY" not in pins and "entryX" in pins:
            en_side = "T"
    elif info["entry_side"]:
        en_side = info["entry_side"]
    elif moves:
        en_side = MOVE_SIDE_ENTRY[moves[-1]]
    elif arrows:
        en_side = MOVE_SIDE_ENTRY[arrows[-1]]
    else:
        en_side = "T"
    expins = {k: v for k, v in pins.items() if k.startswith("exit")}
    enpins = {k: v for k, v in pins.items() if k.startswith("entry")}
    P, pin_x = side_point(src, ex_side, expins, "exit")
    E, pin_e = side_point(tgt, en_side, enpins, "entry")
    vias = list(info["vias"])
    vertical_in = en_side in "TB"
    # drop trailing via that only re-states the entry coordinate
    if vias:
        la = vias[-1][0]
        if (vertical_in and la == "x") or (not vertical_in and la == "y"):
            vias = vias[:-1]
    pts = [P]
    cur = P
    for axis, val in vias:
        new = (val, cur[1]) if axis == "x" else (cur[0], val)
        if new != cur:
            pts.append(new)
            cur = new
    # finalise
    vertical_out = ex_side in "TB"
    if not vias:
        if vertical_out and vertical_in:
            if abs(P[0] - E[0]) > 0.5:
                my = (P[1] + E[1]) / 2
                pts += [(P[0], my), (E[0], my)]
        elif not vertical_out and not vertical_in:
            if abs(P[1] - E[1]) > 0.5:
                mx = (P[0] + E[0]) / 2
                pts += [(mx, P[1]), (mx, E[1])]
        elif vertical_out and not vertical_in:
            pts.append((P[0], E[1]))
        else:
            pts.append((E[0], P[1]))
    else:
        last = pts[-1]
        if vertical_in:
            if abs(last[0] - E[0]) > 0.5:
                pts.append((E[0], last[1]))
        else:
            if abs(last[1] - E[1]) > 0.5:
                pts.append((last[0], E[1]))
    pts.append(E)
    # simplify collinear / duplicate points
    out = [pts[0]]
    for p in pts[1:]:
        if abs(p[0] - out[-1][0]) < 0.5 and abs(p[1] - out[-1][1]) < 0.5:
            continue
        out.append(p)
    changed = True
    while changed and len(out) > 2:
        changed = False
        for i in range(1, len(out) - 1):
            a, b, c = out[i - 1], out[i], out[i + 1]
            if (abs(a[0] - b[0]) < 0.5 and abs(b[0] - c[0]) < 0.5) or (abs(a[1] - b[1]) < 0.5 and abs(b[1] - c[1]) < 0.5):
                del out[i]
                changed = True
                break
    return dict(poly=out, ex_side=ex_side, en_side=en_side, pin_x=pin_x, pin_e=pin_e)


def poly_len(poly):
    return sum(abs(poly[i + 1][0] - poly[i][0]) + abs(poly[i + 1][1] - poly[i][1]) for i in range(len(poly) - 1))


def edge_style(r, dashed=False, extra="", key=False):
    fx, fy = r["pin_x"]
    ex, ey = r["pin_e"]
    st = EDGE + f"exitX={fx};exitY={fy};exitDx=0;exitDy=0;entryX={ex};entryY={ey};entryDx=0;entryDy=0;"
    if dashed:
        st += "dashed=1;"
    return st + extra


# ------------------------------------------------------------------ page builder
class Flow:
    """Builds one flowchart page from a walkthrough file."""

    def __init__(self, pg, fname, id_prefix=""):
        self.pg = pg
        self.prefix = id_prefix
        self.nodes, self.order, self.edges = parse_walkthrough(fname)
        self.containers = []      # (id, x,y,w,h) swimlanes to adopt children
        self.circles = {}         # (tgt, letter) -> id
        self.circle_boxes = []
        self.issues = []
        self.label_overrides = {}
        self.label_map = {}
        self.font_map = {}
        self.ymap = {}

    def nid(self, i):
        return f"{self.prefix}{i}"

    def add_container(self, value, st, x, y, w, h, adopt=True, id=None):
        cid = self.pg.swimlane(value, st, x, y, w, h, id=id)
        if adopt:
            self.containers.append((cid, x, y, w, h))
        return cid

    def _parent_of(self, n):
        best = None
        for cid, x, y, w, h in self.containers:
            if x <= n.x and y <= n.y and n.x + n.w <= x + w and n.y + n.h <= y + h:
                if best is None or w * h < best[3] * best[4]:
                    best = (cid, x, y, w, h)
        return best

    def grow(self, nid, dw=0, dh=0):
        """enlarge a node symmetrically around its centre (connectors attach to the centre pins, so routes stay valid)"""
        n = self.nodes[nid]
        n.x -= dw / 2; n.w += dw
        n.y -= dh / 2; n.h += dh

    def shift_nodes(self, y0, dy, ids=None):
        for n in self.nodes.values():
            if n.y >= y0 and (ids is None or n.id in ids):
                n.y += dy

    def draw_nodes(self, only=None):
        pg = self.pg
        for nid in self.order:
            n = self.nodes[nid]
            if n.cell:
                continue
            st = KIND_STYLE[n.kind]
            if n.flavor == "err": st += ERR
            if n.flavor == "ok": st += OK
            if n.key: st += "strokeWidth=2.5;"
            if n.kind == "dec":
                sp = round(n.w * 0.17)
                st += f"spacingLeft={sp};spacingRight={sp};"
            if n.kind == "data":
                st += "spacingLeft=10;spacingRight=10;"
            if n.id in self.font_map:
                st += f"fontSize={self.font_map[n.id]};"
            lab = self.label_map.get(n.id, n.label)
            n.label = lab
            if n.id not in self.font_map:
                from check import fit_font
                fs = fit_font(st, n.w, n.h, lab)
                if fs and fs != 11:
                    st += f"fontSize={fs};"
                elif fs is None:
                    st += "fontSize=9.5;"
            par = self._parent_of(n)
            if par:
                cid, px, py, pw, ph = par
                n.cell = pg.v(lab, st, n.x - px, n.y - py, n.w, n.h, parent=cid, id=self.nid(n.id), kind="node:" + n.kind)
                n.parent = cid
            else:
                n.cell = pg.v(lab, st, n.x, n.y, n.w, n.h, id=self.nid(n.id), kind="node:" + n.kind)
            # absolute geometry registry for checks
            pg.geo[n.cell]["abs"] = (n.x, n.y, n.w, n.h)

    def add_extra_node(self, id, kind, x, y, w, h, label, flavor=None, key=False):
        n = Node(id, kind, x, y, w, h, label, key, flavor)
        self.nodes[id] = n
        self.order.append(id)
        return n

    # --- connectors
    def _free_circle_spot(self, n, prefer, gap, used_sides, exclude=()):
        pg = self.pg
        size = 32
        cand = []
        for g2, off in ((0, 0), (40, 0), (40, 56), (40, -56), (80, 0), (80, 56), (80, -56)):
          for s in prefer:
            if s in used_sides.get(n.id, set()):
                continue
            g = gap + g2
            if s == "R": x, y = n.x + n.w + g, n.cy - size / 2 + off
            elif s == "L": x, y = n.x - g - size, n.cy - size / 2 + off
            elif s == "B": x, y = n.cx - size / 2 + off, n.y + n.h + g
            else: x, y = n.cx - size / 2 + off, n.y - g - size
            cand.append((s, x, y, None))
        if n.kind != "dec":
            for g2 in (0, 40):
                for s in prefer:
                    if s not in used_sides.get(n.id, set()) or s not in "TB":
                        continue
                    for fr in (0.2, 0.8):
                        g = gap + g2
                        x = n.x + fr * n.w - size / 2
                        y = n.y + n.h + g if s == "B" else n.y - g - size
                        cand.append((s, x, y, fr))
        for s, x, y, pf in cand:
            box_ = (x - 6, y - 6, size + 12, size + 12)
            ok = x > 8 and y > 140 and x + size < pg.w - 8 and y + size < pg.h - 48
            for o in self.nodes.values():
                if self._overlap(box_, (o.x, o.y, o.w, o.h)):
                    ok = False
                    break
            if ok:
                for b in self.circle_boxes:
                    if self._overlap(box_, b):
                        ok = False
                        break
            if ok:
                for ob in list(getattr(self, "obstacles", [])) + list(self.pg.obstacles):
                    if self._overlap(box_, ob):
                        ok = False
                        break
            if ok:
                return s, x, y, pf
        return None

    @staticmethod
    def _overlap(a, b):
        return not (a[0] + a[2] <= b[0] or b[0] + b[2] <= a[0] or a[1] + a[3] <= b[1] or b[1] + b[3] <= a[1])

    @staticmethod
    def _seg_cross(a, b, c, d, perp_only=False):
        """True if orthogonal segments ab and cd touch/cross/overlap (endpoints shrunk 1.5px)."""
        def norm(p, q):
            if abs(p[0] - q[0]) < 0.5:
                lo, hi = sorted((p[1], q[1]))
                return ("v", p[0], lo + 1.5, hi - 1.5)
            lo, hi = sorted((p[0], q[0]))
            return ("h", p[1], lo + 1.5, hi - 1.5)
        s1, s2 = norm(a, b), norm(c, d)
        if s1[2] > s1[3] or s2[2] > s2[3]:
            return False
        if s1[0] == s2[0]:
            return (not perp_only) and abs(s1[1] - s2[1]) < 3 and s1[2] < s2[3] and s2[2] < s1[3]
        v, h = (s1, s2) if s1[0] == "v" else (s2, s1)
        return h[2] <= v[1] <= h[3] and v[2] <= h[1] <= v[3]

    def _poly_clear(self, poly, own_ids, relax=False):
        from check import seg_hits_rect
        for a, b in zip(poly, poly[1:]):
            for o in self.nodes.values():
                if o.id in own_ids:
                    continue
                if seg_hits_rect(a, b, (o.x, o.y, o.w, o.h), eps=0):
                    return False
            for pl in getattr(self, "edge_polys", []):
                for c, d in zip(pl, pl[1:]):
                    if self._seg_cross(a, b, c, d, perp_only=relax):
                        return False
            for pl in getattr(self, "jump_polys", []):
                for c, d in zip(pl, pl[1:]):
                    if self._seg_cross(a, b, c, d, perp_only=True):
                        return False
        return True

    def _free_circle_spot(self, n, prefer, gap, used_sides, exclude=(), target=False):
        pg = self.pg
        size = 32
        cand = []
        for g2, off in ((0, 0), (40, 0), (40, 56), (40, -56), (80, 0), (80, 56), (80, -56), (120, 0), (120, 56), (120, -56)):
            for s in prefer:
                if s in used_sides.get(n.id, set()):
                    # a side used only by other jump circles may fan out (offset elbow) again
                    if s in getattr(self, "reg_used", {}).get(n.id, set()) or off == 0:
                        continue
                g = gap + g2
                if s == "R": x, y = n.x + n.w + g, n.cy - size / 2 + off
                elif s == "L": x, y = n.x - g - size, n.cy - size / 2 + off
                elif s == "B": x, y = n.cx - size / 2 + off, n.y + n.h + g
                else: x, y = n.cx - size / 2 + off, n.y - g - size
                cand.append((s, x, y, None))
        if n.kind != "dec":
            for g2 in (0, 40, 80):
                for s in prefer:
                    if s not in used_sides.get(n.id, set()):
                        continue
                    g = gap + g2
                    for fr in (0.2, 0.8):
                        if s in "TB":
                            x = n.x + fr * n.w - size / 2
                            y = n.y + n.h + g if s == "B" else n.y - g - size
                        else:
                            x = n.x + n.w + g if s == "R" else n.x - g - size
                            y = n.y + fr * n.h - size / 2
                        cand.append((s, x, y, fr))
        # last tier: merge into the pin of a side already used by a regular edge (offset elbow joins its final segment)
        cand2 = []
        for g2 in (0, 40, 80, 120):
            for off in (56, -56, 112, -112):
                for s in prefer:
                    if s not in getattr(self, "reg_used", {}).get(n.id, set()):
                        continue
                    g = gap + g2
                    if s == "R": x, y = n.x + n.w + g, n.cy - size / 2 + off
                    elif s == "L": x, y = n.x - g - size, n.cy - size / 2 + off
                    elif s == "B": x, y = n.cx - size / 2 + off, n.y + n.h + g
                    else: x, y = n.cx - size / 2 + off, n.y - g - size
                    cand2.append((s, x, y, None))
        n_strict = len(cand)
        cand = cand + cand2
        fallback = None
        for ci, (s, x, y, pf) in enumerate(cand):
            relax = ci >= n_strict
            box_ = (x - 6, y - 6, size + 12, size + 12)
            ok = x > 8 and y > 140 and x + size < pg.w - 8 and y + size < pg.h - 48
            if ok:
                for o in self.nodes.values():
                    if self._overlap(box_, (o.x, o.y, o.w, o.h)):
                        ok = False
                        break
            if ok:
                for b in self.circle_boxes:
                    if self._overlap(box_, b):
                        ok = False
                        break
            if ok:
                for ob in list(getattr(self, "obstacles", [])) + list(self.pg.obstacles):
                    if self._overlap(box_, ob):
                        ok = False
                        break
            if ok:
                from check import seg_hits_rect
                cb = (x - 3, y - 3, size + 6, size + 6)
                for pl in getattr(self, "edge_polys", []):
                    if any(seg_hits_rect(a, b, cb, eps=0) for a, b in zip(pl, pl[1:])):
                        ok = False
                        break
            if not ok:
                continue
            # polyline from node pin to circle pin
            pinkw = {}
            if pf is not None:
                pinkw = {("exitX" if s in "TB" else "exitY"): pf}
            p, _ = side_point(n, s, pinkw)
            cx_, cy_ = x + 16, y + 16
            q = (cx_ + (-16 if s == "R" else 16 if s == "L" else 0), cy_ + (-16 if s == "B" else 16 if s == "T" else 0))
            poly = self._z(p, q, s)
            if self._poly_clear(poly, {n.id}, relax=relax):
                return s, x, y, pf
            if fallback is None:
                fallback = (s, x, y, pf)
        if fallback:
            self.issues.append(f"(info) jump circle near {n.id} placed where its short connector may touch another line")
        return fallback

    def draw_edges(self, overrides=None, dashed_ids=()):
        pg = self.pg
        overrides = overrides or {}
        info_list = []
        used = {}
        for e in self.edges:
            if e["src"] not in self.nodes or e["tgt"] not in self.nodes:
                self.issues.append(f"edge {e['num']}: unknown node {e['src']}->{e['tgt']}")
                continue
            ov = overrides.get(e["num"], {})
            if ov.get("like"):
                info = analyse(next(x for x in self.edges if x["num"] == ov["like"]))
            else:
                info = analyse(e)
            ym = ov.get("ymap", self.ymap)
            info["vias"] = [(a, ym.get(v, v) if a == "y" else v) for a, v in info["vias"]]
            jump = "jump" in e["dir"].lower() and not ov.get("nojump")
            if "jump" in e["dir"].lower() and ov.get("nojump"):
                info["moves"] = ov.get("moves", [])
            e["info"], e["jump"], e["ov"] = info, jump, ov
            if not jump:
                s, t = self.nodes[e["src"]], self.nodes[e["tgt"]]
                r = route_edge(s, t, info, ov.get("exit"), ov.get("entry"))
                if ov.get("via"):
                    inf2 = dict(info); inf2["vias"] = ov["via"]
                    r = route_edge(s, t, inf2, ov.get("exit"), ov.get("entry"))
                e["route_res"] = r
                used.setdefault(s.id, set()).add(r["ex_side"])
                used.setdefault(t.id, set()).add(r["en_side"])
        self.used_sides = used
        self.reg_used = {k: set(v) for k, v in used.items()}
        self.edge_polys = [e["route_res"]["poly"] for e in self.edges if "route_res" in e]
        self.jump_polys = []
        # several labelled branches leaving the same vertex: put each label on its own last segment, not at the shared start
        grp = {}
        for e in self.edges:
            if "route_res" in e and clean(e["label"]):
                grp.setdefault((e["src"], e["route_res"]["ex_side"]), []).append(e)
        self.spread = {}
        for key, lst in grp.items():
            if len(lst) < 2:
                continue
            for e in lst:
                poly = e["route_res"]["poly"]
                if len(poly) < 3:
                    continue
                a, b = poly[-2], poly[-1]
                last = abs(a[0] - b[0]) + abs(a[1] - b[1])
                lab_w = 5.6 * len(clean(e["label"]))
                vertical = abs(a[0] - b[0]) < 0.5
                if vertical and last >= 44:
                    self.spread[e["num"]] = last / 2
                elif vertical:
                    self.spread[e["num"]] = last + 24
                elif last >= lab_w + 30:
                    self.spread[e["num"]] = last / 2
                else:
                    self.spread[e["num"]] = last + lab_w / 2 + 8
        for e in sorted(self.edges, key=lambda x: overrides.get(x["num"], {}).get("z", 0)):
            if "info" not in e:
                continue
            s, t = self.nodes[e["src"]], self.nodes[e["tgt"]]
            label = clean(e["label"])
            label = self.label_overrides.get(e["num"], label)
            label = overrides.get(e["num"], {}).get("label", label)
            if e["jump"]:
                self._draw_jump(e, s, t, label)
                continue
            r = e["route_res"]
            poly = r["poly"]
            st = edge_style(r) + overrides.get(e["num"], {}).get("style", "")
            if e["num"] in dashed_ids:
                st += "dashed=1;"
            pts = poly[1:-1]
            L = poly_len(poly)
            lpos = None
            if label:
                d = 20 + 3.3 * len(label)
                if L > 0:
                    lpos = round(max(-0.95, min(0.0, -1 + 2 * d / L)), 3)
                ov_ = overrides.get(e["num"], {})
                if e["num"] in self.spread and L > 0 and ov_.get("lback") is None and ov_.get("lfront") is None:
                    lpos = round(max(-0.98, min(0.98, -1 + 2 * (L - self.spread[e["num"]]) / L)), 3)
                if ov_.get("lback") is not None and L > 0:
                    lpos = round(max(-0.98, min(0.98, -1 + 2 * (L - ov_["lback"]) / L)), 3)
                if ov_.get("lfront") is not None and L > 0:
                    lpos = round(max(-0.98, min(0.98, -1 + 2 * ov_["lfront"] / L)), 3)
            e["id"] = pg.e(s.cell, t.cell, st, pts or None, label, id=self.nid(f"e{e['num']}"), lpos=lpos,
                           loff=overrides.get(e["num"], {}).get("loff"),
                           meta=dict(poly=poly, src=e["src"], tgt=e["tgt"]))

    @staticmethod
    def _z(p, q, side):
        """orthogonal polyline p->q leaving p through `side`"""
        if abs(p[0] - q[0]) < 0.5 or abs(p[1] - q[1]) < 0.5:
            return [p, q]
        if side in "LR":
            mx = (p[0] + q[0]) / 2
            return [p, (mx, p[1]), (mx, q[1]), q]
        my = (p[1] + q[1]) / 2
        return [p, (p[0], my), (q[0], my), q]

    def _draw_jump(self, e, s, t, label):
        pg = self.pg
        info = e["info"]
        m = re.search(r"Jump circle\s+\*{0,2}([\w\-]+)\*{0,2}", e["route"])
        letter = m.group(1) if m else "J"
        ovj = e.get("ov", {})
        gap = ovj.get("gap", min(150, max(40, 24 + 5.6 * len(label.replace("\n", " ")))) if label else 28)
        used = self.used_sides
        order_s = ovj.get("prefer", ["R", "L", "B", "T"])
        order_t = ovj.get("prefer_t", ["L", "R", "T", "B"])
        # source circle
        sp = self._free_circle_spot(s, order_s, gap, used)
        if not sp:
            self.issues.append(f"jump {e['num']}: no free spot near {s.id}")
            return
        side, x, y, pf = sp
        used.setdefault(s.id, set()).add(side)
        cid = pg.v(letter, JUMP, x, y, 32, 32, id=self.nid(f"j{e['num']}s"), kind="jump")
        self.circle_boxes.append((x - 6, y - 6, 44, 44))
        p, pin_s = side_point(s, side, {("exitX" if side in "TB" else "exitY"): pf} if pf is not None else None)
        pin_c = SIDE_PIN[{"R": "L", "L": "R", "B": "T", "T": "B"}[side]]
        st = EDGE + f"exitX={pin_s[0]};exitY={pin_s[1]};exitDx=0;exitDy=0;entryX={pin_c[0]};entryY={pin_c[1]};entryDx=0;entryDy=0;"
        q_ = (x + 16 + (-16 if side == 'R' else 16 if side == 'L' else 0), y + 16 + (-16 if side == 'B' else 16 if side == 'T' else 0))
        zp = self._z(p, q_, side)
        self.jump_polys.append(zp)
        pg.e(s.cell, cid, st, None, label, id=self.nid(f"e{e['num']}a"),
             meta=dict(poly=zp, src=s.id, tgt=None))
        # target circle (shared per target + letter)
        key = (t.id, letter)
        if key not in self.circles:
            tp = self._free_circle_spot(t, order_t, 28, used)
            if not tp:
                self.issues.append(f"jump {e['num']}: no free spot near target {t.id}")
                return
            side, x, y, pf = tp
            used.setdefault(t.id, set()).add(side)
            tid = pg.v(letter, JUMP, x, y, 32, 32, id=self.nid(f"j{e['num']}t"), kind="jump")
            self.circle_boxes.append((x - 6, y - 6, 44, 44))
            pin_c = SIDE_PIN[{"R": "L", "L": "R", "B": "T", "T": "B"}[side]]
            q, pin_t = side_point(t, side, {("entryX" if side in "TB" else "entryY"): pf} if pf is not None else None, "entry")
            st = EDGE + f"exitX={pin_c[0]};exitY={pin_c[1]};exitDx=0;exitDy=0;entryX={pin_t[0]};entryY={pin_t[1]};entryDx=0;entryDy=0;"
            zp = self._z((x + 16 + (16 if side == 'L' else -16 if side == 'R' else 0), y + 16 + (16 if side == 'T' else -16 if side == 'B' else 0)), q, {"L": "R", "R": "L", "T": "B", "B": "T"}[side])
            self.jump_polys.append(zp)
            pg.e(tid, t.cell, st, None, "", id=self.nid(f"e{e['num']}b"),
                 meta=dict(poly=zp, src=None, tgt=t.id))
            self.circles[key] = tid


JUMP = (f"ellipse;whiteSpace=wrap;html=1;aspect=fixed;fillColor=#FFFFFF;strokeColor={C['on_surf_var']};strokeWidth=1.5;"
        f"fontFamily={FONT};fontSize=12;fontStyle=1;fontColor={C['on_surface']};")


# ------------------------------------------------------------------ shared page furniture
def swimlane_style(fill, horizontal=True):
    return (f"swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor={fill};swimlaneFillColor={C['lane_bg']};"
            f"strokeColor={C['outline_var']};fontFamily={FONT};fontSize=14;fontStyle=1;fontColor={C['on_surface']};"
            f"{'horizontal=0;' if not horizontal else ''}collapsible=0;")


def legend(pg, x, y, w=368, h=220, include_dashed=False):
    pg.obstacles.append((x, y, w, h))
    pid = pg.v("", f"rounded=1;arcSize=3;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor={C['outline_var']};", x, y, w, h,
               id="legend", kind="container")
    text(pg, "Legend", 16, 6, 200, 20, parent=pid, size=12, bold=True, id="legend_t")
    items = [
        ("term", "Start / End"), ("proc", "Process"), ("dec", "Decision"), ("data", "Input / Output"),
        ("predef", "Predefined process\n(other flowchart)"),
        ("jump", "Jump circle"), ("note", "Note"), ("err", "Error output"), ("ok", "Success output"),
        ("key", "Key decision"),
    ]
    col_w = (w - 24) / 2
    for k, (kind, lab) in enumerate(items):
        cx = 12 + (k // 5) * col_w
        cy = 34 + (k % 5) * 36
        if kind == "jump":
            pg.v("A", JUMP, cx, cy, 24, 24, parent=pid, kind="legend")
        elif kind == "note":
            pg.v("", f"shape=note;size=8;whiteSpace=wrap;html=1;fillColor={C['note']};strokeColor={C['outline_var']};", cx, cy, 36, 24, parent=pid, kind="legend")
        elif kind == "err":
            pg.v("", KIND_STYLE["data"].replace(f"fillColor={C['tertiary_c']};strokeColor={C['tertiary']};", "") + ERR, cx, cy, 36, 24, parent=pid, kind="legend")
        elif kind == "ok":
            pg.v("", KIND_STYLE["data"].replace(f"fillColor={C['tertiary_c']};strokeColor={C['tertiary']};", "") + OK, cx, cy, 36, 24, parent=pid, kind="legend")
        elif kind == "key":
            pg.v("", KIND_STYLE["dec"] + "strokeWidth=2.5;", cx, cy, 36, 24, parent=pid, kind="legend")
        else:
            pg.v("", KIND_STYLE[kind], cx, cy, 36, 24, parent=pid, kind="legend")
        text(pg, lab, cx + 44, cy - 4, col_w - 46, 32, parent=pid, size=11, color=C["on_surf_var"], id=f"legend_l{k}")
    return pid


def note(pg, value, x, y, w, h, id=None, border=None, size=11, sw=1, title=None):
    st = (f"shape=note;size=14;whiteSpace=wrap;html=1;fillColor={C['note']};strokeColor={border or C['outline_var']};strokeWidth={sw};"
          f"align=left;verticalAlign=top;spacing=10;spacingTop=6;fontFamily={FONT};fontSize={size};fontColor={C['on_surface']};")
    val = (f"**{title}**\n" if title else "") + value
    pg.obstacles.append((x, y, w, h))
    return pg.v(val, st, x, y, w, h, id=id, kind="note")


def dashed_group(pg, title, x, y, w, h, id=None, color=None):
    st = (f"rounded=1;arcSize=2;whiteSpace=wrap;html=1;fillColor=none;strokeColor={color or C['outline_var']};dashed=1;strokeWidth=1.5;"
          f"verticalAlign=top;align=left;spacingLeft=12;spacingTop=8;fontFamily={FONT};fontSize=12;fontStyle=1;fontColor={C['on_surf_var']};")
    return pg.v(title, st, x, y, w, h, id=id, kind="group")
