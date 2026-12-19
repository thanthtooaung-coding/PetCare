# Screen Inventory (master list of IDs)

Every other document uses these IDs. The brief's list of 22 wireframes is mapped in the last column.

## 1. Screens

| ID | Screen | Nav level | Bottom nav visible? | Combines | Brief wireframe # |
|---|---|---|---|---|---|
| S01 | Splash | Entry | No | — | 1 |
| S02 | Welcome | Entry | No | — | 2 |
| S03 | Login | Auth | No | Password visibility | 3 |
| S04 | Registration | Auth | No | Validation, password visibility, security question | 4 |
| S05 | Forgot Password | Auth | No | 3 steps in one screen (email → question → new password) | *added (derived — supports account recovery, F-A07)* |
| S06 | Home Dashboard | **Top-level: Home** | Yes | Welcome, pet summary, counts, progress, reminders, quick add | 5 |
| S07 | My Pets | **Top-level: Pets** | Yes | List + search | 6 |
| S08 | Add Pet | Child of S07 | No | Photo upload | 7 |
| S09 | Edit Pet | Child of S10 | No | Same layout as S08, filled in, + Delete | 8 |
| S10 | Pet Details | Child of S07 | No | Hub to feeding, medical, grooming, routines, share | 9 |
| S11 | Feeding Schedule | Child of S10 | No | Today's feeds + all schedules, mark done | 10 |
| S12 | Add/Edit Feeding | Child of S11 | No | One form, two modes | 11 |
| S13 | Medical Records | Child of S10 | No | History timeline + vaccination/medication/visit filters | 12 |
| S14 | Add/Edit Medical Record | Child of S13 | No | One form, fields change by type; also read mode | 13 |
| S15 | Grooming | Child of S10 | No | Grooming list, mark done | 14 |
| S16 | Add/Edit Grooming Task | Child of S15 | No | One form, two modes | *added (separate form for grooming add/edit, F-F01/F-F02)* |
| S17 | Care Checklist | **Top-level: Care** | Yes | Today/Week view, filters, progress, **gestures** | 15 |
| S18 | Create/Edit Routine | Child of S17 | No | Routine + task list + generate preview | 16 |
| S19 | Task Details | Child of S17 | No | View/edit one task, complete, delete, share | 17 |
| S20 | Task Delegation | Child (from S17, S10, S11, S13, S19) | No | Share type, pet, checklist, tasks, recipient | 18 |
| S21 | SMS Preview | Child of S20 | No | Editable message, send | 19 |
| S22 | Notifications | **Top-level: Alerts** | Yes | Reminder list, read/unread, permission banner | 20 |
| S23 | Profile | **Top-level: Profile** | Yes | User profile view/edit, Settings link, Logout | *added (derived — supports user profile and logout, F-A08/F-A09)* |
| S24 | Settings | Child of S23 | No | Reminder types, gestures, units, theme | 21 |
| G01–G12 | Gesture Interaction States | States of S17 | Yes | See `gesture-interaction-states.md` | 22 |

**Total: 24 screens + 12 gesture states.** Wireframes 7 and 8 (Add/Edit Pet) share one layout. Draw both frames because the brief lists both, and annotate what differs.

## 2. Dialogs (D) and bottom sheets (B)

| ID | Type | Title / purpose | Opened from |
|---|---|---|---|
| D01 | Dialog (destructive) | "Delete {pet}?" (cascades) | S09, S10 |
| D02 | Dialog (destructive) | "Delete '{food}' schedule?" | S11, S12 |
| D03 | Dialog (destructive) | "Delete '{record}' record?" | S13, S14 |
| D04 | Dialog (destructive) | "Delete '{grooming task}'?" | S15, S16 |
| D05 | Dialog (destructive) | "Delete '{routine}'?" | S17 overflow, S18 |
| D06 | Dialog (destructive) | "Delete task?" (body names the task) — **swipe left** or row ⋮ → Delete | S17, S19 |
| D07 | Dialog (destructive) | "Reset today's checklist?" — **shake** or app bar ⋮ → Reset today | S17 |
| D08 | Dialog | "Discard changes?" | All forms (S08, S09, S12, S14, S16, S18) |
| D09 | M3 picker | Date picker / Time picker | All date and time fields |
| D10 | Dialog | "Log out of PetCare?" | S23 |
| D11 | Dialog | "Allow reminders?" (notification permission explanation) | First time a reminder is switched on; S22 banner |
| D12 | Dialog | "Camera access is off" (open Settings) | Photo upload |
| B01 | Bottom sheet | Quick Add Task | S06 |
| B02 | Bottom sheet | Photo source: Take photo / Choose from gallery / Remove / Cancel | S08, S09, B03, S23 |
| B03 | Bottom sheet (full-height on phone) | Add/Edit Care Task | S18, S19 |

## 3. Bottom navigation (fixed)

| Position | Icon (Material Symbol) | Label | Screen |
|---|---|---|---|
| 1 | `home` | Home | S06 |
| 2 | `pets` | Pets | S07 |
| 3 | `checklist` | Care | S17 |
| 4 | `notifications` (+ badge) | Alerts | S22 |
| 5 | `person` | Profile | S23 |

On tablets (≥ 600dp) the same five items appear in a **Navigation Rail** on the left.

## 4. Optional screens — [OPTIONAL], draw last if at all

| ID | Screen | Opened from |
|---|---|---|
| O01 | Pet Expenses (food, grooming, vet, medication; monthly total) | S10 overflow ⋮ → "Expenses" |
| O02 | Pet Photo Gallery (grid) | S10 header photo → "View gallery" |
