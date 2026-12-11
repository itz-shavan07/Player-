# Architecture decisions

## ADR-001: Local-first Phase 1
**Decision:** Build the local player before online integrations or lyrics features.

**Reason:** Establish reliable device-library access and background playback first. It reduces provider/API uncertainty and keeps the first milestone usable offline.

## ADR-002: Media3 owns playback
**Decision:** Use AndroidX Media3 ExoPlayer and MediaSessionService.

**Reason:** Standard Android playback lifecycle, notification/lock-screen integration and media-button support.

## ADR-003: Room for app-owned metadata
**Decision:** Use Room/SQLite for playlists, favorites and history; MediaStore remains the source of truth for device audio.

**Reason:** Avoid duplicating large audio files or treating a stale app database as the audio source.

## ADR-004: Compose UI
**Decision:** Jetpack Compose + Material 3 with a restrained cinematic visual system.

**Reason:** Declarative UI, consistent state handling and maintainable design tokens.
