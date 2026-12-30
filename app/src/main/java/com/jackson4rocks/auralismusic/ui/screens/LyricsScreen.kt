package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun LyricsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val lyrics by PlayerManager.lyrics.collectAsState()
    Column(Modifier.fillMaxSize().background(colors.background).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("↓", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(end = 8.dp))
            RetroTitle("LYRICS", size = 18.dp)
            Spacer(Modifier.weight(1f))
            Text(" ( ) ", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.height(16.dp))
        Box(Modifier.fillMaxWidth().border(1.dp, colors.border).padding(12.dp)) {
            Text(lyrics ?: "No lyrics available", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        }
        Spacer(Modifier.height(16.dp))
        RetroLabel("Audio waveform")
    }
}