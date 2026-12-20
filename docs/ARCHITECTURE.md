# PetCare architecture

Java + XML only (no Kotlin, no Compose). Package `com.elysha.petcare`.

```
ui/          Activities, Fragments, RecyclerView adapters
viewmodel/   AndroidX ViewModel + LiveData; one per feature area, built by ViewModelFactory
data/model/       POJOs mapped by Firestore
data/repository/  Auth/Pet/Task/Routine/Reminder repositories (business rules + Firestore access)
data/firebase/    FirestoreRefs, QueryLiveData / DocumentLiveData (snapshot listeners), ChunkedBatch
data/local/       PhotoStorage: pet photos in internal storage (files/pet_photos), path only in Firestore
notifications/    ReminderScheduler, ReminderReceiver, BootReceiver
sensors/          ShakeDetector (accelerometer)
utils/            DateUtils, Validators, Recurrence, ReminderCalculator, TaskLogic, UiUtils, ErrorSink
AppContainer      hand-written service locator (no DI framework), created lazily by PetCareApp
```

Key decisions
- **Firestore is the primary database.** Pets, tasks, routines, completions and reminders live under `users/{uid}/...`.
- **Pet photos never leave the device** (no Firebase Storage). Firestore holds only the relative path.
- **Routines generate tasks** for a 7-day horizon with deterministic ids `routineId_yyyyMMdd`, so regeneration is idempotent. Deleting a single occurrence records the date in the routine's `skippedDates`.
- **Writes are batched** with `ChunkedBatch` (400 operations per commit, under Firestore's 500 limit).
- **Queries are single-field** with client-side sorting, so no composite indexes are needed.
- **Errors** flow through `ErrorSink` -> `AppContainer.reportError` -> a LiveData that screens show as a Snackbar; an expired session routes to login.
- **Gestures**: swipe right completes, swipe left asks for confirmation and deletes (`TaskSwipeCallback`, `ItemTouchHelper`); shake asks for confirmation and resets today's checklist (`ShakeDetector`).
- **SMS delegation** opens the user's SMS app via an `ACTION_SENDTO smsto:` intent. The app does **not** hold `SEND_SMS`.
- **Reminders** use `AlarmManager.setAndAllowWhileIdle` (inexact, so no exact-alarm permission) and are rebuilt after boot / app update.
- **Look and feel (dev)**: Material 3 Expressive via `Theme.Material3Expressive.DayNight.NoActionBar` (Material Components 1.14.0, Views only), tokens in `values/{colors,type,shapes,themes}.xml` + `values-night/colors.xml`, `SplashActivity` is the launcher and hands over to `MainActivity`. Theme choice (System / Light / Dark, Settings > Appearance) is a device preference in `AppPreferences` (`theme_mode`), applied by `PetCareApp.onCreate` and on change through `AppCompatDelegate.setDefaultNightMode`; it is not stored in Firestore. See `PetCare-Design/Redesign/`.
- **Layouts**: bottom navigation on phones, `NavigationRailView` from `sw600dp`; dimens scale at `sw600dp` and `sw840dp`.

Permissions: INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED.
