# Feature: Playlists & History (Phase 4)

## Playlists

- Room-backed `PlaylistEntity` and `PlaylistItemEntity` with cascade delete and unique `(playlist_id, media_id)` indexing.
- Supports creating, renaming, deleting playlists, adding single or multi-selected items from Home, reordering items (`MovePlaylistItemUseCase`), removing items, and playing full playlists from any index.

## Playback History

- Recorded automatically in `PlaybackHistoryEntity` when playback begins on an item (`playCount` + `lastPlayedAtEpochMs`).
- Viewable and clearable from Home's History sheet (`ClearHistoryUseCase`).
