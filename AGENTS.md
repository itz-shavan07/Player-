# Repository instructions for coding agents

## Product
Build Lyrics Vault, an Android-first, local-first music player. The repository is named Player-; the Android app display name is Lyrics Vault.

## Current scope
Implement Phase 1 only: local audio discovery, library browsing, search, queue/playlists/favorites/recently played, playback UI, background playback and Android media controls. Do not add online music providers, lyric scraping, AI APIs or backend services in Phase 1.

## Engineering rules
- Kotlin, Jetpack Compose, Material 3, AndroidX Media3, Room, Coroutines and Flow.
- Keep UI, domain, data and playback responsibilities separated.
- Use MediaStore for indexed device audio. Use the Storage Access Framework for user-selected folders/files where appropriate.
- Never request broad storage permissions when the platform picker or MediaStore permission model is sufficient.
- Use MediaSessionService for background playback. Keep the player/service lifecycle independent from composable lifecycles.
- Room stores app metadata; never copy audio files into the app database.
- Handle missing files, permission revocation, empty libraries, duplicate media IDs and malformed metadata.
- Use stable IDs and immutable UI state. Avoid blocking the main thread.
- Add tests for business logic and data mapping. Do not claim tests/builds passed unless executed.
- Respect licenses and provider terms. No unauthorized stream ripping or copyrighted lyric bundles.
- Follow accessibility: semantic labels, scalable text, adequate contrast, reduced-motion support and touch targets.
- Keep animations subtle and performance-aware on low/mid-range devices.

## UI direction
Premium cinematic dark foundation, restrained glass surfaces, warm metallic accent, album-art-led hierarchy, clean typography and fluid but optional motion. Do not sacrifice readability or battery life.

## Delivery
Before adding dependencies, verify current stable versions from official documentation. Keep dependency versions centralized in gradle/libs.versions.toml. Update README/docs when architecture or scope changes.
