# Test Strategy

Testing is mandatory alongside every phase.

## Unit Tests (JVM)
- `:core:model` — `ThemeModeTest` verifies enum values and default `AppAppearanceConfig`.
- `:core:common` — `TimeFormatterTest` and `FileSizeFormatterTest` verify time and byte formatting.
- `:core:datastore` — `DataStoreAppearancePreferencesDataSourceTest` and `DataStoreSettingsPreferencesDataSourceTest` verify DataStore reads, writes, and fallback handling.
- `:domain:settings` — `AppearanceUseCasesTest` verifies appearance use-case delegation via MockK.
- `:domain:media` — `MediaSortFilterEngineTest` verifies deterministic search, filtering, and sorting.
- `:data:settings` — `AppearanceRepositoryImplTest` verifies repository delegation.
- `:data:media` — `MediaRepositoriesImplTest` verifies MediaStore/SAF snapshot sync, 95% completion tracking, playlists, and hidden-media persistence.
- `:playback:api` — `PlaybackStateMachineTest` and `PlaybackStateTest` verify state machine resolution, transition guards, speed clamping, queue flags, and aspect ratio math.
- `:playback:implementation` — `Media3ErrorMapperTest`, `Media3MediaItemMapperTest`, and `Media3TrackMapperTest` verify error, item, repeat-mode, and subtitle MIME mapping.
- `:feature:home` — `HomeViewModelTest` verifies search, filter, view mode, selection, hiding, and video picker forwarding.
- `:feature:folders` — `FoldersViewModelTest` verifies folder selection, SAF grant handling, and folder queue playback.
- `:feature:playlists` — `PlaylistsViewModelTest` verifies playlist creation, renaming, and deletion.
- `:feature:player` — `PlayerViewModelTest` verifies core transport, speed, repeat, background toggle, lock, aspect ratio, audio-only, sleep timer, and A-B repeat.
- `:feature:settings` — `SettingsViewModelTest` verifies theme, dynamic color, player preferences, and thumbnail cache clearing.
- `:app` — `MainActivityViewModelTest` verifies `Loading` to `Success` state transitions and mini-player toggle.

## Compose UI Instrumentation Tests (`:app:androidTest`)
- `ZyroNavigationUiTest` — Hilt-backed `MainActivity` test verifying bottom-navigation tab transitions across Home, Folders, Playlists, and Settings.
- `SettingsAppearanceUiTest` — Compose UI test verifying Theme selector and settings category display.
- `PlayerControlsUiTest` — Compose UI test verifying Play/Pause toggle, Speed sheet selection, Queue sheet display, and Error overlay rendering.
