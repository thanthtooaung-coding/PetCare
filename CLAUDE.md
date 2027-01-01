# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this repo is
Two separate things live here:
- **The Android app** (`app/`, root Gradle project): PetCare for client Elysha. Package `com.elysha.petcare`. **Java + XML only, Material 3, ViewBinding. No Kotlin, no Compose, no DI framework, no Firebase Storage, no Room for cloud data.** Do not change the architecture without asking the user.
- **`PetCare-Design/`**: the user's *university assignment* design docs and Draw.io material. The assignment forbids AI-generated diagrams, wireframes and written sections. Never write or edit `.drawio` content or the assignment write-ups; review and walkthroughs only. `Generated-Practice/` is a script-built practice file, not the user's work. **Exception:** `PetCare-Design/Redesign/` is the separate, unassessed Material 3 Expressive redesign; the user confirmed (2026-12-20) it may be generated, including `PetCare-Expressive-Wireframes.drawio`. Still never touch any other `.drawio` file.

## Commands (Windows; Git Bash or PowerShell)
```powershell
.\gradlew.bat assembleDebug                         # APK: app\build\outputs\apk\debug\app-debug.apk
.\gradlew.bat testDebugUnitTest                     # JUnit4 + Mockito unit tests
.\gradlew.bat testDebugUnitTest --tests "com.elysha.petcare.utils.RecurrenceTest"   # one class
.\gradlew.bat assembleRelease                       # signed only if keystore.properties exists; otherwise app-release-unsigned.apk
```
Instrumented (Espresso) tests need the device **and** the Firebase emulators:
```bash
cd rules-test && npm install && npm run emulators   # Auth 9099 + Firestore 8080; JDK 21 must be first on PATH (default java is 1.8)
adb -s emulator-5554 reverse tcp:9099 tcp:9099      # redo after every device reconnect
adb -s emulator-5554 reverse tcp:8080 tcp:8080
ANDROID_SERIAL=emulator-5554 ./gradlew connectedDebugAndroidTest \
  -Pandroid.testInstrumentationRunnerArguments.emulatorHost=127.0.0.1 \
  -Pandroid.testInstrumentationRunnerArguments.class=com.elysha.petcare.ui.PetAndTaskFlowTest#checkboxTogglesCompletion   # class/method optional
cd rules-test && npm test                           # 43 Firestore rules tests (starts its own emulator)
```
- Needs `local.properties` (`sdk.dir=...`, git-ignored) and `app/google-services.json` (git-ignored; download from the Firebase console). `gradle.properties` pins `org.gradle.java.home` to JDK 21 at `C:/Program Files/Java/jdk-21`.
- BlueStacks usually shows up as two devices (`127.0.0.1:5555` and `emulator-5554`): set `ANDROID_SERIAL=emulator-5554`. After a restart it can be reachable only as `127.0.0.1:5555` (`adb connect 127.0.0.1:5555`); then use that serial everywhere above. Use only the SDK `adb`, never BlueStacks' `HD-Adb` (they fight over port 5037). ADB access must be enabled in BlueStacks. Set all three animation scales (`window_animation_scale`, `transition_animation_scale`, `animator_duration_scale`) to 0, or taps get lost in a different test each run; restore them afterwards.
- Gradle uninstalls the app after a connected run, which wipes its data and login. To keep files (screenshots) or a login, use `adb install -r` and `adb shell am instrument`.
- Full device suite: one `am instrument` run per class (a crash loses the rest of a run), on both layouts, with nothing heavy running beside it. Not part of it: the screenshot walkers `ScreenshotTourTest`, `PlacesScreenshotTour` and `EvidenceTourTest`, and `CloudinaryIntegrationTest`, which talks to the **real** Cloudinary account.
- If the user's own PetCare login is on the device, test a copy of the project outside the repo with the application id `com.elysha.petcare.uitest` (also in its `google-services.json`), so their app stays untouched. Delete the copy afterwards; it contains the credential files.
- `node tools/seed-demo.js` creates a demo user with example data in the **real** project. Only the user runs it, because it asks for a password (`--again` adds what is missing; `SEED_EMULATOR=1` uses the emulators).
- There is no lint task configured.

