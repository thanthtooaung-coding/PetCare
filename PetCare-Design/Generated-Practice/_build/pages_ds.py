"""Page 00 - Design System. Source: walkthrough-00-design-system (zones A-G, coordinates in page px)."""
from lib import *
from ui import *

ROOT_W, ROOT_H = 2400, 2000


def cap(pg, x, y, s, w=None, h=16):
    w = w or max(60, int(len(s) * 5.6) + 8)
    return text(pg, s, x, y, w, h, size=10, color=C["outline"])


def zone(pg, key, title, x, y, w, h):
    box(pg, x, y, w, h, "#FFFFFF", C["outline_var"], arc=2, id=f"zone_{key}", kind="zone")
    text(pg, title, x + 16, y + 10, min(w - 32, 700), 28, size=18, bold=True, id=f"zone_{key}_t")


def page00():
    pg = Page("00 - Design System", ROOT_W, ROOT_H)
    page_header(pg, 0, "00 \u2014 PetCare Design System",
                "PetCare \u00b7 Android (Java) \u00b7 Material Design 3 \u00b7 Source: 04-Design-System/*.md", line_y=128)
    f = Fr(pg, "1", ROOT_W, ROOT_H, HF)

    zone(pg, "A", "A \u00b7 Colour palette (M3 roles)", 40, 160, 1120, 600)
    zone(pg, "B", "B \u00b7 Typography (M3 type scale, Roboto)", 1200, 160, 1160, 600)
    zone(pg, "C", "C \u00b7 Spacing (8-point system)", 40, 800, 560, 600)
    zone(pg, "D", "D \u00b7 Buttons & inputs", 640, 800, 760, 600)
    zone(pg, "E", "E \u00b7 Cards & lists", 1440, 800, 920, 600)
    zone(pg, "F", "F \u00b7 Navigation (phone & tablet)", 40, 1440, 1160, 464)
    zone(pg, "G", "G \u00b7 Feedback (dialogs, snackbar, sheets, states)", 1240, 1440, 1120, 464)

    # ---------------------------------------------------------------- A: colours
    groups = [("Primary", 64, 216), ("Secondary (warm cream)", 64, 368), ("Accent (soft orange)", 64, 520),
              ("Surfaces", 608, 216), ("Text & outlines", 608, 368), ("Error & success", 608, 520)]
    for g, gx, gy in groups:
        text(pg, g, gx, gy - 22, 400, 20, size=12, bold=True, color=C["on_surf_var"])
    sw = [
        (64, 216, "Primary", "#00696B"), (200, 216, "On Primary", "#FFFFFF"), (336, 216, "Primary Container", "#B2EFEC"),
        (472, 216, "On Primary Container", "#002020"),
        (64, 368, "Secondary", "#6B5B45"), (200, 368, "Secondary Container", "#F6EBD9"), (336, 368, "On Secondary Container", "#2B2116"),
        (64, 520, "Tertiary", "#9A4600"), (200, 520, "Tertiary Container", "#FFDBC8"), (336, 520, "Accent \u2014 indicator only", "#FFB37A"),
        (472, 520, "On Tertiary Container", "#331200"),
        (608, 216, "Background / Surface", "#F8FAF9"), (744, 216, "Surface Container Low", "#F1F4F3"), (880, 216, "Surface Container", "#EBEFEE"),
        (1016, 216, "Surface Container High", "#E5E9E8"),
        (608, 368, "On Surface", "#191C1C"), (744, 368, "On Surface Variant", "#3F4948"), (880, 368, "Outline", "#6F7979"),
        (1016, 368, "Outline Variant", "#BEC9C8"),
        (608, 520, "Error", "#BA1A1A"), (744, 520, "Error Container", "#FFDAD6"), (880, 520, "Success", "#2E7D32"),
        (1016, 520, "Success Container", "#C8E6C9"),
    ]
    for x, y, role, hx in sw:
        box(pg, x + 20, y, 80, 80, hx, C["outline_var"], arc=15, id=f"sw_{hx[1:]}_{x}_{y}", kind="swatch")
        text(pg, role, x - 8, y + 82, 136, 18, size=11 if len(role) <= 17 else 10, bold=True, align="center")
        text(pg, hx, x - 8, y + 100, 136, 16, size=10, color=C["on_surf_var"], align="center")
    text(pg, "Text contrast on white: Primary 6.5:1 \u2713 \u00b7 Tertiary 6.4:1 \u2713 \u00b7 Error 6.4:1 \u2713 \u00b7 Success 5.1:1 \u2713 \u00b7 "
             "On Surface Variant 9:1 \u2713 \u00b7 Outline = borders only \u00b7 **Accent #FFB37A is never used for text (1.8:1)**.",
         64, 672, 1072, 64, size=11, color=C["on_surf_var"], valign="top", id="contrast_note")

    # ---------------------------------------------------------------- B: typography
    for lab, x, w in (("Style", 1224, 200), ("Size / line (sp)", 1424, 120), ("Weight", 1544, 120), ("Sample", 1664, 672)):
        text(pg, lab, x, 200, w, 24, size=12, bold=True, color=C["on_surf_var"])
    rows = [
        (232, 48, "Display Small", "36 / 44", "Regular", "PetCare"), (284, 40, "Headline Medium", "28 / 36", "Regular", "Welcome back"),
        (328, 36, "Headline Small", "24 / 32", "Regular", "Good morning, Alex"), (368, 36, "Title Large", "22 / 28", "Regular", "Care"),
        (408, 32, "Title Medium", "16 / 24", "Medium", "Today's tasks"), (444, 32, "Title Small", "14 / 20", "Medium", "Basic info"),
        (480, 32, "Body Large", "16 / 24", "Regular", "Morning walk"), (516, 32, "Body Medium", "14 / 20", "Regular", "07:00 \u00b7 Exercise \u00b7 Bella"),
        (552, 32, "Body Small", "12 / 16", "Regular", "Enter a valid email address"), (588, 32, "Label Large", "14 / 20", "Medium", "Save pet"),
        (624, 32, "Label Medium", "12 / 16", "Medium", "Home"), (660, 32, "Label Small", "11 / 16", "Medium", "2/5"),
    ]
    for y, h, name, sz, wt, sample in rows:
        for tx, tw, s in ((1224, 190, name), (1424, 110, sz), (1544, 110, wt)):
            text(pg, s, tx, y, tw, h, size=12, color=C["on_surf_var"])
        text(pg, sample, 1664, y, 672, h, size=int(sz.split("/")[0]), bold=(wt == "Medium"))
        line(pg, 1224, y + h + 1, 2336, y + h + 1, color="#EBEFEE")
    text(pg, "Minimum readable text 12 sp (Label Small only for counters). In Draw.io 1 pt = 1 sp.", 1224, 704, 1112, 24, size=11, italic=True,
         color=C["on_surf_var"])

    # ---------------------------------------------------------------- C: spacing
    text(pg, "Spacing tokens (dp) \u2014 base unit 8", 64, 842, 400, 20, size=12, bold=True, color=C["on_surf_var"])
    for s, x, y in ((4, 64, 916), (8, 92, 912), (12, 124, 908), (16, 160, 904), (24, 200, 896), (32, 248, 888), (40, 304, 880), (48, 368, 872)):
        box(pg, x, y, s, s, C["primary_c"], C["primary"], id=f"sp_{s}", kind="swatch")
        text(pg, str(s), x + s / 2 - 12, 928, 24, 16, size=10, align="center")
    cap(pg, 64, 948, "dp spacing tokens: 4 \u00b7 8 \u00b7 12 \u00b7 16 \u00b7 24 \u00b7 32 \u00b7 40 \u00b7 48", 340)
    box(pg, 64, 968, 180, 400, "#FFFFFF", C["outline"], id="mini_phone", kind="frame")
    for y, h, fill, lab, nm in ((968, 12, C["surf_high"], "", "mini_status"), (980, 32, C["surface"], "App bar 64", "mini_appbar"),
                                (1316, 40, C["surf"], "Bottom nav 80", "mini_nav"), (1356, 12, C["surf_high"], "", "mini_gesture")):
        box(pg, 64, y, 180, h, fill, C["outline_var"], value=lab, size=9, color=C["on_surf_var"], id=nm, kind="chrome")
    text(pg, "Content area 16 dp margins", 92, 1150, 124, 30, size=9, color=C["on_surf_var"], align="center", id="mini_content")
    for x, nm in ((72, "guide_l"), (236, "guide_r")):
        line(pg, x, 980, x, 1316, color=C["error"], dashed=True, id=nm)
    text(pg, "16 dp margin", 76, 1020, 70, 14, size=9, color=C["error"])
    text(pg, "\u2022 Touch target \u2265 48 \u00d7 48 dp\n\u2022 Screen margin 16 (tablet 24)\n\u2022 Field gap 16 \u00b7 Section gap 24\n\u2022 Card padding 16\n"
             "\u2022 Phone frame 360 \u00d7 800 \u00b7 Tablet 1280 \u00d7 800\n\u2022 Status bar 24 \u00b7 App bar 64 \u00b7 Bottom nav 80",
         272, 968, 304, 200, size=12, valign="top", color=C["on_surf_var"], id="spacing_notes")

    # ---------------------------------------------------------------- D: buttons & inputs
    button(f, "filled", "Save pet", 664, 848, 120, 40)
    button(f, "outlined", "Log in", 800, 848, 120, 40)
    button(f, "text", "Cancel", 936, 848, 80, 40)
    button(f, "tonal", "Mark done", 1032, 848, 120, 40)
    button(f, "text", "Delete", 1168, 848, 80, 40, danger=True)
    cap(pg, 664, 892, "C-06 Filled button", 120); cap(pg, 800, 892, "C-07 Outlined button", 120)
    cap(pg, 936, 892, "C-08 Text button", 92); cap(pg, 1032, 892, "C-09 Tonal button", 120); cap(pg, 1168, 892, "C-10 Danger text button", 160)
    fab(f, 664, 912)
    fab(f, 736, 912, "Add pet", 144)
    cap(pg, 664, 972, "C-11 FAB", 64); cap(pg, 736, 972, "C-11 Extended FAB", 144)
    field(f, 664, 992, 280, 56, "Email")
    cap(pg, 664, 1052, "C-13 Text field \u2014 normal", 280)
    field(f, 960, 992, 280, 56, "Email", value="alex@email.com", state="focus")
    cap(pg, 960, 1052, "C-13 Text field \u2014 focused", 280)
    field(f, 664, 1080, 280, 56, "Email", value="alex@", state="error")
    ic(f, "info", 912, 1096, 24, C["error"])
    text(pg, "Enter a valid email address", 680, 1139, 264, 18, size=12, color=C["error"])
    cap(pg, 664, 1158, "C-13 Text field \u2014 error", 280)
    field(f, 960, 1080, 280, 56, "Password", value="\u2022\u2022\u2022\u2022\u2022\u2022\u2022\u2022", right="visibility")
    cap(pg, 960, 1140, "C-13 Password field \u00b7 eye icon = password visibility toggle", 280, 26)
    field(f, 664, 1176, 280, 56, "Pet type", right="arrow_drop_down")
    cap(pg, 664, 1236, "C-14 Dropdown", 280)
    switch(f, 960, 1188, True)
    switch(f, 1028, 1188, False)
    cap(pg, 960, 1236, "C-16 Switch ON", 64, 28); cap(pg, 1028, 1236, "C-16 Switch OFF", 68, 28)
    box(pg, 1100, 1180, 48, 48, "none", C["outline_var"], dashed=True, id="chk_touch")
    checkbox(f, 1115, 1195, True)
    cap(pg, 1100, 1236, "C-17 Checkbox (48 touch)", 120, 28)
    chip(f, 664, 1256, 96, "Pending", True)
    chip(f, 776, 1256, 112, "Completed", False)
    cap(pg, 664, 1292, "C-18 Filter chip \u2014 selected", 112, 28); cap(pg, 776, 1292, "C-18 Filter chip \u2014 unselected", 180)
    text(pg, "Heights: buttons 40 \u00b7 FAB 56 \u00b7 fields 56 \u00b7 checkbox touch area 48", 664, 1340, 480, 18, size=11, italic=True, color=C["on_surf_var"])

    # ---------------------------------------------------------------- E: cards & lists
    box(pg, 1464, 848, 120, 140, C["secondary_c"], arc=12, id="E1_pet_card", kind="card")
    ellipse(pg, 1496, 860, 56, 56, fill=C["primary_c"])
    paw(pg, 1508, 872, 32, C["primary"])
    text(pg, "Bella", 1464, 920, 120, 22, size=14, bold=True, align="center")
    text(pg, "Dog \u00b7 3 yrs", 1464, 944, 120, 18, size=12, color=C["on_surf_var"], align="center")
    cap(pg, 1464, 992, "C-22 Pet card", 120)
    box(pg, 1600, 848, 104, 88, C["surf_low"], arc=14, id="E2_stat_card", kind="card")
    ic(f, "task_alt", 1612, 860, 24, C["primary"])
    text(pg, "5", 1612, 880, 80, 34, size=24)
    text(pg, "Today", 1612, 914, 80, 18, size=12, color=C["on_surf_var"])
    cap(pg, 1600, 940, "C-24 Stat card", 104)
    box(pg, 1720, 848, 328, 112, C["primary_c"], arc=14, id="E3_progress_card", kind="card")
    ring(f, 1736, 868, 72, 60, "60%", 16)
    text(pg, "3 of 5 tasks done today", 1824, 876, 210, 24, size=14)
    button(f, "text", "View checklist", 1824, 912, 120, 32)
    cap(pg, 1720, 964, "C-25 Progress card", 160)

    def outline(x, y, w, h):
        box(pg, x, y, w, h, "none", C["outline_var"], kind="shape")

    row_task(f, 1464, 1016, 360, "Breakfast \u2014 200 g kibble", "08:00 \u00b7 Feeding \u00b7 Bella", False, 72, "restaurant")
    outline(1464, 1016, 360, 72)
    cap(pg, 1464, 1090, "C-26 Task row \u2014 pending", 200)
    row_task(f, 1464, 1112, 360, "Morning walk", "07:00 \u00b7 Exercise \u00b7 Bella", True, 72, "directions_walk")
    outline(1464, 1112, 360, 72)
    cap(pg, 1464, 1186, "C-26 Task row \u2014 completed", 200)
    box(pg, 1848, 1016, 360, 72, C["primary_c"], id="E6_swipe_complete", kind="shape")
    ic(f, "check_circle", 1872, 1040, 24, C["primary"])
    text(pg, "Complete", 1904, 1040, 140, 24, size=14, bold=True, color=C["primary"])
    cap(pg, 1848, 1090, "C-26 Swipe background \u2014 Complete", 240)
    box(pg, 1848, 1112, 360, 72, C["error_c"], id="E7_swipe_delete", kind="shape")
    ic(f, "delete", 2160, 1136, 24, C["error"])
    text(pg, "Delete", 2008, 1136, 140, 24, size=14, bold=True, color=C["error"], align="right")
    cap(pg, 1848, 1186, "C-26 Swipe background \u2014 Delete", 240)
    # E8 pet list item (badge on the name line so it never collides with the subtitle)
    box(pg, 1464, 1208, 360, 72, "#FFFFFF", C["outline_var"], kind="shape")
    avatar(f, 1480, 1224, 40)
    text(pg, "Bella", 1536, 1218, 160, 24, size=16)
    text(pg, "Dog \u00b7 Golden Retriever \u00b7 3 yrs", 1536, 1242, 250, 22, size=14, color=C["on_surf_var"])
    box(pg, 1728, 1220, 72, 20, C["tertiary_c"], arc=50, value="2 pending", size=12, color=C["on_tertiary_c"], kind="chip")
    text(pg, "\u203a", 1804, 1228, 16, 32, size=22, color=C["on_surf_var"], align="center")
    cap(pg, 1464, 1282, "C-23 Pet list item", 200)
    row_reminder(f, 1848, 1208, 360, "Apoquel \u2013 Bella", "Today 21:00", True, "medication", 72)
    outline(1848, 1208, 360, 72)
    cap(pg, 1848, 1282, "C-29 Reminder item", 200)

    # ---------------------------------------------------------------- F: navigation
    def cont(cid, x, y, w, h, fill, stroke="none"):
        return pg.v("", f"html=1;rounded=0;fillColor={fill};strokeColor={stroke};strokeWidth=1;", x, y, w, h, id=cid, kind="container")

    cid = cont("F1_appbar", 64, 1488, 360, 64, C["surface"], C["outline_var"])
    app_bar(Fr(pg, cid, 360, 64, HF), "Pet details", lead="back", actions=(("edit", 280), ("more_vert", 320)), y=0, w=360)
    cap(pg, 64, 1556, "C-01 Top app bar", 200)
    cid = cont("F2_medbar", 64, 1576, 360, 112, C["surface"], C["outline_var"])
    medium_bar(Fr(pg, cid, 360, 112, HF), "Good morning, Alex", y=0)
    cap(pg, 64, 1692, "C-02 Medium app bar", 200)
    cid = cont("F3_bottomnav", 448, 1488, 360, 80, C["surf"])
    bottom_nav(Fr(pg, cid, 360, 80, HF), 0, "home")
    cap(pg, 448, 1572, "C-03 Bottom navigation (Home active, Alerts badge)", 320)
    segmented(f, 448, 1600, 328, 40, ["Today", "This week"], 0)
    cap(pg, 448, 1644, "C-05 Segmented button", 200)
    # F5 rail
    cid = cont("F5_rail", 856, 1480, 80, 384, C["surf"])
    rf = Fr(pg, cid, 80, 384, HF)
    rect(rf, 12, 16, 56, 56, C["primary_c"], arc=29, value="+", size=24, color=C["on_primary_c"])
    for k, (lab, icn) in enumerate(NAV):
        top = 104 + 56 * k
        if k == 0:
            rect(rf, 12, top, 56, 32, C["primary_c"], arc=50)
        ic(rf, icn, 28, top + 4, 24, C["on_primary_c"] if k == 0 else C["on_surf_var"])
        txt(rf, lab, 0, top + 32, 80, 16, size=12, bold=(k == 0), align="center", color=C["on_primary_c"] if k == 0 else C["on_surf_var"])
    cap(pg, 856, 1868, "C-04 Navigation rail \u2014 tablet \u2265 600 dp: rail replaces bottom nav", 330, 26)
    text(pg, "Destinations (all 5 stay visible): Home \u00b7 Pets \u00b7 Care \u00b7 Alerts \u00b7 Profile.\n\nActive destination = pill (#B2EFEC) behind the icon, label bold. Alerts shows an unread badge.\n\nPhone: bottom navigation (80 dp). Tablet \u2265 600 dp: navigation rail (80 dp wide) with the FAB at its top.",
         976, 1488, 208, 240, size=11, valign="top", color=C["on_surf_var"], id="nav_notes")

    # ---------------------------------------------------------------- G: feedback
    box(pg, 1264, 1488, 312, 200, C["surf_high"], arc=14, id="G1_dialog", kind="dialog")
    ic(f, "delete", 1408, 1512, 24, C["error"])
    text(pg, "Delete task?", 1264, 1538, 312, 36, size=24, align="center")
    text(pg, "'Evening walk' will be removed from Bella's routine. Past history is kept.", 1288, 1584, 264, 48, size=14, color=C["on_surf_var"], valign="top")
    button(f, "text", "Cancel", 1416, 1640, 72, 40)
    button(f, "text", "Delete", 1496, 1640, 64, 40, danger=True)
    cap(pg, 1264, 1692, "C-33 Dialog", 200)
    snackbar(f, 1600, 1488, 328, "'Breakfast' completed", "Undo")
    cap(pg, 1600, 1540, "C-34 Snackbar", 200)
    box(pg, 1600, 1560, 120, 72, C["black"], opacity=32, value="", id="G3_scrim", kind="shape")
    text(pg, "scrim", 1600, 1584, 120, 24, size=12, color=C["black"], align="center")
    cap(pg, 1600, 1636, "Scrim 32%", 100)
    banner(f, 1736, 1560, 328, 48, "Reminders are off", "err", "notifications_off", "Turn on")
    cap(pg, 1736, 1612, "C-39 Inline banner", 200)
    # G5 bottom sheet: rounded rect + cover for the bottom corners
    box(pg, 1264, 1712, 360, 144, C["surf_low"], arc=20, id="G5_sheet", kind="sheet")
    box(pg, 1264, 1824, 360, 32, C["surf_low"], id="G5_sheet_cover", kind="shape")
    box(pg, 1428, 1724, 32, 4, C["outline"], arc=50, id="G5_handle", kind="shape")
    text(pg, "Quick add task", 1288, 1744, 200, 24, size=16, bold=True)
    cap(pg, 1264, 1860, "C-35 Bottom sheet", 200)
    placeholder(f, 1712, 1656, 96, 96, tone="#FFFFFF")
    text(pg, "No pets yet", 1640, 1760, 240, 24, size=16, bold=True, align="center")
    text(pg, "Add your first pet to get started", 1640, 1784, 240, 18, size=12, color=C["on_surf_var"], align="center")
    button(f, "filled", "Add pet", 1700, 1812, 120, 36)
    cap(pg, 1640, 1860, "C-36 Empty state", 200)
    pg.v("", f"shape=mxgraph.basic.arc;html=1;fillColor=none;strokeColor={C['primary']};strokeWidth=4;startAngle=0.1;endAngle=0.85;",
         1984, 1656, 40, 40, id="G7_spinner", kind="shape")
    for y, w in ((1712, 168), (1732, 120), (1752, 144)):
        box(pg, 1920, y, w, 12, C["surf_high"], arc=33, kind="shape")
    cap(pg, 1904, 1768, "C-37 Loading", 120, 16)
    box(pg, 1904, 1784, 328, 96, C["secondary_c"], arc=16, id="G8_hint", kind="card")
    ic(f, "swipe", 1920, 1796, 24, C["secondary"])
    text(pg, "\u2192 Swipe right to complete", 1952, 1794, 200, 20, size=12, color=C["on_secondary_c"])
    text(pg, "\u2190 Swipe left to delete", 1952, 1814, 200, 20, size=12, color=C["on_secondary_c"])
    text(pg, "\u2307 Shake to reset today", 1952, 1834, 200, 20, size=12, color=C["on_secondary_c"])
    text(pg, "Got it", 2160, 1850, 60, 22, size=14, bold=True, color=C["primary"], align="right")
    cap(pg, 1904, 1884, "C-41 Gesture hint card", 200)
    return pg


if __name__ == "__main__":
    from devtest import run
    run([page00], "ds")




