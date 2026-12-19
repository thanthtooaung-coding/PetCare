# Pages 10 & 11 — Phone Wireframe Drawing Guide (Phase 5)

> **Exact coordinates:** use `walkthrough-10-low-fidelity-wireframes.md (Part A) and walkthrough-11-high-fidelity-wireframes.md (Part B)`. This guide is background and explains why things are drawn this way; **where numbers differ, the walkthrough wins.**

**Source of truth:** `03-Wireframes/screen-specifications.md` (exact component tables), `screen-inventory.md` (IDs), `04-Design-System/*` (styles).
**Part A** = page 10, low fidelity (grey). **Part B** = page 11, high fidelity (Material Design 3). Draw Part A for all screens, get **Review 5**, then copy the page and restyle it.

---

## 0. Before you start

### 0.1 Frame template (from the Scratchpad)
- **Phone frame:** rectangle **360 × 800**, white, 1 px `#9E9E9E` (low-fi) or `#BEC9C8` (hi-fi), arc 0. Inside it:
  - Status bar 0–24: grey band; low-fi text "9:41 ▲ ■".
  - Gesture bar 776–800: grey band with a centred 108 × 4 pill.
- **Frame label** above the frame, at y = frame top − 32: "S07 — My Pets" (Roboto 16 bold). Variants: "S14 — Add/Edit/View Medical Record · variant A (Add, Vaccination)". Don't use new IDs (documentation-review C8).
- **Tall frames:** when the spec gives a height over 800, make the frame that tall. Draw a dashed red line at y 800 labelled "fold". Keep pinned bars at their visible position: bottom nav at 696, or bottom button bar at 696–776.

### 0.2 Positioning
All x, y below are **relative to the frame's top-left**. Easiest method: group the frame, double-click into the group, and type x/y in the *Arrange* panel. Alternatively, draw at the canvas origin and move the whole group afterwards.

### 0.3 Page 10 layout (frame top-left positions; page 3200 × 6500)

Columns: **x 80 · 520 · 960 · 1400 · 1840 · 2280 · 2720** (360 frame + 80 gap). Section title text (Roboto 24 bold) 80 px above each row.

| Row (top y) | Section title | Frames, left to right |
|---|---|---|
| 200 | Authentication | S01 · S02 · S03 · S04 (h 960) · S05 step 1 · S05 step 2 · S05 step 3 |
| 1400 | Home & Pets | S06 (h 1240) · S07 · S08 (h 1360) · S09 (h 1360) · S10 (h 920) · S06 empty state · S07 empty state |
| 2920 | Pet care management | S11 · S12 · S13 · S14 var A (h 1000) · S14 var B (h 1000) · S14 var C · S15 |
| 4080 | Checklist & delegation | S16 · S17 Today · S17 This week · S18 form (h 1000) · S18 preview · B03 sheet over S18 · S19 (h 1000) |
| 5240 | Alerts, profile, settings | S20 (h 1100) · S21 · S22 · S23 · S23 edit mode · S24 (h 1100) · B01 sheet over S06 |

Page 11 uses the same grid plus a **Row 6 at y 6520: "Dialogs & sheets"**. D01–D12 each sit on a 360 × 480 scrim card (6 per line, two lines), plus B02.

### 0.4 Annotations (layer "Annotations")
To the right of a frame there's only an 80 px gap, so put callouts **inside numbered circles** on the frame (①②③, 20 px, `#9A4600` fill, white number). Write the list under the frame:
"① Filled button 'Log in' → validate → S06".
Every tappable element gets a number and a destination.

---

# PART A — Low fidelity (page 10)

**Low-fi palette:** frame white · surfaces `#F0F0F0` · boxes `#E0E0E0` · buttons `#9E9E9E` fill with white text (primary), or `#9E9E9E` outline (secondary) · text black/`#616161` · images = rectangle with an ×.
**Icons:** a 24 × 24 outlined square with the icon name in 7 pt (e.g. "delete").

