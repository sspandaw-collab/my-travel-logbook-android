# My Travel Logbook V1.2 preview

Based on V1.1. Same application ID, database schema and tracking service. Version code 3. Use your existing permanent signing key locally; never commit key or GPS backups. GitHub Actions produces debug APK; re-sign before adb install -r. Stop GPS and export a JSON backup first.

New: optional online OSM map with local route overlay and stop markers, separate offline sketch, saved places with radius, selected-day manual vehicle/odometer entries, travel-only list and export filter, separate backup and restore buttons, monthly navigation, icon. The online map loads OSM tiles (viewed areas may be disclosed to service); no bulk offline downloads. GPS gaps are not bridged. Saved places and odometer data included in new JSON backups; old backups accepted. Old raw data remains unchanged. Travel-only mode does not identify vehicle vs walking; verify manually before official use. Odometer entries are manual and displayed in logbook, not allocated to individual legs.

Not implemented: automatic vehicle recognition, smart battery saver, automatic passing towns, actual road matching. Android build and device validation required; existing tracking algorithm intentionally unchanged. OSM tile service has no availability guarantee.
