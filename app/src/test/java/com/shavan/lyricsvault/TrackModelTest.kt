package com.shavan.lyricsvault

import com.shavan.lyricsvault.data.local.Track
import org.junit.Assert.assertEquals
import org.junit.Test

class TrackModelTest {
    @Test
    fun trackKeepsDeviceMediaMetadata() {
        val track = Track(
            mediaId = 42L,
            title = "Sample track",
            artist = "Sample artist",
            album = "Sample album",
            durationMs = 180_000L,
            contentUri = "content://media/external/audio/media/42",
            artworkUri = null
        )

        assertEquals(42L, track.mediaId)
        assertEquals("Sample track", track.title)
        assertEquals(180_000L, track.durationMs)
        assertEquals("content://media/external/audio/media/42", track.contentUri)
    }
}
