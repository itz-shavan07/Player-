package com.shavan.lyricsvault.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class VaultThemeMode { SYSTEM, LIGHT, DARK }
enum class VaultPalette(val title: String, val darkAccent: Color, val lightAccent: Color, val partner: Color) {
    OBSIDIAN_GOLD("Obsidian Gold", Color(0xFFD6B46A), Color(0xFF946B1E), Color(0xFFE9D4A2)),
    MINT("Mint", Color(0xFF1DD8B8), Color(0xFF008D76), Color(0xFF6C8CFF)),
    OCEAN("Ocean", Color(0xFF5AA9FF), Color(0xFF1B6FE0), Color(0xFF39D5E8)),
    VIOLET("Violet", Color(0xFFAE94FF), Color(0xFF6E48E8), Color(0xFFFF7AC6)),
    SUNSET("Sunset", Color(0xFFFF9257), Color(0xFFE5541B), Color(0xFFFF5C8A)),
    ROSE("Rose", Color(0xFFFF7AA8), Color(0xFFD02A68), Color(0xFFB98CFF)),
    LIME("Lime", Color(0xFFB3EE4A), Color(0xFF4F8A00), Color(0xFF2FD3A7)),
    AMETHYST("Royal Amethyst", Color(0xFFC1A0FF), Color(0xFF7952C8), Color(0xFF6C8CFF)),
    EMERALD("Emerald Elite", Color(0xFF58D7A2), Color(0xFF137A54), Color(0xFFB6E6C8)),
    BURGUNDY("Burgundy Luxe", Color(0xFFE58AA7), Color(0xFF8D294D), Color(0xFFFFC1A6)),
    TITANIUM("Titanium", Color(0xFFB8C0CC), Color(0xFF536171), Color(0xFF8DA5BE)),
    NEON("Neon Pulse", Color(0xFFB5F25A), Color(0xFF477800), Color(0xFF65D9FF))
}

@Composable
fun LyricsVaultTheme(
    mode: VaultThemeMode = VaultThemeMode.DARK,
    palette: VaultPalette = VaultPalette.OBSIDIAN_GOLD,
    amoled: Boolean = false,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        VaultThemeMode.DARK -> true
        VaultThemeMode.LIGHT -> false
        VaultThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
    }
    val accent = if (dark) palette.darkAccent else palette.lightAccent
    val bg = if (dark && amoled) Color.Black else if (dark) Color(0xFF0C0F14) else Color(0xFFF7F8FA)
    val scheme = if (dark) darkColorScheme(
        primary = accent,
        onPrimary = if (accent == Color(0xFFD6B46A)) Color(0xFF16120A) else Color(0xFF101318),
        secondary = palette.partner,
        background = bg,
        surface = if (amoled) Color(0xFF090A0C) else Color(0xFF171C23),
        onBackground = Color(0xFFF1F3F6),
        onSurface = Color(0xFFF1F3F6),
        onSurfaceVariant = Color(0xFF9AA4B2)
    ) else lightColorScheme(
        primary = accent,
        secondary = palette.partner,
        background = bg,
        surface = Color.White,
        onBackground = Color(0xFF12161B),
        onSurface = Color(0xFF12161B),
        onSurfaceVariant = Color(0xFF596572)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
