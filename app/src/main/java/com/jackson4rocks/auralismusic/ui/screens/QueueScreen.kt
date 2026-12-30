package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun QueueScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val queue by PlayerManager.queue.collectAsState()
    val current by PlayerManager.currentIndex.collectAsState()
    Box(Modifier.fillMaxSize().background(colors.background)) {
        Column(Modifier.fillMaxSize().padding(12.dp)) {
            Text("QUEUE", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(bottom = 8.dp))
            LazyColumn(Modifier.weight(1f)) {
                itemsIndexed(queue) { index, song ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(model = song.thumbnail, contentDescription = song.title, modifier = Modifier.size(40.dp))
                        Spacer(Modifier.padding(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text(song.title, color = if (index == current) colors.accent else colors.primaryText, fontFamily = FontFamily.Monospace)
                            Text(song.artists.joinToString { it.name }, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                        }
                        androidx.compose.material3.TextButton(onClick = { PlayerManager.removeFromQueue(index) }) { Text("Remove", fontFamily = FontFamily.Monospace) }
                    }
                }
            }
            Row {
                androidx.compose.material3.Button(onClick = { PlayerManager.clearQueue() }) { Text("Clear", fontFamily = FontFamily.Monospace) }
                Spacer(Modifier.padding(6.dp))
                androidx.compose.material3.Button(onClick = { PlayerManager.toggleShuffle() }) { Text("Shuffle", fontFamily = FontFamily.Monospace) }
            }
        }
    }
}