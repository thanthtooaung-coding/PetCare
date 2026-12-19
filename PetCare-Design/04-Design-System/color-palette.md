# Colour Palette (Material Design 3 roles)

Brand direction from the brief: **soft teal/green** primary, **warm cream** secondary, **soft orange** accent, **light neutral** background.

M3 gives every colour a **role** (Primary, On Primary, Primary Container, and so on). Screens should use the role names, not raw hex values. In Draw.io, write the role name next to every swatch on the design-system page.

## 1. Light theme (main design)

| Role | Hex | Use | Text contrast |
|---|---|---|---|
| **Primary** | `#00696B` | Filled buttons, active nav icon, FAB icon, links, progress | 6.5 : 1 on white ✅ |
| On Primary | `#FFFFFF` | Text and icons on Primary | — |
| **Primary Container** | `#B2EFEC` | Active nav indicator pill, selected chips, progress track highlight, swipe-complete background | Primary text on it 5.1 : 1 ✅ |
| On Primary Container | `#002020` | Text on Primary Container | — |
| **Secondary** (warm cream family) | `#6B5B45` | Secondary icons, tonal buttons text | ✅ |
| **Secondary Container** (warm cream) | `#F6EBD9` | Pet cards, dashboard summary cards, welcome banner | — |
| On Secondary Container | `#2B2116` | Text on cream | ✅ |
| **Tertiary** (soft orange, dark tone for text) | `#9A4600` | Orange text such as "Due today" and reminder time labels | 6.4 : 1 on white ✅ |
| **Tertiary Container / Accent** (soft orange) | `#FFDBC8` | Reminder chips, pending badges background | — |
| Accent Soft Orange (indicator only) | `#FFB37A` | Dots, badges, small icons, illustrations. **Never use it for text** (only 1.8 : 1). | ❌ text |
| On Tertiary Container | `#331200` | Text on orange container | ✅ |
| **Background / Surface** | `#F8FAF9` | Screen background | — |
| Surface Container Low | `#F1F4F3` | List rows, input field fill | — |
| Surface Container | `#EBEFEE` | Bottom nav bar, cards on white | — |
| Surface Container High | `#E5E9E8` | Dialogs, bottom sheets | — |
| On Surface | `#191C1C` | Main text | 16 : 1 ✅ |
| On Surface Variant | `#3F4948` | Secondary text, helper text, icons | 9 : 1 ✅ |
| Outline | `#6F7979` | Text-field borders, dividers that must be visible | Borders only (3 : 1 non-text ✅) |
| Outline Variant | `#BEC9C8` | Light dividers, card borders | Decorative |
| **Error** | `#BA1A1A` | Error text, delete buttons, swipe-delete icon | 6.4 : 1 ✅ |
| Error Container | `#FFDAD6` | Swipe-left (delete) background, error banner | — |
| On Error / On Error Container | `#FFFFFF` / `#410002` | Text on error colours | ✅ |
| **Success** (custom) | `#2E7D32` | "Completed" text and ticks | 5.1 : 1 ✅ |
| Success Container (custom) | `#C8E6C9` | Completed row tint, success banner | — |
| Inverse Surface | `#2D3131` | Snackbar background (C-34) | — |
| Inverse On Surface | `#EFF1F0` | Snackbar text | 12 : 1 on Inverse Surface ✅ |
| Inverse Primary | `#80D4D6` | Snackbar action text (e.g. "Undo") | ✅ on Inverse Surface |
| Scrim | `#000000` at 32% | Behind dialogs and bottom sheets | — |

## 2. Dark theme (recommended, not required for drawing)

| Role | Hex |
|---|---|
| Primary | `#80D4D6` |
| On Primary | `#003738` |
| Primary Container | `#004F51` |
| Secondary Container | `#52443A` |
| Tertiary | `#FFB68A` |
| Background / Surface | `#0F1414` |
| On Surface | `#DEE4E3` |
| Error | `#FFB4AB` |

If you have time, draw one dark-mode version of the Dashboard (S06) to show theme support.

## 3. Semantic usage rules

| Meaning | Colour role | Always paired with (never colour alone) |
|---|---|---|
| Completed | Success / Primary | ✓ check icon + "Completed" text or strikethrough |
| Pending | On Surface Variant | Empty checkbox + "Pending" label |
| Due soon / reminder | Tertiary text + Tertiary Container chip | Alarm/bell icon + time |
| Overdue | Error | Warning icon + "Overdue" text |
| Delete / destructive | Error | Delete icon + the word "Delete" |
| Gesture: swipe right (complete) | Primary Container background, Primary icon | `check_circle` icon + "Complete" label |
| Gesture: swipe left (delete) | Error Container background, Error icon | `delete` icon + "Delete" label |
| Gesture: shake reset | Tertiary Container in dialog icon area | `restart_alt` icon + "Reset" |

## 4. Pet-type colour chips (optional)

Light tints so each pet is easy to recognise on lists:
Dog `#DCEFE0` · Cat `#E8E0F5` · Bird `#FFF1C9` · Fish `#D6ECF7` · Rabbit `#F7E1E8` · Other `#ECECEC`. Always show the pet's name too; the tint is decoration only.

## 5. Draw.io: building the palette page

1. Make a rounded rectangle **80 × 80** (Style: rounded, arc size 12). Set *Fill* to the hex value and *Line* to `#BEC9C8`.
2. Under it, add a text box with the role name (bold, 12 pt) and the hex value (11 pt).
3. Place swatches in rows of 6, with a **16 px** gap (grid 8).
4. Put rows in this order: Primary family → Secondary → Tertiary → Surface family → Error/Success.
5. Save each swatch's fill colour as a custom colour: *Edit Style → Fill → Custom colours*, so you can pick it quickly later.

## 6. Diagram-only colours (not part of the app UI)

These appear only in the Draw.io pages, for low-fidelity wireframes and annotations. They aren't app colours.

| Use | Hex |
|---|---|
| Low-fi frame fill / light grey blocks | `#F0F0F0` |
| Low-fi placeholder blocks | `#E0E0E0` |
| Low-fi borders / placeholder icons | `#9E9E9E` |
| Low-fi text | `#616161` |
| Flowchart lane / page background tint | `#FAFCFB` |
| Note boxes (annotations) | `#FFF8E1` |
