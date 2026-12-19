# Walkthrough — Page `00 - Design System`

A click-by-click guide. You draw every shape. All positions are **absolute page coordinates in px** (1 px = 1 dp). Type them into the right-hand **Arrange** tab → *Geometry* (Left, Top, Width, Height).
**Page size: 2400 × 2000** (larger than the first estimate in `page-organisation.md`, so every component fits at real size).
**Estimated time:** 2–3 hours. Do it in the steps below and save after each one (Ctrl+S).

> **Tip: Edit Style.** Every shape has a *style string*. Select a shape → **Edit → Edit Style** (Ctrl+E) → replace the text → *Apply*. The style strings below give you exact colours and fonts in one paste. You can also set the same things by hand in the *Style* and *Text* tabs.

---

## Step 1 — Create the file and page (5 min)

1. Open Draw.io → *Create New Diagram* → *Blank Diagram*. File name `PetCare-Design.drawio`. Save to `D:\GitHub\PetCare\PetCare-Design\`.
2. Double-click the tab **Page-1** at the bottom → rename it `00 - Design System`.
3. Click empty canvas. In the right panel, **Diagram** tab:
   - *Grid* ✓, size **8**.
   - *Page View* ✓.
   - *Paper Size* → **Custom** → **2400 × 2000** px.
   - *Background*: white.
4. *File → Properties* → untick **Compressed** → OK. This keeps the file readable for my reviews.
5. *View → Layers* (Ctrl+Shift+L) → rename "Background" to **Content**, then add a layer **Guides**.

## Step 2 — Page header (5 min)

| # | What | Tool | Left | Top | W × H | Text / style |
|---|---|---|---|---|---|---|
| 1 | Title | *Text* (General) | 40 | 40 | 1200 × 48 | "00 — PetCare Design System" · Roboto **32**, bold, `#191C1C`, left-aligned |
| 2 | Subtitle | *Text* | 40 | 92 | 1600 × 24 | "PetCare · Android (Java) · Material Design 3 · Source: 04-Design-System/*.md" · Roboto 14, `#3F4948` |
| 3 | Divider | *Line* (General → horizontal line) | 40 | 128 | 2320 × 1 | Stroke `#BEC9C8`, 1 px |
| 4 | Footer | *Text* | 40 | 1960 | 800 × 20 | "PetCare Design · Page 00 of 13 · v1 · [today's date]" · Roboto 11, `#6F7979` |

Select items 1–3 → Ctrl+G (group) → left panel **Scratchpad** → click its **+** (it adds the selection). Double-click the new item and title it "Page header". You'll reuse it on all pages.

**Text style string** (paste via Edit Style, then change size/colour/bold per row):
```
text;html=1;align=left;verticalAlign=middle;whiteSpace=wrap;fontFamily=Roboto;fontSize=14;fontColor=#3F4948;
```

## Step 3 — Seven zone panels (10 min)

Draw each zone as a plain rounded rectangle (*not* a container, so shapes you place on top stay independent). After drawing all seven, select them and choose **Arrange → To Back**. Add a zone title text at each zone's (Left + 16, Top + 12), Roboto 18 bold, `#191C1C`.

| Zone | Title text | Left | Top | W × H |
|---|---|---|---|---|
| A | "A · Colour palette (M3 roles)" | 40 | 160 | 1120 × 600 |
| B | "B · Typography (M3 type scale, Roboto)" | 1200 | 160 | 1160 × 600 |
| C | "C · Spacing (8-point system)" | 40 | 800 | 560 × 600 |
| D | "D · Buttons & inputs" | 640 | 800 | 760 × 600 |
| E | "E · Cards & lists" | 1440 | 800 | 920 × 600 |
| F | "F · Navigation (phone & tablet)" | 40 | 1440 | 1160 × 464 |
| G | "G · Feedback (dialogs, snackbar, sheets, states)" | 1240 | 1440 | 1120 × 464 |

