# Walkthrough — Page `12 - Tablet Wireframes`

A click-by-click guide. You draw every frame and component.
**Sources:** `screen-specifications.md` (tablet variants of S06, S07/S10, S17/S19) and `04-Design-System/spacing.md`.
**Page size: 1520 × 3000.** Three landscape frames, **1280 × 800**, stacked. Draw them in **hi-fi** using the page 11 styles; a low-fi pass is optional.
**Estimated time:** 3–4 hours.

> **Don't just enlarge the phone screens.** The tablet layout changes the structure:
> - a **Navigation Rail** replaces the bottom nav
> - **two columns** or **list–detail panes** replace the single column
> - margins are 24
> - forms open as dialogs at most 640 wide

Frames are containers (`container=1;collapsible=0;`), so the positions below are **relative to the frame**.

---

## Step 1 — Page and frame template (15 min)
1. **+** → rename `12 - Tablet Wireframes` · Grid 8 · **Custom 1520 × 3000**.
2. Page header:
   - Title "12 — Tablet Wireframes (expanded width, 1280 × 800 landscape)"
   - Subtitle "Navigation Rail · two-pane layouts · same colours and type as phone hi-fi"
3. Three frames at **x 120**, tops **y 200, 1160, 2120**, each 1280 × 800, fill `#F8FAF9`, stroke `#BEC9C8`, `container=1;collapsible=0;`.
4. Frame labels (16 pt bold), 32 px above each frame:
   - "S06 — Home Dashboard (tablet)"
   - "S07 + S10 — My Pets / Pet Details (tablet, list–detail)"
   - "S17 + S19 — Care Checklist / Task Details (tablet, list–detail)"
5. In every frame:
   - Status bar (0, 0, 1280 × 24)
   - **Navigation Rail** (draw it once, save to the Scratchpad as "Nav rail tablet")

| Rail part | x, y, w × h | Details |
|---|---|---|
| Rail | 0, 24, 80 × 776 | `fillColor=#EBEFEE;strokeColor=none;` |
| Menu icon | 28, 40, 24 × 24 | `#3F4948` |
| Rail FAB | 12, 80, 56 × 56 | `#B2EFEC`, arc 16, icon depends on the screen |
| Home | 28, 176, 24 × 24 icon · label (0, 204, 80 × 16) | |
| Pets | icon (28, 240) · label y 268 | |
| Care | icon (28, 304) · label y 332 | |
| Alerts | icon (28, 368) · label y 396 | Badge 16 `#BA1A1A` at (44, 362) |
| Profile | icon (28, 432) · label y 460 | |
| Active pill | 12, (icon y − 4), 56 × 32 | `#B2EFEC`, behind the active icon |

Content area: x 80–1280. With 24 margins, the usable width is x 104–1256.

---

## Step 2 — T1: S06 Home Dashboard (frame at 120, 200)

Rail: **Home active** (pill at 12, 172). Rail FAB = `add_task` → B01.

| # | Component | x, y, w × h | Content / style | → |
|---|---|---|---|---|
| 1 | Greeting | 104, 40, 760 × 40 | "Good morning, Alex" 24 pt | |
| 2 | Date line | 104, 84, 400 × 20 | "Saturday, 19 December" 14 pt `#3F4948` | |
| 3 | Tonal button "Add pet" | 936, 48, 152 × 40 | `#F6EBD9` | S08 (dialog ≤ 640) |
| 4 | Tonal button "Add task" | 1104, 48, 104 × 40 | `#F6EBD9` | B01 |
| 5 | Avatar | 1224, 44, 32 × 32 | Circle | S23 |
| 6 | **Left column** progress card | 104, 128, 560 × 160 | `#B2EFEC` arc 16 · ring 96 at (128, 160) "60%" · "3 of 5 tasks done today" at (248, 168) · text button "View checklist" at (248, 224) | S17 |
| 7 | Stat card "Today 5" | 104, 304, 176 × 96 | `#F1F4F3` | |
| 8 | Stat card "Done 3" | 296, 304, 176 × 96 | | S17 (Completed) |
| 9 | Stat card "Pending 2" | 488, 304, 176 × 96 | | S17 (Pending) |
| 10 | Header "My pets (3)" + "See all" | 104, 416, 560 × 48 | | S07 |
| 11 | Pet cards ×3 + dashed "+ Add" | 104 / 248 / 392 / 536, 464, 128 × 148 | `#F6EBD9` arc 16; the 4th card dashed | S10 / S08 |
| 12 | **Right column** header "Today's tasks" + "View all" | 688, 128, 568 × 48 | | S17 |
| 13 | Task rows ×5 | 688, 176 → 496, 568 × 64 each | Checkbox · title · "07:00 · Bella" · no swipe here | |
| 14 | Header "Upcoming reminders" + "See all" | 688, 512, 568 × 48 | | S22 |
| 15 | Reminder rows ×3 | 688, 560 → 752, 568 × 64 each | Icon circle `#FFDBC8` · title · time | |

Note under the frame: "Changes from phone: two columns, everything visible without scrolling, rail instead of bottom nav, quick actions in the header."

## Step 3 — T2: S07 My Pets + S10 Pet Details (frame at 120, 1160)

Rail: **Pets active** (pill at 12, 236). Rail FAB = `add` → S08.

