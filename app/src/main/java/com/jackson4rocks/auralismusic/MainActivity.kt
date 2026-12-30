package com.jackson4rocks.auralismusic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jackson4rocks.auralismusic.data.SettingsRepository
import com.jackson4rocks.auralismusic.playback.PlayerManager
import com.jackson4rocks.auralismusic.ui.components.RetroBackground
import com.jackson4rocks.auralismusic.ui.components.RetroBottomBar
import com.jackson4rocks.auralismusic.ui.components.RetroMiniPlayer
import com.jackson4rocks.auralismusic.ui.screens.*
import com.jackson4rocks.auralismusic.ui.theme.AuralisTheme
import com.jackson4rocks.auralismusic.ui.theme.LocalAuralisColors

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val settingsRepo = SettingsRepository(applicationContext)
        PlayerManager.init(applicationContext)
        setContent {
            val themeName by settingsRepo.themeName.collectAsState(initial = "CRT Ivory")
            val swipeMin by settingsRepo.gestureSwipeMinimize.collectAsState(initial = true)
            val swipeExpand by settingsRepo.gestureSwipeExpand.collectAsState(initial = true)
            AuralisTheme(themeName = themeName) {
                val navController = rememberNavController()
                var playerExpanded by remember { mutableStateOf(false) }
                var dragOffset by remember { mutableStateOf(0f) }
                val scope = rememberCoroutineScope()

                Box(Modifier.fillMaxSize()) {
                    Scaffold(
                        bottomBar = {
                            val track by PlayerManager.currentTrack.collectAsState()
                            val isPlaying by PlayerManager.isPlaying.collectAsState()
                            val pos by PlayerManager.positionMs.collectAsState()
                            val dur by PlayerManager.durationMs.collectAsState()
                            Column {
                                Box(
                                    Modifier.then(
                                        if (swipeExpand) Modifier.pointerInput(Unit) {
                                            detectVerticalDragGestures(
                                                onDragEnd = {
                                                    if (dragOffset < -80f) playerExpanded = true
                                                    dragOffset = 0f
                                                },
                                                onVerticalDrag = { change, dragAmount ->
                                                    dragOffset += dragAmount
                                                    change.consume()
                                                },
                                            )
                                        } else Modifier,
                                    ),
                                ) {
                                    RetroMiniPlayer(
                                        title = track?.title,
                                        artist = track?.artists?.joinToString { it.name },
                                        thumbnail = track?.thumbnail,
                                        isPlaying = isPlaying,
                                        progress = if (dur > 0) pos.toFloat() / dur.toFloat() else 0f,
                                        onOpen = { playerExpanded = true },
                                        onToggle = { PlayerManager.togglePlayPause() },
                                    )
                                }
                                RetroBottomBar(
                                    current = navController.currentBackStackEntryAsState().value?.destination?.route,
                                    onNavigate = { route ->
                                        if (navController.currentBackStackEntry?.destination?.route != route) {
                                            navController.navigate(route)
                                        }
                                    },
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
                            composable("gestures") { RetroBackground { GesturesSettingsScreen(navController, settingsRepo) } }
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

                    if (playerExpanded) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(LocalAuralisColors.current.background)
                                .then(
                                    if (swipeMin) Modifier.pointerInput(Unit) {
                                        detectVerticalDragGestures(
                                            onDragEnd = {
                                                if (dragOffset > 120f) playerExpanded = false
                                                dragOffset = 0f
                                            },
                                            onVerticalDrag = { change, dragAmount ->
                                                if (dragAmount > 0) dragOffset += dragAmount
                                                change.consume()
                                            },
                                        )
                                    } else Modifier,
                                )
                                .padding(top = dragOffset.coerceAtLeast(0f).dp),
                        ) {
                            NowPlayingScreen(navController, settingsRepo)
                        }
                    }
                }
            }
        }
    }
}