**Zone style:**
```
rounded=1;arcSize=2;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#BEC9C8;strokeWidth=1;
```
(`arcSize=2` gives about a 12 px corner on a large panel.)

---

## Step 4 — Zone A: colour swatches (30 min)

Each swatch is made of three shapes:
- **Square** 80 × 80 at (Left + 20, Top)
- **Role text** 120 × 16 at (Left, Top + 84), Roboto 11 bold, centred
- **Hex text** 120 × 16 at (Left, Top + 100), Roboto 10, centred, `#3F4948`

Above each row, add a **group label** at (row Left, row Top − 20), 400 × 16, Roboto 12 bold `#3F4948`.

**Swatch square style** (change `fillColor` per swatch):
```
rounded=1;arcSize=15;whiteSpace=wrap;html=1;fillColor=#00696B;strokeColor=#BEC9C8;strokeWidth=1;
```

Draw the first swatch (Primary). Select its 3 shapes → Ctrl+G. Then Ctrl+D (duplicate) and move it 136 px right for the next one; change the fill and the two texts.

| Group label (at row Left, Top − 20) | Block Left | Top | Role | Fill |
|---|---|---|---|---|
| **Primary** | 64 | 216 | Primary | `#00696B` |
| | 200 | 216 | On Primary | `#FFFFFF` |
| | 336 | 216 | Primary Container | `#B2EFEC` |
| | 472 | 216 | On Primary Container | `#002020` |
| **Secondary (warm cream)** | 64 | 368 | Secondary | `#6B5B45` |
| | 200 | 368 | Secondary Container | `#F6EBD9` |
| | 336 | 368 | On Secondary Container | `#2B2116` |
| **Accent (soft orange)** | 64 | 520 | Tertiary | `#9A4600` |
| | 200 | 520 | Tertiary Container | `#FFDBC8` |
| | 336 | 520 | Accent — indicator only | `#FFB37A` |
| | 472 | 520 | On Tertiary Container | `#331200` |
| **Surfaces** | 608 | 216 | Background / Surface | `#F8FAF9` |
| | 744 | 216 | Surface Container Low | `#F1F4F3` |
| | 880 | 216 | Surface Container | `#EBEFEE` |
| | 1016 | 216 | Surface Container High | `#E5E9E8` |
| **Text & outlines** | 608 | 368 | On Surface | `#191C1C` |
| | 744 | 368 | On Surface Variant | `#3F4948` |
| | 880 | 368 | Outline | `#6F7979` |
| | 1016 | 368 | Outline Variant | `#BEC9C8` |
| **Error & success** | 608 | 520 | Error | `#BA1A1A` |
| | 744 | 520 | Error Container | `#FFDAD6` |
| | 880 | 520 | Success | `#2E7D32` |
| | 1016 | 520 | Success Container | `#C8E6C9` |

**Contrast note:** a text box at (64, 672), 1072 × 64, Roboto 11, `#3F4948`:
> "Text contrast on white: Primary 6.5:1 ✓ · Tertiary 6.4:1 ✓ · Error 6.4:1 ✓ · Success 5.1:1 ✓ · On Surface Variant 9:1 ✓ · Outline = borders only · **Accent #FFB37A is never used for text (1.8:1)**."

**Save the colours:** select any shape → *Style* tab → *Fill* colour box → in the colour dialog, add each hex under *Custom*. They'll then be one click away on every page.

## Step 5 — Zone B: typography (20 min)

1. **Column headings** at Top 200 (each 24 tall, Roboto 12 bold `#3F4948`):
   - "Style" at Left 1224 (w 200)
   - "Size / line (sp)" at Left 1424 (w 120)
   - "Weight" at Left 1544 (w 120)
   - "Sample" at Left 1664 (w 672)
