package com.shavan.lyricsvault.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shavan.lyricsvault.ui.components.FloatingNavigationBar
import com.shavan.lyricsvault.ui.components.VaultDestination
import com.shavan.lyricsvault.ui.theme.Gold
import com.shavan.lyricsvault.ui.theme.SurfaceRaised
import com.shavan.lyricsvault.ui.theme.TextSecondary

@Composable
fun LyricsVaultApp() {
    var selectedDestination by remember { mutableStateOf(VaultDestination.HOME) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            FloatingNavigationBar(
                selectedDestination = selectedDestination,
                onSelect = { selectedDestination = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("LYRICS VAULT", color = Gold, fontSize = 12.sp, letterSpacing = 2.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (selectedDestination == VaultDestination.HOME) "Good music lives here."
                        else selectedDestination.label,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text("LOCAL PLAYER", color = TextSecondary, fontSize = 10.sp, letterSpacing = 1.sp)
            }
            Surface(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                color = SurfaceRaised,
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("YOUR MUSIC, YOUR SPACE", color = Gold, fontSize = 11.sp, letterSpacing = 1.5.sp)
                    Text(
                        "A calmer way to\nexperience your music.",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Start with audio already on this device. Your library stays on your phone.",
                        color = TextSecondary,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = { /* Permission and MediaStore scan are wired in the next implementation slice. */ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text("Explore local music")
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("YOUR LIBRARY", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Songs, albums, artists and playlists will appear here after device audio access is granted.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))
            }
            Spacer(Modifier.weight(1f))
            Text("PHASE 1  •  LOCAL MUSIC", color = TextSecondary, fontSize = 11.sp, letterSpacing = 1.2.sp)
        }
    }
}
