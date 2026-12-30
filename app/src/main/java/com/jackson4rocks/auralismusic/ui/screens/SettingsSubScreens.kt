package com.jackson4rocks.auralismusic.ui.screens

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SyncRepository
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.InnerTubeHolder
import com.jackson4rocks.auralismusic.ui.components.RetroButton
import com.jackson4rocks.auralismusic.ui.components.RetroDivider
import com.jackson4rocks.auralismusic.ui.components.RetroLabel
import com.jackson4rocks.auralismusic.ui.components.RetroScreen
import com.jackson4rocks.auralismusic.ui.components.RetroSettingRow
import com.jackson4rocks.auralismusic.ui.components.RetroTitle
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

private fun back(navController: NavController) { if (!navController.popBackStack()) navController.navigate("settings") }

@Composable
fun PlaybackSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val colors = LocalAuralisColors.current
    val scope = rememberCoroutineScope()
    val quality by settingsRepo.playbackQuality.collectAsState(initial = "Auto")
    val speed by settingsRepo.playbackSpeed.collectAsState(initial = 1f)
    val audioOnly by settingsRepo.audioOnly.collectAsState(initial = true)
    val skipSilence by settingsRepo.skipSilence.collectAsState(initial = false)
    val autoplay by settingsRepo.autoplay.collectAsState(initial = true)

    RetroScreen(title = "PLAYBACK", onBack = { back(navController) }) {
        RetroLabel("QUALITY")
        RetroSettingRow("Default playback quality", "Current: $quality") {
            RetroButton("CHANGE", { scope.launch { settingsRepo.setPlaybackQuality(if (quality == "Auto") "High" else "Auto") } })
        }
        RetroSettingRow("Audio only", "Prefer audio streams") {
            Switch(checked = audioOnly, onCheckedChange = { scope.launch { settingsRepo.setAudioOnly(it) } })
        }
        RetroSettingRow("Skip silence", "Skip silent passages when supported") {
            Switch(checked = skipSilence, onCheckedChange = { scope.launch { settingsRepo.setSkipSilence(it) } })
        }
        RetroSettingRow("Autoplay", "Continue with radio after the queue") {
            Switch(checked = autoplay, onCheckedChange = { scope.launch { settingsRepo.setAutoplay(it) } })
        }
        RetroDivider()
        RetroSettingRow("Playback speed", String.format("%.2fx", speed)) {
            Slider(value = speed, onValueChange = { scope.launch { settingsRepo.setPlaybackSpeed(it) } }, valueRange = 0.5f..2f, modifier = Modifier.fillMaxWidth(0.5f))
        }
    }
}

@Composable
fun AudioSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val scope = rememberCoroutineScope()
    val focus by settingsRepo.audioFocus.collectAsState(initial = true)
    val notification by settingsRepo.mediaNotification.collectAsState(initial = true)
    RetroScreen(title = "AUDIO & STREAMING", onBack = { back(navController) }) {
        RetroSettingRow("Audio focus", "Pause when another app takes focus") {
            Switch(checked = focus, onCheckedChange = { scope.launch { settingsRepo.setAudioFocus(it) } })
        }
        RetroSettingRow("Media notification", "Show playback notification and lock-screen controls") {
            Switch(checked = notification, onCheckedChange = { scope.launch { settingsRepo.setMediaNotification(it) } })
        }
        RetroDivider()
        RetroLabel("TRANSPORT")
        RetroLabel("Direct and HLS streams are resolved through InnerTubeX. SABR is not enabled.")
    }
}

@Composable
fun LyricsSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val scope = rememberCoroutineScope()
    val auto by settingsRepo.lyricsAuto.collectAsState(initial = true)
    val synced by settingsRepo.lyricsSynced.collectAsState(initial = true)
    val size by settingsRepo.lyricsFontSize.collectAsState(initial = 1f)
    RetroScreen(title = "LYRICS", onBack = { back(navController) }) {
        RetroSettingRow("Automatic lyrics", "Load lyrics from YouTube Music") {
            Switch(checked = auto, onCheckedChange = { scope.launch { settingsRepo.setLyricsAuto(it) } })
        }
        RetroSettingRow("Prefer synced lyrics", "Use timed lyrics when available") {
            Switch(checked = synced, onCheckedChange = { scope.launch { settingsRepo.setLyricsSynced(it) } })
        }
        RetroDivider()
        RetroSettingRow("Font size", String.format("%.1fx", size)) {
            Slider(value = size, onValueChange = { scope.launch { settingsRepo.setLyricsFontSize(it) } }, valueRange = 0.8f..2f, modifier = Modifier.fillMaxWidth(0.5f))
        }
    }
}

@Composable
fun LibraryStorageSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val context = LocalContext.current
    val syncRepo = androidx.compose.runtime.remember { SyncRepository(context) }
    RetroScreen(title = "LIBRARY & STORAGE", onBack = { back(navController) }) {
        RetroLabel("CACHE")
        RetroLabel("Cover art and metadata are cached automatically by Coil and the app.")
        Spacer(Modifier.height(12.dp))
        RetroLabel("LIBRARY")
        RetroLabel("Imported YouTube Music library is stored locally as JSON. No Room database is used.")
        Spacer(Modifier.height(12.dp))
        RetroButton("CLEAR SYNC DATA", { syncRepo.clear() })
    }
}

