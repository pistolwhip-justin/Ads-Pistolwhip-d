# 🔇 Ads Pistolwhip'd

&nbsp;&nbsp;![Android](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)&nbsp;&nbsp;![Phase](https://img.shields.io/badge/phase-1-blue)&nbsp;&nbsp;![CI](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/actions/workflows/verify.yml/badge.svg)

A tiny Android utility that mutes media advertisements automatically. No dashboard, no settings maze, and no extra controls to babysit — just a Quick Settings Tile.

## 🎯 What it does

When enabled, the app monitors active Android media sessions. If a session is playing and its metadata matches either rule below, the device's **media volume** is temporarily muted:

- The media duration is known and is **less than 61 seconds**.
- Any string metadata value is exactly **Advertisement** (case-insensitive; surrounding whitespace is ignored).

When no active playing session matches, the previous media volume is restored. Turning the tile off also restores volume if the app muted it.

> **Important:** Android exposes a shared media-volume stream to ordinary apps. Muting an advertisement therefore mutes all media using that stream, including other simultaneous players. The volume is restored after the advertisement is no longer detected.

## ⚙️ Install and enable

1. Install the APK from a GitHub Release.
2. Add **Mute Ads** to Android Quick Settings (edit the tile layout).
3. Tap the tile. If Notification access is missing, the tile opens Android's **Notification access** special-access screen.
4. Enable **Ads Pistolwhip'd** in that screen, return to Quick Settings, and tap the tile again to enable monitoring.
5. Tap it again to turn monitoring off.

Notification access is **not** listed under the app's ordinary Settings > Apps > Permissions page. It is a separate special-access setting. The app uses the listener connection to obtain active media sessions and refresh session state; it does not inspect notification text, store notifications, or forward them.

## 🚧 Current test status

The original **1.0.0 test release has a confirmed Android 14+ defect**: its tile attempted to open Notification access settings through an API overload that Android 14 and newer reject. This prevented the permission handoff, which in turn prevented media-session monitoring. Do not treat 1.0.0 as an accepted Phase 1 build.

The repair now committed to `main`:
- Uses `TileService.startActivityAndCollapse(PendingIntent)` on Android 14+.
- Uses `NotificationManager.isNotificationListenerAccessGranted(ComponentName)` on API 27+, retaining a compatible fallback for API 26.
- Separates the tile's three possible click actions (request access, enable, disable) into a tested decision rule.
- Keeps the tile inactive when Notification access is missing.
- Adds explicit state descriptions and content descriptions for accessibility.
- Includes 15 JVM unit tests covering ad detection, permission-aware tile state, and tile click decisions.

**Build and unit tests passed.** GitHub Actions [verification run 50708593802](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/actions/runs/50708593802) completed successfully for commit `d01ce1be98adf06761989addbc0cce2abd256024`. The JVM unit-test task passed, the debug APK assembled, and the APK output check passed.

The correction is **not yet accepted or released**. Android persona testing must pass first. The mobile persona test repository is [mobile-agent-testers-Pistolwhip'd](https://github.com/pistolwhip-justin/mobile-agent-testers-Pistolwhip-d). Its workflow is present, but its current public-key file still matches the upstream template key and its Actions history has no test runs; the tester setup is therefore not ready to produce decryptable evidence.

Track the repair and acceptance evidence in [issue #1](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/issues/1).

## 🧪 Phase 1 acceptance

A replacement APK is not ready for user testing until all of the following are complete:

- JVM unit tests pass and the debug APK assembles from the exact committed revision.
- Android persona tests exercise permission onboarding, tile enable/disable state, and the app's system-level flow; reports and screenshots are reviewed.
- Confirmed findings are documented and tracked as GitHub issues; fixes are implemented in a subsequent version and the relevant tests are rerun.
- The exact release tag, APK asset, checksum, and source commit are verified.
- Physical-device checks cover installation, Samsung One UI tile behavior, Notification access grant, representative player metadata, mute/restore, and disable/restore.

CI and emulator/persona results do not replace physical Samsung device verification. No replacement APK has been published for this repair.

## 🏗️ Build and test

The repository uses the Gradle 9.6.0 Wrapper, Android Gradle Plugin 9.4.0, JDK 17, and Android SDK 36.

    ./gradlew testDebugUnitTest assembleDebug

The `.github/workflows/verify.yml` workflow runs unit tests and assembles a debug APK on pushes and pull requests. Versioned APK releases use a separate dedicated workflow and are published only after the phase acceptance gates pass.

## 📂 Repository structure

    app/
      src/main/java/com/pistolwhip/ads/
        AdMuteListenerService.java
        AdMuteTileService.java
        AdvertisementDetector.java
        NotificationAccess.java
        TileAction.java
        TileState.java
      src/test/java/com/pistolwhip/ads/
        AdvertisementDetectorTest.java
        TileActionTest.java
        TileStateTest.java
    .github/workflows/
      verify.yml
      release-1.0.0.yml
    docs/
      PHASE_1.md

## ⚠️ Limitations

- Android requires the user to grant Notification access in system settings before media-session monitoring can work.
- The system exposes a shared media-volume stream; concurrent media is muted too.
- The duration rule deliberately treats every known duration under 61 seconds as an advertisement, which can include short legitimate clips or songs.
- Detection depends on the player publishing a media session and useful metadata. Apps that omit sessions or metadata cannot be reliably classified.
- Device restart, vendor background policy, and player-specific session behavior require target-device verification.

## 🙌 Upstream and licensing

This repository is developed as an independent Android utility. No upstream project or license has been identified in this repository; no license is asserted here.

---

Last updated: 2026-12-20
