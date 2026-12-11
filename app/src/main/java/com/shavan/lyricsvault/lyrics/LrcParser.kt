package com.shavan.lyricsvault.lyrics

data class LyricLine(val timestampMs: Long?, val text: String)
data class ParsedLyrics(val lines: List<LyricLine>, val isSynchronized: Boolean)

object LrcParser {
    private val timeTagRegex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,3}))?]""")
    private val metadataRegex = Regex("""^\[(ar|al|ti|au|by|re|ve|length|offset):.*]$""", RegexOption.IGNORE_CASE)

    fun parse(rawText: String): ParsedLyrics {
        if (rawText.isBlank()) return ParsedLyrics(emptyList(), false)
        val synced = mutableListOf<LyricLine>()
        val plain = mutableListOf<LyricLine>()
        rawText.lineSequence().forEach { line ->
            val trimmed = line.trim()
            if (trimmed.isEmpty() || metadataRegex.matches(trimmed)) return@forEach
            val matches = timeTagRegex.findAll(line).toList()
            if (matches.isEmpty()) {
                plain += LyricLine(null, trimmed)
            } else {
                val lyricText = line.replace(timeTagRegex, "").trim()
                if (lyricText.isNotEmpty()) {
                    matches.forEach { match ->
                        val minutes = match.groupValues[1].toLongOrNull() ?: return@forEach
                        val seconds = match.groupValues[2].toLongOrNull() ?: return@forEach
                        if (seconds > 59L) return@forEach
                        val fraction = match.groupValues[3]
                        val millis = when (fraction.length) {
                            1 -> (fraction.toLongOrNull() ?: 0L) * 100L
                            2 -> (fraction.toLongOrNull() ?: 0L) * 10L
                            3 -> fraction.toLongOrNull() ?: 0L
                            else -> 0L
                        }
                        synced += LyricLine(minutes * 60_000L + seconds * 1_000L + millis, lyricText)
                    }
                }
            }
        }
        return if (synced.isNotEmpty()) ParsedLyrics(synced.sortedBy { it.timestampMs }, true)
        else ParsedLyrics(plain, false)
    }

    fun findActiveLineIndex(lines: List<LyricLine>, positionMs: Long): Int {
        var active = -1
        for (index in lines.indices) {
            val timestamp = lines[index].timestampMs ?: continue
            if (timestamp <= positionMs) active = index else break
        }
        return active
    }
}
