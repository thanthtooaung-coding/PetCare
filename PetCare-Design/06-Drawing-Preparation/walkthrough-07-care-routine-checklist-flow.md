# Walkthrough — Page `07 - Care Routine & Checklist Flow` (FC6)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/care-routine-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 2500 × 2400.** Rows: **y = 220 + row × 100** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 3–3½ hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `07 - Care Routine & Checklist Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 2500 × 2400** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "07 — FC6 Care Routine & Checklist Generation". Subtitle: "Create routine · Personalise & generate checklist · View/complete · Edit/delete · Quick add · Source: 02-Flowcharts/care-routine-flow.md".
5. Footer at (40, 2360): "PetCare Design · Page 07 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 2080 | 1300 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Lane A | Vertical swimlane | 40 | 180 | 720 × 2120 | Header "A · Create routine & generate checklist", fill `#B2EFEC` |
| Lane B | Vertical swimlane | 800 | 180 | 760 × 2120 | Header "B · View & complete checklist", fill `#DCEFE0` |
| Lane C | Vertical swimlane | 1600 | 180 | 400 × 2120 | Header "C · Edit & delete routine", fill `#F6EBD9` |
| Lane D | Vertical swimlane | 2040 | 180 | 420 × 2120 | Header "D · Quick Add Task (B01)", fill `#FFDBC8` |
| Note "task loop" | Note | 304 | 1168 | 200 × 112 | "Repeat for each daily / weekly task (supplies, time, notes, optional image)". Dashed line to C11 |
| Reference "→ FC3" | Predefined Process | 320 | 590 | 160 × 60 | "→ FC3 Add Pet" (a reference, not a step ID). Arrow from C3b ↓ into it |

