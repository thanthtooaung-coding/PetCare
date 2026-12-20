# Accessibility

## Contrast (measured with the WCAG 2.x formula)

| Pair (background / foreground) | Ratio | Requirement |
|---|---|---|
| primary `#5E4BD8` / on `#FFFFFF` | 6.05:1 | 4.5 ✔ |
| primaryContainer / on | 12.46:1 | ✔ |
| secondary `#8A5100` / white | 6.45:1 | ✔ |
| secondaryContainer / on | 13.31:1 | ✔ |
| tertiary `#006B58` / white | 6.47:1 | ✔ |
| tertiaryContainer / on | 13.22:1 | ✔ |
| error / white | 6.46:1 | ✔ |
| errorContainer / on | 13.26:1 | ✔ |
| success / white | 6.41:1 | ✔ |
| warning / white | 6.45:1 | ✔ |
| warningContainer / on | 13.25:1 | ✔ |
| surface `#FDF8FF` / onSurface | 16.34:1 | ✔ |
| surfaceContainer / onSurfaceVariant | 8.06:1 | ✔ |
| surface / outline `#79757F` | 4.30:1 | 3:1 for UI components ✔ |
| inverseSurface / inverseOnSurface | 11.54:1 | ✔ |
| Dark: primary 6.97, primaryContainer 6.64, secondary 7.72, secondaryContainer 7.24, tertiary 7.61, tertiaryContainer 7.18, error 7.72, errorContainer 7.24, success 7.98, warning 7.81, onSurface 14.33, onSurfaceVariant 9.59, outline 5.84 | all ≥ 5.8:1 | ✔ |

## Rules

- **Touch targets** ≥ 48 × 48 dp (icon buttons 48 dp, nav items 64 dp tall, checkbox rows full width).
- **Never color alone**: category = icon + label + color; status = icon + text; priority = text chip.
- **TalkBack**: every icon-only control has `contentDescription`; list rows are one focus stop with a combined description ("Feed Bella, due 8:00, high priority, not done"); swipe gestures have **button equivalents** (checkbox = complete, overflow = delete, "Reset today" in the Tasks menu), so no function depends on a gesture or on shaking.
- **Reduced motion**: when system *Remove animations* (animator duration scale 0) is on, spring/shape animations are skipped and state changes are instant; completion feedback is still shown as a color/icon change plus Snackbar.
- **Text scaling**: sizes in `sp`; layouts use `wrap_content` heights and tolerate 200 % font scale (tested by checking no fixed-height text containers).
- **Focus/keyboard**: the Expressive `*.FocusRings` theme variants are used so external keyboards and BlueStacks show focus.
- **Errors**: field errors use the text field's helper-text error slot (read by TalkBack); banners use `accessibilityLiveRegion="polite"`.
- **Dialogs**: destructive dialogs name the item and the consequence; the destructive button is a text button on the right, never the default focus.
- **Dark theme** follows the system and meets the same ratios.

## Onboarding

- Each illustration has a content description ("A happy golden puppy sitting down", "A dog holding a calendar page, with reminder notes around it", "A dog and a cat sitting side by side").
- The indicator is announced as one element, "Page n of 3"; the individual dots are hidden from accessibility.
- All actions (Skip, Next / Let's Get Started, login link) are real buttons with 48 dp or larger touch targets and visible text; navigation does not depend on swiping.
- Primary text is `onSurface` on the page background and the button is white on `colorPrimary`, the same colour pairs as the login screen; dark theme uses the dark palette with unchanged illustrations.
- Back navigation is predictable: previous page, then leaving the app from the first page.
