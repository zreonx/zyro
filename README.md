# ZYRO

**Play Without Limits.**

ZYRO is an offline-first Android video player built with Kotlin, Jetpack Compose, Material 3, AndroidX Media3, Room, DataStore, and Hilt in a 17-module Clean Architecture-inspired workspace.

## Implemented Capabilities (Phases 0–5)

- **Foundation (Phase 0):** Gradle convention plugins, custom Compose design system (`ZyroTheme`, `ZyroIcons`), Light/Dark/System + Android 12+ Dynamic Color themes, Navigation Compose, Hilt DI, Android Lint + Detekt.
- **Playback Engine (Phase 1):** Pure Kotlin `:playback:api` state machine, `ZyroPlaybackService` (`MediaSessionService`), `Media3PlaybackController`, hardware decoding with fallback, background video/audio playback, media notifications, audio focus, headset disconnect handling, queue, speed (`0.25x`–`4.0x`), repeat modes, and Mini Playback Bar.
- **Media Library (Phase 2):** MediaStore & Storage Access Framework discovery, Room `ZyroDatabase` (9 entities with schema export), bounded memory + disk thumbnail caching, Continue Watching, Search, Sorting, Filtering, and Favorites.
- **Advanced Playback (Phase 3):** Multi-audio track selection, embedded & external subtitles (`.srt`, `.vtt`, `.ass`, `.ttml`) with Compose styling & sync offset, configurable gestures (tap, double-tap, swipe seek/brightness/volume, long-press speed boost, pinch zoom, 2-finger lock), screen lock, aspect ratio modes, audio-only mode, sleep timer, A-B repeat, orientation toggle, and Picture-in-Picture.
- **Media Management (Phase 4):** Playlists (CRUD + reorder), Playback History, Multi-selection actions, Media Details, and Hidden Media (non-encrypted library exclusion with Settings management).
- **Optimization & Release (Phase 5):** R8 code shrinking & resource shrinking, zero `INTERNET` / `MANAGE_EXTERNAL_STORAGE` permissions, no bundled FFmpeg, complete architecture/feature/testing/release documentation.

## Build & Verification Commands

```powershell
# Run JVM unit tests across all modules
.\gradlew.bat testDebugUnitTest :core:model:test :domain:settings:test :domain:media:test :playback:api:test

# Build debug, instrumentation test, and R8-minified release APKs
.\gradlew.bat assembleDebug assembleDebugAndroidTest assembleRelease

# Static analysis
.\gradlew.bat lintDebug detekt
```

## Documentation

- [Architecture Overview](docs/architecture/overview.md)
- [Playback Architecture](docs/architecture/playback-architecture.md)
- [Module Boundaries](docs/architecture/module-boundaries.md)
- [Media Library](docs/features/media-library.md)
- [Playback](docs/features/playback.md)
- [Subtitles & Audio](docs/features/subtitles.md)
- [Playlists & History](docs/features/playlists.md)
- [Privacy & Security](docs/features/privacy.md)
- [Performance](docs/engineering/performance.md)
- [APK Size Baseline](docs/engineering/apk-size.md)
- [Compatibility Matrix](docs/testing/compatibility-matrix.md)
- [Release Checklist](docs/release/release-checklist.md)
- [Test Strategy](docs/testing/test-strategy.md)
