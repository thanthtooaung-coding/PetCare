"""Pages 10 (low-fi phone wireframes) and 11 (hi-fi phone wireframes + dialogs & sheets)."""
from lib import *
from ui import *
import ui
import wf
from wf_parse import parse

P, D, W, B = "#00696B", "#BA1A1A", "#FFFFFF", "#9A4600"

DIALOGS = [  # id, x, y, icon, title, body, left (label, x, w), right (label, x, w), right colour
    ("D01", 80, 7480, "delete", "Delete Bella?", "This also deletes Bella's feeding schedules, medical records, grooming tasks, routines and reminders. This can't be undone.",
     ("Cancel", 160, 72), ("Delete", 240, 72), D),
    ("D02", 520, 7480, "delete", "Delete schedule?", "'Dry kibble \u2014 salmon' and its reminders will be removed.", ("Cancel", 160, 72), ("Delete", 240, 72), D),
    ("D03", 960, 7480, "delete", "Delete record?", "'Rabies vaccination (12 Dec)' will be removed. This can't be undone.", ("Cancel", 160, 72), ("Delete", 240, 72), D),
    ("D04", 1400, 7480, "delete", "Delete grooming task?", "'Nail trimming' and its reminders will be removed.", ("Cancel", 160, 72), ("Delete", 240, 72), D),
    ("D05", 1840, 7480, "delete", "Delete routine?", "'Bella's daily care' will be removed from future checklists. Past history is kept.", ("Cancel", 160, 72), ("Delete", 240, 72), D),
    ("D06", 2280, 7480, "delete", "Delete task?", "'Evening walk' will be removed from Bella's routine. Past history is kept.", ("Cancel", 160, 72), ("Delete", 240, 72), D),
    ("D07", 80, 8040, "restart_alt", "Reset today's checklist?", "3 completed tasks will be marked as pending. Your tasks and history won't be deleted.", ("Cancel", 168, 72), ("Reset", 248, 64), D),
    ("D08", 520, 8040, None, "Discard changes?", "Your changes won't be saved.", ("Keep editing", 120, 104), ("Discard", 232, 80), D),
    ("D10", 1400, 8040, "logout", "Log out of PetCare?", "Your pets and records stay saved on this phone.", ("Cancel", 152, 72), ("Log out", 232, 80), D),
    ("D11", 1840, 8040, "notifications", "Allow reminders?", "PetCare needs permission to remind you about feeding, medicine and care tasks.", ("Not now", 160, 80), ("Allow", 248, 64), P),
    ("D12", 2280, 8040, "photo_camera", "Camera access is off", "Allow camera access in Settings to take a pet photo, or choose one from your gallery.", ("Cancel", 112, 72), ("Open settings", 192, 120), P),
]


def scrim_card(pg, id_, x, y, label):
    pg.swimlane("", "container=1;collapsible=0;rounded=0;whiteSpace=wrap;html=1;fillColor=#000000;strokeColor=none;opacity=32;", x, y, 360, 480, id=f"card_{id_}")
    text(pg, label, x, y - 32, 360, 24, size=16, bold=True, id=f"lab_{id_}")
    return Fr(pg, f"card_{id_}", 360, 480, HF, x, y)


def dialog(pg, d):
    id_, x, y, icon_name, title, body, left, right, rcol = d
    f = scrim_card(pg, id_, x, y, f"{id_} \u2014 {title}")
    d01 = id_ == "D01"
    sy, sh = (104, 272) if d01 else (120, 240)
    iy, ty, by_, bh_, btn_y = (128, 160, 200, 104, 336) if d01 else (144, 176, 216, 72, 304)
    rect(f, 24, sy, 312, sh, "#E5E9E8", arc=arc_pct(min(312, sh), 28 if False else 28))
    if icon_name:
        if id_ == "D07":
            rect(f, 160, 136, 40, 40, "#FFDBC8", arc=50)
            ic(f, icon_name, 168, 144, 24, B)
        else:
            ic(f, icon_name, 168, iy, 24, D if icon_name == "delete" else P)
    tsize = 22 if len(title) * 11.2 <= 264 else 20
    txt(f, title, 48, ty, 264, 32, size=tsize, align="center")
    txt(f, body, 48, by_, 264, bh_, size=14, color="#3F4948", align="center", valign="top")
    txt(f, left[0], left[1], btn_y, left[2], 40, size=14, bold=True, color=P, align="center")
    txt(f, right[0], right[1], btn_y, right[2], 40, size=14, bold=True, color=rcol, align="center")


