# Screen Specifications

> Proposed/current implementation direction. Generated from the same data as `PetCare-Expressive-Wireframes.drawio`: **one Draw.io page per section below, same order and same IDs/titles.** Phone frames are 360 × 740 dp; tablet frames 1000 × 680 dp.

Sample data used in the wireframes: user *Alex Morgan*; pets *Bella* (dog), *Milo* (cat), *Kiwi* (bird).

## Authentication

### A01 · Splash — Compact

First frame while the session is restored. Logo springs in, then fade-through to Login or Home.

**Components**
- Full-bleed primaryContainer background
- Leaf-shaped logo mark
- App name (Headline Large emphasized)
- Tagline (Body Medium)
- LoadingIndicator (appears after 300 ms)

**Interactions**
- No interaction; auto-advances when FirebaseAuth session state is known
- Logo scale 0.8 → 1 with overshoot, then fade-through (600 ms)

**States**
- Signed out → Login
- Signed in → MainActivity (Home)
- Offline: still advances (cached session)

**Android implementation**
- Theme.PetCare.Splash with windowSplashScreenBackground
- SplashActivity / LoginActivity routing via FirebaseAuth.getCurrentUser()

### A02 · Login — Compact

Email + password sign in with link to register and forgot password.

**Components**
- Leaf logo mark
- Headline + supporting text
- Filled text fields with leading icon (email, lock)
- Password end icon (show/hide)
- Text button 'Forgot password?'
- Filled pill 'Sign in' (56 dp), tonal 'Create account'

**Interactions**
- Sign in → loading state → Home
- Create account → Register
- Forgot password → Forgot password
- Eye icon toggles password visibility
- Inline validation on blur and on submit

**States**
- Default
- Validation errors (helper text in error color + icon)
- Loading (A03)
- Auth error (A03)

**Android implementation**
- LoginActivity / activity_login.xml
- TextInputLayout FilledBox + end_icon_mode=password_toggle
- AuthViewModel (existing)

### A03 · Authentication loading & error — Compact

Loading state while FirebaseAuth runs and error banners for failed sign in.

**Components**
- Contained LoadingIndicator (morphing shape)
- Primary button replaced by progress pill while busy
- Error banner (errorContainer) with icon
- Field-level error
- Offline warning banner (warningContainer)

**Interactions**
- All inputs disabled while loading; scrim is non-blocking for back
- Try again re-submits
- Error banner announced via live region

**States**
- Loading
- Invalid credentials
- Network unavailable
- Too many attempts (banner text changes)

**Android implementation**
- Resource<T> LOADING/ERROR (existing)
- ErrorMapper messages
- LoadingIndicator in activity_login.xml

### A04 · Registration — Compact

Create an account with name, email and password.

**Components**
- Small top app bar with back
- Four filled text fields (name, email, password, confirm)
- Password end icons
- Filled pill 'Create account'
- Text link to Login

**Interactions**
- Create account → loading → Home (first run: dashboard empty state)
- Back → Login
- Live validation on blur

**States**
- Default
- Errors
- Loading (as A03)
- Email already in use banner

**Android implementation**
- RegisterActivity / activity_register.xml
- Validators.java (existing)

### A05 · Forgot password — Compact

Request a reset email; confirmation state.

**Components**
- Leaf illustration frame (key icon / check icon)
- Headline + body
- Email text field
- Filled 'Send reset link' button
- Success banner (tertiaryContainer)

**Interactions**
- Send → loading → confirmation
- Back to sign in → Login

**States**
- Form
- Sent
- Error (unknown email / offline) shown as banner

**Android implementation**
- ForgotPasswordActivity / activity_forgot_password.xml
- FirebaseAuth.sendPasswordResetEmail via AuthRepository

## Dashboard

### D01 · Dashboard — Compact

Personalised overview: day progress, stats, quick actions, today's checklist, upcoming, recent.

**Components**
- Large headline greeting + date
- Hero card (petal shape, wavy linear progress, % in Display Small)
- 4 stat tiles with alternating shapes (Pets, Today, Done, Pending)
- Quick-action assist chips
- Today's checklist rows (checkbox, category icon, priority tag)
- Upcoming + Recent lists
- Gesture hint
- Expressive bottom navigation (Tasks badge = pending)

