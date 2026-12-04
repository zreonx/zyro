# ADR-0006: Advanced Playback, Compose Subtitles, and Privacy Separation

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

Phase 3 requires multi-audio tracks, embedded/external subtitles with styling, configurable playback gestures, screen lock, aspect ratio modes, A-B repeat, sleep timer, audio-only mode, and Picture-in-Picture while keeping `feature:player` decoupled from Media3 and keeping `Hidden Media` distinct from an encrypted vault.

## Decision

- Capture Media3 `CueGroup` text cues in `Media3PlaybackController` and render subtitles in Compose (`SubtitleOverlay`) styled by DataStore `SubtitleStylePreferences`.
- Implement configurable gestures in `PlayerGestureLayer` with `32 dp` edge exclusions for Android system gestures and unified drag-mode locking.
- Keep `HiddenMediaEntity` strictly a library-visibility filter with explicit UI disclosure that hidden items are not encrypted, deferring any encrypted vault until a dedicated security review.

## Consequences

- Complete UI styling control over subtitles without adding `media3-ui`.
- Zero risk of misleading users into treating visibility hiding as cryptographic protection.
- Styled SSA/ASS positioning effects fall back to plain cue text rendering in Compose.
