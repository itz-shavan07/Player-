package com.shavan.lyricsvault.data.local

/**
 * Platform-neutral audio metadata model.
 *
 * Content URIs are stored as strings so this model can be unit-tested on the JVM
 * without loading Android framework Uri stubs. Convert to android.net.Uri at the
 * Media3 playback boundary.
 */
data class Track(
    val mediaId: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: String,
    val artworkUri: String?
)