## Architecture (the parts that span files)
- **Layers:** `ui/` (Activities/Fragments/adapters) -> `viewmodel/` (AndroidX ViewModel + LiveData, created by `ViewModelFactory`) -> `data/repository/` -> Firestore. `AppContainer` is a hand-written service locator, built lazily via `PetCareApp.container(ctx)`.
- **Firestore is the primary DB**, everything under `users/{uid}/{pets,careTasks,careRoutines,taskCompletions,reminders,places,expenses}`; `firestore.rules` is owner-only with no catch-all. Reads are snapshot listeners wrapped as `QueryLiveData`/`DocumentLiveData`. Queries are single-field with client-side sorting, so `firestore.indexes.json` stays empty; keep it that way or add indexes.
- **Pet photos live on Cloudinary** (cloud `mbyzaojr`, ids `petcare/<uid>/<petId>`), via `data/cloud/CloudinaryClient` over plain HttpURLConnection; Firestore holds only `photoUrl` (routine images: `petcare/<uid>/routine_<routineId>`, field `imageUrl`; toy photos: `petcare/<uid>/toy_<photoId>`). There is no local photo storage and still no Firebase Storage. Credentials come from the git-ignored `cloudinary.properties` and are compiled into the APK (the API secret is needed for signed uploads and Admin API deletes): never commit it, never print it. Settings > "Delete all my photos" deletes the user's whole prefix; deleting a pet or the account deletes its photos too.
- **Places / geotagging** (`map/`, `geo/`, `places/`, `ui/places/`): `users/{uid}/places`, MapLibre Native + OSM raster tiles (no Google Maps SDK, no key), Nominatim behind `GeocodingService` (max 1 req/s, searches only on the arrow or search key because its policy forbids autocomplete, UA from `GEOCODER_CONTACT`), one-shot foreground fused location only after a tap and an explanation (never at start, never background). Keep the OpenGL artifact (`android-sdk-opengl`): the default Vulkan build could freeze the app when a map closed. `MapSetup.init(ctx)` must run before inflating a MapView, and inside it `MapLibre.getInstance` precedes `setOkHttpClient`. Tile/geocoder config comes from the optional git-ignored `maps.properties` (`maps.properties.example` is committed); never commit it. Appointments link via optional `CareTask.placeId`. Dashboard layouts exist twice (`layout/` and `layout-sw600dp/`): a new chip must be in both. Docs: `PetCare-Design/Redesign/Geotagging/`.
- **Deletes are soft** (`bin/`): `deletedAt` + `expireAt` (exactly 30 days, enforced by the rules) + `deletedWith` for records a pet took along. `QueryLiveData` hides them; a one-off `get()` does **not**, so filter with `SoftDelete`. Expired records are purged at app start. Expenses survive the deletion of their pet.
- **Expenses** (`expenses/`): `amountMinor` is a long in the smallest unit; never add different currencies. **Schedule** (`schedule/`): "Planned" rows are computed and must never be written.
- **Routines generate tasks** over a 7-day horizon with deterministic ids `routineId_yyyyMMdd` (idempotent regeneration); deleting one occurrence adds the date to the routine's `skippedDates`. Before writing, the generator re-reads the routines (`currentRoutines()`), because the observed list can be stale after a delete and would bring the tasks back (`RoutineTasksTest`). Multi-doc writes go through `ChunkedBatch` (400 ops). Completing/deleting a task also writes the completion history and reminder in the same batch (`TaskRepository`).
- **Errors** funnel through `ErrorSink` -> `AppContainer.reportError` -> an `errors` LiveData shown as a Snackbar (or `sessionExpired` -> login).
- **Reminders:** `ReminderScheduler` uses inexact `AlarmManager.setAndAllowWhileIdle`; `BootReceiver` reschedules after boot and app update. SMS delegation is an `ACTION_SENDTO smsto:` intent only: the app must **not** request `SEND_SMS`.
- **Gestures:** swipe right = complete, swipe left = confirm then delete (`TaskSwipeCallback`, ItemTouchHelper); shake = confirm then reset today (`ShakeDetector`, wired in `MainActivity`). Attach swipes only with `TaskSwipeCallback.attach(list, actions)`: `onSwiped` ends the swipe through the helper, because RecyclerView can reuse the swiped view for the task update and then it would stay off screen, and it must `invalidate()` the list or the coloured band stays. This only shows with animations **on** (`SwipeWithAnimationsTest`).
- **Layouts:** `MainActivity` uses `BottomNavigationView` on phones and a `NavigationRailView` with the same id `nav_bar` in `layout-sw600dp`. BlueStacks at 1600x900/240dpi is a tablet (rail); `adb shell wm size 720x1440` gives the phone layout (`wm density` is ignored).
- **Debug-only** cleartext config (`app/src/debug`) lets tests reach the Auth emulator over HTTP; release stays HTTPS-only.

## Testing gotchas
- `PetCareTestRunner` points Auth/Firestore at the emulator (`emulatorHost` instrumentation arg), so Espresso tests never touch real data. Test accounts are throwaway `ui<timestamp>@example.com` users.
- `firebase.json` sets `singleProjectMode:false`; otherwise the emulator silently drops writes for the project id from `google-services.json`.
- On BlueStacks, Espresso's failure screenshot crashes the process ("UiAutomation not connected") and hides the real assertion error. Reproduce the failing step with logging. `ScreenshotTourTest` draws the window itself for that reason.
- Open tabs with `TestSupport.openTab(R.id.nav_...)`, not a plain click: a tap sent while the main screen is still opening is lost. For Places tests, revoke both location permissions from the host before the run, never during it (that kills the process).
- `adb shell screenrecord` ignores `wm size`: with the phone override it records a small, cropped picture. `screencap` is correct.
- `app/build.gradle` excludes `protobuf-lite` on purpose: Espresso's old copy clashes with Firestore and crashes the test APK.
- Real accelerometer shakes can't be produced from Espresso; `ShakeResetTest` calls `MainActivity.simulateShake()`.
- Never create accounts or type passwords on the real Firebase project (`may-thu-zin-amd`); the user logs in themselves. Test data created there must be deleted afterwards. The Firestore rules in the console may differ from `firestore.rules`, which is deployed by the user (`firebase deploy --only firestore:rules`), not by the build.

## Docs
`docs/` holds ARCHITECTURE, FIREBASE (schema + console steps), BUILD_AND_BLUESTACKS, TESTING, TEST_CASES, TEST_EXECUTION_REPORT (only tests that really ran; never claim an unexecuted test passed) and KNOWN_ISSUES_AND_TROUBLESHOOTING. The root `README.md` is mostly the original concept and is outdated (status "Design & Planning", unticked roadmap, "local pet photos"); trust `docs/` and the code instead. On branch `dev` the design standard is **Material 3 Expressive** (Material Components 1.14.0, `Theme.Material3Expressive`, soft modern look with the "Lavender & Peach" palette: white hairline cards, purple only for the main action, status = `StatusStyle` icon + word, use the `PetCare.*` styles in `themes.xml`; docs in `PetCare-Design/Redesign/`). `main` still has the older Material 3 teal/cream/orange look.
