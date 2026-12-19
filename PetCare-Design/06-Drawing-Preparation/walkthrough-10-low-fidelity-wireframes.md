# Walkthrough — Page `10 - Low-Fidelity Wireframes` (S01–S24)

A click-by-click guide. You draw every frame and component. **Source of truth:** `03-Wireframes/screen-specifications.md`; this file turns it into exact numbers. Where the spec gives only a y value, standard sizes are used: fields 16 / 328 × 56, section headers 48, labels 24, rows as listed.
**Page size: 3200 × 7400** (taller than first planned, so each frame gets room for its numbered notes). **Estimated time:** 8–10 hours. Do one row per session.

Low fidelity = **layout only**: grey boxes, real text labels, no colours. Hi-fi comes on page 11, by copying this page.

---

## Step 1 — Page and templates (15 min)

1. **+** → rename the tab `10 - Low-Fidelity Wireframes` · Grid 8 · **Custom 3200 × 7400**.
2. Layers, just two:
   - **Frames**: each frame and everything inside it, positions relative to the frame.
   - **Annotations**: section titles, frame labels and the callout lists under the frames, positions absolute.

   A shape dropped into a frame becomes its child and lives on the frame's layer. Moving it to another layer pulls it out of the frame, and its x/y become absolute.
3. **Phone frame template — make it a container:**
   1. Draw a rectangle **360 × 800**, white, stroke `#9E9E9E`.
   2. *Edit Style* → add `container=1;collapsible=0;`.
   3. Add a status bar (0, 0, 360 × 24, fill `#E0E0E0`, text "9:41 ▲ ■" 10 pt) and a gesture bar (0, 776, 360 × 24, fill `#E0E0E0`, with a 108 × 4 pill at (126, 786)).
   4. Save it to the Scratchpad as "Phone frame low-fi".
   - **Why a container:** when you drop a shape onto the frame (it highlights blue), the shape becomes a child of the frame. The *Arrange* panel then shows its position **relative to the frame**, so you can type the x / y values below exactly as written.
4. **Common bars** (draw once, save each to the Scratchpad):

| Bar | x, y, w × h (relative) | Low-fi build |
|---|---|---|
| Top app bar C-01 | 0, 24, 360 × 64 | Fill `#F0F0F0`. Leading icon square 24 at (16, 44). Title (20 pt) at x 72. Action squares 24 at (272, 44) and (320, 44) |
| Medium app bar C-02 | 0, 24, 360 × 112 | Same, title at (16, 88) |
| Bottom nav C-03 | 0, 696, 360 × 80 | Fill `#F0F0F0`. 5 cells 72 wide: icon square 24 at (cell + 24, 708), label 12 pt at y 744: Home · Pets · Care · Alerts · Profile. **Active:** dark grey pill 64 × 32 at (cell + 4, 704) behind the icon |
| Bottom bar (pinned) | 0, 696, 360 × 80 | White, 1 px top divider |
| FAB | 288, 624 (with nav) / 288, 704 (no nav), 56 × 56 | Square `#9E9E9E` arc 16, "+" |
| Snackbar | 16, 640 (no FAB) / **16, 568 (with FAB)**, 328 × 48 | Fill `#616161`, white text |
| Icon | 24 × 24 | Outlined square with the icon name in 7 pt (e.g. "delete") |

5. **Frame label** above every frame at (frame Left, frame Top − 32): Roboto 16 bold, e.g. "S07 — My Pets". Variants keep their screen ID: "S14 — Add/Edit/View Medical Record · variant A (Add, Vaccination)". **Never invent new IDs.**
6. **Tall frames** (height > 800): make the frame that tall and move the gesture bar to the bottom. Draw a dashed red line at y 800 labelled "fold". Draw the pinned bottom bar / bottom nav at the **bottom of the frame** (y = height − 104), with a small note "pinned — always visible at y 696 on the device". This way scrolling content never hides under it.
7. **Numbered callouts:** a 20 px circle (`#616161` fill, white number) on each tappable element. Under the frame, write the list: "① Filled button 'Log in' → S06". Every tappable element gets a number and its destination (the **→** column below).

## Step 2 — Frame positions (absolute, on layer Frames)

Columns: x **80 · 520 · 960 · 1400 · 1840 · 2280 · 2720** (360 frame + 80 gap). A section title (24 pt bold) sits 80 px above each row.

| Row | Section title (at x 80, y = Top − 80) | Top | Frames, left to right (height if not 800) |
|---|---|---|---|
| 1 | Authentication | 200 | S01 · S02 · S03 · S04 (h 960) · S05-1 · S05-2 · S05-3 |
| 2 | Home & Pets | 1480 | S06 (h 1320) · S07 · S08 (h 1360) · S09 (h 1400) · S10 (h 920) · S06-empty · S07-empty |
| 3 | Pet care management | 3200 | S11 · S12 · S13 · S14-A (h 1000) · S14-B (h 1000) · S14-C · S15 |
| 4 | Checklist & delegation | 4520 | S16 · S17 · S17-week · S18 (h 1000) · S18-P · B03 · S19 (h 1000) |
| 5 | Alerts, profile, settings | 5840 | S20 (h 1100) · S21 · S22 · S23 · S23-edit · S24 (h 1320) · B01 |

Frame Left = the column x in that order (first frame x 80, second x 520, …).

## Step 3 — Build each frame

For every frame: paste the template → set its height → add the app bar / nav / FAB listed → add the components (x, y relative to the frame) → add callouts → write the notes underneath.

### Row: Authentication (frame Top 200)

#### S01 — Splash
Frame at **(80, 200)**, 360 × 800. Label: "S01 — Splash".  
**App bar:** none

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Logo placeholder | 120 | 300 | 120 × 120 | Rectangle with ×; rectangle with a diagonal × |  |
| 2 | Text "PetCare" | 16 | 436 | 328 × 44 | Centred, 36 pt; text, black/`#616161` |  |
| 3 | Text "Every pet, cared for" | 16 | 488 | 328 × 24 | Centred, 16 pt; text, black/`#616161` |  |
| 4 | Progress indicator | 164 | 696 | 32 × 32 | Circle, open arc; grey `#E0E0E0` box | auto → S06 / S02 / S03 |

*States / notes under the frame:* Loading (default) · error: "Couldn't start PetCare" + "Try again" replaces the spinner

#### S02 — Welcome
Frame at **(520, 200)**, 360 × 800. Label: "S02 — Welcome".  
**App bar:** none

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Illustration placeholder | 40 | 88 | 280 × 240 | Rectangle with ×; rectangle with a diagonal × |  |
| 2 | Title "Every pet, cared for" | 16 | 352 | 328 × 36 | Centred, 28 pt; text, black/`#616161` |  |
| 3 | Subtitle (2 lines) | 16 | 396 | 328 × 48 | Centred, 16 pt grey; text, black/`#616161` |  |
| 4 | Feature list ×3 | 32 | 468 | 296 × 144 | 3 rows of 48: icon square 24 + text; rows white with a 1 px `#E0E0E0` divider |  |
| 5 | Filled button "Create account" | 16 | 632 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S04 |
| 6 | Outlined button "Log in" | 16 | 704 | 328 × 56 | Rounded pill; no fill, stroke `#9E9E9E`, `arcSize=50` | S03 |

