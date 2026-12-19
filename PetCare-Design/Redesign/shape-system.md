# Shape System

Expressive uses *more and bolder* shapes with a clear job each. PetCare uses the M3 corner scale and adds two signature asymmetric shapes.

## Corner scale (`values/shapes.xml`)

| Token | Radius | Notes |
|---|---|---|
| None | 0 dp | |
| ExtraSmall | 4 dp | |
| Small | 8 dp | |
| Medium | 12 dp | |
| Large | 16 dp | |
| LargeIncreased | 20 dp | Expressive |
| ExtraLarge | 28 dp | |
| ExtraLargeIncreased | 32 dp | Expressive |
| ExtraExtraLarge | 48 dp | Expressive |
| Full | 50 % | pills / circles |

## Signature shapes

- **Leaf** — `topStart 40 dp, bottomEnd 40 dp, topEnd 12 dp, bottomStart 12 dp`. Pet photo frames and the "selected pet" avatar. Instantly recognisable as *a pet*.
- **Petal card** — `topStart 32, topEnd 12, bottomEnd 32, bottomStart 12`. Dashboard hero card and routine cards.
- **Cut tag** — `cornerFamily=cut` 8 dp on one corner for the priority tag (HIGH).

## Per component

| Component | Shape |
|---|---|
| Buttons (all sizes) | Full (pill); pressed → Large (the Expressive "shape morph on press") |
| Toggle buttons / button groups | Selected → Full, unselected → Large; connected groups inner 4 dp |
| FAB / Extended FAB | ExtraLarge (28/32) squircle, not a circle |
| Icon buttons | Full; tonal-square variant for toolbar actions (Medium) |
| Cards (list rows) | Large 16; completed rows ExtraLarge |
| Dashboard hero | Petal card |
| Stat tiles | Alternate ExtraLarge / Large / Leaf so adjacent tiles differ |
| Pet photo | Leaf |
| Pet list avatar chips | Full |
| Dialogs | ExtraLarge 28 |
| Bottom sheets | top corners ExtraLargeIncreased 32 |
| Text fields | Filled: top Medium 12 / bottom None; search: Full |
| Chips | Full (selected) / Small (unselected filter) |
| Badges | Full |
| Navigation bar | surfaceContainerHigh, pill active indicator (Full) |
| Navigation rail | indicator Full, rail container Large end corners |
| Progress | wavy linear / circular, rounded caps |
| Snackbar | Large 16 |
| Empty-state illustration frame | Leaf (large) |

Rule: never use the same shape for a card and its inner button; adjacent siblings differ at least in one of corner size or family.
