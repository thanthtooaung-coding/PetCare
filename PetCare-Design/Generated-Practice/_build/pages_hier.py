"""Page 01 - Screen Hierarchy & Navigation. Source: walkthrough-01 (boxes, 31 arrow rows, legend)."""
from lib import *

SEC = {"entry": ("#ECECEC", "#6F7979"), "home": ("#B2EFEC", "#00696B"), "pets": ("#F6EBD9", "#6B5B45"),
       "care": ("#DCEFE0", "#2E7D32"), "alerts": ("#FFDBC8", "#9A4600"), "profile": ("#E8E0F5", "#6F7979")}
SEC_NAMES = [("entry", "Entry / Auth"), ("home", "Home"), ("pets", "Pets"), ("care", "Care"), ("alerts", "Alerts"), ("profile", "Profile")]
SCREENS = [  # id, name, section, x, y
    ("S01", "Splash", "entry", 80, 200), ("S02", "Welcome", "entry", 300, 200), ("S03", "Login", "entry", 520, 200),
    ("S04", "Registration", "entry", 740, 200), ("S05", "Forgot Password", "entry", 520, 300),
    ("S06", "Home Dashboard", "home", 200, 452), ("S07", "My Pets", "pets", 680, 452), ("S17", "Care Checklist", "care", 1240, 452),
    ("S22", "Notifications", "alerts", 1780, 452), ("S23", "Profile", "profile", 2120, 452),
    ("S08", "Add Pet", "pets", 520, 600), ("S10", "Pet Details", "pets", 760, 600), ("S18", "Create/Edit Routine", "care", 1080, 600),
    ("S19", "Task Details", "care", 1240, 600), ("S20", "Task Delegation", "care", 1400, 600), ("S24", "Settings", "profile", 2120, 600),
    ("S09", "Edit Pet", "pets", 440, 740), ("S11", "Feeding Schedule", "pets", 600, 740), ("S13", "Medical Records", "pets", 760, 740),
    ("S15", "Grooming", "pets", 920, 740), ("S21", "SMS Preview", "care", 1400, 740), ("S12", "Add/Edit Feeding", "pets", 600, 880),
    ("S14", "Add/Edit/View Medical Record", "pets", 760, 880), ("S16", "Add/Edit Grooming Task", "pets", 920, 880),
]
BASE = (f"edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;strokeColor=#3F4948;strokeWidth=1.5;endArrow=block;endFill=1;fontFamily={FONT};"
        "fontSize=10;fontColor=#191C1C;labelBackgroundColor=#FFFFFF;jumpStyle=arc;jumpSize=8;")
TYPES = {"fwd": "", "auto": "dashed=1;", "replace": "strokeWidth=3;", "sheet": "dashed=1;dashPattern=1 3;", "cross": "strokeColor=#9A4600;",
         "ext": "dashed=1;strokeColor=#6F7979;", "two": "startArrow=block;startFill=1;"}


def node_box(pg, sid, name, sec, x, y):
    fill, stroke = SEC[sec]
    st = (f"rounded=1;arcSize=14;whiteSpace=wrap;html=1;fillColor={fill};strokeColor={stroke};strokeWidth=1.5;fontFamily={FONT};fontSize=12;fontColor=#191C1C;")
    size = 11 if len(name) > 22 else 12
    val = f"**{sid}**\n{name}"
    pg.v(val, st.replace("fontSize=12", f"fontSize={size}"), x, y, 140, 56, id=sid, kind="node")