Lane headers end at y 220; the first shapes (row 1) start at y 290.

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: Lane A — Create & generate

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| C1 | Terminator | 90 | 295 | 140 × 50 | Start: user taps "New routine" (S17 FAB or Pet Details) |  |
| C2 | Data | 80 | 390 | 160 × 60 | Show Create Routine (S18) |  |
| C3a | Decision | 90 | 475 | 140 × 90 | (before C3) User has at least one pet? |  |
| C3b | Data | 320 | 490 | 160 × 60 | Show "Add a pet first" + "Add pet" button (→ FC3) |  |
| C3 | Data | 80 | 590 | 160 × 60 | Input: select pet (pre-filled if opened from a pet) |  |
| C4 | Data | 80 | 690 | 160 × 60 | Input: routine name, start date, notes |  |
| C5 | Data | 60 | 790 | 200 × 60 | Input: switch "Include Bella's feeding, medication & grooming schedules" (default ON) |  |
| C6 | Data | 80 | 890 | 160 × 60 | Input: tap "+ Add task" → bottom sheet B03 |  |
| C7 | Data | 60 | 990 | 200 × 60 | Input: task name, category, Daily/Weekly (+ weekdays), time, supplies, notes, optional image |  |
| C8 | Decision | 90 | 1075 | 140 × 90 | Task fields valid? |  |
| C9 | Data | 320 | 1090 | 160 × 60 | Show error under invalid fields in the sheet | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| C10 | Process | 60 | 1190 | 200 × 60 | Add task to the routine's task list (shown under "Daily tasks" or "Weekly tasks") |  |
| C11 | Decision | 90 | 1275 | 140 × 90 | Add another task? |  |
| C12 | Process | 80 | 1390 | 160 × 60 | Tap "Generate checklist"; validate routine |  |
| C13 | Decision | 90 | 1475 | 140 × 90 | Pet chosen, name filled and at least 1 task? |  |
| C14 | Data | 320 | 1490 | 160 × 60 | Show error (e.g. "Add at least one task") | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| C15 | Process | 60 | 1590 | 200 × 60 | Personalise: add pet's allergy/diet notes to Feeding tasks; add pet's schedules if switch is … | **2 px border** (`strokeWidth=2;`) |
| C16 | Process | 60 | 1690 | 200 × 60 | Generate: pick tasks due on start date; sort by time; group into Morning / Afternoon / Evening | **2 px border** (`strokeWidth=2;`) |
| C17 | Data | 80 | 1790 | 160 × 60 | Show checklist preview: "6 tasks today · 2 weekly tasks this week" |  |
| C18 | Decision | 90 | 1875 | 140 × 90 | User taps "Save routine"? |  |
| C19 | Process | 80 | 1990 | 160 × 60 | Save CareRoutine + CareTasks; create today's task rows (status PENDING) |  |
| C20 | Decision | 90 | 2075 | 140 × 90 | Task reminders ON (Settings)? |  |
| C20a | Predefined Process | 320 | 2090 | 160 × 60 | → FC1 Part B: schedule daily/weekly task reminders |  |
| C21 | Data | 80 | 2190 | 160 × 60 | Show snackbar "Checklist created for Bella" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: Lane B — View & complete

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| V1 | Process | 820 | 290 | 200 × 60 | Open Care Checklist (S17): load today's tasks for the selected pet ("All pets" by default) |  |
| V2 | Decision | 850 | 375 | 140 × 90 | Any tasks today? |  |
| V3 | Data | 1080 | 390 | 160 × 60 | Empty state "No tasks for today" + "Create routine" (→ C1) |  |
| V4 | Process | 840 | 490 | 160 × 60 | Calculate progress = completed ÷ total × 100 |  |
| V99 | Terminator | 1090 | 495 | 140 × 50 | End |  |
| V5 | Data | 820 | 590 | 200 × 60 | Show progress bar "3 of 5 done · 60%", filter chips (All / Pending / Completed), task rows |  |
| V6 | Data | 840 | 690 | 160 × 60 | Input: user action |  |
| V8 | Process | 1320 | 690 | 160 × 60 | Show only Pending or only Completed tasks (view pending / view completed) |  |
| V7 | Decision (wide) | 820 | 775 | 200 × 90 | Which action? |  |
| V10 | Decision | 850 | 875 | 140 × 90 | Task currently Completed? |  |
| V20 | Predefined Process | 1320 | 890 | 160 × 60 | Open Task Details (S19): view, edit task, mark complete, delete |  |
| V12 | Process | 840 | 990 | 160 × 60 | Set to COMPLETED; save time completed |  |
| V11 | Process | 1080 | 990 | 160 × 60 | Set back to PENDING (untick) |  |
| V30 | Predefined Process | 1320 | 990 | 160 × 60 | → FC8 Gesture Control (8A / 8B / 8C) |  |
| V13 | Process | 840 | 1090 | 160 × 60 | Recalculate progress |  |
| V40 | Predefined Process | 1320 | 1090 | 160 × 60 | → FC7 Task Delegation, type "Daily checklist" |  |
| V14 | Decision | 850 | 1175 | 140 × 90 | All tasks completed now? |  |
| V15 | Data | 1080 | 1190 | 160 × 60 | Show celebration snackbar "All done for today!" with a paw icon | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: Lane C — Edit & delete routine

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| E1 | Data | 1620 | 290 | 160 × 60 | Show S18 in edit mode with routine and tasks |  |
| E2 | Data | 1620 | 390 | 160 × 60 | Input: change name, add/edit/remove tasks (B03) |  |
| E3 | Process | 1620 | 490 | 160 × 60 | Tap "Save changes"; validate (same rules as C13) |  |
| E4 | Decision | 1630 | 575 | 140 × 90 | Valid? |  |
| E5 | Data | 1820 | 590 | 160 × 60 | Show errors | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| E6 | Process | 1620 | 690 | 160 × 60 | Update routine; regenerate today's and future checklist rows |  |
| E7 | Data | 1620 | 790 | 160 × 60 | Snackbar "Routine updated" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| X1 | Data | 1600 | 990 | 200 × 60 | Show dialog D05 "Delete 'Bella's daily care'? Its tasks will be removed from future … |  |
| X2 | Decision | 1630 | 1075 | 140 × 90 | User taps "Delete"? |  |
| X3 | Process | 1620 | 1190 | 160 × 60 | Deactivate routine and its tasks; remove today's rows for them; cancel reminders |  |
| X4 | Data | 1620 | 1290 | 160 × 60 | Snackbar "Routine deleted" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: Lane D — Quick Add Task

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| Q1 | Terminator | 2090 | 295 | 140 × 50 | Start: Dashboard "Add task" |  |
| Q2 | Data | 2080 | 390 | 160 × 60 | Show sheet B01: pet, task name, category, Daily/Weekly, time |  |
| Q3 | Decision | 2090 | 475 | 140 × 90 | Valid? |  |
| Q4 | Data | 2280 | 490 | 160 × 60 | Field errors | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| Q5 | Decision | 2090 | 575 | 140 × 90 | Pet already has a routine? |  |
| Q6 | Process | 2080 | 690 | 160 × 60 | Add task to the pet's first active routine |  |
| Q7 | Process | 2280 | 690 | 160 × 60 | Create routine "{Pet}'s routine" automatically and add the task |  |
| Q8 | Process | 2080 | 790 | 160 × 60 | If due today, add a PENDING row; recalculate progress |  |
| Q9 | Data | 2080 | 890 | 160 × 60 | Snackbar "Task added · View" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| Q10 | Terminator | 2090 | 995 | 140 × 50 | End: Dashboard refreshed |  |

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
| 1 | C1 → C2 | ↓ |  | straight down |
| 2 | C2 → C3a | ↓ |  | straight down |
| 3 | C3a → C3 | ↓ | **Yes** | straight down |
| 4 | C3a → C3b | → | **No** | straight |
| 5 | C3 → C4 | ↓ |  | straight down |
| 6 | C4 → C5 | ↓ |  | straight down |
| 7 | C5 → C6 | ↓ |  | straight down |
| 8 | C6 → C7 | ↓ |  | straight down |
| 9 | C7 → C8 | ↓ |  | straight down |
| 10 | C8 → C10 | ↓ | **Yes** | straight down |
| 11 | C8 → C9 | → | **No** | straight |
| 12 | C9 → C7 | ↑← |  | up from C9's top to y 1020, left into C7's right side |
| 13 | C10 → C11 | ↓ |  | straight down |
| 14 | C11 → C6 | ↑ edge | **Yes** | leave C11's **left** vertex, left to **x 64**, up to y 920, right into C6's left side |
| 15 | C11 → C12 | ↓ | **No** | straight down |
| 16 | C12 → C13 | ↓ |  | straight down |
| 17 | C13 → C15 | ↓ | **Yes** | straight down |
| 18 | C13 → C14 | → | **No** | straight |
| 19 | C14 → C4 | ↑ edge |  | right to **x 528**, up to y 720, left into C4's right side |
| 20 | C15 → C16 | ↓ |  | straight down |
| 21 | C16 → C17 | ↓ |  | straight down |
| 22 | C17 → C18 | ↓ |  | straight down |
| 23 | C18 → C19 | ↓ | **Yes** | straight down |
| 24 | C18 → C4 | ↑ edge | **No ("Back to edit")** | right vertex → right to x 528, joins C14's return line; label "No (Back to edit)" |
| 25 | C19 → C20 | ↓ |  | straight down |
| 26 | C20 → C20a | → | **Yes** | straight |
| 27 | C20 → C21 | ↓ | **No** | straight down |
| 28 | C20a → C21 | ↓← |  | down to y 2220, left into C21's **right** side |
| 29 | C21 → V1 | jump |  | Jump circle **V1**: put one beside C21 (arrow into the circle) and one beside V1 (arrow from the circle into V1) |
| 30 | V1 → V2 | ↓ |  | straight down |
| 31 | V2 → V4 | ↓ | **Yes** | straight down |
| 32 | V2 → V3 | → | **No** | straight |
| 33 | V3 → V99 | ↓ |  | straight down |
| 34 | V4 → V5 | ↓ |  | straight down |
| 35 | V5 → V6 | ↓ |  | straight down |
| 36 | V6 → V7 | ↓ |  | straight down |
| 37 | V8 → V5 | ↑ shared |  | right to **x 1540**, up to y 620, left into V5's right side |
| 38 | V7 → V8 | → bus ↑ | **Filter** | right vertex → bus at **x 1040** → up to y 720 → right into V8 |
| 39 | V7 → V10 | ↓ | **Tick checkbox** | straight down |
| 40 | V7 → V20 | → bus ↓ | **Tap task** | bus x 1040 → down to y 920 → right into V20 |
| 41 | V7 → V30 | → bus ↓ | **Swipe / shake** | bus x 1040 → y 1020 → V30 |
| 42 | V7 → E1 | jump | **Edit routine** | Jump circle **E**: put one beside V7 (arrow into the circle) and one beside E1 (arrow from the circle into E1) |
| 43 | V7 → X1 | jump | **Delete routine** | Jump circle **X**: put one beside V7 (arrow into the circle) and one beside X1 (arrow from the circle into X1) |
| 44 | V7 → V40 | → bus ↓ | **Share** | bus x 1040 → y 1120 → V40 |
| 45 | V7 → V99 | → bus ↑ | **Back** | bus x 1040 → up to y 520 → right into V99's left side |
| 46 | V10 → V11 | →↓ | **Yes** | leave right, turn down into V11 top |
| 47 | V10 → V12 | ↓ | **No** | straight down |
| 48 | V20 → V5 | ↑ shared |  | right to x 1540, joins the shared return line |
| 49 | V12 → V13 | ↓ |  | straight down |
| 50 | V11 → V13 | ↓← |  | down to y 1120, left into V13's **right** side |
| 51 | V30 → V5 | ↑ shared |  | right to x 1540, joins |
| 52 | V13 → V14 | ↓ |  | straight down |
| 53 | V40 → V5 | ↑ shared |  | right to x 1540, joins |
| 54 | V14 → V15 | → | **Yes** | straight |
| 55 | V14 → V5 | ↑ edge | **No** | leave V14's **left** vertex, left to **x 824**, up to y 620, right into V5's left side |
| 56 | V15 → V5 | ↑ shared |  | right to x 1540, joins |
| 57 | E1 → E2 | ↓ |  | straight down |
| 58 | E2 → E3 | ↓ |  | straight down |
| 59 | E3 → E4 | ↓ |  | straight down |
| 60 | E4 → E6 | ↓ | **Yes** | straight down |
| 61 | E4 → E5 | → | **No** | straight |
| 62 | E5 → E2 | ↑← |  | up from E5's top to y 420, left into E2's right side |
| 63 | E6 → E7 | ↓ |  | straight down |
| 64 | E7 → V1 | jump |  | Jump circle **V1**: put one beside E7 (arrow into the circle) and one beside V1 (arrow from the circle into V1) |
| 65 | X1 → X2 | ↓ |  | straight down |
| 66 | X2 → X3 | ↓ | **Yes** | straight down |
| 67 | X2 → V5 | jump | **No** | Jump circle **V5**: put one beside X2 (arrow into the circle) and one beside V5 (arrow from the circle into V5) |
| 68 | X3 → X4 | ↓ |  | straight down |
| 69 | X4 → V1 | jump |  | Jump circle **V1**: put one beside X4 (arrow into the circle) and one beside V1 (arrow from the circle into V1) |
| 70 | Q1 → Q2 | ↓ |  | straight down |
| 71 | Q2 → Q3 | ↓ |  | straight down |
| 72 | Q3 → Q5 | ↓ | **Yes** | straight down |
| 73 | Q3 → Q4 | → | **No** | straight |
| 74 | Q4 → Q2 | ↑← |  | up from Q4's top to y 420, left into Q2's right side |
| 75 | Q5 → Q6 | ↓ | **Yes** | straight down |
| 76 | Q5 → Q7 | →↓ | **No** | leave right, turn down into Q7 top |
| 77 | Q6 → Q8 | ↓ |  | straight down |
| 78 | Q7 → Q8 | ↓← |  | down to y 820, left into Q8's **right** side |
| 79 | Q8 → Q9 | ↓ |  | straight down |
| 80 | Q9 → Q10 | ↓ |  | straight down |

### Notes for this page
- **C3a comes before C3** (the source says "(before C3)"): draw C2 → C3a → (Yes) C3. C3a "No" → C3b → the "→ FC3 Add Pet" reference. (The source lists C3b → "C99", which doesn't exist; the FC3 reference replaces it.)
- **C15 Personalise + C16 Generate** together are the "generate personalised checklist" requirement: 2 px border, bold label.
- V7 has 8 exits on a bus at x 1040. "Edit routine" and "Delete routine" go to Lane C through jump circles **E** and **X**.
- **Layout change from the guide:** V99 is at (b1, row 3), so the shared return line into V5 (y 620) has a clear path.

## Step 5 — Self-check, then ask for review

- ☐ 63 shapes, every ID from the source present exactly once
- ☐ 80 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ Four lanes
- ☐ C15 + C16 emphasised
- ☐ V7 has 8 labelled exits
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 07"**.
