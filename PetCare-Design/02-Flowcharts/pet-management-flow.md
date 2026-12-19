# FC3 — Pet Management Flow

**Screens:** S07 My Pets · S08 Add Pet · S09 Edit Pet · S10 Pet Details · B02 Photo source sheet · D01 Delete pet dialog · D08 Discard changes dialog
**Draw.io page:** `04 FC Pets`

## Field rules (Note box)

| Field | Required? | Rule |
|---|---|---|
| Photo | No | Camera or gallery. If none, show a default paw avatar. |
| Name | **Yes** | 1–30 characters; must be unique among this user's pets ("You already have a pet named Bella") |
| Type | **Yes** | Dropdown: Dog, Cat, Bird, Fish, Rabbit, Other (if Other → free text) |
| Breed | No | Text, max 40 |
| Birth date | One of the two | Date picker; cannot be in the future |
| Age | | **Calculated from birth date** (shown read-only, e.g. "3 yrs 2 mos"). If the birth date is unknown, the user ticks "Not sure of birth date" and enters an approximate age in years (0–40). |
| Gender | **Yes** | Male / Female / Unknown (segmented buttons) |
| Weight | No | Number > 0 and ≤ 200, unit kg (lb optional in Settings) |
| Dietary preferences | No | Text, max 200 |
| Allergies | No | Text, max 200 (also shown as a warning on feeding tasks) |
| Favourite toys | No | Text, max 200 |
| Notes | No | Text, max 500 |

---

## Step table

| ID | Shape | Label | Next |
|---|---|---|---|
| P1 | OVAL | Start: user opens My Pets (S07) | P2 |
| P2 | RECT | Load the user's pets | P3 |
| P3 | DIAM | Any pets saved? | Yes → P5 · No → P4 |
| P4 | PARA | Show empty state "No pets yet" + "Add your first pet" button | P6 |
| P5 | PARA | Show pet list (search bar, pet rows, FAB "Add pet") | P6 |
| P6 | PARA | Input: user action | P7 |
| P7 | DIAM | Which action? | Add → A1 · Tap a pet → V1 · Back → P99 |
| **Add pet** | | | |
| A1 | PARA | Show Add Pet form (S08), empty | A2 |
| A2 | DIAM | User taps photo circle? | Yes → PH1 · No → A3 |
| A3 | PARA | Input: pet details (see field rules) | A4 |
| A4 | RECT | Tap "Save pet"; validate fields | A5 |
| A5 | DIAM | All required fields valid? | Yes → A7 · No → A6 |
| A6 | PARA | Show error under each invalid field; scroll to first error | A3 |
| A7 | RECT | Calculate age from birth date; save Pet (and photo) to storage | A8 |
| A8 | DIAM | Saved successfully? | Yes → A10 · No → A9 |
| A9 | PARA | Show snackbar "Couldn't save pet. Try again." | A3 |
| A10 | PARA | Show snackbar "Bella added" | V2 |
| **Photo upload (shared by Add and Edit)** | | | |
| PH1 | PARA | Show bottom sheet B02: Take photo / Choose from gallery / Remove photo / Cancel | PH2 |
| PH2 | DIAM | Option chosen? | Camera or Gallery → PH3 · Remove → PH6 · Cancel → A3 |
| PH3 | DIAM | Permission needed and granted? (camera only; the gallery picker needs none) | Yes → PH4 · No → PH5 |
| PH4 | RECT | Open camera/gallery; crop to square; show preview in the photo circle | A3 |
| PH5 | PARA | Show dialog D12 "Camera access is off — open Settings to allow" | A3 |
| PH6 | RECT | Clear photo; show default paw avatar | A3 |
| **View pet** | | | |
| V1 | RECT | Load pet + summary (next feed, next medical due, next grooming, routine count) | V2 |
| V2 | PARA | Show Pet Details (S10) | V3 |
| V3 | DIAM | Which action? | Edit → E1 · Delete → PD1 · Feeding → V4 · Medical → V5 · Grooming → V6 · Routines → V7 · Share care instructions → V8 · Back → P2 |
| V4 | RECT (predefined) | → FC4 Feeding Schedule (S11) | V2 |
| V5 | RECT (predefined) | → FC5 Medical Records (S13) | V2 |
| V6 | RECT (predefined) | → FC4-G Grooming (S15) | V2 |
| V7 | RECT (predefined) | → FC6 Care Routine (S17 filtered to this pet) | V2 |
| V8 | RECT (predefined) | → FC7 Task Delegation, type "Care instructions" | V2 |
| **Edit pet** | | | |
| E1 | PARA | Show Edit Pet (S09) with saved values filled in | E2 |
| E2 | PARA | Input: change fields (photo → PH1) | E3 |
| E3 | DIAM | User taps Back without saving and something changed? | Yes → E4 · No → E6 |
| E4 | PARA | Show dialog D08 "Discard changes?" | E5 |
| E5 | DIAM | Discard? | Yes → V2 · No (Keep editing) → E2 |
| E6 | RECT | Tap "Save changes"; validate | E7 |
| E7 | DIAM | Valid? | Yes → E9 · No → E8 |
| E8 | PARA | Show errors under fields | E2 |
| E9 | RECT | Update Pet; recalculate age | E10 |
| E10 | PARA | Show snackbar "Changes saved" | V2 |
| **Delete pet** | | | |
| PD1 | PARA | Show dialog D01: "Delete Bella? This also deletes Bella's feeding schedules, medical records, grooming tasks, routines and reminders. This can't be undone." | PD2 |
| PD2 | DIAM | User taps "Delete"? | Yes → PD3 · No (Cancel) → V2 |
| PD3 | RECT | Delete pet and all linked records; cancel its reminders | PD4 |
| PD4 | PARA | Show snackbar "Bella deleted" | P2 |
| P99 | OVAL | End: return to previous screen | — |

## Layout plan

```
            P1 → P2 → P3 ─No─► P4
                       │Yes      │
                       P5 ───────┘
                       P6
                       P7 (3 exits)
      ┌── Add ─────────┼──── Tap pet ──────────────┐            Back → P99
 COLUMN 1: ADD      COLUMN 2: PHOTO        COLUMN 3: VIEW (V1, V2, V3)
 A1                  PH1                    V3 → V4 V5 V6 V7 V8 (row of predefined boxes)
 A2 ── Yes ───────►  PH2 ─► PH3 ─► PH4         │
 A3 ◄───────────────  PH5, PH6                 ├── Edit ──► COLUMN 4: EDIT (E1…E10)
 A4 … A10 ─────────────────────────────►  V2   └── Delete ► COLUMN 5: DELETE (PD1…PD4) → back to P2
```

## Drawing sequence

1. Draw P1–P7 across the top centre.
2. Make **five columns** under P7: Add (x≈80), Photo (x≈360), View (x≈640), Edit (x≈920), Delete (x≈1200). You can outline each with a light **container** titled with the operation name. This makes CRUD easy to see for marking.
3. Draw the Add happy path A1→A10 downwards. Put A6 and A9 to the right as error outputs looping back to A3.
4. Draw the Photo column once. Label the arrows into PH1 "from Add/Edit" and the arrows out "back to form", so the same sub-flow serves Add and Edit.
5. Draw V1–V3 with the five predefined boxes (V4–V8) in a row under V3, each with a return arrow to V2. To reduce clutter, draw one shared return line along the bottom.
6. Draw Edit and Delete columns. Delete has the confirmation diamond PD2 clearly visible (destructive action).
7. Add the field rules Note and legend.
