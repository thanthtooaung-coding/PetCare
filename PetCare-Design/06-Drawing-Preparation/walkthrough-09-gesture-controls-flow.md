# Walkthrough — Page `09 - Gesture Controls Flow` (FC8) ★

A click-by-click guide for the selected desirable feature. You draw every shape and connector.
**Source of truth for logic and step IDs:** `02-Flowcharts/gesture-control-flow.md`. The labels below are shortened to fit the shapes. The meaning and step IDs are unchanged.
**Page size: 1800 × 2250.** Grid: columns given as centre-x; rows at **y = 220 + row × 100**.
**Estimated time:** 2–2½ hours.

All positions are **Left, Top, Width × Height** (absolute page px). Type them into **Arrange → Geometry**. Typed values ignore grid snapping, so odd numbers like 830 are fine.

---

## Step 1 — Add the page (3 min)

1. Open `PetCare-Design.drawio`. Click **+** at the bottom to add a page. Double-click its tab → rename it `09 - Gesture Controls Flow`.
2. *Diagram* tab: Grid 8 ✓ · Paper size **Custom 1800 × 2250** · Background white.
3. *View → Layers*:
   - **Lanes** (bottom). You'll lock it after Step 4.
   - **Content** (middle).
   - **Annotations** (top).
4. Drag the tab to its place later. Final order: 00, 01, 02 … 09.

## Step 2 — Paste your styles once (5 min)

Draw any shape → select it → **Edit → Edit Style** (Ctrl+E) → paste a style → Apply. Then **right-click → Edit Style → copy**, or use *Format → Copy Style / Paste Style* (Ctrl+Shift+C / Ctrl+Shift+V) to apply it to other shapes.

| Code | Shape | Style string |
|---|---|---|
| **OVAL** (Start/End) | Terminator | `shape=mxgraph.flowchart.terminator;whiteSpace=wrap;html=1;fillColor=#B2EFEC;strokeColor=#00696B;fontFamily=Roboto;fontSize=12;fontColor=#002020;fontStyle=1;` |
| **RECT** (Process) | Rectangle | `rounded=0;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#3F4948;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;` |
| **DIAM** (Decision) | Rhombus | `rhombus;whiteSpace=wrap;html=1;fillColor=#F6EBD9;strokeColor=#6B5B45;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;` |
| **PARA** (Input/Output) | Parallelogram | `shape=parallelogram;perimeter=parallelogramPerimeter;fixedSize=1;size=16;whiteSpace=wrap;html=1;fillColor=#FFDBC8;strokeColor=#9A4600;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;` |
| PARA **error** | Parallelogram | same as PARA, but `fillColor=#FFDAD6;strokeColor=#BA1A1A;` |
| PARA **success** | Parallelogram | same as PARA, but `fillColor=#C8E6C9;strokeColor=#2E7D32;` |
| **Key decision** | Rhombus | DIAM style + `strokeWidth=2;` |
| **Connector** | — | `edgeStyle=orthogonalEdgeStyle;rounded=1;orthogonalLoop=1;html=1;strokeColor=#3F4948;strokeWidth=1.5;endArrow=block;endFill=1;fontFamily=Roboto;fontSize=11;labelBackgroundColor=#FFFFFF;` |
| **Note** | Note | `shape=note;size=16;whiteSpace=wrap;html=1;fillColor=#FFF8E1;strokeColor=#BEC9C8;align=left;verticalAlign=top;spacing=12;fontFamily=Roboto;fontSize=12;` |

Optional **step-ID tag**: write the ID on its own first line in 9 pt grey. In the label editor, type `A3`, press Shift+Enter, then the label; select "A3" and set 9 pt, `#6F7979`.

## Step 3 — Header, legend and design-decisions note (15 min)

| # | What | Left | Top | W × H | Content |
|---|---|---|---|---|---|
| 1 | Page header | 40 | 40 | (from the Scratchpad) | Title "09 — FC8 Gesture Controls (Swipe Left · Swipe Right · Shake)". Subtitle "Selected desirable feature · S17 Care Checklist, Today view · Source: 02-Flowcharts/gesture-control-flow.md" |
| 2 | Legend panel | 40 | 160 | 320 × 220 | White rect, stroke `#BEC9C8`. Title "Legend" 12 bold at (56, 168) |
| 3 | Note "Gesture design decisions (adjustable)" | 1240 | 160 | 500 × 420 | See below |

