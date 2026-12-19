# FC1 — Main Application Flow

**Purpose:** show how the whole app fits together, from opening the app to reaching every main module. Detailed logic is delegated to the other flowcharts (shown as "→ FCx" boxes).

**Draw.io page:** `02 FC Main` · **Size:** about 1200 × 1400 for Part A. Part B (reminders) can go to the right of Part A or on its own page.

---

## Part A — Launch & navigation

| ID | Shape | Label | Next |
|---|---|---|---|
| M1 | OVAL | Start: user opens PetCare | M2 |
| M2 | RECT | Show Splash screen (S01); load settings & saved session | M3 |
| M3 | DIAM | Valid login session saved? | Yes → M7 · No → M4 |
| M4 | DIAM | First time opening the app? | Yes → M5 · No → M6 |
| M5 | PARA | Show Welcome screen (S02) | M6b |
| M6 | PARA | Show Login screen (S03) | M6b |
| M6b | RECT (predefined) | → FC2 Authentication (register / login / forgot password) | M7 (when login succeeds) |
| M7 | RECT | Load user's pets and today's checklist; create today's PENDING task rows if missing | M8 |
| M8 | RECT | Calculate counts: total pets, today's tasks, completed, pending, progress %; load next 3 reminders | M9 |
| M9 | PARA | Show Home Dashboard (S06) | M10 |
| M10 | PARA | Input: user taps a bottom-nav item or quick action | M11 |
| M11 | DIAM | Which destination? | Pets → M12 · Care → M13 · Alerts → M14 · Profile → M15 · Quick Add Pet → M16 · Quick Add Task → M17 · Back/Home button → M20 |
| M12 | RECT (predefined) | Open My Pets (S07) → FC3 (Pet Details gives access to FC4, FC4-G, FC5) | M18 |
| M13 | RECT (predefined) | Open Care Checklist (S17) → FC6 · gestures FC8 · share FC7 | M18 |
| M14 | RECT | Open Notifications (S22): view, mark as read, tap to open related item | M18 |
| M15 | RECT | Open Profile (S23): edit profile, open Settings (S24), or log out | M15a |
| M15a | DIAM | User chose Log out? | Yes → M15b · No → M18 |
| M15b | RECT (predefined) | → FC2 Part C Logout | M21 |
| M16 | RECT (predefined) | Open Add Pet (S08) → FC3 | M18 |
| M17 | RECT | Open Quick Add Task sheet (B01) → FC6 short form | M18 |
| M18 | DIAM | User returns to Home? | Yes → M8 (refresh counts) · No → M10 |
| M20 | RECT | App goes to background (session kept) | M22 |
| M21 | OVAL | End: Login screen shown | — |
| M22 | OVAL | End | — |

### Layout plan (Part A)

```
Column:      LEFT (x≈80)          CENTRE (x≈400)               RIGHT (x≈720 … 1100)
Row 1                              M1 Start
Row 2                              M2 Splash
Row 3                              M3 Session?  ── No ──►  M4 First launch?
Row 4                                                     Yes▼        No▼
Row 5                                                   M5 Welcome  M6 Login
Row 6                                                     └──► M6b FC2 ◄──┘
Row 7                              M7 Load data ◄── (from M3 Yes & M6b)
Row 8                              M8 Calculate
Row 9                              M9 Dashboard
Row 10      ┌── loop (M18 No) ──►  M10 Input
Row 11      │                      M11 Destination? (wide diamond, 7 exits)
Row 12      │      M12  M13  M14  M15  M16  M17   (one row of boxes under M11)    M20 → M22
Row 13      │                     M15a → M15b → M21
Row 14      └────────────────────  M18 Back home?  ── Yes ─► back up to M8 (left edge)
```

### Drawing sequence (Part A)

