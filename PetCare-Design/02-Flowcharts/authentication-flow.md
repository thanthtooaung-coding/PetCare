# FC2 — User Registration & Login Flow (Authentication)

**Screens:** S01 Splash · S02 Welcome · S03 Login · S04 Registration · S05 Forgot Password · S23 Profile · D10 Logout dialog
**Draw.io page:** `03 FC Auth`. Draw it as **three swimlanes side by side**: Part A Registration · Part B Login & Forgot Password · Part C Logout. A shared Start sits above them.

## Validation rules (put these in a Note box on the page)

| Field | Rule | Error message (shown under the field) |
|---|---|---|
| Full name | Required, 2–50 letters/spaces | "Enter your name (at least 2 letters)" |
| Email | Required, valid email format | "Enter a valid email address" |
| Email (register) | Not already registered | "An account with this email already exists" |
| Phone (optional) | 7–15 digits, may start with + | "Enter a valid phone number" |
| Password | At least 8 characters, contains a letter and a number | "Use 8+ characters with letters and numbers" |
| Confirm password | Same as password | "Passwords do not match" |
| Security question + answer | Question chosen; answer ≥ 2 characters | "Choose a question and enter an answer" |
| Terms checkbox | Must be ticked | "Please accept the terms to continue" |

Passwords and security answers are stored **hashed**, never as plain text.

---

## Shared start

| ID | Shape | Label | Next |
|---|---|---|---|
| A0 | OVAL | Start: no saved session (from FC1 M3) | A0a |
| A0a | PARA | Show Welcome (S02): "Create account" / "Log in" | A0b |
| A0b | DIAM | Which button? | Create account → R1 · Log in → L1 |

## Part A — Registration

| ID | Shape | Label | Next |
|---|---|---|---|
| R1 | PARA | Show Registration screen (S04) | R2 |
| R2 | PARA | Input: full name, email, phone (optional), password, confirm password, security question & answer, accept terms | R3 |
| R2a | RECT | (side action) Tap eye icon → show/hide password text | back to R2 |
| R3 | RECT | Tap "Create account"; check every field against the rules | R4 |
| R4 | DIAM | All fields valid? | Yes → R6 · No → R5 |
| R5 | PARA | Show error text under each invalid field; focus first error | R2 |
| R6 | DIAM | Email already registered? | Yes → R7 · No → R8 |
| R7 | PARA | Show "An account with this email already exists" + "Log in instead" link | R2 (or L1 via link) |
| R8 | RECT | Show loading; hash password & answer; save User | R9 |
| R9 | DIAM | Saved successfully? | Yes → R11 · No → R10 |
| R10 | PARA | Show error snackbar "Couldn't create account. Try again." | R2 |
| R11 | RECT | Create login session | R12 |
| R12 | PARA | Show success snackbar "Welcome to PetCare, {name}!" | R13 |
| R13 | OVAL | End: Home Dashboard (S06) — empty state "Add your first pet" | — |

## Part B — Login (and Forgot Password)

