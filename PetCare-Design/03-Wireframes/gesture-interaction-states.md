# Gesture Interaction States (G01–G12)

**Screen:** S17 Care Checklist, Today view. **Flowchart:** FC8 (8A, 8B, 8C).
**Draw.io page:** `13 Gesture States`. Draw **three rows of frames**, one row per gesture, so the sequence reads like a comic strip from left to right.

```
Row 0:  G01 Hint
Row 1 (8B Swipe Right → Complete):   G02 → G03 → G04        + G09 (already completed)
Row 2 (8A Swipe Left  → Delete):     G05 → G06 → G07 → G08  (+ G07 cancel note)
Row 3 (8C Shake       → Reset):      G10 → G11              + G12 (nothing to reset)
```

To save time you may draw only the **top 360 × 480** of S17 (app bar, progress header and 3 task rows) for each state, plus the snackbar area. Show the full frame only for G01.

## Common sample data (use in every state)

Progress header before any action: **"3 of 5 done · 60%"**.

| Row | Task | Time · Category · Pet | Status |
|---|---|---|---|
| R1 | Morning walk | 07:00 · Exercise · Bella | Completed |
| R2 | Breakfast — 200 g kibble | 08:00 · Feeding · Bella | Pending |
| R3 | Brush teeth | 09:00 · Hygiene · Max | Pending |
| R4 | Give Apoquel | 09:00 · Medication · Bella | Completed |
| R5 | Evening walk | 18:00 · Exercise · Bella | Completed |

## Swipe layer construction (Draw.io)

Each swipe state is built from **three stacked shapes** in the row's position (0, y, 360 × 72):

1. **Bottom layer, right-swipe background:** rectangle 360 × 72, fill Primary Container `#B2EFEC`. Icon `check_circle` (24, Primary) at x 24 + label "Complete" (Label Large) at x 56.
2. **Bottom layer, left-swipe background:** rectangle 360 × 72, fill Error Container `#FFDAD6`. Icon `delete` (24, Error) at x 312 + label "Delete" right-aligned at x 240.
3. **Top layer, the row itself (C-26):** moved sideways by the swipe distance. For a right swipe of 35%, move the row to x = +126. For a left swipe of 60%, move it to x = −216. Draw.io clips nothing, so **crop visually**: place a white rectangle outside the frame edges, or group the row inside a 360-wide container with *Clip* on (container style option, if your version has it).

Add a hand/finger icon (Mockups or Android library, or a simple circle "finger" 32) with a curved arrow showing the drag direction.

---

## G01 — Gesture hint (first visit)

| Element | Spec |
|---|---|
| Card (C-41) | (16, 304, 328 × 96), Secondary Container, radius 16 |
| Content | `swipe` icon 32 · line 1 "**Swipe right** to complete" with → arrow icon · line 2 "**Swipe left** to delete" with ← · line 3 "**Shake** to reset today" with `vibration` icon |
| Button | Text button "Got it" (bottom-right of card) |
| Behaviour | Shown once; "Got it" hides it for good. It can be shown again from S17 ⋮ "Gesture tips", Profile "Gesture guide", or Settings "Show gesture tips again" |
| Optional animation note | "Row R2 nudges right 24dp then back once, to hint that it can be swiped" |

---

## Row 1 — 8B Swipe Right → Complete Task

### G02 — Dragging right (below threshold)
| Element | Spec |
|---|---|
| Row R2 | Shifted right by **~35%** (x = +126) |
| Revealed background | Primary Container, `check_circle` icon **in On Surface Variant (grey), size 24**, label "Complete" |
| Finger | On the row with → arrow |
| Annotation | "Below 50%: releasing here springs the row back. Nothing changes." |

### G03 — Past threshold (≥ 50%)
| Element | Spec |
|---|---|
| Row R2 | Shifted right by **~60%** (x = +216) |
| Background | Icon turns **Primary** and grows to **32**; label bold |
| Feedback | Annotation: "short vibration (haptic tick) when crossing 50%" |
| Annotation | "Release now = COMPLETE" |

### G04 — Completed (result)
| Element | Spec |
|---|---|
| Row R2 | Back at x = 0; checkbox ☑ Primary; title strikethrough, On Surface Variant; Success Container tint at 40% |
| Progress header | **"4 of 5 done · 80%"**; bar animates from 60% to 80% |
| Pending chip | "Pending (1)", "Completed (4)" |
| Snackbar (C-34) | (16, 568, 328 × 48), above the Extended FAB: "'Breakfast' completed" + action **Undo** (Inverse Primary) |
| Annotation | "Undo (10 s) → back to Pending, progress 60%" |

