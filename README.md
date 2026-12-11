# Lyrics Vault

A local-first Android music player with a lyrics-focused experience.

**Current milestone:** Phase 1 — Local Music Player. Online music providers, lyrics acquisition, synchronization and AI assistance are intentionally deferred until the local player is stable.

## Product principles
- Local audio playback works without an account or backend.
- Audio access is user-granted through Android MediaStore / Storage Access Framework.
- Background playback is owned by AndroidX Media3 with a media session and notification controls.
- Room (SQLite) stores app-owned library metadata, playlists and preferences; the device remains the source of truth for audio files.
- Network features must use authorized provider APIs and respect their terms. The app will not implement unauthorized media ripping.
- Lyrics are user-provided, owned, public-domain or properly licensed. The app does not bundle copyrighted song lyrics.

## Repository status
The repository is being scaffolded. The initial code is a development baseline, not a production release. Build and device validation are required before calling any milestone complete.

## Technology
- Kotlin
- Jetpack Compose + Material 3
- AndroidX Media3
- Room
- Coroutines / Flow
- Gradle version catalog

## Build
Open the project in the latest stable Android Studio with Android SDK installed, allow Gradle sync, then run the `app` configuration on an Android device or emulator.

## Roadmap
1. Local player: media discovery, library, search, queue, playlists, favorites, recent history, background playback and media controls.
2. Online music: supported provider integrations and metadata.
3. Lyrics: import/edit, LRC timing, synchronized display, optional AI-assisted alignment and songbook export.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/ROADMAP.md](docs/ROADMAP.md) and [CONTRIBUTING.md](CONTRIBUTING.md).