2. One row per style. In each row: three small texts (Roboto 12, `#3F4948`) at Lefts 1224, 1424, 1544, and the **sample text** at Left 1664 set in that style (font size = the first number, colour `#191C1C`; Medium = *bold off* but set `fontStyle=0` and use a "Roboto Medium" font if available, otherwise bold).

| Row Top | Height | Style | Size / line | Weight | Sample text |
|---|---|---|---|---|---|
| 232 | 48 | Display Small | 36 / 44 | Regular | PetCare |
| 284 | 40 | Headline Medium | 28 / 36 | Regular | Welcome back |
| 328 | 36 | Headline Small | 24 / 32 | Regular | Good morning, Alex |
| 368 | 36 | Title Large | 22 / 28 | Regular | Care |
| 408 | 32 | Title Medium | 16 / 24 | Medium | Today's tasks |
| 444 | 32 | Title Small | 14 / 20 | Medium | Basic info |
| 480 | 32 | Body Large | 16 / 24 | Regular | Morning walk |
| 516 | 32 | Body Medium | 14 / 20 | Regular | 07:00 · Exercise · Bella |
| 552 | 32 | Body Small | 12 / 16 | Regular | Enter a valid email address |
| 588 | 32 | Label Large | 14 / 20 | Medium | Save pet |
| 624 | 32 | Label Medium | 12 / 16 | Medium | Home |
| 660 | 32 | Label Small | 11 / 16 | Medium | 2/5 |

3. **Rule note** at (1224, 704), 1112 × 24, Roboto 11 italic: "Minimum readable text 12 sp (Label Small only for counters). In Draw.io 1 pt = 1 sp."

## Step 6 — Zone C: spacing (15 min)

1. **Spacing squares** (fill `#B2EFEC`, stroke `#00696B`), bottom edges all at y 920:

| Size | Left | Top | W × H |
|---|---|---|---|
| 4 | 64 | 916 | 4 × 4 |
| 8 | 92 | 912 | 8 × 8 |
| 12 | 124 | 908 | 12 × 12 |
| 16 | 160 | 904 | 16 × 16 |
| 24 | 200 | 896 | 24 × 24 |
| 32 | 248 | 888 | 32 × 32 |
| 40 | 304 | 880 | 40 × 40 |
| 48 | 368 | 872 | 48 × 48 |

   Under each square at Top 928, a 32 × 16 text (Roboto 10) with its number, centred under the square.
2. **Mini phone at 50% scale:** rectangle (64, 968) 180 × 400, white, stroke `#6F7979`. Inside it (all stroke `#BEC9C8`):
   - status bar (64, 968, 180 × 12) fill `#E5E9E8`
   - app bar (64, 980, 180 × 32) fill `#F8FAF9`
   - bottom nav (64, 1316, 180 × 40) fill `#EBEFEE`
   - gesture bar (64, 1356, 180 × 12) fill `#E5E9E8`
   - **Guides layer:** two red (`#BA1A1A`) dashed vertical lines at x 72 and x 236, from y 980 to y 1316. Label "16 dp margin" (Roboto 9) at (72, 1020).
3. **Notes** text at (272, 968), 304 × 200, Roboto 12, left/top aligned:
   > "• Touch target ≥ 48 × 48 dp
   > • Screen margin 16 (tablet 24)
   > • Field gap 16 · Section gap 24
   > • Card padding 16
   > • Phone frame 360 × 800 · Tablet 1280 × 800
   > • Status bar 24 · App bar 64 · Bottom nav 80"

## Step 7 — Zone D: buttons & inputs (30 min)

Draw each at real size. Under each component, add a caption: Roboto 10, `#6F7979`, 4 px below its bottom edge, text = the component name in the table.

