# My Travel Logbook — Shashiyat V1.0 preview
Native Android Java project, min Android 8, target Android 15. Build with JDK 17, Gradle 8.9, Android SDK 35. No API key. GPS coordinates and trip labels stored in local SQLite; optional online name lookup sends coordinates to the device's geocoder provider. No cloud synchronization.

## Build
Create a private GitHub repository (e.g. my-travel-logbook-android), upload this project's contents including .github/workflows/build.yml, then Actions > Build Android APK > Run workflow (or push). Download the artifact ZIP and extract app-debug.apk. The ZIP containing source is not an APK. Alternatively run `gradle assembleDebug` on a configured Android SDK computer.

## Use
Open app, select mode, Start GPS, grant precise location and notifications. Keep persistent notification active. Disable manufacturer battery restrictions as appropriate. Stop GPS to pause collection. After reboot/force-stop, open and start manually. Set date to inspect records; tap a row to edit place names and journey purpose; optional online lookup; export CSV (Excel-compatible) or print/save PDF via Android. Route preview is an offline line sketch, not a road map. IST midnight splits an uninterrupted edge proportionally; records with gaps are not assigned guessed distance. GPS drift/poor signal can undercount or overcount. No official odometer integration.

## Preview boundaries
Modes are manual tags, not automatic vehicle or walking classification. Stops are estimated with a 3-minute threshold; short pauses bounded by movement are merged. Continuous automatic recording requires the active foreground service; no boot auto-start, no guarantee of uninterrupted capture. No automatic place-name timeline, saved places, monthly reports, Bluetooth, fuel, OCR or odometer yet. Daily exports include all modes; use CSV filtering for official trips. Editable notes are best entered once the journey is over; grouping can change while recording. No data is fabricated for missing GPS intervals. First fix after manual restart has no previous edge. No APK or on-device testing has been done in this environment.

## Test
`javac -d /tmp/logbook-test app/src/main/java/com/shashiyat/travellogbook/TrackMath.java tests/TrackMathTest.java && java -cp /tmp/logbook-test com.shashiyat.travellogbook.TrackMathTest`
