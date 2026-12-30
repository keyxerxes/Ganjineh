package com.example.audio

import android.media.AudioAttributes
import android.media.MediaPlayer
import com.example.domain.model.RecitationTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class AudioPlaybackState(
    val poemId: Int? = null,
    val track: RecitationTrack? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val activeCoupletIndex: Int? = null,
    val errorMessage: String? = null
)

class RecitationAudioPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var progressJob: Job? = null

    private val _state = MutableStateFlow(AudioPlaybackState())
    val state: StateFlow<AudioPlaybackState> = _state.asStateFlow()

    fun playTrack(poemId: Int, track: RecitationTrack) {
        val current = _state.value
        if (current.poemId == poemId && current.track?.id == track.id && mediaPlayer != null && current.errorMessage == null) {
            togglePlayPause()
            return
        }

        stop()
        _state.value = AudioPlaybackState(
            poemId = poemId,
            track = track,
            isBuffering = true
        )

        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(track.mp3Url)
                setOnPreparedListener { mp ->
                    mp.start()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = true,
                            durationMs = mp.duration.toLong().coerceAtLeast(0L)
                        )
                    }
                    startProgressTicker()
                }
                setOnCompletionListener {
                    progressJob?.cancel()
                    _state.update {
                        it.copy(
                            isPlaying = false,
                            positionMs = it.durationMs,
                            activeCoupletIndex = null
                        )
                    }
                }
                setOnErrorListener { _, _, _ ->
                    progressJob?.cancel()
                    _state.update {
                        it.copy(
                            isBuffering = false,
                            isPlaying = false,
                            errorMessage = "پخش فایل صوتی با خطا مواجه شد"
                        )
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = player
        } catch (e: Exception) {
            _state.update {
                it.copy(
                    isBuffering = false,
                    isPlaying = false,
                    errorMessage = "امکان بارگذاری صوت وجود ندارد"
                )
            }
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer ?: return
        if (_state.value.isBuffering) return
        if (mp.isPlaying) {
            mp.pause()
            progressJob?.cancel()
            _state.update { it.copy(isPlaying = false) }
        } else {
            mp.start()
            _state.update { it.copy(isPlaying = true) }
            startProgressTicker()
        }
    }

    fun seekTo(positionMs: Long) {
        val mp = mediaPlayer ?: return
        if (_state.value.isBuffering) return
        mp.seekTo(positionMs.toInt())
        updatePositionState(positionMs)
    }

    fun stop() {
        progressJob?.cancel()
        progressJob = null
        try {
            mediaPlayer?.stop()
        } catch (_: Exception) {
        }
        try {
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
        _state.value = AudioPlaybackState()
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && mp.isPlaying) {
                    updatePositionState(mp.currentPosition.toLong())
                }
                delay(250)
            }
        }
    }

    private fun updatePositionState(posMs: Long) {
        val syncPoints = _state.value.track?.syncPoints.orEmpty()
        val couplet = if (syncPoints.isNotEmpty()) {
            syncPoints.entries
                .filter { it.value <= posMs }
                .maxByOrNull { it.value }
                ?.key
        } else {
            null
        }
        _state.update {
            it.copy(
                positionMs = posMs,
                activeCoupletIndex = couplet
            )
        }
    }
}