| # | Component (caption) | Left | Top | W × H | How to draw |
|---|---|---|---|---|---|
| D1 | C-06 Filled button | 664 | 848 | 120 × 40 | Style below (Filled). Text "Save pet" |
| D2 | C-07 Outlined button | 800 | 848 | 120 × 40 | Outlined style. "Log in" |
| D3 | C-08 Text button | 936 | 848 | 80 × 40 | No fill, no stroke, text `#00696B`. "Cancel" |
| D4 | C-09 Tonal button | 1032 | 848 | 120 × 40 | Fill `#F6EBD9`, no stroke, text `#2B2116`. "Mark done" |
| D5 | C-10 Danger text button | 1168 | 848 | 80 × 40 | Like D3, text `#BA1A1A`. "Delete" |
| D6 | C-11 FAB | 664 | 912 | 56 × 56 | Rounded rect, `arcSize=29` (≈16 px), fill `#B2EFEC`, no stroke. Text "+" 24 pt `#002020` |
| D7 | C-11 Extended FAB | 736 | 912 | 144 × 56 | Same style, text "+  Add pet" 14 pt |
| D8 | C-13 Text field — normal | 664 | 992 | 280 × 56 | Field style. Inside: "Email" Roboto 16 `#3F4948`, left padding 16 |
| D9 | C-13 Text field — focused | 960 | 992 | 280 × 56 | Field style with `strokeColor=#00696B;strokeWidth=2;`. Value "alex@email.com" 16 pt. Floating label: a white-filled text "Email" 12 pt `#00696B` at (972, 984), 40 × 16, on top of the border |
| D10 | C-13 Text field — error | 664 | 1080 | 280 × 56 | `strokeColor=#BA1A1A;strokeWidth=2;`. Floating label "Email" in `#BA1A1A`. Value "alex@" · red ⓘ icon (24) at the right (912, 1096) |
| D10m | (error message) | 664 | 1140 | 280 × 16 | Text 12 pt `#BA1A1A`: "Enter a valid email address" |
| D11 | C-13 Password field | 960 | 1080 | 280 × 56 | Field style. "••••••••" + eye icon 24 at (1200, 1096). Caption: "eye icon = password visibility toggle" |
| D12 | C-14 Dropdown | 664 | 1176 | 280 × 56 | Field style, "Pet type", ▾ triangle 12 at (916, 1198) |
| D13 | C-16 Switch ON | 960 | 1188 | 52 × 32 | Rounded rect `arcSize=50`, fill `#00696B`. Knob: white circle 24 at (984, 1192) |
| D14 | C-16 Switch OFF | 1028 | 1188 | 52 × 32 | Fill `#E5E9E8`, stroke `#6F7979` 2 px. Knob: circle 16 fill `#6F7979` at (1036, 1196) |
| D15 | C-17 Checkbox | 1100 | 1180 | 48 × 48 | Dashed square (touch area), stroke `#BEC9C8`, no fill. Inside: 18 × 18 square at (1115, 1195), fill `#00696B`, arc 2, white "✓" 12 pt |
| D16 | C-18 Filter chip selected | 664 | 1256 | 96 × 32 | Rounded `arcSize=25` (≈8 px), fill `#F6EBD9`, no stroke. Text "✓ Pending" 14 pt `#2B2116` |
| D17 | C-18 Filter chip unselected | 776 | 1256 | 112 × 32 | No fill, stroke `#6F7979`. "Completed" `#3F4948` |

**Styles:**
```
Filled:   rounded=1;arcSize=50;whiteSpace=wrap;html=1;fillColor=#00696B;strokeColor=none;fontColor=#FFFFFF;fontFamily=Roboto;fontSize=14;fontStyle=1;
Outlined: rounded=1;arcSize=50;whiteSpace=wrap;html=1;fillColor=none;strokeColor=#6F7979;fontColor=#00696B;fontFamily=Roboto;fontSize=14;fontStyle=1;
Field:    rounded=1;arcSize=7;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#6F7979;strokeWidth=1;align=left;spacingLeft=16;fontFamily=Roboto;fontSize=16;fontColor=#191C1C;
```
(`arcSize=50` makes a fully rounded pill. `arcSize=7` on a 56-tall field gives about a 4 px corner.)

