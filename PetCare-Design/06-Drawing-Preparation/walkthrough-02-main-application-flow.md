# Walkthrough — Page `02 - Main Application Flow` (FC1)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/main-application-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 3000 × 1800.** Rows: **y = 220 + row × 110** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 2½–3 hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `02 - Main Application Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 3000 × 1800** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "02 — FC1 Main Application Flow". Subtitle: "Part A: launch, dashboard and navigation · Part B: reminder & notification delivery · Source: 02-Flowcharts/main-application-flow.md".
5. Footer at (40, 1760): "PetCare Design · Page 02 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 1480 | 160 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Part B container | Rectangle, fill `#FAFCFB`, stroke `#BEC9C8`, dashed | 1900 | 140 | 1040 × 1600 | Title (14 pt bold, top-left): "Part B — Reminder & notification delivery (all 7 reminder types)" |
| Note "Reminder time rules" | Note | 2400 | 620 | 480 × 280 | Copy the rules table from the source (Part B). Join it to R5 with a dashed line, no arrow |
| Part A label | Text 14 pt bold | 40 | 140 | 600 × 24 | "Part A — Launch, dashboard & navigation" |

The Part B container is a background shape only (not a Draw.io container): send it to back.

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: Part A — launch & navigation (M)

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| M1 | Terminator | 570 | 195 | 140 × 50 | Start: user opens PetCare |  |
| M2 | Process | 560 | 300 | 160 × 60 | Show Splash screen (S01); load settings & saved session |  |
| M3 | Decision | 570 | 395 | 140 × 90 | Valid login session saved? |  |
| M4 | Decision | 1050 | 395 | 140 × 90 | First time opening the app? |  |
| M5 | Data | 800 | 520 | 160 × 60 | Show Welcome screen (S02) |  |
| M6 | Data | 1280 | 520 | 160 × 60 | Show Login screen (S03) |  |
| M6b | Predefined Process | 1040 | 630 | 160 × 60 | → FC2 Authentication (register / login / forgot password) |  |
| M7 | Process | 540 | 740 | 200 × 60 | Load user's pets and today's checklist; create today's PENDING task rows if missing |  |
| M8 | Process | 540 | 850 | 200 × 60 | Calculate counts: total pets, today's tasks, completed, pending, progress %; load next 3 … |  |
| M9 | Data | 560 | 960 | 160 × 60 | Show Home Dashboard (S06) |  |
| M10 | Data | 560 | 1070 | 160 × 60 | Input: user taps a bottom-nav item or quick action |  |
| M11 | Decision (wide) | 540 | 1155 | 200 × 110 | Which destination? |  |
| M16 | Predefined Process | 80 | 1290 | 160 × 60 | Open Add Pet (S08) → FC3 |  |
| M12 | Predefined Process | 320 | 1290 | 160 × 60 | Open My Pets (S07) → FC3 (Pet Details gives access to FC4, FC4-G, FC5) |  |
| M13 | Predefined Process | 560 | 1290 | 160 × 60 | Open Care Checklist (S17) → FC6 · gestures FC8 · share FC7 |  |
| M14 | Process | 800 | 1290 | 160 × 60 | Open Notifications (S22): view, mark as read, tap to open related item |  |
| M17 | Process | 1040 | 1290 | 160 × 60 | Open Quick Add Task sheet (B01) → FC6 short form |  |
| M15 | Process | 1280 | 1290 | 160 × 60 | Open Profile (S23): edit profile, open Settings (S24), or log out |  |
| M20 | Process | 1520 | 1290 | 160 × 60 | App goes to background (session kept) |  |
| M15a | Decision | 1290 | 1385 | 140 × 90 | User chose Log out? |  |
| M22 | Terminator | 1530 | 1405 | 140 × 50 | End |  |
| M18 | Decision | 570 | 1495 | 140 × 90 | User returns to Home? |  |
| M15b | Predefined Process | 1280 | 1510 | 160 × 60 | → FC2 Part C Logout |  |
| M21 | Terminator | 1290 | 1625 | 140 × 50 | End: Login screen shown |  |

