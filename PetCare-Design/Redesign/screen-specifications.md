# Screen Specifications

> Current implementation direction. Written from the same data as `PetCare-Expressive-Wireframes.drawio`: **one Draw.io page per section below, same order, IDs and titles.** Phone frames are 360 × 738, tablet frames about 1000 × 680. Updated 2 January 2027 from the running app.

Sample data used in the wireframes: user *Alex Morgan*; pets *Biscuit* (dog) and *Milo* (cat).

## Onboarding

### OB1 · Onboarding — Welcome — Compact + Tablet

First-launch introduction, page 1 of 3. Phone portrait and tablet landscape.

**Components**
- 'PetCare' wordmark top left, 'Skip' top right
- Picture in a soft circle: happy dog
- Title 'A little care, every day' and one sentence
- Page dots; the current one is a wide pill
- Main button 'Next'
- Text link 'Already have an account? Log in'

**Interactions**
- Next → OB2
- Swipe left or right changes the page
- Skip, the last button and the login link mark onboarding complete and open Login (A02)
- Back returns to the previous page; on page 1 it leaves the app

**States**
- Page 1, 2, 3 (the button says Get started on page 3)
- Tablet/landscape: picture left, text right

**Android implementation**
- OnboardingActivity / activity_onboarding.xml (ViewPager2 + dots + buttons)
- item_onboarding_page.xml (layout-land variant), OnboardingAdapter, OnboardingPage
- AppPreferences.onboardingDone (SharedPreferences key onboarding_done)
- OnboardingTest (instrumented)

### OB2 · Onboarding — Daily Care — Compact + Tablet

First-launch introduction, page 2 of 3. Phone portrait and tablet landscape.

**Components**
- 'PetCare' wordmark top left, 'Skip' top right
- Picture in a soft circle: cat with a calendar
- Title 'Make it a routine' and one sentence
- Page dots; the current one is a wide pill
- Main button 'Next'
- Text link 'Already have an account? Log in'

**Interactions**
- Next → OB3
- Swipe left or right changes the page
- Skip, the last button and the login link mark onboarding complete and open Login (A02)
- Back returns to the previous page; on page 1 it leaves the app

**States**
- Page 1, 2, 3 (the button says Get started on page 3)
- Tablet/landscape: picture left, text right

**Android implementation**
- OnboardingActivity / activity_onboarding.xml (ViewPager2 + dots + buttons)
- item_onboarding_page.xml (layout-land variant), OnboardingAdapter, OnboardingPage
- AppPreferences.onboardingDone (SharedPreferences key onboarding_done)
- OnboardingTest (instrumented)

### OB3 · Onboarding — All Pets — Compact + Tablet

First-launch introduction, page 3 of 3. Phone portrait and tablet landscape.

**Components**
- 'PetCare' wordmark top left, 'Skip' top right
- Picture in a soft circle: dog and cat together
- Title 'Room for every pet' and one sentence
- Page dots; the current one is a wide pill
- Main button 'Get started'
- Text link 'Already have an account? Log in'

**Interactions**
- Get started → Login (A02)
- Swipe left or right changes the page
- Skip, the last button and the login link mark onboarding complete and open Login (A02)
- Back returns to the previous page; on page 1 it leaves the app

**States**
- Page 1, 2, 3 (the button says Get started on page 3)
- Tablet/landscape: picture left, text right

**Android implementation**
- OnboardingActivity / activity_onboarding.xml (ViewPager2 + dots + buttons)
- item_onboarding_page.xml (layout-land variant), OnboardingAdapter, OnboardingPage
- AppPreferences.onboardingDone (SharedPreferences key onboarding_done)
- OnboardingTest (instrumented)

## Authentication

### A01 · Splash — Compact

First frame while the session is restored. Logo springs in, then fade-through to Login or Home.

**Components**
- Plain surface background
- Dog and cat picture in a circle
- App name (Headline Large emphasized)
- Tagline (Body Medium)
- LoadingIndicator (appears after 300 ms)

**Interactions**
- No interaction; auto-advances when FirebaseAuth session state is known
- Logo scale 0.8 → 1 with overshoot, then fade-through (600 ms)

**States**
- Signed out, first launch (onboarding not completed) → Onboarding (OB1)
- Signed out, onboarding completed → Login
- Signed in → MainActivity (Home); an existing user is marked as having completed onboarding
- Offline: still advances (cached session)

**Android implementation**
- Theme.PetCare.Splash with windowSplashScreenBackground
- SplashActivity / LoginActivity routing via FirebaseAuth.getCurrentUser()

### A02 · Login — Compact

Email + password sign in with links to register and forgot password.

**Components**
- Small 'PetCare' wordmark with the paw mark
- Lavender banner with dog and cat; 'Welcome back' + supporting text
- Outlined text fields with a leading icon; password end icon (show/hide)
- Text button 'Forgot password?'
- Main button 'Log in' (56 dp)
- Text button 'Don't have an account? Sign up'

**Interactions**
- Log in → loading state → Home
- Sign up → Register
- Forgot password → Forgot password
- Eye icon toggles password visibility
- Inline validation on submit (valid email, password not empty)

