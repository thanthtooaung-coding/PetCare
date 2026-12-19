# Requirements Mapping (Phase 4)

This maps every requirement area to where it appears: **screen** (S/D/B/G), **UI element** and **flowchart step**. Feature IDs come from `01-Project-Overview/feature-inventory.md`. Use the last column as a checklist while drawing: tick ☐ → ☑ when the element is visible in your Draw.io file.

## A. Authentication

| Requirement | Screen | UI element | Flow step | Drawn? |
|---|---|---|---|---|
| Splash screen | S01 | Logo, name, progress | FC1 M2, FC2 A0 | ☐ |
| Welcome screen | S02 | Illustration, 2 buttons | FC2 A0a | ☐ |
| Registration | S04 | 8 fields + Create account | FC2 R1–R13 | ☐ |
| Login | S03 | Email, password, Log in | FC2 L1–L11 | ☐ |
| Input validation | S03, S04, S05 | Field error states, rules note | FC2 R4/R5, L4/L5, F2/F5/F8 | ☐ |
| Password visibility | S03, S04, S05 | Eye icon toggle | FC2 R2a, L2 | ☐ |
| Forgot password *(derived)* | S05 (3 steps) | Email → question → new password | FC2 F1–F11 | ☐ |
| Logout *(derived)* | S23, D10 | "Log out" row + dialog | FC2 O1–O7, FC1 M15a | ☐ |
| User profile *(derived)* | S23 | Avatar, info, edit mode | FC1 M15 | ☐ |

## B. Home Dashboard (S06)

