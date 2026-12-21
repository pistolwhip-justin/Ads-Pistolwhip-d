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

## Testing and issue workflow

- Before presenting any Phase 1 APK for user testing, run the JVM unit tests and assemble the APK from the exact committed source.
- Also run the user's configured Android persona testing workflow in https://github.com/pistolwhip-justin/mobile-agent-testers-Pistolwhip-d. This is a required exploratory UI/accessibility/flow testing layer, supplemental to deterministic unit/regression tests.
- Persona coverage for this app must include the Quick Settings Tile, Notification access special-settings handoff, grant/return/retry path, enabled/disabled tile states, and visible failure states. The app has no launcher screen; the test brief must explicitly navigate Android system UI to reach Quick Settings and Settings.
- Review persona screenshots and reports. Treat model-generated findings as unverified until reviewed and reproduced or otherwise confirmed.
- Once a finding is confirmed, document its evidence and automatically create a GitHub issue for it. Keep the issue linked to the relevant test evidence.
- Resolve confirmed findings in a new version, add regression tests where practical, and rerun all affected unit and persona tests. Never replace or overwrite an already published release.
- Do not present a replacement APK until all required unit and Android persona tests for the development phase pass. Physical-device-only checks must be clearly identified and cannot be claimed from emulator results.
- Distinguish CI workflow completion, build success, unit-test success, persona-test success, release publication, installation verification, and physical-device behavior verification.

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
- Never overwrite the existing 1.0.0 release or asset. Correct the bug in a new patch version.
- Deliver APKs through GitHub Releases and as verified in-chat file attachments, with the exact direct asset URL, release page, and SHA-256.
- Never commit APKs, signing keys, tokens, or secrets.
- Keep README, Phase 1 validation notes, release notes, and issue status synchronized.
