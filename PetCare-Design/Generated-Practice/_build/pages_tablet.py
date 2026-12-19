"""Page 12 - Tablet wireframes (hi-fi, 1280 x 800 landscape): S06, S07+S10, S17+S19. Source: walkthrough-12."""
from lib import *
from ui import *
import wf

P, D = "#00696B", "#BA1A1A"
FX, TOPS = 120, [200, 1160, 2120]
LABELS = ["S06 \u2014 Home Dashboard (tablet)", "S07 + S10 \u2014 My Pets / Pet Details (tablet, list\u2013detail)",
          "S17 + S19 \u2014 Care Checklist / Task Details (tablet, list\u2013detail)"]
TASK5 = wf.TASKS + [("Evening walk", "18:00 \u00b7 Exercise \u00b7 Bella", False, "directions_walk")]


def frame(pg, i, key):
    fid = f"T{i}"
    pg.swimlane("", "container=1;collapsible=0;rounded=0;whiteSpace=wrap;html=1;fillColor=#F8FAF9;strokeColor=#BEC9C8;strokeWidth=1;",
                FX, TOPS[i - 1], 1280, 800, id=fid)
    text(pg, LABELS[i - 1], FX, TOPS[i - 1] - 32, 1000, 24, size=16, bold=True, id=f"lab_{fid}")
    f = Fr(pg, fid, 1280, 800, HF, FX, TOPS[i - 1])
    status_bar(f, 1280)
    gesture_bar(f, 776, 1280)
    return f


def rail(f, active, fab_icon):
    T = f.T
    rect(f, 0, 24, 80, 776 - 24, T["nav"], kind="chrome")
    txt(f, "\u2630", 28, 40, 24, 24, size=18, color="#3F4948", align="center")
    rect(f, 12, 80, 56, 56, T["fab"], arc=arc_pct(56, 16), kind="chrome")
    ic(f, fab_icon, 28, 96, 24, "#002020") if fab_icon != "add" else txt(f, "+", 12, 80, 56, 56, size=26, color="#002020", align="center")
    items = [("Home", "home", 176), ("Pets", "pets", 240), ("Care", "checklist", 304), ("Alerts", "notifications", 368), ("Profile", "person", 432)]
    for lab, icn, y in items:
        on = lab == active
        if on:
            rect(f, 12, y - 4, 56, 32, T["nav_pill"], arc=50, kind="chrome")
        ic(f, icn, 28, y, 24, T["nav_icon"] if on else T["icon"])
        txt(f, lab, 0, y + 28, 80, 16, size=12, bold=on, align="center", color=T["nav_icon"] if on else T["text2"])
        if lab == "Alerts":
            rect(f, 44, 362, 16, 16, T["danger"], arc=50, value="2", size=10, color="#FFFFFF", bold=True, kind="chrome")


def pane_bar(f, x, y, w, title, icons, lead=None):
    rect(f, x, y, w, 64, f.T["bar"], kind="chrome")
    txt(f, title, x + (56 if lead else 16), y + 14, 260, 36, size=22)
    for nm, ix in icons:
        ic(f, nm, ix, y + 20, 24, f.T["icon"])


def stat(f, x, y, w, h, name, number):
    T = f.T
    card(f, x, y, w, h, "card", 12)
    ic(f, {"Today": "event", "Done": "task_alt", "Pending": "pending_actions"}[name], x + 16, y + 12, 24, T["icon"])
    txt(f, number, x + 16, y + 40, 80, 30, size=24, bold=True)
    txt(f, name, x + 16, y + 70, w - 24, 18, size=12, color=T["text2"])


def header(f, x, y, w, title, action=None):
    txt(f, title, x, y, w - 100, 48, size=16, bold=True)
    if action:
        txt(f, action, x + w - 100, y, 100, 48, size=14, bold=True, color=P, align="right")


