package com.anoweb.voice2notes.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


/**
 * Author: Mahmood Ahmad
 */


@Entity(tableName = "deleted_files")
data class DeletedFileEntity(
    @PrimaryKey
    val id: Long, // Same ID as original AudioRecording

    @ColumnInfo(name = "original_title")
    val originalTitle: String,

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
    val tags: String,

    @ColumnInfo(name = "transcription")
    val transcription: String,

    @ColumnInfo(name = "transcription_status")
    val transcriptionStatus: String,

    @ColumnInfo(name = "transcription_confidence")
    val transcriptionConfidence: Float,

    @ColumnInfo(name = "deleted_at")
    val deletedAt: Long // When it was deleted
)