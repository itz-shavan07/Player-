package com.shavan.lyricsvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val VaultColors = darkColorScheme(
    primary = Gold,
    onPrimary = Obsidian,
    secondary = GoldSoft,
    background = Obsidian,
    surface = SurfaceDark,
    surfaceVariant = SurfaceRaised,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
    outline = DividerDark
)

@Composable
fun LyricsVaultTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VaultColors, content = content)
}
