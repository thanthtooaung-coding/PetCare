# Walkthrough — Page `06 - Medical Records Flow` (FC5)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/medical-record-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 1800 × 2050.** Rows: **y = 220 + row × 110** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 2 hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `06 - Medical Records Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 1800 × 2050** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "06 — FC5 Medical Records Flow". Subtitle: "Vaccinations · Medications · Vet visits · Vaccination history · Source: 02-Flowcharts/medical-record-flow.md".
5. Footer at (40, 2010): "PetCare Design · Page 06 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 40 | 160 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Note "Record types and their fields" | Note | 1040 | 1540 | 720 × 380 | Copy the record-types table from the source (vaccination, medication, vet visit, other) |

No lanes on this page.

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: List & actions

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| MR1 | Terminator | 810 | 195 | 140 × 50 | Start: user opens Medical Records (S13) for a pet |  |
| MR2 | Process | 800 | 300 | 160 × 60 | Load the pet's records, newest first; mark upcoming items |  |
| MR3 | Decision | 810 | 395 | 140 × 90 | Any records? |  |
| MR4 | Data | 1040 | 410 | 160 × 60 | Empty state "No medical records yet" + "Add record" |  |
| MR5 | Data | 800 | 520 | 160 × 60 | Show "Upcoming" card + history timeline + filter chips |  |
| MR8 | Process | 560 | 630 | 160 × 60 | Filter the timeline by type (e.g. Vaccinations = vaccination history) |  |
| MR6 | Data | 800 | 630 | 160 × 60 | Input: user action |  |
| MR7 | Decision (wide) | 780 | 715 | 200 × 110 | Which action? |  |
| MR50 | Predefined Process | 1280 | 740 | 160 × 60 | → FC7 Task Delegation, type "Medication reminder" (active medications only) |  |
| MR99 | Terminator | 1530 | 525 | 140 × 50 | End: back to Pet Details (S10) |  |

