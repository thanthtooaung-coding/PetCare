"""Wireframe renderer: draws the frames parsed from walkthrough-10 in low-fi (page 10) or hi-fi (page 11)."""
import re, math
from lib import *
from ui import *
import ui
from wf_parse import parse

COL_X = [80, 520, 960, 1400, 1840, 2280, 2720]
ROWS = [("Authentication", 200), ("Home & Pets", 1480), ("Pet care management", 3200),
        ("Checklist & delegation", 4520), ("Alerts, profile, settings", 5840)]

PETS = [("Bella", "Dog \u00b7 Golden Retriever \u00b7 3 yrs", "2 pending"), ("Max", "Dog \u00b7 Beagle \u00b7 5 yrs", "1 pending"),
        ("Luna", "Cat \u00b7 Siamese \u00b7 2 yrs", None), ("Kiwi", "Bird \u00b7 Cockatiel \u00b7 1 yr", None),
        ("Nemo", "Fish \u00b7 Goldfish \u00b7 1 yr", None)]
TASKS = [("Morning walk", "07:00 \u00b7 Exercise \u00b7 Bella", True, "directions_walk"),
         ("Breakfast \u2014 200 g kibble", "08:00 \u00b7 Feeding \u00b7 Bella", False, "restaurant"),
         ("Brush teeth", "09:00 \u00b7 Hygiene \u00b7 Max", False, "brush"),
         ("Give Apoquel", "09:00 \u00b7 Medication \u00b7 Bella", True, "medication")]
TODAY3 = [("Morning walk", "07:00 \u00b7 Bella", True, "directions_walk"), ("Breakfast \u2014 200 g kibble", "08:00 \u00b7 Bella", False, "restaurant"),
          ("Give Apoquel", "09:00 \u00b7 Bella", True, "medication")]
WEEKLY = [("Bath time", "Sat 10:00 \u00b7 Bella", False, "shower"), ("Nail trimming", "Sun 09:00 \u00b7 Max", False, "content_cut"),
          ("Ear cleaning", "Mon 18:00 \u00b7 Luna", False, "brush"), ("Weigh-in", "Wed 08:00 \u00b7 Bella", False, "info")]
REMINDERS = [("Dinner time for Bella", "Today 18:00", True, "restaurant"), ("Apoquel \u2013 Bella", "Today 21:00", False, "medication"),
             ("Rabies booster \u2013 Max", "3 Jan", False, "vaccines"), ("Nail trimming \u2013 Max", "4 Jan 09:00", False, "content_cut"),
             ("Vet visit \u2013 Luna", "5 Jan 14:00", False, "medical_services")]
INFO = {"Diet": "Dry kibble twice a day", "Allergies": "Chicken", "Toys": "Rope toy, tennis ball", "Notes": "Afraid of thunder",
        "Date given": "12 Dec 2026", "Next due": "12 Dec 2027", "Batch": "RB-2291", "Clinic": "Paws & Claws Vet",
        "Pet": "Bella", "Routine": "Bella's daily care", "Category": "Feeding", "Schedule": "Daily \u00b7 08:00"}
FIELD_ERR = {("S04", "Confirm password"): "Passwords do not match", ("S08", "Name *"): "Enter a name"}
S09_VALUES = {"Name *": "Bella", "Pet type *": "Dog", "Breed": "Golden Retriever", "Birth date": "12 Mar 2023", "Weight (kg)": "28",
              "Dietary preferences": "Dry kibble twice a day", "Allergies": "Chicken", "Favourite toys": "Rope toy",
              "Notes (0/500)": "Afraid of thunder"}
ICON_FOR = {"mail": "mail", "lock": "lock", "eye": "visibility", "call": "call", "contacts": "contacts", "search": "search"}


def q(s):
    return re.findall(r'"([^"]+)"', s)


def qwide(s):
    i, j = s.find('"'), s.rfind('"')
    return s[i + 1:j] if i >= 0 and j > i else ""


def num_of(build, default):
    m = re.search(r"(?<![\d\u00d7])(\d{2})(?: pt)?\b", build)
    return int(m.group(1)) if m else default


def circ(n):
    return chr(0x2460 + n - 1) if n <= 20 else f"({n})"


# ------------------------------------------------------------------ component drawing
class Ctx:
    def __init__(self, fr, frames_by_key, values=False):
        self.fr, self.by, self.values = fr, frames_by_key, values
        self.n = 0
        self.lines = []


def shorten(s, n=40):
    s = re.sub(r"\s*\([^)]*\)", "", s)
    s = re.sub(r"\s*\u00d7\d+$", "", s)
    return s if len(s) <= n else s[: n - 1] + "\u2026"


def sheet(f, x, y, w, h, fill):
    rect(f, x, y, w, min(80, h), fill, arc=arc_pct(min(w, 80), 28))
    if h > 40:
        rect(f, x, y + 40, w, h - 40, fill)