*States / notes under the frame:* Default only

#### S03 — Login
Frame at **(960, 200)**, 360 × 800. Label: "S03 — Login".  
**App bar:** C-01 · ← only (to S02), no title

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Logo placeholder | 148 | 96 | 64 × 64 | Rectangle with ×; rectangle with a diagonal × |  |
| 2 | Title "Welcome back" | 16 | 176 | 328 × 36 | 28 pt; text, black/`#616161` |  |
| 3 | Subtitle "Log in to care for your pets" | 16 | 216 | 328 × 24 | 14 pt grey; text, black/`#616161` |  |
| 4 | Text field (mail icon left) "Email" | 16 | 256 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Password field (lock left, eye right) "Password" | 16 | 328 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | eye icon toggles visibility |
| 6 | Checkbox + "Remember me" | 16 | 400 | 160 × 48 | Checkbox 18 + text; grey `#E0E0E0` box |  |
| 7 | Text button "Forgot password?" | 216 | 400 | 128 × 48 | Text only; text only, underlined | S05 |
| 8 | Filled button "Log in" | 16 | 464 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | validate → S06 |
| 9 | Footer "Don't have an account? Sign up" | 16 | 544 | 328 × 48 | Centred text, "Sign up" bold; grey `#E0E0E0` box | S04 |

*States / notes under the frame:* Error: banner (16, 248, 328 × 48) "Email or password is incorrect"; items below move down 64 (draw as a small copy, optional) · Loading: spinner in button

#### S04 — Registration
Frame at **(1400, 200)**, 360 × 960. Label: "S04 — Registration".  
**App bar:** C-01 · ← back, title "Create account" · **Tall frame:** fold line at y 800; gesture bar at y 936; pinned bar / nav drawn at the frame bottom (y 856) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Text field "Full name" | 16 | 104 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 2 | Text field "Email" | 16 | 176 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Text field "Phone (optional)" | 16 | 248 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Password field (eye right) "Password" | 16 | 320 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Strength bar (3 segments) | 16 | 380 | 328 × 4 | 3 bars 104 × 4, gap 8 + label; grey `#E0E0E0` box |  |
| 6 | Password field (eye right) "Confirm password" | 16 | 400 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 7 | Dropdown "Security question" | 16 | 472 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 8 | Text field "Security answer" | 16 | 544 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 9 | Checkbox "I agree to the Terms & Privacy Policy" | 16 | 616 | 328 × 48 | Checkbox + text; grey `#E0E0E0` box |  |
| 10 | Footer "Already have an account? Log in" | 16 | 816 | 328 × 24 | Centred text (end of scroll, below the fold); grey `#E0E0E0` box | S03 |
| 11 | Bottom bar (pinned) | 0 | 856 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 12 | Filled button "Create account" | 16 | 864 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S06 |

*States / notes under the frame:* Draw "Confirm password" in error state: red outline + "Passwords do not match" (16, 458, 328 × 16)

#### S05-1 — Forgot Password · step 1 (Email) *(Derived screen)*
Frame at **(1840, 200)**, 360 × 800. Label: "S05 — Forgot Password · step 1 (Email)".  
**App bar:** C-01 · ← back, title "Reset password"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Step indicator "Step 1 of 3" + 3 segments | 16 | 96 | 328 × 24 | Text 12 + three 100 × 4 bars (active dark); grey `#E0E0E0` box |  |
| 2 | Body "Enter the email you registered with." | 16 | 136 | 328 × 40 | Text 14; grey `#E0E0E0` box |  |
| 3 | Text field "Email" | 16 | 192 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Filled button "Continue" | 16 | 704 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S05 step 2 |

*States / notes under the frame:* Error "No account found with this email"

#### S05-2 — Forgot Password · step 2 (Security question) *(Derived screen)*
Frame at **(2280, 200)**, 360 × 800. Label: "S05 — Forgot Password · step 2 (Security question)".  
**App bar:** C-01 · ← back, title "Reset password"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Step indicator "Step 2 of 3" + 3 segments | 16 | 96 | 328 × 24 | Text 12 + three 100 × 4 bars (active dark); grey `#E0E0E0` box |  |
| 2 | Card with question "Name of your first pet?" | 16 | 136 | 328 × 72 | Rounded rect, grey fill; fill `#F0F0F0`, arc 12 |  |
| 3 | Text field "Answer" | 16 | 224 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Filled button "Verify" | 16 | 704 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S05 step 3 |

*States / notes under the frame:* Error "Answer doesn't match" (after 3 tries: "Try again in 5 minutes")

#### S05-3 — Forgot Password · step 3 (New password) *(Derived screen)*
Frame at **(2720, 200)**, 360 × 800. Label: "S05 — Forgot Password · step 3 (New password)".  
**App bar:** C-01 · ← back, title "Reset password"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Step indicator "Step 3 of 3" + 3 segments | 16 | 96 | 328 × 24 | Text 12 + three 100 × 4 bars (active dark); grey `#E0E0E0` box |  |
| 2 | Password field (eye right) "New password" | 16 | 136 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Strength bar | 16 | 196 | 328 × 4 | 3 segments; grey `#E0E0E0` box |  |
| 4 | Password field (eye right) "Confirm password" | 16 | 216 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Filled button "Update password" | 16 | 704 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S03 + snackbar "Password updated. Please log in." |

*States / notes under the frame:* Password rules / mismatch errors

### Row: Home & Pets (frame Top 1480)

#### S06 — Home Dashboard
Frame at **(80, 1480)**, 360 × 1320. Label: "S06 — Home Dashboard".  
**App bar:** C-02 medium (0, 24, 360 × 112) · avatar 40 at (304, 36) → S23 · title "Good morning, Alex" at (16, 88) · **Bottom nav:** at y 1216, **Home** active (active pill at x 4) · **Tall frame:** fold line at y 800; gesture bar at y 1296; pinned bar / nav drawn at the frame bottom (y 1216) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Date line "Saturday, 19 December" | 16 | 136 | 328 × 24 | Text 14; grey `#E0E0E0` box |  |
| 2 | Progress card | 16 | 168 | 328 × 112 | Ring 72 "60%" + "3 of 5 tasks done today" + text button "View checklist"; fill `#F0F0F0`, arc 12 | S17 |
| 3 | Stat card "Today 5" | 16 | 296 | 104 × 88 | Icon + number + label; fill `#F0F0F0`, arc 12 |  |
| 4 | Stat card "Done 3" | 128 | 296 | 104 × 88 | fill `#F0F0F0`, arc 12 | S17 (Completed) |
| 5 | Stat card "Pending 2" | 240 | 296 | 104 × 88 | fill `#F0F0F0`, arc 12 | S17 (Pending) |
| 6 | Tonal button "Add pet" | 16 | 400 | 156 × 40 | Rounded pill; no fill, stroke `#9E9E9E`, `arcSize=50` | S08 |
| 7 | Tonal button "Add task" | 188 | 400 | 156 × 40 | Rounded pill; no fill, stroke `#9E9E9E`, `arcSize=50` | B01 |
| 8 | Section header "My pets (3)" | 16 | 456 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` | "See all" → S07 |
| 9 | Pet cards (carousel) | 16 | 504 | 344 × 140 | 3 cards 120 × 140, gap 12 (third card cut off at the frame edge) — last real card dashed "+ Add pet"; fill `#F0F0F0`, arc 12 | S10 |
| 10 | Section header "Today's tasks" | 16 | 660 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` | "View all" → S17 |
| 11 | Task rows (checkbox + name + "07:00 · Bella") ×3 | 16 | 708 | 328 × 216 | 3 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider |  |
| 12 | Section header "Upcoming reminders" | 16 | 932 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` | "See all" → S22 |
| 13 | Reminder items ×3 | 16 | 980 | 328 × 216 | 3 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider |  |

