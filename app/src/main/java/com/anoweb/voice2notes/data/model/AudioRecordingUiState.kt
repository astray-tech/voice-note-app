package com.anoweb.voice2notes.data.model

import com.anoweb.voice2notes.data.manager.AudioPlayerManager
import com.anoweb.voice2notes.data.manager.AudioRecordingManager
import com.anoweb.voice2notes.domain.model.AudioRecording

/**
 * Author: Mahmood Ahmad
 */


data class AudioRecordingUiState(
    val recordingState: AudioRecordingManager.RecordingState = AudioRecordingManager.RecordingState.IDLE,
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val duration: Long = 0L,
    val lastRecordingPath: String? = null,
    val savedRecordings: List<AudioRecording> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val recordingSaved: Boolean = false,
    // Add playback state
    val playbackState: AudioPlayerManager.PlaybackState = AudioPlayerManager.PlaybackState.STOPPED,
    val currentPlaybackPosition: Int = 0,
    val playbackDuration: Int = 0,
    val playbackProgress: Float = 0f
)