def page01():
    pg = Page("01 - Screen Hierarchy", 2400, 1500)
    page_header(pg, 1, "01 \u2014 Screen Hierarchy & Navigation",
                "24 screens (S01\u2013S24) \u00b7 bottom navigation: Home \u00b7 Pets \u00b7 Care \u00b7 Alerts \u00b7 Profile \u00b7 Source: 03-Wireframes/screen-hierarchy.md")
    # container: bottom navigation
    pg.swimlane("**Bottom navigation (phone) / Navigation rail (tablet)**",
                f"rounded=1;arcSize=4;whiteSpace=wrap;html=1;fillColor=#FAFCFB;strokeColor=#00696B;strokeWidth=1.5;dashed=1;verticalAlign=top;align=left;"
                f"spacingLeft=12;spacingTop=4;fontFamily={FONT};fontSize=12;fontStyle=1;fontColor=#191C1C;", 60, 420, 2280, 120, id="bottomnav")
    for sid, name, sec, x, y in SCREENS:
        node_box(pg, sid, name, sec, x, y)
    # sheets, external, optional
    sheet_st = f"rounded=1;arcSize=20;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#3F4948;dashed=1;fontFamily={FONT};fontSize=10;fontColor=#191C1C;"
    pg.v("**B01**\nQuick Add Task (sheet)", sheet_st, 210, 608, 120, 40, id="B01", kind="node")
    pg.v("**B03**\nAdd/Edit Care Task (sheet)", sheet_st, 1090, 748, 120, 40, id="B03", kind="node")
    pg.v("Android SMS app\n(external)", f"ellipse;shape=cloud;whiteSpace=wrap;html=1;fillColor=#F1F4F3;strokeColor=#6F7979;fontFamily={FONT};fontSize=11;fontColor=#191C1C;",
         1400, 880, 140, 72, id="SMS", kind="node")
    opt_st = f"rounded=1;arcSize=14;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#9E9E9E;dashed=1;fontFamily={FONT};fontSize=11;fontColor=#616161;"
    pg.v("**O01**\nExpenses [OPTIONAL]", opt_st, 680, 1020, 140, 56, id="O01", kind="node")
    pg.v("**O02**\nGallery [OPTIONAL]", opt_st, 840, 1020, 140, 56, id="O02", kind="node")
    tag_st = f"rounded=1;arcSize=50;html=1;fillColor=#ECECEC;strokeColor=none;fontFamily={FONT};fontSize=9;fontColor=#3F4948;"
    pg.v("Derived", tag_st, 604, 292, 56, 16, id="tag_S05", kind="tag")
    pg.v("Derived", tag_st, 2204, 444, 56, 16, id="tag_S23", kind="tag")
    # S17 gesture marker
    pg.v("\u21c6", f"text;html=1;strokeColor=none;fillColor=none;fontFamily={FONT};fontSize=16;fontColor=#9A4600;align=center;verticalAlign=middle;", 1350, 468, 24, 24, id="gest_icon", kind="icon")
    text(pg, "Gestures: swipe \u2190/\u2192, shake", 1388, 488, 180, 16, size=10, color="#9A4600", id="gest_text")

    def E(i, src, tgt, label, typ, ex=None, en=None, pts=None, extra="", loff=None):
        st = BASE + TYPES[typ]
        if ex:
            st += f"exitX={ex[0]};exitY={ex[1]};exitDx=0;exitDy=0;"
        if en:
            st += f"entryX={en[0]};entryY={en[1]};entryDx=0;entryDy=0;"
        pg.e(src, tgt, st + extra, pts, label, id=f"e{i}", loff=loff)

    B, T_, L, R = (0.5, 1), (0.5, 0), (0, 0.5), (1, 0.5)
    E("1", "S01", "S06", "session valid", "auto", B, T_, [(150, 400), (270, 400)])
    E("2", "S01", "S02", "first launch", "auto", R, L)
    E("3", "S01", "S03", "returning user", "auto", T_, T_, [(150, 168), (590, 168)], loff=(110, 0))
    E("4", "S02", "S04", "Create account", "fwd", T_, T_, [(370, 152), (810, 152)])
    E("5", "S02", "S03", "Log in", "fwd", R, L)
    E("6", "S03", "S04", "Sign up / Log in", "two", R, L)
    E("7", "S03", "S05", "Forgot password? / back", "two", B, T_)
    E("8a", "S03", "S06", "login success", "replace", (0, 0.8), (0.7, 0), [(488, 244.8), (488, 380), (298, 380)])
    E("8b", "S04", "S06", "registration success", "replace", B, (0.7, 0), [(810, 380), (298, 380)], "endArrow=none;")
    E("9", "S06", "B01", "Add task", "sheet", B, T_)
    E("10", "S06", "S08", "Quick add pet", "cross", (0.85, 1), T_, [(319, 584), (590, 584)], loff=(50, 0))
    E("11", "S06", "S10", "tap pet card", "cross", R, (0.25, 0), [(400, 480), (400, 568), (795, 568)])
    E("13a", "S07", "S08", "Add pet", "fwd", B, (0.75, 0), [(750, 552), (625, 552)])
    E("13b", "S07", "S10", "tap pet", "fwd", (0.75, 1), (0.75, 0), [(785, 552), (865, 552)])
    E("14", "S08", "S10", "Save\n(opens new pet)", "replace", R, L)
    E("15", "S10", "S09", "Edit / Save", "two", (0.1, 1), T_, [(774, 690), (510, 690)])
    E("16", "S09", "S07", "delete confirmed (D01)", "fwd", L, (0.25, 1), [(416, 768), (416, 536), (715, 536)])
    E("17a", "S10", "S13", "Medical", "fwd", B, T_, loff=(0, 28))
    E("17b", "S10", "S11", "Feeding", "fwd", (0.3, 1), T_, [(802, 712), (670, 712)])
    E("17c", "S10", "S15", "Grooming", "fwd", (0.7, 1), T_, [(858, 712), (990, 712)])
    E("18a", "S11", "S12", "add / edit", "fwd", B, T_)
    E("18b", "S13", "S14", "add / edit", "fwd", B, T_)
    E("18c", "S15", "S16", "add / edit", "fwd", B, T_)
    E("19", "S10", "S17", "Routines tile", "cross", R, (0.15, 1), [(960, 628), (960, 580), (1261, 580)])
    E("20", "S10", "S20", "Share care instructions", "cross", (1, 0.8), (0.3, 1), [(940, 644.8), (940, 700), (1442, 700)], loff=(150, 0))
    E("21a", "S11", "S20", "", "cross", (0.8, 0), (0.3, 1), [(712, 700), (1442, 700)], "endArrow=none;")
    E("21b", "S13", "S20", "Share feeding / medication", "cross", (0.8, 0), (0.3, 1), [(872, 700), (1442, 700)], "endArrow=none;", loff=(-140, 0))
    E("22a", "S17", "S18", "New routine", "fwd", L, T_, [(1150, 480)])
    E("22b", "S17", "S19", "tap task", "fwd", B, T_)
    E("22c", "S17", "S20", "Share", "fwd", (0.85, 1), T_, [(1359, 576), (1470, 576)])
    E("23", "S18", "B03", "Add task", "sheet", B, T_)
    E("24", "S19", "S20", "Share this task", "fwd", R, L, loff=(0, 40))
    E("25", "S20", "S21", "Generate message", "fwd", B, T_, loff=(0, 24))
    E("26", "S21", "SMS", "Send (opens\nSMS app, message\npre-filled)", "ext", B, T_)
    E("27", "S22", "S17", "tap reminder \u2192 related screen (S11 / S13 / S15 / S17)", "cross", L, R)
    E("28", "S23", "S24", "Settings", "fwd", B, T_)
    E("29", "S22", "S24", "settings icon", "cross", B, (0.3, 0), [(1850, 580), (2162, 580)])
    E("30", "S23", "S03", "log out (D10)", "replace", T_, (0.75, 0), [(2190, 140), (625, 140)])
    text(pg, "Dashboard shortcuts open the Care, Alerts, Pets and Profile tabs", 60, 700, 300, 56, size=12, color="#3F4948", valign="top", id="note_shortcuts")
    text(pg, "Every child screen also returns to its parent with \u2190 / system back.", 1100, 1020, 560, 40, size=12, color="#3F4948", valign="top", id="note_back")
    legend(pg)
    return pg


