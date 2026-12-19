"""Pages 02-09: the eight flowcharts. Geometry / IDs / connectors come from the walkthrough documents."""
from lib import *
from flowengine import *


def dashed_link(pg, a, b, color=None, **kw):
    st = f"endArrow=none;html=1;dashed=1;strokeColor={color or C['outline']};strokeWidth=1.5;"
    return pg.e(a, b, st, None, "", meta={})


def new_flow(num, name, w, h, wfile, title, subtitle, prefix=""):
    pg = Page(name, w, h)
    page_header(pg, num, title, subtitle)
    fl = Flow(pg, wfile, prefix)
    return pg, fl


def finish(fl, overrides=None, dashed=()):
    fl.draw_nodes()
    return fl


# ======================================================================= 02 Main Application Flow
def page02():
    pg, fl = new_flow(2, "02 - Main Application Flow", 3000, 1800, "walkthrough-02-main-application-flow.md",
                      "02 \u2014 FC1 Main Application Flow",
                      "Part A: launch, dashboard and navigation \u00b7 Part B: reminder & notification delivery \u00b7 Source: 02-Flowcharts/main-application-flow.md")
    dashed_group(pg, "Part B \u2014 Reminder & notification delivery (all 7 reminder types)", 1900, 140, 1040, 1600, id="partB")
    text(pg, "Part A \u2014 Launch, dashboard & navigation", 40, 140, 600, 24, size=14, bold=True, id="partA_lbl")
    legend(pg, 1480, 160)
    # arrowhead room: lower Part A's destination row (the bus sat only 10 px above the boxes)
    for k in ("M16", "M12", "M13", "M14", "M17", "M15", "M20", "M15a", "M22", "M18", "M15b", "M21"):
        fl.nodes[k].y += 30
    fl.grow("R1", dw=70, dh=10)
    fl.label_map["R2"] = "Notification permission granted? (Android 13+)"
    fl.font_map["R2"] = 10
    fl.draw_nodes()
    n = note(pg, "Feeding: at each feeding time, on the scheduled days\nMedication: at each dose time between start and end date\n"
                 "Grooming: at the set time on the next due date\nVaccination: 09:00 three days before the due date, and 09:00 on the due date\n"
                 "Vet appointment: one day before at 09:00, and 2 hours before the visit\nDaily task: at the task time every day\n"
                 "Weekly task: at the task time on the chosen weekdays", 2240, 740, 600, 220, id="note_rules", title="Reminder time rules")
    for k in ("M15", "M15a", "M15b"):
        c = fl.nodes[k]
        text(pg, "Derived", c.x + c.w - 56, c.y + c.h + 3, 56, 18, size=10, color=C["on_surf_var"], align="right", id=f"derived_{k}")
    ym = {1280: 1292, 1488: 1440, 1430: 1460, 1540: 1570}
    ov = {str(i): {"ymap": ym} for i in (14, 16, 17, 18, 19, 20, 21, 22, 24, 25, 29)}
    for i, back, z in (("14", 88, -1), ("16", 78, -3), ("17", 80, -5), ("18", 100, -2), ("19", 100, -4), ("20", 116, -6)):
        ov[i]["lback"] = back
        ov[i]["z"] = z   # farthest branch first, so every label chip sits on top of the shared bus line
    ov["50"] = dict(lback=40, z=-1)
    ov["51"] = dict(lback=40)
    fl.draw_edges(overrides=ov)
    dashed_link(pg, fl.nodes["R5"].cell, n)
    return pg, fl


