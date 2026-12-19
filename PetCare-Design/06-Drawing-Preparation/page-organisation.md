# Page Organisation — `PetCare-Design.drawio`

**One file, 14 pages (tabs), in this exact order.** Don't make separate `.drawio` files.

You create the file and its pages yourself:
1. In Draw.io: *File → New* → *Blank Diagram* → name it `PetCare-Design.drawio` → save it in `D:\GitHub\PetCare\PetCare-Design\`.
2. Double-click the first tab ("Page-1") and rename it `00 - Design System`.
3. Add each new page when you start drawing it: click **+** at the bottom (or right-click the tab bar → *Insert Page*). Rename it, then drag tabs to keep the order below.

## 1. Pages

| # | Page (tab) name | Custom page size (W × H px) | Orientation | Content | Walkthrough (exact coordinates) |
|---|---|---|---|---|---|
| 00 | `00 - Design System` | 2400 × 2000 | Landscape | Colours, type, spacing, components, navigation, dialogs | `walkthrough-00-design-system.md` |
| 01 | `01 - Screen Hierarchy` | 2400 × 1500 | Landscape | S01–S24 navigation map | `walkthrough-01-screen-hierarchy.md` |
| 02 | `02 - Main Application Flow` | 3000 × 1800 | Landscape | FC1 Part A + Part B | `walkthrough-02-main-application-flow.md` |
| 03 | `03 - Authentication Flow` | 2200 × 1900 | Landscape | FC2, 3 lanes | `walkthrough-03-authentication-flow.md` |
| 04 | `04 - Pet Management Flow` | 2000 × 1900 | Landscape | FC3, 5 columns | `walkthrough-04-pet-management-flow.md` |
| 05 | `05 - Feeding & Grooming Flow` | 2400 × 1900 | Landscape | FC4 (left) + FC4-G (right) | `walkthrough-05-feeding-grooming-flow.md` |
| 06 | `06 - Medical Records Flow` | 1800 × 2050 | Portrait | FC5 | `walkthrough-06-medical-records-flow.md` |
| 07 | `07 - Care Routine & Checklist Flow` | 2500 × 2400 | Landscape | FC6, 4 lanes | `walkthrough-07-care-routine-checklist-flow.md` |
| 08 | `08 - Task Delegation Flow` | 2200 × 1500 | Landscape | FC7, PetCare and Android lanes | `walkthrough-08-task-delegation-flow.md` |
| 09 | `09 - Gesture Controls Flow` | 1800 × 2250 | Portrait | FC8, shared start + 3 vertical lanes | `walkthrough-09-gesture-controls-flow.md` |
| 10 | `10 - Low-Fidelity Wireframes` | 3200 × 7400 | Portrait | 24 phone frames (+ variants) in grey | `walkthrough-10-low-fidelity-wireframes.md` (background: `wireframe-drawing-guide.md` Part A) |
| 11 | `11 - High-Fidelity Phone Wireframes` | 3200 × 8640 | Portrait | 24 hi-fi frames + dialogs/sheets row | `walkthrough-11-high-fidelity-wireframes.md` (background: Part B) |
| 12 | `12 - Tablet Wireframes` | 1520 × 3000 | Portrait | 3 tablet frames 1280 × 800 | `walkthrough-12-tablet-wireframes.md` |
| 13 | `13 - Gesture Interaction States` | 2400 × 4000 | Portrait | G01 + 3 sequences | `walkthrough-13-gesture-interaction-states.md` |

Sizes are starting points. If content grows, enlarge the page (*Diagram → Paper size*) rather than shrinking shapes.

## 2. Every page has the same header and footer

| Element | Position | Style |
|---|---|---|
| **Page title** | x 40, y 40, w 1200, h 48 | Text, Roboto 32 pt, bold, colour `#191C1C`. E.g. "09 — FC8 Gesture Controls Flow" |
| Subtitle | x 40, y 92, h 24 | Roboto 14 pt, `#3F4948`. E.g. "PetCare · Android (Java) · Material Design 3 · Source: 02-Flowcharts/gesture-control-flow.md" |
| Divider | y 128, full page width minus 80 | Line 1 px `#BEC9C8` |
| Content area | starts at y 160 | — |
| **Legend** (flowchart & hierarchy pages) | bottom-right corner, 320 × 200 | Rounded rectangle, white fill, `#BEC9C8` border |
| Footer | bottom-left, h 20 | Roboto 11 pt, `#6F7979`: "PetCare Design · Page NN of 13 · v1 · [date]" |

Make the header once on page 00. Select title + subtitle + divider → group (Ctrl+G) → add to the Scratchpad as "Page header". Then drag it onto every page and edit the text.

## 3. Consistent visual style across pages

| Item | Value (from `04-Design-System`) |
|---|---|
| Font | Roboto everywhere (Nunito optional for display headings only) |
| Flowchart text | 12 pt in shapes; 11 pt on connector labels |
| Shape stroke | 1.5 px |
| Connectors | Orthogonal, rounded, block arrowhead, `#3F4948` |
| Terminator fill / stroke | `#B2EFEC` / `#00696B` |
| Process | `#FFFFFF` / `#3F4948` |
| Decision | `#F6EBD9` / `#6B5B45` |
| Input/Output | `#FFDBC8` / `#9A4600` |
| Error output | `#FFDAD6` / `#BA1A1A` |
| Success output | `#C8E6C9` / `#2E7D32` |
| Predefined process | `#FFFFFF` / `#00696B` (double side bars) |
| Note | `#FFF8E1` / `#BEC9C8` |
| Swimlane header | per lane (see each flowchart); body fill `#FAFCFB` |

Save these as **custom styles**: select a styled shape → *Edit Style* → copy the style string. Or simply keep one of each in the Scratchpad.

## 4. Naming inside pages

- Frames: label above each frame, e.g. "S17 — Care Checklist" (Roboto 16 bold). Variants: "S14 — Add/Edit/View Medical Record · variant A (Add, Vaccination)".
- Flowchart shapes: optionally write the step ID (e.g. `A7`) in 9 pt at the shape's top-left corner. This makes reviews and marking easier.
- Gesture states: "G07 — Delete confirmation (D06)".

## 5. Linking pages (optional, nice for presentation)

Select a *Predefined Process* box, e.g. "→ FC3 Pet Management" on page 02. *Edit → Edit Link* (Alt+Shift+L) → choose *Page: 04 - Pet Management Flow*. Clicking it in view mode jumps to that page.