**States**
- Default
- Validation errors (helper text in error color)
- Loading (A03)
- Auth error (A03)

**Android implementation**
- LoginActivity / activity_login.xml
- PetCare.TextField (OutlinedBox) + end_icon_mode=password_toggle
- AuthViewModel (existing)

### A03 · Authentication loading & error — Compact

Loading state while FirebaseAuth runs and error banners for failed sign in.

**Components**
- Progress bar under the button
- Main button is greyed out while busy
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
- Resource\<T> LOADING/ERROR (existing)
- ErrorMapper messages
- LoadingIndicator in activity_login.xml

### A04 · Registration — Compact

Create an account with name, email and password.

**Components**
- Small top app bar with back
- Four outlined text fields with a leading icon (name, email, password, confirm); helper text 'Use at least 8 characters'
- Password end icons
- Main button 'Create account'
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

Request a reset email; confirmation message.

**Components**
- Small app bar with back
- Explanation text
- Email text field
- Filled 'Send reset link' button
- Success message banner (tertiaryContainer)
- Wavy progress bar while sending

**Interactions**
- Send → progress → confirmation message
- Back arrow → Login

**States**
- Form
- Sent
- Error (offline) shown as banner

**Android implementation**
- ForgotPasswordActivity / activity_forgot_password.xml
- FirebaseAuth.sendPasswordResetEmail via AuthRepository

## Dashboard

### D01 · Dashboard — Compact

Personalised overview: day progress, stats, quick actions, today's checklist, upcoming, recent.

**Components**
- Greeting, date, and a round profile button with the first letter of the name
- Dark purple card 'Daily progress': %, bar, 'x of y tasks done', dog and cat picture
- One row with four numbers: Pets, Today, Done, Pending
- My pets: round pictures with names (hidden without pets)
- Quick actions in a 3 × 2 grid: Add pet, Add task, Routine, Expenses, Places, Share
- Today's checklist: category icon, title, pet · category, status label, due time, checkbox
- Upcoming, Recent activity, gesture hint
- Bottom navigation with outline icons

**Interactions**
- Profile button → Profile (X02); a pet → Pet details (P04)
- Quick actions open the form or screen with that name
- Checkbox or swipe right completes; swipe left asks to delete; shake asks to reset

**States**
- Loading
- Populated
- First run: zero counters and short empty texts
- Error banner + retry
- Offline banner

**Android implementation**
- DashboardFragment / fragment_dashboard.xml
- view_home_*.xml parts, shared by phone and tablet
- DashboardViewModel + DashboardStats

### D02 · Dashboard — Tablet

Two-column dashboard with rail navigation.

**Components**
- Navigation rail with the five tabs
- Left column: progress card, numbers, My pets, quick actions
- Right column: today's checklist, upcoming, recent
- Same parts as on the phone

**Interactions**
- Same as D01

**States**
- Loading
- Populated
- Empty
- Error

**Android implementation**
- layout-sw600dp/fragment_dashboard.xml (two columns)
- NavigationRailView with the same id nav_bar

## Pet Management

### P01 · Pet list — Compact

All pets with search; empty state.

**Components**
- Large headline title (fixed; only Settings collapses)
- Search field
- Pet cards: picture, name, species · breed, age
- Extended FAB 'Add pet'
- Empty state with illustration

**Interactions**
- Tap row → Pet details
- Type to filter live (PetFilter)
- FAB → Add pet
- FAB collapses on scroll

**States**
- Loading
- Populated
- Empty (no pets)
- No search results ('No pets match your search')
- Error
- Offline

**Android implementation**
- PetListFragment / fragment_pet_list.xml + item_pet.xml
- PetAdapter
- ExtendedFloatingActionButton

### P02 · Add pet — Compact

Add pet form; the chosen photo is uploaded to Cloudinary when the pet is saved.

**Components**
- Allergies, vaccinations and favourite toys: page PH1
- Small app bar with back
- Square picture (paw until a species or photo is chosen); tapping it also opens the sheet
- Text button 'Photo options' opens a modal bottom sheet (Choose photo / Remove photo / Cancel)
- Outlined text fields with a leading icon; dropdowns for species, breed and gender
- Date picker field, notes field
- Main button 'Save' + wavy progress while saving

**Interactions**
- Photo options → bottom sheet (always expanded, also on landscape tablets); Choose photo → system picker, image scaled down and uploaded to Cloudinary on Save (needs a connection); Remove photo deletes it from Cloudinary; Remove photo is hidden when no photo is set
- Birthday → Material date picker
- Save validates, then writes to Firestore. An empty name shows "Enter your pet's name"; each error goes away as soon as its field changes
- Back with edits is allowed (nothing is saved)

**States**
- Empty
- Photo sheet open
- Photo chosen
- Validation errors (field shakes once when it turns invalid)
- Saving

**Android implementation**
- PetEditActivity / activity_pet_edit.xml
- PhotoSheet.show() / layout/sheet_photo.xml (BottomSheetDialog, shared with the routine form)
- PetViewModel.savePet → PhotoCodec (scale to 1280 px JPEG) → CloudinaryClient.upload (petcare/\<uid>/\<petId>); Firestore stores photoUrl
- MaterialDatePicker

