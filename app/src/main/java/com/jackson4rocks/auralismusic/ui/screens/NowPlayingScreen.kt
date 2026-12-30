package com.jackson4rocks.auralismusic.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun NowPlayingScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    val videoId by PlaybackHolder.currentVideoIdFlow.collectAsState()
    val track by PlayerManager.currentTrack.collectAsState()
    val isPlaying by PlayerManager.isPlaying.collectAsState()
    val pos by PlayerManager.positionMs.collectAsState()
    val dur by PlayerManager.durationMs.collectAsState()
    val lyrics by PlayerManager.lyrics.collectAsState()

    LaunchedEffect(videoId) {
        if (!videoId.isNullOrBlank() && track?.id != videoId) {
            PlayerManager.playNow(videoId!!)
        }
    }

    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            AsyncImage(model = track?.thumbnail, contentDescription = track?.title, modifier = Modifier.size(240.dp))
            Spacer(Modifier.height(16.dp))
            Text(track?.title ?: "Unknown", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Text(track?.artists?.joinToString { it.name } ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(8.dp))
            Text(lyrics ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(16.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = { if (dur > 0) (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f) else 0f },
                modifier = Modifier.fillMaxWidth().height(4.dp),
                color = colors.accent,
                trackColor = colors.progressUnplayed,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${pos / 1000}s", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                Text("${dur / 1000}s", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(onClick = { PlayerManager.previous() }) { Text("Prev", fontFamily = FontFamily.Monospace) }
                Button(onClick = { PlayerManager.togglePlayPause() }) { Text(if (isPlaying) "Pause" else "Play", fontFamily = FontFamily.Monospace) }
                Button(onClick = { PlayerManager.next() }) { Text("Next", fontFamily = FontFamily.Monospace) }
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { PlayerManager.toggleShuffle() }) { Text("Shuffle", fontFamily = FontFamily.Monospace) }
                Button(onClick = { PlayerManager.cycleRepeat() }) { Text("Repeat", fontFamily = FontFamily.Monospace) }
                Button(onClick = { navController.navigate("queue") }) { Text("Queue", fontFamily = FontFamily.Monospace) }
            }
        }
    }
}