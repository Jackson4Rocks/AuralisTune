package com.jackson4rocks.auralismusic.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun MiniPlayer(onOpenPlayer: () -> Unit) {
    val colors = LocalAuralisColors.current
    val track by PlayerManager.currentTrack.collectAsState()
    val isPlaying by PlayerManager.isPlaying.collectAsState()
    val pos by PlayerManager.positionMs.collectAsState()
    val dur by PlayerManager.durationMs.collectAsState()
    if (track == null) return
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .clickable { onOpenPlayer() }
            .padding(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(model = track?.thumbnail, contentDescription = track?.title, modifier = Modifier.size(40.dp))
            Spacer(Modifier.padding(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(track?.title ?: "", color = colors.primaryText, fontFamily = FontFamily.Monospace, maxLines = 1)
                Text(track?.artists?.joinToString { it.name } ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace, maxLines = 1)
            }
            androidx.compose.material3.Button(onClick = { PlayerManager.togglePlayPause() }) {
                Text(if (isPlaying) "Pause" else "Play", fontFamily = FontFamily.Monospace)
            }
        }
        Spacer(Modifier.height(4.dp))
        androidx.compose.material3.LinearProgressIndicator(
            progress = { if (dur > 0) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f },
            modifier = Modifier.fillMaxWidth().height(2.dp),
            color = colors.accent,
            trackColor = colors.progressUnplayed,
        )
    }
}