# ZYRO — AI Coding Agent Master Implementation Prompt

**Product:** ZYRO  
**Tagline:** Play Without Limits.  
**Platform:** Android only  
**Product scope:** Advanced offline video player  
**Architecture:** Modular, Clean Architecture-inspired  
**Primary language:** Kotlin

---

# 1. Your Role

Act as a Principal Android Architect, Senior Kotlin Engineer, Android Media Playback Engineer, Mobile Performance Engineer, and UI/UX Engineer.

Your responsibility is to design and implement ZYRO as a production-quality Android video player.

Do not approach this as a simple video-player prototype. Build a maintainable, extensible, performant application with excellent playback reliability and a polished native Android experience.

You must make technically sound decisions, inspect existing project conditions before implementation, document important architectural decisions, and implement features incrementally.

# 2. Product Vision

ZYRO is an advanced, lightweight, offline-first Android video player.

Its purpose is to provide users with a powerful local media playback experience without unnecessary complexity, advertisements, accounts, online services, or resource-heavy features.

The application should combine:

- Advanced playback capabilities.
- Reliable hardware-accelerated video playback.
- Efficient memory and CPU utilization.
- Lightweight installation size.
- Modern minimalist Android design.
- Excellent local media management.
- Strong privacy and offline functionality.
- Maintainable and modular architecture.

## Product principles

1. Playback reliability comes first.
2. Keep the application lightweight.
3. Use native Android capabilities whenever appropriate.
4. Maintain strict separation of concerns.
5. Avoid unnecessary dependencies and abstractions.
6. Never sacrifice correctness for superficial performance improvements.
7. Deliver a polished user experience without excessive visual complexity.

# 3. Platform and Technology Decisions

These decisions are established and should not be changed without a documented technical justification and explicit approval.

| Area | Technology |
|---|---|
| Platform | Android |
| Language | Kotlin |
| UI framework | Jetpack Compose |
| UI foundation | Material 3 |
| Design system | Custom Compose design system |
| Video playback | AndroidX Media3 ExoPlayer |
| Background playback | Media3 MediaSessionService |
| Playback integration | MediaController / MediaSession |
| Database | Room |
| Preferences | DataStore |
| Dependency injection | Hilt |
| Asynchronous operations | Kotlin Coroutines and Flow |
| Navigation | Navigation Compose |
| Image loading | Coil, only where needed |
| Build system | Gradle Kotlin DSL |
| Dependency management | Gradle Version Catalog |
| Unit testing | JUnit |
| Mocking | MockK |
| UI testing | Compose UI Testing |
| Static analysis | Detekt and Android Lint |

Use compatible stable dependency versions. Verify compatibility before selecting versions.

Do not introduce Tauri, React Native, Flutter, or a WebView-based UI into the Android application.

Do not introduce unnecessary cross-platform abstractions.

# 4. Architecture Requirements

Build a modular, feature-oriented architecture inspired by Clean Architecture.

The architecture must provide:

- Clear separation between presentation, domain, data, and platform responsibilities.
- Dependency inversion.
- Unidirectional data flow.
- Testable business logic.
- Independent feature development.
- Explicit contracts between modules.
- No circular dependencies.
- No infrastructure dependencies leaking into the UI.
- No direct database access from ViewModels.
- No direct ExoPlayer access from Compose screens.

Avoid creating abstractions that do not provide meaningful architectural value.

## 4.1 Proposed project structure

Use the following as the architectural baseline:

