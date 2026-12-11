# Lyrics and Audio Controls Reference

- `LrcParser.kt.txt`: LRC parsing and active-line lookup.
- `AudioControlsSheet.kt.txt`: playback-speed and sleep-timer UI prototype.
- `LyricsVaultApp.kt.txt`: app navigation and overlay composition prototype.
- `LrcParserTest.kt.txt`: supplied tests for synchronized lyrics, plain text, and active-line lookup. The identical test block supplied twice was stored once.

All Kotlin examples are kept with a `.kt.txt` suffix under `docs/reference`, so Gradle does not compile them as application source.

## Integration notes

1. Inspect the current app navigation, lyrics data model, and playback screen before integrating to avoid duplicate types or incompatible APIs.
2. Treat `LyricsVaultApp.kt.txt` as a reference composition only. Its `TrackUiModel`, `NavDestination`, screen signatures, and theme APIs may differ from production.
3. Expand parser tests for fractional timestamp lengths, multiple timestamps on one line, empty input, sorting, and active-line boundaries.
4. Validate malformed timestamps and decide how metadata tags and mixed synchronized/plain lines should be handled.
5. Connect the sleep timer to the playback service lifecycle, including cancellation and replacement behavior.
6. Adapt UI examples to the app's actual theme, navigation, and press-interaction APIs.

No production source files were changed by these reference-only additions.
