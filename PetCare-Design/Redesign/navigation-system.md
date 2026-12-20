# Navigation System

## Destinations

| # | Destination | Icon | Hosts |
|---|---|---|---|
| 1 | Home | dashboard | `DashboardFragment` |
| 2 | Pets | pets | `PetListFragment` |
| 3 | Tasks | tasks | `TaskListFragment` (badge = pending today) |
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
Routines ─ FAB → Create routine, row → Edit routine, History
Settings ─ Profile, Reminder settings, Appearance (System/Light/Dark), About, Log out (dialog)
```

## Patterns

- **Phone (< 600 dp):** expressive bottom navigation bar, labels always visible, FAB above it on Pets/Tasks/Routines.
- **Tablet (≥ 600 dp):** `NavigationRailView` (same id `nav_bar`); the FAB stays on each screen.
- **Child screens** are separate activities with a back arrow (top-start). Forms use the back arrow and a pill **Save** button at the end of the form.
- **Back:** system back returns up the stack.
- **Transitions:** shared-axis-style slide + fade between screens. See `motion-system.md`.
- **Deep links:** tapping a reminder notification opens `MainActivity` on the Tasks tab (`EXTRA_OPEN_TAB` = `TAB_TASKS`).
