# Ads Pistolwhip'd — Agent Instructions

Before making changes, read the current global development protocols:
- https://github.com/pistolwhip-justin/development-protocols-n-assets/blob/main/DEVELOPMENT_PROTOCOLS.md
- https://github.com/pistolwhip-justin/development-protocols-n-assets/blob/main/AGENTS.md

Project-specific authority:
- Read README.md and docs/PHASE_1.md before implementation.
- Preserve the approved Phase 1 scope and exclusions.
- The user approved shared Android media-stream muting; do not attempt per-app volume isolation.
- Do not add app screens or settings in Phase 1.
- Do not add unrelated features, analytics, network calls, or ad-content inspection.
- Keep the tile as the only app control.
- Update README and phase documentation with every development phase.
- Distinguish CI build/test results from physical-device verification.
- APKs are delivered through immutable GitHub Releases and must also be attached in-chat with a verified SHA-256, direct asset URL, and release page.
- Never commit signing keys, secrets, or generated APKs.