| # | Component | x, y, w × h | Content / style | → |
|---|---|---|---|---|
| 1 | **List pane** surface | 80, 24, 384 × 776 | `#F1F4F3`; divider line at x 464 (1 × 776, `#BEC9C8`) | |
| 2 | Pane app bar | 104, 24, 360 × 64 | "My Pets" 22 pt + `sort` icon at (424, 44) | |
| 3 | Search bar | 104, 96, 344 × 56 | Pill, "Search pets" | |
| 4 | Filter chips | 104, 160, 344 × 32 | All · Dogs · Cats · Birds | |
| 5 | Pet rows ×5 | 80, 208 → 496, 384 × 72 each | **Row 1 "Bella" selected**: fill `#F6EBD9` + a 4 × 72 bar `#00696B` at x 80 | detail pane |
| 6 | **Detail pane** app bar | 488, 24, 768 × 64 | "Bella" 22 pt · `edit` at (1176, 44) → S09 · `more_vert` at (1224, 44) → Share care instructions (S20) / Delete (D01). **No back arrow** | |
| 7 | Header card | 488, 104, 768 × 152 | `#F6EBD9` arc 16 · photo 120 at (504, 120) · "Bella" · "Golden Retriever · Dog" · chips 3 yrs / Female / 28 kg · right side: "Today: 2 of 4 tasks done" + bar at (920, 200, 312 × 4) | S17 |
| 8 | Tiles ×4 in one row | 488 / 684 / 880 / 1076, 280, 180 × 112 | `#F1F4F3` arc 12: Feeding · Medical · Grooming · Routines | S11 / S13 / S15 / S17 |
| 9 | Header "About Bella" | 488, 408, 768 × 40 | | |
| 10 | About, left column | 488, 456, 372 × 128 | Rows: Diet · **Allergies** (`#BA1A1A` + warning) | |
| 11 | About, right column | 884, 456, 372 × 128 | Rows: Favourite toys · Notes | |

Notes under the frame:
- "Tapping a pet updates the right pane (no page change)."
- "S11 / S13 / S15 open inside the detail pane with ← back to S10."
- "S08 / S09 forms open as a full-screen dialog, max 640 wide, centred."

## Step 4 — T3: S17 Care Checklist + S19 Task Details (frame at 120, 2120)

Rail: **Care active** (pill at 12, 300). Rail FAB = `add` "New routine" → S18.

| # | Component | x, y, w × h | Content / style | → |
|---|---|---|---|---|
| 1 | **Left pane** divider | 544, 24, 1 × 776 | `#BEC9C8` | |
| 2 | Pane app bar | 104, 24, 440 × 64 | "Care" · `share` at (464, 44) → S20 · `more_vert` at (504, 44) → Reset today (D07) / Edit routine (S18) / Delete routine (D05) / Gesture tips (G01) | |
| 3 | Pet chips | 104, 92, 424 × 40 | All pets · Bella · Max · Luna | |
| 4 | Segmented Today / This week | 104, 140, 424 × 40 | Today selected | |
| 5 | Progress header + bar | 104, 192, 424 × 64 | "Sat, 19 Dec" · "3 of 5 done · 60%" · bar at (104, 244, 424 × 4), indicator 254 | |
| 6 | Filter chips | 104, 264, 424 × 32 | All (5) · Pending (2) · Completed (3) | |
| 7 | Group header "Morning" | 104, 304, 424 × 32 | | |
| 8 | Task rows R1–R4 | 80, 336 → 552, 464 × 72 each | Same data as phone. **R2 selected**: `#F6EBD9` + 4 px `#00696B` bar · R1 and R4 completed | right pane |
| 9 | Gesture annotation | on R3 | ← "swipe left = delete (D06)" · → "swipe right = complete" · shake icon beside the pane: "shake = reset (D07)" — **gestures work here as on the phone** | |
| 10 | Snackbar position | 104, 712, 424 × 48 | Draw as a dashed outline labelled "snackbars appear here (bottom of left pane)" | |
| 11 | **Right pane** app bar | 568, 24, 688 × 64 | "Task details" · `edit` at (1176, 44) → B03 · `more_vert` at (1224, 44) → Share (S20) / Delete (D06) | |
| 12 | Status chip | 592, 104, 120 × 32 | "Pending" | |
| 13 | Title | 592, 144, 640 × 32 | "Breakfast — 200 g kibble" 24 pt | |
| 14 | Info rows, two columns | 592, 192, 316 × 64 ×2 · 932, 192, 316 × 64 ×2 | Pet · Routine │ Category · Schedule | |
| 15 | Personalised warning | 592, 336, 640 × 48 | `#FFDBC8` / `#9A4600`: "Bella is allergic to chicken" | |
| 16 | Supplies chips | 592, 400, 640 × 32 | Bowl · Kibble scoop | |
| 17 | Notes | 592, 448, 640 × 32 | Body 14 | |
| 18 | Reference image | 592, 496, 320 × 180 | Placeholder arc 12 | |
| 19 | Last 7 days | 932, 496, 300 × 48 | 7 circles M–S | |
| 20 | Filled button "Mark as completed" | 1032, 712, 200 × 48 | `#00696B`, right-aligned | complete |

Notes under the frame:
- "Completing a task (checkbox or swipe right) updates both panes."
- "Deleting the selected task selects the next row."

## Step 5 — Self-check, then ask for Review 7
- ☐ Three 1280 × 800 frames; Navigation Rail with the correct active item; **no bottom nav**
- ☐ S06 uses two columns; S07+S10 and S17+S19 use list–detail panes with a visible selected item
- ☐ Gestures annotated on the S17 pane
- ☐ Margins 24, rail 80 wide, phone hi-fi colours and type
- ☐ Saved, uncompressed

Then tell me **"review page 12"**.
