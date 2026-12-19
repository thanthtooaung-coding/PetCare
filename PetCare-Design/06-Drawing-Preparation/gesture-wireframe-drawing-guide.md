# Page 13 — Gesture Interaction States Drawing Guide (G01–G12) ★

> **Exact coordinates:** use `walkthrough-13-gesture-interaction-states.md`. This guide is background and explains why things are drawn this way; **where numbers differ, the walkthrough wins.**

**Sources:** `03-Wireframes/gesture-interaction-states.md` (states, sample data, numbers), `02-Flowcharts/gesture-control-flow.md` (logic), `screen-specifications.md` S17.
**Page size: 2400 × 4000.** Title: "13 — Gesture Interaction States (S17 Care Checklist · Today view)".
Draw this page **after** the hi-fi S17 (page 11). Every frame here is a copy of hi-fi S17 with small changes.

---

## 1. Page layout (frame top-left positions)

Frames are full **360 × 800**, so the bottom nav, FAB and snackbar positions are real. Columns x **80 · 520 · 960 · 1400 · 1840**.

| Row (top y) | Row title (24 pt bold, 80 px above) | Frames |
|---|---|---|
| 200 | "Baseline & hint" | **S17 baseline** (before state for every sequence) · **G01** hint · Note "Gesture design decisions (adjustable)" at x 960–1760 |
| 1120 | "Sequence 1 — Swipe Right → Complete (8B)" | G02 · G03 · G04 · G09 · accessibility card |
| 2040 | "Sequence 2 — Swipe Left → Delete (8A)" | G05 · G06 · G07 · G08 · cancel-path card |
| 2960 | "Sequence 3 — Shake → Reset (8C)" | G10 · G11 · G12 · accessibility card |

Between consecutive frames in a sequence, draw a **flow arrow** in the 80 px gap: Basic → *Arrow* shape 64 × 32, fill `#B2EFEC` (seq 1), `#FFDAD6` (seq 2) or `#FFDBC8` (seq 3). Put a label above the arrow: "drag past 50%", "release", "confirm"…
**Row header strip:** a rounded rectangle 2240 × 40 at x 80 behind each row title, filled with that sequence's colour at 40%.

## 2. Sample data (exact — from `gesture-interaction-states.md`)

| Row | Task | Supporting text | Baseline status |
|---|---|---|---|
| R1 | Morning walk | 07:00 · Exercise · Bella | Completed |
| R2 | Breakfast — 200 g kibble | 08:00 · Feeding · Bella | Pending |
| R3 | Brush teeth | 09:00 · Hygiene · Max | Pending |
| R4 | Give Apoquel | 09:00 · Medication · Bella | Completed |
| R5 | Evening walk | 18:00 · Exercise · Bella | Completed |

Baseline progress: **"3 of 5 done · 60%"**, chips "All (5) · Pending (2) · Completed (3)".

### Two list positions (relative to the frame)
The pet chips, segmented button, progress header and filter chips (y 92–296) stay **pinned**. Only the list scrolls.

| Layout | Used in | Rows (top y, each 360 × 72 at x 0) |
|---|---|---|
| **T (top)** | Baseline, G01–G04, G09–G12 | "Morning" header 304 · R1 336 · R2 408 · R3 480 · R4 552 · "Evening" header 624 (partly behind FAB) |
| **S (scrolled)** | G05–G08 | R3 304 · R4 376 · "Evening" header 448 · R5 480 · (empty below) |

Extended FAB "New routine" at 184, 624, 160 × 56 in every frame. **Snackbar at 16, 568, 328 × 48** (above the FAB; documentation-review C6).

## 3. Swipe construction (3 layers)

Build each swiped row as a **group of 3 shapes** in the row's slot (0, y, 360 × 72):

1. **Complete background** (right swipe): rectangle 360 × 72, fill `#B2EFEC`. Icon `check_circle` at (24, y+24). Label "Complete" (14 pt medium) at x 56.
2. **Delete background** (left swipe): rectangle 360 × 72, fill `#FFDAD6`. Icon `delete` at (312, y+24). Label "Delete", right-aligned, ending at x 300.
3. **The row** (copy of the C-26 row) on top, moved sideways: x = +126 (35% right), +216 (60% right), −126 (35% left), −216 (60% left).

