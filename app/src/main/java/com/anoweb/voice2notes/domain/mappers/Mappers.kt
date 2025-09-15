package com.anoweb.voice2notes.domain.mappers

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.anoweb.voice2notes.data.local.entity.AudioRecordingEntity
import com.anoweb.voice2notes.data.local.entity.DeletedFileEntity
import com.anoweb.voice2notes.data.model.DeletedFile
import com.anoweb.voice2notes.domain.model.AudioRecording
import com.anoweb.voice2notes.domain.model.RecordingQuality
import com.anoweb.voice2notes.presentation.ui.library.FileItem
import kotlinx.serialization.json.Json

/**
 * Author: Mahmood Ahmad
 */


fun AudioRecordingEntity.toDomainModel(): AudioRecording {
    return AudioRecording(
        id = id,
        title = title,
        filePath = filePath,
        duration = duration,
        fileSize = fileSize,
        createdAt = createdAt,
        recordingDate = recordingDate,
        recordingTime = recordingTime,
        language = language,
        quality = RecordingQuality.valueOf(quality),
        isImportant = isImportant,
        notes = notes,
        tags = try {
            Gson().fromJson(tags, object : TypeToken<List<String>>() {}.type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        },
        folderId = folderId,
    )
}

//fun AudioRecording.toEntity(): AudioRecordingEntity {
//    return AudioRecordingEntity(
//        id = id,
//        title = title,
//        filePath = filePath,
//        duration = duration,
//        fileSize = fileSize,
//        createdAt = createdAt,
//        recordingDate = recordingDate,
//        recordingTime = recordingTime,
//        language = language,
//        quality = quality.name,
//        isImportant = isImportant,
//        notes = notes,
//        tags = Gson().toJson(tags)
//    )
//}
fun DeletedFileEntity.toDeletedFile(): DeletedFile {
    return DeletedFile(
        id = id,
        originalTitle = originalTitle,
        filePath = filePath,
        duration = duration,
        fileSize = fileSize,
        createdAt = createdAt,
        recordingDate = recordingDate,
        recordingTime = recordingTime,
        language = language,
        quality = RecordingQuality.valueOf(quality),
        isImportant = isImportant,
        notes = notes,
        tags = tags.split(",").filter { it.isNotBlank() },
        transcription = transcription,
        transcriptionStatus = transcriptionStatus,
        transcriptionConfidence = transcriptionConfidence,
        deletedAt = deletedAt
    )
}

fun DeletedFile.toFileItem(): FileItem {
    return FileItem(
        id = id,
        name = originalTitle,
        dateCreated = recordingDate,
        time = recordingTime,
        duration = duration,
        filePath = filePath,
        isImportant = isImportant
    )
}

fun AudioRecordingEntity.toAudioRecording(): AudioRecording {
    return AudioRecording(
        id = this.id,
        title = this.title,
        filePath = this.filePath,
        duration = this.duration,
        fileSize = this.fileSize,
        createdAt = this.createdAt,
        recordingDate = this.recordingDate,
        recordingTime = this.recordingTime,
        language = this.language,
        quality = RecordingQuality.valueOf(this.quality.uppercase()),
        isImportant = this.isImportant,
        notes = this.notes,
        tags = if (this.tags.isBlank()) emptyList() else Json.decodeFromString(this.tags),
        folderId = this.folderId // Add this field to your AudioRecording data class
    )
}

fun AudioRecording.toEntity(): AudioRecordingEntity {
    return AudioRecordingEntity(
        id = this.id,
        title = this.title,
        filePath = this.filePath,
        duration = this.duration,
        fileSize = this.fileSize,
        createdAt = this.createdAt,
        recordingDate = this.recordingDate,
        recordingTime = this.recordingTime,
        language = this.language,
        quality = this.quality.name,
        isImportant = this.isImportant,
        notes = this.notes,
        tags = emptyList<String>().joinToString(","),
        folderId = this.folderId // Add this field to your AudioRecording data class
    )
}