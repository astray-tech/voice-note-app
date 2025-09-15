package com.anoweb.voice2notes.domain.model


/**
 * Author: Mahmood Ahmad
 */


sealed class ModelDownloadState {
    object NotStarted : ModelDownloadState()
    object Downloading : ModelDownloadState()
    object Completed : ModelDownloadState()
    data class Error(val message: String) : ModelDownloadState()
    object Cancelled : ModelDownloadState()
}