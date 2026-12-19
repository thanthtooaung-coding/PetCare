# PetCare — Project Overview (Phase 1)

> Planning document only. It contains no finished diagrams. You draw all final flowcharts and wireframes yourself in Draw.io.

---

## 1. Skills check (Phase 1 result)

The brief asked for three agent skills. I checked the installed skills folder and the installed plugins on this machine.

| Skill requested | Installed? | What I did |
|---|---|---|
| Draw.io Skill — `agents365-ai/drawio-skill` | **No** | Not used. The Draw.io drawing guidance in this folder comes from general Draw.io knowledge. Check menu names against your own Draw.io version. |
| AI Design Skills — `elayadesign/ai-design-skills` | **No** | Not used. |
| Mobile App UI Design — `ceorkm/mobile-app-ui-design` | **No** | Not used. |
| *(already installed)* `ui-ux-pro-max` | Yes | Used it for its UX guidance (accessibility, feedback, gesture conflicts, form rules). I overrode its suggested visual style because it conflicts with the brief. See `04-Design-System/material-design-evaluation.md`. |

I have not read the three missing skills, so I don't describe what they do.

### How to install the missing skills (if you want them later)

How you install a GitHub skill depends on how its repository is laid out. Open each repo and check which case applies:

1. **The repo is a Claude Code plugin marketplace** (it has a `.claude-plugin/marketplace.json` file). In a Claude Code terminal session, run:
   ```
   /plugin marketplace add agents365-ai/drawio-skill
   /plugin install <plugin-name>@<marketplace-name>
   ```
   (The plugin and marketplace names are listed in that JSON file.)
2. **The repo is a plain skill folder** (it has a `SKILL.md` at its root or in a subfolder). Clone it into your personal skills folder:
   ```powershell
   git clone https://github.com/agents365-ai/drawio-skill "$HOME\.claude\skills\drawio-skill"
   ```
   Do the same for `elayadesign/ai-design-skills` and `ceorkm/mobile-app-ui-design`. If the `SKILL.md` is in a subfolder, copy that subfolder instead.
3. Start a new session. The skill then shows up in the skills list.

---

## 2. Project summary

| Item | Value |
|---|---|
| Name | **PetCare** |
| Type | Native Android app |
| Language | Java (Android Views + Material Components for Android, Material 3 theme) |
| Devices | Android phones (compact width < 600dp) and tablets (medium 600–839dp, expanded ≥ 840dp) |
| Design standard | Google Material Design 3 (M3) |
| Storage | Local (SQLite through Room, plus SharedPreferences for session and settings). Cloud is optional and not designed here. |
| Purpose | Help pet owners manage several pets' daily care, health records, feeding, grooming and personalised checklists. Tasks can be shared with family or sitters by SMS, and the app sends reminders. |

---

## 3. Scope: core vs optional

**Core (must be designed and drawn):** sections A–I of the brief. A few supporting functions in these sections are marked **DERIVED** in `feature-inventory.md`: Forgot Password, User Profile, Logout and the notification permission. They stay in the design but aren't presented as separately listed mandatory requirements.
A Authentication · B Home Dashboard · C Pet Management · D Feeding · E Medical Records · F Grooming · G Care Routine & Checklist · H Task Delegation (SMS) · I Notifications & Reminders.

**Selected desirable feature (must be designed and drawn):** **Gesture Controls only.**
- Swipe Left → Delete Task
- Swipe Right → Complete Task
- Shake Device → Reset Today's Checklist

