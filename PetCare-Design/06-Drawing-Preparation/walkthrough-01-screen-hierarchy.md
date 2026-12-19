# Walkthrough — Page `01 - Screen Hierarchy`

A click-by-click guide. You draw every box and arrow. **Sources:** `03-Wireframes/screen-hierarchy.md` (tree and edges) and `screen-inventory.md` (exact IDs and names).
**Page size: 2400 × 1500.** A navigation map: boxes are screens, arrows mean "the user can go from A to B". There are no decisions on this page.
**Estimated time:** 1½–2 hours. All positions are **Left, Top, W × H** in absolute page px.

---

## Step 1 — Add the page (3 min)
1. **+** → rename the tab `01 - Screen Hierarchy` → drag it to the second position.
2. *Diagram*: Grid 8 · **Custom 2400 × 1500** · white.
3. Layers: **Lanes** (container) · **Content** · **Annotations**.
4. Page header at (40, 40):
   - Title "01 — Screen Hierarchy & Navigation"
   - Subtitle "24 screens (S01–S24) · bottom navigation: Home · Pets · Care · Alerts · Profile · Source: 03-Wireframes/screen-hierarchy.md"
5. Footer at (40, 1460).

## Step 2 — Styles

| Item | Style string |
|---|---|
| Screen box (change `fillColor`/`strokeColor` per section) | `rounded=1;arcSize=14;whiteSpace=wrap;html=1;fillColor=#B2EFEC;strokeColor=#00696B;strokeWidth=1.5;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;` |
| Sheet box (B01, B03) | `rounded=1;arcSize=20;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#3F4948;dashed=1;fontFamily=Roboto;fontSize=11;` |
| Optional box (O01, O02) | `rounded=1;arcSize=14;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#9E9E9E;dashed=1;fontFamily=Roboto;fontSize=11;fontColor=#616161;` |
| External (Android SMS app) | `ellipse;shape=cloud;whiteSpace=wrap;html=1;fillColor=#F1F4F3;strokeColor=#6F7979;fontFamily=Roboto;fontSize=11;` |
| Derived tag | `rounded=1;arcSize=50;html=1;fillColor=#ECECEC;strokeColor=none;fontFamily=Roboto;fontSize=9;fontColor=#3F4948;` |

**Box label:** line 1 = the ID (11 pt bold), Shift+Enter, line 2 = the name (12 pt). Example: **S10** ⏎ Pet Details.

**Section colours (fill / stroke):**

| Section | Fill | Stroke |
|---|---|---|
| Entry / Auth | `#ECECEC` | `#6F7979` |
| Home | `#B2EFEC` | `#00696B` |
| Pets | `#F6EBD9` | `#6B5B45` |
| Care | `#DCEFE0` | `#2E7D32` |
| Alerts | `#FFDBC8` | `#9A4600` |
| Profile | `#E8E0F5` | `#6F7979` |

**Arrow types:** start from this base, then add the extra for the type.
```
edgeStyle=orthogonalEdgeStyle;rounded=1;html=1;strokeColor=#3F4948;strokeWidth=1.5;endArrow=block;endFill=1;fontFamily=Roboto;fontSize=10;labelBackgroundColor=#FFFFFF;jumpStyle=arc;
```

| Type | Add to the base |
|---|---|
| Forward | — |
| Auto (splash) | `dashed=1;` |
| Replace (clears back stack) | `strokeWidth=3;` |
| Sheet | `dashed=1;dashPattern=1 3;` |
| Cross-section | `strokeColor=#9A4600;` |
| External | `dashed=1;strokeColor=#6F7979;` |
| Two-headed | `startArrow=block;startFill=1;` |

`jumpStyle=arc` draws a small hop wherever two lines cross.

## Step 3 — Container (layer Lanes)

| Item | Left | Top | W × H | Details |
|---|---|---|---|---|
| Container "Bottom navigation (phone) / Navigation rail (tablet)" | 60 | 420 | 2280 × 120 | Rounded rectangle, fill `#FAFCFB`, stroke `#00696B` 1.5 dashed. Title 12 pt bold, top-left inside |

Lock the layer.

## Step 4 — Boxes (layer Content)

All screen boxes are **140 × 56**.

