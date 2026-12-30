package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import com.metrolist.innertubex.pages.BrowseLink
import com.metrolist.innertubex.pages.Section
import com.metrolist.innertubex.pages.charts
import com.metrolist.innertubex.pages.moodsAndGenres
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.components.RetroCard
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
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
            val result = mutableListOf<Section>()
            try {
                result += withContext(Dispatchers.IO) { tube.charts() }.sections
            } catch (t: Throwable) {
                error = t.message
            }
            try {
                result += withContext(Dispatchers.IO) { tube.moodsAndGenres() }.sections
            } catch (t: Throwable) {
                if (error == null) error = t.message
            }
            sections = result
        } catch (t: Throwable) { error = t.message } finally { loading = false }
    }
    RetroScreen(title = "EXPLORE") {
        if (loading) { RetroLabel("Loading charts and moods...") }
        if (error != null) { RetroLabel("Error: $error", color = colors.primaryText) }
        sections.forEach { section ->
            RetroTitle(section.title ?: "", size = 16.dp, modifier = Modifier.padding(top = 16.dp, bottom = 6.dp))
            section.items.filterIsInstance<BrowseLink>().take(8).forEach { item ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(model = item.thumbnail, contentDescription = item.title, modifier = Modifier.size(48.dp))
                    Spacer(Modifier.width(10.dp))
                    RetroLabel(item.title, color = colors.primaryText)
                }
            }
        }
    }
}