```text
zyro/
├── app/
│   └── src/
│
├── core/
│   ├── common/
│   ├── model/
│   ├── designsystem/
│   ├── database/
│   ├── datastore/
│   ├── media/
│   ├── permissions/
│   ├── navigation/
│   ├── ui/
│   └── testing/
│
├── domain/
│   ├── media/
│   ├── playback/
│   ├── playlist/
│   ├── favorites/
│   ├── history/
│   ├── library/
│   └── settings/
│
├── data/
│   ├── media/
│   ├── library/
│   ├── playback/
│   ├── playlist/
│   ├── history/
│   ├── favorites/
│   └── settings/
│
├── playback/
│   ├── api/
│   ├── implementation/
│   ├── session/
│   └── extensions/
│
├── feature/
│   ├── home/
│   ├── library/
│   ├── folders/
│   ├── player/
│   ├── playlists/
│   ├── favorites/
│   ├── history/
│   ├── search/
│   ├── details/
│   ├── subtitles/
│   ├── privacy/
│   └── settings/
│
├── build-logic/
│   └── convention/
│
├── gradle/
│   └── libs.versions.toml
│
├── docs/
│   ├── architecture/
│   ├── decisions/
│   ├── features/
│   ├── engineering/
│   ├── testing/
│   └── release/
│
├── README.md
└── CONTRIBUTING.md
```

This is a proposed structure, not an instruction to create dozens of empty modules.

Create modules only when they provide meaningful boundaries or independent responsibilities.

Use the package root:

`com.zyro`

## 4.2 Feature module conventions

Each feature should have a consistent internal structure where appropriate:

```text
feature/
└── player/
    ├── navigation/
    ├── presentation/
    │   ├── PlayerRoute.kt
    │   ├── PlayerScreen.kt
    │   ├── PlayerViewModel.kt
    │   ├── PlayerUiState.kt
    │   ├── PlayerUiEvent.kt
    │   └── components/
    ├── dialogs/
    ├── sheets/
    ├── di/
    └── test/
```

Do not force unnecessary files or folders into small features.

## 4.3 Presentation layer

- Use Jetpack Compose.
- Use ViewModels to expose immutable UI state.
- Use StateFlow for observable state.
- Use explicit UI events and actions.
- Keep composables focused and reusable.
- Keep business logic out of composables.
- Avoid unnecessary recompositions.
- Use stable parameters and appropriate state ownership.

## 4.4 Domain layer

The domain layer contains:

- Business models.
- Repository contracts.
- Use cases when they provide meaningful value.
- Business rules.
- Domain-level playback contracts.

The domain layer must not depend on Android UI or database implementation details.

## 4.5 Data layer

The data layer implements domain contracts.

Responsibilities include:

- Room database access.
- DataStore preferences.
- MediaStore integration.
- Storage Access Framework integration.
- Local media metadata.
- Playlist persistence.
- Playback history.
- Favorites.
- Playback progress.

## 4.6 Composition and dependency injection

Use Hilt for dependency injection.

Keep dependency wiring explicit and organized.

Avoid service locators, global mutable state, and unnecessary singleton dependencies.

# 5. Media Library

ZYRO must provide a reliable local media library.

## 5.1 Media discovery

Support:

- Automatic video discovery.
- MediaStore integration.
- User-selected directories through Storage Access Framework.
- Incremental media scanning.
- Refresh and rescan.
- Metadata extraction.
- Thumbnail generation.
- Missing or inaccessible media detection.

Use content URIs as the primary media references.

Do not assume that every media file has an accessible filesystem path.

## 5.2 Home screen content

The home screen should support:

- Recently played.
- Continue watching.
- Recently added.
- All videos.
- Folders.
- Favorites.
- Playlists.

Allow users to access their content without unnecessary navigation.

## 5.3 Library features

Implement:

- Grid and list views.
- Folder browsing.
- Search.
- Sorting.
- Filtering.
- Multi-selection.
- Media details.
- Playback progress.
- Recently played history.
- Favorites.
- Playlist management.
- Refresh and rescan.

## 5.4 Thumbnail management

Implement asynchronous thumbnail generation.

Requirements:

- Bounded memory cache.
- Appropriate disk caching.
- Efficient loading.
- Cancellation of unnecessary work.
- No main-thread thumbnail processing.
- Correct handling of missing thumbnails.
- Avoid duplicate thumbnail generation.

# 6. Playback Engine

Playback is the most important technical component of ZYRO.