## Step 8 — Zone E: cards & lists (30 min)

| # | Component | Left | Top | W × H | Build |
|---|---|---|---|---|---|
| E1 | C-22 Pet card | 1464 | 848 | 120 × 140 | Rounded rect `arcSize=12`, fill `#F6EBD9`, no stroke. Circle 56 (fill `#B2EFEC`) at (1496, 860). "Bella" 14 bold centred at y 924. "Dog · 3 yrs" 12 `#3F4948` at y 944 |
| E2 | C-24 Stat card | 1600 | 848 | 104 × 88 | Fill `#F1F4F3`, arc ≈12. Icon 24 at (1612, 860). "5" 24 pt at (1612, 884). "Today" 12 pt at (1612, 912) |
| E3 | C-25 Progress card | 1720 | 848 | 328 × 112 | Fill `#B2EFEC`, arc ≈16. **Ring:** circle 72 at (1736, 868), no fill, stroke `#E5E9E8` 8 px; then an *Arc* shape (Basic → Arc, or Advanced → *Partial circle*) same size, stroke `#00696B` 8 px, set to 60%. "60%" 16 bold centred in the ring. Text "3 of 5 tasks done today" 14 pt at (1824, 876). Text button "View checklist" `#00696B` at (1824, 912) |
| E4 | C-26 Task row — pending | 1464 | 1016 | 360 × 72 | White rect, bottom divider `#BEC9C8`. Checkbox 18 (stroke `#3F4948` 2 px, no fill) at (1479, 1043). "Breakfast — 200 g kibble" 16 pt at (1520, 1028). "08:00 · Feeding · Bella" 14 pt `#3F4948` at (1520, 1052). Category icon 24 at (1752, 1040). ⋮ at (1792, 1040) |
| E5 | C-26 Task row — completed | 1464 | 1112 | 360 × 72 | Copy E4. Fill `#C8E6C9` with *Opacity* 40%. Checkbox filled `#00696B` + ✓. Title "Morning walk" with **strikethrough** (Text tab), colour `#3F4948` |
| E6 | C-26 Swipe background — Complete | 1848 | 1016 | 360 × 72 | Fill `#B2EFEC`. Icon ✓-circle 24 `#00696B` at (1872, 1040). "Complete" 14 bold `#00696B` at (1904, 1040) |
| E7 | C-26 Swipe background — Delete | 1848 | 1112 | 360 × 72 | Fill `#FFDAD6`. Bin icon 24 `#BA1A1A` at (2160, 1136). "Delete" 14 bold `#BA1A1A`, right-aligned, ending at x 2148 |
| E8 | C-23 Pet list item | 1464 | 1208 | 360 × 72 | Avatar circle 40 at (1480, 1224). "Bella" 16 at (1536, 1220). "Dog · Golden Retriever · 3 yrs" 14 at (1536, 1244). Badge "2 pending" (fill `#FFDBC8`, text `#331200`, 12 pt, 72 × 20) at (1712, 1234). "›" at (1800, 1236) |
| E9 | C-29 Reminder item | 1848 | 1208 | 360 × 72 | Circle 40 fill `#FFDBC8` with a pill icon at (1864, 1224). "Apoquel – Bella" 16 bold at (1920, 1220). "Today 21:00" 14 at (1920, 1244). Unread dot 8 `#00696B` at (2184, 1240) |

Captions under each, as in Zone D. For the 72-tall rows E4–E9, put the caption 2 px under the row; the 24 px gap between rows leaves room for it.

## Step 9 — Zone F: navigation (30 min)

### F1 — C-01 Top app bar (64, 1488, 360 × 64)
Fill `#F8FAF9`, stroke `#BEC9C8`.
- ← icon 24 at (80, 1508)
- Title "Pet details" Roboto 22 at (128, 1504), 200 × 32
- Edit icon 24 at (344, 1508) · ⋮ icon 24 at (384, 1508)

