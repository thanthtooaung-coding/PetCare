# Feature Inventory

Each feature from the brief has an ID, a priority, the screen(s) where it lives and the flowchart(s) that show its logic.

- **IDs** start with `F-` (e.g. F-A01) so they never clash with dialog IDs (D01…) or gesture states (G01…).
- **Basis:**
  - **CORE (stated)** = a named requirement area of the PetCare scenario.
  - **DERIVED** = not listed separately as a mandatory item, but added because a complete, usable app needs it.
  - **GESTURE** = part of the selected desirable feature (Gesture Controls).
  - **OPTIONAL** = section J enhancement.
- **Screens:** IDs from `03-Wireframes/screen-inventory.md` (S = screen, D = dialog, B = bottom sheet, G = gesture state).
- **Flows:** FC1 Main · FC2 Auth · FC3 Pet Management · FC4 Feeding (+ FC4-G Grooming variant) · FC5 Medical · FC6 Care Routine & Checklist · FC7 SMS Delegation · FC8 Gestures (8A, 8B, 8C).

---

## A. Authentication

> Forgot password (F-A07), Logout (F-A08) and User profile (F-A09) are **DERIVED**. They're kept in the design because they make the app complete and usable, but they aren't presented as separately listed mandatory requirements.

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-A01 | Splash screen | CORE (stated) | S01 | FC1, FC2 |
| F-A02 | Welcome screen | CORE (stated) | S02 | FC2 |
| F-A03 | User registration | CORE (stated) | S04 | FC2 |
| F-A04 | User login | CORE (stated) | S03 | FC2 |
| F-A05 | Input validation (all auth fields) | CORE (stated) | S03, S04, S05 | FC2 |
| F-A06 | Password visibility toggle | CORE (stated) | S03, S04, S05 | FC2 |
| F-A07 | Forgot password | DERIVED | S05 | FC2 |
| F-A08 | Logout | DERIVED | S23, D10 | FC2 (Part C), FC1 |
| F-A09 | User profile (view and edit) | DERIVED | S23 | FC1 |

## B. Home Dashboard

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-B01 | Welcome message ("Good morning, Alex") | CORE (stated) | S06 | FC1 |
| F-B02 | Pet summary (horizontal pet cards) | CORE (stated) | S06 | FC1 |
| F-B03 | Total number of pets | CORE (stated) | S06 | FC1 |
| F-B04 | Today's tasks count | CORE (stated) | S06 | FC1 |
| F-B05 | Completed tasks count | CORE (stated) | S06 | FC1 |
| F-B06 | Pending tasks count | CORE (stated) | S06 | FC1 |
| F-B07 | Upcoming reminders (next 3) | CORE (stated) | S06 | FC1 |
| F-B08 | Task completion progress (ring/bar) | CORE (stated) | S06 | FC1, FC6 |
| F-B09 | Quick Add Pet | CORE (stated) | S06 → S08 | FC3 |
| F-B10 | Quick Add Task | CORE (stated) | S06 → B01 | FC6 |
| F-B11 | Bottom navigation (Navigation Rail on tablet) | CORE (stated) | S06, S07, S17, S22, S23 | FC1 |

