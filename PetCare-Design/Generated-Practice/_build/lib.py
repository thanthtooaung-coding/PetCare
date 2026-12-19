"""PetCare practice prototype - core Draw.io XML builder.

Generates native, editable mxGraph XML following the drawio-skill XML rules:
- ids 0 and 1 reserved, semantic ids per page, html=1 labels
- every edge has an expanded <mxGeometry relative="1" as="geometry"/>
- orthogonal rounded edges
"""
import re
from xml.sax.saxutils import escape

# ---------------------------------------------------------------- palette (04-Design-System/color-palette.md)
C = dict(
    primary="#00696B", on_primary="#FFFFFF", primary_c="#B2EFEC", on_primary_c="#002020",
    secondary="#6B5B45", secondary_c="#F6EBD9", on_secondary_c="#2B2116",
    tertiary="#9A4600", tertiary_c="#FFDBC8", accent="#FFB37A", on_tertiary_c="#331200",
    surface="#F8FAF9", surf_low="#F1F4F3", surf="#EBEFEE", surf_high="#E5E9E8",
    on_surface="#191C1C", on_surf_var="#3F4948", outline="#6F7979", outline_var="#BEC9C8",
    error="#BA1A1A", error_c="#FFDAD6", on_error_c="#410002",
    success="#2E7D32", success_c="#C8E6C9",
    inv_surface="#2D3131", inv_on_surface="#EFF1F0", inv_primary="#80D4D6",
    white="#FFFFFF", black="#000000",
    # diagram only
    lf_frame="#F0F0F0", lf_block="#E0E0E0", lf_border="#9E9E9E", lf_text="#616161",
    lane_bg="#FAFCFB", note="#FFF8E1",
    # pet tints
    dog="#DCEFE0", cat="#E8E0F5", bird="#FFF1C9", fish="#D6ECF7", rabbit="#F7E1E8",
)
FONT = "Roboto,Arial,Helvetica,sans-serif"   # Roboto first (design system); falls back to Arial when Roboto is not installed


def attr(s):
    return escape(str(s), {'"': "&quot;"})


def H(text):
    """plain text -> html label. '\n' -> <br>, **bold** -> <b>."""
    t = escape(str(text))
    t = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", t)
    t = t.replace("\n", "<br>")
    return t


def style(base="", **kw):
    parts = [base.rstrip(";")] if base else []
    for k, v in kw.items():
        if v is None:
            continue
        parts.append(f"{k}={v}")
    return ";".join(p for p in parts if p) + ";"


