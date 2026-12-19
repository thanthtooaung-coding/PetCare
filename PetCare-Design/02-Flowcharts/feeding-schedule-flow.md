# FC4 — Feeding Schedule Flow (+ FC4-G Grooming variant)

**Screens:** S11 Feeding Schedule · S12 Add/Edit Feeding · S15 Grooming · S16 Add/Edit Grooming · D02 / D04 delete dialogs · D08 discard dialog · D09 time picker
**Draw.io page:** `05 FC Feeding+Grooming`. Draw FC4 on the left half and FC4-G on the right half. Or draw FC4 fully and FC4-G as a compact version using the same shapes.

## Feeding field rules (Note box)

| Field | Required? | Rule |
|---|---|---|
| Pet | Yes | Pre-selected when opened from Pet Details; dropdown otherwise |
| Food name | Yes | 1–40 characters (e.g. "Dry kibble — salmon") |
| Quantity | Yes | Number > 0 + unit (g, kg, cup, can, ml, pieces) |
| Feeding time(s) | Yes | At least one time; "+ Add time" adds more (max 6); no duplicates |
| Frequency | Yes | Daily / Specific days (then pick ≥ 1 weekday chip) |
| Reminder | No | Switch, default ON |
| Notes | No | Max 200 |
| Allergy check | — | If the food name contains a word from the pet's **Allergies** field, show a warning (not a block): "Bella is allergic to chicken. Save anyway?" |

---

## FC4 — Feeding step table

