# Dependency Policy

1. **Centralized Version Catalog**: All versions and coordinates live in `gradle/libs.versions.toml`.
2. **APK Size Discipline**:
   - Do not add `material-icons-extended`; define custom stroked vector icons in `core:designsystem` (`ZyroIcons`).
   - Do not add XML Material Components (`com.google.android.material:material`) while the UI is 100% Jetpack Compose; inherit `android:Theme.Material*.NoActionBar` in XML window themes.
   - Do not add network clients, analytics SDKs, or FFmpeg bundles.
3. **Justified Additions**: Every new library must map to an active roadmap phase and be checked for transitive native `.so` libraries and R8 compatibility.
