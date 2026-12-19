# Responsive Layouts

Material window size classes, using the resource qualifiers the app already has.

| Class | Qualifier | Navigation | Content |
|---|---|---|---|
| Compact (phone) | default | Bottom nav | Single column, 16 dp margins, FAB bottom-end |
| Medium (tablet portrait / BlueStacks 1600×900 @ 240 dpi ≈ 800 dp wide) | `sw600dp` | Navigation rail | Content max width 840 dp centered; dashboard 2 columns; pets grid 2-3 columns |
| Expanded (large tablet) | `sw840dp` | Rail | 24 dp margins; **list-detail** panes for Pets and Tasks (list 360 dp + detail), dashboard 3 columns |

## Per screen behaviour

| Screen | Compact | Medium / Expanded |
|---|---|---|
| Login / Register / Forgot | Full-width form | Centered 480 dp card on a primaryContainer background with the leaf illustration beside it |
| Dashboard | Hero card, 2 × 2 stat tiles, upcoming list, pet carousel | Hero spans 2 columns; tiles in one row; upcoming + pets side by side |
| Pets | 1-column list | 2-column grid (Medium), list + detail pane (Expanded) |
| Pet details | Collapsing header with leaf photo | Photo left, info right |
| Tasks | List + chips + FAB | Same, plus detail/edit pane on Expanded |
| Task / pet / routine forms | Single column | 560 dp centered column, two-column field rows |
| Routines | 1 column | 2-column cards |
| Settings | Grouped list | Centered 600 dp column |
| Dialogs | Width 280–560 dp | Same (never full screen) |

## Margins and spacing

4 dp grid. Gutters 16 dp (compact), 24 dp (medium+). Section gap 24 dp. Card inner padding 16–20 dp. Touch targets ≥ 48 dp.

## Orientation

Landscape phones use the compact layout with the nav rail when width ≥ 600 dp. Forms scroll; no content is clipped.
