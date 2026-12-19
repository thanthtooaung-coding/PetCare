# Walkthrough — Page `05 - Feeding & Grooming Flow` (FC4 + FC4-G)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/feeding-schedule-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 2400 × 1900.** Rows: **y = 220 + row × 110** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 3 hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `05 - Feeding & Grooming Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 2400 × 1900** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "05 — FC4 Feeding Schedule & FC4-G Grooming". Subtitle: "Add/edit/delete schedules, mark fed (no double completion), grooming tasks · Source: 02-Flowcharts/feeding-schedule-flow.md".
5. Footer at (40, 1860): "PetCare Design · Page 05 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 1260 | 1620 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Container FC4 | Vertical swimlane | 40 | 136 | 1120 × 1704 | Header "FC4 — Feeding Schedule", fill `#B2EFEC` |
| Container FC4-G | Vertical swimlane | 1220 | 136 | 1140 × 1704 | Header "FC4-G — Grooming", fill `#F6EBD9` |
| Note "Feeding field rules" | Note | 700 | 1300 | 440 × 500 | Copy the feeding field-rules table from the source |
| Note "Differences from FC4" | Note | 1240 | 1300 | 1100 × 300 | Copy the "Differences from FC4" table from the source (grooming section) |

Container headers are 40 px, so they end at y 176, above F1/GR1 (top 195).

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: FC4 Feeding — list

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| F1 | Terminator | 510 | 195 | 140 × 50 | Start: user opens Feeding Schedule (S11) for a pet |  |
| F2 | Process | 500 | 300 | 160 × 60 | Load the pet's feeding schedules and today's feeds |  |
| F3 | Decision | 510 | 395 | 140 × 90 | Any schedules? |  |
| F4 | Data | 720 | 410 | 160 × 60 | Show empty state "No feeding schedule yet" + "Add feeding" |  |
| F5 | Data | 500 | 520 | 160 × 60 | Show "Today" timeline (feeds with checkboxes) and "All schedules" list |  |
| F6 | Data | 500 | 630 | 160 × 60 | Input: user action |  |
| F7 | Decision (wide) | 480 | 715 | 200 × 110 | Which action? |  |
| F99 | Terminator | 950 | 635 | 140 × 50 | End: back to Pet Details (S10) |  |

### Shapes: FC4 Feeding — add / edit (one form S12)

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| F10 | Data | 60 | 850 | 160 × 60 | Show Add Feeding (S12), empty |  |
| F20 | Data | 280 | 850 | 160 × 60 | Show Edit Feeding (S12) with saved values |  |
| F11 | Data | 60 | 960 | 160 × 60 | Input: food name, quantity + unit, time(s), frequency, days, reminder, notes |  |
| F12 | Process | 60 | 1070 | 160 × 60 | Tap "Save"; validate |  |
| F13 | Decision | 70 | 1165 | 140 × 90 | Valid? |  |
| F14 | Data | 280 | 1180 | 160 × 60 | Show error under invalid fields | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| F15 | Decision | 70 | 1275 | 140 × 90 | Food matches a pet allergy? |  |
| F16 | Data | 280 | 1290 | 160 × 60 | Show warning dialog "Bella is allergic to chicken. Save anyway?" | PARA warning (`fillColor=#FFDBC8;strokeColor=#9A4600;strokeWidth=2;`) |
| F17 | Decision | 290 | 1385 | 140 × 90 | Save anyway? |  |
| F18 | Process | 60 | 1510 | 160 × 60 | Save FeedingSchedule; add today's remaining feeds to the checklist |  |
| F19 | Decision | 70 | 1605 | 140 × 90 | Reminder ON? |  |
| F19a | Predefined Process | 280 | 1620 | 160 × 60 | → FC1 Part B: schedule feeding reminders |  |
| F19b | Data | 60 | 1730 | 160 × 60 | Show snackbar "Feeding schedule saved" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: FC4 Feeding — delete, mark fed, share

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| F30 | Data | 500 | 850 | 160 × 60 | Show dialog D02 "Delete 'Dry kibble' schedule? Its reminders will stop." |  |
| F31 | Decision | 510 | 945 | 140 × 90 | User taps "Delete"? |  |
| F32 | Process | 500 | 1070 | 160 × 60 | Delete schedule; cancel its reminders; keep past completion history |  |
| F33 | Data | 500 | 1180 | 160 × 60 | Show snackbar "Schedule deleted" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| F40 | Decision | 730 | 835 | 140 × 90 | Feed already marked done today? | **2 px border** (`strokeWidth=2;`) |
| F42 | Process | 720 | 960 | 160 × 60 | Set today's task row for this feed to COMPLETED; record time |  |
| F41 | Data | 940 | 1070 | 160 × 60 | Show snackbar "Already marked as fed" (checkbox stays ticked) |  |
| F43 | Process | 720 | 1070 | 160 × 60 | Recalculate today's progress (dashboard & checklist update) |  |
| F44 | Data | 720 | 1180 | 160 × 60 | Show snackbar "Bella fed at 08:02 · Undo" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| F50 | Predefined Process | 940 | 850 | 160 × 60 | → FC7 Task Delegation, type "Feeding schedule" |  |

