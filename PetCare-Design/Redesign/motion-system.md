# Motion System

Expressive motion is **spring-based**: *spatial* springs move/resize things (slight overshoot), *effects* springs change color/alpha (no overshoot). Material 1.14 ships tokens `Motion.Material3.Spring.Expressive.{Fast,Default,Slow}.{Spatial,Effects}`; XML view animations (which cannot read the spring tokens directly) use the equivalent `OvershootInterpolator`/`motionEasingEmphasized*` interpolators and durations below, or `SpringAnimation` (already a transitive dependency of Material).

| Token | Value |
|---|---|
| Duration short | 100 ms |
| Duration medium | 250 ms |
| Duration long | 400 ms |
| Spatial easing | emphasized decelerate (enter), emphasized accelerate (exit), overshoot 1.2 for press/pop |
| Effects easing | standard |
| Stagger | 30 ms per list item, max 6 items |

## Behaviours

| Interaction | Motion | Time |
|---|---|---|
| Screen enter (forward) | Shared-axis X: new screen slides 30 dp + fades in, old fades out | 300 ms |
| Back | Reverse shared axis; predictive back enabled (`enableOnBackInvokedCallback`) | 300 ms |
| Bottom-nav switch | Fade-through | 200 ms |
| Splash → login/main | Logo scale 0.8 → 1 with overshoot, then fade-through | 600 ms |
| Button press | Pill → Large corner morph + scale 0.96, release springs back | 100 / 200 ms |
| Card press | Scale 0.98, ripple | 100 ms |
| List first load | Staggered fade + translateY 16 dp | 250 ms + 30 ms stagger |
| Loading | `LoadingIndicator` (shape morphing loop) shown after 300 ms delay so quick loads don't flash | continuous |
| Progress change | Wavy indicator animates value with 400 ms emphasized | 400 ms |
| **Task complete (checkbox or swipe right)** | Checkbox tick draws, row title strikethrough fades in, row background cross-fades to tertiaryContainer, row pops (scale 1 → 1.03 → 1) , progress updates, Snackbar "Completed · Undo" | 350 ms |
| Un-complete | Reverse, no pop | 200 ms |
| **Swipe right** | Row follows finger; tertiaryContainer reveal with check icon; the row returns to its place on release (threshold 50 %) | live |
| **Swipe left** | errorContainer reveal with trash icon; release past threshold → row springs back and confirm dialog opens | live |
| Delete confirmed | Row collapses (height → 0) and fades | 250 ms |
| **Shake** | Haptic tick + dialog; on confirm, all rows animate back to unchecked staggered | 30 ms stagger |
| Dialog | Scale 0.9 → 1 + fade, scrim fade | 200 ms |
| Bottom sheet | Spring slide-up | 300 ms |
| Expand/collapse (pet details sections, routine days) | Height animation with emphasized easing, chevron rotates 180° | 250 ms |
| FAB | Extended FAB collapses to icon on scroll down, expands on up | 200 ms |
| Success (saved) | Check icon pop in the Snackbar/inline banner | 300 ms |
| Error | Field shakes 6 dp twice + error text fades | 250 ms |

## Implemented vs. specified

Implemented in the app: shared-axis-style screen transitions (window animations in `res/anim`), splash spring-in (`Motion.springIn`), completion pop (`Motion.pop`) and strikethrough/colour change, wavy progress animation, the `LoadingIndicator`, swipe reveals (existing `TaskSwipeCallback`), and system dialog/snackbar animations. Also implemented: staggered list entrance (`Motion.staggerOnce`, first load of each list only), fade-through between tabs (`res/anim/fade_through_*`), field shake through `UiUtils.showError` (only when a field newly becomes invalid), photo bottom sheet. All respect the system animation scale (`Motion.enabled`; covered by `MotionAndFormTest`). Not implemented: predictive-back custom animation.

## Rules

1. Nothing blocks input; every animation is interruptible and ≤ 400 ms.
2. Animations are skipped when `ANIMATOR_DURATION_SCALE == 0` (system "Remove animations").
3. Lists keep RecyclerView's default item animator (swipe snap-back depends on it).
4. No looping decoration; the only continuous animation is the loading indicator while loading.

## Onboarding motion

- Pages cross-fade (`PageTransformer`: alpha = 1 - |position|) while the illustration moves at 25 % of the page width in the opposite direction (small parallax).
- The selected indicator dot grows from 10 to 28 dp in 220 ms; the button label switches to "Let's Get Started" on page 3.
- When system animations are off (`Motion.enabled`), Next jumps to the next page without smooth scrolling and the dots resize instantly.
