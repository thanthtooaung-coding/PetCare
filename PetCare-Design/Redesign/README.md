# PetCare — Material 3 Expressive Redesign

> **Status: proposed AND current implementation direction** (branch `dev`). This folder is new. It does **not** replace or rewrite the historical assignment documents in `01-Project-Overview` … `06-Drawing-Preparation`, which are left exactly as they were. Where they disagree with this folder, this folder describes the app on `dev`.
>
> The redesign is an independent practice project (not assessed coursework).

## Contents

| File | Purpose |
|---|---|
| `design-system.md` | Principles, identity, tokens overview, Views-compatibility findings |
| `color-system.md` | Light/dark palette, roles, contrast table |
| `typography.md` | Type scale, emphasized styles |
| `shape-system.md` | Corner scale, per-component shapes |
| `components.md` | Every reusable component and its XML implementation |
| `motion-system.md` | Springs, durations, every transition |
| `navigation-system.md` | Destinations, back stack, transitions |
| `responsive-layouts.md` | Phone / tablet / large-tablet rules |
| `accessibility.md` | Contrast, touch targets, TalkBack, reduced motion |
| `screen-specifications.md` | Every screen, in the same order as the Draw.io pages |
| `PetCare-Expressive-Wireframes.drawio` | Editable wireframes (wireframes only, one page per screen) |

## Phase 2 report — what exists today

**Features implemented (app on `main` at `e335ed1`):** email/password registration, login, logout, password reset, session persistence; user profile; dashboard (welcome, stats, progress, upcoming); pets (list + search, add/edit/delete, details, local photo); care tasks (list, filters, search, add/edit/delete, complete, history); routines (daily/weekly, 7-day task generation, skipped dates, history); SMS delegation (`ACTION_SENDTO`); gestures (swipe right = complete, swipe left = confirm + delete, shake = confirm + reset today); reminders (`AlarmManager`, boot reschedule, notification permission); settings; phone bottom nav and tablet rail.

**Screens (11 activities + 5 fragments):** `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `MainActivity` hosting `DashboardFragment`, `PetListFragment`, `TaskListFragment`, `RoutineListFragment`, `SettingsFragment`; `PetDetailActivity`, `PetEditActivity`, `TaskEditActivity`, `SmsDelegationActivity`, `RoutineEditActivity`, `RoutineHistoryActivity`, `ProfileActivity`.

**Navigation:** 5 destinations (Dashboard, Pets, Tasks, Routines, Settings); child screens are activities.

**Architecture:** Java + XML, ViewBinding, `ui → viewmodel → repository → Firestore`, hand-written `AppContainer`, photos in internal storage, Firestore under `users/{uid}/…`, owner-only rules.

**Conflicts between old design docs and the implementation (not fixed here, recorded):**

1. The assignment design has Feeding, Medical Records and Grooming sub-flows and a 5-tab bar of Home/Pets/Care/Alerts/Profile. The app models those as task *categories* (`FEEDING`, `MEDICATION`, `VET`, `GROOMING`, …) and uses Dashboard/Pets/Tasks/Routines/Settings.
2. The assignment design has a security-question password reset; the app uses Firebase email reset.
3. The assignment design has Alerts as a tab; the app shows reminders as notifications plus an "upcoming" dashboard section.
4. README says "Design & Planning" and "Material Design 3"; the code is complete and this redesign moves it to Material 3 Expressive.

**Missing / gaps found:** no dark theme, no splash screen, no tablet two-pane layouts, no notification-permission rationale screen, no loading indicator beyond a progress bar. The redesign adds all of these.

**Direction decisions:** the redesign keeps the app's real 5 destinations and its category model; it does not reintroduce separate Feeding/Medical screens (that would be a feature change, not a redesign).
