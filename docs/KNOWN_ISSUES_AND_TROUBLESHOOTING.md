# Known issues

- Firestore rules and the Firebase console setup must be done by the owner (see FIREBASE.md).
- Reminders are inexact (`setAndAllowWhileIdle`) and may fire a few minutes late; Android 13+ asks for the notification permission.
- **App freeze when a map screen closes: cause found, renderer changed (2026-12-30).** It was seen twice on BlueStacks (2026-12-23 and 2026-12-30), both times while Add place was closing after Save. A debugger showed the main thread waiting in MapLibre's `NativeMapView.nativeDestroy`, while two **Vulkan** render threads (the map below and the small map of the form) were drawing. The app now uses the OpenGL build of the same version (`android-sdk-opengl:13.8.0`), which has no Vulkan code. The freeze is rare and could not be forced (about 60 map closings in a loop did not show it on the old build either), so its absence since the change is a good sign and not a proof. `PlacesTest.addingManyPlacesNeverFreezesTheApp` watches for it.
- **The new rules must be deployed by the owner** before expenses work with the live project (see FIREBASE.md).
- The 30 days of the Recycle Bin are counted with the clock of the device, and expired records are removed the next time the app starts online. Without a TTL policy, records of someone who never opens the app again stay in Firestore, hidden.
- If Android closes the pet form while the system photo picker for a toy is open, the toy dialog is gone afterwards and has to be opened again.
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