### P03 · Edit pet & delete confirmation — Compact

Edit an existing pet; delete from the pet details screen.

**Components**
- Allergies, vaccinations and favourite toys: page PH1
- Same form as P02, prefilled
- Delete is a text button on the details screen
- Alert dialog (28 dp corners, icon, red Delete button)

**Interactions**
- Delete pet → dialog → moves the pet with its tasks, routines and history to the Recycle Bin for 30 days
- Cancel keeps data
- Save updates updatedAt

**States**
- Filled
- Saving
- Delete in progress
- Error banner

**Android implementation**
- PetEditActivity (edit mode), PetDetailActivity delete_pet
- MaterialAlertDialogBuilder with the Expressive dialog style
- PetRepository.deletePet + CloudinaryClient.deleteImage

### P04 · Pet details — Compact

Pet profile with facts and the pet's tasks.

**Components**
- Allergies, vaccinations and favourite toys: page PH1
- Small app bar with edit action
- Picture with name and species · breed beside it
- Card with one labelled line each for age, gender, birthday, weight, notes
- Task rows with checkboxes
- Outlined 'Add task', text 'Delete pet'

**Interactions**
- Edit → Edit pet
- Add task → task form with this pet preselected
- Row tap → task screen; checkbox completes
- Delete pet → confirmation dialog (P03)

**States**
- Loading
- Populated
- No tasks yet (inline text)
- Photo missing or offline (paw placeholder)

**Android implementation**
- PetDetailActivity / activity_pet_detail.xml
- menu_pet_detail.xml
- ImageLoader downloads a small CDN rendition of photoUrl (memory + HTTP disk cache)

## Care Tasks

### T01 · Task list, search & filter — Compact

All tasks with search, status chips, pet filter and FAB.

**Components**
- Headline title + share (SMS) action
- List / Daily / Weekly switch (daily and weekly views: page SC1)
- Search field
- Status filter chips (All, Pending, Completed, Overdue)
- Pet filter dropdown
- Task cards: category icon, title, pet · category, checkbox, status label, due time
- Extended FAB 'Add task'
- Bottom navigation with outline icons

**Interactions**
- Chip toggles filter instantly (TaskFilter)
- Row tap → task screen
- Checkbox completes; swipe gestures (see G01/G02)
- FAB → Add task
- Share icon → SMS delegation
- Shake resets today (G03)

**States**
- Loading
- Populated
- Filtered
- Empty / no match (both show 'No tasks')
- Error
- Offline

**Android implementation**
- TaskListFragment / fragment_task_list.xml + item_task.xml
- TaskAdapter + TaskSwipeCallback (existing)
- Chip.Filter, TextInputLayout (PetCare.SearchField)
- CategoryStyle maps category → icon + container colour

### T02 · Add task & Edit task — Compact

Create a task and view/edit an existing one (same screen).

**Components**
- Small app bar with back (+ share action when editing)
- Outlined fields with icons; exposed dropdowns (pet, location, category, priority)
- Due date and time picker fields side by side
- Switch with check thumb (reminder)
- Filled 'Save', outlined 'Share via SMS', text 'Delete'

**Interactions**
- Save → writes task + schedules reminder; each field error goes away as soon as that field is filled in
- Pickers: MaterialDatePicker / MaterialTimePicker
- Share → SMS delegation with this task preselected
- Delete → confirmation dialog (T03)

**States**
- Create
- Edit
- Validation errors
- Saving

**Android implementation**
- TaskEditActivity / activity_task_edit.xml (create + edit)
- MaterialSwitch
- ReminderScheduler.schedule()

### T03 · Task completion & delete confirmation — Compact

Completion feedback and delete confirmation.

**Components**
- The task is ticked, struck through and moves below the open tasks
- Snackbar with Undo
- Progress updates
- Delete dialog names the task

**Interactions**
- Checkbox or swipe right completes the task and writes a completion record
- Undo reverts within 5 s
- Delete confirmed → row collapses 250 ms
- Deleting one generated occurrence adds its date to the routine's skippedDates automatically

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

Tasks on tablets: rail navigation and a wide, centred list; forms open as full screens.

**Components**
- Rail + extended FAB
- Search, filter chips and pet dropdown as on phone
- Wide task rows (same row component)

**Interactions**
- Row tap opens the task screen (TaskEditActivity)
- Checkbox, swipe right/left and shake work as on phone

**States**
- Loading
- Populated
- Empty / no match (both show 'No tasks')
- Error

**Android implementation**
- layout/fragment_task_list.xml with list_side_padding (48 dp on sw600dp); detail is a separate screen on every width

## Care Routines

### R01 · Routine overview — Compact

Recurring care templates; each generates 7 days of tasks.

**Components**
- Title with 'Filter' and '+' buttons
- Switch: My routines / Calendar (calendar: page RC1)
- Dark card for today: 'x of y done', bar, and the next or overdue routine
- Routine cards: icon, name, pet · priority, times, on/off switch
- On each card: History, Duplicate, and a bell when reminders are on
- Empty state with picture and New routine button

