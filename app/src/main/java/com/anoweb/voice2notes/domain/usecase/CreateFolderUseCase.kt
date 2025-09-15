package com.anoweb.voice2notes.domain.usecase

import com.anoweb.voice2notes.data.local.entity.FolderEntity
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton


/**
 * Author: Mahmood Ahmad
 */


@Singleton
class CreateFolderUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
) {
    suspend operator fun invoke(folderName: String): Result<Long> {
        return try {
            val currentTime = System.currentTimeMillis()
            val dateFormat = SimpleDateFormat("M/d/yyyy", Locale.getDefault())
            val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

            val folder = FolderEntity(
                name = folderName.trim(),
                createdAt = currentTime,
                dateCreated = dateFormat.format(Date(currentTime)),
                timeCreated = timeFormat.format(Date(currentTime)),
                isDefault = false
            )

            val folderId = repository.createFolder(folder)
            Result.success(folderId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}