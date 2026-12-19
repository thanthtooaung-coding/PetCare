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
