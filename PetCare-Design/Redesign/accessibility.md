# Accessibility

## Contrast

The measured pairs are in `color-system.md`, computed from the resource files for both themes.

## Rules

- **Touch targets** ≥ 48 × 48 dp (icon buttons 48 dp, nav items 64 dp tall, checkbox rows full width).
- **Never color alone**: category = icon + label + color; status = icon + text; priority = text chip.
- **Screen reader labels** (set in the code; not tried with TalkBack by a person): every icon-only control has `contentDescription`; list rows are one focus stop with a combined description ("Feed Bella, due 8:00, high priority, not done"); swipe gestures have **button equivalents** (checkbox = complete, overflow = delete, "Reset today" in the Tasks menu), so no function depends on a gesture or on shaking.
- **Reduced motion**: when system *Remove animations* (animator duration scale 0) is on, spring/shape animations are skipped and state changes are instant; completion feedback is still shown as a color/icon change plus Snackbar.
- **Text scaling**: sizes in `sp`; layouts use `wrap_content` heights and are meant to tolerate large font scales (checked in the layouts only; the app was not run at 200 %).
- **Focus/keyboard**: the Expressive `*.FocusRings` theme variants are used so external keyboards and BlueStacks show focus.
- **Errors**: field errors use the text field's helper-text error slot (read by TalkBack); banners use `accessibilityLiveRegion="polite"`.
- **Dialogs**: destructive dialogs name the item and the consequence; the destructive button is a text button on the right, never the default focus.
- **Forms and the keyboard**: a scrolling form gets shorter when the keyboard opens (`UiUtils.applySystemBarPadding`), so the field with an error is scrolled to a visible place, also on a landscape tablet.
- **Dark theme** follows the system and meets the same ratios.

## Onboarding

- Each illustration has a content description ("A happy golden puppy sitting down", "A dog holding a calendar page, with reminder notes around it", "A dog and a cat sitting side by side").
- The indicator is announced as one element, "Page n of 3"; the individual dots are hidden from accessibility.
- All actions (Skip, Next / Let's Get Started, login link) are real buttons with 48 dp or larger touch targets and visible text; navigation does not depend on swiping.
- Primary text is `onSurface` on the page background and the button is white on `colorPrimary`, the same colour pairs as the login screen; dark theme uses the dark palette with unchanged illustrations.
- Back navigation is predictable: previous page, then leaving the app from the first page.
