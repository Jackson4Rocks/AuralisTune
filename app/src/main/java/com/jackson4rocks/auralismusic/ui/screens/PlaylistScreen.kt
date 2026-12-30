package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.metrolist.innertubex.pages.PlaylistPage
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.playlistPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroButton
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun PlaylistScreen(navController: NavController, settingsRepo: SettingsRepository, id: String) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    var page by remember { mutableStateOf<PlaylistPage?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(id) {
        try {
            val tube = InnerTubeHolder.ensure(context)
            page = withContext(Dispatchers.IO) { tube.playlistPage(id, setLogin = tube.hasSapCookieAuth()) }
        } catch (t: Throwable) { error = t.message } finally { loading = false }
    }
    RetroScreen(title = "PLAYLIST", onBack = { navController.popBackStack() }) {
        if (loading) { RetroLabel("Loading playlist...") }
        if (error != null) { RetroLabel("Error: $error", color = colors.primaryText) }
        page?.let { p ->
            AsyncImage(model = p.playlist.thumbnail, contentDescription = p.playlist.title, modifier = Modifier.fillMaxWidth().aspectRatio(1.6f))
            Spacer(Modifier.height(8.dp))
            RetroTitle(p.playlist.title)
            RetroLabel(p.description ?: "")
            RetroLabel(p.countText ?: "")
            Spacer(Modifier.height(8.dp))
            val songs = p.items.items.filterIsInstance<SongItem>()
            Row(horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                RetroButton("PLAY ALL", { PlayerManager.playQueue(songs, 0) })
                RetroButton("SHUFFLE", { val shuffled = songs.shuffled(); PlayerManager.playQueue(shuffled, 0) })
            }
            Spacer(Modifier.height(12.dp))
            p.items.items.forEach { item: YTItem ->
                Row(Modifier.fillMaxWidth().clickable { if (item is SongItem) PlayerManager.playNow(item.id, item) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(model = item.thumbnail, contentDescription = item.title, modifier = Modifier.size(42.dp))
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.title, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 13.sp, maxLines = 1)
                        if (item is SongItem) RetroLabel(item.artists.joinToString { it.name })
                    }
                }
            }
        }
    }
}