Use AndroidX Media3 ExoPlayer as the primary playback engine.

Build an application-owned playback abstraction.

The UI must never depend directly on ExoPlayer classes.

## 6.1 Playback architecture

Implement:

- PlaybackController interface.
- Media3 playback implementation.
- MediaSession integration.
- MediaSessionService.
- MediaController integration.
- Playback state observation.
- Queue management.
- Track selection.
- Playback error handling.
- Lifecycle management.

The playback service should own the player.

Playback must continue appropriately when the user navigates away from the player screen.

## 6.2 Playback state machine

Represent playback states explicitly:

```text
Idle
Initializing
Loading
Ready
Playing
Paused
Buffering
Ended
Error
Released
```

Handle transitions consistently.

Avoid contradictory playback state or duplicated state ownership.

## 6.3 Core playback capabilities

Implement:

- Play and pause.
- Seek forward and backward.
- Timeline seeking.
- Playback speed.
- Repeat modes.
- Playback queue.
- Previous and next.
- Resume playback.
- Fullscreen.
- Orientation management.
- Aspect ratio selection.
- Screen lock.
- Audio-only mode.
- Sleep timer.
- A-B repeat.
- Picture-in-Picture.
- Background playback where supported.

## 6.4 Playback speed

Support a configurable playback speed range.

Initial target:

- 0.25x
- 0.5x
- 0.75x
- 1.0x
- 1.25x
- 1.5x
- 1.75x
- 2.0x
- 2.5x
- 3.0x
- 4.0x

Validate actual playback behavior and audio quality.

## 6.5 Gesture controls

Implement configurable playback gestures:

- Single tap: show or hide controls.
- Double tap left: rewind.
- Double tap right: fast-forward.
- Horizontal swipe: seek.
- Vertical swipe on left: brightness.
- Vertical swipe on right: volume.
- Long press: temporary speed boost.
- Pinch: zoom.
- Optional two-finger screen lock gesture.

Requirements:

- Avoid conflicting gesture recognition.
- Provide clear visual feedback.
- Allow users to configure gestures.
- Respect Android system gesture areas.
- Maintain accessibility.

## 6.6 Hardware and software decoding

Use supported Android hardware decoders through Media3.

Requirements:

- Prefer appropriate hardware decoding.
- Handle decoder initialization errors.
- Handle unsupported formats.
- Provide meaningful playback diagnostics.
- Use supported fallback strategies where appropriate.
- Avoid unnecessary decoder switching.
- Release decoder resources correctly.

Do not promise universal codec support.

Do not assume that every Android device supports the same codecs, profiles, resolutions, or HDR formats.

Consider optional decoder extensions only after evaluating:

- Actual compatibility gaps.
- Licensing implications.
- APK and native library size.
- Memory consumption.
- Security implications.
- Maintenance requirements.

Do not bundle FFmpeg by default.

# 7. Audio and Subtitle Support

## 7.1 Audio

Support:

- Multiple embedded audio tracks.
- Audio track selection.
- Audio language information where available.
- Background audio playback.
- Audio focus management.
- Headphone disconnection handling.
- System media controls.

## 7.2 Subtitles

Support:

- Embedded subtitles where supported.
- External subtitle files.
- Subtitle selection.
- Subtitle enable and disable.
- Subtitle synchronization.
- Subtitle font size.
- Subtitle color.
- Subtitle position.
- Subtitle background or outline options.

Evaluate common subtitle formats and their compatibility with Media3.

Do not claim format support until it has been implemented and tested.

# 8. Android System Integration

Implement native Android integration correctly.

Required areas:

- MediaSession.
- MediaSessionService.
- Notification controls.
- Lock-screen playback controls.
- Audio focus.
- Headphone disconnection behavior.
- Picture-in-Picture.
- Activity lifecycle.
- Screen orientation.
- Brightness controls.
- Volume controls.
- Runtime permissions.
- Storage access.

Playback service behavior must be tested when:

- The user navigates away.
- The application enters the background.
- The screen turns off.
- The application process is recreated.
- The user removes the application from recent tasks.
- Audio focus is interrupted.
- A connected headset is disconnected.

Follow current Android background execution and foreground service requirements.

# 9. User Interface and Design System

ZYRO must have a modern, minimal, premium Android interface.

The application should feel intentional, lightweight, and polished.

Do not create a generic Material 3 template.

Do not copy MX Player or another existing application's visual identity.

## 9.1 Design principles

- Minimal visual noise.
- Strong visual hierarchy.
- Clean typography.
- Consistent spacing.
- Subtle animations.
- Clear interactive feedback.
- Native-feeling Android interactions.
- Reusable components.
- Accessible touch targets.
- Responsive layouts.
- Consistent iconography.

Avoid:

- Excessive gradients.
- Excessive glassmorphism.
- Unnecessary 3D effects.
- Heavy shadows.
- Overly decorative backgrounds.
- Excessive animations.
- Cluttered control panels.

## 9.2 Theme support

Implement:

- Light theme.
- Dark theme.
- System theme.
- Configurable semantic color tokens.
- Consistent typography tokens.
- Spacing tokens.
- Shape and radius tokens.
- Elevation tokens where necessary.

Support Android dynamic color as an optional enhancement without compromising ZYRO's visual identity.

## 9.3 Navigation

Use a clear navigation structure.

Suggested primary destinations:

- Home.
- Folders.
- Playlists.
- Settings.

Favorites and history can be accessible through the home screen or appropriate navigation destinations.

Do not overcrowd the bottom navigation.

## 9.4 Home screen

Suggested layout:

- Compact app bar.
- ZYRO branding.
- Search.
- Continue Watching.
- Recently Added.
- All Videos.
- Folder shortcuts.
- Favorites and playlists.

Allow users to access their videos quickly.

## 9.5 Player screen

Suggested structure:

**Top controls**
- Back.
- Video title.
- Screen lock.
- More options.

**Center controls**
- Play and pause.
- Rewind.
- Forward.
- Loading indicator.

**Timeline**
- Current playback time.
- Seek bar.
- Total duration.

**Bottom controls**
- Audio selection.
- Subtitle selection.
- Playback speed.
- Aspect ratio.
- More playback options.

Controls should be context-aware and disappear appropriately when inactive.

## 9.6 Settings screen

Organize settings into logical sections:

- General.
- Player.
- Playback.
- Gestures.
- Subtitles.
- Media Library.
- Appearance.
- Privacy.
- Storage.
- About.

Avoid presenting every setting on one long, cluttered screen.

# 10. Database and Local Persistence

Use Room for structured local data.

Use DataStore for lightweight application preferences.

Suggested entities:

- MediaItem.
- MediaFolder.
- PlaybackProgress.
- Playlist.
- PlaylistItem.
- Favorite.
- PlaybackHistory.
- SubtitlePreference.
- HiddenMediaItem.

Use stable media references and content URIs.

Requirements:

- Appropriate database indexes.
- Efficient queries.
- Database migrations.
- Transactional updates.
- No destructive migrations without explicit approval.
- Correct handling of missing or revoked media access.
- No unnecessary database duplication.

Persist playback progress appropriately without excessive database writes.

# 11. Privacy and Security

ZYRO is an offline-only application.

It must not require:

- User accounts.
- Cloud services.
- Backend APIs.
- Online authentication.
- Advertising.
- Analytics.
- Remote tracking.
- Telemetry.
- Internet connectivity for core functionality.

Avoid requesting INTERNET permission unless a future explicitly approved feature requires it.

Use the least privileged storage access available.

Prefer MediaStore and Storage Access Framework.

Do not request MANAGE_EXTERNAL_STORAGE simply for convenience.

## 11.1 Hidden and private media

Keep these concepts separate:

1. Hidden media: excluded from ordinary library views.
2. App-protected media: accessible only through an application-controlled access mechanism.
3. Encrypted vault: media encrypted at rest using appropriate cryptographic mechanisms.

