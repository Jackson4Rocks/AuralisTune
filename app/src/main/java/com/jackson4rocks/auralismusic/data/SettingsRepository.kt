package com.jackson4rocks.auralismusic.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auralis_settings")

class SettingsRepository(private val context: Context) {
    private val themeKey = stringPreferencesKey("theme_name")
    private val playbackQualityKey = stringPreferencesKey("playback_quality")
    private val audioOnlyKey = booleanPreferencesKey("audio_only")
    private val playbackSpeedKey = floatPreferencesKey("playback_speed")
    private val skipSilenceKey = booleanPreferencesKey("skip_silence")
    private val autoplayKey = booleanPreferencesKey("autoplay")
    private val shuffleKey = booleanPreferencesKey("shuffle")
    private val repeatKey = intPreferencesKey("repeat_mode")
    private val resumeKey = booleanPreferencesKey("resume_playback")
    private val sleepTimerKey = intPreferencesKey("sleep_timer")
    private val audioFocusKey = booleanPreferencesKey("audio_focus")
    private val notificationKey = booleanPreferencesKey("media_notification")
    private val scanlinesKey = floatPreferencesKey("scanlines")
    private val ditherKey = floatPreferencesKey("dither")
    private val fontScaleKey = floatPreferencesKey("font_scale")
    private val amoledKey = booleanPreferencesKey("amoled")
    private val lyricsAutoKey = booleanPreferencesKey("lyrics_auto")
    private val lyricsSyncedKey = booleanPreferencesKey("lyrics_synced")
    private val lyricsFontSizeKey = floatPreferencesKey("lyrics_font_size")
    private val cacheClearKey = booleanPreferencesKey("cache_cleared")
    private val gestureSwipeMinimizeKey = booleanPreferencesKey("gesture_swipe_minimize")
    private val gestureSwipeExpandKey = booleanPreferencesKey("gesture_swipe_expand")
    private val gestureSwipeArtworkKey = booleanPreferencesKey("gesture_swipe_artwork")
    private val gestureDoubleTapSeekKey = booleanPreferencesKey("gesture_double_tap_seek")
    private val gestureHapticsKey = booleanPreferencesKey("gesture_haptics")

    val themeName: Flow<String> = context.dataStore.data.map { it[themeKey] ?: "CRT Ivory" }
    val playbackQuality: Flow<String> = context.dataStore.data.map { it[playbackQualityKey] ?: "Auto" }
    val audioOnly: Flow<Boolean> = context.dataStore.data.map { it[audioOnlyKey] ?: true }
    val playbackSpeed: Flow<Float> = context.dataStore.data.map { it[playbackSpeedKey] ?: 1f }
    val skipSilence: Flow<Boolean> = context.dataStore.data.map { it[skipSilenceKey] ?: false }
    val autoplay: Flow<Boolean> = context.dataStore.data.map { it[autoplayKey] ?: true }
    val shuffle: Flow<Boolean> = context.dataStore.data.map { it[shuffleKey] ?: false }
    val repeatMode: Flow<Int> = context.dataStore.data.map { it[repeatKey] ?: 0 }
    val resumePlayback: Flow<Boolean> = context.dataStore.data.map { it[resumeKey] ?: true }
    val sleepTimer: Flow<Int> = context.dataStore.data.map { it[sleepTimerKey] ?: 0 }
    val audioFocus: Flow<Boolean> = context.dataStore.data.map { it[audioFocusKey] ?: true }
    val mediaNotification: Flow<Boolean> = context.dataStore.data.map { it[notificationKey] ?: true }
    val scanlines: Flow<Float> = context.dataStore.data.map { it[scanlinesKey] ?: 0.65f }
    val dither: Flow<Float> = context.dataStore.data.map { it[ditherKey] ?: 1f }
    val fontScale: Flow<Float> = context.dataStore.data.map { it[fontScaleKey] ?: 1f }
    val amoled: Flow<Boolean> = context.dataStore.data.map { it[amoledKey] ?: true }
    val lyricsAuto: Flow<Boolean> = context.dataStore.data.map { it[lyricsAutoKey] ?: true }
    val lyricsSynced: Flow<Boolean> = context.dataStore.data.map { it[lyricsSyncedKey] ?: true }
    val lyricsFontSize: Flow<Float> = context.dataStore.data.map { it[lyricsFontSizeKey] ?: 1f }
    val gestureSwipeMinimize: Flow<Boolean> = context.dataStore.data.map { it[gestureSwipeMinimizeKey] ?: true }
    val gestureSwipeExpand: Flow<Boolean> = context.dataStore.data.map { it[gestureSwipeExpandKey] ?: true }
    val gestureSwipeArtwork: Flow<Boolean> = context.dataStore.data.map { it[gestureSwipeArtworkKey] ?: true }
    val gestureDoubleTapSeek: Flow<Boolean> = context.dataStore.data.map { it[gestureDoubleTapSeekKey] ?: true }
    val gestureHaptics: Flow<Boolean> = context.dataStore.data.map { it[gestureHapticsKey] ?: true }

