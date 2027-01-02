# Navigation System

## Destinations

| # | Destination | Icon | Hosts |
|---|---|---|---|
| 1 | Home | dashboard | `DashboardFragment` |
| 2 | Pets | pets | `PetListFragment` |
| 3 | Tasks | tasks | `TaskListFragment` (no badge) |
| 4 | Routines | routines | `RoutineListFragment` |
| 5 | Settings | settings | `SettingsFragment` (profile, notifications, appearance/theme, gestures, storage, about, log out) |

The set is unchanged from the app that exists on `main`; only its look changes.

## Structure

```
Splash ─ signed out → Login ⇄ Register, Login → Forgot password
       └ signed in  → MainActivity (5 destinations)
Home ─ pet card → Pet details → Edit pet → (photo sheet, delete dialog)
Home ─ quick add → Task edit            Pets ─ FAB → Add pet
Tasks ─ row → Task edit/details ─ Share → SMS delegation (recipient → preview → system SMS app)
Tasks ─ FAB → Add task                  Tasks ─ swipe/shake gestures
Routines ─ + → New routine, card → Edit routine, History, Duplicate; Filter dialog
Routines ─ Calendar → day entry → Edit this task / Edit routine / Skip this time
Settings ─ Profile, Reminder settings, Appearance (System/Light/Dark), About, Log out (dialog)
```

## Patterns

- **Phone (< 600 dp):** expressive bottom navigation bar, labels always visible, FAB above it on Pets/Tasks; Routines has a "+" button in the title row.
- **Tablet (≥ 600 dp):** `NavigationRailView` (same id `nav_bar`); the FAB stays on each screen.
- **Child screens** are separate activities with a back arrow (top-start). Forms use the back arrow and a pill **Save** button at the end of the form.
- **Back:** system back returns up the stack.
- **Transitions:** shared-axis-style slide + fade between screens. See `motion-system.md`.
- **Deep links:** tapping a reminder notification opens `MainActivity` on the Tasks tab (`EXTRA_OPEN_TAB` = `TAB_TASKS`).

## Onboarding and first launch

```
App launch -> SplashActivity
  onboarding_done = true                  -> MainActivity (Login or Home by Firebase session)
  onboarding_done = false, signed in      -> set onboarding_done = true -> MainActivity
  onboarding_done = false, signed out     -> OnboardingActivity
OnboardingActivity (3 pages, ViewPager2)
  Next            page n -> n + 1 (page 3: button reads "Let's Get Started" and finishes)
  Skip (top right, every page) / "Already have an account? Log in" / Let's Get Started
                  -> onboarding_done = true -> LoginActivity, onboarding finished (back from Login leaves the app)
  Back            page 2 or 3 -> previous page; page 1 -> leaves the app; never counts as completion
  Swipe           between pages; swiping past page 3 does nothing
Logout          -> LoginActivity (never onboarding)
Clear app data  -> onboarding shows again on the next launch
```
`onboarding_done` lives in `AppPreferences` (SharedPreferences `petcare_prefs`). It is a device flag: not stored in Firestore and not reset at logout (`clearSessionState` does not touch it).
