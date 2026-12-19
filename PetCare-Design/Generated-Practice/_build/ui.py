"""UI kit for the wireframe pages (10 low-fi, 11 hi-fi, 12 tablet, 13 gestures).
Every function draws native, editable shapes into a frame (container) using frame-relative coordinates.
`f.T` is the theme: LF (low-fidelity greys) or HF (Material Design 3 palette)."""
from lib import *

LF = dict(
    name="lf", frame="#FFFFFF", frame_stroke="#9E9E9E", bar="#F0F0F0", text="#424242", text2="#616161", divider="#E0E0E0",
    field_fill="#FFFFFF", field_stroke="#9E9E9E", field_err="#BA1A1A", btn="#9E9E9E", btn_text="#FFFFFF", out_stroke="#9E9E9E",
    out_text="#616161", tonal="#FFFFFF", tonal_text="#616161", tonal_stroke="#9E9E9E", link="#616161", danger="#BA1A1A",
    chip_sel="#E0E0E0", chip_sel_text="#424242", chip_stroke="#9E9E9E", chip_text="#616161", card="#F0F0F0", card_pet="#F0F0F0",
    card_progress="#F0F0F0", box="#E0E0E0", nav="#F0F0F0", nav_pill="#9E9E9E", nav_icon="#424242", fab="#9E9E9E", fab_text="#FFFFFF",
    snack="#616161", snack_text="#FFFFFF", snack_action="#E0E0E0", warn="#F0F0F0", warn_text="#616161", errbox="#F0F0F0",
    sheet="#FFFFFF", scrim="#9E9E9E", scrim_op=40, ok="#E0E0E0", track="#E0E0E0", ind="#616161", switch_on="#616161",
    switch_off="#E0E0E0", done_row="#FFFFFF", icon="#616161", img="#E0E0E0", status="#E0E0E0", pill="#9E9E9E", dot="#616161")
HF = dict(
    name="hf", frame="#F8FAF9", frame_stroke="#BEC9C8", bar="#F8FAF9", text="#191C1C", text2="#3F4948", divider="#BEC9C8",
    field_fill="#FFFFFF", field_stroke="#6F7979", field_err="#BA1A1A", btn="#00696B", btn_text="#FFFFFF", out_stroke="#6F7979",
    out_text="#00696B", tonal="#F6EBD9", tonal_text="#2B2116", tonal_stroke="none", link="#00696B", danger="#BA1A1A",
    chip_sel="#F6EBD9", chip_sel_text="#2B2116", chip_stroke="#6F7979", chip_text="#3F4948", card="#F1F4F3", card_pet="#F6EBD9",
    card_progress="#B2EFEC", box="#E5E9E8", nav="#EBEFEE", nav_pill="#B2EFEC", nav_icon="#002020", fab="#B2EFEC", fab_text="#002020",
    snack="#2D3131", snack_text="#EFF1F0", snack_action="#80D4D6", warn="#FFDBC8", warn_text="#9A4600", errbox="#FFDAD6",
    sheet="#F1F4F3", scrim="#000000", scrim_op=32, ok="#C8E6C9", track="#E5E9E8", ind="#00696B", switch_on="#00696B",
    switch_off="#E5E9E8", done_row="#C8E6C9", icon="#3F4948", img="#B2EFEC", status="#F8FAF9", pill="#191C1C", dot="#00696B")


class Fr:
    """A frame (container) on a page; all drawing methods use frame-relative coordinates."""
    def __init__(self, pg, fid, w, h, T, ax=0, ay=0):
        self.pg, self.id, self.w, self.h, self.T, self.ax, self.ay = pg, fid, w, h, T, ax, ay
        self.callouts = []

    @property
    def lf(self): return self.T["name"] == "lf"

    def v(self, value, st, x, y, w, h, kind="shape", id=None):
        return self.pg.v(value, st, x, y, w, h, parent=self.id, id=id, kind=kind)