    suspend fun setThemeName(name: String) = context.dataStore.edit { it[themeKey] = name }
    suspend fun setPlaybackQuality(v: String) = context.dataStore.edit { it[playbackQualityKey] = v }
    suspend fun setAudioOnly(v: Boolean) = context.dataStore.edit { it[audioOnlyKey] = v }
    suspend fun setPlaybackSpeed(v: Float) = context.dataStore.edit { it[playbackSpeedKey] = v }
    suspend fun setSkipSilence(v: Boolean) = context.dataStore.edit { it[skipSilenceKey] = v }
    suspend fun setAutoplay(v: Boolean) = context.dataStore.edit { it[autoplayKey] = v }
    suspend fun setShuffle(v: Boolean) = context.dataStore.edit { it[shuffleKey] = v }
    suspend fun setRepeatMode(v: Int) = context.dataStore.edit { it[repeatKey] = v }
    suspend fun setResumePlayback(v: Boolean) = context.dataStore.edit { it[resumeKey] = v }
    suspend fun setSleepTimer(v: Int) = context.dataStore.edit { it[sleepTimerKey] = v }
    suspend fun setAudioFocus(v: Boolean) = context.dataStore.edit { it[audioFocusKey] = v }
    suspend fun setMediaNotification(v: Boolean) = context.dataStore.edit { it[notificationKey] = v }
    suspend fun setScanlines(v: Float) = context.dataStore.edit { it[scanlinesKey] = v }
    suspend fun setDither(v: Float) = context.dataStore.edit { it[ditherKey] = v }
    suspend fun setFontScale(v: Float) = context.dataStore.edit { it[fontScaleKey] = v }
    suspend fun setAmoled(v: Boolean) = context.dataStore.edit { it[amoledKey] = v }
    suspend fun setLyricsAuto(v: Boolean) = context.dataStore.edit { it[lyricsAutoKey] = v }
    suspend fun setLyricsSynced(v: Boolean) = context.dataStore.edit { it[lyricsSyncedKey] = v }
    suspend fun setLyricsFontSize(v: Float) = context.dataStore.edit { it[lyricsFontSizeKey] = v }
    suspend fun setGestureSwipeMinimize(v: Boolean) = context.dataStore.edit { it[gestureSwipeMinimizeKey] = v }
    suspend fun setGestureSwipeExpand(v: Boolean) = context.dataStore.edit { it[gestureSwipeExpandKey] = v }
    suspend fun setGestureSwipeArtwork(v: Boolean) = context.dataStore.edit { it[gestureSwipeArtworkKey] = v }
    suspend fun setGestureDoubleTapSeek(v: Boolean) = context.dataStore.edit { it[gestureDoubleTapSeekKey] = v }
    suspend fun setGestureHaptics(v: Boolean) = context.dataStore.edit { it[gestureHapticsKey] = v }
}