**Interactions**
- Tap a stat/hero → Tasks filtered
- Chip actions → Add pet / Add task / Add routine / Delegate
- Checkbox or swipe-right completes with animation
- Swipe-left asks to delete; shake asks to reset
- Pull to refresh not needed (live Firestore listeners)

**States**
- Loading (LoadingIndicator)
- Populated
- First run / empty
- Error banner + retry
- Offline banner

**Android implementation**
- DashboardFragment / fragment_dashboard.xml
- DashboardViewModel + DashboardStats (existing)
- LinearProgressIndicator wavy style
- MaterialCardView with ShapeAppearance.PetCare.Petal

### D02 · Dashboard — Tablet

Two-column dashboard with rail navigation.

**Components**
- Navigation rail with FAB slot
- Two content columns (left: hero + stats; right: checklist, upcoming, recent)
- Same components as compact

**Interactions**
- Same as D01
- Rail destination change uses fade-through

**States**
- Loading
- Populated
- Empty
- Error

**Android implementation**
- layout-sw600dp/fragment_dashboard.xml (two columns via nested LinearLayouts)
- NavigationRailView id nav_bar (existing id)

## Pet Management

### P01 · Pet list — Compact

All pets with search; empty state.

**Components**
- Large collapsing app bar
- Pill search field
- Pet rows: leaf-shaped photo, name, species · breed · age, chevron
- Extended FAB 'Add pet'
- Empty state with leaf frame

**Interactions**
- Tap row → Pet details
- Type to filter live (PetFilter)
- FAB → Add pet
- FAB collapses on scroll

**States**
- Loading
- Populated
- Empty (no pets)
- No search results
- Error
- Offline

**Android implementation**
- PetListFragment / fragment_pet_list.xml + item_pet.xml
- PetAdapter
- ExtendedFloatingActionButton Medium

### P02 · Add pet — Compact

Add pet form with photo selection bottom sheet.

**Components**
- Close + Save (✓) in small app bar
- Leaf photo picker with edit badge
- Filled text fields, exposed dropdown (species)
- Connected button group for gender
- Date picker field
- Bottom sheet (top corners 32 dp) with 3 actions

**Interactions**
- Photo frame → sheet → camera/gallery; image copied to internal storage
- Birthday → Material date picker
- ✓ Save validates then writes to Firestore
- Close with edits → 'Discard changes?' dialog

**States**
- Empty
- Filled
- Validation errors
- Saving (✓ becomes LoadingIndicator)
- Camera permission denied → banner

**Android implementation**
- PetEditActivity / activity_pet_edit.xml
- PhotoStorage.save() → internal files/pet_photos
- MaterialButtonToggleGroup, MaterialDatePicker

### P03 · Edit pet & delete confirmation — Compact

Edit an existing pet; delete confirmation dialog.

**Components**
- Same form as P02, prefilled
- Outlined destructive button
- Alert dialog (28 dp corners, icon, destructive text button in error color)

**Interactions**
- Delete pet → dialog → removes pet, its tasks/routines (batched) and the local photo
- Cancel keeps data
- Save updates updatedAt

**States**
- Filled
- Saving
- Delete in progress
- Error banner

**Android implementation**
- PetEditActivity (edit mode)
- MaterialAlertDialogBuilder with MaterialAlertDialog.Material3Expressive
- PetRepository.delete + PhotoStorage.delete

### P04 · Pet details — Compact

Pet profile hub with facts and the pet's tasks.

**Components**
- Small app bar with edit + overflow
- 120 dp leaf photo + name + chips (gender, age)
- Stat tiles (weight, birthday)
- About card
- Filled/tonal button pair
- Collapsible sections (chevron rotates, height animates)
- Task rows with checkboxes

**Interactions**
- Edit → Edit pet
- Overflow → Delete (dialog)
- + Add task → Task form with this pet preselected
- Share → SMS delegation for this pet
- Row tap → Task details; checkbox completes

**States**
- Loading
- Populated
- No tasks yet (inline empty)
- Photo missing (initial letter fallback)