**Interactions**
- Tap a card → Edit routine (R03)
- Switch pauses or resumes the routine
- Duplicate opens a new routine with the same details
- History → RH1; Filter → RF1; + → New routine (R02)
- Tap the dark card → today in the calendar

**States**
- Loading
- Populated
- Paused (dimmed)
- Empty
- Nothing matches the filters
- Error

**Android implementation**
- RoutineListFragment / fragment_routine_list.xml + item_routine.xml
- routine_overview.xml, RoutineAdapter, RoutinePlanner
- MaterialSwitch, MaterialButtonToggleGroup

### R02 · Create routine — daily & weekly — Compact

Form for a new routine; a quick start fills the first fields.

**Components**
- Quick start chips: Breakfast, Morning walk, Dinner, Brushing
- Name, pet, category, priority
- Repeat: Daily / Weekly
- Weekly: 'Weekdays' and 'Weekends' shortcuts and seven day chips
- Time
- Next dates: shows the first three dates before saving
- Supplies, notes and image (optional), Remind me, Save

**Interactions**
- A quick start chip fills in name, category and time
- Save → routine + tasks for the next 7 days
- Supplies and notes are copied into every task
- Photo options → the same sheet as for pets
- Weekly needs at least one day

**States**
- Daily
- Weekly
- Validation errors
- Saving

**Android implementation**
- RoutineEditActivity / activity_routine_edit.xml
- RoutineGenerator, RecurrenceCalculator
- RoutineViewModel.save() → CloudinaryClient (petcare/\<uid>/routine_\<id>)

### R03 · Edit & delete routine — Compact

Same form with the saved values, and the delete question.

**Components**
- Same form as R02, filled in
- Text button 'Delete routine'
- Confirmation dialog that names the routine
- Routine history: page RH1

**Interactions**
- Save updates the routine and its open tasks
- Delete → dialog → the routine moves to the Recycle Bin for 30 days; its unfinished tasks are removed and the history is kept

**States**
- Active
- Paused
- Delete confirmation

**Android implementation**
- RoutineEditActivity (edit mode)
- MaterialAlertDialogBuilder
- SoftDelete fields deletedAt, expireAt

### RC1 · Routine calendar — Compact

The calendar side of the Routines tab: one week at a time.

**Components**
- Month button, 'Today', and arrows for the week
- Week strip Monday to Sunday; a dot means something is planned
- Day line: date and 'x of y done'
- Entries: icon, name, pet · time, status label, checkbox
- Dialog for one entry: pet, time, supplies

**Interactions**
- Tap a day → its entries; arrows move one week; the month button opens the date picker
- Checkbox completes the entry
- Tap an entry → Edit this task, Edit routine or Skip this time
- Skip this time asks first; only that one date moves to the Recycle Bin
- The filters of RF1 also apply here

**States**
- Loading
- Entries for the day
- Nothing planned on this day
- Planned (beyond the next 7 days, not saved yet)
- Error

**Android implementation**
- RoutineCalendar, routine_week.xml
- RoutineAgendaAdapter / item_routine_agenda.xml
- RoutinePlanner.week (pure Java)

### RF1 · Routine filters — Compact

Find routines by pet, category, status or repeat.

**Components**
- Dialog: search, pet, category, status, repeats, sort list by
- Buttons: Reset, Cancel, Apply
- Chips under the switch show each filter in use, with 'Clear filters' first

**Interactions**
- Apply → list and calendar show only matching routines
- Tap a chip → removes that filter
- Reset or Clear filters → everything is shown again

**States**
- No filter (no chips)
- Filtered
- Nothing matches: short text and a Clear filters button

**Android implementation**
- RoutineFilters / dialog_routine_filters.xml
- RoutinePlanner: query, pet, category, status, repeats, sort
- Filters are kept when the screen rotates

## SMS Delegation

### S01 · SMS delegation — Compact

Choose a task, enter a recipient, check the message and open the SMS app.

**Components**
- Small app bar
- Explanation text
- Exposed dropdown (task), phone field, editable message field (the preview)
- Filled 'Open SMS app' button
- Error banner when no SMS app exists

**Interactions**
- Open SMS app → ACTION_SENDTO smsto:\<number> with sms_body (no SEND_SMS permission)
- Message text is editable before sending
- Validation errors inline

**States**
- Ready
- Validation error
- No SMS app installed
- No tasks to share (empty text)

**Android implementation**
- SmsDelegationActivity / activity_sms_delegation.xml
- SmsMessageBuilder (existing)
- Intent.ACTION_SENDTO, Uri.parse('smsto:…'), putExtra('sms_body')

## Gesture Controls

### G01 · Swipe right to complete — Compact

Swipe a task row right to complete it.

**Components**
- Row follows finger
- Green band with a check icon
- On release: the row comes back, is ticked and struck through, and moves below the open tasks
- Snackbar with Undo

**Interactions**
- Swipe right ≥ 50 % → complete
- Swipe \< 50 % → springs back
- Equivalent: checkbox (accessibility)

**States**
- Idle
- Dragging
- Completed
- Cancelled

**Android implementation**
- TaskSwipeCallback (ItemTouchHelper) — onChildDraw paints the reveal
- onSwiped ends the swipe first (row back in place), then the task is saved

