# FC6 — Care Routine & Checklist Generation Flow

**Screens:** S17 Care Checklist · S18 Create/Edit Routine · S19 Task Details · B01 Quick Add Task · B03 Add/Edit Care Task sheet · D05 Delete routine · D08 Discard changes
**Draw.io page:** `07 FC Routine`. This is the most important core flowchart, so give it a full page.

## Key terms (simple language)

- **Care routine** = a named plan for one pet, e.g. "Bella's daily care". It contains tasks.
- **Care task** = one job in the routine: "Morning walk, 07:00, daily".
- **Checklist** = the list of tasks **due on a given day**, each with a status (Pending / Completed). It is *generated* from the routine.
- **Personalised** = the checklist uses the pet's own profile: allergies and diet notes appear on feeding tasks, and (if switched on) the pet's existing feeding, medication and grooming schedules are added automatically.

## Task field rules (Note box)

| Field | Required? | Rule |
|---|---|---|
| Task name | Yes | 1–40 characters |
| Category | Yes | Feeding · Medication · Grooming · Exercise · Hygiene · Health check · Play · Training · Other |
| Frequency | Yes | Daily or Weekly. Weekly → choose ≥ 1 weekday |
| Time | Yes | Time picker |
| Required supplies | No | Input chips (e.g. "Leash", "Poop bags"), max 10 |
| Notes | No | Max 200 |
| Image | No | One optional reference photo (camera/gallery) |

Routine rules: pet required · routine name 1–40 characters · start date (default today, not in the past) · **at least one task**.

---

## Part A — Create routine & generate checklist

| ID | Shape | Label | Next |
|---|---|---|---|
| C1 | OVAL | Start: user taps "New routine" (S17 FAB or Pet Details) | C2 |
| C2 | PARA | Show Create Routine (S18) | C3 |
| C3 | PARA | Input: select pet (pre-filled if opened from a pet) | C4 |
| C3a | DIAM | (before C3) User has at least one pet? | Yes → C3 · No → C3b |
| C3b | PARA | Show "Add a pet first" + "Add pet" button (→ FC3) | C99 |
| C4 | PARA | Input: routine name, start date, notes | C5 |
| C5 | PARA | Input: switch "Include Bella's feeding, medication & grooming schedules" (default ON) | C6 |
| C6 | PARA | Input: tap "+ Add task" → bottom sheet B03 | C7 |
| C7 | PARA | Input: task name, category, Daily/Weekly (+ weekdays), time, supplies, notes, optional image | C8 |
| C8 | DIAM | Task fields valid? | Yes → C10 · No → C9 |
| C9 | PARA | Show error under invalid fields in the sheet | C7 |
| C10 | RECT | Add task to the routine's task list (shown under "Daily tasks" or "Weekly tasks") | C11 |
| C11 | DIAM | Add another task? | Yes → C6 · No → C12 |
| C12 | RECT | Tap "Generate checklist"; validate routine | C13 |
| C13 | DIAM | Pet chosen, name filled and at least 1 task? | Yes → C15 · No → C14 |
| C14 | PARA | Show error (e.g. "Add at least one task") | C4 |
| C15 | RECT | **Personalise:** add pet's allergy/diet notes to Feeding tasks; add pet's schedules if switch is ON; skip duplicates (same category + time) | C16 |
| C16 | RECT | **Generate:** pick tasks due on start date (all daily + weekly whose weekday matches); sort by time; group into Morning / Afternoon / Evening | C17 |
| C17 | PARA | Show checklist preview: "6 tasks today · 2 weekly tasks this week" | C18 |
| C18 | DIAM | User taps "Save routine"? | Yes → C19 · No ("Back to edit") → C4 |
| C19 | RECT | Save CareRoutine + CareTasks; create today's task rows (status PENDING) | C20 |
| C20 | DIAM | Task reminders ON (Settings)? | Yes → C20a · No → C21 |
| C20a | RECT (predefined) | → FC1 Part B: schedule daily/weekly task reminders | C21 |
| C21 | PARA | Show snackbar "Checklist created for Bella" | V1 |

## Part B — View checklist, mark complete, progress

