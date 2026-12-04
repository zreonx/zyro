# ADR-0002: Phase 0 Tech Stack and Dependency Versions

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

ZYRO requires a stable, lightweight, maintainable Kotlin + Jetpack Compose Android stack compatible with Gradle 8.10.2, Java 17 bytecode targets, and Android SDK 35.

## Decision

Standardize the Phase 0 version catalog (`gradle/libs.versions.toml`) on:

- **Gradle:** 8.10.2
- **Android Gradle Plugin:** 8.7.3 (`compileSdk = 35`, `targetSdk = 35`, `minSdk = 26`)
- **Kotlin / Compose Compiler:** 2.1.20
- **KSP:** 2.1.20-2.0.1
- **Hilt:** 2.56.2 (via KSP)
- **Compose BOM:** 2025.06.00
- **Navigation Compose:** 2.8.9 (type-safe routes via `kotlinx-serialization-json` 1.8.1)
- **Preferences DataStore:** 1.1.7
- **Detekt:** 1.23.8
- **Testing:** JUnit 4.13.2, MockK 1.14.2, Kotlinx Coroutines Test 1.10.2

## Consequences

- KSP replaces KAPT for Hilt annotation processing, avoiding KAPT stubs and improving build speed.
- Java source/target compatibility and Kotlin `jvmTarget` are pinned to `17` without forcing a Gradle `jvmToolchain` download so the host JDK 19 compiles cleanly.
- Media3, Room, and Coil are intentionally omitted until Phases 1–2.
