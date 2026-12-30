# Reviewer feedback round (2026-12-30)

New: Recycle Bin with Undo, daily and weekly schedule, routine history as a timeline, expenses, allergies / vaccinations / favourite toys, refined visual design. The test cases with steps and results are in [TEST_CASES.md](TEST_CASES.md).

| Suite | Command | Result |
|---|---|---|
| Unit tests | `gradlew.bat testDebugUnitTest` | **172 run, 0 failed** |
| Firestore rules | `npm test` in `rules-test` (own emulator, JDK 21) | **43/43** |
| UI and integration tests, phone layout (720x1440) | one instrumentation run per class, see below | **105 tests, 0 failed**; 3 of them are tablet-only and were skipped |
| UI and integration tests, tablet layout (1600x900) | the same | **105 tests, 0 failed**; 1 is phone-only and was skipped |
| Screenshot tours, phone and tablet, light and dark | `EvidenceTourTest` with `-e tourPrefix ...` | 4 runs completed; pictures inspected |
| Release build | `gradlew.bat clean assembleRelease` | see "Release build" |

The device was BlueStacks (Android 9) with the local Firebase emulators and device animations off (`SwipeWithAnimationsTest` turns them on itself). The app under test had the application id `com.elysha.petcare.uitest`, so the installed app and its login were not touched. Command per class:
```bash
adb shell am instrument -w -e emulatorHost 127.0.0.1 -e class com.elysha.petcare.ui.<Class> com.elysha.petcare.uitest.test/com.elysha.petcare.PetCareTestRunner
```

| Class | Phone | Tablet |
|---|---|---|
| `RecordsFlowTest` * | 16 | 16 |
| `RecordsIntegrationTest` | 9 | 9 |
| `AuthFlowTest` * | 5 | 5 |
| `DarkThemeTest` | 1 | 1 |
| `FormFixesTest` * | 3 | 3 |
| `MotionAndFormTest` * | 6 | 6 |
| `NavigationAndSplashTest` | 6 | 6 |
| `NotificationTest` | 5 | 5 |
| `OnboardingTest` | 15 | 15 |
| `PetAndTaskEditTest` * | 4 | 4 |
| `PetAndTaskFlowTest` * | 5 | 5 |
| `PlacesTest` * | 16 | 16 |
| `RoutineTasksTest` | 3 | 3 |
| `ShakeResetTest` | 2 | 2 |
| `SmsDelegationTest` * | 4 | 4 |
| `SwipeWithAnimationsTest` | 3 | 3 |
| `ThemeSwitchTest` | 2 | 2 |

The classes marked * ran on the final build. They are the ones that use forms or maps, and they were repeated after the last two code changes (forms go to their first error; map library as OpenGL build). The other classes ran on builds that differ only in these two changes. `PlacesTest` ran four times completely with the OpenGL build, twice per layout.

## Defects found and fixed in this round

- **Tablet, day without tasks:** on the low landscape screen the message had no height and could not be read. The empty state now scrolls and uses a smaller picture there.
- **Error behind the keyboard:** on a low landscape screen, the field with the error could stay behind the open keyboard after Save. Scrolling forms now get shorter instead of getting padding.
- **Save seemed to do nothing** in long forms (pet, task, routine, place): the errors were at the top, out of view, while the Save button is at the bottom. Every form now goes to its first error.
- **White clock on a white screen** in the light theme, on all screens and on the welcome page.
- **Selected pet on a tablet** was grey and looked disabled.
- **Address search** ran after a pause in typing, which the Nominatim policy does not allow, and could list the same address twice. It now runs on request and lists each address once.
- **App freeze when a map closes** (known since 23 December): it appeared again in `PlacesTest` on the phone layout, right after a place was saved. A debugger showed the main thread waiting in MapLibre while two Vulkan render threads were drawing. The app now uses the OpenGL build of the same MapLibre version. A new test saves 12 places in a row. The freeze is rare and could not be forced on the old build, so this is a strong indication and not a proof.
- **Delete message:** it said that the history is kept while the code removed it. The completion history is now really kept.

## Failed and interrupted runs before the final one

