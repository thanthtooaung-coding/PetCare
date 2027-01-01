# AGENTS.md

**Before doing anything in this repository, read [`CLAUDE.md`](CLAUDE.md) completely and follow it.** It holds the build and test commands, the architecture and the project rules, and it applies to every coding agent, not only Claude. Keep project guidance there; don't copy it into this file.

The rules that do the most damage when missed (details in `CLAUDE.md`):

- The app is Java + XML only. No Kotlin, no Compose, no architecture change without asking the user.
- `PetCare-Design/` is a university assignment. Never write or edit its `.drawio` files or write-ups. Only `PetCare-Design/Redesign/` may be generated.
- Never commit or print `cloudinary.properties`, `keystore.properties`, `maps.properties` or `app/google-services.json`.
- Never create accounts or type passwords on the real Firebase project (`may-thu-zin-amd`). Tests run against the local emulators.
- Never report a test as passed unless it really ran.
