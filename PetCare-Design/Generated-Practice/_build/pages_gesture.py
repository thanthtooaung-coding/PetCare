"""Page 13 - Gesture Interaction States (G01-G12) on the S17 Care Checklist. Source: walkthrough-13."""
from lib import *
from ui import *
import wf
from flowengine import note as note_box

P, D, W = "#00696B", "#BA1A1A", "#FFFFFF"
G = "#191C1C"
ROWS = {"R1": ("Morning walk", "07:00 \u00b7 Exercise \u00b7 Bella", "directions_walk"),
        "R2": ("Breakfast \u2014 200 g kibble", "08:00 \u00b7 Feeding \u00b7 Bella", "restaurant"),
        "R3": ("Brush teeth", "09:00 \u00b7 Hygiene \u00b7 Max", "brush"),
        "R4": ("Give Apoquel", "09:00 \u00b7 Medication \u00b7 Bella", "medication"),
        "R5": ("Evening walk", "18:00 \u00b7 Exercise \u00b7 Bella", "directions_walk")}
FRAME_X = [80, 520, 960, 1400, 1840]
ROW_COL = {1: "#E5E9E8", 2: "#B2EFEC", 3: "#FFDAD6", 4: "#FFDBC8"}


def clip(s, px, per=7.8):
    n = max(1, int(px / per))
    return s if len(s) <= n else s[: max(1, n - 1)] + "\u2026"


def trow(f, rid, y, done, x=0, w=360, slide=None, cut=None):
    """one task row; `slide` right/left draws the row shortened so nothing sticks out of the frame"""
    T = f.T
    t, s, i_ = ROWS[rid]
    if done:
        rect(f, x, y, w, 72, "#C8E6C9", op=60)
    else:
        rect(f, x, y, w, 72, "#FFFFFF")
    divider(f, x, y + 71, w)
    if slide == "left":
        txt(f, cut or "\u2026", x + 12, y + 10, max(20, w - 112), 26, size=16, strike=done, color=T["text2"] if done else None)
        ic(f, i_, x + w - 88, y + 24, 24, T["icon"])
        txt(f, "\u22ee", x + w - 48, y + 24, 32, 24, size=20, color=T["icon"], align="center")
        return
    checkbox(f, x + 16, y + 27, done)
    full = slide is None
    tw = (w - 140) if full else (360 - (x + 56) - 4)
    txt(f, clip(t, tw, 9.0) if not full else t, x + 56, y + 10, tw, 26, size=16, strike=done, color=T["text2"] if done else None)
    txt(f, clip(s, tw, 7.6) if not full else s, x + 56, y + 38, tw, 22, size=14, color=T["text2"])
    if full:
        ic(f, i_, x + w - 88, y + 24, 24, T["icon"])
        txt(f, "\u22ee", x + w - 48, y + 24, 32, 24, size=20, color=T["icon"], align="center")


def swipe_bg(f, kind, y, big=False):
    if kind == "complete":
        rect(f, 0, y, 360, 72, "#B2EFEC")
        txt(f, "\u2714", 20 if big else 24, y + (20 if big else 24), 32 if big else 24, 32 if big else 24, size=26 if big else 20,
            color=P if big else "#3F4948", align="center")
        txt(f, "Complete", 56, y + 24, 100, 24, size=14, bold=big, color=P)
        if big:
            pass
    else:
        rect(f, 0, y, 360, 72, "#FFDAD6")
        ic(f, "delete", 308 if big else 312, y + (20 if big else 24), 32 if big else 24, D if big else "#3F4948")
        txt(f, "Delete", 236, y + 24, 64, 24, size=14, bold=big, color=D, align="right")


def finger(f, x, y):
    f.v("", "ellipse;html=1;fillColor=#9E9E9E;opacity=60;strokeColor=#FFFFFF;strokeWidth=2;", x, y, 32, 32)


def arrow(pg, f, x1, y1, x2, y2, id_, color=G, dashed=False):
    line(pg, x1, y1, x2, y2, color=color, sw=2, parent=f.id, arrow=True, dashed=dashed, id=id_)


def threshold(pg, f, gid, y0, y1, label_y):
    line(pg, 180, y0, 180, y1, color=G, sw=1.5, dashed=True, parent=f.id, id=f"thr_{gid}")
    txt(f, "50% threshold", 184, label_y, 90, 14, size=10)