**Legend contents.** Each sample is 48 × 24, at x 56. The meaning text is 11 pt at x 116. Rows at y 196, 224, 252, 280, 308, 336:
- Terminator "Start / End"
- Rectangle "Process"
- Rhombus "Decision"
- Parallelogram (orange) "Input / Output"
- Parallelogram green "Success message" + red "Error message" side by side (24 × 24 each)
- Rhombus with 2 px border "Key decision (confirmation / prevention)"

**Design-decisions note.** Title line "**Gesture design decisions (adjustable)**", then an italic line "Our design choices, adjustable after testing. Not assignment rules." Then these bullets (11 pt):
- Where: only S17 Care Checklist, Today view; not Week view; not while a dialog/sheet is open
- Swipe threshold: past **50%** of row width, or a fast fling; otherwise spring back
- Swipe start: inside the row, not the 24 dp system-gesture strip
- Visuals: right = teal + check + "Complete"; left = red + bin + "Delete"; icon grows + short vibration at threshold
- Shake: above **≈ 2.7 g**; repeat shakes ignored for **3 s** (cooldown)
- Listening: only while S17 is on screen
- Setting: S24 → "Shake to reset today's checklist" (default ON)
- Tap alternatives: checkbox · row ⋮ → Delete · app bar ⋮ → Reset today (same dialogs and feedback)
- Data: delete = deactivate, past history kept · complete = today's row COMPLETED · reset = today's rows PENDING, nothing deleted

## Step 4 — Three swimlanes (10 min), on layer **Lanes**

Select the **Lanes** layer in the Layers panel first. Use *Container → Vertical Swimlane* (or any shape, with the style below).

| Lane | Left | Top | W × H | Header text | Header fill |
|---|---|---|---|---|---|
| A | 60 | 720 | 520 × 1440 | "← 8A · Swipe Left → Delete Task" | `#FFDAD6` |
| B | 640 | 720 | 520 × 1440 | "→ 8B · Swipe Right → Complete Task" | `#B2EFEC` |
| C | 1220 | 720 | 520 × 1440 | "📳 8C · Shake Device → Reset Today's Checklist" (or a vibration icon instead of the emoji) | `#FFDBC8` |

