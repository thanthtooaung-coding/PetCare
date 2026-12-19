# Walkthrough — Page `13 - Gesture Interaction States` (G01–G12) ★

A click-by-click guide. You draw every frame and change.
**Sources:** `03-Wireframes/gesture-interaction-states.md` (states, sample data, numbers) and `02-Flowcharts/gesture-control-flow.md` (logic). Background detail is in `gesture-wireframe-drawing-guide.md`; this walkthrough gives exact positions.
**Page size: 2400 × 4000.** **Start after page 11:** every frame here is a copy of the hi-fi S17 frame.
**Estimated time:** 4–5 hours.

Frames are 360 × 800 containers. Positions inside a frame are **relative** (type them in *Arrange*). Frame positions are **absolute**.

---

## Step 1 — Page setup (10 min)
1. **+** → rename `13 - Gesture Interaction States` · Grid 8 · **Custom 2400 × 4000**.
2. Layers, just two:
   - **Frames**: each frame and everything inside it, **including** the swipe backgrounds, finger, drag arrows and threshold lines. Positions are relative to the frame.
   - **Annotations**: page header, row strips, frame labels, arrows between frames, notes and cards outside the frames. Positions are absolute.

   A shape dropped into a frame becomes its child. Moving it to another layer pulls it out of the frame, and its x/y become absolute. So keep the overlays inside the frames.
3. Page header at (40, 40):
   - Title "13 — Gesture Interaction States (S17 Care Checklist · Today view)"
   - Subtitle "Swipe right = complete · Swipe left = delete · Shake = reset today · Source: 03-Wireframes/gesture-interaction-states.md"

## Step 2 — Rows, strips and frame positions

| Row | Strip (rounded rect 2160 × 40, opacity 40%) at | Strip fill | Strip text (18 pt bold, inside) | Frame tops |
|---|---|---|---|---|
| 1 | (80, 112) | `#E5E9E8` | "Baseline & hint" | 200 |
| 2 | (80, 1032) | `#B2EFEC` | "Sequence 1 — Swipe Right → Complete task (FC8 Lane B)" | 1120 |
| 3 | (80, 1952) | `#FFDAD6` | "Sequence 2 — Swipe Left → Delete task (FC8 Lane A)" | 2040 |
| 4 | (80, 2872) | `#FFDBC8` | "Sequence 3 — Shake → Reset today's checklist (FC8 Lane C)" | 2960 |

| Row | x 80 | x 520 | x 960 | x 1400 | x 1840 |
|---|---|---|---|---|---|
| 1 | S17 baseline | G01 Hint | Note "Gesture design decisions (adjustable)" 800 × 380 at (960, 200) · Note "Motion & feedback" 800 × 380 at (960, 620) | ↑ | — |
| 2 | G02 | G03 | G04 | G09 | Accessibility card 360 × 300 |
| 3 | G05 | G06 | G07 | G08 | Cancel-path card 360 × 360 |
| 4 | Shake illustration (no frame) | G10 | G11 | G12 | Accessibility card 360 × 300 |

**Frame label** at (frame Left, frame Top − 32), 16 pt bold. For example: "G03 — Swipe right, past threshold".

**Flow arrows between frames:**
- Basic → *Arrow* 64 × 32 at (frame Left + 368, frame Top + 384), filled with the row colour (no opacity).
- Label (11 pt) above it at (frame Left + 360, frame Top + 352), 80 × 24.

## Step 3 — Copy the baseline and build two list layouts

1. On page 11, select the whole **S17** frame → Ctrl+C. On page 13, Ctrl+V. Set the frame to (80, 200). This is the **S17 baseline**: R1 and R4 completed, progress "3 of 5 done · 60%".
2. Check the rows match the sample data (relative to the frame):

| Item | x, y, w × h | Text | Status |
|---|---|---|---|
| Group header | 16, 304, 328 × 32 | "Morning" | — |
| R1 | 0, 336, 360 × 72 | Morning walk · 07:00 · Exercise · Bella | **Completed** |
| R2 | 0, 408, 360 × 72 | Breakfast — 200 g kibble · 08:00 · Feeding · Bella | Pending |
| R3 | 0, 480, 360 × 72 | Brush teeth · 09:00 · Hygiene · Max | Pending |
| R4 | 0, 552, 360 × 72 | Give Apoquel · 09:00 · Medication · Bella | **Completed** |
| Group header | 16, 624, 160 × 32 | "Evening" (R5 below it is off-screen) | — |
| Filter chips | 16, 264, 328 × 32 | All (5) · Pending (2) · Completed (3) | — |
| Progress bar | 16, 244, 328 × 4 | Indicator 197 wide (60%) | — |
| Extended FAB | 184, 624, 160 × 56 | "New routine" | — |

   This is **layout T**.

