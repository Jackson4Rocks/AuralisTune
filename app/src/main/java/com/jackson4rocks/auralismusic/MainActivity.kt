package com.jackson4rocks.auralismusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroBackground
import com.jackson4rocks.auralismusic.ui.components.RetroBottomBar
import com.jackson4rocks.auralismusic.ui.components.RetroMiniPlayer
import com.jackson4rocks.auralismusic.ui.screens.*
import com.jackson4rocks.auralismusic.ui.theme.AuralisTheme
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisThemeName

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsRepo = SettingsRepository(applicationContext)
        PlayerManager.init(applicationContext)
        setContent {
            val themeName by settingsRepo.themeName.collectAsState(initial = "CRT Ivory")
            AuralisTheme(themeName = themeName) {
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()
                Scaffold(
                    bottomBar = {
                        val track by PlayerManager.currentTrack.collectAsState()
                        val isPlaying by PlayerManager.isPlaying.collectAsState()
                        val pos by PlayerManager.positionMs.collectAsState()
                        val dur by PlayerManager.durationMs.collectAsState()
                        Column {
                            RetroMiniPlayer(
                                title = track?.title,
                                artist = track?.artists?.joinToString { it.name },
                                thumbnail = track?.thumbnail,
                                isPlaying = isPlaying,
                                progress = if (dur > 0) pos.toFloat() / dur.toFloat() else 0f,
                                onOpen = { navController.navigate("nowplaying") },
                                onToggle = { PlayerManager.togglePlayPause() },
                            )
                            RetroBottomBar(
                                current = navController.currentBackStackEntryAsState().value?.destination?.route,
                                onNavigate = { route -> if (navController.currentBackStackEntry?.destination?.route != route) navController.navigate(route) },
                            )
                        }
                    },
                    containerColor = LocalAuralisColors.current.background,
                ) { padding ->
                    NavHost(
                        navController = navController,
                        startDestination = "home",
                        modifier = Modifier.padding(padding),
                    ) {
                        composable("home") { RetroBackground { HomeScreen(navController, settingsRepo) } }
                        composable("explore") { RetroBackground { ExploreScreen(navController, settingsRepo) } }
                        composable("search") { RetroBackground { SearchScreen(navController, settingsRepo) } }
                        composable("library") { RetroBackground { LibraryScreen(navController, settingsRepo) } }
                        composable("artist/{id}") { backStack -> ArtistScreen(navController, settingsRepo, backStack.arguments?.getString("id").orEmpty()) }
                        composable("album/{id}") { backStack -> AlbumScreen(navController, settingsRepo, backStack.arguments?.getString("id").orEmpty()) }
                        composable("playlist/{id}") { backStack -> PlaylistScreen(navController, settingsRepo, backStack.arguments?.getString("id").orEmpty()) }
                        composable("nowplaying") { RetroBackground { NowPlayingScreen(navController, settingsRepo) } }
                        composable("queue") { RetroBackground { QueueScreen(navController, settingsRepo) } }
                        composable("settings") { RetroBackground { SettingsScreen(navController, settingsRepo) } }
                        composable("account") { RetroBackground { AccountScreen(navController, settingsRepo) } }
                        composable("sync") { RetroBackground { SyncScreen(navController, settingsRepo) } }
                        composable("appearance") { RetroBackground { AppearanceScreen(navController, settingsRepo) } }
                        composable("playback") { RetroBackground { PlaybackSettingsScreen(navController, settingsRepo) } }
                        composable("audio") { RetroBackground { AudioSettingsScreen(navController, settingsRepo) } }
                        composable("lyrics") { RetroBackground { LyricsSettingsScreen(navController, settingsRepo) } }
                        composable("librarystorage") { RetroBackground { LibraryStorageSettingsScreen(navController, settingsRepo) } }
                        composable("notifications") { RetroBackground { NotificationsSettingsScreen(navController, settingsRepo) } }
                        composable("privacy") { RetroBackground { PrivacySettingsScreen(navController, settingsRepo) } }
                        composable("backup") { RetroBackground { BackupRestoreScreen(navController, settingsRepo) } }
                        composable("advanced") { RetroBackground { AdvancedDiagnosticsScreen(navController, settingsRepo) } }
                        composable("about") { RetroBackground { AboutScreen(navController, settingsRepo) } }
                        composable("licenses") { RetroBackground { LicensesScreen(navController, settingsRepo) } }
                        composable("lyricsview") { RetroBackground { LyricsScreen(navController, settingsRepo) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomBar(navController: NavHostController) {
    val colors = LocalAuralisColors.current
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination?.route
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.surface)
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        listOf("home" to "Home", "search" to "Search", "library" to "Library").forEach { (route, label) ->
            Button(
                onClick = { if (current != route) navController.navigate(route) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (current == route) colors.accent else colors.surfaceVariant,
                    contentColor = colors.primaryText,
                ),
            ) {
                Text(text = label, fontFamily = FontFamily.Monospace)
            }
        }
    }
}