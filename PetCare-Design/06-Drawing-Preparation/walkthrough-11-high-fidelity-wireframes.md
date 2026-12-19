# Walkthrough — Page `11 - High-Fidelity Phone Wireframes`

Click-by-click guide. You apply every style yourself. **Start only after Review 5** (low-fi approved).
**Page size: 3200 × 8640.** That's page 10's area plus Row 6 (dialogs & sheets) at y 7480 and 8040.
**Estimated time:** 6–8 hours.
**Rule:** don't move anything. Every position stays as on page 10 (`walkthrough-10-low-fidelity-wireframes.md`). You change only colours, type, icons and text.

---

## Step 1 — Duplicate the page (5 min)
1. Right-click the tab `10 - Low-Fidelity Wireframes` → **Duplicate**.
2. Rename the copy `11 - High-Fidelity Phone Wireframes` and drag it after page 10.
3. *Diagram* tab → **Custom 3200 × 8640**.
4. Change the page header title to "11 — High-Fidelity Phone Wireframes (Material Design 3)".

## Step 2 — Restyle by component type (bulk method)

Select all shapes of one type across the page: Shift+click, or drag a selection box on a single frame. Then paste the style with *Edit Style*, or with Ctrl+Shift+C / Ctrl+Shift+V (copy/paste style). Work through the table top to bottom.