3. **Layout S** (scrolled list, for Sequence 2): duplicate the baseline off-page. Then:
   - delete the "Morning" header, R1 and R2
   - move R3 to y **304** and R4 to y **376**
   - **move** the existing "Evening" header to (16, 448) and widen it to 328 × 32
   - add **R5** "Evening walk · 18:00 · Exercise · Bella", **completed**, at (0, 480, 360 × 72)
   - keep everything above y 296 pinned as it was
4. **Swipe kit.** Draw once, off-page, then keep it in the Scratchpad:

| Piece | Size | Style |
|---|---|---|
| Complete background | 360 × 72 | `fillColor=#B2EFEC;strokeColor=none;`. Icon `check_circle` 24 at (24, 24), label "Complete" 14 pt medium `#00696B` at (56, 24) |
| Delete background | 360 × 72 | `fillColor=#FFDAD6;strokeColor=none;`. Icon `delete` 24 at (312, 24), label "Delete" 14 pt medium `#BA1A1A`, right-aligned in a box at (236, 24, 64 × 24) |
| Finger | 32 × 32 | `ellipse;fillColor=#9E9E9E;opacity=60;strokeColor=#FFFFFF;strokeWidth=2;` |
| Drag arrow | connector | `curved=1;endArrow=block;strokeColor=#191C1C;strokeWidth=2;` |
| Threshold line | 0 × 88 | `dashed=1;strokeColor=#191C1C;strokeWidth=1.5;endArrow=none;` + label "50% threshold" 10 pt |

> **How to show a slid row without it sticking out of the frame:** draw the background first. Then draw the row **shortened** on top, so only the part still inside the frame is visible:
> - **Right swipe by d:** row rectangle at x = d, width 360 − d. Show the checkbox and the start of the title, cut off with "…".
> - **Left swipe by d:** row rectangle at x 0, width 360 − d. Show the end of the row: category icon and ⋮, title start cut off.
>
> d = 126 (35%) or 216 (60%).

---

## Step 4 — Row 1: baseline and G01

**S17 baseline (80, 200):** as built in Step 3. Note under the frame: "Before state for every sequence".

**G01 — Gesture hint (520, 200):** copy the baseline. Then:

| Change | x, y, w × h | Details |
|---|---|---|
| Move Morning header + R1–R4 down 104 | header → 408; rows → 440, 512, 584, 656 | R4 now sits partly behind the extended FAB and the bottom nav. That's correct (the list scrolls) |
| Delete the "Evening" header | — | It would overlap R3 |
| Hint card C-41 | 16, 304, 328 × 96 | `rounded=1;arcSize=16;fillColor=#F6EBD9;strokeColor=none;` |
| Swipe icon | 32, 320, 32 × 32 | `#00696B` |
| Line 1 | 76, 316, 260 × 20 | "→ Swipe right to complete" 12 pt |
| Line 2 | 76, 338, 260 × 20 | "← Swipe left to delete" |
| Line 3 | 76, 360, 200 × 20 | "📳 Shake to reset today" (or a vibration icon) |
| Text button "Got it" | 272, 364, 64 × 28 | `#00696B` bold |
| Ghost nudge (optional) | 24, 512, 360 × 72 | Dashed outline copy of R2, opacity 40, label "hint nudge (once)" |

Callout under the frame: "Shown once · reopen from ⋮ Gesture tips, Profile → Gesture guide, or Settings → Show gesture tips again".

**Notes in row 1:** paste the "Gesture design decisions (adjustable)" bullet list (same text as page 09) and the "Motion & feedback summary" table from `gesture-interaction-states.md`:
- drag 1:1
- spring back 200 ms
- threshold tick 100 ms
- complete 250 ms
- delete 250 ms
- reset 300 ms
- snackbar 4 s (10 s with Undo)
- reduced motion = instant

---

## Step 5 — Sequence 1: Swipe Right → Complete (layout T, frames top 1120)

