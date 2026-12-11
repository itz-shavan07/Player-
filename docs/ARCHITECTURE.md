# Architecture

## Phase 1 application shape

```
Compose UI
  ├── Home / Library / Search / Playlists / Settings
  ├── Mini player and Now Playing
  └── ViewModels (StateFlow UI state)
          |
       Domain
  ├── Observe local tracks
  ├── Search tracks
  ├── Queue / playlist operations
  └── Playback commands
          |
       Data
  ├── MediaStore audio source
  ├── Room database (playlists, favorites, history)
  └── Repository implementations
          |
       Playback
  └── Media3 ExoPlayer + MediaSessionService
```

## Data ownership
- Device audio remains in its original location and is indexed through MediaStore.
- Room stores app-owned metadata and relationships only.
- MediaStore IDs are treated as external identifiers and revalidated when reading.
- User-selected SAF URIs must retain persistable permissions when the platform permits it.

## Playback lifecycle
A MediaSessionService owns ExoPlayer. UI surfaces connect through a MediaController and observe playback state. Playback must continue when the activity is backgrounded. Notification, lock-screen and headset controls are provided through the media session.

## Permissions
Request only the media permission required by the Android API level and only when the user invokes library access. Explain the purpose in context. Handle denial and revocation gracefully. Avoid legacy broad storage access.

## Future phases
Phase 2 introduces provider-specific interfaces; each provider must be authorized, documented and compliant with terms. Phase 3 adds user-imported/licensed lyrics, LRC parsing and synchronization. Neither phase is part of the Phase 1 dependency graph.
