# Coding Standards

- Follow official Kotlin coding conventions (`kotlin.code.style=official`).
- Keep functions small, focused, and free of wildcard imports.
- Expose immutable `@Immutable` UI state from `ViewModel` via `StateFlow` (`SharingStarted.WhileSubscribed(5_000)`).
- Dispatch user actions through sealed `UiEvent` interfaces rather than exposing mutable state setters to Composables.
- Keep business logic out of Composables and database/DataStore/player details out of `:domain:*` and `:feature:*` UI layers.
- Enforce rules via Android Lint (`abortOnError = true`, `checkDependencies = true`) and Detekt (`config/detekt/detekt.yml`, `maxIssues = 0`).
