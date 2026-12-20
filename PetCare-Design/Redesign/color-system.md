# Color System

Seed colors: Plum `#5E4BD8`, Marigold `#8A5100`, Mint `#006B58`. Roles follow the M3 tonal system and are defined for light and dark. Android resource names are the `snake_case` of each role.

## Light theme

| Role | Hex | On-color | Use |
|---|---|---|---|
| primary | `#5E4BD8` | `#FFFFFF` | Primary buttons, selected nav indicator text, links, checked checkbox |
| primaryContainer | `#E5DEFF` | `#1B0A6B` | Hero header, selected chip, pet card accents |
| secondary | `#8A5100` | `#FFFFFF` | Reminder emphasis, secondary buttons |
| secondaryContainer | `#FFDDB5` | `#2C1600` | FAB, "Due soon" chips, quick-action tiles |
| tertiary | `#006B58` | `#FFFFFF` | Completion states, progress success |
| tertiaryContainer | `#8CF5D6` | `#00201A` | Completed rows, done chips, success tile |
| error | `#BA1A1A` | `#FFFFFF` | Errors, delete |
| errorContainer | `#FFDAD6` | `#410002` | Error banners, swipe-to-delete reveal |
| success | `#1B6D2F` | `#FFFFFF` | Positive feedback beyond completion |
| successContainer | `#A8F5B0` | `#00210A` | Success banners |
| warning | `#7A5900` | `#FFFFFF` | Overdue, offline |
| warningContainer | `#FFDF9E` | `#261A00` | Overdue chip, offline banner |
| background / surface | `#FDF8FF` | `#1C1B20` | Screen backgrounds |
| surfaceContainerLowest | `#FFFFFF` | | Cards on tinted backgrounds |
| surfaceContainerLow | `#F7F2FA` | | List rows |
| surfaceContainer | `#F1ECF4` | | Cards, text fields |
| surfaceContainerHigh | `#EBE6EE` | | Navigation bar, dialogs |
| surfaceContainerHighest | `#E5E1E9` | | Selected rows, search bar |
| onSurfaceVariant | `#48454F` | | Secondary text, icons |
| outline | `#79757F` | | Field borders |
| outlineVariant | `#CAC4D0` | | Dividers |
| inverseSurface | `#313036` | `#F4EFF7` | Snackbars |
| inversePrimary | `#C9BFFF` | | Snackbar action |

## Dark theme

The user picks System (default), Light or Dark in Settings > Appearance; System follows the device. The choice is stored in `AppPreferences` (`theme_mode`).

| Role | Hex | On-color |
|---|---|---|
| primary | `#C9BFFF` | `#2F1AA0` |
| primaryContainer | `#4631BE` | `#E5DEFF` |
| secondary | `#FFB868` | `#4A2800` |
| secondaryContainer | `#693C00` | `#FFDDB5` |
| tertiary | `#6FD8BA` | `#00382D` |
| tertiaryContainer | `#00513F` | `#8CF5D6` |
| error | `#FFB4AB` | `#690005` |
| errorContainer | `#93000A` | `#FFDAD6` |
| success / container | `#8DDB95` / `#00531B` | `#00390F` / `#A8F5B0` |
| warning / container | `#F2C14E` / `#5C4300` | `#3F2E00` / `#FFDF9E` |
| background / surface | `#141318` | `#E5E1E9` |
| surfaceContainerLow / container / high / highest | `#1C1B20` / `#201F25` / `#2B292F` / `#36343A` | |
| onSurfaceVariant | `#CAC4D0` | |
| outline / outlineVariant | `#938F99` / `#48454F` | |
| inverseSurface | `#E5E1E9` | `#313036` |

## Category colors (task categories)

Each category gets one container role so categories are distinguishable without relying on color alone (an icon + label always accompany it):
Feeding → secondaryContainer · Walk → tertiaryContainer · Grooming → primaryContainer · Medication / Vet → errorContainer · Hygiene → surfaceContainerHighest · Other → surfaceContainerHigh.

## Contrast (WCAG)

Body text pairs are ≥ 4.5:1, large text/icons ≥ 3:1. Measured with the WCAG formula; the full table is in `accessibility.md`.
