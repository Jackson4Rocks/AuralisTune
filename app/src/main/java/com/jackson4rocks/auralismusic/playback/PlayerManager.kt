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

    val exoPlayer: ExoPlayer?
        get() = player

    private val _lyrics = MutableStateFlow<String?>(null)
    val lyrics: StateFlow<String?> = _lyrics.asStateFlow()

    private var lastPositionMs = 0L
    private var stallSinceMs = 0L
    private var recovering = false

    private val _shuffle = MutableStateFlow(false)
    val shuffle: StateFlow<Boolean> = _shuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(0) // 0 off, 1 one, 2 all
    val repeatMode: StateFlow<Int> = _repeatMode.asStateFlow()

    private val lastContext = AtomicReference<Context?>(null)

    fun init(context: Context) {
        if (player != null) return
        appContext = context.applicationContext
        lastContext.set(appContext)
        player = ExoPlayer.Builder(appContext!!)
            .setAudioAttributes(
                androidx.media3.common.AudioAttributes.Builder()
                    .setUsage(androidx.media3.common.C.USAGE_MEDIA)
                    .setContentType(androidx.media3.common.C.AUDIO_CONTENT_TYPE_MUSIC)
                    .build(),
                true,
            )
            .setHandleAudioBecomingNoisy(true)
            .build().apply {
            addListener(object : androidx.media3.common.Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _isPlaying.value = isPlaying
                }

                override fun onPlaybackStateChanged(state: Int) {
                    _durationMs.value = (duration.takeIf { it > 0 } ?: 0L)
                }

                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    scope.launch { recoverCurrent() }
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
                    val now = System.currentTimeMillis()
                    if (p.isPlaying) {
                        if (p.currentPosition == lastPositionMs) {
                            if (stallSinceMs == 0L) stallSinceMs = now
                            else if (now - stallSinceMs > 4000L && !recovering) {
                                recovering = true
                                scope.launch {
                                    recoverCurrent()
                                    kotlinx.coroutines.delay(2000)
                                    recovering = false
                                }
                            }
                        } else {
                            stallSinceMs = 0L
                        }
                    } else {
                        stallSinceMs = 0L
                    }
                    lastPositionMs = p.currentPosition
                }
                delay(500)
            }
        }
    }

    fun playNow(videoId: String, track: SongItem? = null, startPositionMs: Long = 0L) {
        val ctx = appContext ?: return
        try {
            val intent = android.content.Intent(ctx, PlaybackService::class.java)
            ctx.startService(intent)
        } catch (t: Throwable) {
            android.util.Log.e("PlayerManager", "startService failed", t)
        }
        scope.launch {
            try {
                val tube = InnerTubeHolder.ensure(ctx)
                val streams = InnerTubeHolder.streams
                val queueData = withContext(Dispatchers.IO) { tube.watchQueue(videoId = videoId) }
                val resolvedTrack = track ?: queueData.currentIndex?.let { queueData.items.items.getOrNull(it) }
                    ?: queueData.items.items.firstOrNull()
                val hints = ContentHints(wantVideo = false).withStreamCapabilities(
                    allowHls = true,
                    allowSabr = false,
                    allowProgressive = true,
                )
                val playable = withContext(Dispatchers.IO) { streams.resolve(videoId, hints) }
                val url: String
                val headers: Map<String, String>
                val mimeType: String?
                when (playable) {
                    is PlayableStream.Direct -> {
                        url = playable.audioUrl
                        headers = playable.stream.headers
                        mimeType = playable.stream.mimeType
                    }
                    is PlayableStream.Hls -> {
                        url = playable.url
                        headers = playable.stream.headers
                        mimeType = androidx.media3.common.MimeTypes.APPLICATION_M3U8
                    }
                    is PlayableStream.Sabr -> return@launch
                }
                val factory = DefaultHttpDataSource.Factory()
                    .setDefaultRequestProperties(headers)
                    .setConnectTimeoutMs(15_000)
                    .setReadTimeoutMs(20_000)
                    .setAllowCrossProtocolRedirects(true)
                val mediaItem = MediaItem.Builder()
                    .setUri(url)
                    .apply { if (mimeType != null) setMimeType(mimeType) }
                    .build()
                val mediaSource = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(factory).createMediaSource(mediaItem)
                player?.apply {
                    setMediaSource(mediaSource)
                    prepare()
                    if (startPositionMs > 0) seekTo(startPositionMs)
                    playWhenReady = true
                }
                _currentTrack.value = resolvedTrack
                _queue.value = queueData.items.items
                _currentIndex.value = queueData.currentIndex ?: 0
                PlaybackHolder.currentVideoId = videoId
                loadLyrics(videoId)
            } catch (t: Throwable) {
                android.util.Log.e("PlayerManager", "playNow failed for $videoId", t)
            }
        }
    }

    private suspend fun loadLyrics(videoId: String) {
        val ctx = appContext ?: return
        try {
            val tube = InnerTubeHolder.ensure(ctx)
            val lyrics = withContext(Dispatchers.IO) { tube.lyricsForVideo(videoId) }
            _lyrics.value = lyrics?.text
        } catch (t: Throwable) {
            android.util.Log.e("PlayerManager", "lyrics failed for $videoId", t)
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

    private suspend fun recoverCurrent() {
        val track = _currentTrack.value ?: return
        val pos = player?.currentPosition ?: 0L
        playNow(track.id, track, pos)
    }

    fun release() {
        player?.release()
        player = null
    }
}
