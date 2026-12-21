# Phase 1 — Quick Settings Advertisement Muting

## Approved scope

- Android background monitoring using platform notification-listener/media-session access.
- A Quick Settings Tile is the only in-app control.
- Detect a playing media session as an advertisement when its known duration is under 61,000 ms, **or** any string metadata value equals Advertisement (case-insensitive).
- Mute the shared system media stream while at least one active playing session is classified as an advertisement.
- Restore the media volume captured immediately before the app first muted it.
- No app settings screen, dashboard, onboarding flow, or other product UI.

## Required Android system interaction

Android requires the user to enable the app's Notification access in system settings. The first tile tap opens that system page if access has not yet been granted. This is a platform permission step, not an app settings screen.

## Technical decisions

- Package: com.pistolwhip.ads.
- System-visible app name: Ads Pistolwhip'd.
- Tile label: Mute Ads.
- Minimum SDK: 26; compile/target SDK: 36.
- Java implementation to keep the Phase 1 dependency surface small.
- Media session callbacks reevaluate metadata and playback-state changes.
- The system media stream is shared. Simultaneous playback is also muted, as explicitly approved by the user.
- A short legitimate media item under 61 seconds will also match by design.

## Phase 1 acceptance gate

1. CI runs the JVM unit test suite and assembles the debug APK from the committed revision.
2. APK is published to the immutable versioned GitHub Release with the release tag pointing to the exact source commit.
3. APK package and system-visible label are checked from the built artifact.
4. On-device checks remain required for installation, Quick Settings tile addition/toggle, notification-access grant, detection against representative players, mute/restore behavior, and disable/restore behavior.
5. README accurately reports what CI verified and what remains device-only.

## Known risks / unverified behavior

- Media applications differ in how consistently they publish sessions and metadata.
- Android/vendor lifecycle policies may affect listener reconnection and session callbacks.
- Media volume is global to the Android media stream; concurrent playback is affected.
- Volume-key changes during an active ad may be overridden while the ad remains classified; the captured pre-ad volume is restored when detection ends.
- No physical device is attached to CI. A green build is not proof of device behavior.
