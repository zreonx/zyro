# Architecture Overview

ZYRO follows a modular, feature-oriented architecture inspired by Clean Architecture with unidirectional data flow (UDF).

## Layering Model

```text
app (Shell, Activity, PiP, Top-level NavHost, Hilt Application)
 ├── feature/* (Compose UI, ViewModels, Immutable UiState, Explicit UiEvents)
 │    ├── domain/* (Pure Kotlin Models, Repository Contracts, Use Cases)
 │    ├── playback:api (Engine-agnostic PlaybackController & State Machine)
 │    └── core/* (Design System, Navigation Routes, Common Coroutines & Binders)
 ├── playback:implementation (Media3PlaybackController) -> playback:session (MediaSessionService)
 └── data/* (Repository Implementations)
      ├── core:database (Room ZyroDatabase)
      ├── core:media (MediaStore & SAF Scanners, Bounded Thumbnail Cache)
      └── core:datastore (Preferences DataStore)
```

## Active Modules (17 Modules + `build-logic`)

- `build-logic:convention` — Gradle convention plugins (`zyro.android.*`, `zyro.jvm.library`, `zyro.detekt`).
- `app` — Application entry point, `MainActivity` (PiP + `ACTION_VIEW`), `ZyroApp`, Mini Playback Bar, `ZyroNavHost`.
- `core:model` — Pure Kotlin models (`ThemeMode`, `AppSettings`, `PlayerPreferences`, `GesturePreferences`, `SubtitleStylePreferences`).
- `core:common` — Dispatchers, `ApplicationScope`, `VideoSurfaceBinder`, `VideoThumbnailLoader`, `MediaPermissions`, `TimeFormatter`, `FileSizeFormatter`.
- `core:database` — Room `ZyroDatabase` (9 entities, indices, FKs, DAOs, schema export).
- `core:datastore` — Preferences DataStore sources (`AppearancePreferencesDataSource`, `SettingsPreferencesDataSource`).
- `core:designsystem` — Semantic theme tokens, custom stroked `ZyroIcons`, `ZyroVideoThumbnail`, reusable components.
- `core:media` — `MediaStoreVideoScanner`, `SafFolderScanner`, `VideoThumbnailManager`, `StoragePermissionHelper`.
- `core:navigation` — Type-safe `@Serializable` routes (`ZyroRoute`) and `TopLevelDestination`.
- `core:testing` — Shared unit-testing utilities (`MainDispatcherRule`).
- `domain:settings`, `domain:media` — Pure JVM domain contracts, sorting/filtering engine, and use cases.
- `data:settings`, `data:media` — Repository implementations and Hilt `@Binds` modules.
- `playback:api`, `playback:session`, `playback:implementation` — Playback abstraction, `ZyroPlaybackService`, and `Media3PlaybackController`.
- `feature:home`, `feature:folders`, `feature:playlists`, `feature:player`, `feature:settings` — UI features.