def t1(pg):
    f = frame(pg, 1, "S06")
    rail(f, "Home", "add_task")
    T = f.T
    txt(f, "Good morning, Alex", 104, 40, 760, 40, size=24)
    txt(f, "Saturday, 19 December", 104, 84, 400, 20, size=14, color="#3F4948")
    button(f, "tonal", "Add pet", 936, 48, 152, 40)
    button(f, "tonal", "Add task", 1104, 48, 104, 40)
    avatar(f, 1224, 44, 32, "A")
    card(f, 104, 128, 560, 160, "card_progress", 16)
    ring(f, 128, 160, 96, 60, "60%", 20)
    txt(f, "3 of 5 tasks done today", 248, 168, 400, 32, size=18, bold=True)
    txt(f, "View checklist", 248, 224, 140, 40, size=14, bold=True, color=P)
    for k, (nm, num) in enumerate([("Today", "5"), ("Done", "3"), ("Pending", "2")]):
        stat(f, 104 + k * 192, 304, 176, 96, nm, num)
    header(f, 104, 416, 560, "My pets (3)", "See all")
    pets = [("Bella", "Dog \u00b7 3 yrs"), ("Max", "Dog \u00b7 5 yrs"), ("Luna", "Cat \u00b7 2 yrs")]
    for k, (nm, sub) in enumerate(pets):
        cx = 104 + k * 144
        card(f, cx, 464, 128, 148, "card_pet", 16)
        avatar(f, cx + 36, 476, 56)
        txt(f, nm, cx + 8, 540, 112, 24, size=16, bold=True, align="center")
        txt(f, sub, cx + 8, 566, 112, 20, size=12, color="#3F4948", align="center")
    rect(f, 536, 464, 128, 148, "none", "#6F7979", arc=arc_pct(128, 16), dashed=True)
    txt(f, "+ Add", 536, 464, 128, 148, size=14, bold=True, color=P, align="center")
    header(f, 688, 128, 568, "Today's tasks", "View all")
    for k in range(5):
        t_, s_, d_, i_ = TASK5[k] if k < 4 else TASK5[4]
        s_ = s_.split(" \u00b7 ")[0] + " \u00b7 " + s_.split(" \u00b7 ")[-1]
        row_task(f, 688, 176 + k * 64, 568, t_, s_, d_, 64, i_)
    header(f, 688, 512, 568, "Upcoming reminders", "See all")
    for k in range(3):
        t_, s_, un, i_ = wf.REMINDERS[k]
        row_reminder(f, 688, 560 + k * 64, 568, t_, s_, unread=(k == 0), icon_name=i_, h=64)
    note(pg, 120, 1, "Changes from phone: two columns, everything visible without scrolling, rail instead of bottom nav, quick actions in the header.")


def note(pg, x, i, s):
    y = TOPS[i - 1] + 812
    text(pg, s, x, y, 1280, 20, size=11, color="#3F4948", valign="top", id=f"tnote_{i}")


def t2(pg):
    f = frame(pg, 2, "S07")
    rail(f, "Pets", "add")
    T = f.T
    rect(f, 80, 24, 384, 776 - 24, "#F1F4F3")
    rect(f, 464, 24, 1, 752, "#BEC9C8")
    pane_bar(f, 104, 24, 360, "My Pets", [("sort", 424)])
    rect(f, 104, 96, 344, 56, "#EBEFEE", arc=50)
    ic(f, "search", 120, 112, 24, "#3F4948")
    txt(f, "Search pets", 160, 96, 280, 56, size=16, color="#3F4948")
    chips_row(f, 104, 160, ["All", "Dogs", "Cats", "Birds"], sel=(0,), maxx=448)
    for k in range(5):
        row_pet(f, 80, 208 + k * 72, 384, wf.PETS[k][0], wf.PETS[k][1], wf.PETS[k][2], 72, selected=(k == 0))
    pane_bar(f, 488, 24, 768, "Bella", [("edit", 1176), ("more_vert", 1224)])
    card(f, 488, 104, 768, 152, "card_pet", 16)
    avatar(f, 504, 120, 120)
    txt(f, "Bella", 640, 124, 300, 32, size=24, bold=True)
    txt(f, "Golden Retriever \u00b7 Dog", 640, 160, 260, 24, size=14, color="#3F4948")
    cx = 640
    for lab in ("3 yrs", "Female", "28 kg"):
        w_ = chip_w(lab)
        chip(f, cx, 196, w_, lab, False, 28, check=False)
        cx += w_ + 8
    txt(f, "Today: 2 of 4 tasks done", 920, 164, 312, 28, size=16)
    bar(f, 920, 200, 312, 50, 4)
    tiles = [("Feeding", "restaurant", "Next: 18:00 \u00b7 200 g"), ("Medical", "medical_services", "Rabies due 3 Jan"),
             ("Grooming", "content_cut", "Nails in 2 days"), ("Routines", "checklist", "1 routine \u00b7 4 tasks")]
    for k, (nm, i_, sub) in enumerate(tiles):
        tx = 488 + k * 196
        card(f, tx, 280, 180, 112, "card", 12)
        ic(f, i_, tx + 16, 292, 24, P)
        txt(f, nm, tx + 16, 322, 150, 26, size=16, bold=True)
        txt(f, sub, tx + 16, 352, 156, 22, size=12, color="#3F4948")
    header(f, 488, 408, 768, "About Bella")
    for k, (lab, val, red) in enumerate([("Diet", "Dry kibble twice a day", False), ("Allergies", "Chicken", True)]):
        yy = 456 + k * 64
        rect(f, 488, yy, 372, 64, "#FFFFFF")
        divider(f, 488, yy + 63, 372)
        txt(f, lab, 504, yy + 8, 300, 18, size=12, color=D if red else "#3F4948")
        txt(f, val, 504, yy + 28, 300, 26, size=16, color=D if red else None)
        if red:
            ic(f, "warning", 820, yy + 20, 24, D)
    for k, (lab, val) in enumerate([("Favourite toys", "Rope toy, tennis ball"), ("Notes", "Afraid of thunder")]):
        yy = 456 + k * 64
        rect(f, 884, yy, 372, 64, "#FFFFFF")
        divider(f, 884, yy + 63, 372)
        txt(f, lab, 900, yy + 8, 300, 18, size=12, color="#3F4948")
        txt(f, val, 900, yy + 28, 300, 26, size=16)
    note(pg, 120, 2, "Tapping a pet updates the right pane (no page change). \u00b7 S11 / S13 / S15 open inside the detail pane with \u2190 back to S10. \u00b7 S08 / S09 forms open as a full-screen dialog, max 640 wide, centred.")


