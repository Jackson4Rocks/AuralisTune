package com.jackson4rocks.auralismusic.playback

import android.content.Context
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.metrolist.innertubex.extraction.ContentHints
import com.metrolist.innertubex.extraction.PlayableStream
import com.metrolist.innertubex.pages.SongItem
import com.metrolist.innertubex.pages.lyricsForVideo
import com.metrolist.innertubex.pages.watchQueue
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicReference


object PlayerManager {
    private var player: ExoPlayer? = null
    private var appContext: Context? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var positionJob: Job? = null

    private val _queue = MutableStateFlow<List<SongItem>>(emptyList())
    val queue: StateFlow<List<SongItem>> = _queue.asStateFlow()

    private val _currentIndex = MutableStateFlow<Int?>(null)
    val currentIndex: StateFlow<Int?> = _currentIndex.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _currentTrack = MutableStateFlow<SongItem?>(null)
    val currentTrack: StateFlow<SongItem?> = _currentTrack.asStateFlow()

    private val _lyrics = MutableStateFlow<String?>(null)
    val lyrics: StateFlow<String?> = _lyrics.asStateFlow()

    private val _shuffle = MutableStateFlow(false)
    val shuffle: StateFlow<Boolean> = _shuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(0) // 0 off, 1 one, 2 all
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val lastContext = AtomicReference<Context?>(null)

    fun init(context: Context) {
        if (player != null) return
        appContext = context.applicationContext
        lastContext.set(appContext)
        player = ExoPlayer.Builder(appContext!!).build().apply {
            addListener(object : androidx.media3.common.Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                }

                override fun onPlaybackStateChanged(state: Int) {
                    _durationMs.value = (duration.takeIf { it > 0 } ?: 0L)
                }
            })
        }
        startPositionUpdates()
    }

    private fun startPositionUpdates() {
        positionJob?.cancel()
        positionJob = scope.launch {
            while (true) {
                val p = player
                if (p != null) {
                    _positionMs.value = p.currentPosition
                    _durationMs.value = p.duration.takeIf { it > 0 } ?: _durationMs.value
                }
                delay(500)
            }
        }
    }

    fun playNow(videoId: String, track: SongItem? = null) {
        val ctx = appContext ?: return
        scope.launch {
            try {
                val tube = InnerTubeHolder.ensure(ctx)
                val streams = InnerTubeHolder.streams
                val queueData = withContext(Dispatchers.IO) { tube.watchQueue(videoId = videoId) }
                val resolvedTrack = track ?: queueData.currentIndex?.let { queueData.items.items.getOrNull(it) }
                    ?: queueData.items.items.firstOrNull()
                val hints = ContentHints(wantVideo = false).withStreamCapabilities(allowSabr = false)
                val playable = withContext(Dispatchers.IO) { streams.resolve(videoId, hints) }
                val url: String
                val headers: Map<String, String>
                when (playable) {
                    is PlayableStream.Direct -> {
                        url = playable.audioUrl
                        headers = playable.stream.headers
                    }
                    is PlayableStream.Hls -> {
                        url = playable.url
                        headers = playable.stream.headers
                    }
                    is PlayableStream.Sabr -> return@launch
                }
                val factory = DefaultHttpDataSource.Factory().setDefaultRequestProperties(headers)
                val mediaItem = MediaItem.fromUri(url)
                val mediaSource = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(factory).createMediaSource(mediaItem)
                player?.apply {
                    setMediaSource(mediaSource)
                    prepare()
                    playWhenReady = true
                }
                _currentTrack.value = resolvedTrack
                _queue.value = queueData.items.items
                _currentIndex.value = queueData.currentIndex ?: 0
                PlaybackHolder.currentVideoId = videoId
                loadLyrics(videoId)
            } catch (_: Throwable) {
            }
        }
    }

    private suspend fun loadLyrics(videoId: String) {
        val ctx = appContext ?: return
        try {
            val tube = InnerTubeHolder.ensure(ctx)
            val lyrics = withContext(Dispatchers.IO) { tube.lyricsForVideo(videoId) }
            _lyrics.value = lyrics?.text
        } catch (_: Throwable) {
            _lyrics.value = null
        }
    }

    fun playQueue(items: List<SongItem>, startIndex: Int = 0) {
        if (items.isEmpty()) return
        val idx = startIndex.coerceIn(0, items.lastIndex)
        _queue.value = items
        _currentIndex.value = idx
        playNow(items[idx].id, items[idx])
    }

    fun togglePlayPause() {
        val p = player ?: return
        if (p.isPlaying) p.pause() else p.play()
    }

    fun next() {
        val q = _queue.value
        val idx = _currentIndex.value ?: return
        if (q.isEmpty()) return
        val nextIdx = if (_shuffle.value) q.indices.random() else (idx + 1) % q.size
        if (nextIdx == idx && q.size == 1) return
        _currentIndex.value = nextIdx
        playNow(q[nextIdx].id, q[nextIdx])
    }

    fun previous() {
        val q = _queue.value
        val idx = _currentIndex.value ?: return
        if (q.isEmpty()) return
        val prevIdx = if (idx == 0) q.lastIndex else idx - 1
        _currentIndex.value = prevIdx
        playNow(q[prevIdx].id, q[prevIdx])
    }

    fun seekTo(ms: Long) {
        player?.seekTo(ms)
    }

    fun toggleShuffle() {
        _shuffle.value = !_shuffle.value
    }

    fun cycleRepeat() {
        _repeatMode.value = (_repeatMode.value + 1) % 3
    }

    fun setQueue(items: List<SongItem>) {
        _queue.value = items
        if (_currentIndex.value == null && items.isNotEmpty()) _currentIndex.value = 0
    }

    fun removeFromQueue(index: Int) {
        val q = _queue.value.toMutableList()
        if (index in q.indices) {
            q.removeAt(index)
            _queue.value = q
            val cur = _currentIndex.value
            if (cur != null) {
                if (index < cur) _currentIndex.value = cur - 1
                else if (index == cur && q.isNotEmpty()) {
                    val newIdx = cur.coerceAtMost(q.lastIndex)
                    _currentIndex.value = newIdx
                    playNow(q[newIdx].id, q[newIdx])
                }
            }
        }
    }

    fun clearQueue() {
        player?.stop()
        _queue.value = emptyList()
        _currentIndex.value = null
        _currentTrack.value = null
    }

    fun release() {
        player?.release()
        player = null
    }
}