| Requirement | UI element (S06 #) | Flow step | Drawn? |
|---|---|---|---|
| Welcome message | App bar title "Good morning, Alex" | FC1 M9 | ☐ |
| Pet summary | #6 pet carousel | FC1 M8 | ☐ |
| Total number of pets | #5 "My pets (3)" | FC1 M8 | ☐ |
| Today's tasks | #3 stat "Today 5" + #8 rows | FC1 M8 | ☐ |
| Completed tasks | #3 stat "Done 3" | FC1 M8 | ☐ |
| Pending tasks | #3 stat "Pending 2" | FC1 M8 | ☐ |
| Upcoming reminders | #10 reminder list | FC1 M8 | ☐ |
| Task completion progress | #2 progress ring | FC1 M8, FC6 V4 | ☐ |
| Quick add pet | #4 "Add pet" | FC1 M16 | ☐ |
| Quick add task | #4 "Add task" → B01 | FC1 M17, FC6 Q1–Q10 | ☐ |
| Bottom navigation | C-03 (rail on tablet) | FC1 M10/M11 | ☐ |

## C. Pet Management

| Requirement | Screen / element | Flow step | Drawn? |
|---|---|---|---|
| Add pet | S08 form | FC3 A1–A10 | ☐ |
| View pet details | S10 | FC3 V1–V3 | ☐ |
| Edit pet | S09 | FC3 E1–E10 | ☐ |
| Delete pet | S09 "Delete pet", S10 ⋮, D01 | FC3 PD1–PD4 | ☐ |
| Upload pet photo | C-20 + B02 | FC3 PH1–PH6 | ☐ |
| Name, type, breed, birth date, age, gender, weight | S08 #4–#11 | FC3 field rules | ☐ |
| Dietary prefs, allergies, favourite toys, notes | S08 #13–#16, S10 #5 | FC3 field rules | ☐ |
| Multiple pets | S07 list, S17 pet chips | FC3 P2–P5 | ☐ |

## D. Feeding Schedule

| Requirement | Screen / element | Flow step | Drawn? |
|---|---|---|---|
| Add / Edit | S12 (two modes) | FC4 F10/F20 → F19b | ☐ |
| Delete | S11 card ⋮, S12 delete icon, D02 | FC4 F30–F33 | ☐ |
| Food name, quantity, time, frequency | S12 #2–#7 | FC4 F11 | ☐ |
| Feeding reminder | S12 #8 switch | FC4 F19a → FC1-B | ☐ |
| Mark as completed | S11 #3 checkbox | FC4 F40–F44 | ☐ |

## E. Medical Records

| Requirement | Screen / element | Flow step | Drawn? |
|---|---|---|---|
| Add / Edit | S14-A, S14-B | FC5 MR10–MR19b, MR22 | ☐ |
| View medical history | S13 timeline, S14-C | FC5 MR5, MR20 | ☐ |
| Delete | S14-C delete, D03 | FC5 MR30–MR33 | ☐ |
| Vaccination history | S13 "Vaccinations" chip | FC5 MR8 | ☐ |
| Medication name, dosage, schedule | S14-B | FC5 MR13b | ☐ |
| Vet visit date | S14 Vet visit fields | FC5 MR13c | ☐ |
| Medical notes | S14 notes | FC5 MR14 | ☐ |
| Medication reminder | S14 reminder switch | FC5 MR19a → FC1-B | ☐ |

## F. Grooming Management

| Requirement | Screen / element | Flow step | Drawn? |
|---|---|---|---|
| Add / Edit | S16 | FC4-G GR11–GR19 | ☐ |
| Delete | S15 ⋮, S16 delete, D04 | FC4-G GR30–GR33 | ☐ |
| Bathing, brushing, nail trimming | S15 chips, S16 #1 type | FC4-G GR11 | ☐ |
| Grooming reminder | S16 #6 | FC4-G GR18 → FC1-B | ☐ |
| Mark as completed | S15 "Mark done" | FC4-G GR40–GR44 | ☐ |

## G. Care Routine & Checklist

| Requirement | Screen / element | Flow step | Drawn? |
|---|---|---|---|
| Create care routine | S18 | FC6 C1–C21 | ☐ |
| Select pet | S18 #1 | FC6 C3 | ☐ |
| Add daily / weekly tasks | S18 #5–#8, B03 #4 | FC6 C6–C11 | ☐ |
| Select task category | B03 #3 | FC6 C7 | ☐ |
| Add required supplies | B03 #6 | FC6 C7 | ☐ |
| Set date and time | S18 #3, B03 #5 | FC6 C4, C7 | ☐ |
| Add notes | B03 #7, S18 #9 | FC6 C4, C7 | ☐ |
| Upload optional images | B03 #8 | FC6 C7 | ☐ |
| Generate personalised checklist | S18 button → S18-P | FC6 C15–C17 | ☐ |
| View checklist | S17 | FC6 V1–V5 | ☐ |
| Edit checklist | S18 edit mode | FC6 E1–E7 | ☐ |
| Delete checklist | S17 ⋮ / S18 ⋮, D05 | FC6 X1–X4 | ☐ |
| Mark tasks completed | S17 checkbox, S19 button, swipe right | FC6 V10–V15, FC8 8B | ☐ |
| View pending / completed | S17 #4 filter chips | FC6 V8 | ☐ |
| Calculate completion progress | S17 #3, S06 #2 | FC6 V4, V13 | ☐ |

## H. Task Delegation (SMS)

| Requirement | Screen / element | Flow step | Drawn? |
|---|---|---|---|
| Select pet | S20 #3 | FC7 SM4 | ☐ |
| Select checklist | S20 #4 | FC7 SM6 | ☐ |
| Select tasks to share | S20 #5–#6 | FC7 SM8 | ☐ |
| Enter recipient phone number | S20 #9 | FC7 SM10 | ☐ |
| Select contact | S20 #9 contacts icon | FC7 SM11–SM12a | ☐ |
| Generate SMS message | S20 button | FC7 SM18 | ☐ |
| Preview SMS | S21 | FC7 SM19–SM21 | ☐ |
| Send SMS | S21 "Send via SMS" | FC7 SM23–SM27 | ☐ |
| Share feeding schedule | S20 #2 type; S11 share icon | FC7 SM3 | ☐ |
| Share medication reminder | S20 #2 type; S13 ⋮ | FC7 SM3 | ☐ |
| Share daily checklist | S20 #2 type; S17 share icon | FC7 SM3 | ☐ |
| Share care instructions | S20 #2 type; S10 ⋮ | FC7 SM3 | ☐ |

## I. Notifications & Reminders

| Reminder | Set where | Listed where | Settings switch | Flow | Drawn? |
|---|---|---|---|---|---|
| Feeding | S12 | S22 | S24 | FC1-B | ☐ |
| Medication | S14-B | S22 | S24 | FC1-B | ☐ |
| Grooming | S16 | S22 | S24 | FC1-B | ☐ |
| Vaccination | S14-A (next due date) | S22 | S24 | FC1-B | ☐ |
| Vet appointment | S14 Vet visit | S22 | S24 | FC1-B | ☐ |
| Daily task | B03 (daily) | S22 | S24 | FC1-B | ☐ |
| Weekly task | B03 (weekly) | S22 | S24 | FC1-B | ☐ |

## Gesture Controls (selected desirable feature)

| Requirement step (from brief) | 8A Swipe Left — Delete | 8B Swipe Right — Complete | 8C Shake — Reset |
|---|---|---|---|
| 1. User opens checklist / shakes | GS0 (S17) | GS0 (S17) | C1 |
| 2. Swipe / shake performed | A1, G05 | B1, G02 | C1, G10 (motion lines) |
| 3. App detects gesture | A2–A3 (50% threshold), G06 | B2–B3, G03 | C2–C4 (2.7 g, guards) |
| 4. Identify action | A5 DELETE | B5 COMPLETE | C5 RESET |
| 5. Confirmation / status update | A6–A7, D06, G07 | B8 status COMPLETED | C8–C9, D07, G10 |
| 6. Delete / progress / reset | A9 delete | B9 progress update, G04 | C11 reset to PENDING |
| 7. Refresh / update progress | A12 | — | C12 progress 0%, G11 |
| 8. Success feedback | A13 snackbar, G08 | B10 snackbar + Undo, G04 | C13 snackbar, G11 |
| Cancel path | A8 task preserved | — | C10 status preserved |
| Special rule | Past history kept (DEC-5) | Block double completion: B6–B7, G09 | Task definitions & history untouched (DEC-7) |
| Visual feedback | Red bg + `delete` | Teal bg + `check_circle` | Dialog with `restart_alt` |
| Accidental-activation guard | Threshold + confirm | Threshold + Undo | Threshold + cooldown + screen-only + confirm + setting |
| Tap alternative | Row ⋮ → Delete | Checkbox | App bar ⋮ → Reset today |
| Drawn? | ☐ | ☐ | ☐ |

## Optional (J) — not required

| Feature | Status |
|---|---|
| Expense tracking | Listed as O01 [OPTIONAL], entry point S10 ⋮. No flowchart. |
| Photo gallery | Listed as O02 [OPTIONAL], entry point S10 header. No flowchart. |