*States / notes under the frame:* Empty state = separate frame "S06 — empty state": "Add your first pet" card at (16, 168, 328 × 200) instead of rows 2–10 · loading skeleton · snackbars from other screens

#### S07 — My Pets
Frame at **(520, 1480)**, 360 × 800. Label: "S07 — My Pets".  
**App bar:** C-01 · title "My Pets" (no back) · `sort` icon at (320, 44) · **Bottom nav:** at y 696, **Pets** active (active pill at x 76) · **FAB:** Extended FAB "Add pet" at (200, 624, 144 × 56) → S08

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Search bar "Search pets" | 16 | 96 | 328 × 56 | Pill, search icon left; grey `#E0E0E0` box |  |
| 2 | Filter chips All · Dogs · Cats · Birds · Other | 16 | 160 | 344 × 32 | Chips 32 tall, last one cut off at the edge; pills 32 tall, stroke `#9E9E9E` |  |
| 3 | Pet list items (avatar 40 · name · "Dog · Golden Retriever · 3 yrs" · badge · ›) ×5 | 0 | 208 | 360 × 360 | 5 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider | S10 |

*States / notes under the frame:* Empty → separate frame · no search results "No pets match" · snackbar "Bella deleted" at (16, 568)

#### S08 — Add Pet
Frame at **(960, 1480)**, 360 × 1360. Label: "S08 — Add Pet".  
**App bar:** C-01 · `close` × (→ D08 if changed), title "Add pet" · **Tall frame:** fold line at y 800; gesture bar at y 1336; pinned bar / nav drawn at the frame bottom (y 1256) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Photo picker circle | 132 | 96 | 96 × 96 | Circle, camera icon; grey `#E0E0E0` box | B02 |
| 2 | Text button "Add photo" | 120 | 200 | 120 × 40 | Centred; text only, underlined | B02 |
| 3 | Section label "Basic info" | 16 | 248 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 4 | Text field "Name *" | 16 | 280 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Dropdown "Pet type *" | 16 | 352 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 6 | Text field "Breed" | 16 | 424 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 7 | Gender *: label + segmented Male · Female · Unknown | 16 | 496 | 328 × 56 | Label 12 (16 tall) + segmented 328 × 40; text, black/`#616161` |  |
| 8 | Date field "Birth date" | 16 | 568 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | D09 |
| 9 | Checkbox "Not sure of exact birth date" | 16 | 632 | 328 × 48 | Checkbox + text; grey `#E0E0E0` box |  |
| 10 | Assist chip "Age: 3 yrs 2 mos" (auto) | 16 | 680 | 200 × 32 | Chip; pills 32 tall, stroke `#9E9E9E` |  |
| 11 | Text field "Weight (kg)" | 16 | 728 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 12 | Section label "Care details" | 16 | 800 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 13 | Multi-line field "Dietary preferences" | 16 | 832 | 328 × 88 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 14 | Multi-line field "Allergies (warning icon)" | 16 | 936 | 328 × 88 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 15 | Text field "Favourite toys" | 16 | 1040 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 16 | Multi-line field "Notes (0/500)" | 16 | 1112 | 328 × 120 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 17 | Bottom bar (pinned) | 0 | 1256 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 18 | Filled button "Save pet" | 16 | 1264 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S10 + snackbar "Bella added" |

*States / notes under the frame:* Fold line at y 800 · draw "Name" in error state ("Enter a name") · duplicate name error "You already have a pet named Bella"

#### S09 — Edit Pet
Frame at **(1400, 1480)**, 360 × 1400. Label: "S09 — Edit Pet".  
**App bar:** C-01 · ← back, title "Edit Bella" · **Tall frame:** fold line at y 800; gesture bar at y 1376; pinned bar / nav drawn at the frame bottom (y 1296) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Copy all S08 components | 0 | 96 | 360 × 1136 | Duplicate the S08 frame, then change the items below; grey `#E0E0E0` box |  |
| 2 | Photo circle with pet photo + edit badge 32 | 132 | 96 | 96 × 96 | Badge at (196, 160); grey `#E0E0E0` box | B02 (incl. Remove photo) |
| 3 | Danger text button "Delete pet" | 16 | 1248 | 328 × 48 | Red text + bin icon; text only, underlined | D01 |
| 4 | Bottom bar (pinned) | 0 | 1296 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 5 | Filled button "Save changes (disabled until changed)" | 16 | 1304 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S10 + "Changes saved" |

*States / notes under the frame:* All fields filled with saved values · back with changes → D08 "Discard changes?"

#### S10 — Pet Details
Frame at **(1840, 1480)**, 360 × 920. Label: "S10 — Pet Details".  
**App bar:** C-01 · ← back, title "Bella" · `edit` (272, 44) → S09 · `more_vert` (320, 44) → Share care instructions → S20 · Delete pet → D01 · [OPTIONAL] Expenses O01 · Gallery O02 · **Tall frame:** fold line at y 800; gesture bar at y 896; pinned bar / nav drawn at the frame bottom (y 816) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Header card | 16 | 96 | 328 × 152 | Photo 96 left · "Bella" · "Golden Retriever · Dog" · chips 3 yrs · Female · 28 kg; fill `#F0F0F0`, arc 12 |  |
| 2 | Today strip "Today: 2 of 4 tasks done" + bar + › | 16 | 264 | 328 × 64 | grey `#E0E0E0` box | S17 (Bella) |
| 3 | Tile Feeding | 16 | 344 | 160 × 104 | Icon + title + "Next: 18:00 · 200 g"; fill `#F0F0F0`, arc 12 | S11 |
| 4 | Tile Medical | 184 | 344 | 160 × 104 | "Rabies due 3 Jan"; fill `#F0F0F0`, arc 12 | S13 |
| 5 | Tile Grooming | 16 | 456 | 160 × 104 | "Nails in 2 days"; fill `#F0F0F0`, arc 12 | S15 |
| 6 | Tile Routines | 184 | 456 | 160 × 104 | "1 routine · 4 tasks"; fill `#F0F0F0`, arc 12 | S17 |
| 7 | Section header "About Bella" | 16 | 576 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` |  |
| 8 | Info rows: Diet · Allergies (red + warning) · Toys · Notes ×4 | 16 | 624 | 328 × 256 | 4 rows of 64: draw one, then duplicate (Ctrl+D) and move down 64; rows white with a 1 px `#E0E0E0` divider |  |

