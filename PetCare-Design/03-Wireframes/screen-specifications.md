# Screen Specifications (Wireframe Drawing Instructions)

These specs are for drawing the wireframes yourself in Draw.io. Positions are in **dp on a 360 × 800 phone frame** (x, y = top-left corner; w × h = size). In Draw.io, 1 px = 1 dp. Component codes (C-xx) refer to `04-Design-System/components.md`. Screen, dialog and sheet IDs refer to `screen-inventory.md`.

---

## 0. How to work: low-fidelity first, then high-fidelity

### Step 1 — Low-fidelity (layout only)
- **Colours:** white frame, light grey `#E0E0E0` boxes, darker grey `#9E9E9E` for buttons, black text.
- **Images and illustrations:** a rectangle with a diagonal cross (×).
- **Icons:** a 24 × 24 square with the icon name in tiny text, or a simple symbol.
- **Text:** real text for titles, labels and buttons; grey bars for long body text.
- **Goal:** placement, hierarchy and navigation. Number every tappable element (①②③) and list its destination beside the frame.

### Step 2 — High-fidelity (apply the design system)
- Copy each low-fi frame to the hi-fi page and apply colour roles, the type scale, corner radii, real icons and sample pet data (Bella the Golden Retriever, Max the cat, Luna the rabbit).
- Keep the **same positions**, so the low-fi frames act as the blueprint.

### Annotations (both stages)
Put callout notes (Draw.io *Callout* or *Note* shapes) to the right of each frame. Use this format: **① Component — action → destination**. E.g. "③ Filled button 'Log in' — validates → S06".

### Long screens
If content is taller than 800, draw the frame **taller** (e.g. 360 × 1300). Mark y = 800 with a dashed red line labelled "fold — content below scrolls". Keep the bottom nav or bottom button pinned at the visible bottom (draw it at y = 696 or 704 with a note "fixed").

### Common rules (apply to every screen; not repeated below)
- Status bar 0–24, gesture bar 776–800.
- Side margins 16. Vertical gap between form fields 16. Section gap 24.
- **Loading:** skeleton rows for lists; spinner inside the button while saving (button disabled).
- **Error (screen-level):** C-38 with "Try again". **Field errors:** red border + message under the field.
- **Success:** snackbar C-34 (bottom, above nav/FAB).
- **Back:** the system back gesture and the app-bar ← both go to the parent screen. Forms with unsaved changes show D08 "Discard changes?".

---

## S01 — Splash

| Part | Spec |
|---|---|
| Purpose | Brand moment while the app checks the saved session (≤ 1.5 s) |
| App bar / nav | None (full-screen) |
| Background | Hi-fi: Primary `#00696B`. Low-fi: white |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | App logo (paw inside a heart/house) | 120, 300, 120 × 120 | Hi-fi: white logo |
| 2 | App name | centred, y 436, h 44 | "PetCare", Display Small, On Primary |
| 3 | Tagline | centred, y 488, h 24 | "Every pet, cared for", Body Large |
| 4 | Progress indicator | 164, 696, 32 × 32 | Circular, indeterminate |

| State | Behaviour |
|---|---|
| Loading | Default view above |
| Error | Replace 4 with "Couldn't start PetCare" + text button "Try again" |
| Success | Auto-navigate → S06 (session found) / S02 (first launch) / S03 (returning, logged out) |

---

## S02 — Welcome

| Part | Spec |
|---|---|
| App bar / nav | None |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Illustration | 40, 88, 280 × 240 | Owner with dog and cat (placeholder) |
| 2 | Title | 16, 352, 328 × 36 | "Every pet, cared for", Headline Medium, centred |
| 3 | Subtitle | 16, 396, 328 × 48 | "Track feeding, health and daily care for all your pets in one place." Body Large, On Surface Variant |
| 4 | Feature list (3 rows) | 32, 468, 296 × 144 | Icon 24 + text, rows 48: `pets` "Profiles for every pet" · `checklist` "Personalised care checklists" · `notifications` "Reminders & SMS sharing" |
| 5 | Filled button | 16, 632, 328 × 56 | "Create account" → S04 |
| 6 | Outlined button | 16, 704, 328 × 56 | "Log in" → S03 |

States: no data, so only the default state. Hi-fi background: Surface with a cream (`#F6EBD9`) blob behind the illustration.

---

## S03 — Login

| Part | Spec |
|---|---|
| App bar | C-01, ← back (to S02), no title |
| Nav | None |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Logo | 148, 96, 64 × 64 | Paw logo |
| 2 | Title | 16, 176, 328 × 36 | "Welcome back", Headline Medium |
| 3 | Subtitle | 16, 216, 328 × 24 | "Log in to care for your pets", Body Medium |
| 4 | Error banner (hidden by default) | 16, 248, 328 × 48 | C-39 error: "Email or password is incorrect". When shown, items 5–10 move down 64 |
| 5 | Email field (C-13) | 16, 256, 328 × 56 | Leading `mail`, label "Email", keyboard = email |
| 6 | Password field | 16, 328, 328 × 56 | Leading `lock`, trailing `visibility`/`visibility_off` (**password visibility toggle**), label "Password" |
| 7 | Remember me | 16, 400, 160 × 48 | Checkbox + "Remember me" |
| 8 | Text button | 216, 400, 128 × 48 | "Forgot password?" → S05 |
| 9 | Filled button | 16, 464, 328 × 56 | "Log in" |
| 10 | Footer text | 16, 544, 328 × 48 | "Don't have an account? **Sign up**" → S04 |