### Common bars
| Bar | Spec (relative) |
|---|---|
| Top app bar (C-01) | 0, 24, 360 × 64. ← square at (16, 44). Title at x 72 (Roboto 20). Actions at x 272 and x 320 (24 squares) |
| Medium app bar (C-02) | 0, 24, 360 × 112 |
| Bottom nav (C-03) | 0, 696, 360 × 80. Five 72-wide cells: icon square at cell centre (y 708), label (12 pt) at y 744. Active cell: dark grey pill 64 × 32 behind its icon |
| Bottom action bar | 0, 696, 360 × 80 (top divider). Button 16, 704, 328 × 56 |
| FAB | 288, 624 (with bottom nav) or 288, 704 (without), 56 × 56 |
| Snackbar | 16, 640 (no FAB) or **16, 568 (with FAB)**, 328 × 48 (documentation-review C6) |

---

### S01 — Splash (360 × 800)
- **App bar / nav:** none.
- **Build:** logo placeholder (×) 120, 300, 120 × 120 · text "PetCare" centred y 436 (36 pt) · tagline y 488 (16 pt) · spinner circle 164, 696, 32 × 32.
- **States to note under frame:** loading (default) · error ("Couldn't start PetCare" + "Try again" replaces spinner).
- **Navigation:** auto → S06 / S02 / S03.

### S02 — Welcome (360 × 800)
- **Build:** illustration 40, 88, 280 × 240 · title y 352 · subtitle y 396 (2 grey bars) · 3 feature rows from (32, 468), each 48 tall (icon square + text: "Profiles for every pet", "Personalised care checklists", "Reminders & SMS sharing") · filled button 16, 632, 328 × 56 "Create account" ① · outlined button 16, 704, 328 × 56 "Log in" ②.
- **Navigation:** ① → S04 · ② → S03.

### S03 — Login (360 × 800)
- **App bar:** ← only (to S02).
- **Build:** logo 148, 96, 64 × 64 · "Welcome back" y 176 · subtitle y 216 · email field 16, 256, 328 × 56 (mail icon square at left) · password field 16, 328 (lock left, **eye icon right** ①) · checkbox + "Remember me" 16, 400 · text "Forgot password?" 216, 400 ② · filled "Log in" 16, 464, 328 × 56 ③ · footer "Don't have an account? Sign up" y 544 ④.
- **Show beside it (small copy, optional):** error state with banner at y 248 and fields moved down 64.
- **Navigation:** ① toggle visibility · ② → S05 · ③ → S06 · ④ → S04.

### S04 — Registration (360 × 960, button pinned)
- **App bar:** ← "Create account".
- **Fields** (x 16, w 328, h 56) at y: name 104 · email 176 · phone 248 · password 320 (eye icon) · strength bar 16, 380, 328 × 4 (3 segments) · confirm 400 (eye icon) · security question dropdown 472 · answer 544 · terms checkbox 616 · footer link 680.
- **Pinned:** bottom bar 696 with "Create account" ①.
- **Error example:** draw one field (confirm password) in error state with the message "Passwords do not match".
- **Navigation:** ① → S06 · footer → S03.

### S05 — Forgot Password (3 frames, 360 × 800 each) — *Derived*
- **App bar:** ← "Reset password". Step indicator y 96: "Step N of 3" + 3 segments (active filled).
- **Step 1:** body text y 136 · email field y 184 · button "Continue" 16, 704.
- **Step 2:** question card 16, 136, 328 × 72 · answer field y 224 · "Verify".
- **Step 3:** new password y 136 (eye) + strength bar · confirm y 216 (eye) · "Update password".
- **Navigation:** step 3 success → S03 + snackbar.

