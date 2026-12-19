# Walkthrough — Page `08 - Task Delegation Flow` (FC7)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/task-delegation-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 2200 × 1500.** Rows: **y = 220 + row × 100** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 2½ hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `08 - Task Delegation Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 2200 × 1500** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "08 — FC7 Task Delegation (SMS)". Subtitle: "Share care tasks by SMS: PetCare prepares the message, the Android SMS app sends it · Source: 02-Flowcharts/task-delegation-flow.md".
5. Footer at (40, 1460): "PetCare Design · Page 08 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 120 | 1160 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Lane "PetCare app" | Horizontal swimlane (`horizontal=0;`) | 40 | 120 | 2120 × 980 | Header (left, vertical text) "PetCare app", header fill `#B2EFEC`, body `#FAFCFB` |
| Lane "Android system" | Horizontal swimlane (`horizontal=0;`) | 40 | 1100 | 2120 × 380 | Header "Android system (outside PetCare)", header fill `#E5E9E8`, body `#F1F4F3` |
| Column box "Select what to share" | Rectangle, no fill, dashed `#BEC9C8` | 100 | 136 | 560 × 950 | Title 12 pt bold at top-left inside |
| Column box "Choose recipient" | same | 680 | 136 | 520 × 950 |  |
| Column box "Preview & send" | same | 1240 | 136 | 900 × 950 |  |
| Dashed box "Alternative (not used): direct SMS" | Rectangle, dashed `#6F7979`, no fill | 1440 | 580 | 680 × 180 | Inside: ALT-1 and ALT-2 from the source as two small grey rectangles with an arrow |
| Note "Share types & example messages" | Note | 96 | 976 | 520 × 112 | Short version of the share-types table from the source |

The lane headers are on the left (40 px wide), so content starts at x 80. Column boxes sit on the **Lanes** layer (send to back).

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: PetCare lane — select what to share

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| SM1 | Terminator | 150 | 195 | 140 × 50 | Start: user taps Share (from S17, S11, S13, S10 or S19) |  |
| SM2 | Data | 120 | 290 | 200 × 60 | Show Task Delegation (S20); share type pre-selected from where the user came from |  |
| SM3 | Data | 140 | 390 | 160 × 60 | Input: choose share type |  |
| SM4 | Data | 140 | 490 | 160 × 60 | Input: select pet |  |
| SM5 | Decision | 150 | 575 | 140 × 90 | Share type = Daily checklist? |  |
| SM6 | Data | 140 | 690 | 160 × 60 | Input: select checklist (routine) |  |
| SM7 | Decision | 150 | 775 | 140 × 90 | Routine has tasks for the chosen day? |  |
| SM7a | Data | 380 | 790 | 160 × 60 | Show "No tasks to share for this day" + "Create routine" link | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| SM8 | Data | 140 | 890 | 160 × 60 | Show items as a checkbox list; input: untick items not to share |  |

### Shapes: PetCare lane — choose recipient

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| SM9 | Decision | 710 | 175 | 140 × 90 | How will user enter the recipient? |  |
| SM10 | Data | 700 | 290 | 160 × 60 | Input: phone number (and optional name) |  |
| SM13 | Process | 700 | 490 | 160 × 60 | Tap "Generate message"; validate |  |
| SM14 | Decision | 710 | 575 | 140 × 90 | At least 1 item ticked? |  |
| SM15 | Data | 940 | 590 | 160 × 60 | Show "Select at least one item to share" | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| SM16 | Decision | 710 | 675 | 140 × 90 | Phone number valid? |  |
| SM17 | Data | 940 | 690 | 160 × 60 | Show error under phone field | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| SM12a | Process | 940 | 890 | 160 × 60 | Fill name and number from contact |  |

