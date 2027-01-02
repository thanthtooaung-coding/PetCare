# PetCare — Material 3 Expressive Redesign

> **Status: proposed AND current implementation direction** (branch `dev`). This folder is new. It does **not** replace or rewrite the historical assignment documents in `01-Project-Overview` … `06-Drawing-Preparation`, which are left exactly as they were. Where they disagree with this folder, this folder describes the app on `dev`.
>
> The redesign is an independent practice project (not assessed coursework).

> **30 December 2026:** visual quality round. The look is now "Soft Modern" with the "Lavender & Peach" palette (`design-system.md`, `color-system.md`, `shape-system.md`). Six wireframe pages were added (SC1, RH1, EX1, EX2, PH1, RB1), buttons got a light sketch outline, and D01 and T01 were brought in line with the app. See "Reviewer feedback round" below.

> **2 January 2027:** all wireframe pages were redrawn from the running app, so they show the new look (dog and cat pictures, purple progress card, routine calendar and filters). Two pages were added: RC1 (routine calendar) and RF1 (routine filters); the file now has 52 pages. Buttons have a light pencil look: slightly uneven outline, light shading on the main button only. The flowcharts F0-F4, F7 and F12 were updated to match.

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
| `PetCare-Expressive-Flowcharts.drawio` | Editable flowcharts |

## Phase 2 report — what exists today

**Features implemented (app on `main` at `e335ed1`):** email/password registration, login, logout, password reset, session persistence; user profile; dashboard (welcome, stats, progress, upcoming); pets (list + search, add/edit/delete, details, local photo); care tasks (list, filters, search, add/edit/delete, complete, history); routines (daily/weekly, 7-day task generation, skipped dates, history); SMS delegation (`ACTION_SENDTO`); gestures (swipe right = complete, swipe left = confirm + delete, shake = confirm + reset today); reminders (`AlarmManager`, boot reschedule, notification permission); settings; phone bottom nav and tablet rail.

