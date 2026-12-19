# FC7 — Task Delegation (SMS) Flow

**Screens:** S20 Task Delegation · S21 SMS Preview · system contact picker · system SMS app
**Draw.io page:** `08 FC SMS`

## How sending works (design decision DEC-11)

PetCare does **not** send the SMS silently in the background. It opens the phone's **own SMS app** with the recipient and message already filled in, and the user presses Send there.
- **Why:** no SMS permission is needed (Google Play restricts that permission), the user always sees what is sent, and there are no hidden costs.
- **Consequence:** PetCare can't know for certain whether the message was sent. Its feedback says "Message ready in your SMS app".
- **Contact picker:** uses Android's built-in picker, which returns only the contact the user chose. No Contacts permission is needed.

> Alternative (only if your lecturer requires in-app sending): use direct sending with the SEND_SMS permission. Then add a permission branch (granted? → send; denied → explain + offer SMS app) and a "Sent / Failed" result branch. This is noted as **ALT** in the table.

## Share types and generated message

| Share type | Pet | Checklist / items | Example message |
|---|---|---|---|
| Daily checklist | Required | Choose routine → tick tasks | "Hi Sam! Bella's tasks for Sat 19 Dec: • 07:00 Morning walk (leash, bags) • 08:00 Breakfast – 200 g kibble (allergic to chicken!) • 18:00 Dinner. Thanks! – Alex via PetCare" |
| Feeding schedule | Required | Tick feeding schedules | "Bella's feeding: 08:00 & 18:00 – 200 g salmon kibble. No chicken (allergy)." |
| Medication reminder | Required | Tick active medications | "Bella's medicine: Apoquel 1 tablet at 09:00 daily until 31 Dec." |
| Care instructions | Required | Profile items to include (diet, allergies, toys, notes) | "Caring for Bella (Golden Retriever, 3 yrs): Diet – … Allergies – … Favourite toy – blue ball. Vet – …" |

Message length: show the character count and number of SMS parts (160 characters per part, about 153 per part when there are several).

## Phone number rules

- Required. Digits, spaces, dashes and a leading **+** allowed. After removing spaces and dashes: **7–15 digits**.
- Error: "Enter a valid phone number (7–15 digits)".

---

## Step table

| ID | Shape | Label | Next |
|---|---|---|---|
| SM1 | OVAL | Start: user taps Share (from S17, S11, S13, S10 or S19) | SM2 |
| SM2 | PARA | Show Task Delegation (S20); share type pre-selected from where the user came from | SM3 |
| SM3 | PARA | Input: choose share type (Daily checklist / Feeding schedule / Medication reminder / Care instructions) | SM4 |
| SM4 | PARA | Input: select pet | SM5 |
| SM5 | DIAM | Share type = Daily checklist? | Yes → SM6 · No → SM8 |
| SM6 | PARA | Input: select checklist (routine) | SM7 |
| SM7 | DIAM | Routine has tasks for the chosen day? | Yes → SM8 · No → SM7a |
| SM7a | PARA | Show "No tasks to share for this day" + "Create routine" link | SM6 |
| SM8 | PARA | Show items as a checkbox list (all ticked by default; "Select all"); input: untick items not to share | SM9 |
| SM9 | DIAM | How will user enter the recipient? | Type number → SM10 · Pick contact → SM11 |
| SM10 | PARA | Input: phone number (and optional name) | SM13 |
| SM11 | RECT | Open phone's contact picker | SM12 |
| SM12 | DIAM | Contact chosen? | Yes → SM12a · No (cancelled) → SM9 |
| SM12a | RECT | Fill name and number from contact | SM13 |
| SM13 | RECT | Tap "Generate message"; validate | SM14 |
| SM14 | DIAM | At least 1 item ticked? | Yes → SM16 · No → SM15 |
| SM15 | PARA | Show "Select at least one item to share" | SM8 |
| SM16 | DIAM | Phone number valid? | Yes → SM18 · No → SM17 |
| SM17 | PARA | Show error under phone field | SM9 |
| SM18 | RECT | Generate message text from template (greeting, pet, date, items with time/quantity/supplies, allergy warnings, sign-off) | SM19 |
| SM19 | PARA | Show SMS Preview (S21): recipient, editable message, character count / SMS parts | SM20 |
| SM20 | DIAM | User action? | Edit text → SM21 · Back → SM8 · Send → SM22 |
| SM21 | PARA | Input: edit message text (can't be empty) | SM19 |
| SM22 | DIAM | Message empty? | Yes → SM22a · No → SM23 |
| SM22a | PARA | Show "Message can't be empty" | SM19 |
| SM23 | RECT | Open phone's SMS app with number and message filled in | SM24 |
| SM24 | DIAM | SMS app available on this device? | Yes → SM26 · No → SM25 |
| SM25 | PARA | Show dialog "No SMS app found. Copy message instead?" → copy to clipboard | SM28 |
| SM26 | RECT | User presses Send in SMS app and returns to PetCare | SM27 |
| SM27 | PARA | Show snackbar "Message ready in your SMS app" | SM28 |
| SM28 | OVAL | End: back to the screen the user came from | — |
| *ALT-1* | DIAM | *(direct sending only)* SMS permission granted? | Yes → ALT-2 · No → SM23 (fall back to SMS app) |
| *ALT-2* | DIAM | *(direct sending only)* Sent successfully? | Yes → snackbar "SMS sent to Sam" · No → "Couldn't send. Check signal and try again." |

## Layout plan

```
 Column 1 (select)        Column 2 (recipient)          Column 3 (preview & send)
 SM1                        SM9 (2-way)                     SM18
 SM2                     SM10        SM11                    SM19 ◄── SM21, SM22a
 SM3                      │         SM12 ─No─► back to SM9   SM20 (3-way)
 SM4                      │         SM12a                   SM22
 SM5 ─No─┐                └──► SM13 ◄┘                      SM23
 SM6     │                     SM14 ─No─► SM15 (→ SM8)        SM24 ─No─► SM25
 SM7 ─No─► SM7a                 SM16 ─No─► SM17 (→ SM9)        SM26
 SM8 ◄───┘                                                 SM27 → SM28
```

## Drawing sequence

1. Draw three columns, optionally each in a light container titled **Select what to share**, **Choose recipient**, **Preview & send**.
2. Column 1: SM1 → SM8. The SM5 "No" branch skips SM6/SM7 straight to SM8.
3. Column 2: SM9 splits into the two ways of entering a recipient. **SM12 "cancelled"** must loop back to SM9 (an error/cancel path the brief asks for).
4. Validation diamonds SM14 and SM16 each have a red error output looping back.
5. Column 3: the preview loop (SM19 ↔ SM21) and the send path. Draw SM23–SM26 with a dashed border to show "outside PetCare (system app)".
6. If you use direct sending, draw ALT-1/ALT-2 in a dashed box labelled "Alternative: direct SMS".
7. Add the share-type table as a Note, plus the legend.
