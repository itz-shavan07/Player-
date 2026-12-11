# DUO-Tube reference audit — Lyrics Vault

Audit basis: inspected DUO-Tube default branch `main` source tree and selected Kotlin/Gradle source files on 11 December 2026. This is a source-level architectural/reference audit, not a complete build, runtime, security or dependency-license audit.

Reference repository: https://github.com/itz-shavan07/DUO-Tube

## Findings worth adapting

### Design system
- `core/designsystem/.../Theme.kt`: configurable light/dark palettes, seven named accent families (Mint, Ocean, Violet, Sunset, Rose, Lime, Gold), AMOLED black mode, optional Android wallpaper-derived colors, Plus Jakarta Sans typography, Material 3 shapes and accent-aware ripple.
- `Motion.kt`: consistent spring-based press feedback, haptic feedback and shimmer skeletons. Motion values are drawn with graphics-layer/draw-phase reads where practical.
- `Transitions.kt`: emphasized easing and short screen transitions; tab changes keep movement primarily in the navigation dock to avoid expensive full-screen animation.
- `Components.kt`: reusable icon button/top-bar/card patterns and touch-target conventions.
- `FloatingNavBar.kt`: custom floating capsule dock with selected-tab spring expansion, gradient pill, label reveal, haptics and semantic tab role.
- `MusicPlayerScreen.kt`: artwork-led player, background artwork tint/blur, adaptive artwork sizing, gesture-aware seek bar, morphing play control, queue sheet, swipe-to-change track and player-state collection.

### Playback and platform architecture
- `core/media/PlaybackService.kt` + `PlayerController.kt`: single service-owned ExoPlayer with MediaSession, controller facade, StateFlow playback state, queue, seek, repeat/shuffle, speed, media metadata, history/resume and sleep timer patterns.
- `feature/player/MusicPlayerScreen.kt`: UI consumes controller state with lifecycle-aware flow collection; playback logic is not owned by the Composable.
- Media3 is already pinned to 1.11.1 in DUO-Tube's version catalog; this is a useful baseline, but Lyrics Vault must validate its own dependency graph independently.

### Project engineering
- Multi-module boundaries (`core/*`, `feature/*`), convention plugins, version catalog, KSP/Room, Koin DI and GitHub Actions are useful architectural examples.
- CI separates build and unit tests, has timeouts and uploads test reports on failure. Reuse the practices, not blindly copy the whole workflow (DUO uses Gradle wrapper v9 and Java 21 in CI, while Lyrics Vault's Gradle setup needs alignment first).

## Important separation / do not copy wholesale
DUO-Tube is a GPL-3.0 project. Copying/deriving substantial source code into Lyrics Vault can trigger GPL-3.0 obligations for a combined/derived distribution. This audit therefore uses it as a reference and does not copy source files. Before any code reuse, review individual file headers, bundled assets/fonts and third-party dependency licenses and decide the intended distribution model.
- Do not bring across YouTube extraction, yt-dlp, downloader, URL scraping, browser or video-specific systems into the local music player.
- The PiP code shown is for video. Lyrics Vault's Phase 1 needs audio background playback and Android media notification/lock-screen controls, not a video floating window.
- DUO's floating nav dock and Compose design patterns are implementation references, but require adaptation to Lyrics Vault's information architecture and lyric/player workflow.

## Defects / audit cautions
- The app module manifest enables cleartext traffic and includes broad web/download-related capabilities; these are not appropriate defaults for a privacy-first local music player.
- DUO's player/service is sophisticated and has extra decoder/network/preloader logic; do not assume all of it is necessary or safe for local audio.
- The repository uses a project-specific convention-plugin build and multiple modules. Copying only app/build.gradle.kts or only the top-level Gradle files will not form a buildable project.
- The source-level review does not prove that CI currently passes or that each dependency is vulnerability-free. Need inspect current workflow results and dependency advisory data before production adoption.

## Lyrics Vault implementation direction
1. Keep Lyrics Vault's own package, local-first data model and module boundaries.
2. Implement a single Media3 PlaybackService + MediaSessionController interface for local tracks.
3. Implement Track/Queue/Playlist/Library repositories; Room persists user-owned playlists, favorites and play history, while MediaStore/SAF remains source of local audio files.
4. Build a dedicated design-system module: theme mode, AMOLED option, 10-12 named palettes, accent color studio, selectable fonts, icon style and motion settings.
5. Build motion primitives: pressable feedback, floating dock, navigation transitions, artwork transitions, shimmer placeholders and subtle floating quick actions.
6. Use album-art-derived background tints and controlled blur only on capable hardware; respect reduced-motion and low-performance settings.
7. Add typography assets only after license verification. A font may be chosen as the default and all bundled families must be attributed/retained as required.
8. Keep Phase 1 entirely local; defer online providers, lyrics data and AI calls to later phases.

## Design acceptance checklist
- Every major screen works in dark and light themes.
- Named palettes have tested foreground/background contrast.
- Font selector supports system fallback and Devanagari glyph coverage.
- Motion setting: Standard / Reduced / Off.
- Blur is progressive enhancement with a non-blurred fallback.
- Navigation dock supports accessibility semantics, large font scaling and touch targets.
- Player artwork, title and queue remain usable on small screens and in landscape.
- Animation and scrolling tested on low/mid-range hardware; avoid continuous GPU blur and unnecessary recomposition.
- No placeholder controls are presented as functional features.

## Sources
- DUO-Tube repository and inspected source files listed above.
- AndroidX Media3 release notes: https://developer.android.com/jetpack/androidx/releases/media3
- Compose animation performance guidance: https://developer.android.com/develop/ui/compose/animation/quick-guide
- Material 3 release notes: https://developer.android.com/jetpack/androidx/releases/compose-material3
