# 🔇 Ads Pistolwhip'd

&nbsp;&nbsp;![Android](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)&nbsp;&nbsp;![Phase](https://img.shields.io/badge/phase-1-blue)&nbsp;&nbsp;![Build](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/actions/workflows/release-1.0.0.yml/badge.svg)

A tiny Android utility that mutes media advertisements automatically. No dashboard, no settings maze, and no extra controls to babysit — just a Quick Settings Tile.

## 🎯 What it does

When enabled, the app monitors active Android media sessions. If a session is playing and its metadata matches either rule below, the device's **media volume** is temporarily muted:

- The media duration is known and is **less than 61 seconds**.
- Any string metadata value is exactly **Advertisement** (case-insensitive; surrounding whitespace is ignored).

When no active playing session matches, the previous media volume is restored. Turning the tile off also restores volume if the app muted it.

> **Important:** Android exposes a shared media-volume stream to ordinary apps. Muting an advertisement therefore mutes all media using that stream, including other simultaneous players. The volume is restored after the advertisement is no longer detected.

## ⚙️ Install and enable

1. Install the APK from the [latest GitHub Release](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/releases).
2. Add **Mute Ads** to Android Quick Settings (edit the tile layout).
3. Tap the tile once. If notification access has not been granted, Android opens its system **Notification access** page.
4. Enable **Ads Pistolwhip'd** there, return to Quick Settings, and tap the tile to turn monitoring on.
5. Tap the tile again to turn monitoring off.

Android's Notification access is a broad system permission that can expose notification content to a listener. This app uses the listener connection to obtain active media sessions and refresh session state; its implementation does not inspect notification text, store notifications, or forward them.

## 📦 Latest test release

[Ads Pistolwhip'd 1.0.0 — GitHub Release](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/releases/tag/v1.0.0) · [Direct APK download](https://github.com/pistolwhip-justin/Ads-Pistolwhip-d/releases/download/v1.0.0/Ads-Pistolwhipd-1.0.0-debug.apk)

CI verified that the JVM unit tests passed, the debug APK assembled, and the release tag points to the exact source commit used for the build. The APK is debug-signed for sideloaded testing.

## 🧪 Phase 1 status

Implemented in Phase 1:
- Quick Settings Tile enable/disable.
- Notification-listener-backed active media-session monitoring.
- Advertisement detection by duration and metadata value.
- Temporary system media-stream mute and restoration.
- Automated unit tests for advertisement matching.

Still requiring physical-device verification: installation, Samsung One UI tile behavior, real player metadata coverage, and volume restoration across process/device lifecycle events. CI success does not prove these device behaviors.

## 🏗️ Build and test

The repository uses the Gradle 9.6.0 Wrapper, Android Gradle Plugin 9.4.0, JDK 17, and Android SDK 36.

    ./gradlew testDebugUnitTest assembleDebug

The versioned GitHub Actions workflow builds and tests the committed source before publishing the debug-signed APK to the matching GitHub Release. Debug signing is for sideloaded testing only; this is not a production/Play Store release.

## 📂 Repository structure

    app/
      src/main/java/com/pistolwhip/ads/
        AdMuteListenerService.java
        AdMuteTileService.java
        AdvertisementDetector.java
        NotificationAccess.java
      src/test/java/com/pistolwhip/ads/
        AdvertisementDetectorTest.java
    .github/workflows/
      release-1.0.0.yml
    docs/
      PHASE_1.md

## ⚠️ Limitations

- Android requires the user to grant Notification access in system settings before media-session monitoring can work.
- The system exposes a shared media-volume stream; concurrent media is muted too.
- The duration rule deliberately treats every known duration under 61 seconds as an advertisement, which can include short legitimate clips or songs.
- Detection depends on the player publishing a media session and useful metadata. Apps that omit sessions or metadata cannot be reliably classified.
- A device restart, vendor-specific background policy, or player-specific session behavior must be validated on the target phone.

## 🙌 Upstream and licensing

This repository is developed as an independent Android utility. No upstream project or license has been identified in this repository; no license is asserted here.

---

Last updated: 2026-12-21
