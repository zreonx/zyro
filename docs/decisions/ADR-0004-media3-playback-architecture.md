# ADR-0004: Media3 Playback Engine Architecture

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

ZYRO requires reliable hardware-accelerated local video playback, strict UI/ExoPlayer separation, system media notifications, and background playback for both video and audio.

## Decision

- Pin AndroidX Media3 (`media3-exoplayer`, `media3-session`, `media3-common`) to `1.7.1`, omitting `media3-ui` and FFmpeg bundles to keep APK size minimal.
- Own `ExoPlayer` inside `ZyroPlaybackService` (`MediaSessionService`) in `:playback:session` within the app process, exposing `SessionActivityPendingIntentProvider` for notification tap navigation.
- Expose `:playback:api` (`PlaybackController`, `PlaybackState`, `PlaybackStateMachine`) as a pure JVM Kotlin module with zero Media3 dependencies, and implement it in `:playback:implementation` via `MediaController`.
- Use a custom Compose player overlay paired with a `SurfaceView` bound through `VideoSurfaceBinder`.

## Consequences

- Feature modules (`:feature:player`, `:feature:home`) have zero compile-time dependency on Media3 or ExoPlayer.
- Background playback continues reliably across navigation and backgrounding while cleanly detaching UI `SurfaceView` references.
- Releasing or task-removal stops the service when playback is not actively running.