| Low-fi element | Hi-fi style string (paste via *Edit Style*; keep `container=1;` on frames) |
|---|---|
| Phone frame | `container=1;collapsible=0;rounded=0;whiteSpace=wrap;html=1;fillColor=#F8FAF9;strokeColor=#BEC9C8;` |
| Status bar / gesture bar | `fillColor=#F8FAF9;strokeColor=none;fontColor=#191C1C;fontFamily=Roboto;fontSize=10;` (gesture pill `#191C1C`) |
| Top / medium app bar | `fillColor=#F8FAF9;strokeColor=none;fontFamily=Roboto;fontSize=22;fontColor=#191C1C;align=left;spacingLeft=56;` · icons `#3F4948` |
| Filled button | `rounded=1;arcSize=50;fillColor=#00696B;strokeColor=none;fontColor=#FFFFFF;fontFamily=Roboto;fontSize=14;fontStyle=1;` |
| Outlined button | `rounded=1;arcSize=50;fillColor=none;strokeColor=#6F7979;fontColor=#00696B;fontFamily=Roboto;fontSize=14;fontStyle=1;` |
| Tonal button | `rounded=1;arcSize=50;fillColor=#F6EBD9;strokeColor=none;fontColor=#2B2116;fontFamily=Roboto;fontSize=14;fontStyle=1;` |
| Text button | `fillColor=none;strokeColor=none;fontColor=#00696B;fontFamily=Roboto;fontSize=14;fontStyle=1;` (danger: `fontColor=#BA1A1A;`) |
| Text field / dropdown / date / time | `rounded=1;arcSize=7;fillColor=#FFFFFF;strokeColor=#6F7979;align=left;spacingLeft=16;fontFamily=Roboto;fontSize=16;fontColor=#191C1C;` · label 12 pt `#3F4948` |
| Field in error | `strokeColor=#BA1A1A;strokeWidth=2;` + message 12 pt `#BA1A1A` |
| Chip selected / unselected | `rounded=1;arcSize=25;fillColor=#F6EBD9;strokeColor=none;fontColor=#2B2116;` / `fillColor=none;strokeColor=#6F7979;fontColor=#3F4948;` |
| Segmented button | Outline `#6F7979`, selected half `#F6EBD9` with ✓ |
| Pet / summary card | `rounded=1;arcSize=10;fillColor=#F6EBD9;strokeColor=none;` |
| Neutral card / list surface | `rounded=1;arcSize=8;fillColor=#F1F4F3;strokeColor=none;` |
| Progress card (S06) | `fillColor=#B2EFEC;` · ring track `#E5E9E8`, indicator `#00696B` 8 px |
| List rows | White, divider `#BEC9C8` 1 px; title 16 pt `#191C1C`, supporting 14 pt `#3F4948` |
| Completed task row | Checkbox `#00696B` + ✓, title strikethrough `#3F4948`, row `fillColor=#C8E6C9;opacity=40;` |
| Bottom nav | `fillColor=#EBEFEE;strokeColor=none;` · active pill `#B2EFEC` 64 × 32 · active icon `#002020` · labels 12 pt, active bold |
| FAB / extended FAB | `rounded=1;arcSize=29;fillColor=#B2EFEC;strokeColor=none;fontColor=#002020;` |
| Warning banner / chip | `fillColor=#FFDBC8;fontColor=#9A4600;` (icon warning `#9A4600`) |
| Error banner | `fillColor=#FFDAD6;fontColor=#BA1A1A;` |
| Snackbar | `rounded=1;arcSize=8;fillColor=#2D3131;strokeColor=none;fontColor=#EFF1F0;` · action `#80D4D6` |
| Scrim | `fillColor=#000000;opacity=32;strokeColor=none;` |
| Bottom sheet | `fillColor=#F1F4F3;strokeColor=none;` top corners 28 · handle `#6F7979` 32 × 4 |
| Image placeholders | Light fill `#B2EFEC` with a simple pet silhouette, or an image from your own computer (*Arrange → Insert → Image*) |
| Icons | Material Symbols Rounded 24 (*More shapes → Material Design Icons* or Google's Material Symbols SVGs), colour `#3F4948`; primary/active `#00696B` |

## Step 3 — Screen-specific changes

| Screen | Change |
|---|---|
| S01 | Frame fill `#00696B`; logo and both texts white; spinner white |
| S02 | Cream blob (ellipse `#F6EBD9`, 320 × 260) behind the illustration at (20, 80), sent to back |
| S03 / S04 / S05 | Error examples in `#BA1A1A`; strength bar segments `#BA1A1A` / `#9A4600` / `#2E7D32` |
| S06 | Progress card `#B2EFEC`; stat cards `#F1F4F3`; pet cards `#F6EBD9`; "+ Add pet" card dashed `#6F7979` |
| S07 | Badge "2 pending" `#FFDBC8` / `#331200` |
| S10 | Header card `#F6EBD9`; tiles `#F1F4F3`; Allergies value `#BA1A1A` + warning icon |
| S11 / S12 / S18-P / S19 | Allergy warnings `#9A4600` on `#FFDBC8` |
| S13 | "Upcoming" card `#FFDBC8`, dates `#9A4600`; timeline dots `#00696B` |
| S15 | "Due today" chip `#FFDBC8`; "Overdue" chip `#FFDAD6` / `#BA1A1A` |
| S17 | R1 and R4 completed (tint + strikethrough); progress "3 of 5 done · 60%"; gesture arrows on R2 stay inside the frame (layer Frames); the shake note beside the frame goes on **Annotations**; snackbar position (16, 568) |
| S21 | Message field white; "Send via SMS" filled with a `send` icon |
| S22 | Permission banner `#FFDAD6`; unread dot 8 × 8 `#00696B` |
| S23 | "Log out" text and icon `#BA1A1A`; Derived tag on the frame label |
| B01 / B03 | Sheet `#F1F4F3`; scrim 32% black |

Replace every "Lorem"/grey bar with the sample data from the specs: Bella (Golden Retriever, 3 yrs, 28 kg), Max, Luna, and the times and amounts listed.

## Step 4 — Row 6: dialogs & sheets

1. Section title "Dialogs & sheets" (24 pt bold) at (80, 7400).
2. For each dialog, draw a **card 360 × 480** at the position below, as a container (`container=1;`), filled black at 32% opacity (the scrim). Put the label "D06 — Delete task?" above it at (Left, Top − 32).
3. Inside each card (relative coordinates):

| Part | x, y, w × h | Style |
|---|---|---|
| Dialog surface | 24, 120, 312 × 240 | `rounded=1;arcSize=12;fillColor=#E5E9E8;strokeColor=none;` |
| Icon | 168, 144, 24 × 24 | `#BA1A1A` for delete icons; D07 `#9A4600` on a 40 circle `#FFDBC8` at (160, 136); others `#00696B` |
| Title | 48, 176, 264 × 32 | 22 pt `#191C1C`, centred |
| Body | 48, 216, 264 × 72 | 14 pt `#3F4948`, centred, wrap |
| Buttons | y 304, h 40, right-aligned (positions in the table) | Text buttons, 14 pt bold |

**Exception, D01** (long body, four lines): make the surface (24, 104, 312 × 272), icon y 128, title y 160, body (48, 200, 264 × 104), buttons at **y 336**.

| ID | Card at (Left, Top) | Icon | Title | Body | Left button | Right button |
|---|---|---|---|---|---|---|
| D01 | (80, 7480) | delete | Delete Bella? | This also deletes Bella's feeding schedules, medical records, grooming tasks, routines and reminders. This can't be undone. | "Cancel" 72 × 40 at (160, **336**), `#00696B` | "Delete" 72 × 40 at (240, **336**), `#BA1A1A` |
| D02 | (520, 7480) | delete | Delete schedule? | 'Dry kibble — salmon' and its reminders will be removed. | "Cancel" 72 × 40 at (160, 304), `#00696B` | "Delete" 72 × 40 at (240, 304), `#BA1A1A` |
| D03 | (960, 7480) | delete | Delete record? | 'Rabies vaccination (12 Dec)' will be removed. This can't be undone. | "Cancel" 72 × 40 at (160, 304), `#00696B` | "Delete" 72 × 40 at (240, 304), `#BA1A1A` |
| D04 | (1400, 7480) | delete | Delete grooming task? | 'Nail trimming' and its reminders will be removed. | "Cancel" 72 × 40 at (160, 304), `#00696B` | "Delete" 72 × 40 at (240, 304), `#BA1A1A` |
| D05 | (1840, 7480) | delete | Delete routine? | 'Bella's daily care' will be removed from future checklists. Past history is kept. | "Cancel" 72 × 40 at (160, 304), `#00696B` | "Delete" 72 × 40 at (240, 304), `#BA1A1A` |
| D06 | (2280, 7480) | delete | Delete task? | 'Evening walk' will be removed from Bella's routine. Past history is kept. | "Cancel" 72 × 40 at (160, 304), `#00696B` | "Delete" 72 × 40 at (240, 304), `#BA1A1A` |
| D07 | (80, 8040) | restart_alt | Reset today's checklist? | 3 completed tasks will be marked as pending. Your tasks and history won't be deleted. | "Cancel" 72 × 40 at (168, 304), `#00696B` | "Reset" 64 × 40 at (248, 304), `#BA1A1A` |
| D08 | (520, 8040) | — | Discard changes? | Your changes won't be saved. | "Keep editing" 104 × 40 at (120, 304), `#00696B` | "Discard" 80 × 40 at (232, 304), `#BA1A1A` |
| D10 | (1400, 8040) | logout | Log out of PetCare? | Your pets and records stay saved on this phone. | "Cancel" 72 × 40 at (152, 304), `#00696B` | "Log out" 80 × 40 at (232, 304), `#BA1A1A` |
| D11 | (1840, 8040) | notifications | Allow reminders? | PetCare needs permission to remind you about feeding, medicine and care tasks. | "Not now" 80 × 40 at (160, 304), `#00696B` | "Allow" 64 × 40 at (248, 304), `#00696B` (text button, bold) |
| D12 | (2280, 8040) | photo_camera | Camera access is off | Allow camera access in Settings to take a pet photo, or choose one from your gallery. | "Cancel" 72 × 40 at (112, 304), `#00696B` | "Open settings" 120 × 40 at (192, 304), `#00696B` (text button, bold) |

**D09 — Date & time picker** at (960, 8040). Two parts in one card:
- **Date picker** (24, 24, 312 × 300), `#E5E9E8` arc 28:
  - "Select date" (12 pt) at (48, 40)
  - "Sat, 19 Dec" (28 pt) at (48, 60)
  - Month row "December 2026  ‹ ›" at (48, 112)
  - A 7 × 5 grid of 36 × 32 day cells from (48, 140). Selected day: a `#00696B` circle with white text
  - "Cancel" and "OK" at (200, 284) and (264, 284)
- **Time picker** (24, 336, 312 × 128):
  - "Select time" at (48, 348)
  - Two 96 × 56 boxes "10" and "00" at (64, 372) and (184, 372), the first one `#B2EFEC`
  - "OK" at (264, 432)

**B02 — Photo source sheet** at (2720, 7480):
- Card as above
- Sheet (0, 232, 360 × 248) `#F1F4F3`, top corners 28
- Handle (164, 244, 32 × 4)
- Title "Pet photo" 16 pt bold at (16, 264)
- Four rows of 48 from y 296: `photo_camera` Take photo · `image` Choose from gallery · `delete` Remove photo (`#BA1A1A`) · Cancel

Destructive actions (Delete, Reset, Log out, Discard) are `#BA1A1A`. Cancel, Keep editing and Not now are `#00696B`.

## Step 5 — Self-check, then ask for Review 6
- ☐ Positions identical to page 10 (spot-check 5 frames in the *Arrange* panel)
- ☐ Only palette colours; no `#FFB37A` on text; nothing under 12 pt except counters and IDs
- ☐ All 12 dialogs + B02 in Row 6, with action-named buttons and exact texts
- ☐ Bottom nav identical on every frame that has it; correct active item
- ☐ One icon family, 24 dp
- ☐ Saved, uncompressed

Then tell me **"review page 11"**.
