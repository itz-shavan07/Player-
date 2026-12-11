# Obsidian Glass — Player UI References

These player components were supplied as Kotlin snippets and are preserved here as reference source files. The `.kt.txt` suffix keeps them outside the Android Gradle source set until they are adapted and integrated.

## Files

- `FloatingMiniPlayer.kt.txt` — compact player card with play/pause, next and progress.
- `WaveformProgressBar.kt.txt` — animated waveform seek bar.
- `NowPlayingScreen.kt.txt` — expanded player screen with transport controls, favorite, lyrics and queue actions.
- `UpNextQueueSheet.kt.txt` — queue list with move-up, move-down and remove callbacks.

## Integration requirements

The snippets depend on the reference design system under `docs/reference/obsidian-glass/` and on `TrackUiModel` from the reference Home screen. The production app currently uses `data.local.Track`, `VaultAppearance`, `ui.motion.vaultPressable`, and the existing Media3 `MediaController` in `LyricsVaultApp.kt`.

Before placing any of these files under `app/src/main`:
1. Adapt `TrackUiModel` to the existing `Track` model or provide a deliberate UI mapper.
2. Replace the prototype `bounceClick`, `LocalMotionLevel`, `MotionLevel`, `LocalObsidianColors`, and `ObsidianMotion` references with the repository's actual motion/theme APIs or formally integrate those APIs.
3. Connect callbacks to the existing Media3 player, queue, favorites and lyrics state. The lyrics action currently needs a real lyrics screen/data flow.
4. Use the existing artwork loader rather than leaving the music-note placeholder if actual album art is required.
5. Add tests for seek fractions, queue reorder bounds and state mapping.
6. Run CI and verify playback interactions on an Android 15 device.

These files are references only; no production playback code has been replaced.