**Android implementation**
- PetDetailActivity / activity_pet_detail.xml
- menu_pet_detail.xml
- ImageLoader loads internal-storage photo

## Care Tasks

### T01 · Task list, search & filter — Compact

All tasks with search, filter chips, sort and FAB.

**Components**
- Large app bar with overflow (Reset today, Delegate by SMS)
- Pill search field
- Filter chips in a horizontally scrolling row (Pet filter dropdown chip, status chips)
- Task rows (category badge, title, due, priority tag, checkbox)
- Extended FAB
- Badge on Tasks nav item

**Interactions**
- Chip toggles filter instantly (TaskFilter)
- Row tap → Task details
- Checkbox completes; swipe gestures (see G01/G02)
- FAB → Add task
- Overflow → Reset today (confirm), Delegate

**States**
- Loading
- Populated
- Filtered
- Empty / no match
- Error
- Offline

**Android implementation**
- TaskListFragment / fragment_task_list.xml + item_task.xml
- TaskAdapter + TaskSwipeCallback (existing)
- Chip.Filter, TextInputLayout pill search

### T02 · Add task & Edit/details — Compact

Create a task and view/edit an existing one.

**Components**
- Close + Save
- Filled fields and exposed dropdown
- Category as filter chips
- Priority connected button group
- Date + time pickers
- Switch with check thumb (reminder)
- Details: status banner, Mark done (tertiary), Share (tonal), delete in app bar

**Interactions**
- Save → writes task + schedules reminder
- Pickers: MaterialDatePicker / MaterialTimePicker
- Mark done → completion animation
- Delete icon → confirmation (T03)
- Share → SMS delegation

**States**
- Create
- Edit
- Validation errors
- Saving
- Completed (read-only banner)

**Android implementation**
- TaskEditActivity / activity_task_edit.xml (create + edit)
- MaterialSwitch
- ReminderScheduler.schedule()

### T03 · Task completion & delete confirmation — Compact

Completion feedback and delete confirmation.

**Components**
- Row cross-fades to tertiaryContainer, tick draws, title strikes through
- Snackbar with Undo
- Progress/badge updates
- Delete dialog names the task

**Interactions**
- Checkbox / swipe right / Mark done complete the task and write a completion record
- Undo reverts within 5 s
- Delete confirmed → row collapses 250 ms
- For recurring tasks the dialog also offers 'Skip this day only' (adds skippedDates)

**States**
- Completing
- Completed
- Undo
- Delete confirmation
- Deleting

**Android implementation**
- TaskViewModel.setCompleted / delete (existing)
- Snackbar.setAction
- MaterialAlertDialogBuilder

### T04 · Tasks — Tablet

Task list and detail side by side on large screens.

**Components**
- Rail + extended FAB
- List pane 400 dp
- Detail pane with same form components
- Selected row uses primaryContainer

**Interactions**
- Select row updates the detail pane without navigation
- Detail actions as on phone

**States**
- Nothing selected → detail pane shows empty state 'Select a task'

**Android implementation**
- layout-sw840dp/fragment_task_list.xml (detail host is optional; < 840 dp opens TaskEditActivity)

## Care Routines

### R01 · Routine overview — Compact

Recurring care templates; each generates 7 days of tasks.

**Components**
- Large app bar
- Routine cards (24 dp corners): category badge, title, schedule summary, status
- Extended FAB 'New routine'
- Empty state

**Interactions**
- Tap card → Edit routine
- Long-press/overflow → History, Pause
- FAB → Create routine

**States**
- Loading
- Populated
- Empty
- Error

**Android implementation**
- RoutineListFragment / fragment_routine_list.xml + item_routine.xml
- RoutineAdapter

### R02 · Create routine — daily & weekly — Compact

Create a routine with daily or weekly schedule.

**Components**
- Same form components as Add task
- Connected button group (Daily/Weekly)
- Day-of-week toggle chips (selected = circle)
- Time picker
- Switches
- Preview banner (count of generated tasks)

**Interactions**
- Save → routine + generated tasks (ids routineId_yyyyMMdd) via ChunkedBatch
- Frequency switch shows/hides the day chips (expand animation)
- Time → MaterialTimePicker

