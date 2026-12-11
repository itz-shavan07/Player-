# Obsidian Glass — UI Code Reference

This folder preserves the Kotlin snippets supplied for the Lyrics Vault Obsidian Glass design direction.

## Important integration note

These files are reference/prototype source, not active application source. They intentionally live under `docs/`, so Gradle does not compile them.

The current app on `main` uses a consolidated `ui/LyricsVaultApp.kt`, the existing `VaultAppearance` / `VaultPalette` / `VaultThemeMode` theme API, `ui/motion/Motion.kt`, and `FloatingNavigationBar.kt`. The supplied prototype uses a separate `ui.screens` package, `TrackUiModel`, `MotionLevel`, `NavDestination`, and a new `LyricsVaultTheme` API. Copying these snippets directly into production source would create duplicate APIs and leave some screens disconnected from the existing Media3 state and navigation.

## Contents

- `Colors.kt.txt` — Obsidian Glass and Daylight Frost color tokens.
- `Typography.kt.txt` — typography scale supplied with the prototype.
- `Motion.kt.txt` — motion levels, spring specs, and press feedback.
- `Theme.kt.txt` — Material 3 theme and extended color provider.
- `FloatingGlassSurface.kt.txt` — reusable floating glass surface.
- `FloatingNavDock.kt.txt` — floating navigation dock.
- `HomeScreen.kt.txt` — Home screen prototype supplied as an attachment.
- `VaultScreen.kt.txt` — local music library screen prototype.
- `SettingsScreen.kt.txt` — appearance, motion, and library settings prototype.

## Before production integration

1. Map `TrackUiModel` to the app's existing `Track` model.
2. Connect each screen to the existing Media3 player, favorites, playlists, and appearance state.
3. Reconcile the prototype theme API with `VaultAppearance` and `LyricsVaultTheme`.
4. Merge navigation into the existing `VaultDestination` flow.
5. Add Plus Jakarta Sans and Inter font resources before claiming those fonts are active.
6. Run Gradle unit tests and `assembleDebug`; then perform Android 15 device QA.

No existing production files were overwritten by this reference upload.