def s17(pg, gid, x, y, label, layout="T", rows=None, prog=(3, 5, 60), chips=("All (5)", "Pending (2)", "Completed (3)"), snack=None,
        action=None, shift=0, evening=True, hint=False, pre=None):
    pg.swimlane("", "container=1;collapsible=0;rounded=0;whiteSpace=wrap;html=1;fillColor=#F8FAF9;strokeColor=#BEC9C8;strokeWidth=1;", x, y, 360, 800, id=gid)
    text(pg, label, x, y - 32, 440, 24, size=16, bold=True, id=f"lab_{gid}")
    f = Fr(pg, gid, 360, 800, HF, x, y)
    status_bar(f)
    gesture_bar(f)
    app_bar(f, "Care", "", None, [("share", 272), ("more_vert", 320)])
    chips_row(f, 16, 96, ["All pets", "Bella", "Max", "Luna"], sel=(0,), maxx=360)
    segmented(f, 16, 140, 328, 40, ["Today", "This week"], 0)
    done_n, total, pct = prog
    txt(f, "Sat, 19 Dec", 16, 192, 160, 28, size=16, bold=True)
    txt(f, f"{done_n} of {total} done \u00b7 {pct}%", 176, 192, 168, 28, size=14, color="#3F4948", align="right")
    bar(f, 16, 244, 328, pct, 4)
    chips_row(f, 16, 264, list(chips), sel=(0,), maxx=344, h=32)
    if pre:
        pre(f)
    if not hint:
        if layout == "T":
            txt(f, "Morning", 16, 304, 328, 32, size=14, color="#3F4948")
    else:
        txt(f, "Morning", 16, 408, 328, 32, size=14, color="#3F4948")
    for spec in (rows or []):
        spec(f)
    if layout == "T" and evening and not hint:
        txt(f, "Evening", 16, 624, 160, 32, size=14, color="#3F4948")
    bottom_nav(f, 696, "Care")
    fab(f, 184, 624, "New routine", 160)
    if snack:
        snackbar(f, 16, 568, 328, snack, action)
    return f


def rows_T(done, shift=0, special=None):
    """layout T rows R1-R4; `special` = {rid: callable(f, y)} to override the drawing of one row"""
    def draw(f):
        for k, rid in enumerate(["R1", "R2", "R3", "R4"]):
            yy = 336 + k * 72 + shift
            if special and rid in special:
                special[rid](f, yy)
            else:
                trow(f, rid, yy, rid in done)
    return draw


def rows_S(done, special=None):
    def draw(f):
        txt(f, "Evening", 16, 448, 328, 32, size=14, color="#3F4948")
        for rid, yy in (("R3", 304), ("R4", 376), ("R5", 480)):
            if special and rid in special:
                special[rid](f, yy)
            else:
                trow(f, rid, yy, rid in done)
    return draw


def flow_arrow(pg, x, y, label, color, gid):
    pg.v("", f"shape=singleArrow;html=1;arrowWidth=0.5;arrowSize=0.4;fillColor={color};strokeColor=#6F7979;strokeWidth=1;", x + 368, y + 384, 64, 32, id=f"flow_{gid}")
    text(pg, label, x + 360, y + 352, 80, 24, size=11, color="#3F4948", align="center", id=f"arrlab_{gid}")


def under(pg, x, y, s, gid, h=18, color="#3F4948", w=420, dy=806):
    text(pg, s, x, y + dy, w, h, size=11, color=color, valign="top", id=f"under_{gid}")


def mini_dialog(f, x, y, scale=1.0, d07=False):
    pass


def d06(f, y0=0):
    rect(f, 0, 0, 360, 800, "#000000", op=32, kind="chrome")
    rect(f, 24, 280, 312, 232, "#E5E9E8", arc=arc_pct(232, 28))
    ic(f, "delete", 168, 304, 24, D)
    txt(f, "Delete task?", 48, 336, 264, 32, size=24, align="center")
    txt(f, "'Evening walk' will be removed from Bella's routine. Past history is kept.", 48, 376, 264, 64, size=14, color="#3F4948", align="center", valign="top")
    txt(f, "Cancel", 160, 464, 72, 40, size=14, bold=True, color=P, align="center")
    txt(f, "Delete", 240, 464, 72, 40, size=14, bold=True, color=D, align="center")


