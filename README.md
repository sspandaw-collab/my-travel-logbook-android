# My Travel Logbook V1.1 preview — Shashiyat
Same applicationId com.shashiyat.travellogbook and SQLite schema as V1.0, versionCode 2. Build with JDK17, Gradle8.9, Android SDK35. The source ZIP is not an APK.

## IMPORTANT — signing and data safety
V1.0 was built with debug signing. The original signing key has not been verified or recovered. A new GitHub runner can generate a different debug key. Do not uninstall V1.0 or install over it until the old database has been backed up and signing checked. The V1.1 restore dialog accepts a V1.0 SQLite travel.db backup or V1.1 JSON backup; restore replaces current records transactionally. Stop GPS before exporting or restoring. An existing V1.0 database can be backed up via authorized ADB run-as for the debuggable installed app after stopping tracking and force-stopping the app; copy the resulting private file to safe local storage and verify it. Do not commit backups or signing keys to GitHub. Configure a persistent private signing key for future updates separately.

## Changes
- GPS watchdog retries location requests after stale fixes; partial wake lock held only during active tracking, potentially increasing battery use. No guarantee of continuous tracking.
- GAP count and straight-line endpoint displacement separately displayed; not added to measured distance.
- Day/month report toggle, CSV and Android Print/PDF reports.
- Optional online automatic place-name lookup and cache (off by default; sends coordinates to the device geocoder). Manual names override cache. Cache not included in backup.
- Hindi labels on main controls, separate editable origin/destination and purpose retained.
- JSON export and restore of edges and notes, also accepts old SQLite backup. No cloud sync.

## Not implemented
Real road map (still daily route sketch), automatic vehicle/walking detection, saved-place geofences, adaptive battery saver, dedicated official-only report, automatic reboot startup, permanent signing setup. The GPS filter remains approximate; validate against odometer. No Android SDK build or device test performed here. The included pure Java midnight/distance math test passes.

## Build
After securing V1.0 data, extract this ZIP over the existing source folder, review changes, commit and push. Workflow includes Android SDK setup. Use Actions artifacts. Do not upload actual travel data. Never uninstall solely to fix a signature mismatch.
