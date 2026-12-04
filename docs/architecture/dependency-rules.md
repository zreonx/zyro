# Dependency Rules

1. **Acyclic Graph**: No circular module dependencies are permitted.
2. **Feature Isolation**: Feature modules (`:feature:*`) must never depend on one another. Cross-screen navigation happens via callbacks exposed to `:app`'s `ZyroNavHost`.
3. **Domain Purity**: `:domain:*` modules use `zyro.jvm.library` and depend only on `:core:model`, `kotlinx-coroutines-core`, and `javax.inject`. They must never depend on Android framework classes, Room, or DataStore.
4. **Data Inversion**: `:data:*` modules depend on `:domain:*` and `:core:*` infrastructure modules (`:core:datastore`), and are bound into the Hilt graph via `@Binds` in `SingletonComponent`. `:app` provides the `:data:*` implementations at link time so features never see `:data:*` directly.
5. **UI Isolation**: Compose screens receive immutable `@Immutable` state and emit sealed `UiEvent` actions to their `ViewModel`.