| ID | Shape | Label | Next |
|---|---|---|---|
| L1 | PARA | Show Login screen (S03) | L2 |
| L2 | PARA | Input: email, password (eye icon toggles visibility); optional "Remember me" | L2a |
| L2a | DIAM | User tapped "Forgot password?" | Yes → F1 · No → L3 |
| L3 | RECT | Tap "Log in"; check fields are filled and email format is valid | L4 |
| L4 | DIAM | Fields valid? | Yes → L6 · No → L5 |
| L5 | PARA | Show error under the empty/invalid field | L2 |
| L6 | RECT | Show loading; find user by email; compare password hash | L7 |
| L7 | DIAM | Email and password match? | Yes → L10 · No → L8 |
| L8 | RECT | Add 1 to failed attempts | L8a |
| L8a | DIAM | 5 or more failed attempts? | Yes → L9 · No → L8b |
| L8b | PARA | Show "Email or password is incorrect" (don't say which one) | L2 |
| L9 | PARA | Show "Too many attempts. Try again in 30 seconds"; disable button for 30 s | L2 |
| L10 | RECT | Reset attempts; save session (stay logged in if "Remember me") | L11 |
| L11 | OVAL | End: Home Dashboard (S06) | — |
| **Forgot password** | | | |
| F1 | PARA | Show Forgot Password (S05) step 1: input registered email | F2 |
| F2 | DIAM | Email valid and registered? | Yes → F4 · No → F3 |
| F3 | PARA | Show "No account found with this email" | F1 |
| F4 | PARA | Step 2: show the user's security question; input answer | F5 |
| F5 | DIAM | Answer correct? | Yes → F7 · No → F6 |
| F6 | PARA | Show "Answer doesn't match" (after 3 wrong answers: wait 5 minutes) | F4 |
| F7 | PARA | Step 3: input new password + confirm (eye icons) | F8 |
| F8 | DIAM | Password meets rules and matches confirm? | Yes → F10 · No → F9 |
| F9 | PARA | Show error under the field | F7 |
| F10 | RECT | Save new password hash | F11 |
| F11 | PARA | Show snackbar "Password updated. Please log in." | L1 |

## Part C — Logout

| ID | Shape | Label | Next |
|---|---|---|---|
| O1 | OVAL | Start: user on Profile (S23) | O2 |
| O2 | PARA | Input: tap "Log out" | O3 |
| O3 | PARA | Show confirmation dialog D10 "Log out of PetCare?" | O4 |
| O4 | DIAM | User confirms "Log out"? | Yes → O5 · No (Cancel) → O7 |
| O5 | RECT | Clear session; cancel this user's scheduled reminders (pet data stays saved on the phone) | O6 |
| O6 | OVAL | End: Login screen (S03) | — |
| O7 | OVAL | End: stay on Profile (S23) | — |

---

## Layout plan

```
                         A0 Start
                         A0a Welcome
                         A0b Which?
          ┌─ Create ──────┘   └────── Log in ─┐
 ┌──────── Lane A: Registration ─┐ ┌──── Lane B: Login + Forgot ─────────────────┐ ┌── Lane C: Logout ──┐
 │ R1                            │ │ L1                     F1  ◄── L2a Yes      │ │ O1                 │
 │ R2 ◄─ R5 ◄─┐   R2a (side)     │ │ L2 ◄── L5 / L8b / L9   F2 ── No ► F3        │ │ O2                 │
 │ R3         │                  │ │ L2a                    F4 ◄── F6            │ │ O3                 │
 │ R4 ─ No ───┘                  │ │ L3                     F5 ── No ► F6        │ │ O4 ─ No ► O7       │
 │ R6 ─ Yes ► R7                 │ │ L4 ─ No ► L5           F7 ◄── F9            │ │ O5                 │
 │ R8                            │ │ L6                     F8 ── No ► F9        │ │ O6                 │
 │ R9 ─ No ► R10                 │ │ L7 ─ No ► L8 ► L8a     F10                  │ └────────────────────┘
 │ R11 → R12 → R13               │ │ L10 → L11              F11 ──► back to L1   │
 └───────────────────────────────┘ └─────────────────────────────────────────────┘
```

## Drawing sequence

1. Insert three **vertical swimlanes** (Draw.io: *Container → Vertical Pool/Lane*, or the *Swimlane* shape). Widths: Lane A 480, Lane B 760, Lane C 320. Title them.
2. Draw the shared start (A0 → A0a → A0b) centred above Lanes A and B. Connect A0b to the top of each lane.
3. **Lane A:** draw the happy path R1 → R2 → R3 → R4 → R6 → R8 → R9 → R11 → R12 → R13 straight down. Add the error shapes (R5, R7, R10) to the right of their diamonds, coloured light red. Route their return arrows up the right side of the lane into R2.
4. Show R2a (eye toggle) as a small process beside R2, joined with a two-way dashed arrow. Label it "show/hide password".
5. **Lane B:** draw the login happy path down the left half of the lane. Draw the Forgot Password chain F1 → F11 down the right half. Connect L2a "Yes" across to F1. Connect F11 back up to L1 with a long arrow along the lane's right edge (or reference circle **F**).
6. **Lane C:** draw O1 → O6 and the O7 exit.
7. Put the validation rules table in a *Note* shape below the lanes.
8. Check every diamond has two labelled exits.
