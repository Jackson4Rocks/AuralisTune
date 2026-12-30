package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.data.SyncRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.components.RetroButton
import com.jackson4rocks.auralismusic.ui.components.RetroDivider
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroSettingRow
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun SyncScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    val syncRepo = remember { SyncRepository(context) }
    val state by syncRepo.state.collectAsState()
    val scope = rememberCoroutineScope()
    val signedIn = InnerTubeHolder.innerTube.hasSapCookieAuth()

    RetroScreen(title = "YOUTUBE MUSIC SYNC", onBack = { if (!navController.popBackStack()) navController.navigate("settings") }) {
        RetroLabel("IMPORT FROM YOUTUBE MUSIC")
        Text(if (signedIn) "Connected" else "Sign in required", color = if (signedIn) colors.primaryText else colors.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
        Spine(12.dp)
        RetroSettingRow("Status", state.status) { RetroLabel(if (state.lastSyncEpochMs == 0L) "NEVER" else "OK") }
        RetroSettingRow("Liked songs", "${state.likedSongs.size} tracks")
        RetroSettingRow("Playlists", "${state.playlists.size} imported")
        RetroSettingRow("Albums", "${state.albums.size}")
        RetroSettingRow("Artists", "${state.artists.size}")
        if (state.errors.isNotEmpty()) {
            RetroDivider()
            RetroLabel("ERRORS", color = colors.primaryText)
            state.errors.forEach { RetroLabel("• $it") }
        }
        Spacer(Modifier.height(12.dp))
        RetroButton("SYNC NOW", { scope.launch { syncRepo.syncAll(InnerTubeHolder.innerTube, signedIn) } })
        Spacer(Modifier.height(8.dp))
        RetroButton("CLEAR SYNC DATA", { syncRepo.clear() })
        Spacer(Modifier.height(12.dp))
        RetroLabel("Only import is implemented. Local changes are not written back to YouTube Music.")
    }
}

@Composable
private fun Spine(height: androidx.compose.ui.unit.Dp) { Spacer(Modifier.height(height)) }