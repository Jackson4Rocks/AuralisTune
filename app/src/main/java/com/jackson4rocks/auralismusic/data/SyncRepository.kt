package com.jackson4rocks.auralismusic.data

import android.content.Context
import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.pages.BrowsePage
import com.metrolist.innertubex.pages.YTItem
import com.metrolist.innertubex.pages.browsePage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class SyncedItem(val id: String, val title: String, val subtitle: String, val thumbnail: String?)

@Serializable
data class SyncState(
    val lastSyncEpochMs: Long = 0L,
    val status: String = "Never synced",
    val likedSongs: List<SyncedItem> = emptyList(),
    val playlists: List<SyncedItem> = emptyList(),
    val albums: List<SyncedItem> = emptyList(),
    val artists: List<SyncedItem> = emptyList(),
    val history: List<SyncedItem> = emptyList(),
    val errors: List<String> = emptyList(),
    val log: List<String> = emptyList(),
)

class SyncRepository(private val context: Context) {
    private val file: File = File(context.filesDir, "auralis_sync.json")
    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }
    private val _state = MutableStateFlow(load())
    val state: StateFlow<SyncState> = _state.asStateFlow()

    private fun load(): SyncState = try {
        if (file.exists()) json.decodeFromString(file.readText()) else SyncState()
    } catch (_: Throwable) {
        SyncState()
    }

    private fun save(state: SyncState) {
        _state.value = state
        try { file.writeText(json.encodeToString(state)) } catch (_: Throwable) { }
    }

    private fun items(page: BrowsePage?): List<SyncedItem> =
        page?.sections?.flatMap { it.items }?.map { item: YTItem ->
            SyncedItem(item.id, item.title, "", item.thumbnail)
        } ?: emptyList()

    private fun now(): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date())

    suspend fun syncAll(innerTube: InnerTube, signedIn: Boolean): SyncState {
        if (!signedIn) {
            val state = _state.value.copy(status = "Sign in required", errors = listOf("Account cookie missing"))
            save(state)
            return state
        }
        val errors = mutableListOf<String>()
        val log = mutableListOf<String>()
        var liked = _state.value.likedSongs
        var playlists = _state.value.playlists
        var albums = _state.value.albums
        var artists = _state.value.artists
        var history = _state.value.history

        suspend fun run(label: String, browseId: String, assign: (List<SyncedItem>) -> Unit) {
            try {
                val page = withContext(Dispatchers.IO) { innerTube.browsePage(browseId, setLogin = true) }
                val found = items(page)
                assign(found)
                log.add("${now()} $label: imported ${found.size}")
            } catch (t: Throwable) {
                errors.add("$label: ${t.message ?: "failed"}")
                log.add("${now()} $label: failed ${t.message ?: ""}")
            }
        }

        run("Liked songs", "FEmusic_liked_songs") { liked = it }
        run("Playlists", "FEmusic_library_playlists") { playlists = it }
        run("Albums", "FEmusic_library_albums") { albums = it }
        run("Artists", "FEmusic_library_artists") { artists = it }
        run("History", "FEmusic_history") { history = it }

        val status = if (errors.isEmpty()) "Synced" else "Completed with errors"
        val state = SyncState(
            lastSyncEpochMs = System.currentTimeMillis(),
            status = status,
            likedSongs = liked,
            playlists = playlists,
            albums = albums,
            artists = artists,
            history = history,
            errors = errors,
            log = (_state.value.log + log).takeLast(100),
        )
        save(state)
        return state
    }

    suspend fun importPlaylist(innerTube: InnerTube, playlistId: String): SyncedItem? {
        // TODO: implement after playlistPage type refinement
        return null
}

    fun clear() = save(SyncState())
}