@Composable
fun NotificationsSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    RetroScreen(title = "NOTIFICATIONS", onBack = { back(navController) }) {
        RetroLabel("MEDIA NOTIFICATION")
        RetroLabel("Playback controls and artwork are provided by the Media3 session service.")
        Spacer(Modifier.height(12.dp))
        RetroLabel("LOCK SCREEN")
        RetroLabel("Title, artist and progress are shown when the playback service is active.")
    }
}

@Composable
fun PrivacySettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    RetroScreen(title = "PRIVACY & SECURITY", onBack = { back(navController) }) {
        RetroLabel("SESSION")
        RetroLabel("The YouTube Music cookie is stored in encrypted preferences and is never displayed in full.")
        Spacer(Modifier.height(12.dp))
        RetroLabel("DIAGNOSTICS")
        RetroLabel("Diagnostics exclude credentials, PO tokens and signed stream URLs.")
    }
}

@Composable
fun BackupRestoreScreen(navController: NavController, settingsRepo: SettingsRepository) {
    RetroScreen(title = "BACKUP & RESTORE", onBack = { back(navController) }) {
        RetroLabel("SETTINGS EXPORT")
        RetroLabel("Backups contain app preferences only and never include account cookies.")
        Spacer(Modifier.height(12.dp))
        RetroButton("EXPORT SETTINGS", { })
        Spacer(Modifier.height(8.dp))
        RetroButton("IMPORT SETTINGS", { })
    }
}

@Composable
fun AdvancedDiagnosticsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val context = LocalContext.current
    RetroScreen(title = "ADVANCED & DIAGNOSTICS", onBack = { back(navController) }) {
        RetroLabel("BUILD")
        RetroLabel("Package: ${context.packageName}")
        RetroLabel("InnerTubeX: 9470423")
        RetroLabel("Playback: AndroidX Media3 / ExoPlayer")
        Spacer(Modifier.height(12.dp))
        RetroLabel("PLAYBACK DIAGNOSTICS")
        RetroLabel("Current transport: Direct/HLS")
        RetroLabel("Recovery: stream re-resolution and stall watchdog enabled")
        RetroLabel("Credentials and stream URLs are not included in exports.")
    }
}

@Composable
fun AboutScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val context = LocalContext.current
    RetroScreen(title = "ABOUT", onBack = { back(navController) }) {
        RetroTitle("AuralisTune")
        RetroLabel("A retro-inspired YouTube Music client.")
        Spacer(Modifier.height(12.dp))
        RetroLabel("Version 1.0")
        RetroLabel("Package: ${context.packageName}")
        RetroLabel("Backend: InnerTubeX 9470423")
        Spacer(Modifier.height(12.dp))
        RetroButton("OPEN SOURCE LICENSES", { navController.navigate("licenses") })
        Spacer(Modifier.height(12.dp))
        RetroLabel("AuralisTune is an independent third-party application and is not affiliated with or endorsed by Google or YouTube.")
    }
}

@Composable
fun LicensesScreen(navController: NavController, settingsRepo: SettingsRepository) {
    RetroScreen(title = "LICENSES", onBack = { back(navController) }) {
        RetroLabel("InnerTubeX — GPL-3.0")
        RetroLabel("QuackJS — GPL-3.0")
        RetroLabel("AndroidX Media3 — Apache 2.0")
        RetroLabel("Jetpack Compose — Apache 2.0")
        RetroLabel("Ktor — Apache 2.0")
        RetroLabel("Coil — Apache 2.0")
    }
}
@Composable
fun GesturesSettingsScreen(navController: NavController, settingsRepo: SettingsRepository) {
    val scope = rememberCoroutineScope()
    val swipeMin by settingsRepo.gestureSwipeMinimize.collectAsState(initial = true)
    val swipeExpand by settingsRepo.gestureSwipeExpand.collectAsState(initial = true)
    val swipeArtwork by settingsRepo.gestureSwipeArtwork.collectAsState(initial = true)
    val doubleTap by settingsRepo.gestureDoubleTapSeek.collectAsState(initial = true)
    val haptics by settingsRepo.gestureHaptics.collectAsState(initial = true)
    RetroScreen(title = "GESTURES", onBack = { back(navController) }) {
        RetroSettingRow("Swipe down to minimize player", "Collapse the full player into the mini-player") {
            Switch(checked = swipeMin, onCheckedChange = { scope.launch { settingsRepo.setGestureSwipeMinimize(it) } })
        }
        RetroSettingRow("Swipe up to expand mini-player", "Open the full player from the mini-player") {
            Switch(checked = swipeExpand, onCheckedChange = { scope.launch { settingsRepo.setGestureSwipeExpand(it) } })
        }
        RetroSettingRow("Swipe artwork to change track", "Swipe left for next, right for previous") {
            Switch(checked = swipeArtwork, onCheckedChange = { scope.launch { settingsRepo.setGestureSwipeArtwork(it) } })
        }
        RetroSettingRow("Double-tap artwork to seek", "Double-tap left/right to seek, centre to play/pause") {
            Switch(checked = doubleTap, onCheckedChange = { scope.launch { settingsRepo.setGestureDoubleTapSeek(it) } })
        }
        RetroSettingRow("Haptic feedback", "Subtle vibration on player gestures") {
            Switch(checked = haptics, onCheckedChange = { scope.launch { settingsRepo.setGestureHaptics(it) } })
        }
    }
}
