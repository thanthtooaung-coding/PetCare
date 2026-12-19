# Material Design 3 Evaluation

This document checks the PetCare design against Material Design 3 (M3). It also records where the installed UI/UX skill's suggestions were **accepted** or **overridden**, and why.

## 1. M3 compliance checklist

| # | M3 principle / component | How PetCare follows it | Status |
|---|---|---|---|
| 1 | **Colour roles** (Primary, Secondary, Tertiary, Surface, Error + containers) | Full role table in `color-palette.md`, built from teal / cream / soft orange. Screens refer to roles, not raw colours. | ✅ |
| 2 | **Dynamic colour** (Android 12+) | Optional. The brand palette is the default; dynamic colour can be a Settings switch later. Not drawn. | ➖ Optional |
| 3 | **Type scale** | Uses M3 styles (Display, Headline, Title, Body, Label) at the official sizes. Roboto. | ✅ |
| 4 | **Shape scale** | Small 8 (chips), Medium 12 (cards), Large 16 (FAB, feature cards), Extra Large 28 (dialogs, sheets), Full (buttons). | ✅ |
| 5 | **Navigation bar** (3–5 destinations) | 5 destinations with an active indicator pill and labels always shown. | ✅ |
| 6 | **Navigation Rail** on medium/expanded widths | Replaces the bottom nav at ≥ 600dp. | ✅ |
| 7 | **Top app bars** | Small app bar on most screens, medium on the Dashboard. Back arrow on child screens. | ✅ |
| 8 | **FAB** | One FAB per screen, only for that screen's main create action (Add pet, Add feeding…). | ✅ |
| 9 | **Buttons hierarchy** | Filled = main action, Tonal = medium, Outlined = secondary, Text = low (Cancel, links). | ✅ |
| 10 | **Text fields** | Outlined fields with floating labels, helper text and error text below the field. | ✅ |
| 11 | **Dialogs** | Title + body + named actions. Destructive action named and in Error colour. | ✅ |
| 12 | **Snackbars** | Brief feedback after every successful save/delete/complete/reset; optional Undo. | ✅ |
| 13 | **Lists & cards** | M3 list item heights (56/72/88). Cards used for grouped summaries. | ✅ |
| 14 | **Chips** | Filter chips for filters and weekdays, input chips for supplies. | ✅ |
| 15 | **Date & time pickers** | M3 modal date picker and time picker (D09). | ✅ |
| 16 | **Touch targets** | Min 48 × 48dp everywhere. | ✅ |
| 17 | **Accessibility** | 4.5:1 text contrast, never colour alone, content descriptions for icons, tap alternatives for every gesture, text scales with sp. | ✅ |
| 18 | **Motion** | Standard easing; swipe follows the finger; 200–300 ms for row removal and snap-back. | ✅ |
| 19 | **Adaptive layouts** | Window size classes: compact (phone), medium, expanded (two-pane list–detail). | ✅ |
| 20 | **Swipe to dismiss on list items** | M3/Android standard for list rows; used only on S17 checklist rows. | ✅ |

## 2. Gesture design vs Material guidance

| Concern | Decision |
|---|---|
| Swipe actions can be hidden — users may not discover them | First-use coach mark (C-41, G01), plus visible tap alternatives (checkbox, overflow → Delete). |
| Swipe conflicts with system back gesture (edge swipe) | Row swipe starts inside the list row, not at the screen edge. The system gesture zone (about 24dp at the left/right edges) stays free. |
| Shake is invisible and can fire by accident | Only active on S17 Today view while the screen is visible. Strength threshold + 3 s cooldown. Always asks for confirmation. Can be turned off in Settings. Also offered as an overflow menu item "Reset today". |
| Destructive swipe | Confirmation dialog before deleting (the brief requires it). |
| Motion sensitivity | If the system "Remove animations" setting is on, rows change instantly with no slide animation. |

## 3. UI/UX skill (`ui-ux-pro-max`) — accepted vs overridden

I ran the installed skill's design-system and UX searches. Its automatic style result was aimed at web landing pages and clashed with the brief, so the brief wins.

| Skill suggestion | Decision | Reason |
|---|---|---|
| Orange `#F97316` as primary colour | **Overridden** | Brief requires soft teal/green primary. Orange is kept as the **accent** (Tertiary). |
| "Claymorphism" style (chunky 3D, thick borders) | **Overridden** | Not Material Design 3. M3 uses flat tonal surfaces and light elevation. |
| Varela Round / Nunito Sans fonts | **Partly accepted** | Roboto stays the main font (M3/Android default). Nunito is offered as an optional font for headlines only. |
| "Scroll-triggered storytelling" page pattern | **Overridden** | A marketing landing-page pattern, not an app screen pattern. |
| Web checklist (cursor-pointer, hover states, Heroicons/Lucide icons, px breakpoints) | **Overridden** | Android has no hover/cursor; the brief requires Material Symbols; we use dp and window size classes. |
| Text contrast ≥ 4.5:1 | **Accepted** | All text colours checked (see `color-palette.md`). |
| Minimum touch target 44 × 44 px | **Accepted, adapted** | Android/M3 standard is **48 × 48dp**. |
| Immediate feedback / "Confirm successful actions" | **Accepted** | Snackbar after every save, delete, complete and reset. |
| Visible labels; error next to the field | **Accepted** | All fields use floating labels; error text under each field. |
| "Undo instead of confirm for reversible actions" | **Partly accepted** | The brief requires a confirmation dialog for swipe-delete and shake-reset, so these stay. **Undo is added** to the snackbar after swipe-right complete (recommended, not required). |
| "Avoid horizontal swipe on main content" | **Clarified** | This warns against whole-screen swipe navigation. Swiping one list row is a standard Android pattern and is the brief's chosen gesture. |

## 4. Remaining M3 risks to watch while drawing

1. Don't put two FABs on one screen.
2. Don't use the soft orange `#FFB37A` for text.
3. Don't show more than 5 items in the bottom nav (Settings stays inside Profile).
4. Don't label dialog buttons "Yes / No". Use the action names ("Delete task" / "Cancel").
5. Keep the icon style consistent: Material Symbols Rounded, 24dp, everywhere.
