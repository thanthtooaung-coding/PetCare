# Page 00 — Design System Drawing Guide (Phase 3)

> **Exact coordinates:** use `walkthrough-00-design-system.md`. This guide is background and explains why things are drawn this way; **where numbers differ, the walkthrough wins.**

**Source of truth:** `04-Design-System/color-palette.md`, `typography.md`, `spacing.md`, `components.md`.
**Page size:** 2400 × 2000 (exact coordinates: `walkthrough-00-design-system.md`, which takes priority over the zone positions below). **Goal:** every reusable piece drawn once, then saved to the Scratchpad.

## 1. Page layout (zones)

```
y 40   Page header (title "00 — PetCare Design System")
y 160  ┌ Zone A: Colour palette (x 40–1040) ──────────┐ ┌ Zone B: Typography (x 1080–1880) ┐
       │ 5 rows of swatches                            │ │ 12 type styles                  │
y 640  └──────────────────────────────────────────────┘ └─────────────────────────────────┘
y 680  ┌ Zone C: Spacing (x 40–520) ┐ ┌ Zone D: Buttons & inputs (x 560–1240) ┐ ┌ Zone E: Cards & lists (x 1280–1880) ┐
y 1000 └────────────────────────────┘ └───────────────────────────────────────┘ └─────────────────────────────────────┘
y 1040 ┌ Zone F: Navigation (bottom nav, rail, app bars) ┐ ┌ Zone G: Feedback (dialog, snackbar, sheet, empty state) ┐
y 1360 └─────────────────────────────────────────────────┘ └──────────────────────────────────────────────────────────┘
```

Draw each zone as a **container** (Basic → rounded rectangle, fill `#FFFFFF`, border `#BEC9C8`, arc 12). Put a zone title at its top-left in Roboto 18 bold.

## 2. Zone A — Colour palette (x 40, y 160)

Swatch = rounded rectangle **80 × 80** (arc 12), border `#BEC9C8`. Under it: role name (Roboto 11 bold) and hex (Roboto 10). Gap between swatches 16 → step 96 px. Row step 152 px.

| Row (y) | Swatches left → right (role · hex) |
|---|---|
| 1 — Primary (y 200) | Primary `#00696B` · On Primary `#FFFFFF` · Primary Container `#B2EFEC` · On Primary Container `#002020` |
| 2 — Secondary / cream (y 352) | Secondary `#6B5B45` · Secondary Container `#F6EBD9` · On Secondary Container `#2B2116` |
| 3 — Accent / orange (y 504) | Tertiary `#9A4600` · Tertiary Container `#FFDBC8` · **Accent `#FFB37A` (label: "indicator only — never text")** · On Tertiary Container `#331200` |
| 4 — Surfaces (x 520, y 200 → second column) | Background/Surface `#F8FAF9` · Surface Container Low `#F1F4F3` · Surface Container `#EBEFEE` · Surface Container High `#E5E9E8` · On Surface `#191C1C` · On Surface Variant `#3F4948` · Outline `#6F7979` · Outline Variant `#BEC9C8` |
| 5 — Status (x 520, y 504) | Error `#BA1A1A` · Error Container `#FFDAD6` · Success `#2E7D32` · Success Container `#C8E6C9` |

Row 4 has 8 swatches. Wrap it into two lines of 4 (y 200 and y 352) in the second column (x 520).

**Contrast labels (recommended):** add a small text under each text colour swatch, e.g. "6.5 : 1 on white ✓". Values are in `color-palette.md` §1.

**Save:** *Diagram → Edit → Custom colours* (or the fill colour picker → *Custom*): add each hex once so the palette is in the colour picker.

## 3. Zone B — Typography (x 1080, y 160)

One row per style, row height 36, from y 200. Columns: style name (x 1100, Roboto 12 `#3F4948`) · size/line (x 1280) · weight (x 1380) · **sample text** set in that style (x 1460).