| ID / name | Section | Left | Top | Extra |
|---|---|---|---|---|
| S01 Splash | Entry | 80 | 200 | |
| S02 Welcome | Entry | 300 | 200 | |
| S03 Login | Entry | 520 | 200 | |
| S04 Registration | Entry | 740 | 200 | |
| S05 Forgot Password | Entry | 520 | 300 | **Derived** tag 56 × 16 at (604, 292) |
| S06 Home Dashboard | Home | 200 | 452 | |
| S07 My Pets | Pets | 680 | 452 | |
| S17 Care Checklist | Care | 1240 | 452 | Gesture marker: hand/swipe icon 24 × 24 at (1350, 468), text "Gestures: swipe ←/→, shake" (10 pt `#9A4600`) at (1388, 488), 180 × 16 |
| S22 Notifications | Alerts | 1780 | 452 | |
| S23 Profile | Profile | 2120 | 452 | **Derived** tag at (2204, 444) |
| S08 Add Pet | Pets | 520 | 600 | |
| S10 Pet Details | Pets | 760 | 600 | |
| S18 Create/Edit Routine | Care | 1080 | 600 | |
| S19 Task Details | Care | 1240 | 600 | |
| S20 Task Delegation | Care | 1400 | 600 | |
| S24 Settings | Profile | 2120 | 600 | |
| S09 Edit Pet | Pets | 440 | 740 | |
| S11 Feeding Schedule | Pets | 600 | 740 | |
| S13 Medical Records | Pets | 760 | 740 | |
| S15 Grooming | Pets | 920 | 740 | |
| S21 SMS Preview | Care | 1400 | 740 | |
| S12 Add/Edit Feeding | Pets | 600 | 880 | |
| S14 Add/Edit/View Medical Record | Pets | 760 | 880 | |
| S16 Add/Edit Grooming Task | Pets | 920 | 880 | |
| **B01** Quick Add Task (sheet) | Sheet | 210 | 608 | **120 × 40** |
| **B03** Add/Edit Care Task (sheet) | Sheet | 1090 | 748 | **120 × 40** |
| Android SMS app (external) | External | 1400 | 880 | Cloud **140 × 72** |
| O01 Expenses `[OPTIONAL]` | Optional | 680 | 1020 | 140 × 56 |
| O02 Gallery `[OPTIONAL]` | Optional | 840 | 1020 | 140 × 56 |

Dialogs D01–D12 are **not** boxes on this page. D01 and D10 appear only as arrow labels.

## Step 5 — Arrows (31 rows)

Ports are given as *Edit Style* codes:
- **B** = bottom centre (`exitX=0.5;exitY=1`)
- **T** = top centre
- **L** = left
- **R** = right
- `exitX=0.2` = 20% along the edge

"Route" lists the bends. Drag the segment handles until they snap to the values given.

