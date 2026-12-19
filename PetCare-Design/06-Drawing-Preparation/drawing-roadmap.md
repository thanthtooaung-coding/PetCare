# Drawing Roadmap

> **Step-by-step walkthroughs** (exact shapes, positions, connectors, colours) exist for every page. Each one replaces the matching section of the older drawing guides; the old guides stay as background.
>
> | Page | Walkthrough | Page | Walkthrough |
> |---|---|---|---|
> | 00 | `walkthrough-00-design-system.md` | 07 | `walkthrough-07-care-routine-checklist-flow.md` |
> | 01 | `walkthrough-01-screen-hierarchy.md` | 08 | `walkthrough-08-task-delegation-flow.md` |
> | 02 | `walkthrough-02-main-application-flow.md` | 09 ★ | `walkthrough-09-gesture-controls-flow.md` |
> | 03 | `walkthrough-03-authentication-flow.md` | 10 | `walkthrough-10-low-fidelity-wireframes.md` |
> | 04 | `walkthrough-04-pet-management-flow.md` | 11 | `walkthrough-11-high-fidelity-wireframes.md` |
> | 05 | `walkthrough-05-feeding-grooming-flow.md` | 12 | `walkthrough-12-tablet-wireframes.md` |
> | 06 | `walkthrough-06-medical-records-flow.md` | 13 ★ | `walkthrough-13-gesture-interaction-states.md` |
>
> Drawing order: 00 → 01 → 09 → 02–08 → 10 → 11 → 12 → 13. Track every page in `manual-drawing-progress.md`.

The order to work in, what to read for each step, and when to ask for a review. Tick progress in `manual-drawing-progress.md`.

## Ground rules
- **One file:** `PetCare-Design.drawio`, with 14 pages (tabs) in the order given in `page-organisation.md`.
- **You draw everything.** These guides only tell you what to draw, where and how. I review the `.drawio` file you save and give corrections for you to apply. I never overwrite your work.
- **IDs never change:** S01–S24, D01–D12, B01–B03, G01–G12, FC1–FC8 and the step IDs in `02-Flowcharts/*.md`.

## Phases

| Phase | What you do | Guide to follow | Source of truth | Output (in the one .drawio file) | Review gate |
|---|---|---|---|---|---|
| 0 | Install/verify Draw.io, set the grid, create the 14 pages | `drawio-setup-guide.md`, `page-organisation.md` | — | Empty pages with titles | — |
| 1 | Design system page | `design-system-drawing-guide.md` | `04-Design-System/*` | Page 00 | **Review 1:** colours, type and components before reuse |
| 2 | Screen hierarchy | `screen-hierarchy-drawing-guide.md` | `03-Wireframes/screen-hierarchy.md`, `screen-inventory.md` | Page 01 | **Review 2** |
| 3 | Flowcharts FC1–FC8 | `flowchart-drawing-guide.md` | `02-Flowcharts/*` | Pages 02–09 | **Review 3** after FC8 (do it early: it's the key diagram), **Review 4** after the rest |
| 4 | Low-fidelity phone wireframes | `wireframe-drawing-guide.md` (Part A) | `screen-specifications.md` | Page 10 | **Review 5:** layout check before hi-fi |
| 5 | High-fidelity phone wireframes | `wireframe-drawing-guide.md` (Part B) | `screen-specifications.md` + design system | Page 11 | **Review 6** |
| 6 | Tablet variants | `tablet-wireframe-guide.md` | spec "Tablet variant" sections, `spacing.md` §3 | Page 12 | **Review 7** |
| 7 | Gesture interaction states | `gesture-wireframe-drawing-guide.md` | `gesture-interaction-states.md` | Page 13 | **Review 8** |
| 8 | Final self-check | `drawio-validation-checklist.md` | `05-Validation/requirements-mapping.md` | Ticked checklist | **Final review** |

### Why this order
1. The **design system comes first** so every later page reuses the same pieces (via the Scratchpad).
2. The **hierarchy comes before the flowcharts** so screen IDs and navigation are fixed before any process diagram refers to them.
3. **FC8 (gestures)** is the selected desirable feature. Drawing and reviewing it early leaves time to fix it.
4. **Low-fi before hi-fi:** layout problems are cheap to fix in grey boxes.
5. **Gesture states last:** they reuse the hi-fi S17 frame.

## Suggested schedule (about 20–25 hours)

| Session | Work | Hours |
|---|---|---|
| 1 | Setup + Page 00 | 2–3 |
| 2 | Page 01 + Page 09 (FC8) | 3 |
| 3 | Pages 02–04 | 3 |
| 4 | Pages 05–08 | 3–4 |
| 5 | Page 10 (low-fi, 24 frames) | 3–4 |
| 6 | Page 11 (hi-fi) part 1: S01–S12 | 3 |
| 7 | Page 11 part 2: S13–S24 + dialogs | 3 |
| 8 | Pages 12 + 13 | 3 |
| 9 | Checklist + fixes | 1–2 |

## How to request a review
1. Save `PetCare-Design.drawio` (*File → Save*, keep the `.drawio` format, uncompressed if possible: *File → Properties → Compressed* off).
2. Tell me which page(s) to review, e.g. "review page 09".
3. I read the file's XML and check it against the Markdown spec and `drawio-validation-checklist.md`. If Draw.io Desktop is installed, I also export a PNG of that page to look at it. Corrections come back as a numbered list for you to apply.
