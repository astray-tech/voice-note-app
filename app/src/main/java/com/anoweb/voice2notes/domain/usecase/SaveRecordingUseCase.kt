package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.model.RecordingQuality
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import com.anoweb.voice2notes.domain.utils.DateTimeFormatter
import com.anoweb.voice2notes.domain.utils.FileUtils


/**
 * Author: Mahmood Ahmad
 */


class SaveRecordingUseCase(
    private val repository: AudioRecordingRepository
)
{
    suspend operator fun invoke(
        filePath: String,
        duration: Long,
        customTitle: String? = null,
        language: String = "English",
        quality: RecordingQuality = RecordingQuality.MEDIUM,
        isImportant: Boolean = false,
        notes: String = "",
        tags: List<String> = emptyList(),
        folderId: Long = 1L
    ): Result<Long> {
        return try {
            val timestamp = DateTimeFormatter.getCurrentTimestamp()
            val title = customTitle ?: FileUtils.generateRecordingTitle(timestamp)
            val fileSize = FileUtils.getFileSize(filePath)

            val recording = AudioRecording(
                title = title,
                filePath = filePath,
                duration = duration,
                fileSize = fileSize,
                createdAt = timestamp,
                recordingDate = DateTimeFormatter.formatDate(timestamp),
                recordingTime = DateTimeFormatter.formatTime(timestamp),
                language = language,
                quality = quality,
                isImportant = isImportant,
                notes = notes,
                tags = tags,
                folderId = folderId,
            )

            val id = repository.saveRecording(recording)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