def _st(fill="none", stroke="none", arc=0, sw=1, dashed=False, op=None, size=12, color="#191C1C", bold=False, align="center",
        valign="middle", extra="", ital=False, strike=False, under=False):
    s = "html=1;whiteSpace=wrap;"
    s += f"rounded=1;arcSize={arc};" if arc else "rounded=0;"
    s += f"fillColor={fill};strokeColor={stroke};strokeWidth={sw};fontFamily={FONT};fontSize={size};fontColor={color};align={align};verticalAlign={valign};"
    fs = (1 if bold else 0) | (2 if ital else 0) | (4 if under else 0) | (8 if strike else 0)
    if fs: s += f"fontStyle={fs};"
    if dashed: s += "dashed=1;"
    if op is not None: s += f"opacity={op};"
    return s + extra


def rect(f, x, y, w, h, fill="none", stroke="none", arc=0, sw=1, dashed=False, op=None, value="", size=12, color=None, bold=False,
         align="center", valign="middle", extra="", ital=False, strike=False, under=False, kind="shape"):
    return f.v(value, _st(fill, stroke, arc, sw, dashed, op, size, color or f.T["text"], bold, align, valign, extra, ital, strike, under),
               x, y, w, h, kind)


def arc_pct(h, r):
    """arcSize (percent of the shorter side) giving a corner radius of r px"""
    return max(1, min(50, round(100 * r / h))) if h else 0


def txt(f, s, x, y, w, h, size=14, color=None, bold=False, align="left", valign="middle", ital=False, strike=False, under=False, extra=""):
    st = (TEXT + f"fontSize={size};fontColor={color or f.T['text']};align={align};verticalAlign={valign};")
    fs = (1 if bold else 0) | (2 if ital else 0) | (4 if under else 0) | (8 if strike else 0)
    if fs: st += f"fontStyle={fs};"
    return f.v(s, st + "spacing=0;" + extra, x, y, w, h, "text")


def ic(f, name, x, y, size=24, color=None):
    if f.lf:
        lab = "\n".join(w_[:5] for w_ in name.split("_")[:2])
        return icon_lf(f.pg, lab, x, y, size, parent=f.id)
    return icon(f.pg, name, x, y, size, color or f.T["icon"], parent=f.id)


# ------------------------------------------------------------------ chrome
def status_bar(f, w=None, y=0):
    w = w or f.w
    rect(f, 0, y, w, 24, f.T["status"], value="", kind="chrome")
    txt(f, "9:41", 16, y, 60, 24, size=10, color=f.T["text"])
    txt(f, "\u25b2 \u25a0", w - 64, y, 48, 24, size=10, color=f.T["text"], align="right")


def gesture_bar(f, y=None, w=None):
    y = (f.h - 24) if y is None else y
    w = w or f.w
    rect(f, 0, y, w, 24, f.T["status"], kind="chrome")
    rect(f, (w - 108) / 2, y + 10, 108, 4, f.T["pill"], arc=50, kind="chrome")


def app_bar(f, title="", sub="", lead="back", actions=(), y=24, w=None, text_action=None):
    w = w or f.w
    T = f.T
    rect(f, 0, y, w, 64, T["bar"], kind="chrome", extra="")
    if lead:
        ic(f, {"back": "arrow_back", "close": "close"}.get(lead, lead), 16, y + 20, 24, T["icon"])
    tx = 72 if lead else 16
    if title:
        if sub:
            txt(f, title, tx, y + 8, 190, 28, size=22 if not f.lf else 18, bold=f.lf)
            txt(f, sub, tx, y + 36, 190, 18, size=12, color=T["text2"])
        else:
            txt(f, title, tx, y + 14, 200 if not text_action else 150, 36, size=22 if not f.lf else 18, bold=f.lf)
    for name, ax in actions:
        ic(f, name, ax, y + 20, 24, T["icon"])
    if text_action:
        txt(f, text_action, w - 76, y + 12, 60, 40, size=14, bold=True, color=T["link"], align="center")


def medium_bar(f, title, y=24, avatar=True):
    T = f.T
    rect(f, 0, y, f.w, 112, T["bar"], kind="chrome")
    if avatar:
        rect(f, 304, y + 12, 40, 40, T["box"] if f.lf else T["img"], arc=50, stroke=T["frame_stroke"], kind="chrome")
        txt(f, "A", 304, y + 12, 40, 40, size=16, bold=True, align="center", color=T["text2"])
    txt(f, title, 16, y + 64, 300, 36, size=24 if not f.lf else 20, bold=f.lf)


