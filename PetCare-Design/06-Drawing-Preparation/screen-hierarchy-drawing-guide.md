# Page 01 — Screen Hierarchy Drawing Guide

> **Exact coordinates:** use `walkthrough-01-screen-hierarchy.md`. This guide is background and explains why things are drawn this way; **where numbers differ, the walkthrough wins.**

**Sources:** `03-Wireframes/screen-hierarchy.md` (tree and edge list), `screen-inventory.md` (IDs).
**Page size:** 2400 × 1500. **Diagram type:** navigation map. Boxes are screens, arrows mean "the user can go from A to B". No diamonds.

## 1. Box standard

| Item | Spec |
|---|---|
| Screen box | Rounded rectangle **140 × 56**, arc 8, stroke 1.5 |
| Label | Line 1: ID (Roboto 11 bold, e.g. `S10`) · Line 2: name (Roboto 12, e.g. `Pet Details`). Use Shift+Enter for the line break |
| Dialog / sheet box | 120 × 40, white, **dashed** border, label e.g. `B01 Quick Add Task` |
| External (Android) | *Cloud* shape (Basic) or Android → *Phone*, 140 × 72, label "Android SMS app" |
| "Derived" tag | Small pill 56 × 16 at the box's top-right corner, fill `#ECECEC`, text "Derived" (9 pt). Use it on S05 and S23 (see documentation-review C3) |
| Gesture marker on S17 | Small hand/swipe icon (24) at the right edge of the box + text under it "Gestures: swipe ←/→, shake" (10 pt, `#9A4600`) |

### Section colours (fill)
Entry/Auth `#ECECEC` · Home `#B2EFEC` · Pets `#F6EBD9` · Care `#DCEFE0` · Alerts `#FFDBC8` · Profile `#E8E0F5`. The stroke is a darker shade of the same colour, or `#3F4948`.

## 2. Exact placement (top-left x, y of each 140 × 56 box)

| Row | Box | x | y |
|---|---|---|---|
| **Row 0 — Entry** (y 200) | S01 Splash | 80 | 200 |
| | S02 Welcome | 300 | 200 |
| | S03 Login | 520 | 200 |
| | S04 Registration | 740 | 200 |
| | S05 Forgot Password *(Derived)* | 520 | 300 |
| **Row 1 — Top-level container** | Container "Bottom navigation (phone) / Navigation rail (tablet)" | 60 | 420 (w 2280, h 120) |
| | S06 Home Dashboard | 200 | 452 |
| | S07 My Pets | 680 | 452 |
| | S17 Care Checklist | 1240 | 452 |
| | S22 Notifications | 1780 | 452 |
| | S23 Profile *(Derived)* | 2120 | 452 |
| **Row 2 — Children** (y 600) | B01 Quick Add Task (sheet, 120 × 40) | 210 | 608 |
| | S08 Add Pet | 520 | 600 |
| | S10 Pet Details | 760 | 600 |
| | S18 Create/Edit Routine | 1080 | 600 |
| | S19 Task Details | 1240 | 600 |
| | S20 Task Delegation | 1400 | 600 |
| | S24 Settings | 2120 | 600 |
| **Row 3 — Pet Details children** (y 740) | S09 Edit Pet | 440 | 740 |
| | S11 Feeding Schedule | 600 | 740 |
| | S13 Medical Records | 760 | 740 |
| | S15 Grooming | 920 | 740 |
| | B03 Add/Edit Care Task (sheet) | 1090 | 748 |
| | S21 SMS Preview | 1400 | 740 |
| **Row 4 — Grandchildren** (y 880) | S12 Add/Edit Feeding | 600 | 880 |
| | S14 Add/Edit/View Medical Record | 760 | 880 |
| | S16 Add/Edit Grooming Task | 920 | 880 |
| | Android SMS app (external) | 1400 | 880 |
| **Optional** (y 1020) | O01 Expenses `[OPTIONAL]` (dashed grey) | 680 | 1020 |
| | O02 Gallery `[OPTIONAL]` (dashed grey) | 840 | 1020 |
| Legend | 360 × 260 | 1980 | 1180 |

Dialogs D01–D12 are **not** drawn on this page (they appear on the wireframe pages). Only the dialogs that cause navigation are mentioned, as arrow labels: D01 (delete pet → S07) and D10 (log out → S03).

## 3. Connectors (draw in this order)

Arrow styles:

