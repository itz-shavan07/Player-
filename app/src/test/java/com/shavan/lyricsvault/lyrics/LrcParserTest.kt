package com.shavan.lyricsvault.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcParserTest {
    @Test fun parse_validLrc_returnsSynchronizedLines() {
        val result = LrcParser.parse("[00:10.00]First line\n[00:25.50]Second line\n[01:02.25]Third line")
        assertTrue(result.isSynchronized)
        assertEquals(3, result.lines.size)
        assertEquals(10_000L, result.lines[0].timestampMs)
        assertEquals("First line", result.lines[0].text)
        assertEquals(25_500L, result.lines[1].timestampMs)
        assertEquals(62_250L, result.lines[2].timestampMs)
    }
    @Test fun parse_plainText_returnsUnsynchronizedLines() {
        val result = LrcParser.parse("Line one\nLine two")
        assertFalse(result.isSynchronized)
        assertEquals(2, result.lines.size)
        assertEquals(null, result.lines[0].timestampMs)
    }
    @Test fun parse_multipleTagsOnOneLine_createsMultipleTimedLines() {
        val result = LrcParser.parse("[00:01.2][00:02.34]Repeated line")
        assertEquals(listOf(1_200L, 2_340L), result.lines.map { it.timestampMs })
    }
    @Test fun parse_metadataAndInvalidSeconds_areIgnored() {
        val result = LrcParser.parse("[ti:Song]\n[00:75.00]bad\n[00:03.00]valid")
        assertEquals(1, result.lines.size)
        assertEquals("valid", result.lines.single().text)
    }
    @Test fun findActiveLineIndex_returnsCorrectIndexForPosition() {
        val lines = listOf(LyricLine(5_000L, "Intro"), LyricLine(15_000L, "Verse"), LyricLine(30_000L, "Chorus"))
        assertEquals(-1, LrcParser.findActiveLineIndex(lines, 2_000L))
        assertEquals(0, LrcParser.findActiveLineIndex(lines, 10_000L))
        assertEquals(1, LrcParser.findActiveLineIndex(lines, 29_999L))
        assertEquals(2, LrcParser.findActiveLineIndex(lines, 35_000L))
    }
}