| ID | Shape | Label | Next |
|---|---|---|---|
| V1 | RECT | Open Care Checklist (S17): load today's tasks for the selected pet ("All pets" by default) | V2 |
| V2 | DIAM | Any tasks today? | Yes → V4 · No → V3 |
| V3 | PARA | Empty state "No tasks for today" + "Create routine" (→ C1) | V99 |
| V4 | RECT | **Calculate progress** = completed ÷ total × 100 | V5 |
| V5 | PARA | Show progress bar "3 of 5 done · 60%", filter chips (All / Pending / Completed), task rows | V6 |
| V6 | PARA | Input: user action | V7 |
| V7 | DIAM | Which action? | Filter → V8 · Tick checkbox → V10 · Tap task → V20 · Swipe / shake → V30 · Edit routine → E1 · Delete routine → X1 · Share → V40 · Back → V99 |
| V8 | RECT | Show only Pending or only Completed tasks (view pending / view completed) | V5 |
| V10 | DIAM | Task currently Completed? | Yes → V11 · No → V12 |
| V11 | RECT | Set back to PENDING (untick) | V13 |
| V12 | RECT | Set to COMPLETED; save time completed | V13 |
| V13 | RECT | Recalculate progress | V14 |
| V14 | DIAM | All tasks completed now? | Yes → V15 · No → V5 |
| V15 | PARA | Show celebration snackbar "All done for today!" with a paw icon | V5 |
| V20 | RECT (predefined) | Open Task Details (S19): view, edit task, mark complete, delete | V5 |
| V30 | RECT (predefined) | → FC8 Gesture Control (8A / 8B / 8C) | V5 |
| V40 | RECT (predefined) | → FC7 Task Delegation, type "Daily checklist" | V5 |
| V99 | OVAL | End | — |

## Part C — Edit and delete routine (Edit / Delete checklist)

| ID | Shape | Label | Next |
|---|---|---|---|
| E1 | PARA | Show S18 in edit mode with routine and tasks | E2 |
| E2 | PARA | Input: change name, add/edit/remove tasks (B03) | E3 |
| E3 | RECT | Tap "Save changes"; validate (same rules as C13) | E4 |
| E4 | DIAM | Valid? | Yes → E6 · No → E5 |
| E5 | PARA | Show errors | E2 |
| E6 | RECT | Update routine; regenerate **today's and future** checklist rows (keep completed statuses and past history) | E7 |
| E7 | PARA | Snackbar "Routine updated" | V1 |
| X1 | PARA | Show dialog D05 "Delete 'Bella's daily care'? Its tasks will be removed from future checklists. Past history is kept." | X2 |
| X2 | DIAM | User taps "Delete"? | Yes → X3 · No → V5 |
| X3 | RECT | Deactivate routine and its tasks; remove today's rows for them; cancel reminders | X4 |
| X4 | PARA | Snackbar "Routine deleted" | V1 |

## Part D — Quick Add Task (from Dashboard, B01) — short path

| ID | Shape | Label | Next |
|---|---|---|---|
| Q1 | OVAL | Start: Dashboard "Add task" | Q2 |
| Q2 | PARA | Show sheet B01: pet, task name, category, Daily/Weekly, time | Q3 |
| Q3 | DIAM | Valid? | Yes → Q5 · No → Q4 |
| Q4 | PARA | Field errors | Q2 |
| Q5 | DIAM | Pet already has a routine? | Yes → Q6 · No → Q7 |
| Q6 | RECT | Add task to the pet's first active routine | Q8 |
| Q7 | RECT | Create routine "{Pet}'s routine" automatically and add the task | Q8 |
| Q8 | RECT | If due today, add a PENDING row; recalculate progress | Q9 |
| Q9 | PARA | Snackbar "Task added · View" | Q10 |
| Q10 | OVAL | End: Dashboard refreshed | — |

## Layout plan

Use **four horizontal bands** (swimlanes laid horizontally, each labelled on the left): Part A (top, tallest), Part B, Part C, Part D. Within each band, flow **left to right** for Part A's task loop and top-to-bottom elsewhere. Or simpler: four vertical columns A | B | C | D, each top-to-bottom.

```
 A: C1→C2→C3a→C3→C4→C5→C6→C7→C8→C10→C11 (loop C11 Yes back to C6)
                                    ↓No
    C12→C13→C15→C16→C17→C18→C19→C20→C21 ──► (to Part B V1)
 B: V1→V2→V4→V5→V6→V7 (8-way) → V8 / V10–V15 / V20 / V30 / V40 / E1 / X1 / V99
 C: E1…E7   X1…X4
 D: Q1…Q10
```

## Drawing sequence

1. Create the four lanes (Draw.io *Swimlane* shapes, horizontal, titled "A Create & Generate", "B View & Complete", "C Edit & Delete routine", "D Quick Add Task").
2. Part A: draw the **task loop** (C6 → C7 → C8 → C10 → C11 → back to C6) as a visible loop. Mark it with a small note "repeat for each daily/weekly task".
3. Make C15 (Personalise) and C16 (Generate) slightly **bigger** or bold-bordered. They are the "generate personalised checklist" requirement.
4. Part B: V7 has many exits. Use a wide diamond, or replace it with a short vertical list of labelled arrows. V30 links to the gesture chart; label it "→ FC8".
5. Part C: E and X chains side by side.
6. Part D: compact chain on the right/bottom.
7. Add the rules Note and legend.
