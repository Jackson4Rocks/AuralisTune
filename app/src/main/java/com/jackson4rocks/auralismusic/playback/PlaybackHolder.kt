package com.jackson4rocks.auralismusic.playback

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object PlaybackHolder {
    private val _currentVideoId = MutableStateFlow<String?>(null)
    val currentVideoIdFlow: StateFlow<String?> = _currentVideoId

    var currentVideoId: String?
        get() = _currentVideoId.value
        set(value) { _currentVideoId.value = value }
}