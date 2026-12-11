package com.shavan.lyricsvault.ui.lyrics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.shavan.lyricsvault.lyrics.LrcParser

@Composable
fun LyricsScreen(
    trackTitle: String,
    rawLyrics: String,
    positionMs: Long,
    onSeekToMs: (Long) -> Unit,
    onSaveLyrics: (String) -> Unit,
    onClose: () -> Unit
) {
    var editing by remember(rawLyrics) { mutableStateOf(rawLyrics.isBlank()) }
    var draft by remember(rawLyrics) { mutableStateOf(rawLyrics) }
    val parsed = remember(rawLyrics) { LrcParser.parse(rawLyrics) }
    val activeIndex = remember(parsed, positionMs) {
        if (parsed.isSynchronized) LrcParser.findActiveLineIndex(parsed.lines, positionMs) else -1
    }
    val listState = rememberLazyListState()
    LaunchedEffect(activeIndex) { if (activeIndex >= 0) listState.animateScrollToItem(activeIndex) }

    Column(
        Modifier.fillMaxWidth().heightIn(min = 300.dp, max = 650.dp).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("LYRICS", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelSmall)
                Text(trackTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                Text(if (parsed.isSynchronized) "Synced lyrics" else "Plain lyrics", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
            OutlinedButton(onClick = { editing = !editing }) { Text(if (editing) "Preview" else "Edit") }
        }
        if (editing) {
            OutlinedTextField(
                value = draft, onValueChange = { draft = it },
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                minLines = 7, maxLines = 12,
                label = { Text("Paste or edit .lrc / plain lyrics") },
                placeholder = { Text("[00:12.50]Your first lyric line") }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onSaveLyrics(draft); editing = false }, modifier = Modifier.weight(1f)) { Text("Save lyrics") }
                OutlinedButton(onClick = onClose) { Text("Close") }
            }
        } else if (parsed.lines.isEmpty()) {
            Text("No lyrics saved for this song yet. Tap Edit to add or paste lyrics.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = { editing = true }) { Text("Add lyrics") }
        } else {
            LazyColumn(state = listState, modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(parsed.lines) { index, line ->
                    val active = index == activeIndex
                    Text(
                        line.text,
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = .14f) else MaterialTheme.colorScheme.surface)
                            .then(if (line.timestampMs != null) Modifier.clickable { onSeekToMs(line.timestampMs) } else Modifier)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
            OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) { Text("Close lyrics") }
        }
    }
}
