# FC8 — Gesture Control Flow (Selected Desirable Feature)

**Screen:** S17 Care Checklist, **Today** view. Gesture states G01–G12 are in `03-Wireframes/gesture-interaction-states.md`.
**Dialogs:** D06 Delete task · D07 Reset today's checklist
**Draw.io page:** `09 FC Gestures`. Three swimlanes side by side, **one per gesture**, with a shared start at the top:

| Lane | Gesture | Action | Confirmation? |
|---|---|---|---|
| **8A** | Swipe Left ← | DELETE task | Yes (D06) |
| **8B** | Swipe Right → | COMPLETE task | No (Undo offered in snackbar) |
| **8C** | Shake device | RESET today's checklist | Yes (D07) |

## Gesture design decisions (adjustable) — Note box; same values in every document

These values are **our design choices**, commonly used on Android and adjustable after testing. They aren't assignment rules.

| Decision | Value |
|---|---|
| Where gestures work | Only S17 Care Checklist, Today view. Not in Week view, not while a dialog or sheet is open. |
| Swipe threshold | Row must be dragged past **50% of its width**, or flung quickly. Otherwise it springs back and nothing happens. |
| Swipe start area | Inside the row, not the 24dp system-gesture strip at the screen edges |
| Swipe visuals | Right: Primary Container background + `check_circle` + "Complete". Left: Error Container background + `delete` + "Delete". Icon grows and the phone gives a short vibration when the threshold is passed. |
| Shake detection | Accelerometer: acceleration above about **2.7 g**. Ignore repeat shakes for **3 seconds** (cooldown). |
| Shake listening | Only while S17 is on screen. Stops when the user leaves S17 or the app goes to the background (saves battery, prevents accidents). |
| Shake setting | Settings (S24) → "Shake to reset today's checklist" (default ON) |
| Tap alternatives | Checkbox = complete · Row ⋮ → Delete = delete · App bar ⋮ → "Reset today" = reset. They use the **same** confirmation and feedback as the gestures. |
| Data effects | Delete → task definition deactivated, today's pending row removed, **past history kept**. Complete → today's row COMPLETED. Reset → today's rows set to PENDING; nothing deleted. |

---

## Shared start

| ID | Shape | Label | Next |
|---|---|---|---|
| GS0 | OVAL | Start: user opens Care Checklist (S17) — Today view | GS0a |
| GS0a | RECT | Load today's tasks; calculate progress; start shake listener (if enabled in Settings) | GS0b |
| GS0b | DIAM | First time on this screen? | Yes → GS0c · No → GS0d |
| GS0c | PARA | Show gesture hint card (G01): "Swipe right to complete · Swipe left to delete · Shake to reset today" → "Got it" | GS0d |
| GS0d | PARA | Input: user gesture | GS0e |
| GS0e | DIAM | Which gesture? | Swipe left → A1 · Swipe right → B1 · Shake → C1 |

## Lane 8A — Swipe Left → Delete Task

| ID | Shape | Label | Next |
|---|---|---|---|
| A1 | PARA | Input: user drags a task row to the left | A2 |
| A2 | RECT | Detect swipe; show red background with delete icon behind the row (G05) | A3 |
| A3 | DIAM | Dragged past 50% (or fast fling)? | Yes → A5 · No → A4 |
| A4 | RECT | Row springs back; no change | A99 |
| A5 | RECT | Identify action = **DELETE** | A6 |
| A6 | PARA | Show confirmation dialog D06 (G07): "Delete task?" — "'Evening walk' will be removed from Bella's routine. Past history is kept." [Cancel] [Delete] | A7 |
| A7 | DIAM | User confirms "Delete"? | Yes → A9 · No → A8 |
| A8 | RECT | **Cancelled:** row slides back into place; task preserved unchanged | A8a |
| A8a | OVAL | End: checklist unchanged | — |
| A9 | RECT | Deactivate task; remove today's row for it; cancel its reminders; keep past history | A10 |
| A10 | DIAM | Deleted successfully? | Yes → A12 · No → A11 |
| A11 | PARA | Show snackbar "Couldn't delete task. Try again."; restore row | A8a |
| A12 | RECT | Refresh checklist (row collapses with animation); recalculate progress | A13 |
| A13 | PARA | Show snackbar "Task deleted" (G08) | A99 |
| A99 | OVAL | End: checklist refreshed | — |

## Lane 8B — Swipe Right → Complete Task

| ID | Shape | Label | Next |
|---|---|---|---|
| B1 | PARA | Input: user drags a task row to the right | B2 |
| B2 | RECT | Detect swipe; show teal background with check icon behind the row (G02) | B3 |
| B3 | DIAM | Dragged past 50% (or fast fling)? | Yes → B5 · No → B4 |
| B4 | RECT | Row springs back; no change | B99 |
| B5 | RECT | Identify action = **COMPLETE** | B6 |
| B6 | DIAM | Task already COMPLETED today? | Yes → B7 · No → B8 |
| B7 | PARA | **Prevent double completion:** row springs back; snackbar "'Morning walk' is already completed" (G09) | B99 |
| B8 | RECT | Set today's status to COMPLETED; save time completed | B9 |
| B9 | RECT | Update checklist progress (e.g. 3/5 → 4/5, 80%); row shows tick + strikethrough (G04) | B10 |
| B10 | PARA | Show snackbar "'Breakfast' completed" with **Undo** (G04) | B11 |
| B11 | DIAM | User taps Undo (within 10 s)? | Yes → B12 · No → B99 |
| B12 | RECT | Set status back to PENDING; recalculate progress; snackbar "Marked as pending" | B99 |
| B99 | OVAL | End: checklist updated | — |