### F2 — C-02 Medium app bar (64, 1576, 360 × 112)
- Avatar circle 40 at (368, 1588)
- Title "Good morning, Alex" Roboto 24 at (80, 1640), 300 × 32

### F3 — C-03 Bottom navigation (448, 1488, 360 × 80)
Fill `#EBEFEE`, no stroke. Five cells, each 72 wide.

| Cell | Cell Left | Icon (24 × 24) at | Label (72 × 16, Roboto 12, centred) at | Extra |
|---|---|---|---|---|
| Home (**active**) | 448 | (472, 1500) | (448, 1536) | **Pill** 64 × 32, fill `#B2EFEC`, `arcSize=50`, at (452, 1496), drawn *behind* the icon (Arrange → To Back, then bring the bar behind it). Icon filled `#002020`, label bold |
| Pets | 520 | (544, 1500) | (520, 1536) | |
| Care | 592 | (616, 1500) | (592, 1536) | |
| Alerts | 664 | (688, 1500) | (664, 1536) | Badge: circle 16 fill `#BA1A1A` at (702, 1494), white "2" 10 pt |
| Profile | 736 | (760, 1500) | (736, 1536) | |

Icons: home, pets (paw), checklist, bell, person. Search the shape panel, or type the symbol name in a 24 square.

### F4 — C-05 Segmented button (448, 1600, 328 × 40)
Two rectangles 164 × 40: the left one fill `#F6EBD9` with "✓ Today", the right one white with "This week". Outer stroke `#6F7979`, outer corners rounded (draw one pill rectangle 328 × 40 `arcSize=50` as the outline, then a vertical divider line at x 612).

### F5 — C-04 Navigation rail (856, 1480, 80 × 384)
Fill `#EBEFEE`.
- FAB 56 × 56 (fill `#B2EFEC`, arc ≈16) at (868, 1496)
- Destinations from Top 1584, each 56 tall: icon 24 at (884, Top + 4), label (856, Top + 32, 80 × 16)
  - Home 1584 (**active**: pill 56 × 32 `#B2EFEC` at (868, 1584)) · Pets 1640 · Care 1696 · Alerts 1752 · Profile 1808
- Caption: "Tablet ≥ 600 dp: rail replaces bottom nav".

## Step 10 — Zone G: feedback (30 min)