### S06 — Home Dashboard (360 × 1240) — bottom nav, **Home active**
- **App bar:** medium, 0, 24, 360 × 112. Avatar circle 304, 36, 40 ① · title "Good morning, Alex" at 16, 88.
- **Build:**
  - date line 16, 136
  - progress card 16, 168, 328 × 112 (ring circle 72 at left + "60%" + "3 of 5 tasks done today" + text button ②)
  - 3 stat cards at (16 / 128 / 240, 296), 104 × 88: "Today 5", "Done 3", "Pending 2" ③
  - tonal buttons "Add pet" 16, 400, 156 × 40 ④ and "Add task" 188, 400 ⑤
  - header "My pets (3)" + "See all" ⑥ at y 456
  - pet cards from 16, 504: 120 × 140, gap 12 (2 full + 1 cut off at the edge + dashed "+ Add" card) ⑦
  - header "Today's tasks" y 660 + "View all"
  - 3 task rows 16, 708 (72 each), checkbox at left
  - header "Upcoming reminders" y 932
  - 3 reminder rows from y 980
- **Pinned:** bottom nav at 696 (draw it at the visible bottom; content continues below the fold line).
- **Navigation:** ① → S23 · ② → S17 · ③ Done/Pending → S17 filtered · ④ → S08 · ⑤ → B01 · ⑥ → S07 · ⑦ → S10 · reminders "See all" → S22.
- **Extra frame — S06 empty state:** keep the app bar and bottom nav. Empty-state block centred: placeholder 120 × 120 at (120, 240), "Welcome to PetCare!", hint, filled "Add pet" button.

### S07 — My Pets (360 × 800) — bottom nav, **Pets active**
- **App bar:** "My Pets" (no back) + sort icon.
- **Build:** search bar 16, 96, 328 × 56 (fully rounded) · chips row 16, 160, 32 tall ("All", "Dogs", "Cats", "Birds", "Other") · 5 pet rows from 0, 208 (72 each: avatar 40 at x 16, name, details, "2 pending" badge, ›) ① · extended FAB "Add pet" 200, 624, 144 × 56 ②.
- **Navigation:** ① → S10 · ② → S08.
- **Extra frame — S07 empty state:** "No pets yet" block + "Add your first pet". No FAB.

### S08 — Add Pet (360 × 1360, bottom bar pinned)
- **App bar:** × "Add pet".
- **Build (x 16, w 328 unless noted):**
  - photo circle 132, 96, 96 ① · "Add photo" y 200
  - label "Basic info" y 248
  - name 280 · type dropdown 352 · breed 424
  - gender label + 3-segment control y 496
  - birth date (calendar icon) 568 · checkbox "Not sure of exact birth date" 632 · age chip "Age: 3 yrs 2 mos" (read-only) 680
  - weight (suffix "kg") 728
  - label "Care details" 800
  - diet (88 tall) 832 · allergies (88, warning icon) 936 · toys 1040 · notes (120, counter) 1112
- **Pinned:** "Save pet" ②.
- **Navigation:** ① → B02 · ② → S10 + snackbar · × → D08 if changed.

### S09 — Edit Pet (360 × 1360)
- **Copy S08**, then change: app bar "← Edit Bella" · fields show values (grey text) · photo shows an image placeholder + 32 edit badge · button "Save changes" · add danger text button "Delete pet" at 16, 1248 ③.
- Put a callout box listing **"Differences from S08"**.
- **Navigation:** ③ → D01 → S07 · back with changes → D08.

### S10 — Pet Details (360 × 920)
- **App bar:** ← "Bella" + edit icon ① + ⋮ ②.
- **Build:**
  - header card 16, 96, 328 × 152 (photo 96 at 32, 124; name; breed; 3 chips)
  - today strip 16, 264, 328 × 64 (text + 4 px bar + ›) ③
  - 4 tiles 160 × 104 at (16, 344), (184, 344), (16, 456), (184, 456): Feeding ④, Medical ⑤, Grooming ⑥, Routines ⑦
  - header "About Bella" y 576
  - 4 info rows 64 tall from y 624 (Allergies row has a warning icon)
- **Navigation:** ① → S09 · ② menu → S20 (share care instructions), D01 (delete), [OPTIONAL] O01/O02 · ③ ⑦ → S17 (Bella) · ④ → S11 · ⑤ → S13 · ⑥ → S15.