| State | Behaviour |
|---|---|
| Validation error | Empty email → "Enter your email". Bad format → "Enter a valid email address". Empty password → "Enter your password" |
| Wrong credentials | Banner 4 appears; password field cleared; focus on password |
| Locked (5 attempts) | Banner: "Too many attempts. Try again in 30 s" + countdown; button 9 disabled |
| Loading | Button 9 shows a spinner; fields disabled |
| Success | → S06 (back stack cleared) |

---

## S04 — Registration

| Part | Spec |
|---|---|
| App bar | C-01, ← back, title "Create account" |
| Layout | Scrolling form; button pinned at the bottom (y 704) |

| # | Component | y | Content / rule |
|---|---|---|---|
| 1 | Full name | 104 | Leading `person`. Required |
| 2 | Email | 176 | Leading `mail`. Required, valid, unique |
| 3 | Phone (optional) | 248 | Leading `call`. Helper "Optional — used to fill your name in SMS" |
| 4 | Password | 320 | Trailing visibility toggle. Helper "8+ characters with letters and numbers" |
| 5 | Strength bar | 380 | 4-tall bar in 3 segments: Weak (Error) / OK (Tertiary) / Strong (Success) + label |
| 6 | Confirm password | 400 | Trailing visibility toggle. "Passwords do not match" error |
| 7 | Security question (C-14) | 472 | Dropdown: "Name of your first pet?", "City you were born in?", "Favourite teacher's name?" Helper "Used to reset your password" |
| 8 | Security answer | 544 | Required |
| 9 | Terms checkbox | 616 | "I agree to the Terms & Privacy Policy" (link text) |
| 10 | Filled button (pinned) | 704 | "Create account" (16, 704, 328 × 56) |
| 11 | Footer (end of scroll) | below 9 | "Already have an account? **Log in**" → S03 |

| State | Behaviour |
|---|---|
| Field validation | On leaving a field, and for all fields on submit. Errors under fields; scroll to first error |
| Email exists | Error under Email + link "Log in instead" |
| Loading | Button spinner |
| Success | Snackbar "Welcome to PetCare, Alex!" → S06 (empty state) |

---

## S05 — Forgot Password (3 steps, one screen)

Draw **three small frames side by side**: S05-1, S05-2, S05-3.

| Part | Spec |
|---|---|
| App bar | ← back, title "Reset password" |
| Step indicator | y 96: "Step 1 of 3" (Label Medium) + 3 dots/segments (active = Primary) |

| Step | Components (from y 136) | Button (16, 704, 328 × 56) |
|---|---|---|
| 1 — Email | Body "Enter the email you registered with." · Email field | "Continue" |
| 2 — Security question | Card (Surface Container Low, radius 12) showing the question, e.g. "Name of your first pet?" · Answer field | "Verify" |
| 3 — New password | New password (toggle) + strength bar · Confirm password (toggle) | "Update password" |

| State | Behaviour |
|---|---|
| Step 1 error | "No account found with this email" |
| Step 2 error | "Answer doesn't match". After 3 tries: "Try again in 5 minutes" |
| Step 3 error | Password rules / mismatch messages |
| Success | → S03 with snackbar "Password updated. Please log in." |

---

## S06 — Home Dashboard (top-level: Home)

| Part | Spec |
|---|---|
| App bar | C-02 medium (y 24, h 112). Trailing: profile avatar 40 at (304, 36) → S23. Large title at y 88: "Good morning, Alex" (Headline Small; changes with time of day) |
| Nav | Bottom nav (y 696), **Home** active |
| FAB | None. Quick actions are in the content |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Date line | 16, 136, 328 × 24 | "Saturday, 19 December" Body Medium |
| 2 | Progress card (C-25) | 16, 168, 328 × 112 | Ring 72 "60%" · "3 of 5 tasks done today" · text button "View checklist" → S17 |
| 3 | Stats row (3 × C-24) | 16 / 128 / 240, 296, 104 × 88 | **Today 5** (`event`) · **Done 3** (`task_alt`) · **Pending 2** (`pending_actions`). Tap Done/Pending → S17 with that filter |
| 4 | Quick actions | 16, 400, 156 × 40 and 188, 400, 156 × 40 | Tonal buttons: `add` "Add pet" → S08 · `add_task` "Add task" → B01 |
| 5 | Section header | 16, 456, 328 × 48 | "My pets (3)" (= **total number of pets**) + "See all" → S07 |
| 6 | Pet carousel | 16, 504, scroll × 140 | Pet cards C-22 (120 × 140, gap 12): photo, name, "2 tasks left". Last card dashed "+ Add pet". Tap → S10 |
| 7 | Section header | 16, 660, 328 × 48 | "Today's tasks" + "View all" → S17 |
| 8 | Task rows (3) | 16, 708, 328 × 72 each | Checkbox + name + "07:00 · Bella". Tick toggles complete (no swipe here — gestures live on S17) |
| 9 | Section header | 16, 932, 328 × 48 | "Upcoming reminders" + "See all" → S22 |
| 10 | Reminder items (3 × C-29) | 16, 980, 328 × 72 each | e.g. `medication` "Apoquel – Bella · Today 21:00"; `vaccines` "Rabies booster – Max · 3 Jan" |

Frame height: draw 360 × 1240 with a fold line at 800.

