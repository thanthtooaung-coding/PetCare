# Reusable Components

Draw each component **once** on the `00 Design System` page, then copy it into the screens (Draw.io Scratchpad). Component IDs (C-xx) are used in `03-Wireframes/screen-specifications.md`.

Icon names are **Material Symbols (Rounded)**. In Draw.io you can type the icon name as a placeholder label inside a 24 × 24 square, or search the shape panel for a similar icon. In low-fidelity wireframes, an icon is just a 24 × 24 square with an × or the icon name.

---

## Navigation

| ID | Component | Spec | Draw.io drawing hint |
|---|---|---|---|
| C-01 | **Top app bar (small)** | 64 tall, Surface colour. Left: nav icon (`arrow_back` or none on top-level screens). Title: Title Large. Right: up to 2 action icons + `more_vert` overflow. | Rectangle 360 × 64 + three 24 × 24 icon squares + text |
| C-02 | **Top app bar (medium)** | 112 tall. Large title on the second line. Used on Dashboard only. | Rectangle 360 × 112 |
| C-03 | **Bottom navigation bar** | 80 tall, Surface Container fill. 5 items equally spaced (72 wide each): icon 24 + label (Label Medium). The active item has a 64 × 32 Primary Container pill behind its icon, and its icon is filled. Items: `home` Home · `pets` Pets · `checklist` Care · `notifications` Alerts (badge with unread count) · `person` Profile. | Rectangle 360 × 80 + 5 (icon + text) groups. Rounded rectangle 64 × 32 behind the active icon |
| C-04 | **Navigation Rail** (tablet) | 80 wide, same 5 items stacked vertically (each 56 tall + label), FAB at the top. | Rectangle 80 × 776 |
| C-05 | **Tabs / Segmented button** | Segmented button 40 tall, outlined, 2–4 segments, the selected one filled with Secondary Container + check icon. Used for Today / This week, Add / Edit modes, share type. | Rounded rectangle split into segments |

## Actions

| ID | Component | Spec |
|---|---|---|
| C-06 | **Filled button** (primary) | Primary fill, On Primary text, Label Large, height 40 (56 when full-width at the bottom of a form), radius full. One per screen area. |
| C-07 | **Outlined button** (secondary) | 1px Outline border, Primary text. |
| C-08 | **Text button** | No border; Primary text. Used in dialogs ("Cancel") and for links ("Forgot password?"). |
| C-09 | **Tonal button** | Secondary Container fill. For medium-emphasis actions ("Mark as done"). |
| C-10 | **Danger button** | Text button or filled button using Error colour. Used only for delete or reset confirmations. |
| C-11 | **FAB / Extended FAB** | 56 tall, radius 16, Primary Container fill, On Primary Container icon. Extended FAB has icon + label ("Add pet"). |
| C-12 | **Icon button** | 48 × 48 touch area, 24 icon. |

## Inputs

| ID | Component | Spec |
|---|---|---|
| C-13 | **Outlined text field** | 56 tall, radius 4, label inside (floats to the border on focus). Optional leading icon and trailing icon (`visibility` / `visibility_off` for passwords, `contacts` for phone). Helper text below (Body Small). **Error state:** Error-coloured border + label + `error` trailing icon + error message below. |
| C-14 | **Dropdown (exposed menu)** | Same as a text field with a trailing `arrow_drop_down`. Used for pet type, gender, category, recurrence. |
| C-15 | **Date field / Time field** | Text field with a trailing `calendar_today` / `schedule` icon. Tapping opens the M3 Date picker or Time picker dialog (D09). |
| C-16 | **Switch** | 52 × 32. Used for reminders and settings. Label on the left, switch on the right, inside a 56-tall row. |
| C-17 | **Checkbox** | 18 box inside a 48 touch area. |
| C-18 | **Chip — filter** | 32 tall, radius 8. Selected: Secondary Container fill + `check` icon. Used for filters (All / Pending / Completed) and weekday pickers (M T W T F S S). |
| C-19 | **Chip — input** | For supplies ("Leash ×"). Has a trailing close icon. |
| C-20 | **Photo picker circle** | 96 circle, Surface Container fill, `add_a_photo` icon in the centre. After a photo is picked, the photo fills it and a small 32 edit badge sits bottom-right. |
| C-21 | **Search bar** | 56 tall, full radius, `search` leading icon. Used on My Pets. |

## Content

