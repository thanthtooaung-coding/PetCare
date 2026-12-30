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
                                 photoUrl (https://res.cloudinary.com/..., see Cloudinary below), createdAt, updatedAt,
                                 allergies[] {name, type, severity, recordedOn, notes}, vaccinations[] {name, givenOn, nextDue, clinic, notes},
                                 favouriteToys[] {name, category, notes, photoUrl, photoId}   (optional, at most 50 each)
  careTasks/{taskId}             ownerUid, petId, petName, title, description, category, priority, dueAt,
                                 completed, completedAt, routineId, placeId (optional), reminderEnabled, createdAt, updatedAt
  careRoutines/{routineId}       ownerUid, petId, petName, title, description, category, priority,
                                 frequency (DAILY|WEEKLY), daysOfWeek, hour, minute, active, reminderEnabled, skippedDates,
                                 supplies (optional), imageUrl (optional, https://res.cloudinary.com/...)
  places/{placeId}               ownerUid, name, category (VETERINARY|GROOMING|DOG_PARK|PET_SHOP|SHELTER|OTHER),
                                 latitude, longitude, address, phone, notes, associatedPetIds, isFavorite, createdAt, updatedAt
  expenses/{expenseId}           ownerUid, title, amountMinor (whole number, smallest unit), currency (ISO code), category
                                 (FOOD|GROOMING|VETERINARY|MEDICATION|TOYS|SUPPLIES|OTHER), date, petIds[], petNames[], notes, careTaskId,
                                 product, purpose, provider, dosage, startDate, endDate, nextDate (all optional), createdAt, updatedAt
  taskCompletions/{id}           ownerUid, taskId, routineId, petId, petName, title, dueAt, completedAt
  reminders/{taskId}             ownerUid, taskId, petName, title, dueAt, triggerAt, leadMinutes
```

Every collection except `reminders` can also carry the Recycle Bin fields `deletedAt`, `expireAt` and `deletedWith` (the id of the pet it was deleted with).

## Recycle Bin and the 30 days
The app itself deletes expired records when it starts with a signed-in user and a connection. It uses the clock of the device.

Optional, by the project owner: a **Firestore TTL policy** also removes them when the app is never opened again. It is one policy per collection group on the field `expireAt`:
```powershell
gcloud firestore fields ttls update expireAt --collection-group=pets --enable-ttl --project=may-thu-zin-amd
```
Repeat it for `careTasks`, `careRoutines`, `taskCompletions`, `expenses` and `places`. Before you do: TTL needs billing enabled on the project, its deletes are charged as normal deletes, Google removes the records typically within 24 hours after they expire (not at the exact moment), and it does not delete images on Cloudinary. The policy has **not** been enabled or tested.

## Rules (`firestore.rules`)
- **Owner action (30 December 2026):** the rules for `expenses`, the bin dates and the health lists are new and are **not live until deployed**. Until then the live project refuses every read and write of expenses. The command is the same as in the last point of this list.
- Bin dates: both missing, or `expireAt` exactly 30 days after `deletedAt`. Expense: positive whole `amountMinor`, three-letter currency, known category, 1 to 50 pets, own `ownerUid`.
- Only the signed-in owner can read/write anything under `users/{uid}`; there is no catch-all.
- Profile may not contain a `password` field; pet name required; `photoUrl` must be an `https://res.cloudinary.com/` URL without `..` (max 500 chars).
- Task needs a non-empty `title` and boolean `completed`; routine frequency must be DAILY or WEEKLY; routine `supplies` (300), `description` (the notes, 1000) and `imageUrl` (same check as `photoUrl`) are optional.

- Place needs `name` (1-80), a valid category, numeric `latitude` in -90..90 and `longitude` in -180..180; optional `address` (300), `phone` (30), `notes` (1000), `associatedPetIds` (list, 20), boolean `isFavorite`. A task may carry an optional `placeId` of up to 100 characters.
- **Owner action (routine fields):** the checks on `supplies`, `description` and `imageUrl` are new. The app works without them, but deploy the rules with the same command as below so the server checks these fields too.
- **Owner action:** the places rules are in `firestore.rules` but are not live until deployed: `cd rules-test && npx firebase deploy --only firestore:rules --project may-thu-zin-amd --config ../firebase.json` (JDK 21 first on PATH).

Verified by `rules-test` (43 tests, see TESTING.md).

## Cloudinary (pet photos and routine images)
- Cloud name `mbyzaojr`. Put `cloudName`, `apiKey`, `apiSecret` in the git-ignored `cloudinary.properties` (template: `cloudinary.properties.example`); Gradle turns them into `BuildConfig` fields. Without the file the app builds, but photo upload and delete report an error.
- Images are stored as `petcare/<uid>/<petId>` (one image per pet; saving a new photo replaces it) and `petcare/<uid>/routine_<routineId>` (one optional image per routine) and `petcare/<uid>/toy_<photoId>` (one optional photo per favourite toy).
- Images stay while a record is in the Recycle Bin. They are deleted when it is deleted forever: a routine's image, a pet's image with its toy and routine images; deleting the account deletes the whole `petcare/<uid>/` prefix first; Settings > "Delete all my photos" deletes the prefix and clears `photoUrl` on every pet and toy and `imageUrl` on every routine.
- The API secret is inside the APK. Anyone who unpacks it can use your Cloudinary account. Rotate the secret in the Cloudinary console if an APK is shared widely.
