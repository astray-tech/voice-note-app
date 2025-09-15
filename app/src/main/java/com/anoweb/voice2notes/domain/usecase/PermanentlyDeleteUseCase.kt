package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Author: Mahmood Ahmad
 */


@Singleton
class PermanentlyDeleteUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
) {
    suspend operator fun invoke(recordingId: Long): Result<Unit> {
        return try {
            repository.permanentlyDelete(recordingId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}