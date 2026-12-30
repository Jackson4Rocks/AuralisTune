package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroArtworkFrame
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroProgressBar
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun NowPlayingScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val videoId by PlaybackHolder.currentVideoIdFlow.collectAsState()
    val track by PlayerManager.currentTrack.collectAsState()
    val isPlaying by PlayerManager.isPlaying.collectAsState()
    val pos by PlayerManager.positionMs.collectAsState()
    val dur by PlayerManager.durationMs.collectAsState()

    LaunchedEffect(videoId) {
        if (!videoId.isNullOrBlank() && track?.id != videoId) {
            PlayerManager.playNow(videoId!!)
        }
    }

    Column(Modifier.fillMaxSize().background(colors.background).padding(16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                RetroLabel("NOW PLAYING", color = colors.primaryText)
                RetroLabel("Playing from YouTube Music")
            }
            Text("⋮", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        }

        Spacer(Modifier.height(16.dp))
        RetroArtworkFrame(
            thumbnail = track?.thumbnail,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                RetroTitle(track?.title ?: "Unknown", size = 20.dp)
                RetroLabel(track?.artists?.joinToString { it.name } ?: "")
            }
            Text("♡", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        }

        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.border(1.dp, colors.border).padding(horizontal = 8.dp, vertical = 4.dp)) {
                RetroLabel("MUSIC", color = colors.primaryText)
            }
            Box(Modifier.border(1.dp, colors.border).padding(horizontal = 8.dp, vertical = 4.dp)) {
                RetroLabel("1.0x", color = colors.primaryText)
            }
        }

        Spacer(Modifier.height(16.dp))
        RetroProgressBar(if (dur > 0) pos.toFloat() / dur.toFloat() else 0f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RetroLabel(formatTime(pos))
            RetroLabel(formatTime(dur))
        }

        Spacer(Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("⤨", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { PlayerManager.toggleShuffle() })
            Text("⏮", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { PlayerManager.previous() })
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .border(2.dp, colors.primaryText)
                    .clickable { PlayerManager.togglePlayPause() },
                contentAlignment = Alignment.Center,
            ) {
                Text(if (isPlaying) "❚❚" else "▶", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            }
            Text("⏭", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { PlayerManager.next() })
            Text("↻", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { PlayerManager.cycleRepeat() })
        }

        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RetroLabel("Save to playlist", color = colors.primaryText)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("LYRICS", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { navController.navigate("lyricsview") })
                Text("QUEUE", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { navController.navigate("queue") })
            }
        }

        Spacer(Modifier.weight(1f))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            RetroLabel("Up next")
            RetroLabel("AUTOPLAY OFF")
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = ms / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}