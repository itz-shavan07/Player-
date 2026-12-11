package com.shavan.lyricsvault.ui.player

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AudioControlsSheet(
    currentSpeed: Float,
    onSpeedChange: (Float) -> Unit,
    activeSleepTimerMinutes: Int?,
    onSleepTimerSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val speeds = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
    val timers = listOf<Int?>(null, 15, 30, 45, 60)
    Column(modifier.fillMaxWidth().navigationBarsPadding().padding(22.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Text("Audio & Playback", style = MaterialTheme.typography.titleLarge)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Playback speed", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                speeds.forEach { speed ->
                    FilterChip(selected = currentSpeed == speed, onClick = { onSpeedChange(speed) }, label = { Text("${speed}×") })
                }
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Sleep timer", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                timers.forEach { minutes ->
                    FilterChip(selected = activeSleepTimerMinutes == minutes, onClick = { onSleepTimerSelect(minutes) },
                        label = { Text(if (minutes == null) "Off" else "${minutes} min") })
                }
            }
            Text(if (activeSleepTimerMinutes == null) "Timer is off" else "Playback will pause in ${activeSleepTimerMinutes} minutes",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        }
    }
}
