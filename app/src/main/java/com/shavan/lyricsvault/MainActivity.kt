package com.shavan.lyricsvault

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.shavan.lyricsvault.ui.LyricsVaultApp
import com.shavan.lyricsvault.ui.theme.LyricsVaultTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LyricsVaultTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    LyricsVaultApp()
                }
            }
        }
    }
}