| | **G02** (80, 1120) dragging, below threshold | **G03** (520, 1120) past threshold | **G04** (960, 1120) completed | **G09** (1400, 1120) already completed |
|---|---|---|---|---|
| Target row | R2 (y 408) | R2 | R2 | **R1** (y 336) |
| Background | Complete bg at (0, 408). Icon **`#3F4948` 24** | Complete bg. Icon **`#00696B` 32** at (20, 428), label **bold** | none | Complete bg at (0, 336), behind the ghost only |
| Row position | R2 shortened: **(126, 408, 234 × 72)**, text "☐ Breakfast — 2…" | R2 shortened: **(216, 408, 144 × 72)**, text "☐ Breakf…" | R2 back at (0, 408, 360 × 72) | Ghost: dashed outline (216, 336, 144 × 72), opacity 50 + solid R1 at (0, 336, 360 × 72) |
| Threshold line | x 180, y 400–488; row's left edge (126) is **left** of it | x 180; row edge (216) is **past** it | — | — |
| Finger + arrow | Finger at (230, 428); arrow (150, 500) → (260, 500) → | Finger at (320, 428); arrow → | — | Arrow → then a return arrow ← labelled "springs back" |
| Row state | Pending | Pending (until release) | ✓, strikethrough, tint `#C8E6C9` 40% | R1 unchanged (still ✓) |
| Progress text / bar | 3 of 5 · 60% / 197 | same | **4 of 5 done · 80%** / bar **262** wide | 3 of 5 · 60% |
| Chips | All (5) · Pending (2) · Completed (3) | same | **Pending (1) · Completed (4)** | unchanged |
| Snackbar (16, 568, 328 × 48) | — | — | "'Breakfast' completed" + **Undo** (`#80D4D6`) at (280, 580) | "'Morning walk' is already completed" (no action) |
| Note under frame | "Release here = spring back, no change" | "Haptic tick when crossing 50% · release = COMPLETE" | "Row returns, ✓ fills, bar animates (250 ms)" | "Prevents double completion · no data change (FC8 B6 → B7)" |
| Arrow to next | "drag past 50%" | "release" | — | label above the frame: "separate case: task already done" |

**Accessibility card (1840, 1120, 360 × 300), Note style:**
> "Tap alternative: tick the row's checkbox (48 × 48 dp touch area). TalkBack action: 'Mark as completed'. Undo within 10 s returns R2 to Pending and progress to 60%."

---

## Step 6 — Sequence 2: Swipe Left → Delete (layout S, frames top 2040)

| | **G05** (80, 2040) below threshold | **G06** (520, 2040) past threshold | **G07** (960, 2040) confirm (D06) | **G08** (1400, 2040) deleted |
|---|---|---|---|---|
| Target row | R5 (y 480) | R5 | R5 | removed |
| Background | Delete bg at (0, 480). Icon **`#3F4948` 24** | Delete bg. Icon **`#BA1A1A` 32** at (308, 500), label bold | Delete bg (visible under the scrim) | — |
| Row position | R5 shortened: **(0, 480, 234 × 72)**, text "…ing walk ✓ · icon · ⋮" | R5 shortened: **(0, 480, 144 × 72)**, text "…k · icon · ⋮" | stays as in G06 | gone: dashed outline (0, 480, 360 × 72) with ↑↓ arrows "collapses (250 ms)" |
| Threshold line | x 180; row's right edge (234) is **right** of it | row edge (144) is **past** it | — | — |
| Finger + arrow | Finger at (160, 500); arrow ← | Finger at (100, 500); arrow ← | — | — |
| Overlay | — | — | Scrim (0, 0, 360 × 800) black 32% · dialog (see below) | — |
| Progress | 3 of 5 · 60% | same | same | **2 of 4 done · 50%** / bar **164** |
| Chips | All (5) · Pending (2) · Completed (3) | same | same | **All (4) · Pending (2) · Completed (2)** |
| Snackbar | — | — | — | "Task deleted" at (16, 568) |
| Note | "Release here = spring back" | "Haptic tick · release = ask to DELETE" | "Delete confirms · Cancel restores the row" | "Task soft-deleted; past history kept" |
| Arrow to next | "drag past 50%" | "release" | "Delete" | — |

**D06 dialog in G07 (relative to the frame):**

| Part | x, y, w × h | Content |
|---|---|---|
| Dialog surface | 24, 280, 312 × 232 | `#E5E9E8`, arc 28 |
| Icon | 168, 304, 24 × 24 | `delete` `#BA1A1A` |
| Title | 48, 336, 264 × 32 | "Delete task?" 24 pt, centred |
| Body | 48, 376, 264 × 64 | "'Evening walk' will be removed from Bella's routine. Past history is kept." 14 pt |
| Cancel | 160, 464, 72 × 40 | `#00696B` |
| Delete | 240, 464, 72 × 40 | `#BA1A1A` bold |

