package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroButton
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun QueueScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val queue by PlayerManager.queue.collectAsState()
    val current by PlayerManager.currentIndex.collectAsState()
    RetroScreen(title = "QUEUE", onBack = { navController.popBackStack() }, scrollable = false) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
            RetroButton("CLEAR", { PlayerManager.clearQueue() })
            RetroButton("SHUFFLE", { PlayerManager.toggleShuffle() })
            RetroButton("REPEAT", { PlayerManager.cycleRepeat() })
        }
        Spacer(Modifier.width(8.dp))
        if (queue.isEmpty()) {
            RetroLabel("Queue is empty. Play a song to get started.", modifier = Modifier.padding(top = 16.dp))
        } else {
            LazyColumn(Modifier.fillMaxWidth().padding(top = 12.dp)) {
                itemsIndexed(queue, key = { index, song -> "${song.id}-$index" }) { index, song ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(model = song.thumbnail, contentDescription = song.title, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.width(8.dp))
                        androidx.compose.foundation.layout.Column(Modifier.weight(1f).clickable { PlayerManager.playNow(song.id, song) }) {
                            Text(song.title, color = if (index == current) colors.accent else colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 13.sp, maxLines = 1)
                            RetroLabel(song.artists.joinToString { it.name })
                        }
                        RetroButton("REMOVE", { PlayerManager.removeFromQueue(index) })
                    }
                }
            }
        }
    }
}