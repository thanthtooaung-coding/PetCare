# Typography

Font: the **system sans-serif** (Roboto / Google Sans on device). No downloadable fonts and no extra dependency; expression comes from *weight, size and contrast* (Expressive's emphasized styles), not from a custom face.

Material 1.14 provides `TextAppearance.Material3.*` plus *Emphasized* variants; the app re-declares the scale in `values/type.xml` so every size/weight/spacing below is explicit.

| Style | Size / line height | Weight | Tracking | Emphasized weight | Use |
|---|---|---|---|---|---|
| Display Large | 57 / 64 sp | 400 | -0.25 | 700 | Not used on phones |
| Display Medium | 45 / 52 | 400 | 0 | 700 | Tablet dashboard greeting |
| Display Small | 36 / 44 | 400 | 0 | 700 | Dashboard progress number ("5/8") |
| Headline Large | 32 / 40 | 400 | 0 | 700 | Dashboard greeting, large collapsing app bar |
| Headline Medium | 28 / 36 | 400 | 0 | 700 | Screen titles, empty-state titles |
| Headline Small | 24 / 32 | 400 | 0 | 700 | Pet name on detail |
| Title Large | 22 / 28 | 400 | 0 | 600 | Section headers, dialog titles |
| Title Medium | 16 / 24 | 500 | 0.15 | 700 | Card titles, task titles |
| Title Small | 14 / 20 | 500 | 0.1 | 700 | List overlines |
| Body Large | 16 / 24 | 400 | 0.5 | | Descriptions, inputs |
| Body Medium | 14 / 20 | 400 | 0.25 | | Secondary text |
| Body Small | 12 / 16 | 400 | 0.4 | | Helper text, timestamps |
| Label Large | 14 / 20 | 500 | 0.1 | 700 | Buttons |
| Label Medium | 12 / 16 | 500 | 0.5 | 700 | Chips, nav labels |
| Label Small | 11 / 16 | 500 | 0.5 | | Badges |

**Hierarchy rules:** one Headline per screen; emphasized (bold) styles only for the primary reading line of a block; numbers that summarise ("5 of 8 done") use Display Small emphasized; body text never below 12 sp.

**Android mapping:** `PetCare.TextAppearance.<Role>` and `PetCare.TextAppearance.<Role>.Emphasized` in `values/type.xml`, wired into the theme through `textAppearanceDisplayLarge` … `textAppearanceLabelSmall`.
