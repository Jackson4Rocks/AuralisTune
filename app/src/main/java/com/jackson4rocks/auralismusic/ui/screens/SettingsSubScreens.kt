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
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

@Composable
fun PlaybackSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val scope = rememberCoroutineScope()
    val quality by settingsRepo.playbackQuality.collectAsState(initial = "Auto")
    val speed by settingsRepo.playbackSpeed.collectAsState(initial = 1f)
    val audioOnly by settingsRepo.audioOnly.collectAsState(initial = true)
    val skipSilence by settingsRepo.skipSilence.collectAsState(initial = false)
    val autoplay by settingsRepo.autoplay.collectAsState(initial = true)
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("PLAYBACK", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Quality: $quality", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Audio only", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = audioOnly, onCheckedChange = { scope.launch { settingsRepo.setAudioOnly(it) } })
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Skip silence", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = skipSilence, onCheckedChange = { scope.launch { settingsRepo.setSkipSilence(it) } })
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Autoplay", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = autoplay, onCheckedChange = { scope.launch { settingsRepo.setAutoplay(it) } })
        }
        Text("Speed", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Slider(value = speed, onValueChange = { scope.launch { settingsRepo.setPlaybackSpeed(it) } }, valueRange = 0.5f..2f)
    }
}

@Composable
fun AudioSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val scope = rememberCoroutineScope()
    val focus by settingsRepo.audioFocus.collectAsState(initial = true)
    val notification by settingsRepo.mediaNotification.collectAsState(initial = true)
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("AUDIO & STREAMING", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Audio focus", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = focus, onCheckedChange = { scope.launch { settingsRepo.setAudioFocus(it) } })
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Media notification", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = notification, onCheckedChange = { scope.launch { settingsRepo.setMediaNotification(it) } })
        }
        Text("Transport: Direct/HLS via InnerTubeX", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun LyricsSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val scope = rememberCoroutineScope()
    val auto by settingsRepo.lyricsAuto.collectAsState(initial = true)
    val synced by settingsRepo.lyricsSynced.collectAsState(initial = true)
    val size by settingsRepo.lyricsFontSize.collectAsState(initial = 1f)
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("LYRICS", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Automatic lyrics", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = auto, onCheckedChange = { scope.launch { settingsRepo.setLyricsAuto(it) } })
        }
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            Text("Prefer synced lyrics", color = colors.primaryText, fontFamily = FontFamily.Monospace)
            Switch(checked = synced, onCheckedChange = { scope.launch { settingsRepo.setLyricsSynced(it) } })
        }
        Text("Font size", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Slider(value = size, onValueChange = { scope.launch { settingsRepo.setLyricsFontSize(it) } }, valueRange = 0.8f..2f)
    }
}

@Composable
fun LibraryStorageSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("LIBRARY & STORAGE", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Cache is managed by the app and Coil.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Use Sync to import YouTube Music library.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun NotificationsSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("NOTIFICATIONS", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Media notification follows playback service.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun PrivacySettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("PRIVACY & SECURITY", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Cookie stored in encrypted preferences.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Diagnostics exclude credentials and signed URLs.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun BackupRestoreScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("BACKUP & RESTORE", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Settings can be exported as JSON without account cookies.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Button(onClick = {}) { Text("Export settings", fontFamily = FontFamily.Monospace) }
    }
}

@Composable
fun AdvancedDiagnosticsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("ADVANCED & DIAGNOSTICS", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("InnerTubeX commit: 9470423", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Package: ${context.packageName}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Playback transport: Direct/HLS", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun AboutScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("AURALISTUNE", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("A retro-inspired YouTube Music client.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Version 1.0", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Package: ${context.packageName}", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Backend: InnerTubeX 9470423", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("Independent third-party app; not affiliated with Google or YouTube.", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}

@Composable
fun LicensesScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    Column(Modifier.fillMaxSize().background(colors.background).padding(12.dp)) {
        Text("OPEN SOURCE LICENSES", color = colors.primaryText, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
        Text("InnerTubeX - GPL-3.0", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("QuackJS - GPL-3.0", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("AndroidX Media3 - Apache 2.0", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Jetpack Compose - Apache 2.0", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
        Text("Ktor - Apache 2.0", color = colors.secondaryText, fontFamily = FontFamily.Monospace)
    }
}