- Earlier tablet runs had up to 4 failures in `RecordsFlowTest`, 1 in `NavigationAndSplashTest`, 2 in `PetAndTaskEditTest` and 1 in `PetAndTaskFlowTest`. Some came from the two form defects above. The others were tests that expected a view to be on screen without scrolling: the Delete button of a pet is now below the new sections. These tests now scroll to the view first. What they check did not change.
- The first phone run of `PlacesTest` stopped at the map freeze. In the same run one new test looked for a button outside the visible part of the phone screen; it now scrolls to it.
- `SwipeWithAnimationsTest` failed once on the phone layout: it counted the green of the new "Completed" label as a leftover of the swipe band. It now leaves out the area of that label.
- `RecordsFlowTest` failed once more on the tablet layout: after changing an expense the list was still scrolled down, so the monthly total was out of view. The test now scrolls up first.
- One phone run failed because the display of BlueStacks hung and kept showing its own home screen above the app. BlueStacks was restarted and the run repeated.
- One run stopped for 15 minutes because the computer went to sleep, which made one test in `PlacesTest` time out. It was repeated.

## Release build

`gradlew.bat clean testDebugUnitTest assembleRelease` succeeded. The APK is 54,565,395 bytes, package `com.elysha.petcare`, version 1.0.0 (code 1), minSdk 26, targetSdk 36, signed with the project's release key (certificate SHA-256 `553184b1...f2a221`). It does not request `SEND_SMS`. It was installed over the previous version on BlueStacks with `adb install -r`: the login and the data stayed, the Home screen opened with pets, photos and tasks, and Logcat showed no crash.

APK SHA-256: `6b556e339e422e14833832184072c39c3e29c367fe925770ace51ee9ac5b39d5`

## Not verified

- Nothing in this round was tested by hand. In the release build only the start and the Home screen were checked; the new screens were not opened there, so that no live data is changed.
- Saving on the live project with the new rules. They were deployed on 30 December 2026 after these tests; afterwards only opening the Expenses screen was checked in the release build.
- `CloudinaryIntegrationTest` was not run (it uses the real account). Uploading a toy photo is covered by unit tests for its id and by an integration test for its stored fields, not by a real upload.
- Use without internet, a real GPS receiver, real shaking, TalkBack, very large fonts, other Android versions and a Firestore TTL policy.
- That the map freeze can never happen again. See above.

---

# Bug-fix round (2026-12-23)

Fixed: row lost after swipe right, wrong name error on Add pet, errors that stayed after a field was filled in, "Walk" on two lines on tablets, no supplies / notes / image on a routine. Found and fixed in the same round: the tasks of a routine came back after its pet or the routine itself was deleted.

| Suite | Result |
|---|---|
| Unit tests | **129 run, 0 failed** |
| Firestore rules, on the running local emulator | **31/31** (new: supplies, notes and image of a routine) |
| Espresso, phone layout (720x1440), without `ScreenshotTourTest`, `PlacesScreenshotTour`, `CloudinaryIntegrationTest` | **`OK`, 78 tests** in two parts (33 + 45), of which 3 are tablet-only and were skipped |
| Espresso, tablet layout (1600x900), same classes | **`OK`, 78 tests** (33 + 45), of which 1 is phone-only and was skipped |
| New `SwipeWithAnimationsTest` (3), `FormFixesTest` (3), `RoutineTasksTest` (3) | The swipe tests and the two delete tests failed on the unfixed code and pass now |
| Release build | `assembleRelease` signed with the PetCare key (`553184b1...`), installed over the old version on BlueStacks, login kept |
| By hand, release build, real Firebase and Cloudinary | Both swipes with animations on; the pet, task and routine form errors; the tablet pane; a routine with supplies, notes and an image: saved, reopened, image removed and added again; the supplies and notes in its task. Test data was deleted afterwards |

The Espresso tests ran in a copy of the project with the application id `com.elysha.petcare.uitest`, so the installed app was not touched. The hand tests were done on builds made shortly before the last one; after them only the task generator and the routine delete changed, which `RoutineTasksTest` covers.

Failed runs before the final one: with window and transition animations left on, 1 to 4 tests failed per run, in different places, because taps were lost while a screen was opening. With all three scales at 0 there were no failures.

## Not verified

- **The app froze once** while a map was closing (`PlacesTest`, main thread in MapLibre `nativeDestroy`). Not solved, see KNOWN_ISSUES. The next two complete runs did not show it.
- Deleting a pet with a routine was not repeated by hand after the fix. That the images are really gone from Cloudinary was not checked there; the app reported no error.
- The new checks in `firestore.rules` were deployed to the live project after this round and read back (identical to the file). They were tested on the local emulator only.

