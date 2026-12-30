# Shape System

One radius per job, so a shape says what an element is. Defined in `values/shapes.xml`.

| Shape | Radius | Used for |
|---|---|---|
| Small | 12 dp | Chips, category badges, status labels |
| Control | 16 dp (10 dp while pressed) | Buttons and text fields |
| Row / Tile | 20 dp | Cards, list rows, statistic tiles |
| Petal / Dialog / Sheet | 28 dp (sheets: top corners) | Summary cards, dialogs, bottom sheets |
| Leaf | 28 dp and 12 dp, diagonal | Pet photos only: the signature shape of the app |
| Circle | 50 % | Checked days, profile button, timeline points |

**Depth.** Cards lie flat on the background with a 1 dp outline; only the floating button, dialogs and the Snackbar have a shadow.

**Clay.** The soft clay look is used only where there is a picture: the empty-state illustration (`bg_clay_scene`) and a pet without a photo (`bg_pet_photo`). It is a peach-to-lavender gradient with one soft highlight. Buttons, fields and cards never use it.