### G02 · Swipe left to delete — Compact

Swipe a task row left; confirm before deleting.

**Components**
- Red band with a trash icon
- Row springs back, then the confirmation dialog opens (nothing is deleted by the swipe alone)
- Row collapse animation after confirm
- Snackbar 'moved to the Recycle Bin' with Undo

**Interactions**
- Swipe left ≥ 50 % → dialog
- Cancel → row stays
- Delete → the task moves to the Recycle Bin for 30 days and its reminder is removed (a routine task also adds its date to skippedDates)
- Equivalent: 'Delete' button in Edit task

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
- A shake opens the confirmation dialog
- Rows animate back to unchecked
- Snackbar confirmation

**Interactions**
- Shake (accelerometer > threshold, debounced) → dialog
- Cancel → nothing changes
- Reset → today's tasks set to pending, completion records removed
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
- Short text: reminders work offline after a sync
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
- Upcoming: one card per task with category icon, pet and time
- Notification (small icon, title, text, tap target)

**Interactions**
- Row → Task details
- Notification tap → Task details (deep link)
- No action buttons: tapping the notification is the only interaction

**States**
- Empty ('Nothing coming up')
- Populated
- Overdue (warning chip)

**Android implementation**
- Upcoming section = DashboardFragment upcoming_list; notification via NotificationHelper (existing)

## Settings

### X01 · Settings — Compact

Profile, notifications, gestures, storage, about, logout.

**Components**
- Records section (Expenses, Recycle Bin): pages EX1 and RB1
- Collapsing medium app bar (title shrinks into a pinned toolbar when scrolling)
- Lavender account card → Profile
- Appearance card: segmented System / Light / Dark buttons (MaterialButtonToggleGroup)
- Switch rows
- Exposed dropdown
- Outlined buttons 'Saved places' and 'Delete all my photos'; About text
- Outlined 'Log out'

**Interactions**
- Profile card → Profile (X02)
- Appearance buttons → theme changes at once and is remembered (X05)
- Delete all my photos → confirmation dialog → deletes every photo of this user on Cloudinary, clears the photo of each pet and routine, then a snackbar (needs a connection)
- About: version text only
- Log out → dialog (X03)

**States**
- Loading profile
- Loaded
- Offline

**Android implementation**
- SettingsFragment / fragment_settings.xml (CoordinatorLayout + AppBarLayout + CollapsingToolbarLayout)
- AppPreferences (existing)

### X02 · Profile & account — Compact

View/edit profile, change password, delete account.

**Components**
- Small app bar
- Name field (editable), email field (read-only)
- Filled 'Save', outlined 'Change password (email link)' (confirmation dialog), text 'Delete account'

**Interactions**
- Save writes the name to users/{uid}
- Change password sends a reset link to the account e-mail
- Delete account → confirmation dialog (X03)

**States**
- Loaded
- Saving
- Re-auth required
- Error

**Android implementation**
- ProfileActivity / activity_profile.xml + dialog_password.xml
- UserRepository + AuthRepository (existing)

### X03 · Log out & delete account dialogs — Compact

Confirmation dialogs for leaving the session or removing the account.

**Components**
- Alert dialogs (28 dp corners) with consequence text
- Destructive action in error color, never the default focus

**Interactions**
- Log out → FirebaseAuth.signOut → Login (back stack cleared)
- Delete account → re-authentication → removes Firestore data and the auth user

**States**
- Open
- Working
- Error

**Android implementation**
- SettingsFragment logout; ProfileActivity delete_account
- MaterialAlertDialogBuilder

### X05 · Appearance (theme switch) — Compact

Choose System, Light or Dark in Settings. The choice is saved on the device and applied immediately.

**Components**
- Section 'Appearance' with a three-segment toggle group: System (default), Light, Dark
- The selected segment is filled; the others are outlined
- Dark frame shows the real dark palette (values-night/colors.xml)

**Interactions**
- Tap a segment → the setting is saved immediately and the screen recreates itself in the new theme (no restart, no Save button)
- System → follows the device setting, also when it changes later
- The choice survives closing and reopening the app and is applied again when the app process starts
- It is a device preference: it is not stored in Firestore and not cleared at logout

**States**
- System (default)
- Light
- Dark

**Android implementation**
- fragment_settings.xml: MaterialButtonToggleGroup theme_group (theme_system / theme_light / theme_dark), singleSelection + selectionRequired
- AppPreferences.themeMode / applyTheme (SharedPreferences, key theme_mode)
- PetCareApp.onCreate applies it with AppCompatDelegate.setDefaultNightMode; values-night/colors.xml holds the dark palette
- ThemeSwitchTest (instrumented)

## Tablet Layouts

### TB1 · Pets — Tablet (list-detail)

Pet list on the left, details of the selected pet on the right, beside the navigation rail.

**Components**
- Two panes (list 2/5, details 3/5) in layout-sw600dp/fragment_pet_list.xml
- Selected pet card is highlighted (checked state)
- Details = PetDetailFragment embedded in the right pane, no back arrow
- Task rows use the full pane width (detail_side_padding), so titles stay on one line
- Before a pet is chosen the right pane shows 'Select a pet to see its details'