### G09 — Swipe right on an already completed task (blocked)
| Element | Spec |
|---|---|
| Row R1 (Morning walk, already completed) | Draw two ghosts: the row dragged right (dashed outline at x = +216), then an arrow showing it **springing back** to x = 0 |
| Status | Unchanged (☑ still ticked). Progress unchanged "3 of 5 · 60%" |
| Snackbar | "'Morning walk' is already completed" (no action) |
| Annotation | "Prevents accidental double completion. No data change." |

---

## Row 2 — 8A Swipe Left → Delete Task

### G05 — Dragging left (below threshold)
| Element | Spec |
|---|---|
| Row R5 (Evening walk) | Shifted left ~35% (x = −126) |
| Revealed background | Error Container, `delete` icon grey 24, label "Delete" |
| Annotation | "Below 50%: springs back" |

### G06 — Past threshold
| Element | Spec |
|---|---|
| Row R5 | Shifted left ~60% (x = −216) |
| Background | Icon turns **Error** red and grows to 32 + haptic tick |
| Annotation | "Release = ask to DELETE" |

### G07 — Confirmation dialog (D06)
| Element | Spec |
|---|---|
| Row R5 | Stays shifted left with red background visible behind the scrim |
| Scrim | Black at 32% over the whole frame |
| Dialog | (24, 280, 312 × 232), radius 28. Icon `delete` (Error) · Title "Delete task?" · Body "'Evening walk' will be removed from Bella's routine. Past history is kept." · Buttons: text "Cancel" · text "**Delete**" in Error colour |
| Annotation (cancel path) | "Cancel → dialog closes, row slides back to x = 0, task preserved, no snackbar" |

### G08 — Deleted (result)
| Element | Spec |
|---|---|
| List | Row R5 gone; draw a dashed collapsing outline (72 → 0 height) with a note "row collapses, 250 ms" |
| Progress header | Recalculated from remaining tasks: **"2 of 4 done · 50%"** (R5 was completed, so both counts drop by 1) |
| Snackbar | "Task deleted" |
| Annotation | "Task definition deactivated; today's row removed; past days' records kept." |

---

## Row 3 — 8C Shake Device → Reset Today's Checklist

### G10 — Shake detected → confirmation dialog (D07)
| Element | Spec |
|---|---|
| Beside the frame | Phone outline with 3 curved **motion lines** on each side and the label "Shake (≈ 2.7 g)" |
| Frame | S17 with 3 completed tasks, under a 32% scrim |
| Dialog | Icon `restart_alt` (Tertiary) · Title "Reset today's checklist?" · Body "3 completed tasks will be marked as pending. Your tasks and history won't be deleted." · Buttons "Cancel" · "**Reset**" (Error colour) |
| Annotations | "Only on S17 Today view, only if enabled in Settings, ignored if a dialog is already open, 3 s cooldown" · "Cancel → nothing changes" |

### G11 — Reset complete (result)
| Element | Spec |
|---|---|
| Rows | All 5 rows unticked (☐), no strikethrough, no tint |
| Progress header | **"0 of 5 done · 0%"**, bar empty |
| Filter chips | "Pending (5)" · "Completed (0)" |
| Snackbar | "Today's checklist reset" |
| Annotation | "Only today's completion statuses changed to PENDING. No tasks, routines or history deleted." |

### G12 — Nothing to reset
| Element | Spec |
|---|---|
| Frame | S17 with 0 completed tasks |
| Snackbar | "Nothing to reset — no tasks completed today" |
| Annotation | "No dialog shown when there is nothing to reset" |

---

## Motion & feedback summary (put as a Note on the page)

| Moment | Motion | Duration |
|---|---|---|
| Drag | Row follows the finger 1:1 | — |
| Spring back (below threshold / cancel) | Ease-out back to x = 0 | 200 ms |
| Threshold crossed | Icon scale 24 → 32 + haptic tick | 100 ms |
| Complete | Row returns; check fills; progress bar animates | 250 ms |
| Delete | Row slides out, then height collapses | 250 ms |
| Reset | Ticks fade out together; bar animates to 0 | 300 ms |
| Snackbar | Slides up; stays 4 s (10 s with Undo) | — |
| Reduced motion (system setting) | No sliding/scaling; instant changes; snackbars still shown | — |

## Accessibility summary

| Gesture | Tap alternative | Screen reader (TalkBack) action |
|---|---|---|
| Swipe right (complete) | Checkbox on the row (48 × 48 touch area) | Custom action "Mark as completed" |
| Swipe left (delete) | Row ⋮ → "Delete task" | Custom action "Delete task" |
| Shake (reset) | App bar ⋮ → "Reset today" | Menu item is focusable |

Colour is never the only signal: every swipe background has an **icon and a text label**, and completed rows have a tick and strikethrough.
