# Playback Architecture

ZYRO separates playback contracts, Media3 service lifecycle, MediaController orchestration, and Compose UI across four focused modules:

```text
feature:player (Compose UI + PlayerViewModel)
  ├── playback:api (PlaybackController, PlaybackState, PlaybackStateMachine)
  └── core:common (VideoSurfaceBinder, TimeFormatter)

playback:implementation (Media3PlaybackController)
  ├── playback:api
  ├── playback:session (ZyroPlaybackService : MediaSessionService + ExoPlayer)
  └── core:common
```

## Key Design Decisions

1. **Service-Owned Player:** `ZyroPlaybackService` (`MediaSessionService`) owns the single `ExoPlayer` and `MediaSession` instance so playback survives screen navigation, Activity recreation, and background transitions.
2. **Surface Binding Abstraction:** `VideoSurfaceBinder` decouples `SurfaceView` attachment/detachment in `feature:player` from `Media3PlaybackController`, clearing stale surface references on `ON_STOP` or screen exit.
3. **Background Play Toggle:** When `isBackgroundPlaybackEnabled` is `true` (default), leaving `PlayerScreen` detaches the video surface while keeping audio/media playback active via the foreground `MediaSessionService` and Mini Playback Bar. When `false`, leaving the player surface pauses playback cleanly.
4. **Deterministic State Machine:** `PlaybackStateMachine.resolveStatus` maps engine lifecycle signals into explicit `PlaybackStatus` values (`IDLE`, `INITIALIZING`, `LOADING`, `READY`, `PLAYING`, `PAUSED`, `BUFFERING`, `ENDED`, `ERROR`, `RELEASED`).
