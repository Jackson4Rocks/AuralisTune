package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.data.SyncRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun SyncScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    val syncRepo = remember { SyncRepository(context) }
    val state by syncRepo.state.collectAsState()
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("YOUTUBE MUSIC SYNC", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Status: ${state.status}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Last sync: ${if (state.lastSyncEpochMs == 0L) "Never" else state.lastSyncEpochMs}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Liked songs: ${state.likedSongs.size}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Playlists: ${state.playlists.size}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Albums: ${state.albums.size}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Artists: ${state.artists.size}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        state.errors.forEach { Text("Error: $it", color = colors.secondaryText, fontFamily = FontFamily.Monospace) }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { scope.launch { syncRepo.syncAll(InnerTubeHolder.innerTube, InnerTubeHolder.innerTube.hasSapCookieAuth()) } }) { Text("Sync now", fontFamily = FontFamily.Monospace) }
        Spacer(Modifier.height(8.dp))
        Button(onClick = { syncRepo.clear() }) { Text("Clear sync data", fontFamily = FontFamily.Monospace) }
    }
}