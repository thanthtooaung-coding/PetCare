# Build, run and BlueStacks setup (Windows)

## Prerequisites
- JDK 21 (`gradle.properties` sets `org.gradle.java.home=C:/Program Files/Java/jdk-21`; adjust for your machine)
- Android SDK command-line tools with `platforms;android-36`, `build-tools;36.0.0`, `platform-tools`; `local.properties` -> `sdk.dir=D\:\\Android\\Sdk` (git-ignored)
- Node 18+ for the Firestore rules tests and the Firebase emulators

## Build
```powershell
.\gradlew.bat assembleDebug
```
APK: `app\build\outputs\apk\debug\app-debug.apk` (debug-signed).

**Release:** `.\gradlew.bat assembleRelease` writes `app\build\outputs\apk\release\app-release-unsigned.apk` until a release keystore is configured. Copy `keystore.properties.example` to `keystore.properties` (git-ignored; also `*.jks`/`*.keystore` are ignored) and point it at a keystore stored outside the repo; the build then signs the release APK automatically. Back the keystore up: losing it means installed copies can no longer be updated.

## BlueStacks
1. Settings -> Advanced -> enable **Android Debug Bridge (ADB)**. (This was done by setting `bst.enable_adb_access="1"` in `C:\ProgramData\BlueStacks_nxt\bluestacks.conf`.)
2. Use ONE adb. BlueStacks' own `HD-Adb.exe` and the SDK `adb.exe` fight over port 5037 and the device goes offline. Use the SDK one:
   ```powershell
   D:\Android\Sdk\platform-tools\adb.exe kill-server
   D:\Android\Sdk\platform-tools\adb.exe connect 127.0.0.1:5555
   D:\Android\Sdk\platform-tools\adb.exe devices
   ```
3. Install: `adb -s emulator-5554 install -r app\build\outputs\apk\debug\app-debug.apk`

Tested instance: Pie64 (Android 9, API 28), 1600x900, which uses the tablet layout. Phone layout was checked by `adb shell wm size 720x1440` (sw480dp); `wm density` overrides are ignored by BlueStacks.

## Firebase emulators (for tests, never real data)
```powershell
cd rules-test
npm install
npm run emulators      # Auth 9099, Firestore 8080 (needs JDK 21 first on PATH)
adb -s emulator-5554 reverse tcp:9099 tcp:9099
adb -s emulator-5554 reverse tcp:8080 tcp:8080
```
`reverse` must be re-run whenever the device reconnects.

## google-services.json
`app/google-services.json` is git-ignored. Download it from Firebase console -> Project settings -> Your apps (package `com.elysha.petcare`) and place it in `app/` before building.