1. Draw M1 → M9 down the centre column (terminator, then process/decision/data shapes).
2. Place M4, M5, M6 and M6b to the right of M3. Connect M3 "No" right to M4; M3 "Yes" straight down to M7.
3. Join M5 and M6 into M6b, then route M6b back left into M7 (orthogonal connector).
4. Under M9, add M10 and a **wide diamond** M11 (about 200 × 110) so 7 labelled exits fit.
5. Place M12–M17 in one horizontal row under M11 (gap 24). Draw M20 off to the right. Use *Arrange → Distribute → Horizontally*.
6. Draw each exit from M11 down to its box and label it (Pets, Care, Alerts, Profile, Quick Add Pet, Quick Add Task, Back).
7. Collect M12, M13, M14, M16, M17 and the "No" of M15a into **M18**.
8. Route M18 "No" up the **left edge** to M10, and M18 "Yes" up the left edge to M8. Use two separate lines, or on-page reference circles **A** and **B**.
9. Use the *Predefined process* shape (side bars) for M6b, M12, M13, M15b and M16, to show they open another flowchart.
10. Add a title and the legend.

---

## Part B — Reminder & notification delivery (section I)

This sub-flow applies to **all seven reminder types**: Feeding, Medication, Grooming, Vaccination, Vet appointment, Daily task, Weekly task.

| ID | Shape | Label | Next |
|---|---|---|---|
| R1 | OVAL | Start: user saves an item with "Reminder" switched ON | R2 |
| R2 | DIAM | Notification permission granted? (only asked on Android 13+) | Yes → R5 · No → R3 |
| R3 | PARA | Show explanation dialog D11 "Allow reminders?" | R3a |
| R3a | DIAM | User taps "Allow"? | Yes → R3b · No ("Not now") → R4 |
| R3b | RECT | Ask Android for notification permission | R3c |
| R3c | DIAM | Permission granted? | Yes → R5 · No → R4 |
| R4 | PARA | Save item; show banner on Notifications screen: "Reminders are off — Turn on" | R17 |
| R5 | RECT | Work out the next reminder time (see rules table) | R6 |
| R6 | RECT | Schedule the reminder and store a Notification record | R7 |
| R7 | RECT | Wait until reminder time (re-schedule after phone restart) | R8 |
| R8 | DIAM | This reminder type enabled in Settings (S24)? | Yes → R9 · No → R16 |
| R9 | PARA | Show phone notification: title, pet name, time; actions "Mark done" / "Snooze 10 min" | R10 |
| R10 | DIAM | What did the user do? | Tap → R11 · Mark done → R12 · Snooze → R13 · Dismiss/ignore → R16 |
| R11 | RECT | Open the related screen (S11 / S13 / S15 / S17) | R16 |
| R12 | RECT | Set today's task row to COMPLETED; update progress | R16 |
| R13 | RECT | Re-schedule this reminder 10 minutes later | R7 |
| R16 | RECT | Mark notification as read (if opened); schedule the next occurrence (repeating items) | R17 |
| R17 | OVAL | End | — |

### Reminder time rules (put these in a note box next to R5)

| Reminder type | When it fires |
|---|---|
| Feeding | At each feeding time, on the scheduled days |
| Medication | At each dose time between start and end date |
| Grooming | At the set time on the next due date |
| Vaccination | 09:00 three days before the due date, and 09:00 on the due date |
| Vet appointment | One day before at 09:00, and 2 hours before the visit |
| Daily task | At the task time every day |
| Weekly task | At the task time on the chosen weekdays |

### Drawing sequence (Part B)

1. Put R1 → R2 → R5 → R6 → R7 → R8 → R9 → R10 down a centre column.
2. Put the permission branch (R3, R3a, R3b, R3c, R4) in a column to the **right** of R2. Colour R4 as an error output.
3. Under R10, place R11, R12, R13 in a row; R13 loops up the right edge back to R7.
4. Join R11, R12, R8 "No", and R10 "Dismiss" into R16, then R16 → R17.
5. Attach the rules table as a *Note* shape (folded-corner) beside R5, linked with a dashed line.
