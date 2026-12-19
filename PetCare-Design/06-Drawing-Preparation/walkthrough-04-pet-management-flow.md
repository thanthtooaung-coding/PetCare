# Walkthrough — Page `04 - Pet Management Flow` (FC3)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/pet-management-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 2000 × 1900.** Rows: **y = 220 + row × 110** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 2½ hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `04 - Pet Management Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 2000 × 1900** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "04 — FC3 Pet Management Flow". Subtitle: "Add · Photo upload · View · Edit · Delete pet profiles · Source: 02-Flowcharts/pet-management-flow.md".
5. Footer at (40, 1860): "PetCare Design · Page 04 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 40 | 160 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Note "Photo sub-flow" | Note | 1400 | 160 | 560 × 120 | "PH1–PH6 photo sub-flow returns to the form it came from: A3 when adding, E2 when editing (E2: photo → PH1)." |
| Note "Pet field rules" | Note | 1400 | 320 | 560 × 300 | Copy the field-rules table from the source (name, type, breed, birth date, gender, weight, …) |

Optional: light background rectangles titled "Add", "Photo upload", "View", "Edit", "Delete" behind each group make the CRUD structure obvious. Draw them after the shapes and send them to back.

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: Top (open list)

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| P1 | Terminator | 810 | 195 | 140 × 50 | Start: user opens My Pets (S07) |  |
| P2 | Process | 800 | 300 | 160 × 60 | Load the user's pets |  |
| P3 | Decision | 810 | 395 | 140 × 90 | Any pets saved? |  |
| P4 | Data | 1040 | 410 | 160 × 60 | Show empty state "No pets yet" + "Add your first pet" button |  |
| P5 | Data | 800 | 520 | 160 × 60 | Show pet list (search bar, pet rows, FAB "Add pet") |  |
| P6 | Data | 800 | 630 | 160 × 60 | Input: user action |  |
| P7 | Decision (wide) | 780 | 715 | 200 × 110 | Which action? |  |
| P99 | Terminator | 1290 | 745 | 140 × 50 | End: return to previous screen |  |

### Shapes: Add

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| A1 | Data | 80 | 850 | 160 × 60 | Show Add Pet form (S08), empty |  |
| A2 | Decision | 90 | 945 | 140 × 90 | User taps photo circle? |  |
| A3 | Data | 80 | 1070 | 160 × 60 | Input: pet details (see field rules) |  |
| A4 | Process | 80 | 1180 | 160 × 60 | Tap "Save pet"; validate fields |  |
| A5 | Decision | 90 | 1275 | 140 × 90 | All required fields valid? |  |
| A6 | Data | 320 | 1290 | 160 × 60 | Show error under each invalid field; scroll to first error | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| A7 | Process | 80 | 1400 | 160 × 60 | Calculate age from birth date; save Pet (and photo) to storage |  |
| A8 | Decision | 90 | 1495 | 140 × 90 | Saved successfully? |  |
| A9 | Data | 320 | 1510 | 160 × 60 | Show snackbar "Couldn't save pet. Try again." | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| A10 | Data | 80 | 1620 | 160 × 60 | Show snackbar "Bella added" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: Photo upload

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| PH1 | Data | 560 | 960 | 160 × 60 | Show bottom sheet B02: Take photo / Choose from gallery / Remove photo / Cancel |  |
| PH2 | Decision | 570 | 1055 | 140 × 90 | Option chosen? |  |
| PH6 | Process | 800 | 1070 | 160 × 60 | Clear photo; show default paw avatar |  |
| PH3 | Decision | 570 | 1165 | 140 × 90 | Permission needed and granted? (camera only; the gallery picker needs none) |  |
| PH5 | Data | 800 | 1180 | 160 × 60 | Show dialog D12 "Camera access is off — open Settings to allow" | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| PH4 | Process | 560 | 1290 | 160 × 60 | Open camera/gallery; crop to square; show preview in the photo circle |  |