Geotagging and Integration with Other Apps are **not** part of this design.
(Opening the phone's own SMS app and contact picker is how the core SMS requirement works. It is not the "Integration with Other Apps" feature.)

**Optional enhancements (section J — listed, not designed in detail):** Expense tracking (food, grooming, vet, medication) and Pet Photo Gallery. Every document marks these with the tag **[OPTIONAL]**, and none of them appear in the bottom navigation.

---

## 4. Conceptual data model

The flowcharts and screens use these entities. Field lists are design-level, not a database schema.

| Entity | Key fields | Relationship |
|---|---|---|
| **User** | userId, fullName, email, phone, passwordHash, securityQuestion, securityAnswerHash, photoUri | 1 User → many Pets |
| **Pet** | petId, userId, name, type, breed, birthDate (or approxAgeYears), gender, weightKg, dietaryPreferences, allergies, favouriteToys, notes, photoUri | 1 Pet → many FeedingSchedules, MedicalRecords, GroomingTasks, CareRoutines |
| **FeedingSchedule** | feedingId, petId, foodName, quantity, unit, times[], frequency (Daily / Specific days), days[], reminderOn, notes | belongs to Pet |
| **MedicalRecord** | recordId, petId, recordType (Vaccination / Medication / Vet Visit / Other), title, date, nextDueDate, medicationDosage, medicationSchedule (frequency, times, startDate, endDate), vetName, notes, reminderOn | belongs to Pet |
| **GroomingTask** | groomingId, petId, groomingType (Bathing / Hair Brushing / Nail Trimming / Other), frequency (every N days/weeks), startDate, time, lastDoneDate, nextDueDate, reminderOn, notes | belongs to Pet |
| **CareRoutine** | routineId, petId, name, includeSchedules (bool), createdAt, isActive | belongs to Pet; 1 → many CareTasks |
| **CareTask** | taskId, routineId, name, category, frequency (Daily / Weekly), weekdays[], time, supplies[], notes, imageUri, isActive | belongs to CareRoutine |
| **TaskCompletion** | completionId, taskRefType (CARE / FEEDING / GROOMING / MEDICATION), taskRefId, date, status (PENDING / COMPLETED), completedAt | one row per task per day, kept separate from the task definition |
| **Notification** | notificationId, userId, petId, type (Feeding / Medication / Grooming / Vaccination / Vet Appointment / Daily Task / Weekly Task), refId, scheduledAt, title, message, isRead | belongs to User (and a Pet) |

**Why TaskCompletion is separate:** a task such as "Morning walk" is defined once (CareTask) but done every day. Storing each day's status in its own row lets us:
- calculate progress for today,
- reset today without touching the task definition (Shake gesture),
- keep the history of past days.

---

## 5. Locked design decisions (apply everywhere)

All later documents follow these rules. If you change one, update every file that mentions it.

| # | Decision |
|---|---|
| DEC-1 | **Bottom navigation (phone), 5 items:** Home · Pets · Care · Alerts · Profile. On tablets ≥ 600dp a **Navigation Rail** with the same 5 items replaces it. Settings is opened from Profile. |
| DEC-2 | **Screen IDs S01–S24** (see `03-Wireframes/screen-inventory.md`) are used in every flowchart, the hierarchy and the requirements mapping. Dialogs are **D01–D12**, bottom sheets **B01–B03**, gesture states **G01–G12**. |
| DEC-3 | **Today's checklist is the single source of task counts.** The dashboard's Today / Completed / Pending / Progress numbers all come from today's TaskCompletion rows. When "Include pet's existing schedules" is on in a routine, feeding, medication and grooming items due today also appear in the checklist. Marking a feed done on the Feeding screen writes the same TaskCompletion row, so the numbers always agree. |
| DEC-4 | **Progress = completed ÷ total tasks for today × 100**, rounded down. 0 tasks shows "No tasks today", not "0%". |
| DEC-5 | **Swipe Left = delete the task definition (CareTask), with confirmation.** The task is soft-deleted (`isActive = false`), so it disappears from today's and future checklists. **TaskCompletion records from earlier days are kept** for history. Today's row for that task is removed, so it leaves today's list and progress is recalculated. |
| DEC-6 | **Swipe Right = complete today's occurrence.** It sets today's TaskCompletion to COMPLETED. If the task is already COMPLETED, the row snaps back, the app shows a snackbar saying "Already completed", and nothing changes. |
| DEC-7 | **Shake = reset today only.** It sets today's TaskCompletion rows back to PENDING (and clears completedAt). It never deletes CareTasks, routines, other days' rows or medical, feeding or grooming records. |
| DEC-8 | Gestures work **only on the Care Checklist screen (S17), "Today" view**. Shake is listened for only while S17 is visible. A Settings switch can turn it off (on by default). |
| DEC-9 | Swipe fires at **50% of row width** (or a fast fling). Shake fires when acceleration exceeds about **2.7 g**, followed by a **3-second cooldown**. No new dialog opens while one is already showing. |
| DEC-10 | Every gesture has a **tap alternative** for accessibility: a checkbox on each row (complete), an overflow ⋮ → Delete (delete), and an overflow menu in the app bar → "Reset today" (reset). |
| DEC-11 | **SMS uses the phone's SMS app** (an `ACTION_SENDTO` intent with the message filled in). No SEND_SMS permission is needed, and the user presses Send in their own SMS app. The contact picker (`ACTION_PICK`) needs no Contacts permission. |
| DEC-12 | **Forgot Password works offline.** At registration the user picks a security question. To reset: enter email → answer the question → set a new password. If you later add cloud login (e.g. Firebase), swap step 2 for an emailed reset link. |
| DEC-13 | **Destructive actions** always open a confirmation dialog: delete pet, delete schedule, record or task, delete routine, reset checklist, and logout. |
| DEC-14 | **Units:** dp for sizes and sp for text. Phone design frame is **360 × 800dp**; tablet frame is **1280 × 800dp** (landscape, expanded). |

---

## 6. How to use this folder

| Order | Folder | What you produce in Draw.io |
|---|---|---|
| 1 | `01-Project-Overview` | Nothing to draw. Read this first. |
| 2 | `04-Design-System` | One "Design system" page: colour swatches, type scale and component samples. Draw it **first** so every wireframe reuses the same pieces. |
| 3 | `03-Wireframes/screen-hierarchy.md` | Navigation / screen hierarchy diagram. |
| 4 | `02-Flowcharts` | The flowcharts, one Draw.io page each. |
| 5 | `03-Wireframes` | Low-fidelity wireframes, then high-fidelity versions. |
| 6 | `05-Validation` | Tick the checklists against your finished drawings. |

### Suggested Draw.io file structure

One `.drawio` file with these pages (tabs at the bottom of Draw.io):
`00 Design System` · `01 Screen Hierarchy` · `02 FC Main` · `03 FC Auth` · `04 FC Pets` · `05 FC Feeding+Grooming` · `06 FC Medical` · `07 FC Routine` · `08 FC SMS` · `09 FC Gestures` · `10 WF Low-fi` · `11 WF Hi-fi Phone` · `12 WF Tablet` · `13 Gesture States`.

### General Draw.io tips (check names against your version)

- **Shape libraries:** in the left panel, click *+ More Shapes* and enable **Flowchart**, **Android** and **Mockups**. Basic shapes (rectangle, rounded rectangle, ellipse) cover most wireframe needs.
- **Grid:** *View → Grid* on. Set the grid size to **8 px** in the right-hand *Diagram* panel so everything follows the 8-point system (1 px in Draw.io = 1 dp in our spec).
- **Connectors:** select a connector and choose **Orthogonal** (or *Waypoints → Orthogonal*) in the *Style* panel for clean right-angle arrows.
- **Grouping:** use a **Container** or **Swimlane** (Basic / Advanced / Container shapes) to group screens or flowchart lanes.
- **Layout tools:** *Arrange → Layout* has vertical tree and horizontal flow layouts. Run them on the screen hierarchy, then tidy by hand.
- **Reuse:** once a component looks right (app bar, card, bottom nav), select it and click *+* in the **Scratchpad** to drag it into every screen.