## Lane 8C — Shake Device → Reset Today's Checklist

| ID | Shape | Label | Next |
|---|---|---|---|
| C1 | PARA | Input: user shakes the phone | C2 |
| C2 | RECT | Read accelerometer; calculate shake strength | C3 |
| C3 | DIAM | Strength above threshold (≈ 2.7 g)? | Yes → C4 · No → C99 |
| C4 | DIAM | Shake enabled in Settings, S17 visible, no dialog open, and cooldown (3 s) passed? | Yes → C5 · No → C99 |
| C5 | RECT | Identify action = **RESET**; short vibration | C6 |
| C6 | DIAM | Any tasks completed today? | Yes → C8 · No → C7 |
| C7 | PARA | Show snackbar "Nothing to reset — no tasks completed today" (G12) | C99 |
| C8 | PARA | Show confirmation dialog D07 (G10): "Reset today's checklist? 3 completed tasks will be marked as pending. Your tasks and history won't be deleted." [Cancel] [Reset] | C9 |
| C9 | DIAM | User confirms "Reset"? | Yes → C11 · No → C10 |
| C10 | RECT | **Cancelled:** keep current statuses; start cooldown | C99 |
| C11 | RECT | Set **only today's** task rows to PENDING; clear completion times. (Task definitions, routines and past days untouched) | C12 |
| C12 | RECT | Update progress to 0%; refresh rows (ticks removed) | C13 |
| C13 | PARA | Show snackbar "Today's checklist reset" (G11) | C14 |
| C14 | RECT | Start 3 s cooldown | C99 |
| C99 | OVAL | End | — |

## Layout plan

```
                                GS0 Start
                                GS0a Load + start shake listener
                                GS0b First time? ─Yes─► GS0c Hint
                                GS0d Gesture input ◄────┘
                                GS0e Which gesture?
            ┌─── Swipe left ─────────┼──── Swipe right ─────┐──── Shake ──────────┐
 ┌──── 8A DELETE (red header) ─┐ ┌── 8B COMPLETE (teal header) ─┐ ┌── 8C RESET (orange header) ─┐
 │ A1                          │ │ B1                           │ │ C1                          │
 │ A2                          │ │ B2                           │ │ C2                          │
 │ A3 ─No─► A4 ─► A99          │ │ B3 ─No─► B4 ─► B99           │ │ C3 ─No─► C99                │
 │ A5                          │ │ B5                           │ │ C4 ─No─► C99                │
 │ A6 (dialog D06)             │ │ B6 ─Yes─► B7 (already done)  │ │ C5                          │
 │ A7 ─No─► A8 ─► A8a          │ │ B8                           │ │ C6 ─No─► C7                 │
 │ A9                          │ │ B9                           │ │ C8 (dialog D07)             │
 │ A10 ─No─► A11               │ │ B10                          │ │ C9 ─No─► C10                │
 │ A12                         │ │ B11 ─Yes─► B12               │ │ C11                         │
 │ A13                         │ │ B99                          │ │ C12                         │
 │ A99                         │ │                              │ │ C13 → C14 → C99             │
 └─────────────────────────────┘ └──────────────────────────────┘ └─────────────────────────────┘
```

## Drawing sequence

1. Draw the shared start GS0 → GS0e centred at the top.
2. Insert **three vertical swimlanes** (each about 420 wide, gap 40). Header colours: 8A Error Container `#FFDAD6`, 8B Primary Container `#B2EFEC`, 8C Tertiary Container `#FFDBC8`. Header text: "8A Swipe Left → Delete Task", "8B Swipe Right → Complete Task", "8C Shake Device → Reset Today's Checklist".
3. Add a small gesture icon in each header (an arrow ←, an arrow →, a phone with motion lines). Draw.io's *Android* or *Mockups* libraries have phone shapes; motion lines are 3 short curved lines.
4. In each lane, draw the happy path straight down the lane's centre. Put "No/Cancel" outcomes on the lane's right side.
5. **Make the key decisions stand out:**
   - 8A: A3 threshold, **A7 confirm delete**
   - 8B: B3 threshold, **B6 already completed?**
   - 8C: C3 threshold, C4 guards, **C9 confirm reset**
   Give confirmation diamonds a thicker (2px) border.
6. Draw the confirmation dialogs (A6, C8) as parallelograms (output to user). Optionally attach a small thumbnail sketch of the dialog as a *Note*.
7. Add the "Gesture design decisions (adjustable)" Note box under the lanes and the legend.
8. Check: every lane has its own Start-branch arrow from GS0e and its own End oval, so the three gestures are clearly separate.
