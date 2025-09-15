package com.anoweb.voice2notes.domain.model


/**
 * Author: Mahmood Ahmad
 */


data class RecordingCompletionState(
    val recordingId: Long? = null,
    val shouldStartTranscription: Boolean = false,
    val filePath: String? = null,
    val shouldNavigateToMain: Boolean = false
)