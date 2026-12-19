# Page 12 — Tablet Wireframe Guide

> **Exact coordinates:** use `walkthrough-12-tablet-wireframes.md`. This guide is background and explains why things are drawn this way; **where numbers differ, the walkthrough wins.**

**Sources:** `screen-specifications.md` (tablet variant sections of S06, S07, S10, S17, S19), `04-Design-System/spacing.md` §3–4.
**Page size: 1520 × 3000.** Title "12 — Tablet Wireframes (expanded width, 1280 × 800 landscape)".
Three frames stacked vertically at **x 120**, tops at **y 200, 1160, 2120**. Label above each frame: "S06 — Home Dashboard (tablet)", "S07 + S10 — My Pets / Pet Details (tablet, list–detail)", "S17 + S19 — Care Checklist / Task Details (tablet, list–detail)".

> **Don't just enlarge the phone screens.** The tablet layout changes the structure:
> - **Navigation Rail** instead of the bottom nav
> - **two columns** or **list–detail** panes instead of one long column
> - wider margins (24)
> - forms limited to 640 wide

## 0. Tablet frame template
- Rectangle **1280 × 800**, status bar 0–24 full width.
- No bottom nav. Gesture bar 776–800 (optional on tablets).
- **Navigation Rail (C-04):** 0, 24, 80 × 776, fill `#EBEFEE` (hi-fi) / `#F0F0F0` (low-fi).
  - Menu icon 24 at (28, 40).
  - FAB 56 × 56 at (12, 80) (content depends on the screen).
  - 5 destinations from y 168, each 80 wide × 64 tall (icon 24 at item top + 8, label 12 pt below): Home y 168 · Pets y 232 · Care y 296 · Alerts y 360 · Profile y 424.
  - Active item: pill 56 × 32 `#B2EFEC` behind its icon.
- Content area: x 80–1280. Side margins 24 → usable x 104–1256.

Draw low-fi first (grey), then hi-fi in place, or draw two copies side by side if you prefer (enlarge the page width to 2900).

---

## T1 — S06 Home Dashboard (tablet), frame top y 200

| # | Component | x, y, w × h (relative) | Notes |
|---|---|---|---|
| 1 | Rail | 0, 24, 80 × 776 | **Home active** · rail FAB = "Add task" (add_task icon) → B01 |
| 2 | Greeting | 104, 40, 760 × 40 | "Good morning, Alex" Headline Small + date line under it at y 84 |
| 3 | Quick actions | 936, 48, 152 × 40 and 1104, 48, 152 × 40 | Tonal "Add pet" → S08 · "Add task" → B01 |
| 4 | Avatar | 1216, 40, 40 × 40 | → S23 (optional; Profile is also on the rail) |
| 5 | **Left column** (x 104, w 560) | | |
| 5a | Progress card | 104, 128, 560 × 160 | Ring 96 + "60%" + "3 of 5 tasks done today" + "View checklist" → S17 |
| 5b | Stat cards ×3 | 104 / 296 / 488, 304, 176 × 96 | Today 5 · Done 3 · Pending 2 |
| 5c | Header "My pets (3)" + "See all" | 104, 416, 560 × 48 | → S07 |
| 5d | Pet cards | 104, 464, 128 × 148 each, gap 16 | 3 pets + dashed "+ Add" card (4 visible, no scrolling needed) |
| 6 | **Right column** (x 688, w 568) | | |
| 6a | Header "Today's tasks" + "View all" | 688, 128, 568 × 48 | → S17 |
| 6b | Task rows ×5 | 688, 176, 568 × 64 each | Checkbox + title + time · pet. No swipe here |
| 6c | Header "Upcoming reminders" + "See all" | 688, 512, 568 × 48 | → S22 |
| 6d | Reminder rows ×3 | 688, 560, 568 × 64 each | |

What changed vs phone: two columns, all sections visible without scrolling, rail instead of bottom nav, quick actions in the header.

---

## T2 — S07 My Pets + S10 Pet Details (list–detail), frame top y 1160