def draw_row(f, ctx, r):
    comp, x, y, w, h, build, dest = r["comp"], r["x"], r["y"], r["w"], r["h"], r["build"], r["dest"]
    c = comp.lower()
    T = f.T
    key = ctx.fr["key"]
    Q = q(comp)
    lf = f.lf
    # ------------------------------------------------------------- special composites
    if c.startswith("copy all s08"):
        s08 = ctx.by["S08"]
        for rr in s08["rows"]:
            if rr["n"] in (1, 2, 17, 18):
                continue
            draw_row(f, Ctx(ctx.fr, ctx.by, values=True), rr)
        return
    if c.startswith(("photo picker", "avatar circle", "photo circle")):
        d = min(w, h)
        cx = x + (w - d) / 2
        rect(f, cx, y, d, d, T["box"] if lf else T["img"], T["frame_stroke"], arc=50)
        if "photo picker" in c:
            ic(f, "photo_camera", cx + d / 2 - 12, y + d / 2 - 12, 24, T["icon"])
        elif key.startswith("S09") or "photo circle" in c:
            paw(f.pg, cx + d * 0.3, y + d * 0.3, d * 0.4, T["ind"] if not lf else T["icon"], parent=f.id) if not lf else txt(f, "\u2740", cx, y, d, d, size=32, align="center", color=T["text2"])
            rect(f, x + 64, y + 64, 32, 32, T["btn"] if not lf else T["box"], T["frame_stroke"] if lf else "#FFFFFF", arc=50, sw=2)
            ic(f, "edit", x + 72, y + 72, 16, T["btn_text"] if not lf else T["icon"])
        else:
            avatar(f, cx, y, d, "A")
            rect(f, cx + d - 32, y + d - 32, 32, 32, T["btn"] if not lf else T["box"], T["frame_stroke"] if lf else "#FFFFFF", arc=50, sw=2)
            ic(f, "edit", cx + d - 24, y + d - 24, 16, T["btn_text"] if not lf else T["icon"])
        return
    if c.startswith(("logo placeholder", "illustration placeholder", "reference image")):
        if key == "S01":
            if lf:
                placeholder(f, x, y, w, h, "logo")
            else:
                rect(f, x, y, w, h, "#FFFFFF", arc=arc_pct(w, 28), op=20)
                paw(f.pg, x + w * 0.2, y + w * 0.2, w * 0.6, "#FFFFFF", parent=f.id)
        elif "logo" in c:
            if lf:
                placeholder(f, x, y, w, h, "logo")
            else:
                rect(f, x, y, w, h, T["img"], arc=arc_pct(w, 16))
                paw(f.pg, x + w * 0.2, y + w * 0.2, w * 0.6, T["ind"], parent=f.id)
        elif "illustration" in c:
            if lf:
                placeholder(f, x, y, w, h, "illustration")
            else:
                rect(f, x - 20, y - 8, 320, 260, "#F6EBD9", arc=50) if False else None
                rect(f, x, y, w, h, T["img"], arc=arc_pct(min(w, h), 24))
                paw(f.pg, x + w / 2 - 56, y + h / 2 - 56, 112, T["ind"], parent=f.id)
        else:
            if lf:
                placeholder(f, x, y, w, h, "reference image")
            else:
                rect(f, x, y, w, h, T["img"], arc=arc_pct(min(w, h), 12))
                ic(f, "image", x + w / 2 - 24, y + h / 2 - 24, 48, T["ind"])
        return
    if c.startswith("progress indicator"):
        f.v("", f"shape=mxgraph.basic.arc;html=1;fillColor=none;strokeColor={'#FFFFFF' if (not lf and key == 'S01') else T['ind']};strokeWidth=4;startAngle=0.1;endAngle=0.85;",
            x, y, w, h)
        f.v("", f"ellipse;html=1;fillColor=none;strokeColor={'#FFFFFF' if (not lf and key == 'S01') else T['track']};strokeWidth=4;opacity=25;", x, y, w, h)
        return
    # ------------------------------------------------------------- bars / sheets
    if c.startswith("bottom bar"):
        rect(f, x, y, w, h, "#FFFFFF" if not lf else "#FFFFFF", kind="chrome")
        rect(f, x, y, w, 1, T["divider"] if not lf else "#9E9E9E", kind="chrome")
        return
    if c.startswith("scrim"):
        rect(f, x, y, w, h, T["scrim"], op=T["scrim_op"], kind="chrome")
        return
    if c.startswith("sheet"):
        sheet(f, x, y, w, h, T["sheet"])
        return
    if c.startswith("drag handle"):
        rect(f, x, y, w, h, T["frame_stroke"] if lf else T["outline_hf"] if False else "#6F7979" if not lf else "#9E9E9E", arc=50)
        return
    # ------------------------------------------------------------- buttons
    m = re.match(r"(filled|outlined|tonal|text|danger text) button", c)
    if m:
        kind = m.group(1)
        label = Q[0] if Q else comp
        disabled = "disabled" in label
        label = re.sub(r"\s*\(.*\)", "", label)
        if "send via sms" in c.lower() and not lf:
            label = "\u27a4  Send via SMS"
        if "danger" in c.lower() or build.lower().startswith("red text"):
            ic(f, "delete", x + w / 2 - 70, y + (h - 24) / 2, 24, T["danger"])
            txt(f, label, x + w / 2 - 38, y, 120, h, size=14, bold=True, color=T["danger"], under=lf)
            return
        if disabled:
            rect(f, x, y, w, h, "#E1E3E2" if not lf else "#E0E0E0", arc=50, value=label, size=14, color="#8A9090" if not lf else "#9E9E9E", bold=True)
            return
        bh = h
        by = y
        button(f, kind, label, x, by, w, bh)
        return
    if c.startswith("danger text button"):
        return
    # ------------------------------------------------------------- fields
    m = re.match(r"(text field|password field|date field|time field|dropdown|multi-line field)", c)
    if m:
        kind = m.group(1)
        lab = qwide(comp)
        left = right = None
        pre = comp[: comp.find('"')] if '"' in comp else ""
        for kw, nm in (("mail", "mail"), ("lock", "lock"), ("call", "call")):
            if re.search(kw + r" (icon )?left", pre):
                left = nm
        for kw, nm in (("eye", "visibility"), ("contacts", "contacts")):
            if re.search(kw + r" (icon )?right", pre):
                right = nm
        if kind == "dropdown":
            right = "arrow_drop_down"
        if kind == "date field":
            right = "calendar_today"
        if kind == "time field":
            right = "schedule"
        helper = None
        mm = re.search(r'helper "([^"]+)"', comp)
        if mm:
            helper = mm.group(1)
            lab = re.sub(r',? helper.*$', "", lab).strip()
            lab = lab.rstrip(",")
            lab = re.sub(r"\(read-only$", "(read-only)", lab)
        chip_inside = None
        if kind == "dropdown" and "date chip" in comp:
            lab = lab.split(" + ")[0]
            chip_inside = "Today \u25be"
        warn_icon = "(warning icon)" in lab
        lab = re.sub(r"\s*\((warning icon|avatar \+ Bella|icons)\)", "", lab)
        value = None
        if ctx.values:
            value = S09_VALUES.get(lab)
        if key == "S23-edit" and not lf:
            value = {"Full name": "Alex Perera", "Phone": "+94 77 123 4567", "Email (read-only)": "alex@email.com"}.get(lab)
        if "(avatar + Bella)" in comp and not lf:
            value = "Bella"
        state = "normal"
        msg = None
        if (key, lab) in FIELD_ERR:
            state, msg = "error", FIELD_ERR[(key, lab)]
        multi = kind == "multi-line field"
        if multi and key == "S21":
            value = "Hi Sam, here's Bella's checklist for Sat, 19 Dec:\n\u2610 07:00 Morning walk\n\u2610 08:00 Breakfast \u2014 200 g kibble\n\u2610 09:00 Give Apoquel"
        if warn_icon:
            right = "warning"
        field(f, x, y, w, h, lab, value, left, right, state, multi, msg, helper)
        if chip_inside:
            rect(f, x + w - 96, y + 12, 64, 32, T["chip_sel"], arc=25, value=chip_inside, size=12, color=T["chip_sel_text"])
        return
    # ------------------------------------------------------------- checkboxes & switches
    if c.startswith("checkbox"):
        lab = Q[0] if Q else comp
        checkbox(f, x, y + (h - 18) / 2, False)
        txt(f, lab, x + 28, y, w - 28, h, size=14)
        return
    if c.startswith("switch row"):
        names = []
        if c.startswith("switch rows"):
            body = comp.split(":", 1)[1]
            body = re.sub(r"\s*\u00d7\d+$", "", body)
            names = [n.strip() for n in body.split(" \u00b7 ")]
            rh = h / len(names)
            for k, nm in enumerate(names):
                on = True
                nm2 = re.sub(r"\s*\((master|ON)\)", "", nm)
                yy = y + k * rh
                rect(f, x, yy, w, rh, "#FFFFFF")
                divider(f, x, yy + rh - 1, w)
                txt(f, nm2, x + 16, yy, w - 100, rh, size=16 if not lf else 14, bold="(master)" in nm)
                switch(f, x + w - 68, yy + (rh - 32) / 2, on)
            return
        lab = Q[0] if Q else comp
        title, sub = (lab.split(" / ", 1) + [None])[:2] if " / " in lab else (lab, None)
        rect(f, x, y, w, h, T["card"] if lf else "#FFFFFF")
        if not lf:
            divider(f, x, y + h - 1, w)
        if sub:
            txt(f, title, x + 16, y + 8, w - 100, 24, size=16, bold=lf)
            txt(f, sub, x + 16, y + 32, w - 100, 32, size=12, color=T["text2"])
        else:
            txt(f, title, x + 16, y, w - 100, h, size=16 if not lf else 14)
        switch(f, x + w - 68, y + (h - 32) / 2, True)
        return
    # ------------------------------------------------------------- segmented / chips
    if "segmented" in c and not c.startswith("segmented daily \u00b7 weekly +"):
        si = c.index("segmented")
        pre = comp[:si].split(":")[0] if ":" in comp[:si] else None
        body = comp[si + len("segmented"):].strip().lstrip(":").strip()
        body = re.sub(r"\s*\u00d7\d+$", "", body)
        opts = [o.strip() for o in body.split(" \u00b7 ")]
        sel = 0
        mm = re.search(r"(.+?) selected", build)
        if mm:
            for k, o in enumerate(opts):
                if o.startswith(mm.group(1).strip()):
                    sel = k
        if pre and "shake" in pre.lower():
            sel = 1
        if pre and "times per day" in pre.lower():
            sel = 1
        if pre:
            label = re.sub(r" \*$", " *", pre)
            txt(f, label, x, y, w, 16, size=12, color=T["text2"])
            segmented(f, x, y + h - 40, w, 40, opts, sel)
        else:
            segmented(f, x, y, w, min(h, 40) if h > 40 else h, opts, sel)
        return
    if c.startswith("segmented daily \u00b7 weekly +"):
        segmented(f, x, y, w, 40, ["Daily", "Weekly"], 0)
        for k, d in enumerate("MTWTFSS"):
            chip(f, x + k * 48, y + 48, 40, d, False, 32, dashed_ := False) if False else rect(
                f, x + k * 48, y + 48, 40, 32, "none", T["frame_stroke"], arc=50, dashed=True, value=d, size=12, color=T["text2"])
        return
    if re.match(r"(filter chips|pet chips|record type chips|share type chips|type chips|time chips|dose time chips|weekday chips|supplies)", c):
        draw_chips(f, ctx, r)
        return
    if c.startswith(("status chip", "type chip", "assist chip", "pet chip ")):
        lab = Q[0] if Q else comp
        if c.startswith("pet chip "):
            rect(f, x, y, w, 32, "none", T["chip_stroke"], arc=50)
            avatar(f, x + 4, y + 4, 24, "B")
            txt(f, lab, x + 36, y, w - 40, 32, size=14 if not lf else 12)
        else:
            chip(f, x, y, w, lab, c.startswith(("type", "status")), h=32, check=False)
        return
    # ------------------------------------------------------------- headers / labels
    if c.startswith("section header"):
        lab = Q[0] if Q else comp
        txt(f, lab, x, y, w - 100, h, size=16, bold=True)
        act = q(dest)
        if act:
            txt(f, act[0], x + w - 100, y, 100, h, size=14, bold=True, color=T["link"], align="right", under=lf)
        elif "select all" in dest.lower():
            txt(f, "Select all", x + w - 100, y, 76, h, size=14, bold=True, color=T["link"], align="right")
            checkbox(f, x + w - 18, y + (h - 18) / 2, False)
        return
    if c.startswith(("section label", "month header", "group header")):
        lab = Q[0] if Q else comp
        grey = "grey" in build and "bold" not in build
        mm = lab.split(" (")[0]
        txt(f, mm, x, y, w, h, size=14, bold=not grey, color=T["text2"] if grey else None)
        return
    # ------------------------------------------------------------- text items
    if c.startswith(("text \"", "title \"", "subtitle", "body \"", "date line", "footer", "counter", "info \"", "helper",
                     "summary", "note \"", "notes", "task name", "name \"")):
        draw_text(f, ctx, r)
        return
    # ------------------------------------------------------------- cards and lists
    if c.startswith("progress card"):
        card(f, x, y, w, h, "card_progress", 12)
        ring(f, x + 16, y + 20, 72, 60, "60%", 16)
        txt(f, "3 of 5 tasks done today", x + 104, y + 20, w - 112, 28, size=16, bold=True)
        txt(f, "View checklist", x + 104, y + 56, 128, 40, size=14, bold=True, color=T["link"], under=lf)
        return
    if c.startswith("stat card"):
        lab = Q[0] if Q else "Today 5"
        name, number = lab.rsplit(" ", 1)
        card(f, x, y, w, h, "card", 12)
        ic(f, {"Today": "event", "Done": "task_alt", "Pending": "pending_actions"}.get(name, "info"), x + 12, y + 8, 24, T["icon"])
        txt(f, number, x + 12, y + 32, 60, 30, size=24, bold=True)
        txt(f, name, x + 12, y + 62, w - 16, 18, size=12, color=T["text2"])
        return
    if c.startswith("pet cards"):
        names = ["Bella", "Max", "Luna"]
        for k in range(3):
            cx = x + k * 132
            if cx >= f.w - 12:
                break
            ww = min(120, f.w - cx)
            if k < 2:
                card(f, cx, y, ww, h, "card_pet", 12)
                avatar(f, cx + 12, y + 12, 56)
                txt(f, PETS[k][0], cx + 12, y + 76, ww - 16, 24, size=16, bold=True)
                txt(f, PETS[k][1].split(" \u00b7 ")[0] + " \u00b7 " + PETS[k][1].split(" \u00b7 ")[-1], cx + 12, y + 100, ww - 16, 20, size=12, color=T["text2"])
            else:
                rect(f, cx, y, ww, h, "none", T["outline_hf"] if False else ("#6F7979" if not lf else "#9E9E9E"), arc=arc_pct(ww, 12), dashed=True)
                txt(f, "+ Add pet", cx + 8, y + h / 2 - 12, ww - 12, 24, size=14, bold=True, color=T["link"])
        return
    if c.startswith("task rows") or c.startswith("weekly task rows"):
        data = WEEKLY if c.startswith("weekly") else (TASKS if h >= 288 else TODAY3)
        n = re.search(r"\u00d7(\d)", comp)
        n = int(n.group(1)) if n else len(data)
        for k in range(n):
            t, s, d, i_ = data[k % len(data)]
            row_task(f, x, y + k * 72, w, t, s, d, 72, i_)
        return
    if c.startswith("pet list items"):
        for k in range(5):
            row_pet(f, x, y + k * 72, w, PETS[k][0], PETS[k][1], PETS[k][2])
        return
    if c.startswith("reminder items"):
        n = int(re.search(r"\u00d7(\d)", comp).group(1))
        start = 1 if key == "S22" and r["y"] > 400 else 0
        if key == "S22" and r["y"] > 400:
            start = 2
        for k in range(n):
            t, s, un, i_ = REMINDERS[(start + k) % 5]
            row_reminder(f, x, y + k * 72, w, t, s, unread=(un and k == 0 and start == 0), icon_name=i_)
        return
    if c.startswith("feed rows"):
        FEEDS = [("08:00", "Dry kibble \u2014 salmon", "200 g", True, "Fed at 08:02"), ("13:00", "Wet food", "100 g", True, "Fed at 13:05"),
                 ("18:00", "Dry kibble \u2014 salmon", "200 g", False, "")]
        for k, (tm, nm, amt, done, note) in enumerate(FEEDS):
            yy = y + k * 72
            rect(f, x, yy, w, 72, T["done_row"] if (done and not lf) else "#FFFFFF", op=60 if (done and not lf) else None)
            divider(f, x, yy + 71, w)
            txt(f, tm, x + 8, yy, 56, 72, size=16, bold=True)
            txt(f, nm, x + 64, yy + 10, w - 130, 24, size=16, strike=done)
            txt(f, note if done else amt, x + 64, yy + 38, w - 130, 22, size=14, color=T["text2"])
            checkbox(f, x + w - 40, yy + 27, done)
        return
    if c.startswith("schedule cards"):
        S = [("Dry kibble \u2014 salmon", "200 g \u00b7 08:00, 18:00 \u00b7 Daily", "notifications_active"),
             ("Wet food", "100 g \u00b7 13:00 \u00b7 Daily", "notifications_off")]
        for k, (nm, sub, ic_) in enumerate(S):
            yy = y + k * 96
            card(f, x, yy, w, 88, "card", 12, stroke=T["frame_stroke"] if lf else None)
            txt(f, nm, x + 16, yy + 12, w - 100, 26, size=16, bold=True)
            txt(f, sub, x + 16, yy + 44, w - 100, 24, size=14, color=T["text2"])
            ic(f, ic_, x + w - 80, yy + 32, 24, T["icon"])
            txt(f, "\u22ee", x + w - 40, yy + 32, 32, 24, size=20, color=T["icon"], align="center")
        return
    if c.startswith("timeline items"):
        TL = [("12 Dec", "Apoquel 16 mg", "Medication", "1 tablet daily \u00b7 until 31 Dec"), ("5 Dec", "Rabies vaccination", "Vaccination", "Next due 12 Dec 2027"),
              ("20 Nov", "Annual check-up", "Vet visit", "Dr. Silva \u00b7 all clear"), ("2 Nov", "Flea treatment", "Medication", "1 dose monthly")]
        rect(f, x + 11, y + 12, 2, 4 * 88 - 24, T["divider"] if not lf else "#9E9E9E")
        for k, (dt, nm, ty, sub) in enumerate(TL):
            yy = y + k * 88
            rect(f, x + 4, yy + 8, 16, 16, T["dot"] if not lf else "#616161", arc=50)
            txt(f, dt, x + 36, yy + 4, 80, 20, size=12, color=T["text2"])
            txt(f, nm, x + 36, yy + 24, w - 150, 24, size=16, bold=True)
            txt(f, sub, x + 36, yy + 50, w - 44, 20, size=12, color=T["text2"])
            chip(f, x + w - 104, yy + 2, 100, ty, False, 24, check=False)
        return
    if c.startswith("grooming cards"):
        later = "no mark done" in c
        G = [("Nail trimming", "Every 2 weeks \u00b7 Last: 7 Dec", "Due today"), ("Bathing", "Every 4 weeks \u00b7 Last: 28 Nov", "Tomorrow")]
        if later:
            G = [("Hair brushing", "Every week \u00b7 Last: 14 Dec", "In 3 days"), ("Ear cleaning", "Every month \u00b7 Last: 1 Dec", "In 12 days")]
        for k, (nm, sub, st) in enumerate(G):
            yy = y + k * 112
            card(f, x, yy, w, 104, "card", 12, stroke=T["frame_stroke"] if lf else None)
            ic(f, "content_cut" if k == 0 else "shower", x + 16, yy + 12, 24, T["icon"])
            txt(f, nm, x + 52, yy + 10, w - 170, 26, size=16, bold=True)
            txt(f, sub, x + 52, yy + 38, w - 64, 22, size=14, color=T["text2"])
            chip(f, x + w - 104, yy + 10, 92, st, False, 28, check=False, tone="warn" if (k == 0 and not later) else None)
            if not later:
                txt(f, "Mark done", x + w - 112, yy + 62, 96, 36, size=14, bold=True, color=T["link"], align="right", under=lf)
        return
    if c.startswith("info rows"):
        body = comp.split(":", 1)[1] if ":" in comp else comp
        body = re.sub(r"\s*\u00d7\d+$", "", body)
        labs = [re.sub(r"\s*\(.*\)", "", b).strip() for b in body.split(" \u00b7 ")]
        red = "red" in comp
        for k, lb in enumerate(labs):
            yy = y + k * 64
            rect(f, x, yy, w, 64, "#FFFFFF")
            divider(f, x, yy + 63, w)
            warn = (lb == "Allergies")
            txt(f, lb, x + 16, yy + 8, w - 64, 18, size=12, color=T["danger"] if warn else T["text2"])
            txt(f, INFO.get(lb, lb), x + 16, yy + 28, w - 64, 26, size=16, color=T["danger"] if warn else None)
            if warn:
                ic(f, "warning", x + w - 40, yy + 20, 24, T["danger"])
        return
    if c.startswith("task mini-row"):
        n = int(re.search(r"\u00d7(\d)", comp).group(1))
        data = [("Morning walk", "07:00"), ("Breakfast", "08:00"), ("Evening walk", "18:00")] if "bath" not in c else [("Bath time", "Sat 10:00")]
        for k in range(n):
            nm, tm = data[k]
            yy = y + k * 56
            rect(f, x, yy, w, 56, "#FFFFFF")
            divider(f, x, yy + 55, w)
            ic(f, "directions_walk" if "walk" in nm else ("restaurant" if nm == "Breakfast" else "shower"), x + 8, yy + 16, 24, T["icon"])
            txt(f, nm, x + 44, yy + 6, 140, 24, size=14 if lf else 16)
            txt(f, tm, x + 44, yy + 30, 120, 20, size=12, color=T["text2"])
            ic(f, "edit", x + w - 80, yy + 16, 24, T["icon"])
            txt(f, "\u2715", x + w - 40, yy + 16, 32, 24, size=14, color=T["icon"], align="center")
        return
    if c.startswith("preview rows"):
        PR = [("07:00", "Morning walk", "directions_walk", None), ("08:00", "Breakfast \u2014 200 g kibble", "restaurant", "No chicken"),
              ("09:00", "Brush teeth", "brush", None)]
        if y > 400:
            PR = [("18:00", "Dinner", "restaurant", "No chicken"), ("20:00", "Evening walk", "directions_walk", None)]
        n = int(re.search(r"\u00d7(\d)", comp).group(1)) if re.search(r"\u00d7(\d)", comp) else len(PR)
        for k in range(min(n, len(PR))):
            tm, nm, ic_, sup = PR[k]
            yy = y + k * 64
            rect(f, x, yy, w, 64, "#FFFFFF")
            divider(f, x, yy + 63, w)
            txt(f, tm, x + 8, yy, 52, 64, size=14, bold=True)
            txt(f, nm, x + 64, yy + 6, w - 110, 24, size=14 if lf else 16)
            txt(f, "Bowl \u00b7 Kibble scoop" if "kibble" in nm else "Lead \u00b7 Treats" if "walk" in nm else "Toothbrush", x + 64, yy + 34, w - 200 if sup else w - 110, 20, size=12, color=T["text2"])
            if sup:
                chip(f, x + w - 124, yy + 34, 88, sup, False, 22, check=False, tone="warn" if not lf else None)
            ic(f, ic_, x + w - 32, yy + 20, 24, T["icon"])
        return
    if c.startswith("feature list"):
        FT = [("pets", "Profiles for every pet"), ("checklist", "Personalised care checklists"), ("notifications", "Reminders & SMS sharing")]
        for k, (i_, t_) in enumerate(FT):
            yy = y + k * 48
            ic(f, i_, x, yy + 12, 24, T["icon"] if lf else T["ind"])
            txt(f, t_, x + 40, yy, w - 40, 48, size=16)
            if lf:
                divider(f, x, yy + 47, w)
        return
    if c.startswith("item checkboxes"):
        IT = ["07:00 Morning walk", "08:00 Breakfast \u2014 200 g kibble", "09:00 Give Apoquel", "18:00 Dinner"]
        for k, t_ in enumerate(IT):
            yy = y + k * 56
            rect(f, x, yy, w, 56, "#FFFFFF")
            divider(f, x, yy + 55, w)
            checkbox(f, x + 8, yy + 19, k < 3)
            txt(f, t_, x + 44, yy, w - 52, 56, size=16 if not lf else 14)
        return
    if c.startswith("list row"):
        lab = Q[0]
        red = "red" in build.lower() or "(red)" in comp
        mp = {"Personal info": "person", "Settings": "settings", "Gesture guide": "swipe", "About PetCare": "info", "Log out": "logout"}
        sub = "Name, phone, email" if lab == "Personal info" else None
        row_text(f, x, y, w, h, lab, sub, mp.get(lab), chevron=not red, color=T["danger"] if red else None)
        return
    if c.startswith("rows "):
        for k, lab in enumerate(Q):
            yy = y + k * 56
            row_text(f, x, yy, w, 56, lab)
        return
    if c.startswith("week strip"):
        days = "MTWTFSS"
        done = [True, True, False, True, True, False, False]
        for k, d in enumerate(days):
            cx = x + k * 48
            today = k == 5
            if today:
                rect(f, cx - 2, y, 44, 64, T["chip_sel"], arc=25)
            txt(f, d, cx, y + 4, 40, 16, size=12, color=T["text2"], align="center")
            txt(f, str(14 + k), cx, y + 20, 40, 20, size=14, bold=today, align="center")
            if done[k]:
                rect(f, cx + 16, y + 46, 8, 8, T["dot"], arc=50)
            else:
                rect(f, cx + 16, y + 46, 8, 8, "none", T["text2"], arc=50)
        return
    if c.startswith("last 7 days"):
        done = [True, True, True, False, True, True, True]
        for k, d in enumerate("MTWTFSS"):
            cx = x + k * 48
            if done[k]:
                rect(f, cx + 4, y + 8, 32, 32, T["dot"] if not lf else "#616161", arc=50, value=d, size=12, color="#FFFFFF", bold=True)
            else:
                rect(f, cx + 4, y + 8, 32, 32, "none", T["text2"], arc=50, value=d, size=12, color=T["text2"])
        return
    if c.startswith("stats row"):
        for k, (n_, l_) in enumerate([("3", "pets"), ("2", "routines"), ("12", "tasks")]):
            cx = x + k * (w / 3)
            txt(f, n_, cx, y + 6, w / 3, 28, size=22, bold=True, align="center")
            txt(f, l_, cx, y + 36, w / 3, 20, size=12, color=T["text2"], align="center")
            if k:
                rect(f, cx, y + 8, 1, h - 16, T["divider"] if not lf else "#9E9E9E")
        return
    if c.startswith("strength bar"):
        cols = [T["danger"], "#9A4600", "#2E7D32"] if not lf else ["#616161"] * 3
        n_on = 3 if "3 segments" not in comp and "(3" not in comp else 2
        n_on = 2
        for k in range(3):
            fill = cols[k] if k < n_on else T["track"]
            rect(f, x + k * 112, y, 104, 4, fill, arc=50)
        if w >= 300 and "(" in comp or True:
            txt(f, "Medium", x, y + 4, 80, 14, size=12, color=T["text2"] if lf else "#9A4600")
        return
    if c.startswith("step indicator"):
        step = int(re.search(r"Step (\d)", comp).group(1))
        txt(f, f"Step {step} of 3", x, y, w, 16, size=12, color=T["text2"])
        for k in range(3):
            rect(f, x + k * 114, y + 20, 100, 4, T["ind"] if k < step else T["track"], arc=50)
        return
    if c.startswith("progress header"):
        txt(f, "Sat, 19 Dec", x, y, 160, 28, size=16, bold=True)
        txt(f, "3 of 5 done \u00b7 60%", x + w - 170, y, 170, 28, size=14, align="right", color=T["text2"])
        bar(f, x, y + 52 if False else y + 52, w, 60, 4)
        return
    if c.startswith("today strip"):
        card(f, x, y, w, h, "card", 12, stroke=T["frame_stroke"] if lf else None)
        txt(f, "Today: 2 of 4 tasks done", x + 16, y + 10, w - 56, 24, size=16)
        bar(f, x + 16, y + 44, w - 56, 50, 4)
        txt(f, "\u203a", x + w - 36, y, 24, h, size=22, color=T["icon"], align="center")
        return
    if c.startswith("search bar"):
        rect(f, x, y, w, h, T["box"] if lf else T["card"], arc=50)
        ic(f, "search", x + 16, y + 16, 24, T["icon"])
        txt(f, "Search pets", x + 56, y, w - 72, h, size=16, color=T["text2"])
        return
    if c.startswith("header card"):
        card(f, x, y, w, h, "card_pet", 12, stroke=T["frame_stroke"] if lf else None)
        avatar(f, x + 16, y + 12, 96)
        txt(f, "Bella", x + 128, y + 24, w - 144, 32, size=22, bold=True)
        txt(f, "Golden Retriever \u00b7 Dog", x + 128, y + 60, w - 144, 24, size=14, color=T["text2"])
        cx = x + 16
        for lab in ("3 yrs", "Female", "28 kg"):
            cw = chip_w(lab)
            chip(f, cx, y + 116, cw, lab, False, 28, check=False)
            cx += cw + 8
        return
    if c.startswith("tile "):
        nm = comp.split()[1]
        sub = Q[0] if Q else ""
        icn = {"Feeding": "restaurant", "Medical": "medical_services", "Grooming": "content_cut", "Routines": "checklist"}[nm]
        card(f, x, y, w, h, "card", 12, stroke=T["frame_stroke"] if lf else None)
        ic(f, icn, x + 16, y + 12, 24, T["icon"] if lf else T["ind"])
        txt(f, nm, x + 16, y + 40, w - 24, 26, size=16, bold=True)
        txt(f, sub, x + 16, y + 68, w - 24, 22, size=12, color=T["text2"])
        return
    if c.startswith("allergy banner") or c.startswith("personalised warning"):
        lab = Q[0]
        banner(f, x, y, w, h, lab, "warn", "warning")
        return
    if c.startswith("permission banner"):
        banner(f, x, y, w, h, "Reminders are off", "err", "notifications_off", "Turn on")
        return
    if c.startswith("personalisation banner"):
        banner(f, x, y, w, h, Q[0], "info", "auto_awesome")
        return
    if c.startswith("upcoming card"):
        card(f, x, y, w, h, "warn" if not lf else "card", 12, stroke=T["frame_stroke"] if lf else None)
        txt(f, "Upcoming", x + 16, y + 10, w - 32, 26, size=16, bold=True)
        for k, ln in enumerate(["Rabies booster \u2014 3 Jan 2027", "Apoquel refill \u2014 28 Dec"]):
            txt(f, ln, x + 16, y + 42 + k * 28, w - 32, 24, size=14, color=T["warn_text"] if not lf else T["text2"], bold=not lf)
        return
    if c.startswith("start date"):
        field(f, x, y, 156, 56, "Start date *", right="calendar_today")
        field(f, x + 172, y, 156, 56, "End date", right="calendar_today")
        return
    if c.startswith("reminder status row"):
        rect(f, x, y, w, h, "#FFFFFF")
        divider(f, x, y + h - 1, w)
        ic(f, "notifications_active", x + 16, y + (h - 24) / 2, 24, T["icon"] if lf else T["ind"])
        txt(f, Q[0], x + 56, y, w - 64, h, size=16 if not lf else 14)
        return
    if c.startswith("recipient card"):
        card(f, x, y, w, h, "card", 12, stroke=T["frame_stroke"] if lf else None)
        avatar(f, x + 16, y + 12, 40, "S")
        txt(f, "Sam", x + 72, y + 8, 160, 24, size=16, bold=True)
        txt(f, "+94 77 123 4567", x + 72, y + 34, 160, 22, size=14, color=T["text2"])
        txt(f, "Change", x + w - 88, y, 72, h, size=14, bold=True, color=T["link"], align="right", under=lf)
        return
    if c.startswith("card with question"):
        card(f, x, y, w, h, "card", 12, stroke=T["frame_stroke"] if lf else None)
        txt(f, "Security question", x + 16, y + 10, w - 32, 18, size=12, color=T["text2"])
        txt(f, Q[0], x + 16, y + 34, w - 32, 28, size=16)
        return
    if c.startswith("empty-state card") or c.startswith("empty state"):
        card(f, x, y, w, h, "card" if c.startswith("empty-state") else "none" if False else "card", 12, stroke=T["frame_stroke"] if lf else None) if c.startswith("empty-state") else None
        ill = 96
        ix = x + (w - ill) / 2
        if lf:
            placeholder(f, ix, y + 16, ill, ill, "illustration")
        else:
            rect(f, ix, y + 16, ill, ill, T["img"], arc=50)
            paw(f.pg, ix + 24, y + 40, 48, T["ind"], parent=f.id)
        if c.startswith("empty-state"):
            title, hint, btn = "Add your first pet", "Add a pet to start tracking care.", "Add pet"
            bw = 160
        else:
            title, hint, btn = "No pets yet", "Add your first pet to get started.", "Add your first pet"
            bw = 200
        txt(f, title, x + 8, y + 124, w - 16, 28, size=18 if lf else 20, bold=True, align="center")
        txt(f, hint, x + 8, y + 156, w - 16, 24, size=14, color=T["text2"], align="center")
        button(f, "filled", btn, x + (w - bw) / 2, y + (h - 56 - 12 if h >= 240 else y + 196 - y), bw, 40) if False else button(
            f, "filled", btn, x + (w - bw) / 2, y + 188, bw, 40)
        return
    # ------------------------------------------------------------- fallback: labelled grey box
    rect(f, x, y, w, h, T["box"], T["frame_stroke"], value=comp, size=12, color=T["text2"])


