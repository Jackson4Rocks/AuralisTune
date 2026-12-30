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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.metrolist.innertubex.pages.AlbumPage
import com.metrolist.innertubex.pages.albumPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun AlbumScreen(navController: NavController, settingsRepo: SettingsRepository, id: String) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    var page by remember { mutableStateOf<AlbumPage?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(id) {
        try {
            val tube = InnerTubeHolder.ensure(context)
            page = withContext(Dispatchers.IO) { tube.albumPage(id) }
        } catch (t: Throwable) { error = t.message } finally { loading = false }
    }
    Box(Modifier.fillMaxSize().background(colors.background)) {
        when {
            loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = colors.accent)
            error != null -> Text("Error: $error", color = colors.primaryText)
            page != null -> {
                val p = page!!
                LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    item {
                        AsyncImage(model = p.album.thumbnail, contentDescription = p.album.title, modifier = Modifier.fillMaxWidth().height(220.dp))
                        Text(p.album.title, color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 8.dp))
                        Text(p.album.artists.joinToString { it.name }, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                        Spacer(Modifier.height(8.dp))
                        androidx.compose.material3.Button(onClick = { PlayerManager.playQueue(p.songs, 0) }) { Text("Play all", fontFamily = FontFamily.Monospace) }
                    }
                    items(p.songs) { song ->
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(model = song.thumbnail, contentDescription = song.title, modifier = Modifier.size(40.dp))
                            Spacer(Modifier.padding(6.dp))
                            Column(Modifier.weight(1f)) {
                                Text(song.title, color = colors.primaryText, fontFamily = FontFamily.Monospace)
                                Text(song.artists.joinToString { it.name }, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                            }
                            androidx.compose.material3.TextButton(onClick = { PlayerManager.playNow(song.id, song) }) { Text("Play", fontFamily = FontFamily.Monospace) }
                        }
                    }
                }
            }
        }
    }
}