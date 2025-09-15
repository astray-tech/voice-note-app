package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import javax.inject.Inject
import javax.inject.Singleton
/**
 * Author: Mahmood Ahmad
 */

@Singleton
class MoveRecordingsToFolderUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
) {
    suspend operator fun invoke(recordingIds: List<Long>, folderId: Long): Result<Unit> {
        return try {
            repository.moveRecordingsToFolder(recordingIds, folderId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}