# PetCare Places (geotagging)

Save, find and manage pet-friendly places (vets, groomers, dog parks, pet shops, shelters), show them on a map, link a place to an appointment and open directions in any navigation app.

This folder belongs to the unassessed Material 3 Expressive redesign (`PetCare-Design/Redesign/`). The wireframes and flowcharts for this feature were added to the two existing Expressive Draw.io files; no other `.drawio` file was touched.

| Document | Purpose |
|---|---|
| [UX-SPECIFICATION.md](UX-SPECIFICATION.md) | Screens, states, copy, accessibility, responsive behaviour |
| [TECHNICAL-ARCHITECTURE.md](TECHNICAL-ARCHITECTURE.md) | Layers, data model, Firestore rules, location, geocoding, map |
| [MAP-PROVIDER-CONFIGURATION.md](MAP-PROVIDER-CONFIGURATION.md) | How to change tiles/geocoder, OSM usage policy, production advice |
| [TEST-PLAN.md](TEST-PLAN.md) | What is covered by which test and what was really run |

## Draw.io additions

| File | Original pages | Added | Final pages |
|---|---|---|---|
| `PetCare-Expressive-Wireframes.drawio` | 34 | 10 (PL1 to PL10) | 44 |
| `PetCare-Expressive-Flowcharts.drawio` | 8 | 7 (F8 to F14) | 15 |

The original pages are byte-identical to before (checked by comparing every original page's XML). All new pages were exported with Draw.io Desktop and inspected. `screen-specifications.md` was regenerated and now lists the Places screens.

## Feature summary

- **Places home**: map with category pins, preview card, search, category chips, sort, favourites; Map | List toggle on phones, list and map side by side on tablets.
- **Add / edit**: address search, "use my location" (foreground, one fix, only after an explanation), "pick on map", manual address. Nothing requires permission.
- **Details**: coordinates, phone, notes, pets, directions (geo intent, web fallback), call (dialler), edit, delete.
- **Appointments**: optional "Location" on a care task (`CareTask.placeId`).
- **Privacy**: no background location, no location history, no location sent anywhere except the optional reverse lookup of a point the user chose.

## Out of scope

Offline tiles, in-app routing, geofencing/notifications by location, place photos, sharing places. Each would need a separate decision (see the provider and architecture docs).
