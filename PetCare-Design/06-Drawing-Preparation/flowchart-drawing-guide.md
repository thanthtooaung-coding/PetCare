# Pages 02–09 — Flowchart Drawing Guide (Phase 4)

> **Exact coordinates:** use `walkthrough-02 … walkthrough-09`. This guide is background and explains why things are drawn this way; **where numbers differ, the walkthrough wins.**

**Sources (labels, logic, step IDs):** `02-Flowcharts/*.md`. This guide tells you **where** to put each shape and **how** to connect them. The source files say **what** each shape contains. Keep both open side by side.

---

## 0. Shared standard for all flowchart pages

### 0.1 Shapes (Flowchart library)

| Code in source tables | Draw.io shape | Size (w × h) | Fill / stroke |
|---|---|---|---|
| OVAL | *Terminator* | 140 × 50 | `#B2EFEC` / `#00696B` |
| RECT | *Process* | 160 × 60 | `#FFFFFF` / `#3F4948` |
| RECT (predefined) | *Predefined Process* | 160 × 60 | `#FFFFFF` / `#00696B` |
| DIAM | *Decision* | 140 × 90 (wide variant 200 × 110 for 4+ exits) | `#F6EBD9` / `#6B5B45` |
| PARA | *Data* | 160 × 60 | `#FFDBC8` / `#9A4600`. Error messages: `#FFDAD6` / `#BA1A1A`. Success snackbars: `#C8E6C9` / `#2E7D32` |
| Note | General → *Note* | as needed | `#FFF8E1` / `#BEC9C8` |
| Jump | *On-page Reference* (circle) | 32 × 32 | white / `#3F4948`, letter inside |

