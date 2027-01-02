# Components

> The shared styles and their current look are listed in `design-system.md`; radii in `shape-system.md`. Where the table below still says pill, tonal amber or filled field, those two files win.

Every component below is implemented with the **Views-based Material Components 1.14.0** (no Compose). "XML style" is the actual style/class used.

| Component | Expressive treatment | XML implementation |
|---|---|---|
| Filled button | 16 dp corners, 56 dp tall (medium size), shape morphs to Large on press, label Label Large emphasized | `Widget.Material3Expressive.Button` |
| Tonal button | secondaryContainer fill; secondary actions | `Widget.Material3Expressive.Button.TonalButton` |
| Outlined / Text button | Cancel, tertiary actions | `…Button.OutlinedButton`, `…Button.TextButton` |
| Icon button | 48 dp, standard / filled / tonal | `Widget.Material3Expressive.Button.IconButton(.Filled/.Tonal)` |
| Button group (routine frequency) | Connected Daily/Weekly buttons | `MaterialButtonToggleGroup` with outlined expressive buttons |
| Extended FAB | Small (56 dp) squircle, purple with white text, icon + label | `Widget.Material3Expressive.ExtendedFloatingActionButton.Small` + `backgroundTint` secondaryContainer |
| Card | Filled, no elevation, surfaceContainer, Large corners; hero = Petal | `Widget.Material3.CardView.Filled` + `shapeAppearance` |
| Text field | Outlined on white (since 2026-12-30), helper/error text, leading icon, end icon for passwords | `Widget.Material3.TextInputLayout.FilledBox` |
| Dropdown | Exposed dropdown menu | `…TextInputLayout.FilledBox.ExposedDropdownMenu` |
| Search field | Soft grey field with rounded corners and a leading search icon | `PetCare.SearchField` |
| Chip | Filter chips (task status, weekdays) and assist chips (dashboard quick actions) | `Widget.Material3.Chip.Filter`, `Chip.Assist` |
| Badge | Reserved; not used | n/a |
| Dialog | 28 dp corners (theme `shapeAppearanceCornerExtraLarge`), title, consequence text, destructive text button | `MaterialAlertDialogBuilder` under the Expressive theme |
| Bottom sheet | Pet photo and routine image options (choose / remove / cancel) in `BottomSheetDialog`, `layout/sheet_photo.xml`; always expanded so it is fully visible on landscape tablets | `ShapeAppearance.PetCare.Sheet` |
| Navigation bar | Expressive pill indicator, labels always shown | `Widget.Material3Expressive.BottomNavigationView` |
| Navigation rail | Same ids (`nav_bar`), FAB slot on top | `Widget.Material3Expressive.NavigationRailView` |
| App bar | Headline-size title in a 72 dp `MaterialToolbar` on top-level screens, small toolbar with back arrow on child screens; Settings uses a collapsing medium app bar (`CollapsingToolbarLayout`) | `MaterialToolbar` + `titleTextAppearance` HeadlineMedium |
| Progress | Rounded bar on the purple card (Home, Routines); wavy line while a form is saving | `LinearProgressIndicator`, `Widget.Material3Expressive.LinearProgressIndicator.Wavy` |
| Loading | Morphing shape loader (replaces spinners) | `LoadingIndicator` (`Widget.Material3.LoadingIndicator.Contained`) |
| Checkbox | Rounded-square, tertiary when checked, animated tick | `Widget.Material3.CompoundButton.CheckBox` |
| Switch | Thumb with check icon | `MaterialSwitch` |
| List item | 72 dp task row: leading checkbox and category badge, 3-line text (title, pet · category, due), trailing status label | Custom `item_task.xml` in a `MaterialCardView` |
| Empty state | Picture or icon in a soft circle, headline, body, one action | `layout_empty.xml` |
| Snackbar | inverseSurface, Large corners, action in inversePrimary | `Widget.Material3.Snackbar` |
| Stat | Four numbers with labels in one row, thin lines between them | `view_stat.xml` |
| Pet avatar | Leaf-shaped photo, initial fallback | `ShapeableImageView` + `ShapeAppearance.PetCare.Leaf` |

## Not available in XML / substitutions

- Compose `MaterialShapes` polygon morphing → replaced by asymmetric-corner shapes and the library `LoadingIndicator`.
- Compose `HorizontalFloatingToolbar` → not used; bottom navigation is retained.
- `SearchBar`/`SearchView` full-screen transitions → a pill `TextInputLayout` is used (stable, testable).
- Collapsing large app bar → implemented on Settings only; other top-level screens keep a fixed 72 dp toolbar with a Headline title (rewriting every screen to CoordinatorLayout was judged not worth the risk).

## Onboarding components

| Component | Implementation |
|---|---|
| Pager | `ViewPager2` with `OnboardingAdapter`; one `item_onboarding_page.xml` per page (`layout-land` variant: image left, text right) |
| Illustration | `ImageView`, `fitCenter`, never cropped or distorted; decoded from `drawable-nodpi` at native size and wrapped in `RoundedBitmapDrawable` (corner radius 9 % of the width, so the square artwork gets soft corners; the circular artwork is unaffected) |
| Title / description | Headline Medium bold, centred; Body Large in `onSurfaceVariant`, 1.15 line spacing; column capped at 480 dp (640 dp from 600 dp wide) |
| Page indicator | Three `View`s in a `LinearLayout`: 10 dp dots, the current one a 28 dp pill (`bg_onboarding_dot`: `colorPrimary` selected, `colorOutlineVariant` otherwise); the container carries the content description "Page n of 3" |
| Primary button | `PetCare.Button.Large`, fully rounded, 56 dp; "Next" / "Let's Get Started" |
| Skip / login link | `Widget.Material3Expressive.Button.TextButton` |
