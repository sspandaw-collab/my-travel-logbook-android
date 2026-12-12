## V1.5f — GPS defaults and full map

- GPS tracking starts by default on opening the main screen, subject to precise location permission, system Location and Android foreground-service rules. A single button shows the actual running/pending state. Explicit stop (including notification Stop) is remembered across launches; tap again to resume. No boot receiver or guarantee after force-stop.
- Daily/monthly main summary and map stop duration use total hours, minutes and seconds, without wrapping after 24 hours. No recorded data is recalculated.
- Saved-route map opens with online tiles and GPS Follow enabled; planned routes enable Hindi voice (only when offline Hindi TTS is available) and eligible direct routes enable auto-rerouting. Checkboxes can be changed for the open screen; defaults apply again on reopening. Online tiles can use internet; offline routing itself does not require it.
- Full map button hides the detailed settings and expands the same live map, retaining compact navigation/status text and map attribution. Use the visible return button to restore details. Normal settings scroll on smaller displays.
- Package, database schema, signing and saved route format are unchanged. Android build and on-device UI tests are required.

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

## V1.5a — recorded route memory preview (versionCode 7)
- On the historical road map choose all travel segments or a single segment, then tap चयनित मार्ग सुरक्षित करें and name it. Only recorded movement edges are stored, not invented connecting roads. Use a single-mode route (e.g. own car) for following by vehicle.
- Main screen: मेरे सुरक्षित मार्ग opens the stored route. Start GPS from the main screen first for live location; the saved route view only uses a fresh accepted service fix. Online basemap is opt-in; without cached tiles the recorded geometry is still drawn. Pinch to zoom; the old overlay zoom controls are removed to avoid blocking markers.
- Purple route/direction arrows, green start, red end, orange discontinuities greater than 30 m; blue current fix. On-screen deviation warning after three separate accepted fixes more than max(100 m, 3 × accuracy) from recorded edges; may trigger on a missing GPS segment. This is not turn-by-turn navigation. No new route generation, ETA, voice guidance, downloaded basemaps, or rerouting in this preview. Reverse is only recorded geometry, not a verified legal driving route.
- Routes live in a separate atomic local JSON file; travel.db schema and package ID unchanged. JSON backup includes savedRoutes; older backups without this field leave existing saved routes alone. Restore of the DB and separate route file is not one atomic transaction; keep an independent backup before restore.
- TrackMathTest, MotionFilterTest, RouteGeometryTest pass on local JDK. Full Android build and device behavior still need testing. No new paid API, quota or network dependency for route geometry. Optional online OSM map tiles still subject to provider policy and availability. Existing signing key must be reused.

## V1.5b marker preview (versionCode 8)
- Main screen: मेरी कार की फोटो / GPS मार्कर → फोटो चुनें. Android document picker, local 256 px PNG, optional fixed own-car number, remove photo. Photo stays private and is not yet included in JSON backup; existing route/record backups unchanged.
- Saved route viewer: own-car photo or vector car, mode-specific symbols, separate bearing arrow only when fresh location includes suitable speed and bearing accuracy. No GPS distance calculations changed.
- No new libraries, permissions, paid API, or routing service. New-road route planner, ETA, rerouting and voice navigation are deferred. Android build and on-device photo/GPS tests required.

## V1.5c preview — local car route planner