| # | Component | x, y, w × h | Notes |
|---|---|---|---|
| 1 | Rail | 0, 24, 80 × 776 | **Pets active** · rail FAB = "Add pet" → S08 |
| 2 | **List pane** | 104, 24, 360 × 776 | Surface `#F1F4F3` (hi-fi), right divider at x 464 |
| 2a | Pane app bar | 104, 24, 360 × 64 | "My Pets" + sort icon |
| 2b | Search bar | 120, 96, 328 × 56 | |
| 2c | Filter chips | 120, 160, 328 × 32 | |
| 2d | Pet rows | 104, 208, 360 × 72 each | **Bella row selected**: fill `#F6EBD9`, 4 px left bar `#00696B` |
| 3 | **Detail pane** | 488, 24, 768 × 776 | Shows S10 for the selected pet |
| 3a | Pane app bar | 488, 24, 768 × 64 | "Bella" + edit → S09 + ⋮ (Share care instructions → S20 · Delete → D01). No back arrow, because the list is visible |
| 3b | Header card | 488, 104, 768 × 152 | Photo 120 · name · breed · chips (3 yrs, Female, 28 kg) · "Today: 2 of 4 tasks done" bar inside the card (right side) → S17 |
| 3c | Tiles ×4 in **one row** | 488 / 684 / 880 / 1076, 280, 180 × 112 | Feeding → S11 · Medical → S13 · Grooming → S15 · Routines → S17 |
| 3d | "About Bella" in **two columns** | 488, 424, 372 × … and 884, 424, 372 × … | Left: Diet, Allergies (red + warning icon) · Right: Favourite toys, Notes |

Behaviour notes under the frame:
- Tapping a pet updates the right pane (no page change).
- S11/S13/S15 open **in the detail pane** with a back arrow to S10.
- S08 and S09 forms open as a full-screen dialog, max 640 wide, centred.

---

## T3 — S17 Care Checklist + S19 Task Details (list–detail), frame top y 2120

| # | Component | x, y, w × h | Notes |
|---|---|---|---|
| 1 | Rail | 0, 24, 80 × 776 | **Care active** · rail FAB = "New routine" → S18 |
| 2 | **Left pane: checklist** | 104, 24, 440 × 776 | Divider at x 544 |
| 2a | Pane app bar | 104, 24, 440 × 64 | "Care" + share → S20 + ⋮ (Reset today → D07 · Edit routine → S18 · Delete routine → D05 · Gesture tips → G01) |
| 2b | Pet chips | 120, 92, 408 × 40 | |
| 2c | Segmented Today / This week | 120, 140, 408 × 40 | |
| 2d | Progress header + bar | 120, 192, 408 × 64 | "3 of 5 done · 60%" |
| 2e | Filter chips | 120, 264, 408 × 32 | |
| 2f | "Morning" header + rows R1–R4 | 104, 304 → rows 440 × 72 at y 336, 408, 480, 552 | **R2 selected** (fill `#F6EBD9`) · **swipe and shake work here exactly as on the phone** (annotate ← → and shake) |
| 3 | **Right pane: S19 Task Details** | 568, 24, 688 × 776 | |
| 3a | Pane app bar | 568, 24, 688 × 64 | "Task details" + edit → B03 + ⋮ (Share → S20 · Delete → D06) |
| 3b | Status chip + title | 592, 104 | "Pending" · "Breakfast — 200 g kibble" |
| 3c | Info rows in **two columns** | 592, 168, 316 × 64 each / 932, 168 | Pet, Routine · Category, Schedule |
| 3d | Personalised warning banner | 592, 312, 640 × 48 | "Bella is allergic to chicken" (`#FFDBC8`) |
| 3e | Supplies chips · notes | 592, 376 · 592, 432 | |
| 3f | Reference image | 592, 496, 320 × 180 | |
| 3g | "Last 7 days" dots | 932, 496 | |
| 3h | Action button | 1032, 712, 200 × 48 | Filled "Mark as completed" (right-aligned at the bottom of the pane, not full width) |

Behaviour notes:
- On a tablet, completing a task (checkbox or swipe right) updates both panes.
- Deleting the selected task (swipe left → D06) selects the next row.
- Snackbars appear at the bottom of the **left pane** (x 120, y 712, w 408).

---

## Review 7 checklist
- ☐ Three frames, 1280 × 800, each with a Navigation Rail (correct active item) and no bottom nav
- ☐ S06 uses two columns; S07+S10 and S17+S19 use list–detail panes
- ☐ The selected item is highlighted in each list pane
- ☐ Gestures annotated on the S17 pane
- ☐ Margins 24, rail 80 wide, same colours/type as phone hi-fi