| ID | Component | Spec |
|---|---|---|
| C-22 | **Pet card (compact, dashboard carousel)** | 120 × 140, radius 16, Secondary Container (cream). Avatar 56 at the top, pet name (Title Small), type/age (Body Small). |
| C-23 | **Pet list item** | 72 tall. Avatar 40 · name (Body Large) · "Dog · Golden Retriever · 3 yrs" (Body Medium) · trailing `chevron_right`. |
| C-24 | **Stat card** | 104 × 88, radius 12, Surface Container Low. Big number (Headline Small) + label (Label Medium) + small icon. Used in a row of 3: Today / Done / Pending. |
| C-25 | **Progress card** | Full width, radius 16, Primary Container. Circular progress ring 72 (track Surface, indicator Primary) with "60%" in the centre + text "3 of 5 tasks done" + "View checklist" text button. |
| C-26 | **Task row (checklist item)** — *gesture enabled* | 72 tall (2 lines). Leading checkbox (C-17), task name (Body Large), supporting text "08:00 · Feeding · Bella" (Body Medium), trailing category icon + `more_vert`. **Completed:** checkbox filled, name with strikethrough in On Surface Variant, row tinted Success Container at 40%. **Swipe layers:** behind the row sit two hidden backgrounds — left side Primary Container with `check_circle` + "Complete", right side Error Container with `delete` + "Delete". See `03-Wireframes/gesture-interaction-states.md`. |
| C-27 | **Schedule card** (feeding / grooming) | Radius 12, 2–3 lines: title, details ("200 g · 08:00, 18:00 · Daily"), reminder bell icon (filled when on), tonal "Done" button or check status. Overflow `more_vert` → Edit, Delete. |
| C-28 | **Medical timeline item** | Left: 12 dot + vertical 2px line (Outline Variant). Right: date (Label Medium, Tertiary), title (Body Large), type chip (Vaccination / Medication / Vet visit), notes preview. |
| C-29 | **Reminder list item** | 72 tall. Leading round icon (40, Tertiary Container) with the type icon, title, "Today 18:00 · Bella", trailing time. Unread: bold title + 8 Primary dot. |
| C-30 | **Section header** | Title Medium text + optional trailing text button ("See all"). 48 tall. |
| C-31 | **Info row (key–value)** | Label (Body Small, On Surface Variant) above value (Body Large). Used on Pet Details. |
| C-32 | **Linear progress bar** | 4 tall, full radius, track Surface Container High, indicator Primary. Used in the checklist header. |

## Feedback

| ID | Component | Spec |
|---|---|---|
| C-33 | **Dialog (basic)** | 312 wide, radius 28, Surface Container High, padding 24. Optional icon (24, centred) → Title (Headline Small) → Body (Body Medium) → actions right-aligned (text buttons). **The destructive action uses Error colour and names the action** ("Delete", "Reset", "Log out"), never just "OK". |
| C-34 | **Snackbar** | 328 × 48, radius 4, Inverse Surface `#2D3131`, Inverse On Surface text `#EFF1F0`, optional action in Inverse Primary `#80D4D6` ("Undo"). Shows for 4 s (10 s if it has an action). |
| C-35 | **Bottom sheet (modal)** | Full width, top radius 28, drag handle, Surface Container Low. Used for Quick Add Task (B01), Photo source (B02), Add/Edit care task (B03). |
| C-36 | **Empty state** | Centred: illustration placeholder 120 × 120 (paw/bowl outline), Title Medium message, Body Medium hint, filled button for the first action. |
| C-37 | **Loading state** | Circular progress indicator 48 centred (first load) **or** skeleton placeholders (grey rounded bars in the shape of the content) for lists. |
| C-38 | **Error state (screen-level)** | `error` icon 48, "Something went wrong", reason, "Try again" button. Field-level errors use C-13's error state. |
| C-39 | **Inline banner** | Full width, radius 12, Tertiary Container or Error Container, icon + one line + action. E.g. "Notifications are off — Turn on". |
| C-40 | **Badge** | 6 dot or 16-tall number pill, Error colour, on the bottom-nav Alerts icon. |
| C-41 | **Coach mark / hint card** | Card with `swipe` icon + text "Swipe right to complete · Swipe left to delete · Shake to reset today" + "Got it" button. Shown once on S17. |

---

## Draw.io build order for components

1. Frame templates (phone and tablet) — see `spacing.md`.
2. C-01 top app bar and C-03 bottom nav: the most reused pieces.
3. Buttons C-06 to C-11 (one row).
4. Text fields C-13 to C-15: draw normal, focused and error states side by side.
5. Cards and rows C-22 to C-29.
6. Dialog C-33, snackbar C-34, bottom sheet C-35, empty state C-36.
7. Select each finished component and press **+** in the Scratchpad (left panel). Give it the C-ID as its name (double-click the scratchpad item to edit the title).