### S11 — Feeding Schedule (360 × 800)
- **App bar:** ← "Feeding" / subtitle "Bella" + share icon ①.
- **Build:** allergy banner 16, 96, 328 × 48 · header "Today · 2 of 3 fed" y 160 · 3 feed rows from 16, 208 (time column 56 wide, food + amount, checkbox ② at right; draw one row as done: "Fed at 08:02") · header "All schedules" y 448 · 2 schedule cards 16, 496, 328 × 96 (bell icon, ⋮ ③) · FAB "+" 288, 704 ④.
- **Navigation:** ① → S20 (feeding) · ② mark done / untick · ③ Edit → S12, Delete → D02 · ④ → S12.

### S12 — Add/Edit Feeding (360 × 800)
- **App bar:** × "Add feeding" (edit mode: delete icon → D02).
- **Build:** pet chip 16, 96 "For Bella" · food name y 144 (draw the inline allergy warning text under it) · quantity 16, 216, 200 × 56 + unit dropdown 232, 216, 112 × 56 · label "Feeding times" y 288 · time chips "08:00 ×", "18:00 ×", "+ Add time" y 320 · segmented "Daily | Specific days" y 376 · weekday chips y 432 · reminder switch row y 488 · notes (88 tall) y 560 · pinned "Save" 16, 704.
- **Navigation:** Save → S11 + snackbar (allergy match → warning dialog first).

### S13 — Medical Records (360 × 800)
- **App bar:** ← "Medical records" / "Bella" + ⋮ ①.
- **Build:** chips y 96 (All · Vaccinations · Medications · Vet visits) ② · "Upcoming" card 16, 144, 328 × 112 · month header y 272 · 4 timeline items from y 304 (88 each: dot + vertical line at x 24, date, title, type chip) ③ · FAB 288, 704 ④.
- **Navigation:** ① → S20 (medication) · ② filter (Vaccinations = vaccination history) · ③ → S14 var C · ④ → S14 var A.

### S14 — Add/Edit/View Medical Record (3 frames)
- **Var A (Add, Vaccination), 360 × 1000:** × "Add record" · type chips y 96 (Vaccination selected) · title "Vaccine name" y 144 · date given y 216 · next due date y 288 · batch no. y 360 · vet/clinic y 432 · notes (120) y 504 · reminder row y 640 with the text "Remind me 3 days before and on the due date" · pinned "Save record".
- **Var B (Add, Medication), 360 × 1000:** type = Medication · "Medication name" y 144 · dosage y 216 · times per day segmented (1 2 3 4) y 288 · dose time chips y 352 · start / end date (two half-width fields) y 408 · notes y 480 · reminder row y 616 "Remind me at each dose time".
- **Var C (View), 360 × 800:** ← title "Rabies vaccination" + edit ① + delete ② icons · type chip y 96 · info rows (64 each) from y 136 · reminder status row · notes.
- **Navigation:** Save → S13 · ① → edit mode · ② → D03 → S13.

### S15 — Grooming (360 × 800)
- **App bar:** ← "Grooming" / "Bella".
- **Build:** chips y 96 · header "Due soon" y 144 · 2 cards 16, 192, 328 × 112 (icon 40, title, "Every 2 weeks · Last: 7 Dec", status chip ("Due today" / "Overdue"), tonal "Mark done" ①, ⋮ ②) · header "Later" · 1 card · FAB ③.
- **Navigation:** ① mark done · ② Edit → S16, Delete → D04 · ③ → S16.

### S16 — Add/Edit Grooming Task (360 × 800)
- **App bar:** × "Add grooming task".
- **Build:** 2 × 2 type choice chips 160 × 56 at (16, 96), (184, 96), (16, 160), (184, 160) · title y 232 · "Repeat every" number 120 wide + unit dropdown 200 wide at y 304 · start date y 376 · time y 448 · reminder row y 520 · notes y 592 · (edit mode: "Last done: 7 Dec" y 696 above the bar) · pinned "Save".