# ======================================================================= 03 Authentication
def page03():
    pg, fl = new_flow(3, "03 - Authentication Flow", 2200, 1900, "walkthrough-03-authentication-flow.md",
                      "03 \u2014 FC2 Authentication Flow",
                      "Registration \u00b7 Login \u00b7 Forgot Password (derived) \u00b7 Logout (derived) \u00b7 Source: 02-Flowcharts/authentication-flow.md")
    legend(pg, 1760, 160)
    fl.add_container("A \u00b7 Registration", swimlane_style(C["primary_c"]), 60, 500, 540, 1200, id="laneA")
    fl.add_container("B \u00b7 Login & Forgot Password (Forgot Password = derived)", swimlane_style(C["secondary_c"]), 640, 500, 1000, 1200, id="laneB")
    fl.add_container("C \u00b7 Logout (derived)", swimlane_style("#E8E0F5"), 1680, 500, 440, 1200, id="laneC")
    fl.label_map["R2"] = "Input: name, email, phone, password, confirm, security Q&A, terms"
    fl.grow("R13", dw=70, dh=10)
    fl.draw_nodes()
    note(pg, "Full name: required, 2\u201350 letters/spaces \u2014 \"Enter your name (at least 2 letters)\"  \u00b7  Email: valid format \u2014 \"Enter a valid email address\"; "
             "must not exist (register) \u2014 \"An account with this email already exists\"\n"
             "Phone (optional): 7\u201315 digits, may start with + \u2014 \"Enter a valid phone number\"  \u00b7  Password: 8+ characters with a letter and a number \u2014 \"Use 8+ characters with letters and numbers\"\n"
             "Confirm password: same as password \u2014 \"Passwords do not match\"  \u00b7  Security question + answer (\u2265 2 chars) \u2014 \"Choose a question and enter an answer\"  \u00b7  Terms ticked \u2014 \"Please accept the terms to continue\"\n"
             "Passwords and security answers are stored hashed, never as plain text.",
         60, 1716, 1580, 124, id="note_valid", title="Validation rules (error text appears under the field)")
    fl.draw_edges(overrides={
        "7": dict(exit="L", entry="R", style="dashed=1;startArrow=block;startFill=1;", label="show/hide\npassword", loff=(0, 40)),
        "14": dict(like="11", lfront=111, loff=(-52, 0)),
        "18": dict(like="11"),
    })
    return pg, fl


# ======================================================================= 04 Pet management
def page04():
    pg, fl = new_flow(4, "04 - Pet Management Flow", 2000, 1900, "walkthrough-04-pet-management-flow.md",
                      "04 \u2014 FC3 Pet Management Flow",
                      "Add \u00b7 Edit \u00b7 View \u00b7 Delete pets \u00b7 shared photo sub-flow \u00b7 Source: 02-Flowcharts/pet-management-flow.md")
    legend(pg, 40, 160)
    note(pg, "PH1\u2013PH6 photo sub-flow returns to the form it came from: A3 when adding, E2 when editing (E2: photo \u2192 PH1).",
         1400, 160, 560, 112, id="note_photo")
    note(pg, "Photo: optional (camera / gallery, default paw avatar)\nName: required, 1\u201330 chars, unique among this user's pets\nType: required (Dog, Cat, Bird, Fish, Rabbit, Other + free text)\n"
             "Breed: optional, max 40 \u00b7 Gender: required (Male / Female / Unknown)\nBirth date: not in the future; age is calculated (e.g. 3 yrs 2 mos); or tick \"Not sure\" and enter approx. age 0\u201340\n"
             "Weight: > 0 and \u2264 200 kg \u00b7 Diet / Allergies / Toys: max 200 each \u00b7 Notes: max 500\nAllergies also show as a warning on feeding tasks",
         1400, 296, 560, 300, id="note_rules", title="Pet field rules")
    fl.label_map["PH3"] = "Camera permission granted? (gallery: none)"
    fl.font_map["PH3"] = 10
    fl.label_map["E3"] = "Back tapped with unsaved changes?"
    fl.draw_nodes()
    # bus labels sit on the bus just above each target; farthest branch is drawn first so every chip is on top
    ov = {str(n_): dict(lback=68, z=-(n_ - 36)) for n_ in range(37, 42)}
    ov["41"]["loff"] = (-45, 0)
    fl.draw_edges(overrides=ov)
    return pg, fl


