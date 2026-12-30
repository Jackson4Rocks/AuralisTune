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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

private data class SettingsCategory(val title: String, val description: String, val route: String)

@Composable
fun SettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val theme by settingsRepo.themeName.collectAsState(initial = "CRT Ivory")
    val quality by settingsRepo.playbackQuality.collectAsState(initial = "Auto")
    val signedIn = InnerTubeHolder.innerTube.hasSapCookieAuth()

    val categories = listOf(
        SettingsCategory("Account & YouTube Music", if (signedIn) "Signed in" else "Not signed in", "account"),
        SettingsCategory("YouTube Music Sync", "Import liked songs, playlists, albums and artists", "sync"),
        SettingsCategory("Appearance", "Theme: $theme", "appearance"),
        SettingsCategory("Gestures", "Player swipe, double-tap and haptics", "gestures"),
        SettingsCategory("Playback", "Quality: $quality", "playback"),
        SettingsCategory("Audio & Streaming", "Direct/HLS transport, audio focus", "audio"),
        SettingsCategory("Lyrics", "Provider, synced lyrics, typography", "lyrics"),
        SettingsCategory("Library & Storage", "Cache and library management", "librarystorage"),
        SettingsCategory("Notifications", "Media notification and lock screen", "notifications"),
        SettingsCategory("Privacy & Security", "Encrypted session storage", "privacy"),
        SettingsCategory("Backup & Restore", "Export and import settings", "backup"),
        SettingsCategory("Advanced & Diagnostics", "Playback diagnostics and logs", "advanced"),
        SettingsCategory("About", "AuralisTune, credits and licenses", "about"),
    )

    RetroScreen(title = "SETTINGS", scrollable = false) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Text("AURALISTUNE", color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 22.sp)
            RetroLabel("Settings hub")
            Spacer(Modifier.height(12.dp))

            Row(
                Modifier.fillMaxWidth().border(1.dp, colors.border).background(colors.surface).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    RetroLabel("ACCOUNT", color = colors.primaryText)
                    Text(if (signedIn) "YouTube Music connected" else "Sign in to sync your library", color = colors.secondaryText, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                }
                RetroLabel("→", color = colors.primaryText)
            }
            Spacer(Modifier.height(8.dp))

            categories.forEach { category ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.border)
                        .background(colors.surface)
                        .clickable { navController.navigate(category.route) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(category.title, color = colors.primaryText, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                        RetroLabel(category.description)
                    }
                    RetroLabel("→", color = colors.primaryText)
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(88.dp))
        }
    }
}