### S17 — Care Checklist, Today (360 × 800) — bottom nav, **Care active** — ★ gesture screen
- **App bar:** "Care" + share icon ① + ⋮ ②.
- **Build:**
  - pet chips 16, 92, 40 tall ("All pets" selected, Bella, Max, Luna with avatar circles)
  - segmented "Today | This week" 16, 140, 328 × 40 ③
  - progress header 16, 192: "Sat, 19 Dec" left, "3 of 5 done · 60%" right, bar 16, 244, 328 × 4
  - filter chips y 264: "All (5)", "Pending (2)", "Completed (3)" ④
  - "Morning" header y 304
  - rows from y 336 (72 each), using the sample data R1–R4 from `gesture-interaction-states.md`: checkbox ⑤, title, "07:00 · Exercise · Bella", category icon, ⋮ ⑥. R1 drawn as completed (✓ + strikethrough)
  - extended FAB "New routine" 184, 624, 160 × 56 ⑦
- **Gesture annotations (Annotations layer):** a "←" arrow over a row labelled "Swipe left → delete (D06) · G05–G08" · a "→" arrow labelled "Swipe right → complete · G02–G04, G09" · a small phone with motion lines just outside the frame, labelled "Shake → reset today (D07) · G10–G12".
- **Navigation:** ① → S20 (daily checklist) · ② Reset today → D07, Edit routine → S18, Delete routine → D05, Gesture tips → G01 · ③ week view · ④ filters (pending/completed) · ⑤ complete/untick · ⑥ View → S19, Delete → D06 · ⑦ → S18 · tap row → S19.

### S17 — This week view (360 × 800)
- Same bars. Segment "This week" selected. List grouped by day headers "Mon · 2/4" … each with 2–3 short rows (56 tall, status tick only). Weekly tasks marked with a repeat icon. Note on the frame: "**No swipe / no shake in week view.**"

### S18 — Create/Edit Routine: form (360 × 1000) and preview (360 × 800)
- **Form:**
  - App bar × "New routine"
  - pet dropdown (avatar) y 96 · name y 168 · start date y 240
  - switch row (72 tall) y 312 "Include Bella's schedules"
  - header "Daily tasks (3)" + "Add" ① y 400 · 3 mini-rows (56) from y 448 (icon, name, time, edit ②, ×)
  - header "Weekly tasks (1)" + "Add" y 624 · 1 mini-row y 672
  - notes y 744
  - pinned "Generate checklist" ③
- **Preview:**
  - ← "Preview checklist"
  - banner 16, 96, 328 × 64 "Personalised for Bella…"
  - summary y 176
  - grouped list from y 216 (feeding row with an orange warning "No chicken")
  - bottom bar: outlined "Back to edit" 16, 704, 156 × 56 ④ + filled "Save routine" 188, 704, 156 × 56 ⑤
- **Navigation:** ① ② → B03 · ③ → preview · ④ → form · ⑤ → S17 + snackbar.

### B03 — Add/Edit Care Task (sheet over a dimmed S18 frame)
- Scrim over S18. Sheet 0, 104, 360 × 696, top corners rounded.
- **Build:** handle 164, 112 · title "Add task" y 136 · name y 176 · category dropdown y 248 · segmented Daily/Weekly y 320 · weekday chips y 376 · time y 424 · supplies chips + input y 496 · notes y 576 · "Add image" outlined button y 672 · actions "Cancel" / "Add task" at y 736.

### S19 — Task Details (360 × 1000)
- **App bar:** ← "Task details" + edit ① + ⋮ ②.
- **Build:** status chip y 96 · title y 136 · 4 info rows (64) from y 184 · supplies chips y 448 · notes y 512 · image placeholder 16, 576, 328 × 160 · "Last 7 days" row of 7 circles (24) y 760 · pinned "Mark as completed" ③.
- **Navigation:** ① → B03 · ② Share → S20, Delete → D06 · ③ complete.

