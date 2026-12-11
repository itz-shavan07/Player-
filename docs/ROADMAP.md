# Roadmap

## Phase 1 — Local Music Player
- [x] Repository and architecture baseline
- [x] DUO-Tube reference audit and design direction
- [x] Theme / motion foundation
- [ ] MediaStore scan and permission flow
- [ ] Room entities / DAOs for playlists, favorites and history
- [ ] Media3 service, MediaSession and controller
- [ ] Home, songs, artists, albums and folders
- [x] Home search placement and live local filtering
- [x] Queue drag-reorder interaction (device QA pending)
- [x] Playback speed control and local persistence
- [ ] Search, playlists and favorites end-to-end QA
- [x] Mini player expansion transition and Now Playing motion pass (device QA pending)
- [ ] Notification and lock-screen controls end-to-end QA
- [x] Adjustable app text scale and artwork loading/cross-fade improvements (device QA pending)
- [ ] Empty/error/loading states and accessibility audit
- [ ] Unit tests, device QA and performance pass

## Phase 2 — Online Music
- [ ] Authorized provider capability and terms review
- [ ] Search/playback through official or authorized APIs
- [ ] Metadata and artwork caching

## Phase 3 — Lyrics
- [ ] Import/paste user-provided or licensed lyrics
- [ ] LRC parser/editor
- [ ] Line synchronization and manual timing adjustment
- [ ] Optional AI-assisted timestamp alignment
- [ ] Songbook / PDF export for content the user is entitled to use


## Current UI iteration
The premium interaction/layout pass is on branch `feature/premium-interaction-layout`. Implementation is not considered complete until the Android CI build passes and the app is exercised on a physical Android 15 device. See `docs/UX_INTERACTION_SPEC.md` for the scope and test checklist.
