# PetCare architecture

Java + XML only (no Kotlin, no Compose). Package `com.elysha.petcare`.

```
ui/          Activities, Fragments, RecyclerView adapters
viewmodel/   AndroidX ViewModel + LiveData; one per feature area, built by ViewModelFactory
data/model/       POJOs mapped by Firestore
data/repository/  Auth/Pet/Task/Routine/Reminder repositories (business rules + Firestore access)
data/firebase/    FirestoreRefs, QueryLiveData / DocumentLiveData (snapshot listeners), ChunkedBatch
data/cloud/       CloudinaryClient (signed upload, Admin API delete), PhotoCodec (scale + JPEG), photoUrl only in Firestore
map/             MapLibre setup, MapStyleProvider (tile source from maps.properties), PlaceMapController, MapAttribution
geo/             GeocodingService + NominatimGeocoder (rate limited), LocationProvider (one-shot fused fix), LocationPermissionState
places/          Pure-Java place logic: PlaceValidator, PlaceFilter, PlaceFormState, PlaceLinks, DirectionsLauncher
bin/             Recycle Bin: SoftDelete (fields), RetentionPolicy (30 days), RecycleBinRepository (delete, restore, purge)
schedule/        Pure-Java daily / weekly schedule and routine history (ScheduleBuilder, SchedulePeriod, RoutineHistory)
expenses/        Money (minor units, currency checks), ExpenseSummary (totals, split between pets), ExpenseCategory
notifications/    ReminderScheduler, ReminderReceiver, BootReceiver
sensors/          ShakeDetector (accelerometer)
utils/            DateUtils, Validators, Recurrence, ReminderCalculator, TaskLogic, UiUtils, ErrorSink
AppContainer      hand-written service locator (no DI framework), created lazily by PetCareApp
```

Key decisions
- **Firestore is the primary database.** Pets, tasks, routines, completions and reminders live under `users/{uid}/...`.
- **Pet photos are stored on Cloudinary** (no Firebase Storage, no local copy). Firestore holds only the https `photoUrl`. The app signs requests with the API secret from `cloudinary.properties` (compiled into the APK, so it can be extracted from it: rotate the secret if an APK leaks). `ImageLoader` downloads a small CDN rendition and relies on memory + `HttpResponseCache`. Changing or deleting a photo needs a connection.
- **Routine supplies, notes and image**: `supplies` and `description` are copied into the notes of each generated task (`RoutineGenerator.taskNotes`); the image is on Cloudinary, like pet photos.
- **Routines generate tasks** for a 7-day horizon with deterministic ids `routineId_yyyyMMdd`, so regeneration is idempotent. Deleting a single occurrence records the date in the routine's `skippedDates`. The task list and the routine list arrive separately, so before writing tasks the generator reads the routines again (`RoutineRepository.currentRoutines`); a routine and its open tasks are deleted in one batch. Otherwise deleted tasks come back (`RoutineTasksTest`).
- **Writes are batched** with `ChunkedBatch` (400 operations per commit, under Firestore's 500 limit).
- **Queries are single-field** with client-side sorting, so no composite indexes are needed.
- **Errors** flow through `ErrorSink` -> `AppContainer.reportError` -> a LiveData that screens show as a Snackbar; an expired session routes to login.
- **Gestures**: swipe right completes, swipe left asks for confirmation and deletes (`TaskSwipeCallback.attach`, `ItemTouchHelper`). `onSwiped` ends the swipe through the helper before it saves: resetting only the translation is not enough, because RecyclerView can reuse the swiped view for the task update and `ItemTouchHelper` would keep drawing it off screen; shake asks for confirmation and resets today's checklist (`ShakeDetector`).
- **SMS delegation** opens the user's SMS app via an `ACTION_SENDTO smsto:` intent. The app does **not** hold `SEND_SMS`.
- **Reminders** use `AlarmManager.setAndAllowWhileIdle` (inexact, so no exact-alarm permission) and are rebuilt after boot / app update.
- **Deleting is a move to the Recycle Bin**: `deletedAt`, `expireAt` (exactly 30 days later) and, for records taken along by a pet, `deletedWith`. `QueryLiveData` leaves out records with `deletedAt`, so every list and counter ignores them. Restore removes the three fields. `RecycleBinRepository.purgeExpired` runs when the app starts with a signed-in user and deletes what has expired, after reading it again from the server. A pet takes its tasks, routines and completions along; its expenses stay. The Undo message (`BaseActivity`) restores that one record.
- **Schedule**: a day runs from midnight to midnight and a week from Monday to Sunday in the device's time zone. Days after the 7 generated ones show the routine's occurrences as "Planned"; these are calculated and never written.
- **Expenses**: amounts are whole numbers in the smallest unit of the currency (`amountMinor`), so nothing is rounded. Currencies are never added together. A purchase for several pets is split equally; left-over cents go to the first pets. "Next planned" dates are notes, not appointments.
- **Pet health**: allergies, vaccinations and favourite toys are lists inside the pet document (at most 50 each). Pets without them load with empty lists, so no migration was needed. The app only repeats what the owner typed and gives no medical advice.
- **Look and feel (dev)**: "Soft Modern" on Material 3 Expressive (palette "Lavender & Peach", `PetCare-Design/Redesign/design-system.md`) via `Theme.Material3Expressive.DayNight.NoActionBar` (Material Components 1.14.0, Views only), tokens in `values/{colors,type,shapes,themes}.xml` + `values-night/colors.xml`, `SplashActivity` is the launcher: first launch of a signed-out install goes to `ui/onboarding/OnboardingActivity` (3 pages, flag `onboarding_done` in `AppPreferences`), otherwise it hands over to `MainActivity`. Theme choice (System / Light / Dark, Settings > Appearance) is a device preference in `AppPreferences` (`theme_mode`), applied by `PetCareApp.onCreate` and on change through `AppCompatDelegate.setDefaultNightMode`; it is not stored in Firestore. See `PetCare-Design/Redesign/`.
- **Places (geotagging)**: saved places live in `users/{uid}/places`; the map is MapLibre Native with OpenStreetMap raster tiles (no Google Maps SDK, no API key), geocoding is Nominatim behind the `GeocodingService` interface, current location is a foreground one-shot fused fix requested only after a user tap and an explanation. Appointments link to a place through the optional `CareTask.placeId`; directions are an `ACTION_VIEW geo:` intent. Tile/geocoder endpoints come from the optional git-ignored `maps.properties` (BuildConfig). `MapSetup.init(context)` must run before a MapView is inflated. Details: `PetCare-Design/Redesign/Geotagging/`.
- **Layouts**: bottom navigation on phones, `NavigationRailView` from `sw600dp`; dimens scale at `sw600dp` and `sw840dp`.

Permissions: INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED, ACCESS_FINE_LOCATION, ACCESS_COARSE_LOCATION (foreground only, requested on a user tap; `uses-feature gps` is not required).
