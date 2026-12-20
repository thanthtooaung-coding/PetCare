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