# ======================================================================= 05 Feeding & Grooming
def page05():
    pg, fl = new_flow(5, "05 - Feeding & Grooming Flow", 2400, 1900, "walkthrough-05-feeding-grooming-flow.md",
                      "05 \u2014 FC4 Feeding Schedule \u00b7 FC4-G Grooming",
                      "Feeding schedule (left) and grooming variant (right) \u00b7 Source: 02-Flowcharts/feeding-schedule-flow.md")
    fl.add_container("FC4 \u2014 Feeding Schedule", swimlane_style(C["primary_c"]), 40, 136, 1120, 1704, id="laneFC4")
    fl.add_container("FC4-G \u2014 Grooming", swimlane_style(C["secondary_c"]), 1220, 136, 1140, 1704, id="laneFC4G")
    fl.draw_nodes()
    note(pg, "Pet: pre-selected from Pet Details\nFood name: 1\u201340 characters\nQuantity: number > 0 + unit (g, kg, cup, can, ml, pieces)\n"
             "Feeding time(s): at least one, max 6, no duplicates\nFrequency: Daily / Specific days (\u2265 1 weekday)\nReminder: switch, default ON \u00b7 Notes: max 200\n"
             "Allergy check: if food name contains a word from the pet's Allergies, show a warning (not a block): \"Bella is allergic to chicken. Save anyway?\"",
         700, 1300, 440, 500, id="note_feed", title="Feeding field rules")
    note(pg, "F1\u2013F5 \u2192 GR1\u2013GR5: load grooming tasks; filter chips All \u00b7 Bathing \u00b7 Brushing \u00b7 Nail trimming \u00b7 Other; cards show \"Next\" and \"Last done\"; overdue in red\n"
             "F11 \u2192 GR11: grooming type, title, frequency \"every N days/weeks\" (N 1\u201352), start date, time, reminder, notes\n"
             "F15\u2013F17: no allergy check in grooming \u00b7 F18 \u2192 GR18: nextDueDate = start date\n"
             "F40\u2013F44 \u2192 GR40\u2013GR44: lastDoneDate = today; nextDueDate = today + frequency; snackbar \"Done. Next: 4 Jan\"\n"
             "F50: no share action in grooming (sharing is done through care instructions)",
         1240, 1300, 1100, 200, id="note_groom", title="Differences from FC4 (grooming)")
    legend(pg, 1260, 1620)
    fl.draw_edges(overrides={"36": dict(via=[("x", 905), ("y", 1100)], entry="L")})
    return pg, fl


# ======================================================================= 06 Medical
def page06():
    pg, fl = new_flow(6, "06 - Medical Records Flow", 1800, 2050, "walkthrough-06-medical-records-flow.md",
                      "06 \u2014 FC5 Medical Records Flow",
                      "Vaccination \u00b7 Medication \u00b7 Vet visit \u00b7 Other \u2014 one form, fields depend on the record type \u00b7 Source: 02-Flowcharts/medical-record-flow.md")
    legend(pg, 40, 160)
    fl.font_map["MR13b"] = 10
    fl.draw_nodes()
    note(pg, "Shared fields: type, title, date, vet/clinic (optional), notes, reminder switch.\n"
             "Vaccination: vaccine name \u00b7 date given (required) \u00b7 next due date (optional, after date given) \u00b7 batch no. \u2192 reminder 3 days before + on due date\n"
             "Medication: name \u00b7 dosage (required) \u00b7 times per day 1\u20134 \u00b7 times \u00b7 start date \u00b7 end date (\u2265 start) \u2192 reminder at each dose time\n"
             "Vet Visit: reason \u00b7 visit date & time (required); future = upcoming appointment \u2192 reminder 1 day before + 2 h before\n"
             "Other: any title \u00b7 date \u2192 no reminder by default",
         1040, 1540, 720, 190, id="note_types", title="Record types and their fields")
    # walkthrough note: MR22 -> jump M -> MR14, with the note "type can be changed -> MR12" beside the M circle
    for e in fl.edges:
        if e["num"] == "39":
            e.update(tgt="MR14", dir="jump", label="type can be changed \u2192 MR12",
                     route="Jump circle **M**: put one beside MR22 (arrow into the circle) and one beside MR14")
    fl.draw_edges(overrides={"39": dict(prefer=["B", "T"], gap=60)})
    return pg, fl


