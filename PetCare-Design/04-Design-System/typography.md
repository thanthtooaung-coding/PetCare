# Typography

## 1. Typeface

| Choice | Font | Why |
|---|---|---|
| **Main (recommended)** | **Roboto** (Android system font) | The M3 default on Android. No extra files, easy to read, and supports many languages. |
| Optional brand touch | **Nunito** for *Display* and *Headline* styles only | Rounded letters feel friendly for a pet app. The installed UI/UX skill suggested a rounded font for pet apps. Body text stays Roboto. |

If unsure, use **Roboto everywhere**. That is fully correct for M3.

## 2. M3 type scale used in PetCare

Sizes are in **sp** (scale-independent pixels, which grow with the user's font-size setting).

| M3 style | Size / line height | Weight | Where it is used |
|---|---|---|---|
| Display Small | 36 / 44 | Regular | Splash app name "PetCare" |
| Headline Medium | 28 / 36 | Regular | Welcome title, Login/Register page title |
| Headline Small | 24 / 32 | Regular | Dashboard greeting "Good morning, Alex", pet name on Pet Details |
| Title Large | 22 / 28 | Regular | Top app bar title |
| Title Medium | 16 / 24 | Medium (500) | Card titles, section headers ("Today's tasks"), dialog title (use Headline Small 24 for dialogs if space allows) |
| Title Small | 14 / 20 | Medium | List item headline when compact, tab labels |
| Body Large | 16 / 24 | Regular | List item headline, input text, main paragraph text |
| Body Medium | 14 / 20 | Regular | List supporting text, dialog body, card descriptions |
| Body Small | 12 / 16 | Regular | Timestamps, helper text under fields, error messages |
| Label Large | 14 / 20 | Medium | Button text, chip text, snackbar action |
| Label Medium | 12 / 16 | Medium | Bottom-nav labels, badges, small chips |
| Label Small | 11 / 16 | Medium | Tiny counters only (e.g. "2/5") |

**Rule:** do not use text smaller than **12 sp** for anything the user must read. Label Small (11 sp) is for counters only.

## 3. Text colour rules

- Main text → On Surface `#191C1C`
- Secondary text, helper text → On Surface Variant `#3F4948`
- Links and text buttons → Primary `#00696B`
- Errors → Error `#BA1A1A`, shown **under the field**, starting with what to fix ("Enter a valid email address")
- Disabled → On Surface at 38% opacity

## 4. Hierarchy example (Dashboard)

```
Headline Small   Good morning, Alex
Body Medium      Saturday, 19 December
Title Medium     Today's progress            ← section header
Display-ish      60%  (Headline Medium inside ring)
Body Medium      3 of 5 tasks done
```

## 5. Draw.io notes

- Draw.io font sizes are in **pt**, but treat 1 pt = 1 sp for these drawings.
- Set *Text → Font* to "Roboto". If it isn't installed, type it in; Draw.io loads Google Fonts by name when online.
- On the design-system page, make a "Type scale" column: each row shows the style name, size and a sample sentence in that style.
- Low-fidelity wireframes: you may use grey bars for body text. Use real text for titles, buttons and labels.