### S20 — Task Delegation (360 × 1100)
- **App bar:** ← "Share tasks".
- **Build:** label y 96 · share-type chips (2 rows) y 128–184 ① · pet dropdown y 216 · checklist dropdown + "Today ▾" chip y 288 · header "Select items (3 of 4)" + Select all y 360 · 4 checkbox rows (56) from y 408 · header "Send to" y 648 · name y 696 · phone field y 768 with a **contacts icon button** at the right ② · pinned "Generate message" ③.
- **Navigation:** ② → Android contact picker · ③ → S21.

### S21 — SMS Preview (360 × 800)
- **App bar:** ← "Preview message".
- **Build:** recipient card 16, 96, 328 × 64 ("S" avatar, name, number, "Change" ①) · multi-line message field 16, 176, 328 × 360 (fill with grey text bars) · counter "312 characters · 2 SMS" right-aligned y 544 · info line y 576 · bottom bar: text "Copy" 16, 704, 120 × 56 + filled "Send via SMS" 152, 704, 192 × 56 ②.
- **Navigation:** ① → S20 · ② → Android SMS app → back + snackbar "Message ready in your SMS app".

### S22 — Notifications (360 × 800) — bottom nav, **Alerts active**
- **App bar:** "Alerts" + mark-all-read icon + settings icon ①.
- **Build:** permission banner 16, 96, 328 × 64 ("Reminders are off · Turn on" ②) · chips y 176 · "Today" header y 224 + 2 reminder rows (unread dots) · "Upcoming" header + 3 rows · (an "Earlier" header just below the fold).
- **Navigation:** ① → S24 · ② → D11 · row tap → S11/S13/S15/S17. Note: "No swipe gestures here."

### S23 — Profile (360 × 800) — bottom nav, **Profile active** — *Derived*
- **App bar:** "Profile" + edit icon ①.
- **Build:** avatar 132, 104, 96 · name/email centred y 216 · stats row 16, 288, 328 × 64 · list rows: Personal info (72) y 368 · Settings y 440 ② · Gesture guide y 496 ③ · About y 552 · **Log out** y 624 ④ (draw the text darker, as the future red).
- **Navigation:** ① → edit mode · ② → S24 · ③ → G01 hint · ④ → D10 → S03.
- **Extra frame — edit mode:** app bar × "Edit profile" + "Save" · fields name, phone, email (read-only + helper).

### S24 — Settings (360 × 1100)
- **App bar:** ← "Settings".
- **Build:** section header "Reminders" y 96 · 8 switch rows (56) · 2 dropdown rows · header "Gestures" · "Shake to reset today's checklist" switch · "Shake sensitivity" segmented (Low · Medium · High) · "Vibrate on gestures" switch · text button "Show gesture tips again" · header "Display" · theme segmented · unit segmented · header "About".

### B01 — Quick Add Task (sheet over a dimmed S06)
- Sheet 0, 344, 360 × 456. Handle · "Quick add task" · pet · task name · category · Daily/Weekly · time · helper "Added to Bella's routine" · Cancel / Add.

### Review 5 checklist (low-fi)
- ☐ 24 screens present (S01–S24); variants labelled as variants
- ☐ Bottom nav only on S06, S07, S17, S22, S23, with the correct active item
- ☐ Every tappable element numbered, with its destination written
- ☐ Positions follow the spec (16 dp margins, 56 dp fields, 48 dp targets)
- ☐ At least one empty, one error and one loading/success example shown

---

# PART B — High fidelity (page 11)

1. In the page tab bar, right-click page 10 → **Duplicate**. Rename the copy `11 - High-Fidelity Phone Wireframes` and move it after page 10.
2. Restyle using the table below. **Don't move anything:** layout was approved in Review 5.
3. Replace placeholder text with the sample data (Bella / Max / Luna, the times and amounts from the specs).
4. Add Row 6 (dialogs & sheets).

### B.1 Restyle map