**Interactions**
- Tap card → details appear on the right (no navigation)
- Edit pencil → Edit pet screen; deleting the selected pet clears the pane
- Selection survives rotation (saved in state)

**States**
- Nothing selected (hint)
- Pet selected
- Empty list

**Android implementation**
- PetListFragment (twoPane flag, selectedId)
- PetDetailFragment via child fragment manager
- PetAdapter.setSelectedId
- ModelCopy used by the edit screens so rows refresh

### TB2 · Routines — Tablet

Routine cards in two columns.

**Components**
- Rail
- Routine cards in 2 columns; the calendar uses the same switch

**Interactions**
- Same as R01

**States**
- Empty / Loading / Populated

**Android implementation**
- RoutineListFragment: GridLayoutManager(integer pet_columns = 2 on sw600dp)

### TB3 · Settings & forms — Tablet

Settings beside the navigation rail.

**Components**
- Same layout file as phone (fragment_settings.xml); content fills the width next to the rail
- Same components as phone, including the Appearance toggle

**Interactions**
- As X01

**States**
- As X01

**Android implementation**
- fragment_settings.xml (no sw600dp variant; NestedScrollView + collapsing app bar)

## Places (Geotagging)

### PL1 · Places Home — Map

Places opens on the map: category chips, search, custom pins, a selected-place preview card, a current-location button and an Add FAB. Phone and tablet.

**Components**
- Top bar: back, 'Places', Map | List segmented toggle (phone only)
- Search field (PetCare.SearchField) and a horizontally scrolling category chip row: All, Veterinary, Grooming, Dog Parks, Pet Shops, Animal Shelters, Other
- MapLibre MapView, full width and height; custom category pins (white ring, white icon, category colour); the selected pin is larger
- Preview card for the selected place: icon, name, category, address, pets, favourite, 'Directions'
- Small FAB: current location. Extended FAB: Add place
- Text credit '© OpenStreetMap contributors' (always visible, opens the copyright page)
- Blue dot + halo = the user's location (only after they asked for it)

**Interactions**
- Tap a pin: select it and show the preview card; tap the map: deselect
- Tap the preview card: Place Details (PL5); 'Directions' opens a navigation app
- Category chip / search filter pins and list together
- Current-location button: explanation → one system prompt → map centres on the fix (PL8, PL9)
- Tablet: tapping a list row selects its pin; tapping the preview card opens details

**States**
- Selected / none selected
- Filtered to nothing (list shows 'No matching places', map keeps its position)
- Map failed to load (PL10)
- Location not yet requested: no blue dot

**Android implementation**
- PlacesActivity + activity_places.xml (layout-sw600dp variant is two-pane)
- PlaceMapController (MapView lifecycle, GeoJSON source + SymbolLayer pins, circle layers for the user dot)
- PlaceViewModel (filter, sort, selection shared by map and list)
- MapStyleProvider (tile source from maps.properties), MapAttribution

### PL2 · Places Home — List

The same data as a list: search, filters, sort and favourites. Switching between Map and List keeps the filter and the selection.

**Components**
- Same app bar, search, category chips and Map | List toggle as PL1
- Sort chip (assist chip with a menu): Name (A to Z), Newest first, Favourites first
- Place cards: category icon on a category-coloured disc, name, category, address, pets that use it, favourite heart
- Add place extended FAB

**Interactions**
- Tap a card: Place Details (PL5) on phones; on tablets it selects the pin and shows the preview card
- Tap the heart: toggle favourite (written immediately)
- Map | List: swaps the panes, filter/search/sort/selection are unchanged

**States**
- Populated
- Empty (no places) and empty-filtered: see PL10
- Loading (first snapshot): loading indicator

**Android implementation**
- activity_places.xml / item_place.xml
- PlaceAdapter (ListAdapter + DiffUtil; the same item layout is the map preview card)
- PlaceFilter (pure Java: search, category, sort)

### PL3 · Add Place

Add a place by address search, 'use my location' or 'pick on map'. Nothing needs location permission; the draft survives rotation.

**Components**
- App bar with back arrow (asks 'Discard changes?' when the draft differs)
- Place name, Category dropdown (Veterinary, Grooming, Dog Parks, Pet Shops, Animal Shelters, Other)
- Address search field + results list (on request: arrow or search key, min 3 letters, at least 1.1 s between requests)
- Location card: 160 dp non-interactive map preview, coordinates, inline error, 'Use my location', 'Pick on map'
- Address, Phone, Notes fields; Pets that use this place (filter chips); Favourite switch; Save

**Interactions**
- Search address: pick a result and the pin, coordinates and address are filled
- Use my location: explanation, system prompt, fix, then pin and address (PL8/PL9)
- Pick on map: opens Select Location (PL4); the result returns here
- Save: validates name, category, location, phone; on success the form closes
- Back with changes: 'Discard changes?' dialog

**States**
- Empty / validation errors / filled
- Searching, no results, search error, rate limited (status line under the search field)
- Saving (linear progress, Save disabled)
- Rotation: draft kept in PlaceFormViewModel