| State | Behaviour |
|---|---|
| Empty (no pets) | Replace 2–10 with C-36: illustration, "Welcome to PetCare!", "Add your first pet to start building care routines", Filled "Add pet" → S08 |
| No tasks today | Progress card says "No tasks today" + "Create routine" → S18; stats show 0 |
| All done | Progress card turns Success Container: "All done for today!" |
| Loading | Skeleton: grey card shapes in positions 2, 3, 6, 8 |
| Error | C-38 "Couldn't load your dashboard" + "Try again" |
| Success feedback | Snackbars returning from other screens (e.g. "Bella added") |

### Tablet variant (1280 × 800)
- Navigation Rail (x 0–80) with Home active.
- Content x 104–1256. Top: greeting + date (y 40–104).
- **Left column** (x 104, w 560): progress card (h 160), stats row (3 cards 176 wide), pets carousel.
- **Right column** (x 688, w 568): "Today's tasks" (6 rows visible) above "Upcoming reminders".
- Quick actions become two tonal buttons in the greeting row, right-aligned.

---

## S07 — My Pets (top-level: Pets)

| Part | Spec |
|---|---|
| App bar | C-01, title "My Pets" (no back icon). Trailing `sort` icon → menu: Name A–Z, Age, Recently added |
| Nav | Bottom nav, **Pets** active |
| FAB | Extended FAB `add` "Add pet" at (200, 624, 144 × 56) → S08 |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Search bar (C-21) | 16, 96, 328 × 56 | "Search pets" |
| 2 | Filter chips | 16, 160, scroll × 32 | All · Dogs · Cats · Birds · Other |
| 3 | Pet list (C-23) | 0, 208, 360 × 72 each | Avatar 40 · "Bella" · "Dog · Golden Retriever · 3 yrs" · trailing badge "2 pending" (Tertiary Container) + `chevron_right`. Tap → S10 |

| State | Behaviour |
|---|---|
| Empty | C-36: paw illustration, "No pets yet", "Add your pets to manage their care", Filled "Add your first pet" → S08. FAB hidden |
| No search results | "No pets match 'xyz'" + text button "Clear search" |
| Loading | 4 skeleton rows |
| Success | Snackbar "Bella deleted" when returning after a delete |

### Tablet variant — list–detail
Navigation Rail · **list pane** (x 104, w 360): search + pet list, selected row highlighted Secondary Container · **detail pane** (x 488, w 768): S10 content for the selected pet. FAB "Add pet" at the bottom of the list pane.

---

## S08 — Add Pet

| Part | Spec |
|---|---|
| App bar | C-01, leading `close` (×) → D08 if changed, title "Add pet" |
| Nav | None. Pinned bottom bar (y 696–776, Surface, top divider) with Filled "Save pet" (16, 704, 328 × 56) |
| Layout | Tall scrolling frame: 360 × 1360 |

| # | Component | y | Content / rule |
|---|---|---|---|
| 1 | Photo picker (C-20) | 96 | Circle 96, centred, `add_a_photo`. Tap → B02 |
| 2 | Text button | 200 | "Add photo" (centred) |
| 3 | Section label | 248 | "Basic info" (Title Small) |
| 4 | Name * | 280 | Required |
| 5 | Pet type * (C-14) | 352 | Dog / Cat / Bird / Fish / Rabbit / Other. "Other" shows an extra text field |
| 6 | Breed | 424 | Optional |
| 7 | Gender * | 496 | Label + segmented button (40 tall): Male · Female · Unknown |
| 8 | Birth date (C-15) | 568 | Opens D09 date picker; future dates blocked |
| 9 | Checkbox | 632 | "Not sure of exact birth date". When ticked, field 8 becomes "Approximate age (years)" |
| 10 | Age display | 680 | Assist chip (read-only): `cake` "Age: 3 yrs 2 mos" (**auto-calculated**) |
| 11 | Weight | 728 | Number + suffix "kg" |
| 12 | Section label | 800 | "Care details" |
| 13 | Dietary preferences | 832 | Multi-line, 88 tall. Helper "e.g. grain-free, 2 meals a day" |
| 14 | Allergies | 936 | Multi-line 88, leading `warning`. Helper "Shown as a warning on feeding tasks" |
| 15 | Favourite toys | 1040 | 56 |
| 16 | Notes | 1112 | Multi-line 120. Counter "0/500" |

| State | Behaviour |
|---|---|
| Validation | Required fields marked * ; errors under fields; on Save, scroll to the first error |
| Duplicate name | "You already have a pet named Bella" |
| Photo permission denied | D12 |
| Loading | Save button spinner |
| Success | → S10 of the new pet + snackbar "Bella added" |

---

## S09 — Edit Pet

**Same layout as S08**, with these differences (annotate them on the frame):

| Difference | Spec |
|---|---|
| App bar | ← back, title "Edit Bella" |
| Fields | All filled with saved values |
| Photo | Shows pet photo + 32 edit badge (`edit`) → B02 (includes "Remove photo") |
| Button | "Save changes" (disabled until something changes) |
| Extra | At the end of the scroll: danger text button `delete` "Delete pet" (Error colour) → D01 |
| Back with changes | D08 "Discard changes?" [Keep editing] [Discard] |
| Success | → S10 + snackbar "Changes saved" |

---

## S10 — Pet Details