*States / notes under the frame:* Empty value: "Not added — Add" → S09 · snackbar "Changes saved"

#### S06-empty — Home Dashboard · empty state *(variant — same screen ID)*
Frame at **(2280, 1480)**, 360 × 800. Label: "S06 — Home Dashboard · empty state".  
**App bar:** C-02 medium, as S06 · **Bottom nav:** at y 696, **Home** active (active pill at x 4)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Date line | 16 | 136 | 328 × 24 | Text 14; grey `#E0E0E0` box |  |
| 2 | Empty-state card | 16 | 168 | 328 × 240 | Illustration 96 × 96 centred, "Add your first pet", hint text, filled button "Add pet"; fill `#F0F0F0`, arc 12 | S08 |

*States / notes under the frame:* Shown after registration (R13)

#### S07-empty — My Pets · empty state *(variant — same screen ID)*
Frame at **(2720, 1480)**, 360 × 800. Label: "S07 — My Pets · empty state".  
**App bar:** C-01 · "My Pets" · **Bottom nav:** at y 696, **Pets** active (active pill at x 76) · **FAB:** Extended FAB "Add pet" at (200, 624, 144 × 56) → S08

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Empty state | 60 | 220 | 240 × 260 | Illustration 96 centred, "No pets yet", hint, filled button "Add your first pet"; grey `#E0E0E0` box | S08 |

*States / notes under the frame:* P4 in FC3

### Row: Pet care management (frame Top 3200)

#### S11 — Feeding Schedule
Frame at **(80, 3200)**, 360 × 800. Label: "S11 — Feeding Schedule".  
**App bar:** C-01 · ← back, title "Feeding", subtitle "Bella" · `share` (320, 44) → S20 · **FAB:** FAB "+" at (288, 704, 56 × 56) → S12 (add)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Allergy banner "Allergies: chicken" | 16 | 96 | 328 × 48 | Banner with warning icon; fill `#F0F0F0`, arc 12 |  |
| 2 | Section header "Today · 2 of 3 fed" | 16 | 160 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` |  |
| 3 | Feed rows (time · food / amount · checkbox) ×3 | 16 | 208 | 328 × 216 | 3 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider |  |
| 4 | Section header "All schedules" | 16 | 448 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` |  |
| 5 | Schedule cards (name · "200 g · 08:00, 18:00 · Daily" · bell · ⋮) ×2 | 16 | 496 | 328 × 192 | 2 rows of 96: draw one, then duplicate (Ctrl+D) and move down 96; fill `#F0F0F0`, arc 12 | ⋮ → S12 edit / D02 delete |

*States / notes under the frame:* Checkbox = mark as fed; ticked row "Fed at 08:02" · empty state "No feeding schedule yet" · snackbar at (16, 640)

#### S12 — Add/Edit Feeding
Frame at **(520, 3200)**, 360 × 800. Label: "S12 — Add/Edit Feeding".  
**App bar:** C-01 · `close`, title "Add feeding" (edit: `delete` → D02)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Pet chip "For Bella" | 16 | 96 | 160 × 32 | Chip with avatar; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Text field "Food name *" | 16 | 144 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Text field "Quantity *" | 16 | 216 | 200 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Dropdown "Unit" | 232 | 216 | 112 × 56 | g · kg · cup · can · ml · pieces; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Section label "Feeding times *" | 16 | 288 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 6 | Time chips "08:00 ×" "18:00 ×" + "Add time" | 16 | 320 | 328 × 32 | Input chips + assist chip; pills 32 tall, stroke `#9E9E9E` | D09 |
| 7 | Segmented Daily · Specific days | 16 | 376 | 328 × 40 | grey `#E0E0E0` box |  |
| 8 | Weekday chips M T W T F S S | 16 | 432 | 328 × 32 | 7 chips 40 × 32, gap 8; pills 32 tall, stroke `#9E9E9E` |  |
| 9 | Switch row "Remind me at feeding times" | 16 | 488 | 328 × 56 | Text left, switch 52 × 32 at right (x 292); grey `#E0E0E0` box |  |
| 10 | Multi-line field "Notes" | 16 | 560 | 328 × 88 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 11 | Bottom bar (pinned) | 0 | 696 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 12 | Filled button "Save" | 16 | 704 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S11 + snackbar |

*States / notes under the frame:* Allergy match → warning dialog "Bella is allergic to chicken. Save anyway?" · errors "Add at least one feeding time", "Enter an amount greater than 0"

#### S13 — Medical Records
Frame at **(960, 3200)**, 360 × 800. Label: "S13 — Medical Records".  
**App bar:** C-01 · ← back, title "Medical records", subtitle "Bella" · `more_vert` → Share medication reminder → S20 · **FAB:** FAB "+" at (288, 704, 56 × 56) → S14 (add)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Filter chips All · Vaccinations · Medications · Vet visits | 16 | 96 | 344 × 32 | "Vaccinations" = vaccination history; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Upcoming card | 16 | 144 | 328 × 112 | Title "Upcoming" + 2 lines; fill `#F0F0F0`, arc 12 |  |
| 3 | Month header "December 2026" | 16 | 272 | 328 × 32 | Text 14 bold; text, black/`#616161` |  |
| 4 | Timeline items (dot + line · date · name · type chip) ×4 | 16 | 304 | 328 × 352 | 4 rows of 88: draw one, then duplicate (Ctrl+D) and move down 88; pills 32 tall, stroke `#9E9E9E` | S14 (view) |

*States / notes under the frame:* Empty "No medical records yet" · snackbar "Record saved"

#### S14-A — Add/Edit/View Medical Record · variant A (Add, Vaccination) *(variant — same screen ID)*
Frame at **(1400, 3200)**, 360 × 1000. Label: "S14 — Add/Edit/View Medical Record · variant A (Add, Vaccination)".  
**App bar:** C-01 · `close`, title "Add record" · **Tall frame:** fold line at y 800; gesture bar at y 976; pinned bar / nav drawn at the frame bottom (y 896) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Record type chips Vaccination · Medication · Vet visit · Other | 16 | 96 | 328 × 32 | "Vaccination" selected; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Text field "Vaccine name *" | 16 | 144 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Date field "Date given *" | 16 | 216 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Date field "Next due date" | 16 | 288 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Text field "Batch number (optional)" | 16 | 360 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 6 | Text field "Vet / clinic name" | 16 | 432 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 7 | Multi-line field "Notes" | 16 | 504 | 328 × 120 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 8 | Switch row "Remind me 3 days before and on the due date" | 16 | 640 | 328 × 72 | Text left, switch 52 × 32 at right (x 292); grey `#E0E0E0` box |  |
| 9 | Bottom bar (pinned) | 0 | 896 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 10 | Filled button "Save record" | 16 | 904 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S13 + snackbar "Record saved" |