NAV = [("Home", "home"), ("Pets", "pets"), ("Care", "checklist"), ("Alerts", "notifications"), ("Profile", "person")]


def bottom_nav(f, y, active, badge=True, w=None):
    T = f.T
    w = w or f.w
    rect(f, 0, y, w, 80, T["nav"], kind="chrome")
    for k, (lab, icn) in enumerate(NAV):
        cx = k * 72
        on = lab.lower() == active.lower()
        if on:
            rect(f, cx + 4, y + 8, 64, 32, T["nav_pill"], arc=50, kind="chrome")
        ic(f, icn, cx + 24, y + 12, 24, T["nav_icon"] if on else T["icon"])
        txt(f, lab, cx, y + 44, 72, 18, size=12, bold=on, align="center", color=T["nav_icon"] if on else T["text2"])
        if lab == "Alerts" and badge and not f.lf:
            rect(f, cx + 38, y + 6, 16, 16, T["danger"], arc=50, value="2", size=10, color="#FFFFFF", bold=True, kind="chrome")


def fab(f, x, y, label=None, w=None, icon_name="+"):
    T = f.T
    ww = w or (56 if not label else 144)
    return rect(f, x, y, ww, 56, T["fab"], arc=29 if not label else 29, value=("+  " + label) if label else "+", size=24 if not label else 14,
                color=T["fab_text"], bold=bool(label), kind="chrome")


def snackbar(f, x, y, w, text_, action=None):
    T = f.T
    rect(f, x, y, w, 48, T["snack"], arc=8, kind="shape")
    txt(f, text_, x + 16, y, w - (88 if action else 32), 48, size=14, color=T["snack_text"])
    if action:
        txt(f, action, x + w - 72, y, 56, 48, size=14, bold=True, color=T["snack_action"], align="right")


# ------------------------------------------------------------------ basic controls
def button(f, kind, label, x, y, w, h=56, icon_name=None, danger=False):
    T = f.T
    if kind == "filled":
        return rect(f, x, y, w, h, T["btn"], arc=50, value=label, size=14, color=T["btn_text"], bold=True)
    if kind == "outlined":
        return rect(f, x, y, w, h, "none", T["out_stroke"], arc=50, value=label, size=14, color=T["out_text"], bold=True)
    if kind == "tonal":
        return rect(f, x, y, w, h, T["tonal"], T["tonal_stroke"], arc=50, value=label, size=14, color=T["tonal_text"], bold=True)
    return txt(f, label, x, y, w, h, size=14, bold=True, color=T["danger"] if danger else T["link"], align="center", under=f.lf)


def field(f, x, y, w, h, label, value=None, left=None, right=None, state="normal", multi=False, msg=None, helper=None):
    T = f.T
    stroke = T["field_err"] if state == "error" else (T["link"] if state == "focus" else T["field_stroke"])
    sw = 2 if state in ("error", "focus") and not f.lf else 1
    if state == "error" and f.lf:
        sw = 2
    rect(f, x, y, w, h, T["field_fill"], stroke, arc=arc_pct(h, 4) if not multi else 4, sw=sw)
    pad = 48 if left else 16
    rpad = 48 if right else 12
    avail = w - pad - rpad
    base = 14 if f.lf else 16
    fs = base if len(label) * base * 0.5 <= avail else (14 if len(label) * 7 <= avail else 12)
    if multi:
        txt(f, label, x + pad, y + 8, w - pad - rpad, 20, size=fs, color=T["text2"])
        if value:
            txt(f, value, x + pad, y + 30, w - pad - rpad, max(20, h - 40), size=14, valign="top")
    elif value is not None and not f.lf:
        # floating label (12 pt) sitting on the top border + value
        lw = min(w - 32, 6.6 * len(label) + 10)
        rect(f, x + 10, y - 2, lw, 4, T["frame_fill_hint"] if False else "#FFFFFF")
        txt(f, label, x + 12, y - 9, lw - 4, 16, size=12, color=T["field_err"] if state == "error" else T["link"])
        txt(f, value, x + pad, y, w - pad - rpad, h, size=16)
    else:
        txt(f, label if value is None else value, x + pad, y, w - pad - rpad, h, size=fs, color=T["text2"])
    if left:
        ic(f, left, x + 12, y + (h - 24) / 2 if not multi else y + 12, 24, T["text2"])
    if right == "arrow_drop_down":
        txt(f, "\u25be", x + w - 36, y, 24, h, size=16, color=T["text2"], align="center")
    elif right:
        ic(f, right, x + w - 36, y + (h - 24) / 2, 24, T["text2"])
    if msg:
        txt(f, msg, x + 16, y + h + 2, w - 24, 16, size=12, color=T["field_err"])
    if helper:
        txt(f, helper, x + 16, y + h + 2, w - 24, 16, size=12, color=T["text2"])