| Part | Spec |
|---|---|
| App bar | ← back, title "Bella". Actions: `edit` → S09 · `more_vert` → menu: "Share care instructions" → S20 · "Delete pet" → D01 · *[OPTIONAL] "Expenses" → O01, "Gallery" → O02* |
| Nav | None |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Header card | 16, 96, 328 × 152 | Radius 16, Secondary Container. Photo 96 (left) · "Bella" Headline Small · "Golden Retriever · Dog" · chips row: "3 yrs" · "Female" · "28 kg" |
| 2 | Today strip | 16, 264, 328 × 64 | "Today: 2 of 4 tasks done" + linear progress (C-32) + `chevron_right` → S17 (filtered to Bella) |
| 3 | Tile grid 2 × 2 | 16 / 184, 344 / 456, 160 × 104 | **Feeding** `restaurant` "Next: 18:00 · 200 g" → S11 · **Medical** `medical_services` "Rabies due 3 Jan" → S13 · **Grooming** `content_cut` "Nails in 2 days" → S15 · **Routines** `checklist` "2 routines · 6 tasks" → S17 |
| 4 | Section header | 16, 576, 328 × 48 | "About Bella" |
| 5 | Info rows (C-31) | 16, 624, 328 × 64 each | Dietary preferences · **Allergies** (value in Error colour with `warning` icon if not empty) · Favourite toys · Notes. Empty value: "Not added — Add" → S09 |

Frame height about 360 × 920.

| State | Behaviour |
|---|---|
| Loading | Skeleton header + tiles |
| Tile with no data | e.g. Feeding tile "No schedule yet — Add" (still tappable) |
| Error | C-38 |
| Delete | D01 → S07 + snackbar "Bella deleted" |

### Tablet: shown in the S07 detail pane. Tiles become a 4-across row; About section in two columns.

---

## S11 — Feeding Schedule

| Part | Spec |
|---|---|
| App bar | ← back, title "Feeding", subtitle "Bella". Action `share` → S20 (type = Feeding schedule) |
| FAB | `add` at (288, 704, 56 × 56) → S12 (add mode) |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Allergy banner (only if allergies set) | 16, 96, 328 × 48 | C-39 Tertiary Container: `warning` "Allergies: chicken" |
| 2 | Section header | 16, 160, 328 × 48 | "Today" + "2 of 3 fed" |
| 3 | Today feeds (rows 72) | 16, 208, 328 × 72 each | Left: time "08:00" (Title Medium, 56 wide) · "Dry kibble — salmon" / "200 g" · trailing checkbox (**mark as completed**). Done row: "Fed at 08:02", strikethrough, tick |
| 4 | Section header | 16, 448, 328 × 48 | "All schedules" |
| 5 | Schedule cards (C-27) | 16, 496, 328 × 96 each | "Dry kibble — salmon" · "200 g · 08:00, 18:00 · Daily" · `notifications_active` (reminder on) / `notifications_off` · `more_vert` → Edit (S12) / Delete (D02) |

| State | Behaviour |
|---|---|
| Empty | C-36: bowl illustration, "No feeding schedule yet", Filled "Add feeding" → S12 |
| Untick | Tapping a ticked feed unticks it (back to pending) with snackbar "Marked as not fed · Undo". A feed is never completed twice: if it was already marked from the checklist or a reminder, it simply shows as ticked |
| Success | "Bella fed at 08:02 · Undo"; "Feeding schedule saved"; "Schedule deleted" |
| Loading / error | Skeleton / C-38 |

---

## S12 — Add/Edit Feeding

| Part | Spec |
|---|---|
| App bar | `close`, title "Add feeding" / "Edit feeding". Edit mode: `delete` icon → D02 |
| Bottom | Filled "Save" pinned (16, 704, 328 × 56) |

| # | Component | y | Content / rule |
|---|---|---|---|
| 1 | Pet chip | 96 | Avatar + "For Bella" (read-only; dropdown if opened without a pet) |
| 2 | Food name * | 144 | e.g. "Dry kibble — salmon". If it matches an allergy: inline warning under field in Tertiary: `warning` "Bella is allergic to chicken" |
| 3 | Quantity * + Unit * | 216 | Number field (16, w 200) + dropdown (232, w 112): g, kg, cup, can, ml, pieces |
| 4 | Label "Feeding times *" | 288 | Title Small |
| 5 | Time chips | 320 | Input chips "08:00 ×", "18:00 ×" + assist chip `add` "Add time" → D09 time picker |
| 6 | Frequency * | 376 | Segmented: Daily · Specific days |
| 7 | Weekday chips | 432 | M T W T F S S (filter chips, 40 × 32), only for "Specific days" |
| 8 | Reminder row (C-16) | 488 | "Remind me at feeding times" + switch (on) |
| 9 | Notes | 560 | Multi-line 88 |

States: validation errors ("Add at least one feeding time", "Enter an amount greater than 0", "Pick at least one day"). Allergy dialog on save (FC4 F16). Success → S11 + snackbar.

---

## S13 — Medical Records

| Part | Spec |
|---|---|
| App bar | ← back, title "Medical records", subtitle "Bella". `more_vert` → "Share medication reminder" → S20 |
| FAB | `add` (288, 704) → S14 add |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Filter chips | 16, 96, scroll × 32 | All · Vaccinations (**vaccination history**) · Medications · Vet visits |
| 2 | Upcoming card | 16, 144, 328 × 112 | Tertiary Container, radius 16. Title "Upcoming" · `event` "Vet visit – Annual check-up · Tue 23 Dec, 10:30" · `vaccines` "Rabies booster due · 3 Jan" |
| 3 | Month header | 16, 272, 328 × 32 | "December 2026" (Label Large) |
| 4 | Timeline items (C-28) | 16, 304, 328 × 88 each | Dot + line · "12 Dec" · "Apoquel 16 mg" · chip "Medication" · "1 tablet daily · until 31 Dec". Tap → S14 (view) |

