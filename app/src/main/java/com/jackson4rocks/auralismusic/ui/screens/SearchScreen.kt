package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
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
import com.metrolist.innertubex.pages.SearchPage
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.searchPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun SearchScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var query by remember { mutableStateOf("") }
    var result by remember { mutableStateOf<SearchPage?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(query) {
        if (query.length < 2) { result = null; return@LaunchedEffect }
        loading = true
        error = null
        try {
            val tube = InnerTubeHolder.ensure(context)
            result = withContext(Dispatchers.IO) { tube.searchPage(query) }
        } catch (t: Throwable) { error = t.message } finally { loading = false }
    }

    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("←", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.clickable { navController.popBackStack() }.padding(end = 8.dp))
            Box(Modifier.weight(1f).border(1.dp, colors.border).padding(horizontal = 8.dp, vertical = 6.dp)) {
                Text(if (query.isBlank()) "Search YouTube Music..." else query, color = colors.secondaryText, fontFamily = FontFamily.Monospace)
            }
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { RetroLabel("Search") },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        when {
            loading -> CircularProgressIndicator(color = colors.accent)
            error != null -> RetroLabel("Error: $error", color = colors.primaryText)
            result != null -> LazyColumn {
                items(result!!.items) { item: YTItem ->
                    Row(
                        Modifier.fillMaxWidth().clickable {
                            if (item is com.metrolist.innertubex.pages.SongItem) {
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
                            Text("YouTube Music", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}