| Type | Style |
|---|---|
| **Forward** | Solid 1.5 px `#3F4948`, block arrowhead |
| **Auto** (splash) | Dashed |
| **Replace** (clears back stack) | Solid 3 px |
| **Sheet** | Dotted |
| **Cross-section link** | Solid `#9A4600` (orange-brown) |
| **External** | Dashed to the cloud |

| # | From → To | Label | Type |
|---|---|---|---|
| 1 | S01 → S06 | session valid | Auto (route over the top of row 0, then down to S06) |
| 2 | S01 → S02 | first launch | Auto |
| 3 | S01 → S03 | returning user | Auto (route above S02) |
| 4 | S02 → S04 | Create account | Forward (route above S03) |
| 5 | S02 → S03 | Log in | Forward |
| 6 | S03 ⇄ S04 | Sign up / Log in | Forward, **two-headed** |
| 7 | S03 ⇄ S05 | Forgot password? / back | Two-headed, vertical |
| 8 | S03 → S06 and S04 → S06 | login / registration success | **Replace** (thick) |
| 9 | S06 → B01 | Add task | Sheet |
| 10 | S06 → S08 | Quick add pet | Cross-section |
| 11 | S06 → S10 | tap pet card | Cross-section |
| 12 | S06 → S17, S06 → S22, S06 → S07, S06 → S23 | View checklist / See all / See all / avatar | Don't draw four arrows. Add a note on S06: "Dashboard shortcuts open the Care, Alerts, Pets and Profile tabs" |
| 13 | S07 → S08, S07 → S10 | Add pet / tap pet | Forward |
| 14 | S08 → S10 | Save (opens new pet) | Replace |
| 15 | S10 ⇄ S09 | Edit / Save | Two-headed |
| 16 | S09 → S07 | delete confirmed (D01) | Forward, route left/up |
| 17 | S10 → S11, S10 → S13, S10 → S15 | tiles | Forward (fan out from S10's bottom edge) |
| 18 | S11 → S12, S13 → S14, S15 → S16 | add / edit | Forward, straight down |
| 19 | S10 → S17 | Routines tile | Cross-section (route along y 580) |
| 20 | S10 → S20 | Share care instructions | Cross-section (route along y 700) |
| 21 | S11 → S20, S13 → S20 | Share feeding / medication | Cross-section (join the same y 700 line, one arrowhead into S20) |
| 22 | S17 → S18, S17 → S19, S17 → S20 | New routine / tap task / Share | Forward |
| 23 | S18 → B03 | Add task | Sheet |
| 24 | S19 → S20 | Share this task | Forward |
| 25 | S20 → S21 | Generate message | Forward |
| 26 | S21 → Android SMS app | Send | External |
| 27 | S22 → S11 / S13 / S15 / S17 | tap reminder | Cross-section. Draw **one** arrow to S17 labelled "tap reminder → related screen (S11/S13/S15/S17)" to avoid crossing the whole page |
| 28 | S23 → S24 | Settings | Forward |
| 29 | S22 → S24 | settings icon | Cross-section (route along y 580) |
| 30 | S23 → S03 | log out (D10) | Replace (route over the top of the page into S03) |
| 31 | S18 → S08 | no pets → Add pet | Cross-section. Optional: leave it out and mention it in the legend if it crosses too much |

Add a text note under the container: "Every child screen also returns to its parent with ← / system back."

## 4. Drawing sequence
1. Paste the page header (title "01 — Screen Hierarchy & Navigation").
2. Draw the container for Row 1 first (Basic → *Container* or a rounded rectangle with *Container* ticked in *Edit Style*). Title it in its top-left.
3. Place all boxes using the table in §2 (Arrange → *Geometry* panel lets you type x/y/w/h exactly).
4. Colour the boxes by section and add the Derived tags and the S17 gesture marker.
5. Draw connectors in the order of §3. After each group, check nothing crosses a box. If a line must cross another line, use *Edit Style → jumpStyle=arc* to add a small hop.
6. Add the legend with section colours, the 6 arrow styles, the "Derived" tag meaning and the `[OPTIONAL]` meaning.
7. Optional: select everything inside one top-level column and run *Arrange → Layout → Vertical Tree* to check alignment, then undo if it moves things you placed on purpose.

## 5. Self-check
- ☐ All 24 screens present with exact IDs and names from `screen-inventory.md`
- ☐ The 5 bottom-nav screens are inside the container and nowhere else
- ☐ S17 shows the gesture marker
- ☐ S05 and S23 tagged "Derived"; O01/O02 tagged `[OPTIONAL]`
- ☐ No arrow ends in empty space; every arrow has a direction