### Shapes: Add record (type branches)

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| MR10 | Data | 320 | 850 | 160 × 60 | Show Add Medical Record (S14) |  |
| MR11 | Data | 320 | 960 | 160 × 60 | Input: select record type |  |
| MR12 | Decision (wide) | 300 | 1045 | 200 × 110 | Which type? |  |
| MR13a | Data | 80 | 1180 | 160 × 60 | Show & input vaccine fields (name, date given, next due date) |  |
| MR13b | Data | 320 | 1180 | 160 × 60 | Show & input medication fields (name, dosage, times per day, times, start, end) |  |
| MR13c | Data | 560 | 1180 | 160 × 60 | Show & input vet visit fields (reason, date & time, clinic) |  |
| MR13d | Data | 800 | 1180 | 160 × 60 | Show & input title, date |  |
| MR14 | Data | 320 | 1290 | 160 × 60 | Input: notes, reminder switch |  |
| MR15 | Process | 320 | 1400 | 160 × 60 | Tap "Save"; validate fields for this type |  |
| MR16 | Decision | 330 | 1495 | 140 × 90 | Valid? |  |
| MR17 | Data | 560 | 1510 | 160 × 60 | Show error under invalid fields (e.g. "Next due date must be after date given") | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| MR18 | Process | 320 | 1620 | 160 × 60 | Save MedicalRecord |  |
| MR19 | Decision | 330 | 1715 | 140 × 90 | Reminder ON and a future date/time exists? |  |
| MR19a | Predefined Process | 560 | 1730 | 160 × 60 | → FC1 Part B: schedule vaccination / medication / vet reminder |  |
| MR19b | Data | 320 | 1840 | 160 × 60 | Show snackbar "Record saved" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: View / edit / delete

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| MR20 | Data | 1280 | 850 | 160 × 60 | Show record details (S14 in read mode: all fields + Edit and Delete actions) |  |
| MR21 | Decision | 1290 | 945 | 140 × 90 | Which action? |  |
| MR22 | Data | 1520 | 960 | 160 × 60 | Switch S14 to edit mode with saved values |  |
| MR30 | Data | 1280 | 1070 | 160 × 60 | Show dialog D03 "Delete 'Rabies vaccination' record? This can't be undone." |  |
| MR31 | Decision | 1290 | 1165 | 140 × 90 | User taps "Delete"? |  |
| MR32 | Process | 1280 | 1290 | 160 × 60 | Delete record; cancel its reminders |  |
| MR33 | Data | 1280 | 1400 | 160 × 60 | Show snackbar "Record deleted" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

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
| 1 | MR1 → MR2 | ↓ |  | straight down |
| 2 | MR2 → MR3 | ↓ |  | straight down |
| 3 | MR3 → MR5 | ↓ | **Yes** | straight down |
| 4 | MR3 → MR4 | → | **No** | straight |
| 5 | MR4 → MR6 | ↓← |  | down to y 660, left into MR6's **right** side |
| 6 | MR5 → MR6 | ↓ |  | straight down |
| 7 | MR8 → MR5 | ↑→ |  | up from MR8's top to y 550, right into MR5's left side |
| 8 | MR6 → MR7 | ↓ |  | straight down |
| 9 | MR7 → MR8 | ←↑ | **Filter** | left vertex → left along y 770 to x 640, up into MR8's bottom; label "Filter (Vaccinations = vaccination history)" |
| 10 | MR7 → MR10 | ←↓ | **Add** | left vertex → left along y 770 to x 400, down into MR10 |
| 11 | MR7 → MR20 | → bus ↓ | **Tap record** | bus x 1240 → down to y 880 → right into MR20 |
| 12 | MR7 → MR50 | → | **Share medication** | right vertex → straight right along y 770 into MR50 |
| 13 | MR7 → MR99 | → bus ↑ | **Back** | right vertex → right to the bus at **x 1240**, up to y 550, right into MR99's left side |
| 14 | MR50 → MR5 | ↑← |  | up from MR50's top to y 550, left into MR5's right side |
| 15 | MR10 → MR11 | ↓ |  | straight down |
| 16 | MR11 → MR12 | ↓ |  | straight down |
| 17 | MR12 → MR13a | ←↓ | **Vaccination** | left vertex → left along y 1100 to x 160, down |
| 18 | MR12 → MR13b | ↓ | **Medication** | straight down |
| 19 | MR12 → MR13c | →↓ | **Vet Visit** | right vertex → right along y 1100 to x 640, down |
| 20 | MR12 → MR13d | →↓ | **Other** | right vertex → right along y 1100 to x 880, down |
| 21 | MR13a → MR14 | ↓ collector |  | down to the collector at **y 1272**, right to x 400, down into MR14 |
| 22 | MR13b → MR14 | ↓ |  | straight down |
| 23 | MR13c → MR14 | ↓ collector |  | collector y 1272 → x 400 → MR14 |
| 24 | MR13d → MR14 | ↓ collector |  | collector y 1272 → x 400 → MR14 |
| 25 | MR14 → MR15 | ↓ |  | straight down |
| 26 | MR15 → MR16 | ↓ |  | straight down |
| 27 | MR16 → MR18 | ↓ | **Yes** | straight down |
| 28 | MR16 → MR17 | → | **No** | straight |
| 29 | MR17 → MR14 | ↑← |  | up from MR17's top to y 1320, left into MR14's right side |
| 30 | MR18 → MR19 | ↓ |  | straight down |
| 31 | MR19 → MR19a | → | **Yes** | straight |
| 32 | MR19 → MR19b | ↓ | **No** | straight down |
| 33 | MR19a → MR19b | ↓← |  | down to y 1870, left into MR19b's **right** side |
| 34 | MR19b → MR2 | jump |  | Jump circle **A**: put one beside MR19b (arrow into the circle) and one beside MR2 (arrow from the circle into MR2) |
| 35 | MR20 → MR21 | ↓ |  | straight down |
| 36 | MR21 → MR22 | → | **Edit** | straight |
| 37 | MR21 → MR30 | ↓ | **Delete** | straight down |
| 38 | MR21 → MR5 | jump | **Back** | Jump circle **B**: put one beside MR21 (arrow into the circle) and one beside MR5 (arrow from the circle into MR5) |
| 39 | MR22 → MR12 | ←↓ | **MR14 (type can be changed** | leave left, turn down into MR12 top |
| 40 | MR30 → MR31 | ↓ |  | straight down |
| 41 | MR31 → MR32 | ↓ | **Yes** | straight down |
| 42 | MR31 → MR20 | ↑ edge | **No** | right vertex → right to **x 1720**, up to y 880, left into MR20's right side |
| 43 | MR32 → MR33 | ↓ |  | straight down |
| 44 | MR33 → MR2 | jump |  | Jump circle **A**: put one beside MR33 (arrow into the circle) and one beside MR2 (arrow from the circle into MR2) |

### Notes for this page
- **Layout change from the guide:** MR99 is at (m6, row 3) and MR7's right-hand exits use a bus at x 1240, so "Back" does not run through MR50.
- **MR12** is the key decision: one diamond, 4 labelled exits (Vaccination / Medication / Vet visit / Other). The four parallelograms in row 9 merge into MR14.
- MR22 → jump **M** → MR14. Add the note "type can be changed → MR12" beside the M circle.
- MR21 "Back" → jump **B** → MR5 (avoids crossing the bus).

## Step 5 — Self-check, then ask for review

- ☐ 32 shapes, every ID from the source present exactly once
- ☐ 44 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ MR12 has 4 labelled exits
- ☐ Vaccination-history label on the Filter arrow
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 06"**.
