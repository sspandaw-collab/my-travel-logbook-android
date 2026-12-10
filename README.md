# My Travel Logbook V1.4a preview (versionCode 5)

Based on the V1.3 source. Same applicationId `com.shashiyat.travellogbook`, database file `travel.db`, SQLite schema/version 1 and signing process. No signing key is included. Stop GPS and create a JSON backup before updating; sign the new APK with the same permanent key and install with `adb install -r` (do not uninstall).

## Included in this first-stage preview
- Conservative GNSS drift filter: precise low speed veto, two coherent motion observations before recording movement, mode changes and long gaps excluded. No external API. This can undercount slow movement or short trips and cannot guarantee zero drift. Mode changes between fixes can omit one interval. No automatic classification.
- Manual modes: own car CG 17 KS 8857, other car, bike, walk, bus, train, other vehicle, Automatic (unclassified). Legacy Automatic/Vehicle/Official/Tour records retain their original labels; do not silently assign them to own car.
- Persistent today's overall/own car totals, daily mode breakdown, own-car-only switch for history, daily/monthly CSV and print, time range copy/PDF/XLSX. Existing records and raw distances unchanged. Verify actual odometer before official use. Old vehicle metadata may be different; own-car time reports omit incompatible meter entries.
- Online road-map route preview with blue path and direction arrows, numbered start/arrival and stops, and individual trip selection for overlapping routes. Gaps are not connected. Existing offline sketch remains available; map arrows are in online map view only. Basemap uses existing optional OSM public tiles, not an unlimited service; no paid API, no new online dependency. Online name lookup remains optional.

## Not included yet
Saved whole-route library, individual other-car numbers, editing old mode classifications, offline road maps and routing/navigation, replay, Hindi navigation, battery optimization. These require further integration; no paid or quota-dependent API will be required for core functionality.

## Validation
JDK syntax parse of all Java files passed. Standalone TrackMath and MotionFilter tests passed (synthetic stationary jitter, coherent movement, walking vs car thresholds, gaps and classification). Android SDK unavailable in authoring environment: full Gradle compile, APK signing and on-device testing have not been performed. Existing GitHub Actions workflow performs tests and creates a debug APK; user must sign with permanent key. GitHub Actions is optional build infrastructure, not an app runtime dependency; its own terms/quotas may apply.

## Device checks before relying on this preview
1. Stop GPS in V1.3; export JSON backup separately. Update in place with original key. Confirm old day totals and saved places match.
2. Select own car and start GPS while tablet remains still for 15–30 min. Compare start and end totals. Repeat while actually driving and compare with odometer. Test walk, other car, short trips and mode changes.
3. Verify day total by mode, own-car-only daily/time reports, and old records remain available in all modes. Test map arrow orientation, marker labels and selecting a single journey on overlapping routes.

## V1.4b preview
- Android system GPS + high-accuracy Fused provider (API 31+ where available); network-only fixes for diagnostics, never counted. No paid API or new library.
- Single recording source at a time; provider changes recorded as zero-distance GAP, and original 35 m accuracy and motion filter retained. Freshness uses elapsed realtime.
- Waiting status shows provider accuracy, age, or unavailable status. Watchdog no longer repeatedly removes listeners solely due to weak fixes.
- Version code 6; same application ID and database schema. APK build and device tests required.
