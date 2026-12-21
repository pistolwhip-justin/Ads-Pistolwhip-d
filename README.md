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

## 🧪 Testing and current status

The original **1.0.0 test release has a confirmed Android 14+ defect**: its tile attempted to open Notification access settings through an API overload that Android 14 and newer reject. Do not use 1.0.0 as the corrected test build.

The repair committed to `main`:

- Uses `TileService.startActivityAndCollapse(PendingIntent)` on Android 14+.
- Uses `NotificationManager.isNotificationListenerAccessGranted(ComponentName)` on API 27+, retaining a compatible fallback for API 26.
- Separates the tile's three possible click actions (request access, enable, disable) into a tested decision rule.
- Keeps the tile inactive when Notification access is missing.
- Adds explicit state descriptions and content descriptions for accessibility.
- Includes 15 JVM unit tests covering ad detection, permission-aware tile state, and tile click decisions.

**Project testing decision:** Android persona testing is not part of this project's development or release gate. Development proceeds using JVM unit/regression tests, GitHub Actions build verification, and hands-on testing by the user after installing each test APK on their Samsung Galaxy A17. User-reported findings are recorded as GitHub issues, fixed in a subsequent version, and regression-tested where practical.

The latest recorded CI verification run [50708746574](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/actions/runs/50708746574) passed for commit `e60725e975cf83dcb0b188d2db3e3e659390a3c1`: unit tests, debug APK assembly, and APK-output check succeeded. This does not establish physical-device behavior.

Track the permission-handoff repair in [issue #1](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/issues/1).

## 📱 Phone testing checklist

After installing a test APK on the Samsung Galaxy A17:

1. Add **Mute Ads** to Quick Settings.
2. Tap it without Notification access and confirm Android's Notification access screen opens.
3. Grant access, return to Quick Settings, and tap **Mute Ads** again.
4. Confirm the tile visibly enters its enabled state.
5. Play a representative media item and test advertisement detection/muting.
6. Confirm media volume restores when the advertisement ends or monitoring is disabled.
7. Check whether unrelated simultaneous media is also muted, as expected from Android's shared media stream.
8. Report the exact step and observed result, including player/app and Android behavior.

These checks are user-performed physical-device validation. Until reported, the corresponding behavior remains unverified.

## 🏗️ Build and test

The repository uses the Gradle 9.6.0 Wrapper, Android Gradle Plugin 9.4.0, JDK 17, and Android SDK 36.

    ./gradlew testDebugUnitTest assembleDebug

The `.github/workflows/verify.yml` workflow runs unit tests and assembles a debug APK on pushes and pull requests. Each testable APK is published through its own immutable, versioned GitHub Release workflow after automated checks pass. Persona testing is not required.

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
      release-1.0.1.yml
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

Last updated: 2026-12-21
