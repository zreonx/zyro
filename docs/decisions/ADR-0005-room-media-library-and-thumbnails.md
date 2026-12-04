# ADR-0005: Room Media Library and Bounded Thumbnail Cache

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

ZYRO needs fast offline indexing across both MediaStore and Storage Access Framework (SAF) folders, persistent playback progress, playlists, history, favorites, and hidden-item tracking without pulling heavy image-loading frameworks or exceeding memory limits on low-end devices.

## Decision

- Use Room `2.7.1` (`:core:database`) with KSP schema export (`exportSchema = true`) and explicit `@Transaction` sync operations (`replaceSourceSnapshot`) that avoid SQLite's 999 bind-parameter limit.
- Implement `VideoThumbnailManager` (`:core:media`) directly with Android's `LruCache` (capped at `min(maxMemory / 8, 24 MB)`), SHA-256 keyed JPEG disk cache (`32 MB` cap), `ContentResolver.loadThumbnail` (API 29+) + `MediaMetadataRetriever` fallback, and `ConcurrentHashMap` in-flight deduplication instead of adding Coil.

## Consequences

- Keeps APK size minimal with zero extra image-loading dependencies.
- Preserves playback progress and favorites even when media access is temporarily revoked (`is_accessible = 0`).
- Requires explicit Room migrations for any future `ZyroDatabase` schema version increment beyond `1`.