class Page:
    def __init__(self, name, w, h):
        self.name, self.w, self.h = name, w, h
        self.cells = []        # xml strings
        self.geo = {}          # id -> dict(x,y,w,h,parent,kind,label,style)
        self.edges = []        # dict(id,src,tgt,points,label)
        self.ids = set()
        self.n = 1
        self.obstacles = []    # absolute rects (notes, legend) that jump circles must avoid

    # -- id handling
    def nid(self, hint=None):
        if hint:
            i = hint
            if i in self.ids:
                raise ValueError(f"duplicate id {i} on {self.name}")
        else:
            self.n += 1
            i = f"c{self.n}"
            while i in self.ids:
                self.n += 1
                i = f"c{self.n}"
        self.ids.add(i)
        return i

    def abs_xy(self, i):
        g = self.geo[i]
        x, y = g["x"], g["y"]
        p = g["parent"]
        while p != "1":
            pg = self.geo[p]
            x += pg["x"]
            y += pg["y"]
            p = pg["parent"]
        return x, y

    # -- vertices
    def v(self, value, st, x, y, w, h, parent="1", id=None, kind="shape", link=None, tooltip=None):
        i = self.nid(id)
        val = attr(H(value)) if value not in (None, "") else ""
        extra = ""
        self.cells.append(
            f'<mxCell id="{attr(i)}" value="{val}" style="{attr(st)}" vertex="1" parent="{attr(parent)}">'
            f'<mxGeometry x="{_n(x)}" y="{_n(y)}" width="{_n(w)}" height="{_n(h)}" as="geometry"/></mxCell>'
        )
        self.geo[i] = dict(x=x, y=y, w=w, h=h, parent=parent, kind=kind, label=value or "", style=st)
        return i

    def swimlane(self, value, st, x, y, w, h, parent="1", id=None):
        return self.v(value, st, x, y, w, h, parent, id, kind="container")

    # -- edges
    def e(self, src, tgt, st, points=None, label="", parent="1", id=None, lpos=None, loff=None, meta=None):
        i = self.nid(id)
        pts = ""
        if points:
            pts = "<Array as=\"points\">" + "".join(f'<mxPoint x="{_n(px)}" y="{_n(py)}"/>' for px, py in points) + "</Array>"
        off = ""
        if loff:
            off = f'<mxPoint x="{_n(loff[0])}" y="{_n(loff[1])}" as="offset"/>'
        xa = f' x="{lpos}"' if lpos is not None else ""
        val = attr(H(label)) if label else ""
        s_attr = f' source="{attr(src)}"' if src else ""
        t_attr = f' target="{attr(tgt)}"' if tgt else ""
        self.cells.append(
            f'<mxCell id="{attr(i)}" value="{val}" style="{attr(st)}" edge="1" parent="{attr(parent)}"{s_attr}{t_attr}>'
            f'<mxGeometry{xa} relative="1" as="geometry">{pts}{off}</mxGeometry></mxCell>'
        )
        self.edges.append(dict(id=i, src=src, tgt=tgt, points=points or [], label=label, style=st, meta=meta or {}))
        return i

    def xml(self, did):
        body = "".join(self.cells)
        return (
            f'<diagram id="{attr(did)}" name="{attr(self.name)}">'
            f'<mxGraphModel dx="1600" dy="900" grid="1" gridSize="8" guides="1" tooltips="1" connect="1" arrows="1" '
            f'fold="1" page="1" pageScale="1" pageWidth="{self.w}" pageHeight="{self.h}" math="0" shadow="0" background="#FFFFFF">'
            f'<root><mxCell id="0"/><mxCell id="1" parent="0"/>{body}</root></mxGraphModel></diagram>'
        )


def _n(v):
    if isinstance(v, float):
        s = f"{v:.2f}".rstrip("0").rstrip(".")
        return s
    return str(v)


class Doc:
    def __init__(self):
        self.pages = []

    def add(self, page):
        self.pages.append(page)
        return page

    def xml(self):
        out = ['<?xml version="1.0" encoding="UTF-8"?>',
               '<mxfile host="drawio" agent="drawio-skill (PetCare practice generator)" version="26.0.0" type="device" compressed="false">']
        for k, p in enumerate(self.pages):
            out.append(p.xml(f"page{k:02d}"))
        out.append("</mxfile>")
        return "\n".join(out)


# ---------------------------------------------------------------- common styles
TEXT = f"text;html=1;whiteSpace=wrap;strokeColor=none;fillColor=none;fontFamily={FONT};"


def text(pg, value, x, y, w, h, parent="1", size=14, color=None, bold=False, italic=False, align="left",
         valign="middle", id=None, strike=False, extra="", pad=0):
    fs = (1 if bold else 0) | (2 if italic else 0) | (8 if strike else 0)
    st = TEXT + f"fontSize={size};fontColor={color or C['on_surface']};align={align};verticalAlign={valign};"
    if fs:
        st += f"fontStyle={fs};"
    if pad:
        st += f"spacing={pad};"
    st += extra
    return pg.v(value, st, x, y, w, h, parent, id, kind="text")