**Android implementation**
- PlaceEditActivity + activity_place_edit.xml
- PlaceFormViewModel + PlaceFormState (pure Java validation)
- GeocodingService / NominatimGeocoder (rate limited, cached)
- LocationAccess (permission flow)
- PlaceRepository.savePlace writes users/{uid}/places/{placeId}

### PL4 · Select Location on Map

Move the map under a fixed centre pin. The address is looked up once the map settles. Works without any permission.

**Components**
- Full-screen MapView with a fixed centre pin (the map moves, not the pin)
- Back button and hint pill on top, current-location FAB, OSM credit
- Bottom card: looked-up address, coordinates, 'Use this location'

**Interactions**
- Pan/zoom: coordinates update continuously; the address is looked up 0.7 s after the map stops
- Current-location button: permission flow, then the map centres on the fix
- Use this location: returns latitude, longitude and the address (if found) to the form
- Back: returns nothing

**States**
- Looking up address ('Finding address')
- Address not available: 'Address not available. You can type it on the form.'
- Map failed to load: message in the card
- No permission: fully usable

**Android implementation**
- PlacePickerActivity + activity_place_picker.xml
- PlacePickerViewModel (settled reverse geocoding, drops stale lookups)
- NominatimGeocoder.reverse (cached, rate limited)
- PlaceMapController

### PL5 · Place Details

Everything about one place and the actions that matter: directions, call, open in a map app, edit, delete.

**Components**
- Toolbar: back, Edit, Delete
- Non-interactive 200 dp map preview with the category pin and OSM credit
- Category chip, favourite mark, name (Headline Medium), rows: address, coordinates, phone, created date, notes, pets
- Get directions (filled), Call (tonal), Open in map (outlined)

**Interactions**
- Get directions / Open in map: ACTION_VIEW geo: URI with the coordinates; falls back to the OpenStreetMap directions page in a browser; otherwise a Snackbar explains. No routing is done inside the app
- Call: opens the dialler with the number (the user presses call); hidden when there is no valid number
- Edit: PL6. Delete: confirmation dialog, then the place moves to the Recycle Bin for 30 days and appointments keep working without a location

**States**
- No phone: Call hidden
- Invalid or missing coordinates: directions disabled, the coordinates row says so
- Place deleted elsewhere: screen closes
- Map unavailable: grey placeholder with a message

**Android implementation**
- PlaceDetailActivity + activity_place_detail.xml + menu_place_detail.xml
- DirectionsLauncher (geo: URI, web fallback, no-app result)
- PlaceRepository.deletePlace (clears placeId on referencing appointments in the same batch)

### PL6 · Edit Place

Edit uses the Add Place form filled from the stored place. Cancel never changes the stored document.

**Components**
- Identical form to PL3, title 'Edit place', every field pre-filled
- Pin shown in the 160 dp preview; coordinates under it
- 'Discard changes?' dialog: Keep editing | Discard

**Interactions**
- Save: validates again and writes updatedAt with a server timestamp
- Back/up with changes: confirmation; without changes: closes at once
- Cancel/discard: the stored place (and the list behind it) is untouched, because edits live only in the ViewModel draft

**States**
- Loading the stored place (form briefly empty)
- Unsaved changes / no changes
- Validation errors as PL3

**Android implementation**
- PlaceEditActivity (same screen, placeId extra)
- PlaceFormViewModel.onPlaceLoaded + PlaceFormState.differsFrom
- PlaceRepository.savePlace keeps createdAt and refreshes updatedAt

### PL7 · Appointment Location Selection

An appointment (care task) can point at a saved place. The field is optional and old appointments keep working.

**Components**
- Add/Edit task form gains a 'Location (optional)' dropdown below Pet (pin icon)
- Items: 'No location' + the user's saved places (name); nothing else about the form changes

**Interactions**
- Choose a place: the task stores placeId; choose 'No location': placeId is cleared
- Old tasks without placeId open exactly as before
- Deleting a place clears placeId on every appointment that used it (same batch)

**States**
- No places yet: only 'No location'
- Selected place deleted: shows 'No location'
- Rotation: selection kept in saved state

**Android implementation**
- TaskEditActivity + activity_task_edit.xml (place_layout / place)
- CareTask.placeId (optional string), PlaceLinks (pure lookup), PlaceViewModel.getAllPlaces()
- firestore.rules careTasks: optional placeId of at most 100 characters

### PL8 · Location Permission Explanation

PetCare explains why it wants the location before the system prompt, once, and only when the user asks for 'my location'.

