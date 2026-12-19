# Design Review (Phase 4 & 5)

## 1. Validation against the 15 criteria in the brief

| # | Question | Answer | Evidence |
|---|---|---|---|
| 1 | Does every core requirement have a screen or interaction? | **Yes**. 3 supporting screens were added (see §2): S16 for a stated function, S05 and S23 for derived ones | `requirements-mapping.md`: every row has a screen + flow step |
| 2 | Can users add, view, edit and delete pets? | **Yes** | S08, S10, S09, D01 · FC3 |
| 3 | Can users manage feeding schedules? | **Yes** | S11, S12, D02 · FC4 |
| 4 | Can users manage medical records? | **Yes** | S13, S14 (A/B/C), D03 · FC5 |
| 5 | Can users manage grooming routines? | **Yes**, after adding S16 | S15, S16, D04 · FC4-G |
| 6 | Can users create daily and weekly care routines? | **Yes** | S18 + B03 (Daily/Weekly + weekdays) · FC6 C1–C21 |
| 7 | Can the app generate personalised checklists? | **Yes** | FC6 C15 (personalise: allergies, diet, schedules) + C16 (generate by day) · S18-P preview |
| 8 | Can users mark tasks as completed? | **Yes**, four ways | S17 checkbox, swipe right (8B), S19 button, notification "Mark done" |
| 9 | Can users delegate tasks by SMS? | **Yes** | S20 → S21 → SMS app · FC7, all 4 share types |
| 10 | Are all three gestures represented? | **Yes** | FC8 lanes 8A/8B/8C · G01–G12 · S17 annotations · hierarchy marks S17 |
| 11 | Are destructive operations protected by confirmation? | **Yes** | D01–D07 and D10. Swipe-delete (D06) and shake-reset (D07) included |
| 12 | Is navigation consistent? | **Yes** | One 5-item bottom nav (rail on tablet). ← back on all child screens. Forms use × and D08. Same IDs in all files |
| 13 | Does the design follow Material Design 3? | **Yes** | `material-design-evaluation.md` (20-point checklist) |
| 14 | Does it support phones and tablets? | **Yes** | Phone frame 360 × 800; tablet variants for S06, S07+S10, S17+S19 (rail + list–detail); forms max 640 wide |
| 15 | Are optional features clearly separate? | **Yes** | F-J01/F-J02 tagged [OPTIONAL], not in nav, no flowcharts, drawn last or not at all |

## 2. Gaps found and corrections made

| # | Gap found in the original brief's lists | Why it matters | Correction |
|---|---|---|---|
| 1 | Wireframe list had **no Forgot Password screen** | F-A07 is a useful derived function (account recovery) | Added **S05** (3 steps) + FC2 F1–F11 |
| 2 | Wireframe list had **no Profile screen**; Logout had no home | F-A08, F-A09 are useful derived functions | Added **S23** Profile (with Logout + D10) as a bottom-nav destination |
| 3 | Wireframe list had **no Add/Edit Grooming screen** | Grooming add/edit (F-F01/F-F02) is a stated core function. A separate form screen is a design choice | Added **S16** |
| 4 | Flowchart list had **no Grooming flow** | Section F needs logic | Added **FC4-G** inside the feeding file (same pattern) |
| 5 | Flowchart list had **no Notifications flow** | Section I has 7 reminder types | Added **FC1 Part B** (reminder delivery incl. Android 13 permission) |
| 6 | Forgot Password with **local-only storage** has no email server | A reset link can't be sent offline | Security question at registration (decision DEC-12). Swap for an email link if cloud login is added |
| 7 | Counts could disagree between Feeding screen, Checklist and Dashboard | Confusing numbers | Single TaskCompletion table and "checklist is the source of counts" (DEC-3) |
| 8 | Swipe-delete could wipe history | Brief requires keeping history on reset; consistency suggests the same for delete | Soft delete; past records kept (DEC-5) |
| 9 | Hidden gestures are hard to discover and not accessible | M3 + accessibility | Coach mark G01, tap alternatives, TalkBack actions (DEC-10) |
| 10 | Shake could fire accidentally (walking, in a bag) | Brief: "avoid accidental activation" | Only on S17 Today view while visible, threshold + cooldown + confirmation + Settings switch |
| 11 | SMS permission is restricted on Google Play and has hidden costs | Practical/ethical | Use the SMS app with message pre-filled (DEC-11). Direct send documented as ALT |

