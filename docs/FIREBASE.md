# Firebase configuration

Project id: `may-thu-zin-amd` (Firebase console name "May Thu Zin AMD"; the app switched to it from the earlier project `petcare-409aa` on 2026-12-20). `app/google-services.json` is git-ignored: download it from the console (Project settings -> Your apps -> `com.elysha.petcare`) and place it in `app/`.

## One-time console steps (must be done by the project owner)
1. Authentication -> Sign-in method -> enable **Email/Password**.
2. Firestore Database -> **Create database** (production mode).
3. Deploy the rules and indexes (needs your own `firebase login`; they are NOT deployed by the build):
   ```powershell
   npm install -g firebase-tools
   firebase login
   firebase deploy --only firestore:rules,firestore:indexes --project may-thu-zin-amd
   ```
Status (2026-12-20): Email/Password sign-in and the Firestore database were enabled by the project owner; `firestore.rules` was deployed to `may-thu-zin-amd` with the Firebase CLI and released without errors. No indexes are deployed because the app uses none. No account was created or logged in on this project by the developer tooling.

## Firestore structure
```
users/{uid}                      name, email, createdAt, updatedAt   (never a password)
  pets/{petId}                   ownerUid, name, species, breed, gender, birthday, weight, description,
                                 photoUrl (https://res.cloudinary.com/..., see Cloudinary below), createdAt, updatedAt
  careTasks/{taskId}             ownerUid, petId, petName, title, description, category, priority, dueAt,
                                 completed, completedAt, routineId, reminderEnabled, createdAt, updatedAt
  careRoutines/{routineId}       ownerUid, petId, petName, title, description, category, priority,
                                 frequency (DAILY|WEEKLY), daysOfWeek, hour, minute, active, reminderEnabled, skippedDates
  taskCompletions/{id}           ownerUid, taskId, routineId, petId, petName, title, dueAt, completedAt
  reminders/{taskId}             ownerUid, taskId, petName, title, dueAt, triggerAt, leadMinutes
```

## Rules (`firestore.rules`)
- Only the signed-in owner can read/write anything under `users/{uid}`; there is no catch-all.
- Profile may not contain a `password` field; pet name required; `photoUrl` must be an `https://res.cloudinary.com/` URL without `..` (max 500 chars).
- Task needs a non-empty `title` and boolean `completed`; routine frequency must be DAILY or WEEKLY.

Verified by `rules-test` (11 tests, see TESTING.md).

## Cloudinary (pet photos)
- Cloud name `mbyzaojr`. Put `cloudName`, `apiKey`, `apiSecret` in the git-ignored `cloudinary.properties` (template: `cloudinary.properties.example`); Gradle turns them into `BuildConfig` fields. Without the file the app builds, but photo upload and delete report an error.
- Images are stored as `petcare/<uid>/<petId>` (one image per pet; saving a new photo replaces it).
- Deleting a pet deletes its image; deleting the account deletes the whole `petcare/<uid>/` prefix first; Settings > "Delete all my photos" deletes the prefix and clears `photoUrl` on every pet.
- The API secret is inside the APK. Anyone who unpacks it can use your Cloudinary account. Rotate the secret in the Cloudinary console if an APK is shared widely.