```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#FFDAD6;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
(Change `fillColor` per lane.)

Then **lock the Lanes layer** (padlock icon in the Layers panel) and select the **Content** layer.
*Why:* if the lanes are unlocked, Draw.io pulls dropped shapes *into* the lane. Their coordinates then become relative to the lane, and the numbers below stop matching.

## Step 5 — Shared start (15 min), centre column x 900

| ID | Shape | Left | Top | W × H | Label |
|---|---|---|---|---|---|
| GS0 | OVAL | 830 | 195 | 140 × 50 | Start: open Care Checklist (S17), Today view |
| GS0a | RECT | 820 | 290 | 160 × 60 | Load today's tasks; calculate progress; start shake listener (if enabled) |
| GS0b | DIAM | 830 | 375 | 140 × 90 | First time on this screen? |
| GS0c | PARA | 600 | 390 | 160 × 60 | Show gesture hint card (G01) → "Got it" |
| GS0d | PARA | 820 | 490 | 160 × 60 | Input: user gesture |
| GS0e | DIAM | 800 | 565 | **200 × 110** | Which gesture? |

## Step 6 — Lane A: Swipe Left → Delete (25 min)
Columns: **a0 = centre 220**, **a1 = centre 440**.

| ID | Shape | Left | Top | W × H | Label |
|---|---|---|---|---|---|
| A1 | PARA | 140 | 790 | 160 × 60 | Input: user drags a task row left |
| A2 | RECT | 140 | 890 | 160 × 60 | Detect swipe; show red Delete background (G05) |
| A3 | DIAM | 150 | 975 | 140 × 90 | Dragged past 50% (or fast fling)? |
| A4 | RECT | 360 | 990 | 160 × 60 | Row springs back; no change |
| A5 | RECT | 140 | 1090 | 160 × 60 | Identify action = **DELETE** |
| A6 | PARA | 140 | 1190 | 160 × 60 | Show dialog D06 "Delete task?" (G07) [Cancel] [Delete] |
| A7 | DIAM **2 px** | 150 | 1275 | 140 × 90 | User confirms "Delete"? |
| A8 | RECT | 360 | 1290 | 160 × 60 | **Cancelled:** row slides back; task preserved |
| A8a | OVAL | 370 | 1395 | 140 × 50 | End: checklist unchanged |
| A9 | RECT | 140 | 1390 | 160 × 60 | Deactivate task; remove today's row; cancel reminders; keep history |
| A10 | DIAM | 150 | 1475 | 140 × 90 | Deleted successfully? |
| A11 | PARA **error** | 360 | 1490 | 160 × 60 | Snackbar "Couldn't delete task. Try again."; restore row |
| A12 | RECT | 140 | 1590 | 160 × 60 | Refresh checklist (row collapses); recalculate progress |
| A13 | PARA **success** | 140 | 1690 | 160 × 60 | Snackbar "Task deleted" (G08) |
| A99 | OVAL | 150 | 1795 | 140 × 50 | End: checklist refreshed |

Fast way: draw A1–A13 roughly in a column. Select them → *Arrange → Align → Center*. Then type the exact Top values.

## Step 7 — Lane B: Swipe Right → Complete (20 min)
Columns: **b0 = centre 800**, **b1 = centre 1020**.

| ID | Shape | Left | Top | W × H | Label |
|---|---|---|---|---|---|
| B1 | PARA | 720 | 790 | 160 × 60 | Input: user drags a task row right |
| B2 | RECT | 720 | 890 | 160 × 60 | Detect swipe; show teal Complete background (G02) |
| B3 | DIAM | 730 | 975 | 140 × 90 | Dragged past 50% (or fast fling)? |
| B4 | RECT | 940 | 990 | 160 × 60 | Row springs back; no change |
| B5 | RECT | 720 | 1090 | 160 × 60 | Identify action = **COMPLETE** |
| B6 | DIAM **2 px** | 730 | 1175 | 140 × 90 | Task already COMPLETED today? |
| B7 | PARA | 940 | 1190 | 160 × 60 | **Prevent double completion:** spring back; snackbar "already completed" (G09) |
| B8 | RECT | 720 | 1290 | 160 × 60 | Set today's status = COMPLETED; save time |
| B9 | RECT | 720 | 1390 | 160 × 60 | Update progress (3/5 → 4/5, 80%); tick + strikethrough (G04) |
| B10 | PARA **success** | 720 | 1490 | 160 × 60 | Snackbar "'Breakfast' completed" + **Undo** |
| B11 | DIAM | 730 | 1575 | 140 × 90 | Undo tapped (within 10 s)? |
| B12 | RECT | 940 | 1590 | 160 × 60 | Set back to PENDING; recalculate; snackbar "Marked as pending" |
| B99 | OVAL | 730 | 1795 | 140 × 50 | End: checklist updated |

## Step 8 — Lane C: Shake → Reset (25 min)
Columns: **c0 = centre 1380**, **c1 = centre 1600**.

| ID | Shape | Left | Top | W × H | Label |
|---|---|---|---|---|---|
| C1 | PARA | 1300 | 790 | 160 × 60 | Input: user shakes the phone |
| C2 | RECT | 1300 | 890 | 160 × 60 | Read accelerometer; calculate shake strength |
| C3 | DIAM | 1310 | 975 | 140 × 90 | Strength above threshold (≈ 2.7 g)? |
| C4 | DIAM | 1300 | 1075 | **160 × 90** | Enabled, S17 visible, no dialog, 3 s cooldown passed? |
| C5 | RECT | 1300 | 1190 | 160 × 60 | Identify action = **RESET**; short vibration |
| C6 | DIAM | 1310 | 1275 | 140 × 90 | Any tasks completed today? |
| C7 | PARA | 1520 | 1290 | 160 × 60 | Snackbar "Nothing to reset — no tasks completed today" (G12) |
| C8 | PARA | 1300 | 1390 | 160 × 60 | Show dialog D07 "Reset today's checklist?" (G10) [Cancel] [Reset] |
| C9 | DIAM **2 px** | 1310 | 1475 | 140 × 90 | User confirms "Reset"? |
| C10 | RECT | 1520 | 1490 | 160 × 60 | **Cancelled:** keep current statuses; start cooldown |
| C11 | RECT | 1300 | 1590 | 160 × 60 | Set **only today's** rows to PENDING; clear completion times |
| C12 | RECT | 1300 | 1690 | 160 × 60 | Update progress to 0%; refresh rows |
| C13 | PARA **success** | 1300 | 1790 | 160 × 60 | Snackbar "Today's checklist reset" (G11) |
| C14 | RECT | 1300 | 1890 | 160 × 60 | Start 3 s cooldown |
| C99 | OVAL | 1310 | 1995 | 140 × 50 | End |

**Red "never deleted" note** at (1520, 1580), 160 × 140, Note style with `strokeColor=#BA1A1A;strokeWidth=2;`:
> "Reset never deletes: task definitions, routines, past days' records, medical records."

