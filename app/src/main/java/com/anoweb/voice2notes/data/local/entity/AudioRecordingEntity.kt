package com.anoweb.voice2notes.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


/**
 * Author: Mahmood Ahmad
 */

@Entity(tableName = "audio_recordings")
data class AudioRecordingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "title")
    val title: String,

    @ColumnInfo(name = "file_path")
    val filePath: String,

    @ColumnInfo(name = "duration")
    val duration: Long,

    @ColumnInfo(name = "file_size")
    val fileSize: Long,

    @ColumnInfo(name = "created_at")
    val createdAt: Long,

    @ColumnInfo(name = "recording_date")
    val recordingDate: String,

    @ColumnInfo(name = "recording_time")
    val recordingTime: String,

    @ColumnInfo(name = "language")
    val language: String,

    @ColumnInfo(name = "quality")
    val quality: String,

    @ColumnInfo(name = "is_important")
    val isImportant: Boolean,

    @ColumnInfo(name = "notes")
    val notes: String,

    @ColumnInfo(name = "tags")
    val tags: String, // JSON string of tags

    // New transcription fields
    @ColumnInfo(name = "transcription")
    val transcription: String = "",

    @ColumnInfo(name = "transcription_status")
    val transcriptionStatus: String = "PENDING", // PENDING, IN_PROGRESS, COMPLETED, FAILED

    @ColumnInfo(name = "transcription_confidence")
    val transcriptionConfidence: Float = 0f,

    // Add folder relationship
    @ColumnInfo(name = "folder_id")
    val folderId: Long = 1L // Default folder ID
)