| # | From → To | Label | Type | Exit → entry | Route |
|---|---|---|---|---|---|
| 1 | S01 → S06 | session valid | Auto | S01 B → S06 T | down to **y 400**, right to x 270, down |
| 2 | S01 → S02 | first launch | Auto | R → L | straight (y 228) |
| 3 | S01 → S03 | returning user | Auto | S01 T → S03 T (`entryX=0.5`) | up to **y 168**, right to x 590, down |
| 4 | S02 → S04 | Create account | Forward | S02 T → S04 T | up to **y 152**, right to x 810, down (hop over line 3) |
| 5 | S02 → S03 | Log in | Forward | R → L | straight |
| 6 | S03 ⇄ S04 | Sign up / Log in | Forward, two-headed | R → L | straight |
| 7 | S03 ⇄ S05 | Forgot password? / back | Forward, two-headed | B → T | straight down |
| 8a | S03 → S06 | login success | Replace | S03 L (`exitX=0;exitY=0.8`) → S06 T (`entryX=0.7;entryY=0`) | left to **x 488**, down to **y 380**, left to x 298, down |
| 8b | S04 → S06 | registration success | Replace | S04 B → S06 T (`entryX=0.7`) | down to y 380, joins 8a (one arrowhead) |
| 9 | S06 → B01 | Add task | Sheet | B → T | straight down |
| 10 | S06 → S08 | Quick add pet | Cross-section | S06 B (`exitX=0.85`) → S08 T | down to **y 584**, right to x 590, down |
| 11 | S06 → S10 | tap pet card | Cross-section | S06 R → S10 T (`entryX=0.25`) | right to **x 400**, down to **y 568**, right to x 795, down |
| 12 | (S06 shortcuts) | — | — | — | No arrows. Note (Annotations) at (60, 700), 300 × 56: "Dashboard shortcuts open the Care, Alerts, Pets and Profile tabs" |
| 13a | S07 → S08 | Add pet | Forward | S07 B → S08 T (`entryX=0.75`) | down to **y 552**, left to x 625, down (hop over 11) |
| 13b | S07 → S10 | tap pet | Forward | S07 B (`exitX=0.75`) → S10 T (`entryX=0.75`) | down to y 552, right to x 865, down (hop over 11) |
| 14 | S08 → S10 | Save (opens new pet) | Replace | R → L | straight |
| 15 | S10 ⇄ S09 | Edit / Save | Forward, two-headed | S10 B (`exitX=0.1`) → S09 T | down to **y 690**, left to x 510, down |
| 16 | S09 → S07 | delete confirmed (D01) | Forward | S09 L → S07 B (`entryX=0.25`) | left to **x 416**, up to **y 536**, right to x 715, up |
| 17a | S10 → S13 | Medical | Forward | B → T | straight down |
| 17b | S10 → S11 | Feeding | Forward | S10 B (`exitX=0.3`) → S11 T | down to **y 712**, left to x 670, down |
| 17c | S10 → S15 | Grooming | Forward | S10 B (`exitX=0.7`) → S15 T | down to y 712, right to x 990, down |
| 18 | S11 → S12 · S13 → S14 · S15 → S16 | add / edit | Forward | B → T | three straight lines |
| 19 | S10 → S17 | Routines tile | Cross-section | S10 R → S17 B (`entryX=0.15`) | right to x 960, up to **y 580**, right to x 1261, up |
| 20 | S10 → S20 | Share care instructions | Cross-section | S10 R (`exitY=0.8`) → S20 B (`entryX=0.3`) | right to x 940, down to **y 700**, right to x 1442, up |
| 21 | S11 → S20 · S13 → S20 | Share feeding / medication | Cross-section | S11 T (`exitX=0.8`) / S13 T (`exitX=0.8`) | up to y 700, join line 20 (one arrowhead into S20) |
| 22a | S17 → S18 | New routine | Forward | S17 L → S18 T | left to x 1150, down (hop over 19) |
| 22b | S17 → S19 | tap task | Forward | B → T | straight down |
| 22c | S17 → S20 | Share | Forward | S17 B (`exitX=0.85`) → S20 T | down to **y 576**, right to x 1470, down |
| 23 | S18 → B03 | Add task | Sheet | B → T | straight down |
| 24 | S19 → S20 | Share this task | Forward | R → L | straight (short; put the label above the line) |
| 25 | S20 → S21 | Generate message | Forward | B → T | straight down |
| 26 | S21 → Android SMS app | Send (opens SMS app, message pre-filled) | External | B → T | straight down |
| 27 | S22 → S17 | tap reminder → related screen (S11/S13/S15/S17) | Cross-section | S22 L → S17 R | straight left along y 480 |
| 28 | S23 → S24 | Settings | Forward | B → T | straight down |
| 29 | S22 → S24 | settings icon | Cross-section | S22 B → S24 T (`entryX=0.3`) | down to **y 580**, right to x 2162, down |
| 30 | S23 → S03 | log out (D10) | Replace | S23 T → S03 T (`entryX=0.75`) | up to **y 140**, left to x 625, down (hop over 4) |
| 31 | S18 → S08 | no pets → Add pet | Cross-section | — | **Leave it out.** Add a line to the legend: "S18 → S08 when no pet exists" |

Note (Annotations) at (1100, 1020), 560 × 40: "Every child screen also returns to its parent with ← / system back."

## Step 6 — Legend (360 × 260 at 1980, 1180)
- The six section colours (small 24 × 16 swatches with names)
- The six arrow types (a 48-px sample line each)
- A Derived tag with "= derived (useful addition, not a listed requirement)"
- A dashed grey box with "= `[OPTIONAL]` enhancement"
- The text "S18 → S08 when no pet exists"

## Step 7 — Self-check, then ask for Review 2
- ☐ All 24 screens with exact IDs and names; B01, B03, Android SMS app, O01, O02
- ☐ The 5 bottom-nav screens are inside the container and nowhere else
- ☐ S05 and S23 have Derived tags; S17 has the gesture marker
- ☐ Every arrow has a direction and a label (except plain child links in rows 17–18, which can stay unlabelled if space is tight)
- ☐ Hops wherever lines cross; no line runs through a box
- ☐ Saved, uncompressed

Then tell me **"review page 01"**.
