package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import java.io.File


/**
 * Author: Mahmood Ahmad
 */


class DeleteRecordingUseCase(
    private val repository: AudioRecordingRepository
) {
    suspend operator fun invoke(id: Long, deleteFile: Boolean = true): Result<Unit> {
        return try {
            if (deleteFile) {
                val recording = repository.getRecordingById(id)
                recording?.let { rec ->
                    File(rec.filePath).delete()
                }
            }
            repository.deleteRecording(id)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}