| Low-fi element | Hi-fi style |
|---|---|
| Frame background | `#F8FAF9` |
| App bar | Fill `#F8FAF9`, title Title Large 22 pt `#191C1C`, icons `#3F4948` |
| Primary button | Fill `#00696B`, text white 14 pt medium, fully rounded |
| Secondary button | Outline `#6F7979`, text `#00696B` |
| Tonal button | Fill `#F6EBD9`, text `#2B2116` |
| Danger text | `#BA1A1A` |
| Text field | Outline `#6F7979` 1 px, arc 4, label 12 pt `#3F4948`, value 16 pt `#191C1C` |
| Error field | Outline `#BA1A1A`, message 12 pt `#BA1A1A` |
| Chips | Selected `#F6EBD9` + ✓; unselected outline `#6F7979` |
| Cards | Pet/summary cards `#F6EBD9` arc 16; neutral cards `#F1F4F3` arc 12 |
| Progress ring/bar | Track `#E5E9E8`, indicator `#00696B` |
| Bottom nav | Fill `#EBEFEE`; active pill `#B2EFEC`; active icon filled `#002020`; labels 12 pt |
| FAB | `#B2EFEC`, icon `#002020`, arc 16 |
| Completed task row | ✓ `#00696B`, strikethrough `#3F4948`, row tint `#C8E6C9` at 40% |
| Warning text/icon | `#9A4600` on `#FFDBC8` |
| Snackbar | `#2D3131`, text `#EFF1F0`, action `#80D4D6` |
| Images | Real-looking placeholders (Draw.io: insert an image from your own computer, or keep a light illustration placeholder in `#B2EFEC`) |
| Icons | Material Symbols Rounded, 24, `#3F4948` (active/primary `#00696B`) |

### B.2 Screen-specific hi-fi notes
- **S01:** background `#00696B`, logo and text white.
- **S02:** cream blob `#F6EBD9` behind the illustration.
- **S06:** progress card `#B2EFEC`. The "All done" variant (optional) uses `#C8E6C9`.
- **S10:** allergies value in `#BA1A1A` with a warning icon.
- **S11 / S12 / S18 preview / S19:** allergy warnings `#9A4600` on `#FFDBC8`.
- **S13:** "Upcoming" card `#FFDBC8`, dates in `#9A4600`.
- **S15:** "Overdue" chip `#FFDAD6` with `#BA1A1A` text; "Due today" chip `#FFDBC8`.
- **S17:** see `gesture-wireframe-drawing-guide.md` for row and swipe styling. Keep the gesture annotations on the Annotations layer.
- **S22:** permission banner `#FFDAD6`; unread dot `#00696B`.
- **S23:** "Log out" row text and icon `#BA1A1A`.

### B.3 Row 6 — Dialogs & sheets (y 6520)
Each dialog: a 360 × 480 card filled black at 32% opacity (scrim) with the C-33 dialog (312 wide, arc 28, `#E5E9E8`) centred. The text comes from the dialog table at the end of `screen-specifications.md`.

| x | Line 1 (y 6520) | Line 2 (y 7080) |
|---|---|---|
| 80 | D01 Delete pet | D07 **Reset today's checklist** (icon restart_alt) |
| 520 | D02 Delete schedule | D08 Discard changes |
| 960 | D03 Delete record | D09 Date picker + Time picker (two small cards) |
| 1400 | D04 Delete grooming task | D10 Log out |
| 1840 | D05 Delete routine | D11 Allow reminders |
| 2280 | D06 **Delete task** (icon delete) | D12 Camera access is off |
| 2720 | B02 Photo source sheet | — |

Destructive buttons ("Delete", "Reset", "Log out", "Discard") are in `#BA1A1A`. "Cancel" / "Keep editing" / "Not now" are in `#00696B`.

### Review 6 checklist (hi-fi)
- ☐ Only palette colours used; no soft orange `#FFB37A` on text
- ☐ Type sizes match the M3 scale; nothing under 12 pt except counters
- ☐ Positions unchanged from low-fi
- ☐ All 12 dialogs present with action-named buttons
- ☐ Icons from one family, 24 dp
