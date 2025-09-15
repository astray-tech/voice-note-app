package com.anoweb.voice2notes.domain.model


/**
 * Author: Mahmood Ahmad
 */


data class TranscriptionState(
    val isTranscribing: Boolean = false,
    val progress: Float = 0f,
    val transcription: String = "",
    val error: String? = null,
    val recordingId: Long? = null,
    val showDialog: Boolean = false,
    val isCompleted: Boolean = false
)