## C. Pet Management

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-C01 | Add pet | CORE (stated) | S08 | FC3 |
| F-C02 | View pet details | CORE (stated) | S10 | FC3 |
| F-C03 | Edit pet | CORE (stated) | S09 | FC3 |
| F-C04 | Delete pet (with confirmation, cascades to the pet's records) | CORE (stated) | S09/S10, D01 | FC3 |
| F-C05 | Upload pet photo (camera or gallery) | CORE (stated) | S08/S09, B02 | FC3 |
| F-C06–F-C16 | Fields: name, type, breed, birth date, age (calculated), gender, weight, dietary preferences, allergies, favourite toys, notes | CORE (stated) | S08/S09, S10 | FC3 |
| F-C17 | Manage multiple pets (list, search) | CORE (stated) | S07 | FC3 |

## D. Feeding Schedule

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-D01 | Add feeding schedule | CORE (stated) | S12 | FC4 |
| F-D02 | Edit feeding schedule | CORE (stated) | S12 | FC4 |
| F-D03 | Delete feeding schedule | CORE (stated) | S11/S12, D02 | FC4 |
| F-D04–F-D07 | Fields: food name, quantity, feeding time, frequency | CORE (stated) | S12 | FC4 |
| F-D08 | Feeding reminder | CORE (stated) | S12 (switch), S22 | FC4, FC1-B |
| F-D09 | Mark feed as completed | CORE (stated) | S11 (and S17 when schedules are included) | FC4 |

## E. Medical Records

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-E01 | Add medical record | CORE (stated) | S14 | FC5 |
| F-E02 | View medical history (timeline) | CORE (stated) | S13 | FC5 |
| F-E03 | Edit medical record | CORE (stated) | S14 | FC5 |
| F-E04 | Delete medical record | CORE (stated) | S13/S14, D03 | FC5 |
| F-E05 | Vaccination history (filter) | CORE (stated) | S13 ("Vaccinations" chip) | FC5 |
| F-E06–F-E08 | Medication name, dosage, schedule | CORE (stated) | S14 (Medication type) | FC5 |
| F-E09 | Veterinary visit date | CORE (stated) | S14 (Vet Visit type) | FC5 |
| F-E10 | Medical notes | CORE (stated) | S14 | FC5 |
| F-E11 | Medication reminder | CORE (stated) | S14 (switch), S22 | FC5, FC1-B |

## F. Grooming Management

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-F01 | Add grooming task | CORE (stated) | S16 | FC4-G |
| F-F02 | Edit grooming task | CORE (stated) | S16 | FC4-G |
| F-F03 | Delete grooming task | CORE (stated) | S15/S16, D04 | FC4-G |
| F-F04–F-F06 | Bathing schedule, hair brushing, nail trimming (types) | CORE (stated) | S15 (chips), S16 (type) | FC4-G |
| F-F07 | Grooming reminder | CORE (stated) | S16 (switch), S22 | FC4-G, FC1-B |
| F-F08 | Mark grooming as completed | CORE (stated) | S15 | FC4-G |

## G. Pet Care Routine & Checklist

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-G01 | Create care routine | CORE (stated) | S18 | FC6 |
| F-G02 | Select pet | CORE (stated) | S18 | FC6 |
| F-G03 | Add daily tasks | CORE (stated) | S18, B03 | FC6 |
| F-G04 | Add weekly tasks (pick weekdays) | CORE (stated) | S18, B03 | FC6 |
| F-G05 | Select task category | CORE (stated) | B03 | FC6 |
| F-G06 | Add required supplies (chips) | CORE (stated) | B03 | FC6 |
| F-G07 | Set date and time | CORE (stated) | S18 (start date), B03 (time) | FC6 |
| F-G08 | Add notes | CORE (stated) | B03, S18 | FC6 |
| F-G09 | Upload optional images | CORE (stated) | B03 | FC6 |
| F-G10 | Generate personalised checklist | CORE (stated) | S18 → preview → S17 | FC6 |
| F-G11 | View checklist | CORE (stated) | S17 | FC6 |
| F-G12 | Edit checklist (routine) | CORE (stated) | S18 (edit mode) | FC6 |
| F-G13 | Delete checklist (routine) | CORE (stated) | S18 / S17 overflow, D05 | FC6 |
| F-G14 | Mark tasks as completed (checkbox, or swipe right) | CORE (stated) | S17, S19 | FC6, FC8B |
| F-G15 | View pending tasks | CORE (stated) | S17 ("Pending" filter) | FC6 |
| F-G16 | View completed tasks | CORE (stated) | S17 ("Completed" filter) | FC6 |
| F-G17 | Calculate completion progress | CORE (stated) | S17 header, S06 | FC6 |

## H. Task Delegation (SMS)

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-H01 | Select pet | CORE (stated) | S20 | FC7 |
| F-H02 | Select checklist | CORE (stated) | S20 | FC7 |
| F-H03 | Select tasks to share | CORE (stated) | S20 | FC7 |
| F-H04 | Enter recipient phone number | CORE (stated) | S20 | FC7 |
| F-H05 | Select contact (system picker) | CORE (stated) | S20 | FC7 |
| F-H06 | Generate SMS message | CORE (stated) | S20 → S21 | FC7 |
| F-H07 | Preview SMS (editable) | CORE (stated) | S21 | FC7 |
| F-H08 | Send SMS (opens SMS app) | CORE (stated) | S21 | FC7 |
| F-H09 | Share feeding schedule | CORE (stated) | S20 (type) / from S11 | FC7 |
| F-H10 | Share medication reminder | CORE (stated) | S20 (type) / from S13 | FC7 |
| F-H11 | Share daily checklist | CORE (stated) | S20 (type) / from S17 | FC7 |
| F-H12 | Share care instructions | CORE (stated) | S20 (type) / from S10 | FC7 |

## I. Notifications & Reminders

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-I01 | Feeding reminder | CORE (stated) | S22, S24 | FC1-B |
| F-I02 | Medication reminder | CORE (stated) | S22, S24 | FC1-B |
| F-I03 | Grooming reminder | CORE (stated) | S22, S24 | FC1-B |
| F-I04 | Vaccination reminder (from nextDueDate) | CORE (stated) | S22, S24 | FC1-B, FC5 |
| F-I05 | Vet appointment reminder | CORE (stated) | S22, S24 | FC1-B, FC5 |
| F-I06 | Daily task reminder | CORE (stated) | S22, S24 | FC1-B |
| F-I07 | Weekly task reminder | CORE (stated) | S22, S24 | FC1-B |
| F-I08 | Notification permission (Android 13+) | DERIVED | D11 | FC1-B |

## Gesture Controls (selected desirable feature)

| ID | Feature | Basis | Screens | Flow |
|---|---|---|---|---|
| F-X01 | Swipe Left → Delete task (with confirmation) | GESTURE | S17, G05–G08, D06 | FC8A |
| F-X02 | Swipe Right → Complete task (blocks double completion) | GESTURE | S17, G02–G04, G09 | FC8B |
| F-X03 | Shake device → Reset today's checklist (with confirmation) | GESTURE | S17, G10–G12, D07 | FC8C |
| F-X04 | Gesture hint / coach mark (first use) | GESTURE | G01 | FC8 |
| F-X05 | Shake on/off setting | GESTURE | S24 | FC8C |

## J. Optional enhancements — [OPTIONAL], not part of the core design

| ID | Feature | Basis | Where it would go |
|---|---|---|---|
| F-J01 | Pet expense tracking (food, grooming, vet, medication) | OPTIONAL | Future screen "Expenses" opened from Pet Details overflow. Not in bottom nav. |
| F-J02 | Pet photo gallery | OPTIONAL | Future screen "Gallery" opened from the Pet Details header photo. |

> Draw F-J01 and F-J02 (screens O01, O02) only after all core screens are done. If you draw them, put a grey **"OPTIONAL"** label in the top corner of each frame.
