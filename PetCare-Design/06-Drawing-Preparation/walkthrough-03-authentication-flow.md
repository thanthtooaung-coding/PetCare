# Walkthrough — Page `03 - Authentication Flow` (FC2)

Click-by-click guide. You draw every shape and connector. **Logic and step IDs:** `02-Flowcharts/authentication-flow.md` (labels below are taken from it, shortened only where noted). 
**Page size: 2200 × 1900.** Rows: **y = 220 + row × 110** (centre). All positions are **Left, Top, W × H** in absolute page px. Type them in *Arrange → Geometry*.

**Estimated time:** 2½ hours. Styles, connector rules and the legend are the same as page 09: see `walkthrough-09-gesture-controls-flow.md` Step 2 (style strings) and Step 9 (exit/entry codes).

---

## Step 1 — Add the page

1. Click **+** at the bottom → rename the tab `03 - Authentication Flow` → drag it into position (order 00 → 13).
2. *Diagram* tab: Grid 8 · Paper size **Custom 2200 × 1900** · white background.
3. Layers: **Lanes** (bottom; lock it after drawing lanes/containers) · **Content** · **Annotations**.
4. Paste the **Page header** from the Scratchpad at (40, 40). Title: "03 — FC2 Authentication Flow". Subtitle: "Registration · Login · Forgot Password (derived) · Logout (derived) · Source: 02-Flowcharts/authentication-flow.md".
5. Footer at (40, 1860): "PetCare Design · Page 03 of 13 · v1 · [date]" (Roboto 11, `#6F7979`).

## Step 2 — Lanes, containers, legend and notes (on layer **Lanes** for lanes/containers, **Content** for the rest)

| Item | Shape | Left | Top | W × H | Text / fill |
|---|---|---|---|---|---|
| Legend panel | Rectangle (white, stroke `#BEC9C8`) | 1760 | 160 | 320 × 220 | Title "Legend" + samples: Start/End, Process, Decision, Input/Output, Predefined process (other flowchart), Jump circle, Note, Error output, Success output |
| Lane A | Vertical swimlane | 60 | 500 | 540 × 1200 | Header "A · Registration", fill `#B2EFEC` |
| Lane B | Vertical swimlane | 640 | 500 | 1000 × 1200 | Header "B · Login & Forgot Password (Forgot Password = derived)", fill `#F6EBD9` |
| Lane C | Vertical swimlane | 1680 | 500 | 440 × 1200 | Header "C · Logout (derived)", fill `#E8E0F5` |
| Note "Validation rules" | Note | 60 | 1720 | 1580 × 140 | Copy the validation-rules table from the source (name, email, phone, password, confirm, security answer) |

The shared start sits at x 760, straight above L1 (this replaces the x 820 in `flowchart-drawing-guide.md`, so "Log in" is a straight line).

Swimlane / container style (change `fillColor` per lane; use `horizontal=0;` for a lane whose header is on the left):
```
swimlane;startSize=40;whiteSpace=wrap;html=1;fillColor=#B2EFEC;swimlaneFillColor=#FFFFFF;strokeColor=#BEC9C8;fontFamily=Roboto;fontSize=14;fontStyle=1;
```
Lock the **Lanes** layer before Step 3, so shapes are not pulled inside the lanes (their coordinates would become relative).

## Step 3 — Shapes: Shared start

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| A0 | Terminator | 690 | 195 | 140 × 50 | Start: no saved session (from FC1 M3) |  |
| A0a | Data | 680 | 300 | 160 × 60 | Show Welcome (S02): "Create account" / "Log in" |  |
| A0b | Decision | 690 | 395 | 140 × 90 | Which button? |  |