| State | Behaviour |
|---|---|
| Empty (all) | C-36: "No medical records yet" + "Add record" |
| Empty (filter) | "No vaccinations recorded" + "Add vaccination" (S14 with type pre-selected) |
| Success | "Record saved" / "Record deleted" |

---

## S14 — Add / Edit / View Medical Record

Draw **three frames**: S14-A (Add, Vaccination), S14-B (Add, Medication), S14-C (View mode). A fourth frame for Vet visit is optional.

| Part | Spec |
|---|---|
| App bar | Add/Edit: `close` + "Add record" / "Edit record". View: ← + record title; actions `edit`, `delete` → D03 |
| Bottom | Add/Edit: Filled "Save record" pinned (y 704) |

**Shared top (Add/Edit):**

| # | Component | y | Content |
|---|---|---|---|
| 1 | Record type * | 96 | Filter chips (single select): `vaccines` Vaccination · `medication` Medication · `stethoscope` Vet visit · `description` Other |
| 2 | Title * | 144 | Label changes: "Vaccine name" / "Medication name" / "Reason for visit" / "Title" |

**Type-specific fields (from y 216):**

| Vaccination | Medication | Vet visit |
|---|---|---|
| Date given * (date) | Dosage * (e.g. "1 tablet", "5 ml") | Visit date * (date) |
| Next due date (date, must be after date given) | Times per day * (segmented 1 · 2 · 3 · 4) | Visit time * (time) |
| Batch number (optional) | Dose times * (time chips, count = times per day) | Clinic / vet name |
| Vet / clinic name | Start date * · End date (optional) | — |

**Shared bottom:** Notes (multi-line 120) · Reminder row with a dynamic explanation: Vaccination "Remind me 3 days before and on the due date" · Medication "Remind me at each dose time" · Vet visit "Remind me 1 day and 2 hours before".

**View mode (S14-C):** type chip · info rows (C-31) for every filled field · reminder status row ("Reminder on · next: Today 21:00") · notes.

States: validation ("Next due date must be after date given", "Enter the dosage"). Success → S13 + snackbar. Delete → D03 → S13 + "Record deleted".

---

## S15 — Grooming

| Part | Spec |
|---|---|
| App bar | ← back, title "Grooming", subtitle "Bella" |
| FAB | `add` (288, 704) → S16 |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Filter chips | 16, 96, scroll × 32 | All · Bathing · Hair brushing · Nail trimming · Other |
| 2 | Section header | 16, 144, 328 × 48 | "Due soon" |
| 3 | Grooming cards (C-27) | 16, 192, 328 × 112 each | Icon 40 (`shower` bath / `brush` brushing / `content_cut` nails) · "Nail trimming" · "Every 2 weeks · Last: 7 Dec" · status chip **"Due today"** (Tertiary) / **"Overdue"** (Error + `warning`) / "In 2 days" · tonal button "Mark done" · `more_vert` → Edit / Delete (D04) |
| 4 | Section header | below | "Later" — same cards without the Mark done button |

States: Empty "No grooming tasks yet" + "Add grooming task". Already done today → "Mark done" replaced with `check` "Done today". Success "Nail trimming done. Next: 4 Jan".

---

## S16 — Add/Edit Grooming Task

| Part | Spec |
|---|---|
| App bar | `close`, "Add grooming task" / "Edit grooming task"; edit: `delete` → D04 |
| Bottom | Filled "Save" (y 704) |

| # | Component | y | Content / rule |
|---|---|---|---|
| 1 | Type * | 96 | Large choice chips with icons (2 × 2 grid, each 160 × 56): Bathing · Hair brushing · Nail trimming · Other |
| 2 | Title | 232 | Auto-filled from type (editable) |
| 3 | Repeat every * | 304 | Number field (w 120) + dropdown days/weeks (w 200). "Every 2 weeks" |
| 4 | Start / next date * | 376 | Date field |
| 5 | Time | 448 | Time field (default 10:00) |
| 6 | Reminder row | 520 | "Remind me on the day" + switch |
| 7 | Notes | 592 | Multi-line 88 |
| 8 | Edit mode only | 696 | Info line "Last done: 7 Dec" |

---

## S17 — Care Checklist (top-level: Care) — GESTURE SCREEN

| Part | Spec |
|---|---|
| App bar | C-01, title "Care" (no back). Actions: `share` → S20 (Daily checklist) · `more_vert` → menu: "Reset today" → D07 (**tap alternative to shake**), "Edit routine" → S18, "Delete routine" → D05, "Gesture tips" → G01 |
| Nav | Bottom nav, **Care** active |
| FAB | Extended FAB `add` "New routine" at (184, 624, 160 × 56) → S18 |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Pet selector chips | 16, 92, scroll × 40 | "All pets" · (avatar 24) Bella · Max · Luna |
| 2 | Segmented button (C-05) | 16, 140, 328 × 40 | **Today** · This week |
| 3 | Progress header | 16, 192, 328 × 64 | "Sat, 19 Dec" (Title Medium) + right-aligned "3 of 5 done · 60%" + linear progress bar (C-32) at y 244 |
| 4 | Filter chips | 16, 264, 328 × 32 | All (5) · **Pending (2)** · **Completed (3)** (= view pending / view completed) |
| 5 | Group header | 16, 304, 328 × 32 | "Morning" (Label Large, On Surface Variant) |
| 6 | Task rows (C-26, **swipeable**) | 0, 336, 360 × 72 each | ☐ "Morning walk" · "07:00 · Exercise · Bella" · `directions_walk` · `more_vert` (→ View, Delete). Completed: ☑, strikethrough, Success tint |
| 7 | Group headers | below | "Afternoon", "Evening" with their rows |
| 8 | Gesture hint card (C-41, first visit) | 16, 304, 328 × 96 (pushes list down) | `swipe` icon · "Swipe right to complete · Swipe left to delete · Shake to reset today" · text button "Got it" |