### Shapes: View + sub-flows

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| V1 | Process | 1040 | 850 | 160 × 60 | Load pet + summary (next feed, next medical due, next grooming, routine count) |  |
| V2 | Data | 1040 | 960 | 160 × 60 | Show Pet Details (S10) |  |
| V3 | Decision (wide) | 1020 | 1045 | 200 × 110 | Which action? |  |
| V4 | Predefined Process | 1280 | 1180 | 160 × 60 | → FC4 Feeding Schedule (S11) |  |
| V5 | Predefined Process | 1280 | 1290 | 160 × 60 | → FC5 Medical Records (S13) |  |
| V6 | Predefined Process | 1280 | 1400 | 160 × 60 | → FC4-G Grooming (S15) |  |
| V7 | Predefined Process | 1280 | 1510 | 160 × 60 | → FC6 Care Routine (S17 filtered to this pet) |  |
| V8 | Predefined Process | 1280 | 1620 | 160 × 60 | → FC7 Task Delegation, type "Care instructions" |  |

### Shapes: Edit

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| E1 | Data | 1520 | 1070 | 160 × 60 | Show Edit Pet (S09) with saved values filled in |  |
| E2 | Data | 1520 | 1180 | 160 × 60 | Input: change fields (photo → PH1) |  |
| E3 | Decision | 1530 | 1275 | 140 × 90 | User taps Back without saving and something changed? |  |
| E4 | Data | 1760 | 1290 | 160 × 60 | Show dialog D08 "Discard changes?" |  |
| E5 | Decision | 1770 | 1385 | 140 × 90 | Discard? |  |
| E6 | Process | 1520 | 1400 | 160 × 60 | Tap "Save changes"; validate |  |
| E7 | Decision | 1530 | 1495 | 140 × 90 | Valid? |  |
| E8 | Data | 1760 | 1510 | 160 × 60 | Show errors under fields | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| E9 | Process | 1520 | 1620 | 160 × 60 | Update Pet; recalculate age |  |
| E10 | Data | 1520 | 1730 | 160 × 60 | Show snackbar "Changes saved" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: Delete

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| PD1 | Data | 1020 | 1180 | 200 × 60 | Show dialog D01: "Delete Bella? This also deletes Bella's feeding schedules, medical records, … |  |
| PD2 | Decision | 1050 | 1275 | 140 × 90 | User taps "Delete"? |  |
| PD3 | Process | 1040 | 1400 | 160 × 60 | Delete pet and all linked records; cancel its reminders |  |
| PD4 | Data | 1040 | 1510 | 160 × 60 | Show snackbar "Bella deleted" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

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
| 1 | P1 → P2 | ↓ |  | straight down |
| 2 | P2 → P3 | ↓ |  | straight down |
| 3 | P3 → P5 | ↓ | **Yes** | straight down |
| 4 | P3 → P4 | → | **No** | straight |
| 5 | P4 → P6 | ↓← |  | down to y 660, left into P6's **right** side |
| 6 | P5 → P6 | ↓ |  | straight down |
| 7 | P6 → P7 | ↓ |  | straight down |
| 8 | P7 → A1 | ←↓ | **Add** | leave P7's left vertex, left along y 770 to x 600, down to **y 825**, left to x 160, down into A1 |
| 9 | P7 → V1 | →↓ | **Tap a pet** | leave right, turn down into V1 top |
| 10 | P7 → P99 | → | **Back** | straight |
| 11 | A1 → A2 | ↓ |  | straight down |
| 12 | A2 → PH1 | → | **Yes** | straight |
| 13 | A2 → A3 | ↓ | **No** | straight down |
| 14 | A3 → A4 | ↓ |  | straight down |
| 15 | A4 → A5 | ↓ |  | straight down |
| 16 | A5 → A7 | ↓ | **Yes** | straight down |
| 17 | A5 → A6 | → | **No** | straight |
| 18 | A6 → A3 | ↑← |  | up from A6's top to y 1100, left into A3's right side |
| 19 | A7 → A8 | ↓ |  | straight down |
| 20 | A8 → A10 | ↓ | **Yes** | straight down |
| 21 | A8 → A9 | → | **No** | straight |
| 22 | A9 → A3 | ↑← |  | right to **x 512**, up to y 1100, left into A3's right side (joins A6's line) |
| 23 | A10 → V2 | jump |  | Jump circle **V**: put one beside A10 (arrow into the circle) and one beside V2 (arrow from the circle into V2) |
| 24 | PH1 → PH2 | ↓ |  | straight down |
| 25 | PH2 → PH3 | ↓ | **Camera or Gallery** | straight down |
| 26 | PH2 → PH6 | → | **Remove** | straight |
| 27 | PH2 → A3 | jump | **Cancel** | Jump circle **F**: put one beside PH2 (arrow into the circle) and one beside A3 (arrow from the circle into A3) |
| 28 | PH6 → A3 | jump |  | Jump circle **F**: put one beside PH6 (arrow into the circle) and one beside A3 (arrow from the circle into A3) |
| 29 | PH3 → PH4 | ↓ | **Yes** | straight down |
| 30 | PH3 → PH5 | → | **No** | straight |
| 31 | PH5 → A3 | jump |  | Jump circle **F**: put one beside PH5 (arrow into the circle) and one beside A3 (arrow from the circle into A3) |
| 32 | PH4 → A3 | jump |  | Jump circle **F**: put one beside PH4 (arrow into the circle) and one beside A3 (arrow from the circle into A3) |
| 33 | V1 → V2 | ↓ |  | straight down |
| 34 | V2 → V3 | ↓ |  | straight down |
| 35 | V3 → E1 | → | **Edit** | straight right from V3's right vertex to E1 (passes over the bus start) |
| 36 | V3 → PD1 | ↓ | **Delete** | straight down |
| 37 | V3 → V4 | → bus | **Feeding** | right vertex → right to the bus at **x 1240**, down to y 1210, right into V4 |
| 38 | V3 → V5 | → bus | **Medical** | bus x 1240 → y 1320 → V5 |
| 39 | V3 → V6 | → bus | **Grooming** | bus x 1240 → y 1430 → V6 |
| 40 | V3 → V7 | → bus | **Routines** | bus x 1240 → y 1540 → V7 |
| 41 | V3 → V8 | → bus | **Share care instructions** | bus x 1240 → y 1650 → V8 |
| 42 | V3 → P2 | jump | **Back** | Jump circle **P**: put one beside V3 (arrow into the circle) and one beside P2 (arrow from the circle into P2) |
| 43 | V4 → V2 | ↑ shared |  | right to **x 1480**, up to y 990, left into V2's right side |
| 44 | V5 → V2 | ↑ shared |  | right to x 1480, joins the shared return line |
| 45 | V6 → V2 | ↑ shared |  | right to x 1480, joins |
| 46 | V7 → V2 | ↑ shared |  | right to x 1480, joins |
| 47 | V8 → V2 | ↑ shared |  | right to x 1480, joins |
| 48 | E1 → E2 | ↓ |  | straight down |
| 49 | E2 → E3 | ↓ |  | straight down |
| 50 | E3 → E4 | → | **Yes** | straight |
| 51 | E3 → E6 | ↓ | **No** | straight down |
| 52 | E4 → E5 | ↓ |  | straight down |
| 53 | E5 → V2 | jump | **Yes** | Jump circle **V**: put one beside E5 (arrow into the circle) and one beside V2 (arrow from the circle into V2) |
| 54 | E5 → E2 | ↑ edge | **No (Keep editing)** | right to **x 1952**, up to y 1210, left into E2's right side |
| 55 | E6 → E7 | ↓ |  | straight down |
| 56 | E7 → E9 | ↓ | **Yes** | straight down |
| 57 | E7 → E8 | → | **No** | straight |
| 58 | E8 → E2 | ↑ edge |  | right to x 1952, joins E5's return line |
| 59 | E9 → E10 | ↓ |  | straight down |
| 60 | E10 → V2 | jump |  | Jump circle **V**: put one beside E10 (arrow into the circle) and one beside V2 (arrow from the circle into V2) |
| 61 | PD1 → PD2 | ↓ |  | straight down |
| 62 | PD2 → PD3 | ↓ | **Yes** | straight down |
| 63 | PD2 → V2 | ↑ edge | **No (Cancel)** | leave PD2's left vertex, left to **x 992**, up to y 990, right into V2's left side |
| 64 | PD3 → PD4 | ↓ |  | straight down |
| 65 | PD4 → P2 | jump |  | Jump circle **P**: put one beside PD4 (arrow into the circle) and one beside P2 (arrow from the circle into P2) |

### Notes for this page
- **Layout change from the guide:** V4–V8 sit at rows 9–13 (not 8–12), so V3's "Edit" exit runs straight to E1 without crossing V4.
- V3 has 8 exits: Edit (right, straight), the five sub-flows (right, then down the bus at x 1240), Delete (down), Back (jump P).

## Step 5 — Self-check, then ask for review

- ☐ 46 shapes, every ID from the source present exactly once
- ☐ 65 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ CRUD visible: Add, View, Edit, Delete groups
- ☐ D01 delete warning text in PD1
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 04"**.
