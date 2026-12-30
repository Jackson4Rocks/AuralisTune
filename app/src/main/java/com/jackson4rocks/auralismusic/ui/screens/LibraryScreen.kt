package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import com.metrolist.innertubex.pages.BrowsePage
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.browsePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun LibraryScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    var library by remember { mutableStateOf<BrowsePage?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        loading = true
        error = null
        try {
            val tube = InnerTubeHolder.ensure(context)
            val signedIn = tube.hasSapCookieAuth()
            val r = withContext(Dispatchers.IO) {
                tube.browsePage(
                    browseId = if (signedIn) "FEmusic_library_landing" else "FEmusic_charts",
                    setLogin = signedIn,
                )
            }
            library = r
        } catch (t: Throwable) {
            error = t.message
        } finally {
            loading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
    ) {
        when {
            loading -> CircularProgressIndicator(color = colors.accent, modifier = Modifier.align(Alignment.Center))
            error != null -> Text("Error: $error", color = colors.primaryText)
            library != null -> {
                val sections = library!!.sections
                val items = sections.flatMap { it.items }
                LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                    item {
                        Text(
                            text = if (InnerTubeHolder.innerTube.hasSapCookieAuth()) "LIBRARY" else "CHARTS (SIGN IN FOR LIBRARY)",
                            color = colors.primaryText,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )
                    }
                    items(items) { item: YTItem ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (item is SongItem) {
                                        PlaybackHolder.currentVideoId = item.id
                                        navController.navigate("nowplaying")
                                    }
                                }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AsyncImage(
                                model = item.thumbnail,
                                contentDescription = item.title,
                                modifier = Modifier.size(48.dp),
                            )
                            Spacer(Modifier.padding(6.dp))
                            Column {
                                Text(item.title, color = colors.primaryText, fontFamily = FontFamily.Monospace)
                                Text(
                                    (item as? SongItem)?.artists?.joinToString { it.name } ?: "",
                                    color = colors.secondaryText,
                                    fontFamily = FontFamily.Monospace,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}