*States / notes under the frame:* Error example: "Next due date must be after date given"

#### S14-B — Add/Edit/View Medical Record · variant B (Add, Medication) *(variant — same screen ID)*
Frame at **(1840, 3200)**, 360 × 1000. Label: "S14 — Add/Edit/View Medical Record · variant B (Add, Medication)".  
**App bar:** C-01 · `close`, title "Add record" · **Tall frame:** fold line at y 800; gesture bar at y 976; pinned bar / nav drawn at the frame bottom (y 896) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Record type chips Vaccination · Medication · Vet visit · Other | 16 | 96 | 328 × 32 | "Medication" selected; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Text field "Medication name *" | 16 | 144 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Text field "Dosage * (e.g. 1 tablet)" | 16 | 216 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Times per day: segmented 1 · 2 · 3 · 4 | 16 | 288 | 328 × 56 | Label + segmented 40; grey `#E0E0E0` box |  |
| 5 | Dose time chips "08:00" "20:00" | 16 | 360 | 328 × 56 | Label + time chips; pills 32 tall, stroke `#9E9E9E` | D09 |
| 6 | Start date * · End date | 16 | 432 | 328 × 56 | Two date fields 156 wide, gap 16; grey `#E0E0E0` box |  |
| 7 | Multi-line field "Notes" | 16 | 504 | 328 × 120 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 8 | Switch row "Remind me at each dose time" | 16 | 640 | 328 × 72 | Text left, switch 52 × 32 at right (x 292); grey `#E0E0E0` box |  |
| 9 | Bottom bar (pinned) | 0 | 896 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 10 | Filled button "Save record" | 16 | 904 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S13 + snackbar "Record saved" |

*States / notes under the frame:* Error example: "Enter the dosage"

#### S14-C — Add/Edit/View Medical Record · variant C (View) *(variant — same screen ID)*
Frame at **(2280, 3200)**, 360 × 800. Label: "S14 — Add/Edit/View Medical Record · variant C (View)".  
**App bar:** C-01 · ← back, title "Rabies vaccination" · `edit` (272, 44) · `delete` (320, 44) → D03

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Type chip "Vaccination" | 16 | 96 | 140 × 32 | Chip; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Info rows: Date given · Next due · Batch · Clinic ×4 | 16 | 144 | 328 × 256 | 4 rows of 64: draw one, then duplicate (Ctrl+D) and move down 64; rows white with a 1 px `#E0E0E0` divider |  |
| 3 | Reminder status row "Reminder on · next: 31 Dec" | 16 | 400 | 328 × 56 | Bell icon + text; grey `#E0E0E0` box |  |
| 4 | Notes | 16 | 472 | 328 × 72 | Text; grey `#E0E0E0` box |  |

*States / notes under the frame:* Delete → D03 → S13 + "Record deleted"

#### S15 — Grooming
Frame at **(2720, 3200)**, 360 × 800. Label: "S15 — Grooming".  
**App bar:** C-01 · ← back, title "Grooming", subtitle "Bella" · **FAB:** FAB "+" at (288, 704, 56 × 56) → S16

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Filter chips All · Bathing · Hair brushing · Nail trimming · Other | 16 | 96 | 344 × 32 | pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Section header "Due soon" | 16 | 144 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` |  |
| 3 | Grooming cards (icon · name · "Every 2 weeks · Last: 7 Dec" · "Due today" chip · "Mark done") ×2 | 16 | 192 | 328 × 224 | 2 rows of 112: draw one, then duplicate (Ctrl+D) and move down 112; pills 32 tall, stroke `#9E9E9E` |  |
| 4 | Section header "Later" | 16 | 432 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` |  |
| 5 | Grooming cards (no Mark done button) ×2 | 16 | 480 | 328 × 224 | 2 rows of 112: draw one, then duplicate (Ctrl+D) and move down 112; fill `#F0F0F0`, arc 12 |  |

*States / notes under the frame:* Done today → "Done today" replaces Mark done · empty state · snackbar "Done. Next: 4 Jan"

### Row: Checklist & delegation (frame Top 4520)

#### S16 — Add/Edit Grooming Task
Frame at **(80, 4520)**, 360 × 800. Label: "S16 — Add/Edit Grooming Task".  
**App bar:** C-01 · `close`, "Add grooming task" (edit: `delete` → D04)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Type chips 2 × 2: Bathing · Hair brushing · Nail trimming · Other | 16 | 96 | 328 × 120 | 4 chips 160 × 56, gap 8; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Text field "Title" | 16 | 232 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Text field "Repeat every *" | 16 | 304 | 120 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Dropdown "weeks" | 144 | 304 | 200 × 56 | days / weeks; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Date field "Start / next date *" | 16 | 376 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | D09 |
| 6 | Time field "Time" | 16 | 448 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | D09 |
| 7 | Switch row "Remind me on the day" | 16 | 520 | 328 × 56 | Text left, switch 52 × 32 at right (x 292); grey `#E0E0E0` box |  |
| 8 | Multi-line field "Notes" | 16 | 592 | 328 × 88 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 9 | Bottom bar (pinned) | 0 | 696 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 10 | Filled button "Save" | 16 | 704 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S15 + snackbar |

*States / notes under the frame:* Edit mode adds "Last done: 7 Dec" info line (draw on a copy if you have room)

#### S17 — Care Checklist (Today) ★ gesture screen
Frame at **(520, 4520)**, 360 × 800. Label: "S17 — Care Checklist (Today) ★ gesture screen".  
**App bar:** C-01 · title "Care" (no back) · `share` (272, 44) → S20 · `more_vert` (320, 44) → Reset today (D07) · Edit routine (S18) · Delete routine (D05) · Gesture tips (G01) · **Bottom nav:** at y 696, **Care** active (active pill at x 148) · **FAB:** Extended FAB "New routine" at (184, 624, 160 × 56) → S18

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Pet chips All pets · Bella · Max · Luna | 16 | 92 | 344 × 40 | pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Segmented Today · This week | 16 | 140 | 328 × 40 | Today selected; grey `#E0E0E0` box |  |
| 3 | Progress header "Sat, 19 Dec" + "3 of 5 done · 60%" + bar | 16 | 192 | 328 × 64 | Bar at y 244; text, black/`#616161` |  |
| 4 | Filter chips All (5) · Pending (2) · Completed (3) | 16 | 264 | 328 × 32 | pills 32 tall, stroke `#9E9E9E` |  |
| 5 | Group header "Morning" | 16 | 304 | 328 × 32 | Text 14 grey; text, black/`#616161` |  |
| 6 | Task rows R1–R4 (checkbox · name · "07:00 · Exercise · Bella" · icon · ⋮) ×4 | 0 | 336 | 360 × 288 | 4 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider | S19 |
| 7 | Group header "Evening" (partly behind the FAB) | 16 | 624 | 160 × 32 | Text 14 grey; text, black/`#616161` |  |