### Shapes: PetCare lane — preview & send

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| SM18 | Process | 1300 | 190 | 160 × 60 | Generate message text from template |  |
| SM19 | Data | 1300 | 290 | 160 × 60 | Show SMS Preview (S21): recipient, editable message, character count / SMS parts |  |
| SM20 | Decision (wide) | 1280 | 375 | 200 × 90 | User action? |  |
| SM21 | Data | 1540 | 390 | 160 × 60 | Input: edit message text (can't be empty) |  |
| SM22 | Decision | 1310 | 475 | 140 × 90 | Message empty? |  |
| SM22a | Data | 1540 | 490 | 160 × 60 | Show "Message can't be empty" | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| SM25 | Data | 1540 | 790 | 160 × 60 | Show dialog "No SMS app found. Copy message instead?" → copy to clipboard |  |
| SM27 | Data | 1820 | 890 | 160 × 60 | Show snackbar "Message ready in your SMS app" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| SM28 | Terminator | 2010 | 795 | 140 × 50 | End: back to the screen the user came from |  |

### Shapes: Android system lane

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| SM11 | Process | 940 | 1190 | 160 × 60 | Open phone's contact picker |  |
| SM12 | Decision | 950 | 1295 | 140 × 90 | Contact chosen? |  |
| SM23 | Process | 1300 | 1190 | 160 × 60 | Open phone's SMS app with number and message filled in |  |
| SM24 | Decision | 1310 | 1295 | 140 × 90 | SMS app available on this device? |  |
| SM26 | Process | 1820 | 1190 | 160 × 60 | User presses Send in SMS app and returns to PetCare |  |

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
| 1 | SM1 → SM2 | ↓ |  | straight down |
| 2 | SM2 → SM3 | ↓ |  | straight down |
| 3 | SM3 → SM4 | ↓ |  | straight down |
| 4 | SM4 → SM5 | ↓ |  | straight down |
| 5 | SM5 → SM6 | ↓ | **Yes** | straight down |
| 6 | SM5 → SM8 | →↓ | **No** | right vertex → right to **x 336**, down to y 920, left into SM8's **right** side |
| 7 | SM6 → SM7 | ↓ |  | straight down |
| 8 | SM7 → SM8 | ↓ | **Yes** | straight down |
| 9 | SM7 → SM7a | → | **No** | straight |
| 10 | SM7a → SM6 | ↑← |  | up from SM7a's top to y 720, left into SM6's right side (hop over the x 336 line) |
| 11 | SM8 → SM9 | jump |  | Jump circle **R**: put one beside SM8 (arrow into the circle) and one beside SM9 (arrow from the circle into SM9) |
| 12 | SM9 → SM10 | ↓ | **Type number** | straight down |
| 13 | SM9 → SM11 | →↓ hand-off | **Pick contact** | right vertex → right to **x 900**, down to y 1220, right into SM11's left side. Small label "hand-off to Android" |
| 14 | SM10 → SM13 | ↓ |  | straight down |
| 15 | SM13 → SM14 | ↓ |  | straight down |
| 16 | SM14 → SM16 | ↓ | **Yes** | straight down |
| 17 | SM14 → SM15 | → | **No** | straight |
| 18 | SM15 → SM8 | jump |  | Jump circle **S8**: put one beside SM15 (arrow into the circle) and one beside SM8 (arrow from the circle into SM8) |
| 19 | SM16 → SM18 | jump | **Yes** | Jump circle **G**: put one beside SM16 (arrow into the circle) and one beside SM18 (arrow from the circle into SM18) |
| 20 | SM16 → SM17 | → | **No** | straight |
| 21 | SM17 → SM9 | jump |  | Jump circle **R**: put one beside SM17 (arrow into the circle) and one beside SM9 (arrow from the circle into SM9) |
| 22 | SM12a → SM13 | →↑← |  | right side → right to **x 1152**, up to y 520, left into SM13's right side |
| 23 | SM18 → SM19 | ↓ |  | straight down |
| 24 | SM19 → SM20 | ↓ |  | straight down |
| 25 | SM20 → SM21 | → | **Edit text** | straight |
| 26 | SM20 → SM8 | jump | **Back** | Jump circle **S8**: put one beside SM20 (arrow into the circle) and one beside SM8 (arrow from the circle into SM8) |
| 27 | SM20 → SM22 | ↓ | **Send** | straight down |
| 28 | SM21 → SM19 | ↑← |  | up from SM21's top to y 320, left into SM19's right side |
| 29 | SM22 → SM22a | → | **Yes** | straight |
| 30 | SM22 → SM23 | ↓ hand-off | **No** | straight down across the lane boundary. Label "hand-off to Android" |
| 31 | SM22a → SM19 | jump |  | Jump circle **P**: put one beside SM22a (arrow into the circle) and one beside SM19 (arrow from the circle into SM19) |
| 32 | SM25 → SM28 | → |  | straight |
| 33 | SM27 → SM28 | →↑ |  | right side → right to x 2080, up into SM28's bottom |
| 34 | SM11 → SM12 | ↓ |  | straight down |
| 35 | SM12 → SM12a | →↑ return | **Yes** | right vertex → right to **x 1120**, up to y 920, left into SM12a's right side. Label "return to PetCare" |
| 36 | SM12 → SM9 | jump | **No (cancelled)** | Jump circle **R**: put one beside SM12 (arrow into the circle) and one beside SM9 (arrow from the circle into SM9) |
| 37 | SM23 → SM24 | ↓ |  | straight down |
| 38 | SM24 → SM26 | →↑ | **Yes** | right vertex → right along y 1340 to x 1900, up into SM26's bottom |
| 39 | SM24 → SM25 | ↓→↑ return | **No** | bottom vertex → down to y 1420, right to x 1620, up into SM25's bottom (hop over the y 1340 line). Label "return to PetCare" |
| 40 | SM26 → SM27 | ↑ return |  | straight up from SM26 into SM27's bottom. Label "return to PetCare" |

### Notes for this page
- **SMS behaviour (corrected):** PetCare opens the phone's own SMS app with the number and message pre-filled (SM23). The user presses Send there (SM26). PetCare never sends silently.
- **Layout changes from the guide:** SM28 is at (2080, row 6) and SM27 at (s6, row 7), so SM26 → SM27 is a straight line. The ALT box moved to (1440, 580).
- Every arrow that **crosses the lane boundary** carries a small label: "hand-off to Android" or "return to PetCare".

## Step 5 — Self-check, then ask for review

- ☐ 31 shapes, every ID from the source present exactly once
- ☐ 40 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ Android steps SM11, SM12, SM23, SM24, SM26 inside the Android lane
- ☐ Boundary-crossing arrows labelled
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 08"**.
