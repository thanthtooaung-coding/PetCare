# Responsive Layouts

Material window size classes, using the resource qualifiers the app already has.

| Class | Qualifier | Navigation | Content |
|---|---|---|---|
| Compact (phone) | default | Bottom nav | Single column, 16 dp margins, FAB bottom-end |
| Medium (tablet / BlueStacks 1600×900 @ 240 dpi ≈ 800 dp wide) | `sw600dp` | Navigation rail | Dashboard in 2 columns; pets and routines in a 2-column grid; forms in a centred column |
| Expanded (large tablet) | `sw840dp` | Rail | Same as Medium with larger side padding (`values-sw840dp/dimens.xml`) |

## Per screen behaviour

| Screen | Compact | Medium / Expanded |
|---|---|---|
| Login / Register / Forgot | Full-width form | Centred form column (`form_side_padding`) |
| Dashboard | Progress card, one row with 4 numbers, My pets, quick actions, checklist, upcoming, recent | Left column: hero + tiles; right column: actions, checklist, upcoming, recent |
| Pets | 1-column list; details open as a separate screen | list-detail: list on the left (2/5), selected pet details on the right (3/5) |
| Pet details | Centred photo, summary, task list | Same, centred column |
| Tasks | List + chips + FAB | Same, wider rows with 48 dp side padding |
| Task / pet / routine forms | Single column | Centred column (`form_side_padding` 120 dp on sw600dp) |
| Routines | 1 column | 2-column grid |
| Settings | Grouped cards | Centred column with side padding |
| Dialogs | Width 280–560 dp | Same (never full screen) |

## Margins and spacing

4 dp grid. Gutters 16 dp (compact), 24 dp (medium+). Section gap 24 dp. Card inner padding 16–20 dp. Touch targets ≥ 48 dp.

## Orientation

Landscape phones use the compact layout with the nav rail when width ≥ 600 dp. Forms scroll; no content is clipped.

## Onboarding

- **Phone portrait:** illustration fills the space between Skip and the title (fitCenter, width capped at 420 dp), then title, description, indicator, button and login link.
- **Landscape and tablets (`layout-land`):** illustration on the left, title and description on the right (scrollable column for short screens); the button and link stay in a centred column of at most 480 dp (640 dp from 600 dp wide), so they never stretch across a tablet.
- System bars and display cutouts are handled with window insets.
