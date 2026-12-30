# Places: UX specification

Wireframes: `PetCare-Expressive-Wireframes.drawio`, pages PL1 to PL10 (phone 360x740 and tablet where it differs). Flows: `PetCare-Expressive-Flowcharts.drawio`, pages F8 to F14. The wireframes were drawn from the implemented screens.

## Entry points
- Dashboard: a **Places** quick-action chip (phone and tablet layouts).
- Settings: **Saved places** button in a Places section.
- Add/Edit task: **Location (optional)** dropdown.

## Screens

| Screen | Wireframe | Summary |
|---|---|---|
| Places home, map | PL1 | Search, category chips, map with category pins, preview card for the selected place, locate FAB, Add place FAB, OSM credit |
| Places home, list | PL2 | Same data; sort (Name, Newest, Favourites first); heart toggles favourite |
| Add place | PL3 | Name, category, address search, location card (preview, use my location, pick on map), address, phone, notes, pets, favourite |
| Select location | PL4 | Full-screen map, fixed centre pin, address card, "Use this location" |
| Place details | PL5 | Map preview, chip, name, address, coordinates, phone, date, notes, pets; Directions, Call, Open in map; Edit, Delete |
| Edit place | PL6 | Same form, pre-filled; "Discard changes?" dialog |
| Appointment location | PL7 | Dropdown with "No location" and saved places |
| Permission explanation | PL8 | PetCare dialog first, then the system prompt |
| Denied / manual | PL9 | Dialogs and snackbars that lead to the map, settings or typing |
| States | PL10 | Empty, loading, map error |

## Behaviour rules
1. The system location prompt appears only after the user taps "Use my location" or the locate button, and only after PetCare's own explanation. It is never shown at app start.
2. After a refusal PetCare never opens the system prompt again by itself; the dialog offers **Choose on map** and **Open settings**.
3. Approximate location is accepted; a Snackbar says so.
4. Every location feature has a manual alternative (map picker, address search, typing).
5. Search needs 3 characters, starts only when the user taps the arrow or the search key, and never sends more than one request per 1.1 s.
6. The map never blocks the list: when tiles or the style fail, saved places, add, edit, delete and directions still work.
7. Destructive actions (delete place, discard changes) ask first. Deleting a place keeps its appointments and only removes their location.
8. A place needs only a name, a category and a coordinate pair.

## Copy (English, in `strings.xml`)
Key strings: "Use your location?", "Location is off for PetCare", "Location services are off", "Choose on map", "Open settings", "No places yet", "The map couldn't load", "No matching places", "Discard changes?", "Delete this place?", "No location", "Address not available. You can type it on the form.".

## Responsive layout
- Phone: Map | List segmented toggle, map is the default; the preview card sits above the FABs.
- Tablet (`sw600dp`, `places_two_pane`): list pane 380 dp on the left, map on the right, no toggle; selecting a row selects its pin. Details and forms use the `form_side_padding` centred column.
- Rotation keeps the form draft, the selected place, the search text, the filter and the map camera.

## Accessibility
- Every icon-only control has a content description (locate, favourite, back, sort, directions).
- Touch targets are at least 48 dp; pins on the map are not the only way to reach a place (the list holds the same data).
- Category is never conveyed by colour alone: every pin and chip carries an icon and a text label.
- Text and controls use the theme's contrast-checked colour roles, including in dark mode (covered by an Espresso test).
- Errors are shown inline under the field and in the helper text, not only in a toast.
- Map content is supplementary: the preview card and details screen expose name, category, address and coordinates as text for TalkBack.

## Not designed
Offline maps, turn-by-turn navigation, sharing a place, photos of a place.
