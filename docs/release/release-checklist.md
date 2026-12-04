# Release Checklist (Phase 5)

1. Verify `app/build.gradle.kts` release flags (`isMinifyEnabled = true`, `isShrinkResources = true`).
2. Verify `app/proguard-rules.pro` preserves Navigation Compose routes and Room entities/database.
3. Run all JVM unit tests: `.\gradlew.bat testDebugUnitTest :core:model:test :domain:settings:test :domain:media:test :playback:api:test`.
4. Compile instrumentation tests: `.\gradlew.bat assembleDebugAndroidTest`.
5. Run static analysis: `.\gradlew.bat lintDebug detekt`.
6. Build release APK (`.\gradlew.bat assembleRelease`) and record APK size in [apk-size.md](file:///D:/Projects/zyro/docs/engineering/apk-size.md).
7. Inspect merged release `AndroidManifest.xml` to confirm zero `INTERNET` and zero `MANAGE_EXTERNAL_STORAGE` permissions.
8. Inspect release APK zip entries for unexpected `.so` native libraries.
9. Run physical device / emulator smoke test covering local playback, background play, PiP, SAF folders, and theme switching before signing for distribution.
