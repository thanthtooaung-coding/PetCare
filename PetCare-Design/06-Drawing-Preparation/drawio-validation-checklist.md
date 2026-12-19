# Draw.io Validation Checklist (Phase 6 — reviewing your diagrams)

Use this list to check your own pages before asking me for a review. When you send `PetCare-Design.drawio`, I run the same checks and report each finding as an instruction for you to apply. **I don't edit your file.**

## 1. How I review your file

| Step | Method | Needs |
|---|---|---|
| 1. Read structure | Parse the `.drawio` XML (Python). Uncompressed files are easiest. Compressed pages are decoded with the standard deflate + base64 method | Nothing extra |
| 2. Automated checks | Count shapes by type. Find edges with a missing source or target. Find overlapping shapes (bounding boxes). Find text that probably overflows its shape (label length vs width). List the IDs found (S01–S24, G01–G12, step IDs) and the expected IDs that are missing | Nothing extra |
| 3. Render | Export the page to PNG with the Draw.io Desktop CLI (`draw.io.exe -x -f png -p <page number, from 1> …`) into a **temporary folder outside your project**, then look at it | Draw.io Desktop 32.8.8 ✔ installed |
| 4. Skill checks | `validate.py <file> --json` (structural lint: dangling edges, overlaps, edges through shapes) and `drawiodiff.py` between review rounds. Never its generation tools | Draw.io Skill 3.5.1 ✔ installed |
| 5. Compare to spec | Check every item against the Markdown source for that page | — |
| 6. Report | Numbered findings: **severity** (Must fix / Should fix / Nice to have) · **where** (page, shape label or ID) · **what to do** | — |

Rendered PNGs are for my inspection only. They aren't saved in your project and aren't deliverables.

## 2. Checks for every page
- ☐ Page tab name matches `page-organisation.md` exactly, and the page sits in the right position (00–13)
- ☐ Page title, subtitle, divider and footer present
- ☐ Only palette colours (`04-Design-System/color-palette.md` §1, plus the diagram-only colours in §6); no soft orange `#FFB37A` on text
- ☐ Roboto everywhere; no text under 11–12 pt (except step-ID tags)
- ☐ No overlapping shapes (unless intentionally layered, e.g. a swipe row over its background)
- ☐ No clipped text: every label fits inside its shape
- ☐ Aligned to the 8 px grid; consistent gaps
- ☐ Annotations on the *Annotations* layer; guides on the *Guides* layer (hidden for export)

## 3. Flowchart pages (02–09)
- ☐ All step IDs from the source `.md` table present, each exactly once
- ☐ Correct shape per step: OVAL = Terminator, RECT = Process, DIAM = Decision, PARA = Data, Predefined Process for "→ FCx"
- ☐ One Start per flowchart (FC8: one shared start GS0); every path ends at an End oval or a jump circle
- ☐ Every Decision has ≥ 2 exits, all labelled (Yes/No, Confirm/Cancel, option names)
- ☐ Every connector has a source, a target and an arrowhead pointing in the direction of flow
- ☐ No connector passes through a shape; any line crossings use arc hops
- ☐ Matching jump circles come in pairs (same letter, both ends)
- ☐ Error outputs red, success outputs green; legend present
- ☐ FC7: Android steps (SM11, SM12, SM23, SM24, SM26) are inside the "Android system" lane
- ☐ FC8: three separate vertical lanes; A7, B6 and C9 emphasised; note says reset deletes nothing; thresholds titled as *design decisions*

## 4. Screen hierarchy (01)
- ☐ All 24 screens with exact IDs and names; 5 top-level screens inside the nav container
- ☐ S05 and S23 tagged "Derived"; optional screens tagged `[OPTIONAL]`
- ☐ Every edge in `screen-hierarchy.md` §2 is represented (or covered by a note)
- ☐ S17 gesture marker present

## 5. Wireframe pages (10–13)
- ☐ Frames exactly 360 × 800 (phone) / 1280 × 800 (tablet), or taller with a fold line
- ☐ Frame labels "Sxx — Name" with no invented IDs; variants labelled as variants
- ☐ Bottom nav only on S06, S07, S17, S22, S23, with the correct active item; tablets use the Navigation Rail
- ☐ 16 dp side margins (24 on tablet); fields 56 tall; touch targets ≥ 48
- ☐ Every tappable element numbered with its destination
- ☐ States present: at least one empty, error, loading and success example; all dialogs D01–D12 on page 11
- ☐ Hi-fi positions identical to low-fi
- ☐ Gesture states use the exact sample data and numbers; snackbars at y 568 on S17

## 6. Cross-page consistency
- ☐ Same screen names everywhere (hierarchy boxes = frame labels = flowchart references)
- ☐ Dialog texts on page 11 = dialog texts in the flowcharts (e.g. D06 = FC8 A6, D07 = FC8 C8)
- ☐ Bottom nav labels identical on every phone frame: Home · Pets · Care · Alerts · Profile
- ☐ Gesture behaviour identical on pages 09, 11 (S17 annotations) and 13
- ☐ Requirements tick-list in `05-Validation/requirements-mapping.md` fully ticked

## 7. Report format you'll receive

```
Page 09 — FC8 Gesture Controls
1. [Must fix]   Lane B, B6 "Already completed?": the "No" exit has no label → add "No" on the arrow to B8.
2. [Should fix] Lane C, C11 text is clipped → widen the shape to 180 or shorten it to "Set today's tasks to PENDING".
3. [Nice]       Connector A4 → A99 crosses A8 → route it along x 550.
Missing IDs: C14.
```
