# Color System — "Lavender & Peach"

Current since the visual quality round of 30 December 2026. It replaces the earlier "Plum & Marigold" palette: the purple identity stays, the strong orange and mint fills gave way to a white-card layout with lavender, cream and peach. Every colour is a role in `values/colors.xml` and `values-night/colors.xml`; layouts and Java code use roles, never hex values.

| Role | Light | Dark | Use |
|---|---|---|---|
| primary | `#6254D9` | `#C6BEFF` | Main buttons, active navigation, selected segment, links, progress |
| primary_container | `#EEEAFE` | `#3A3278` | Summary (hero) cards, vet category |
| secondary_container | `#DCD5FF` | `#4A4380` | Selected chips and tabs, tonal buttons, grooming category |
| tertiary_container | `#FFE1D5` | `#5F3222` | Peach: pet accents, feeding category, "Today" tile |
| success | `#2A7A60` | `#8FD8BC` | Completed status |
| success_container | `#DDF3E9` | `#1F4A3C` | Completed rows, "Done" tile, exercise category |
| warning_container | `#FFEFD6` | `#55401F` | Cream: pending status, information banner, medication category |
| error | `#BC3F4C` | `#FFB3B8` | Errors and every destructive button |
| error_container | `#FCE1E3` | `#6B2430` | Overdue status, swipe-to-delete band |
| background | `#F8F7FC` | `#15131E` | Screen background |
| card | `#FFFFFF` | `#211F2D` | Cards and text fields |
| on_surface | `#252438` | `#E8E5F2` | Main text |
| on_surface_variant | `#5F5C72` | `#BDB9CE` | Secondary text and icons |
| outline | `#8E8BA1` | `#8F8BA3` | Text field borders |
| outline_variant | `#DEDAEA` | `#3D3A4E` | Card outlines, dividers |
| surface_container_high | `#ECE9F5` | `#2A2838` | Dialogs, search fields |
| inverse_surface | `#322F45` | `#E8E5F2` | Snackbar |
| clay_light | `#FFEDE4` | `#6A4A5E` | Clay gradient, light end |
| clay_dark | `#D9CFFF` | `#443A86` | Clay gradient, dark end |

The values follow the palette suggested in the brief. Four were darkened because the suggested value did not reach 4.5:1 for small text on the app's background or behind white text: success `#31866A` became `#2A7A60`, error `#C94B57` became `#BC3F4C`, warning `#D18A32` became `#8F5A12`, and secondary text `#77748A` became `#5F5C72`.

## Rules

- Purple means "act here" or "you are here". Lavender means "selected". Green means done, cream pending, red overdue or destructive.
- Status is always an icon and a word as well as a colour (`StatusStyle`). Categories always have their own icon (`CategoryStyle`).
- One purple floating button per screen. Red is used only for errors and for deleting.
- The dark theme has its own purple-black surfaces and lighter accents; it is not an inversion of the light one.

The user picks System (default), Light or Dark in Settings > Appearance; the choice is stored in `AppPreferences` (`theme_mode`).

## Contrast (WCAG 2.x formula, computed from the resource files)

| Background / foreground | Light | Dark |
|---|---|---|
| primary / on_primary | 5.54:1 | 6.96:1 |
| primary_container / on_primary_container | 11.08:1 | 8.92:1 |
| secondary_container / on_secondary_container | 10.03:1 | 7.07:1 |
| tertiary_container / on_tertiary_container | 10.01:1 | 8.64:1 |
| success / on_success | 5.18:1 | 7.95:1 |
| success_container / on_success_container | 8.79:1 | 8.05:1 |
| success_container / on_surface_variant | 5.54:1 | 5.23:1 |
| warning_container / on_warning_container | 9.18:1 | 8.11:1 |
| error / on_error | 5.31:1 | 7.43:1 |
| error_container / on_error_container | 8.57:1 | 8.50:1 |
| background / on_surface | 14.19:1 | 14.79:1 |
| background / on_surface_variant | 6.04:1 | 9.61:1 |
| background / primary | 5.20:1 | 10.68:1 |
| background / error | 4.98:1 | 10.83:1 |
| card / on_surface | 15.13:1 | 13.03:1 |
| card / on_surface_variant | 6.44:1 | 8.47:1 |
| primary_container / primary | 4.71:1 | 6.40:1 |
| surface_container_high / on_surface_variant | 5.38:1 | 7.54:1 |
| inverse_surface / inverse_on_surface | 11.66:1 | 10.39:1 |
| inverse_surface / inverse_primary | 7.71:1 | 5.46:1 |
| card / outline | 3.30:1 | 4.92:1 |

Text needs 4.5:1, borders and icons 3:1.
