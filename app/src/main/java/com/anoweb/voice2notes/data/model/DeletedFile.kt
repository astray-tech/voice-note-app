package com.anoweb.voice2notes.data.model

import com.anoweb.voice2notes.domain.model.RecordingQuality


/**
 * Author: Mahmood Ahmad
 */


data class DeletedFile(
    val id: Long = 0L,
    val originalTitle: String,
    val filePath: String,
    val duration: Long,
    val fileSize: Long,
    val createdAt: Long,
    val recordingDate: String,
    val recordingTime: String,
    val language: String,
    val quality: RecordingQuality,
    val isImportant: Boolean,
    val notes: String,
    val tags: List<String>,
    val transcription: String,
    val transcriptionStatus: String,
    val transcriptionConfidence: Float,
    val deletedAt: Long
)