| # | Component | Left | Top | W × H | Build |
|---|---|---|---|---|---|
| G1 | C-33 Dialog | 1264 | 1488 | 312 × 200 | Rounded rect `arcSize=14` (≈28 px), fill `#E5E9E8`, no stroke. Bin icon 24 `#BA1A1A` centred at (1408, 1512). "Delete task?" 24 pt centred at y 1544. Body "'Evening walk' will be removed from Bella's routine. Past history is kept." 14 pt `#3F4948` at (1288, 1584), 264 × 48. Buttons right-aligned at y 1640: "Cancel" `#00696B` (1416, 1640, 72 × 40), "Delete" `#BA1A1A` (1496, 1640, 64 × 40) |
| G2 | C-34 Snackbar | 1600 | 1488 | 328 × 48 | Fill `#2D3131`, arc ≈4. "'Breakfast' completed" 14 pt `#EFF1F0` at left (padding 16). "Undo" 14 bold `#80D4D6` at (1872, 1500) |
| G3 | Scrim sample | 1600 | 1560 | 120 × 72 | Fill `#000000`, *Opacity* 32%. Caption "Scrim 32%" |
| G4 | C-39 Inline banner | 1736 | 1560 | 328 × 48 | Fill `#FFDAD6`, arc ≈12. Bell-off icon `#BA1A1A` at (1752, 1572). "Reminders are off" 14 pt at (1784, 1572). "Turn on" `#00696B` at (1992, 1572) |
| G5 | C-35 Bottom sheet | 1264 | 1712 | 360 × 144 | Rectangle with only the top corners rounded (Edit Style: `rounded=1;arcSize=20;` then cover the bottom corners with a 360 × 32 rectangle of the same fill, no stroke). Fill `#F1F4F3`. Drag handle 32 × 4 `#6F7979` at (1428, 1724). "Quick add task" 16 bold at (1288, 1744) |
| G6 | C-36 Empty state | 1640 | 1648 | 240 × 208 | Placeholder 96 × 96 (rect with a diagonal ×, stroke `#BEC9C8`) at (1712, 1656). "No pets yet" 16 bold centred at y 1760. Hint 12 pt at y 1784. Filled button 120 × 36 "Add pet" at (1700, 1812) |
| G7 | C-37 Loading | 1904 | 1648 | 200 × 120 | Circle 40 (stroke `#00696B` 4 px, an open arc) at (1984, 1656). Three skeleton bars `#E5E9E8` arc ≈4: (1920, 1712, 168 × 12), (1920, 1732, 120 × 12), (1920, 1752, 144 × 12) |
| G8 | C-41 Gesture hint card | 1904 | 1784 | 328 × 96 | Fill `#F6EBD9`, arc ≈16. Swipe icon 24 at (1920, 1796). Three lines of 12 pt at x 1952: "→ Swipe right to complete" (y 1794) · "← Swipe left to delete" (y 1814) · "📳 Shake to reset today" (y 1834; use a vibration icon instead of an emoji if you have one). "Got it" `#00696B` bold at (2160, 1852) |

## Step 11 — Save components to the Scratchpad (15 min)

For each item below: select its shapes → Ctrl+G → Scratchpad **+** → double-click the new tile → title it.

`Page header` · `C-01 Top app bar` · `C-02 Medium app bar` · `C-03 Bottom nav` · `C-04 Nav rail` · `C-05 Segmented` · `C-06 Filled btn` · `C-07 Outlined btn` · `C-08 Text btn` · `C-09 Tonal btn` · `C-11 FAB` · `C-11 Ext FAB` · `C-13 Field` · `C-13 Field error` · `C-13 Password` · `C-14 Dropdown` · `C-16 Switch` · `C-17 Checkbox` · `C-18 Chip` · `C-22 Pet card` · `C-24 Stat card` · `C-25 Progress card` · `C-26 Task row` · `C-26 Swipe Complete` · `C-26 Swipe Delete` · `C-23 Pet list item` · `C-29 Reminder` · `C-33 Dialog` · `C-34 Snackbar` · `C-35 Sheet` · `C-36 Empty` · `C-39 Banner` · `C-41 Hint card`

Also add two templates (you'll draw them on page 10, but you can make them now off-page, e.g. at x 2500):
- **Phone frame:** rectangle 360 × 800, white, stroke `#BEC9C8`, plus a 360 × 24 status bar (`#E5E9E8`) at the top and a 360 × 24 gesture bar at the bottom with a 108 × 4 pill.
- **Tablet frame:** rectangle 1280 × 800, plus a 1280 × 24 status bar.

Store both in the Scratchpad, then delete them from the page.

*(Scratchpad tip: export it via the Scratchpad's ✎ edit icon → Export, and save the file next to the project as a backup.)*

## Step 12 — Self-check, then ask for Review 1
- ☐ 7 zones, nothing sticking out of its panel (zoom out: Ctrl+Shift+H fits the page)
- ☐ All 23 swatches with the exact hex values; Accent labelled "indicator only"
- ☐ 12 type rows at the correct sizes
- ☐ Button heights 40, FAB 56, fields 56, checkbox touch area 48
- ☐ Bottom nav labels: Home · Pets · Care · Alerts · Profile; Home active; Alerts badge
- ☐ Captions under every component
- ☐ Components saved in the Scratchpad
- ☐ File saved, uncompressed

Then tell me **"review page 00"**.