**Gesture zones (annotate on the frame with arrows):**
- ← Swipe left on a row → delete (D06), states G05–G08
- → Swipe right on a row → complete, states G02–G04, G09
- Phone outline with motion lines beside the frame: "Shake → reset today (D07)", states G10–G12

**This week view:** list grouped by day (Mon … Sun) headers, each with "2/4" and its tasks. Weekly tasks show a `event_repeat` icon. Read-only status ticks, **no swipe, no shake** (gestures only in Today view).

| State | Behaviour |
|---|---|
| Empty (no routines) | C-36: checklist illustration, "No care routine yet", "Create a routine to get a personalised daily checklist", Filled "Create routine" → S18 |
| Empty (no tasks today) | "Nothing due today" + "View this week" |
| Filter empty | Pending filter with none: "All tasks done!" (Success) |
| All done | Progress bar full, header text "All done for today!" in Success colour |
| Loading | Skeleton rows |
| Error | C-38 |
| Success | Snackbars from gestures (see G-states), "Checklist created for Bella", "Routine deleted" |

### Tablet variant — list–detail
Navigation Rail · **left pane** (x 104, w 440): items 1–7 · **right pane** (x 568, w 688): S19 Task Details of the selected row. Swipe and shake work the same in the left pane. The FAB sits at the bottom of the left pane.

---

## S18 — Create/Edit Routine (+ Preview)

Draw **two frames**: S18 (form) and S18-P (preview after "Generate checklist").

| Part | Spec |
|---|---|
| App bar | `close` → D08 if changed; title "New routine" / "Edit routine"; edit: `more_vert` → "Delete routine" → D05 |
| Bottom | Filled `auto_awesome` "Generate checklist" (16, 704, 328 × 56) |

| # | Component | y | Content |
|---|---|---|---|
| 1 | Pet * (C-14 with avatar) | 96 | "Bella" (pre-selected when opened from a pet) |
| 2 | Routine name * | 168 | "Bella's daily care" |
| 3 | Start date * | 240 | Default today |
| 4 | Switch row (72 tall) | 312 | "Include Bella's schedules" / supporting text "Adds feeding, medication & grooming automatically" |
| 5 | Section header | 400 | "Daily tasks (3)" + text button `add` "Add" → B03 (frequency = Daily) |
| 6 | Task mini-rows | 448 | 56 tall each: category icon · "Morning walk" · "07:00" · `edit` → B03 · `close` remove |
| 7 | Section header | below | "Weekly tasks (1)" + "Add" → B03 (Weekly) |
| 8 | Task mini-rows | below | "Bath time · Sat 10:00" |
| 9 | Routine notes | below | Multi-line 88 |

**S18-P Preview:**

| # | Component | y | Content |
|---|---|---|---|
| 1 | App bar | 24 | ← "Preview checklist" |
| 2 | Personalisation banner | 96 | Primary Container, `auto_awesome`: "Personalised for Bella: allergy note added to 2 feeding tasks · 3 schedules included" |
| 3 | Summary | 176 | "Today: 6 tasks · This week: 2 weekly tasks" |
| 4 | Grouped list | 216 | Morning / Afternoon / Evening headers; rows show time, name, category icon, supplies chips, and an orange `warning` "No chicken" on feeding rows |
| 5 | Bottom buttons | 704 | Outlined "Back to edit" (16, w 156) · Filled "Save routine" (188, w 156) |

States: validation ("Add at least one task", "Enter a routine name"); no pets → message + "Add pet" → S08; success → S17 + snackbar "Checklist created for Bella".

### B03 — Add/Edit Care Task (bottom sheet, full height on phone)

| # | Component | Content |
|---|---|---|
| 1 | Drag handle + title | "Add task" / "Edit task" |
| 2 | Task name * | — |
| 3 | Category * (dropdown with icons) | Feeding `restaurant` · Medication `medication` · Grooming `content_cut` · Exercise `directions_walk` · Hygiene `clean_hands` · Health check `monitor_heart` · Play `sports_baseball` · Training `school` · Other `more_horiz` |
| 4 | Frequency * | Segmented Daily · Weekly; weekday chips when Weekly |
| 5 | Time * | Time field → D09 |
| 6 | Required supplies | Input chips + "Add supply" field (Enter adds chip) |
| 7 | Notes | Multi-line |
| 8 | Image (optional) | Outlined `add_photo_alternate` "Add image" → B02; after: 64 thumbnail + remove `close` |
| 9 | Actions | Text "Cancel" · Filled "Add task" / "Save" |

### B01 — Quick Add Task (from S06)
Handle · "Quick add task" · Pet * · Task name * · Category * · Daily/Weekly (+ days) · Time * · helper "Added to Bella's routine" · Cancel / Add. Success: snackbar "Task added · View" → S17.