def legend(pg):
    x0, y0 = 1980, 1180
    pg.v("", f"rounded=1;arcSize=3;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor={C['outline_var']};", x0, y0, 360, 260, id="legend", kind="container")
    text(pg, "Legend", 16, 6, 200, 20, parent="legend", size=12, bold=True, id="legend_t")
    for k, (sec, name) in enumerate(SEC_NAMES):
        cx, cy = 16 + (k % 2) * 112, 34 + (k // 2) * 22
        fill, stroke = SEC[sec]
        pg.v("", f"rounded=1;arcSize=20;html=1;fillColor={fill};strokeColor={stroke};strokeWidth=1;", cx, cy, 24, 16, parent="legend", id=f"lg_s{k}", kind="legend")
        text(pg, name, cx + 30, cy - 2, 78, 20, parent="legend", size=10, id=f"lg_st{k}")
    types = [("fwd", "Forward"), ("auto", "Auto (splash)"), ("replace", "Replace (clears back stack)"), ("sheet", "Sheet"), ("cross", "Cross-section"),
             ("ext", "External")]
    for k, (t, name) in enumerate(types):
        yy = 112 + k * 18
        st = BASE + TYPES[t]
        i = pg.nid(f"lg_a{k}")
        pg.cells.append(f'<mxCell id="{i}" value="" style="{attr(st.replace("edgeStyle=orthogonalEdgeStyle;", ""))}" edge="1" parent="legend">'
                        f'<mxGeometry relative="1" as="geometry"><mxPoint x="16" y="{yy + 8}" as="sourcePoint"/><mxPoint x="64" y="{yy + 8}" as="targetPoint"/></mxGeometry></mxCell>')
        text(pg, name, 72, yy, 160, 16, parent="legend", size=10, id=f"lg_at{k}")
    pg.v("Derived", f"rounded=1;arcSize=50;html=1;fillColor=#ECECEC;strokeColor=none;fontFamily={FONT};fontSize=9;fontColor=#3F4948;", 16, 224, 56, 16, parent="legend", id="lg_der")
    text(pg, "= derived (useful addition, not a listed requirement)", 78, 222, 270, 20, parent="legend", size=10, id="lg_dert")
    pg.v("", f"rounded=1;arcSize=14;html=1;fillColor=#FFFFFF;strokeColor=#9E9E9E;dashed=1;", 240, 116, 28, 16, parent="legend", id="lg_opt")
    text(pg, "= [OPTIONAL] enhancement", 274, 108, 82, 32, parent="legend", size=10, id="lg_optt")
    text(pg, "S18 \u2192 S08 when no pet exists", 240, 150, 116, 40, parent="legend", size=10, color="#9A4600", valign="top", id="lg_s18")


if __name__ == "__main__":
    import devtest
    devtest.run([page01])

