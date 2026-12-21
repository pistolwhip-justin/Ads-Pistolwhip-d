# Phase 1 — Quick Settings Advertisement Muting

## Approved scope

- Android background monitoring using platform notification-listener/media-session access.
- A Quick Settings Tile is the only in-app control.
- Detect a playing media session as an advertisement when its known duration is under 61,000 ms, **or** any textual metadata value contains Advertisement (case-insensitive).
- Mute the shared system media stream while at least one active playing session is classified as an advertisement.
- Restore the media volume captured immediately before the app first muted it.
- No app settings screen, dashboard, onboarding flow, or other product UI.

## Required Android system interaction

Android requires the user to enable the app's Notification access in system settings. This is special app access, not an ordinary runtime permission listed under Settings > Apps > Permissions. The first tile tap opens Android's Notification access special-access screen if access is missing. After granting access, the user returns to Quick Settings and taps the tile to enable monitoring.

For Android 14/API 34 and newer, `TileService.startActivityAndCollapse(PendingIntent)` is required. The `Intent` overload is unsupported and throws `UnsupportedOperationException`.

## Technical decisions

- Package: `com.pistolwhip.ads`.
- System-visible app name: `Ads Pistolwhip'd`.
- Tile label: `Mute Ads`.
- Minimum SDK: 26; compile/target SDK: 36.
- Java implementation to keep the Phase 1 dependency surface small.
- Media session callbacks reevaluate metadata and playback-state changes.
- The system media stream is shared. Simultaneous playback is also muted, as explicitly approved by the user.
- A short legitimate media item under 61 seconds will also match by design.
- The tile is active only when monitoring is enabled **and** Notification access is granted.
- Notification access is checked through `NotificationManager.isNotificationListenerAccessGranted(ComponentName)` on API 27+ and the compatible secure-setting fallback on API 26.
- The tile action is selected through a pure tested state rule: missing access requests the special-access screen; otherwise the click enables or disables monitoring.
- Tile state descriptions and content descriptions communicate enabled, disabled, and access-required states to accessibility services.

## Reported failures and corrections

### 1.0.0 — Notification access handoff

The original 1.0.0 test APK failed on the user's Samsung Galaxy A17 (Android 17): the tile did not open Notification access settings, did not visibly change state, and advertisement playback was not muted. The confirmed code-level cause was use of the unsupported `startActivityAndCollapse(Intent)` overload on Android 14+. The repair uses the `PendingIntent` overload on API 34+, the platform access check on API 27+, and tested permission-aware tile action/state rules.

### 1.0.2 — Spotify composite metadata

During physical-device testing of 1.0.1, the user confirmed that the first round of Spotify ads was muted but a later ad was not. The Spotify notification media player displayed a metadata line similar to:

`Jerry • Advertisement • 2 of 3`

The detector previously required a metadata value to equal `Advertisement` exactly. A composite value containing the marker therefore failed that rule. Version 1.0.2 changes only the metadata comparison to a case-insensitive substring match: any textual metadata value containing `Advertisement` now matches.

**Explicitly unchanged per user direction:** playback-state handling and behavior when metadata is empty or unavailable. The duration threshold and shared media-volume behavior are also unchanged.

The detector suite now contains 9 JVM tests, including regression cases for composite metadata and case-insensitive substring matching. The complete project suite contains 17 JVM tests:
- 9 advertisement detector cases.
- 4 permission-aware tile state cases.
- 4 tile click decision cases.

## Project testing decision — no persona testing

The user explicitly removed mobile-agent persona testing from Ads Pistolwhip'd's required development and release process. This supersedes the earlier project-specific persona gate.

Do not configure or run the mobile-agent-testers workflow for this app, and do not block an APK on persona infrastructure, keys, reports, or setup. The separate persona-testing repository remains independent and is not a dependency of this project.

## Phase 1 test and acceptance workflow

1. Implement the focused correction in the existing repository.
2. Run the JVM unit tests and regression tests.
3. Run GitHub Actions to build the APK from the exact committed source.
4. If automated checks pass, publish a new immutable versioned GitHub Release through its dedicated workflow (1.0.2 uses `.github/workflows/release-1.0.2.yml`) and provide the actual APK attachment, exact direct asset URL, Release page, and checksum.
5. The user installs the APK on the Samsung Galaxy A17 and exercises the phone-testing checklist in the README.
6. Record user-reported failures as GitHub issues with the observed device/app context.
7. Reproduce or characterize each issue, implement a focused fix in a subsequent patch version, add regression tests where practical, rerun automated checks, and provide the next test APK.
8. Keep physical-device status explicit: user-reported checks are verified only to the extent reported; anything not exercised remains unverified.

A successful CI build establishes only that the source compiled and the automated tests passed. It does not prove the tile or muting behavior on the phone.

## Known risks / unverified behavior

- Media applications differ in how consistently they publish sessions and metadata.
- Android/vendor lifecycle policies may affect listener reconnection and session callbacks.
- Media volume is global to the Android media stream; concurrent playback is affected.
- Volume-key changes during an active ad may be overridden while the ad remains classified; the captured pre-ad volume is restored when detection ends.
- No physical device is attached to CI. Physical-device behavior must be tested after installation.