def box(pg, x, y, w, h, fill="#FFFFFF", stroke="none", parent="1", arc=0, dashed=False, sw=1, value="", size=12,
        color=None, bold=False, align="center", valign="middle", id=None, opacity=None, extra="", kind="shape", wrap=True):
    st = "html=1;"
    if wrap:
        st += "whiteSpace=wrap;"
    if arc:
        st += f"rounded=1;arcSize={arc};"
    else:
        st += "rounded=0;"
    st += f"fillColor={fill};strokeColor={stroke};strokeWidth={sw};fontFamily={FONT};fontSize={size};"
    st += f"fontColor={color or C['on_surface']};align={align};verticalAlign={valign};"
    if bold:
        st += "fontStyle=1;"
    if dashed:
        st += "dashed=1;"
    if opacity is not None:
        st += f"opacity={opacity};"
    st += extra
    return pg.v(value, st, x, y, w, h, parent, id, kind=kind)


def ellipse(pg, x, y, w, h, fill="#FFFFFF", stroke="none", parent="1", sw=1, value="", size=12, color=None, bold=False,
            dashed=False, id=None, opacity=None, extra=""):
    st = f"ellipse;html=1;whiteSpace=wrap;fillColor={fill};strokeColor={stroke};strokeWidth={sw};fontFamily={FONT};fontSize={size};fontColor={color or C['on_surface']};"
    if bold:
        st += "fontStyle=1;"
    if dashed:
        st += "dashed=1;"
    if opacity is not None:
        st += f"opacity={opacity};"
    st += extra
    return pg.v(value, st, x, y, w, h, parent, id)


def line(pg, x1, y1, x2, y2, color="#BEC9C8", sw=1, dashed=False, parent="1", arrow=False, id=None, extra=""):
    """free line as an edge with two terminal points (native line)."""
    i = pg.nid(id)
    st = f"endArrow={'block' if arrow else 'none'};html=1;strokeColor={color};strokeWidth={sw};"
    if arrow:
        st += "endFill=1;"
    if dashed:
        st += "dashed=1;"
    st += extra
    pg.cells.append(
        f'<mxCell id="{attr(i)}" value="" style="{attr(st)}" edge="1" parent="{attr(parent)}">'
        f'<mxGeometry relative="1" as="geometry"><mxPoint x="{_n(x1)}" y="{_n(y1)}" as="sourcePoint"/>'
        f'<mxPoint x="{_n(x2)}" y="{_n(y2)}" as="targetPoint"/></mxGeometry></mxCell>')
    return i


def page_header(pg, num, title, subtitle, total_note="Page {n:02d} of 13", line_y=128):
    text(pg, title, 40, 40, min(1600, pg.w - 80), 48, size=32, bold=True, id="hdr_title")
    text(pg, subtitle, 40, 90, max(1200, pg.w - 80), 22, size=14, color=C["on_surf_var"], id="hdr_sub")
    if line_y is not None:
        line(pg, 40, line_y, pg.w - 40, line_y, color=C["outline_var"], id="hdr_line")
    text(pg, f"PetCare Design \u00b7 Page {num:02d} of 13 \u00b7 v1 \u00b7 practice prototype \u00b7 19 Dec 2026",
         40, pg.h - 40, 900, 20, size=11, color=C["outline"], id="ftr")