---

# Onboarding round (2026-12-20)

Three-page onboarding (OB1-OB3) with the supplied illustrations, first-launch flag in SharedPreferences, routing in `SplashActivity`.

| Suite | Result |
|---|---|
| Unit tests (`testDebugUnitTest`, after `clean`) | **73 run, 0 failed** |
| Firestore rules (`npm test`, own emulator) | **22/22** |
| New `OnboardingTest` on BlueStacks, tablet layout (1600x900, landscape) and phone layout (720x1440) | **15/15 on each layout**: first launch shows OB1; Next x3 then Login; Skip; login link; swipe and no movement past page 3; page indicator (selected dot and "Page n of 3"); Back (previous page, then leaves, flag stays false); returning user straight to Login; relaunch after completion; completion survives logout; signed-in user from before onboarding skips it and is marked done; packaged images decode at 1000/500/740 px and the circle art has transparent corners; each page shows its own undistorted illustration (fitCenter, square); layout fits the screen and the tablet column is capped; dark theme (night mode forced, controls visible) |
| Full Espresso suite (all classes except `ScreenshotTourTest`), tablet | **`OK (59 tests)`** |
| Full Espresso suite, phone layout | **`OK (59 tests)`** |
| Release APK | `assembleRelease` after `clean`: 11,447,911 bytes, version 1.0.0 (code 1), `apksigner verify` OK, signer SHA-256 `553184b1...a221` (the PetCare release key, unchanged) |
| Release APK on BlueStacks (tablet size), fresh install | OB1 -> Next -> OB2 -> Next -> OB3 shows "Let's Get Started" -> tap -> Login; force-stop and relaunch goes straight to Login; no FATAL EXCEPTION in logcat (the only errors were BlueStacks' own `BstGCallService`). Phone-size fresh install: OB1 shown (screenshot checked). Screenshots: `PetCare-Design/Redesign/screenshots/` |

Changes needed in existing tests: `NavigationAndSplashTest.splashRoutesSignedOutUsersToLogin` now marks onboarding as completed first (otherwise a fresh install correctly shows onboarding).

Not verified: the dark-theme look of onboarding on screen (it is asserted by test, not screenshotted: BlueStacks cannot be switched to night mode from outside the app and `run-as` is blocked); page transition animation and indicator animation while playing (suite ran with animations off; only the final states are checked); Skip/Next with TalkBack.

---

# Cloudinary photo storage round (2026-12-20)

Pet photos moved from local storage to Cloudinary; the local `PhotoStorage` code and `PhotoPersistenceTest` were removed.

| Suite | Result |
|---|---|
| Unit tests | **73 run, 0 failed** (new `CloudinaryClientTest`: signature vs the vector in Cloudinary's docs, public id / prefix scoping, thumbnail URL, sample size) |
| Firestore rules | **22/22** (`photoUrl` must be an https `res.cloudinary.com` URL) |
| `CloudinaryIntegrationTest` on BlueStacks, against the **real Cloudinary account** (Auth/Firestore on emulators) | **4/4**: upload + fetch (HTTP 200) + delete by prefix; replace one image and delete it; a 3000x2000 image is scaled below 2000 px before upload; Settings "delete all photos" removes every image of the test user, keeps the pet, and clears its `photoUrl`. A follow-up Admin API listing of `petcare/` showed **0 images left** in the account. |
| Full Espresso suite, tablet layout | **`OK (43 tests)`** |
| Release build | `assembleRelease` signed, `apksigner verify` OK |

Not tested: picking a photo through the system picker in the UI (the picker is not automatable here; upload/delete are tested through the same `CloudinaryClient`/`PhotoCodec` code the screen uses); what the user sees offline (photos fall back to the paw placeholder; saving a changed photo shows an error); phone layout; a real Firebase project (the live project's rules were not redeployed in this round).

---

# Theme switch round (2026-12-20)

Settings > Appearance (System / Light / Dark) was added. Results from this round only:

| Suite | Result |
|---|---|
| Unit tests | 68 run, 0 failed |
| Espresso, BlueStacks tablet layout, full suite incl. new `ThemeSwitchTest` | **`OK (45 tests)`** |
| `ThemeSwitchTest` | System is the default selection; choosing Dark then Light switches the resumed activity's night flag and saves the choice; the recreated Settings screen still shows the choice; System saves. |
| Screenshots (tablet) | Settings in light and in dark show the Appearance section (top of it only; the toggle row itself is below the fold in both captures). |
| Not done | Full phone-layout re-run after this change; visual check of the theme switch on phone; survival across a real process kill is implied by SharedPreferences + `PetCareApp.onCreate` but was not tested. |
| Release APK | Rebuilt, still verifies with the same certificate (SHA-256 `553184b1...a221`). |

Environment note: BlueStacks had stopped; it was restarted and is reachable as `127.0.0.1:5555` (not `emulator-5554`) in this round.

---

# Final acceptance round (2026-12-20, later)

| Suite | Result |
|---|---|
| Espresso on BlueStacks, **phone layout** (`wm size 720x1440`), animations off, vs Firebase emulators | Full suite: first pass 43 run, **1 failed** (`wrongCredentialsShowFriendlyError`: first touch after an activity switch rejected, "Error performing 'click (after 3 attempts)'"). Fixed with `TestSupport.clickWithRetry`; the two affected classes passed twice (10/10 each time), then the **complete suite passed: `OK (43 tests)`**. |
| Espresso, **tablet layout**, final build | Passed in the previous round (42 tests, 10 classes). `AuthFlowTest` was run once more on the tablet after the test helper change and showed the same first-touch flake once (`wrongCredentialsShowFriendlyError`); that single run was not repeated afterwards, so the tablet suite was **not fully re-run after the helper change**. |
| Firestore rules | 21/21 (unchanged from the previous round) |
| Wireframes | All 30 pages exported with Draw.io Desktop's CLI renderer; pages P02, P03, TB1 inspected by eye. |

Visual review (screenshots from `ScreenshotTourTest`, which draws the window itself because BlueStacks screencap shows the launcher):

| Item | Status |
|---|---|
| Phone layout, light (login, register, pets, pet edit/detail, routines, tasks, SMS, dashboard, settings) | **Verified** by screenshots |
| Tablet layout, light (rail, pets list-detail, dashboard two columns, settings) | **Verified** by screenshots |
| Dark theme, tablet (login, pets list-detail, pet detail, dashboard) | **Verified** by screenshots (`-e night true` forces `MODE_NIGHT_YES`) |
| Dark theme, phone | **Not verified visually**: three tour attempts failed to complete because the emulator stopped giving the app input focus after display-size changes. Covered only by `DarkThemeTest` (colour assertion). The system night setting does not reach the app on API 28, so it was not used. |
| Settings collapsing bar | Expanded state verified (the grey band bug was found and fixed). The **collapse on scroll was not exercised or screenshotted**. |
| Animations (stagger, tab fade-through, field shake, sheet) | **Not verified visually.** Only the on/off logic is tested (`MotionAndFormTest`: animation scale 0 vs 1). Nobody watched them play. |
| Photo bottom sheet | Opens and shows all three actions (test `PetAndTaskEditTest`); no screenshot of the open sheet. |

Release build: `assembleRelease` works. **Signing is configured but no release keystore exists**, so the APK is unsigned (see below). The signing check: `apksigner verify` reports "DOES NOT VERIFY / Missing META-INF/MANIFEST.MF" for `app-release-unsigned.apk` (11,154,492 bytes, `com.elysha.petcare`, versionCode 1, versionName 1.0.0, targetSdk 36, permissions INTERNET, ACCESS_NETWORK_STATE, POST_NOTIFICATIONS, RECEIVE_BOOT_COMPLETED; no SEND_SMS).

---

# Redesign completion round (2026-12-20)

| Suite | Result |
|---|---|
| Unit tests (`testDebugUnitTest`, clean build) | **68 run, 0 failed, 0 skipped** |
| Espresso on BlueStacks 1600x900 (tablet layout), animations off, vs Firebase emulators | **42 tests (10 classes), no failure reported** in the final pass. The runner's closing summary line was cut off by my shell timeout, so the count comes from the per-class progress dots. |
| Espresso on BlueStacks `wm size 720x1440` (phone layout), earlier build | 43 run, **3 failed**: a click flake in `wrongCredentialsShowFriendlyError`, `registerThenLogoutThenLoginAgain` (nav bar not found in time), and `editingAPetChangesItsNameEverywhere` (test assumed the list was visible; a phone returns to the detail screen). The last was a test bug and was fixed. The first two passed when `AuthFlowTest` was re-run (9 tests with `PetAndTaskEditTest`), but the full suite was **not** re-run on phone after the final layout tweak. |
| Firestore rules (`npm test`) | **21 run, 21 passed** (11 old + isolation for pets, careTasks, careRoutines, taskCompletions, reminders) |
| Release build | `assembleRelease` succeeds (unsigned, `minifyEnabled false`). Signed with the debug key only for a local smoke test: installs, `SplashActivity` starts, `LoginActivity` resumes, no `FATAL` in logcat. **No screenshots**: BlueStacks screencap returns the launcher for this app, and Espresso tests cannot run against a release build. |

New tests this round: `SmsMessageBuilderTest`, `ErrorMapperTest`, `ModelCopyTest` (unit); `PhotoPersistenceTest`, `NotificationTest`, `SmsDelegationTest`, `DarkThemeTest`, `MotionAndFormTest`, `NavigationAndSplashTest`, `PetAndTaskEditTest` (instrumented).

Bugs found by these tests and fixed: after editing a pet, task or routine the list row stayed stale (the edit screen mutated the object the adapter held; fixed with `ModelCopy`); the photo bottom sheet showed only its header on a landscape tablet (now always expanded). `ActivityScenario.close()` occasionally times out on BlueStacks after the assertions passed, so tests use `TestSupport.closeQuietly`.

Not verified: offline sync (not implemented, not claimed; `ErrorMapperTest` only covers error mapping); real accelerometer shake; the animations were verified only as on/off logic (animation scale 0 vs 1 in `MotionAndFormTest`), not by watching them; dark theme only as a colour assertion, not screenshots; the 30-page wireframe file was not regenerated for the pets list-detail pane or photo sheet.

---

# Test execution report (2026-12-19)

Only tests that actually ran are listed.

| Suite | Result |
|---|---|
| Unit tests (`testDebugUnitTest`) | **55 run, 0 failed, 0 skipped** |
| Espresso on BlueStacks (Android 9, API 28) vs Firebase Emulator | **13 run, 0 failed** (5 auth, 5 pet/task, 2 shake, 1 screenshot tour) |
| Firestore rules (`node --test`, emulator) | **11 run, 11 passed** |

Espresso coverage: register/login/logout/wrong password/validation; pet create + search + required fields; empty states; task create; checkbox completion; swipe-right complete; swipe-left confirm + delete; shake reset (confirm and cancel).

## Bugs found by the tests and fixed
- Swipe-completed rows stayed slid off-screen because the lists disable the item animator; `TaskSwipeCallback` now resets translation/alpha itself.
- Test-APK crash from Espresso's `protobuf-lite` clashing with Firestore (`protobuf-lite` excluded).
- Auth emulator unreachable over cleartext (debug-only network security config added; release stays HTTPS-only).
- Emulator ran in single-project mode and dropped writes for `petcare-409aa` (`singleProjectMode:false`).

## Manual run against the real Firebase project (2026-12-20)
Logged in by the owner on BlueStacks (tablet layout); driven over adb. Test data was prefixed `ZZ` and deleted afterwards.
Worked: dashboard stats; pet add/search/empty-search/edit/delete with confirm (and cancel); task add, checkbox complete/uncomplete, swipe-right complete, swipe-left delete dialog (cancel then confirm), dashboard swipe-complete; daily routine creating 7 days of tasks; edit to weekly (validation "Pick at least one day", tasks regenerated Mon/Wed); routine delete removed upcoming tasks; routine history screen; SMS screen pre-fills the message and shows "No SMS app was found" on BlueStacks without sending anything; settings toggles and profile screen; reminder alarms registered with AlarmManager (checked with `dumpsys alarm`) and still present after an APK reinstall.
Bug found and fixed: the pet delete dialog title showed a raw `Delete %1$s?`; it now shows the pet name.
Skipped: the 00:55 reminder notification delivery wait (requested to skip), shake on the real app (no way to shake BlueStacks from adb; covered by ShakeResetTest), photo picker, logout/password reset/delete account.

## Not verified
- Rules in the console are the owner's simpler owner-only version, not `firestore.rules` from this repo.
- Real accelerometer shake, delivered reminder notifications and a real SMS hand-off on a physical phone. Reminder scheduling math is unit-tested; the SMS screen was captured but no SMS app was driven.
- Physical phones/tablets; release build and signing; Android versions other than 9.

---

# Material 3 Expressive redesign on `dev` (2026-12-20)

Only what actually ran. Environment: Windows, JDK 21, BlueStacks (Android 9) as `emulator-5554`, Firebase Auth + Firestore emulators, Material Components 1.14.0.

| Suite | Result |
|---|---|
| Unit tests (`testDebugUnitTest`) | **57 run, 0 failed** (55 existing + 2 new `CategoryStyleTest`) |
| Espresso, phone layout (720x1440), `-e notClass ScreenshotTourTest` | **12 run, 0 failed** (auth, pet/task, shake) |
| Espresso, tablet layout (1600x900, rail), same set | **12 run, 0 failed** |
| Screenshot tour (phone, tablet, dark mode) | ran and produced screenshots for every tour screen; reviewed by eye |
| Firestore rules (`npm test`) | **11 run, 11 passed** |
| `assembleDebug` | succeeds |
| Splash -> login on BlueStacks (screencap + `logcat -b crash`) | splash and login rendered, no crash entries |

Test change: `ShakeResetTest.shakeAfterConfirmationMakesCompletedTasksPendingAgain` asserted "Overdue" for a task due 09:00 today, which only holds after 09:00; at 01:45 it failed. It now accepts Overdue or Pending (both mean "not Completed"). This is a pre-existing time-of-day dependency, not a redesign regression.

## Not verified in this round
- Real Firebase project: no login or data changes were made (CLAUDE.md forbids creating accounts there); the redesign was only exercised against the emulators.
- No new automated tests for: Firestore offline synchronisation, delivered notifications, the SMS intent hand-off, local photo persistence after process death. Existing coverage is unchanged (see the sections above).
- No UI test drives the new splash screen, notification-blocked banner, dark theme or the two-column tablet dashboard; they were checked by screenshot only. Espresso runs with animations off, so motion (springs, pop, window transitions) was not measured, only the splash handoff was seen with animations on.
- Physical devices and Android versions other than 9.

---

# Places (geotagging) on `dev` (2026-12-20)

Only what actually ran. Environment as above, plus real internet on the emulator for OSM tiles and Nominatim.

| Suite | Result |
|---|---|
| Unit tests (`testDebugUnitTest`) | **127 run, 0 failed** (73 existing + 54 new Places/geocoding/location/map-config tests) |
| Firestore rules (`npm test`) | **30 run, 30 passed** (22 + 8 places/`placeId`) |
| Espresso, whole suite incl. 14 new `PlacesTest`, phone layout (720x1440) | **OK (73 tests)** |
| Espresso, whole suite incl. 14 new `PlacesTest`, tablet layout (1600x900) | **OK (73 tests)** |
| `PlacesScreenshotTour` (phone, tablet, light, dark) | ran; screenshots reviewed by eye |
| Wireframes 34 -> 44 pages, flowcharts 8 -> 15 pages | rebuilt; original pages byte-identical; new pages exported with Draw.io Desktop and inspected |

Notes: location permissions were revoked from the host before each run (BlueStacks auto-grants them at install). `PlacesTest` was first verified test by test on the tablet layout; a combined run is in the whole-suite rows.

## Not verified
- A real GPS fix on a physical device; only the permission, denial and manual flows ran.
- The new Firestore rules on the live project (owner deploys them).
- Physical devices, Android versions other than 9, TalkBack, large font scale.
- Public OSM tile/Nominatim servers under real load.

## Release build (Places)
Clean `assembleRelease` after `clean testDebugUnitTest` (127 tests, 0 failed): `app/build/outputs/apk/release/app-release.apk`, 62,229,395 bytes (MapLibre native libraries for several ABIs; an ABI split or app bundle would shrink the per-device download). `apksigner verify` passes, signer SHA-256 `553184b1a88674c18a529bf2832345e463d57a2d384276313e4e59907ff2a221` (unchanged release keystore). Installed on BlueStacks and launched: onboarding rendered, no crash entries in `logcat -b crash`. The Places screens were **not** opened in the release build (that needs a login, which is not created on the real Firebase project), so they are unverified in a release build. (Correction, 2026-12-30: an earlier version of this line mentioned R8; the release build does not use it, `minifyEnabled` is false.)