### Shapes: Lane A — Registration

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| R1 | Data | 120 | 630 | 160 × 60 | Show Registration screen (S04) |  |
| R2 | Data | 100 | 740 | 200 × 60 | Input: full name, email, phone, password, confirm password, security question & answer, accept … |  |
| R2a | Process | 360 | 740 | 160 × 60 | (side action) Tap eye icon → show/hide password text |  |
| R3 | Process | 120 | 850 | 160 × 60 | Tap "Create account"; check every field against the rules |  |
| R4 | Decision | 130 | 945 | 140 × 90 | All fields valid? |  |
| R5 | Data | 360 | 960 | 160 × 60 | Show error text under each invalid field; focus first error | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| R6 | Decision | 130 | 1055 | 140 × 90 | Email already registered? |  |
| R7 | Data | 360 | 1070 | 160 × 60 | Show "An account with this email already exists" + "Log in instead" link | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| R8 | Process | 120 | 1180 | 160 × 60 | Show loading; hash password & answer; save User |  |
| R9 | Decision | 130 | 1275 | 140 × 90 | Saved successfully? |  |
| R10 | Data | 360 | 1290 | 160 × 60 | Show error snackbar "Couldn't create account. Try again." | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| R11 | Process | 120 | 1400 | 160 × 60 | Create login session |  |
| R12 | Data | 120 | 1510 | 160 × 60 | Show success snackbar "Welcome to PetCare, {name}!" | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |
| R13 | Terminator | 130 | 1625 | 140 × 50 | End: Home Dashboard (S06) — empty state "Add your first pet" |  |

