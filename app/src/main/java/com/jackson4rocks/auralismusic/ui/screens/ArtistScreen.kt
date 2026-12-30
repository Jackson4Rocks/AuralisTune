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
import com.metrolist.innertubex.pages.ArtistPage
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.artistPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun ArtistScreen(navController: NavController, settingsRepo: SettingsRepository, id: String) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    var page by remember { mutableStateOf<ArtistPage?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(id) {
        try {
            val tube = InnerTubeHolder.ensure(context)
            page = withContext(Dispatchers.IO) { tube.artistPage(id) }
        } catch (t: Throwable) { error = t.message } finally { loading = false }
    }
    RetroScreen(title = "ARTIST", onBack = { navController.popBackStack() }) {
        if (loading) { RetroLabel("Loading artist...") }
        if (error != null) { RetroLabel("Error: $error", color = colors.primaryText) }
        page?.let { p ->
            AsyncImage(model = p.artist.thumbnail, contentDescription = p.artist.title, modifier = Modifier.fillMaxWidth().aspectRatio(1.6f))
            Spacer(Modifier.height(8.dp))
            RetroTitle(p.artist.title)
            RetroLabel(p.description ?: "")
            Spacer(Modifier.height(12.dp))
            p.sections.forEach { section ->
                RetroTitle(section.title ?: "", size = 16.dp, modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                section.items.filterIsInstance<SongItem>().forEach { song ->
                    Row(Modifier.fillMaxWidth().clickable { PlayerManager.playNow(song.id, song) }.padding(vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(model = song.thumbnail, contentDescription = song.title, modifier = Modifier.size(42.dp))
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text(song.title, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 13.sp, maxLines = 1)
                            RetroLabel(song.artists.joinToString { it.name })
                        }
                    }
                }
            }
        }
    }
}