def t3(pg):
    f = frame(pg, 3, "S17")
    rail(f, "Care", "add")
    T = f.T
    rect(f, 544, 24, 1, 752, "#BEC9C8")
    pane_bar(f, 104, 24, 440, "Care", [("share", 464), ("more_vert", 504)])
    chips_row(f, 104, 96, ["All pets", "Bella", "Max", "Luna"], sel=(0,), maxx=528)
    segmented(f, 104, 140, 424, 40, ["Today", "This week"], 0)
    txt(f, "Sat, 19 Dec", 104, 192, 200, 28, size=16, bold=True)
    txt(f, "3 of 5 done \u00b7 60%", 354, 192, 174, 28, size=14, color="#3F4948", align="right")
    bar(f, 104, 244, 424, 60, 4)
    chips_row(f, 104, 264, ["All (5)", "Pending (2)", "Completed (3)"], sel=(0,), maxx=528, h=32)
    txt(f, "Morning", 104, 304, 424, 32, size=14, color="#3F4948")
    for k in range(4):
        t_, s_, d_, i_ = wf.TASKS[k]
        row_task(f, 80, 336 + k * 72, 464, t_, s_, d_, 72, i_, selected=(k == 1))
    line(pg, 104, 547, 250, 547, color="#2E7D32", sw=3, parent=f.id, arrow=True, id="t3_arrow_r")
    line(pg, 520, 547, 374, 547, color=D, sw=3, parent=f.id, arrow=True, id="t3_arrow_l")
    txt(f, "R3 \u00b7 \u25b6 swipe right = complete \u00b7 \u25c0 swipe left = delete (D06)", 104, 628, 424, 20, size=12, color="#3F4948")
    rect(f, 104, 656, 20, 40, "none", "#3F4948", arc=20, sw=2)
    txt(f, "\u2307", 104, 656, 20, 40, size=12, align="center", color="#3F4948")
    txt(f, "shake = reset today (D07) \u2014 gestures work here as on the phone", 132, 660, 396, 32, size=12, color="#3F4948")
    rect(f, 104, 712, 424, 48, "none", "#6F7979", arc=arc_pct(48, 8), dashed=True, value="snackbars appear here (bottom of left pane)", size=12, color="#3F4948")
    pane_bar(f, 568, 24, 688, "Task details", [("edit", 1176), ("more_vert", 1224)])
    chip(f, 592, 104, 120, "Pending", False, 32, check=False, tone=None)
    txt(f, "Breakfast \u2014 200 g kibble", 592, 144, 640, 32, size=24, bold=True)
    cols = [(592, [("Pet", "Bella"), ("Routine", "Bella's daily care")]), (932, [("Category", "Feeding"), ("Schedule", "Daily \u00b7 08:00")])]
    for cx, rows_ in cols:
        for k, (lab, val) in enumerate(rows_):
            yy = 192 + k * 64
            rect(f, cx, yy, 316, 64, "#FFFFFF")
            divider(f, cx, yy + 63, 316)
            txt(f, lab, cx + 16, yy + 8, 280, 18, size=12, color="#3F4948")
            txt(f, val, cx + 16, yy + 28, 280, 26, size=16)
    banner(f, 592, 336, 640, 48, "Bella is allergic to chicken", "warn", "warning")
    chip(f, 592, 400, 80, "Bowl", False, 32, check=False)
    chip(f, 680, 400, 120, "Kibble scoop", False, 32, check=False)
    txt(f, "Add a spoon of warm water to the kibble.", 592, 448, 640, 32, size=14)
    rect(f, 592, 496, 320, 180, "#B2EFEC", arc=arc_pct(180, 12))
    ic(f, "image", 740, 574, 24, P)
    for k, d in enumerate("MTWTFSS"):
        cx = 932 + k * 44
        if k != 3:
            rect(f, cx, 504, 32, 32, P, arc=50, value=d, size=12, color="#FFFFFF", bold=True)
        else:
            rect(f, cx, 504, 32, 32, "none", "#3F4948", arc=50, value=d, size=12, color="#3F4948")
    button(f, "filled", "Mark as completed", 1032, 712, 200, 48)
    note(pg, 120, 3, "Completing a task (checkbox or swipe right) updates both panes. \u00b7 Deleting the selected task selects the next row.")


def page12():
    pg = Page("12 - Tablet Wireframes", 1520, 3000)
    page_header(pg, 12, "12 \u2014 Tablet Wireframes (expanded width, 1280 \u00d7 800 landscape)",
                "Navigation Rail \u00b7 two-pane layouts \u00b7 same colours and type as phone hi-fi")
    t1(pg)
    t2(pg)
    t3(pg)
    return pg


if __name__ == "__main__":
    import devtest
    devtest.run([page12])