*States / notes under the frame:* Gesture annotations: ← "Swipe left → delete (D06), G05–G08" and → "Swipe right → complete, G02–G04, G09" arrows on R2; phone-with-motion-lines icon beside the frame: "Shake → reset today (D07), G10–G12" · snackbars at (16, 568)

#### S17-week — Care Checklist · This week *(variant — same screen ID)*
Frame at **(960, 4520)**, 360 × 800. Label: "S17 — Care Checklist · This week".  
**App bar:** C-01 · "Care" · **Bottom nav:** at y 696, **Care** active (active pill at x 148) · **FAB:** Extended FAB "New routine" at (184, 624, 160 × 56) → S18

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Pet chips | 16 | 92 | 344 × 40 | pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Segmented Today · This week | 16 | 140 | 328 × 40 | This week selected; grey `#E0E0E0` box |  |
| 3 | Week strip Mon–Sun with completion dots | 16 | 192 | 328 × 64 | 7 cells 40 wide; grey `#E0E0E0` box |  |
| 4 | Weekly task rows ("Bath time · Sat 10:00") ×4 | 0 | 272 | 360 × 288 | 4 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider |  |
| 5 | Note "Gestures are off in Week view" | 16 | 576 | 328 × 32 | Grey italic; grey `#E0E0E0` box |  |

*States / notes under the frame:* No swipe / shake here

#### S18 — Create/Edit Routine (form)
Frame at **(1400, 4520)**, 360 × 1000. Label: "S18 — Create/Edit Routine (form)".  
**App bar:** C-01 · `close` (→ D08 if changed), title "New routine" (edit: ⋮ → Delete routine → D05) · **Tall frame:** fold line at y 800; gesture bar at y 976; pinned bar / nav drawn at the frame bottom (y 896) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Dropdown "Pet * (avatar + Bella)" | 16 | 96 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 2 | Text field "Routine name *" | 16 | 168 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Date field "Start date *" | 16 | 240 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | D09 |
| 4 | Switch row "Include Bella's schedules / Adds feeding, medication & grooming automatically" | 16 | 312 | 328 × 72 | Text left, switch 52 × 32 at right (x 292); grey `#E0E0E0` box |  |
| 5 | Section header "Daily tasks (3)" | 16 | 400 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` | "+ Add" → B03 |
| 6 | Task mini-rows (icon · "Morning walk" · "07:00" · edit · ×) ×3 | 16 | 448 | 328 × 168 | 3 rows of 56: draw one, then duplicate (Ctrl+D) and move down 56; rows white with a 1 px `#E0E0E0` divider | edit → B03 |
| 7 | Section header "Weekly tasks (1)" | 16 | 624 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` | "+ Add" → B03 |
| 8 | Task mini-row "Bath time · Sat 10:00" ×1 | 16 | 672 | 328 × 56 | 1 rows of 56: draw one, then duplicate (Ctrl+D) and move down 56; rows white with a 1 px `#E0E0E0` divider |  |
| 9 | Multi-line field "Routine notes" | 16 | 744 | 328 × 88 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 10 | Bottom bar (pinned) | 0 | 896 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 11 | Filled button "Generate checklist" | 16 | 904 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S18 preview |

*States / notes under the frame:* Errors "Add at least one task", "Enter a routine name" · no pets → message + "Add pet" → S08

#### S18-P — Create/Edit Routine · preview *(variant — same screen ID)*
Frame at **(1840, 4520)**, 360 × 800. Label: "S18 — Create/Edit Routine · preview".  
**App bar:** C-01 · ← "Preview checklist"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Personalisation banner "Personalised for Bella: allergy note added to 2 feeding tasks · 3 schedules included" | 16 | 96 | 328 × 64 | Banner + sparkle icon; fill `#F0F0F0`, arc 12 |  |
| 2 | Summary "Today: 6 tasks · This week: 2 weekly tasks" | 16 | 176 | 328 × 24 | Text 14; grey `#E0E0E0` box |  |
| 3 | Group header "Morning" | 16 | 216 | 328 × 32 | text, black/`#616161` |  |
| 4 | Preview rows (time · name · icon · supplies chips; feeding row shows orange "No chicken") ×3 | 16 | 248 | 328 × 192 | 3 rows of 64: draw one, then duplicate (Ctrl+D) and move down 64; pills 32 tall, stroke `#9E9E9E` |  |
| 5 | Group header "Evening" | 16 | 448 | 328 × 32 | text, black/`#616161` |  |
| 6 | Preview rows ×2 | 16 | 480 | 328 × 128 | 2 rows of 64: draw one, then duplicate (Ctrl+D) and move down 64; rows white with a 1 px `#E0E0E0` divider |  |
| 7 | Bottom bar (pinned) | 0 | 696 | 360 × 80 | grey `#E0E0E0` box |  |
| 8 | Outlined button "Back to edit" | 16 | 704 | 156 × 56 | Rounded pill; no fill, stroke `#9E9E9E`, `arcSize=50` | S18 |
| 9 | Filled button "Save routine" | 188 | 704 | 156 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S17 + "Checklist created for Bella" |

*States / notes under the frame:* This is FC6 C17–C18

#### B03 — Add/Edit Care Task (sheet over S18)
Frame at **(2280, 4520)**, 360 × 800. Label: "B03 — Add/Edit Care Task (sheet over S18)".  
**App bar:** none

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Scrim over S18 | 0 | 0 | 360 × 800 | Black 32% (low-fi: grey 40%); fill `#9E9E9E`, opacity 40% |  |
| 2 | Sheet | 0 | 56 | 360 × 744 | Top corners rounded 28; white, arc 28 (top corners) |  |
| 3 | Drag handle | 164 | 68 | 32 × 4 | grey `#E0E0E0` box |  |
| 4 | Title "Add task" | 16 | 88 | 328 × 32 | Text 22; text, black/`#616161` |  |
| 5 | Text field "Task name *" | 16 | 136 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 6 | Dropdown "Category * (icons)" | 16 | 208 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 7 | Segmented Daily · Weekly + weekday chips | 16 | 280 | 328 × 80 | Segmented 40 + chips 32 (Weekly only); pills 32 tall, stroke `#9E9E9E` |  |
| 8 | Time field "Time *" | 16 | 376 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | D09 |
| 9 | Supplies: chips + "Add supply" field | 16 | 448 | 328 × 88 | Chips row 32 + field 48; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 10 | Multi-line field "Notes" | 16 | 552 | 328 × 72 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 11 | Outlined button "Add image" | 16 | 640 | 160 × 40 | no fill, stroke `#9E9E9E`, `arcSize=50` | B02 |
| 12 | Text button "Cancel" | 168 | 712 | 80 × 48 | text only, underlined | close sheet |
| 13 | Filled button "Add task" | 256 | 712 | 88 × 48 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S18 list |