Connect it to C11 with a **dashed line, no arrow**:
```
endArrow=none;dashed=1;strokeColor=#BA1A1A;html=1;
```

---

## Step 9 — Connectors (40 min)

**How to draw one:** hover over the source shape until the blue arrows appear, then drag from the blue arrow on the correct side to the target. Paste the connector style. Then fix the exit and entry sides by adding to the style:

| Direction | Add to the style |
|---|---|
| ↓ down (bottom → top) | `exitX=0.5;exitY=1;entryX=0.5;entryY=0;` |
| → right (right → left) | `exitX=1;exitY=0.5;entryX=0;entryY=0.5;` |
| ← left (left → right) | `exitX=0;exitY=0.5;entryX=1;entryY=0.5;` |
| ↑ up (top → bottom) | `exitX=0.5;exitY=0;entryX=0.5;entryY=1;` |
| into a target's **right side** from the right | `exitX=1;exitY=0.5;entryX=1;entryY=0.5;` |

**Labels:** double-click the line and type. **Routed lines:** select the line, then drag its vertical-segment handle (the small diamond in the middle of a segment) until it snaps to the x given. With grid 8, the values are 552, 1128 and 1712.

### Shared start

| # | From → To | Direction | Label | Route |
|---|---|---|---|---|
| 1 | GS0 → GS0a | ↓ | | straight |
| 2 | GS0a → GS0b | ↓ | | straight |
| 3 | GS0b → GS0c | ← | **Yes** (first visit) | straight, at y 420 |
| 4 | GS0b → GS0d | ↓ | **No** | straight |
| 5 | GS0c → GS0d | from GS0c bottom → GS0d **left** (`exitX=0.5;exitY=1;entryX=0;entryY=0.5;`) | | down to y 520, then right |
| 6 | GS0d → GS0e | ↓ | | straight |
| 7 | GS0e → A1 | from GS0e **left** vertex → A1 top (`exitX=0;exitY=0.5;entryX=0.5;entryY=0;`) | **Swipe left** | left along y 620 to x 220, then down through the Lane A header |
| 8 | GS0e → B1 | GS0e bottom → B1 top | **Swipe right** | down to y 696, left to x 800, down |
| 9 | GS0e → C1 | from GS0e **right** vertex → C1 top (`exitX=1;exitY=0.5;entryX=0.5;entryY=0;`) | **Shake** | right along y 620 to x 1380, then down |

### Lane A

| # | From → To | Direction | Label | Route |
|---|---|---|---|---|
| 10 | A1 → A2 | ↓ | | |
| 11 | A2 → A3 | ↓ | | |
| 12 | A3 → A5 | ↓ | **Yes** | |
| 13 | A3 → A4 | → | **No** | |
| 14 | A4 → A99 | into A99's **right** side | | right to **x 552**, down to y 1820, left into A99 |
| 15 | A5 → A6 | ↓ | | |
| 16 | A6 → A7 | ↓ | | |
| 17 | A7 → A9 | ↓ | **Yes — Delete** | |
| 18 | A7 → A8 | → | **No — Cancel** | |
| 19 | A8 → A8a | ↓ | | |
| 20 | A9 → A10 | ↓ | | |
| 21 | A10 → A12 | ↓ | **Yes** | |
| 22 | A10 → A11 | → | **No** | |
| 23 | A11 → A8a | ↑ | | straight up (45 px) |
| 24 | A12 → A13 | ↓ | | |
| 25 | A13 → A99 | ↓ | | |

