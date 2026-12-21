# AI Agent Instructions

This repository contains Ads Pistolwhip'd, a native Android Quick Settings Tile utility.

## Mandatory startup

- At the start of every development session, read the current global `DEVELOPMENT_PROTOCOLS.md` from https://github.com/pistolwhip-justin/development-protocols-n-assets and this repository's `AGENTS.md`, `README.md`, and `docs/PHASE_1.md`.
- Preserve the approved Phase 1 scope and exclusions.
- The user approved shared Android media-stream muting; do not attempt per-app volume isolation.
- Do not add app screens or settings in Phase 1.
- Do not add unrelated features, analytics, network calls, or ad-content inspection.
- Keep the Quick Settings tile as the only app control.
- Update README and phase documentation with every development phase.

## Project-specific testing decision — persona testing excluded

The user has explicitly removed Android persona testing from the required development and release process for Ads Pistolwhip'd. This is a project-specific exception to any earlier project instructions that required the mobile-agent-testers persona workflow.

- Do not block this project's development, build, APK delivery, or user testing on mobile-agent-testers setup, persona workflows, persona reports, persona keys, or persona infrastructure.
- Do not run, configure, or ask the user to configure persona testing as part of this app's acceptance gate.
- Continue deterministic JVM unit tests, regression tests, CI build verification, and any other directly relevant automated checks.
- After those checks pass, publish a testable APK through the normal immutable GitHub Release process and provide the verified in-chat APK attachment, direct asset URL, and Release page.
- The user will install and test the APK on their Samsung Galaxy A17. Treat their device feedback as the primary physical-device evidence. Record each reported issue, reproduce or characterize it where possible, implement focused fixes in a subsequent version, add regression tests where practical, rebuild, and provide the next test APK.
- Clearly distinguish automated test results from behavior that the user has not yet tested on their phone. Never claim physical-device behavior is verified before the user reports the result.
- The separate mobile-agent-testers repository and its setup remain independent work and must not be treated as a dependency of this app.

## Android implementation constraints

- Package: `com.pistolwhip.ads`.
- System-visible name: `Ads Pistolwhip'd`.
- Tile label: `Mute Ads`.
- Minimum SDK 26; compile/target SDK 36.
- Notification access is special app access, not an ordinary app permission. On API 34+, use `TileService.startActivityAndCollapse(PendingIntent)`; the Intent overload throws on Android 14+.
- Notification access is required to obtain active media sessions.
- Tile actions must route to Notification access when access is missing, enable when access is granted and disabled, and disable when access is granted and enabled. Keep this decision rule covered by JVM tests.
- Keep tile state inactive without Notification access; provide state/content descriptions for enabled, disabled, and access-required states.
- The Android media-volume stream is shared; muting one advertisement can mute other simultaneous playback, as already approved.

## Release and documentation

- Use a dedicated, immutable GitHub Actions release workflow for every semantic version.
- Never overwrite the existing 1.0.0 release or asset. Correct defects in a new patch version.
- Deliver APKs through GitHub Releases and as verified in-chat file attachments, with the exact direct asset URL, release page, and SHA-256.
- Never commit APKs, signing keys, tokens, or secrets.
- Keep README, Phase 1 validation notes, release notes, and issue status synchronized.