### Shapes: FC4-G Grooming

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| GR1 | Terminator | 1710 | 195 | 140 × 50 | Start: open Grooming (S15) |  |
| GR2 | Process | 1700 | 300 | 160 × 60 | Load grooming tasks; work out overdue / due today |  |
| GR3 | Decision | 1710 | 395 | 140 × 90 | Any tasks? |  |
| GR4 | Data | 1920 | 410 | 160 × 60 | Empty state "No grooming tasks" + "Add grooming task" |  |
| GR5 | Data | 1700 | 520 | 160 × 60 | Show filter chips + grooming cards |  |
| GR6 | Decision (wide) | 1680 | 605 | 200 × 110 | Which action? |  |
| GR99 | Terminator | 2150 | 635 | 140 × 50 | End: back to Pet Details (S10) |  |
| GR11 | Data | 1260 | 740 | 160 × 60 | Show S16 form; input type, title, frequency, start date, time, reminder, notes |  |
| GR13 | Decision | 1270 | 835 | 140 × 90 | Valid? |  |
| GR14 | Data | 1480 | 850 | 160 × 60 | Show field errors | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| GR18 | Process | 1260 | 960 | 160 × 60 | Save GroomingTask; set next due date; schedule reminder if ON (→ FC1-B) |  |
| GR19 | Data | 1260 | 1070 | 160 × 60 | Snackbar "Grooming task saved" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| GR30 | Data | 1700 | 740 | 160 × 60 | Dialog D04 "Delete 'Nail trimming'?" |  |
| GR31 | Decision | 1710 | 835 | 140 × 90 | Delete? |  |
| GR32 | Process | 1700 | 960 | 160 × 60 | Delete task; cancel reminders |  |
| GR33 | Data | 1700 | 1070 | 160 × 60 | Snackbar "Grooming task deleted" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| GR40 | Decision | 1930 | 725 | 140 × 90 | Already done today? | **2 px border** (`strokeWidth=2;`) |
| GR41 | Data | 2140 | 740 | 160 × 60 | Snackbar "Already done today" |  |
| GR42 | Process | 1920 | 850 | 160 × 60 | lastDone = today; nextDue = today + frequency; mark today's task row COMPLETED |  |
| GR44 | Data | 1920 | 960 | 160 × 60 | Snackbar "Done. Next: 4 Jan" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

Shape styles (paste via *Edit → Edit Style*):

- **Terminator:** `shape=mxgraph.flowchart.terminator;whiteSpace=wrap;html=1;fillColor=#B2EFEC;strokeColor=#00696B;fontFamily=Roboto;fontSize=12;fontColor=#002020;fontStyle=1;`
- **Process:** `rounded=0;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#3F4948;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`
- **Predefined Process:** `shape=process;whiteSpace=wrap;html=1;backgroundOutline=1;size=0.1;fillColor=#FFFFFF;strokeColor=#00696B;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`
- **Decision:** `rhombus;whiteSpace=wrap;html=1;fillColor=#F6EBD9;strokeColor=#6B5B45;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`
- **Data:** `shape=parallelogram;perimeter=parallelogramPerimeter;fixedSize=1;size=16;whiteSpace=wrap;html=1;fillColor=#FFDBC8;strokeColor=#9A4600;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`

