# Lyrics and Audio Controls Reference

These files preserve the supplied Kotlin snippets as design/implementation references.

- `LrcParser.kt.txt`: parses timestamped LRC lyric lines and finds the active line for a playback position.
- `AudioControlsSheet.kt.txt`: Compose UI prototype for playback-speed selection and sleep-timer choices.

## Integration notes

These are intentionally stored as `.kt.txt` files under `docs/reference`, so Gradle does not compile them as application source. Before production integration:

1. Inspect the current lyrics data model and playback screen to avoid duplicate types or conflicting APIs.
2. Add tests for LRC timestamps (one-, two-, and three-digit fractions), multiple timestamps on one line, empty input, plain lyrics, sorting, and active-line boundaries.
3. Validate malformed timestamp values (for example seconds outside 00–59) and decide how metadata tags and mixed synchronized/plain lines should be handled.
4. Connect the sleep timer to the playback service lifecycle and ensure cancellation/replacement behavior is correct.
5. Adapt the Compose sheet to the app's current theme and press-interaction APIs rather than assuming the prototype's `bounceClick` extension is present.

No production source files were changed by this reference-only addition.