| Style | Size / line | Weight | Sample |
|---|---|---|---|
| Display Small | 36/44 | Regular | PetCare |
| Headline Medium | 28/36 | Regular | Welcome back |
| Headline Small | 24/32 | Regular | Good morning, Alex |
| Title Large | 22/28 | Regular | Care |
| Title Medium | 16/24 | Medium | Today's tasks |
| Title Small | 14/20 | Medium | Basic info |
| Body Large | 16/24 | Regular | Morning walk |
| Body Medium | 14/20 | Regular | 07:00 · Exercise · Bella |
| Body Small | 12/16 | Regular | Enter a valid email address |
| Label Large | 14/20 | Medium | Save pet |
| Label Medium | 12/16 | Medium | Home |
| Label Small | 11/16 | Medium | 2/5 |

Under the table add a note: "Minimum readable text 12 sp. 1 pt in Draw.io = 1 sp."

## 4. Zone C — Spacing (x 40, y 680)

1. Draw a row of squares sized **4, 8, 12, 16, 24, 32, 40, 48** (filled `#B2EFEC`), bottom-aligned, gap 16, with labels "4", "8"… underneath.
2. Below, draw a **mini phone frame at 50% scale** (180 × 400) showing the zones: status bar 12, app bar 32, content, bottom nav 40, gesture bar 12. Add red guide lines at 8 px from each side (= 16 dp margin) and label "16 dp margin".
3. Note text: "Touch target ≥ 48 × 48 dp · Section gap 24 · Field gap 16 · Card padding 16".

## 5. Zone D — Buttons & inputs (x 560, y 680)

Draw at **real size** (1 px = 1 dp):

| Component | Size | Style |
|---|---|---|
| C-06 Filled button "Save pet" | 120 × 40, arc = full (set *Rounded* + arc 20) | Fill `#00696B`, text white Label Large |
| C-07 Outlined button "Log in" | 120 × 40 | Fill none, border `#6F7979`, text `#00696B` |
| C-08 Text button "Cancel" | 80 × 40 | No fill/border, text `#00696B` |
| C-09 Tonal button "Mark done" | 120 × 40 | Fill `#F6EBD9`, text `#2B2116` |
| C-10 Danger text button "Delete" | 80 × 40 | Text `#BA1A1A` |
| C-11 FAB | 56 × 56, arc 16 | Fill `#B2EFEC`, icon "+" `#002020` |
| C-11 Extended FAB "Add pet" | 144 × 56, arc 16 | Same + label |
| C-13 Text field — 3 states side by side | 280 × 56, arc 4 | **Normal:** border `#6F7979`, label inside · **Focused:** border 2 px `#00696B`, label on border · **Error:** border `#BA1A1A` + message below (12 pt red) "Enter a valid email address" |
| C-13 Password field | 280 × 56 | Trailing eye icon (24) — label "visibility toggle" |
| C-14 Dropdown | 280 × 56 | Trailing ▾ |
| C-16 Switch | 52 × 32 pill | On: track `#00696B`, white knob right · Off: track `#E5E9E8`, outline knob left |
| C-17 Checkbox | 18 × 18 in 48 × 48 dashed touch area | Checked: fill `#00696B` + white ✓ |
| C-18 Filter chip | 80 × 32, arc 8 | Selected: fill `#F6EBD9` + ✓ · Unselected: border `#6F7979` |

## 6. Zone E — Cards & lists (x 1280, y 680)

