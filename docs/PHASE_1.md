# Phase 1 — Quick Settings Advertisement Muting

## Approved scope

- Android background monitoring using platform notification-listener/media-session access.
- A Quick Settings Tile is the only in-app control.
- Detect a playing media session as an advertisement when its known duration is under 61,000 ms, **or** any string metadata value equals Advertisement (case-insensitive).
- Mute the shared system media stream while at least one active playing session is classified as an advertisement.
- Restore the media volume captured immediately before the app first muted it.
- No app settings screen, dashboard, onboarding flow, or other product UI.

## Required Android system interaction

Android requires the user to enable the app's Notification access in system settings. This is special app access, not an ordinary runtime permission listed under Settings > Apps > Permissions. The first tile tap opens Android's Notification access special-access screen if access is missing. After granting access, the user returns to Quick Settings and taps the tile to enable monitoring.

For Android 14/API 34 and newer, `TileService.startActivityAndCollapse(PendingIntent)` is required. The `Intent` overload is unsupported and throws `UnsupportedOperationException`.

## Technical decisions

- Package: com.pistolwhip.ads.
- System-visible app name: Ads Pistolwhip'd.
- Tile label: Mute Ads.
- Minimum SDK: 26; compile/target SDK: 36.
- Java implementation to keep the Phase 1 dependency surface small.
- Media session callbacks reevaluate metadata and playback-state changes.
- The system media stream is shared. Simultaneous playback is also muted, as explicitly approved by the user.
- A short legitimate media item under 61 seconds will also match by design.
- The tile is active only when monitoring is enabled **and** Notification access is granted.
- Notification access is checked through `NotificationManager.isNotificationListenerAccessGranted(ComponentName)` on API 27+ and the compatible secure-setting fallback on API 26.
- The tile action is selected through a pure tested state rule: missing access requests the special-access screen; otherwise the click enables or disables monitoring.
- Tile state descriptions and content descriptions communicate enabled, disabled, and access-required states to accessibility services.

## Reported failure and correction

The 1.0.0 test APK failed on the user's Samsung Galaxy A17 running Android 17:
- Tile tap did not open Notification access settings.
- Tile state did not visibly change.
- Ads were not muted.

The code inspection identified the unsupported Intent overload as the confirmed root cause of the failed permission handoff. The repair uses the PendingIntent overload on API 34+, the platform access check on API 27+, and the tested permission-aware tile action/state rules.

The code now includes 15 JVM unit tests:
- 7 advertisement detector cases.
- 4 permission-aware tile state cases.
- 4 tile click decision cases.

**CI verification passed:** [Run 50708593802](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/actions/runs/50708593802) completed successfully for commit `d01ce1be98adf06761989addbc0cce2abd256024`. The JVM unit-test task, debug APK assembly, and APK-output check all passed. This does not establish persona or physical-device acceptance.

Tracking issue: https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/issues/1

## Phase 1 acceptance gate

1. CI runs the JVM unit test suite and assembles the debug APK from the exact committed revision.
2. Android persona tests run through the configured [mobile-agent-testers-Pistolwhip'd](https://github.com/pistolwhip-justin/mobile-agent-testers-Pistolwhip-d) workflow, including permission onboarding, Quick Settings interaction, enabled/disabled states, and error paths.
3. Persona reports, screenshots, and traces are reviewed. Agent findings remain unverified until reproduced or otherwise confirmed.
4. Confirmed issues are documented and tracked in GitHub. Fixes are implemented in a new version, with relevant unit and persona tests rerun before the next APK is presented.
5. APK is published to an immutable versioned GitHub Release only after the automated and persona gates pass; tag/source commit, asset, and checksum are verified.
6. Physical-device checks cover installation, Samsung One UI tile addition/toggle, Notification access grant, representative player metadata, mute/restore, and disable/restore. CI/persona success does not replace these device checks.
7. README accurately reports what CI and persona tests verified and what remains device-only.

## Current tester infrastructure readiness

The user's dedicated tester repository exists and contains the upstream agent workflow. However, the committed `results_public.pem` is still the upstream template public key, and its Actions history currently contains no test runs. The tester setup has not yet been completed; no persona evidence exists for this app. A project-specific test brief and setup guide have been added to that repository. Do not bypass this gate or present a replacement APK as accepted until the tester repository is configured and a run's evidence is collected and reviewed.

## Known risks / unverified behavior

- Media applications differ in how consistently they publish sessions and metadata.
- Android/vendor lifecycle policies may affect listener reconnection and session callbacks.
- Media volume is global to the Android media stream; concurrent playback is affected.
- Volume-key changes during an active ad may be overridden while the ad remains classified; the captured pre-ad volume is restored when detection ends.
- No physical device is attached to CI. A green build is not proof of device behavior.
