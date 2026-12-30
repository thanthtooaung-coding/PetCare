# Testing

The test cases with their results are in [TEST_CASES.md](TEST_CASES.md), every executed run in [TEST_EXECUTION_REPORT.md](TEST_EXECUTION_REPORT.md).

| Layer | Where | Run |
|---|---|---|
| Unit (JUnit4, Mockito) | `app/src/test` | `.\gradlew.bat testDebugUnitTest` |
| UI (Espresso) against the Firebase Emulator | `app/src/androidTest` | `.\gradlew.bat connectedDebugAndroidTest -Pandroid.testInstrumentationRunnerArguments.emulatorHost=127.0.0.1` |
| Firestore rules (integration) | `rules-test` | `npm test` (starts the emulator itself) |

`PetCareTestRunner` points Auth/Firestore at the emulator, so tests never touch real customer data. All accounts are throw-away `ui<timestamp>@example.com` users that exist only in the emulator.

Tips
- Set `ANDROID_SERIAL=emulator-5554` so Gradle does not see BlueStacks twice.
- Turn animations off on the device (`adb shell settings put global window_animation_scale 0`, also `transition_animation_scale`, `animator_duration_scale`). Without this the Espresso swipe/checkbox tests were flaky. `SwipeWithAnimationsTest` turns animations on itself, because the swipe bug fixed on 2026-12-23 only appeared with them on.
- Open a tab with `TestSupport.openTab(R.id.nav_...)`, not a plain click: a tap sent while the main screen is still opening is lost, and the test then works on the wrong screen. All three animation scales must be 0 (see above): with window or transition animations on, taps are lost in a different test each run.
- On BlueStacks, Espresso's own failure screenshot crashes the process ("UiAutomation not connected") and hides the real assertion error. Reproduce the failing step with logging when you see that message.
- `ScreenshotTourTest` is a helper that captures every screen into `docs/screenshots/` (`adb pull /sdcard/Android/data/com.elysha.petcare/files/tour`). Gradle uninstalls the app after a run, so run it with `adb shell am instrument` to keep the files.
- `EvidenceTourTest` fills a throw-away account with example data and photographs every screen. It runs only with `-e tourPrefix after-phone` (add `-e night true` for dark) and writes to `/sdcard/Android/data/<package>/files/evidence`; the results are in `docs/screenshots/reviewer-feedback/`.
- `RecordsFlowTest` and `RecordsIntegrationTest` cover the Recycle Bin, schedule, expenses, health lists and routine history.
- When one test crashes the process, the rest of that run is lost. Run the classes one by one (`-e class ...`) to see all results.
- Shake: a real accelerometer shake cannot be produced from Espresso, so `ShakeResetTest` calls the same `MainActivity` path the sensor triggers; the sensor maths is unit-tested in `ShakeDetectorTest`.
- **Places tests** (`PlacesTest`, `PlacesScreenshotTour`): BlueStacks grants location permissions at install, so revoke both from the host before launching (`adb shell pm revoke com.elysha.petcare android.permission.ACCESS_FINE_LOCATION`, same for COARSE). Never revoke while instrumentation runs: it kills the process. `PlacesScreenshotTour` is a non-asserting screenshot walker (like `ScreenshotTourTest`); exclude it from normal runs with `-e notClass com.elysha.petcare.ui.ScreenshotTourTest,com.elysha.petcare.ui.PlacesScreenshotTour`. The map loads real OSM tiles, so the device needs internet for the visual checks, but no assertion depends on tiles. A real GPS fix is not tested; the denied, explained and services-off flows are. Test plan: `PetCare-Design/Redesign/Geotagging/TEST-PLAN.md`.