| Component | Size | Key content |
|---|---|---|
| C-22 Pet card | 120 × 140, arc 16, fill `#F6EBD9` | Avatar circle 56 · "Bella" · "Dog · 3 yrs" |
| C-24 Stat card | 104 × 88, arc 12, fill `#F1F4F3` | "5" (24 pt) · "Today" |
| C-25 Progress card | 328 × 112, arc 16, fill `#B2EFEC` | Ring 72 (two concentric circles; Draw.io: Basic → *Arc* or a donut from Advanced) "60%" · "3 of 5 tasks done today" · "View checklist" |
| C-26 Task row (pending + completed) | 360 × 72 each | Checkbox · title · supporting text · icon · ⋮. Completed: ✓, strikethrough (Text → *Strikethrough*), fill `#C8E6C9` at 40% opacity |
| C-26 Swipe backgrounds | 360 × 72 each | Right: `#B2EFEC` + ✓ icon + "Complete" at left · Left: `#FFDAD6` + 🗑 icon + "Delete" at right |
| C-23 Pet list item | 360 × 72 | Avatar 40 · name · details · › |
| C-29 Reminder item | 360 × 72 | Round icon 40 `#FFDBC8` · title · time · unread dot 8 `#00696B` |

## 7. Zone F — Navigation (x 40, y 1040)

| Component | Size | Detail |
|---|---|---|
| C-01 Top app bar | 360 × 64, fill `#F8FAF9` | ← icon at x 16 · title "Pet details" (22 pt) at x 72 · action icons at x 280 and 320 |
| C-02 Medium app bar | 360 × 112 | Avatar right; large title on line 2 |
| C-03 **Bottom navigation** | 360 × 80, fill `#EBEFEE` | 5 items, each 72 wide: icon 24 at item centre, label 12 pt below. **Active item (Home):** pill 64 × 32 `#B2EFEC` behind the icon. Labels: Home · Pets · Care · Alerts · Profile. Red badge "2" on Alerts |
| C-04 **Navigation Rail** (tablet) | 80 × 600, fill `#EBEFEE` | FAB 56 at top (y +16) · 5 items stacked from y +104, each 56 tall: pill 56 × 32 behind active icon, label below |
| C-05 Segmented button | 328 × 40 | "Today | This week", left segment selected `#F6EBD9` + ✓ |

## 8. Zone G — Feedback (x 960, y 1040)

| Component | Size | Detail |
|---|---|---|
| C-33 Dialog | 312 × 200, arc 28, fill `#E5E9E8` | Icon 24 centred · "Delete task?" (24 pt) · body (14 pt) · buttons right: "Cancel" `#00696B`, "Delete" `#BA1A1A` |
| Scrim sample | 120 × 80 | Black, opacity 32% |
| C-34 Snackbar | 328 × 48, arc 4, fill `#2D3131` | Text `#EFF1F0` "'Breakfast' completed" · action "Undo" `#80D4D6` |
| C-35 Bottom sheet | 360 × 240, top corners arc 28 | Drag handle 32 × 4 `#6F7979` centred at top |
| C-36 Empty state | 280 × 240 | Placeholder 120 × 120 (×) · title · hint · filled button |
| C-37 Loading | — | Spinner circle 48 + 3 skeleton bars (grey rounded rectangles) |
| C-39 Inline banner | 328 × 48, arc 12 | `#FFDAD6` + icon + "Reminders are off" + "Turn on" |
| C-41 Gesture hint card | 328 × 96, arc 16, fill `#F6EBD9` | 3 lines with →, ←, shake icons + "Got it" |

## 9. Save everything to the Scratchpad

For every component: select it (group multi-part ones with Ctrl+G) → click **+** on the Scratchpad title bar. Double-click the new Scratchpad item → *Edit* → give it the C-ID as its title (e.g. "C-03 Bottom nav"). Also add the **phone frame template** (360 × 800, with 24 px status and gesture bars) and the **tablet frame template** (1280 × 800).

## 10. Review 1 checklist (before moving on)
- ☐ All hex values match `color-palette.md`
- ☐ Soft orange `#FFB37A` is never used for text
- ☐ Button heights 40 (56 for full-width form buttons), touch targets ≥ 48
- ☐ Bottom nav labels exactly: Home, Pets, Care, Alerts, Profile
- ☐ All components are in the Scratchpad with C-IDs
