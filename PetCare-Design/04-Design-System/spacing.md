# Spacing, Grid & Layout

## 1. The 8-point system

Every size, gap and margin is a multiple of **8dp**. The smallest step is **4dp**, used only inside small components such as icon-to-label gaps.

| Token | dp | Typical use |
|---|---|---|
| space-0.5 | 4 | Icon ↔ text inside a chip, badge offset |
| space-1 | 8 | Gap between chips, between a label and its field, between list items in a dense list |
| space-1.5 | 12 | Gap between cards in a grid, padding inside small cards |
| space-2 | 16 | **Screen side margin (phone)**, card inner padding, gap between form fields |
| space-3 | 24 | Gap between page sections, dialog inner padding, **side margin on tablet** |
| space-4 | 32 | Large section breaks, around illustrations in empty states |
| space-5 | 40 | Top spacing on Welcome/Login pages |
| space-6 | 48 | Minimum touch target size, list row min height (one line + icon = 56) |

## 2. Phone frame (compact, 360 × 800dp)

| Zone | Y from | Height | Notes |
|---|---|---|---|
| Status bar | 0 | 24 | Time, battery (system) |
| Top app bar (small) | 24 | 64 | Title + nav icon + actions |
| Content | 88 | 608 | Scrollable. Side margins 16 |
| Bottom navigation bar | 696 | 80 | 5 destinations |
| System navigation (gesture) bar | 776 | 24 | Keep empty |

- **FAB** (56 × 56): x = 288, y = 624, which is 16dp from the right edge and 16dp above the bottom nav.
- **Extended FAB** (height 56, width about 140–170): right-aligned at x = 344 − width, y = 624.
- **Snackbar**: x = 16, width 328, height 48 (one line), bottom edge 8dp above the bottom nav (y = 640) on screens **without** a FAB. On screens **with** a FAB or Extended FAB (e.g. S07, S17), put it 8dp above the FAB: **y = 568** (624 − 8 − 48).
- Screens **without** bottom nav (forms, details, auth) have content from y = 88 to y = 776. Their bottom action button sits at y = 704 (56 tall, 16 margin).

## 3. Tablet frame (expanded, 1280 × 800dp, landscape)

| Zone | Size |
|---|---|
| Status bar | full width × 24 |
| Navigation Rail | 80 wide, left edge, full height under status bar. 5 destinations stacked at the top, FAB at the top of the rail |
| Content area | x 80 → 1280 (1200 wide), side margins 24 |
| Two-pane layout | **List pane 360 wide** (x 104–464) + 24 gap + **detail pane** (x 488–1256) |
| Top app bar | inside each pane, 64 tall |

**Medium tablets (600–839dp, e.g. portrait 800 × 1280):** Navigation Rail + one pane. Two-column card grids, max content width 720.

## 4. Responsive rules (how screens change)

| Screen | Phone (compact) | Tablet (expanded) |
|---|---|---|
| Dashboard S06 | 1 column: greeting, progress card, stats row, pets carousel, tasks, reminders | 2 columns: left (greeting, progress, stats), right (today's tasks, reminders). Pets row across the top. |
| My Pets S07 + Pet Details S10 | Separate screens | **List–detail**: pet list on the left, selected pet details on the right |
| Care Checklist S17 + Task Details S19 | Separate screens | **List–detail**: checklist on the left, task details on the right |
| Forms (S08, S12, S14, S16, S18) | Full screen | Centred column max 640 wide, or a full-screen dialog |
| Dialogs | 280–312 wide | Same (max 560) |
| Bottom nav | Bottom navigation bar | Navigation Rail |

## 5. Component sizes (quick list)

| Component | Size |
|---|---|
| Touch target (any tappable) | **min 48 × 48** |
| Icon | 24 × 24 (inside a 48 target) |
| Filled / outlined button | height 40 (inside a 48 touch area), corner radius 20 (full), horizontal padding 24 |
| Full-width form button | height 56 for the primary action at the bottom of a form (M3 allows 40; 56 is easier to tap) |
| Text field (outlined) | height 56, corner radius 4 |
| List item: 1 line / 2 lines / 3 lines | 56 / 72 / 88 tall |
| Card corner radius | 12 (medium). Large feature cards 16 |
| Chip | height 32, corner radius 8 |
| Top app bar | 64 (small). 112 (medium, with large title) |
| Bottom nav | 80 tall, active indicator pill 64 × 32 |
| Navigation Rail | 80 wide, indicator 56 × 32 |
| FAB | 56 × 56, radius 16 |
| Dialog | radius 28, padding 24 |
| Bottom sheet | top radius 28, drag handle 32 × 4 |
| Avatar (pet) | 40 in lists, 56 on cards, 96 on Pet Details header |

## 6. Draw.io setup

1. Right panel → *Diagram* → **Grid size 8**. Turn on *View → Grid* and *Snap to grid* (on by default).
2. Make a **phone frame template**: rectangle 360 × 800, white fill, `#BEC9C8` 1px line. Add thin 24-tall bands at the top and bottom labelled "status bar" and "system nav". Group it (Ctrl+G) and add it to the Scratchpad.
3. Make a **tablet frame template** the same way at 1280 × 800.
4. Optional: draw light red guide lines at x = 16 and x = 344 (the margins). Put them on a separate layer (*View → Layers*, add a layer named "Guides") so you can hide them before exporting.