def draw_chips(f, ctx, r):
    comp, x, y, w, h, build = r["comp"], r["x"], r["y"], r["w"], r["h"], r["build"]
    c = comp.lower()
    T = f.T
    Q = q(comp)
    if c.startswith("share type chips"):
        labs = [s.strip() for s in comp.split(":", 1)[1].split(" \u00b7 ")]
        cw = (w - 8) / 2
        for k, lab in enumerate(labs):
            chip(f, x + (k % 2) * (cw + 8), y + (k // 2) * 40, cw, lab, k == 0, 32)
        return
    if c.startswith("type chips 2"):
        labs = [s.strip() for s in comp.split(":", 1)[1].split(" \u00b7 ")]
        for k, lab in enumerate(labs):
            cx = x + (k % 2) * 168
            cy = y + (k // 2) * 64
            if k == 0:
                rect(f, cx, cy, 160, 56, T["chip_sel"], arc=arc_pct(56, 16), value="\u2713 " + lab, size=14, color=T["chip_sel_text"], stroke=T["chip_stroke"] if f.lf else "none")
            else:
                rect(f, cx, cy, 160, 56, "none", T["chip_stroke"], arc=arc_pct(56, 16), value=lab, size=14, color=T["chip_text"])
        return
    if c.startswith("time chips"):
        chip(f, x, y, 92, Q[0], False, 32, check=False)
        chip(f, x + 100, y, 92, Q[1], False, 32, check=False)
        rect(f, x + 200, y, 112, 32, "none", T["chip_stroke"], arc=50, dashed=True, value="+ Add time", size=14 if not f.lf else 12, color=T["link"])
        return
    if c.startswith("dose time chips"):
        txt(f, "Dose times", x, y, w, 16, size=12, color=T["text2"])
        chip(f, x, y + 24, 92, "08:00 \u00d7", False, 32, check=False)
        chip(f, x + 100, y + 24, 92, "20:00 \u00d7", False, 32, check=False)
        return
    if c.startswith("weekday chips"):
        for k, d in enumerate("MTWTFSS"):
            chip(f, x + k * 48, y, 40, d, False, 32, check=False)
        return
    if c.startswith("supplies: chips"):
        chip(f, x, y, 80, "Bowl \u00d7", False, 32, check=False)
        chip(f, x + 88, y, 120, "Kibble scoop \u00d7", False, 32, check=False)
        field(f, x, y + 40, w, 48, "Add supply")
        return
    if c.startswith("supplies chips"):
        labs = [s.strip() for s in comp[len("Supplies chips"):].split(" \u00b7 ")]
        cx = x
        for lab in labs:
            cw = chip_w(lab)
            chip(f, cx, y, cw, lab, False, 32, check=False)
            cx += cw + 8
        return
    # filter / pet / record type chips: labels after "chips "
    assert "chips" in comp, comp
    body = comp.split("chips", 1)[1].strip().lstrip(":").strip()
    body = re.sub(r"\s*\u00d7\d+$", "", body)
    if not body:
        body = "All pets \u00b7 Bella \u00b7 Max \u00b7 Luna"
    labs = [s.strip() for s in body.split(" \u00b7 ")]
    sel = 0
    mm = re.search(r"\"([^\"]+)\" selected", build)
    if mm:
        sel = [k for k, l in enumerate(labs) if l.startswith(mm.group(1))][0]
    cy = y + (h - 32) / 2
    if c.startswith("record type"):
        # 4 labels in 328 px: fixed widths
        ws = [int(6.3 * len(l) + 24) for l in labs]
        gap = 8
        cx = x
        for k, l in enumerate(labs):
            chip(f, cx, cy, ws[k], l, k == sel, 32, check=False, size=12)
            cx += ws[k] + gap
        return
    chips_row(f, x, cy, labs, sel=(sel,), h=32, maxx=f.w, check=not f.lf)


def draw_text(f, ctx, r):
    comp, x, y, w, h, build = r["comp"], r["x"], r["y"], r["w"], r["h"], r["build"]
    T = f.T
    c = comp.lower()
    Q = q(comp)
    key = ctx.fr["key"]
    s = Q[0] if Q else ""
    size = num_of(build, 14)
    align = "center" if "entred" in build else ("right" if "ight-aligned" in build else "left")
    color = T["text2"] if ("grey" in build or c.startswith(("subtitle", "helper", "counter", "info"))) else None
    bold = False
    ital = False
    if key == "S01" and not f.lf:
        color = "#FFFFFF"
    if c.startswith("date line"):
        s = "Saturday, 19 December"
        color = T["text2"]
    elif c.startswith("subtitle (2"):
        s = "Track feeding, health and daily care for all your pets in one place."
        size = 16
        color = T["text2"]
    elif c.startswith("subtitle"):
        size = num_of(build, 14)
    elif c.startswith("name"):
        txt(f, "Alex Perera", x, y, w, 30, size=22, bold=True, align="center")
        txt(f, "alex@email.com", x, y + 32, w, 24, size=14, align="center", color=T["text2"])
        return
    elif c.startswith("notes"):
        s = "Add a spoon of warm water to the kibble."
    elif c.startswith("footer"):
        mm = re.match(r"(.*\?)\s*(.*)", s)
        if mm:
            s = f"{mm.group(1)} **{mm.group(2)}**"
        align = "center"
        color = T["text2"]
    elif c.startswith("info"):
        ic(f, "info", x, y + 2, 24, T["icon"])
        txt(f, s, x + 32, y, w - 32, h, size=12, color=T["text2"], valign="top")
        return
    elif c.startswith("note"):
        ital = True
        color = T["text2"]
    elif c.startswith("task name"):
        size = 24
        bold = not f.lf
    elif c.startswith("title"):
        bold = True
        size = num_of(build, 24)
    elif c.startswith("text") and size >= 28:
        bold = True
    elif c.startswith("body"):
        size = 14
    if not f.lf and key in ("S01",) and c.startswith("text"):
        color = "#FFFFFF"
    txt(f, s, x, y, w, h, size=size, color=color, bold=bold, align=align, ital=ital, valign="middle" if h <= 48 else "top")


# ------------------------------------------------------------------ frame
def render_frame(pg, fr, mode, by, label_prefix=""):
    T = HF if mode == "hf" else LF
    key = fr["key"]
    if mode == "hf" and key == "S01":
        T = dict(T)
        T.update(frame="#00696B", frame_stroke="#00696B", text="#FFFFFF", text2="#FFFFFF", status="#00696B", pill="#FFFFFF", bar="#00696B")
    fid = "F_" + key.replace("-", "_")
    st = f"container=1;collapsible=0;rounded=0;whiteSpace=wrap;html=1;fillColor={T['frame']};strokeColor={T['frame_stroke']};strokeWidth=1;"
    pg.swimlane("", st, fr["x"], fr["y"], fr["w"], fr["h"], id=fid)
    f = Fr(pg, fid, fr["w"], fr["h"], T, fr["x"], fr["y"])
    ctx = Ctx(fr, by)
    # background decoration first
    if mode == "hf" and key == "S02":
        rect(f, 20, 80, 320, 260, "#F6EBD9", arc=50)
    # chrome
    status_bar(f)
    tall = fr["tall"]
    gy = tall["gesture"] if tall else fr["h"] - 24
    gesture_bar(f, gy)
    # components
    for r in fr["rows"]:
        draw_row(f, ctx, r)
    # app bar (drawn after components only for sheets; here before is fine since components start below)
    b = fr["bar"]
    if b["kind"] == "c01":
        app_bar(f, b["title"], b["sub"], b["lead"], b["actions"], text_action=b["text_action"])
    elif b["kind"] == "medium":
        medium_bar(f, b["title"])
    if fr["nav"]:
        bottom_nav(f, fr["nav"][0], fr["nav"][1])
    if fr["fab"]:
        fb = fr["fab"]
        fab(f, fb["x"], fb["y"], fb["label"] if fb["ext"] else None, fb["w"])
    if tall:
        # fold marker: red ticks in both frame margins + label outside the frame (never crosses content)
        line(pg, 0, 800, 12, 800, color="#BA1A1A", sw=2, parent=fid, id=f"foldL_{fid}")
        line(pg, fr["w"] - 12, 800, fr["w"], 800, color="#BA1A1A", sw=2, parent=fid, id=f"foldR_{fid}")
        line(pg, fr["w"], 800, fr["w"] + 28, 800, color="#BA1A1A", dashed=True, parent=fid, id=f"foldX_{fid}")
        txt(f, "fold", fr["w"] + 30, 792, 36, 16, size=11, color="#BA1A1A", bold=True)
    # specific states
    if key == "S07":
        snackbar(f, 16, 568, 328, "Bella deleted", "Undo")
    if key == "S17":
        # gesture arrows on R2 (row y 408..480)
        pg_ = pg
        line(pg, 24, 476, 150, 476, color="#2E7D32" if not f.lf else "#616161", sw=3, parent=fid, arrow=True, id="g_right")
        line(pg, 336, 476, 210, 476, color="#BA1A1A" if not f.lf else "#616161", sw=3, parent=fid, arrow=True, id="g_left")
    # callouts
    n = 0
    lines = []
    for r in fr["rows"]:
        d = r["dest"]
        if not d or d.lower() in ("close", "close sheet"):
            if d:
                pass
            else:
                continue
        n += 1
        callout(f, n, r["x"] + r["w"] - 12, r["y"] - 8)
        lines.append(f"{circ(n)} {shorten(r['comp'], 34)} \u2192 {shorten(d, 34) if len(d) > 34 else d}")
    for nm, ax in fr["bar"]["actions"]:
        pass
    return f, lines


def build_wire_page(pg, mode, frames, heights=None):
    by = {fr["key"]: fr for fr in frames}
    for title, top in ROWS:
        text(pg, title, 80, top - 80, 700, 36, size=24, bold=True, id=f"sec_{top}")
    for fr in frames:
        f, lines = render_frame(pg, fr, mode, by)
        key = fr["key"]
        # frame label above
        lab = fr["label"]
        text(pg, lab, fr["x"], fr["y"] - 48, 300 if fr["derived"] else 360, 44, size=16, bold=True, valign="bottom", id=f"lab_{key.replace('-', '_')}")
        if fr["derived"]:
            box(pg, fr["x"] + 304, fr["y"] - 24, 56, 20, T_derived(mode), "none", arc=50, value="Derived", size=10, color="#331200", bold=True,
                id=f"tag_{key.replace('-', '_')}")
        if key == "S17":
            # phone-with-motion-lines icon beside the frame: shake -> reset today
            sx, sy = fr["x"] + 380, fr["y"] + 300
            ic_col = "#9A4600" if mode == "hf" else "#616161"
            box(pg, sx + 12, sy, 24, 44, "#FFFFFF", "#191C1C", arc=20, sw=2, id="shake_i_phone")
            for k, (xx, bow) in enumerate(((sx + 4, -8), (sx, -10), (sx + 44, 8), (sx + 48, 10))):
                pass
            text(pg, "((", sx - 8, sy + 8, 20, 28, size=14, bold=True, color=ic_col, align="center", id="shake_i_l")
            text(pg, "))", sx + 36, sy + 8, 20, 28, size=14, bold=True, color=ic_col, align="center", id="shake_i_r")
            text(pg, "Shake \u2192 reset today (D07), G10\u2013G12", sx - 8, sy + 52, 66, 64, size=11, color="#3F4948", align="center", valign="top", id="shake_i_t")
        # notes under frame
        parts = []
        if lines:
            parts.append("\n".join(lines))
        parts.append("**States:** " + fr["notes"].replace("*", "") if fr["notes"] else "")
        if fr["tall"]:
            parts.append("Pinned bar: always visible at y 696 on the device.")
        body = "\n".join(p for p in parts if p)
        nl = sum(max(1, math.ceil(len(s) * 5.6 / 396)) for s in body.replace("**", "").split("\n"))
        text(pg, body, fr["x"], fr["y"] + fr["h"] + 12, 400, nl * 15 + 6, size=11, color="#3F4948", valign="top", id=f"note_{key.replace('-', '_')}")
    return pg


def T_derived(mode):
    return "#FFDBC8"

