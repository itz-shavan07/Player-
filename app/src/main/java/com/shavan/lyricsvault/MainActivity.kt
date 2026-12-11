package com.shavan.lyricsvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.shavan.lyricsvault.ui.LyricsVaultApp
import com.shavan.lyricsvault.ui.theme.LyricsVaultTheme
import com.shavan.lyricsvault.ui.theme.VaultAppearance
import com.shavan.lyricsvault.ui.theme.VaultPalette
import com.shavan.lyricsvault.ui.theme.VaultThemeMode

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs = remember { getSharedPreferences("lyrics_vault_appearance", MODE_PRIVATE) }
            var appearance by remember {
                mutableStateOf(
                    VaultAppearance(
                        mode = runCatching { VaultThemeMode.valueOf(prefs.getString("mode", "DARK") ?: "DARK") }.getOrDefault(VaultThemeMode.DARK),
                        palette = runCatching { VaultPalette.valueOf(prefs.getString("palette", "OBSIDIAN_GOLD") ?: "OBSIDIAN_GOLD") }.getOrDefault(VaultPalette.OBSIDIAN_GOLD),
                        amoled = prefs.getBoolean("amoled", false),
                        blurEnabled = prefs.getBoolean("blur", true),
                        motionEnabled = prefs.getBoolean("motion", true),
                        compactRows = prefs.getBoolean("compact", false),
                        fontScale = prefs.getFloat("fontScale", 1f)
                    )
                )
            }
            LyricsVaultTheme(appearance) {
                Surface(color = MaterialTheme.colorScheme.background) {
                    LyricsVaultApp(
                        appearance = appearance,
                        onAppearanceChange = { updated ->
                            appearance = updated
                            prefs.edit()
                                .putString("mode", updated.mode.name)
                                .putString("palette", updated.palette.name)
                                .putBoolean("amoled", updated.amoled)
                                .putBoolean("blur", updated.blurEnabled)
                                .putBoolean("motion", updated.motionEnabled)
                                .putBoolean("compact", updated.compactRows)
                                .putFloat("fontScale", updated.fontScale)
                                .apply()
                        }
                    )
                }
            }
        }
    }
}
