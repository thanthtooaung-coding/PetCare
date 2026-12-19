# Firebase configuration

Project id: `petcare-409aa` (`app/google-services.json`, an Android client config that is safe to ship; it holds no service-account secret).

## One-time console steps (must be done by the project owner)
1. Authentication -> Sign-in method -> enable **Email/Password**.
2. Firestore Database -> **Create database** (production mode).
3. Deploy the rules and indexes (needs your own `firebase login`; they are NOT deployed by the build):
   ```powershell
   npm install -g firebase-tools
   firebase login
   firebase deploy --only firestore:rules,firestore:indexes --project petcare-409aa
   ```
Status when this was written: these three steps were **not verified or performed** by the developer tooling.

## Firestore structure
```
users/{uid}                      name, email, createdAt, updatedAt   (never a password)
  pets/{petId}                   ownerUid, name, species, breed, gender, birthday, weight, description,
                                 photoPath (relative, internal storage), createdAt, updatedAt
  careTasks/{taskId}             ownerUid, petId, petName, title, description, category, priority, dueAt,
                                 completed, completedAt, routineId, reminderEnabled, createdAt, updatedAt
  careRoutines/{routineId}       ownerUid, petId, petName, title, description, category, priority,
                                 frequency (DAILY|WEEKLY), daysOfWeek, hour, minute, active, reminderEnabled, skippedDates
  taskCompletions/{id}           ownerUid, taskId, routineId, petId, petName, title, dueAt, completedAt
  reminders/{taskId}             ownerUid, taskId, petName, title, dueAt, triggerAt, leadMinutes
```

## Rules (`firestore.rules`)
- Only the signed-in owner can read/write anything under `users/{uid}`; there is no catch-all.
- Profile may not contain a `password` field; pet name required; `photoPath` may not contain `..`.
- Task needs a non-empty `title` and boolean `completed`; routine frequency must be DAILY or WEEKLY.

Verified by `rules-test` (11 tests, see TESTING.md).
