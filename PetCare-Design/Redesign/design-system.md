# Design System — "Plum & Marigold"

> Proposed/current implementation direction for branch `dev`.

## Principles (from Material 3 Expressive)

1. **Emotion first, usability always.** Pet care is affectionate; the UI is warm and playful, but every control keeps its standard meaning and a ≥ 48 dp target.
2. **Color with purpose.** Violet leads, marigold highlights *action and urgency*, mint means *done/healthy*. Containers (not outlines) separate content.
3. **Shape as meaning.** Different shapes mark different jobs: pill = action, soft-square = content, scalloped/asymmetric "leaf" = pet identity, circle = status.
4. **Size and emphasis for hierarchy.** Large display numbers, emphasized (bolder) titles, big hero headers.
5. **Spring motion.** Springy, short, interruptible; never blocks input.

## Identity

Palette from a violet "plum" (primary), warm "marigold" (secondary, calls to action and reminders) and fresh "mint" (tertiary, completion and health). It deliberately moves away from the old teal/cream/orange.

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
