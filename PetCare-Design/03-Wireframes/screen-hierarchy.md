# Screen Hierarchy & Navigation Map

**Draw.io page:** `01 Screen Hierarchy`. This is a **navigation diagram**: boxes are screens and arrows are "the user can go from A to B". It is not a flowchart, so it has no diamonds.

## 1. Tree (structure)

```
PetCare
├── S01 Splash
│   ├── (session found) ─────────────────────────► S06 Home Dashboard
│   └── (no session) ─► S02 Welcome
│                        ├── S04 Registration ──► S06
│                        └── S03 Login ─────────► S06
│                             └── S05 Forgot Password ──► S03
│
└── MAIN APP (bottom navigation / navigation rail)
    ├── [Home]    S06 Home Dashboard
    │              ├── B01 Quick Add Task (sheet)
    │              ├── → S08 Add Pet            (Quick Add Pet)
    │              ├── → S10 Pet Details        (tap pet card)
    │              ├── → S17 Care Checklist     (progress card / "View all")
    │              └── → S22 Notifications      (reminder "See all")
    │
    ├── [Pets]    S07 My Pets
    │              ├── S08 Add Pet
    │              └── S10 Pet Details
    │                   ├── S09 Edit Pet ──(D01 delete)──► S07
    │                   ├── S11 Feeding Schedule
    │                   │    └── S12 Add/Edit Feeding
    │                   ├── S13 Medical Records
    │                   │    └── S14 Add/Edit/View Medical Record
    │                   ├── S15 Grooming
    │                   │    └── S16 Add/Edit Grooming Task
    │                   ├── → S17 Care Checklist (filtered to this pet)
    │                   └── → S20 Task Delegation ("Share care instructions")
    │
    ├── [Care]    S17 Care Checklist   ◄── GESTURES (G01–G12)
    │              ├── S18 Create/Edit Routine
    │              │    └── B03 Add/Edit Care Task (sheet)
    │              ├── S19 Task Details
    │              │    └── → S20 Task Delegation
    │              └── S20 Task Delegation
    │                   └── S21 SMS Preview ──► phone's SMS app (external)
    │
    ├── [Alerts]  S22 Notifications
    │              └── → S11 / S13 / S15 / S17 (tap a reminder opens its item)
    │
    └── [Profile] S23 Profile
                   ├── S24 Settings
                   └── Log out (D10) ──► S03 Login
```

Also: S11 → S20 (share feeding), S13 → S20 (share medication).

## 2. Navigation relationships (edge list)

Draw one arrow per row. **Type** sets the arrow style.

| From | To | Trigger | Type |
|---|---|---|---|
| S01 | S06 | Session valid (auto) | Auto (dashed) |
| S01 | S02 | No session, first launch (auto) | Auto (dashed) |
| S01 | S03 | No session, returning user (auto) | Auto (dashed) |
| S02 | S04 | "Create account" | Forward |
| S02 | S03 | "Log in" | Forward |
| S03 | S04 | "Don't have an account? Sign up" | Forward |
| S04 | S03 | "Already have an account? Log in" | Forward |
| S03 | S05 | "Forgot password?" | Forward |
| S05 | S03 | Password updated / back | Return |
| S03, S04 | S06 | Successful login/registration (clears back stack) | Replace (thick) |
| S06 ⇄ S07 ⇄ S17 ⇄ S22 ⇄ S23 | — | Bottom nav | Top-level (bold, no arrowheads; draw as one bar) |
| S06 | S08 | Quick "Add pet" | Forward |
| S06 | B01 | Quick "Add task" | Sheet (dotted) |
| S06 | S10 | Tap pet card | Forward |
| S06 | S17 | Progress card / "View checklist" | Switch tab |
| S06 | S22 | Reminders "See all" | Switch tab |
| S07 | S08 | FAB "Add pet" / empty-state button | Forward |
| S07 | S10 | Tap pet | Forward |
| S08 | S10 | Save (new pet opens its details) | Replace |
| S10 | S09 | Edit icon | Forward |
| S09 | S10 | Save / back | Return |
| S09, S10 | S07 | Delete pet confirmed (D01) | Return |
| S10 | S11 / S13 / S15 | Feeding / Medical / Grooming tiles | Forward |
| S10 | S17 | "Routines" tile | Switch tab (filter = pet) |
| S10 | S20 | ⋮ "Share care instructions" | Forward |
| S11 | S12 | FAB / Edit | Forward |
| S11 | S20 | Share icon (feeding schedule) | Forward |
| S13 | S14 | FAB / tap record | Forward |
| S13 | S20 | ⋮ "Share medication reminder" | Forward |
| S15 | S16 | FAB / Edit | Forward |
| S17 | S18 | FAB "New routine" / ⋮ "Edit routine" | Forward |
| S17 | S19 | Tap task row | Forward |
| S17 | S20 | Share icon (daily checklist) | Forward |
| S18 | B03 | "+ Add task" / tap task | Sheet |
| S18 | S17 | "Save routine" | Return |
| S19 | S20 | "Share this task" | Forward |
| S20 | S21 | "Generate message" | Forward |
| S21 | SMS app | "Send" | External (dashed, to a cloud/phone shape) |
| S22 | S11 / S13 / S15 / S17 | Tap reminder | Forward |
| S23 | S24 | "Settings" | Forward |
| S23 | S03 | Log out confirmed (D10) | Replace |
| S06 | S07 | "My pets" → "See all" | Switch tab |
| S06 | S23 | Profile avatar in app bar | Switch tab |
| S06 | S18 | "No tasks today" → "Create routine" | Forward |
| S18 | S08 | No pets yet → "Add pet" | Forward |
| S22 | S24 | `settings` icon in app bar | Forward |

