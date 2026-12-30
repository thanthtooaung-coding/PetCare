# Design System — "Lavender & Peach"

> Current implementation on branch `dev` since 30 December 2026. It refines the earlier "Plum & Marigold" system; the app was not rebuilt.

## Direction

**Soft Modern UI** sets the look, **Material 3 Expressive** supplies the components, and a little **clay** is used for illustrations.

1. **Calm surfaces.** White cards with a hairline outline on a very light lavender background. No heavy shadows, gloss or strong gradients.
2. **One strong colour.** Purple marks the main action and the current place. Everything else is a pale tint.
3. **Status in words.** Icon and label first, colour second.
4. **Hierarchy by size and weight**, in the system font (`typography.md`).
5. **Short motion** that stops when the system animation scale is 0 (`motion-system.md`).

## Shared components

| Component | Style | Notes |
|---|---|---|
| Main / tonal / outlined / text button | `PetCare.Button`, `.Tonal`, `.Outlined`, `.Text` | 16 dp corners, 10 dp while pressed |
| Destructive text button, destructive dialog | `PetCare.Button.Text.Destructive`, `PetCare.Dialog.Destructive` | Red, always after a question |
| Settings row that opens a screen | `PetCare.Button.Row` | Icon and label at the start |
| Segmented control | `PetCare.Button.Segment` | All / Daily / Weekly, This month / All time, theme |
| Text field, dropdown, search | `PetCare.TextField`, `.Dropdown`, `PetCare.SearchField` | White, outlined |
| Card, summary card, tile | `PetCare.Card`, `.Hero`, `.Tile` | The selected card is lavender with a purple outline |
| Filter / action chip | `PetCare.Chip.Filter`, `.Action` | Selected: lavender with a check mark |
| Status label | `StatusStyle` + `PetCare.Status` | Completed, Pending, Overdue, Planned, days left |
| Empty state | `layout_empty.xml` + `EmptyView` | Clay illustration, title, text, one action; scrolls when the space is low |
| Undo message | `BaseActivity.snackbar` | Sits above the bottom navigation |
| Day strip | `DayStrip` | Monday to Sunday; in the weekly view a dot marks a day with tasks |

Spacing uses steps of 4 dp (`values/dimens.xml`); side margins grow at 600 dp and 840 dp.

## Is Material 3 Expressive available in Java + XML?

Verified by unpacking `com.google.android.material:material` **1.14.0** (stable, current at this date) and `1.13.0` (what the app used):

| Capability | 1.13.0 | 1.14.0 | Use in PetCare |
|---|---|---|---|
| `Theme.Material3Expressive.*` (Light/Dark/DayNight/DynamicColors) | no | **yes** | App theme parent |
| `Widget.Material3Expressive.*` Button, IconButton, FAB/Extended FAB (Small/Medium/Large), BottomNavigationView, NavigationRailView, AppBarLayout, CollapsingToolbar | no | **yes** | Used |
| `MaterialButtonGroup`, connected button groups, `MaterialButtonToggleGroup` expressive | no | **yes** | Task filters, frequency pickers |
| Split button | no | yes | Not needed |
| `LoadingIndicator` (morphing shapes) | no | **yes** | All loading states |
| Wavy `LinearProgressIndicator` / `CircularProgressIndicator` | no | **yes** | Dashboard progress, auth progress |
| `FloatingToolbar` / docked toolbar | partial | yes | Not used (bottom nav kept) |
| `ShapeAppearance.Material3.Corner.*Increased`, ExtraExtraLarge | no | **yes** | Shape system |
| Expressive spring motion tokens (`Motion.Material3.Spring.Expressive.*`) | no | **yes** | Motion |
| Emphasized text appearances | no | yes | Typography |
| Shape morphing between arbitrary polygons (Compose `MaterialShapes`) | no | **no (Compose only)** | Replaced by asymmetric corners + `LoadingIndicator` |
| Compose-only: `HorizontalFloatingToolbar`, `ButtonGroup` Compose DSL, `FlexibleBottomAppBar` | — | no XML | Not used |

**Decision:** upgrade to Material **1.14.0** (a Google-published stable artifact; no third-party dependency). Anything Compose-only is approximated with native XML: scalloped pet frames use asymmetric `cut`/`rounded` corners via `ShapeAppearance`, the "shape morph" in loading uses the real `LoadingIndicator`.

## Token files (Android)

`values/colors.xml`, `values-night/colors.xml`, `values/themes.xml`, `values/type.xml`, `values/shapes.xml`, `values/motion.xml`, `values/dimens.xml` (+ `sw600dp`, `sw840dp`).

## Where each document lives

Colors → `color-system.md` · Type → `typography.md` · Shapes → `shape-system.md` · Components → `components.md` · Motion → `motion-system.md` · Nav → `navigation-system.md` · Responsive → `responsive-layouts.md` · A11y → `accessibility.md` · Screens → `screen-specifications.md`.