## 3. Consistency checks across documents

| Check | Result |
|---|---|
| Screen IDs identical in hierarchy, specs, flowcharts, mapping | ✅ S01–S24, D01–D12, B01–B03, G01–G12 |
| Bottom nav items identical everywhere | ✅ Home · Pets · Care · Alerts · Profile |
| Gesture values identical (50% swipe, ≈ 2.7 g, 3 s cooldown) | ✅ project-overview DEC-9, FC8 rules, G-states, S24 |
| Gesture data effects identical | ✅ Delete = soft delete + history kept; Complete = today's row; Reset = today's rows only |
| Confirmation dialogs match flowcharts | ✅ D06 ↔ FC8 A6; D07 ↔ FC8 C8; D01 ↔ FC3 PD1 … |
| Sample numbers in G-states add up | ✅ 3/5 → complete → 4/5 (80%); delete completed task → 2/4 (50%); reset → 0/5 |
| Optional features never in core flows | ✅ |
| No Geotagging / App Integration | ✅ (the SMS app and contact picker are part of core requirement H, not a desirable feature) |

## 4. Recommendations

**Must do (before submission)**
1. Draw the design-system page first and reuse its components. This gives consistency with no extra effort.
2. Make the gesture feature unmistakable: FC8 with three coloured lanes, S17 annotations, and the G-state strip.
3. Put a legend on every flowchart and label every decision arrow.
4. Label every frame with its S-ID and every tappable element with its destination.

**Should do**
5. Draw the three tablet variants (S06, S07+S10, S17+S19) to prove tablet support.
6. Show at least one empty state, one loading state, one error state and one success snackbar in your hi-fi set (S17 empty, S07 loading, S03 error, G04 success are good choices).
7. Add one dark-theme Dashboard frame (optional but strengthens the M3 evaluation).

**Could do (only if time remains)**
8. O01 Expenses and O02 Gallery, tagged [OPTIONAL].
9. Combine FC4, FC4-G and FC5 into one "Pet Record Management" chart if there is a page limit.

## 5. Final drawing sequence (Phase 5 summary)

| Step | Draw.io page | Source document | Est. effort |
|---|---|---|---|
| 1 | 00 Design System | `04-Design-System/*` | 1–2 h |
| 2 | 01 Screen Hierarchy | `03-Wireframes/screen-hierarchy.md` | 1 h |
| 3 | 02–09 Flowcharts | `02-Flowcharts/*` (FC1 → FC8) | 4–6 h |
| 4 | 10 WF Low-fi | `screen-specifications.md` (grey boxes) | 3–4 h |
| 5 | 11 WF Hi-fi Phone | same, with design system applied | 4–6 h |
| 6 | 12 WF Tablet | tablet variant sections | 1 h |
| 7 | 13 Gesture States | `gesture-interaction-states.md` | 1–2 h |
| 8 | Review | `requirements-mapping.md` ticks + §3 consistency table | 30 min |

## 6. Self-review checklist (tick when your drawings are done)

- ☐ Every flowchart has exactly one Start and at least one End oval
- ☐ Every diamond has labelled exits (Yes/No or option names)
- ☐ Input/output steps use parallelograms; processes use rectangles
- ☐ All error paths loop back or end clearly
- ☐ Every wireframe frame shows its S-ID and title
- ☐ Bottom nav appears on S06, S07, S17, S22 and S23 only, with the correct active item
- ☐ All touch targets ≥ 48dp; text ≥ 12sp
- ☐ No soft-orange text; contrast follows `color-palette.md`
- ☐ Each destructive action shows its dialog
- ☐ The three gestures are visible in FC8, on S17 and in G01–G12
- ☐ Optional screens (if drawn) carry the [OPTIONAL] tag
