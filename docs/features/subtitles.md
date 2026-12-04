# Feature: Audio & Subtitles (Phase 3)

## Audio Tracks

- Inspects `Tracks` (`C.TRACK_TYPE_AUDIO`) via `Media3TrackMapper`.
- Displays language and channel metadata in `AudioTrackSheet` and applies `TrackSelectionOverride` via `MediaController`.
- Supports Audio-Only Mode (`C.TRACK_TYPE_VIDEO` disabled) and background audio playback via `ZyroPlaybackService`.

## Subtitles

- Supports embedded subtitle tracks (`C.TRACK_TYPE_TEXT`) and external subtitle attachment via `OpenDocument` (`.srt` / `application/x-subrip`, `.vtt` / `text/vtt`, `.ass`/`.ssa` / `text/x-ssa`, `.ttml`).
- Renders cues in Compose via `SubtitleOverlay` using persisted `SubtitleStylePreferences` (font size, text color, background opacity, outline shadow, bottom offset).
- Exposes subtitle enable/disable toggle and per-session sync offset (`-5,000 ms` to `+5,000 ms`).
- **Format Support Note:** Only formats supported by AndroidX Media3 `1.7.1` extractors/decoders on the target device are supported; unsupported formats fail gracefully without crashing.
