# Feature: Media Library (Phase 2)

## Discovery & Persistence

- **MediaStore Discovery:** `MediaStoreVideoScanner` queries `MediaStore.Video.Media.EXTERNAL_CONTENT_URI` on `Dispatchers.IO`, indexing stable content URIs (`ContentUris.withAppendedId`), duration, resolution, size, MIME type, and bucket folders.
- **Storage Access Framework (SAF):** `SafFolderScanner` scans user-selected directory trees (`OpenDocumentTree`) with persistable read permissions and `MediaMetadataRetriever` metadata extraction.
- **Room Database:** `ZyroDatabase` persists `MediaItemEntity`, `MediaFolderEntity`, `PlaybackProgressEntity`, `FavoriteEntity`, and `PlaybackHistoryEntity`. Missing or revoked items are marked `is_accessible = 0` inside atomic `@Transaction` updates while retaining user history/progress.
- **Thumbnails:** `VideoThumbnailManager` implements bounded memory `LruCache` (capped at `min(maxMemory / 8, 24 MB)`), JPEG disk cache (32 MB pruning), and in-flight deduplication via `ConcurrentHashMap`.

## Library UX

- Home screen provides Continue Watching rail, Recently Played history sheet, live offline search, filters (`All`, `Favorites`, `Unwatched`, `In Progress`), sorting (`Title`, `Date Added`, `Duration`, `Size` asc/desc), List/Grid toggle, Media Details sheet, and Multi-selection batch actions.
- Folders tab lists MediaStore buckets and user-added SAF folders with direct folder-queue playback.
