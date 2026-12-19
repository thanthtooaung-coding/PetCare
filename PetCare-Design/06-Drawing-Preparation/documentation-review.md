# Documentation Review (Phase 1)

I re-read all 22 Markdown files under `PetCare-Design/` (folders 01–05) before preparing any drawing guidance. This report lists what is consistent, what needs correcting, and how the drawing guides in this folder handle each issue.

**Status (19 Dec 2026): the §4 edits were approved and applied** to folders 01–05, plus matching consistency edits (marked *(consistency)* in §4). The project scope is unchanged: no screen, flow or feature was removed or added.

---

## 1. Consistency checks that passed

| Check | Result |
|---|---|
| Screen IDs S01–S24 are used the same way in hierarchy, specs, flowcharts and mapping | ✅ |
| Dialog D01–D12, sheet B01–B03 and gesture state G01–G12 IDs match everywhere | ✅ |
| Flowchart step IDs are unique and don't clash with screen/state IDs (SM-, GR-, GS-, PD- prefixes) | ✅ |
| Bottom nav = Home · Pets · Care · Alerts · Profile on S06, S07, S17, S22, S23 only | ✅ |
| Gesture logic is the same in FC8, G01–G12, S17 spec, S24 settings and requirements mapping | ✅ |
| Task definition (CareTask) is kept separate from daily completion (TaskCompletion) | ✅ project-overview §4, DEC-3, DEC-5–DEC-7 |
| Reset never deletes task definitions, routines, history or medical records | ✅ DEC-7, FC8 C11, G11, D07 text |
| SMS = open Android SMS app with pre-filled message; user presses Send | ✅ DEC-11, FC7, S21 |
| G-state sample numbers add up (3/5 → 4/5 → 80%; delete completed → 2/4 → 50%; reset → 0/5) | ✅ |
| Geotagging / Integration with Other Apps not present as desirable features | ✅ |
| Navigation edge list covers every `→ Sxx` destination in the screen specs | ✅ (5 edges added in the last review) |

## 2. Corrections needed

### C1 — Wording around "eight flowcharts"
- **Where:** `02-Flowcharts/flowchart-inventory.md` §1 ("The brief proposed eight flowcharts…").
- **Issue:** this could be read as the lecturer requiring eight flowcharts. The eight are **our proposed breakdown** of the app's processes, not an assignment rule.
- **Correction:** read it as: *"Eight flowcharts are proposed as a sensible breakdown of PetCare's processes. The number isn't an assignment requirement."* The "Minimum set" paragraph in that file is fine as it stands.

### C2 — Explicit core requirements vs functionality derived from the scenario
- **Where:**
  - `01-Project-Overview/feature-inventory.md` (Priority column)
  - `03-Wireframes/screen-inventory.md` (rows S05, S16, S23: "*added (required feature …)*")
  - `05-Validation/design-review.md` §2 rows 1–3 ("F-A07 is a core requirement", "F-A08, F-A09 are core", "F-F01/F-F02 are core")
- **Issue:** the documents mark every feature as CORE. A clearer academic reading separates them into three groups:
  - **Stated core requirements:** pet management, feeding, medical records, grooming, care routine and checklist, SMS delegation, notifications, dashboard, registration and login.
  - **Derived from the scenario:** supporting functions that make those work.
  - **Optional (section J):** the enhancements.
- **Correction:** when presenting, use three labels:

| Label | Meaning | Examples |
|---|---|---|
| **CORE (stated)** | Named requirement areas of the PetCare scenario | Register, login, manage pets, feeding, medical, grooming, routines/checklists, SMS delegation, reminders, dashboard |
| **DERIVED (useful addition)** | Not separately listed as a mandatory item, but needed for a complete, usable app | **Forgot Password (S05), User Profile (S23), Logout (D10)**, Add/Edit Grooming as its own screen (S16), notification permission (D11), discard-changes dialog (D08) |
| **OPTIONAL** | Section J enhancements | Expenses (O01), Gallery (O02) |

### C3 — Forgot Password, User Profile and Logout
- **Where:** same files as C2. Also `05-Validation/requirements-mapping.md` section A, which lists them alongside stated requirements.
- **Correction:** keep the screens and flows (they improve the design), but label them **DERIVED** on the drawings. Don't present them as individually listed mandatory requirements. On the Screen Hierarchy page, give S05 and S23 a small "Derived" tag (see `screen-hierarchy-drawing-guide.md`).

### C4 — Gesture thresholds are design decisions, not assignment rules
- **Where:** `02-Flowcharts/gesture-control-flow.md` ("Gesture rules" note), `03-Wireframes/gesture-interaction-states.md`, `05-Validation/requirements-mapping.md` gesture table, `05-Validation/design-review.md` §3.
- **Issue:** the 50% swipe threshold, the ≈ 2.7 g shake threshold and the 3-second cooldown appear under the heading "rules". They are **our design choices**: values commonly used on Android, adjustable after testing.
- **Correction:** on every drawing, title that note **"Gesture design decisions (adjustable)"**, not "rules". Project-overview DEC-9 already calls them decisions.

### C5 — Selected desirable feature
- **Status:** correct everywhere. Gesture Controls is the only desirable feature. The SMS app and contact picker belong to core requirement H (task delegation). Keep the wording in `design-review.md` §3 last row.

