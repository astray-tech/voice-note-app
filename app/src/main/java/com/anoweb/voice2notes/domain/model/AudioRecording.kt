package com.anoweb.voice2notes.domain.model


/**
 * Author: Mahmood Ahmad
 */


data class AudioRecording(
    val id: Long = 0L,
    val title: String,
    val filePath: String,
    val duration: Long, // in milliseconds
    val fileSize: Long, // in bytes
    val createdAt: Long, // timestamp
    val recordingDate: String, // formatted date (6/19/2025)
    val recordingTime: String, // formatted time (16:09)
    val language: String = "English",
    val quality: RecordingQuality = RecordingQuality.MEDIUM,
    val isImportant: Boolean = false,
    val notes: String = "",
    val tags: List<String> = emptyList(),
    val folderId: Long
)

