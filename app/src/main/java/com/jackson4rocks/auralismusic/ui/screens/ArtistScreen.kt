package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.metrolist.innertubex.pages.ArtistPage
import com.metrolist.innertubex.pages.Section
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.artistPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.playback.PlayerManager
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
    Box(Modifier.fillMaxSize().background(colors.background)) {
        when {
            loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = colors.accent)
            error != null -> Text("Error: $error", color = colors.primaryText)
            page != null -> {
                val p = page!!
                LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                    item {
                        AsyncImage(model = p.artist.thumbnail, contentDescription = p.artist.title, modifier = Modifier.fillMaxWidth().height(220.dp))
                        Text(p.artist.title, color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 8.dp))
                        Text(p.description ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                    }
                    items(p.sections) { section: Section ->
                        Text(section.title ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                        section.items.forEach { item: YTItem ->
                            if (item is SongItem) {
                                Row(Modifier.fillMaxWidth().clickable { PlayerManager.playNow(item.id, item) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    AsyncImage(model = item.thumbnail, contentDescription = item.title, modifier = Modifier.size(40.dp))
                                    Spacer(Modifier.padding(6.dp))
                                    Column {
                                        Text(item.title, color = colors.primaryText, fontFamily = FontFamily.Monospace)
                                        Text(item.artists.joinToString { it.name }, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}