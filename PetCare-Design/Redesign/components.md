# Components

Every component below is implemented with the **Views-based Material Components 1.14.0** (no Compose). "XML style" is the actual style/class used.

| Component | Expressive treatment | XML implementation |
|---|---|---|
| Filled button | Pill, 56 dp tall (medium size), shape morphs to Large on press, label Label Large emphasized | `Widget.Material3Expressive.Button` |
| Tonal button | secondaryContainer fill; secondary actions | `Widget.Material3Expressive.Button.TonalButton` |
| Outlined / Text button | Cancel, tertiary actions | `…Button.OutlinedButton`, `…Button.TextButton` |
| Icon button | 48 dp, standard / filled / tonal | `Widget.Material3Expressive.Button.IconButton(.Filled/.Tonal)` |
| Button group (routine frequency) | Connected Daily/Weekly buttons | `MaterialButtonToggleGroup` with outlined expressive buttons |
| Extended FAB | Small (56 dp) squircle, secondaryContainer, icon + label | `Widget.Material3Expressive.ExtendedFloatingActionButton.Small` + `backgroundTint` secondaryContainer |
| Card | Filled, no elevation, surfaceContainer, Large corners; hero = Petal | `Widget.Material3.CardView.Filled` + `shapeAppearance` |
| Text field | Filled, helper/error text, leading icon, end icon for passwords | `Widget.Material3.TextInputLayout.FilledBox` |
| Dropdown | Exposed dropdown menu | `…TextInputLayout.FilledBox.ExposedDropdownMenu` |
| Search field | Pill field with leading search icon | `PetCare.SearchField` (FilledBox, 50 % corners, no underline) |
| Chip | Filter chips (task status, weekdays) and assist chips (dashboard quick actions) | `Widget.Material3.Chip.Filter`, `Chip.Assist` |
| Badge | Reserved; not used | n/a |
| Dialog | 28 dp corners (theme `shapeAppearanceCornerExtraLarge`), title, consequence text, destructive text button | `MaterialAlertDialogBuilder` under the Expressive theme |
| Bottom sheet | Pet photo options (choose / remove / cancel) in `BottomSheetDialog`, `layout/sheet_photo.xml`; always expanded so it is fully visible on landscape tablets | `ShapeAppearance.PetCare.Sheet` |
| Navigation bar | Expressive pill indicator, labels always shown | `Widget.Material3Expressive.BottomNavigationView` |
| Navigation rail | Same ids (`nav_bar`), FAB slot on top | `Widget.Material3Expressive.NavigationRailView` |
| App bar | Headline-size title in a 72 dp `MaterialToolbar` on top-level screens, small toolbar with back arrow on child screens; Settings uses a collapsing medium app bar (`CollapsingToolbarLayout`) | `MaterialToolbar` + `titleTextAppearance` HeadlineMedium |
| Progress | Wavy linear (dashboard), wavy circular (day ring) | `Widget.Material3Expressive.LinearProgressIndicator.Wavy`, `…CircularProgressIndicator.Wavy` |
| Loading | Morphing shape loader (replaces spinners) | `LoadingIndicator` (`Widget.Material3.LoadingIndicator.Contained`) |
| Checkbox | Rounded-square, tertiary when checked, animated tick | `Widget.Material3.CompoundButton.CheckBox` |
| Switch | Thumb with check icon | `MaterialSwitch` |
| List item | 72 dp task row: leading category badge, 2-line text, trailing checkbox | Custom `item_task.xml` in a `MaterialCardView` |
| Empty state | Leaf-shaped tonal illustration frame, headline, body, one action | `layout_empty.xml` |
| Snackbar | inverseSurface, Large corners, action in inversePrimary | `Widget.Material3.Snackbar` |
| Stat tile | Alternating shapes, Display Small number + label | `view_stat.xml` |
| Pet avatar | Leaf-shaped photo, initial fallback | `ShapeableImageView` + `ShapeAppearance.PetCare.Leaf` |

## Not available in XML / substitutions

- Compose `MaterialShapes` polygon morphing → replaced by asymmetric-corner shapes and the library `LoadingIndicator`.
- Compose `HorizontalFloatingToolbar` → not used; bottom navigation is retained.
- `SearchBar`/`SearchView` full-screen transitions → a pill `TextInputLayout` is used (stable, testable).
- Collapsing large app bar → implemented on Settings only; other top-level screens keep a fixed 72 dp toolbar with a Headline title (rewriting every screen to CoordinatorLayout was judged not worth the risk).
