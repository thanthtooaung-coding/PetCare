# Flowchart Inventory (Phase 2)

## 1. Which flowcharts, and why

Eight flowcharts are proposed as a sensible breakdown of PetCare's processes. The number isn't an assignment requirement. Below is what each one covers and whether it is essential. Two required areas, **Grooming** and **Notifications/Reminders**, had no flowchart of their own in the proposal. They are covered as shown.

| Code | Flowchart | File | Essential? | Notes |
|---|---|---|---|---|
| FC1 | Main Application Flow | `main-application-flow.md` | **Essential** | The big picture: launch → session check → dashboard → each module. **Part B** covers reminder/notification delivery (section I). |
| FC2 | Registration & Login (Authentication) | `authentication-flow.md` | **Essential** | Splash → welcome → register / login / forgot password / logout, with validation. |
| FC3 | Pet Management | `pet-management-flow.md` | **Essential** | Add / view / edit / delete pet, photo upload. |
| FC4 | Feeding Schedule | `feeding-schedule-flow.md` | Recommended | Add / edit / delete / mark done / reminder. **FC4-G (Grooming)** is in the same file because it follows the same logic. |
| FC5 | Medical Records | `medical-record-flow.md` | Recommended | Same CRUD pattern, plus record types and vaccination/medication reminders. |
| FC6 | Care Routine & Checklist Generation | `care-routine-flow.md` | **Essential** | The core "personalised checklist" logic and progress calculation. |
| FC7 | Task Delegation (SMS) | `task-delegation-flow.md` | **Essential** | Select → compose → preview → send, with phone validation and cancel paths. |
| FC8 | Gesture Control | `gesture-control-flow.md` | **Essential** (desirable feature) | Three separate sub-charts: **8A Swipe Left → Delete**, **8B Swipe Right → Complete**, **8C Shake → Reset**. |

### Can any be combined?

- **FC4 + FC4-G (+ optionally FC5)** share the same pattern: list → add/edit form → validate → save → schedule reminder → refresh; delete → confirm. If your assignment has a page limit, draw **one generic "Pet Record Management" flowchart**. Use a first decision "Record type? Feeding / Grooming / Medical" and note the type-specific fields in each process box. If there is no page limit, keep them separate: they are easier to read and mark.
- **FC1 Part B (reminders)** can be its own page if FC1 gets too large.
- **FC2** should stay separate: it has the most validation branches.
- **FC8** must stay separate and clearly visible because it is the selected desirable feature. Draw 8A, 8B and 8C side by side on one page, each in its own **swimlane/container**.

**Minimum set if time is short:** FC1, FC2, FC3, FC6, FC7, FC8 (6 charts), plus a combined "Pet Record Management" chart for feeding/grooming/medical = **7 charts**.

## 2. Notation (use the same everywhere)

| Shape | Draw.io shape (Flowchart library) | Meaning | Label style |
|---|---|---|---|
| **Oval** (rounded terminator) | *Terminator* (or Ellipse) | Start / End | "Start", "End", or "End: Dashboard shown" |
| **Rectangle** | *Process* | An action the app or user does | Verb first: "Save pet to database" |
| **Diamond** | *Decision* | A yes/no (or multi-way) question | Question with "?": "Fields valid?" |
| **Parallelogram** | *Data* (input/output) | User enters data / app shows output | "Input: email, password" / "Show error message" |
| **Arrow** | Connector (orthogonal, block arrowhead) | Direction of flow | Label decision branches **Yes / No** (or the option name) |
| *(optional)* **Circle** | *On-page reference* | Jump point, to avoid long crossing lines | A, B, C… |
| *(optional)* **Rectangle with side bars** | *Predefined process* | Calls another flowchart | "→ FC3 Pet Management" |

Screens referenced in a box use their **S-ID**, e.g. "Show Home Dashboard (S06)".

### Colour code (optional, helps readability)

| Element | Fill | Border |
|---|---|---|
| Start/End oval | `#B2EFEC` (Primary Container) | `#00696B` |
| Process | `#FFFFFF` | `#3F4948` |
| Decision | `#F6EBD9` (cream) | `#6B5B45` |
| Input/Output | `#FFDBC8` (orange container) | `#9A4600` |
| Error output | `#FFDAD6` | `#BA1A1A` |
| Success output | `#C8E6C9` | `#2E7D32` |

Add a **legend** box in the bottom-right corner of every flowchart page.

## 3. How to read the step tables

Each flowchart file has a table:

| Column | Meaning |
|---|---|
| **ID** | Step code (e.g. `A3`). Write it small in the top-left of the shape if you like (helps marking). |
| **Shape** | OVAL / RECT / DIAM / PARA |
| **Label** | Text to put in the shape (keep it short) |
| **Next** | Where the arrow goes. For diamonds: `Yes → X`, `No → Y` |

After the table, each file gives a **layout plan** (columns and rows) and a **drawing sequence**.

## 4. General Draw.io drawing method for every flowchart

1. Add a new page and name it (e.g. `05 FC Feeding+Grooming`).
2. Turn on the grid (8 px). Choose *Arrange → Direction* or simply work **top to bottom**.
3. Standard sizes: Process 160 × 60, Decision 140 × 90, Terminator 140 × 50, Data 160 × 60. Vertical gap between shapes 40, horizontal gap between columns 80.
4. Place the **main ("happy") path in one straight vertical column** (the centre column).
5. Put **error/No branches** in a column to the **right**, and loop-back arrows on the **left** or right edge.
6. Connect shapes by hovering a shape and dragging from the blue arrow, or select two shapes and use *Arrange → Insert → Connector*… (or just drag). Set connectors to **Orthogonal** with **rounded** corners.
7. Label every arrow leaving a diamond (double-click the arrow and type "Yes"/"No").
8. For long loops, use *On-page reference* circles (A → A) instead of a line crossing the whole page.
9. Select all → *Arrange → Align → Center* for the main column, and *Arrange → Distribute → Vertically*.
10. Add the title (Title: "FC6 — Care Routine & Checklist Generation") and the legend.
11. Export later with *File → Export as → PNG/PDF* (border 16, "Selection only" off).