**States**
- Daily
- Weekly (needs ≥ 1 day)
- Validation error: no day selected
- Saving

**Android implementation**
- RoutineEditActivity / activity_routine_edit.xml
- RoutineGenerator (existing)
- Day chips = MaterialButtonToggleGroup (7 buttons) or Chip.Filter

### R03 · Routine details, edit & history — Compact

Edit an existing routine and see completions.

**Components**
- Status banner
- Editable routine form
- History timeline rows (completion records)
- Delete in app bar (confirmation dialog like T03)

**Interactions**
- History icon → Routine history
- Skip next adds the date to skippedDates
- Delete → dialog: delete future tasks too

**States**
- Active
- Paused
- No history yet (inline empty)

**Android implementation**
- RoutineEditActivity (edit mode), RoutineHistoryActivity / CompletionAdapter

## SMS Delegation

### S01 · SMS delegation — recipient & message — Compact

Pick tasks, enter a recipient, preview and open the SMS app.

**Components**
- Close button; list of selectable tasks (checkbox rows)
- Phone field with contacts-style end icon
- Message bubble preview (primaryContainer, 28 dp)
- Filled 'Open SMS app' button
- Info banner explaining delegation

**Interactions**
- Select ≥ 1 task + valid number → Preview
- Open SMS app → ACTION_SENDTO smsto:<number> with body (no SEND_SMS permission)
- Back keeps selection

**States**
- No tasks selected (button disabled)
- Invalid number (field error)
- No SMS app installed → Snackbar
- Opened

**Android implementation**
- SmsDelegationActivity / activity_sms_delegation.xml
- SmsMessageBuilder (existing)
- Intent.ACTION_SENDTO, Uri.parse('smsto:…'), putExtra('sms_body')

## Gesture Controls

### G01 · Swipe right to complete — Compact

Swipe a task row right to complete it.

**Components**
- Row follows finger
- tertiaryContainer reveal with check icon (scales up past 40 %)
- On release: row pops 1→1.03→1, tick draws, strikethrough fades
- Snackbar with Undo

**Interactions**
- Swipe right ≥ 40 % → complete
- Swipe < 40 % → springs back
- Equivalent: checkbox, Mark done button (accessibility)

**States**
- Idle
- Dragging
- Completed
- Cancelled

**Android implementation**
- TaskSwipeCallback (ItemTouchHelper) — onChildDraw paints the reveal
- RecyclerView default item animator must stay

### G02 · Swipe left to delete — Compact

Swipe a task row left; confirm before deleting.

**Components**
- errorContainer reveal with trash icon
- Row springs back, then the confirmation dialog opens (nothing is deleted by the swipe alone)
- Row collapse animation after confirm
- Snackbar 'Task deleted'

**Interactions**
- Swipe left ≥ 40 % → dialog
- Cancel → row stays
- Delete → Firestore batch deletes task (+ reminder; routine tasks add skippedDates)
- Equivalent: delete icon in task details

**States**
- Dragging
- Confirming
- Deleted
- Cancelled
- Error (permission/network) → banner

**Android implementation**
- TaskSwipeCallback + MaterialAlertDialogBuilder
- TaskRepository.delete (existing batch)

### G03 · Shake to reset today — Compact

Shake the device to reset today's checklist after confirmation.

**Components**
- Haptic tick + inline 'Shake detected' pill
- Confirmation dialog
- Rows animate back to unchecked (30 ms stagger)
- Snackbar with Undo

**Interactions**
- Shake (accelerometer > threshold, debounced) → dialog
- Cancel → nothing changes
- Reset → today's tasks set to pending, completion records removed
- Equivalent: app bar overflow → Reset today
- Disable in Settings → Gestures

**States**
- Idle
- Detected
- Confirming
- Resetting
- Disabled in settings (shake ignored)

**Android implementation**
- ShakeDetector wired in MainActivity (existing); TaskViewModel.resetToday

## Notifications

### N01 · Reminder settings & permission — Compact

Reminder preferences and the notification-permission explanation.

