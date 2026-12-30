package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.metrolist.innertubex.pages.BrowsePage
import com.metrolist.innertubex.pages.Section
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.browsePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroPill
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun LibraryScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var library by remember { mutableStateOf<BrowsePage?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf("Songs") }
    var signedIn by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val tube = InnerTubeHolder.ensure(context)
            if (!tube.hasSapCookieAuth()) {
                signedIn = false
                return@LaunchedEffect
            }
            library = withContext(Dispatchers.IO) { tube.browsePage("FEmusic_library_songs", setLogin = true) }
        } catch (t: Throwable) {
            error = t.message
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        RetroTitle("LIBRARY")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Songs", "Playlists", "Albums", "Artists").forEach { RetroPill(it, selected == it) { selected = it } }
        }
        Spacer(Modifier.height(8.dp))
        when {
            loading -> CircularProgressIndicator(color = colors.accent)
            !signedIn -> {
                RetroLabel("Sign in to YouTube Music to load your library.", color = colors.primaryText)
                Spacer(Modifier.height(8.dp))
                androidx.compose.material3.Button(onClick = { navController.navigate("account") }) { Text("SIGN IN", fontFamily = FontFamily.Monospace) }
            }
            error != null -> RetroLabel("Error: $error", color = colors.primaryText)
            library != null -> {
                val items = library!!.sections.flatMap { it.items }
                LazyColumn {
                    items(items) { item: YTItem ->
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                if (item is SongItem) {
                                    PlaybackHolder.currentVideoId = item.id
                                    navController.navigate("nowplaying")
                                }
                            }.padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(model = item.thumbnail, contentDescription = item.title, modifier = Modifier.size(44.dp))
                            Spacer(Modifier.padding(6.dp))
                            Column {
                                Text(item.title, color = colors.primaryText, fontFamily = FontFamily.Monospace)
                                if (item is SongItem) Text(item.artists.joinToString { it.name }, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}