package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.theme.AuralisThemes
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun SettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentTheme by settingsRepo.themeName.collectAsState(initial = "CRT Ivory")
    var page by remember { mutableStateOf("landing") }
    var cookieInput by remember { mutableStateOf("") }
    var signedIn by remember { mutableStateOf(InnerTubeHolder.innerTube.hasSapCookieAuth()) }

    when (page) {
        "landing" -> {
            Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
                Text("SETTINGS", color = colors.primaryText, fontFamily = FontFamily.Monospace, modifier = Modifier.padding(bottom = 12.dp))
                Button(onClick = { page = "account" }, modifier = Modifier.fillMaxWidth()) { Text("Account & YouTube Music", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "sync" }, modifier = Modifier.fillMaxWidth()) { Text("YouTube Music Sync", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "appearance" }, modifier = Modifier.fillMaxWidth()) { Text("Appearance", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "playback" }, modifier = Modifier.fillMaxWidth()) { Text("Playback", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "audio" }, modifier = Modifier.fillMaxWidth()) { Text("Audio & Streaming", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "lyrics" }, modifier = Modifier.fillMaxWidth()) { Text("Lyrics", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "storage" }, modifier = Modifier.fillMaxWidth()) { Text("Library & Storage", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "notifications" }, modifier = Modifier.fillMaxWidth()) { Text("Notifications", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "privacy" }, modifier = Modifier.fillMaxWidth()) { Text("Privacy & Security", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "backup" }, modifier = Modifier.fillMaxWidth()) { Text("Backup & Restore", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "advanced" }, modifier = Modifier.fillMaxWidth()) { Text("Advanced & Diagnostics", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "about" }, modifier = Modifier.fillMaxWidth()) { Text("About", fontFamily = FontFamily.Monospace) }
                Button(onClick = { page = "licenses" }, modifier = Modifier.fillMaxWidth()) { Text("Licenses", fontFamily = FontFamily.Monospace) }
                Spacer(Modifier.height(8.dp))
                Text("Theme: $currentTheme", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
            }
        }
        "account" -> AccountScreen(navController, settingsRepo)
        "sync" -> SyncScreen(navController, settingsRepo)
        "appearance" -> AppearanceScreen(navController, settingsRepo)
        "playback" -> PlaybackSettingsScreen(navController, settingsRepo)
        "audio" -> AudioSettingsScreen(navController, settingsRepo)
        "lyrics" -> LyricsSettingsScreen(navController, settingsRepo)
        "storage" -> LibraryStorageSettingsScreen(navController, settingsRepo)
        "notifications" -> NotificationsSettingsScreen(navController, settingsRepo)
        "privacy" -> PrivacySettingsScreen(navController, settingsRepo)
        "backup" -> BackupRestoreScreen(navController, settingsRepo)
        "advanced" -> AdvancedDiagnosticsScreen(navController, settingsRepo)
        "about" -> AboutScreen(navController, settingsRepo)
        "licenses" -> LicensesScreen(navController, settingsRepo)
        else -> Text("Unknown", color = colors.primaryText)
    }
}