def d07(f):
    rect(f, 0, 0, 360, 800, "#000000", op=32, kind="chrome")
    rect(f, 24, 280, 312, 232, "#E5E9E8", arc=arc_pct(232, 28))
    rect(f, 160, 296, 40, 40, "#FFDBC8", arc=50)
    ic(f, "restart_alt", 168, 304, 24, "#9A4600")
    txt(f, "Reset today's checklist?", 48, 344, 264, 32, size=20, align="center")
    txt(f, "3 completed tasks will be marked as pending. Your tasks and history won't be deleted.", 48, 384, 264, 64, size=14, color="#3F4948", align="center", valign="top")
    txt(f, "Cancel", 168, 464, 72, 40, size=14, bold=True, color=P, align="center")
    txt(f, "Reset", 248, 464, 64, 40, size=14, bold=True, color=D, align="center")


def curve(pg, x1, y1, x2, y2, cx, cy, color, id_):
    pg.cells.append(
        f'<mxCell id="{id_}" value="" style="curved=1;endArrow=none;html=1;strokeColor={color};strokeWidth=2;" edge="1" parent="1">'
        f'<mxGeometry relative="1" as="geometry"><mxPoint x="{x1}" y="{y1}" as="sourcePoint"/><mxPoint x="{x2}" y="{y2}" as="targetPoint"/>'
        f'<Array as="points"><mxPoint x="{cx}" y="{cy}"/></Array></mxGeometry></mxCell>')
    pg.ids.add(id_)