**Screens (11 activities + 5 fragments):** `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `MainActivity` hosting `DashboardFragment`, `PetListFragment`, `TaskListFragment`, `RoutineListFragment`, `SettingsFragment`; `PetDetailActivity`, `PetEditActivity`, `TaskEditActivity`, `SmsDelegationActivity`, `RoutineEditActivity`, `RoutineHistoryActivity`, `ProfileActivity`.

**Navigation:** 5 destinations (Dashboard, Pets, Tasks, Routines, Settings); child screens are activities.

**Architecture:** Java + XML, ViewBinding, `ui → viewmodel → repository → Firestore`, hand-written `AppContainer`, pet photos on Cloudinary (URL in Firestore), Firestore under `users/{uid}/…`, owner-only rules.

**Conflicts between old design docs and the implementation (not fixed here, recorded):**

1. The assignment design has Feeding, Medical Records and Grooming sub-flows and a 5-tab bar of Home/Pets/Care/Alerts/Profile. The app models those as task *categories* (`FEEDING`, `MEDICATION`, `VET`, `GROOMING`, …) and uses Dashboard/Pets/Tasks/Routines/Settings.
2. The assignment design has a security-question password reset; the app uses Firebase email reset.
3. The assignment design has Alerts as a tab; the app shows reminders as notifications plus an "upcoming" dashboard section.
4. README says "Design & Planning" and "Material Design 3"; the code is complete and this redesign moves it to Material 3 Expressive.

**Missing / gaps found:** no dark theme, no splash screen, no tablet two-pane layout, no notification-permission rationale screen, no loading indicator beyond a progress bar. The redesign adds all of these.

**Direction decisions:** the redesign keeps the app's real 5 destinations and its category model; it does not reintroduce separate Feeding/Medical screens (that would be a feature change, not a redesign).

## Design quality review (done before implementation, re-checked after)

| Criterion | Finding | Action |
|---|---|---|
| Visual consistency | One palette, one shape vocabulary (leaf = pet identity, petal = hero, pill = action). Wireframes generated from shared components, so spacing and states are identical across pages. | none |
| Usability | Every gesture has a button/checkbox equivalent; destructive actions always confirm and name the item; one primary action per screen. | none |
| Accessibility | All role pairs measured ≥ 4.5:1 (see `accessibility.md`); category never relies on colour alone. | none |
| Responsive behaviour | First draft promised list-detail panes on tablets; they were first dropped, then implemented for pets (list left, details right, `PetDetailFragment` embedded in `PetListFragment`, `layout-sw600dp/fragment_pet_list.xml`). | Pets use list-detail on `sw600dp`; routines keep a 2-column grid; the dashboard is two-column. The wireframes (TB1, P02, P03) were regenerated to show this. |
| Component consistency | First draft used chips/toggle groups for category and priority; the app uses exposed dropdowns. | Wireframes changed to dropdowns (no behaviour change to the app). |
| Navigation clarity | Five destinations unchanged from the app. | none |
| Expressive alignment | Real 1.14.0 Expressive theme, wavy progress, LoadingIndicator, expressive nav bar/rail/FAB/buttons. Not available in Views: shape morphing between arbitrary polygons, collapsing large app bar (not adopted). | Documented in `design-system.md` and `components.md`. |

## Implementation status (dev)

Implemented: theme/palette/type/shapes (light + dark), expressive dashboard, task/routine category badges, leaf pet photos, pill search, filled fields, expressive buttons/nav/rail/FAB, LoadingIndicator, wavy progress, splash, completion pop, window transitions, notification-blocked banner, 2-column tablet dashboard/pets/routines.

Implemented since: a user-controlled theme switch (Settings > Appearance: System / Light / Dark, saved on the device, applied immediately; wireframe page X05), staggered list entrance (`Motion.staggerOnce`, runs once per list), fade-through between tabs (`MainActivity.show`), field shake on newly invalid fields (`UiUtils.showError`), a photo-options bottom sheet (`PetEditActivity`), a collapsing medium app bar (Settings only), and the tablet pets list-detail pane. All animations are skipped when the system animation scale is 0 (`Motion.enabled`). Still **not** implemented: collapsing app bars on other screens, badges, predictive-back custom animation.

Wireframes are generated, editable Draw.io pages (30 pages, uncompressed XML). Draw.io Desktop is not installed on this machine, so they were validated with the official draw.io viewer renderer in a browser (every page rendered) plus a script that checks well-formed XML, page bounds and that no element leaves its device frame. Opening them in Draw.io Desktop itself was not done.


## Verification status (2026-12-20)
Verified by screenshots: phone and tablet in light theme, tablet in dark theme. Verified by tests only: dark phone (colour assertion), animation on/off logic. **Not visually verified:** the animations themselves, the Settings bar collapsing on scroll, dark theme on phone. Wireframes and flowcharts were checked with Draw.io Desktop's command-line renderer, not the GUI. See `docs/TEST_EXECUTION_REPORT.md`.

## Onboarding (added 2026-12-20)

A three-screen first-launch introduction (OB1 Welcome, OB2 Daily Care, OB3 All Pets) built natively with `ViewPager2`, Java and XML, using the three supplied illustrations as packaged drawables (`res/drawable-nodpi/onboarding_*.webp`, 1000 / 500 / 740 px, 40 / 130 / 78 KB, never loaded from the network).

- **Wireframes:** pages OB1-OB3 (phone portrait + tablet landscape) at the start of `PetCare-Expressive-Wireframes.drawio`, which now has 34 pages. The wireframes embed downscaled copies of the same images.
- **Flowcharts:** page F0 "First launch and onboarding flow" at the start of `PetCare-Expressive-Flowcharts.drawio`, which now has 8 pages; F1 and F2 were adjusted (launch with onboarding completed; Cloudinary photo upload).
- **First-launch rule:** `SplashActivity` opens onboarding only when `onboarding_done` is false **and** nobody is signed in. Next, Next, Let's Get Started / Skip / the login link all set the flag and open Login. A signed-in user from before onboarding existed is marked done silently. Logout goes to Login; the flag is cleared only by clearing the app data.
- Details: `navigation-system.md`, `components.md`, `motion-system.md`, `responsive-layouts.md`, `accessibility.md`, `screen-specifications.md` (OB1-OB3).

## Reviewer feedback round (30 December 2026)

| Screen | What changed | Wireframe | Before / after |
|---|---|---|---|
| Home | Profile button, My pets row, Expenses action | D01 | `home` |
| Pets, pet details, pet form | Facts as rows, sections, allergies, vaccinations, favourite toys with photo, spending | P01-P04, PH1 | `pets`, `pet-details`, `pet-edit` |
| Care tasks | All / Daily / Weekly, week strip, status with icon | T01, SC1 | `tasks` |
| Routine history | Timeline by day, grid by week | RH1 | `routine-history` |
| Expenses | New: overview, per pet, form | EX1, EX2 | new |
| Recycle Bin, Undo | New: 30 days, restore, delete forever | RB1 | new |
| Places | New style; the address search starts only on request | PL3 | `places` |
| Settings | Rows with icons, Records section | X01 | `settings` |

Screenshots: `docs/screenshots/reviewer-feedback/`. Tests: `docs/TEST_CASES.md` and `docs/TEST_EXECUTION_REPORT.md`.

After this round the wireframe file had 50 pages. Page ids and all older pages were kept. The pages were rendered with Draw.io Desktop's command line and inspected as images; the file was not opened in the Draw.io window.