def checkbox(f, x, y, on=False, size=18):
    T = f.T
    if on:
        rect(f, x, y, size, size, T["ind"] if not f.lf else T["text2"], arc=12, value="\u2713", size=12, color="#FFFFFF", bold=True)
    else:
        rect(f, x, y, size, size, "none", T["text2"], arc=12, sw=2)


def switch(f, x, y, on=True):
    T = f.T
    if on:
        rect(f, x, y, 52, 32, T["switch_on"], arc=50)
        rect(f, x + 24, y + 4, 24, 24, "#FFFFFF", arc=50)
    else:
        rect(f, x, y, 52, 32, T["switch_off"], T["text2"] if not f.lf else T["frame_stroke"], arc=50, sw=2)
        rect(f, x + 8, y + 8, 16, 16, T["text2"] if not f.lf else T["frame_stroke"], arc=50)


def chip(f, x, y, w, label, sel=False, h=32, check=True, tone=None, avatar=None, size=None):
    T = f.T
    if tone == "warn":
        return rect(f, x, y, w, h, T["warn"], arc=arc_pct(h, 16), value=label, size=12, color=T["warn_text"], bold=True)
    if tone == "err":
        return rect(f, x, y, w, h, T["errbox"], arc=arc_pct(h, 16), value=label, size=12, color=T["danger"], bold=True)
    fs = size or (14 if not f.lf else 12)
    if fs == 14 and len(label) * 7.2 > w - 12:
        fs = 12
    if sel:
        return rect(f, x, y, w, h, T["chip_sel"], T["chip_stroke"] if f.lf else "none", arc=arc_pct(h, 16), value=("\u2713 " + label) if check else label,
                    size=fs, color=T["chip_sel_text"], bold=f.lf)
    return rect(f, x, y, w, h, "none", T["chip_stroke"], arc=arc_pct(h, 16), value=label, size=fs, color=T["chip_text"])


def chip_w(label, sel=False):
    return int(6.6 * len(label) + (40 if sel else 28))


def chips_row(f, x, y, labels, sel=(0,), h=32, gap=8, maxx=None, fixed=None, check=True):
    """chips left to right; a chip that crosses the right edge is cut at the frame edge (scrolling row)"""
    maxx = f.w if maxx is None else maxx
    cx = x
    for k, lab in enumerate(labels):
        w = fixed or chip_w(lab, k in sel)
        if cx >= maxx - 12:
            break
        ww = min(w, maxx - cx)
        chip(f, cx, y, ww, lab if ww == w else ("" if ww < 48 else lab[: max(1, int((ww - 20) / 7))] + "\u2026"), k in sel, h, check)
        cx += w + gap


def segmented(f, x, y, w, h, opts, sel=0):
    T = f.T
    n = len(opts)
    cw = w / n
    rect(f, x, y, w, h, "none", T["out_stroke"], arc=50)
    longest = max(len(o) for o in opts) + 2
    fs = 13 if longest * 7 <= cw - 8 else 12 if longest * 6.4 <= cw - 8 else 11
    for k, o in enumerate(opts):
        if k == sel:
            rect(f, x + k * cw + 1, y + 1, cw - 2, h - 2, T["chip_sel"], arc=arc_pct(h, h / 2), value="\u2713 " + o, size=fs, color=T["chip_sel_text"], bold=f.lf)
        else:
            txt(f, o, x + k * cw, y, cw, h, size=fs, color=T["text2"], align="center")
        if k:
            rect(f, x + k * cw, y + 6, 1, h - 12, T["divider"] if not f.lf else T["frame_stroke"], kind="shape")


