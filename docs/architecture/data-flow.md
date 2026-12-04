# Data Flow

ZYRO uses strict unidirectional data flow (UDF) powered by Kotlin `Flow` and `StateFlow`:

```text
DataStore (zyro_preferences)
  └─> DataStoreAppearancePreferencesDataSource.appearanceConfig : Flow<AppAppearanceConfig>
        └─> AppearanceRepositoryImpl.appearanceConfig : Flow<AppAppearanceConfig>
              └─> ObserveAppearanceConfigUseCase()
                    ├──> MainActivityViewModel.uiState : StateFlow<MainActivityUiState>
                    │      └─> MainActivity -> ZyroTheme(darkTheme, dynamicColor)
                    └──> SettingsViewModel.uiState : StateFlow<SettingsUiState>
                           └─> SettingsScreen

User Interaction (ThemeMode / Dynamic Color toggle)
  └─> SettingsScreen emits SettingsUiEvent
        └─> SettingsViewModel.onEvent(...)
              └─> UpdateThemeModeUseCase / UpdateDynamicColorUseCase
                    └─> AppearanceRepository -> DataStoreAppearancePreferencesDataSource.edit(...)
```

Preferences updates automatically propagate reactively to both `SettingsScreen` and `MainActivity`'s root `ZyroTheme`.
