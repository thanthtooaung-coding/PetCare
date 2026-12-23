# Known issues

- Firestore rules and the Firebase console setup must be done by the owner (see FIREBASE.md).
- Reminders are inexact (`setAndAllowWhileIdle`) and may fire a few minutes late; Android 13+ asks for the notification permission.
- Only a debug APK exists; no release signing.
- **The app can freeze when a map screen closes** (seen once, 2026-12-23, BlueStacks with the Vulkan renderer, during `PlacesTest.addPlace`). The main thread waits forever in MapLibre's `NativeMapView.nativeDestroy` (`PlaceMapController.onDestroy`, mini map of Add place) while another map is still drawing. Not seen on a real phone, because none was tested. Not fixed; to try: MapLibre's OpenGL build instead of Vulkan.
- Offline: Firestore's cache lets screens work offline, but writes only sync once online.

# Troubleshooting

| Symptom | Fix |
|---|---|
| `adb devices` shows the device offline | Two adb servers fighting. Kill `HD-Adb.exe`, run only the SDK `adb kill-server` / `connect 127.0.0.1:5555`. |
| Gradle reports 2 devices | `set ANDROID_SERIAL=emulator-5554` |
| Firebase emulator fails to start ("Java 11+") | Put JDK 21 first on PATH |
| Tests cannot reach the emulator | `adb reverse tcp:9099 tcp:9099` and `tcp:8080` again; pass `emulatorHost=127.0.0.1` |
| "UiAutomation not connected" | See TESTING.md tip about the hidden assertion error |
| PERMISSION_DENIED in the app | Rules not deployed, or user not signed in |
