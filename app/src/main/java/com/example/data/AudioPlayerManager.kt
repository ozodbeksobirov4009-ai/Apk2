package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

data class PlayerState(
    val queue: List<MusicTrack> = emptyList(),
    val index: Int = -1,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0,
    val speed: Float = 1.0f,
    val error: String? = null,
    val streamUrl: String = "",
) {
    val current: MusicTrack? get() = queue.getOrNull(index)
    val isActive: Boolean get() = current != null
}

class AudioPlayerManager(
    private val context: Context,
    private val cookieJar: PersistentCookieJar,
    private val baseUrlProvider: () -> String,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    fun playTrack(track: MusicTrack, queue: List<MusicTrack> = listOf(track)) {
        val base = baseUrlProvider().trimEnd('/')
        val url = "$base/api/media/${Uri.encode(track.chat)}/${track.msg}"
        val idx = queue.indexOfFirst { it.chat == track.chat && it.msg == track.msg }.takeIf { it >= 0 } ?: 0
        val effectiveQueue = if (queue.isEmpty()) listOf(track) else queue

        if (_state.value.streamUrl == url && mediaPlayer != null) {
            togglePlayPause()
            return
        }

        releasePlayer()
        _state.value = PlayerState(
            queue = effectiveQueue,
            index = idx,
            isBuffering = true,
            isPlaying = false,
            durationMs = track.dur * 1000,
            speed = _state.value.speed,
            streamUrl = url,
        )

        val headers = mutableMapOf<String, String>()
        url.toHttpUrlOrNull()?.let { httpUrl ->
            val cookie = cookieJar.cookieHeaderFor(httpUrl)
            if (cookie.isNotEmpty()) headers["Cookie"] = cookie
        }

        runCatching {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, Uri.parse(url), headers)
                setOnPreparedListener { player ->
                    applySpeed(player, _state.value.speed)
                    player.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = player.duration.takeIf { d -> d > 0 } ?: it.durationMs,
                            error = null,
                        )
                    }
                    startTicker()
                }
                setOnCompletionListener {
                    next()
                }
                setOnErrorListener { _, _, _ ->
                    _state.update {
                        it.copy(isBuffering = false, isPlaying = false, error = "AUDIO_ERROR")
                    }
                    stopTicker()
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp
        }.onFailure {
            _state.update { it.copy(isBuffering = false, isPlaying = false, error = "AUDIO_ERROR") }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.isPlaying) {
                mp.pause()
                stopTicker()
                _state.update { it.copy(isPlaying = false) }
            } else {
                mp.start()
                _state.update { it.copy(isPlaying = true) }
                startTicker()
            }
        }
    }

    fun seekTo(ms: Int) {
        val mp = mediaPlayer ?: return
        val clamped = ms.coerceIn(0, _state.value.durationMs.coerceAtLeast(1))
        runCatching {
            mp.seekTo(clamped)
            _state.update { it.copy(positionMs = clamped) }
        }
    }

    fun skipBy(deltaMs: Int) {
        seekTo(_state.value.positionMs + deltaMs)
    }

    fun cycleSpeed() {
        val next = when (_state.value.speed) {
            1.0f -> 1.25f
            1.25f -> 1.5f
            1.5f -> 2.0f
            else -> 1.0f
        }
        _state.update { it.copy(speed = next) }
        mediaPlayer?.let { applySpeed(it, next) }
    }

    fun next() {
        val s = _state.value
        if (s.queue.isEmpty()) {
            stop()
            return
        }
        val nextIdx = s.index + 1
        if (nextIdx in s.queue.indices) {
            playTrack(s.queue[nextIdx], s.queue)
        } else {
            _state.update { it.copy(isPlaying = false, positionMs = 0) }
            stopTicker()
        }
    }

    fun prev() {
        val s = _state.value
        if (s.positionMs > 4000) {
            seekTo(0)
            return
        }
        val prevIdx = s.index - 1
        if (prevIdx in s.queue.indices) {
            playTrack(s.queue[prevIdx], s.queue)
        } else {
            seekTo(0)
        }
    }

    fun stop() {
        releasePlayer()
        _state.value = PlayerState()
    }

    private fun applySpeed(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                player.playbackParams = player.playbackParams.setSpeed(speed)
            }
        }
    }

    private fun startTicker() {
        stopTicker()
        tickerJob = scope.launch {
            while (true) {
                val mp = mediaPlayer
                if (mp != null && runCatching { mp.isPlaying }.getOrDefault(false)) {
                    val pos = runCatching { mp.currentPosition }.getOrDefault(0)
                    _state.update { it.copy(positionMs = pos) }
                }
                delay(250L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun releasePlayer() {
        stopTicker()
        runCatching {
            mediaPlayer?.stop()
        }
        runCatching {
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }
}
