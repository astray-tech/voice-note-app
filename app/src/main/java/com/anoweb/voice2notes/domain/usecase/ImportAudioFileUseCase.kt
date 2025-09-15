package com.anoweb.voice2notes.domain.usecase

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.repository.AudioRecordingRepository
import com.anoweb.voice2notes.domain.utils.DateTimeFormatter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


/**
 * Author: Mahmood Ahmad
 */


class ImportAudioFileUseCase @Inject constructor(
    private val repository: AudioRecordingRepository
)
{
    suspend operator fun invoke(
        uri: Uri,
        context: Context,
        customTitle: String? = null,
        isImportant: Boolean = false,
        notes: String = "",
        tags: List<String> = emptyList(),
        folderId: Long = 1L
    ): Result<Long> {
        return try {
            // Copy file to app's internal storage
            val internalFile = copyUriToInternalStorage(uri, context)

            // Get file metadata
            val duration = getAudioDuration(internalFile.absolutePath, context)
            val fileSize = internalFile.length()
            val timestamp = DateTimeFormatter.getCurrentTimestamp()
            val title = customTitle ?: generateTitleFromUri(uri, context)

            val recording = AudioRecording(
                title = title,
                filePath = internalFile.absolutePath,
                duration = duration,
                fileSize = fileSize,
                createdAt = timestamp,
                recordingDate = DateTimeFormatter.formatDate(timestamp),
                recordingTime = DateTimeFormatter.formatTime(timestamp),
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

    private suspend fun copyUriToInternalStorage(uri: Uri, context: Context): File {
        return withContext(Dispatchers.IO) {
            val contentResolver = context.contentResolver
            val fileName = getFileName(uri, context) ?: "imported_audio_${System.currentTimeMillis()}.mp3"
            val internalDir = File(context.filesDir, "audio_recordings")

            if (!internalDir.exists()) {
                internalDir.mkdirs()
            }

            val destinationFile = File(internalDir, fileName)

            contentResolver.openInputStream(uri)?.use { inputStream ->
                destinationFile.outputStream().use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            } ?: throw Exception("Failed to open input stream")

            destinationFile
        }
    }

    private fun getFileName(uri: Uri, context: Context): String? {
        return when (uri.scheme) {
            "content" -> {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    if (it.moveToFirst()) {
                        val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIndex >= 0) {
                            it.getString(nameIndex)
                        } else null
                    } else null
                }
            }
            "file" -> File(uri.path!!).name
            else -> null
        }
    }

    private fun generateTitleFromUri(uri: Uri, context: Context): String {
        val fileName = getFileName(uri, context)
        return fileName?.substringBeforeLast('.') ?: "Imported Audio ${System.currentTimeMillis()}"
    }

    private suspend fun getAudioDuration(filePath: String, context: Context): Long {
        return withContext(Dispatchers.IO) {
            try {
                val mediaMetadataRetriever = MediaMetadataRetriever()
                mediaMetadataRetriever.setDataSource(filePath)
                val duration = mediaMetadataRetriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                mediaMetadataRetriever.release()
                duration?.toLongOrNull() ?: 0L
            } catch (e: Exception) {
                0L
            }
        }
    }
}