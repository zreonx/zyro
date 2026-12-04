# Contributing to ZYRO

## Architectural Rules

1. **Maintain strict layer boundaries**: UI composables must never access DataStore, Room, or ExoPlayer directly.
2. **Offline-first & minimal permissions**: Do not add `android.permission.INTERNET` or analytics/telemetry SDKs.
3. **Keep modules lean**: Do not create empty placeholder modules or add dependencies without reviewing APK size impact (see [Dependency Policy](docs/engineering/dependency-policy.md)).
4. **Design system discipline**: Consume `ZyroTheme.colors`, `ZyroTheme.typography`, `ZyroTheme.spacing`, and `ZyroTheme.shapes` rather than hardcoding visual tokens in feature screens.

## Verification Checklist Before Committing

- Run unit tests: `.\gradlew.bat testDebugUnitTest :core:model:test :domain:settings:test`
- Run Android Lint: `.\gradlew.bat lintDebug`
- Run Detekt: `.\gradlew.bat detekt`
- Update relevant ADRs or architecture docs when module boundaries or dependencies change.