Version code 9; same application ID, signing key arrangement, travel DB and existing saved route format. Adds a local BRouter Android service client (AIDL interface: https://github.com/abrensch/brouter/blob/master/brouter-routing-app/src/main/aidl/btools/routingapp/IBRouterService.aidl). BRouter must be installed and initialized separately, with the needed rd5 routing segments in internal storage. The car-test profile is used; route computation is on the device, no routing cloud or mandatory API quota. Setup: https://zod.github.io/brouter/users/android_quickstart.html .

New planner accepts current fresh GPS for origin, saved places, explicit latitude/longitude and optional user-triggered Android geocoder name lookup. One optional via point. Name lookup and OSM basemap are optional online services, with no availability promise. Generated GPX route geometry is stored separately in saved-routes.json with source=brouter-car; no fabricated track or odometer distance is added to the actual log. Existing saved-route viewer shows current vehicle marker, route arrows and distance from the line. Planned forward route is labeled as such. Reverse view is still only geometry reversed and NOT a road-rule-validated route. No turn-by-turn guidance, ETA, automatic reroute, offline basemap download, or voice guidance yet. GPX parser supports BRouter's Base64(z64+gzip) result and plain GPX, rejects invalid coordinates/empty tracks and does not bridge GPX segments. Tests are synthetic Java tests only; Android compilation and actual installed BRouter IPC/device routing are unverified here.

## V1.5d preview (versionCode 10)
- Uses installed BRouter `car-fast` directly; the old alias file is not needed and is not deleted.
- Planned forward routes have live GPS speed (when supplied), cumulative remaining route distance and IST ETA from selectable constant average speed (default 50 km/h). ETA is not traffic-aware. Ambiguous route overlap, weak/stale GPS, discontinuous geometry or off-route position suppress the remaining/ETA estimate. Recorded and reversed historical routes do not get ETA.
- GPS follow selection immediately re-centers and zooms to 16; whole route returns to overview. Not speed-dependent zoom.
- Optional foreground-only off-route Hindi spoken warning using an installed non-network Android TTS voice. Requires three distinct off-route fixes, movement and repeat cooldown; visual warning also available. No voice turn instructions.
- Manual new route button pre-fills destination and current GPS, prompts for optional intermediate stop again. Does not erase original planned route. Automatic rerouting and actual turn-by-turn instructions are not implemented in this preview.
- No new paid API, server, database schema or app ID. GPS service and record saving unchanged.
- Local pure Java tests: TrackMath, MotionFilter, RouteGeometry, RoutingGpx and RouteProgress pass. Android build/device tests remain required.

## V1.5e preview (versionCode 11) — Smart Navigation
- Same applicationId, existing travel database, signing arrangement, recorded routes, GPS filtering, and saved-route file. Optional `hints` and `points` properties in new planned routes only; old routes continue opening. Backup already includes saved routes. New route calculation still uses local BRouter car-fast with osmand GPX turn instruction format. No new library, mandatory subscription or routing API quota.
- Verified BRouter turn hints are parsed from GPX route-point `turn` and `offset` elements, checked against track vertex coordinates, sorted by cumulative track distance. Unsupported or inconsistent commands are skipped. No road-bend-based invented turn instructions. Older saved routes need a new calculation to obtain hints. A missing hint is not proof that the road continues straight. Roundabout exit numbers come from the engine. See https://github.com/abrensch/brouter/blob/master/brouter-routing-app/src/main/aidl/btools/routingapp/IBRouterService.aidl .
- Foreground voice is optional and requires installed offline Hindi TTS. Test button speaks a sample. While moving with fresh unambiguous fixes, known turns are announced in distance stages up to 500 m / 90 m; no live traffic. Green line indicates estimated progress on the planned route, not an independent actual GPS trail; purple is remaining planned geometry. Arrival vicinity requires three distinct good GPS fixes within 25 m of route endpoint; it is not proof of arrival at an exact building.
- Optional automatic rerouting is enabled only for newly generated direct routes (two explicit waypoints). No automatic skipping of via points or legacy unknown waypoints. Requires foreground navigation, three distinct off-route fixes with accuracy <=25 m, speed >=2 m/s and distance >120 m; 90 second retry cooldown. Local service request is asynchronous with timeout; if current GPS no longer matches the result, original active route remains. Temporary active reroute does not overwrite or append to saved routes, and closing the screen returns to the original saved route. Manual reroute remains. This policy is provisional until real device tests.
- Exact-geometry duplicate planned routes with matching waypoint selections (within 25 m) reuse the existing ID and may add missing turn/point metadata. Existing duplicates and near-but-different geometry are not removed. Historical recordings are never deduplicated or edited by this feature.
- Six local Java test programs passed, including simulated OsmAnd GPX hints, bad offsets, unsupported codes, ambiguous geometry and existing GPS/distance tests. Android SDK/Gradle unavailable in local environment; GitHub Actions build and installed BRouter IPC, voice, live progress/arrival, duplicate persistence and auto-reroute tests remain outstanding. Do not operate the device while driving. Offline basemap tiles are still separate from routing data; name lookup and uncached online maps are optional online services.