# ---------------------------------------------------------------- icon system (stand-ins for Material Symbols Rounded)
IOS = {
    "home": "home", "notifications": "bell", "person": "user", "settings": "settings", "photo_camera": "camera",
    "add_a_photo": "camera", "schedule": "clock", "calendar_today": "calendar2", "mail": "mail", "lock": "locked",
    "visibility": "eye", "share": "share", "search": "looking_glass", "edit": "pen", "info": "info",
    "restaurant": "cup", "notifications_active": "bell", "delete": "trashcan", "restart_alt": "reload", "sms": "chat", "event": "calendar2",
    "alarm": "alarm_clock", "favorite": "heart", "directions_walk": "location", "sports_baseball": "basketball",
    "school": "book", "clean_hands": "umbrella", "notes": "note", "flag": "flag", "star": "star",
}
GLYPH = {
    "arrow_back": "\u2190", "close": "\u2715", "more_vert": "\u22ee", "add": "+", "check": "\u2713",
    "chevron_right": "\u203a", "arrow_drop_down": "\u25be", "warning": "\u26a0", "swipe": "\u21c6",
    "check_circle": "\u2714", "task_alt": "\u2714", "pending_actions": "\u2026", "content_cut": "\u2702",
    "call": "\u260e", "sort": "\u21c5", "medication": "\u271a", "medical_services": "\u271a", "vaccines": "\u271a",
    "stethoscope": "\u2695", "checklist": "\u2611", "visibility_off": "\u2298", "send": "\u27a4",
    "content_copy": "\u29c9", "logout": "\u21aa", "done_all": "\u2713\u2713", "auto_awesome": "\u2726",
    "contacts": "\u260e", "add_task": "+\u2713", "undo": "\u21b6", "vibration": "\u2307", "cake": "\u2736",
    "error": "!", "notifications_off": "\u2298", "notifications_active": "\u266a", "monitor_heart": "\u2665",
    "more_horiz": "\u22ef", "share_alt": "\u21e5", "description": "\u2261", "event_repeat": "\u21bb",
    "shower": "\u2602", "brush": "\u270e", "directions_walk": "\u2192", "image": "\u25a3", "add_photo_alternate": "\u25a3",
    "photo_camera": "\u25ce", "move": "\u21c4", "pets": "\u2740",
}


def icon(pg, name, x, y, size=24, color=None, parent="1", id=None, label=None):
    """Draw an icon. Uses draw.io's native iOS7 icon shapes when one exists, otherwise a Unicode glyph text cell.
    Low-fi uses icon_lf()."""
    color = color or C["on_surf_var"]
    if name == "pets":
        return paw(pg, x, y, size, color, parent, id)
    if name in IOS:
        st = (f"html=1;verticalLabelPosition=bottom;verticalAlign=top;align=center;strokeWidth=2;shadow=0;dashed=0;"
              f"strokeColor={color};fillColor=none;shape=mxgraph.ios7.icons.{IOS[name]};")
        w, h = size, size
        return pg.v("", st, x + (size - w) / 2, y, w, h, parent, id, kind="icon")
    g = GLYPH.get(name, name[:1])
    fs = int(size * (0.85 if len(g) == 1 else 0.6))
    return text(pg, g, x, y, size, size, parent, size=max(fs, 12), color=color, align="center", id=id, bold=False,
                extra="spacing=0;")


def icon_lf(pg, name, x, y, size=24, parent="1", id=None):
    """Low-fidelity icon: outlined square with the icon name in tiny text."""
    st = (f"rounded=0;html=1;whiteSpace=wrap;fillColor=none;strokeColor={C['lf_border']};strokeWidth=1;"
          f"fontFamily={FONT};fontSize=7;fontColor={C['lf_text']};spacing=0;align=center;verticalAlign=middle;overflow=hidden;")
    return pg.v(name.replace("_", "\n") if len(name) > 6 else name, st, x, y, size, size, parent, id, kind="icon")


def paw(pg, x, y, size, color, parent="1", id=None):
    """Paw print from 5 native ellipses, grouped."""
    gid = pg.v("", "group;pointerEvents=0;", x, y, size, size, parent, id, kind="icon")
    s = size
    pad_w, pad_h = s * 0.50, s * 0.40
    ellipse(pg, s * 0.25, s * 0.52, pad_w, pad_h, fill=color, parent=gid)
    tw = s * 0.20
    for tx, ty in ((0.04, 0.34), (0.26, 0.08), (0.54, 0.08), (0.76, 0.34)):
        ellipse(pg, s * tx, s * ty, tw, tw * 1.2, fill=color, parent=gid)
    return gid


def fmt_bytes(n):
    return f"{n/1024:.0f} KB"