A label marked "…" was shortened to fit. The full sentence is in the source file; put it in a Note if you want it on the page.

## Step 4 — Connectors

Connector style: `edgeStyle=orthogonalEdgeStyle;rounded=1;orthogonalLoop=1;html=1;strokeColor=#3F4948;strokeWidth=1.5;endArrow=block;endFill=1;fontFamily=Roboto;fontSize=11;labelBackgroundColor=#FFFFFF;`  
↓ = `exitX=0.5;exitY=1;entryX=0.5;entryY=0;` · → = `exitX=1;exitY=0.5;entryX=0;entryY=0.5;` · ← = `exitX=0;exitY=0.5;entryX=1;entryY=0.5;`. For bent routes, drag the segment handle to the x/y given (it snaps to the 8 px grid).

**Jump circles:** *Flowchart → On-page Reference*, 32 × 32, white with a `#3F4948` stroke and the letter inside (12 pt bold). Place them 24 px beside the shape they serve.

| # | From → To | Dir. | Label | Route |
|---|---|---|---|---|
| 1 | F1 → F2 | ↓ |  | straight down |
| 2 | F2 → F3 | ↓ |  | straight down |
| 3 | F3 → F5 | ↓ | **Yes** | straight down |
| 4 | F3 → F4 | → | **No** | straight |
| 5 | F4 → F6 | ↓← |  | down to y 660, left into F6's **right** side |
| 6 | F5 → F6 | ↓ |  | straight down |
| 7 | F6 → F7 | ↓ |  | straight down |
| 8 | F7 → F10 | ←↓ | **Add** | left vertex → left along y 770 to x 140, down into F10 |
| 9 | F7 → F20 | ←↓ | **Edit** | left vertex → left along y 770 to x 360, down into F20 |
| 10 | F7 → F30 | ↓ | **Delete** | straight down |
| 11 | F7 → F40 | →↓ | **Mark done** | right vertex → right along y 770 to x 800, down into F40 |
| 12 | F7 → F50 | →↓ | **Share** | right vertex → right along y 770 to x 1020, down into F50 |
| 13 | F7 → F99 | →↑ | **Back** | right vertex → right to x 1020, up into F99's bottom |
| 14 | F10 → F11 | ↓ |  | straight down |
| 15 | F20 → F11 | ↓← |  | down to y 990, left into F11's **right** side |
| 16 | F11 → F12 | ↓ |  | straight down |
| 17 | F12 → F13 | ↓ |  | straight down |
| 18 | F13 → F15 | ↓ | **Yes** | straight down |
| 19 | F13 → F14 | → | **No** | straight |
| 20 | F14 → F11 | ↑← |  | up from F14's top to y 990, left into F11's right side |
| 21 | F15 → F16 | → | **Yes** | straight |
| 22 | F15 → F18 | ↓ | **No** | straight down |
| 23 | F16 → F17 | ↓ |  | straight down |
| 24 | F17 → F18 | ↓← | **Yes** | down to y 1540, left into F18's **right** side |
| 25 | F17 → F11 | ↑ edge | **No** | right to **x 472**, up to y 990, left into F11's right side (joins F14's line) |
| 26 | F18 → F19 | ↓ |  | straight down |
| 27 | F19 → F19a | → | **Yes** | straight |
| 28 | F19 → F19b | ↓ | **No** | straight down |
| 29 | F19a → F19b | ↓← |  | down to y 1760, left into F19b's **right** side |
| 30 | F19b → F2 | jump |  | Jump circle **F2**: put one beside F19b (arrow into the circle) and one beside F2 (arrow from the circle into F2) |
| 31 | F30 → F31 | ↓ |  | straight down |
| 32 | F31 → F32 | ↓ | **Yes** | straight down |
| 33 | F31 → F5 | jump | **No** | Jump circle **F5**: put one beside F31 (arrow into the circle) and one beside F5 (arrow from the circle into F5) |
| 34 | F32 → F33 | ↓ |  | straight down |
| 35 | F33 → F2 | jump |  | Jump circle **F2**: put one beside F33 (arrow into the circle) and one beside F2 (arrow from the circle into F2) |
| 36 | F40 → F41 | →↓ | **Yes** | right vertex → right to **x 1128**, down to y 1100, left into F41's **right** side (avoids F50) |
| 37 | F40 → F42 | ↓ | **No** | straight down |
| 38 | F42 → F43 | ↓ |  | straight down |
| 39 | F41 → F5 | jump |  | Jump circle **F5**: put one beside F41 (arrow into the circle) and one beside F5 (arrow from the circle into F5) |
| 40 | F43 → F44 | ↓ |  | straight down |
| 41 | F44 → F5 | jump |  | Jump circle **F5**: put one beside F44 (arrow into the circle) and one beside F5 (arrow from the circle into F5) |
| 42 | F50 → F5 | jump |  | Jump circle **F5**: put one beside F50 (arrow into the circle) and one beside F5 (arrow from the circle into F5) |
| 43 | GR1 → GR2 | ↓ |  | straight down |
| 44 | GR2 → GR3 | ↓ |  | straight down |
| 45 | GR3 → GR5 | ↓ | **Yes** | straight down |
| 46 | GR3 → GR4 | → | **No** | straight |
| 47 | GR4 → GR6 | ↓← |  | down to y 660, left into GR6's **right** side |
| 48 | GR5 → GR6 | ↓ |  | straight down |
| 49 | GR6 → GR11 | ←↓ | **Add/Edit** | left vertex → left along y 660 to x 1340, down into GR11 |
| 50 | GR6 → GR30 | ↓ | **Delete** | straight down |
| 51 | GR6 → GR40 | →↓ | **Mark done** | right vertex → right along y 660 to x 2000, down into GR40 |
| 52 | GR6 → GR99 | → | **Back** | straight |
| 53 | GR11 → GR13 | ↓ |  | straight down |
| 54 | GR13 → GR18 | ↓ | **Yes** | straight down |
| 55 | GR13 → GR14 | → | **No** | straight |
| 56 | GR14 → GR11 | ↑← |  | up from GR14's top to y 770, left into GR11's right side |
| 57 | GR18 → GR19 | ↓ |  | straight down |
| 58 | GR19 → GR2 | jump |  | Jump circle **G2**: put one beside GR19 (arrow into the circle) and one beside GR2 (arrow from the circle into GR2) |
| 59 | GR30 → GR31 | ↓ |  | straight down |
| 60 | GR31 → GR32 | ↓ | **Yes** | straight down |
| 61 | GR31 → GR5 | jump | **No** | Jump circle **G5**: put one beside GR31 (arrow into the circle) and one beside GR5 (arrow from the circle into GR5) |
| 62 | GR32 → GR33 | ↓ |  | straight down |
| 63 | GR33 → GR2 | jump |  | Jump circle **G2**: put one beside GR33 (arrow into the circle) and one beside GR2 (arrow from the circle into GR2) |
| 64 | GR40 → GR41 | → | **Yes** | straight |
| 65 | GR40 → GR42 | ↓ | **No** | straight down |
| 66 | GR41 → GR5 | jump |  | Jump circle **G5**: put one beside GR41 (arrow into the circle) and one beside GR5 (arrow from the circle into GR5) |
| 67 | GR42 → GR44 | ↓ |  | straight down |
| 68 | GR44 → GR2 | jump |  | Jump circle **G2**: put one beside GR44 (arrow into the circle) and one beside GR2 (arrow from the circle into GR2) |

### Notes for this page
- **Layout change from the guide:** F99 is at row 4 (not 5), so "Share → F50" can turn down at x 1020 without crossing F99.
- **F10 and F20 both flow into F11:** one form (S12) serves Add and Edit. GR11 is labelled "Add/Edit" for the same reason.
- **F40 and GR40** are the "prevent double completion" decisions (2 px border).
- F19a and GR18 link to FC1 Part B (reminder scheduling). F19a is a Predefined Process. For GR18, add a small Note "→ FC1-B" joined with a dashed line.

## Step 5 — Self-check, then ask for review

- ☐ 51 shapes, every ID from the source present exactly once
- ☐ 68 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ Feeding and Grooming in separate containers
- ☐ F40 / GR40 have 2 px borders
- ☐ Allergy warning F16 uses the warning style
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 05"**.
