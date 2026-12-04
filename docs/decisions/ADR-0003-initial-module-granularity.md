# ADR-0003: Initial Module Granularity

- **Status:** Accepted
- **Date:** 2026-12-01

## Context

`instructions.md` proposes a 25+ module layout covering media discovery, playback, subtitles, playlists, history, and privacy vault. Creating empty modules in Phase 0 adds Gradle configuration overhead with no architectural value.

## Decision

Create only modules with active Phase 0 code (`app`, `core:model`, `core:common`, `core:datastore`, `core:designsystem`, `core:navigation`, `core:testing`, `domain:settings`, `data:settings`, `feature:home`, `feature:folders`, `feature:playlists`, `feature:settings`) and centralize shared build configuration in `build-logic:convention`.

## Consequences

- Every Gradle module compiles real production code and/or tests in Phase 0.
- Playback (`playback:*`), database (`core:database`), media (`core:media`, `domain:media`, `data:media`), and player UI (`feature:player`) modules will be introduced incrementally when Phases 1–4 begin.