# ======================================================================= 07 Care routine
def page07():
    pg, fl = new_flow(7, "07 - Care Routine & Checklist Flow", 2500, 2400, "walkthrough-07-care-routine-checklist-flow.md",
                      "07 \u2014 FC6 Care Routine & Checklist Generation",
                      "Create & generate \u00b7 View & complete \u00b7 Edit & delete routine \u00b7 Quick add task \u00b7 Source: 02-Flowcharts/care-routine-flow.md")
    fl.add_container("A \u00b7 Create routine & generate checklist", swimlane_style(C["primary_c"]), 40, 180, 720, 2120, id="laneA")
    fl.add_container("B \u00b7 View & complete checklist", swimlane_style(C["dog"]), 800, 180, 760, 2120, id="laneB")
    fl.add_container("C \u00b7 Edit & delete routine", swimlane_style(C["secondary_c"]), 1600, 180, 400, 2120, id="laneC")
    fl.add_container("D \u00b7 Quick Add Task (B01)", swimlane_style(C["tertiary_c"]), 2040, 180, 420, 2120, id="laneD")
    fl.grow("C1", dw=60, dh=10)
    ref = fl.add_extra_node("FC3ref", "predef", 320, 590, 160, 60, "\u2192 FC3 Add Pet")
    # lane B: V7 -> V10 had only a 10 px gap (no room for an arrowhead): shift the lower part of lane B down by 30
    fl.shift_nodes(875, 30, ids={"V10", "V20", "V12", "V11", "V30", "V13", "V40", "V14", "V15"})
    fl.draw_nodes()
    legend(pg, 2080, 1300)
    nt = note(pg, "Repeat for each daily / weekly task (supplies, time, notes, optional image)", 304, 1168, 200, 112, id="note_loop")
    bus = dict(exit="R", entry="L", via=[("x", 1280)])
    ov = {
        # lane A: the "Yes" loop ran through C7/C10 (x 64 is inside them): loop on the right-hand side instead
        "14": dict(exit="R", entry="R", via=[("x", 290)], lfront=40),
        # lane B: one bus at x 1280 (between the middle and right columns), so no line crosses V11
        # (draw the farthest branch first so each label chip sits on top of the longer branches' shared line)
        "38": dict(bus, lback=68), "40": dict(bus, lback=68, z=-1), "41": dict(bus, lback=68, z=-2), "44": dict(bus, lback=68, z=-3),
        "45": dict(bus, entry="R", lback=78, z=-4),
        "39": dict(loff=(-50, 0)),
        "50": dict(ymap={1120: 1150}),
        "55": dict(exit="B", entry="R", via=[("y", 1320), ("x", 1540), ("y", 620)], lfront=60),
    }
    fl.draw_edges(overrides=ov)
    dashed_link(pg, nt, fl.nodes["C11"].cell)
    # C3b -> FC3 reference
    s, t = fl.nodes["C3b"], ref
    r = route_edge(s, t, dict(pins={}, entry_side=None, moves=["D"], arrows=["D"], vias=[]))
    pg.e(s.cell, t.cell, edge_style(r), None, "", id="e_c3b_fc3", meta=dict(poly=r["poly"], src="C3b", tgt="FC3ref"))
    return pg, fl


# ======================================================================= 08 Task delegation
def page08():
    pg, fl = new_flow(8, "08 - Task Delegation Flow", 2200, 1500, "walkthrough-08-task-delegation-flow.md",
                      "08 \u2014 FC7 Task Delegation (SMS)",
                      "Share care tasks by SMS: PetCare prepares the message, the Android SMS app sends it \u00b7 Source: 02-Flowcharts/task-delegation-flow.md")
    fl.font_map["SM19"] = 10
    fl.grow("SM1", dw=70, dh=10)
    fl.add_container("PetCare app", swimlane_style(C["primary_c"], horizontal=False), 40, 120, 2120, 980, id="lanePC")
    st_and = swimlane_style(C["surf_high"], horizontal=False).replace(f"swimlaneFillColor={C['lane_bg']}", f"swimlaneFillColor={C['surf_low']}")
    fl.add_container("Android system (outside PetCare)", st_and, 40, 1100, 2120, 380, id="laneAnd")
    # column groups are drawn after the lane (so they are visible) and before the nodes
    for (t_, x, w) in (("Select what to share", 100, 560), ("Choose recipient", 680, 520), ("Preview & send", 1240, 900)):
        dashed_group(pg, t_, x, 136, w, 950, id="col_" + t_[:6].replace(" ", "_"))
    fl.draw_nodes()
    alt = dashed_group(pg, "Alternative (not used): direct SMS", 1440, 580, 680, 180, id="alt_box", color=C["outline"])
    grey = f"rounded=0;html=1;whiteSpace=wrap;fillColor={C['lf_block']};strokeColor={C['outline']};fontFamily={FONT};fontSize=11;fontColor={C['on_surface']};"
    a1 = pg.v("ALT-1: SMS permission granted? (direct sending only)", grey, 1460, 640, 300, 96, id="ALT1")
    a2 = pg.v("ALT-2: Sent successfully? Yes \u2192 \"SMS sent to Sam\" \u00b7 No \u2192 \"Couldn't send. Check signal and try again.\"", grey, 1820, 640, 280, 96, id="ALT2")
    pg.e(a1, a2, EDGE + "exitX=1;exitY=0.5;exitDx=0;exitDy=0;entryX=0;entryY=0.5;entryDx=0;entryDy=0;", None, "", id="e_alt", meta={})
    note(pg, "Daily checklist \u00b7 Feeding schedule \u00b7 Medication reminder \u00b7 Care instructions. Message built from a template, e.g. "
             "\"Hi Sam! Bella's tasks for Sat 19 Dec: \u2022 07:00 Morning walk \u2026 \u2013 Alex via PetCare\"", 96, 968, 520, 112,
         id="note_share", title="Share types & example message", size=11)
    legend(pg, 120, 1160)
    # hand-off labels on boundary-crossing edges are set via label overrides below
    fl.draw_edges()
    return pg, fl