### Lane B

| # | From → To | Direction | Label | Route |
|---|---|---|---|---|
| 26 | B1 → B2 | ↓ | | |
| 27 | B2 → B3 | ↓ | | |
| 28 | B3 → B5 | ↓ | **Yes** | |
| 29 | B3 → B4 | → | **No** | |
| 30 | B4 → B99 | into B99's **right** side | | right to **x 1128**, down to y 1820, left |
| 31 | B5 → B6 | ↓ | | |
| 32 | B6 → B7 | → | **Yes** (already done) | |
| 33 | B6 → B8 | ↓ | **No** | |
| 34 | B7 → B99 | into B99's right side | | right to x 1128, then joins line 30 |
| 35 | B8 → B9 | ↓ | | |
| 36 | B9 → B10 | ↓ | | |
| 37 | B10 → B11 | ↓ | | |
| 38 | B11 → B12 | → | **Yes** | |
| 39 | B11 → B99 | ↓ | **No** (timeout) | straight down past the empty row 15 |
| 40 | B12 → B99 | into B99's right side | | right to x 1128, then joins line 30 |

> Here "Yes" leaves to the **right** (B6, B11) because the source puts those steps in the side column. That's fine as long as every exit is labelled.

### Lane C

| # | From → To | Direction | Label | Route |
|---|---|---|---|---|
| 41 | C1 → C2 | ↓ | | |
| 42 | C2 → C3 | ↓ | | |
| 43 | C3 → C4 | ↓ | **Yes** | |
| 44 | C3 → C99 | into C99's **right** side | **No** (too weak) | right to **x 1712**, down to y 2020, left into C99 |
| 45 | C4 → C5 | ↓ | **Yes** | |
| 46 | C4 → C99 | into C99's right side | **No** (ignored) | right to x 1712, joins line 44 |
| 47 | C5 → C6 | ↓ | | |
| 48 | C6 → C8 | ↓ | **Yes** | |
| 49 | C6 → C7 | → | **No** | |
| 50 | C7 → C99 | into C99's right side | | right to x 1712, joins line 44 |
| 51 | C8 → C9 | ↓ | | |
| 52 | C9 → C11 | ↓ | **Yes — Reset** | |
| 53 | C9 → C10 | → | **No — Cancel** | |
| 54 | C10 → C99 | into C99's right side | | right to x 1712, joins line 44 |
| 55 | C11 → C12 | ↓ | | |
| 56 | C12 → C13 | ↓ | | |
| 57 | C13 → C14 | ↓ | | |
| 58 | C14 → C99 | ↓ | | |

**Collector lines (14/30/34/40 and 44/46/50/54).** Several lines share one vertical track into an End oval. They should lie exactly on top of each other on that track, so they read as one line. If the arrowheads pile up, keep the arrowhead on one line only and set `endArrow=none` on the others.

## Step 10 — Final touches (10 min)
1. Optional, on the **Annotations** layer: small dialog thumbnails next to A6 and C8 (a 120 × 80 rounded rect `#E5E9E8` with the dialog title and two tiny buttons), joined to the step with a dashed line, no arrow.
2. Footer: "PetCare Design · Page 09 of 13 · v1 · [date]" at (40, 2210).
3. *Arrange → Order:* make sure no connector is hidden behind a shape. Select all connectors (*Edit → Select Edges*) → *Arrange → To Front*.
4. Check text fit at 100% zoom. If a label is clipped, set font 11 or shorten it. Keep the full sentence in the design-decisions note or the source file.

## Step 11 — Self-check, then ask for Review 3
- ☐ 49 shapes: 6 shared start + 15 in lane A + 13 in lane B + 15 in lane C, all IDs exactly as listed
- ☐ 58 connectors, every decision exit labelled
- ☐ One start (GS0); 4 End ovals (A8a, A99, B99, C99)
- ☐ A7, B6 and C9 have 2 px borders
- ☐ Threshold check (A3/B3) comes **before** "Identify action" (A5/B5), as in the source
- ☐ The "never deleted" note is joined to C11
- ☐ The design-decisions note is titled "adjustable", not "rules"
- ☐ Nothing overlaps; lines don't cross shapes
- ☐ Saved, uncompressed

Then tell me **"review page 09"**.