- Text: Roboto **12 pt** inside shapes, at most about 6 words per line and 3 lines. If the source label is longer, shorten it in the shape and put the full sentence in a Note.
- Step ID: 9 pt, `#6F7979`, inside the shape's top-left corner (optional but recommended).
- **Connectors:** orthogonal, rounded, block arrow, 1.5 px `#3F4948`. Labels 11 pt on a white background (*Edit Style → labelBackgroundColor=#FFFFFF*).
- **Decision exits:** "Yes" leaves from the **bottom**, "No" leaves from the **right**. Use the left only for loop-backs. Never leave a decision exit unlabelled.
- **Loops** go back up along the **outer left or right edge**. If a loop would cross more than two shapes, use a pair of jump circles with the same letter.

### 0.2 Grid system used in this guide

Every page uses a column/row grid. **Columns** are given as centre-x values. **Rows** are given as centre-y values: `y = Y0 + row × pitch`. Centre each shape on its (column, row) point. To place it with the *Arrange* panel, set Left = centre-x − w/2 and Top = centre-y − h/2.

Standard: **Y0 = 220** (first row under the header), **pitch = 110** unless a page says otherwise. Process centre at (400, row 3) → Left 320, Top 220 + 330 − 30 = 520.

> Quick method: set the grid to 8, drag shapes roughly into place, then select a column and use *Arrange → Align → Center* and *Arrange → Distribute → Vertically*.

### 0.3 Legend (same on every flowchart page)
Bottom-right, 320 × 220: one small sample of each shape with its meaning (Start/End, Process, Decision, Input/Output, Sub-process (other flowchart), Jump point, Note), plus "Error output" and "Success output" colour samples.

---

## Page 02 — FC1 Main Application Flow

**Source:** `main-application-flow.md`. **Page size: 3000 × 1800** (Part A left, Part B right).
**Title:** "02 — FC1 Main Application Flow".

### Part A grid
Columns: **k0 160 · k1 400 · k2 640 · k3 880 · k4 1120 · k5 1360 · k6 1600**. Y0 220, pitch 110.

| Step | Shape | Col | Row | Notes |
|---|---|---|---|---|
| M1 | OVAL | k2 | 0 | |
| M2 | RECT | k2 | 1 | |
| M3 | DIAM | k2 | 2 | Yes ↓ to M7; No → right to M4 |
| M4 | DIAM | k4 | 2 | Yes ↓ then left to M5; No ↓ then right to M6 |
| M5 | PARA | k3 | 3 | |
| M6 | PARA | k5 | 3 | |
| M6b | Predefined | k4 | 4 | M5 and M6 join into its top |
| M7 | RECT | k2 | 5 | M3 Yes comes straight down; M6b comes in from the right |
| M8 | RECT | k2 | 6 | |
| M9 | PARA | k2 | 7 | |
| M10 | PARA | k2 | 8 | |
| M11 | DIAM wide 200 × 110 | k2 | 9 | 7 exits, via a horizontal "bus" line at row 9.6 |
| M16 Quick Add Pet | Predefined | k0 | 10 | Exit label "Quick Add Pet" |
| M12 Pets | Predefined | k1 | 10 | "Pets" |
| M13 Care | Predefined | k2 | 10 | "Care" |
| M14 Alerts | RECT | k3 | 10 | "Alerts" |
| M17 Quick Add Task | RECT | k4 | 10 | "Quick Add Task" |
| M15 Profile | RECT | k5 | 10 | "Profile" |
| M20 | RECT | k6 | 10 | "Back/Home" |
| M15a | DIAM | k5 | 11 | Yes ↓ M15b; No → left to M18 |
| M22 | OVAL | k6 | 11 | |
| M18 | DIAM | k2 | 12 | M16, M12, M13, M14 and M17 drop to a collector line at row 11.5, then into M18's top |
| M15b | Predefined | k5 | 12 | |
| M21 | OVAL | k5 | 13 | |

**Loops:** M18 **Yes** → jump circle **A** placed left of M18 (x 60), with a matching **A** next to M8 → M8. M18 **No** → jump circle **B** → B next to M10 → M10.
**Box order changed:** the source lists the destinations in a different order. This guide places Quick Add Pet first and Profile last, so the Profile → Logout chain (M15a–M21) has its own clear column on the right with no crossings.

### Part B grid (reminder delivery)
Start x 1900. Columns: **b0 2040 · b1 2280 · b2 2520 · b3 2760**. Y0 220, pitch 110. Put a light container behind Part B titled "Part B — Reminder & notification delivery (all 7 reminder types)".

| Step | Shape | Col | Row | Connections |
|---|---|---|---|---|
| R1 | OVAL | b0 | 0 | |
| R2 | DIAM | b0 | 1 | Yes ↓ (long line straight to R5); No → R3 |
| R3 | PARA | b1 | 1 | ↓ R3a |
| R3a | DIAM | b1 | 2 | Yes ↓ R3b; No → R4 |
| R4 | PARA (error colour) | b2 | 2 | → jump **E** |
| R3b | RECT | b1 | 3 | |
| R3c | DIAM | b1 | 4 | Yes → left to R5; No → right then up to R4 |
| R5 | RECT | b0 | 5 | Attach the "Reminder time rules" Note at b2–b3, rows 4–6, with a dashed line |
| R6 | RECT | b0 | 6 | |
| R7 | RECT | b0 | 7 | |
| R8 | DIAM | b0 | 8 | Yes ↓; No → jump **C** |
| R9 | PARA | b0 | 9 | |
| R10 | DIAM wide | b0 | 10 | 4 exits |
| R11 Tap | RECT | b0 | 11 | ↓ R16 |
| R12 Mark done | RECT | b1 | 11 | ↓ then left to R16 |
| R13 Snooze | RECT | b2 | 11 | Up the right edge (x 2880) to R7 |
| R10 "Dismiss" | — | — | — | Leave from R10's left, go down the left edge (x 1920) into R16 |
| R16 | RECT | b0 | 12 | Jump **C** arrives here (from R8) |
| R17 | OVAL | b0 | 13 | Jump **E** arrives here (from R4) |

---

## Page 03 — FC2 Authentication Flow

**Source:** `authentication-flow.md`. **Page size: 2200 × 1900.** Title "03 — FC2 Authentication Flow".
Shared start centred over Lanes A and B. **Three vertical swimlanes** (*Swimlane* shape, header 32 px).

| Lane | x range | Header fill | Column centres |
|---|---|---|---|
| A — Registration | 60 – 600 | `#B2EFEC` | a0 200 · a1 440 |
| B — Login & Forgot Password *(Forgot Password = Derived)* | 640 – 1640 | `#F6EBD9` | b0 760 · b1 1000 · b2 1260 · b3 1500 |
| C — Logout *(Derived)* | 1680 – 2120 | `#E8E0F5` | c0 1800 · c1 1990 |

Shared start (above the lanes): **A0** (x 820, row 0) · **A0a** (row 1) · **A0b** (row 2). Create account → down-left to R1. Log in → down to L1. Lanes start at y 500 (header), so the first lane row is **row 4** (y 660).

| Lane A | Col | Row | | Lane B | Col | Row | | Lane B (Forgot) | Col | Row | | Lane C | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| R1 | a0 | 4 | | L1 | b0 | 4 | | F1 | b2 | 6 | | O1 | c0 | 4 |
| R2 | a0 | 5 | | L2 | b0 | 5 | | F2 | b2 | 7 | | O2 | c0 | 5 |
| R2a | a1 | 5 | | L2a | b0 | 6 | | F3 (error) | b3 | 7 | | O3 | c0 | 6 |
| R3 | a0 | 6 | | L3 | b0 | 7 | | F4 | b2 | 8 | | O4 | c0 | 7 |
| R4 | a0 | 7 | | L4 | b0 | 8 | | F5 | b2 | 9 | | O5 | c0 | 8 |
| R5 (error) | a1 | 7 | | L5 (error) | b1 | 8 | | F6 (error) | b3 | 9 | | O7 | c1 | 8 |
| R6 | a0 | 8 | | L6 | b0 | 9 | | F7 | b2 | 10 | | O6 | c0 | 9 |
| R7 (error) | a1 | 8 | | L7 | b0 | 10 | | F8 | b2 | 11 | | | | |
| R8 | a0 | 9 | | L8 | b1 | 10 | | F9 (error) | b3 | 11 | | | | |
| R9 | a0 | 10 | | L8a | b1 | 11 | | F10 | b2 | 12 | | | | |
| R10 (error) | a1 | 10 | | L9 (error) | b1 | 12 | | F11 (success) | b2 | 13 | | | | |
| R11 | a0 | 11 | | L8b (error) | b1 | 13 | | | | | | | | |
| R12 (success) | a0 | 12 | | L10 | b0 | 11 | | | | | | | | |
| R13 | a0 | 13 | | L11 | b0 | 12 | | | | | | | | |

**Connections to watch**
- R2a ⇄ R2: dashed two-headed arrow labelled "show/hide password".
- R5, R7, R10 → R2: up the lane's inside right edge (x 580).
- L2a Yes → right to F1 (horizontal at row 6). L2a No ↓ L3.
- L5, L8b and L9 all return to L2 through jump circle **K**: put one K beside each of them and one K to the right of L2. This avoids three long lines.
- L7 No → L8 (right) · L8 ↓ L8a · L8a **Yes (5+ attempts)** ↓ L9 · L8a **No** → right, then down along x 1110 into L8b's right side.
- F3 → F1, F6 → F4, F9 → F7: up the lane's right edge (x 1620).
- F11 → L1: jump circle **L** (next to F11 and next to L1).
- O4 No → O7 (right).

Put the validation-rules table from the source in a Note under Lane A and Lane B (y 1680).

---

## Page 04 — FC3 Pet Management Flow

**Source:** `pet-management-flow.md`. **Page size: 2000 × 1900.** Title "04 — FC3 Pet Management Flow".
Columns: **k0 160 · k1 400 · k2 640 · k3 880 · k4 1120 · k5 1360 · k6 1600 · k7 1840**. Y0 220, pitch 110.
Optional light containers per operation (titles "Add", "Photo upload", "View", "Edit", "Delete") make CRUD obvious to a marker.

| Top | Col | Row | | Add | Col | Row | | Photo | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|
| P1 | k3 | 0 | | A1 | k0 | 6 | | PH1 | k2 | 7 |
| P2 | k3 | 1 | | A2 | k0 | 7 | | PH2 | k2 | 8 |
| P3 | k3 | 2 | | A3 | k0 | 8 | | PH6 | k3 | 8 |
| P4 | k4 | 2 | | A4 | k0 | 9 | | PH3 | k2 | 9 |
| P5 | k3 | 3 | | A5 | k0 | 10 | | PH5 (error) | k3 | 9 |
| P6 | k3 | 4 | | A6 (error) | k1 | 10 | | PH4 | k2 | 10 |
| P7 (wide) | k3 | 5 | | A7 | k0 | 11 | | | | |
| P99 | k5 | 5 | | A8 | k0 | 12 | | | | |
| | | | | A9 (error) | k1 | 12 | | | | |
| | | | | A10 (success) | k0 | 13 | | | | |

| View | Col | Row | | Sub-flows | Col | Row | | Edit | Col | Row | | Delete | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| V1 | k4 | 6 | | V4 → FC4 | k5 | 8 | | E1 | k6 | 8 | | PD1 | k4 | 9 |
| V2 | k4 | 7 | | V5 → FC5 | k5 | 9 | | E2 | k6 | 9 | | PD2 | k4 | 10 |
| V3 (wide) | k4 | 8 | | V6 → FC4-G | k5 | 10 | | E3 | k6 | 10 | | PD3 | k4 | 11 |
| | | | | V7 → FC6 | k5 | 11 | | E4 | k7 | 10 | | PD4 (success) | k4 | 12 |
| | | | | V8 → FC7 | k5 | 12 | | E5 | k7 | 11 | | | | |
| | | | | | | | | E6 | k6 | 11 | | | | |
| | | | | | | | | E7 | k6 | 12 | | | | |
| | | | | | | | | E8 (error) | k7 | 12 | | | | |
| | | | | | | | | E9 | k6 | 13 | | | | |
| | | | | | | | | E10 (success) | k6 | 14 | | | | |

**Connections**
- P3 No → P4; P4 ↓ then left into P6. P7: Add → down-left to A1 (route along row 5.5), Tap pet → down to V1, Back → right to P99.
- A2 Yes → right to PH1. PH2: Camera/Gallery ↓ PH3, Remove → right PH6, Cancel → jump **F**.
- PH4, PH5 and PH6 → jump **F**. Place **F** circles next to A3 *and* next to E2, with a Note: "Photo sub-flow returns to the form it came from".
- V3 exits: Edit → right to E1; Delete ↓ PD1; the five sub-flows → right to the V4–V8 stack (bus at x 1240); Back → jump **P** → P2.
- V4–V8 return to V2 along one shared line at x 1480, going up.
- A10, E10, E5 (Yes) → jump **V** → V2. PD4 → jump **P**. PD2 No → V2 (up the left side of k4, x 1020).

---

## Page 05 — FC4 Feeding & Grooming Flow

**Source:** `feeding-schedule-flow.md`. **Page size: 2400 × 1900.** Title "05 — FC4 Feeding Schedule & FC4-G Grooming".
Two **containers** side by side, so Feeding and Grooming are separate visual sections:
- **"FC4 — Feeding Schedule"**: x 40–1160, header fill `#B2EFEC`
- **"FC4-G — Grooming"**: x 1220–2360, header fill `#F6EBD9`

Columns — Feeding: **f0 140 · f1 360 · f2 580 · f3 800 · f4 1020**. Grooming: **g0 1340 · g1 1560 · g2 1780 · g3 2000 · g4 2220**. Y0 220, pitch 110.

| FC4 step | Col | Row | | FC4 step | Col | Row | | FC4-G step | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|
| F1 | f2 | 0 | | F17 | f1 | 11 | | GR1 | g2 | 0 |
| F2 | f2 | 1 | | F18 | f0 | 12 | | GR2 | g2 | 1 |
| F3 | f2 | 2 | | F19 | f0 | 13 | | GR3 | g2 | 2 |
| F4 (empty) | f3 | 2 | | F19a (→ FC1-B) | f1 | 13 | | GR4 (empty) | g3 | 2 |
| F5 | f2 | 3 | | F19b (success) | f0 | 14 | | GR5 | g2 | 3 |
| F6 | f2 | 4 | | F30 | f2 | 6 | | GR6 (wide) | g2 | 4 |
| F7 (wide) | f2 | 5 | | F31 | f2 | 7 | | GR99 | g4 | 4 |
| F99 | f4 | 5 | | F32 | f2 | 8 | | GR11 | g0 | 5 |
| F10 | f0 | 6 | | F33 (success) | f2 | 9 | | GR13 | g0 | 6 |
| F20 | f1 | 6 | | F40 | f3 | 6 | | GR14 (error) | g1 | 6 |
| F11 | f0 | 7 | | F42 | f3 | 7 | | GR18 | g0 | 7 |
| F12 | f0 | 8 | | F41 | f4 | 8 | | GR19 (success) | g0 | 8 |
| F13 | f0 | 9 | | F43 | f3 | 8 | | GR30 | g2 | 5 |
| F14 (error) | f1 | 9 | | F44 (success) | f3 | 9 | | GR31 | g2 | 6 |
| F15 | f0 | 10 | | F50 (→ FC7) | f4 | 6 | | GR32 | g2 | 7 |
| F16 (warning) | f1 | 10 | | | | | | GR33 (success) | g2 | 8 |
| | | | | | | | | GR40 | g3 | 5 |
| | | | | | | | | GR41 | g4 | 5 |
| | | | | | | | | GR42 | g3 | 6 |
| | | | | | | | | GR44 (success) | g3 | 7 |

**Key points**
- **F10 and F20 both flow into F11.** This shows that one form (S12) serves add and edit. Do the same visually for GR11 (its label says "Add/Edit").
- F40 and GR40 are the **"prevent double completion"** decisions: give them a 2 px border.
- Returns to F2 / F5 / GR2 / GR5: jump circles labelled **F2**, **F5**, **G2** and **G5**, placed beside each target.
- **Feeding reminder** (F19a) and **grooming reminder** (inside GR18): link to FC1 Part B (*Predefined Process*, or a Note).
- Put the Feeding field rules in a Note in the Feeding container under row 14. Put the "Differences from FC4" table in a Note in the Grooming container under row 9.

---

## Page 06 — FC5 Medical Records Flow

**Source:** `medical-record-flow.md`. **Page size: 1800 × 2050.** Title "06 — FC5 Medical Records Flow".
Columns: **m0 160 · m1 400 · m2 640 · m3 880 · m4 1120 · m5 1360 · m6 1600**. Y0 220, pitch 110.

| Step | Col | Row | | Step | Col | Row | | Step | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|
| MR1 | m3 | 0 | | MR10 | m1 | 6 | | MR19 | m1 | 14 |
| MR2 | m3 | 1 | | MR11 | m1 | 7 | | MR19a (→ FC1-B) | m2 | 14 |
| MR3 | m3 | 2 | | MR12 (wide, 4 exits) | m1 | 8 | | MR19b (success) | m1 | 15 |
| MR4 (empty) | m4 | 2 | | MR13a Vaccination | m0 | 9 | | MR20 | m5 | 6 |
| MR5 | m3 | 3 | | MR13b Medication | m1 | 9 | | MR21 | m5 | 7 |
| MR8 (filter) | m2 | 4 | | MR13c Vet visit | m2 | 9 | | MR22 | m6 | 7 |
| MR6 | m3 | 4 | | MR13d Other | m3 | 9 | | MR30 | m5 | 8 |
| MR7 (wide) | m3 | 5 | | MR14 | m1 | 10 | | MR31 | m5 | 9 |
| MR50 (→ FC7) | m5 | 5 | | MR15 | m1 | 11 | | MR32 | m5 | 10 |
| MR99 | m6 | 5 | | MR16 | m1 | 12 | | MR33 (success) | m5 | 11 |
| | | | | MR17 (error) | m2 | 12 | | | | |
| | | | | MR18 | m1 | 13 | | | | |

**Key points**
- **MR12** is the heart of the chart: one diamond with 4 labelled exits (Vaccination / Medication / Vet visit / Other). The 4 parallelograms sit in one row and merge into MR14.
- Vaccination history = MR7 "Filter" → MR8 → MR5 (label the arrow "Vaccinations filter = vaccination history").
- MR22 → jump **M** → MR14. MR19b and MR33 → jump **A** → MR2.
- Note box "Record types and their fields" at m4–m6, rows 12–15.

---

## Page 07 — FC6 Care Routine & Checklist Flow

**Source:** `care-routine-flow.md`. **Page size: 2500 × 2400.** Title "07 — FC6 Care Routine & Checklist Generation".
**Pitch 100** on this page (it's long). Y0 220. **Four vertical swimlanes:**

| Lane | x range | Header | Columns |
|---|---|---|---|
| A — Create & generate | 40 – 760 | `#B2EFEC` | a0 160 · a1 400 · a2 640 |
| B — View & complete | 800 – 1560 | `#DCEFE0` | b0 920 · b1 1160 · b2 1400 |
| C — Edit & delete routine | 1600 – 2000 | `#F6EBD9` | c0 1700 · c1 1900 |
| D — Quick Add Task | 2040 – 2460 | `#FFDBC8` | d0 2160 · d1 2360 |

| Lane A | Col | Row | | Lane B | Col | Row | | Lane C | Col | Row | | Lane D | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
| C1 | a0 | 1 | | V1 | b0 | 1 | | E1 | c0 | 1 | | Q1 | d0 | 1 |
| C2 | a0 | 2 | | V2 | b0 | 2 | | E2 | c0 | 2 | | Q2 | d0 | 2 |
| C3a | a0 | 3 | | V3 (empty) | b1 | 2 | | E3 | c0 | 3 | | Q3 | d0 | 3 |
| C3b | a1 | 3 | | V4 | b0 | 3 | | E4 | c0 | 4 | | Q4 (error) | d1 | 3 |
| C3 | a0 | 4 | | V99 | b1 | 4 | | E5 (error) | c1 | 4 | | Q5 | d0 | 4 |
| C4 | a0 | 5 | | V5 | b0 | 4 | | E6 | c0 | 5 | | Q6 | d0 | 5 |
| C5 | a0 | 6 | | V6 | b0 | 5 | | E7 (success) | c0 | 6 | | Q7 | d1 | 5 |
| C6 | a0 | 7 | | V8 | b2 | 5 | | X1 | c0 | 8 | | Q8 | d0 | 6 |
| C7 | a0 | 8 | | V7 (wide, 8 exits) | b0 | 6 | | X2 | c0 | 9 | | Q9 (success) | d0 | 7 |
| C8 | a0 | 9 | | V10 | b0 | 7 | | X3 | c0 | 10 | | Q10 | d0 | 8 |
| C9 (error) | a1 | 9 | | V20 (→ S19) | b2 | 7 | | X4 (success) | c0 | 11 | | | | |
| C10 | a0 | 10 | | V12 | b0 | 8 | | | | | | | | |
| C11 | a0 | 11 | | V11 | b1 | 8 | | | | | | | | |
| C12 | a0 | 12 | | V30 (→ FC8) | b2 | 8 | | | | | | | | |
| C13 | a0 | 13 | | V13 | b0 | 9 | | | | | | | | |
| C14 (error) | a1 | 13 | | V40 (→ FC7) | b2 | 9 | | | | | | | | |
| **C15 Personalise** | a0 | 14 | | V14 | b0 | 10 | | | | | | | | |
| **C16 Generate** | a0 | 15 | | V15 (success) | b1 | 10 | | | | | | | | |
| C17 | a0 | 16 | | | | | | | | | | | | |
| C18 | a0 | 17 | | | | | | | | | | | | |
| C19 | a0 | 18 | | | | | | | | | | | | |
| C20 | a0 | 19 | | | | | | | | | | | | |
| C20a (→ FC1-B) | a1 | 19 | | | | | | | | | | | | |
| C21 (success) | a0 | 20 | | | | | | | | | | | | |

**Key points**
- **Task loop:** C11 Yes → up the lane's left edge (x 60) → C6. Attach a Note: "Repeat for each daily / weekly task (supplies, time, notes, optional image)".
- Make **C15 and C16** stand out (2 px border, bold label). Together they are the "Generate personalised checklist" requirement.
- C21 → jump **V1** → V1 (Lane B). C3b → FC3 (Predefined, or a Note).
- V7 exits: Filter → V8; Tick → V10; Tap → V20; Swipe/shake → V30; Share → V40; Edit routine → E1 (arrow right into Lane C); Delete routine → X1; Back → V99. Use a vertical bus line at x 1040.
- V8, V20, V30, V40 → V5: one shared return line up the lane's right edge (x 1540). V14 No → V5 and V15 → V5 also join it.
- V10 Yes → right V11; No ↓ V12; both → V13.
- E7 → jump **V1**. X4 → jump **V1**. X2 No → jump **V5**.

---

## Page 08 — FC7 Task Delegation (SMS) Flow

**Source:** `task-delegation-flow.md`. **Page size: 2200 × 1500.** Title "08 — FC7 Task Delegation (SMS)".
**Two horizontal swimlanes**, so PetCare and Android activities are clearly separated (documentation-review C10):

| Lane | y range | Header (left side, vertical text) | Body fill |
|---|---|---|---|
| **PetCare app** | 160 – 1100 | `#B2EFEC` "PetCare app" | `#FAFCFB` |
| **Android system** | 1120 – 1440 | `#E5E9E8` "Android system (outside PetCare)" | `#F1F4F3` |

Inside the PetCare lane, three light column containers: **Select what to share** (x 100–620), **Choose recipient** (x 660–1200), **Preview & send** (x 1240–2160).
Columns: **s0 220 · s1 460 · s2 780 · s3 1020 · s4 1380 · s5 1620 · s6 1900**. PetCare rows: Y0 220, pitch 100 (rows 0–8). Android rows: **a1 = y 1220, a2 = y 1340**.

| Step | Lane | Col | Row | | Step | Lane | Col | Row |
|---|---|---|---|---|---|---|---|---|
| SM1 | PetCare | s0 | 0 | | SM15 (error) | PetCare | s3 | 4 |
| SM2 | PetCare | s0 | 1 | | SM16 | PetCare | s2 | 5 |
| SM3 | PetCare | s0 | 2 | | SM17 (error) | PetCare | s3 | 5 |
| SM4 | PetCare | s0 | 3 | | SM12a | PetCare | s3 | 7 |
| SM5 | PetCare | s0 | 4 | | SM18 | PetCare | s4 | 0 |
| SM6 | PetCare | s0 | 5 | | SM19 | PetCare | s4 | 1 |
| SM7 | PetCare | s0 | 6 | | SM20 (wide) | PetCare | s4 | 2 |
| SM7a (error) | PetCare | s1 | 6 | | SM21 | PetCare | s5 | 2 |
| SM8 | PetCare | s0 | 7 | | SM22 | PetCare | s4 | 3 |
| SM9 | PetCare | s2 | 0 | | SM22a (error) | PetCare | s5 | 3 |
| SM10 | PetCare | s2 | 1 | | SM25 (dialog) | PetCare | s5 | 6 |
| SM13 | PetCare | s2 | 3 | | SM27 (success) | PetCare | s6 | 6 |
| SM14 | PetCare | s2 | 4 | | SM28 | PetCare | s6 | 7 |
| **SM11 contact picker** | Android | s3 | a1 | | **SM23 open SMS app** | Android | s4 | a1 |
| **SM12 contact chosen?** | Android | s3 | a2 | | **SM24 SMS app available?** | Android | s4 | a2 |
| | | | | | **SM26 user presses Send, returns** | Android | s6 | a1 |

**Connections**
- SM5 No → down along x 330 (just right of the s0 shapes) to SM8. SM7a → SM6 (up-left).
- SM8 → jump **R** → SM9. SM9: Type number ↓ SM10 · Pick contact → down along **x 900** into the Android lane, then right into SM11.
- SM12 Yes → up across the lane boundary into SM12a. SM12 No (cancelled) → jump **R** → SM9.
- SM12a → up along x 1150 → left into SM13. SM10 ↓ SM13.
- SM15 → jump **S8** → SM8. SM17 → jump **R** → SM9. SM16 Yes → jump **G** → SM18.
- SM20: Edit → SM21 → back to SM19; Back → jump **S8**; Send ↓ SM22. SM22 Yes → SM22a → back to SM19.
- SM22 No → down across the boundary into SM23 → SM24. SM24 Yes → right to SM26 → up into SM27 → SM28. SM24 No → up into SM25 → right to SM28.
- Mark every arrow that **crosses the lane boundary** with a small label: "hand-off to Android" or "return to PetCare".
- Draw the **ALT-1 / ALT-2** direct-sending alternative in a dashed box at x 1660–2140, y 900–1080 inside the PetCare lane, titled "Alternative (not used): direct SMS".
- Note "Share types & example messages" in the free space x 660–1200, rows 8–9, or under the Android lane if you enlarge the page.

---

## Page 09 — FC8 Gesture Controls Flow ★ (selected desirable feature)

**Source:** `gesture-control-flow.md` (use its step IDs exactly). **Page size: 1800 × 2250.** Title "09 — FC8 Gesture Controls (Swipe Left · Swipe Right · Shake)". Pitch 100, Y0 220.

### Layout
| Area | Position |
|---|---|
| Legend | x 40, y 160, 320 × 220 |
| Shared start column | centre x 900, rows 0–4 |
| **Note "Gesture design decisions (adjustable)"** | x 1240, y 160, 500 × 420. Content: the source's rule table, retitled per documentation-review C4 |
| Lanes (vertical *Swimlane*, header 40 px) | top y 720, bottom y 2160 |
| Lane A "8A Swipe Left → Delete Task" | x 60 – 580, header `#FFDAD6`, header icon ← |
| Lane B "8B Swipe Right → Complete Task" | x 640 – 1160, header `#B2EFEC`, header icon → |
| Lane C "8C Shake Device → Reset Today's Checklist" | x 1220 – 1740, header `#FFDBC8`, header icon: phone + motion lines |
| Note "Never deleted by reset: CareTask definitions, routines, past completion records, medical records" | under Lane C header, or as a red-bordered Note beside C11 |

Lane columns: **A: a0 220 · a1 440**; **B: b0 800 · b1 1020**; **C: c0 1380 · c1 1600**. Lane rows start at **row 6** (y 820).

### Shared start
| Step | Shape | Position |
|---|---|---|
| GS0 | OVAL | x 900, row 0 |
| GS0a | RECT | row 1 |
| GS0b | DIAM | row 2 · **No ↓** GS0d · **Yes (first visit) ←** GS0c (the right side is taken by the Note, so this decision uses its left exit) |
| GS0c | PARA | x 680, row 2 · then ↓ and right into GS0d's left side |
| GS0d | PARA | row 3 |
| GS0e | DIAM wide | row 4 · three exits via a bus at y 690: "Swipe left" → Lane A top, "Swipe right" → Lane B top, "Shake" → Lane C top |

### Lane placement
| Lane A | Col | Row | | Lane B | Col | Row | | Lane C | Col | Row |
|---|---|---|---|---|---|---|---|---|---|---|
| A1 | a0 | 6 | | B1 | b0 | 6 | | C1 | c0 | 6 |
| A2 | a0 | 7 | | B2 | b0 | 7 | | C2 | c0 | 7 |
| **A3 threshold?** | a0 | 8 | | **B3 threshold?** | b0 | 8 | | **C3 strength?** | c0 | 8 |
| A4 spring back | a1 | 8 | | B4 spring back | b1 | 8 | | **C4 guards?** (enabled, visible, no dialog, cooldown) | c0 | 9 |
| A5 DELETE | a0 | 9 | | B5 COMPLETE | b0 | 9 | | C5 RESET | c0 | 10 |
| A6 dialog D06 | a0 | 10 | | **B6 already completed?** | b0 | 10 | | C6 any completed? | c0 | 11 |
| **A7 confirm?** | a0 | 11 | | B7 blocked feedback | b1 | 10 | | C7 nothing to reset | c1 | 11 |
| A8 cancelled — restore row | a1 | 11 | | B8 set COMPLETED | b0 | 11 | | C8 dialog D07 | c0 | 12 |
| A8a END unchanged | a1 | 12 | | B9 update progress | b0 | 12 | | **C9 confirm?** | c0 | 13 |
| A9 soft delete, keep history | a0 | 12 | | B10 snackbar + Undo | b0 | 13 | | C10 cancelled — keep statuses | c1 | 13 |
| A10 success? | a0 | 13 | | B11 Undo tapped? | b0 | 14 | | C11 today → PENDING | c0 | 14 |
| A11 error | a1 | 13 | | B12 back to PENDING | b1 | 14 | | C12 progress 0% | c0 | 15 |
| A12 refresh | a0 | 14 | | B99 END | b0 | 16 | | C13 snackbar | c0 | 16 |
| A13 snackbar | a0 | 15 | | | | | | C14 cooldown | c0 | 17 |
| A99 END | a0 | 16 | | | | | | C99 END | c0 | 18 |

**Connections**
- A3 / B3 / C3: **Yes ↓**, **No →** (to A4 / B4 / C99 path).
- A4 → A99: down along x 550 (inside Lane A, right of the a1 shapes), entering A99 from the right.
- A7 **Confirm ↓** (label "Delete") to A9 · **Cancel →** A8 ↓ A8a. A11 → up into A8a.
- B6 **Yes → B7**, then down along x 1130 to B99 · **No ↓** B8. B11 Yes → B12 → down along x 1130 to B99 · No ↓ B99 (rows 15–16).
- C3 No, C4 No, C7 and C10: each goes right to a collector line at **x 1710**, down to C99.
- C9 **Confirm ↓** (label "Reset") · **Cancel →** C10.
- Give A7, B6 and C9 a **2 px border**: these are the decisions the brief stresses.
- Optional: a small dialog thumbnail Note beside A6 (D06) and C8 (D07).

### Mapping to the drawing brief's wording (so nothing is missed)
| Brief says | Draw as |
|---|---|
| "Detect gesture → Identify action → Check threshold" | A2 → A3 → A5 (threshold before action, as in the source; see documentation-review C7) |
| "Preserve historical records" (Lane A) | Inside A9's label + a Note "Past completion records kept" |
| "Close dialog → restore task row → keep existing data" | A8 |
| "Restore row and show feedback" (Lane B) | B7 |
| "Check gesture enabled → check cooldown" (Lane C) | C4 (one decision, four conditions listed in its Note) |
| "Preserve existing status" (Lane C) | C10 |

---

## Review 3/4 checklist (flowcharts)
- ☐ Every step ID from the source table is present exactly once
- ☐ One Start per chart (FC8: one shared start), and every path reaches an End or a jump circle
- ☐ Every diamond has 2+ labelled exits
- ☐ Parallelograms only for input/output; rectangles for processes
- ☐ No connector crosses a shape; crossings between connectors use arc hops
- ☐ Error outputs in red, success outputs in green, consistent on every page
- ☐ Legend and page header present