**Components**
- Dialog with a location icon, title 'Use your location?', plain explanation, 'Choose on map' and 'Continue'
- Then the real Android permission sheet (precise / approximate; while using / once / don't allow)

**Interactions**
- Continue: system prompt; granted: one fix is requested and the map/pin moves there
- Choose on map (or tapping outside): Select Location on Map (PL4), no permission asked
- PetCare never asks at app start and never repeats the system prompt after a refusal (PL9)

**States**
- Not requested yet (this page)
- Granted precise / granted approximate (a Snackbar says an approximate location is used)
- Denied / permanently denied / services off: PL9

**Android implementation**
- LocationAccess (ActivityResult RequestMultiplePermissions)
- LocationPermissionState.of(fine, coarse, askedBefore, rationale)
- AppPreferences.locationPermissionAsked
- ACCESS_FINE_LOCATION + ACCESS_COARSE_LOCATION only; foreground, one-shot, never background

### PL9 · Permission Denied and Manual Selection

If location is refused or off, nothing is lost: the user is offered the map, the app settings, or typing an address.

**Components**
- Denied dialog: 'Location is off for PetCare' with 'Choose on map' and 'Open settings'
- Services-off dialog: 'Location services are off' with 'Choose on map' and 'Location settings'
- Snackbars for timeout, unavailable and error; manual map picker (PL4)

**Interactions**
- Choose on map: opens PL4 (works with no permission)
- Open settings: the app's system settings page (the only way to grant after a refusal)
- The address search and the Address field remain available at all times

**States**
- Not requested / granted precise / granted approximate
- Denied once, permanently denied, services disabled
- Timeout (12 s), unavailable (no fix or no Google Play services), error

**Android implementation**
- LocationAccess dialogs and snackbars
- LocationProvider.requestOnce(): FusedLocationProviderClient, 12 s timeout, falls back to the last known location, cancellable, nothing is stored

### PL10 · Empty, Loading and Error States

The non-happy states of the Places home. The same components fill the list pane and the map pane on tablets.

**Components**
- Empty: illustration tile, 'No places yet', one sentence, 'Add place' button
- Loading: loading indicator over the map area
- Map error: 'The map couldn't load', explanation, 'Try again'; the list keeps working
- Empty-filtered list: 'No matching places / Try another search or category.'
- Firestore error: Snackbar through ErrorSink (as everywhere else)

**Interactions**
- Add place: opens PL3
- Try again: reloads the map style; places data is unaffected
- Search/category with no hit: empty-filtered state, filters stay editable

**States**
- No places / filtered to nothing / loading / map failed / offline
- The map never blocks the list: if tiles fail, saved places, add, edit, delete and directions still work
- Tablet: the same cards appear in the list pane and over the map pane

**Android implementation**
- layout_empty.xml via EmptyView (list_empty, map_error)
- LoadingIndicator (map_loading, list_loading)
- PlaceMapController.Listener.onMapFailed shows map_error

## Care Tasks

### SC1 · Schedule: daily & weekly — Compact

Care tasks as a day or a week.

**Notes**
- The switch List / Daily / Weekly shows the same tasks; nothing is copied.
- ‹ and › move one day or one week; a tap on the date opens the date picker.
- Strip Monday to Sunday: a tap opens the day (daily) or jumps to it (weekly); a dot means something is planned.
- A week runs from Monday to Sunday. Empty days say "Nothing planned".
- Days beyond the next 7 show routine occurrences as "Planned"; they are not saved yet.
- Add task in the daily view starts on the day that is shown.

## Care Routines

### RH1 · Routine history: daily, weekly & monthly — Compact

What was done for one routine, by day, week or month.

**Notes**
- The card on top answers the main questions: how often, when last, and which days this week.
- Switch: Daily, Weekly or Monthly.
- Daily is a timeline: a line joins the check marks, newest first.
- Weekly shows seven circles for each week; Monthly shows completions and days with care.
- An empty circle only means "no completion recorded"; the app does not claim that a day was missed.
- Status is shown with an icon and a word, never by colour alone.

## Expenses

### EX1 · Expenses: overview & form — Compact

What was spent, in total and for each pet.

**Notes**
- One colour per chart; every bar has its value written on it.
- Amounts in different currencies are never added up; a currency row appears when there is more than one.
- The category decides which extra fields are shown (clinic, dosage, product, groomer).
- A purchase for several pets is split equally, and the form says so before saving.
- The chips on top choose the pet; the choice stays while scrolling.
- A row under "By pet" opens that pet's page (EX2).

### EX2 · One pet: spending & care records — Compact

Form for one expense.

**Notes**
- Opened from Pet details or from "By pet" in the overview.
- A shared purchase shows only this pet's part, with the full amount below it.
- The records only repeat what the owner typed in; the app gives no medical advice.
- A next date is a plan, not a booked appointment.

## Pet Management

### PH1 · Pet health & favourites: details & form — Compact

Health, favourites and spending of one pet.

**Notes**
- Three cards that open and close, so the page stays short.
- Entries are added in a dialog and saved together with the pet.
- Vaccinations say what was recorded: "Next due", "Due date passed" or "No next date recorded". Never "complete".
- A favourite toy can have a photo (added in its dialog, stored with the pet photos).
- The form is divided into Basic information, Physical information and Health and favourites.
- Older pets without these lists show "None recorded".

## Recycle Bin

### RB1 · Recycle Bin & Undo — Compact

Deleted records wait here for 30 days.

**Notes**
- Undo is a shortcut; the Recycle Bin (Settings > Records) keeps everything for 30 days.
- Each message belongs to one record, so a second deletion never loses the first.
- Delete forever asks for confirmation and cannot be undone.
- A pet takes its tasks, routines and history along and brings them back. Its expenses stay.
- A restored record gets its normal place back and does not expire.