### C6 — Snackbar position on S17 overlaps the Extended FAB
- **Where:** `04-Design-System/spacing.md` (snackbar y ≈ 640), `03-Wireframes/gesture-interaction-states.md` (G04 snackbar at 16, 640).
- **Issue:** on S17 the Extended FAB "New routine" sits at y 624–680, so a snackbar at y 640 would cover it.
- **Correction:** on screens with a FAB, put the snackbar **above the FAB at y = 568** (624 − 8 − 48). Use y = 640 only on screens without a FAB. The gesture and wireframe guides here use y = 568 on S17.

### C7 — Step order in the FC8 Gesture Controls brief vs `gesture-control-flow.md`
- **Issue:** the new drawing brief lists "Identify DELETE action → Check swipe threshold". The source document checks the threshold **first** (A3) and then identifies the action (A5). The source order is more logical, because an action only exists once the threshold is passed. The brief also says *"Use the exact logic and step IDs from gesture-control-flow.md"*.
- **Correction:** draw the **source order** (A1 → A2 → A3 → A5 …). The guide maps each step of the brief onto the source IDs, so nothing in the brief is lost:

| Brief step | Source step |
|---|---|
| Lane A "Preserve historical records" | A9 (in the same box as soft delete; add a Note "history kept") |
| Lane A "Restore task row / Keep existing data" | A8 |
| Lane B "Restore row and show feedback" | B7 |
| Lane B "Snackbar with Undo" | B10–B12 |
| Lane C "Preserve existing status" | C10 |

  The source also adds a **failure branch (A10/A11)** and a **"nothing to reset" branch (C6/C7)**. Keep both.

### C8 — Variant frames are not new screen IDs
- **Where:** `screen-specifications.md` uses S05-1/2/3, S14-A/B/C, S18-P.
- **Correction:** these are **variant frames of one screen**, not new IDs. Label them like "S14 — Add/Edit/View Medical Record (variant A: Add, Vaccination)" so no new screen ID appears to exist.

### C9 — Draw.io page names
- **Where:** `01-Project-Overview/project-overview.md` §6 suggests names like "02 FC Main".
- **Correction:** the names from the new brief replace these:
  - `00 - Design System`
  - `01 - Screen Hierarchy`
  - `02 - Main Application Flow`
  - `03 - Authentication Flow`
  - `04 - Pet Management Flow`
  - `05 - Feeding & Grooming Flow`
  - `06 - Medical Records Flow`
  - `07 - Care Routine & Checklist Flow`
  - `08 - Task Delegation Flow`
  - `09 - Gesture Controls Flow`
  - `10 - Low-Fidelity Wireframes`
  - `11 - High-Fidelity Phone Wireframes`
  - `12 - Tablet Wireframes`
  - `13 - Gesture Interaction States`

  All of them live in **one file, `PetCare-Design.drawio`**. See `page-organisation.md`.

### C10 — PetCare vs Android system activities in FC7
- **Where:** `task-delegation-flow.md` marks SM23–SM26 with a dashed border.
- **Correction (stronger):** the new brief asks for a clear split. Draw FC7 with **two horizontal swimlanes**:
  - **PetCare app**
  - **Android system**, for the contact picker (SM11–SM12) and the SMS app (SM23–SM26)

  See `flowchart-drawing-guide.md`, page 08.

## 3. Missing requirements check

Every requirement area in `requirements-mapping.md` has at least one screen and one flow step. **Nothing core is missing.** Remaining items are presentation issues, all covered above: C2/C3 labelling, C4 wording, C6 snackbar position.

## 4. Source edits — APPLIED

| File | Edit |
|---|---|
| `feature-inventory.md` | Add a "Basis" column: CORE (stated) / DERIVED / OPTIONAL. Mark F-A07, F-A08, F-A09 as DERIVED |
| `screen-inventory.md` | Change "*added (required feature …)*" to "*added (derived — supports …)*" for S05, S23; S16 → "*added (separate form for grooming CRUD)*" |
| `design-review.md` §2 rows 1–3 | Change "is a core requirement" to "is a useful derived function" |
| `flowchart-inventory.md` §1 | Add the sentence from C1 |
| `gesture-control-flow.md`, `gesture-interaction-states.md` | Retitle "Gesture rules" → "Gesture design decisions (adjustable)" |
| `spacing.md`, `gesture-interaction-states.md` | Snackbar at y 568 when a FAB is present |
| *(consistency)* `requirements-mapping.md` §A | Forgot password, Logout and User profile rows tagged *(derived)* |
| *(consistency)* `project-overview.md` §3 | Scope note explaining the DERIVED items |
| *(consistency)* `feature-inventory.md` | F-I08 (notification permission) also marked DERIVED; the "Priority" column renamed "Basis" in every table |
| *(consistency)* `color-palette.md` | Added Inverse Surface `#2D3131`, Inverse On Surface `#EFF1F0` and Inverse Primary `#80D4D6` (already used by C-34 Snackbar). New §6 "Diagram-only colours" for low-fi greys and note fills |
| *(consistency)* `gesture-control-flow.md` A6, `screen-inventory.md` D06 | D06 title aligned to `screen-specifications.md`: "Delete task?" with the task named in the body |
| *(consistency)* `gesture-control-flow.md` B10, `screen-specifications.md` S19 | Snackbar sample changed from "'Morning walk' completed" to "'Breakfast' completed" (Morning walk is already completed in the sample data; G04 completes Breakfast) |