def picker(pg):
    f = scrim_card(pg, "D09", 960, 8040, "D09 \u2014 Date & time picker")
    rect(f, 24, 24, 312, 300, "#E5E9E8", arc=arc_pct(300, 28))
    txt(f, "Select date", 48, 40, 200, 16, size=12, color="#3F4948")
    txt(f, "Sat, 19 Dec", 48, 60, 240, 40, size=28)
    txt(f, "December 2026", 48, 112, 140, 24, size=14, bold=True)
    txt(f, "\u2039", 232, 112, 28, 24, size=20, align="center")
    txt(f, "\u203a", 270, 112, 28, 24, size=20, align="center")
    for k, dname in enumerate("SMTWTFS"):
        txt(f, dname, 48 + k * 36, 136, 36, 16, size=12, color="#3F4948", align="center")
    # December 2026 starts on a Tuesday (Sunday-first grid)
    for n in range(1, 32):
        idx = n + 1
        r_, c_ = divmod(idx, 7)
        cx, cy = 48 + c_ * 36, 152 + r_ * 24
        if n == 19:
            rect(f, cx + 2, cy, 32, 24, P, arc=50, value="19", size=12, color=W, bold=True)
        else:
            txt(f, str(n), cx, cy, 36, 24, size=12, align="center")
    txt(f, "Cancel", 200, 284, 56, 32, size=14, bold=True, color=P, align="center")
    txt(f, "OK", 264, 284, 56, 32, size=14, bold=True, color=P, align="center")
    rect(f, 24, 336, 312, 128, "#E5E9E8", arc=arc_pct(128, 28))
    txt(f, "Select time", 48, 348, 200, 16, size=12, color="#3F4948")
    rect(f, 64, 372, 96, 56, "#B2EFEC", arc=arc_pct(56, 12), value="10", size=28, color="#002020")
    txt(f, ":", 160, 372, 24, 56, size=28, align="center")
    rect(f, 184, 372, 96, 56, "#EBEFEE", arc=arc_pct(56, 12), value="00", size=28)
    txt(f, "OK", 264, 432, 56, 24, size=14, bold=True, color=P, align="center")


def photo_sheet(pg):
    f = scrim_card(pg, "B02", 2720, 7480, "B02 \u2014 Photo source sheet")
    ui.sheet if False else None
    wf.sheet(f, 0, 232, 360, 248, "#F1F4F3")
    rect(f, 164, 244, 32, 4, "#6F7979", arc=50)
    txt(f, "Pet photo", 16, 254, 328, 28, size=16, bold=True)
    rows = [("photo_camera", "Take photo", None), ("image", "Choose from gallery", None), ("delete", "Remove photo", D), (None, "Cancel", None)]
    for k, (i_, t_, col) in enumerate(rows):
        yy = 288 + k * 48
        if i_:
            ic(f, i_, 16, yy + 12, 24, col or "#3F4948")
        txt(f, t_, 56 if i_ else 16, yy, 280, 48, size=16, color=col, bold=(i_ is None), extra="")


def build_wire_pages():
    frames = parse()
    pages = []
    for mode, num, name, size, title, sub in (
        ("lf", 10, "10 - Low-Fidelity Wireframes", (3200, 7400), "10 \u2014 Low-Fidelity Wireframes (S01\u2013S24)",
         "Layout only: grey boxes, real labels. All 24 screens plus variants and the two sheets (B01, B03). Positions follow the design docs; numbered callouts list tap targets and their destinations."),
        ("hf", 11, "11 - High-Fidelity Phone Wireframes", (3200, 8640), "11 \u2014 High-Fidelity Phone Wireframes (Material Design 3)",
         "Same positions as page 10, styled with the PetCare palette and sample data (Bella, Max, Luna). Row 6 holds the dialogs (D01\u2013D12) and the photo sheet (B02).")):
        pg = Page(name, *size)
        page_header(pg, num, title, sub, line_y=116)
        wf.build_wire_page(pg, mode, frames)
        if mode == "hf":
            text(pg, "Dialogs & sheets", 80, 7400, 700, 36, size=24, bold=True, id="sec_dialogs")
            for d in DIALOGS:
                dialog(pg, d)
            picker(pg)
            photo_sheet(pg)
        pages.append(pg)
    return pages


if __name__ == "__main__":
    import devtest
    from devtest import OUT
    doc = Doc()
    for pg in build_wire_pages():
        doc.add(pg)
        print(pg.name, len(pg.cells))
    open(OUT + "/wire.drawio", "w", encoding="utf8").write(doc.xml())