| ID | Shape | Label | Next |
|---|---|---|---|
| F1 | OVAL | Start: user opens Feeding Schedule (S11) for a pet | F2 |
| F2 | RECT | Load the pet's feeding schedules and today's feeds | F3 |
| F3 | DIAM | Any schedules? | Yes → F5 · No → F4 |
| F4 | PARA | Show empty state "No feeding schedule yet" + "Add feeding" | F6 |
| F5 | PARA | Show "Today" timeline (feeds with checkboxes) and "All schedules" list | F6 |
| F6 | PARA | Input: user action | F7 |
| F7 | DIAM | Which action? | Add → F10 · Edit → F20 · Delete → F30 · Mark done → F40 · Share → F50 · Back → F99 |
| **Add / Edit (same form)** | | | |
| F10 | PARA | Show Add Feeding (S12), empty | F11 |
| F20 | PARA | Show Edit Feeding (S12) with saved values | F11 |
| F11 | PARA | Input: food name, quantity + unit, time(s), frequency, days, reminder, notes | F12 |
| F12 | RECT | Tap "Save"; validate | F13 |
| F13 | DIAM | Valid? | Yes → F15 · No → F14 |
| F14 | PARA | Show error under invalid fields | F11 |
| F15 | DIAM | Food matches a pet allergy? | Yes → F16 · No → F18 |
| F16 | PARA | Show warning dialog "Bella is allergic to chicken. Save anyway?" | F17 |
| F17 | DIAM | Save anyway? | Yes → F18 · No → F11 |
| F18 | RECT | Save FeedingSchedule; add today's remaining feeds to the checklist (if the pet's routine includes schedules) | F19 |
| F19 | DIAM | Reminder ON? | Yes → F19a · No → F19b |
| F19a | RECT (predefined) | → FC1 Part B: schedule feeding reminders | F19b |
| F19b | PARA | Show snackbar "Feeding schedule saved" | F2 |
| **Delete** | | | |
| F30 | PARA | Show dialog D02 "Delete 'Dry kibble' schedule? Its reminders will stop." | F31 |
| F31 | DIAM | User taps "Delete"? | Yes → F32 · No → F5 |
| F32 | RECT | Delete schedule; cancel its reminders; keep past completion history | F33 |
| F33 | PARA | Show snackbar "Schedule deleted" | F2 |
| **Mark as completed** | | | |
| F40 | DIAM | Feed already marked done today? (e.g. already marked from the checklist or the reminder's "Mark done") | Yes → F41 · No → F42 |
| F41 | PARA | Show snackbar "Already marked as fed" (checkbox stays ticked) | F5 |
| F42 | RECT | Set today's task row for this feed to COMPLETED; record time | F43 |
| F43 | RECT | Recalculate today's progress (dashboard & checklist update) | F44 |
| F44 | PARA | Show snackbar "Bella fed at 08:02 · Undo" | F5 |
| **Share** | | | |
| F50 | RECT (predefined) | → FC7 Task Delegation, type "Feeding schedule" | F5 |
| F99 | OVAL | End: back to Pet Details (S10) | — |

> **Mark done vs untick:** "Mark done" (F40) only completes a feed and never completes it twice. Unticking is a separate, deliberate action: tapping a ticked checkbox, or "Undo" in the snackbar, sets the feed back to PENDING. Add it as a small optional branch if space allows.

---

## FC4-G — Grooming variant (same pattern)

Use the FC4 structure with these differences:

| FC4 step | FC4-G version | Difference |
|---|---|---|
| F1–F5 | G1–GR5 | Load grooming tasks; show filter chips **All · Bathing · Brushing · Nail trimming · Other**; each card shows "Next: Sat 21 Dec" and "Last done: 14 Dec". Overdue items in red with "Overdue". |
| F11 | GR11 | Input: **grooming type** (Bathing / Hair brushing / Nail trimming / Other), title, **frequency "every N days/weeks"**, start date, time, reminder, notes |
| F13 | GR13 | Rules: type required; N between 1 and 52; start date required |
| F15–F17 | — | No allergy check (remove these steps) |
| F18 | GR18 | Save GroomingTask; **nextDueDate = start date** |
| F30–F33 | G30–GR33 | Dialog **D04** "Delete 'Nail trimming'?" |
| F40–F44 | G40–GR44 | Mark done: **lastDoneDate = today; nextDueDate = today + frequency**; snackbar "Nail trimming done. Next: 4 Jan" |
| F50 | — | No share action (sharing is done through care instructions) |

### FC4-G step table (compact)

| ID | Shape | Label | Next |
|---|---|---|---|
| GR1 | OVAL | Start: open Grooming (S15) | GR2 |
| GR2 | RECT | Load grooming tasks; work out overdue / due today | GR3 |
| GR3 | DIAM | Any tasks? | Yes → GR5 · No → GR4 |
| GR4 | PARA | Empty state "No grooming tasks" + "Add grooming task" | GR6 |
| GR5 | PARA | Show filter chips + grooming cards | GR6 |
| GR6 | DIAM | Which action? | Add/Edit → GR11 · Delete → GR30 · Mark done → GR40 · Back → GR99 |
| GR11 | PARA | Show S16 form; input type, title, frequency, start date, time, reminder, notes | GR13 |
| GR13 | DIAM | Valid? | Yes → GR18 · No → GR14 |
| GR14 | PARA | Show field errors | GR11 |
| GR18 | RECT | Save GroomingTask; set next due date; schedule reminder if ON (→ FC1-B) | GR19 |
| GR19 | PARA | Snackbar "Grooming task saved" | GR2 |
| GR30 | PARA | Dialog D04 "Delete 'Nail trimming'?" | GR31 |
| GR31 | DIAM | Delete? | Yes → GR32 · No → GR5 |
| GR32 | RECT | Delete task; cancel reminders | GR33 |
| GR33 | PARA | Snackbar "Grooming task deleted" | GR2 |
| GR40 | DIAM | Already done today? | Yes → GR41 · No → GR42 |
| GR41 | PARA | Snackbar "Already done today" | GR5 |
| GR42 | RECT | lastDone = today; nextDue = today + frequency; mark today's task row COMPLETED | GR44 |
| GR44 | PARA | Snackbar "Done. Next: 4 Jan" | GR2 |
| GR99 | OVAL | End: back to Pet Details (S10) | — |

## Drawing sequence

1. FC4 main column: F1 → F7.
2. Under F7, create **five columns**: Add/Edit (F10/F20 → F19b), Delete (F30–F33), Mark done (F40–F44), Share (F50), Back (F99).
3. In Add/Edit, show F10 and F20 side by side both flowing into **one** F11. This shows that one form serves both add and edit.
4. Put the allergy check (F15–F17) as a short side loop right of the main Add/Edit path. Colour the warning F16 in orange container.
5. Mark done: F40 is the **"prevent double completion"** decision. Make it clearly visible.
6. Draw FC4-G on the right half of the page with the same column layout, using the compact table.
7. Add the field rules Note under each chart and one shared legend.