---

## S19 — Task Details

| Part | Spec |
|---|---|
| App bar | ← back, title "Task details". Actions `edit` → B03 · `more_vert` → "Share this task" → S20, "Delete task" → D06 |
| Bottom | Pending: Filled `check` "Mark as completed" · Completed: Outlined `undo` "Mark as pending" (16, 704, 328 × 56) |

| # | Component | y | Content |
|---|---|---|---|
| 1 | Status chip | 96 | "Pending" (neutral) / `check_circle` "Completed at 08:02" (Success Container) |
| 2 | Task name | 136 | "Morning walk" Headline Small |
| 3 | Info rows (C-31) | 184 | Pet (avatar + Bella) · Routine "Bella's daily care" · Category (icon + Exercise) · Schedule "Daily at 07:00" / "Weekly · Mon, Thu at 17:00" |
| 4 | Supplies | 448 | Chips: Leash · Poop bags · Water bottle |
| 5 | Personalised note (feeding only) | — | Tertiary banner `warning` "Bella is allergic to chicken" |
| 6 | Notes | 512 | Body Medium |
| 7 | Reference image | 576 | 328 × 160, radius 12, tap to enlarge |
| 8 | Last 7 days | below | 7 small circles labelled M–S: filled Primary = done, outline = missed. Shows **completion tracked separately for each day** |

States: deleted → back to S17 + "Task deleted"; complete → "'Breakfast' completed".

---

## S20 — Task Delegation

| Part | Spec |
|---|---|
| App bar | ← back, title "Share tasks" |
| Bottom | Filled `sms` "Generate message" (16, 704, 328 × 56) |

| # | Component | y | Content / rule |
|---|---|---|---|
| 1 | Label "What do you want to share?" | 96 | Title Small |
| 2 | Share type chips (single select, 2 rows) | 128 | `checklist` Daily checklist · `restaurant` Feeding schedule · `medication` Medication reminder · `description` Care instructions |
| 3 | Pet * | 216 | Dropdown with avatar |
| 4 | Checklist * (Daily checklist only) | 288 | Dropdown of the pet's routines + date chip "Today ▾" (Today / Tomorrow / pick date) |
| 5 | Section header | 360 | "Select items (3 of 4)" + "Select all" checkbox |
| 6 | Item checkboxes | 408 | 56 rows: ☑ "07:00 Morning walk" · ☑ "08:00 Breakfast – 200 g kibble" … (for Care instructions: ☑ Diet · ☑ Allergies · ☑ Favourite toys · ☐ Notes · ☑ Vet contact) |
| 7 | Section header | below | "Send to" |
| 8 | Recipient name (optional) | below | "e.g. Sam (pet sitter)" |
| 9 | Phone number * | below | Leading `call`, trailing icon button `contacts` → system contact picker. Error "Enter a valid phone number (7–15 digits)" |

| State | Behaviour |
|---|---|
| No tasks for the day | Item area: "No tasks to share for this day" + "Create routine" |
| Nothing ticked | Error text under header: "Select at least one item to share" |
| Contact picker cancelled | Stay on screen, nothing changes |
| Success | → S21 |

---

## S21 — SMS Preview

| Part | Spec |
|---|---|
| App bar | ← back (to S20, selections kept), title "Preview message" |
| Bottom | Text button `content_copy` "Copy" (16, w 120) · Filled `send` "Send via SMS" (152, w 192), y 704 |

| # | Component | y | Content |
|---|---|---|---|
| 1 | Recipient card | 96 | Radius 12, Surface Container Low: initials avatar "S" · "Sam" · "+94 77 123 4567" · text button "Change" → S20 |
| 2 | Message field | 176 | Outlined multi-line, 328 × 360, **editable**, pre-filled generated message |
| 3 | Counter | 544 | "312 characters · 2 SMS" (Body Small, right-aligned) |
| 4 | Info text | 576 | `info` "Your SMS app will open with this message. Standard SMS rates may apply." |

| State | Behaviour |
|---|---|
| Empty message | "Send" disabled + error "Message can't be empty" |
| No SMS app | Dialog "No SMS app found" [Cancel] [Copy message] → snackbar "Message copied" |
| Success | Returns from SMS app → back to origin screen + snackbar "Message ready in your SMS app" |

---

## S22 — Notifications (top-level: Alerts)

| Part | Spec |
|---|---|
| App bar | C-01, title "Alerts". Actions: `done_all` "Mark all as read" · `settings` → S24 |
| Nav | Bottom nav, **Alerts** active (badge with unread count) |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Permission banner (only if off) | 16, 96, 328 × 64 | C-39 Error Container: `notifications_off` "Reminders are off" · text button "Turn on" → D11 / system settings |
| 2 | Filter chips | 16, 96 (or 176), scroll × 32 | All · Unread · Feeding · Medication · Grooming · Health (vaccination + vet) · Tasks (daily + weekly) |
| 3 | Section "Today" | 16, 144 | Reminder items (C-29): `restaurant` "Dinner time for Bella · 18:00" (unread dot) · `medication` "Apoquel – Bella · 21:00" |
| 4 | Section "Upcoming" | below | `stethoscope` "Vet visit – Max · Tue 23 Dec 10:30" · `vaccines` "Rabies booster – Bella · 3 Jan" · `content_cut` "Nail trimming – Luna · Sat" · `event_repeat` "Weekly: Bath time – Bella · Sat 10:00" |
| 5 | Section "Earlier" | below | Read items in On Surface Variant |

