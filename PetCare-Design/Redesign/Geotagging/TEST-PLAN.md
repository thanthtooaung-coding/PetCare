# Places: test plan and results

Only tests that really ran are marked as passed. Environment: Windows, JDK 21, BlueStacks (Android 9, `127.0.0.1:5555`), Firebase Auth + Firestore emulators, real internet for OSM tiles.

## Automated

| Layer | Scope | Result |
|---|---|---|
| JVM unit tests | `PlaceValidator`, `PlaceFilter`, `PlaceFormState`, `PlaceLinks`, `NominatimParser`, `RateLimiter`, `LocationPermissionState`, `MapStyleProvider`, `PlaceViewModel`, `PlaceFormViewModel` (54 new) | 127 run in total, 0 failed (before the final clean run; see TEST_EXECUTION_REPORT.md for the final run) |
| Firestore rules | places create/update validation, other users, bad category/coordinates/lengths, `placeId` on tasks (8 new) | 30 run, 30 passed |
| Espresso `PlacesTest` (14) | open from Dashboard; Map/List keeps data; empty state; validation; add manually without permission; search + category filter; open details, edit, delete; cancel edit leaves original; draft survives rotation; denied/declined location leaves a way forward; no second system prompt after refusal; directions intent or explanation; appointment linked to a place; dark theme | all 14 passed, run one by one on the tablet layout |
| Espresso, whole suite (59 existing + 14 Places = 73) | phone layout (720x1440) | OK (73 tests) |
| Espresso, whole suite | tablet layout (1600x900) | OK (73 tests) |
| `PlacesScreenshotTour` | non-asserting walker, real `screencap` of map, cards, dialogs, picker, details, edit, appointment dropdown on phone and tablet, light and dark | ran; every screen reviewed by eye |

## Manual / visual (BlueStacks)
Map tiles and pins render, preview card, favourites, picker with reverse-geocoded address, permission dialogs, attribution visible, layouts correct on phone and tablet.

## Not tested
- A real GPS fix on a physical phone ("use my location" returning coordinates). Only the permission flows (explanation, denied, no second prompt) were exercised; whether BlueStacks returns a location was not verified.
- Physical phones and tablets, Android versions other than 9.
- TalkBack, font scale 200 %, RTL.
- Behaviour when OSM tile servers throttle or block the app (public servers are for light use).
- The places rules on the live Firebase project (not deployed by the tooling; owner action).
- The directions test accepts either outcome (intent fired, or the "no app" explanation), so which one happened on BlueStacks is not asserted; no real navigation app was driven.

## How to run
See `docs/TESTING.md` (revoke location permissions from the host before launching Places tests; exclude the tour classes from normal runs).
