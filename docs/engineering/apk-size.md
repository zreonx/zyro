# APK Size Baseline

## Targets

| Distribution | Target |
|---|---:|
| Optimized device-specific APK | Under 20 MB |
| Universal APK | Under 30 MB |

## Phase 0 Baseline Measurement

- **Build variant:** `release` (`isMinifyEnabled = true`, `isShrinkResources = true`)
- **Measured Release APK (`app/build/outputs/apk/release/app-release-unsigned.apk`):** `1,211,502 bytes` (**1.16 MB**)
- **Measured Debug APK (`app/build/outputs/apk/debug/app-debug.apk`):** `11,795,012 bytes` (**11.25 MB**)
- **Measured Debug AndroidTest APK (`app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`):** `1,027,071 bytes` (**0.98 MB**)
- **Notes:** Phase 0 includes Jetpack Compose, Navigation Compose, Hilt, and Preferences DataStore with custom stroked vector icons (`ZyroIcons`) and pure-Compose XML window themes.

## Phase 1 Baseline Measurement (Media3 Playback Engine)

- **Build variant:** `release` (`isMinifyEnabled = true`, `isShrinkResources = true`)
- **Measured Release APK (`app/build/outputs/apk/release/app-release-unsigned.apk`):** `2,218,279 bytes` (**2.12 MB**, `+0.96 MB` vs Phase 0)
- **Measured Debug APK (`app/build/outputs/apk/debug/app-debug.apk`):** `15,238,417 bytes` (**14.53 MB**)
- **Measured Debug AndroidTest APK (`app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`):** `1,033,459 bytes` (**0.99 MB**)
- **Notes:** Includes `media3-exoplayer`, `media3-session`, and `media3-common` (`1.7.1`) without `media3-ui` or bundled FFmpeg native `.so` libraries.

## Phase 5 Baseline Measurement (v1.0.0 Release)

- **Build variant:** `release` (`isMinifyEnabled = true`, `isShrinkResources = true`, `versionCode = 2`, `versionName = "1.0.0"`)
- **Measured Release APK (`app/build/outputs/apk/release/app-release-unsigned.apk`):** `2,570,462 bytes` (**2.45 MB**, `+0.33 MB` vs Phase 1, `+1.29 MB` vs Phase 0 — well under `< 20 MB` target)
- **Measured Debug APK (`app/build/outputs/apk/debug/app-debug.apk`):** `15,936,686 bytes` (**15.20 MB**)
- **Measured Debug AndroidTest APK (`app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`):** `1,037,863 bytes` (**0.99 MB**)
- **Native `.so` audit:** Contains only AndroidX `libandroidx.graphics.path.so` (`7–11 KB/ABI`) and `libdatastore_shared_counter.so` (`4–7 KB/ABI`) across `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`; zero FFmpeg native libraries.
- **Merged release manifest privacy audit:** Declares `READ_MEDIA_VIDEO`, `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`), `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK`, `POST_NOTIFICATIONS`, `ACCESS_NETWORK_STATE` (transitive from Media3), and `com.zyro.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; **zero `INTERNET`** and **zero `MANAGE_EXTERNAL_STORAGE`**.

## v1.1.0 Release Measurement (Design System & Cinema Player Polish)

- **Build variant:** `release` (`isMinifyEnabled = true`, `isShrinkResources = true`, `versionCode = 3`, `versionName = "1.1.0"`)
- **Measured Release APK (`app/build/outputs/apk/release/app-release-unsigned.apk`):** `2,600,302 bytes` (**2.48 MB**, `+0.03 MB` vs v1.0.0, `+1.32 MB` vs Phase 0 — well under `< 20 MB` target)
- **Measured Debug APK (`app/build/outputs/apk/debug/app-debug.apk`):** `16,020,208 bytes` (**15.28 MB**)
- **Measured Debug AndroidTest APK (`app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`):** `1,037,863 bytes` (**0.99 MB**)
- **Notes:** Redesigns the adaptive & Android 13+ monochrome Z-Play launcher icon, adds `ZyroBrandMark`, `ZyroMotion`, `ZyroDimens`, `ZyroModalBottomSheet`, `ZyroControls`, `CinemaTimelineScrubber`, frosted HUD meters, and full-app minimalist screen polish with **zero new external dependencies**.

## v2.0.0 Release Measurement (All-Format Pro Engine & XPlayer UI)

- **Build variant:** `release` (`isMinifyEnabled = true`, `isShrinkResources = true`, `versionCode = 5`, `versionName = "2.0.0"`)
- **Measured Release APK (`app/build/outputs/apk/release/app-release-unsigned.apk`):** `26,530,875 bytes` (**25.30 MB**, within `< 30 MB` Universal APK target)
- **Measured Debug APK (`app/build/outputs/apk/debug/app-debug.apk`):** `40,065,376 bytes` (**38.21 MB**)
- **Measured Debug AndroidTest APK (`app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk`):** `1,036,267 bytes` (**0.99 MB**)
- **Native `.so` audit:** Bundles NextLib FFmpeg Media3 libraries (`libavcodec.so`, `libavutil.so`, `libmedia3ext.so`, `libswresample.so`, `libswscale.so`) alongside AndroidX (`libandroidx.graphics.path.so`, `libdatastore_shared_counter.so`) across `arm64-v8a`, `armeabi-v7a`, `x86`, and `x86_64`.
- **Merged release manifest privacy audit:** Declares `READ_MEDIA_VIDEO`, `READ_EXTERNAL_STORAGE` (`maxSdkVersion="32"`), `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK`, `POST_NOTIFICATIONS`, `ACCESS_NETWORK_STATE`, and `com.zyro.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`; **zero `INTERNET`** and **zero `MANAGE_EXTERNAL_STORAGE`**.