> **Back navigation:** every child screen also returns to its parent with ← or the system back gesture (e.g. S12 → S11, S14 → S13, S16 → S15, S21 → S20). Draw these as two-headed arrows, or leave them out and add this note to the diagram.

## 3. Layout plan

```
ROW 0 (entry, top):          S01 → S02 → S03 ⇄ S04
                                          S05
ROW 1 (top-level bar):  ┌ S06 Home ─ S07 Pets ─ S17 Care ─ S22 Alerts ─ S23 Profile ┐  (container "Bottom navigation")
ROW 2 (children):         B01       S08, S10    S18, S19, S20                S24
ROW 3 (grandchildren):              S09, S11,    B03, S21
                                    S13, S15
ROW 4:                              S12, S14,    SMS app (external)
                                    S16
```

Each **top-level column** sits under its bottom-nav item, so the user sees which section a screen belongs to.

## 4. Drawing sequence (Draw.io)

1. **Boxes:** rounded rectangles 140 × 56. Label: "S10\nPet Details" (ID in Label Medium on line 1, name in Body on line 2). Optionally add a tiny phone-shaped icon.
2. **Colour by section:** Entry/Auth = grey `#ECECEC`; Home = Primary Container `#B2EFEC`; Pets = cream `#F6EBD9`; Care = `#DCEFE0`; Alerts = `#FFDBC8`; Profile = `#E8E0F5`. Dialogs and sheets = small white boxes with a dashed border.
3. Place **Row 0** (entry screens) across the top.
4. Draw a wide **container** (Draw.io *Container* shape) titled "Bottom navigation (phone) / Navigation rail (tablet)" holding the five top-level screens in one row. This shows they are siblings reachable from anywhere.
5. Under each top-level screen, place its children in a vertical stack (gap 32). Use *Arrange → Layout → Vertical Tree* on each column, then tidy.
6. Draw arrows using the edge list. Arrow styles:
   - Forward: solid, orthogonal, block arrowhead.
   - Return: solid, open arrowhead, or one two-headed arrow for a forward/back pair.
   - Auto (splash): dashed.
   - Sheet/dialog: dotted.
   - External: dashed to a *cloud* or *mobile phone* shape labelled "Phone's SMS app".
   - Cross-section links (S10 → S17, S11 → S20, S22 → S11 …): use a **different colour** (e.g. Tertiary `#9A4600`) so they don't get confused with the parent–child tree.
7. Mark **S17** with a small hand/swipe icon and the label "Gestures: swipe ←/→, shake". The desirable feature should be visible on this diagram too.
8. Add a legend: box colours (sections), arrow styles.
9. *(Optional)* Grey boxes O01 Expenses and O02 Gallery under S10 with a dashed border and the tag "[OPTIONAL]".
