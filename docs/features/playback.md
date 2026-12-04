# Feature: Playback Engine (Phase 1)

## Capabilities

- Hardware-accelerated local video playback via AndroidX Media3 ExoPlayer (`1.7.1`) with automatic software decoder fallback (`DefaultRenderersFactory.setEnableDecoderFallback(true)`).
- Local content URI playback via `OpenMultipleDocuments` picker on Home and `ACTION_VIEW` intents from file managers.
- Background video/audio playback with `MediaSessionService`, media notifications, lock-screen controls, audio focus management, wake lock (`WAKE_MODE_LOCAL`), and automatic pause on headset disconnection (`setHandleAudioBecomingNoisy(true)`).
- Player controls: Play/Pause, +/-10s skip, timeline scrub, queue management (next, previous, jump, remove), repeat modes (`OFF`, `ONE`, `ALL`), and playback speeds (`0.25x` to `4.0x`).
- Mini playback bar on top-level destinations whenever active media is loaded.
- User-friendly error overlay mapping `PlaybackException` codes without exposing raw stack traces.
