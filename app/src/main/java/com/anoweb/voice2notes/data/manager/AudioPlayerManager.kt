package com.anoweb.voice2notes.data.manager

import android.media.MediaPlayer
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject


/**
 * Author: Mahmood Ahmad
 */


class AudioPlayerManager @Inject constructor() {
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    private var currentPosition = 0
    private var duration = 0

    private val _playbackState = MutableStateFlow(PlaybackState.STOPPED)
    val playbackState: StateFlow<PlaybackState> = _playbackState.asStateFlow()

    private val _currentPosition = MutableStateFlow(0)
    val currentPositionFlow: StateFlow<Int> = _currentPosition.asStateFlow()

    private val _duration = MutableStateFlow(0)
    val durationFlow: StateFlow<Int> = _duration.asStateFlow()

    // Add playback speed state
    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private var progressUpdateJob: Job? = null

    enum class PlaybackState {
        STOPPED, PLAYING, PAUSED, LOADING
    }

    fun playAudio(filePath: String): Result<Unit> {
        return try {
            _playbackState.value = PlaybackState.LOADING

            // Release previous player if exists
            releasePlayer()

            mediaPlayer = MediaPlayer().apply {
                setDataSource(filePath)
                prepareAsync()

                setOnPreparedListener { mp ->
                    this@AudioPlayerManager.duration = mp.duration
                    _duration.value = duration

                    // Apply current playback speed
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        mp.playbackParams = mp.playbackParams.setSpeed(_playbackSpeed.value)
                    }

                    mp.start()
                    this@AudioPlayerManager.isPlaying = true
                    _playbackState.value = PlaybackState.PLAYING
                    startProgressUpdates()
                }

                setOnCompletionListener {
                    _playbackState.value = PlaybackState.STOPPED
                    _currentPosition.value = 0
                    stopProgressUpdates()
                    this@AudioPlayerManager.isPlaying = false
                }

                setOnErrorListener { _, what, extra ->
                    _playbackState.value = PlaybackState.STOPPED
                    stopProgressUpdates()
                    true
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            _playbackState.value = PlaybackState.STOPPED
            Result.failure(e)
        }
    }

    fun pauseAudio(): Result<Unit> {
        return try {
            mediaPlayer?.let { player ->
                if (isPlaying) {
                    player.pause()
                    currentPosition = player.currentPosition
                    isPlaying = false
                    _playbackState.value = PlaybackState.PAUSED
                    stopProgressUpdates()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun resumeAudio(): Result<Unit> {
        return try {
            mediaPlayer?.let { player ->
                if (!isPlaying && _playbackState.value == PlaybackState.PAUSED) {
                    player.start()
                    isPlaying = true
                    _playbackState.value = PlaybackState.PLAYING
                    startProgressUpdates()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun stopAudio(): Result<Unit> {
        return try {
            mediaPlayer?.let { player ->
                if (isPlaying) {
                    player.stop()
                    player.prepare()
                }
                currentPosition = 0
                _currentPosition.value = 0
                isPlaying = false
                _playbackState.value = PlaybackState.STOPPED
                stopProgressUpdates()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun seekTo(position: Int): Result<Unit> {
        return try {
            mediaPlayer?.let { player ->
                player.seekTo(position)
                currentPosition = position
                _currentPosition.value = position
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sets the playback speed for the current audio
     * @param speed The playback speed (0.5f = half speed, 1.0f = normal speed, 2.0f = double speed)
     * Requires API level 23 (Android 6.0) or higher
     */
    fun setPlaybackSpeed(speed: Float): Result<Unit> {
        return try {
            // Validate speed range
            val validSpeed = speed.coerceIn(0.25f, 3.0f)
            _playbackSpeed.value = validSpeed

            mediaPlayer?.let { player ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    // For API 23+, use PlaybackParams
                    player.playbackParams = player.playbackParams.setSpeed(validSpeed)
                } else {
                    // For older versions, speed control is not supported
                    return Result.failure(
                        UnsupportedOperationException("Playback speed control requires Android 6.0 (API 23) or higher")
                    )
                }
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Gets the current playback speed
     */
    fun getCurrentPlaybackSpeed(): Float {
        return _playbackSpeed.value
    }

    /**
     * Resets playback speed to normal (1.0x)
     */
    fun resetPlaybackSpeed(): Result<Unit> {
        return setPlaybackSpeed(1.0f)
    }

    private fun startProgressUpdates() {
        progressUpdateJob?.cancel()
        progressUpdateJob = CoroutineScope(Dispatchers.Main).launch {
            while (isPlaying && mediaPlayer != null) {
                try {
                    val position = mediaPlayer?.currentPosition ?: 0
                    _currentPosition.value = position
                    delay(100) // Update every 100ms
                } catch (e: Exception) {
                    break
                }
            }
        }
    }

    private fun stopProgressUpdates() {
        progressUpdateJob?.cancel()
        progressUpdateJob = null
    }

    private fun releasePlayer() {
        stopProgressUpdates()
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
    }

    fun release() {
        releasePlayer()
        _playbackState.value = PlaybackState.STOPPED
        _currentPosition.value = 0
        _duration.value = 0
        _playbackSpeed.value = 1.0f
    }
}