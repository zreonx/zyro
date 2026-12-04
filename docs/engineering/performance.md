# Performance Engineering

## Startup & Threading

- Room database and Media3 `MediaController` initialize lazily when accessed rather than blocking `Application.onCreate()`.
- All MediaStore queries, SAF directory traversals, Room writes, and thumbnail decoding run on `Dispatchers.IO`.

## Memory & Battery

- `VideoThumbnailManager` caps in-memory `LruCache` at `min(maxMemory / 8, 24 MB)` and disk cache at `32 MB` with LRU file eviction.
- `Media3PlaybackController` holds only a `WeakReference<SurfaceView>` and detaches on `ON_STOP` / screen exit to avoid Activity leaks.
- Position polling (`250 ms`) and progress saving (`5 s`) coroutines run **only** while `PlaybackStatus.PLAYING` and cancel immediately when paused, ended, or released.
- `PlayerGestureLayer` excludes `32 dp` edges for system gestures and separates tap, double-tap, long-press, pinch, and directional drag recognition without polling.