# ======================================================================= 09 Gestures
def page09():
    pg, fl = new_flow(9, "09 - Gesture Controls Flow", 1800, 2250, "walkthrough-09-gesture-controls-flow.md",
                      "09 \u2014 FC8 Gesture Controls (Swipe Left \u00b7 Swipe Right \u00b7 Shake)",
                      "Selected desirable feature \u00b7 S17 Care Checklist, Today view \u00b7 Source: 02-Flowcharts/gesture-control-flow.md")
    legend(pg, 40, 160)
    note(pg, "Our design choices, adjustable after testing. Not assignment rules.\n"
             "\u2022 Where: only S17 Care Checklist, Today view; not Week view; not while a dialog/sheet is open\n"
             "\u2022 Swipe threshold: past 50% of row width, or a fast fling; otherwise spring back\n"
             "\u2022 Swipe start: inside the row, not the 24 dp system-gesture strip\n"
             "\u2022 Visuals: right = teal + check + \"Complete\"; left = red + bin + \"Delete\"; icon grows + short vibration at threshold\n"
             "\u2022 Shake: above \u2248 2.7 g; repeat shakes ignored for 3 s (cooldown)\n"
             "\u2022 Listening: only while S17 is on screen\n"
             "\u2022 Setting: S24 \u2192 \"Shake to reset today's checklist\" (default ON)\n"
             "\u2022 Tap alternatives: checkbox \u00b7 row \u22ee \u2192 Delete \u00b7 app bar \u22ee \u2192 Reset today (same dialogs and feedback)\n"
             "\u2022 Data: delete = deactivate, past history kept \u00b7 complete = today's row COMPLETED \u00b7 reset = today's rows PENDING, nothing deleted",
         1240, 160, 500, 420, id="note_decisions", title="Gesture design decisions (adjustable)")
    fl.font_map["B7"] = 10
    fl.add_container("\u2190 8A \u00b7 Swipe Left \u2192 Delete Task", swimlane_style(C["error_c"]), 60, 720, 520, 1440, id="laneA")
    fl.add_container("\u2192 8B \u00b7 Swipe Right \u2192 Complete Task", swimlane_style(C["primary_c"]), 640, 720, 520, 1440, id="laneB")
    fl.add_container("\u2307 8C \u00b7 Shake Device \u2192 Reset Today's Checklist", swimlane_style(C["tertiary_c"]), 1220, 720, 520, 1440, id="laneC")
    fl.draw_nodes()
    rn = note(pg, "Reset never deletes: task definitions, routines, past days' records, medical records.", 1520, 1580, 160, 140,
              id="note_never", border=C["error"], sw=2)
    fl.draw_edges()
    pg.e(rn, fl.nodes["C11"].cell, f"endArrow=none;html=1;dashed=1;strokeColor={C['error']};strokeWidth=1.5;", None, "", id="e_never", meta={})
    return pg, fl


FLOW_PAGES = [page02, page03, page04, page05, page06, page07, page08, page09]