**Components**
- Switch rows with check thumb
- Exposed dropdown (lead time)
- Info banner (inexact alarms)
- Upcoming reminders list
- Permission rationale dialog (icon, plain-language reason)
- Warning banner + deep link to system settings

**Interactions**
- Turn on first time → rationale dialog → system POST_NOTIFICATIONS prompt (Android 13+)
- Allow → schedule all pending reminders
- Not now → switch stays off
- Open system settings → ACTION_APP_NOTIFICATION_SETTINGS

**States**
- Enabled
- Disabled
- Permission denied
- Offline note

**Android implementation**
- SettingsFragment (reminder card) + NotificationHelper / ReminderScheduler / BootReceiver (existing)
- registerForActivityResult(RequestPermission)

### N02 · Upcoming activities & reminder notification — Compact

Upcoming list on Home and the system notification a reminder produces.

**Components**
- Segmented time-range chips
- Grouped list with day headers and relative time
- Notification (small icon, title, text, tap target)

**Interactions**
- Row → Task details
- Notification tap → Task details (deep link)
- Actions 'Mark done' / 'Snooze' (optional enhancement; tap-through is the implemented behaviour)

**States**
- Empty ('Nothing planned')
- Populated
- Overdue (warning chip)

**Android implementation**
- Upcoming section = DashboardFragment upcoming_list; notification via NotificationHelper (existing)

## Settings

### X01 · Settings — Compact

Profile, notifications, gestures, storage, about, logout.

**Components**
- Large app bar
- Profile card (petal shape) → Profile
- Switch rows
- Exposed dropdown
- List items for storage and about
- Outlined 'Log out'

**Interactions**
- Profile card → Profile (X02)
- Clear photo cache → confirmation snackbar
- About → About sheet (X03)
- Log out → dialog (X04)

**States**
- Loading profile
- Loaded
- Offline

**Android implementation**
- SettingsFragment / fragment_settings.xml
- AppPreferences (existing)

### X02 · Profile & account — Compact

View/edit profile and change password.

**Components**
- Photo placeholder (initial/avatar)
- Name field (editable), email (read-only)
- Tonal 'Change password' → dialog with 3 fields (re-authentication)
- Outlined 'Delete account' (optional, confirmation + re-auth)

**Interactions**
- ✓ saves name to users/{uid}
- Change password re-authenticates then updates
- Errors inline

**States**
- Loaded
- Saving
- Re-auth required
- Error

**Android implementation**
- ProfileActivity / activity_profile.xml + dialog_password.xml
- UserRepository + AuthRepository (existing)

### X03 · About PetCare & logout — Compact

About sheet and logout confirmation.

**Components**
- Bottom sheet with logo, version, summary
- Logout dialog with consequence text

**Interactions**
- Close dismisses sheet
- Log out → FirebaseAuth.signOut → cancel scheduled reminders → Login (back stack cleared)

**States**
- Open
- Logging out
- Error

**Android implementation**
- Settings 'app_info' row opens a MaterialAlertDialog / BottomSheet
- AuthViewModel.logout (existing)

## Tablet Layouts

### TB1 · Pets — Tablet (list + details)

Two-pane pets screen.

**Components**
- List pane 360 dp, detail pane fills the rest
- Selected row primaryContainer
- Same pet components

**Interactions**
- Select pet updates the detail pane; edit/delete via detail app bar

**States**
- Nothing selected → 'Select a pet' empty pane

**Android implementation**
- layout-sw840dp/fragment_pet_list.xml; below 840 dp opens PetDetailActivity

### TB2 · Routines — Tablet

Routine cards in two columns.

**Components**
- Rail
- 2-column routine cards (24 dp corners)

**Interactions**
- Same as R01

**States**
- Empty / Loading / Populated

**Android implementation**
- layout-sw600dp/fragment_routine_list.xml with GridLayoutManager(2)

### TB3 · Settings & forms — Tablet

Centered settings and a centered form column.

**Components**
- Content max width 560 dp, centred
- Same components as phone

**Interactions**
- As X01

**States**
- As X01

**Android implementation**
- layout-sw600dp/fragment_settings.xml (ScrollView + centered LinearLayout with maxWidth via ConstraintLayout)
