# Module Boundaries

| Module | Plugin | Responsibility | Prohibited Dependencies |
|---|---|---|---|
| `:core:model` | `zyro.jvm.library` | Pure domain/app value types | Android SDK, Hilt, Compose, DataStore, Room, Media3 |
| `:core:common` | `zyro.android.library`, `zyro.android.hilt` | Dispatchers, binders, formatters, permission helpers | Compose, DataStore, Room, Features, Media3 |
| `:core:database` | `zyro.android.library`, `zyro.android.hilt` | Room entities, DAOs, `ZyroDatabase` | Compose, Features, Domain, Media3 |
| `:core:datastore` | `zyro.android.library`, `zyro.android.hilt` | Preferences DataStore persistence | Compose, Features, Domain, Media3 |
| `:core:designsystem` | `zyro.android.library`, `zyro.android.compose` | Tokens, `ZyroTheme`, icons, components | Domain, Data, Features, Navigation, Media3 |
| `:core:media` | `zyro.android.library`, `zyro.android.hilt` | MediaStore/SAF scanners & thumbnail manager | Compose, Features, Room, Media3 |
| `:core:navigation` | `zyro.android.library` | Route contracts & top-level destinations | Compose UI, ViewModels, Data, Media3 |
| `:core:testing` | `zyro.jvm.library` | Test dispatcher rules & test libs | Production app/feature code |
| `:domain:*` | `zyro.jvm.library` | Repository contracts, sort/filter engine & use cases | Android SDK, DataStore, Room, Compose, Media3 |
| `:data:*` | `zyro.android.library`, `zyro.android.hilt` | Implements `:domain:*` via Room/DataStore/scanners | Compose, Features |
| `:playback:api` | `zyro.jvm.library` | Engine-agnostic playback contracts & state machine | Android SDK, Media3, Compose |
| `:playback:session` | `zyro.android.library`, `zyro.android.hilt` | `MediaSessionService` & `ExoPlayer` ownership | Features, `:app` |
| `:playback:implementation` | `zyro.android.library`, `zyro.android.hilt` | `Media3PlaybackController`, track/error mappers | Features, Compose |
| `:feature:*` | `zyro.android.feature` | Screen UI, ViewModel, Feature nav | `:data:*`, `:core:database`, `:core:datastore`, `:core:media`, `:playback:implementation`, `:playback:session`, other features |
| `:app` | `zyro.android.application` | Wires `:feature:*`, `:data:*`, `:domain:*`, `:playback:*`, PiP | Direct ExoPlayer/Room/DataStore access in UI |
