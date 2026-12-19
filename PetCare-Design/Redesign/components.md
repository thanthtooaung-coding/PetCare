# Components

Every component below is implemented with the **Views-based Material Components 1.14.0** (no Compose). "XML style" is the actual style/class used.

| Component | Expressive treatment | XML implementation |
|---|---|---|
| Filled button | Pill, 56 dp tall (medium size), shape morphs to Large on press, label Label Large emphasized | `Widget.Material3Expressive.Button` |
| Tonal button | secondaryContainer fill; secondary actions | `Widget.Material3Expressive.Button.TonalButton` |
| Outlined / Text button | Cancel, tertiary actions | `…Button.OutlinedButton`, `…Button.TextButton` |
| Icon button | 48 dp, standard / filled / tonal | `Widget.Material3Expressive.Button.IconButton(.Filled/.Tonal)` |
| Button group (filters, frequency, gender) | Connected group, selected item Full, others Large | `MaterialButtonToggleGroup` with `Widget.Material3Expressive.MaterialButtonToggleGroup` |
| FAB | Medium 80 dp squircle, secondaryContainer, label on Extended FAB that collapses on scroll | `Widget.Material3Expressive.FloatingActionButton.Medium`, `ExtendedFloatingActionButton.Medium` |
| Card | Filled, no elevation, surfaceContainer, Large corners; hero = Petal | `Widget.Material3.CardView.Filled` + `shapeAppearance` |
| Text field | Filled, helper/error text, leading icon, end icon for passwords | `Widget.Material3.TextInputLayout.FilledBox` |
| Dropdown | Exposed dropdown menu | `…TextInputLayout.FilledBox.ExposedDropdownMenu` |
| Search field | Pill field in app bar region, clear icon | `TextInputLayout` + pill shape (`SearchBar` in 1.14 is used on tablets only if stable) |
| Chip | Filter / assist / input; Full when selected | `Widget.Material3.Chip.Filter`, `Chip.Assist` |
| Badge | Count on Tasks nav item | `BadgeDrawable` |
| Dialog | ExtraLarge 28, title headline small, destructive text button in error color | `MaterialAlertDialog.Material3Expressive` |
| Bottom sheet | Top corners 32; used for photo source | `BottomSheetDialogFragment` styled `Widget.Material3.BottomSheet` |
| Navigation bar | Expressive pill indicator, labels always shown | `Widget.Material3Expressive.BottomNavigationView` |
| Navigation rail | Same ids (`nav_bar`), FAB slot on top | `Widget.Material3Expressive.NavigationRailView` |
| App bar | Large collapsing (headline) on top-level screens, small on forms | `Widget.Material3Expressive.CollapsingToolbar.Large` / `MaterialToolbar` |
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