Only one background needs to be visible per state; hide the other (or leave it out).
**Clipping:** the moved row sticks out of the frame. Cover the overflow with a rectangle the colour of the page background (white, no border) just outside the frame edge, on top. Or put the row inside a 360-wide *Container* with clipping, if your Draw.io version offers it.
**Finger:** a 32 circle with 50% grey fill and a white border, on the row, plus a curved arrow (Basic → *Curved Arrow*, or a connector with a curve) in the drag direction.
**Threshold marker:** a dashed vertical line at **x 180** (50% of 360) across the row, labelled "50% threshold" (10 pt). Include it in G02, G03, G05 and G06.

---

## 4. Frame-by-frame

### S17 baseline (row 200, x 80)
Hi-fi S17, layout T, R1 and R4 completed (✓, strikethrough, `#C8E6C9` 40% tint). Label: "Before state (all sequences start here)".

### G01 — Gesture hint (row 200, x 520)
- Card C-41 at 16, 304, 328 × 96, `#F6EBD9`, arc 16. Rows move down 104 (Morning header → 408).
- Card content: swipe icon 32 at (32, 320) · line 1 "Swipe right to complete" with a → icon · line 2 "Swipe left to delete" with a ← icon · line 3 "Shake to reset today" with a vibration icon · text button "Got it" at the bottom-right (`#00696B`).
- Callout: "Shown once · reopen from ⋮ Gesture tips, Profile → Gesture guide, or Settings".
- Optional: a small dashed ghost of R2 nudged +24 px, labelled "hint nudge (once)".

### Sequence 1 — Swipe Right → Complete

| | **G02** dragging (below threshold) | **G03** past threshold | **G04** completed | **G09** already completed (blocked) |
|---|---|---|---|---|
| Frame x | 80 | 520 | 960 | 1400 |
| Target row | R2 (y 408) | R2 | R2 | **R1** (y 336) |
| Row offset | +126 | +216 | 0 (back in place) | ghost at +216 (dashed outline, 50% opacity) + solid row at 0 |
| Background | `#B2EFEC`, icon **grey `#3F4948` 24**, label "Complete" | `#B2EFEC`, icon **`#00696B` 32**, label bold | none | `#B2EFEC` behind the ghost only |
| Threshold line | dashed at x 180, **row edge left of it** | dashed at x 180, **row edge past it** | — | — |
| Finger + arrow | → on the row | → on the row | — | → then a **return arrow ←** labelled "springs back" |
| Feedback note | "Release here = spring back, no change" | "Haptic tick when crossing 50% · release = COMPLETE" | "Row returns, ✓ fills, bar animates (250 ms)" | "Prevents double completion · no data change" |
| Row state after | Pending | Pending (until release) | **R2: ✓, strikethrough, tint** | R1 unchanged (still ✓) |
| Progress header | 3 of 5 · 60% | 3 of 5 · 60% | **4 of 5 · 80%** (bar at 80%) | 3 of 5 · 60% |
| Chips | Pending (2) · Completed (3) | same | **Pending (1) · Completed (4)** | unchanged |
| Snackbar (16, 568) | — | — | "'Breakfast' completed" + **Undo** (`#80D4D6`) | "'Morning walk' is already completed" (no action) |
| Flow arrow label to next | "drag past 50%" | "release" | — | (separate case, label "if already done") |

**Accessibility card (x 1840, 360 × 300, Note style):** "Tap alternative: tick the row's checkbox (48 × 48 dp) · TalkBack action: 'Mark as completed' · Undo within 10 s returns R2 to Pending and progress to 60%."

### Sequence 2 — Swipe Left → Delete (list layout S)