def avatar(f, x, y, d=40, letter=None, tone=None):
    T = f.T
    rect(f, x, y, d, d, tone or (T["box"] if f.lf else T["img"]), T["frame_stroke"] if f.lf else "none", arc=50)
    if letter:
        txt(f, letter, x, y, d, d, size=max(12, int(d * 0.4)), bold=True, align="center", color=T["text2"])
    else:
        if f.lf:
            txt(f, "\u2740", x, y, d, d, size=max(12, int(d * 0.45)), align="center", color=T["text2"])
        else:
            paw(f.pg, x + d * 0.25, y + d * 0.25, d * 0.5, T["ind"], parent=f.id)


def bar(f, x, y, w, pct, h=4):
    T = f.T
    rect(f, x, y, w, h, T["track"], arc=50)
    if pct > 0:
        rect(f, x, y, max(4, round(w * pct / 100)), h, T["ind"], arc=50)


def ring(f, x, y, d, pct, label, size=16):
    T = f.T
    sw = 8 if d >= 72 else 6
    f.v("", f"ellipse;html=1;fillColor=none;strokeColor={T['track']};strokeWidth={sw};", x, y, d, d, "shape")
    if pct >= 100:
        f.v("", f"ellipse;html=1;fillColor=none;strokeColor={T['ind']};strokeWidth={sw};", x, y, d, d, "shape")
    elif pct > 0:
        a0 = 0.0
        a1 = pct / 100
        f.v("", f"shape=mxgraph.basic.arc;html=1;fillColor=none;strokeColor={T['ind']};strokeWidth={sw};startAngle={a0};endAngle={a1};", x, y, d, d, "shape")
    txt(f, label, x, y, d, d, size=size, bold=True, align="center")


def placeholder(f, x, y, w, h, label="", arc=0, tone=None):
    T = f.T
    rect(f, x, y, w, h, tone or (T["box"] if f.lf else T["img"]), T["frame_stroke"], arc=arc)
    f.pg.cells.append(
        f'<mxCell id="{f.pg.nid()}" value="" style="endArrow=none;html=1;strokeColor={T["frame_stroke"]};strokeWidth=1;" edge="1" parent="{f.id}">'
        f'<mxGeometry relative="1" as="geometry"><mxPoint x="{x}" y="{y}" as="sourcePoint"/><mxPoint x="{x + w}" y="{y + h}" as="targetPoint"/></mxGeometry></mxCell>')
    f.pg.cells.append(
        f'<mxCell id="{f.pg.nid()}" value="" style="endArrow=none;html=1;strokeColor={T["frame_stroke"]};strokeWidth=1;" edge="1" parent="{f.id}">'
        f'<mxGeometry relative="1" as="geometry"><mxPoint x="{x + w}" y="{y}" as="sourcePoint"/><mxPoint x="{x}" y="{y + h}" as="targetPoint"/></mxGeometry></mxCell>')
    if label:
        txt(f, label, x, y + h / 2 - 10, w, 20, size=12, color=T["text2"], align="center", extra="labelBackgroundColor=none;")


def divider(f, x, y, w):
    rect(f, x, y, w, 1, f.T["divider"])


# ------------------------------------------------------------------ rows & cards
def row_task(f, x, y, w, title, sub, done=False, h=72, icon_name="directions_walk", menu=True, selected=False):
    T = f.T
    if selected:
        rect(f, x, y, w, h, T["card_pet"] if not f.lf else "#E0E0E0")
        rect(f, x, y, 4, h, T["ind"])
    elif done and not f.lf:
        rect(f, x, y, w, h, T["done_row"], op=60)
    else:
        rect(f, x, y, w, h, "#FFFFFF")
    divider(f, x, y + h - 1, w)
    o = (h - 72) / 2
    checkbox(f, x + 16, y + (h - 18) / 2, done)
    txt(f, title, x + 56, y + 10 + o, w - 140, 26, size=16, strike=done, color=T["text2"] if done else T["text"])
    txt(f, sub, x + 56, y + 38 + o, w - 140, 22, size=14, color=T["text2"])
    ic(f, icon_name, x + w - 88, y + (h - 24) / 2, 24, T["icon"])
    txt(f, "\u22ee", x + w - 48, y + (h - 24) / 2, 32, 24, size=20, color=T["icon"], align="center")


