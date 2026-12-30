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
import com.metrolist.innertubex.pages.BrowseLink
import com.metrolist.innertubex.pages.Section
import com.metrolist.innertubex.pages.browsePage
import com.metrolist.innertubex.pages.charts
import com.metrolist.innertubex.pages.moodsAndGenres
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun ExploreScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    var sections by remember { mutableStateOf<List<Section>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        try {
            val tube = InnerTubeHolder.ensure(context)
            val chartsPage = withContext(Dispatchers.IO) { tube.charts() }
            val moodPage = withContext(Dispatchers.IO) { tube.moodsAndGenres() }
            sections = chartsPage.sections + moodPage.sections
        } catch (t: Throwable) { error = t.message } finally { loading = false }
    }
    Box(Modifier.fillMaxSize().background(colors.background)) {
        when {
            loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = colors.accent)
            error != null -> Text("Error: $error", color = colors.primaryText)
            else -> LazyColumn(Modifier.fillMaxSize().padding(12.dp)) {
                item { Text("EXPLORE", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(bottom = 8.dp)) }
                items(sections) { section ->
                    Text(section.title ?: "", color = colors.secondaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))
                    section.items.forEach { item ->
                        if (item is BrowseLink) {
                            Row(Modifier.fillMaxWidth().clickable { }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(model = item.thumbnail, contentDescription = item.title, modifier = Modifier.size(48.dp))
                                Spacer(Modifier.padding(6.dp))
                                Text(item.title, color = colors.primaryText, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}