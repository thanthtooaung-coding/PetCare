# Map and geocoder configuration

By default the app needs no account and no key: it draws OpenStreetMap standard raster tiles and uses the public Nominatim service. Both public services are for **development and light use only**. Before a real public release, move to a provider that permits your traffic.

## Where it is configured
Optional file `maps.properties` in the repository root (git-ignored; copy `maps.properties.example`). Values become `BuildConfig` constants at build time.

| Key | BuildConfig | Default | Meaning |
|---|---|---|---|
| `styleUrl` | `MAP_STYLE_URL` | empty | A MapLibre style JSON URL. When set it replaces the raster style entirely |
| `tileUrl` | `MAP_TILE_URL` | `https://tile.openstreetmap.org/{z}/{x}/{y}.png` | XYZ raster tile URL used when `styleUrl` is empty |
| `attribution` | `MAP_ATTRIBUTION` | `© OpenStreetMap contributors` | Text shown on every map; must match your provider's requirement |
| `geocoderUrl` | `GEOCODER_URL` | `https://nominatim.openstreetmap.org` | Base URL of a Nominatim-compatible service |
| `geocoderContact` | `GEOCODER_CONTACT` | empty | Email or URL added to the User-Agent |

Code that decides where tiles come from: `map/MapStyleProvider` only. Code for geocoding: `geo/GeocodingService` (swap the implementation in `AppContainer` to use another provider).

## OpenStreetMap policies the app follows
- **Tile usage policy**: no bulk download, no offline tile packs, no pre-fetching, an identifying User-Agent on tile requests, normal caching by the map SDK, visible attribution. The public tile server gives no uptime guarantee and may block heavy apps.
- **Nominatim usage policy**: at most 1 request per second, identifying User-Agent, results cached, no autocomplete (the app searches only when the user asks, from 3 characters), no bulk geocoding.
- **Attribution**: "© OpenStreetMap contributors" is always on screen and links to openstreetmap.org/copyright.

## Choosing a production provider
1. Pick a tile provider with a free tier or paid plan that matches your traffic (any vector or raster provider with a MapLibre-compatible style).
2. Put its style URL in `styleUrl` and its required attribution in `attribution`.
3. If the style URL contains an API key, the key is compiled into the APK. Restrict it by Android package name and signing certificate at the provider, and never commit `maps.properties`.
4. Pick a geocoder (self-hosted Nominatim, or a hosted service) and set `geocoderUrl`; if its API differs from Nominatim, write another `GeocodingService`.
5. Re-run the Places tests and look at a screenshot with the new tiles; attribution text may be longer.

## Privacy
Tile requests reveal the viewed area and the device IP to the tile server, and a reverse lookup sends one chosen coordinate pair to the geocoder. The app sends no user id, no pet data and no location history. The user's own location is requested only on a tap and is not stored by the app; a saved place is a point the user chose.

## Not done
Offline maps; a key-protected proxy for production; automatic fallback to a second tile provider. Each is a deliberate omission until the production provider is known.