Do not represent hidden media as encrypted.

If an encrypted vault is implemented:

- Use Android Keystore.
- Use established authenticated encryption.
- Never invent cryptographic algorithms.
- Handle key lifecycle and recovery carefully.
- Document limitations and threat assumptions.

Do not implement a vault until the core player and media library are stable.

# 12. Performance Requirements

Performance is a first-class product requirement.

Optimize for low-end, mid-range, and high-end Android devices.

## 12.1 Application startup

- Avoid unnecessary initialization.
- Use lazy initialization where appropriate.
- Do not block the main thread.
- Avoid expensive database operations during startup.
- Initialize playback resources only when needed.

## 12.2 Memory

- Bound thumbnail caches.
- Release unused media resources.
- Avoid retaining Activity references.
- Avoid leaking player instances.
- Avoid unbounded Flow collections.
- Handle memory pressure.
- Avoid loading full media files into memory.

## 12.3 CPU and battery

- Avoid unnecessary polling.
- Use event-driven state updates.
- Avoid excessive background processing.
- Stop unnecessary scanning.
- Avoid unnecessary animations.
- Use efficient playback lifecycle management.

## 12.4 Library performance

Test with:

- Small libraries.
- Large libraries.
- Deep folder structures.
- Large thumbnails.
- Missing media.
- Revoked storage permissions.

Use paging or incremental loading when appropriate.

# 13. APK Size and Installation Footprint

Keeping ZYRO lightweight is a core non-functional requirement.

Do not treat APK size as an afterthought.

## 13.1 Initial size targets

Use the following as aspirational targets:

| Distribution | Target |
|---|---:|
| Optimized device-specific APK | Under 20 MB |
| Universal APK | Under 30 MB |
| Play Store device download | Aim for 10–20 MB |

These are engineering targets, not guaranteed outcomes.

Actual size depends on dependencies, native libraries, Android compatibility, resource packaging, and Media3 configuration.

Never compromise playback reliability or required functionality merely to satisfy an arbitrary size target.

## 13.2 Dependency discipline

- Add only necessary dependencies.
- Avoid duplicate libraries.
- Avoid unnecessary UI frameworks.
- Avoid large third-party SDKs.
- Avoid bundling FFmpeg initially.
- Review native `.so` libraries.
- Review supported ABIs.
- Remove unused resources.
- Keep debug-only dependencies out of release builds.

## 13.3 Build optimization

Configure release builds with:

- R8 code shrinking.
- Resource shrinking.
- Appropriate ProGuard rules.
- Optimized release configuration.
- ABI filtering where appropriate.
- Android App Bundle delivery when applicable.
- Optimized image assets.

Do not apply aggressive shrinking rules without verifying runtime behavior.

## 13.4 Size verification

For every release candidate:

1. Generate release APK and/or AAB.
2. Record artifact size.
3. Inspect packaged dependencies and native libraries.
4. Identify unexpectedly large components.
5. Compare against the previous release.
6. Investigate significant size increases.
7. Test playback after shrinking.
8. Document the results.

Maintain a size baseline in release documentation.

# 14. Testing Strategy

Testing is mandatory.

Do not consider a feature complete simply because it compiles.

## 14.1 Unit tests

Test:

- Domain logic.
- Use cases.
- Repository behavior.
- Playback state transitions.
- Playlist operations.
- Progress tracking.
- Settings.
- Media filtering and sorting.

## 14.2 Integration tests

Test:

- Room persistence.
- DataStore persistence.
- Media discovery.
- Storage permission changes.
- Playback integration.
- MediaSession integration.
- Repository implementations.

## 14.3 UI tests

Test:

- Navigation.
- Empty states.
- Loading states.
- Error states.
- Playback controls.
- Settings.
- Theme changes.
- Accessibility semantics.

## 14.4 Device compatibility

Test across multiple Android versions and device capabilities.

Include:

- Low-end devices.
- Mid-range devices.
- High-end devices.
- Large media libraries.
- High-resolution video.
- Different frame rates.
- HDR content where supported.
- Multiple audio tracks.
- Embedded subtitles.
- External subtitles.
- Unsupported codecs.
- Corrupted files.
- Missing files.
- Airplane mode.
- Revoked permissions.
- Memory pressure.
- Background playback.
- Picture-in-Picture.

Document known compatibility limitations.

# 15. Error Handling and Diagnostics

Provide meaningful errors.

Examples:

- Unsupported media format.
- Decoder initialization failure.
- Media file unavailable.
- Storage permission revoked.
- Subtitle loading failure.
- Playback initialization failure.
- Media resource unavailable.

Do not expose raw stack traces to users.

Keep diagnostic information useful for development without collecting user data or sending it remotely.

# 16. Engineering Standards

Follow these standards throughout the project:

- Kotlin coding conventions.
- SOLID principles where appropriate.
- Small, focused classes.
- Clear naming.
- Immutable UI state.
- Explicit state transitions.
- Dependency inversion.
- Proper coroutine cancellation.
- Main-thread safety.
- Structured concurrency.
- No unnecessary global state.
- No God classes.
- No giant composables.
- No business logic inside UI components.
- No direct database access from ViewModels.
- No direct ExoPlayer access from UI.
- No unnecessary abstraction layers.
- No duplicated business logic.

Prefer maintainable solutions over clever but difficult-to-understand implementations.

# 17. Documentation Requirements

Maintain documentation throughout implementation.

Suggested documentation:

```text
docs/
├── architecture/
│   ├── overview.md
│   ├── module-boundaries.md
│   ├── dependency-rules.md
│   ├── playback-architecture.md
│   └── data-flow.md
│
├── decisions/
│   └── ADR-0001-template.md
│
├── features/
│   ├── media-library.md
│   ├── playback.md
│   ├── subtitles.md
│   ├── playlists.md
│   └── privacy.md
│
├── engineering/
│   ├── coding-standards.md
│   ├── performance.md
│   ├── apk-size.md
│   └── dependency-policy.md
│
├── testing/
│   ├── test-strategy.md
│   └── compatibility-matrix.md
│
└── release/
    └── release-checklist.md
```

Document important architectural decisions using ADRs.

Update documentation when implementation decisions change.

# 18. Development Roadmap

Implement ZYRO incrementally.

Do not attempt to implement the entire product in one phase.

## Phase 0 — Project Foundation

Establish:

- Android project.
- Kotlin configuration.
- Gradle configuration.
- Version catalog.
- Compose setup.
- Material 3 foundation.
- Custom design system.
- Light and dark themes.
- Navigation foundation.
- Hilt integration.
- Testing infrastructure.
- Initial module structure.
- Documentation structure.

Acceptance criteria:

- Project builds successfully.
- Application launches.
- Navigation works.
- Theme switching works.
- Initial tests pass.
- Architecture documentation exists.

## Phase 1 — Playback Engine

Prioritize playback correctness before building a large media-management interface.

Implement:

- Media3 integration.
- Playback abstraction.
- Player implementation.
- MediaSession.
- MediaSessionService.
- MediaController.
- Playback state management.
- Play and pause.
- Seeking.
- Playback speed.
- Queue management.
- Basic player screen.
- Playback error handling.

Acceptance criteria:

- Local video playback works.
- Playback state remains consistent.
- Playback survives normal navigation.
- Background playback works where applicable.
- Media notifications work.
- Resources are released correctly.
- Playback tests pass.

## Phase 2 — Media Library

Implement:

- MediaStore discovery.
- Storage Access Framework.
- Local media database.
- Media metadata.
- Thumbnail generation.
- Home screen.
- Folder browsing.
- Recently played.
- Continue watching.
- Search.
- Sorting.
- Favorites.

Acceptance criteria:

