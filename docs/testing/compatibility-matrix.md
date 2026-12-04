# Device Compatibility Matrix

| Feature / Scenario | Implementation Basis | Verification Status | Notes / Limitations |
|---|---|---|---|
| Android 8.0–15+ (`minSdk 26`, `targetSdk 35`) | Compile-verified & permission-branched (`READ_MEDIA_VIDEO` vs `READ_EXTERNAL_STORAGE`) | Compiled (`assembleDebug`, `assembleRelease`, `lintDebug`) | Runtime device matrix execution pending attached emulator/hardware |
| Hardware Video Decoding + Fallback | `DefaultRenderersFactory.setEnableDecoderFallback(true)` | Code-verified (`:playback:session`) | Codec support (HEVC/AV1/HDR) depends on device MediaCodec hardware/platform decoders; FFmpeg intentionally excluded |
| Background Video/Audio & Notifications | `ZyroPlaybackService` (`MediaSessionService`, `mediaPlayback` FGS, `WAKE_MODE_LOCAL`) | Code-verified (`:playback:session`, `:playback:implementation`) | Requires runtime `POST_NOTIFICATIONS` grant on Android 13+ for visible shade notification |
| Audio Focus & Headset Disconnect | `setAudioAttributes(..., handleAudioFocus = true)` & `setHandleAudioBecomingNoisy(true)` | Code-verified | Handled natively by Media3 ExoPlayer |
| Picture-in-Picture | `supportsPictureInPicture="true"`, `PictureInPictureParams`, `onPictureInPictureModeChanged` | Compiled (`:app`) | Requires Android 8.0+ (API 26+, satisfied by `minSdk = 26`) |
| Embedded & External Subtitles | Media3 `C.TRACK_TYPE_TEXT` + `SubtitleConfiguration` (`.srt`, `.vtt`, `.ass`/`.ssa`, `.ttml`) | Unit-tested (`Media3TrackMapperTest`) | Styled ASS/SSA karaoke/positioning renders plain cue text in Compose `SubtitleOverlay` |
| Missing / Corrupted Media & Revoked Permissions | `Media3ErrorMapper` + `MediaStoreVideoScanner` / `SafFolderScanner` permission guards | Unit-tested (`Media3ErrorMapperTest`) | Marks inaccessible rows `is_accessible = 0` without crashing |
| Offline-Only Operation | Zero `INTERNET` permission in merged manifest | Verified via manifest inspection | Works 100% in Airplane Mode |