*States / notes under the frame:* Validation errors under fields (FC6 C9)

#### S19 — Task Details
Frame at **(2720, 4520)**, 360 × 1000. Label: "S19 — Task Details".  
**App bar:** C-01 · ← back, title "Task details" · `edit` (272, 44) → B03 · `more_vert` (320, 44) → Share this task (S20) · Delete task (D06) · **Tall frame:** fold line at y 800; gesture bar at y 976; pinned bar / nav drawn at the frame bottom (y 896) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Status chip "Pending" | 16 | 96 | 180 × 32 | Completed: "Completed at 08:02"; pills 32 tall, stroke `#9E9E9E` |  |
| 2 | Task name "Breakfast — 200 g kibble" | 16 | 136 | 328 × 40 | Text 24; grey `#E0E0E0` box |  |
| 3 | Info rows: Pet · Routine · Category · Schedule ×4 | 16 | 184 | 328 × 256 | 4 rows of 64: draw one, then duplicate (Ctrl+D) and move down 64; rows white with a 1 px `#E0E0E0` divider |  |
| 4 | Supplies chips Bowl · Kibble scoop | 16 | 448 | 328 × 32 | pills 32 tall, stroke `#9E9E9E` |  |
| 5 | Personalised warning "Bella is allergic to chicken" | 16 | 488 | 328 × 48 | Banner (feeding tasks only); grey `#E0E0E0` box |  |
| 6 | Notes | 16 | 552 | 328 × 48 | Text 14; grey `#E0E0E0` box |  |
| 7 | Reference image placeholder | 16 | 616 | 328 × 160 | Rectangle with ×; rectangle with a diagonal × | enlarge |
| 8 | Last 7 days: 7 circles M–S | 16 | 792 | 328 × 48 | Filled = done, outline = missed; grey `#E0E0E0` box |  |
| 9 | Bottom bar (pinned) | 0 | 896 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 10 | Filled button "Mark as completed" | 16 | 904 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | tick + snackbar "'Breakfast' completed" |

*States / notes under the frame:* Completed state: outlined "Mark as pending" button · deleted → S17 + "Task deleted"

### Row: Alerts, profile, settings (frame Top 5840)

#### S20 — Task Delegation
Frame at **(80, 5840)**, 360 × 1100. Label: "S20 — Task Delegation".  
**App bar:** C-01 · ← back, title "Share tasks" · **Tall frame:** fold line at y 800; gesture bar at y 1076; pinned bar / nav drawn at the frame bottom (y 996) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Section label "What do you want to share?" | 16 | 96 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 2 | Share type chips (2 rows): Daily checklist · Feeding schedule · Medication reminder · Care instructions | 16 | 128 | 328 × 72 | Chips 32 tall, gap 8; pills 32 tall, stroke `#9E9E9E` |  |
| 3 | Dropdown "Pet *" | 16 | 216 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Dropdown "Checklist * + date chip "Today ▾"" | 16 | 288 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Section header "Select items (3 of 4)" | 16 | 360 | 328 × 48 | Text 16 bold left; action text right; rows white with a 1 px `#E0E0E0` divider | "Select all" checkbox |
| 6 | Item checkboxes ("07:00 Morning walk" …) ×4 | 16 | 408 | 328 × 224 | 4 rows of 56: draw one, then duplicate (Ctrl+D) and move down 56; rows white with a 1 px `#E0E0E0` divider |  |
| 7 | Section header "Send to" | 16 | 648 | 328 × 48 | Text 16 bold left; action text right; text, black/`#616161` |  |
| 8 | Text field "Recipient name (optional)" | 16 | 696 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 9 | Text field (call icon left, contacts icon right) "Phone number *" | 16 | 768 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | contacts icon → system contact picker |
| 10 | Bottom bar (pinned) | 0 | 996 | 360 × 80 | Rectangle, top divider line; grey `#E0E0E0` box |  |
| 11 | Filled button "Generate message" | 16 | 1004 | 328 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | S21 |

*States / notes under the frame:* Errors "Select at least one item to share", "Enter a valid phone number" · "No tasks to share for this day" + "Create routine"

#### S21 — SMS Preview
Frame at **(520, 5840)**, 360 × 800. Label: "S21 — SMS Preview".  
**App bar:** C-01 · ← back (to S20, selections kept), title "Preview message"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Recipient card (avatar "S" · "Sam" · "+94 77 123 4567" · "Change") | 16 | 96 | 328 × 64 | Rounded card; fill `#F0F0F0`, arc 12 | S20 |
| 2 | Multi-line field "Message (editable, pre-filled)" | 16 | 176 | 328 × 360 | Outlined field, label top-left; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Counter "312 characters · 2 SMS" | 16 | 544 | 328 × 20 | Right-aligned 12; grey `#E0E0E0` box |  |
| 4 | Info "Your SMS app will open with this message. Standard SMS rates may apply." | 16 | 576 | 328 × 40 | Info icon + text 12; grey `#E0E0E0` box |  |
| 5 | Bottom bar (pinned) | 0 | 696 | 360 × 80 | grey `#E0E0E0` box |  |
| 6 | Text button "Copy" | 16 | 704 | 120 × 56 | Rounded pill; text only, underlined | snackbar "Message copied" |
| 7 | Filled button "Send via SMS" | 152 | 704 | 192 × 56 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | opens the Android SMS app, message pre-filled |

*States / notes under the frame:* Empty message → "Message can't be empty" · no SMS app → dialog "No SMS app found" [Cancel] [Copy message]

#### S22 — Notifications
Frame at **(960, 5840)**, 360 × 800. Label: "S22 — Notifications".  
**App bar:** C-01 · title "Alerts" · `done_all` (272, 44) · `settings` (320, 44) → S24 · **Bottom nav:** at y 696, **Alerts** active (active pill at x 220)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Permission banner "Reminders are off · Turn on" | 16 | 96 | 328 × 64 | Banner (only if off); fill `#F0F0F0`, arc 12 | D11 |
| 2 | Filter chips All · Unread · Feeding · Medication · Grooming · Health · Tasks | 16 | 176 | 344 × 32 | pills 32 tall, stroke `#9E9E9E` |  |
| 3 | Section label "Today" | 16 | 224 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 4 | Reminder items (unread dot on the first) ×2 | 16 | 256 | 328 × 144 | 2 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider | S11 / S13 / S15 / S17 |
| 5 | Section label "Upcoming" | 16 | 408 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 6 | Reminder items ×3 | 16 | 440 | 328 × 216 | 3 rows of 72: draw one, then duplicate (Ctrl+D) and move down 72; rows white with a 1 px `#E0E0E0` divider |  |
| 7 | Section label "Earlier" | 16 | 664 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |

*States / notes under the frame:* Draw the banner version (permission off); without it, everything moves up 80 · empty state "No reminders yet"