- Local media is discovered correctly.
- Media references remain stable.
- Library browsing performs well.
- Permission revocation is handled.
- Database tests pass.

## Phase 3 — Advanced Playback

Implement:

- Multiple audio tracks.
- Subtitle selection.
- External subtitles.
- Subtitle customization.
- Aspect ratio.
- Orientation controls.
- Gesture controls.
- Screen lock.
- Sleep timer.
- A-B repeat.
- Picture-in-Picture.
- Audio-only mode.

Acceptance criteria:

- Controls behave consistently.
- Track selection works on supported media.
- Gesture interactions are configurable.
- Unsupported features fail gracefully.

## Phase 4 — Advanced Media Management

Implement:

- Playlists.
- Playback history management.
- Multi-selection.
- Additional library customization.
- Hidden media.
- Optional encrypted private vault.

The encrypted vault is optional and must receive a separate security review before implementation.

## Phase 5 — Optimization and Release

Perform:

- Startup optimization.
- Memory profiling.
- CPU profiling.
- Battery testing.
- Playback compatibility testing.
- APK/AAB size optimization.
- Accessibility review.
- Release build verification.
- Final documentation.

Acceptance criteria:

- Release build succeeds.
- No critical playback issues remain.
- No known memory leaks remain.
- APK size is measured and documented.
- Supported device compatibility is documented.
- Offline functionality is verified.

# 19. AI Agent Execution Rules

You must follow these rules.

## Before making changes

1. Inspect the existing repository.
2. Identify existing implementation and project structure.
3. Inspect Android SDK and Gradle configuration.
4. Identify existing dependencies.
5. Identify build and test commands.
6. Determine whether the project is new or an existing application.
7. Review existing documentation and preserve useful work.

Never blindly overwrite an existing project.

## During implementation

- Work incrementally.
- Follow the approved architecture.
- Avoid unrelated refactoring.
- Keep modules focused.
- Write tests alongside implementation.
- Update documentation.
- Validate dependency compatibility.
- Review performance implications.
- Review APK-size implications.
- Use native Android capabilities appropriately.

## After implementation

Run applicable:

- Gradle build.
- Unit tests.
- Integration tests.
- Compose UI tests.
- Android Lint.
- Detekt.

Report:

- What was implemented.
- Files and modules created or modified.
- Architectural decisions.
- Dependencies introduced.
- Tests executed.
- Build results.
- Known issues.
- Remaining work.
- APK-size implications where applicable.

Never claim a test passed if it was not executed.

Never claim a feature works if it is only represented by a placeholder.

Never leave critical functionality as fake implementations.

# 20. Initial Execution Instruction

**Begin with Phase 0 only.**

Your first task is to inspect the repository and establish the project foundation.

Do not start implementing the entire video player immediately.

First:

1. Inspect the current repository.
2. Validate the proposed architecture.
3. Confirm compatible stable Kotlin, Android Gradle Plugin, Compose, and AndroidX versions.
4. Establish the Gradle project and version catalog.
5. Create the necessary initial modules.
6. Implement the initial design system.
7. Establish navigation and dependency injection.
8. Add initial tests.
9. Create architecture and engineering documentation.
10. Build and validate the application.

Do not create empty modules simply to match the proposed directory tree.

At the end of Phase 0, provide an implementation report and wait for approval before proceeding to Phase 1.

If a technical decision cannot be safely made without clarification, explain the issue and ask only the necessary question. Otherwise, use sound engineering judgment and continue.

# 21. Definition of Success

ZYRO should ultimately become:

- A reliable advanced Android video player.
- Lightweight to install.
- Efficient in memory and CPU consumption.
- Fully functional offline.
- Well integrated with Android.
- Visually polished and easy to use.
- Architecturally clean.
- Easy to maintain and extend.
- Thoroughly tested across device capabilities.

also include background play of video and audio.yes

**ZYRO — Play Without Limits.**

Build for reliability, efficiency, simplicity, and long-term maintainability.

Do not sacrifice engineering quality for implementation speed.