**Cancel-path card (1840, 2040, 360 × 360):**
- A mini dialog (copy of the D06 group, scaled to 50%) with "Cancel" highlighted → arrow → a mini row back at x 0.
- Text: "Cancel → task preserved, no snackbar, no data change. Data on Delete: isActive = false; today's row removed; earlier days kept. Tap alternative: row ⋮ → Delete task (same dialog). TalkBack: 'Delete task'."

---

## Step 7 — Sequence 3: Shake → Reset (layout T, frames top 2960)

**Shake illustration (no frame, x 80–440):**

| Part | Position (absolute) | Details |
|---|---|---|
| Phone outline | (180, 3150), 160 × 300 | Rounded rect arc 12, stroke `#191C1C` 2, white |
| Ghost copies | same position, rotated −10° and +10° (*Arrange → Rotation*) | Opacity 30 |
| Motion lines | 3 each side: (130, 3220) – (130, 3380) and (390, 3220) – (390, 3380), 40 px apart | Curved line segments, stroke 2 `#9A4600` |
| Label | (80, 3480), 360 × 24 | "Shake (≈ 2.7 g — design decision)" 14 bold, centred |
| Guards | (80, 3512), 360 × 48 | "Guards: S17 Today visible · setting on · no dialog open · 3 s cooldown" 12 pt, centred |

| | **G10** (520, 2960) shake → dialog D07 | **G11** (960, 2960) reset done | **G12** (1400, 2960) nothing to reset |
|---|---|---|---|
| Starting data | Baseline (R1, R4 completed) | — | **All rows pending** (no ✓) |
| Overlay | Scrim 32% + D07 dialog (below) | none | none |
| Rows after | unchanged under the scrim | **all unticked**, no strikethrough, no tint | unchanged (all pending) |
| Progress | 3 of 5 · 60% | **0 of 5 done · 0%**, empty bar | 0 of 5 · 0% |
| Chips | Pending (2) · Completed (3) | **Pending (5) · Completed (0)** | Pending (5) · Completed (0) |
| Snackbar (16, 568) | — | "Today's checklist reset" | "Nothing to reset — no tasks completed today" |
| Note under frame | "Cancel → nothing changes, cooldown starts" | Red-bordered Note: "Only today's statuses → PENDING. Never deleted: task definitions, routines, past records, medical records" | "No dialog when nothing is completed (FC8 C6 → C7)" |
| Arrow to next | "Reset" | — | label above: "separate case: none completed" |

Arrow from the illustration to G10: 64 × 32 at (448, 3344), label "shake detected".

**D07 dialog in G10 (relative):**

| Part | x, y, w × h | Content |
|---|---|---|
| Dialog surface | 24, 280, 312 × 232 | `#E5E9E8`, arc 28 |
| Icon circle | 160, 296, 40 × 40 | `#FFDBC8` with `restart_alt` `#9A4600` 24 centred |
| Title | 48, 344, 264 × 32 | "Reset today's checklist?" 22 pt, centred |
| Body | 48, 384, 264 × 64 | "3 completed tasks will be marked as pending. Your tasks and history won't be deleted." 14 pt |
| Cancel | 168, 464, 72 × 40 | `#00696B` |
| Reset | 248, 464, 64 × 40 | `#BA1A1A` bold |

**Accessibility card (1840, 2960, 360 × 300):**
> "Tap alternative: app bar ⋮ → Reset today (same D07 dialog). Shake can be turned off in Settings (S24). Reduced motion: instant changes, snackbars still shown."

---

## Step 8 — Self-check, then ask for Review 8
- ☐ 12 states labelled G01–G12, in three separate horizontal sequences + the baseline row
- ☐ Each sequence shows before → gesture → threshold → feedback → (dialog) → after
- ☐ Numbers exact: 60% → 80% (G04); 2 of 4 · 50% (G08); 0 of 5 · 0% (G11)
- ☐ Snackbars at y 568 (above the extended FAB), texts exactly as above
- ☐ Swipe backgrounds use icon + text, never colour alone
- ☐ Accessibility alternative shown for all three gestures
- ☐ The reset note states that nothing is deleted
- ☐ Slid rows drawn shortened (nothing sticks out of a frame)
- ☐ Saved, uncompressed

Then tell me **"review page 13"**.
