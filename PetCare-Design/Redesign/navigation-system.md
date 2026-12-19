# Navigation System

## Destinations

| # | Destination | Icon | Hosts |
|---|---|---|---|
| 1 | Home | dashboard | `DashboardFragment` |
| 2 | Pets | pets | `PetListFragment` |
| 3 | Tasks | tasks | `TaskListFragment` (badge = pending today) |
| 4 | Routines | routines | `RoutineListFragment` |
| 5 | Settings | settings | `SettingsFragment` (profile, notifications, about, log out) |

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
Settings ─ Profile, Reminder settings, About, Log out (dialog)
```

## Patterns

- **Phone (< 600 dp):** expressive bottom navigation bar, labels always visible, FAB above it on Pets/Tasks/Routines.
- **Tablet (≥ 600 dp):** `NavigationRailView` (same id `nav_bar`), FAB slot in the rail header. ≥ 840 dp adds list-detail panes (see `responsive-layouts.md`).
- **Child screens** are separate activities with a back arrow (top-start). Forms use a *Close* (✕) and a pill **Save** button; discarding changes asks first.
- **Back:** system back/predictive back returns up the stack; from a non-Home top-level destination back goes to Home, then exits.
- **Transitions:** shared-axis (forward/back), fade-through (tabs). See `motion-system.md`.
- **State preservation:** each top-level fragment keeps its scroll position and filters across tab switches.
- **Deep links:** reminder notifications open the task's edit screen (existing behaviour).