def page13():
    pg = Page("13 - Gesture Interaction States", 2400, 4000)
    page_header(pg, 13, "13 \u2014 Gesture Interaction States (S17 Care Checklist \u00b7 Today view)",
                "Swipe right = complete \u00b7 Swipe left = delete \u00b7 Shake = reset today \u00b7 Source: 03-Wireframes/gesture-interaction-states.md",
                line_y=None)
    strips = [(1, 112, "Baseline & hint"), (2, 1032, "Sequence 1 \u2014 Swipe Right \u2192 Complete task (FC8 Lane B)"),
              (3, 1952, "Sequence 2 \u2014 Swipe Left \u2192 Delete task (FC8 Lane A)"), (4, 2872, "Sequence 3 \u2014 Shake \u2192 Reset today's checklist (FC8 Lane C)")]
    for n, y, s in strips:
        box(pg, 80, y, 2160, 40, ROW_COL[n], arc=20, opacity=40, id=f"strip{n}")
        text(pg, s, 100, y, 1800, 40, size=18, bold=True, id=f"strip{n}_t")

    # ---------------- Row 1: baseline + G01 + notes
    s17(pg, "S17B", 80, 200, "S17 baseline \u2014 before state", rows=[rows_T({"R1", "R4"})], prog=(3, 5, 60))
    under(pg, 80, 200, "Before state for every sequence", "S17B")
    # G01
    def hint_rows(f):
        for k, rid in enumerate(["R1", "R2", "R3", "R4"]):
            trow(f, rid, 440 + k * 72, rid in ("R1", "R4"))
        rect(f, 16, 304, 328, 96, "#F6EBD9", arc=arc_pct(96, 16))
        txt(f, "\u21c6", 32, 320, 32, 32, size=24, color=P, align="center")
        txt(f, "\u2192 Swipe right to complete", 76, 316, 260, 20, size=12)
        txt(f, "\u2190 Swipe left to delete", 76, 338, 260, 20, size=12)
        txt(f, "\u2307 Shake to reset today", 76, 360, 190, 20, size=12)
        txt(f, "Got it", 272, 364, 64, 28, size=14, bold=True, color=P, align="center")
        rect(f, 24, 512, 336, 72, "none", "#191C1C", dashed=True, op=40)
        txt(f, "hint nudge (once)", 236, 566, 112, 14, size=10, color="#3F4948", align="right")
    s17(pg, "G01", 520, 200, "G01 \u2014 Gesture hint (first visit, card C-41)", rows=[hint_rows], hint=True, evening=False)
    under(pg, 520, 200, "Shown once \u00b7 reopen from \u22ee Gesture tips, Profile \u2192 Gesture guide, or Settings \u2192 Show gesture tips again", "G01", h=30, w=420, dy=800)

    note_box(pg, "\u2022 Where: only S17 Care Checklist, Today view; not Week view; not while a dialog/sheet is open\n"
                 "\u2022 Swipe threshold: past 50% of row width, or a fast fling; otherwise spring back\n"
                 "\u2022 Swipe start: inside the row, not the 24 dp system-gesture strip\n"
                 "\u2022 Visuals: right = teal + check + \"Complete\"; left = red + bin + \"Delete\"; icon grows + short vibration at threshold\n"
                 "\u2022 Shake: above \u2248 2.7 g; repeat shakes ignored for 3 s (cooldown)\n"
                 "\u2022 Listening: only while S17 is on screen\n"
                 "\u2022 Setting: S24 \u2192 \"Shake to reset today's checklist\" (default ON)\n"
                 "\u2022 Tap alternatives: checkbox \u00b7 row \u22ee \u2192 Delete task \u00b7 app bar \u22ee \u2192 Reset today (same dialogs and feedback)\n"
                 "\u2022 Data: delete = deactivate, past history kept \u00b7 complete = today's row COMPLETED \u00b7 reset = today's rows PENDING, nothing deleted",
             960, 200, 800, 380, id="note_decisions", size=14, title="Gesture design decisions (adjustable)")
    note_box(pg, "", 960, 620, 800, 380, id="note_motion", size=14, title="Motion & feedback")
    TBL = [("Motion", "Duration / behaviour"), ("Drag", "1:1 with the finger"), ("Spring back (below threshold)", "200 ms"),
           ("Threshold tick (icon grows + haptic)", "100 ms"), ("Complete (row returns, \u2713 fills)", "250 ms"), ("Delete (row collapses)", "250 ms"),
           ("Reset (rows untick)", "300 ms"), ("Snackbar", "4 s (10 s with Undo)"), ("Reduced motion", "instant changes, snackbars still shown")]
    for k, (a, b) in enumerate(TBL):
        yy = 664 + k * 36
        hdr = k == 0
        box(pg, 984, yy, 400, 36, "#E5E9E8" if hdr else "#FFFFFF", "#BEC9C8", value=a, size=12, bold=hdr, align="left", extra="spacingLeft=10;", id=f"mt_a{k}")
        box(pg, 1384, yy, 352, 36, "#E5E9E8" if hdr else "#FFFFFF", "#BEC9C8", value=b, size=12, bold=hdr, align="left", extra="spacingLeft=10;", id=f"mt_b{k}")

    # ---------------- Row 2: Sequence 1 (swipe right)
    T2 = 1120

    def g02(f):
        pass
    # G02 / G03 : R2 slid right
    def mk_slide_right(d, big):
        def sp(f, yy):
            swipe_bg(f, "complete", yy, big)
            trow(f, "R2", yy, False, x=d, w=360 - d, slide="right")
        return sp
    s17(pg, "G02", 80, T2, "G02 \u2014 Swipe right, dragging (below threshold)", rows=[rows_T({"R1", "R4"}, special={"R2": mk_slide_right(126, False)})])
    g = Fr(pg, "G02", 360, 800, HF, 80, T2)
    threshold(pg, g, "G02", 400, 488, 472)
    finger(g, 230, 428)
    arrow(pg, g, 150, 508, 260, 508, "arr_G02")
    under(pg, 80, T2, "Release here = spring back, no change", "G02")
    flow_arrow(pg, 80, T2, "drag past 50%", ROW_COL[2], "G02")

    s17(pg, "G03", 520, T2, "G03 \u2014 Swipe right, past threshold", rows=[rows_T({"R1", "R4"}, special={"R2": mk_slide_right(216, True)})])
    g = Fr(pg, "G03", 360, 800, HF, 520, T2)
    threshold(pg, g, "G03", 400, 488, 472)
    finger(g, 320, 428)
    arrow(pg, g, 236, 508, 336, 508, "arr_G03")
    under(pg, 520, T2, "Haptic tick when crossing 50% \u00b7 release = COMPLETE", "G03")
    flow_arrow(pg, 520, T2, "release", ROW_COL[2], "G03")

    s17(pg, "G04", 960, T2, "G04 \u2014 Task completed", rows=[rows_T({"R1", "R2", "R4"})], prog=(4, 5, 80),
        chips=("All (5)", "Pending (1)", "Completed (4)"), snack="'Breakfast' completed", action="Undo")
    under(pg, 960, T2, "Row returns, \u2713 fills, bar animates (250 ms)", "G04")

    def g09_r1(f, yy):
        rect(f, 0, yy, 216, 72, "#B2EFEC")
        trow(f, "R1", yy, True)
        rect(f, 216, yy, 144, 72, "none", G, dashed=True, op=50)
    s17(pg, "G09", 1400, T2, "G09 \u2014 Already completed (springs back)", rows=[rows_T({"R1", "R4"}, special={"R1": g09_r1})],
        snack="'Morning walk' is already completed")
    text(pg, "separate case: task already done", 1400, T2 - 56, 360, 20, size=11, color="#3F4948", id="sep_G09")
    g = Fr(pg, "G09", 360, 800, HF, 1400, T2)
    arrow(pg, g, 130, 376, 230, 376, "arr_G09a")
    arrow(pg, g, 230, 392, 130, 392, "arr_G09b", color="#9A4600")
    txt(g, "springs back", 236, 384, 90, 16, size=10, color="#9A4600")
    under(pg, 1400, T2, "Prevents double completion \u00b7 no data change (FC8 B6 \u2192 B7)", "G09")
    note_box(pg, "Tap alternative: tick the row's checkbox (48 \u00d7 48 dp touch area).\nTalkBack action: \"Mark as completed\".\nUndo within 10 s returns R2 to Pending and progress to 60%.",
             1840, T2, 360, 300, id="note_acc1", size=13, title="Accessibility")

    # ---------------- Row 3: Sequence 2 (swipe left)
    T3 = 2040

    def mk_slide_left(d, big, cut):
        def sp(f, yy):
            swipe_bg(f, "delete", yy, big)
            trow(f, "R5", yy, True, x=0, w=360 - d, slide="left", cut=cut)
        return sp
    s17(pg, "G05", 80, T3, "G05 \u2014 Swipe left, dragging (below threshold)", layout="S",
        rows=[rows_S({"R4", "R5"}, special={"R5": mk_slide_left(126, False, "\u2026ing walk")})])
    g = Fr(pg, "G05", 360, 800, HF, 80, T3)
    threshold(pg, g, "G05", 472, 560, 560)
    finger(g, 160, 500)
    arrow(pg, g, 150, 520, 50, 520, "arr_G05")
    under(pg, 80, T3, "Release here = spring back", "G05")
    flow_arrow(pg, 80, T3, "drag past 50%", ROW_COL[3], "G05")
    s17(pg, "G06", 520, T3, "G06 \u2014 Swipe left, past threshold", layout="S",
        rows=[rows_S({"R4", "R5"}, special={"R5": mk_slide_left(216, True, "\u2026k")})])
    g = Fr(pg, "G06", 360, 800, HF, 520, T3)
    threshold(pg, g, "G06", 472, 560, 560)
    finger(g, 100, 500)
    arrow(pg, g, 90, 520, 10, 520, "arr_G06")
    under(pg, 520, T3, "Haptic tick \u00b7 release = ask to DELETE", "G06")
    flow_arrow(pg, 520, T3, "release", ROW_COL[3], "G06")
    s17(pg, "G07", 960, T3, "G07 \u2014 Delete confirmation (dialog D06)", layout="S",
        rows=[rows_S({"R4", "R5"}, special={"R5": mk_slide_left(216, True, "\u2026k")})])
    g = Fr(pg, "G07", 360, 800, HF, 960, T3)
    d06(g)
    under(pg, 960, T3, "Delete confirms \u00b7 Cancel restores the row", "G07")
    flow_arrow(pg, 960, T3, "Delete", ROW_COL[3], "G07")

    def g08_r5(f, yy):
        rect(f, 0, yy, 360, 72, "none", G, dashed=True)
        txt(f, "\u2193  collapses (250 ms)  \u2191", 0, yy, 360, 72, size=14, color="#3F4948", align="center")
    s17(pg, "G08", 1400, T3, "G08 \u2014 Task deleted", layout="S", rows=[rows_S({"R4"}, special={"R5": g08_r5})], prog=(2, 4, 50),
        chips=("All (4)", "Pending (2)", "Completed (2)"), snack="Task deleted")
    under(pg, 1400, T3, "Task soft-deleted; past history kept", "G08")
    note_box(pg, "", 1840, T3, 360, 360, id="note_cancel", size=12, title="Cancel path")
    # mini dialog (D06 at 50%) + arrow + mini row
    box(pg, 1856, 2096, 156, 116, "#E5E9E8", arc=14, id="mini_surface")
    text(pg, "Delete task?", 1856, 2104, 156, 20, size=12, align="center", id="mini_title")
    text(pg, "'Evening walk' will be removed", 1860, 2126, 148, 28, size=9, color="#3F4948", align="center", id="mini_body")
    box(pg, 1872, 2170, 56, 28, "#B2EFEC", P, arc=50, sw=2, value="Cancel", size=11, color=P, bold=True, id="mini_cancel")
    text(pg, "Delete", 1936, 2170, 56, 28, size=11, color=D, bold=True, align="center", id="mini_delete")
    line(pg, 2020, 2154, 2060, 2154, color=G, sw=2, arrow=True, id="mini_arrow")
    box(pg, 2064, 2136, 128, 36, "#FFFFFF", "#BEC9C8", value="\u2610 Evening walk", size=11, id="mini_row")
    text(pg, "row back at x 0", 2064, 2176, 128, 16, size=10, color="#3F4948", id="mini_rowlab")
    text(pg, "Cancel \u2192 task preserved, no snackbar, no data change.\nData on Delete: isActive = false; today's row removed; earlier days kept.\n"
              "Tap alternative: row \u22ee \u2192 Delete task (same dialog).\nTalkBack: \"Delete task\".",
         1860, 2236, 320, 140, size=12, valign="top", id="cancel_text")

    # ---------------- Row 4: Sequence 3 (shake)
    T4 = 2960
    pg.v("", "rounded=1;arcSize=12;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#191C1C;strokeWidth=2;opacity=30;rotation=-10;", 180, 3150, 160, 300, id="shake_ghost_l")
    pg.v("", "rounded=1;arcSize=12;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#191C1C;strokeWidth=2;opacity=30;rotation=10;", 180, 3150, 160, 300, id="shake_ghost_r")
    pg.v("", "rounded=1;arcSize=12;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#191C1C;strokeWidth=2;", 180, 3150, 160, 300, id="shake_phone")
    text(pg, "Care", 180, 3162, 160, 24, size=14, bold=True, align="center", id="shake_phone_t")
    for k, x_ in enumerate((130, 114, 98)):
        curve(pg, x_, 3220, x_, 3380, x_ - 16, 3300, "#9A4600", f"shake_ml{k}")
    for k, x_ in enumerate((390, 406, 422)):
        curve(pg, x_, 3220, x_, 3380, x_ + 16, 3300, "#9A4600", f"shake_mr{k}")
    text(pg, "Shake (\u2248 2.7 g \u2014 design decision)", 80, 3480, 360, 24, size=14, bold=True, align="center", id="shake_label")
    text(pg, "Guards: S17 Today visible \u00b7 setting on \u00b7 no dialog open \u00b7 3 s cooldown", 80, 3512, 360, 48, size=12, align="center", valign="top", id="shake_guards")
    pg.v("", f"shape=singleArrow;html=1;arrowWidth=0.5;arrowSize=0.4;fillColor={ROW_COL[4]};strokeColor=#6F7979;strokeWidth=1;", 448, 3344, 64, 32, id="arr_shake")
    text(pg, "shake detected", 432, 3312, 96, 24, size=11, color="#3F4948", align="center", id="arrlab_shake")

    s17(pg, "G10", 520, T4, "G10 \u2014 Shake detected \u2192 dialog D07", rows=[rows_T({"R1", "R4"})])
    g = Fr(pg, "G10", 360, 800, HF, 520, T4)
    d07(g)
    under(pg, 520, T4, "Cancel \u2192 nothing changes, cooldown starts", "G10")
    flow_arrow(pg, 520, T4, "Reset", ROW_COL[4], "G10")
    s17(pg, "G11", 960, T4, "G11 \u2014 Reset done", rows=[rows_T(set())], prog=(0, 5, 0), chips=("All (5)", "Pending (5)", "Completed (0)"),
        snack="Today's checklist reset")
    note_box(pg, "Only today's statuses \u2192 PENDING.\nNever deleted: task definitions, routines, past records, medical records.",
             960, T4 + 816, 360, 80, id="note_reset", size=12, border="#BA1A1A", sw=2)
    s17(pg, "G12", 1400, T4, "G12 \u2014 Nothing to reset", rows=[rows_T(set())], prog=(0, 5, 0), chips=("All (5)", "Pending (5)", "Completed (0)"),
        snack="Nothing to reset \u2014 no tasks completed today")
    text(pg, "separate case: none completed", 1400, T4 - 56, 360, 20, size=11, color="#3F4948", id="sep_G12")
    under(pg, 1400, T4, "No dialog when nothing is completed (FC8 C6 \u2192 C7)", "G12")
    note_box(pg, "Tap alternative: app bar \u22ee \u2192 Reset today (same D07 dialog).\nShake can be turned off in Settings (S24).\nReduced motion: instant changes, snackbars still shown.",
             1840, T4, 360, 300, id="note_acc3", size=13, title="Accessibility")
    return pg


if __name__ == "__main__":
    import devtest
    devtest.run([page13])

