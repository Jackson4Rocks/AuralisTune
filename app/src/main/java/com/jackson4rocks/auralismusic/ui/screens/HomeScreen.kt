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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.metrolist.innertubex.pages.BrowsePage
import com.metrolist.innertubex.pages.Section
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.home
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.playback.PlaybackHolder
import com.jackson4rocks.auralismusic.ui.components.RetroCard
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroPill
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun HomeScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var home by remember { mutableStateOf<BrowsePage?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var selectedCategory by remember { mutableStateOf("Home") }

    LaunchedEffect(Unit) {
        try {
            val tube = InnerTubeHolder.ensure(context)
            home = withContext(Dispatchers.IO) { tube.home() }
        } catch (t: Throwable) {
            error = t.message
        } finally {
            loading = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(32.dp).background(colors.surfaceVariant), contentAlignment = Alignment.Center) {
                Text("A", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            }
            Spacer(Modifier.width(8.dp))
            RetroTitle("AuralisTune", size = 18.dp)
            Spacer(Modifier.weight(1f))
            Box(Modifier.size(36.dp).clickable { navController.navigate("search") }, contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Search, contentDescription = "Search", tint = colors.primaryText, modifier = Modifier.size(22.dp))
            }
            Box(Modifier.size(32.dp).background(colors.surfaceVariant), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Person, contentDescription = "Account", tint = colors.primaryText, modifier = Modifier.size(20.dp))
            }
        }

        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Home", "Explore", "Library").forEach { cat ->
                RetroPill(cat, selectedCategory == cat) {
                    selectedCategory = cat
                    if (cat != "Home") navController.navigate(cat.lowercase())
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().height(150.dp).background(colors.surface).border(1.dp, colors.border)) {
            val banner = home?.sections?.firstOrNull()?.items?.firstOrNull()?.thumbnail
            if (banner != null) {
                AsyncImage(model = banner, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Box(Modifier.fillMaxSize().background(Color(0xB3000000)))
            Column(Modifier.padding(14.dp)) {
                Text("Good afternoon,", color = colors.primaryText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("Listener!", color = colors.primaryText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                Text("Discover something new...", color = colors.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(16.dp))

        when {
            loading -> CircularProgressIndicator(color = colors.accent, modifier = Modifier.align(Alignment.CenterHorizontally))
            error != null -> Text("Error: $error", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            home != null -> {
                home!!.sections.take(4).forEach { section: Section ->
                    RetroTitle(section.title ?: "", modifier = Modifier.padding(top = 12.dp, bottom = 6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(section.items.take(8)) { item: YTItem ->
                            RetroCard(Modifier.size(width = 104.dp, height = 146.dp)) {
                                Column {
                                    AsyncImage(model = item.thumbnail, contentDescription = item.title, modifier = Modifier.fillMaxWidth().height(84.dp))
                                    Spacer(Modifier.height(4.dp))
                                    Text(item.title, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 11.sp, maxLines = 2)
                                    if (item is SongItem) {
                                        Text(item.artists.joinToString { it.name }, color = colors.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(80.dp))
    }
}