### Shapes: Lane B — Login & Forgot Password

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| L1 | Data | 680 | 630 | 160 × 60 | Show Login screen (S03) |  |
| L2 | Data | 680 | 740 | 160 × 60 | Input: email, password (eye icon toggles visibility); optional "Remember me" |  |
| L2a | Decision | 690 | 835 | 140 × 90 | User tapped "Forgot password?" |  |
| L3 | Process | 680 | 960 | 160 × 60 | Tap "Log in"; check fields are filled and email format is valid |  |
| L4 | Decision | 690 | 1055 | 140 × 90 | Fields valid? |  |
| L5 | Data | 920 | 1070 | 160 × 60 | Show error under the empty/invalid field | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| L6 | Process | 680 | 1180 | 160 × 60 | Show loading; find user by email; compare password hash |  |
| L7 | Decision | 690 | 1275 | 140 × 90 | Email and password match? |  |
| L8 | Process | 920 | 1290 | 160 × 60 | Add 1 to failed attempts |  |
| L8a | Decision | 930 | 1385 | 140 × 90 | 5 or more failed attempts? |  |
| L9 | Data | 920 | 1510 | 160 × 60 | Show "Too many attempts. Try again in 30 seconds"; disable button for 30 s | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| L8b | Data | 920 | 1620 | 160 × 60 | Show "Email or password is incorrect" (don't say which one) | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| L10 | Process | 680 | 1400 | 160 × 60 | Reset attempts; save session (stay logged in if "Remember me") |  |
| L11 | Terminator | 690 | 1515 | 140 × 50 | End: Home Dashboard (S06) |  |
| F1 | Data | 1180 | 850 | 160 × 60 | Show Forgot Password (S05) step 1: input registered email |  |
| F2 | Decision | 1190 | 945 | 140 × 90 | Email valid and registered? |  |
| F3 | Data | 1420 | 960 | 160 × 60 | Show "No account found with this email" | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| F4 | Data | 1180 | 1070 | 160 × 60 | Step 2: show the user's security question; input answer |  |
| F5 | Decision | 1190 | 1165 | 140 × 90 | Answer correct? |  |
| F6 | Data | 1420 | 1180 | 160 × 60 | Show "Answer doesn't match" (after 3 wrong answers: wait 5 minutes) | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| F7 | Data | 1180 | 1290 | 160 × 60 | Step 3: input new password + confirm (eye icons) |  |
| F8 | Decision | 1190 | 1385 | 140 × 90 | Password meets rules and matches confirm? |  |
| F9 | Data | 1420 | 1400 | 160 × 60 | Show error under the field | PARA error (`fillColor=#FFDAD6;strokeColor=#BA1A1A;`) |
| F10 | Process | 1180 | 1510 | 160 × 60 | Save new password hash |  |
| F11 | Data | 1180 | 1620 | 160 × 60 | Show snackbar "Password updated. Please log in." | PARA success (`fillColor=#C8E6C9;strokeColor=#2E7D32;`) |

### Shapes: Lane C — Logout

| ID | Shape | Left | Top | W × H | Label (shape text) | Style |
|---|---|---|---|---|---|---|
| O1 | Terminator | 1730 | 635 | 140 × 50 | Start: user on Profile (S23) |  |
| O2 | Data | 1720 | 740 | 160 × 60 | Input: tap "Log out" |  |
| O3 | Data | 1720 | 850 | 160 × 60 | Show confirmation dialog D10 "Log out of PetCare?" |  |
| O4 | Decision | 1730 | 945 | 140 × 90 | User confirms "Log out"? |  |
| O5 | Process | 1700 | 1070 | 200 × 60 | Clear session; cancel this user's scheduled reminders (pet data stays saved on the phone) |  |
| O7 | Terminator | 1920 | 1075 | 140 × 50 | End: stay on Profile (S23) |  |
| O6 | Terminator | 1730 | 1185 | 140 × 50 | End: Login screen (S03) |  |

Shape styles (paste via *Edit → Edit Style*):

- **Terminator:** `shape=mxgraph.flowchart.terminator;whiteSpace=wrap;html=1;fillColor=#B2EFEC;strokeColor=#00696B;fontFamily=Roboto;fontSize=12;fontColor=#002020;fontStyle=1;`
- **Process:** `rounded=0;whiteSpace=wrap;html=1;fillColor=#FFFFFF;strokeColor=#3F4948;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`
- **Predefined Process:** `shape=process;whiteSpace=wrap;html=1;backgroundOutline=1;size=0.1;fillColor=#FFFFFF;strokeColor=#00696B;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`
- **Decision:** `rhombus;whiteSpace=wrap;html=1;fillColor=#F6EBD9;strokeColor=#6B5B45;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`
- **Data:** `shape=parallelogram;perimeter=parallelogramPerimeter;fixedSize=1;size=16;whiteSpace=wrap;html=1;fillColor=#FFDBC8;strokeColor=#9A4600;fontFamily=Roboto;fontSize=12;fontColor=#191C1C;`

A label marked "…" was shortened to fit. The full sentence is in the source file; put it in a Note if you want it on the page.

## Step 4 — Connectors

Connector style: `edgeStyle=orthogonalEdgeStyle;rounded=1;orthogonalLoop=1;html=1;strokeColor=#3F4948;strokeWidth=1.5;endArrow=block;endFill=1;fontFamily=Roboto;fontSize=11;labelBackgroundColor=#FFFFFF;`  
↓ = `exitX=0.5;exitY=1;entryX=0.5;entryY=0;` · → = `exitX=1;exitY=0.5;entryX=0;entryY=0.5;` · ← = `exitX=0;exitY=0.5;entryX=1;entryY=0.5;`. For bent routes, drag the segment handle to the x/y given (it snaps to the 8 px grid).

**Jump circles:** *Flowchart → On-page Reference*, 32 × 32, white with a `#3F4948` stroke and the letter inside (12 pt bold). Place them 24 px beside the shape they serve.

| # | From → To | Dir. | Label | Route |
|---|---|---|---|---|
| 1 | A0 → A0a | ↓ |  | straight down |
| 2 | A0a → A0b | ↓ |  | straight down |
| 3 | A0b → R1 | ←↓ | **Create account** | leave A0b's **left** vertex, left along y 440 to x 200, down into R1 (label "Create account") |
| 4 | A0b → L1 | ↓ | **Log in** | straight down |
| 5 | R1 → R2 | ↓ |  | straight down |
| 6 | R2 → R3 | ↓ |  | straight down |
| 7 | R2a → R2 | ⇄ |  | dashed, two-headed (add `dashed=1;startArrow=block;startFill=1;`), label **show/hide password**; draw it between R2a's left side and R2's right side |
| 8 | R3 → R4 | ↓ |  | straight down |
| 9 | R4 → R6 | ↓ | **Yes** | straight down |
| 10 | R4 → R5 | → | **No** | straight |
| 11 | R5 → R2 | ↑ edge |  | right to **x 576**, up to y 712, left to x 232, down into R2's top-right (`entryX=0.7;entryY=0;`) |
| 12 | R6 → R7 | → | **Yes** | straight |
| 13 | R6 → R8 | ↓ | **No** | straight down |
| 14 | R7 → R2 | ↑ edge | **or L1 via link** | right to x 576, joins the R5 return line |
| 15 | R8 → R9 | ↓ |  | straight down |
| 16 | R9 → R11 | ↓ | **Yes** | straight down |
| 17 | R9 → R10 | → | **No** | straight |
| 18 | R10 → R2 | ↑ edge |  | right to x 576, joins the R5 return line |
| 19 | R11 → R12 | ↓ |  | straight down |
| 20 | R12 → R13 | ↓ |  | straight down |
| 21 | L1 → L2 | ↓ |  | straight down |
| 22 | L2 → L2a | ↓ |  | straight down |
| 23 | L2a → F1 | → | **Yes** | straight |
| 24 | L2a → L3 | ↓ | **No** | straight down |
| 25 | L3 → L4 | ↓ |  | straight down |
| 26 | L4 → L6 | ↓ | **Yes** | straight down |
| 27 | L4 → L5 | → | **No** | straight |
| 28 | L5 → L2 | jump |  | Jump circle **K**: put one beside L5 (arrow into the circle) and one beside L2 (arrow from the circle into L2) |
| 29 | L6 → L7 | ↓ |  | straight down |
| 30 | L7 → L10 | ↓ | **Yes** | straight down |
| 31 | L7 → L8 | → | **No** | straight |
| 32 | L8 → L8a | ↓ |  | straight down |
| 33 | L8a → L9 | ↓ | **Yes** | straight down |
| 34 | L8a → L8b | →↓ | **No** | leave L8a's right vertex, right to **x 1112**, down to y 1650, left into L8b's **right** side |
| 35 | L9 → L2 | jump |  | Jump circle **K**: put one beside L9 (arrow into the circle) and one beside L2 (arrow from the circle into L2) |
| 36 | L8b → L2 | jump |  | Jump circle **K**: put one beside L8b (arrow into the circle) and one beside L2 (arrow from the circle into L2) |
| 37 | L10 → L11 | ↓ |  | straight down |
| 38 | F1 → F2 | ↓ |  | straight down |
| 39 | F2 → F4 | ↓ | **Yes** | straight down |
| 40 | F2 → F3 | → | **No** | straight |
| 41 | F3 → F1 | ↑ edge |  | right to **x 1616**, up to y 880, left into F1's right side |
| 42 | F4 → F5 | ↓ |  | straight down |
| 43 | F5 → F7 | ↓ | **Yes** | straight down |
| 44 | F5 → F6 | → | **No** | straight |
| 45 | F6 → F4 | ↑ edge |  | right to x 1616, up to y 1100, left into F4's right side |
| 46 | F7 → F8 | ↓ |  | straight down |
| 47 | F8 → F10 | ↓ | **Yes** | straight down |
| 48 | F8 → F9 | → | **No** | straight |
| 49 | F9 → F7 | ↑ edge |  | right to x 1616, up to y 1320, left into F7's right side |
| 50 | F10 → F11 | ↓ |  | straight down |
| 51 | F11 → L1 | jump |  | Jump circle **L**: put one beside F11 (arrow into the circle) and one beside L1 (arrow from the circle into L1) |
| 52 | O1 → O2 | ↓ |  | straight down |
| 53 | O2 → O3 | ↓ |  | straight down |
| 54 | O3 → O4 | ↓ |  | straight down |
| 55 | O4 → O5 | ↓ | **Yes** | straight down |
| 56 | O4 → O7 | →↓ | **No (Cancel)** | leave right, turn down into O7 top |
| 57 | O5 → O6 | ↓ |  | straight down |

### Notes for this page
- **Derived functions:** Forgot Password (F1–F11) and Logout (O1–O7) are useful additions, not separately listed requirements. The lane headers say so.
- **Jump K:** L5, L8b and L9 each get a K circle beside them. One K circle sits to the right of L2 at (856, 754) with an arrow into L2.
- R7 also offers "Log in instead": optionally add a dashed arrow from R7 to jump **L**, labelled "Log in instead".

## Step 5 — Self-check, then ask for review

- ☐ 49 shapes, every ID from the source present exactly once
- ☐ 57 connectors; every decision exit labelled
- ☐ Error outputs red, success outputs green; legend present
- ☐ No overlaps, no line through a shape, no clipped text at 100% zoom
- ☐ Three lanes with correct headers (Derived noted)
- ☐ R2a ⇄ R2 dashed two-headed
- ☐ Jump circles come in matching pairs (same letter at both ends)
- ☐ Saved, uncompressed

Then tell me **"review page 03"**.