Interaction: tap an item → its screen (feeding → S11, medication/vaccination/vet → S13/S14, grooming → S15, daily/weekly task → S17) and mark it read. No swipe gestures here (they belong to S17 only).
States: Empty: bell illustration "No reminders yet", "Switch on reminders when you add feeding, medication or grooming". Loading skeleton.

---

## S23 — Profile (top-level: Profile)

| Part | Spec |
|---|---|
| App bar | C-01, title "Profile". Action `edit` → edit mode |
| Nav | Bottom nav, **Profile** active |

| # | Component | x, y, w × h | Content |
|---|---|---|---|
| 1 | Avatar | 132, 104, 96 × 96 | Photo or initials; edit badge → B02 |
| 2 | Name / email | centred, 216 | "Alex Perera" Headline Small · "alex@email.com" Body Medium |
| 3 | Stats row | 16, 288, 328 × 64 | "3 pets" · "2 routines" · "12 tasks" (3 columns, dividers) |
| 4 | List: Personal info | 0, 368, 360 × 72 | `person` "Personal info" / "Name, phone" → expands to edit mode |
| 5 | List: Settings | 0, 440, 360 × 56 | `settings` "Settings" → S24 |
| 6 | List: Gesture guide | 0, 496, 360 × 56 | `swipe` "Gesture guide" → G01 card as a sheet |
| 7 | List: About | 0, 552, 360 × 56 | `info` "About PetCare" (version) |
| 8 | Log out | 0, 624, 360 × 56 | `logout` "Log out" in Error colour → D10 |

**Edit mode:** items 2/4 become fields: Full name, Phone (email read-only with helper "Email can't be changed"). App bar becomes `close` + "Edit profile" + text button "Save". Success: snackbar "Profile updated".

---

## S24 — Settings

| Part | Spec |
|---|---|
| App bar | ← back, title "Settings" |

| Section | Rows (56–72 tall, C-16 switches unless noted) |
|---|---|
| **Reminders** | Allow reminders (master) · Feeding · Medication · Grooming · Vaccination · Vet appointments · Daily tasks · Weekly tasks · Vaccination reminder lead time (dropdown: 1 / 3 / 7 days, default 3) · Snooze length (5 / 10 / 15 min, default 10) |
| **Gestures** | Shake to reset today's checklist (default ON) · Shake sensitivity (segmented Low · **Medium** · High; Medium ≈ 2.7 g) · Vibrate on gestures · text button "Show gesture tips again" |
| **Display** | Theme (System · Light · Dark) · Weight unit (kg · lb) |
| **About** | Version 1.0 · Privacy (data stored on this phone) |

Interaction: switching "Allow reminders" on when the Android permission is missing → D11. Turning a type off greys out that type's reminders. Changes save instantly (no Save button) with a snackbar only for errors.

---

## Dialog specs (D01–D12) — draw on the design-system page or next to the screen that opens them

All use C-33 (312 wide, radius 28). Destructive button in Error colour.

| ID | Icon | Title | Body | Buttons |
|---|---|---|---|---|
| D01 | `delete` | Delete Bella? | "This also deletes Bella's feeding schedules, medical records, grooming tasks, routines and reminders. This can't be undone." | Cancel · **Delete** |
| D02 | `delete` | Delete schedule? | "'Dry kibble — salmon' and its reminders will be removed." | Cancel · **Delete** |
| D03 | `delete` | Delete record? | "'Rabies vaccination (12 Dec)' will be removed. This can't be undone." | Cancel · **Delete** |
| D04 | `delete` | Delete grooming task? | "'Nail trimming' and its reminders will be removed." | Cancel · **Delete** |
| D05 | `delete` | Delete routine? | "'Bella's daily care' will be removed from future checklists. Past history is kept." | Cancel · **Delete** |
| D06 | `delete` | Delete task? | "'Evening walk' will be removed from Bella's routine. Past history is kept." | Cancel · **Delete** |
| D07 | `restart_alt` | Reset today's checklist? | "3 completed tasks will be marked as pending. Your tasks and history won't be deleted." | Cancel · **Reset** |
| D08 | — | Discard changes? | "Your changes won't be saved." | Keep editing · **Discard** |
| D09 | — | M3 Date picker / Time picker | (standard) | Cancel · OK |
| D10 | `logout` | Log out of PetCare? | "Your pets and records stay saved on this phone." | Cancel · **Log out** |
| D11 | `notifications` | Allow reminders? | "PetCare needs permission to remind you about feeding, medicine and care tasks." | Not now · **Allow** |
| D12 | `photo_camera` | Camera access is off | "Allow camera access in Settings to take a pet photo, or choose one from your gallery." | Cancel · **Open settings** |

---

## Recommended drawing order

1. S06, S17 (most important; contain the bottom nav and gestures) →
2. S01–S05 (auth) →
3. S07–S10 (pets) →
4. S11–S16 (feeding, medical, grooming) →
5. S18, B03, S19 →
6. S20, S21 →
7. S22–S24 →
8. Dialogs →
9. Gesture states (G01–G12) →
10. Tablet variants (S06, S07+S10, S17+S19).

Arrange frames on the canvas **in hierarchy order** (rows by section, as in `screen-hierarchy.md`). Label each frame above it: "S17 Care Checklist". Optionally connect frames with thin arrows to form a clickable-style storyboard.
