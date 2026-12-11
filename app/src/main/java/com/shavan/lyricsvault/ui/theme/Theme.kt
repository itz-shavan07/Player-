package com.shavan.lyricsvault.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity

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

data class VaultAppearance(
    val mode: VaultThemeMode = VaultThemeMode.DARK,
    val palette: VaultPalette = VaultPalette.OBSIDIAN_GOLD,
    val amoled: Boolean = false,
    val blurEnabled: Boolean = true,
    val motionEnabled: Boolean = true,
    val compactRows: Boolean = false,
    val fontScale: Float = 1f
)

@Composable
fun LyricsVaultTheme(
    appearance: VaultAppearance = VaultAppearance(),
    content: @Composable () -> Unit
) {
    val dark = when (appearance.mode) {
        VaultThemeMode.DARK -> true
        VaultThemeMode.LIGHT -> false
        VaultThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val accent = if (dark) appearance.palette.darkAccent else appearance.palette.lightAccent
    val background = if (dark && appearance.amoled) Color.Black
        else if (dark) Color(0xFF0B0E13) else Color(0xFFF5F6F8)
    val surface = if (dark && appearance.amoled) Color(0xFF080A0D)
        else if (dark) Color(0xFF171D26) else Color.White
    val scheme = if (dark) darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF111318),
        secondary = appearance.palette.partner,
        background = background,
        surface = surface,
        surfaceVariant = Color(0xFF222A35),
        onBackground = Color(0xFFF4F5F7),
        onSurface = Color(0xFFF4F5F7),
        onSurfaceVariant = Color(0xFFA3ADBA),
        outline = Color(0xFF303A47)
    ) else lightColorScheme(
        primary = accent,
        onPrimary = Color.White,
        secondary = appearance.palette.partner,
        background = background,
        surface = surface,
        surfaceVariant = Color(0xFFE9EDF2),
        onBackground = Color(0xFF151A21),
        onSurface = Color(0xFF151A21),
        onSurfaceVariant = Color(0xFF596572),
        outline = Color(0xFFD7DDE5)
    )
    val baseDensity = LocalDensity.current
    val scaledDensity = Density(baseDensity.density, baseDensity.fontScale * appearance.fontScale.coerceIn(0.85f, 1.25f))
    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
