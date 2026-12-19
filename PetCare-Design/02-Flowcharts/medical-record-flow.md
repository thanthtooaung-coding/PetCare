# FC5 — Medical Records Flow

**Screens:** S13 Medical Records · S14 Add/Edit Medical Record · D03 Delete record dialog · D08 Discard dialog · D09 Date/Time pickers
**Draw.io page:** `06 FC Medical`

## Record types and their fields (Note box)

The form (S14) changes depending on the **record type**. Shared fields: type, title, date, vet/clinic name (optional), notes, reminder switch.

| Type | Title means | Extra fields | Reminder generated |
|---|---|---|---|
| **Vaccination** | Vaccine name (e.g. "Rabies") | Date given (required), **next due date** (optional, must be after date given), batch no. (optional) | Vaccination reminder (3 days before + on due date) |
| **Medication** | Medication name (required) | **Dosage** (required, e.g. "1 tablet / 5 ml"), **schedule**: times per day (1–4), times, start date, end date (optional, ≥ start) | Medication reminder at each dose time |
| **Vet Visit** | Reason for visit | **Visit date & time** (required). If in the future → it is an upcoming appointment | Vet appointment reminder (1 day before + 2 h before) |
| **Other** | Any title | Date | None by default |

---

## Step table

| ID | Shape | Label | Next |
|---|---|---|---|
| MR1 | OVAL | Start: user opens Medical Records (S13) for a pet | MR2 |
| MR2 | RECT | Load the pet's records, newest first; mark upcoming items (future vet visits, vaccinations due soon) | MR3 |
| MR3 | DIAM | Any records? | Yes → MR5 · No → MR4 |
| MR4 | PARA | Empty state "No medical records yet" + "Add record" | MR6 |
| MR5 | PARA | Show "Upcoming" card + history timeline + filter chips (All / Vaccinations / Medications / Vet visits) | MR6 |
| MR6 | PARA | Input: user action | MR7 |
| MR7 | DIAM | Which action? | Filter → MR8 · Add → MR10 · Tap record → MR20 · Share medication → MR50 · Back → MR99 |
| MR8 | RECT | Filter the timeline by type (e.g. Vaccinations = vaccination history) | MR5 |
| **Add / Edit** | | | |
| MR10 | PARA | Show Add Medical Record (S14) | MR11 |
| MR11 | PARA | Input: select record type | MR12 |
| MR12 | DIAM | Which type? | Vaccination → MR13a · Medication → MR13b · Vet Visit → MR13c · Other → MR13d |
| MR13a | PARA | Show & input vaccine fields (name, date given, next due date) | MR14 |
| MR13b | PARA | Show & input medication fields (name, dosage, times per day, times, start, end) | MR14 |
| MR13c | PARA | Show & input vet visit fields (reason, date & time, clinic) | MR14 |
| MR13d | PARA | Show & input title, date | MR14 |
| MR14 | PARA | Input: notes, reminder switch | MR15 |
| MR15 | RECT | Tap "Save"; validate fields for this type | MR16 |
| MR16 | DIAM | Valid? | Yes → MR18 · No → MR17 |
| MR17 | PARA | Show error under invalid fields (e.g. "Next due date must be after date given") | MR14 |
| MR18 | RECT | Save MedicalRecord | MR19 |
| MR19 | DIAM | Reminder ON and a future date/time exists? | Yes → MR19a · No → MR19b |
| MR19a | RECT (predefined) | → FC1 Part B: schedule vaccination / medication / vet reminder | MR19b |
| MR19b | PARA | Show snackbar "Record saved" | MR2 |
| **View / Edit / Delete** | | | |
| MR20 | PARA | Show record details (S14 in read mode: all fields + Edit and Delete actions) | MR21 |
| MR21 | DIAM | Which action? | Edit → MR22 · Delete → MR30 · Back → MR5 |
| MR22 | PARA | Switch S14 to edit mode with saved values | MR14 (type can be changed → MR12) |
| MR30 | PARA | Show dialog D03 "Delete 'Rabies vaccination' record? This can't be undone." | MR31 |
| MR31 | DIAM | User taps "Delete"? | Yes → MR32 · No → MR20 |
| MR32 | RECT | Delete record; cancel its reminders | MR33 |
| MR33 | PARA | Show snackbar "Record deleted" | MR2 |
| **Share** | | | |
| MR50 | RECT (predefined) | → FC7 Task Delegation, type "Medication reminder" (active medications only) | MR5 |
| MR99 | OVAL | End: back to Pet Details (S10) | — |

## Layout plan

```
                 MR1 → MR2 → MR3 ─No─► MR4
                              │Yes       │
                             MR5 ◄───────┘ ◄── MR8 (filter loop, left)
                             MR6
                             MR7
     ┌───── Add ───────────────┼──── Tap record ───────┐       Share → MR50     Back → MR99
   MR10                                              MR20
   MR11                                              MR21 ─ Edit ► MR22 (→ MR14)
   MR12 (4-way diamond)                                   └ Delete ► MR30 → MR31 → MR32 → MR33
 MR13a MR13b MR13c MR13d   (row of 4 parallelograms)
   └────┴─────┴─────┘
        MR14 → MR15 → MR16 ─No─► MR17
                       │Yes
                      MR18 → MR19 → (MR19a) → MR19b → back to MR2
```

## Drawing sequence

1. Draw MR1–MR7 down the centre; place MR8 on the left with a loop back into MR5.
2. Below MR7, Add path on the left and View/Edit/Delete path on the right.
3. Draw the **4-way decision MR12** as a diamond with four labelled exits. The four type-specific input parallelograms MR13a–d sit in one row and merge into MR14. This is the key idea of the chart: one form whose fields depend on the record type.
4. Continue the Add path down: MR14 → MR19b. Loop MR19b back up to MR2 along the far left edge (or reference circle **A**).
5. Draw the delete confirmation (MR30/MR31) in light red.
6. Add the record-types Note box and legend.
