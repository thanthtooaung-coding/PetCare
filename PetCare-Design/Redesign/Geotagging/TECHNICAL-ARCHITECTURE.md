# Places: technical architecture

Java + XML, ViewBinding, no Kotlin/Compose, no Google Maps SDK, no Firebase Storage. The existing layering is unchanged.

```
ui/places (PlacesActivity, PlaceDetailActivity, PlaceEditActivity, PlacePickerActivity, PlaceAdapter, LocationAccess)
   -> viewmodel (PlaceViewModel, PlaceFormViewModel, PlacePickerViewModel; created by ViewModelFactory)
   -> data/repository/PlaceRepository -> Firestore users/{uid}/places
map/    MapSetup, MapStyleProvider, PlaceMapController, MarkerIcons, MapAttribution
geo/    GeocodingService, NominatimGeocoder, NominatimParser, RateLimiter, LocationProvider, LocationPermissionState, LocationResult
places/ PlaceValidator, PlaceFilter, PlaceFormState, PlaceLinks, DirectionsLauncher, Debouncer   (pure Java, unit tested)
```
`AppContainer` exposes `placeRepository`, `geocoder` and `newLocationProvider()` and resets the repository in `clearSession()`.

## Dependencies added
`org.maplibre.gl:android-sdk-opengl:13.8.0` (the OpenGL build; the default Vulkan build could block the main thread when a map closed), `com.squareup.okhttp3:okhttp:4.12.0` (tile requests with an identifying User-Agent), `com.google.android.gms:play-services-location:21.3.0`, `androidx.constraintlayout:constraintlayout:2.2.1`; test-only `org.json:json:20250517`. No API key is needed by any of them.

## Data model
`users/{uid}/places/{placeId}`

| Field | Type | Rule |
|---|---|---|
| name | string | required, 1 to 80 |
| category | string | `VETERINARY, GROOMING, DOG_PARK, PET_SHOP, SHELTER, OTHER` (enum names) |
| latitude / longitude | number | required, -90..90 / -180..180 |
| address | string | optional, up to 300 |
| phone | string | optional, up to 30 |
| notes | string | optional, up to 1000 |
| associatedPetIds | list | up to 20 |
| isFavorite | bool | |
| createdAt / updatedAt | timestamp | server timestamps; createdAt kept on edit |

`careTasks/{id}.placeId`: optional string up to 100 characters. Missing means no location, so existing documents need no migration. Deleting a place clears `placeId` on referencing tasks in the same `ChunkedBatch`.

Rules: owner-only like every other collection, no catch-all, field validation as above (`firestore.rules`, helper `optStr`). 8 new rules tests cover valid/invalid places, other users and `placeId`. **The rules in `firestore.rules` must be deployed by the project owner** (`firebase deploy --only firestore:rules --project may-thu-zin-amd`); until then the live project rejects or ignores the new collection depending on its console rules.

Queries are single-field with client-side filtering and sorting (`PlaceFilter`), so `firestore.indexes.json` stays empty.

## Map
`MapSetup.init(context)` must run before any `MapView` is inflated (called before `setContentView` in the four map activities); inside it `MapLibre.getInstance` precedes `HttpRequestUtil.setOkHttpClient`. `MapStyleProvider` builds a raster style from `MAP_TILE_URL` or loads `MAP_STYLE_URL`. `PlaceMapController` owns the MapView lifecycle, a GeoJSON source with a SymbolLayer for pins (icons from `MarkerIcons`, selected pin larger) and the user location dot. Attribution text is always visible and opens the OSM copyright page.

## Location
`LocationAccess` runs the explanation dialog, then one `RequestMultiplePermissions` call, and handles denied, services-off and timeout outcomes. `LocationPermissionState` is a pure function of (fine, coarse, asked before, rationale). `LocationProvider.requestOnce()` uses `FusedLocationProviderClient` with a 12 s timeout, falls back to the last known location, removes its callback in every path and stores nothing. Permissions in the manifest: `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION`; `uses-feature location/gps required=false`. No background location, no foreground service.

## Geocoding
`GeocodingService` is an interface; `NominatimGeocoder` implements it with `HttpURLConnection`, a `RateLimiter` (at least 1.1 s between requests), a small in-memory cache, an identifying User-Agent (`GEOCODER_CONTACT` from `maps.properties`) and a result limit of 5. The UI never searches while the user types: a search starts from the arrow in the field or the search key (minimum 3 characters). Repeated addresses are listed once. Failures map to `GeocodingException` and a friendly message. No Overpass, no bulk geocoding.

## Directions
`DirectionsLauncher` builds `geo:lat,lng?q=lat,lng(name)`; if no app resolves it, an `https://www.openstreetmap.org/directions` URL; if nothing resolves, a Snackbar. `<queries>` in the manifest declares `geo`, `https` and `tel` so resolution works on Android 11+. No routing inside the app.

## Threading
Firestore Task callbacks may run off the main thread in unit tests, so ViewModels use `postValue`. Network calls run on a background executor.

## Configuration (BuildConfig)
`MAP_STYLE_URL, MAP_TILE_URL, MAP_ATTRIBUTION, GEOCODER_URL, GEOCODER_CONTACT`, read from optional git-ignored `maps.properties` (`maps.properties.example` is committed). See MAP-PROVIDER-CONFIGURATION.md.