def row_pet(f, x, y, w, name, sub, badge=None, h=72, selected=False):
    T = f.T
    rect(f, x, y, w, h, T["card_pet"] if (selected and not f.lf) else ("#E0E0E0" if selected else "#FFFFFF"))
    if selected:
        rect(f, x, y, 4, h, T["ind"])
    divider(f, x, y + h - 1, w)
    avatar(f, x + 16, y + 16, 40)
    txt(f, name, x + 72, y + 10, w - 190, 26, size=16)
    txt(f, sub, x + 72, y + 36, w - 150, 24, size=14, color=T["text2"])
    if badge:
        rect(f, x + w - 112, y + 26, 72, 20, T["warn"] if not f.lf else T["box"], arc=50, value=badge, size=12, color=T["warn_text"] if not f.lf else T["text2"])
    txt(f, "\u203a", x + w - 32, y + 20, 24, 32, size=22, color=T["icon"], align="center")


def row_reminder(f, x, y, w, title, sub, unread=False, icon_name="medication", h=72):
    T = f.T
    rect(f, x, y, w, h, "#FFFFFF")
    divider(f, x, y + h - 1, w)
    o = (h - 72) / 2
    rect(f, x + 16, y + 16 + o, 40, 40, T["warn"] if not f.lf else T["box"], arc=50)
    ic(f, icon_name, x + 24, y + 24 + o, 24, T["warn_text"] if not f.lf else T["icon"])
    txt(f, title, x + 72, y + 10 + o, w - 130, 26, size=16, bold=unread or not f.lf)
    txt(f, sub, x + 72, y + 38 + o, w - 130, 22, size=14, color=T["text2"])
    if unread:
        rect(f, x + w - 24, y + 32 + o, 8, 8, T["dot"], arc=50)


def row_text(f, x, y, w, h, title, sub=None, icon_name=None, chevron=False, color=None, divider_=True, left_pad=16):
    T = f.T
    rect(f, x, y, w, h, "#FFFFFF")
    if divider_:
        divider(f, x, y + h - 1, w)
    px = x + left_pad
    if icon_name:
        ic(f, icon_name, px, y + (h - 24) / 2, 24, color or T["icon"])
        px += 40
    if sub:
        txt(f, title, px, y + 8, w - (px - x) - 40, 24, size=16, color=color)
        txt(f, sub, px, y + 32, w - (px - x) - 40, 22, size=14, color=T["text2"])
    else:
        txt(f, title, px, y, w - (px - x) - 40, h, size=16, color=color)
    if chevron:
        txt(f, "\u203a", x + w - 36, y, 24, h, size=22, color=T["icon"], align="center")


def card(f, x, y, w, h, tone="card", arc=12, stroke=None, dashed=False):
    return rect(f, x, y, w, h, f.T[tone], stroke or "none", arc=arc_pct(min(w, h), arc), dashed=dashed)


def banner(f, x, y, w, h, text_, tone="warn", icon_name="warning", action=None):
    T = f.T
    col = T["danger"] if tone == "err" else (T["text2"] if tone == "info" else T["warn_text"])
    card(f, x, y, w, h, "errbox" if tone == "err" else ("card" if tone == "info" else "warn"), 12, stroke=T["frame_stroke"] if f.lf else None)
    ic(f, icon_name, x + 12, y + (h - 24) / 2, 24, col)
    txt(f, text_, x + 48, y + 4, w - 64 - (64 if action else 0), h - 8, size=13 if h > 40 else 14, color=col if not f.lf else T["text2"])
    if action:
        txt(f, action, x + w - 80, y, 68, h, size=14, bold=True, color=T["link"], align="right")


def callout(f, n, x, y):
    """numbered tap marker (20 px circle) kept inside the frame"""
    x = max(2, min(f.w - 22, x))
    y = max(26, min(f.h - 46, y))
    rect(f, x, y, 20, 20, "#616161", arc=50, value=str(n), size=10, color="#FFFFFF", bold=True, kind="callout")