| | **G05** dragging (below threshold) | **G06** past threshold | **G07** confirmation (D06) | **G08** deleted |
|---|---|---|---|---|
| Frame x | 80 | 520 | 960 | 1400 |
| Target row | R5 (y 480) | R5 | R5 | — (removed) |
| Row offset | −126 | −216 | −216 (stays shifted) | gone |
| Background | `#FFDAD6`, icon grey 24, "Delete" | `#FFDAD6`, icon **`#BA1A1A` 32**, bold | visible behind the scrim | — |
| Threshold line | x 180, row edge right of it | x 180, row edge past it | — | — |
| Finger + arrow | ← | ← | — | — |
| Overlay | — | — | **Scrim** 360 × 800 black 32% · **Dialog** 24, 280, 312 × 232, arc 28, `#E5E9E8`: icon delete (`#BA1A1A`) · "Delete task?" (24 pt) · "'Evening walk' will be removed from Bella's routine. Past history is kept." (14 pt) · buttons "Cancel" (`#00696B`) and "**Delete**" (`#BA1A1A`) right-aligned at y 464 | — |
| Feedback note | "Release here = spring back" | "Haptic tick · release = ask to DELETE" | "Delete confirms · Cancel restores the row" | "Row slides out, then collapses (250 ms)": draw a dashed 360 × 72 outline at y 480 with arrows ↑↓ shrinking |
| Progress header | 3 of 5 · 60% | 3 of 5 · 60% | 3 of 5 · 60% | **2 of 4 · 50%** |
| Chips | All (5) · Pending (2) · Completed (3) | same | same | **All (4) · Pending (2) · Completed (2)** |
| Snackbar | — | — | — | "Task deleted" |
| Arrow label to next | "drag past 50%" | "release" | "Delete" | — |

**Cancel-path card (x 1840, 360 × 360):** a mini copy of the G07 dialog with "Cancel" highlighted → arrow → a mini row back at x 0, labelled "Task preserved, no snackbar, no data change". Text: "Data: task soft-deleted (isActive = false); today's row removed; earlier days' records kept. Tap alternative: row ⋮ → Delete task (same dialog). TalkBack: 'Delete task'."

### Sequence 3 — Shake → Reset (list layout T)

| | **G10** shake → dialog (D07) | **G11** reset done | **G12** nothing to reset |
|---|---|---|---|
| Frame x | 520 (leave x 80 for the shake illustration) | 960 | 1400 |
| Shake illustration | At x 80–440 in this row: a phone outline 160 × 300 centred, rotated ±10° (two ghost copies), 3 curved **motion lines** each side, label "Shake (≈ 2.7 g, design decision)", and below it "Guards: S17 Today visible · setting on · no dialog open · 3 s cooldown" | — | — |
| Starting data | Baseline (3 completed) | — | **All rows pending** (no ✓); progress 0 of 5 · 0% |
| Overlay | Scrim 32% · Dialog 24, 280, 312 × 232: icon restart_alt (`#9A4600` on a `#FFDBC8` circle) · "Reset today's checklist?" · "3 completed tasks will be marked as pending. Your tasks and history won't be deleted." · "Cancel" / "**Reset**" (`#BA1A1A`) | — | none (no dialog) |
| Rows after | (unchanged under the scrim) | **All 5 unticked**, no strikethrough, no tint | unchanged |
| Progress | 3 of 5 · 60% | **0 of 5 · 0%**, empty bar | 0 of 5 · 0% |
| Chips | Pending (2) · Completed (3) | **Pending (5) · Completed (0)** | Pending (5) · Completed (0) |
| Snackbar | — | "Today's checklist reset" | "Nothing to reset — no tasks completed today" |
| Note | "Cancel → nothing changes, cooldown starts" | "Only today's statuses → PENDING. Never deleted: CareTask definitions, routines, past records, medical records" (red-bordered Note) | "No dialog when nothing is completed" |
| Arrow label | "Reset" → G11 | — | (separate case, "if none completed") |

**Accessibility card (x 1840):** "Tap alternative: app bar ⋮ → Reset today (same D07 dialog) · Shake can be turned off in Settings (S24) · Reduced motion: instant changes, snackbars still shown."

---

## 5. Motion note (put in the baseline row Note)
Copy the "Motion & feedback summary" table from `gesture-interaction-states.md` (drag 1:1, spring back 200 ms, threshold tick 100 ms, complete 250 ms, delete 250 ms, reset 300 ms, snackbar 4 s / 10 s with Undo, reduced motion = instant).

## 6. Review 8 checklist
- ☐ 12 states, labelled G01–G12 with their names, in three clearly separated sequences
- ☐ Each sequence shows before → gesture → threshold → feedback → (dialog) → after
- ☐ Numbers exactly: 60% → 80% (G04); 2 of 4 · 50% (G08); 0 of 5 · 0% (G11)
- ☐ Snackbars at y 568, texts exactly as specified
- ☐ Swipe backgrounds use icon + text (never colour alone)
- ☐ Accessibility alternative shown for all three gestures
- ☐ Reset note states that nothing is deleted