### Shapes: Part B — reminder delivery (R)

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| R1 | Terminator | 1970 | 195 | 140 × 50 | Start: user saves an item with "Reminder" switched ON |  |
| R2 | Decision | 1970 | 285 | 140 × 90 | Notification permission granted? (only asked on Android 13+) |  |
| R3 | Data | 2200 | 300 | 160 × 60 | Show explanation dialog D11 "Allow reminders?" |  |
| R3a | Decision | 2210 | 395 | 140 × 90 | User taps "Allow"? |  |
| R4 | Data | 2440 | 410 | 160 × 60 | Save item; show banner on Notifications screen: "Reminders are off — Turn on" | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| R3b | Process | 2200 | 520 | 160 × 60 | Ask Android for notification permission |  |
| R3c | Decision | 2210 | 615 | 140 × 90 | Permission granted? |  |
| R5 | Process | 1960 | 740 | 160 × 60 | Work out the next reminder time (see rules table) |  |
| R6 | Process | 1960 | 850 | 160 × 60 | Schedule the reminder and store a Notification record |  |
| R7 | Process | 1960 | 960 | 160 × 60 | Wait until reminder time (re-schedule after phone restart) |  |
| R8 | Decision | 1970 | 1055 | 140 × 90 | This reminder type enabled in Settings (S24)? |  |
| R9 | Data | 1940 | 1180 | 200 × 60 | Show phone notification: title, pet name, time; actions "Mark done" / "Snooze 10 min" |  |
| R10 | Decision (wide) | 1940 | 1265 | 200 × 110 | What did the user do? |  |
| R11 | Process | 1960 | 1400 | 160 × 60 | Open the related screen (S11 / S13 / S15 / S17) |  |
| R12 | Process | 2200 | 1400 | 160 × 60 | Set today's task row to COMPLETED; update progress |  |
| R13 | Process | 2440 | 1400 | 160 × 60 | Re-schedule this reminder 10 minutes later |  |
| R16 | Process | 1940 | 1510 | 200 × 60 | Mark notification as read (if opened); schedule the next occurrence (repeating items) |  |
| R17 | Terminator | 1970 | 1625 | 140 × 50 | End |  |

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
| 1 | M1 → M2 | ↓ |  | straight down |
| 2 | M2 → M3 | ↓ |  | straight down |
| 3 | M3 → M7 | ↓ | **Yes** | straight down |
| 4 | M3 → M4 | → | **No** | straight |
| 5 | M4 → M5 | ←↓ | **Yes** | leave left, turn down into M5 top |
| 6 | M4 → M6 | →↓ | **No** | leave right, turn down into M6 top |
| 7 | M5 → M6b | →↓ |  | leave right, turn down into M6b top |
| 8 | M6 → M6b | ←↓ |  | leave left, turn down into M6b top |
| 9 | M6b → M7 | ↓← | **when login succeeds** | down to y 770 (row 5), then left into M7's **right** side |
| 10 | M7 → M8 | ↓ |  | straight down |
| 11 | M8 → M9 | ↓ |  | straight down |
| 12 | M9 → M10 | ↓ |  | straight down |
| 13 | M10 → M11 | ↓ |  | straight down |
| 14 | M11 → M12 | ↓ bus | **Pets** | bus y 1280 → x 400 → down |
| 15 | M11 → M13 | ↓ | **Care** | straight down |
| 16 | M11 → M14 | ↓ bus | **Alerts** | bus y 1280 → x 880 → down |
| 17 | M11 → M15 | ↓ bus | **Profile** | bus y 1280 → x 1360 → down |
| 18 | M11 → M16 | ↓ bus | **Quick Add Pet** | down to the bus at **y 1280**, left to x 160, down into M16 |
| 19 | M11 → M17 | ↓ bus | **Quick Add Task** | bus y 1280 → x 1120 → down |
| 20 | M11 → M20 | ↓ bus | **Back/Home button** | bus y 1280 → x 1600 → down |
| 21 | M16 → M18 | ↓ collector |  | collector y 1488 → x 640 → M18 |
| 22 | M12 → M18 | ↓ collector |  | down to the collector at **y 1488**, along to x 640, down into M18's top |
| 23 | M13 → M18 | ↓ |  | straight down |
| 24 | M14 → M18 | ↓ collector |  | collector y 1488 → x 640 → M18 |
| 25 | M17 → M18 | ↓ collector |  | collector y 1488 → x 640 → M18 |
| 26 | M15 → M15a | ↓ |  | straight down |
| 27 | M20 → M22 | ↓ |  | straight down |
| 28 | M15a → M15b | ↓ | **Yes** | straight down |
| 29 | M15a → M18 | ← | **No** | left along y 1430 to x 760, down to y 1540, left into M18's **right** vertex |
| 30 | M18 → M8 | jump | **Yes (refresh counts)** | Jump circle **A**: put one beside M18 (arrow into the circle) and one beside M8 (arrow from the circle into M8) |
| 31 | M18 → M10 | jump | **No** | Jump circle **B**: put one beside M18 (arrow into the circle) and one beside M10 (arrow from the circle into M10) |
| 32 | M15b → M21 | ↓ |  | straight down |
| 33 | R1 → R2 | ↓ |  | straight down |
| 34 | R2 → R5 | ↓ | **Yes** | straight down |
| 35 | R2 → R3 | → | **No** | straight |
| 36 | R3 → R3a | ↓ |  | straight down |
| 37 | R3a → R3b | ↓ | **Yes** | straight down |
| 38 | R3a → R4 | → | **No ("Not now")** | straight |
| 39 | R4 → R17 | jump |  | Jump circle **E**: put one beside R4 (arrow into the circle) and one beside R17 (arrow from the circle into R17) |
| 40 | R3b → R3c | ↓ |  | straight down |
| 41 | R3c → R5 | ←↓ | **Yes** | left along y 660 to x 2040, down into R5's top (joins the R2 line) |
| 42 | R3c → R4 | →↑ | **No** | right along y 660 to x 2520, up into R4's bottom |
| 43 | R5 → R6 | ↓ |  | straight down |
| 44 | R6 → R7 | ↓ |  | straight down |
| 45 | R7 → R8 | ↓ |  | straight down |
| 46 | R8 → R9 | ↓ | **Yes** | straight down |
| 47 | R8 → R16 | jump | **No** | Jump circle **C**: put one beside R8 (arrow into the circle) and one beside R16 (arrow from the circle into R16) |
| 48 | R9 → R10 | ↓ |  | straight down |
| 49 | R10 → R11 | ↓ | **Tap** | straight down |
| 50 | R10 → R12 | →↓ | **Mark done** | right along y 1320 to x 2280, down into R12 |
| 51 | R10 → R13 | →↓ | **Snooze** | right along y 1320 to x 2520, down into R13 |
| 52 | R10 → R16 | ← edge | **Dismiss/ignore** | leave R10's **left** vertex, left to **x 1920**, down to y 1540, right into R16's left side |
| 53 | R11 → R16 | ↓ |  | straight down |
| 54 | R12 → R16 | ↓← |  | down to y 1540, then left into R16's **right** side |
| 55 | R13 → R7 | ↑ edge |  | leave R13's right side, right to **x 2880**, up to y 990, left into R7's right side |
| 56 | R16 → R17 | ↓ |  | straight down |

### Notes for this page
- **Box order:** the destinations under M11 are placed Quick Add Pet → Pets → Care → Alerts → Quick Add Task → Profile → Back/Home, so the Profile → Logout chain (M15a–M21) gets a clear column with no crossings.
- **Optional / derived steps:** M15, M15a and M15b (Profile, Logout) are *derived* functions. Add a small grey tag "Derived" (9 pt) under those three shapes.
- R12 → R16: go straight down from R12 to y 1540, then left into R16's right side.

## Step 5 — Self-check, then ask for review

- ☐ 42 shapes, every ID from the source present exactly once
- ☐ 56 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ M11 has 7 labelled exits on one bus line
- ☐ Part B is clearly separated (container)
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 02"**.
