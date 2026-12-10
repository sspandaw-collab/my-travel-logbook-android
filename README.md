# My Travel Logbook V1.3 preview

Version code 4. Based on the V1.2 source. Same package, SQLite schema, GPS service and map implementation. Keep permanent signing key, back up current data first, re-sign the debug APK and update using adb install -r without uninstalling.

New: fixed header with today’s total GPS distance (IST, refreshed every 15 seconds while visible); separate date-based daily distance viewer; same-day time range with start/end picker, copy, PDF and native XLSX. The range includes recorded MOVE distance only; partial raw edges are apportioned by elapsed time, and GPS gaps never add distance. It shows all activities, not verified vehicle-only trips. Previous-day ending odometer is suggested when start is blank, subject to manual confirmation; vehicle number stays saved and new entries retain a date-specific vehicle number. Existing CSV/PDF and backups remain supported.

Validation: standalone Java tests for distance, midnight splitting, clipping and gap exclusion; sample generated XLSX read back successfully with openpyxl. Android build and device testing are pending. Automatic vehicle recognition, battery saver, cross-date range search and changes to existing full-day export layout are not included in this preview.

## V1.2 notes
# My Travel Logbook V1.2 preview

Based on V1.1. Same application ID, database schema and tracking service. Version code 3. Use your existing permanent signing key locally; never commit key or GPS backups. GitHub Actions produces debug APK; re-sign before adb install -r. Stop GPS and export a JSON backup first.

New: optional online OSM map with local route overlay and stop markers, separate offline sketch, saved places with radius, selected-day manual vehicle/odometer entries, travel-only list and export filter, separate backup and restore buttons, monthly navigation, icon. The online map loads OSM tiles (viewed areas may be disclosed to service); no bulk offline downloads. GPS gaps are not bridged. Saved places and odometer data included in new JSON backups; old backups accepted. Old raw data remains unchanged. Travel-only mode does not identify vehicle vs walking; verify manually before official use. Odometer entries are manual and displayed in logbook, not allocated to individual legs.

Not implemented: automatic vehicle recognition, smart battery saver, automatic passing towns, actual road matching. Android build and device validation required; existing tracking algorithm intentionally unchanged. OSM tile service has no availability guarantee.
