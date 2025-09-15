package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Author: Mahmood Ahmad
 */


@Singleton
class DeleteFolderUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
) {
    suspend operator fun invoke(folderId: Long): Result<Unit> {
        return try {
            // Move all recordings from this folder to default folder before deleting
            val defaultFolder = repository.getDefaultFolder()
            if (defaultFolder != null) {
                repository.moveAllRecordingsFromFolderToFolder(folderId, defaultFolder.id)
            }
            repository.deleteFolder(folderId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}