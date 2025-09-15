package com.anoweb.voice2notes.domain.model


/**
 * Author: Mahmood Ahmad
 */


data class DownloadProgress(
    val progress: Float = 0f,
    val downloadedBytes: Long = 0L,
    val totalBytes: Long = 0L,
    val speed: String = "0 MB/s"
)