#### S23 — Profile *(Derived screen)*
Frame at **(1400, 5840)**, 360 × 800. Label: "S23 — Profile".  
**App bar:** C-01 · title "Profile" · `edit` (320, 44) → edit mode · **Bottom nav:** at y 696, **Profile** active (active pill at x 292)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Avatar circle | 132 | 104 | 96 × 96 | Edit badge; grey `#E0E0E0` box | B02 |
| 2 | Name "Alex Perera" + email | 16 | 216 | 328 × 56 | Centred, 2 lines; grey `#E0E0E0` box |  |
| 3 | Stats row 3 pets · 2 routines · 12 tasks | 16 | 288 | 328 × 64 | 3 columns with dividers; grey `#E0E0E0` box |  |
| 4 | List row "Personal info" | 0 | 368 | 360 × 72 | Icon + 2 lines; rows white with a 1 px `#E0E0E0` divider | edit mode |
| 5 | List row "Settings" | 0 | 440 | 360 × 56 | rows white with a 1 px `#E0E0E0` divider | S24 |
| 6 | List row "Gesture guide" | 0 | 496 | 360 × 56 | rows white with a 1 px `#E0E0E0` divider | G01 card as a sheet |
| 7 | List row "About PetCare" | 0 | 552 | 360 × 56 | rows white with a 1 px `#E0E0E0` divider |  |
| 8 | List row "Log out" (red) | 0 | 624 | 360 × 56 | Red text + logout icon; rows white with a 1 px `#E0E0E0` divider | D10 |

*States / notes under the frame:* Derived screen (useful addition)

#### S23-edit — Profile · edit mode *(variant — same screen ID)*
Frame at **(1840, 5840)**, 360 × 800. Label: "S23 — Profile · edit mode".  
**App bar:** C-01 · `close` + "Edit profile" + text button "Save" · **Bottom nav:** at y 696, **Profile** active (active pill at x 292)

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Avatar circle | 132 | 104 | 96 × 96 | grey `#E0E0E0` box | B02 |
| 2 | Text field "Full name" | 16 | 216 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 3 | Text field "Phone" | 16 | 288 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Text field "Email (read-only, helper "Email can't be changed")" | 16 | 360 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |

*States / notes under the frame:* Save → snackbar "Profile updated"

#### S24 — Settings
Frame at **(2280, 5840)**, 360 × 1320. Label: "S24 — Settings".  
**App bar:** C-01 · ← back, title "Settings" · **Tall frame:** fold line at y 800; gesture bar at y 1296; pinned bar / nav drawn at the frame bottom (y 1216) with the note "pinned — always visible at y 696 on the device"

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Section label "Reminders" | 16 | 96 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 2 | Switch rows: Allow reminders (master) · Feeding · Medication · Grooming · Vaccination · Vet appointments · Daily tasks · Weekly tasks ×8 | 16 | 128 | 328 × 448 | 8 rows of 56: draw one, then duplicate (Ctrl+D) and move down 56; rows white with a 1 px `#E0E0E0` divider |  |
| 3 | Dropdown "Vaccination reminder lead time (3 days)" | 16 | 584 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 4 | Dropdown "Snooze length (10 min)" | 16 | 656 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 5 | Section label "Gestures" | 16 | 736 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 6 | Switch rows: Shake to reset today's checklist (ON) · Vibrate on gestures ×2 | 16 | 768 | 328 × 112 | 2 rows of 56: draw one, then duplicate (Ctrl+D) and move down 56; rows white with a 1 px `#E0E0E0` divider |  |
| 7 | Shake sensitivity: segmented Low · Medium (≈ 2.7 g) · High | 16 | 888 | 328 × 56 | Label + segmented 40; grey `#E0E0E0` box |  |
| 8 | Text button "Show gesture tips again" | 16 | 952 | 240 × 40 | text only, underlined | G01 |
| 9 | Section label "Display" | 16 | 1000 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 10 | Theme: segmented System · Light · Dark | 16 | 1032 | 328 × 56 | grey `#E0E0E0` box |  |
| 11 | Weight unit: segmented kg · lb | 16 | 1096 | 328 × 56 | grey `#E0E0E0` box |  |
| 12 | Section label "About" | 16 | 1160 | 328 × 24 | Text 14 bold; text, black/`#616161` |  |
| 13 | Rows "Version 1.0" · "Privacy (data stored on this phone)" | 16 | 1192 | 328 × 112 | 2 rows of 56; rows white with a 1 px `#E0E0E0` divider |  |

*States / notes under the frame:* "Allow reminders" on without Android permission → D11 · changes save instantly

#### B01 — Quick Add Task (sheet over S06)
Frame at **(2720, 5840)**, 360 × 800. Label: "B01 — Quick Add Task (sheet over S06)".  
**App bar:** none

| # | Component | x | y | w × h | Low-fi build | → |
|---|---|---|---|---|---|---|
| 1 | Scrim over S06 | 0 | 0 | 360 × 800 | Black 32% (low-fi: grey 40%); fill `#9E9E9E`, opacity 40% |  |
| 2 | Sheet | 0 | 288 | 360 × 512 | Top corners rounded 28; white, arc 28 (top corners) |  |
| 3 | Drag handle | 164 | 300 | 32 × 4 | grey `#E0E0E0` box |  |
| 4 | Title "Quick add task" | 16 | 320 | 328 × 32 | Text 22; text, black/`#616161` |  |
| 5 | Dropdown "Pet *" | 16 | 368 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 6 | Text field "Task name *" | 16 | 440 | 328 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 7 | Dropdown "Category *" | 16 | 512 | 328 × 56 | Outlined field + ▾ at right; white, stroke `#9E9E9E`, arc 4, label text inside (grey) |  |
| 8 | Segmented Daily · Weekly | 16 | 584 | 328 × 40 | grey `#E0E0E0` box |  |
| 9 | Time field "Time *" | 16 | 640 | 156 × 56 | Outlined field, label inside; white, stroke `#9E9E9E`, arc 4, label text inside (grey) | D09 |
| 10 | Helper "Added to Bella's routine" | 188 | 660 | 156 × 20 | Text 12; grey `#E0E0E0` box |  |
| 11 | Text button "Cancel" | 168 | 720 | 80 × 48 | text only, underlined | close |
| 12 | Filled button "Add" | 256 | 720 | 88 × 48 | Rounded pill; fill `#9E9E9E`, white text, `arcSize=50` | snackbar "Task added · View" → S17 |

*States / notes under the frame:* Validation errors (FC6 Q4)

## Step 4 — Self-check, then ask for Review 5

- ☐ 35 frames (24 screens + variants + 2 sheets), each with a correct label and no invented IDs
- ☐ Bottom nav only on S06, S07, S17, S22, S23 (+ their variants), correct active item
- ☐ Margins 16, fields 56 tall, touch targets ≥ 48
- ☐ Every tappable element numbered, with its destination in the list under the frame
- ☐ At least one example each of: empty state (S06, S07), error (S03/S04/S08/S14), loading (S01), success snackbar
- ☐ S17 gesture annotations present
- ☐ Saved, uncompressed

Then tell me **"review page 10"**.
